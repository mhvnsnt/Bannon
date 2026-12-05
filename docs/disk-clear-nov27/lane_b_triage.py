#!/usr/bin/env python3
"""Lane B triage: match local files in the 9 Lane-B dirs against Bannon main
tree (repo_tree.tsv, head 31217914) by (basename,size), then confirm by git
blob SHA1 for candidates. Writes lane_b_triage.tsv + lane_b_summary.txt."""
import hashlib
import os
import sys

REPO_TREE = "/home/hatch/workspace/bannon-disk-clear/repo_tree.tsv"
DIRS = ["bannon-working-game", "bannon-jericho-eras", "preview-clips",
        "bannon-newer-models-landing", "bannon-movement", "bannon-model-gap",
        "bannon-lod-animal", "bannon-crowd-arena-program", "bannon-era-fix"]
WS = "/home/hatch/workspace"
OUT = "/home/hatch/workspace/bannon-disk-clear/lane_b_triage.tsv"
SUM = "/home/hatch/workspace/bannon-disk-clear/lane_b_summary.txt"

# repo indexes
by_name_size = {}   # (basename, size) -> [paths]
by_sha = {}         # sha -> [paths]
with open(REPO_TREE) as f:
    for line in f:
        sha, size, path = line.rstrip("\n").split("\t", 2)
        size = int(size)
        by_name_size.setdefault((os.path.basename(path), size), []).append(path)
        by_sha.setdefault(sha, []).append(path)
print(f"repo: {len(by_sha)} shas, {len(by_name_size)} name+size keys", flush=True)


def git_blob_sha(path, size):
    h = hashlib.sha1()
    h.update(f"blob {size}\0".encode())
    with open(path, "rb") as f:
        while True:
            chunk = f.read(1 << 20)
            if not chunk:
                break
            h.update(chunk)
    return h.hexdigest()


rows = []
for d in DIRS:
    root = os.path.join(WS, d)
    n = 0
    for dirpath, dirnames, filenames in os.walk(root):
        for fn in filenames:
            p = os.path.join(dirpath, fn)
            try:
                size = os.path.getsize(p)
            except OSError:
                continue
            n += 1
            rel = os.path.relpath(p, WS)
            key = (fn, size)
            cand = by_name_size.get(key)
            status = "new"
            repo_path = ""
            if cand:
                # confirm by blob sha
                try:
                    sha = git_blob_sha(p, size)
                except OSError:
                    sha = ""
                if sha and sha in by_sha:
                    status = "IN-REPO-SHA"
                    repo_path = ";".join(by_sha[sha][:3])
                else:
                    status = "name-size-match-only"
                    repo_path = ";".join(cand[:3])
            rows.append((rel, size, status, repo_path))
    print(f"walked {d}: {n} files", flush=True)

with open(OUT, "w") as f:
    for rel, size, status, repo_path in rows:
        f.write(f"{size}\t{status}\t{rel}\t{repo_path}\n")

# summary per dir + status
from collections import defaultdict
agg = defaultdict(lambda: [0, 0])
for rel, size, status, _ in rows:
    top = rel.split("/")[0]
    agg[(top, status)][0] += 1
    agg[(top, status)][1] += size
with open(SUM, "w") as f:
    f.write("Lane B triage vs Bannon main @ 31217914 (repo_tree.tsv, 118691 blobs)\n")
    for top in DIRS:
        tot_n = sum(v[0] for (t, s), v in agg.items() if t == top)
        tot_b = sum(v[1] for (t, s), v in agg.items() if t == top)
        f.write(f"\n== {top}: {tot_n} files, {tot_b} KB\n")
        for (t, s), v in sorted(agg.items()):
            if t == top:
                f.write(f"   {s}: {v[0]} files, {v[1]} KB\n")
print("done", flush=True)
