#!/usr/bin/env python3
"""Batch-convert wave-3a mods (Hunt A remainder: Nash, Rock, Jericho,
Steiner, Cactus Jack, Titus, Sting x7) to Bannon GLBs.

Same pattern as wave-2's batch_convert_wave2.py, driven by an explicit job
list (no discovery — each attire's base + attire .mcd/.mdl are named
exactly). Uses the FIXED mcd2glb.py (canonical copy, sha256 35550df2… —
raw UVs, no V-flip, section-aware _parse_lods, .mdl support).

Notes:
- Titus + Sting are 2K23 .mdl mods (no .mcd): mcd.py handles .mdl natively
  (MDL! section directly, no MCD! wrapper). Same call pattern.
- Nash's nash.mcd is a byte-equivalent duplicate of 335_Attire.mcd (probe:
  identical 16 meshes / 46,966 verts / 68,705 tris) — NOT a second attire.
- Each Sting RAR is its own attire (same slot 409, different look); each
  converts with its OWN baseModel.mdl path so texture resolution follows
  that set's own Textures/ dir (source-faithful).

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3a")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "mcd2glb.py")

NASH = "Kevin_Nash_2003/Kevin Nash 2003/335_Kevin_Nash_2018"
ROCK = ("The_Rock_2002/The_Rock_02_Return/2_Tribute_Wrestlers/Characters"
        "/the_rock_2002_A0")
JERICHO = "Chris_Jericho_12/Chris Jericho wrestlemania 28 By SES_HEAD"
STEINER = ("Scott_Steiner_2003/Scott Steiner 2003"
           "/1207_Scott_Steiner_Big_Poppa_Pump")
CACTUS = "Cactus_Jack/245_Cactus_Jack"
TITUS = "Titus_ONeil/992_Ridge_Holland"

# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("kevin_nash", "default", "Kevin Nash (2003)",
     f"{NASH}/BaseModel/baseModel.mcd",
     f"{NASH}/335_Default_Attire/335_Attire.mcd",
     "jebuscrisps-pwm-free"),
    ("the_rock", "a0_2002", "The Rock (2002)",
     f"{ROCK}/BaseModel/baseModel.mcd",
     f"{ROCK}/1656_Alt_Attire/1656_Attire.mcd",
     "cryininja-pwm-free"),
    ("chris_jericho", "wm28", "Chris Jericho (WrestleMania 28, 2012)",
     f"{JERICHO}/BaseModel/BaseModel.mcd",
     f"{JERICHO}/xxx_alt_attire/xxx_Attire.mcd",
     "ses_head-pwm-free"),
    ("scott_steiner", "default", "Scott Steiner (2003)",
     f"{STEINER}/BaseModel/baseModel.mcd",
     f"{STEINER}/1207_Default_Attire/1207_Attire.mcd",
     "jebuscrisps-pwm-free"),
    ("cactus_jack", "default", "Cactus Jack (Default)",
     f"{CACTUS}/BaseModel/baseModel.mcd",
     f"{CACTUS}/245_Default_Attire/245_Attire.mcd",
     "pudabrown-pwm-free"),
    ("cactus_jack", "nowayout", "Cactus Jack (No Way Out)",
     f"{CACTUS}/BaseModel/baseModel.mcd",
     f"{CACTUS}/245_NoWayOut_Attire/245_NoWayOut_Attire.mcd",
     "pudabrown-pwm-free"),
    ("titus_oneil", "default", "Titus O'Neil (2K23 Port)",
     f"{TITUS}/BaseModel/baseModel.mdl",
     f"{TITUS}/992_Default_Attire/992_Attire.mdl",
     "foltzyyy-pwm-free"),
]
# Sting: 7 blonde-era attires, one per RAR (slot 409, same base name).
STING = [
    ("cotc_xv", "Sting (Clash of the Champions XV)", "Sting_cotc_xv"),
    ("havoc89", "Sting (Halloween Havoc '89 Thunderdome)", "Sting_havoc89"),
    ("iquit", "Sting (I Quit Match)", "Sting_iquit"),
    ("njpw_rude", "Sting (NJPW vs Rick Rude)", "Sting_njpw_rude"),
    ("poster", "Sting (Superstar Poster)", "Sting_poster"),
    ("vs_rich91", "Sting (vs Thomas Rich 1991)", "Sting_vs_rich91"),
    ("havoc93", "Sting (Halloween Havoc '93)", "Sting_havoc93"),
]
for key, label, d in STING:
    JOBS.append(
        ("sting", key, label,
         f"{d}/409_Sting_Blonde_2018/BaseModel/baseModel.mdl",
         f"{d}/409_Sting_Blonde_2018/409_Default_Attire/409_Attire.mdl",
         "wtf-pwm-free"))


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3a mods — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with "
                     "tools/mcd2glb (FIXED converter, raw UVs).",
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
