#!/usr/bin/env python3
"""Resume KoC2 landing: branch disk-clear/lane-b-koc2-converted is on origin
(commit 59765ee932639c8f2cbc4f5776238a527ee55cd6). Create PR, verify files,
merge, verify on new main via per-level walk, delete local copies."""
import hashlib
import json
import os
import subprocess

WS = "/home/hatch/workspace"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/koc2"
BRANCH = "disk-clear/lane-b-koc2-converted"
COMMIT = "59765ee932639c8f2cbc4f5776238a527ee55cd6"
ENV = dict(os.environ)
ENV["GIT_CONFIG_COUNT"] = "1"
ENV["GIT_CONFIG_KEY_0"] = "credential.helper"
ENV["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"


def gh(path, method=None, data=None):
    cmd = GH + (["-X", method] if method else []) + [path]
    if data is not None:
        cmd += ["--input", "-"]
    r = subprocess.run(cmd, input=json.dumps(data) if data is not None else None,
                       capture_output=True, text=True, timeout=180, env=ENV)
    if r.returncode != 0:
        raise RuntimeError(f"gh {path} rc={r.returncode}: {r.stdout[:500]} {r.stderr[:500]}")
    return json.loads(r.stdout) if r.stdout.strip() else {}


def tree(sha):
    t = gh(f"repos/mhvnsnt/Bannon/git/trees/{sha}")
    assert not t.get("truncated"), f"tree {sha} truncated"
    return t["tree"]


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


files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        files.append((p, os.path.relpath(p, SRC)))
print(f"local files: {len(files)}", flush=True)
total = sum(os.path.getsize(p) for p, _ in files)
print(f"local bytes: {total}", flush=True)

br = gh(f"repos/mhvnsnt/Bannon/branches/{BRANCH}")
assert br["commit"]["sha"] == COMMIT, f"branch head {br['commit']['sha']} != {COMMIT}"
print(f"branch verified on origin @ {COMMIT}", flush=True)

existing = gh(f"repos/mhvnsnt/Bannon/pulls?head=mhvnsnt:{BRANCH}&state=open")
if existing:
    pr = existing[0]
    print(f"reusing existing PR #{pr['number']}: {pr['html_url']}", flush=True)
else:
    pr = gh("repos/mhvnsnt/Bannon/pulls", method="POST", data={
    "title": f"Lane B disk-clear: land koc2 converted clip bank ({len(files)} clips)",
    "head": BRANCH, "base": "main",
    "body": ("Disk-clear Lane B (Mars 2026-11-27 order): land the koc2 converted clip bank "
             "from `preview-clips/converted/koc2/` (KoC2 converter v1.2 wrapper) as "
             "`arcade/moveset/data/converted/koc2/`, beside the existing "
             "`arcade/moveset/data/previews/` bank and the VPW2 converted bank (PR #603).\n\n"
             f"- {len(files)} JSON clips, {total/1048576:.1f} MB total (no splitting needed).\n"
             "- Pure data, no code. Secret scan clean.\n"
             f"- Verified: every pushed blob SHA matches the local file; file count {len(files)}.\n"
             "- Local copies deleted after merge verification (see lane log).\n\n"
             "Follow-ups (not this PR): koc2-chained / koc2-phases sub-banks "
             "(~2.7 GB) land as separate tranches on the same path pattern."),
})
print(f"PR #{pr['number']}: {pr['html_url']} head={pr['head']['sha']}", flush=True)
assert pr["head"]["sha"] == COMMIT
# NOTE: PR files API caps at 3000 files, so verify via the branch tree instead
broottree = gh(f"repos/mhvnsnt/Bannon/git/commits/{COMMIT}")["tree"]["sha"]
broot = tree(broottree)
barcade = next(e["sha"] for e in broot if e["path"] == "arcade")
bmoveset = next(e["sha"] for e in tree(barcade) if e["path"] == "moveset")
bdata = next(e["sha"] for e in tree(bmoveset) if e["path"] == "data")
bconverted = next(e["sha"] for e in tree(bdata) if e["path"] == "converted")
bsub = next(e["sha"] for e in tree(bconverted) if e["path"] == "koc2")
bland = [e for e in tree(bsub) if e["type"] == "blob"]
print(f"branch-tree files: {len(bland)}", flush=True)
assert len(bland) == len(files), f"branch file count {len(bland)} != {len(files)}"
bbypath = {e["path"]: e["sha"] for e in bland}
bbad = [rel for p, rel in files if bbypath.get(rel) != blob_sha(p)]
assert not bbad, f"{len(bbad)} branch blob mismatches: {bbad[:5]}"
print("ALL BRANCH BLOB SHAS VERIFIED", flush=True)

m = gh(f"repos/mhvnsnt/Bannon/pulls/{pr['number']}/merge", method="PUT",
       data={"merge_method": "merge",
             "commit_title": f"Merge pull request #{pr['number']} from mhvnsnt/{BRANCH}"})
print(f"merge: {m}", flush=True)
assert m.get("merged") is True, f"merge failed: {m}"
merge_sha = m["sha"]
print(f"MERGED: {merge_sha}", flush=True)

new_head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"new main head: {new_head}", flush=True)
root = tree(new_head)
arcade = next(e["sha"] for e in root if e["path"] == "arcade")
moveset = next(e["sha"] for e in tree(arcade) if e["path"] == "moveset")
data = next(e["sha"] for e in tree(moveset) if e["path"] == "data")
converted = next(e["sha"] for e in tree(data) if e["path"] == "converted")
sub = next(e["sha"] for e in tree(converted) if e["path"] == "koc2")
landed = [e for e in tree(sub) if e["type"] == "blob"]
print(f"landed files on new main: {len(landed)}", flush=True)
assert len(landed) == len(files)
by_path = {e["path"]: e["sha"] for e in landed}
bad = []
for p, rel in files:
    if by_path.get(rel) != blob_sha(p):
        bad.append(rel)
assert not bad, f"{len(bad)} mismatches: {bad[:5]}"
print("ALL BLOB SHAS VERIFIED ON NEW MAIN", flush=True)

freed = 0
for p, _ in files:
    freed += os.path.getsize(p)
    os.remove(p)
print(f"DELETED local koc2: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_koc2_land.log", "w") as f:
    f.write(f"pr={pr['number']}\nmerge_sha={merge_sha}\nnew_head={new_head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
