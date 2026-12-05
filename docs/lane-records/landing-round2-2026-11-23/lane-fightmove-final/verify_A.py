#!/usr/bin/env python3
"""Verify Lane A branch BEFORE creating the PR: fetch the clips-animit subtree
(flat, 7,692 blobs expected: 234 old + 7,458 new) from branch
muse/land-conversion-7458-r3 and compare all 7,461 landed blob SHAs against
local git blob SHA1s. The 234 old clips are checked against the BASE subtree
(unchanged). Selection file verified via contents API. Writes head_sha_A.txt.
Usage: verify_A.py
"""
import hashlib, json, os, sys, time, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/land-conversion-7458-r3"
BASE = "muse/web-upgrade"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
SUB = "assets/moves/2k26/clips-animit"
SEL = "tools/2k26-clips-animit/selection-all-verified.json"

def blob_sha(path):
    h = hashlib.sha1()
    h.update(b"blob %d\0" % os.path.getsize(path))
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()

def tree_get(sha, recursive=False):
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

def subtree_blobs(ref, sub):
    parent, name = sub.rsplit("/", 1)
    listing = req(f"/repos/{REPO}/contents/{parent}?ref={ref}")
    tree_sha = None
    for e in listing:
        if e["name"] == name and e["type"] == "dir":
            tree_sha = e["sha"]
    assert tree_sha, f"{sub}/ not found on {ref}!"
    tree = tree_get(tree_sha)
    assert not tree.get("truncated"), f"subtree tree truncated for {sub} on {ref}!"
    return {f"{sub}/{t['path']}": t["sha"] for t in tree["tree"] if t["type"] == "blob"}

def main():
    br = req(f"/repos/{REPO}/branches/{BRANCH}")
    head_sha = br["commit"]["sha"]
    print(f"branch {BRANCH} @ {head_sha}")
    open(os.path.join(LANE, "head_sha_A.txt"), "w").write(head_sha + "\n")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "laneA.tsv"))]
    cache_path = os.path.join(LANE, "local_shas_A.json")
    want = None
    if os.path.isfile(cache_path):
        try:
            want = json.load(open(cache_path))
            if len(want) != len(rows):
                want = None
        except (ValueError, OSError):
            want = None
    if want is None:
        print(f"manifest: {len(rows)} files; hashing local files (~5 GB)...")
        want = {}
        for src, dest, _ in rows:
            want[dest] = blob_sha(src)
        json.dump(want, open(cache_path, "w"))
        print("local hashing done (cached)")
    else:
        print(f"manifest: {len(rows)} files; local hashes loaded from cache")
    got = subtree_blobs(BRANCH, SUB)
    print(f"{SUB} on branch: {len(got)} blobs (expect 7692 = 234 old + 7458 new)")
    base = subtree_blobs(BASE, SUB)
    print(f"{SUB} on base {BASE}: {len(base)} blobs")
    bad, missing, extra, old_changed = [], [], [], []
    for dest, sha in want.items():
        if dest == SEL:
            continue
        if dest not in got:
            missing.append(dest)
        elif got[dest] != sha:
            bad.append((dest, got[dest][:10], sha[:10]))
    for dest in got:
        if dest not in want and dest not in base:
            extra.append(dest)
    for dest, sha in base.items():
        if dest in ("assets/moves/2k26/clips-animit/clips-manifest.json",
                    "assets/moves/2k26/clips-animit/decode-report.json"):
            continue  # the 2 intentional refreshes
        if dest in got and got[dest] != sha:
            old_changed.append(dest)
    ok = len(want) - 1 - len(missing) - len(bad)  # -1 for selection, checked below
    print(f"clips-animit blob SHAs verified: {ok}/{len(want) - 1}")
    print(f"old clips unchanged: {len(base) - 2 - len(old_changed)}/{len(base) - 2} "
          f"(2 refreshed manifests excluded)")
    # selection file
    sel = req(f"/repos/{REPO}/contents/{SEL}?ref={BRANCH}")
    sel_ok = sel["sha"] == want[SEL]
    print(f"selection file: branch {sel['sha'][:12]} vs local {want[SEL][:12]} — "
          f"{'OK' if sel_ok else '!! MISMATCH'}")
    total = ok + (1 if sel_ok else 0)
    print(f"TOTAL branch blob SHAs verified: {total}/{len(want)}")
    for d in missing[:10]:
        print(f"  !! MISSING on branch: {d}")
    for d, g, w in bad[:10]:
        print(f"  !! SHA MISMATCH: {d} branch={g} local={w}")
    for d in extra[:10]:
        print(f"  !! EXTRA on branch: {d}")
    for d in old_changed[:10]:
        print(f"  !! OLD CLIP CHANGED: {d}")
    if missing or bad or extra or old_changed or not sel_ok:
        sys.exit(1)
    print(f"VERIFY A OK — {total}/{len(want)} blob SHAs match, head {head_sha}")

if __name__ == "__main__":
    main()
