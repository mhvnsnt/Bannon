#!/usr/bin/env python3
"""G3 re-batch: consolidate the over-split g3 batches from build_batches.py
(~30 one-file root batches) into topical batches (<=150 files, <=30 MB),
merging all small dirs + root files into one misc batch; generate the G5
Drive manifest (973 DRIVE rows) and add it to the misc batch; update
batches.json + gitshas.json."""
import csv
import hashlib
import json
import os

WS = os.path.expanduser("~/workspace")
ROOT = os.path.join(WS, "landing-round2-2026-11-23")
SURVEY = os.path.join(ROOT, "survey/creator")
WORK = os.path.join(ROOT, "lane-creator")
BATCH = os.path.join(WORK, "batches")

# --- generate G5 Drive manifest from survey DRIVE rows ---
rows = list(csv.DictReader(open(os.path.join(SURVEY, "manifest.tsv")),
                           delimiter="\t"))
drive = [r for r in rows if r["repo_destination"] == "DRIVE"]
print(f"DRIVE rows: {len(drive)}")
assert len(drive) == 973, len(drive)
total = sum(int(r["size_bytes"]) for r in drive)
print(f"DRIVE total: {total / 1048576:.1f} MB")
man_path = os.path.join(WORK, "generated-drive-manifest.tsv")
with open(man_path, "w") as f:
    f.write("# KoC2 bulk Drive manifest (G5)\n")
    f.write("# Source: ~/workspace/creator-koc2-renders/ (renders/ 764 PNGs + obj/ 155 OBJs + elf/SLPM_656.02)\n")
    f.write("# The binaries live on the 5TB Google Drive (marquiswhitacre@gmail.com); this manifest is the repo record.\n")
    f.write("# renders/ + obj/ are regenerable from the landed glb/ + mdl/ + build_pose_render*.py + assemble_all.py\n")
    f.write("# (which import koc2_mdl_parse — landed by PR #491 at docs/evidence/nakamura-sbs/work/koc2-model/koc2_mdl_parse.py).\n")
    f.write("# The Drive UPLOAD itself is a separate job; this file only records what belongs there.\n")
    f.write("# Generated 2026-11-23 by landing lane L3 (round 2) from survey manifest sha256 values.\n")
    f.write("relative_path\tsize_bytes\tsha256\n")
    for r in sorted(drive, key=lambda r: r["local_path"]):
        rel = r["local_path"]
        assert rel.startswith("creator-koc2-renders/")
        rel = rel[len("creator-koc2-renders/"):]
        f.write(f"{rel}\t{r['size_bytes']}\t{r['sha256']}\n")
print(f"wrote {man_path}")

# --- load existing g3 batch rows ---
batches = json.load(open(os.path.join(WORK, "batches.json")))
g3_old = batches["g3"]
files = []
for b in g3_old:
    for line in open(b):
        src, dest, size = line.rstrip("\n").split("\t")
        files.append((src, dest, int(size)))
print(f"g3 files from old batches: {len(files)}")
assert len(files) == 2945, len(files)
# remove old g3 batch files
for b in g3_old:
    os.remove(b)

# --- regroup ---
BIG = {"glb", "glb_fullcolor", "glb_tex", "mdl", "tex", "headshots",
       "headshots_color", "portraits", "portraits_color"}


def group(fl):
    parts = fl[1].split("/")
    top = parts[2] if len(parts) > 2 else "root"
    return top if top in BIG else "misc"


groups = {}
for fl in files:
    groups.setdefault(group(fl), []).append(fl)
# add the generated manifest to misc (absolute src path)
man_size = os.path.getsize(man_path)
groups["misc"].append((man_path, "moveset-creator/koc2-renders/DRIVE-MANIFEST.tsv",
                       man_size))
for k in sorted(groups):
    print(f"group {k}: {len(groups[k])} files, "
          f"{sum(s for _, _, s in groups[k]) / 1048576:.1f} MB")


def chunk(name, fls):
    made = []
    cur, cur_bytes = [], 0
    idx = 1

    def flush(cf, n):
        path = os.path.join(BATCH, f"{name}{'-' + str(n) if n else ''}.tsv")
        with open(path, "w") as f:
            for src, dest, size in cf:
                f.write(f"{src}\t{dest}\t{size}\n")
        print(f"{os.path.basename(path)}: {len(cf)} files, "
              f"{sum(s for _, _, s in cf) / 1048576:.1f} MB")
        made.append(path)

    for fl in fls:
        if cur and (len(cur) >= 150 or cur_bytes + fl[2] > 30 * 1048576):
            flush(cur, idx)
            idx += 1
            cur, cur_bytes = [], 0
        cur.append(fl)
        cur_bytes += fl[2]
    if cur:
        flush(cur, idx if idx > 1 else 0)
    return made


new_batches = []
for name in sorted(groups):
    new_batches.extend(chunk("g3-" + name, sorted(groups[name], key=lambda x: x[1])))
batches["g3"] = new_batches
json.dump(batches, open(os.path.join(WORK, "batches.json"), "w"), indent=1)

# --- add manifest blob sha to gitshas.json ---
h1 = hashlib.sha1()
h1.update(b"blob %d\0" % man_size)
with open(man_path, "rb") as fh:
    for c in iter(lambda: fh.read(1 << 20), b""):
        h1.update(c)
gitshas = json.load(open(os.path.join(WORK, "gitshas.json")))
gitshas["moveset-creator/koc2-renders/DRIVE-MANIFEST.tsv"] = h1.hexdigest()
json.dump(gitshas, open(os.path.join(WORK, "gitshas.json"), "w"), indent=0,
          sort_keys=True)
print(f"g3 re-batched: {len(new_batches)} batches, "
      f"{len(files) + 1} files incl. DRIVE-MANIFEST.tsv")
