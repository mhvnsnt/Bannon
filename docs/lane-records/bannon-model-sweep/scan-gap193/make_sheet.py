#!/usr/bin/env python3
"""make_sheet.py — contact sheets for eye-check adjudication.

Usage: make_sheet.py <slug1> <slug2> ... [--out sheet.jpg] [--per-sheet N]
Each file gets a strip: front (left) + threeq (right), each 320x427,
with a text label (slug + view). Default 2 files per sheet (640x854+labels).
Sheets go to sheets/ in the workdir.
"""
import argparse, os, sys
from PIL import Image, ImageDraw, ImageFont

WD = os.path.dirname(os.path.abspath(__file__))
RENDERS = os.path.join(WD, "renders")
SHEETS = os.path.join(WD, "sheets")

try:
    FONT = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 20)
    FONTS = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 16)
except Exception:
    FONT = ImageFont.load_default()
    FONTS = FONT

PW, PH = 320, 427  # panel size
LABEL_H = 28


def strip(slug):
    """One file strip: label row + front|threeq panels."""
    img = Image.new("RGB", (PW * 2, LABEL_H + PH), (20, 20, 24))
    d = ImageDraw.Draw(img)
    d.text((8, 4), slug, font=FONT, fill=(255, 220, 80))
    for i, view in enumerate(("front", "threeq")):
        p = os.path.join(RENDERS, f"{slug}_idle_{view}.jpg")
        if os.path.exists(p):
            panel = Image.open(p).convert("RGB").resize((PW, PH))
        else:
            panel = Image.new("RGB", (PW, PH), (60, 0, 0))
            ImageDraw.Draw(panel).text((10, 10), "MISSING", font=FONT, fill=(255, 255, 255))
        img.paste(panel, (i * PW, LABEL_H))
        d.text((i * PW + 8, LABEL_H + 4), view, font=FONTS, fill=(255, 255, 255))
    return img


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("slugs", nargs="+")
    ap.add_argument("--out", default=None)
    ap.add_argument("--per-sheet", type=int, default=2)
    args = ap.parse_args()
    os.makedirs(SHEETS, exist_ok=True)
    outs = []
    for s0 in range(0, len(args.slugs), args.per_sheet):
        group = args.slugs[s0:s0 + args.per_sheet]
        strips = [strip(s) for s in group]
        sheet = Image.new("RGB", (PW * 2, sum(s.height for s in strips)), (20, 20, 24))
        y = 0
        for s in strips:
            sheet.paste(s, (0, y))
            y += s.height
        name = args.out or ("sheet_" + "_".join(
            g.split("__")[-1][:18] for g in group) + ".jpg")
        path = os.path.join(SHEETS, name) if not os.path.isabs(name) else name
        sheet.save(path, quality=88)
        outs.append(path)
        print(path)
    return outs


if __name__ == "__main__":
    main()
