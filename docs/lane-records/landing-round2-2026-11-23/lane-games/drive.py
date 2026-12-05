#!/usr/bin/env python3
"""L4 games landing driver: runs one branch's api_push.py batches SEQUENTIALLY.
Usage: drive.py <letter>  (A/B/C/D)
Checks /rate_limit directly before each batch; stops (exit 2) if remaining
< 300. Stops (exit 1) on any batch failure — never continues past a failure.
Resumable: completed batches in driver-progress-<letter>.txt; api_push.py
gets --resume + --blob-state, so a relaunch reuses uploaded blobs.
The last batch creates the PR. Guard: if a PR from this branch already
exists, exit 0 without pushing anything."""
import glob
import os
import re
import subprocess
import sys
import time
import urllib.error

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req  # noqa: E402  (token never printed)

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-games")
BATCHDIR = os.path.join(WORK, "batches")
API_PUSH = os.path.expanduser("~/workspace/disk-clear/api_push.py")
GH_CHECK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/gh_check.py")
RATE_FLOOR = 300

CONF = {
    "D": ("mhvnsnt/Bannon", "muse/wrestling-arcade", "muse/land-games-d-r2",
          "Land PS2 arcade research + EmulatorJS 4.3.0-pre record (round 2 games)"),
    "C": ("mhvnsnt/Bannon", "muse/web-upgrade", "muse/land-games-c-r2",
          "Land 2K26 pre-extracted hunt + arena extraction (round 2 games): 280 files"),
    "B": ("mhvnsnt/western-heart", "main", "muse/land-games-b-r2",
          "Land KoC2 / VPW2 / No Mercy / Toukon teardown work (round 2 games): 780 files"),
    "A": ("mhvnsnt/Bannon", "muse/web-upgrade", "muse/land-games-a-r2",
          "Land moveside + godwithin + UVPW + pac-toolchain (round 2 games): 3,700 files"),
}


def log(msg):
    print(f"[{time.strftime('%H:%M:%S')}] {msg}", flush=True)


def rate_remaining():
    out = subprocess.run([sys.executable, GH_CHECK, "rate"],
                         capture_output=True, text=True, check=True).stdout
    m = re.search(r"remaining=(\d+)", out)
    return int(m.group(1))


def main():
    letter = sys.argv[1].upper()
    repo, base, branch, pr_title = CONF[letter]
    # Guard: PR already exists -> nothing to do.
    try:
        prs = req(f"/repos/{repo}/pulls?state=open&head=mhvnsnt:{branch}")
        if prs:
            log(f"PR ALREADY EXISTS: #{prs[0]['number']} {prs[0]['html_url']} "
                f"state={prs[0]['state']} — driver exits, nothing pushed.")
            return 0
    except urllib.error.HTTPError as e:
        log(f"PR-exists guard check failed ({e}) — aborting, do not push blind.")
        return 1

    batches = sorted(glob.glob(os.path.join(BATCHDIR, f"{letter.lower()}-*.tsv")))
    assert batches, f"no batches for {letter}"
    progress_path = os.path.join(WORK, f"driver-progress-{letter.lower()}.txt")
    done = set()
    if os.path.isfile(progress_path):
        done = {ln.strip() for ln in open(progress_path) if ln.strip()}
    log(f"branch {branch} <- {base}; batches: {len(batches)}; already done: "
        f"{sorted(done) if done else 'none'}")

    push_log = open(os.path.join(WORK, f"push-{letter.lower()}.log"), "a")
    for i, manifest in enumerate(batches):
        name = os.path.basename(manifest)[:-4]
        if name in done:
            log(f"skip {name} (already done)")
            continue
        with open(manifest) as f:
            nfiles = sum(1 for ln in f if ln.strip())
        remaining = rate_remaining()
        log(f"rate before {name}: {remaining} remaining")
        if remaining < RATE_FLOOR:
            log(f"RATE STOP: {remaining} < {RATE_FLOOR} — stopping, "
                f"state saved; resume after the reset.")
            return 2
        cmd = [sys.executable, API_PUSH, "--repo", repo, "--base", base,
               "--branch", branch, "--manifest", manifest,
               "--message", f"Land games round 2 ({letter}): {name} ({nfiles} files)",
               "--blob-state", os.path.join(WORK, f"blob-state-{letter.lower()}.jsonl"),
               "--state-file", os.path.join(WORK, f"state-{letter.lower()}.tsv"),
               "--resume"]
        if i == len(batches) - 1:
            cmd += ["--create-pr", "--pr-title", pr_title,
                    "--pr-body-file", os.path.join(WORK, f"pr-body-{letter.lower()}.md")]
        log(f"START {name} ({nfiles} files)")
        t0 = time.time()
        r = subprocess.run(cmd, stdout=push_log, stderr=subprocess.STDOUT)
        dt = time.time() - t0
        if r.returncode != 0:
            log(f"FAIL {name} after {dt:.0f}s (exit {r.returncode}) — "
                f"STOPPING, see push-{letter.lower()}.log tail. "
                f"Verify branch state before retry.")
            return 1
        with open(progress_path, "a") as f:
            f.write(name + "\n")
        log(f"DONE {name} in {dt:.0f}s")
    log(f"ALL BATCHES DONE for branch {branch}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
