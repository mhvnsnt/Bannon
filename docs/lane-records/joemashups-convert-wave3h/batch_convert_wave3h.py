#!/usr/bin/env python3
"""Batch-convert wave-3h .mdl mods (Matt Bloom hunt, Lane 6) to Bannon GLBs.

Same pattern as wave 3g's batch_convert_wave3g.py, driven by an explicit
job list (no discovery — each attire's base + attire .mdl are named
exactly). Uses the CANONICAL mcd2glb.py (PR #221, mcd2glb.py sha 35550df2,
mcd.py sha d89c0048 — verified identical to wave3g/wave3d copies).

All four mods are .mdl pairs (2K23/2K24). The pudabrown Albert pack has
TWO attires sharing ONE BaseModel — conversion takes explicit paths so
the shared base is fine here; the TEXTURE step splits them into one mod
root per attire (wave-3g Titus lesson: the texturer's mod-root fallback
cross-picks textures when two attires share a root).

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the wave-2/3c/3g index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/joemashups-convert-wave3h")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb.py")

TENSAI = "tensai12/509_Tensai"
ALBERT_PB = "albert_pudabrown/Albert"
ALBERT_K = "albert_kanetaru/609_Braun_Strowman"
# (slug, attire_key, label, base_mdl_rel, attire_mdl_rel, source_tag)
JOBS = [
    ("locomotive", "albert_1999", "Locomotive (Albert 1999)",
     f"{ALBERT_PB}/BaseModel/baseModel.mdl",
     f"{ALBERT_PB}/Attire_99/609_Attire.mdl",
     "pudabrown-pwm-free"),
    ("locomotive", "albert_2000", "Locomotive (Albert 2000 T&A)",
     f"{ALBERT_PB}/BaseModel/baseModel.mdl",
     f"{ALBERT_PB}/Attire_2000/609_Attire.mdl",
     "pudabrown-pwm-free"),
    ("locomotive", "tensai_2012", "Locomotive (Tensai 2012)",
     f"{TENSAI}/BaseModel/baseModel.mdl",
     f"{TENSAI}/509_Default_Attire/509_Attire.mdl",
     "breezus-pwm-free"),
    ("locomotive", "albert_kanetaru", "Locomotive (Albert Kanetaru)",
     f"{ALBERT_K}/BaseModel/baseModel.mdl",
     f"{ALBERT_K}/609_Default_Attire/609_Attire.mdl",
     "kanetaru-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3h .mdl mods (Lane 6, Matt Bloom) — GLB "
                     "conversion manifest. Same schema as the "
                     "wave-2/3c/3g index. Source: Pro Wrestling Mods "
                     "(free public files), extracted .mdl pairs "
                     "converted with tools/mcd2glb (CANONICAL converter "
                     "from PR #221, raw UVs).",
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
