#!/usr/bin/env python3
"""Classify lane-A local files by git-blob SHA against CURRENT origin trees.
Writes lane-a-classify.tsv: status\tsize\tsha\tpath
status: IN-BANNON | IN-WWE-ONLY | IN-NEITHER
Also prints per-dir summary."""
import hashlib, os

HOME = os.path.expanduser("~")
WORK = os.path.join(HOME, "workspace")
OUT = os.path.join(HOME, "workspace/bannon-disk-clear/lane-a")
DIRS = ["joemashups-pull", "bannon-full-2k26-pull", "2k26-preextracted-hunt",
        "bannon-dlc-personas", "bannon-hunt-72", "bannon-nxt-hunt"]

def load_blobset(path):
    s = set()
    with open(path) as f:
        for line in f:
            sha = line.split("\t", 1)[0]
            s.add(sha)
    return s

bannon = load_blobset(os.path.join(OUT, "Bannon-tree.tsv"))
wwe = load_blobset(os.path.join(OUT, "WWE-2k-repo-tree.tsv"))
print(f"blob sets: Bannon {len(bannon)}, WWE {len(wwe)}")

def blob_sha(path, size):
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
errors = []
for d in DIRS:
    base = os.path.join(WORK, d)
    n = 0
    for root, subdirs, files in os.walk(base):
        subdirs.sort()
        for fn in sorted(files):
            p = os.path.join(root, fn)
            rel = os.path.relpath(p, WORK)
            try:
                if os.path.islink(p):
                    errors.append(f"SYMLINK {rel}")
                    continue
                size = os.path.getsize(p)
                sha = blob_sha(p, size)
            except Exception as e:
                errors.append(f"ERROR {rel}: {e}")
                continue
            if sha in bannon:
                st = "IN-BANNON"
            elif sha in wwe:
                st = "IN-WWE-ONLY"
            else:
                st = "IN-NEITHER"
            rows.append((st, size, sha, rel))
            n += 1
    print(f"{d}: {n} files hashed", flush=True)

with open(os.path.join(OUT, "lane-a-classify.tsv"), "w") as f:
    for st, size, sha, rel in rows:
        f.write(f"{st}\t{size}\t{sha}\t{rel}\n")
with open(os.path.join(OUT, "lane-a-classify-errors.txt"), "w") as f:
    f.write("\n".join(errors) + "\n")

from collections import defaultdict
tot = defaultdict(lambda: [0, 0])
for st, size, sha, rel in rows:
    d = rel.split("/")[0]
    tot[(d, st)][0] += 1
    tot[(d, st)][1] += size
print(f"\n{'dir':<28} {'status':<12} {'files':>7} {'bytes':>15}")
for d in DIRS:
    for st in ["IN-BANNON", "IN-WWE-ONLY", "IN-NEITHER"]:
        n, b = tot[(d, st)]
        print(f"{d:<28} {st:<12} {n:>7} {b:>15}  ({b/1e9:.2f} GB)")
print(f"errors/symlinks: {len(errors)}")
