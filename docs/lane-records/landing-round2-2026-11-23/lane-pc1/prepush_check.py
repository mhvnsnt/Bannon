#!/usr/bin/env python3
"""PC-1 pre-push check: fresh WH main head + dest-absence spot-check per subgroup.

The S3 survey ran the full blob-SHA check (0/19,999 in any repo); this re-verifies
at push time that each subgroup's destination is absent on the FRESH WH main head:
  teardown/king-of-colosseum-2/preview-clips/   (koc2, koc2-chained, koc2-phases)
  teardown/virtual-pro-wrestling-2/preview-clips/ (vpw2)
Also confirms the branch muse/land-converted-r3 does not already exist.
Records the base head in base_head.txt. Exits non-zero on any failure.
"""
import os, sys, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-converted-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc1")

def main():
    head = req(f"/repos/{REPO}/branches/main")
    base_sha = head["commit"]["sha"]
    print(f"base main @ {base_sha}")
    # Branch must not exist yet (first run); on re-runs after a partial push it
    # WILL exist — that is fine, report it instead of failing.
    try:
        br = req(f"/repos/{REPO}/branches/{BRANCH}")
        print(f"NOTE: branch {BRANCH} already exists @ {br['commit']['sha'][:12]} (resume mode)")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            print(f"branch {BRANCH} does not exist yet (fresh)")
        else:
            raise
    ok = True
    for parent in ("teardown/king-of-colosseum-2", "teardown/virtual-pro-wrestling-2"):
        listing = req(f"/repos/{REPO}/contents/{parent}?ref=main")
        names = {e["name"] for e in listing}
        if "preview-clips" in names:
            print(f"!! {parent}/preview-clips/ ALREADY EXISTS on WH main — dest collision, abort")
            ok = False
        else:
            print(f"{parent}/preview-clips/ absent on WH main (new dir)")
    if not ok:
        sys.exit(1)
    with open(os.path.join(LANE, "base_head.txt"), "w") as f:
        f.write(base_sha + "\n")
    print(f"PREPUSH PC-1 OK — base {base_sha}")

if __name__ == "__main__":
    main()
