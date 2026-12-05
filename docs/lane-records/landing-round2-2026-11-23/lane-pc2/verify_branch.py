#!/usr/bin/env python3
"""Verify the pushed branch BEFORE creating the PR: fetch the destination
subtrees from branch muse/land-aki-n64-r3 and compare all 27,174 blob SHAs
against local git blob SHA1s. Also verifies per-subgroup counts.
Adapted from lane-pc1/verify_branch.py (per-subgroup fetches with 5xx retries;
local hashes cached in local_shas.json so re-runs don't re-hash 763 MB).
Usage: verify_branch.py
Exits non-zero on any mismatch. Writes head_sha.txt.
"""
import hashlib, json, os, sys, time, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/western-heart"
BRANCH = "muse/land-aki-n64-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")
WS = os.path.expanduser("~/workspace")
# (subtree path, expected blob count, recursive?, direct-only?)
# direct-only: only blobs directly under the subtree (top-level files).
SUBTREES = [
    ("teardown/aki-n64/banks", 5755, True, False),
    ("teardown/aki-n64/maps", 11, False, False),
    ("teardown/aki-n64/clips", 12411, True, False),
    ("teardown/aki-n64/previews", 8978, True, False),
    ("teardown/aki-n64", 19, False, True),  # 18 top-level + intermediates-manifest
]

def blob_sha(path):
    h = hashlib.sha1()
    size = os.path.getsize(path)
    h.update(b"blob %d\0" % size)
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def tree_get(sha, recursive):
    """GET a git tree with retries on 5xx (GitHub 500s large recursive trees)."""
    url = f"/repos/{REPO}/git/trees/{sha}" + ("?recursive=1" if recursive else "")
    for attempt, wait in enumerate([0, 10, 30, 60, 120]):
        if wait:
            print(f"    tree GET retry {attempt}/4 after {wait}s...", flush=True)
            time.sleep(wait)
        try:
            return req(url)
        except urllib.error.HTTPError as e:
            if e.code >= 500 and attempt < 4:
                print(f"    tree GET HTTP {e.code} (transient?) — retrying", flush=True)
                continue
            raise
    raise SystemExit("tree GET failed after retries")

def main():
    br = req(f"/repos/{REPO}/branches/{BRANCH}")
    head_sha = br["commit"]["sha"]
    print(f"branch {BRANCH} @ {head_sha}")
    with open(os.path.join(LANE, "head_sha.txt"), "w") as f:
        f.write(head_sha + "\n")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "pc2.tsv"))]
    cache_path = os.path.join(LANE, "local_shas.json")
    want = None
    if os.path.isfile(cache_path):
        try:
            want = json.load(open(cache_path))
            if len(want) != len(rows):
                want = None
        except (ValueError, OSError):
            want = None
    if want is None:
        print(f"manifest: {len(rows)} files; hashing local files (763 MB)...")
        want = {}
        for src, dest, _ in rows:
            p = src if os.path.isabs(src) else os.path.join(WS, src)
            want[dest] = blob_sha(p)
        json.dump(want, open(cache_path, "w"))
        print("local hashing done (cached)")
    else:
        print(f"manifest: {len(rows)} files; local hashes loaded from cache")
    total_ok = 0
    all_bad, all_missing, all_extra = [], [], []
    for sub, expect, recursive, direct_only in SUBTREES:
        parent = sub.rsplit("/", 1)[0]
        name = sub.rsplit("/", 1)[1]
        listing = req(f"/repos/{REPO}/contents/{parent}?ref={BRANCH}")
        tree_sha = None
        for e in listing:
            if e["name"] == name and e["type"] == "dir":
                tree_sha = e["sha"]
        assert tree_sha, f"{sub}/ not found on branch!"
        tree = tree_get(tree_sha, recursive)
        assert not tree.get("truncated"), f"subtree tree truncated for {sub}!"
        got = {f"{sub}/{t['path']}": t["sha"] for t in tree["tree"] if t["type"] == "blob"}
        status = "OK" if len(got) == expect else f"!! MISMATCH (expected {expect})"
        print(f"{sub}: {len(got)} blobs on branch — {status}")
        if direct_only:
            sub_want = {d: s for d, s in want.items()
                        if d.startswith(sub + "/") and "/" not in d[len(sub) + 1:]}
        else:
            sub_want = {d: s for d, s in want.items() if d.startswith(sub + "/")}
        bad, missing, extra = [], [], []
        for dest, sha in sub_want.items():
            if dest not in got:
                missing.append(dest)
            elif got[dest] != sha:
                bad.append((dest, got[dest][:10], sha[:10]))
        for dest in got:
            if dest not in sub_want:
                extra.append(dest)
        ok = len(sub_want) - len(missing) - len(bad)
        total_ok += ok
        all_bad += bad
        all_missing += missing
        all_extra += extra
        print(f"  blob SHAs verified: {ok}/{len(sub_want)}")
    print(f"TOTAL branch blob SHAs verified: {total_ok}/{len(want)}")
    for d in all_missing[:20]:
        print(f"  !! MISSING on branch: {d}")
    for d, g, w in all_bad[:20]:
        print(f"  !! SHA MISMATCH: {d} branch={g} local={w}")
    for d in all_extra[:20]:
        print(f"  !! EXTRA on branch: {d}")
    if all_missing or all_bad or all_extra:
        sys.exit(1)
    print(f"VERIFY BRANCH OK — {total_ok}/{len(want)} blob SHAs match, head {head_sha}")

if __name__ == "__main__":
    main()
