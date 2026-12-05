#!/usr/bin/env python3
"""Verify a landed PR: every manifest file's git blob SHA vs the PR files
endpoint (paginated). Usage: verify_pr.py <prnum> <pr_number_on_github>
Exits non-zero on any mismatch.
"""
import hashlib, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/Bannon"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-r3-small")
FILES = {1: "pr1-images-arcade.tsv", 2: "pr2-images-webup.tsv", 3: "pr3-spaces.tsv",
         4: "pr4-pc4.tsv", 5: "pr5-fightmove.tsv"}

def blob_sha(path):
    with open(path, "rb") as f:
        data = f.read()
    return hashlib.sha1(b"blob %d\0" % len(data) + data).hexdigest()

def main():
    pr, num = int(sys.argv[1]), int(sys.argv[2])
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, FILES[pr]))]
    want = {}
    for src, dest, _ in rows:
        want[dest] = blob_sha(src)
    got = {}
    page = 1
    while True:
        fl = req(f"/repos/{REPO}/pulls/{num}/files?per_page=100&page={page}")
        if not fl:
            break
        for x in fl:
            got[x["filename"]] = (x["sha"], x["status"])
        page += 1
    p = req(f"/repos/{REPO}/pulls/{num}")
    print(f"PR #{num}: {p['title'][:60]}")
    print(f"  state={p['state']} draft={p['draft']} mergeable={p.get('mergeable')} "
          f"base={p['base']['ref']}@{p['base']['sha'][:12]} head={p['head']['ref']}@{p['head']['sha'][:12]}")
    print(f"  files on PR: {len(got)} (manifest: {len(want)})")
    bad, missing, extra = [], [], []
    for dest, sha in want.items():
        if dest not in got:
            missing.append(dest)
        elif got[dest][0] != sha:
            bad.append((dest, got[dest][0][:10], sha[:10]))
    for dest in got:
        if dest not in want:
            extra.append(dest)
    ok = len(want) - len(missing) - len(bad)
    print(f"  blob SHAs verified: {ok}/{len(want)}")
    for d in missing:
        print(f"  !! MISSING on PR: {d}")
    for d, g, w in bad:
        print(f"  !! SHA MISMATCH: {d} pr={g} local={w}")
    for d in extra:
        print(f"  !! EXTRA on PR: {d} ({got[d][1]})")
    if missing or bad or extra:
        sys.exit(1)
    print(f"VERIFY PR{pr} (#{num}) OK — {ok}/{len(want)} blob SHAs match")

if __name__ == "__main__":
    main()
