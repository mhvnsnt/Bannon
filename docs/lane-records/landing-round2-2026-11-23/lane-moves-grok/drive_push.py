#!/usr/bin/env python3
"""Moves-grok landing driver: runs the remaining 15 api_push.py batches
SEQUENTIALLY (m-grok-6 already landed as the canary). Checks /rate_limit
directly before each batch; stops (exit 2) if remaining < 300. Stops (exit 1)
on any batch failure — never continues past a failure. Resumable: completed
batches are recorded in driver-progress.txt; api_push.py gets --resume +
--blob-state, so a relaunch after a service restart reuses uploaded blobs.
The last batch (m-grok-10) creates the PR. Guard: if a PR from this branch
already exists, exit 0 without pushing anything (covers relaunch-after-PR)."""
import os
import re
import subprocess
import sys
import time
import urllib.error

sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req  # noqa: E402  (token never printed)

WORK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-moves-grok")
BATCHDIR = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-hunts-docs/batches")
API_PUSH = os.path.expanduser("~/workspace/disk-clear/api_push.py")
GH_CHECK = os.path.expanduser("~/workspace/landing-round2-2026-11-23/gh_check.py")
PR_BODY = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-hunts-docs/pr-body-m.md")
REPO = "mhvnsnt/Bannon"
BASE = "muse/web-upgrade"
BRANCH = "muse/land-moves-grok-r2"
PR_TITLE = "Land expanded-moves-pull + grok-declined-items (round 2): 2,007 files"
RATE_FLOOR = 300

BATCHES = [
    ("m-expanded-1", 150), ("m-expanded-2", 150), ("m-expanded-3", 150),
    ("m-expanded-4", 150), ("m-expanded-5", 150), ("m-expanded-6", 4),
    ("m-grok-1", 150), ("m-grok-2", 150), ("m-grok-3", 150),
    ("m-grok-4", 150), ("m-grok-5", 27),
    ("m-grok-7", 150), ("m-grok-8", 150), ("m-grok-9", 150),
    ("m-grok-10", 60),
]


def log(msg):
    print(f"[{time.strftime('%H:%M:%S')}] {msg}", flush=True)


def rate_remaining():
    out = subprocess.run([sys.executable, GH_CHECK, "rate"],
                         capture_output=True, text=True, check=True).stdout
    m = re.search(r"remaining=(\d+)", out)
    return int(m.group(1))


def main():
    # Guard: PR already exists -> nothing to do.
    try:
        prs = req(f"/repos/{REPO}/pulls?state=open&head=mhvnsnt:{BRANCH}")
        if prs:
            log(f"PR ALREADY EXISTS: #{prs[0]['number']} {prs[0]['html_url']} "
                f"state={prs[0]['state']} — driver exits, nothing pushed.")
            return 0
    except urllib.error.HTTPError as e:
        log(f"PR-exists guard check failed ({e}) — aborting, do not push blind.")
        return 1

    progress_path = os.path.join(WORK, "driver-progress.txt")
    done = set()
    if os.path.isfile(progress_path):
        done = {ln.strip() for ln in open(progress_path) if ln.strip()}
    log(f"already done: {sorted(done) if done else 'none (except canary m-grok-6)'}")

    push_log = open(os.path.join(WORK, "push.log"), "a")
    for name, nfiles in BATCHES:
        if name in done:
            log(f"skip {name} (already done)")
            continue
        remaining = rate_remaining()
        log(f"rate before {name}: {remaining} remaining")
        if remaining < RATE_FLOOR:
            log(f"RATE STOP: {remaining} < {RATE_FLOOR} — stopping, "
                f"state saved; resume after the reset.")
            return 2
        cmd = [sys.executable, API_PUSH, "--repo", REPO, "--base", BASE,
               "--branch", BRANCH,
               "--manifest", os.path.join(BATCHDIR, f"{name}.tsv"),
               "--message", f"Land moves-grok round 2: {name} ({nfiles} files)",
               "--blob-state", os.path.join(WORK, "blob-state-m.jsonl"),
               "--state-file", os.path.join(WORK, "state-m.tsv"),
               "--resume"]
        if name == "m-grok-10":
            cmd += ["--create-pr", "--pr-title", PR_TITLE,
                    "--pr-body-file", PR_BODY]
        log(f"START {name} ({nfiles} files)")
        t0 = time.time()
        r = subprocess.run(cmd, stdout=push_log, stderr=subprocess.STDOUT)
        dt = time.time() - t0
        if r.returncode != 0:
            log(f"FAIL {name} after {dt:.0f}s (exit {r.returncode}) — "
                f"STOPPING, see push.log tail. Verify branch state before retry.")
            return 1
        with open(progress_path, "a") as f:
            f.write(name + "\n")
        done.add(name)
        log(f"DONE {name} in {dt:.0f}s ({len(done)}/{len(BATCHES) + 1} batches incl. canary)")
    log("ALL BATCHES DONE")
    return 0


if __name__ == "__main__":
    sys.exit(main())
