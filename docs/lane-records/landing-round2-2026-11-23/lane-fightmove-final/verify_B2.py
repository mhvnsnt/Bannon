#!/usr/bin/env python3
"""Verify Lane B2 branch BEFORE creating the PR: fetch the
clips-animit-retargeted subtree (recursive, 644 blobs) from branch
muse/land-retarget-batch-r3 and compare all 645 landed blob SHAs against
local git blob SHA1s. Selection file verified via contents API.
Writes head_sha_B2.txt. Usage: verify_B2.py
"""
import hashlib, json, os, sys, time, urllib.error
sys.path.insert(0, os.path.expanduser("~/workspace/landing-round2-2026-11-23"))
from gh_check import req

REPO = "mhvnsnt/Bannon"
BRANCH = "muse/land-retarget-batch-r3"
LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-fightmove-final")
SUB = "assets/moves/2k26/clips-animit-retargeted"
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

def main():
    br = req(f"/repos/{REPO}/branches/{BRANCH}")
    head_sha = br["commit"]["sha"]
    print(f"branch {BRANCH} @ {head_sha}")
    open(os.path.join(LANE, "head_sha_B2.txt"), "w").write(head_sha + "\n")
    rows = [l.rstrip("\n").split("\t") for l in open(os.path.join(LANE, "laneB2.tsv"))]
    cache_path = os.path.join(LANE, "local_shas_B2.json")
    want = None
    if os.path.isfile(cache_path):
        try:
            want = json.load(open(cache_path))
            if len(want) != len(rows):
                want = None
        except (ValueError, OSError):
            want = None
    if want is None:
        print(f"manifest: {len(rows)} files; hashing local files...")
        want = {}
        for src, dest, _ in rows:
            want[dest] = blob_sha(src)
        json.dump(want, open(cache_path, "w"))
        print("local hashing done (cached)")
    else:
        print(f"manifest: {len(rows)} files; local hashes loaded from cache")
    parent, name = SUB.rsplit("/", 1)
    listing = req(f"/repos/{REPO}/contents/{parent}?ref={BRANCH}")
    tree_sha = None
    for e in listing:
        if e["name"] == name and e["type"] == "dir":
            tree_sha = e["sha"]
    assert tree_sha, f"{SUB}/ not found on branch!"
    tree = tree_get(tree_sha, recursive=True)
    assert not tree.get("truncated"), "subtree tree truncated!"
    got = {f"{SUB}/{t['path']}": t["sha"] for t in tree["tree"] if t["type"] == "blob"}
    print(f"{SUB} on branch: {len(got)} blobs (expect 644)")
    bad, missing, extra = [], [], []
    for dest, sha in want.items():
        if dest == SEL:
            continue
        if dest not in got:
            missing.append(dest)
        elif got[dest] != sha:
            bad.append((dest, got[dest][:10], sha[:10]))
    for dest in got:
        if dest not in want:
            extra.append(dest)
    ok = len(want) - 1 - len(missing) - len(bad)
    print(f"retargeted blob SHAs verified: {ok}/{len(want) - 1}")
    sel = req(f"/repos/{REPO}/contents/{SEL}?ref={BRANCH}")
    sel_ok = sel["sha"] == want[SEL]
    print(f"selection file (merged): branch {sel['sha'][:12]} vs local {want[SEL][:12]} — "
          f"{'OK' if sel_ok else '!! MISMATCH'}")
    total = ok + (1 if sel_ok else 0)
    print(f"TOTAL branch blob SHAs verified: {total}/{len(want)}")
    for d in missing[:10]:
        print(f"  !! MISSING on branch: {d}")
    for d, g, w in bad[:10]:
        print(f"  !! SHA MISMATCH: {d} branch={g} local={w}")
    for d in extra[:10]:
        print(f"  !! EXTRA on branch: {d}")
    if missing or bad or extra or not sel_ok:
        sys.exit(1)
    print(f"VERIFY B2 OK — {total}/{len(want)} blob SHAs match, head {head_sha}")

if __name__ == "__main__":
    main()
