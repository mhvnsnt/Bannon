#!/usr/bin/env python3
"""PC-2 pre-push check: fresh WH main head + teardown/aki-n64/ dest absence +
branch state. Records the base head in base_head.txt. Exits non-zero on failure.
"""
import os, sys, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-aki-n64-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")

def main():
    head = req(f"/repos/{REPO}/branches/main")
    base_sha = head["commit"]["sha"]
    print(f"base main @ {base_sha}")
    try:
        br = req(f"/repos/{REPO}/branches/{BRANCH}")
        print(f"NOTE: branch {BRANCH} already exists @ {br['commit']['sha'][:12]} (resume mode)")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            print(f"branch {BRANCH} does not exist yet (fresh)")
        else:
            raise
    listing = req(f"/repos/{REPO}/contents/teardown?ref=main")
    names = {e["name"] for e in listing}
    if "aki-n64" in names:
        print("!! teardown/aki-n64/ ALREADY EXISTS on WH main — dest collision, abort")
        sys.exit(1)
    print("teardown/aki-n64/ absent on WH main (new dir)")
    with open(os.path.join(LANE, "base_head.txt"), "w") as f:
        f.write(base_sha + "\n")
    print(f"PREPUSH PC-2 OK — base {base_sha}")

if __name__ == "__main__":
    main()
