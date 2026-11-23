#!/usr/bin/env python3
"""Convert render PNGs to creator-sized JPEGs:
renders/full_png/<id>.png (600x800) -> portraits/<id>.jpg (300x400)
renders/head_png/<id>.png (600x600) -> headshots/<id>.jpg (300x300)
Quality 88, matching the existing 12 portraits (~11KB each).
Usage: convert_jpg.py
"""
import os
from PIL import Image

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
os.makedirs(os.path.join(WORKDIR, "portraits"), exist_ok=True)
os.makedirs(os.path.join(WORKDIR, "headshots"), exist_ok=True)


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
    a = convert(os.path.join(WORKDIR, "renders", "full_png"),
                os.path.join(WORKDIR, "portraits"), (300, 400))
    b = convert(os.path.join(WORKDIR, "renders", "head_png"),
                os.path.join(WORKDIR, "headshots"), (300, 300))
    print(f"converted {a} full-body, {b} headshots")
    full = sorted(os.listdir(os.path.join(WORKDIR, "portraits")))
    head = sorted(os.listdir(os.path.join(WORKDIR, "headshots")))
    print(f"totals: {len(full)} portraits, {len(head)} headshots")
