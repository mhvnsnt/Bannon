#!/usr/bin/env python3
"""Build labeled contact sheets from the converted-model idle front renders."""
import os
from PIL import Image, ImageDraw, ImageFont

LIST = "/tmp/fronts.txt"
OUTDIR = os.path.expanduser("~/workspace/showme-sheets")
COLS, ROWS = 4, 3
PER_SHEET = COLS * ROWS
CELL_W, IMG_H, LABEL_H = 400, 500, 56
BG = (45, 45, 52)
LABEL_BG = (30, 30, 36)
TEXT = (240, 240, 240)


def label_for(path):
    name = os.path.basename(path).replace("_idle_front.png", "")
    name = name.replace("_rigged", "")
    if name.endswith("_default"):
        name = name[: -len("_default")]
    name = name.replace("_", " ")
    return name.title()


def load_font(size):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
              "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def main():
    with open(LIST) as f:
        paths = sorted(set(l.strip() for l in f if l.strip()))
    items = sorted(((label_for(p), p) for p in paths), key=lambda t: t[0])
    os.makedirs(OUTDIR, exist_ok=True)
    font = load_font(28)
    small = load_font(22)
    sheet_w = COLS * CELL_W
    sheet_h = ROWS * (IMG_H + LABEL_H)
    for si in range(0, len(items), PER_SHEET):
        chunk = items[si:si + PER_SHEET]
        sheet = Image.new("RGB", (sheet_w, sheet_h), BG)
        draw = ImageDraw.Draw(sheet)
        for idx, (label, path) in enumerate(chunk):
            r, c = divmod(idx, COLS)
            x0, y0 = c * CELL_W, r * (IMG_H + LABEL_H)
            try:
                im = Image.open(path).convert("RGB")
            except Exception as e:
                print("SKIP", path, e)
                continue
            im.thumbnail((CELL_W, IMG_H), Image.LANCZOS)
            ox = x0 + (CELL_W - im.width) // 2
            oy = y0 + (IMG_H - im.height) // 2
            sheet.paste(im, (ox, oy))
            ly = y0 + IMG_H
            draw.rectangle([x0, ly, x0 + CELL_W, ly + LABEL_H], fill=LABEL_BG)
            f = font if len(label) <= 22 else small
            tw = draw.textlength(label, font=f)
            draw.text((x0 + (CELL_W - tw) // 2, ly + 12), label, fill=TEXT, font=f)
        out = os.path.join(OUTDIR, "sheet_%d.png" % (si // PER_SHEET + 1))
        sheet.save(out, optimize=True)
        print("WROTE", out, "items:", len(chunk))
    print("TOTAL", len(items), "renders in", (len(items) + PER_SHEET - 1) // PER_SHEET, "sheets")


if __name__ == "__main__":
    main()
