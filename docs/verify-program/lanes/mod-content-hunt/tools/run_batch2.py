#!/usr/bin/env python3
"""MEGA batch 2 tail re-run driver (mod-content-hunt lane).

Rebuilt 2026-11-20 in the LANE dir (never /tmp — /tmp tmpfs wipe killed
batch 2). Resumable: state lives in tools/state.json; re-running skips
done items. One failure never kills the batch (2 attempts, then move on).
Logs to downloads/mega_batch2_rerun.log, ends with MEGA BATCH2 RERUN DONE.

Tools: megadl (MEGA files + folders, resumable), curl (direct), gdown
(Drive folder). megapy venv kept as fallback only.
"""
import json
import os
import subprocess
import sys
import time
from datetime import datetime, timezone

LANE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TOOLS = os.path.join(LANE, "tools")
ITEMS = os.path.join(TOOLS, "items.json")
STATE = os.path.join(TOOLS, "state.json")
LOG = os.path.join(LANE, "downloads", "mega_batch2_rerun.log")
VENV = os.path.join(TOOLS, "venv", "bin")

MAX_ATTEMPTS = 2
RETRY_SLEEP = 30


def ts():
    return datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")


def log(msg):
    line = f"[{ts()}] {msg}"
    print(line, flush=True)
    with open(LOG, "a") as f:
        f.write(line + "\n")


def load_state():
    if os.path.exists(STATE):
        with open(STATE) as f:
            return json.load(f)
    return {"items": {}, "quota_blocked": False, "started": ts()}


def save_state(state):
    tmp = STATE + ".tmp"
    with open(tmp, "w") as f:
        json.dump(state, f, indent=1)
    os.replace(tmp, STATE)


def snapshot(d):
    """relpath -> size for all files under d (recursively)."""
    out = {}
    if not os.path.isdir(d):
        return out
    for root, _dirs, files in os.walk(d):
        for fn in files:
            p = os.path.join(root, fn)
            try:
                out[os.path.relpath(p, d)] = os.path.getsize(p)
            except OSError:
                pass
    return out


def run(cmd, timeout=None):
    """Run cmd, return (returncode, combined_output_tail)."""
    p = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                       text=True, timeout=timeout)
    return p.returncode, p.stdout or ""


def download(item):
    """One attempt. Returns (ok, quota_hit, output)."""
    dest = os.path.join(LANE, item["dest"])
    os.makedirs(dest, exist_ok=True)
    url = item["url"]
    kind = item["kind"]
    if kind in ("mega_file", "mega_folder"):
        rc, out = run(["megadl", "--no-progress", "--path", dest, url])
        # Quota counts ONLY when the download actually failed: megadl
        # retries transient 509 chunk warnings and can still exit 0 with
        # a complete file (JCW arena 2026-11-20: 509 warning mid-download,
        # rc=0, exact expected size — the old code wrongly called it a
        # quota block and stopped the run).
        quota = rc != 0 and ("quota" in out.lower() or "509" in out)
        return rc == 0, quota, out
    if kind == "direct":
        name = url.rstrip("/").rsplit("/", 1)[-1]
        target = os.path.join(dest, name)
        rc, out = run(["curl", "-L", "--fail", "--retry", "2", "-C", "-",
                       "-o", target, url])
        return rc == 0, False, out
    if kind == "drive_folder":
        # NOTE: gdown 6.5.2 has no --remaining-ok flag (argparse error);
        # do not re-add it without checking `gdown --help` first.
        rc, out = run([os.path.join(VENV, "gdown"), "--folder",
                       "-O", dest, url])
        return rc == 0, False, out
    raise ValueError(f"unknown kind {kind}")


def main():
    with open(ITEMS) as f:
        items = json.load(f)["items"]
    state = load_state()
    if state.get("quota_blocked"):
        log("QUOTA BLOCK recorded in state — refusing to re-run MEGA items.")
        log("MEGA BATCH2 RERUN DONE (quota block, see state.json)")
        return 0

    log("=== MEGA BATCH2 RERUN START ===")
    log(f"items: {len(items)}; tooling in {TOOLS} (lane dir, not /tmp)")
    for item in items:
        iid = item["id"]
        st = state["items"].get(iid, {})
        if st.get("status") == "done":
            log(f"SKIP {iid}: already done ({st.get('landed')})")
            continue
        dest = os.path.join(LANE, item["dest"])
        before = snapshot(dest)
        ok = False
        quota = False
        last_out = ""
        attempts = st.get("attempts", 0)
        while attempts < MAX_ATTEMPTS and not ok:
            attempts += 1
            t0 = time.time()
            log(f"=== {iid} attempt {attempts}/{MAX_ATTEMPTS}: {item['title']}")
            log(f"    {item['url']}")
            try:
                ok, quota, last_out = download(item)
            except subprocess.TimeoutExpired:
                ok, quota, last_out = False, False, "TIMEOUT"
            except Exception as e:  # noqa: BLE001
                ok, quota, last_out = False, False, f"EXC {e!r}"
            el = time.time() - t0
            tail = "\n".join(last_out.strip().splitlines()[-6:])
            log(f"    attempt {attempts}: rc_ok={ok} quota={quota} "
                f"elapsed={el:.0f}s")
            if tail:
                for ln in tail.splitlines():
                    log(f"      | {ln[:300]}")
            if quota:
                break
            if not ok and attempts < MAX_ATTEMPTS:
                log(f"    retrying {iid} in {RETRY_SLEEP}s")
                time.sleep(RETRY_SLEEP)
        after = snapshot(dest)
        landed = {k: v for k, v in after.items()
                  if before.get(k) != v}
        if quota:
            state["items"][iid] = {"status": "failed_quota",
                                   "attempts": attempts,
                                   "error": "MEGA transfer quota",
                                   "landed": landed}
            state["quota_blocked"] = True
            save_state(state)
            log(f"QUOTA BLOCK on {iid} — stopping run cleanly.")
            log("MEGA BATCH2 RERUN DONE (quota block)")
            return 0
        if ok:
            state["items"][iid] = {"status": "done", "attempts": attempts,
                                   "landed": landed}
            nbytes = sum(landed.values())
            log(f"OK {iid}: {len(landed)} file(s), {nbytes} bytes: "
                f"{sorted(landed)}")
        else:
            state["items"][iid] = {"status": "failed", "attempts": attempts,
                                   "error": last_out.strip()[-500:],
                                   "landed": landed}
            log(f"FAILED {iid} after {attempts} attempts — moving on")
        save_state(state)

    done = sum(1 for v in state["items"].values()
               if v.get("status") == "done")
    failed = [k for k, v in state["items"].items()
              if v.get("status") == "failed"]
    total = sum(sum(v.get("landed", {}).values()) for v in state["items"].values()
                if v.get("status") == "done")
    log(f"=== SUMMARY: {done}/{len(items)} done, failed={failed}, "
        f"bytes landed={total}")
    log("MEGA BATCH2 RERUN DONE")
    return 0


if __name__ == "__main__":
    sys.exit(main())
