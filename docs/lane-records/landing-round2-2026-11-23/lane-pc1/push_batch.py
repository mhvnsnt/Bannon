#!/usr/bin/env python3
"""PC-1 batch driver: push ONE fixed slice per invocation, then exit.

Each run:
  1. GET /rate_limit DIRECTLY; budget = remaining - 500 (hard floor per task).
     If the next slice's estimated cost exceeds budget -> print WAIT + reset, exit 0.
  2. Check the branch tip commit message: if it already matches the next slice's
     message, the slice landed on a previous run whose progress write was lost
     (timed-out call that ran anyway) -> mark done, exit 0 (no re-push).
  3. Write the slice manifest, run api_push.py --resume --blob-state (shared
     pc1-blob-state.jsonl) --workers 4, logging to push logs.
  4. On exit 0, verify the branch tip message matches; only then mark done.
  5. On failure, do NOT mark done; the next run re-checks the tip first.

Usage: push_batch.py   (no args; state in progress.json / slices.json)
"""
import json, os, subprocess, sys, time, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-converted-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1")
API_PUSH = os.path.expanduser("~/workspace/disk-clear/api_push.py")
FLOOR = 700  # never push the shared budget below this (500 task floor + ~200
# direct-counter lag observed 06:12 UTC: direct said 3856 while own-consumption
# accounting put true remaining ~3646)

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
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc1.tsv"))]
    prog_path = os.path.join(LANE, "progress.json")
    prog = json.load(open(prog_path)) if os.path.isfile(prog_path) else {"done": []}
    done = set(prog["done"])
    nxt = next((s for s in slices if s["id"] not in done), None)
    if nxt is None:
        print("ALL SLICES DONE")
        return
    # 1. Rate check, direct.
    rl = req("/rate_limit")
    core = rl["resources"]["core"]
    remaining, reset = core["remaining"], core["reset"]
    reset_s = time.strftime("%H:%M:%S UTC", time.gmtime(reset))
    budget = remaining - FLOOR
    print(f"rate: remaining={remaining} reset={reset_s} budget(after {FLOOR} floor)={budget}")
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
           "--resume", "--blob-state", os.path.join(LANE, "pc1-blob-state.jsonl"),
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
