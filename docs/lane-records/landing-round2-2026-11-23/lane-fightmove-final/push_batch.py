#!/usr/bin/env python3
"""Fight/move final lane batch driver: push ONE fixed slice per invocation.
Adapted from lane-pc2/push_batch.py (POST-probe rate gauge, tip check,
--resume + --blob-state, tip-verify before marking done).

Usage: push_batch.py A    -> Lane A conversion (branch muse/land-conversion-7458-r3)
       push_batch.py B2   -> Lane B2 retarget batch (branch muse/land-retarget-batch-r3)
State: progressA.json / progressB2.json, fmA-blob-state.jsonl / fmB2-blob-state.jsonl.
"""
import base64, json, os, subprocess, sys, time, urllib.error, urllib.request
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req, load_token, API

REPO = "mhvnsnt/Bannon"
BASE = "muse/web-upgrade"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
API_PUSH = os.path.expanduser("~/workspace/disk-clear/api_push.py")
FLOOR = 700  # never push the shared budget below this (500 task floor + 200 sweep margin)

PHASES = {
    "A": dict(branch="muse/land-conversion-7458-r3", tsv="laneA.tsv",
              slices="slicesA.json", progress="progressA.json",
              blob_state="fmA-blob-state.jsonl", probe_tag="fmA-rate-probe"),
    "B2": dict(branch="muse/land-retarget-batch-r3", tsv="laneB2.tsv",
               slices="slicesB2.json", progress="progressB2.json",
               blob_state="fmB2-blob-state.jsonl", probe_tag="fmB2-rate-probe"),
}

def probe_post(tag):
    payload = json.dumps({"content": base64.b64encode(tag.encode()).decode(),
                          "encoding": "base64"}).encode()
    tok = load_token()
    for attempt in range(2):
        try:
            r = urllib.request.Request(
                API + f"/repos/{REPO}/git/blobs", data=payload,
                headers={"Authorization": f"Bearer {tok}",
                         "Accept": "application/vnd.github+json",
                         "Content-Type": "application/json",
                         "User-Agent": "landing-round2"}, method="POST")
            with urllib.request.urlopen(r, timeout=30) as resp:
                return (int(resp.headers["X-RateLimit-Remaining"]),
                        int(resp.headers["X-RateLimit-Reset"]))
        except Exception as e:
            print(f"probe POST failed (attempt {attempt+1}/2): {e}", flush=True)
            time.sleep(10)
    print("probe POST failed twice — falling back to /rate_limit body + 1500 floor")
    core = req("/rate_limit")["resources"]["core"]
    return core["remaining"], core["reset"], True

def branch_tip_message(branch):
    try:
        br = req(f"/repos/{REPO}/branches/{branch}")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return None, None
        raise
    sha = br["commit"]["sha"]
    c = req(f"/repos/{REPO}/git/commits/{sha}")
    return sha, c["message"].strip()

def main():
    phase = sys.argv[1]
    cfg = PHASES[phase]
    slices = json.load(open(os.path.join(LANE, cfg["slices"])))
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, cfg["tsv"]))]
    prog_path = os.path.join(LANE, cfg["progress"])
    prog = json.load(open(prog_path)) if os.path.isfile(prog_path) else {"done": []}
    done = set(prog["done"])
    nxt = next((s for s in slices if s["id"] not in done), None)
    if nxt is None:
        print("ALL SLICES DONE")
        return
    probed = probe_post(cfg["probe_tag"])
    degraded = len(probed) == 3
    remaining, reset = probed[0], probed[1]
    floor = 1500 if degraded else FLOOR
    rl = req("/rate_limit")
    core = rl["resources"]["core"]
    reset_s = time.strftime("%H:%M:%S UTC", time.gmtime(reset))
    budget = remaining - floor
    print(f"rate POST-probe: remaining={remaining} reset={reset_s} "
          f"budget(after {floor} floor)={budget} (degraded={degraded})")
    print(f"rate /rate_limit body (stale, for comparison): remaining={core['remaining']} "
          f"reset={time.strftime('%H:%M:%S UTC', time.gmtime(core['reset']))}")
    print(f"next slice: {nxt['id']} ({nxt['files']} files, ~{nxt['est_calls']} calls)")
    if nxt["est_calls"] > budget:
        print(f"WAIT — slice needs ~{nxt['est_calls']} calls, budget {budget}. "
              f"Next window at {reset_s} (epoch {reset}).")
        return
    tip_sha, tip_msg = branch_tip_message(cfg["branch"])
    if tip_msg == nxt["message"]:
        print(f"slice {nxt['id']} ALREADY LANDED (tip {tip_sha[:12]} matches) — marking done")
        prog["done"].append(nxt["id"])
        json.dump(prog, open(prog_path, "w"), indent=1)
        return
    if tip_sha:
        print(f"branch tip: {tip_sha[:12]} :: {tip_msg[:80]}")
    else:
        print("branch does not exist yet — first slice creates it")
    os.makedirs(os.path.join(LANE, "batches"), exist_ok=True)
    man = os.path.join(LANE, "batches", f"{nxt['id']}.tsv")
    with open(man, "w") as f:
        for src, dest, size in rows[nxt["start"]:nxt["end"]]:
            f.write(f"{src}\t{dest}\t{size}\n")
    log_path = os.path.join(LANE, f"push-{nxt['id']}.log")
    cmd = [sys.executable, API_PUSH, "--repo", REPO, "--base", BASE,
           "--branch", cfg["branch"], "--manifest", man, "--message", nxt["message"],
           "--resume", "--blob-state", os.path.join(LANE, cfg["blob_state"]),
           "--workers", "4"]
    print(f"pushing {nxt['id']} ({nxt['files']} files) — log: {log_path}")
    t0 = time.time()
    with open(log_path, "a") as log:
        log.write(f"\n=== run {time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime())} ===\n")
        log.flush()
        rc = subprocess.run(cmd, stdout=log, stderr=subprocess.STDOUT).returncode
    dt = time.time() - t0
    print(f"api_push.py exit={rc} in {dt:.0f}s")
    tail = subprocess.run(["tail", "-5", log_path], capture_output=True, text=True).stdout
    print("--- log tail ---")
    print(tail, end="")
    if rc != 0:
        print(f"SLICE {nxt['id']} FAILED (exit {rc}) — NOT marked done.")
        sys.exit(1)
    tip_sha, tip_msg = branch_tip_message(cfg["branch"])
    if tip_msg != nxt["message"]:
        print(f"!! WARNING: tip message does not match slice message after exit 0.\n"
              f"   tip {tip_sha[:12] if tip_sha else None} :: {tip_msg}\n"
              f"   expected: {nxt['message']}\n"
              "   NOT marking done — investigate before re-running.")
        sys.exit(2)
    prog["done"].append(nxt["id"])
    json.dump(prog, open(prog_path, "w"), indent=1)
    print(f"SLICE {nxt['id']} DONE — tip {tip_sha[:12]} ({len(prog['done'])}/{len(slices)} slices)")

if __name__ == "__main__":
    main()
