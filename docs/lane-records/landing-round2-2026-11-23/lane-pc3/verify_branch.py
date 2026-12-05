#!/usr/bin/env python3
"""Verify the pushed branch BEFORE creating the PR: fetch the
teardown/urban-reign/preview-clips subtree from branch muse/land-urban-reign-r3
(recursive) and compare all 1,695 blob SHAs against local bytes.
Usage: verify_branch.py   (prints head SHA too)
Exits non-zero on any mismatch.
"""
import hashlib, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-urban-reign-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc3")
SUB = "teardown/urban-reign/preview-clips"

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    br = req(f"/repos/{REPO}/branches/{BRANCH}")
    head_sha = br["commit"]["sha"]
    print(f"branch {BRANCH} @ {head_sha}")
    with open(os.path.join(LANE, "head_sha.txt"), "w") as f:
        f.write(head_sha + "\n")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc3.tsv"))]
    want = {}
    for src, dest, _ in rows:
        want[dest[len(SUB) + 1:]] = blob_sha(src)
    # Get the subtree SHA via contents API, then fetch recursively.
    listing = req(f"/repos/{REPO}/contents/{SUB}?ref={BRANCH}")
    # contents of the dir lists top-level entries only; get the tree sha via the
    # parent dir listing instead.
    parent = req(f"/repos/{REPO}/contents/teardown/urban-reign?ref={BRANCH}")
    tree_sha = None
    for e in parent:
        if e["name"] == "preview-clips" and e["type"] == "dir":
            tree_sha = e["sha"]
    assert tree_sha, "preview-clips/ not found on branch!"
    tree = req(f"/repos/{REPO}/git/trees/{tree_sha}?recursive=1")
    assert not tree.get("truncated"), "subtree tree truncated!"
    got = {t["path"]: t["sha"] for t in tree["tree"] if t["type"] == "blob"}
    print(f"subtree blobs on branch: {len(got)} (manifest: {len(want)})")
    bad, missing, extra = [], [], []
    for rel, sha in want.items():
        if rel not in got:
            missing.append(rel)
        elif got[rel] != sha:
            bad.append((rel, got[rel][:10], sha[:10]))
    for rel in got:
        if rel not in want:
            extra.append(rel)
    ok = len(want) - len(missing) - len(bad)
    print(f"branch blob SHAs verified: {ok}/{len(want)}")
    for d in missing:
        print(f"  !! MISSING on branch: {d}")
    for d, g, w in bad:
        print(f"  !! SHA MISMATCH: {d} branch={g} local={w}")
    for d in extra:
        print(f"  !! EXTRA on branch: {d}")
    if missing or bad or extra:
        sys.exit(1)
    print(f"VERIFY BRANCH OK — {ok}/{len(want)} blob SHAs match, head {head_sha}")

if __name__ == "__main__":
    main()
