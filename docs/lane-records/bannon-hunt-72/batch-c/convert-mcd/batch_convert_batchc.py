#!/usr/bin/env python3
"""Batch-convert Batch C .mcd/.mdl mods to Bannon GLBs.

Wave-3h/Batch-A pattern (batch_convert_batcha.py): explicit job list, no
discovery. Converter: Batch A union fixed tools/mcd2glb.py (PR #264 ZYX +
pal guard + weight fix, PLUS wave-3h BONE-variant detection), used IN
PLACE, NOT modified, NOT copied.

Output: converted/<slug>_<attire>.glb + converted/index.json (wave-3h
schema). index "files" paths are relative to batch-c/extracted/ (the
texturer's EXTRACTED).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-c/convert-mcd")
EXT = os.path.expanduser("~/workspace/bannon-hunt-72/batch-c/extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.expanduser("~/workspace/bannon-pull-batch-a/tools/mcd2glb.py")

KUSH = "kushida/KUSHIDA_2K22"
KOM = "komander/Mod/Characters/930_Raul_Mendoza"
LIO = "lio_rush/950_Dolph_Ziggler_2009"
STAT = "statlander/299_Tamina_2019"
NANAO = "nanao/nanao_a0"
KEITH = "keith_lee/placeholder_127_a0"
DAN = "danielson/807_Humberto_Carillo_2019"

# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("marquis", "kushida_2k25", "Marquis (Kushida 2K25 port)",
     f"{KUSH}/BaseModel/baseModel.mcd",
     f"{KUSH}/926_Default_Attire/926_Attire.mcd",
     "kushida-2k25-rhaziel"),
    ("solaris_justice", "komander_2k23", "Solaris Justice (Komander 2K23)",
     f"{KOM}/BaseModel/baseModel.mdl",
     f"{KOM}/930_Default_Attire/930_Attire.mdl",
     "komander-2k23-jackcrimsoncaws"),
    ("brisk_cj", "lio_rush_2k22", "Brisk CJ (Lio Rush WK17 2K22)",
     f"{LIO}/BaseModel/baseModel.mdl",
     f"{LIO}/950_Default_Attire/950_Attire.mdl",
     "lio-rush-wk17-2k22-dwebb199"),
    ("cierra", "statlander_2k24", "Cierra (Kris Statlander '21 2K24)",
     f"{STAT}/BaseModel/baseModel.mdl",
     f"{STAT}/299_Default_Attire/299_Attire.mdl",
     "statlander-21-2k24-rahmanrefat16"),
    ("nexus_prime", "nanao_2k25", "Nexus Prime (Nanao Misaki 2K25)",
     f"{NANAO}/BaseModel/baseModel.mcd",
     f"{NANAO}/1597_alt_attire/1597_Attire.mcd",
     "nanao-misaki-2k25-crusp"),
    ("blue_p6", "keith_lee_2k24", "Blue P6 (Keith Lee AEW 2K24)",
     f"{KEITH}/BaseModel/BaseModel.mdl",
     f"{KEITH}/127_alt_attire/127_Attire.mdl",
     "keith-lee-aew-2k24-breezus"),
    ("cassian_thorne", "danielson_2k22", "Cassian Thorne (Bryan Danielson 2K22)",
     f"{DAN}/BaseModel/baseModel.mdl",
     f"{DAN}/807_Default_Attire/807_Attire.mdl",
     "danielson-2k22-joe"),
]


def main():
    only = set(sys.argv[1:]) if len(sys.argv) > 1 else None
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(os.path.join(WORK, "logs"), exist_ok=True)
    index = {"_doc": "Batch C .mcd/.mdl mods (hunt-72 lane) — GLB conversion "
                     "manifest. Same schema as the wave-2/3c/3g/3h index. "
                     "Converter: Batch A union tools/mcd2glb (PR #264 ZYX + "
                     "pal guard + weight fix + wave-3h BONE-variant "
                     "detection), raw UVs. 'files' are relative to "
                     "batch-c/extracted/.",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for (slug, key, label, base_rel, att_rel, source) in JOBS:
        if only and slug not in only:
            continue
        base = os.path.join(EXT, base_rel)
        att = os.path.join(EXT, att_rel)
        if not os.path.exists(base):
            index["failures"].append(f"{slug}/{key}: missing base {base_rel}")
            continue
        if not os.path.exists(att):
            index["failures"].append(f"{slug}/{key}: missing attire {att_rel}")
            continue
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, label, base, att],
            capture_output=True, text=True)
        logpath = os.path.join(WORK, "logs", f"convert_{slug}_{key}.log")
        with open(logpath, "w") as lf:
            lf.write(f"$ mcd2glb.py {outpath} {label!r} {base} {att}\n")
            lf.write(f"rc={r.returncode}\n--- stdout ---\n{r.stdout}"
                     f"--- stderr ---\n{r.stderr}")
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
            "files": [base_rel, att_rel],
            "real_files": [base_rel, att_rel],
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
