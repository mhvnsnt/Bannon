#!/usr/bin/env python3
"""Build beard-layer PNGs from CM Punk's real 2K26 face texture (PS-7).

2K26 has NO beard meshes (verified: 0 beard meshes across the converted
GLBs; the 122 facial-hair jtable entries are texture-mechanism). Beards
are baked into the head texture — so the beard asset is a TEXTURE LAYER
cut from a real bearded character's face texture, composited at runtime
by BANNON_CUSTOMIZE.addBeard (the 2K26 way).

Source: CM Punk's `head_caruncle_color` (1024^2) from
`assets/models/2k26/cm_punk/default_attire.glb` — pixel-identical to the
Pablo Black Reign v3 donor (`punk_head_caruncle.jpg`, mean abs diff 0.0).
Accepts --src as a JPG or a GLB (extracts head_caruncle_color).

Why this works on ANY 2K26 head: all 2K26 M_Head meshes share one UV
template (chin tip UV (0.5, 0.997), nose tip (0.5, 0.456) — identical
on Punk, Goldust, Nash, Albert; verified). The same (u,v) is the same
anatomical point, so a beard cut from Punk's texture lands on the right
place on every head.

Method (transfer_beard.py's proven recipe, generalized):
- SHAPE: region polygons read off a gridded crop of Punk's texture BY
  EYE (Hawk v4 lesson: programmatic RGB profiling is unreliable on
  hairy textures — luminance, local variance, and speckle density all
  failed to separate stubble from skin). The polygon is the beard's
  visible outer boundary in the real texture, not an invented shape.
- STRANDS: Punk's luminance (hue removed so no skin tone leaks onto
  another face). RGB is grayscale; color is a runtime tint.
- STRENGTH: how much darker than the local skin field each pixel is.
  The skin field is the texture with the beard region inpainted from
  surrounding skin and heavily blurred (lighting-preserving, beard-free)
  — so lighting gradients don't bias it.
- LIPS excluded (transfer_beard.py rect, feathered).

Outputs: one RGBA PNG per style (full / goatee / mustache / sideburns),
cropped to the style's UV bbox. Prints the UV rect per style for the
brick registry (BANNON_CUSTOMIZE.beardStyles) and the natural-tint
estimate (median dense-beard color, for the default tint).

Usage:
  extract_beard.py [--src PATH] [--out DIR]
  --src: JPG or GLB (default: repo cm_punk default_attire.glb if present,
         else the Pablo donor JPG)
  --out: output dir for the PNGs (default: ./beards)
"""
import argparse
import io
import json
import os
import struct
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

# Region polygons (UV), read off the gridded Punk crop by eye
# (work/punk_beard_grid.png). PIL y = v * H (verified by landmark).
POLYS = {
    "full": [(0.24, 0.44), (0.32, 0.44), (0.36, 0.48), (0.40, 0.50),
             (0.50, 0.51), (0.60, 0.50), (0.64, 0.48), (0.68, 0.44),
             (0.76, 0.44), (0.76, 0.55), (0.74, 0.62), (0.70, 0.67),
             (0.62, 0.72), (0.50, 0.74), (0.38, 0.72), (0.30, 0.67),
             (0.26, 0.62), (0.24, 0.55)],
    "goatee": [(0.38, 0.505), (0.62, 0.505), (0.64, 0.56), (0.63, 0.63),
               (0.60, 0.70), (0.50, 0.74), (0.40, 0.70), (0.37, 0.63),
               (0.36, 0.56)],
    "mustache": [(0.40, 0.505), (0.60, 0.505), (0.615, 0.535),
                 (0.60, 0.56), (0.50, 0.568), (0.40, 0.56),
                 (0.385, 0.535)],
    # sideburns = two polygons (left + right)
    "sideburns": [[(0.235, 0.435), (0.315, 0.435), (0.325, 0.55),
                   (0.30, 0.62), (0.26, 0.63), (0.235, 0.55)],
                  [(0.685, 0.435), (0.765, 0.435), (0.765, 0.55),
                   (0.74, 0.63), (0.70, 0.62), (0.675, 0.55)]],
}
# Lip exclusion rect (transfer_beard.py, feathered)
LIP_U0, LIP_U1 = 0.41, 0.59
LIP_V0, LIP_V1 = 0.555, 0.615

FEATHER = 8       # px, region-edge feather (at 1024^2)
LIP_FEATHER = 4   # px, lip-edge feather
SKIN_BLUR = 40    # px, skin-field blur sigma
STRENGTH_SCALE = 0.12  # luminance drop for full strength (0.15 left the
# mustache core at ~0.73 alpha, so the target's own dark beard showed
# through in brown patches — 0.12 takes the core to ~0.93-1.0)


def load_head_texture(src):
    """Return Punk's head_caruncle_color as an RGB PIL image."""
    if src.lower().endswith(".glb"):
        raw = open(src, "rb").read()
        magic, _ver, _length = struct.unpack_from("<III", raw, 0)
        assert magic == 0x46546C67, f"{src}: not a GLB"
        jlen, _jt = struct.unpack_from("<II", raw, 12)
        js = json.loads(raw[20:20 + jlen])
        boff = 20 + jlen
        blen, _bt = struct.unpack_from("<II", raw, boff)
        binary = raw[boff + 8:boff + 8 + blen]
        img = next(i for i in js["images"]
                   if i.get("name") == "head_caruncle_color")
        bv = js["bufferViews"][img["bufferView"]]
        off = bv.get("byteOffset", 0)
        data = binary[off:off + bv["byteLength"]]
        return Image.open(io.BytesIO(data)).convert("RGB")
    return Image.open(src).convert("RGB")


