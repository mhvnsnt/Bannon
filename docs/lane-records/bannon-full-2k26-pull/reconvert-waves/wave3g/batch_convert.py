#!/usr/bin/env python3
"""Batch-convert wave-3g mods (Ric Flair Starrcade '87, Titus O'Neil 2K25
pack) to Bannon GLBs.

Same pattern as wave 3c's batch_convert_wave3c.py, driven by an explicit
job list (no discovery — each attire's base + attire .mcd are named
exactly). Uses the CANONICAL mcd2glb.py fetched from PR #221's branch
(muse/wave3c-huntc @ 1f72319f — the first converter that rigs .mdl
models; raw UVs, no V-flip; section-aware _parse_lods from PR #213).

Both mods are 2K25 .mcd pairs. Titus's pack has TWO attires, each with
its OWN baseModel.mcd (2019 + Suit are separate character dirs).

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the wave-2/3c index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("/home/hatch/workspace/bannon-full-2k26-pull/reconvert-waves/wave3g")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "mcd2glb.py")  # FIXED converter (ZYX Euler + vector-strip, PR #330)

FLAIR87 = "flair87/ric_flair_starrcade87"
TITUS19 = "titus19/371_Titus_Oneil_2019"
TITUSSUIT = "titus_suit/371_Titus_Oneil_Suit"
# (slug, attire_key, label, base_mcd_rel, attire_mcd_rel, source_tag)
JOBS = [
    ("ric_flair", "starrcade_87", "Ric Flair (Starrcade '87)",
     f"{FLAIR87}/BaseModel/baseModel.mcd",
     f"{FLAIR87}/229_Alt_Attire/229_Attire.mcd",
     "wherethefdidtheego-pwm-free"),
    ("titus_oneil", "2019", "Titus O'Neil (2019)",
     f"{TITUS19}/BaseModel/baseModel.mcd",
     f"{TITUS19}/371_Default_Attire/371_Attire.mcd",
     "biskii-pwm-free"),
    ("titus_oneil", "suit", "Titus O'Neil (Suit)",
     f"{TITUSSUIT}/BaseModel/baseModel.mcd",
     f"{TITUSSUIT}/371_Alt_Attire_Suit/371_Attire.mcd",
     "biskii-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3g mods (Lane 5) — GLB conversion manifest. "
                     "Same schema as the wave-2/3c index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd pairs converted with tools/mcd2glb "
                     "(CANONICAL converter from PR #221, raw UVs).",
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
