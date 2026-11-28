#!/usr/bin/env python3
"""Batch-convert wave-3b mods (Hunt B/D remainder) to Bannon GLBs.

Same pattern as the wave-2 lane's batch_convert_wave2.py, driven by an
explicit job list (no discovery — each attire's base + attire .mcd/.mdl
are named exactly). Uses the FIXED mcd2glb.py fetched from PR #215's
branch (muse/wave2-models): raw UVs (no V-flip) + section-aware
_parse_lods (PR #213) + .mdl (2K15-2K24) support.

Ospreay FKR (2K19 .pac) is NOT here — it goes through the YOBJ
pipeline (tools/yobj2glb/) in a separate step.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("/home/hatch/workspace/bannon-full-2k26-pull/reconvert-waves/wave3b")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "mcd2glb.py")  # FIXED converter (ZYX Euler + vector-strip, PR #330)

CHYNA = "CHYNA_SUMMERSLAM_2000_by_DivaDash/Chyna Summerslam 2000/Mod/839_Chyna_2000"
PENTA25 = "PENTAGON_JR_by_thirteen/PENTAGON JR by thirteen/2K25/1351_PentagonJr"
PENTA26 = "PENTAGON_JR_by_thirteen/PENTAGON JR by thirteen/2K26"
MUTA = "GREAT_MUTA_05_by_ThaGreatMuta/The Great Muta 2005"
ABYSS = "ABYSS_by_JJ2001/882_Abyss"
KHALI = "GREAT_KHALI_by_felipevaldebbnn/GREAT KHALI"
ANIMAL = "ROAD_WARRIOR_ANIMAL_by_tkn57/106_Superstar"
HARDY = "MATT_HARDY_TNA_26_by_Breezus/113_Matt_Hardy_TNA_26"
SHANE = "SHANE_MCMAHON_ATTITUDE_ERA_by_Jeb/Shane McMahon by Jeb"
PRIEST = "DAMIAN_PRIEST_25_by_Jebuscrisps/Damian Priest 25/922_Damian_Priest"
# (slug, attire_key, label, base_mcd_rel, attire_mcd_rel, source_tag)
JOBS = [
    ("chyna", "default", "Chyna (Summerslam 2000)",
     f"{CHYNA}/BaseModel/BaseModel.mcd",
     f"{CHYNA}/839_Default_Attire/839_Attire.mcd",
     "divadash-pwm-free"),
    ("penta", "default", "Pentagon Jr. (2K26)",
     f"{PENTA26}/BaseModel/baseModel.mcd",
     f"{PENTA26}/345_Alt_Attire/345_Attire.mcd",
     "thirteen-pwm-free"),
    ("penta", "2k25", "Pentagon Jr. (2K25)",
     f"{PENTA25}/BaseModel/baseModel.mcd",
     f"{PENTA25}/1351_Default_Attire/1351_Attire.mcd",
     "thirteen-pwm-free"),
    ("muta", "default", "The Great Muta ('05)",
     f"{MUTA}/BaseModel/baseModel.mcd",
     f"{MUTA}/1109_Default_Attire/1109_Attire.mcd",
     "thagreatmuta-pwm-free"),
    ("abyss", "default", "Abyss",
     f"{ABYSS}/BaseModel/baseModel.mdl",
     f"{ABYSS}/882_Default_Attire/882_Attire.mdl",
     "jj2001-pwm-free"),
    ("khali", "default", "The Great Khali",
     f"{KHALI}/BaseModel/baseModel.mdl",
     f"{KHALI}/168_alt_attire/168_Attire.mdl",
     "felipevaldebbnn-pwm-free"),
    ("animal", "default", "Road Warrior Animal",
     f"{ANIMAL}/BaseModel/baseModel.mdl",
     f"{ANIMAL}/106_Attire/106Attire.mdl",
     "tkn57-pwm-free"),
    ("matt_hardy", "default", "Matt Hardy (TNA '26)",
     f"{HARDY}/BaseModel/baseModel.mcd",
     f"{HARDY}/Default_Attire/Attire.mcd",
     "breezus-pwm-free"),
    ("shane", "wm_xv", "Shane McMahon (WrestleMania XV)",
     f"{SHANE}/Wrestlemania XV/BaseModel/baseModel.mcd",
     f"{SHANE}/Wrestlemania XV/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
    ("shane", "summerslam_2000", "Shane McMahon (Summerslam 2000)",
     f"{SHANE}/Summerslam 2000/BaseModel/baseModel.mcd",
     f"{SHANE}/Summerslam 2000/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
    ("shane", "kotr_2001", "Shane McMahon (King of the Ring 2001)",
     f"{SHANE}/King of the Ring 2001/BaseModel/baseModel.mcd",
     f"{SHANE}/King of the Ring 2001/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
    ("shane", "wm_x7", "Shane McMahon (WrestleMania X-7)",
     f"{SHANE}/Wrestlemania X-7/BaseModel/baseModel.mcd",
     f"{SHANE}/Wrestlemania X-7/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
    ("shane", "invasion", "Shane McMahon (Invasion)",
     f"{SHANE}/Invasion/BaseModel/baseModel.mcd",
     f"{SHANE}/Invasion/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
    ("priest", "default", "Damian Priest ('25)",
     f"{PRIEST}/BaseModel/baseModel.mcd",
     f"{PRIEST}/922_Default_Attire/922_Attire.mcd",
     "jebuscrisps-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3b mods — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with tools/mcd2glb "
                     "(FIXED converter, raw UVs, section-aware LODs).",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for slug, key, label, base_rel, att_rel, source in JOBS:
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
