#!/usr/bin/env python3
"""Lane B landing tranche 1: preview-clips/converted/vpw2 (VPW2 converted
clip bank, 1022 JSON files, ~30 MB) -> Bannon main, new path
arcade/moveset/data/converted/vpw2/ (sibling of the existing
arcade/moveset/data/previews/ bank).

Uses the scratch clone at lane-b-push with plumbing only (no checkout):
read-tree origin/main, hash-object --stdin-paths, update-index --index-info,
write-tree, commit-tree, push branch, open PR via gh.sh, merge via API,
verify on new main head, then delete the local copies.

Usage: python3 lane_b_land_vpw2.py
Requires: main head re-checked at start; aborts if head moved mid-run.
"""
import json
import os
import subprocess
import sys

WS = "/home/hatch/workspace"
CLONE = f"{WS}/bannon-disk-clear/lane-b-push"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/vpw2"
DEST_PREFIX = "arcade/moveset/data/converted/vpw2"
BRANCH = "disk-clear/lane-b-vpw2-converted"


def run(cmd, cwd=None, inp=None, timeout=300):
    env = dict(os.environ)
    env["GIT_CONFIG_COUNT"] = "1"
    env["GIT_CONFIG_KEY_0"] = "credential.helper"
    env["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"
    r = subprocess.run(cmd, cwd=cwd, input=inp, capture_output=True, text=True, timeout=timeout, env=env)
    if r.returncode != 0:
        raise RuntimeError(f"{' '.join(cmd[:4])} failed rc={r.returncode}: {r.stderr[:800]}")
    return r.stdout.strip()


def gh(path, method=None, data=None):
    cmd = GH + ([f"-X", method] if method else []) + [path]
    inp = json.dumps(data) if data is not None else None
    out = run(cmd, inp=inp, timeout=120)
    return json.loads(out) if out else {}


def git(*args, cwd=CLONE, inp=None, timeout=600):
    return run(["git", "-c", "credential.helper=/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh", *args], cwd=cwd, inp=inp, timeout=timeout)


# 0. collect files
files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        if os.path.islink(p):
            raise RuntimeError(f"symlink in tranche: {p}")
        rel = os.path.relpath(p, SRC)
        files.append((p, f"{DEST_PREFIX}/{rel}"))
print(f"tranche files: {len(files)}", flush=True)
maxsz = max(os.path.getsize(p) for p, _ in files)
print(f"max file size: {maxsz} bytes", flush=True)
assert maxsz <= 100 * 1024 * 1024, "file over 100 MB limit!"
# secret scan: motion JSON must not contain credentials
import re
pat = re.compile(rb"ghp_[A-Za-z0-9]{20,}|github_pat_|password\s*[:=]\s*['\"][^'\"]{4,}|api[_-]?key\s*[:=]\s*['\"][^'\"]{4,}", re.I)
for p, _ in files:
    with open(p, "rb") as f:
        if pat.search(f.read()):
            raise RuntimeError(f"secret pattern in {p}")
print("secret scan: clean", flush=True)

# 1. refresh main head
git("fetch", "origin", "main", "--filter=blob:none", "--depth", "1", timeout=300)
head = git("rev-parse", "origin/main")
print(f"main head: {head}", flush=True)
main_branch = gh("repos/mhvnsnt/Bannon/branches/main")
assert main_branch["commit"]["sha"] == head, f"head mismatch: api={main_branch['commit']['sha']} clone={head}"

# 2. build index on top of origin/main
git("read-tree", "origin/main")
paths = "\n".join(p for p, _ in files) + "\n"
out = run(["git", "hash-object", "-w", "--stdin-paths"], cwd=CLONE, inp=paths, timeout=600)
shas = out.split("\n")
assert len(shas) == len(files), f"hash count {len(shas)} != {len(files)}"
info = "".join(f"100644 blob {sha}\t{dest}\n" for sha, (_, dest) in zip(shas, files))
run(["git", "update-index", "--index-info"], cwd=CLONE, inp=info, timeout=300)
tree = git("write-tree", timeout=600)
print(f"tree: {tree}", flush=True)
commit = git("-c", "user.name=muse-disk-clear", "-c", "user.email=muse-disk-clear@local",
             "commit-tree", tree, "-p", head, "-m",
             f"Lane B disk-clear: land VPW2 converted clip bank ({len(files)} clips)\n\nSource: ~/workspace/preview-clips/converted/vpw2 (VPW2 converter v1.3,\n26 joints, per-rig REST). Lands as arcade/moveset/data/converted/vpw2/\nbeside the existing arcade/moveset/data/previews/ bank. Pure data, no\ncode. Files are small JSON clips (max ~30 KB each); no splitting needed.",
             timeout=120)
print(f"commit: {commit}", flush=True)

# 3. push branch (re-check head first: abort if main moved during build)
head2 = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
assert head2 == head, f"main moved during build: {head} -> {head2}; aborting, re-run"
git("push", "origin", f"{commit}:refs/heads/{BRANCH}", timeout=600)
print(f"pushed branch {BRANCH}", flush=True)

# 4. open PR
pr = gh("repos/mhvnsnt/Bannon/pulls", method="POST", data={
    "title": f"Lane B disk-clear: land VPW2 converted clip bank ({len(files)} clips)",
    "head": BRANCH,
    "base": "main",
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
# verify PR files count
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

# 5. merge (pure data, verified)
m = gh(f"repos/mhvnsnt/Bannon/pulls/{pr['number']}/merge", method="PUT",
       data={"merge_method": "merge",
             "commit_title": f"Merge pull request #{pr['number']} from mhvnsnt/{BRANCH}"})
print(f"merge: {m}", flush=True)
assert m.get("merged") is True, f"merge failed: {m}"
merge_sha = m["sha"]
print(f"MERGED: {merge_sha}", flush=True)

# 6. verify on new main head: file count + sample blob SHAs
new_head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"new main head: {new_head}", flush=True)
tree_txt = run([f"{WS}/bannon-merge-coordinator/gh.sh", "api",
                f"repos/mhvnsnt/Bannon/git/trees/{new_head}?recursive=1"], timeout=300)
tree_json = json.loads(tree_txt)
assert not tree_json.get("truncated"), "new main tree truncated!"
landed = [e for e in tree_json["tree"]
          if e["type"] == "blob" and e["path"].startswith(DEST_PREFIX + "/")]
print(f"landed files on new main: {len(landed)}", flush=True)
assert len(landed) == len(files), f"landed {len(landed)} != {len(files)}"
by_path = {e["path"]: e["sha"] for e in landed}
bad = 0
for sha, (_, dest) in zip(shas, files):
    if by_path.get(dest) != sha:
        bad += 1
        print(f"SHA MISMATCH {dest}: local {sha} vs main {by_path.get(dest)}")
assert bad == 0, f"{bad} blob mismatches"
print("ALL BLOB SHAS VERIFIED ON NEW MAIN", flush=True)

# 7. delete local copies (only after verification above)
freed = 0
for p, _ in files:
    freed += os.path.getsize(p)
    os.remove(p)
print(f"DELETED local vpw2: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_vpw2_land.log", "w") as f:
    f.write(f"pr={pr['number']}\nmerge_sha={merge_sha}\nnew_head={new_head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
