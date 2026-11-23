#!/usr/bin/env python3
"""Side-by-side composites for the PR + Mars's review.

melissa_sidebyside.png: 0.0 (pure Stephanie) | 0.5 (THE BLEND, default) |
  1.0 (full Chyna body) | body-only 0.5 (bare morphed body).
melissa_fulledit_sidebyside.png: hair swap alone (0.0) | hair swap +
  morphed body (0.5) | 80-logo attire front.

Usage: python3 make_composites.py
"""
import os
from PIL import Image, ImageDraw, ImageFont

WORK = os.path.dirname(os.path.abspath(__file__))
R = os.path.join(WORK, "renders")
BAR = 64  # label bar height


def font(size):
    try:
        return ImageFont.truetype(
            "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", size)
    except OSError:
        return ImageFont.load_default()


def composite(panels, out_path):
    """panels: [(filename, label), ...] — all renders are 768x1024."""
    imgs = []
    for fn, _label in panels:
        im = Image.open(os.path.join(R, fn)).convert("RGB")
        imgs.append(im)
    w, h = imgs[0].size
    total_w = w * len(imgs)
    sheet = Image.new("RGB", (total_w, h + BAR), (24, 24, 28))
    d = ImageDraw.Draw(sheet)
    f = font(30)
    for i, (im, (_fn, label)) in enumerate(zip(imgs, panels)):
        x = i * w
        sheet.paste(im, (x, BAR))
        bbox = d.textbbox((0, 0), label, font=f)
        tw = bbox[2] - bbox[0]
        d.text((x + (w - tw) // 2, (BAR - (bbox[3] - bbox[1])) // 2 - 4),
               label, font=f, fill=(255, 255, 255))
        if i:
            d.line([(x, 0), (x, h + BAR)], fill=(80, 80, 90), width=3)
    sheet.save(out_path)
    print(f"wrote {out_path} ({sheet.size[0]}x{sheet.size[1]})")


def main():
    composite([
        ("melissa_morph_000_front.png", "0.0 — pure Stephanie"),
        ("melissa_morph_050_front.png", "0.5 — THE BLEND (default)"),
        ("melissa_morph_100_front.png", "1.0 — full Chyna body"),
        ("melissa_bodyonly_050_front.png", "0.5 — body only"),
    ], os.path.join(R, "melissa_sidebyside.png"))
    composite([
        ("melissa_hairswap_000_front.png", "Chyna hair, slim body"),
        ("melissa_hairswap_050_front.png", "Chyna hair + morphed body"),
        ("melissa_layers80_front.png", "80 logo layers (cap was 60)"),
    ], os.path.join(R, "melissa_fulledit_sidebyside.png"))


if __name__ == "__main__":
    main()
