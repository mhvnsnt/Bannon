#!/usr/bin/env python3
"""Convert the pudabrown Hollywood Hogan '98 mod with a source-label fix.

SOURCE DEFECT (in the mod author's file, not the converter): the Hogan
BaseModel/baseModel.mcd carries TWO models named M_Head — model 4 is the
real head (4,035 verts, head-sized bbox) and model 7 is the FULL BODY
(12,755 verts, X +-86, Y 0..1.68) mislabeled M_Head. Both share string
table index 178, so the label cannot be fixed in the binary without
renaming both. The canonical converter's last-wins override kept the
body as M_Head and dropped the real head (and the first conversion had
no M_Body at all — the mod ships no body mesh under its own name).

FIX (source-side, in memory only — the canonical converter is untouched):
parse with the canonical MCD class, assert model 7 is the body-sized
record, rename it to M_Body, then call the canonical build_glb. The
result is Hogan's OWN body + Hogan's OWN head + Hogan's gear, no donor.
"""
import json
import os
import struct
import sys

WORK = os.path.expanduser("~/workspace/bannon-hunt-72/batch-u5")
sys.path.insert(0, os.path.join(WORK, "tools", "mcd2glb"))

from mcd import MCD  # noqa: E402
from mcd2glb import build_glb  # noqa: E402

BASE = os.path.join(WORK, "extracted",
                    "hogan98/958_Hulk_Hogan_2002_nWo/BaseModel/baseModel.mcd")
ATT = os.path.join(WORK, "extracted",
                   "hogan98/958_Hulk_Hogan_2002_nWo/958_Default_Attire/958_Attire.mcd")
OUT = os.path.join(WORK, "converted", "the_vandal_hollywood_hogan_98.glb")


def main():
    base = MCD(BASE)
    att = MCD(ATT)
    heads = [(i, m) for i, m in enumerate(base.models)
             if m["name"] == "M_Head"]
    assert len(heads) == 2, f"expected 2 M_Head models, got {len(heads)}"
    (i4, m4), (i7, m7) = heads
    # model 4 = real head (small, head bbox); model 7 = body (12,755 verts)
    assert m4["verts"] < 6000, f"model 4 not head-sized: {m4['verts']}"
    assert m7["verts"] > 10000, f"model 7 not body-sized: {m7['verts']}"
    assert m7["bbox"][0] < -50, f"model 7 bbox not body-wide: {m7['bbox']}"
    print(f"model {i4}: M_Head real head ({m4['verts']} verts)")
    print(f"model {i7}: M_Head -> M_Body ({m7['verts']} verts, "
          f"bbox X [{m7['bbox'][0]:.1f}, {m7['bbox'][3]:.1f}])")
    m7["name"] = "M_Body"
    path, nm, nv, tris = build_glb(
        [base, att], OUT, "The Vandal (Hollywood Hogan Halloween Havoc 98)")
    print(f"{path}: {nm} meshes, {nv} verts, {tris} tris, "
          f"{os.path.getsize(path)} bytes")
    # refresh the index entry (same schema as batch_convert_u5.py)
    idx_path = os.path.join(WORK, "converted", "index.json")
    idx = json.load(open(idx_path))
    raw = open(OUT, "rb").read()
    jlen = struct.unpack_from("<I", raw, 12)[0]
    js = json.loads(raw[20:20 + jlen])
    accs = js.get("accessors", [])
    verts = tris = 0
    for m in js.get("meshes", []):
        for p in m.get("primitives", []):
            pa = p["attributes"].get("POSITION")
            if pa is not None:
                verts += accs[pa]["count"]
            if "indices" in p:
                tris += accs[p["indices"]]["count"] // 3
    idx["characters"].setdefault(
        "the_vandal", {"bakedfiles": [], "attires": {}})
    idx["characters"]["the_vandal"]["attires"].setdefault(
        "hollywood_hogan_98", {})
    idx["characters"]["the_vandal"]["attires"]["hollywood_hogan_98"].update({
        "glb": "assets/models/2k26/the_vandal/the_vandal_hollywood_hogan_98.glb",
        "meshes": len(js.get("meshes", [])), "verts": verts, "tris": tris,
        "bytes": os.path.getsize(OUT),
        "sources": ["pudabrown-2k26-pwm-free"],
        "files": ["hogan98/958_Hulk_Hogan_2002_nWo/BaseModel/baseModel.mcd",
                  "hogan98/958_Hulk_Hogan_2002_nWo/958_Default_Attire/958_Attire.mcd"],
        "source_files": ["hogan98/958_Hulk_Hogan_2002_nWo/BaseModel/baseModel.mcd",
                         "hogan98/958_Hulk_Hogan_2002_nWo/958_Default_Attire/958_Attire.mcd"],
        "source_fix": "base .mcd model 7 (12,755-vert body mislabeled M_Head) "
                      "renamed to M_Body in memory before build_glb; see "
                      "convert_hogan.py",
    })
    json.dump(idx, open(idx_path, "w"), indent=1)
    print("index updated")


if __name__ == "__main__":
    main()
