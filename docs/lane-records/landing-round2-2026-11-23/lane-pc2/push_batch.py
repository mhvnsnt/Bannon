#!/usr/bin/env python3
"""PC-2 batch driver: push ONE fixed slice per invocation, then exit.
Adapted from lane-pc1/push_batch.py (same logic, PC-2 branch/manifest).

Each run:
  1. RATE GATE — probe-POST headers, NOT /rate_limit (PC-2 finding 2026-11-24
     ~12:02 UTC: under burst load the /rate_limit body + GET response headers
     lag TRUE consumption by ~1,000-3,000 calls — e.g. at 12:01:38 GET said
     4,337 remaining while blob-POST headers said 3,340, and /rate_limit's
     reset (12:26:57) missed the real refill (~11:51:20, POST reset 12:51:20)
     by 25 min. The POST-path X-RateLimit-Remaining tracks blob uploads 1:1
     and is the binding gauge for this lane). One tiny orphan-blob POST
     (1 call) reads the live POST remaining + reset; budget = remaining - 700
     (500 task floor + 200 sweep margin). If the next slice's estimated cost
     exceeds budget -> print WAIT + reset, exit 0. The /rate_limit body is
     still read (free) and printed for comparison.
  2. Check the branch tip commit message: if it already matches the next
     slice's message, the slice landed on a previous run whose progress write
     was lost (timed-out call that ran anyway) -> mark done, exit 0.
  3. Write the slice manifest, run api_push.py --resume --blob-state (shared
     pc2-blob-state.jsonl) --workers 4, logging to push logs.
  4. On exit 0, verify the branch tip message matches; only then mark done.
  5. On failure, do NOT mark done; the next run re-checks the tip first.

Usage: push_batch.py   (no args; state in progress.json / slices.json)
"""
import base64, json, os, subprocess, sys, time, urllib.error, urllib.request
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req, load_token, API

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-aki-n64-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")
API_PUSH = os.path.expanduser("~/workspace/disk-clear/api_push.py")
FLOOR = 700  # never push the shared budget below this (500 task floor + 200
# sweep margin). The floor is applied to the LIVE POST-counter reading (see
# probe_post); the /rate_limit body lags by ~1,000-3,000 under burst load.

def probe_post():
    """Create one tiny orphan blob (1 call, unreferenced, harmless) and read
    the live POST-path rate headers. Returns (remaining, reset_epoch).
    Retries once on network/5xx; falls back to the /rate_limit body with a
    raised floor if the probe itself fails."""
    payload = json.dumps({"content": base64.b64encode(b"pc2-rate-probe").decode(),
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
    return core["remaining"], core["reset"], True  # True = degraded mode

def branch_tip_message():
    """(sha, message) of the branch tip, or (None, None) if branch absent."""
    try:
        br = req(f"/repos/{REPO}/branches/{BRANCH}")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            return None, None
        raise
    sha = br["commit"]["sha"]
    c = req(f"/repos/{REPO}/git/commits/{sha}")
    return sha, c["message"].strip()

def main():
    slices = json.load(open(os.path.join(LANE, "slices.json")))
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc2.tsv"))]
    prog_path = os.path.join(LANE, "progress.json")
    prog = json.load(open(prog_path)) if os.path.isfile(prog_path) else {"done": []}
    done = set(prog["done"])
    nxt = next((s for s in slices if s["id"] not in done), None)
    if nxt is None:
        print("ALL SLICES DONE")
        return
    # 1. Rate check: live POST-counter probe (+ /rate_limit body for comparison).
    probed = probe_post()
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
    print(f"next slice: {nxt['id']} {nxt['subgroup']} ({nxt['files']} files, ~{nxt['est_calls']} calls)")
    if nxt["est_calls"] > budget:
        print(f"WAIT — slice needs ~{nxt['est_calls']} calls, budget {budget}. "
              f"Next window at {reset_s} (epoch {reset}).")
        return
    # 2. Tip check (catches a previous run that landed but didn't record).
    tip_sha, tip_msg = branch_tip_message()
    if tip_msg == nxt["message"]:
        print(f"slice {nxt['id']} ALREADY LANDED (tip {tip_sha[:12]} matches) — marking done, no re-push")
        prog["done"].append(nxt["id"])
        json.dump(prog, open(prog_path, "w"), indent=1)
        return
    if tip_sha:
        print(f"branch tip: {tip_sha[:12]} :: {tip_msg[:80]}")
    else:
        print("branch does not exist yet — first slice creates it")
    # 3. Write slice manifest + push.
    os.makedirs(os.path.join(LANE, "batches"), exist_ok=True)
    man = os.path.join(LANE, "batches", f"{nxt['id']}.tsv")
    with open(man, "w") as f:
        for src, dest, size in rows[nxt["start"]:nxt["end"]]:
            f.write(f"{src}\t{dest}\t{size}\n")
    log_path = os.path.join(LANE, f"push-{nxt['id']}.log")
    cmd = [sys.executable, API_PUSH, "--repo", REPO, "--base", "main",
           "--branch", BRANCH, "--manifest", man, "--message", nxt["message"],
           "--resume", "--blob-state", os.path.join(LANE, "pc2-blob-state.jsonl"),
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
        print(f"SLICE {nxt['id']} FAILED (exit {rc}) — NOT marked done. "
              "Re-run push_batch.py: it re-checks the branch tip before retrying.")
        sys.exit(1)
    # 4. Verify tip, then mark done.
    tip_sha, tip_msg = branch_tip_message()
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
