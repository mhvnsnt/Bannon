#!/usr/bin/env python3
"""Lane (b)2 — convert the 14 female-ref .mcds + 5 pre-extracted models
with the FIXED repo-head converter (conv-tools/: ZYX euler, 3-variant BONE
detection, BLENDINDICES skin path, OOM cap).

Outputs:
  converted-femref/<slug>/base.glb            (14 female refs, base-only)
  converted-prex/<slug>/<attire>.glb          (5 pre-extracted, base+attire)
  converted-new-manifest.json                 (meshes/verts/tris/joints)
"""
import json, os, sys

W = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(W, "conv-tools"))
from mcd import MCD
from mcd2glb import build_glb

TEX = os.path.join(W, "tex", "bakedfile01", "Characters")
PREX = os.path.expanduser("~/workspace/2k26-preextracted-hunt/extracted")
OUT_REF = os.path.join(W, "converted-femref")
OUT_PREX = os.path.join(W, "converted-prex")

FEMREFS = [
    ("260_Referee_F_00", "referee_f_00"),
    ("260_Referee_F_20", "referee_f_20"),
    ("260_Referee_F_30", "referee_f_30"),
    ("260_Referee_F_40", "referee_f_40"),
    ("260_Referee_F_50", "referee_f_50"),
    ("260_Referee_F_60", "referee_f_60"),
    ("260_Referee_F_70", "referee_f_70"),
    ("260_Referee_F_80", "referee_f_80"),
    ("260_Referee_F_90", "referee_f_90"),
    ("261_Referee_F_2_00", "referee_f_2_00"),
    ("261_Referee_F_2_10", "referee_f_2_10"),
    ("261_Referee_F_2_20", "referee_f_2_20"),
    ("261_Referee_F_2_30", "referee_f_2_30"),
    ("261_Referee_F_2_40", "referee_f_2_40"),
]

PREX_MODELS = [
    # (slug, attire, base_mcd, attire_mcd)
    ("goldust", "default_attire",
     os.path.join(PREX, "goldust/goldust/BaseModel/baseModel.mcd"),
     os.path.join(PREX, "goldust/goldust/1509_Alt_Attire/1509_Attire.mcd")),
    ("daniel_garcia", "default_attire",
     os.path.join(PREX, "daniel_garcia/Daniel Garcia by JoeMashups/BaseModel/baseModel.mcd"),
     os.path.join(PREX, "daniel_garcia/Daniel Garcia by JoeMashups/536_Alt_Attire/536_Attire.mcd")),
    ("eddie_guerrero", "summerslam_2005",
     os.path.join(PREX, "eddie_ss2005/118_Eddie_Guerrero_2018Eddie_Guerrero__summerslam_2005/BaseModel/baseModel.mcd"),
     os.path.join(PREX, "eddie_ss2005/118_Eddie_Guerrero_2018Eddie_Guerrero__summerslam_2005/118_WM20/118_Attire.mcd")),
    ("shawn_michaels", "survivor_series_1997",
     os.path.join(PREX, "hbk_ss97/Shawn Michaels survivor series 1997 backport from 2k26 to wwe2k25/365_Shawn_Michaels_2005/BaseModel/baseModel.mcd"),
     os.path.join(PREX, "hbk_ss97/Shawn Michaels survivor series 1997 backport from 2k26 to wwe2k25/365_Shawn_Michaels_2005/365_WM21/365_Attire.mcd")),
    ("kelly_kelly", "2k26_stock",
     os.path.join(PREX, "kelly_kelly/Kelly Kelly 2k26 Backport/147_Stephanie_McMahon_2018/BaseModel/baseModel.mcd"),
     os.path.join(PREX, "kelly_kelly/Kelly Kelly 2k26 Backport/147_Stephanie_McMahon_2018/147_Default_Attire/147_Attire.mcd")),
]


def glb_joints(path):
    import struct
    with open(path, "rb") as f:
        data = f.read(12)
        magic, ver, length = struct.unpack("<III", data)
        jlen = struct.unpack("<I", f.read(4))[0]
        f.read(4)
        js = json.loads(f.read(jlen))
    skins = js.get("skins", [])
    return len(skins[0]["joints"]) if skins else 0


def main():
    manifest = {"femref": {}, "prex": {}, "failures": []}
    n = 0
    for char_dir, slug in FEMREFS:
        mcd_path = os.path.join(TEX, char_dir, "BaseModel", "baseModel.mcd")
        outdir = os.path.join(OUT_REF, slug)
        os.makedirs(outdir, exist_ok=True)
        out = os.path.join(outdir, "base.glb")
        try:
            _, nm, nv, tris = build_glb([MCD(mcd_path)], out, slug)
            manifest["femref"][slug] = {
                "glb": os.path.relpath(out, W), "meshes": nm, "verts": nv,
                "tris": tris, "joints": glb_joints(out),
                "bytes": os.path.getsize(out),
                "source": f"bakedfile01/Characters/{char_dir}/BaseModel/baseModel.mcd"}
            n += 1
            print(f"OK  {slug}/base: {nm} meshes {nv} verts {tris} tris "
                  f"{manifest['femref'][slug]['joints']} joints", flush=True)
        except Exception as e:
            manifest["failures"].append({"slug": slug, "error": repr(e)})
            print(f"FAIL {slug}: {e!r}", flush=True)
    for slug, attire, base, att in PREX_MODELS:
        outdir = os.path.join(OUT_PREX, slug)
        os.makedirs(outdir, exist_ok=True)
        out = os.path.join(outdir, attire + ".glb")
        try:
            _, nm, nv, tris = build_glb([MCD(base), MCD(att)], out, slug)
            manifest["prex"][f"{slug}/{attire}"] = {
                "glb": os.path.relpath(out, W), "meshes": nm, "verts": nv,
                "tris": tris, "joints": glb_joints(out),
                "bytes": os.path.getsize(out),
                "sources": [os.path.relpath(base, PREX),
                            os.path.relpath(att, PREX)]}
            n += 1
            print(f"OK  {slug}/{attire}: {nm} meshes {nv} verts {tris} tris "
                  f"{manifest['prex'][f'{slug}/{attire}']['joints']} joints",
                  flush=True)
        except Exception as e:
            manifest["failures"].append({"slug": slug, "error": repr(e)})
            print(f"FAIL {slug}/{attire}: {e!r}", flush=True)
    json.dump(manifest, open(os.path.join(W, "converted-new-manifest.json"), "w"),
              indent=2)
    print(f"DONE: {n} GLBs, {len(manifest['failures'])} failures")


if __name__ == "__main__":
    main()
