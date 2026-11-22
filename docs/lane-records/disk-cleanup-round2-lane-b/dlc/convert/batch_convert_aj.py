#!/usr/bin/env python3
"""Batch-convert retro AJ Styles (Chep '02-'23 pack, 2K23 .mdl) to Bannon GLBs.

Same pattern as wave 3e's batch_convert_wave3e.py, driven by an explicit job
list. Uses the FIXED converter from PR #264 (bannon-2k-skinning/converter):
ZYX Euler + pal guard + top-4 weight fix (parent redistribution) + BONE-
variant detection (33B records + 0xFFFF .mdl sentinel).

Jobs: 4 TNA-era attires. June '02 is the NEW DEFAULT for The Phenom
(AJ_STYLES) — the hunt list's true default (2002-2005 TNA AJ); the Sept
2025 NotJulian look drops to a later attire.
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-dlc-personas/convert")
EXT = os.path.expanduser(
    "~/workspace/bannon-dlc-personas/hunt/downloads/aj-2002/"
    "AJ Styles Pack '02-'23 by ChepClassic/2002-2006")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb.py")

# (slug, attire_key, label, attire_dir, source_tag)
JOBS = [
    ("aj_styles", "june_02", "AJ Styles (NWA-TNA June '02)",
     "01 NWA-TNA PPV June '02", "chep-pwm-free"),
    ("aj_styles", "nov_02", "AJ Styles (NWA-TNA Nov '02)",
     "03 NWA-TNA PPV Nov '02", "chep-pwm-free"),
    ("aj_styles", "unbreakable_05", "AJ Styles (Unbreakable '05)",
     "14 Unbreakable '05", "chep-pwm-free"),
    ("aj_styles", "bfg_05", "AJ Styles (Bound For Glory '05)",
     "15 Bound For Glory '05", "chep-pwm-free"),
]


def main():
    only = sys.argv[1] if len(sys.argv) > 1 else None
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Retro AJ Styles (Chep '02-'23 pack, 2K23 .mdl) — GLB "
                     "conversion manifest. Same schema as the wave-3c/3e index. "
                     "Source: Pro Wrestling Mods (free public file). Converted "
                     "with the FIXED converter (PR #264: ZYX + pal guard + "
                     "top-4 parent-redistribution + BONE-variant detection).",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for slug, key, label, adir, source in JOBS:
        if only and key != only:
            continue
        base = os.path.join(EXT, adir, "BaseModel", "baseModel.mdl")
        att = os.path.join(EXT, adir, "610_Default_Attire", "610_Attire.mdl")
        if not os.path.exists(base):
            index["failures"].append(f"{slug}/{key}: missing base {adir}")
            continue
        if not os.path.exists(att):
            index["failures"].append(f"{slug}/{key}: missing attire {adir}")
            continue
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, label, base, att],
            capture_output=True, text=True)
        if r.returncode != 0 or not os.path.exists(outpath):
            index["failures"].append(
                f"{slug}/{key}: converter failed: {r.stderr[-300:]}")
            print(f"FAIL {outname}: {r.stderr[-300:]}")
            continue
        meshes = verts = tris = 0
        for line in r.stdout.splitlines():
            if "meshes," in line and "verts" in line:
                try:
                    parts = line.split(":")[1].split(",")
                    meshes = int(parts[0].split()[0])
                    verts = int(parts[1].split()[0])
                    tris = int(parts[2].split()[0])
                except Exception:
                    pass
        nbytes = os.path.getsize(outpath)
        char = index["characters"].setdefault(
            slug, {"bakedfiles": [], "attires": {}, "source": source})
        char["attires"][key] = {
            "glb": f"assets/models/2k26/{slug}/{outname}",
            "meshes": meshes, "verts": verts, "tris": tris,
            "bytes": nbytes,
            "sources": [source],
            "files": [f"{adir}/BaseModel/baseModel.mdl",
                      f"{adir}/610_Default_Attire/610_Attire.mdl"],
        }
        total_glbs += 1
        total_bytes += nbytes
        print(f"OK {outname}: {meshes} meshes, {verts} verts, "
              f"{tris} tris, {nbytes} bytes", flush=True)
    index["_totals"] = {"characters": len(index["characters"]),
                        "glbs": total_glbs, "bytes": total_bytes}
    with open(os.path.join(OUT, "index.json"), "w") as f:
        json.dump(index, f, indent=1)
    print(f"\nDONE: {total_glbs} GLBs, {total_bytes} bytes, "
          f"{len(index['failures'])} failures")
    for fail in index["failures"]:
        print("FAIL:", fail)


if __name__ == "__main__":
    main()
