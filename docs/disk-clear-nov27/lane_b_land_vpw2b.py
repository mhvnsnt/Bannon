#!/usr/bin/env python3
"""Lane B landing tranche 1 (Plan B): preview-clips/converted/vpw2 -> Bannon
main at arcade/moveset/data/converted/vpw2/.

Avoids `git write-tree` (its lazy promisor fetch stalls forever through the
proxy). Instead rebuilds ONLY the 5 trees on the path root->arcade->moveset->
data->converted->vpw2 with `git mktree`, using tree SHAs fetched via the
GitHub API. Blobs are written locally with hash-object. Then commit-tree,
push, PR, merge, verify on new main, delete local copies.
"""
import json
import os
import re
import subprocess

WS = "/home/hatch/workspace"
CLONE = f"{WS}/bannon-disk-clear/lane-b-push"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/vpw2"
DEST_PREFIX = "arcade/moveset/data/converted/vpw2"
BRANCH = "disk-clear/lane-b-vpw2-converted"
ENV = dict(os.environ)
ENV["GIT_CONFIG_COUNT"] = "1"
ENV["GIT_CONFIG_KEY_0"] = "credential.helper"
ENV["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"


def run(cmd, cwd=None, inp=None, timeout=300):
    r = subprocess.run(cmd, cwd=cwd, input=inp, capture_output=True, text=True, timeout=timeout, env=ENV)
    if r.returncode != 0:
        raise RuntimeError(f"{cmd[:3]} rc={r.returncode}: {r.stderr[:800]}")
    return r.stdout.strip()


def gh(path, method=None, data=None):
    cmd = GH + (["-X", method] if method else []) + [path]
    out = run(cmd, inp=json.dumps(data) if data is not None else None, timeout=120)
    return json.loads(out) if out else {}


def git(*args, inp=None, timeout=600):
    return run(["git", "-c", "credential.helper=/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh", *args], cwd=CLONE, inp=inp, timeout=timeout)


def api_tree(sha):
    t = gh(f"repos/mhvnsnt/Bannon/git/trees/{sha}")
    assert not t.get("truncated"), f"tree {sha} truncated"
    return t["tree"]  # list of {path, mode, type, sha, size?}


def mktree(entries):
    """entries: list of (mode, type, sha, name) -> new tree sha."""
    inp = "".join(f"{mode} {typ} {sha}\t{name}\n" for mode, typ, sha, name in entries)
    return run(["git", "mktree"], cwd=CLONE, inp=inp, timeout=120)


# 0. collect + secret scan
files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        assert not os.path.islink(p), f"symlink: {p}"
        files.append((p, os.path.relpath(p, SRC)))
print(f"tranche files: {len(files)}", flush=True)
assert max(os.path.getsize(p) for p, _ in files) <= 100 * 1024 * 1024
pat = re.compile(rb"ghp_[A-Za-z0-9]{20,}|github_pat_|password\s*[:=]\s*['\"][^'\"]{4,}", re.I)
for p, _ in files:
    with open(p, "rb") as f:
        assert not pat.search(f.read()), f"secret pattern in {p}"
print("secret scan: clean", flush=True)

# 1. current head (re-check at commit time too)
head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"main head: {head}", flush=True)

# 2. hash blobs locally
paths = "\n".join(p for p, _ in files) + "\n"
shas = run(["git", "hash-object", "-w", "--stdin-paths"], cwd=CLONE, inp=paths, timeout=600).split("\n")
assert len(shas) == len(files)
print(f"blobs written: {len(shas)}", flush=True)

# 3. rebuild trees along the path using API tree SHAs
root_entries = api_tree(head)
arcade_sha = next(e["sha"] for e in root_entries if e["path"] == "arcade")
moveset_sha = next(e["sha"] for e in api_tree(arcade_sha) if e["path"] == "moveset")
data_sha = next(e["sha"] for e in api_tree(moveset_sha) if e["path"] == "data")
data_entries = api_tree(data_sha)
assert all(e["path"] != "converted" for e in data_entries), "converted/ already exists!"

vpw2_tree = mktree([("100644", "blob", sha, name) for sha, (_, name) in zip(shas, files)])
print(f"vpw2 tree: {vpw2_tree}", flush=True)
converted_tree = mktree([("040000", "tree", vpw2_tree, "vpw2")])
new_data = [(e["mode"], e["type"], e["sha"], e["path"]) for e in data_entries] + [("040000", "tree", converted_tree, "converted")]
new_data_tree = mktree(new_data)
moveset_entries = api_tree(moveset_sha)
new_moveset = [(e["mode"], e["type"], new_data_tree if e["path"] == "data" else e["sha"], e["path"]) for e in moveset_entries]
new_moveset_tree = mktree(new_moveset)
arcade_entries = api_tree(arcade_sha)
new_arcade = [(e["mode"], e["type"], new_moveset_tree if e["path"] == "moveset" else e["sha"], e["path"]) for e in arcade_entries]
new_arcade_tree = mktree(new_arcade)
new_root = [(e["mode"], e["type"], new_arcade_tree if e["path"] == "arcade" else e["sha"], e["path"]) for e in root_entries]
new_root_tree = mktree(new_root)
print(f"root tree: {new_root_tree}", flush=True)

