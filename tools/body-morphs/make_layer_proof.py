#!/usr/bin/env python3
"""Layers-proof texture: draw 80 numbered logo decals onto the one-piece
texture, one logo per layer slot — past the old 60-layer per-attire cap.

The logos land in the torso-front UV rect (u 0.02-0.98, v 0.05-0.58),
measured from the outfit mesh's own TEXCOORD_0 + POSITION (torso-front
vertices: y 0.95-1.52, z > 0.05).

UV CONVENTION — READ THIS BEFORE TOUCHING THE MATH: the glTF file stores
UVs with v=0 at the TOP, but Blender's glTF importer flips them to
Blender's convention (v=0 at the BOTTOM) on import. render_full_edit.py
swaps this PNG in RAW (no flip), so the material samples it with the
importer's flipped UVs: a vertex with glTF v lands on PIL row y = v * H.
(The first version of this script used y = (1-v) * H and the logos landed
on the briefs instead of the torso — the render proved it.)

Each logo is a bright rounded patch with its layer number — 80 distinct
layers, all visible on the front of the attire in the render.
"""
import os
from PIL import Image, ImageDraw, ImageFont

WORK = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(WORK, "out", "outfit_color_orig.png")
DST = os.path.join(WORK, "out", "outfit_color_80logos.png")

N_LOGOS = 80
COLS, ROWS = 8, 10
# torso-front UV rect -> pixel rect (2048x2048, PIL y down).
# y = v * H (see the convention note above — Blender's importer flips UVs).
X0, X1 = int(0.02 * 2048), int(0.98 * 2048)
Y0, Y1 = int(0.05 * 2048), int(0.58 * 2048)

PALETTE = [
    (230, 30, 30), (30, 120, 230), (255, 200, 0), (30, 200, 90),
    (200, 40, 180), (255, 120, 0), (0, 200, 200), (240, 240, 240),
]

def main():
    img = Image.open(SRC).convert("RGB")
    d = ImageDraw.Draw(img)
    try:
        font = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 44)
        small = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 26)
    except OSError:
        font = ImageFont.load_default()
        small = font
    cw = (X1 - X0) // COLS
    ch = (Y1 - Y0) // ROWS
    n = 0
    for r in range(ROWS):
        for c in range(COLS):
            n += 1
            x0 = X0 + c * cw + 6
            y0 = Y0 + r * ch + 6
            x1 = X0 + (c + 1) * cw - 6
            y1 = Y0 + (r + 1) * ch - 6
            color = PALETTE[(n - 1) % len(PALETTE)]
            d.rounded_rectangle([x0, y0, x1, y1], radius=18, fill=color,
                                outline=(255, 255, 255), width=4)
            label = f"#{n}"
            bbox = d.textbbox((0, 0), label, font=font)
            tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
            d.text((x0 + (x1 - x0 - tw) // 2, y0 + (y1 - y0 - th) // 2 - 6),
                   label, font=font, fill=(0, 0, 0))
            d.text((x0 + 14, y0 + 8), "LOGO", font=small, fill=(0, 0, 0))
    img.save(DST)
    print(f"drew {n} logos -> {DST} ({img.size[0]}x{img.size[1]})")

if __name__ == "__main__":
    main()
