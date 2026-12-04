#!/usr/bin/env python3
"""Batch-convert the hunt-72 unblocked-5 .mcd mods to Bannon GLBs.

Same pattern as wave 3b/3h batch drivers, driven by an explicit job list
(no discovery — each attire's base + attire .mcd are named exactly).
Uses the CANONICAL converter: PR #264's tools/mcd2glb (Euler ZYX +
pal>512 guard + top-4 redistribution) UNION the wave-3h BONE-variant
detection (33B .mdl layout) — see tools/mcd2glb/mcd.py.

Output: converted/<slug>_<attire>.glb + converted/index.json (same schema
as the wave-2/3c/3g/3h index — texture_glbs.py + verify_gate.py read it).
"""
import json
import os
import subprocess
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-u5")
EXT = os.path.join(WORK, "extracted")
OUT = os.path.join(WORK, "converted")
MCD2GLB = os.path.join(WORK, "tools", "mcd2glb", "mcd2glb.py")

# (slug, attire_key, label, [mcd rel paths in override order], source_tag)
# NOTE: the_vandal is NOT in this list — the Hogan mod needs the
# source-label fix in convert_hogan.py (its base .mcd mislabels the
# 12,755-vert body mesh as M_Head). Run convert_hogan.py for it.
JOBS = [
    ("the_cubist", "vader_raw_12", "The Cubist (Vader RAW 12)",
     ["vader12/337_Vader_2012/BaseModel/baseModel.mcd",
      "vader12/337_Vader_2012/337_Default_Attire/337_Attire.mcd"],
     "breezus-2k26-pwm-free"),
    ("kid_glide", "neville_nxt", "Kid Glide (Adrian Neville NXT)",
     ["neville_nxt/957_Eddie_Guerrero_1997/BaseModel/baseModel.mcd",
      "neville_nxt/957_Eddie_Guerrero_1997/957_Default_Attire/957_Attire.mcd"],
     "joemashups-2k26-pwm-free"),
    # AIR JORDAN base (donor-blend fallback, PR #268 pattern): the
    # El Grande Americano mod is the only masked luchador on disk with
    # a SEPARATE mask mesh (M_Mask, 2,731 verts) + mask texture. No
    # free Bandido/Dragon Lee/Fenix/Puma King mod exists anywhere
    # (see REPORT). This base gets a Neville frame blend (shared
    # 12,699-vert M_Body topology) + a dark-steel mask/outfit recolor
    # so the result is a distinct hooded cult high-flyer, not
    # El Grande Americano. Blending/recoloring happens AFTER this
    # conversion (blend_air_jordan.py); this job only proves the mod
    # converts cleanly and produces the base GLB.
    ("air_jordan", "americano_base", "Air Jordan (Americano base)",
     ["americano/1393_El_Grande_Americano/BaseModel/baseModel.mcd",
      "americano/1393_El_Grande_Americano/Default_Attire/Attire.mcd"],
     "joemashups-2k26-pwm-free"),
]


def main():
    only = sys.argv[1:] or None
    os.makedirs(OUT, exist_ok=True)
    index = {"_doc": "Hunt-72 unblocked-5 .mcd mods — GLB conversion manifest. "
                     "Same schema as the wave-2/3c/3g/3h index. Sources: Pro "
                     "Wrestling Mods (free public files) already on disk in "
                     "joemashups-pull/sources/pwm-free/. Converted with the "
                     "canonical tools/mcd2glb (PR #264 skinning fix UNION "
                     "wave-3h BONE-variant detection).",
             "characters": {}, "failures": [], "_totals": {}}
    # Preserve entries from other drivers (convert_hogan.py, the JBOY
    # batch) AND jobs not run in this invocation (filtered runs) — this
    # driver only owns the rows it actually converts now.
    _run_slugs = {s for s, k, _l, _f, _t in JOBS
                  if not only or k in only}
    _idx_path = os.path.join(OUT, "index.json")
    if os.path.exists(_idx_path):
        try:
            _prev = json.load(open(_idx_path))
            for _slug, _char in _prev.get("characters", {}).items():
                if _slug not in _run_slugs:
                    index["characters"][_slug] = _char
        except Exception:
            pass
    total_glbs = total_bytes = 0
    for slug, key, label, mcd_rels, source in JOBS:
        if only and key not in only:
            continue
        mcd_paths = [os.path.join(EXT, r) for r in mcd_rels]
        missing = [r for r, p in zip(mcd_rels, mcd_paths)
                   if not os.path.exists(p)]
        if missing:
            index["failures"].append(f"{slug}/{key}: missing {missing}")
            continue
        outname = f"{slug}_{key}.glb"
        outpath = os.path.join(OUT, outname)
        r = subprocess.run(
            [sys.executable, MCD2GLB, outpath, label] + mcd_paths,
            capture_output=True, text=True)
        if r.returncode != 0 or not os.path.exists(outpath):
            index["failures"].append(
                f"{slug}/{key}: converter failed: {r.stderr[-500:]}")
            print(f"FAIL {outname}: {r.stderr[-500:]}")
            continue
        print(f"OK {outname}: {r.stdout.strip()}")
        nbytes = os.path.getsize(outpath)
        total_glbs += 1
        total_bytes += nbytes
        # stats read back from the GLB itself (robust vs converter chatter)
        meshes = verts = tris = 0
        try:
            import struct as _st
            raw = open(outpath, "rb").read()
            jlen = _st.unpack_from("<I", raw, 12)[0]
            js = json.loads(raw[20:20 + jlen])
            meshes = len(js.get("meshes", []))
            accs = js.get("accessors", [])
            for m in js.get("meshes", []):
                for p in m.get("primitives", []):
                    pa = p["attributes"].get("POSITION")
                    if pa is not None:
                        verts += accs[pa]["count"]
                    if "indices" in p:
                        tris += accs[p["indices"]]["count"] // 3
        except Exception as e:
            print(f"  (stat readback failed for {outname}: {e})")
        char = index["characters"].setdefault(
            slug, {"bakedfiles": [], "attires": {}})
        char["attires"][key] = {
            "glb": f"assets/models/2k26/{slug}/{outname}",
            "meshes": meshes, "verts": verts, "tris": tris,
            "bytes": nbytes, "sources": [source],
            "files": list(mcd_rels),
            "source_files": list(mcd_rels),
        }
    index["_totals"] = {"glbs": total_glbs, "bytes": total_bytes}
    with open(os.path.join(OUT, "index.json"), "w") as f:
        json.dump(index, f, indent=1)
    print(f"TOTAL: {total_glbs} GLBs, {total_bytes} bytes; "
          f"failures: {len(index['failures'])}")
    for fail in index["failures"]:
        print("  FAIL:", fail)


if __name__ == "__main__":
    main()
