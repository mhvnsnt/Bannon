#!/usr/bin/env python3
"""Batch-convert wave-3c mods (AJ Styles, Ric Flair, The Miz, Karl Anderson)
to Bannon GLBs.

Same pattern as wave 2's batch_convert_wave2.py, driven by an explicit job
list (no discovery — each attire's base + attire .mcd/.mdl are named
exactly). Uses the FIXED mcd2glb.py fetched from PR #215's branch
(muse/wave2-models @ 4e0a5ff6 — md5-verified identical to the canonical
copies; raw UVs, no V-flip; section-aware _parse_lods from PR #213).

Karl Anderson is a 2K23 .mdl pair (not .mcd) — mcd.py handles both wrappers
(2K26 .mcd = MCD! header + embedded MDL! section; 2K15-2K24 .mdl = the MDL!
section directly). Same CLI, same converter.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS/wave-2 index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3c")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb.py")

AJ = "AJ_Styles_2025/AJ Styles September 2025 Mod/AJStyles"
FLAIR = "Ric_Flair_97/127_Ric Flair _97"
MIZ = "Miz_09/218_The_Miz_2019"
ANDERSON = "Karl_Anderson_G1/Characters/686_Bobby_Roode_2019"
# (slug, attire_key, label, base_mcd_rel, attire_mcd_rel, source_tag)
JOBS = [
    ("aj_styles", "default", "AJ Styles (September 2025)",
     f"{AJ}/BaseModel/baseModel.mcd",
     f"{AJ}/610_Alt_Attire/610_Attire.mcd",
     "notjulian-pwm-free"),
    ("ric_flair", "clash_of_the_champions_xxxi",
     "Ric Flair (Clash of the Champions XXXI)",
     f"{FLAIR}/BaseModel/baseModel.mcd",
     f"{FLAIR}/Clash Of The Champions XXXI_Attire/Clash Of The Champions XXXI_Attire.mcd",
     "pudabrown-pwm-free"),
    ("ric_flair", "great_american_bash_97",
     "Ric Flair (Great American Bash '97)",
     f"{FLAIR}/BaseModel/baseModel.mcd",
     f"{FLAIR}/Great American Bash '97_Attire/Great American Bash '97_Attire.mcd",
     "pudabrown-pwm-free"),
    ("ric_flair", "bash_at_the_beach_97",
     "Ric Flair (Bash at the Beach '97)",
     f"{FLAIR}/BaseModel/baseModel.mcd",
     f"{FLAIR}/Bash At The Beach_97_Attire/Bash At The Beach_97_Attire.mcd",
     "pudabrown-pwm-free"),
    ("the_miz", "default", "The Miz ('09)",
     f"{MIZ}/BaseModel/baseModel.mcd",
     f"{MIZ}/218_Default_Attire/218_Attire.mcd",
     "nicolassync-pwm-free"),
    ("karl_anderson", "default", "Karl Anderson (G1 Climax 22)",
     f"{ANDERSON}/BaseModel/baseModel.mdl",
     f"{ANDERSON}/686_Default_Attire/686_Attire.mdl",
     "markrampage-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3c mods (Hunt C) — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS/wave-2 index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with tools/mcd2glb "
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