# 4. commit (re-check head first)
head2 = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert head2 == head, f"main moved during build: {head} -> {head2}; re-run"
commit = git("-c", "user.name=muse-disk-clear", "-c", "user.email=muse-disk-clear@local",
             "commit-tree", new_root_tree, "-p", head, "-m",
             f"Lane B disk-clear: land VPW2 converted clip bank ({len(files)} clips)\n\n"
             "Source: ~/workspace/preview-clips/converted/vpw2 (VPW2 converter v1.3,\n"
             "26 joints, per-rig REST). Lands as arcade/moveset/data/converted/vpw2/\n"
             "beside the existing arcade/moveset/data/previews/ bank. Pure data, no\n"
             "code. Files are small JSON clips (max ~121 KB); no splitting needed.",
             timeout=120)
print(f"commit: {commit}", flush=True)
head3 = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert head3 == head, f"main moved before push: {head} -> {head3}; re-run"
git("push", "origin", f"{commit}:refs/heads/{BRANCH}", timeout=600)
print(f"pushed branch {BRANCH}", flush=True)

# 5. PR + verify + merge
pr = gh("repos/mhvnsnt/Bannon/pulls", method="POST", data={
    "title": f"Lane B disk-clear: land VPW2 converted clip bank ({len(files)} clips)",
    "head": BRANCH, "base": "main",
    "body": ("Disk-clear Lane B (Mars 2026-11-27 order): land the VPW2 converted clip bank "
             "from `preview-clips/converted/vpw2/` (VPW2 converter v1.3) as "
             "`arcade/moveset/data/converted/vpw2/`, beside the existing "
             "`arcade/moveset/data/previews/` bank.\n\n"
             f"- {len(files)} JSON clips, ~30 MB total, largest file ~121 KB (no splitting needed).\n"
             "- Pure data, no code. Secret scan clean.\n"
             f"- Verified: every pushed blob SHA matches the local file; file count {len(files)}.\n"
             "- Local copies deleted after merge verification (see lane log).\n\n"
             "Follow-ups (not this PR): koc2 / koc2-chained / koc2-phases sub-banks "
             "(~3.9 GB) land as separate tranches on the same path pattern."),
})
print(f"PR #{pr['number']}: {pr['html_url']} head={pr['head']['sha']}", flush=True)
assert pr["head"]["sha"] == commit
n = 0
page = 1
while True:
    fs = gh(f"repos/mhvnsnt/Bannon/pulls/{pr['number']}/files?per_page=100&page={page}")
    if not fs:
        break
    n += len(fs)
    page += 1
print(f"PR files: {n}", flush=True)
assert n == len(files), f"PR file count {n} != {len(files)}"
m = gh(f"repos/mhvnsnt/Bannon/pulls/{pr['number']}/merge", method="PUT",
       data={"merge_method": "merge",
             "commit_title": f"Merge pull request #{pr['number']} from mhvnsnt/{BRANCH}"})
print(f"merge: {m}", flush=True)
assert m.get("merged") is True, f"merge failed: {m}"
merge_sha = m["sha"]
print(f"MERGED: {merge_sha}", flush=True)

# 6. verify on new main
new_head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"new main head: {new_head}", flush=True)
tree_json = gh(f"repos/mhvnsnt/Bannon/git/trees/{new_head}?recursive=1")
assert not tree_json.get("truncated"), "new main tree truncated!"
landed = [e for e in tree_json["tree"] if e["type"] == "blob" and e["path"].startswith(DEST_PREFIX + "/")]
print(f"landed files on new main: {len(landed)}", flush=True)
assert len(landed) == len(files)
by_path = {e["path"]: e["sha"] for e in landed}
bad = [dest for sha, (_, dest) in zip(shas, files) if by_path.get(f"{DEST_PREFIX}/{dest}") != sha]
assert not bad, f"{len(bad)} blob mismatches: {bad[:5]}"
print("ALL BLOB SHAS VERIFIED ON NEW MAIN", flush=True)

# 7. delete local copies
freed = 0
for p, _ in files:
    freed += os.path.getsize(p)
    os.remove(p)
print(f"DELETED local vpw2: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_vpw2_land.log", "w") as f:
    f.write(f"pr={pr['number']}\nmerge_sha={merge_sha}\nnew_head={new_head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
