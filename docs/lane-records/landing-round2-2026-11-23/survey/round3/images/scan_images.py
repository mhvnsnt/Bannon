#!/usr/bin/env python3
"""Round-3 S2: scan ~/workspace for images/videos (read-only).
Excludes bannon-* workdirs (Bannon half), unreal-engine (Bannon-side),
own landing workdir, and regenerable junk dirs. Emits scan_all.tsv:
rel_path, size_bytes, topdir."""
import os

WS = os.path.expanduser("~/workspace")
HERE = os.path.dirname(os.path.abspath(__file__))
EXTS = {".png", ".jpg", ".jpeg", ".gif", ".webp", ".bmp", ".tif", ".tiff",
        ".svg", ".mp4", ".webm", ".mov", ".mkv", ".avi", ".m4v"}
SKIP_TOP = {"landing-round2-2026-11-23", "unreal-engine"}
SKIP_DIRS = {".git", "__pycache__", "node_modules", ".cache",
             ".chrome-profile", ".chrome-profile-pw", "egl-extract"}

rows = []
for top in sorted(os.listdir(WS)):
    if top.startswith("bannon-") or top in SKIP_TOP:
        continue
    base = os.path.join(WS, top)
    if not os.path.isdir(base):
        continue
    for root, subdirs, files in os.walk(base):
        subdirs[:] = [s for s in subdirs if s not in SKIP_DIRS
                      and not s.startswith(".chrome-profile")]
        for f in sorted(files):
            ext = os.path.splitext(f)[1].lower()
            if ext in EXTS:
                p = os.path.join(root, f)
                try:
                    size = os.path.getsize(p)
                except OSError:
                    continue
                rows.append((os.path.relpath(p, WS), size, top))

rows.sort()
with open(os.path.join(HERE, "scan_all.tsv"), "w") as fh:
    fh.write("rel_path\tsize_bytes\ttopdir\n")
    for r in rows:
        fh.write(f"{r[0]}\t{r[1]}\t{r[2]}\n")
from collections import defaultdict
agg = defaultdict(lambda: [0, 0])
for r in rows:
    agg[r[2]][0] += 1
    agg[r[2]][1] += r[1]
print(f"total images/videos: {len(rows)}  {sum(r[1] for r in rows)/1048576:.1f} MB")
for d in sorted(agg, key=lambda d: -agg[d][1]):
    print(f"{agg[d][0]:6d}  {agg[d][1]/1048576:9.1f} MB  {d}")
