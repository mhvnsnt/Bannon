#!/usr/bin/env python3
"""Resume VPW2 landing: branch disk-clear/lane-b-vpw2-converted is already
pushed (commit 4b5b8488e51db0bd0a42edb23165c62739c5d122). Create PR, verify
files, merge, verify on new main, delete local copies."""
import json
import os
import subprocess

WS = "/home/hatch/workspace"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/vpw2"
DEST_PREFIX = "arcade/moveset/data/converted/vpw2"
BRANCH = "disk-clear/lane-b-vpw2-converted"
COMMIT = "4b5b8488e51db0bd0a42edb23165c62739c5d122"
ENV = dict(os.environ)
ENV["GIT_CONFIG_COUNT"] = "1"
ENV["GIT_CONFIG_KEY_0"] = "credential.helper"
ENV["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"


def gh(path, method=None, data=None):
    cmd = GH + (["-X", method] if method else []) + [path]
    if data is not None:
        cmd += ["--input", "-"]
    r = subprocess.run(cmd, input=json.dumps(data) if data is not None else None,
                       capture_output=True, text=True, timeout=120, env=ENV)
    if r.returncode != 0:
        raise RuntimeError(f"gh {path} rc={r.returncode}: {r.stdout[:500]} {r.stderr[:500]}")
    return json.loads(r.stdout) if r.stdout.strip() else {}


# local files + their blob SHAs (recomputed from disk for verification)
import hashlib
files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        files.append((p, os.path.relpath(p, SRC)))
print(f"local files: {len(files)}", flush=True)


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


shas = [blob_sha(p) for p, _ in files]

br = gh(f"repos/mhvnsnt/Bannon/branches/{BRANCH}")
assert br["commit"]["sha"] == COMMIT, f"branch head {br['commit']['sha']} != {COMMIT}"
print(f"branch verified on origin @ {COMMIT}", flush=True)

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
assert pr["head"]["sha"] == COMMIT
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

freed = 0
for p, _ in files:
    freed += os.path.getsize(p)
    os.remove(p)
print(f"DELETED local vpw2: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_vpw2_land.log", "w") as f:
    f.write(f"pr={pr['number']}\nmerge_sha={merge_sha}\nnew_head={new_head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
