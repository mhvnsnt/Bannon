#!/usr/bin/env python3
"""Pixel-profile a portrait render: per-row model width -> head height,
neck position, shoulder width, total height. Background is (58,60,72).
Usage: probe_pixels.py <png-or-jpg> [<png-or-jpg> ...]
"""
import sys

from PIL import Image

def profile(path):
    im = Image.open(path).convert("RGB")
    w, h = im.size
    px = im.load()
    # Background sampled from the corners (filmic tone mapping shifts the
    # (58,60,72) world color to ~(131,134,143) in the saved image).
    BG = px[0, 0]
    rows = []
    for y in range(h):
        xs = [x for x in range(w)
              if abs(px[x, y][0] - BG[0]) > 12 or abs(px[x, y][1] - BG[1]) > 12
              or abs(px[x, y][2] - BG[2]) > 12]
        if xs:
            rows.append((y, min(xs), max(xs), max(xs) - min(xs) + 1))
    if not rows:
        print(f"{path}: NO MODEL PIXELS")
        return
    y0, y1 = rows[0][0], rows[-1][0]
    total = y1 - y0 + 1
    print(f"\n{path} ({w}x{h})  model rows {y0}..{y1}  total height {total}px")
    # print a compact width profile every ~10px
    by_y = {r[0]: r[3] for r in rows}
    for y in range(y0, y1 + 1, 10):
        print(f"  y={y:3d} ({(y-y0)/total*100:5.1f}% down) width={by_y.get(y, 0):3d}px")
    # head: topmost contiguous narrow region; find the neck (local width min
    # between head and shoulders) in the top 30% of the model.
    widths = [by_y.get(y, 0) for y in range(y0, y1 + 1)]
    top30 = int(total * 0.30)
    # shoulder width = max width in rows 10%-35%
    sh_w = max(widths[int(total * 0.10):int(total * 0.35)])
    # neck = min width in rows 8%-25%
    seg = widths[int(total * 0.08):int(total * 0.25)]
    neck_w = min(seg)
    neck_i = seg.index(neck_w) + int(total * 0.08)
    head_h = neck_i  # rows from top to neck minimum
    print(f"  SHOULDER max width (10-35%): {sh_w}px = {sh_w/total:.3f} of height")
    print(f"  NECK min width (8-25%): {neck_w}px at row offset {neck_i} "
          f"= {neck_i/total:.3f} of height")
    print(f"  HEAD height (top -> neck): {head_h}px = {head_h/total:.3f} of height")
    print(f"  HEAD width (max in top 15%): "
          f"{max(widths[:int(total*0.15)])}px")
    print(f"  (real human: head ~0.130 of height, shoulders ~0.25 of height)")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        profile(p)
