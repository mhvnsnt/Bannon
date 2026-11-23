#!/usr/bin/env python3
"""Fetch the 57 show images from PR #208 (branch muse/show-logos-2k26 @ 16aeefe7)
into the workdir (images208/) and the capture stage (stage/assets/images/shows/).
Verifies every file's git blob SHA against the #208 tree SHA. PAT is read from
the mpersona .env exactly like gh-api.sh does; it is never printed.
Usage: python3 fetch_images208.py
"""
import base64, hashlib, json, os, re, subprocess, sys, urllib.request

WORKDIR = os.path.dirname(os.path.abspath(__file__))
TREE_SHA = "16aeefe70273248829629df1e88962c142b5d2e9"

def token():
    for line in open('/home/hatch/workspace/mpersona-scaffold/.env'):
        m = re.match(r'GITHUB_PERSONAL_ACCESS_TOKEN=(.*)', line.strip())
        if m:
            return m.group(1).strip().strip('"').strip("'")
    raise SystemExit("no token")

def gh_get(path):
    req = urllib.request.Request(
        "https://api.github.com" + path,
        headers={"Authorization": "Bearer " + token(),
              "Accept": "application/vnd.github+json",
              "X-GitHub-Api-Version": "2022-11-28"})
    with urllib.request.urlopen(req, timeout=120) as r:
        return json.load(r)

def git_blob_sha(data: bytes) -> str:
    h = hashlib.sha1()
    h.update(b"blob %d\x00" % len(data))
    h.update(data)
    return h.hexdigest()

def main():
    tree_path = os.path.join(WORKDIR, "tree208.json")
    if not os.path.exists(tree_path):
        # fall back to /tmp copy if the workdir copy is missing
        src = "/tmp/tree208.json"
        if not os.path.exists(src):
            print("fetching tree ...")
            tree = gh_get(f"/repos/mhvnsnt/Bannon/git/trees/{TREE_SHA}?recursive=1")
            json.dump(tree, open(tree_path, "w"))
        else:
            import shutil; shutil.copy(src, tree_path)
    tree = json.load(open(tree_path))
    want = []
    for e in tree["tree"]:
        if e["type"] != "blob" or not e["path"].startswith("assets/images/shows/"):
            continue
        base = os.path.basename(e["path"])
        if base in ("apron.png", "logo.png", "floor.png") or base.startswith("titantron."):
            want.append(e)
    print(f"selected {len(want)} images (expect 57)")
    assert len(want) == 57, f"expected 57, got {len(want)}"
    ok = 0
    for e in want:
        blob = gh_get(f"/repos/mhvnsnt/Bannon/git/blobs/{e['sha']}")
        data = base64.b64decode(blob["content"])
        assert git_blob_sha(data) == e["sha"], f"SHA mismatch on fetch: {e['path']}"
        for root in (os.path.join(WORKDIR, "images208"),
                     os.path.join(WORKDIR, "stage")):
            dest = os.path.join(root, e["path"])
            os.makedirs(os.path.dirname(dest), exist_ok=True)
            with open(dest, "wb") as f:
                f.write(data)
            # independent verify: git hash-object on the written file
            got = subprocess.run(["git", "hash-object", dest],
                                 capture_output=True, text=True, check=True).stdout.strip()
            assert got == e["sha"], f"SHA mismatch on disk: {dest}"
        ok += 1
        if ok % 10 == 0:
            print(f"  {ok}/57 fetched + verified")
    print(f"done: {ok}/57 images fetched, written to images208/ + stage/, all SHAs verified")

if __name__ == "__main__":
    main()
