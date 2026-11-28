#!/usr/bin/env python3
"""RE-CONVERT wave-3d mods with the FIXED converter (bone-twist lane).
Same jobs as the wave-3d batch; the pre-#264 GLBs shipped upside-down
skeletons (XYZ Euler). Output replaces the landed GLBs in place.

Original docstring:
Batch-convert wave-3d mods (direct-download lane 2 follow-ups) to Bannon GLBs.

Same pattern as wave-3a/3c batch scripts, driven by an explicit job list.
Uses the PR #221 converter (mcd.py with the .mdl skeleton fix + section-aware
_parse_lods from PR #213; mcd2glb.py sha256 35550df2...).

Jobs (33 GLBs):
- The Miz '26 (2K26 .mcd): 2026 + Not Cursed (bases differ, attires differ)
- Gorgon (5 V Pack .mcd + Viscera 1999 .mcd): 6 era attires
- Terry Funk (2K23 .mdl): 1
- Chris Benoit primary (2K23 .mdl): 10 texture-variant attires, ONE geometry
  (all 10 476_Attire.mdl byte-identical, md5 46cd3d80...; Textures differ)
- Chris Benoit 2006 (2K23 .mdl): 10 texture-variant attires, ONE geometry
  (all 10 828_Attire.mdl byte-identical, md5 eb98ab67...), + Attire1 on the
  alternate BaseModel_2007 (bases differ: eac1bd... vs b77623...)
- Luke Gallows 2010 (2K23 .mdl): 1
- Farooq '99 (2K25 .mcd): 1
- Bradshaw '99 (2K25 .mcd): 1
JBL Judgement Day '04 is TEXTURE-ONLY (2 .dds, no model files) — not convertible.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema as
the JOEMASHUPS index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("/home/hatch/workspace/bannon-full-2k26-pull/bone-twist/wave3d")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join("/home/hatch/workspace/bannon-full-2k26-pull/bone-twist", "tools", "mcd2glb.py")

MIZ26 = "The_Miz_26/218_The_Miz_2026"
MIZNC = "The_Miz_26/218_The_Miz_Not_Cursed"
BDV = "VPack/Big_Daddy_V/104_Big_Daddy_V"
BDVO = "VPack/Big_Daddy_Voodoo/104_Big_Daddy_Voodoo"
VIS06 = "VPack/Viscera_2006/112_Viscera"
MABEL = "VPack/Mabel_WWF/112_Viscera_Mabel_WWF"
VISMIN = "VPack/Viscera_Ministry/112_Viscera_Ministry"
VIS99 = "Viscera_1999/111_Viscera"
FUNK = "Terry_Funk/504_Terry_Funk"
BEN = "Chris_Benoit/476_Chris_Benoit"
BEN06 = "Chris_Benoit_2006/828_Chris_Benoit_2006"
GAL = "Luke_Gallows_2010/2010/214_Luke_Gallows"
FAR = "Acolytes_99/Farooq_99/941_Farooq_2001"
BRA = "Acolytes_99/Bradshaw_99/bradshaw_99"

# (slug, attire_key, label, base_rel, attire_rel, source_tag)
JOBS = [
    ("the_miz", "miz26", "The Miz (2026)",
     f"{MIZ26}/BaseModel/baseModel.mcd",
     f"{MIZ26}/218_Default_Attire/218_Attire.mcd", "breezus-pwm-free"),
    ("the_miz", "miz26_notcursed", "The Miz (2026, Not Cursed)",
     f"{MIZNC}/BaseModel/baseModel.mcd",
     f"{MIZNC}/218_Default_Attire/218_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "big_daddy_v", "Big Daddy V",
     f"{BDV}/BaseModel/baseModel.mcd",
     f"{BDV}/104_Default_Attire/104_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "big_daddy_voodoo", "Big Daddy Voodoo (AJPW)",
     f"{BDVO}/BaseModel/baseModel.mcd",
     f"{BDVO}/104_Default_Attire/104_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "viscera_2006", "Viscera (2006)",
     f"{VIS06}/BaseModel/baseModel.mcd",
     f"{VIS06}/112_Default_Attire/112_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "mabel_wwf", "Mabel (WWF)",
     f"{MABEL}/BaseModel/baseModel.mcd",
     f"{MABEL}/112_Default_Attire/112_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "viscera_ministry", "Viscera (Ministry)",
     f"{VISMIN}/BaseModel/baseModel.mcd",
     f"{VISMIN}/112_Default_Attire/112_Attire.mcd", "breezus-pwm-free"),
    ("gorgon", "viscera_1999", "Viscera (1999)",
     f"{VIS99}/BaseModel/baseModel.mcd",
     f"{VIS99}/111_Default_Attire/111_Attire.mcd", "breezus-pwm-free"),
    ("terry_funk", "default", "Terry Funk (TK)",
     f"{FUNK}/BaseModel/baseModel.mdl",
     f"{FUNK}/504_Default_Attire/504_Attire.mdl", "tkn57-pwm-free"),
    ("luke_gallows", "default", "Luke Gallows (2010)",
     f"{GAL}/BaseModel/baseModel.mdl",
     f"{GAL}/214_Default_Attire/214_Attire.mdl", "ses-pwm-free"),
    ("farooq", "default", "Farooq (1999)",
     f"{FAR}/BaseModel/baseModel.mcd",
     f"{FAR}/941_Default_Attire/941_Attire.mcd", "alclegacy-pwm-free"),
    ("bradshaw", "acolytes99", "Bradshaw (1999)",
     f"{BRA}/BaseModel/baseModel.mcd",
     f"{BRA}/xxx_attire/xxx_Attire.mcd", "alclegacy-pwm-free"),
]
# Benoit primary: Default + Attire2..10 (identical geometry, distinct textures)
JOBS.append(("chris_benoit", "default", "Chris Benoit (Default)",
             f"{BEN}/BaseModel/baseModel.mdl",
             f"{BEN}/476_Default_Attire/476_Attire.mdl", "tkn57-pwm-free"))
for n in range(2, 11):
    JOBS.append(("chris_benoit", f"attire{n}", f"Chris Benoit (Attire {n})",
                 f"{BEN}/BaseModel/baseModel.mdl",
                 f"{BEN}/476_Attire{n}/476_Attire.mdl", "tkn57-pwm-free"))
# Benoit 2006: Attire1..10 on the 2006 base + Attire1 on the 2007 base
for n in range(1, 11):
    JOBS.append(("chris_benoit_2006", f"attire{n}", f"Chris Benoit 2006 (Attire {n})",
                 f"{BEN06}/BaseModel/baseModel.mdl",
                 f"{BEN06}/828_Attire{n}/828_Attire.mdl", "tkn57-pwm-free"))
JOBS.append(("chris_benoit_2006", "attire1_2007base", "Chris Benoit 2006 (Attire 1, 2007 base)",
             f"{BEN06}/BaseModel_2007/baseModel.mdl",
             f"{BEN06}/828_Attire1/828_Attire.mdl", "tkn57-pwm-free"))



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
    index = {"_doc": "Wave-3d mods — GLB conversion manifest. "
                     "Same schema as the JOEMASHUPS index. "
                     "Source: Pro Wrestling Mods (free public files), "
                     "extracted .mcd/.mdl pairs converted with "
                     "tools/mcd2glb (bone-twist re-conversion: ZYX Euler fix + "
                     "vector strip + BLENDINDICES fallback).",
             "characters": {}, "failures": [], "_totals": {}}
    total_glbs = total_bytes = 0
    for slug, key, label, base_rel, att_rel, source in JOBS:
        base = os.path.join(EXT, base_rel)
        att = os.path.join(EXT, att_rel)
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        for p in (base, att):
            if not os.path.exists(p):
                index["failures"].append(f"{slug}/{key}: missing {p}")
                print(f"FAIL {outname}: missing {p}")
                break
        else:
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
                capture_output=True, text=True, timeout=600)
            if r.returncode != 0:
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
