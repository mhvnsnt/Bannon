#!/usr/bin/env python3
"""Verify VPW2 landing on new main (PR #603, merge a18f7226) via per-level
tree walk (recursive tree API truncates on this repo), then delete locals."""
import hashlib
import json
import os
import subprocess

WS = "/home/hatch/workspace"
GH = [f"{WS}/bannon-merge-coordinator/gh.sh", "api"]
SRC = f"{WS}/preview-clips/converted/vpw2"
DEST_PREFIX = "arcade/moveset/data/converted/vpw2"
ENV = dict(os.environ)
ENV["GIT_CONFIG_COUNT"] = "1"
ENV["GIT_CONFIG_KEY_0"] = "credential.helper"
ENV["GIT_CONFIG_VALUE_0"] = "/home/hatch/workspace/bannon-merge-coordinator/gh-credential-helper.sh"


def gh(path):
    r = subprocess.run(GH + [path], capture_output=True, text=True, timeout=120, env=ENV)
    if r.returncode != 0:
        raise RuntimeError(f"gh {path} rc={r.returncode}: {r.stdout[:300]} {r.stderr[:300]}")
    return json.loads(r.stdout)


def tree(sha):
    t = gh(f"repos/mhvnsnt/Bannon/git/trees/{sha}")
    assert not t.get("truncated"), f"tree {sha} truncated"
    return t["tree"]


head = gh("repos/mhvnsnt/Bannon/branches/main")["commit"]["sha"]
print(f"main head: {head}", flush=True)
assert head == "a18f72268e33c7590ec15d8740163e3e4cec6afc", f"main moved: {head}"
root = tree(head)
arcade = next(e["sha"] for e in root if e["path"] == "arcade")
moveset = next(e["sha"] for e in tree(arcade) if e["path"] == "moveset")
data = next(e["sha"] for e in tree(moveset) if e["path"] == "data")
converted = next(e["sha"] for e in tree(data) if e["path"] == "converted")
vpw2 = next(e["sha"] for e in tree(converted) if e["path"] == "vpw2")
landed = [e for e in tree(vpw2) if e["type"] == "blob"]
print(f"landed files on main: {len(landed)}", flush=True)

files = []
for dirpath, _, fns in os.walk(SRC):
    for fn in sorted(fns):
        p = os.path.join(dirpath, fn)
        files.append((p, os.path.relpath(p, SRC)))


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


assert len(landed) == len(files), f"count {len(landed)} != {len(files)}"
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
print(f"DELETED local vpw2: {len(files)} files, {freed} bytes", flush=True)
with open(f"{WS}/bannon-disk-clear/lane_b_vpw2_land.log", "w") as f:
    f.write("pr=603\nmerge_sha=a18f72268e33c7590ec15d8740163e3e4cec6afc\n"
            f"new_head={head}\nfiles={len(files)}\nfreed_bytes={freed}\n")
print("DONE", flush=True)
