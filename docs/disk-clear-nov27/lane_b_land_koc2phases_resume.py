#!/usr/bin/env python3
"""Resume koc2-phases landing after the push succeeded but PR creation 502'd.
Branch disk-clear/lane-b-koc2-phases-converted, commit 04e402fce0ee06b7047e544eb1613d8b77d85f99
is already on origin. Creates the PR, verifies the branch tree recursively,
merges, verifies on new main, deletes local files."""
import json, subprocess, sys, hashlib, os

GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
SRC = "/home/hatch/workspace/preview-clips/converted/koc2-phases"
DEST = "koc2-phases"
BRANCH = "disk-clear/lane-b-koc2-phases-converted"
COMMIT = "04e402fce0ee06b7047e544eb1613d8b77d85f99"


def run(cmd, inp=None, timeout=180):
    r = subprocess.run(cmd, input=inp, capture_output=True, text=True, timeout=timeout)
    if r.returncode != 0:
        raise RuntimeError(f"{cmd[:3]} rc={r.returncode}: {r.stderr[:800]}")
    return r.stdout


def gh(path, method="GET", data=None, retries=3):
    cmd = [GH, "api", path]
    if method != "GET":
        cmd += ["-X", method]
    for attempt in range(retries):
        try:
            return json.loads(run(cmd, inp=json.dumps(data) if data is not None else None))
        except RuntimeError as e:
            if attempt < retries - 1 and ("502" in str(e) or "503" in str(e)):
                print(f"gh {method} {path} transient {e}; retrying", flush=True)
                continue
            raise


def api_tree(sha):
    return gh(f"repos/{REPO}/git/trees/{sha}")["tree"]


def walk_blobs(sha, prefix=""):
    """Collect {relpath: blob_sha} under a tree sha. One recursive API call
    (subtree has ~11.7k entries, under the 100k truncation cap); falls back
    to per-level recursion if the API reports truncation."""
    r = gh(f"repos/{REPO}/git/trees/{sha}?recursive=1")
    if not r.get("truncated"):
        return {e["path"]: e["sha"] for e in r["tree"] if e["type"] == "blob"}
    out = {}
    for e in api_tree(sha):
        if e["type"] == "blob":
            out[prefix + e["path"]] = e["sha"]
        elif e["type"] == "tree":
            out.update(walk_blobs(e["sha"], prefix + e["path"] + "/"))
    return out


# local file list + blob SHAs
files = []
for root, _, names in os.walk(SRC):
    for n in sorted(names):
        p = os.path.join(root, n)
        rel = os.path.relpath(p, SRC)
        data = open(p, "rb").read()
        sha = hashlib.sha1(b"blob " + str(len(data)).encode() + b"\0" + data).hexdigest()
        files.append((sha, rel, len(data)))
print(f"local files: {len(files)}", flush=True)

# 1. confirm branch head on origin
br = gh(f"repos/{REPO}/branches/{BRANCH}")
assert br["commit"]["sha"] == COMMIT, f"branch head {br['commit']['sha']} != {COMMIT}"
print("branch head confirmed on origin", flush=True)

# 2. create PR (reuse if one already exists)
prs = gh(f"repos/{REPO}/pulls?state=open&head=mhvnsnt:{BRANCH}")
if prs:
    pr = prs[0]
    print(f"reusing existing PR #{pr['number']}", flush=True)
else:
    pr = gh(f"repos/{REPO}/pulls", method="POST", data={
        "title": "Lane B disk-clear: land koc2-phases converted clip bank (8,797 files)",
        "head": BRANCH, "base": "main",
        "body": ("Pure-data landing for the disk-clear lane (Mars order 2026-11-27):\n"
                 "KoC2 phase-split converted clips → `arcade/moveset/data/converted/koc2-phases/`\n"
                 "(8,797 JSON files, 1,762,444,668 bytes). All blob SHAs verified against the\n"
                 "local source before merge; local copies deleted after merge verification.\n"
                 "Sibling of `converted/koc2/` and `converted/koc2-chained/`."),
    })
    print(f"PR #{pr['number']}: {pr['html_url']} head={pr['head']['sha']}", flush=True)
assert pr["head"]["sha"] == COMMIT

# 3. verify branch tree recursively
broot = gh(f"repos/{REPO}/git/trees/{pr['head']['sha']}")
arcade = next(e["sha"] for e in broot["tree"] if e["path"] == "arcade")
moveset = next(e["sha"] for e in api_tree(arcade) if e["path"] == "moveset")
data = next(e["sha"] for e in api_tree(moveset) if e["path"] == "data")
converted = next(e["sha"] for e in api_tree(data) if e["path"] == "converted")
sub = next(e["sha"] for e in api_tree(converted) if e["path"] == DEST)
bmap = walk_blobs(sub)
print(f"branch-tree files: {len(bmap)}", flush=True)
assert len(bmap) == len(files)
bad = [rel for sha, rel, _ in files if bmap.get(rel) != sha]
assert not bad, f"{len(bad)} branch blob mismatches: {bad[:5]}"
print("ALL BRANCH BLOB SHAS VERIFIED", flush=True)

# 4. merge
merge = gh(f"repos/{REPO}/pulls/{pr['number']}/merge", method="PUT", data={})
print(f"merge: {merge}", flush=True)
assert merge.get("merged"), f"merge failed: {merge}"
new_head = merge["sha"]
print(f"MERGED: {new_head}", flush=True)

# 5. verify on new main recursively
main_head = gh(f"repos/{REPO}/branches/main")["commit"]["sha"]
assert main_head == new_head, f"main head {main_head} != merge {new_head}"
print(f"new main head: {main_head}", flush=True)
root = api_tree(new_head)
arcade = next(e["sha"] for e in root if e["path"] == "arcade")
moveset = next(e["sha"] for e in api_tree(arcade) if e["path"] == "moveset")
data = next(e["sha"] for e in api_tree(moveset) if e["path"] == "data")
converted = next(e["sha"] for e in api_tree(data) if e["path"] == "converted")
sub = next(e["sha"] for e in api_tree(converted) if e["path"] == DEST)
landed = walk_blobs(sub)
print(f"landed files on new main: {len(landed)}", flush=True)
assert len(landed) == len(files)
bad = [rel for sha, rel, _ in files if landed.get(rel) != sha]
assert not bad, f"{len(bad)} blob mismatches: {bad[:5]}"
print("ALL BLOB SHAS VERIFIED ON NEW MAIN", flush=True)

# 6. delete local
total = sum(s for _, _, s in files)
for _, rel, _ in files:
    os.unlink(os.path.join(SRC, rel))
# remove now-empty dirs bottom-up
for root, dirs, _ in os.walk(SRC, topdown=False):
    for d in dirs:
        try:
            os.rmdir(os.path.join(root, d))
        except OSError:
            pass
try:
    os.rmdir(SRC)
except OSError:
    pass
print(f"DELETED local koc2-phases: {len(files)} files, {total} bytes", flush=True)
print("DONE", flush=True)
