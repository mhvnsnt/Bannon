#!/usr/bin/env python3
"""Texture the converted Eddie 2K22 GLB from the self-downloaded Zeyrox
2K22 Eddie SummerSlam 05 mod DDS files (PWM id 6343, downloaded to
donors/pwm6343/ — the mod's .mdl files are byte-identical to the repo's,
so its textures are UV-compatible with the repo geometry).

Adapted from tools/mcd2glb/texture_glbs.py (same GLB mechanics: embed
DDS->JPEG/PNG as glTF images, one material per part, strip COLOR_0).
Tights use the ORIGINAL tights_color here — the red-scorpion retexture
is a separate pass (make_black_tiger22.py).
"""
import io
import json
import os
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dds_load import load_dds_image  # noqa: E402

from PIL import Image  # noqa: E402

PRIOR = "/home/hatch/workspace/bannon-era-attires/black-tiger"
WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
EDDIE = os.path.join(
    PRIOR,
    "donors", "pwm6343",
    "118_Eddie_Guerrero_2018_Zeyrox", "_mods", "Characters",
    "118_Eddie_Guerrero_2018")
BASE_TEX = os.path.join(EDDIE, "BaseModel", "Textures")
ATT_TEX = os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures")
MAX_DIM = 2048
JPEG_Q = 88

# mesh part (norm, M_ stripped, lower) -> (dds path or None, flat rgb)
MAP = {
    "body": (os.path.join(BASE_TEX, "body_color.dds"), None),
    "head": (os.path.join(BASE_TEX, "head_color.dds"), None),
    "eye": (os.path.join(BASE_TEX, "eye_color.dds"), None),
    "transb_eyelash": (None, (0.02, 0.02, 0.02)),  # no eyelash tex in 2K22 mod
    "eyelash": (None, (0.02, 0.02, 0.02)),
    "transb_eyeshadow": (None, (0.10, 0.06, 0.05)),
    "head_caruncle": (os.path.join(BASE_TEX, "head_color.dds"), None),
    "l_a_acce": (os.path.join(ATT_TEX, "l_a_acce_color.dds"), None),
    "r_a_acce": (os.path.join(ATT_TEX, "r_a_acce_color.dds"), None),
    "shoes": (os.path.join(ATT_TEX, "shoes_color.dds"), None),
    "tights": (os.path.join(ATT_TEX, "tights_color.dds"), None),
    "hair": (None, (0.05, 0.04, 0.035)),          # Eddie: black hair
    "teeth": (None, (0.92, 0.90, 0.84)),
    "tongue": (None, (0.45, 0.10, 0.12)),
    "mouthbag": (None, (0.10, 0.05, 0.05)),
}
DEFAULT_FLAT = (0.16, 0.16, 0.17)


def convert_texture(path):
    im = load_dds_image(path)
    if max(im.size) > MAX_DIM:
        im = im.resize((max(1, im.width * MAX_DIM // max(im.size)),
                        max(1, im.height * MAX_DIM // max(im.size))),
                       Image.LANCZOS)
    has_alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").split()[3]
        mn, _mx = a.getextrema()
        has_alpha = mn < 250
    buf = io.BytesIO()
    if has_alpha:
        im.convert("RGBA").save(buf, "PNG", optimize=True)
        mime = "image/png"
    else:
        im.convert("RGB").save(buf, "JPEG", quality=JPEG_Q, optimize=True)
        mime = "image/jpeg"
    return buf.getvalue(), mime, has_alpha


def read_glb(path):
    data = open(path, "rb").read()
    magic, version, _total = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, _bt = struct.unpack("<II", data[off:off + 8])
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def write_glb(path, js, bin_data):
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    b = bin_data + b"\x00" * (-len(bin_data) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)


def norm_mesh(name):
    n = name.lower()
    if n.startswith("m_"):
        n = n[2:]
    if ":" in n:
        n = n.split(":", 1)[0]
    return n


def texture_glb(src, dst, tex_overrides=None):
    """tex_overrides: part -> (dds_path or PIL Image, flat) to swap textures."""
    tex_overrides = tex_overrides or {}
    js, bin_data = read_glb(src)
    new_bin = bytearray(bin_data)
    buffer_views = js.setdefault("bufferViews", [])
    images = js.setdefault("images", [])
    textures = js.setdefault("textures", [])
    samplers = js.setdefault("samplers", [])
    if not samplers:
        samplers.append({"magFilter": 9729, "minFilter": 9987,
                         "wrapS": 10497, "wrapT": 10497})
    materials = []
    img_cache = {}

    def image_bytes_for(spec):
        if isinstance(spec, Image.Image):
            im = spec
            if max(im.size) > MAX_DIM:
                im = im.resize((max(1, im.width * MAX_DIM // max(im.size)),
                                max(1, im.height * MAX_DIM // max(im.size))),
                               Image.LANCZOS)
            buf = io.BytesIO()
            im.convert("RGB").save(buf, "JPEG", quality=JPEG_Q, optimize=True)
            return buf.getvalue(), "image/jpeg", False
        return convert_texture(spec)

    def texture_index(spec, part):
        key = spec if isinstance(spec, str) else id(spec)
        if key in img_cache:
            return img_cache[key]
        data, mime, has_alpha = image_bytes_for(spec)
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        offset = len(new_bin)
        new_bin.extend(data)
        bv = len(buffer_views)
        buffer_views.append({"buffer": 0, "byteOffset": offset,
                             "byteLength": len(data)})
        img = len(images)
        images.append({"bufferView": bv, "mimeType": mime,
                       "name": part + "_color"})
        tex = len(textures)
        textures.append({"sampler": 0, "source": img})
        img_cache[key] = (tex, has_alpha)
        return tex, has_alpha

    mat_cache = {}
    log = {"textured": [], "flat": []}

    def material_for(part):
        if part in mat_cache:
            return mat_cache[part]
        dds, flat = tex_overrides.get(part, MAP.get(part, (None, DEFAULT_FLAT)))
        if dds is not None:
            tex, has_alpha = texture_index(dds, part)
            mat = {"name": "jm_" + part,
                   "pbrMetallicRoughness": {
                       "baseColorFactor": [1, 1, 1, 1],
                       "baseColorTexture": {"index": tex},
                       "metallicFactor": 0.0, "roughnessFactor": 0.8}}
            if has_alpha:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            log["textured"].append(part)
        else:
            mat = {"name": "jm_" + part + "_flat",
                   "pbrMetallicRoughness": {
                       "baseColorFactor": [flat[0], flat[1], flat[2], 1],
                       "metallicFactor": 0.0, "roughnessFactor": 0.8}}
            log["flat"].append(part)
        materials.append(mat)
        mat_cache[part] = len(materials) - 1
        return mat_cache[part]

    stripped = 0
    for mesh in js.get("meshes", []):
        part = norm_mesh(mesh["name"])
        mi = material_for(part)
        for prim in mesh["primitives"]:
            prim["material"] = mi
            if "COLOR_0" in prim["attributes"]:
                del prim["attributes"]["COLOR_0"]
                stripped += 1
    log["color0_stripped"] = stripped
    js["materials"] = materials
    js["buffers"][0]["byteLength"] = len(new_bin)
    write_glb(dst, js, bytes(new_bin))
    log["out_bytes"] = os.path.getsize(dst)
    return log


if __name__ == "__main__":
    src = os.path.join(WORK, "converted", "eddie_2k22_base.glb")
    dst = os.path.join(WORK, "converted", "eddie_2k22_textured.glb")
    log = texture_glb(src, dst)
    print(json.dumps(log, indent=1))
