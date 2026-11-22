#!/usr/bin/env python3
"""Recolor the Air Jordan base GLB's gear textures to dark steel.

CONTEXT: no free masked-indie-high-flyer mod exists anywhere (Bandido
2K26 paywalled, Bandido 2K19 FKR thread deleted, G1 pack passworded,
Fenix/Puma King/Dralistico/Komander/Vikingo not found). The fallback is
the El Grande Americano mod (the only masked luchador on disk with a
separate M_Mask mesh + mask texture). The PR #268 frame blend was
ATTEMPTED and REFUSED by blend_bodies.py's topology check: male 2K26
M_Body meshes do not share vertex order across base models (Neville
mean 309mm, Finn Balor mean 960mm vs the 100mm bar — the 12,699-vert
count is a tessellation coincidence, not shared topology). So the
distinctness comes from a palette transform instead: the mask/outfit/
jacket/pads/shoes textures are steel-ified (desaturated to 12% chroma,
darkened, blue-steel tinted), turning the red/white/blue eagle
Americana into dark gunmetal — a hooded cult high-flyer, not El Grande
Americano. Skin/head/eyes are untouched; no geometry is invented and
no texture detail is painted — the transform preserves the source art's
luminance structure (the eagle emblem reads as a dark steel emblem).

Only the embedded gear images change; JSON structure, accessors,
skinning and counts are untouched (verified by the gate after).
"""
import io
import json
import os
import struct
import sys

import numpy as np
from PIL import Image

WORK = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(WORK, "converted-textured",
                   "air_jordan_americano_base.glb")
DST = os.path.join(WORK, "converted-textured",
                   "air_jordan_americano_dark.glb")

# Embedded image stems to steel-ify (gear only — never skin/head/eyes).
TARGETS = {"mask_color", "outfit_color", "jacket_color",
           "r_wrist_color", "l_wrist_color",
           "r_kneepad_color", "l_kneepad_color", "shoes_color"}

# Steel transform: keep 12% chroma, darken to 72%, blue-steel tint.
CHROMA_KEEP = 0.12
BRIGHTNESS = 0.72
TINT = np.array([0.90, 0.97, 1.10], dtype=np.float32)


def steelify(im):
    """Apply the dark-steel palette transform, preserving alpha."""
    has_alpha = im.mode in ("RGBA", "LA") or (
        im.mode == "P" and "transparency" in im.info)
    rgb = im.convert("RGBA") if has_alpha else im.convert("RGB")
    a = np.asarray(rgb, dtype=np.float32)
    color = a[..., :3]
    lum = (color[..., 0] * 0.299 + color[..., 1] * 0.587
           + color[..., 2] * 0.114)[..., None]
    out = (lum + CHROMA_KEEP * (color - lum)) * BRIGHTNESS * TINT
    a[..., :3] = np.clip(out, 0, 255)
    return Image.fromarray(a.astype(np.uint8),
                           "RGBA" if has_alpha else "RGB")


def main():
    raw = open(SRC, "rb").read()
    magic, _ver, _length = struct.unpack_from("<III", raw, 0)
    assert magic == 0x46546C67, "not a GLB"
    jlen, _jt = struct.unpack_from("<II", raw, 12)
    js = json.loads(raw[20:20 + jlen])
    boff = 20 + jlen
    blen, _bt = struct.unpack_from("<II", raw, boff)
    binary = raw[boff + 8:boff + 8 + blen]

    # New bytes per bufferView index (only target images change).
    new_bv_bytes = {}
    for img in js.get("images", []):
        name = img.get("name")
        if name not in TARGETS:
            continue
        bv = js["bufferViews"][img["bufferView"]]
        off = bv.get("byteOffset", 0)
        data = binary[off:off + bv["byteLength"]]
        im = Image.open(io.BytesIO(data))
        im.load()
        mime = img.get("mimeType", "image/jpeg")
        out_im = steelify(im)
        buf = io.BytesIO()
        if mime == "image/png" or out_im.mode == "RGBA":
            out_im.save(buf, "PNG")
            img["mimeType"] = "image/png"
        else:
            out_im.convert("RGB").save(buf, "JPEG", quality=92)
            img["mimeType"] = "image/jpeg"
        new_bv_bytes[img["bufferView"]] = buf.getvalue()
        print(f"  steelified {name}: {len(data)} -> "
              f"{len(buf.getvalue())} bytes ({mime})")
    assert new_bv_bytes, "no target images found!"

    # Repack the BIN chunk: bufferViews in order, 4-byte aligned.
    new_bin = bytearray()
    for i, bv in enumerate(js["bufferViews"]):
        off = bv.get("byteOffset", 0)
        data = new_bv_bytes.get(
            i, binary[off:off + bv["byteLength"]])
        while len(new_bin) % 4:
            new_bin.append(0)
        bv["byteOffset"] = len(new_bin)
        bv["byteLength"] = len(data)
        new_bin += data
    while len(new_bin) % 4:
        new_bin.append(0)

    jbytes = json.dumps(js, separators=(",", ":")).encode()
    while len(jbytes) % 4:
        jbytes += b" "
    total = 12 + 8 + len(jbytes) + 8 + len(new_bin)
    out = bytearray()
    out += struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A)
    out += jbytes
    out += struct.pack("<II", len(new_bin), 0x004E4942)
    out += new_bin
    open(DST, "wb").write(bytes(out))
    print(f"wrote {DST} ({len(out):,} bytes)")


if __name__ == "__main__":
    main()