def poly_mask(polys, W, H, feather):
    """Soft mask (0..1 float) for one polygon or a list of polygons."""
    m = Image.new("L", (W, H), 0)
    d = ImageDraw.Draw(m)
    if polys and isinstance(polys[0][0], (list, tuple)):
        plist = polys
    else:
        plist = [polys]
    for p in plist:
        d.polygon([(u * W, v * H) for u, v in p], fill=255)
    if feather:
        m = m.filter(ImageFilter.GaussianBlur(radius=feather))
    return np.asarray(m).astype(np.float32) / 255.0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", default=None)
    ap.add_argument("--out", default="./beards")
    args = ap.parse_args()

    src = args.src
    if not src:
        # Prefer the repo GLB (reproducible); fall back to the Pablo donor.
        here = os.path.dirname(os.path.abspath(__file__))
        cands = [
            os.path.join(here, "..", "..", "assets", "models", "2k26",
                         "cm_punk", "default_attire.glb"),
            os.path.expanduser("~/workspace/bannon-pablo-goldust/reskin/"
                               "donors/punk_head_caruncle.jpg"),
        ]
        src = next((c for c in cands if os.path.exists(c)), None)
        if not src:
            print("no source found; pass --src", file=sys.stderr)
            return 1
    print(f"source: {src}")
    im = load_head_texture(src)
    W, H = im.size
    print(f"texture: {W}x{H}")
    rgb = np.asarray(im).astype(np.float32) / 255.0
    lum = rgb.mean(axis=2)

    # --- skin field: inpaint the FULL beard region from surrounding skin,
    # then blur heavily (lighting-preserving, beard-free) ---------------
    full_hard = poly_mask(POLYS["full"], W, H, 0)
    ring = poly_mask(POLYS["full"], W, H, 18) - full_hard
    ring_vals = lum[ring > 0.5]
    skin_fill = float(np.median(ring_vals)) if ring_vals.size else 0.42
    print(f"skin fill (ring median lum): {skin_fill:.3f} "
          f"({ring_vals.size} ring px)")
    inpaint = np.where(full_hard > 0.5, skin_fill, lum)
    skin_field = np.asarray(
        Image.fromarray((np.clip(inpaint, 0, 1) * 255).astype(np.uint8))
        .filter(ImageFilter.GaussianBlur(radius=SKIN_BLUR))
    ).astype(np.float32) / 255.0

    # --- strand strength: darker-than-skin, smoothstepped ---------------
    strength = np.clip((skin_field - lum) / STRENGTH_SCALE, 0, 1)
    strength = strength * strength * (3 - 2 * strength)
    strength = np.asarray(
        Image.fromarray((strength * 255).astype(np.uint8))
        .filter(ImageFilter.GaussianBlur(radius=1.5))
    ).astype(np.float32) / 255.0

    # --- lip exclusion (feathered) --------------------------------------
    yy, xx = np.mgrid[0:H, 0:W]
    u = xx / W
    v = yy / H
    lf = LIP_FEATHER / W
    lip = (np.clip((u - LIP_U0) / lf, 0, 1)
           * np.clip((LIP_U1 - u) / lf, 0, 1)
           * np.clip((v - LIP_V0) / lf, 0, 1)
           * np.clip((LIP_V1 - v) / lf, 0, 1))

    # --- natural tint estimate: median color of dense-beard pixels ------
    dense = strength > 0.8
    if dense.sum() > 100:
        med = np.median(rgb[dense], axis=0)
        med_lum = float(med.mean())
        tint = med * (0.5 / max(med_lum, 0.05))
        tint = np.clip(tint, 0, 1)
        hexs = "#%02x%02x%02x" % tuple((tint * 255).astype(int))
        print(f"dense-beard median RGB: ({med[0]:.2f},{med[1]:.2f},"
              f"{med[2]:.2f}) lum {med_lum:.2f} ({int(dense.sum())} px)")
        print(f"natural tint estimate: {hexs} "
              f"(tint * lum/0.5 reproduces the strand color)")
    else:
        print(f"WARNING: only {int(dense.sum())} dense px")

    os.makedirs(args.out, exist_ok=True)
    print("style  rect(u0,v0,u1,v1)              px      maxAlpha  file")
    for style, poly in POLYS.items():
        region = poly_mask(poly, W, H, FEATHER)
        alpha = strength * region * (1.0 - lip)
        # crop to the polygon bbox (+ feather margin)
        flat = [p for p in (poly if isinstance(poly[0][0], (list, tuple))
                            else [poly]) for p in p]
        us = [p[0] for p in flat]
        vs = [p[1] for p in flat]
        m = FEATHER / W + 0.005
        u0, u1 = max(0.0, min(us) - m), min(1.0, max(us) + m)
        v0, v1 = max(0.0, min(vs) - m), min(1.0, max(vs) + m)
        x0, x1 = int(u0 * W), int(np.ceil(u1 * W))
        y0, y1 = int(v0 * H), int(np.ceil(v1 * H))
        gray = (np.clip(lum, 0, 1) * 255).astype(np.uint8)
        a8 = (np.clip(alpha, 0, 1) * 255).astype(np.uint8)
        rgba = np.dstack([gray, gray, gray, a8])[y0:y1, x0:x1]
        out_im = Image.fromarray(rgba, "RGBA")
        fn = os.path.join(args.out, f"beard_{style}_punk.png")
        out_im.save(fn, optimize=True)
        n_px = int((alpha > 0.05).sum())
        print(f"{style:9s} ({u0:.3f},{v0:.3f},{u1:.3f},{v1:.3f})"
              f"  {out_im.size[0]}x{out_im.size[1]}"
              f"  {n_px:6d}  {alpha.max():.2f}   {fn}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
