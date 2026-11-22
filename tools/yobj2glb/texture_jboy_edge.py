#!/usr/bin/env python3
"""Texture JBOY/YOBJ GLBs for Edge (wave 3f), base color only, v1.

Generalizes the Gangrel jboy_texture.py (PR #216): the mesh->texture
map is a JSON file, so every Edge variant (Edge '00, 9-pack colors,
camo) reuses one script with its own decoded map. DDS -> JPEG q88 when
opaque, PNG when the alpha channel is real; max dimension 2048.

Map JSON format: { "<glb file>": { "<mesh index>": "<dds stem>" |
null | {"flat": [r, g, b, a]} } }
  stem  -> embed <stem>.dds from --dds-dir as baseColorTexture
  null  -> flat mouth color (cmm_mouth is a shared game texture, not in
           the .pac — same fallback as the Gangrel lane)
  flat  -> flat baseColorFactor (for parts whose texture is missing
           from the .pac, e.g. eyelash)

Usage:
  texture_jboy_edge.py --dds-dir <000A dir> --glb-dir <raw GLBs>
      --out-dir <textured GLBs> --map <map.json>
"""
import argparse
import io
import json
import os
import struct

from PIL import Image

MAX_DIM = 2048
JPEG_Q = 88

FLAT_MOUTH = (0.25, 0.08, 0.10, 1.0)  # dark mouth interior (fix-lane mouthbag)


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


def convert_texture(dds_lookup, stem):
    """DDS -> (bytes, mime, has_alpha). dds_lookup maps stem -> path."""
    src = dds_lookup[stem]
    im = Image.open(src)
    if max(im.size) > MAX_DIM:
        im.thumbnail((MAX_DIM, MAX_DIM), Image.LANCZOS)
    alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").getchannel("A")
        lo, hi = a.getextrema()
        alpha = lo < 250  # real transparency only
    if alpha:
        out = io.BytesIO()
        im.convert("RGBA").save(out, "PNG", optimize=True)
        return out.getvalue(), "image/png", True
    out = io.BytesIO()
    im.convert("RGB").save(out, "JPEG", quality=JPEG_Q, optimize=True)
    return out.getvalue(), "image/jpeg", False


def texture_glb(in_path, out_path, dds_lookup, mapping):
    gltf, buf = read_glb(in_path)
    # one embedded image per distinct texture stem
    images = {}  # stem -> (texture index, has_alpha)
    for v in mapping.values():
        if not isinstance(v, str):
            continue
        if v in images:
            continue
        data, mime, alpha = convert_texture(dds_lookup, v)
        off = len(buf)
        buf += data
        buf += b"\0" * (-len(buf) % 4)
        bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        gltf.setdefault("bufferViews", []).append(bv)
        bvi = len(gltf["bufferViews"]) - 1
        gltf.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": mime, "name": v})
        ii = len(gltf["images"]) - 1
        gltf.setdefault("textures", []).append(
            {"source": ii, "sampler": 0})
        ti = len(gltf["textures"]) - 1
        images[v] = (ti, alpha)
        print(f"  {v}: {len(data)/1024:.0f} KB {mime}"
              f"{' ALPHA' if alpha else ''} -> texture {ti}")
    gltf.setdefault("samplers", []).append(
        {"magFilter": 9729, "minFilter": 9987,
         "wrapS": 10497, "wrapT": 10497})
    # wire materials: mesh i uses material i (converter emits 1:1)
    n_flat = 0
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        mat_i = prim["material"]
        mat = gltf["materials"][mat_i]
        v = mapping.get(str(mi), mapping.get(mi))
        pbr = mat.setdefault("pbrMetallicRoughness", {})
        if v is None:
            pbr["baseColorFactor"] = list(FLAT_MOUTH)
            pbr.pop("baseColorTexture", None)
            n_flat += 1
            print(f"  mesh {mi} {mesh.get('name')}: FLAT mouth")
        elif isinstance(v, dict) and "flat" in v:
            pbr["baseColorFactor"] = list(v["flat"])
            pbr.pop("baseColorTexture", None)
            n_flat += 1
            print(f"  mesh {mi} {mesh.get('name')}: FLAT {v['flat']}")
        else:
            ti, alpha = images[v]
            pbr["baseColorTexture"] = {"index": ti}
            pbr["baseColorFactor"] = [1.0, 1.0, 1.0, 1.0]
            if alpha:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            print(f"  mesh {mi} {mesh.get('name')}: {v}"
                  f"{' (alpha MASK)' if alpha else ''}")
        pbr["metallicFactor"] = 0.0
        pbr["roughnessFactor"] = 0.8
    gltf["buffers"][0]["byteLength"] = len(buf)
    write_glb(out_path, gltf, buf)
    print(f"  -> {out_path} ({os.path.getsize(out_path):,} B, "
          f"{n_flat} flat)")


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--dds-dir", required=True, action="append",
                    help="DDS directory; repeatable (later dirs win on "
                         "a stem collision). A .pac may split textures "
                         "across 000A + 000C — pass both.")
    ap.add_argument("--glb-dir", required=True)
    ap.add_argument("--out-dir", required=True)
    ap.add_argument("--map", required=True, help="mesh->texture map JSON")
    args = ap.parse_args()
    os.makedirs(args.out_dir, exist_ok=True)
    # stem -> path lookup across all DDS dirs (later dirs win)
    dds_lookup = {}
    for d in args.dds_dir:
        for fn in os.listdir(d):
            if fn.lower().endswith(".dds"):
                dds_lookup[os.path.splitext(fn)[0]] = os.path.join(d, fn)
    with open(args.map) as f:
        maps = json.load(f)
    for name, mapping in sorted(maps.items()):
        print(f"=== {name} ===")
        for v in mapping.values():
            if isinstance(v, str) and v not in dds_lookup:
                raise SystemExit(
                    f"texture {v}.dds not found in any --dds-dir")
        texture_glb(os.path.join(args.glb_dir, name),
                    os.path.join(args.out_dir, name),
                    dds_lookup, mapping)


if __name__ == "__main__":
    main()
