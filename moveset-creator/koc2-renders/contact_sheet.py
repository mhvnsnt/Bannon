#!/usr/bin/env python3
"""Build contact sheets of the converted JPEGs for eye-verification.
portraits/ (300x400) -> sheets/portraits_N.jpg, 8 cols x 7 rows, labeled.
headshots/ (300x300) -> sheets/headshots_N.jpg, 10 cols x 10 rows, labeled.
Usage: contact_sheet.py
"""
import math
import os
from PIL import Image, ImageDraw

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
SHEETS = os.path.join(WORKDIR, "sheets")
os.makedirs(SHEETS, exist_ok=True)


def sheet(srcdir, prefix, thumb, cols, label_h=18):
    files = sorted(f for f in os.listdir(srcdir) if f.endswith(".jpg"))
    tw, th = thumb
    rows = math.ceil(len(files) / cols)
    # split into pages of at most 8 rows
    per_page = cols * 8
    for pi in range(math.ceil(len(files) / per_page)):
        page = files[pi * per_page:(pi + 1) * per_page]
        pr = math.ceil(len(page) / cols)
        W, H = cols * tw, pr * (th + label_h)
        canvas = Image.new("RGB", (W, H), (30, 30, 34))
        d = ImageDraw.Draw(canvas)
        for i, fn in enumerate(page):
            im = Image.open(os.path.join(srcdir, fn)).convert("RGB")
            im.thumbnail((tw, th), Image.LANCZOS)
            x = (i % cols) * tw + (tw - im.width) // 2
            y = (i // cols) * (th + label_h) + (th - im.height) // 2
            canvas.paste(im, (x, y))
            d.text(((i % cols) * tw + 4, (i // cols) * (th + label_h) + th + 2),
                   fn[:-4], fill=(220, 220, 220))
        out = os.path.join(SHEETS, f"{prefix}_{pi + 1}.jpg")
        canvas.save(out, "JPEG", quality=85)
        print(f"wrote {out} ({len(page)} images)")


if __name__ == "__main__":
    sheet(os.path.join(WORKDIR, "portraits"), "portraits", (150, 200), 8)
    sheet(os.path.join(WORKDIR, "headshots"), "headshots", (120, 120), 10)
