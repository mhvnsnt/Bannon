#!/usr/bin/env python3
"""Texture the Gangrel JBOY GLBs (base color only, v1).

Reads the DDS textures the .pac unpacked (jboy/pac-out/.../000A/) and
embeds them into the three raw GLBs, following the texture bindings
decoded from each model's own material param records (see
JBOY_PROGRESS.md for the decode). DDS -> JPEG q88 when opaque,
PNG when the alpha channel is real; max dimension 2048. Same
conversion approach as texture_glbs.py (the .mcd fix lane).

Texture map (mesh index -> DDS stem; FLAT = flat baseColorFactor):
  main (gangrel_raw.glb, 17 meshes):
    0 head, 1-9 all_color, 10-11 eye, 12 eye_ov, 13-14 all_color,
    15 FLAT mouth (cmm_mouth is a shared game texture, not in the .pac),
    16 head
  hair (gangrel_hair_raw.glb, 2 meshes):
    0 hair, 1 hair (scalp cap has no color texture of its own)
  gear (gangrel_gear_raw.glb, 5 meshes):
    0-4 color

Normals (_n) + metal/rough (_mr) are a follow-up (DXT5nm swizzle);
v1 ships base color only, matching the fix lane's v1 scope.

Usage: jboy_texture.py   (paths are relative to this script's dir)
"""
import json
import os
import struct
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
JBOY = os.path.join(HERE, "jboy")
DDS_DIR = os.path.join(JBOY, "pac-out", "ch70602", "EMD ", "00070602", "000A")
MAX_DIM = 2048
JPEG_Q = 88

FLAT_MOUTH = (0.25, 0.08, 0.10, 1.0)  # dark mouth interior (fix-lane mouthbag)

MAPS = {
    "gangrel_raw.glb": {
        0: "head", 1: "all_color", 2: "all_color", 3: "all_color",
        4: "all_color", 5: "all_color", 6: "all_color", 7: "all_color",
        8: "all_color", 9: "all_color", 10: "eye", 11: "eye",
        12: "eye_ov", 13: "all_color", 14: "all_color",
        15: None, 16: "head",
    },
    "gangrel_hair_raw.glb": {0: "hair", 1: "hair"},
    "gangrel_gear_raw.glb": {0: "color", 1: "color", 2: "color",
                             3: "color", 4: "color"},
}

OUT_NAMES = {
    "gangrel_raw.glb": "gangrel.glb",
    "gangrel_hair_raw.glb": "gangrel_hair.glb",
    "gangrel_gear_raw.glb": "gangrel_gear.glb",
}


def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]  # BIN chunk length (NOT +4!)
    buf = bytearray(d[bo + 8:bo + 8 + bl])
    assert len(buf) == bl, f"truncated BIN: {len(buf)} != {bl}"
    return gltf, buf


def write_glb(path, gltf, buf):
    jb = json.dumps(gltf, separators=(",", ":")).encode()
    jb += b" " * (-len(jb) % 4)
    buf = bytes(buf)
    buf += b"\0" * (-len(buf) % 4)
    total = 12 + 8 + len(jb) + 8 + len(buf)
    with open(path, "wb") as f:
        f.write(b"glTF" + struct.pack("<II", 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A) + jb)
        f.write(struct.pack("<II", len(buf), 0x004E4942) + buf)


def convert_texture(stem):
    """DDS -> (bytes, mime). JPEG q88 if opaque, PNG if real alpha."""
    src = os.path.join(DDS_DIR, stem + ".dds")
    im = Image.open(src)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
    alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").getchannel("A")
        lo, hi = a.getextrema()
        alpha = lo < 250  # real transparency only
    import io
    if alpha:
        out = io.BytesIO()
        im.convert("RGBA").save(out, "PNG", optimize=True)
        return out.getvalue(), "image/png", True
    out = io.BytesIO()
    im.convert("RGB").save(out, "JPEG", quality=JPEG_Q, optimize=True)
    return out.getvalue(), "image/jpeg", False


def texture_glb(in_name):
    in_path = os.path.join(JBOY, in_name)
    out_path = os.path.join(JBOY, OUT_NAMES[in_name])
    gltf, buf = read_glb(in_path)
    mapping = MAPS[in_name]
    # one embedded image per distinct texture stem
    images = {}  # stem -> (image index, has_alpha)
    for stem in sorted(set(v for v in mapping.values() if v)):
        data, mime, alpha = convert_texture(stem)
        off = len(buf)
        buf += data
        buf += b"\0" * (-len(buf) % 4)
        bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        gltf.setdefault("bufferViews", []).append(bv)
        bvi = len(gltf["bufferViews"]) - 1
        gltf.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": mime, "name": stem})
        ii = len(gltf["images"]) - 1
        gltf.setdefault("textures", []).append(
            {"source": ii, "sampler": 0})
        ti = len(gltf["textures"]) - 1
        images[stem] = (ti, alpha)
        print(f"  {stem}: {len(data)/1024:.0f} KB {mime}"
              f"{' ALPHA' if alpha else ''} -> texture {ti}")
    gltf.setdefault("samplers", []).append(
        {"magFilter": 9729, "minFilter": 9987,
         "wrapS": 10497, "wrapT": 10497})
    # wire materials: mesh i uses material i (converter emits 1:1)
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        mat_i = prim["material"]
        mat = gltf["materials"][mat_i]
        stem = mapping.get(mi)
        pbr = mat.setdefault("pbrMetallicRoughness", {})
        if stem is None:
            pbr["baseColorFactor"] = list(FLAT_MOUTH)
            pbr.pop("baseColorTexture", None)
            print(f"  mesh {mi} {mesh.get('name')}: FLAT mouth "
                  f"{FLAT_MOUTH} (cmm_mouth not in .pac)")
        else:
            ti, alpha = images[stem]
            pbr["baseColorTexture"] = {"index": ti}
            pbr["baseColorFactor"] = [1.0, 1.0, 1.0, 1.0]
            if alpha:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            print(f"  mesh {mi} {mesh.get('name')}: {stem}"
                  f"{' (alpha MASK)' if alpha else ''}")
        pbr["metallicFactor"] = 0.0
        pbr["roughnessFactor"] = 0.8
    gltf["buffers"][0]["byteLength"] = len(buf)
    write_glb(out_path, gltf, buf)
    print(f"  -> {out_path} ({os.path.getsize(out_path):,} B)")


def main():
    for name in ["gangrel_raw.glb", "gangrel_hair_raw.glb",
                 "gangrel_gear_raw.glb"]:
        print(f"=== {name} ===")
        texture_glb(name)


if __name__ == "__main__":
    main()
