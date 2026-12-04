#!/usr/bin/env python3
"""Texture the Nakamura 2K23-port (2K19 .pac) raw GLBs.

Maps decoded from each YOBJ's own material param records (decode_params.py
output, 2026-11-22). DDS -> JPEG q88 when opaque, PNG when the alpha channel
is real; max dimension 2048; base color only (normals/_mr follow-up),
same conversion as tools-yobj2glb/jboy_texture.py (Gangrel driver).

Maps (mesh index -> DDS stem; None = FLAT mouth; ("FLAT", rgba) = flat color):
  main 50602 (11 meshes): 0 head, 1 all_color, 2 all_color, 3 eye, 4 eye,
    5 eye_ov, 6 all_color, 7-8 FLAT mouth (cmm_mouth shared, not in .pac),
    9 l_wrist, 10 FLAT dark (swtbm_head sweat-mask cap, 28 verts)
  main 50604 (9 meshes): same minus 9-10
  hair 2715: 0 hair, 1 hair (scalp cap, Gangrel-proven)
  eyelash 4E22: 0 eyelash
  gear 5601: 0 l_a_acce, 1 r_a_acce, 2 tights, 3 shoes
  jacket 5602: 0 jacket
  h_other 61A6: 0 h_other

Usage: python3 nakamura_texture.py
Outputs into yobj-textured/.
"""
import io
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "tools-yobj2glb"))
from jboy_texture import read_glb, write_glb, FLAT_MOUTH  # noqa: E402
from PIL import Image  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
RAW = os.path.join(HERE, "yobj-raw")
OUT = os.path.join(HERE, "yobj-textured")
MAX_DIM = 2048
JPEG_Q = 88
FLAT_DARK = (0.12, 0.12, 0.12, 1.0)

MAPS = {
    "50602_0000": {0: "head", 1: "all_color", 2: "all_color", 3: "eye",
                   4: "eye", 5: "eye_ov", 6: "all_color", 7: None, 8: None,
                   9: "l_wrist", 10: ("FLAT", FLAT_DARK)},
    "50604_0000": {0: "head", 1: "all_color", 2: "all_color", 3: "eye",
                   4: "eye", 5: "eye_ov", 6: "all_color", 7: None, 8: None},
    "2715": {0: "hair", 1: "hair"},
    "4E22": {0: "eyelash"},
    "5601": {0: "l_a_acce", 1: "r_a_acce", 2: "tights", 3: "shoes"},
    "5602": {0: "jacket"},
    "61A6": {0: "h_other"},
}

# (raw stem, pac) pairs to texture
JOBS = [
    ("50602_0000", "50602"), ("50602_2715", "50602"), ("50602_4E22", "50602"),
    ("50602_5601", "50602"), ("50602_61A6", "50602"),
    ("50604_0000", "50604"), ("50604_2715", "50604"), ("50604_4E22", "50604"),
    ("50604_5601", "50604"), ("50604_5602", "50604"), ("50604_61A6", "50604"),
]


def dds_dir(pac):
    return os.path.join(HERE, "unpacked", pac, f"ch{pac}", "EMD ",
                        f"000{pac}", "000A")


def convert_texture(ddsdir, stem):
    src = os.path.join(ddsdir, stem + ".dds")
    im = Image.open(src)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
    alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").getchannel("A")
        lo, hi = a.getextrema()
        alpha = lo < 250
    if alpha:
        out = io.BytesIO()
        im.convert("RGBA").save(out, "PNG", optimize=True)
        return out.getvalue(), "image/png", True
    out = io.BytesIO()
    im.convert("RGB").save(out, "JPEG", quality=JPEG_Q, optimize=True)
    return out.getvalue(), "image/jpeg", False


def texture_one(stem, pac):
    in_path = os.path.join(RAW, stem + ".glb")
    out_path = os.path.join(OUT, stem + ".glb")
    key = stem.split("_", 1)[1] if stem.startswith(("50602_", "50604_")) else stem
    if stem in MAPS:
        mapping = MAPS[stem]
    else:
        mapping = MAPS[key]
    dd = dds_dir(pac)
    gltf, buf = read_glb(in_path)
    images = {}
    for v in sorted(set(x for x in mapping.values() if isinstance(x, str))):
        data, mime, alpha = convert_texture(dd, v)
        off = len(buf)
        buf += data
        buf += b"\0" * (-len(buf) % 4)
        gltf.setdefault("bufferViews", []).append(
            {"buffer": 0, "byteOffset": off, "byteLength": len(data)})
        bvi = len(gltf["bufferViews"]) - 1
        gltf.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": mime, "name": v})
        ii = len(gltf["images"]) - 1
        gltf.setdefault("textures", []).append({"source": ii, "sampler": 0})
        ti = len(gltf["textures"]) - 1
        images[v] = (ti, alpha)
        print(f"  {v}: {len(data)/1024:.0f} KB {mime}"
              f"{' ALPHA' if alpha else ''} -> texture {ti}")
    gltf.setdefault("samplers", []).append(
        {"magFilter": 9729, "minFilter": 9987,
         "wrapS": 10497, "wrapT": 10497})
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        mat = gltf["materials"][prim["material"]]
        val = mapping.get(mi)
        pbr = mat.setdefault("pbrMetallicRoughness", {})
        if val is None:
            pbr["baseColorFactor"] = list(FLAT_MOUTH)
            pbr.pop("baseColorTexture", None)
            print(f"  mesh {mi} {mesh.get('name')}: FLAT mouth")
        elif isinstance(val, tuple):
            pbr["baseColorFactor"] = list(val[1])
            pbr.pop("baseColorTexture", None)
            print(f"  mesh {mi} {mesh.get('name')}: FLAT {val[1]}")
        else:
            ti, alpha = images[val]
            pbr["baseColorTexture"] = {"index": ti}
            pbr["baseColorFactor"] = [1.0, 1.0, 1.0, 1.0]
            if alpha:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            print(f"  mesh {mi} {mesh.get('name')}: {val}"
                  f"{' (alpha MASK)' if alpha else ''}")
        pbr["metallicFactor"] = 0.0
        pbr["roughnessFactor"] = 0.8
    gltf["buffers"][0]["byteLength"] = len(buf)
    write_glb(out_path, gltf, buf)
    print(f"  -> {out_path} ({os.path.getsize(out_path):,} B)")


def main():
    os.makedirs(OUT, exist_ok=True)
    for stem, pac in JOBS:
        print(f"=== {stem} (pac {pac}) ===")
        texture_one(stem, pac)
    print("DONE")


if __name__ == "__main__":
    main()
