#!/usr/bin/env python3
"""Batch-convert wave-3e mods (Hunt B remainder) to Bannon GLBs.

Same pattern as wave 3c's batch_convert_wave3c.py, driven by an explicit job
list (no discovery — each attire's base + attire .mcd/.mdl are named
exactly). Uses the FIXED mcd2glb.py fetched from PR #221's branch
(muse/wave3c-huntc @ 1f72319f — raw UVs, no V-flip; section-aware
_parse_lods from PR #213; .mdl skeleton fix from PR #221).

Road Dogg (2K23 .mdl) + both WM16 models (2K24 .mdl) need the #221
.mcd skeleton fix — the plain .mcd path would export them unrigged.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the wave-3c index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("/home/hatch/workspace/bannon-full-2k26-pull/bone-twist/wave3e")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join("/home/hatch/workspace/bannon-full-2k26-pull/bone-twist", "tools", "mcd2glb.py")

JEFF = "Jeff_Hardy/Jeff Hardy - RAW '02 by Smokey/XXX_Jeff_Hardy_Test"
LITA = "Lita/Lita - June 2, 2001"
ROAD = "Road_Dogg/Road Dogg DX 99"
STEPH02 = "Stephanie_2002/Stephanie McMahon RAW March 25, 2002"
STEPH18 = "WM16/147_Stephanie_McMahon_2018"
HHH = "WM16/418_Triple_H_Night_of_Champions_2008"
# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("jeff_hardy", "default", "Jeff Hardy (RAW '02)",
     f"{JEFF}/BaseModel/baseModel.mcd",
     f"{JEFF}/Attire/Attire.mcd",
     "smokey-pwm-free"),
    ("lita", "default", "Lita (June 2, 2001)",
     f"{LITA}/BaseModel/baseModel.mcd",
     f"{LITA}/707_Default_Attire/707_Attire.mcd",
     "legitboss11221-pwm-free"),
    ("road_dogg", "default", "Road Dogg (DX '99)",
     f"{ROAD}/BaseModel/baseModel.mdl",
     f"{ROAD}/795_Default_Attire/795_Attire.mdl",
     "pudabrown-2k23-pwm-free"),
    ("stephanie_mcmahon", "raw_2002", "Stephanie McMahon (RAW March 25, 2002)",
     f"{STEPH02}/BaseModel/baseModel.mcd",
     f"{STEPH02}/147_Default_Attire/147_Attire.mcd",
     "legitboss11221-pwm-free"),
    ("stephanie_mcmahon", "wm16_2018", "Stephanie McMahon (2018)",
     f"{STEPH18}/BaseModel/baseModel.mdl",
     f"{STEPH18}/147_Default_Attire/147_Attire.mdl",
     "alclegacy-pwm-free"),
    ("triple_h", "noc_2008", "Triple H (Night of Champions 2008)",
     f"{HHH}/BaseModel/baseModel.mdl",
     f"{HHH}/418_Default_Attire/418_Attire.mdl",
     "alclegacy-pwm-free"),
]


def glb_stats(path):
    """Mesh/vert/tri counts from an existing GLB (resume path)."""
    import struct as _st, json as _js
    d = open(path, "rb").read()
    ln = _st.unpack_from("<I", d, 12)[0]
    js = _js.loads(d[20:20 + ln])
    meshes = len(js.get("meshes", []))
    verts = tris = 0
    for m in js.get("meshes", []):
        for pr in m["primitives"]:
            verts += js["accessors"][pr["attributes"]["POSITION"]]["count"]
            if "indices" in pr:
                tris += js["accessors"][pr["indices"]]["count"] // 3
    return meshes, verts, tris


def main():
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Wave-3e mods (Hunt B remainder) — GLB conversion "
                     "manifest. Same schema as the wave-3c index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with tools/mcd2glb "
                     "(FIXED converter from PR #221, raw UVs, .mdl rigging).",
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
        if os.path.exists(outpath) and os.path.getsize(outpath) > 0:
            # resume: already converted (a restart killed the batch)
            meshes, verts, tris = glb_stats(outpath)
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
            print(f"SKIP {outname}: exists, {meshes} meshes, "
                  f"{verts} verts, {tris} tris", flush=True)
            continue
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
