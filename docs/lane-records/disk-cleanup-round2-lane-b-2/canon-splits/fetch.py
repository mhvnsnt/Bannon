#!/usr/bin/env python3
"""Fetch web-upgrade + wave3e-huntb files for the canon-splits retarget."""
import os, sys
sys.path.insert(0, "/home/hatch/workspace/bannon-canon-splits/retarget")
from gh import api, TOKEN, REPO, API
import urllib.request

def raw_blob(sha):
    url = f"{API}/repos/{REPO}/git/blobs/{sha}"
    req = urllib.request.Request(url, method="GET")
    req.add_header("Authorization", "Bearer " + TOKEN)
    req.add_header("Accept", "application/vnd.github.raw")
    with urllib.request.urlopen(req, timeout=600) as r:
        return r.read()

def fetch_tree(branch):
    ref = api("GET", f"/repos/{REPO}/git/ref/heads/{branch}")
    head = ref["object"]["sha"]
    commit = api("GET", f"/repos/{REPO}/git/commits/{head}")
    tree = api("GET", f"/repos/{REPO}/git/trees/{commit['tree']['sha']}?recursive=1")
    print(f"{branch}: head {head} tree {commit['tree']['sha']} ({len(tree['tree'])} entries)")
    return head, commit['tree']['sha'], {t["path"]: t["sha"] for t in tree["tree"] if t["type"] == "blob"}

TREES = {}
def fetch(branch, path, dest):
    if branch not in TREES:
        TREES[branch] = fetch_tree(branch)
    head, tree_sha, tree = TREES[branch]
    if path not in tree:
        print(f"  MISSING on {branch}: {path}")
        return False
    data = raw_blob(tree[path])
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    open(dest, "wb").write(data)
    print(f"  {path} -> {dest} ({len(data)} B, blob {tree[path][:8]})")
    return True

W = "/home/hatch/workspace/bannon-canon-splits/retarget/"

if __name__ == "__main__":
    print("== web-upgrade ==")
    for p, d in [
        ("src/data/model_sources.json", "wu/model_sources.json"),
        ("assets/models/2k26/roster-meta-wave3b.json", "wu/roster-meta-wave3b.json"),
        ("BANNON_v150.html", "wu/BANNON_v150.html"),
        ("BANNON_v150.src.html", "wu/BANNON_v150.src.html"),
        ("tools/models/merge_wave3b_models.py", "wu/merge_wave3b_models.py"),
        ("tools/models/gen_model_wiring.py", "wu/gen_model_wiring.py"),
        ("docs/model-mapping/WAVE3B_REPORT.md", "wu/WAVE3B_REPORT.md"),
        ("assets/moves/moveset_sources.json", "wu/moveset_sources.json"),
        ("tools/moves/build_moveset_sources.py", "wu/build_moveset_sources.py"),
        ("docs/characters/wave3b/the-aerialist.md", "wu/the-aerialist.md"),
        ("docs/characters/wave3b/chyna.md", "wu/chyna.md"),
        ("docs/characters/wave3b/WAVE3B_CHARACTERS.md", "wu/WAVE3B_CHARACTERS.md"),
    ]:
        fetch("muse/web-upgrade", p, W + d)
    print("== wave3e-huntb (#262 follow-up) ==")
    for p, d in [
        ("tools/models/merge_wave3e_models.py", "w3e/merge_wave3e_models.py"),
        ("docs/WAVE3E_CANON.md", "w3e/WAVE3E_CANON.md"),
    ]:
        fetch("muse/wave3e-huntb", p, W + d)
