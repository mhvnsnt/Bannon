#!/usr/bin/env python3
"""Convert FULL-COLOR render PNGs to creator-sized JPEGs:
renders/fullcolor_png/<id>.png (450x600) -> portraits_color/<id>.jpg (300x400)
renders/fullcolor_head/<id>.png (450x450) -> headshots_color/<id>.jpg (300x300)
Quality 88, matching the existing portraits. Does NOT touch portraits/ or
headshots/ (those hold the gray originals = the before-evidence).
Usage: convert_fullcolor_jpg.py
"""
import os
from PIL import Image

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
os.makedirs(os.path.join(WORKDIR, "portraits_color"), exist_ok=True)
os.makedirs(os.path.join(WORKDIR, "headshots_color"), exist_ok=True)


def convert(src_dir, dst_dir, size):
    n = 0
    for fn in sorted(os.listdir(src_dir)):
        if not fn.endswith(".png"):
            continue
        src = os.path.join(src_dir, fn)
        dst = os.path.join(dst_dir, fn[:-4] + ".jpg")
        if os.path.exists(dst) and os.path.getmtime(dst) > os.path.getmtime(src):
            continue
        im = Image.open(src).convert("RGB")
        im = im.resize(size, Image.LANCZOS)
        im.save(dst, "JPEG", quality=88)
        n += 1
    return n


if __name__ == "__main__":
    a = convert(os.path.join(WORKDIR, "renders", "fullcolor_png"),
                os.path.join(WORKDIR, "portraits_color"), (300, 400))
    b = convert(os.path.join(WORKDIR, "renders", "fullcolor_head"),
                os.path.join(WORKDIR, "headshots_color"), (300, 300))
    print(f"converted {a} full-body, {b} headshots")
    full = sorted(os.listdir(os.path.join(WORKDIR, "portraits_color")))
    head = sorted(os.listdir(os.path.join(WORKDIR, "headshots_color")))
    print(f"totals: {len(full)} portraits_color, {len(head)} headshots_color")
