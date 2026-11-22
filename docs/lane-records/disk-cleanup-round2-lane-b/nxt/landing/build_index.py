#!/usr/bin/env python3
"""Build assets/models/2k26/wave3i-index.json from the workdir
converted/index.json (MCD, 24 attires) + the 6 YOBJ attires.

Fixes applied vs the workdir index:
  * "bytes" updated to the TEXTURED GLB sizes (the workdir index records
    the untextured converted/ sizes; the repo index records pushed bytes,
    per the wave-3b precedent).
  * The Fiend mallet prop path corrected to assets/models/2k26/fiend/
    (the Cena towel precedent — props live in the character's folder),
    and its bytes updated to the textured size.
  * YOBJ attires added (brodie_lee x4, skip_sheffield 90902/90904),
    following the Ospreay 2K19 entry schema from wave3b-index.json.
  * _totals recomputed.
"""
import json
import os
import struct

WORK = os.path.expanduser("~/workspace/bannon-nxt-hunt")
OUT = os.path.join(WORK, "landing", "staging", "assets", "models", "2k26",
                   "wave3i-index.json")

# (char, attire): (repo glb path, workdir file, sources, files, notes).
# meshes/verts/tris/bytes/joints are measured from the GLB on disk.
YOBJ = {
    ("brodie_lee", "40102"): (
        "assets/models/2k19/brodie_lee/brodie_lee_40102.glb",
        "brodie_lee_40102.glb", ["joemashups-2k19"],
        ["BRODIE_LEE_by_JOEMASHUPS_2K19/ch40102.pac"],
        "Black tank + grey pants (default). Tank + pants needed the wave-3i "
        "YOBJ skin-weight repair (3 passes incl. the JOINTS_1 second "
        "influence set — see repair_yobj_skin.py). Long Wyatt Family hair."),
    ("brodie_lee", "40104"): (
        "assets/models/2k19/brodie_lee/brodie_lee_40104.glb",
        "brodie_lee_40104.glb", ["joemashups-2k19"],
        ["BRODIE_LEE_by_JOEMASHUPS_2K19/ch40104.pac"],
        "White hooded Exalted One robe. Redundant sub01_yDefault shell "
        "dropped (drop_mesh.py — hide-test proved the robe is complete "
        "without it); gate A4 covered by INTENTIONAL_REMOVED."),
    ("brodie_lee", "grix_40102"): (
        "assets/models/2k19/brodie_lee/brodie_grix_40102.glb",
        "brodie_grix_40102.glb", ["grix-2k19"],
        ["BRODIE_LEE_DON_by_Grix_2K19/Grix - Brodie Lee/ch40102.pac"],
        "Bare chest + black trunks. No hair parts in the mod (short/slicked "
        "hair + big beard). Renders identically to grix_40104."),
    ("brodie_lee", "grix_40104"): (
        "assets/models/2k19/brodie_lee/brodie_grix_40104.glb",
        "brodie_grix_40104.glb", ["grix-2k19"],
        ["BRODIE_LEE_DON_by_Grix_2K19/Grix - Brodie Lee/ch40104.pac"],
        "Bare chest + black trunks. No hair parts in the mod. Renders "
        "identically to grix_40102 (40104's texlib just carries more DDS)."),
    ("skip_sheffield", "90902"): (
        "assets/models/2k19/skip_sheffield/skip_sheffield_90902.glb",
        "skip_sheffield_90902.glb", ["breezus-2k19"],
        ["SKIP_SHEFFIELD_10_by_Breezus_2K19/ch90902.pac"],
        "Trunks only (black trunks, white S bull logo)."),
    ("skip_sheffield", "90904"): (
        "assets/models/2k19/skip_sheffield/skip_sheffield_90904.glb",
        "skip_sheffield_90904.glb", ["breezus-2k19"],
        ["SKIP_SHEFFIELD_10_by_Breezus_2K19/ch90904.pac"],
        "Nexus N-shirt + trunks."),
}


def glb_metrics(path):
    """(meshes, verts, tris, bytes, joints) measured from a GLB file."""
    with open(path, "rb") as f:
        magic, _ver, _total = struct.unpack("<III", f.read(12))
        assert magic == 0x46546C67, "%s is not a GLB" % path
        clen, ctype = struct.unpack("<II", f.read(8))
        assert ctype == 0x4E4F534A, "%s has no JSON chunk" % path
        js = json.loads(f.read(clen))
    verts = tris = 0
    for m in js.get("meshes", []):
        for p in m["primitives"]:
            pos = js["accessors"][p["attributes"]["POSITION"]]
            verts += pos["count"]
            if p.get("indices") is not None:
                tris += js["accessors"][p["indices"]]["count"] // 3
            else:
                tris += pos["count"] // 3
    joints = len(js.get("skins", [{}])[0].get("joints", []))
    return len(js.get("meshes", [])), verts, tris, os.path.getsize(path), joints


def main():
    idx = json.load(open(os.path.join(WORK, "converted", "index.json")))
    # 1. MCD bytes -> textured sizes.
    textured = os.path.join(WORK, "converted-textured")
    n_att = 0
    total_bytes = 0
    for char, data in idx["characters"].items():
        for attire, rec in data["attires"].items():
            fname = os.path.basename(rec["glb"])
            size = os.path.getsize(os.path.join(textured, fname))
            rec["bytes"] = size
            total_bytes += size
            n_att += 1
    # 2. Mallet prop: Cena-towel precedent (character folder) + textured bytes.
    prop = idx["props"]["fiend_mallet"]
    prop["glb"] = "assets/models/2k26/fiend/fiend_mallet_default.glb"
    prop["bytes"] = os.path.getsize(os.path.join(textured,
                                                 "fiend_mallet_default.glb"))
    # 3. YOBJ attires.
    idx["characters"]["brodie_lee"] = {
        "bakedfiles": [], "source": "joemashups-2k19", "game": "2K19",
        "attires": {},
    }
    for (char, attire), (glb, fname, sources, files, notes) in YOBJ.items():
        meshes, verts, tris, nbytes, joints = glb_metrics(
            os.path.join(WORK, "yobj-merged", fname))
        idx["characters"][char]["attires"][attire] = {
            "glb": glb, "meshes": meshes, "verts": verts, "tris": tris,
            "bytes": nbytes, "sources": sources, "files": files,
            "joints": joints, "converter": "yobj2glb (PR #216 pipeline)",
            "notes": notes,
        }
        total_bytes += nbytes
        n_att += 1
    idx["_doc"] = (
        "Wave-3i NXT/early-career mods — GLB conversion manifest. Same schema "
        "as the JOEMASHUPS index. 24 character GLBs from .mcd/.mdl mods "
        "(tools/mcd2glb, PR #221 canonical converter + wave-3i BONE-variant "
        "fix, raw UVs, section-aware LODs) + 6 character GLBs from 2K19 .pac "
        "files (yobj2glb pipeline) + 1 prop (The Fiend's mallet). Bytes are "
        "the pushed (textured) GLB sizes.")
    idx["_totals"] = {"characters": len(idx["characters"]), "glbs": n_att,
                      "bytes": total_bytes}
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        json.dump(idx, f, indent=1, ensure_ascii=False)
        f.write("\n")
    print("WROTE %s (%d characters, %d attires, %d bytes)"
          % (OUT, len(idx["characters"]), n_att, total_bytes))


if __name__ == "__main__":
    main()
