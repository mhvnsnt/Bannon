#!/usr/bin/env python3
"""Batch-convert wave-3f .mcd/.mdl mods (Bret Hart x2, Goldberg x2 attires,
Shane McMahon KOTR '99) to Bannon GLBs.

Same pattern as wave 3c's batch_convert_wave3c.py, explicit job list.
Uses the FIXED mcd2glb.py fetched from PR #221's branch
(muse/wave3c-huntc @ 1f72319f — raw UVs, no V-flip; section-aware
_parse_lods from PR #213; .mdl skeleton fix from PR #221).

Bret WM12 '96 is a .mdl pair (2K15-2K24 .mdl = the MDL! section
directly) — needs the #221 .mdl fix or it exports UNRIGGED.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the JOEMASHUPS/wave-2/3c index — texture_glbs.py + verify_gate.py read
it). The Edge .pac models are converted separately (JBOY pipeline) and
merged into this index afterwards.
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("/home/hatch/workspace/bannon-full-2k26-pull/reconvert-waves/wave3f")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "mcd2glb.py")  # FIXED converter (ZYX Euler + vector-strip, PR #330)

BRET12 = "Bret_Hart_WM12/BRET HART WRESTLEMANIA 12 by Kaleb2k/177_Bret_Hart_2018"
BRET97 = "Bret_Hart_97/177_Bret_Hart_2018"
GOLD = "Goldberg_98/goldberg98_A0"
SHANE = "Shane_KOTR99/Shane McMahon KOTR 1999"
# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("bret_hart", "wrestlemania_12_96", "Bret Hart (WrestleMania 12 '96)",
     f"{BRET12}/BaseModel/baseModel.mdl",
     f"{BRET12}/177_Default_Attire/177_Attire.mdl",
     "kaleb2k-pwm-free"),
    ("bret_hart", "1997", "Bret Hart ('97)",
     f"{BRET97}/BaseModel/baseModel.mcd",
     f"{BRET97}/177_Default_Attire/177_Attire.mcd",
     "joemashups-pwm-free"),
    ("goldberg", "default", "Goldberg ('98 WCW, attire 104)",
     f"{GOLD}/BaseModel/baseModel.mcd",
     f"{GOLD}/104_Alt_Attire/104_Attire.mcd",
     "shad-pwm-free"),
    # attire_110 converted by the original lane but NEVER landed (only
    # goldberg_default.glb is in the tree) — not re-converted.
    ("shane_mcmahon", "king_of_the_ring_99",
     "Shane McMahon (King of the Ring '99)",
     f"{SHANE}/BaseModel/baseModel.mcd",
     f"{SHANE}/184_Alt_Attire/184_Attire.mcd",
     "jeb-pwm-free"),
]


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3f mods (Lane 4) — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS/wave-2/3c index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with tools/mcd2glb "
                     "(FIXED converter, raw UVs, PR #221 .mdl fix). "
                     "Edge .pac models (JBOY pipeline) are merged into this "
                     "index by merge_jboy_index.py.",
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
