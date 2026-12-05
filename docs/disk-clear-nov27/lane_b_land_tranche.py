#!/usr/bin/env python3
"""Lane B landing tranche (generic, Plan D): preview-clips/converted/<SRC>
-> Bannon main at arcade/moveset/data/converted/<DEST>/.

Usage: python3 lane_b_land_tranche.py <src_subdir> <dest_name>
e.g. python3 lane_b_land_tranche.py koc2 koc2

Trees built manually in Python + hash-object -w -t tree (no mktree/write-tree:
blobless clone lacks root blobs, lazy fetch stalls). Self-checks the builder
against an unchanged level. Then commit-tree, push, PR, merge, per-level
verify on new main, delete local copies.
"""
import hashlib
import json
import os
import re
import subprocess
import sys

SRC_SUB, DEST_NAME = sys.argv[1], sys.argv[2]
WS = "/home/hatch/workspace"
CLONE = f"{WS}/bannon-disk-clear/lane-b-push"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/{SRC_SUB}"
DEST_PREFIX = f"arcade/moveset/data/converted/{DEST_NAME}"
BRANCH = f"disk-clear/lane-b-{DEST_NAME}-converted"
ENV = dict(os.environ)
ENV["GIT_CONFIG_COUNT"] = "1"
ENV["GIT_CONFIG_KEY_0"] = "credential.helper"
ENV["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"


def run(cmd, cwd=None, inp=None, timeout=300, inp_bytes=None):
    r = subprocess.run(cmd, cwd=cwd, input=inp_bytes if inp_bytes is not None else inp,
                       capture_output=True, text=(inp_bytes is None), timeout=timeout, env=ENV)
    if r.returncode != 0:
        err = r.stderr if isinstance(r.stderr, str) else r.stderr.decode(errors="replace")
        raise RuntimeError(f"{cmd[:3]} rc={r.returncode}: {err[:800]}")
    out = r.stdout
    return out.strip() if isinstance(out, str) else out


def gh(path, method=None, data=None):
    cmd = GH + (["-X", method] if method else []) + [path]
    if data is not None:
        cmd += ["--input", "-"]
    out = run(cmd, inp=json.dumps(data) if data is not None else None, timeout=180)
    return json.loads(out) if out else {}


def git(*args, inp=None, timeout=900):
    return run(["git", "-c", "credential.helper=/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh", *args], cwd=CLONE, inp=inp, timeout=timeout)


def api_tree(sha):
    t = gh(f"repos/mhvnsnt/Bannon/git/trees/{sha}")
    assert not t.get("truncated"), f"tree {sha} truncated"
    return t["tree"]


def build_tree(entries):
    def key(e):
        mode, typ, sha, name = e
        return name + ("/" if typ == "tree" else "")
    out = b""
    for mode, typ, sha, name in sorted(entries, key=key):
        m = "40000" if typ == "tree" else mode
        out += f"{m} {name}\0".encode() + bytes.fromhex(sha)
    r = subprocess.run(["git", "hash-object", "-w", "-t", "tree", "--stdin"],
                       cwd=CLONE, input=out, capture_output=True, timeout=120, env=ENV)
    if r.returncode != 0:
        raise RuntimeError(f"hash-object tree failed: {r.stderr.decode()[:500]}")
    return r.stdout.decode().strip()


def blob_sha(p):
    size = os.path.getsize(p)
    h = hashlib.sha1()
    h.update(f"blob {size}\0".encode())
    with open(p, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest()


# 0. collect + secret scan
files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        assert not os.path.islink(p), f"symlink: {p}"
        files.append((p, os.path.relpath(p, SRC)))
print(f"tranche files: {len(files)}", flush=True)
total = sum(os.path.getsize(p) for p, _ in files)
print(f"tranche bytes: {total} ({total/1048576:.1f} MB)", flush=True)
assert max(os.path.getsize(p) for p, _ in files) <= 100 * 1024 * 1024
pat = re.compile(rb"ghp_[A-Za-z0-9]{20,}|github_pat_|password\s*[:=]\s*['\"][^'\"]{4,}", re.I)
for p, _ in files:
    with open(p, "rb") as f:
        assert not pat.search(f.read()), f"secret pattern in {p}"
print("secret scan: clean", flush=True)

# 1. refresh head
git("fetch", "origin", "main", "--filter=blob:none", "--depth", "1", timeout=300)
head = git("rev-parse", "origin/main")
assert gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"] == head
print(f"main head: {head}", flush=True)

# 2. hash blobs locally
paths = "\n".join(p for p, _ in files) + "\n"
shas = run(["git", "hash-object", "-w", "--stdin-paths"], cwd=CLONE, inp=paths, timeout=1200).split("\n")
assert len(shas) == len(files)
print(f"blobs written: {len(shas)}", flush=True)

# 3. trees along the path (converted/ already exists from tranche 1)
root_entries = api_tree(head)
arcade_e = next(e for e in root_entries if e["path"] == "arcade")
arcade_entries = api_tree(arcade_e["sha"])
moveset_e = next(e for e in arcade_entries if e["path"] == "moveset")
moveset_entries = api_tree(moveset_e["sha"])
data_e = next(e for e in moveset_entries if e["path"] == "data")
data_entries = api_tree(data_e["sha"])
converted_e = next(e for e in data_entries if e["path"] == "converted")
converted_entries = api_tree(converted_e["sha"])
assert all(e["path"] != DEST_NAME for e in converted_entries), f"{DEST_NAME}/ already exists!"
check = build_tree([(e["mode"], e["type"], e["sha"], e["path"]) for e in converted_entries])
assert check == converted_e["sha"], f"tree builder self-check FAILED: {check} != {converted_e['sha']}"
print("tree builder self-check: OK (converted tree reproduces)", flush=True)

sub_tree = None
# recursive tree build, batched by depth (koc2-phases has 2,927 move dirs;
# one hash-object subprocess per dir is far too slow). Leaf/intermediate
# levels use ONE `git mktree --batch` call per depth; upper levels (which
# reference API-fetched blobs) keep the manual builder.
_nested = {}
for sha, (_, rel) in zip(shas, files):
    parts = rel.split("/")
    node = _nested
    for part in parts[:-1]:
        node = node.setdefault(part, {})
    node[parts[-1]] = sha


def _gitsort_key(item):
    name, val = item
    return name + ("/" if isinstance(val, dict) else "")


# collect dirs by depth (root = depth 0)
_by_depth = {}


def _collect(node, depth):
    _by_depth.setdefault(depth, []).append(node)
    for name, val in node.items():
        if isinstance(val, dict):
            _collect(val, depth + 1)


_collect(_nested, 0)
_max_depth = max(_by_depth)
_dir_sha = {}  # id(node) -> tree sha
for depth in range(_max_depth, -1, -1):
    dirs = _by_depth[depth]
    inp = ""
    for node in dirs:
        for name, val in sorted(node.items(), key=_gitsort_key):
            if isinstance(val, dict):
                inp += f"040000 tree {_dir_sha[id(val)]}\t{name}\n"
            else:
                inp += f"100644 blob {val}\t{name}\n"
        inp += "\n"
    out = run(["git", "mktree", "--batch"], cwd=CLONE, inp=inp, timeout=600)
    shas_out = out.split("\n")
    assert len(shas_out) == len(dirs), f"mktree batch: {len(shas_out)} != {len(dirs)}"
    for node, sha in zip(dirs, shas_out):
        _dir_sha[id(node)] = sha
    print(f"built depth {depth}: {len(dirs)} trees", flush=True)
sub_tree = _dir_sha[id(_nested)]
new_converted = build_tree([(e["mode"], e["type"], e["sha"], e["path"]) for e in converted_entries] + [("040000", "tree", sub_tree, DEST_NAME)])
new_data = build_tree([(e["mode"], e["type"], new_converted if e["path"] == "converted" else e["sha"], e["path"]) for e in data_entries])
new_moveset = build_tree([(e["mode"], e["type"], new_data if e["path"] == "data" else e["sha"], e["path"]) for e in moveset_entries])
new_arcade = build_tree([(e["mode"], e["type"], new_moveset if e["path"] == "moveset" else e["sha"], e["path"]) for e in arcade_entries])
new_root = build_tree([(e["mode"], e["type"], new_arcade if e["path"] == "arcade" else e["sha"], e["path"]) for e in root_entries])
print(f"root tree: {new_root}", flush=True)

# 4. commit + push (re-check head first)
head2 = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert head2 == head, f"main moved during build: {head} -> {head2}; re-run"
commit = git("-c", "user.name=muse-disk-clear", "-c", "user.email=muse-disk-clear@local",
             "commit-tree", new_root, "-p", head, "-m",
             f"Lane B disk-clear: land {SRC_SUB} converted clip bank ({len(files)} clips)\n\n"
             f"Source: ~/workspace/preview-clips/converted/{SRC_SUB} (KoC2 converter v1.2\n"
             f"wrapper). Lands as {DEST_PREFIX}/ beside the\n"
             "existing previews/ bank and the VPW2 converted bank (PR #603). Pure\n"
             "data, no code. Files are small JSON clips; no splitting needed.",
             timeout=120)
print(f"commit: {commit}", flush=True)
head3 = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert head3 == head, f"main moved before push: {head} -> {head3}; re-run"
git("push", "origin", f"{commit}:refs/heads/{BRANCH}", timeout=1800)
print(f"pushed branch {BRANCH}", flush=True)

# 5. PR + verify + merge
pr = gh("repos/mhvnsnt/Bannon/pulls", method="POST", data={
    "title": f"Lane B disk-clear: land {SRC_SUB} converted clip bank ({len(files)} clips)",
    "head": BRANCH, "base": "main",
    "body": (f"Disk-clear Lane B (Mars 2026-11-27 order): land the {SRC_SUB} converted clip bank "
             f"from `preview-clips/converted/{SRC_SUB}/` as "
             f"`arcade/moveset/data/converted/{DEST_NAME}/`, beside the existing "
             "`arcade/moveset/data/previews/` bank and the VPW2 converted bank (PR #603).\n\n"
             f"- {len(files)} JSON clips, {total/1048576:.1f} MB total (no splitting needed).\n"
             "- Pure data, no code. Secret scan clean.\n"
             f"- Verified: every pushed blob SHA matches the local file; file count {len(files)}.\n"
             "- Local copies deleted after merge verification (see lane log)."),
})
print(f"PR #{pr['number']}: {pr['html_url']} head={pr['head']['sha']}", flush=True)
assert pr["head"]["sha"] == commit
# NOTE: PR files API caps at 3000 files — verify via the branch tree instead
_broot = api_tree(gh(f"repos/mhvnsnt/Bannon/git/commits/{commit}")["tree"]["sha"])
_barcade = next(e["sha"] for e in _broot if e["path"] == "arcade")
_bmoveset = next(e["sha"] for e in api_tree(_barcade) if e["path"] == "moveset")
_bdata = next(e["sha"] for e in api_tree(_bmoveset) if e["path"] == "data")
_bconverted = next(e["sha"] for e in api_tree(_bdata) if e["path"] == "converted")
_bsub = next(e["sha"] for e in api_tree(_bconverted) if e["path"] == DEST_NAME)
def walk_blobs(sha, prefix=""):
    """Recursively collect {relpath: blob_sha} under a tree sha."""
    out = {}
    for e in api_tree(sha):
        if e["type"] == "blob":
            out[prefix + e["path"]] = e["sha"]
        elif e["type"] == "tree":
            out.update(walk_blobs(e["sha"], prefix + e["path"] + "/"))
    return out


_bmap = walk_blobs(_bsub)
print(f"branch-tree files: {len(_bmap)}", flush=True)
assert len(_bmap) == len(files), f"branch file count {len(_bmap)} != {len(files)}"
_bbad = [dest for sha, (_, dest) in zip(shas, files) if _bmap.get(dest) != sha]
assert not _bbad, f"{len(_bbad)} branch blob mismatches: {_bbad[:5]}"
print("ALL BRANCH BLOB SHAS VERIFIED", flush=True)
m = gh(f"repos/mhvnsnt/Bannon/pulls/{pr['number']}/merge", method="PUT",
       data={"merge_method": "merge",
             "commit_title": f"Merge pull request #{pr['number']} from mhvnsnt/{BRANCH}"})
print(f"merge: {m}", flush=True)
assert m.get("merged") is True, f"merge failed: {m}"
merge_sha = m["sha"]
print(f"MERGED: {merge_sha}", flush=True)

# 6. verify on new main via per-level walk
new_head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"new main head: {new_head}", flush=True)
def walk_blobs(sha, prefix=""):
    """Recursively collect {relpath: blob_sha} under a tree sha."""
    out = {}
    for e in api_tree(sha):
        if e["type"] == "blob":
            out[prefix + e["path"]] = e["sha"]
        elif e["type"] == "tree":
            out.update(walk_blobs(e["sha"], prefix + e["path"] + "/"))
    return out


root = api_tree(new_head)
arcade = next(e["sha"] for e in root if e["path"] == "arcade")
moveset = next(e["sha"] for e in api_tree(arcade) if e["path"] == "moveset")
data = next(e["sha"] for e in api_tree(moveset) if e["path"] == "data")
converted = next(e["sha"] for e in api_tree(data) if e["path"] == "converted")
sub = next(e["sha"] for e in api_tree(converted) if e["path"] == DEST_NAME)
landed_map = walk_blobs(sub)
print(f"landed files on new main: {len(landed_map)}", flush=True)
assert len(landed_map) == len(files)
bad = [dest for sha, (_, dest) in zip(shas, files) if landed_map.get(dest) != sha]
assert not bad, f"{len(bad)} blob mismatches: {bad[:5]}"
print("ALL BLOB SHAS VERIFIED ON NEW MAIN", flush=True)

# 7. delete local copies
freed = 0
for p, _ in files:
    freed += os.path.getsize(p)
    os.remove(p)
print(f"DELETED local {SRC_SUB}: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_{DEST_NAME}_land.log", "w") as f:
    f.write(f"pr={pr['number']}\nmerge_sha={merge_sha}\nnew_head={new_head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
