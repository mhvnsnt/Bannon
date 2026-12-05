#!/usr/bin/env python3
"""Lane B verified delete: re-hash every candidate at delete time and remove
ONLY files whose current bytes hash to a blob SHA present in Bannon main
@ 31217914 (repo_tree.tsv). Skips symlinks and anything under .git/.
Also removes regenerable junk (venvs, __pycache__, *.pyc) — logged separately.
Writes delete_manifest.tsv (deleted) + delete_skipped.tsv (mismatches)."""
import hashlib
import os
import shutil

WS = "/home/hatch/workspace"
DIRS = ["bannon-working-game", "bannon-jericho-eras", "preview-clips",
        "bannon-newer-models-landing", "bannon-movement", "bannon-model-gap",
        "bannon-lod-animal", "bannon-crowd-arena-program", "bannon-era-fix"]
BASE = "/home/hatch/workspace/bannon-disk-clear"

repo_sha = set()
with open(f"{BASE}/repo_tree.tsv") as f:
    for line in f:
        sha, size, path = line.rstrip("\n").split("\t", 2)
        repo_sha.add(sha)


def git_blob_sha(p):
    size = os.path.getsize(p)
    h = hashlib.sha1()
    h.update(f"blob {size}\0".encode())
    with open(p, "rb") as f:
        while True:
            c = f.read(1 << 20)
            if not c:
                break
            h.update(c)
    return h.hexdigest(), size


candidates = {}  # rel -> expected sha (None = any repo sha ok)
with open(f"{BASE}/lane_b_triage.tsv") as f:
    for line in f:
        size, status, rel, repo = line.rstrip("\n").split("\t", 3)
        if status == "IN-REPO-SHA":
            candidates[rel] = None
with open(f"{BASE}/glb_inrepo.tsv") as f:
    for line in f:
        size, sha, rel, repo_path = line.rstrip("\n").split("\t", 3)
        candidates[rel] = sha
print(f"candidates: {len(candidates)}", flush=True)

deleted = open(f"{BASE}/delete_manifest.tsv", "w")
skipped = open(f"{BASE}/delete_skipped.tsv", "w")
n_del = 0
b_del = 0
n_skip = 0
for rel in sorted(candidates):
    p = os.path.join(WS, rel)
    if "/.git/" in rel or rel.startswith(".git"):
        skipped.write(f"GITDIR\t{rel}\n")
        n_skip += 1
        continue
    if os.path.islink(p) or not os.path.isfile(p):
        skipped.write(f"NOTREG\t{rel}\n")
        n_skip += 1
        continue
    try:
        sha, size = git_blob_sha(p)
    except OSError as e:
        skipped.write(f"READERR\t{rel}\t{e}\n")
        n_skip += 1
        continue
    if sha not in repo_sha:
        skipped.write(f"SHAMISMATCH\t{rel}\t{sha}\n")
        n_skip += 1
        continue
    try:
        os.remove(p)
    except OSError as e:
        skipped.write(f"RMERR\t{rel}\t{e}\n")
        n_skip += 1
        continue
    deleted.write(f"{size}\t{sha}\t{rel}\n")
    n_del += 1
    b_del += size
    if n_del % 1000 == 0:
        print(f"deleted {n_del} files, {b_del/1048576:.1f} MB", flush=True)
deleted.close()
skipped.close()
print(f"VERIFIED-DELETED: {n_del} files, {b_del} bytes ({b_del/1048576:.1f} MB)", flush=True)
print(f"SKIPPED: {n_skip}", flush=True)

# regenerable junk: venvs + __pycache__ + *.pyc
junk_bytes = 0
junk_n = 0
with open(f"{BASE}/delete_junk.tsv", "w") as jf:
    for d in DIRS:
        root = os.path.join(WS, d)
        for dirpath, dirnames, filenames in os.walk(root, topdown=True):
            # venvs: remove whole tree, do not descend
            if os.path.basename(dirpath) in (".venv", "venv") and "site-packages" in os.listdir(dirpath) if os.path.isdir(dirpath) else False:
                pass
            for fn in list(filenames):
                if fn.endswith(".pyc"):
                    p = os.path.join(dirpath, fn)
                    try:
                        sz = os.path.getsize(p)
                        os.remove(p)
                        jf.write(f"{sz}\tPYC\t{os.path.relpath(p, WS)}\n")
                        junk_bytes += sz
                        junk_n += 1
                    except OSError:
                        pass
            # __pycache__ dirs
            for dn in list(dirnames):
                if dn == "__pycache__":
                    p = os.path.join(dirpath, dn)
                    try:
                        total = sum(os.path.getsize(os.path.join(dp, f)) for dp, _, fs in os.walk(p) for f in fs)
                        shutil.rmtree(p)
                        jf.write(f"{total}\tPYCACHE\t{os.path.relpath(p, WS)}\n")
                        junk_bytes += total
                        junk_n += 1
                        dirnames.remove(dn)
                    except OSError:
                        pass
    # venv trees (top-level search)
    for d in DIRS:
        root = os.path.join(WS, d)
        for dirpath, dirnames, filenames in os.walk(root):
            if os.path.basename(dirpath) in ("venv", ".venv"):
                try:
                    total = sum(os.path.getsize(os.path.join(dp, f)) for dp, _, fs in os.walk(dirpath) for f in fs if not os.path.islink(os.path.join(dp, f)))
                    shutil.rmtree(dirpath)
                    jf.write(f"{total}\tVENV\t{os.path.relpath(dirpath, WS)}\n")
                    junk_bytes += total
                    junk_n += 1
                    dirnames[:] = []
                except OSError:
                    pass
print(f"JUNK-REMOVED: {junk_n} entries, {junk_bytes} bytes ({junk_bytes/1048576:.1f} MB)", flush=True)
