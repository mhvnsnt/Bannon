#!/usr/bin/env python3
"""Batch-convert wave-2 mods (Scott Hall, Boogeyman, Ricochet) to Bannon GLBs.

Same pattern as the render-fix lane's batch_convert_joemashups.py, driven by
an explicit job list (no discovery — each attire's base + attire .mcd are
named exactly). Uses the FIXED mcd2glb.py (canonical copy, md5 8433a88b… —
raw UVs, no V-flip).

Scott Hall: all 6 baseModel.mcd files in the pack are byte-identical
(sha256 5697054f…), but each attire set is converted with its OWN
baseModel.mcd path so texture resolution follows that set's own
Textures/ dir (source-faithful).

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave2")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.expanduser(
    "~/workspace/bannon-2k26-models/payload/tools/mcd2glb/mcd2glb.py")

HALL = "Scott_Hall_Jeb_2K26/Scott Hall by Jeb"
# (slug, attire_key, label, base_mcd_rel, attire_mcd_rel, source_tag)
JOBS = [
    ("scott_hall", "default", "Scott Hall (Default)",
     f"{HALL}/396_Scott_Hall_2017/BaseModel/baseModel.mcd",
     f"{HALL}/396_Scott_Hall_2017/396_Default_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "nwo", "Scott Hall (nWo)",
     f"{HALL}/396_Scott_Hall_2017/BaseModel/baseModel.mcd",
     f"{HALL}/396_Scott_Hall_2017/396_NWO/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "kilt", "Scott Hall (Kilt)",
     f"{HALL}/Kilt/BaseModel/baseModel.mcd",
     f"{HALL}/Kilt/396_Alt_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "lone_wolf", "Scott Hall (Lone Wolf)",
     f"{HALL}/Lone Wolf/BaseModel/baseModel.mcd",
     f"{HALL}/Lone Wolf/396_Alt_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "white_nwo", "Scott Hall (White nWo Shirt)",
     f"{HALL}/White nWo shirt/BaseModel/baseModel.mcd",
     f"{HALL}/White nWo shirt/396_Alt_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "wolfpac_black", "Scott Hall (Wolfpac Black)",
     f"{HALL}/Wolfpac Black/BaseModel/baseModel.mcd",
     f"{HALL}/Wolfpac Black/396_Alt_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("scott_hall", "wolfpac_red", "Scott Hall (Wolfpac Red)",
     f"{HALL}/Wolfpac Red/BaseModel/baseModel.mcd",
     f"{HALL}/Wolfpac Red/396_Alt_Attire/396_Attire.mcd",
     "jeb-pwm-free"),
    ("boogeyman", "default", "The Boogeyman (2005 Debut)",
     "Boogeyman_2005/970_The_Boogeyman_Debut/BaseModel/baseModel.mcd",
     "Boogeyman_2005/970_The_Boogeyman_Debut/970_Default_Attire/970_Attire.mcd",
     "breezus-pwm-free"),
    ("ricochet", "pwg", "Ricochet (PWG Era)",
     "Ricochet_PWG/1312_Carmelo_Hayes/BaseModel/baseModel.mcd",
     "Ricochet_PWG/1312_Carmelo_Hayes/1312_NXT_2_2022/1312_Attire.mcd",
     "j_m_s-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-2 mods — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd pairs converted with tools/mcd2glb "
                     "(FIXED converter, raw UVs).",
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
