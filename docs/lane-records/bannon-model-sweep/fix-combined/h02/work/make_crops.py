#!/usr/bin/env python3
"""make_crops.py — crop fix-zone close-ups from front/threeq renders.

Crops (fractions of the 768x1024 frame, upscaled 2x with Lanczos):
  shoulders: top-center band (neck + both shoulders)
  wrist_l / wrist_r: mid-height side bands (hands hang at the sides)
Usage: make_crops.py <render_png> <out_prefix>
"""
import sys
from PIL import Image

CROPS = {
    "shoulders": (0.18, 0.00, 0.82, 0.34),
    # hands hang just inside the frame thirds at mid-height (the
    # original 0.00-0.32 / 0.68-1.00 boxes caught only background)
    "wrist_l": (0.26, 0.30, 0.44, 0.50),
    "wrist_r": (0.56, 0.30, 0.74, 0.50),
    # wk thigh tears: inner-thigh zone, mid-lower frame (figure spans
    # y~0.05-0.62; thighs sit at y~0.30-0.50, not 0.42-0.72)
    "thighs": (0.30, 0.30, 0.70, 0.52),
}


def main():
    src, prefix = sys.argv[1], sys.argv[2]
    im = Image.open(src)
    w, h = im.size
    for name, (x0, y0, x1, y1) in CROPS.items():
        box = (int(w * x0), int(h * y0), int(w * x1), int(h * y1))
        c = im.crop(box)
        c = c.resize((c.width * 2, c.height * 2), Image.LANCZOS)
        c.save(f"{prefix}_{name}.png")
        print(f"  {prefix}_{name}.png")


if __name__ == "__main__":
    main()
