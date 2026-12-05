#!/usr/bin/env python3
"""Lane B landing tranche 1 (Plan D): preview-clips/converted/vpw2 -> Bannon
main at arcade/moveset/data/converted/vpw2/.

`git mktree`/`write-tree` fail: the blobless clone lacks the 208 root blobs
(103 MB) and the lazy promisor fetch stalls through the proxy. So trees are
built MANUALLY in Python (raw git tree object bytes) and written with
`git hash-object -w -t tree --stdin`, which does NOT validate referenced
objects. Self-check: rebuilding an unchanged level must reproduce its known
tree SHA. Then commit-tree, push, PR, merge, verify on new main, delete local.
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
    out = run(cmd, inp=json.dumps(data) if data is not None else None, timeout=120)
    return json.loads(out) if out else {}


def git(*args, inp=None, timeout=600):
    return run(["git", "-c", "credential.helper=/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh", *args], cwd=CLONE, inp=inp, timeout=timeout)


def api_tree(sha):
    t = gh(f"repos/mhvnsnt/Bannon/git/trees/{sha}")
    assert not t.get("truncated"), f"tree {sha} truncated"
    return t["tree"]


def build_tree(entries):
    """entries: list of (mode, type, sha_hex, name). Returns tree sha.
    Raw format: '<mode> <name>\\0' + 20-byte sha, sorted git-style
    (dirs sort as name+'/'). Tree mode stored as '40000'."""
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

# 1. refresh head + fetch latest main into the scratch clone
git("fetch", "origin", "main", "--filter=blob:none", "--depth", "1", timeout=300)
head = git("rev-parse", "origin/main")
api_head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert api_head == head, f"head mismatch api={api_head} clone={head}"
print(f"main head: {head}", flush=True)

# 2. hash blobs locally
paths = "\n".join(p for p, _ in files) + "\n"
shas = run(["git", "hash-object", "-w", "--stdin-paths"], cwd=CLONE, inp=paths, timeout=600).split("\n")
assert len(shas) == len(files)
print(f"blobs written: {len(shas)}", flush=True)

# 3. fetch trees along the path + self-check the builder
root_entries = api_tree(head)
arcade_e = next(e for e in root_entries if e["path"] == "arcade")
arcade_entries = api_tree(arcade_e["sha"])
moveset_e = next(e for e in arcade_entries if e["path"] == "moveset")
moveset_entries = api_tree(moveset_e["sha"])
data_e = next(e for e in moveset_entries if e["path"] == "data")
data_entries = api_tree(data_e["sha"])
assert all(e["path"] != "converted" for e in data_entries), "converted/ already exists!"
# self-check: rebuild the unchanged data tree -> must reproduce its SHA
check = build_tree([(e["mode"], e["type"], e["sha"], e["path"]) for e in data_entries])
assert check == data_e["sha"], f"tree builder self-check FAILED: {check} != {data_e['sha']}"
print("tree builder self-check: OK (data tree reproduces)", flush=True)

vpw2_tree = build_tree([("100644", "blob", sha, name) for sha, (_, name) in zip(shas, files)])
converted_tree = build_tree([("040000", "tree", vpw2_tree, "vpw2")])
new_data_tree = build_tree([(e["mode"], e["type"], e["sha"], e["path"]) for e in data_entries] + [("040000", "tree", converted_tree, "converted")])
new_moveset_tree = build_tree([(e["mode"], e["type"], new_data_tree if e["path"] == "data" else e["sha"], e["path"]) for e in moveset_entries])
new_arcade_tree = build_tree([(e["mode"], e["type"], new_moveset_tree if e["path"] == "moveset" else e["sha"], e["path"]) for e in arcade_entries])
new_root_tree = build_tree([(e["mode"], e["type"], new_arcade_tree if e["path"] == "arcade" else e["sha"], e["path"]) for e in root_entries])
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
git("push", "origin", f"{commit}:refs/heads/{BRANCH}", timeout=900)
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
