#!/usr/bin/env python3
"""PC-3 pre-push check: fresh WH main head + re-run blob comparison.
Fetches the fresh teardown/urban-reign/ subtree recursively and verifies:
  (a) all 1,695 dest paths absent, (b) no local blob SHA collides with any
      blob already in the subtree (the survey's full SHA check, re-run).
Exits non-zero on any failure. Uses gh_check.req (same PAT loading).
"""
import hashlib, os, sys
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc3")

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def main():
    head = req(f"/repos/{REPO}/branches/main")
    base_sha = head["commit"]["sha"]
    print(f"base main @ {base_sha}")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc3.tsv"))]
    print(f"manifest: {len(rows)} files")
    # Get the teardown/urban-reign subtree SHA via the contents API, then fetch it recursively.
    listing = req("/repos/%s/contents/teardown/urban-reign?ref=main" % REPO)
    # contents of a dir returns a list; find preview-clips entry if present.
    names = {e["name"]: e for e in listing}
    if "preview-clips" in names:
        print("!! preview-clips/ ALREADY EXISTS on WH main — dest collision, abort")
        sys.exit(1)
    print("preview-clips/ absent on WH main (new dir)")
    # Full subtree fetch for the SHA re-check: get tree sha of teardown/urban-reign.
    # The contents listing gives dir entries with a "sha" that is the tree SHA.
    ur_tree_sha = None
    top = req("/repos/%s/contents/teardown?ref=main" % REPO)
    for e in top:
        if e["name"] == "urban-reign":
            ur_tree_sha = e["sha"]
    assert ur_tree_sha, "urban-reign dir not found under teardown/"
    tree = req(f"/repos/{REPO}/git/trees/{ur_tree_sha}?recursive=1")
    assert not tree.get("truncated"), "subtree tree truncated — cannot trust absence verdict"
    repo_blobs = {t["path"]: t["sha"] for t in tree["tree"] if t["type"] == "blob"}
    print(f"fresh teardown/urban-reign subtree: {len(repo_blobs)} blobs")
    # (a) dest absence: dests are under preview-clips/, already shown absent;
    #     still check each dest path explicitly.
    problems = []
    for _, dest, _ in rows:
        rel = dest[len("teardown/urban-reign/"):]
        if rel in repo_blobs:
            problems.append(f"DEST EXISTS: {dest}")
    # (b) SHA collision: no local file's blob SHA may already exist in the subtree.
    repo_sha_set = set(repo_blobs.values())
    collisions = []
    for src, dest, _ in rows:
        if blob_sha(src) in repo_sha_set:
            collisions.append(dest)
    print(f"dest-exists problems: {len(problems)}; blob-SHA collisions: {len(collisions)}")
    for p in problems[:10]:
        print("  !!", p)
    for c in collisions[:10]:
        print("  !! SHA COLLISION (already in repo under another path):", c)
    if problems or collisions:
        sys.exit(1)
    print(f"PREPUSH PC-3 OK — base {base_sha}")
    with open(os.path.join(LANE, "base_head.txt"), "w") as f:
        f.write(base_sha + "\n")

if __name__ == "__main__":
    main()
