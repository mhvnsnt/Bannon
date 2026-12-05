#!/usr/bin/env python3
"""G4 (VPW2 renders) batch builder.

Reads the creator survey manifest, selects G4 rows (dest under
moveset-creator/vpw2-renders/, status missing), validates every local file
(exists, size, sha256), computes git blob SHAs, checks each dest against the
FRESH moveset-creator tree on muse/wrestling-arcade (expect: vpw2-renders/
absent entirely; same-blob -> skip; differs -> exclude + flag), and writes
api_push.py batch TSVs (<=500 files, <=25 MB, grouped by leaf dir so each
batch touches few subtrees) + gitshas.json.
"""
import csv
import hashlib
import json
import os
import sys

WS = os.path.expanduser("~/workspace")
ROOT = os.path.join(WS, "landing-round2-2026-11-23")
SURVEY = os.path.join(ROOT, "survey/creator")
WORK = os.path.join(ROOT, "lane-vpw2")
BATCH = os.path.join(WORK, "batches")
os.makedirs(BATCH, exist_ok=True)

rows = list(csv.DictReader(open(os.path.join(SURVEY, "manifest.tsv")),
                           delimiter="\t"))
print(f"manifest rows: {len(rows)}")

fresh = json.load(open(os.path.join(WORK, "fresh_mc_tree.json")))
tree = fresh["files"]
print(f"fresh tree head {fresh['head'][:10]}, {len(tree)} blobs")
vpw2_in_repo = [p for p in tree if p.startswith("moveset-creator/vpw2-renders/")]
print(f"vpw2-renders/ files already in repo: {len(vpw2_in_repo)}")

g4 = [r for r in rows
      if r["repo_destination"].startswith("moveset-creator/vpw2-renders/")
      and r["status"] == "missing"]
print(f"G4 rows missing: {len(g4)}")


def blob_sha_of(path):
    size = os.path.getsize(path)
    h256 = hashlib.sha256()
    h1 = hashlib.sha1()
    h1.update(b"blob %d\0" % size)
    with open(path, "rb") as fh:
        for c in iter(lambda: fh.read(1 << 20), b""):
            h256.update(c)
            h1.update(c)
    return size, h256.hexdigest(), h1.hexdigest()


gitshas = {}
problems = []
skipped_same = []
excluded_differs = []
files = []
seen = set()
for r in g4:
    local, size, sha256, dest = (r["local_path"], int(r["size_bytes"]),
                                 r["sha256"], r["repo_destination"])
    if dest in seen:
        problems.append(f"DUP DEST {dest} <- {local}")
        continue
    seen.add(dest)
    p = os.path.join(WS, local)
    if not os.path.isfile(p):
        problems.append(f"MISSING LOCAL {local}")
        continue
    got_size, got_sha256, blob = blob_sha_of(p)
    if got_size != size:
        problems.append(f"SIZE CHANGED {local}: manifest {size} disk {got_size}")
    if got_sha256 != sha256:
        problems.append(f"SHA256 MISMATCH {local}")
    if dest in tree:
        if tree[dest] == blob:
            skipped_same.append(dest)
        else:
            excluded_differs.append(dest)
        continue
    gitshas[dest] = blob
    files.append((local, dest, got_size))

if problems:
    print("PROBLEMS:")
    for p in problems:
        print("  " + p)
    sys.exit(1)
print("validation: all local files exist, sizes + sha256 match, no dup dests")
print(f"skipped (already in repo, identical): {len(skipped_same)}")
for s in skipped_same:
    print("  SKIP", s)
print(f"excluded (repo blob differs): {len(excluded_differs)}")
for s in excluded_differs:
    print("  EXCLUDE", s)


def leaf_dir(dest):
    # moveset-creator/vpw2-renders/<top>/<leaf>/... -> <top>/<leaf> (or <top>)
    parts = dest.split("/")
    return "/".join(parts[2:4]) if len(parts) > 4 else parts[2]


# Batch grouping: keep each batch inside as few leaf dirs as possible.
# Order groups by size desc so big flat dirs get clean batches.
groups = {}
for fl in files:
    groups.setdefault(leaf_dir(fl[1]), []).append(fl)

MAX_FILES = 500
MAX_BYTES = 25 * 1048576

batches = []  # (name, [files])
# First pass: big groups (>= 250 files) get their own chunked batches.
small = []
for name in sorted(groups, key=lambda g: -len(groups[g])):
    g = sorted(groups[name], key=lambda x: x[1])
    if len(g) >= 250:
        cur, cur_bytes = [], 0
        idx = 1
        for fl in g:
            if cur and (len(cur) >= MAX_FILES or cur_bytes + fl[2] > MAX_BYTES):
                batches.append((f"{name.replace('/', '-')}-{idx:02d}", cur))
                idx += 1
                cur, cur_bytes = [], 0
            cur.append(fl)
            cur_bytes += fl[2]
        if cur:
            batches.append((f"{name.replace('/', '-')}-{idx:02d}", cur))
    else:
        small.extend(g)
# Second pass: pack small groups together (still <= 500 files / 25 MB).
small.sort(key=lambda x: x[1])
cur, cur_bytes = [], 0
idx = 1
for fl in small:
    if cur and (len(cur) >= MAX_FILES or cur_bytes + fl[2] > MAX_BYTES):
        batches.append((f"small-{idx:02d}", cur))
        idx += 1
        cur, cur_bytes = [], 0
    cur.append(fl)
    cur_bytes += fl[2]
if cur:
    batches.append((f"small-{idx:02d}", cur))

# Stable ordering: alphabetical by batch name, but keep work/png (75 MB)
# and tools last-ish is unnecessary; alphabetical is fine and deterministic.
batches.sort(key=lambda b: b[0])
made = []
for i, (name, chunk_files) in enumerate(batches, 1):
    path = os.path.join(BATCH, f"b{i:02d}-{name}.tsv")
    total = sum(s for _, _, s in chunk_files)
    with open(path, "w") as f:
        for src, dest, size in chunk_files:
            f.write(f"{src}\t{dest}\t{size}\n")
    print(f"{os.path.basename(path)}: {len(chunk_files)} files, "
          f"{total / 1048576:.1f} MB")
    made.append(path)

with open(os.path.join(WORK, "gitshas.json"), "w") as f:
    json.dump(gitshas, f, indent=0, sort_keys=True)
print(f"\ngitshas.json: {len(gitshas)} entries")
print(f"G4 total: {len(files)} files, "
      f"{sum(s for _, _, s in files) / 1048576:.1f} MB, {len(made)} batches")
json.dump(made, open(os.path.join(WORK, "batches.json"), "w"), indent=1)
print("batches.json written")
