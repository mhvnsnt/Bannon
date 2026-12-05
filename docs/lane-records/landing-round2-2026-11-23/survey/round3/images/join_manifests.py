#!/usr/bin/env python3
"""Join scan_all.tsv against round-2 manifests (S1-S4). Read-only."""
import csv, os
from collections import Counter, defaultdict

SURV = os.path.expanduser("~/workspace/landing-round2-2026-11-23/survey")
HERE = os.path.dirname(os.path.abspath(__file__))

# (file, status_col_index, dest_col_index) — 0-based, after header
MANIFESTS = [
    ("creator/manifest.tsv", 4, 3),        # local_path,size,sha256,dest,status,notes
    ("gallery-anim/manifest.tsv", 4, 3),   # local_path,size,sha256,dest,status,note
    ("games/manifest.tsv", 3, 5),          # local_path,size,sha256,status,action,dest,notes
    ("hunts-docs/manifest.tsv", 4, 3),     # local_path,size,sha256,dest,status,note
]
covered = {}  # path -> (survey, status, dest)
for fn, scol, dcol in MANIFESTS:
    name = fn.split("/")[0]
    with open(os.path.join(SURV, fn), newline="") as fh:
        r = csv.reader(fh, delimiter="\t")
        header = next(r)
        for row in r:
            if not row or row[0].startswith("(repo-only)") or row[0] == "—":
                continue
            p = row[0]
            status = row[scol] if len(row) > scol else ""
            dest = row[dcol] if len(row) > dcol else ""
            # first survey wins (S1 before S2 etc.); keep all in note if dup
            if p not in covered:
                covered[p] = (name, status, dest)
print(f"manifest-covered local paths: {len(covered)}")

scan = []
with open(os.path.join(HERE, "scan_all.tsv")) as fh:
    r = csv.reader(fh, delimiter="\t")
    next(r)
    for row in r:
        scan.append((row[0], int(row[1]), row[2]))

inman = Counter()
new = []
for p, size, top in scan:
    if p in covered:
        s, st, d = covered[p]
        inman[(s, st)] += 1
    else:
        new.append((p, size, top))

print("\nIN-MANIFEST images by (survey, status):")
for k in sorted(inman):
    print(f"  {k}: {inman[k]}")
print(f"\nNOT in any round-2 manifest: {len(new)} files, {sum(s for _, s, _ in new)/1048576:.1f} MB")

agg = defaultdict(lambda: [0, 0])
for p, size, top in new:
    agg[top][0] += 1
    agg[top][1] += size
print("\nNew (unmanifested) by topdir:")
for d in sorted(agg, key=lambda d: -agg[d][1]):
    print(f"{agg[d][0]:6d}  {agg[d][1]/1048576:9.1f} MB  {d}")

with open(os.path.join(HERE, "new_images.tsv"), "w") as fh:
    fh.write("rel_path\tsize_bytes\ttopdir\n")
    for p, size, top in sorted(new):
        fh.write(f"{p}\t{size}\t{top}\n")
print("\nwrote new_images.tsv")
