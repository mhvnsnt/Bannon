#!/usr/bin/env python3
"""Build Black Tiger I (Mark Rocco) + III (Silver King) GLBs.

Same pipeline as the prior lane (make_black_tiger22.py): start from the
clean grafted GLB (prior lane, orphan hair removed, DIMMA mask grafted,
untextured), re-texture via texture_eddie22.texture_glb with painted
overrides, strip vector weights.

Painting is done by TRIANGLE RASTERIZATION in UV space: each mesh triangle
is classified by its 3D centroid (position on the body), so the paint lands
exactly where the reference shows it regardless of the UV island layout.

References (verified, see WORKLOG.md):
  I   - eBay trading card + shuaijiao photo: black singlet, black tights
        with a big silver inverted triangle at the front waist + tall
        silver triangles down the front of each leg, wide silver belt,
        silver/white boots, white wrist tape, black mask with gold
        patterns + gold forehead star (DIMMA mask carries a gold
        forehead emblem already; no star painted).
  III - Fire Pro Wrestling Returns sprite (Steam Workshop 1095479585,
        full-body, derived from the real attire) + SmackDown Hotel
        profile: black singlet with silver chest chevron, black tights
        with red outer-thigh designs + silver waist V, GOLD boots,
        white wrist tape, dark mask with gold markings (DIMMA as-is).

Usage: python3 make_black_tiger_i_iii.py [i|iii|both]
Writes converted/black_tiger_i.glb + converted/black_tiger_iii.glb
(+ intermediate textured GLBs) and renders/*_paint_proof.png.
"""
import json
import os
import struct
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from dds_load import load_dds_image  # noqa: E402
import texture_eddie22 as texture_eddie  # noqa: E402

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PRIOR = "/home/hatch/workspace/bannon-era-attires/black-tiger"
CLEAN = os.path.join(PRIOR, "converted", "black_tiger_2k22_clean.glb")
EDDIE = os.path.join(
    PRIOR, "donors", "pwm6343",
    "118_Eddie_Guerrero_2018_Zeyrox", "_mods", "Characters",
    "118_Eddie_Guerrero_2018")
ATT_TEX = os.path.join(EDDIE, "118_Alt_Attire_2005", "Textures")
BASE_TEX = os.path.join(EDDIE, "BaseModel", "Textures")
MASK_DDS = os.path.join(
    PRIOR, "donors", "dimma_extracted", "ch11802", "EMD ",
    "00011802", "000A", "mask.dds")
STRIP = "/home/hatch/workspace/bannon-idle-rig-fix/tools/strip_vector_weights.py"

BLACK = (14, 14, 16)
SILVER = (208, 208, 215)
RED = (198, 24, 32)
GOLD = (212, 175, 55)


