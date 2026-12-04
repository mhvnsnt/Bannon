#!/usr/bin/env python3
"""Batch-convert Batch A .mcd/.mdl mods to Bannon GLBs (convert-mcd lane).

Wave-3h pattern (batch_convert_wave3h.py): explicit job list, no discovery.
Converter: parent's union fixed tools/mcd2glb.py (PR #264 ZYX + pal guard +
weight fix, PLUS wave-3h BONE-variant detection). NOT modified.

Output: converted/<slug>_<attire>.glb + converted/index.json (wave-3h schema).
index "files" paths are relative to convert-mcd/extracted/ — a symlink layout
where the three D'Lo attires get SEPARATE mod roots (dlo_fl / dlo_jd /
dlo_nwo) so the texturer's mod-root fallback can't cross-pick textures
(wave-3g Titus lesson). "real_files" holds the true paths under the parent's
extracted/ for the wiring lane.
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-pull-batch-a/convert-mcd")
PARENT = os.path.expanduser("~/workspace/bannon-pull-batch-a")
EXT = os.path.join(PARENT, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(PARENT, "tools", "mcd2glb.py")

V98 = "vince98/Vince McMahon 1998 tank top"
VSUIT = "vince_suit/Vince McMahon suit"
VANN = ("vince_announcer/Vince McMahon 1980s by Jeb and Artistic Soul"
        "/1454_Wade_Barrett_Announcer")
DLO = "dlo/D'lo Brown Attires"
SYXX = "syxx2k25/459_Syxx"
CHR = "christian/349_Edge_2006"

# (slug, attire_key, label, base_rel, attire_rel, split_base_rel,
#  split_attire_rel, source_tag)
JOBS = [
    ("vince_m", "1998", "Vince McMahon 1998 (tank top)",
     f"{V98}/BaseModel/baseModel.mcd",
     f"{V98}/173_Alt_Attire/173_Attire.mcd",
     f"{V98}/BaseModel/baseModel.mcd",
     f"{V98}/173_Alt_Attire/173_Attire.mcd",
     "jeb-2k26-vince98"),
    ("vince_m", "1998_suit", "Vince McMahon 1998 (suit)",
     f"{VSUIT}/BaseModel/baseModel.mcd",
     f"{VSUIT}/173_Alt_Attire/173_Attire.mcd",
     f"{VSUIT}/BaseModel/baseModel.mcd",
     f"{VSUIT}/173_Alt_Attire/173_Attire.mcd",
     "jeb-2k26-vincesuit"),
    ("vince_m", "1980s_announcer", "Vince McMahon 1980s announcer",
     f"{VANN}/BaseModel/baseModel.mcd",
     f"{VANN}/Announcer_Attire/1454_Attire.mcd",
     f"{VANN}/BaseModel/baseModel.mcd",
     f"{VANN}/Announcer_Attire/1454_Attire.mcd",
     "jeb-artistic-soul-2k26-vince80s"),
    ("captain_unity", "fully_loaded", "Captain Unity (Fully Loaded 98)",
     f"{DLO}/Fully Loaded 98/1328_DLo_Brown/BaseModel/baseModel.mcd",
     f"{DLO}/Fully Loaded 98/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo_fl/1328_DLo_Brown/BaseModel/baseModel.mcd",
     "dlo_fl/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo-2k26-fully-loaded-98"),
    ("captain_unity", "judgement_day", "Captain Unity (Judgement Day 98)",
     f"{DLO}/Judgement Day '98/1328_DLo_Brown/BaseModel/baseModel.mcd",
     f"{DLO}/Judgement Day '98/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo_jd/1328_DLo_Brown/BaseModel/baseModel.mcd",
     "dlo_jd/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo-2k26-judgement-day-98"),
    ("captain_unity", "no_way_out", "Captain Unity (No Way Out 98)",
     f"{DLO}/No Way Out '98/1328_DLo_Brown/BaseModel/baseModel.mcd",
     f"{DLO}/No Way Out '98/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo_nwo/1328_DLo_Brown/BaseModel/baseModel.mcd",
     "dlo_nwo/1328_DLo_Brown/1328_Default_Attire/1328_Attire.mcd",
     "dlo-2k26-no-way-out-98"),
    ("x_kid", "syxx_2k25", "X-Kid (Syxx 2K25)",
     f"{SYXX}/BaseModel/baseModel.mcd",
     f"{SYXX}/459_Default_Attire/459_Attire.mcd",
     f"{SYXX}/BaseModel/baseModel.mcd",
     f"{SYXX}/459_Default_Attire/459_Attire.mcd",
     "syxx-2k25"),
    ("crux", "christian_2k22", "Crux (Christian 2K22)",
     f"{CHR}/BaseModel/baseModel.mdl",
     f"{CHR}/349_Default_Attire/349_Attire.mdl",
     f"{CHR}/BaseModel/baseModel.mdl",
     f"{CHR}/349_Default_Attire/349_Attire.mdl",
     "christian-2k22-mdl"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Batch A .mcd/.mdl mods (convert-mcd lane) — GLB "
                     "conversion manifest. Same schema as the wave-2/3c/3g/3h "
                     "index. Converter: parent union tools/mcd2glb (PR #264 "
                     "ZYX + pal guard + weight fix + wave-3h BONE-variant "
                     "detection), raw UVs. 'files' are relative to "
                     "convert-mcd/extracted/ (D'Lo split into dlo_fl/dlo_jd/"
                     "dlo_nwo roots — Titus lesson); 'real_files' are the "
                     "true paths under bannon-pull-batch-a/extracted/.",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for (slug, key, label, base_rel, att_rel, sbase_rel, satt_rel,
         source) in JOBS:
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
            "files": [sbase_rel, satt_rel],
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
