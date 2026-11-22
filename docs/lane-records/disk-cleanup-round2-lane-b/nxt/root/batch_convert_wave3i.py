#!/usr/bin/env python3
"""Batch-convert wave-3i (NXT / early-career) mods to Bannon GLBs.

Wave-3b pattern: explicit job list (no discovery — each attire's base +
attire .mcd/.mdl named exactly). Uses the PR #221 canonical converter in
tools/mcd2glb/ (raw UVs, section-aware LODs, .mdl support).

2K19 .pac files (Skip Sheffield Breezus, Brodie Lee x2, Finn TakeOver 31)
go through the YOBJ pipeline (tools/yobj2glb/) in a separate step.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS index — texture_glbs.py + verify_gate.py read it).
Re-runnable: jobs whose inputs are missing are reported PENDING, not failed.
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-nxt-hunt")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb", "mcd2glb.py")

FIEND = "FIEND_2K25PORT_MALLET_by_MJey_2K26/fiend_port_and_mallet_2k26/The_Fiend/864_The_Fiend"
BRAY16 = "BRAY_WYATT_2016_by_Breezus_2K25/398_Bray_Wyatt_2016"
RY13 = "RYBACK_2013_by_Breezus_2K25/ryback_2013_A1"
RY16 = "RYBACK_2016_by_Breezus_2K25/ryback_A0"
BRAY13 = "BRAY_WYATT_13_by_Breezus_2K24/1188_Bray_Wyatt_2013"
JOEPACK = "BRAY_WYATT_PACK_by_JOEMASHUPS_2K23"
FIENDJOE = "FIEND_by_JOEMASHUPS_2K23/984_Commander_Azeez"
HARPERZ = "LUKE_HARPER_by_zeepybee_2K22/_mods/Characters/371_Titus_Oneil_2019"
TREVOR = "TREVOR_LEE_TNA18_by_gg_2K24/Trevor Lee TNA by Kakalvin/921_Cameron_Grimes"
BRAY18 = "BRAY_WYATT_2018_by_Breezus_2K26/398_Bray_Wyatt_2018"
BRAY23 = "BRAY_WYATT_23_by_Breezus_2K22/428_Bray_Wyatt_2022"
DEMONFINN = "DEMON_FINN_BALOR_20_by_NeoArmstrong_2K26/Demon Finn Bálor '20/finn_balor_demon_2020"
HUSKY = "HUSKY_HARRIS_by_JOEMASHUPS_2K23/398_Bray_Wyatt"
RYJJ = "RYBACK_13_by_JJ2001_2K25/Character Model"
SKIPJOE = "SKIP_SHEFFIELD_by_JOEMASHUPS_2K23/267_Batista_Leviathan - Skip Shieffeld"

# (slug, attire_key, label, base_rel, attire_rel_or_None, source_tag)
# attire None = single-file prop (mallet).
JOBS = [
    ("fiend", "2k25_port", "The Fiend (2K25 port, MJey 2K26)",
     f"{FIEND}/BaseModel/baseModel.mcd",
     f"{FIEND}/864_Default_Attire/864_Attire.mcd",
     "mjey-pwm-free"),
    ("bray_wyatt", "2016", "Bray Wyatt (2016, Breezus 2K25)",
     f"{BRAY16}/BaseModel/baseModel.mcd",
     f"{BRAY16}/398_Default_Attire/398_Attire.mcd",
     "breezus-pwm-free"),
    ("ryback", "2013", "Ryback (2013, Breezus 2K25)",
     f"{RY13}/BaseModel/baseModel.mcd",
     f"{RY13}/1512_Alt_Attire/1512_Attire.mcd",
     "breezus-pwm-free"),
    ("ryback", "2016", "Ryback (2016, Breezus 2K25)",
     f"{RY16}/BaseModel/baseModel.mcd",
     f"{RY16}/1512_Alt_Attire/1512_Attire.mcd",
     "breezus-pwm-free"),
    ("fiend_mallet", "default", "Fiend Mallet (MJey 2K26)",
     "FIEND_2K25PORT_MALLET_by_MJey_2K26/fiend_port_and_mallet_2k26/Mallet/BakeMe/Props/1811_Fiend_Mallet/1811_Fiend_Mallet.mcd",
     None,
     "mjey-pwm-free"),
    # --- batch 2: .mdl mods (2K22/2K23/2K24) ---
    ("bray_wyatt", "2013", "Bray Wyatt (2013, Breezus 2K24)",
     f"{BRAY13}/BaseModel/baseModel.mdl",
     f"{BRAY13}/1188_Default_Attire/1188_Attire.mdl",
     "breezus-pwm-free"),
    ("bray_wyatt", "joe_2013", "Bray Wyatt (2013, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [2013]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [2013]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_2014", "Bray Wyatt (2014, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [2014]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [2014]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_2018", "Bray Wyatt (2018, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [2018]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [2018]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_ffh_red", "Bray Wyatt (Firefly Fun House Red, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [FFH Red]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [FFH Red]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_ffh", "Bray Wyatt (Firefly Fun House, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [FFH]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [FFH]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("fiend", "joe", "The Fiend (JOEMASHUPS 2K23 pack)",
     f"{JOEPACK}/398_Bray_Wyatt [FIEND]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [FIEND]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_mgs_house", "Bray Wyatt (MGS House Show, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [MGS House Show]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [MGS House Show]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("bray_wyatt", "joe_promo", "Bray Wyatt (Promo, JOEMASHUPS 2K23)",
     f"{JOEPACK}/398_Bray_Wyatt [Promo]/BaseModel/baseModel.mdl",
     f"{JOEPACK}/398_Bray_Wyatt [Promo]/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("fiend", "joe_2k23", "The Fiend (JOEMASHUPS 2K23 standalone)",
     f"{FIENDJOE}/BaseModel/baseModel.mdl",
     f"{FIENDJOE}/984_Default_Attire/984_Attire.mdl",
     "joemashups-pwm-free"),
    ("luke_harper", "zeepybee_2k22", "Luke Harper (zeepybee 2K22)",
     f"{HARPERZ}/BaseModel/baseModel.mdl",
     f"{HARPERZ}/371_Default_Attire/371_Attire.mdl",
     "zeepybee-pwm-free"),
    ("trevor_lee", "tna18", "Trevor Lee (TNA '18, gg 2K24)",
     f"{TREVOR}/BaseModel/baseModel.mdl",
     f"{TREVOR}/921_Default_Attire/921_Attire.mdl",
     "gg-pwm-free"),
    # --- batch 3: Bray 2018 (2K26), Bray '23 (2K22), Demon Finn, Husky, Ryback JJ, Skip Joe ---
    ("bray_wyatt", "2018", "Bray Wyatt (2018, Breezus 2K26)",
     f"{BRAY18}/BaseModel/baseModel.mcd",
     f"{BRAY18}/398_Default_Attire/398_Attire.mcd",
     "breezus-pwm-free"),
    ("bray_wyatt", "2023", "Bray Wyatt ('23, Breezus 2K22)",
     f"{BRAY23}/BaseModel/baseModel.mdl",
     f"{BRAY23}/428_Default_Attire/428_Attire.mdl",
     "breezus-pwm-free"),
    ("finn_balor", "demon_20", "Demon Finn Bálor ('20, NeoArmstrong 2K26)",
     f"{DEMONFINN}/BaseModel/baseModel.mcd",
     f"{DEMONFINN}/xxx_Alt_Attire/xxx_Attire.mcd",
     "neoarmstrong-pwm-free"),
    ("husky_harris", "default", "Husky Harris (JOEMASHUPS 2K23)",
     f"{HUSKY}/BaseModel/baseModel.mdl",
     f"{HUSKY}/398_Default_Attire/398_Attire.mdl",
     "joemashups-pwm-free"),
    ("ryback", "2013_jj", "Ryback ('13, JJ2001 2K25)",
     f"{RYJJ}/BaseModel/baseModel.mcd",
     f"{RYJJ}/xxx_Default_Attire/xxx_Attire.mcd",
     "jj2001-pwm-free"),
    ("skip_sheffield", "joe_2k23", "Skip Sheffield (JOEMASHUPS 2K23)",
     f"{SKIPJOE}/BaseModel/baseModel.mdl",
     f"{SKIPJOE}/267_Default_Attire/267_Attire.mdl",
     "joemashups-pwm-free"),
    # --- batch 4: MediaFire resume completions ---
    ("luke_harper", "bladez_2k24", "Luke Harper (bladez 2K24)",
     "LUKE_HARPER_by_bladez_2K24/LUKE HARPER/BaseModel/baseModel.mdl",
     "LUKE_HARPER_by_bladez_2K24/LUKE HARPER/710_Default_Attire/710_Attire.mdl",
     "bladez-pwm-free"),
    ("big_e", "2012", "Big E ('12, brad 2K24)",
     "BIG_E_12_by_brad_2K24/384_Big_E_2019/BaseModel/baseModel.mdl",
     "BIG_E_12_by_brad_2K24/384_Big_E_2019/384_Default_Attire/384_Attire.mdl",
     "brad-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index_path = os.path.join(OUT, "index.json")
    if os.path.exists(index_path):
        with open(index_path) as f:
            index = json.load(f)
        index["failures"] = []  # fresh failures each run; old ones stale
    else:
        index = {"_doc": "Wave-3i NXT/early-career mods — GLB conversion manifest. "
                         "Same schema as the JOEMASHUPS index. "
                         "Source: Pro Wrestling Mods (free public files), "
                         "extracted .mcd/.mdl pairs converted with tools/mcd2glb "
                         "(PR #221 canonical converter, raw UVs, section-aware LODs).",
                 "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for slug, key, label, base_rel, att_rel, source in JOBS:
        base = os.path.join(EXT, base_rel)
        files = [base_rel]
        inputs = [base]
        if att_rel:
            att = os.path.join(EXT, att_rel)
            files.append(att_rel)
            inputs.append(att)
        missing = [p for p in inputs if not os.path.exists(p)]
        if missing:
            print(f"PENDING {slug}/{key}: missing {missing[0]}", flush=True)
            continue
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, label] + inputs,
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
        rec = {
            "glb": f"assets/models/2k26/{slug}/{outname}",
            "meshes": meshes, "verts": verts, "tris": tris,
            "bytes": nbytes,
            "sources": [source],
            "files": files,
        }
        if att_rel is None:
            # single-file prop (mallet) — props section, not characters
            index.setdefault("props", {})[slug] = rec
        else:
            char = index["characters"].setdefault(
                slug, {"bakedfiles": [], "attires": {}, "source": source})
            char["attires"][key] = rec
        total_glbs += 1
        total_bytes += nbytes
        print(f"OK {outname}: {meshes} meshes, {verts} verts, "
              f"{tris} tris, {nbytes} bytes", flush=True)
    index["_totals"] = {"characters": len(index["characters"]),
                        "glbs": sum(len(c["attires"]) for c in index["characters"].values()),
                        "bytes": sum(a["bytes"] for c in index["characters"].values() for a in c["attires"].values())}
    with open(index_path, "w") as f:
        json.dump(index, f, indent=1)
    print(f"\nDONE this run: {total_glbs} GLBs, {total_bytes} bytes, "
          f"{len(index['failures'])} failures")


if __name__ == "__main__":
    main()