# ---------------------------------------------------------------- GLB io
def read_glb(path):
    data = open(path, "rb").read()
    magic, version, _t = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, _bt = struct.unpack("<II", data[off:off + 8])
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def accessor_data(js, bin_data, idx):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    comp = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
            5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[acc["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[acc["type"]]
    dt = np.dtype(comp[0])
    stride = bv.get("byteStride")
    count = acc["count"]
    if stride and stride != comp[1] * ncomp:
        arr = np.zeros((count, ncomp), dtype=np.float32)
        for i in range(count):
            arr[i] = np.frombuffer(bin_data, dtype=dt,
                                   count=ncomp, offset=off + i * stride)
        return arr
    return np.frombuffer(bin_data, dtype=dt,
                         count=count * ncomp, offset=off).reshape(count, ncomp).astype(np.float32)


def mesh_triangles(js, bin_data, mesh_name):
    """Return (centroids[N,3], uv_tris[N,3,2]) for a mesh's first primitive."""
    for mesh in js["meshes"]:
        if mesh["name"] == mesh_name:
            prim = mesh["primitives"][0]
            pos = accessor_data(js, bin_data, prim["attributes"]["POSITION"])
            uv = accessor_data(js, bin_data, prim["attributes"]["TEXCOORD_0"])
            idx = accessor_data(js, bin_data, prim["indices"]).astype(int).reshape(-1)
            tris = idx.reshape(-1, 3)
            cents = pos[tris].mean(axis=1)
            uv_tris = uv[tris]
            return cents, uv_tris
    raise KeyError(mesh_name)


def rasterize(draw, uv_tris, cents, rule, W, H):
    """Fill every UV triangle whose 3D centroid passes rule(c)->colour|None.
    Fill + 1px outline (same colour) to close hairline seam gaps."""
    n = 0
    for tri, c in zip(uv_tris, cents):
        col = rule(c)
        if col is None:
            continue
        pts = [(float(u * W), float(v * H)) for u, v in tri]
        draw.polygon(pts, fill=col)
        draw.line(pts + [pts[0]], fill=col, width=1)
        n += 1
    return n


# ---------------------------------------------------------------- rules
def _dist_point_segment(px, py, ax, ay, bx, by):
    vx, vy = bx - ax, by - ay
    wx, wy = px - ax, py - ay
    L2 = vx * vx + vy * vy
    t = 0.0 if L2 == 0 else max(0.0, min(1.0, (wx * vx + wy * vy) / L2))
    dx, dy = wx - t * vx, wy - t * vy
    return (dx * dx + dy * dy) ** 0.5


def singlet_rule(c, chevron=False):
    """Black singlet over the torso; optional silver chest chevron (III).

    Full chest to y=1.45, then a scoop neckline: the FRONT stops at the
    collarbones (y=1.48) while the BACK panel runs to the neck (y=1.58),
    bridged by two straps over the shoulders (|x| 0.08-0.22).
    """
    x, y, z = float(c[0]), float(c[1]), float(c[2])
    if y < 0.95 or y > 1.58:
        return None
    if y <= 1.45:
        w = 0.24 if y < 1.30 else 0.24 - (y - 1.30) * 0.27
        if abs(x) > w:
            return None
    else:
        # neckline zone: back panel full width, front straps only
        if z < 0.0:
            if abs(x) > 0.20:
                return None
        else:
            if not (0.08 < abs(x) < 0.22):
                return None
    if chevron and z > 0.08 and 1.12 < y < 1.42:
        # silver V: arms from (0,1.40) to (+-0.22,1.12)
        d = min(_dist_point_segment(x, y, 0, 1.40, 0.22, 1.12),
                _dist_point_segment(x, y, 0, 1.40, -0.22, 1.12))
        if d < 0.030:
            return SILVER
    return BLACK


def tights_rule_I(c):
    x, y, z = float(c[0]), float(c[1]), float(c[2])
    # silver belt band at the waist
    if 1.08 <= y <= 1.18:
        return SILVER
    # big inverted triangle, front waist: wide at the belt, point at crotch
    if 0.98 <= y < 1.08 and z > 0.05:
        w = 0.175 * (y - 0.98) / 0.10
        if abs(x) < w:
            return SILVER
    # tall triangle down the front of each leg: wide at thigh, point at
    # ankle. Top stops at y=0.88 so a black hip-crease gap separates it
    # from the waist triangle (as on the trading-card reference).
    if 0.12 <= y < 0.88 and z > 0.02:
        centre = 0.115 if x > 0 else -0.115
        w = 0.012 + 0.048 * (y - 0.12) / 0.76
        if abs(x - centre) < w:
            return SILVER
    return None  # base black


def tights_rule_III(c):
    x, y, z = float(c[0]), float(c[1]), float(c[2])
    # silver V at the front waist
    if 1.00 <= y <= 1.16 and z > 0.05:
        d = min(_dist_point_segment(x, y, 0, 1.01, 0.17, 1.15),
                _dist_point_segment(x, y, 0, 1.01, -0.17, 1.15))
        if d < 0.028:
            return SILVER
    # red outer-thigh panels with a silver slash band
    if 0.70 <= y <= 0.95 and abs(x) > 0.115 and -0.06 < z < 0.12:
        if 0.80 <= y <= 0.85:
            return SILVER
        return RED
    return None  # base black


# ---------------------------------------------------------------- painters
def paint_tights(rule):
    # rasterize at 2x then downscale: anti-aliases the triangle edges
    W = H = 4096
    im = Image.new("RGB", (W, H), BLACK)
    d = ImageDraw.Draw(im)
    js, bin_data = read_glb(CLEAN)
    cents, uv_tris = mesh_triangles(js, bin_data, "M_Tights")
    n = rasterize(d, uv_tris, cents, rule, W, H)
    print(f"  tights: painted {n}/{len(cents)} tris")
    return im.resize((2048, 2048), Image.LANCZOS)


def paint_body(chevron):
    base = load_dds_image(os.path.join(BASE_TEX, "body_color.dds")).convert("RGB")
    # rasterize at 2x then downscale: anti-aliases the singlet edges
    im = base.resize((base.width * 2, base.height * 2), Image.LANCZOS)
    W, H = im.size
    d = ImageDraw.Draw(im)
    js, bin_data = read_glb(CLEAN)
    cents, uv_tris = mesh_triangles(js, bin_data, "M_Body")
    n = rasterize(d, uv_tris, cents, lambda c: singlet_rule(c, chevron), W, H)
    print(f"  body: painted {n}/{len(cents)} tris (chevron={chevron})")
    return im.resize(base.size, Image.LANCZOS)


def remap_shoes(style):
    im = load_dds_image(os.path.join(ATT_TEX, "shoes_color.dds")).convert("RGB")
    a = np.array(im).astype(float)
    lum = a.mean(axis=2)
    if style == "silver":
        out = np.stack([np.clip(lum * 0.55 + 115, 0, 255)] * 3, axis=2)
    else:  # gold
        out = np.stack([np.clip(lum * 0.85 + 70, 0, 255),
                        np.clip(lum * 0.62 + 35, 0, 255),
                        np.clip(lum * 0.22 + 8, 0, 255)], axis=2)
    return Image.fromarray(out.astype(np.uint8))


def build(version):
    print(f"== Black Tiger {version} ==")
    if version == "I":
        tights_img = paint_tights(tights_rule_I)
        body_img = paint_body(chevron=False)
        shoes_img = remap_shoes("silver")
        tag = "i"
    else:
        tights_img = paint_tights(tights_rule_III)
        body_img = paint_body(chevron=True)
        shoes_img = remap_shoes("gold")
        tag = "iii"
    tights_img.save(os.path.join(WORK, "renders", f"bt{tag}_tights_proof.png"))
    # downscaled body proof (4096x2048 -> 1024x512) to save disk
    body_img.resize((1024, 512), Image.LANCZOS).save(
        os.path.join(WORK, "renders", f"bt{tag}_body_proof.png"))
    print("  texture pass")
    overrides = {
        "tights": (tights_img, None),
        "body": (body_img, None),
        "shoes": (shoes_img, None),
        "sub00_ycs_trans": (MASK_DDS, None),
        "sub01_ycs_trans": (MASK_DDS, None),
    }
    textured = os.path.join(WORK, "converted", f"black_tiger_{tag}_textured.glb")
    final = os.path.join(WORK, "converted", f"black_tiger_{tag}.glb")
    log = texture_eddie.texture_glb(CLEAN, textured, tex_overrides=overrides)
    print(json.dumps(log, indent=1))
    print("  strip vector weights")
    r = subprocess.run([sys.executable, STRIP, textured, final],
                       capture_output=True, text=True)
    print(r.stdout[-2000:])
    if r.returncode != 0:
        print(r.stderr[-2000:])
        raise SystemExit("strip_vector_weights failed")
    print(f"FINAL: {final} ({os.path.getsize(final)} bytes)")
    return final


if __name__ == "__main__":
    which = sys.argv[1] if len(sys.argv) > 1 else "both"
    if which in ("i", "both"):
        build("I")
    if which in ("iii", "both"):
        build("III")
