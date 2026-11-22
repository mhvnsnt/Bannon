#!/usr/bin/env python3
"""Build side-by-side proof composites: real 2K25 screen on top,
Bannon v2 (390px) below, with label bars. Output: shots/sbs-*.png"""
from PIL import Image, ImageDraw, ImageFont
import os

BASE = os.path.expanduser("~/workspace/moveset-creator-v2")
REFS = os.path.join(BASE, "refs")
SHOTS = os.path.join(BASE, "shots")
W = 800
BAR = 40
DIV = 6

try:
    FONT = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 22)
    FONT_SM = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 17)
except Exception:
    FONT = ImageFont.load_default()
    FONT_SM = FONT


def label_bar(text, sub, bg, fg="#ffffff"):
    bar = Image.new("RGB", (W, BAR), bg)
    d = ImageDraw.Draw(bar)
    d.text((14, 8), text, font=FONT, fill=fg)
    if sub:
        tw = d.textlength(sub, font=FONT_SM)
        d.text((W - 14 - tw, 11), sub, font=FONT_SM, fill="#c8c8c8")
    return bar


def scale_to(img, w):
    r = w / img.width
    return img.convert("RGB").resize((w, int(img.height * r)), Image.LANCZOS)


def composite(ref_path, v2_path, out_path, ref_label, v2_label):
    ref = scale_to(Image.open(ref_path), W)
    v2 = scale_to(Image.open(v2_path), W)
    total_h = BAR + ref.height + DIV + BAR + v2.height
    out = Image.new("RGB", (W, total_h), "#060608")
    out.paste(label_bar("WWE 2K25 — REAL SCREEN", ref_label, "#1a1a1e"), (0, 0))
    out.paste(ref, (0, BAR))
    div = Image.new("RGB", (W, DIV), "#e10600")
    out.paste(div, (0, BAR + ref.height))
    out.paste(label_bar("BANNON v2", v2_label, "#5c0600"), (0, BAR + ref.height + DIV))
    out.paste(v2, (0, BAR + ref.height + DIV + BAR))
    out.save(out_path)
    print(out_path, out.size)


PAIRS = [
    ("2k25-roster-select-john-cena-03.png", "v3-roster.png", "sbs3-1-roster.png",
     "ROSTER SELECT", "SELECT SUPERSTAR — 209 WRESTLERS — 390px"),
    ("2k25-category-list-alex-shelley.jpg", "v3-standing2.png", "sbs3-2-moves.png",
     "MOVES / CATEGORIES", "MOVES — STANDING EXPANDED — 390px"),
    ("2k25-front-rear-slots-veronica.jpg", "v3-slots.png", "sbs3-3-slots.png",
     "SLOT CARDS", "GROUND SLOTS — 390px"),
    ("2k25-move-browser-cody-cutter.jpg", "v3-browser.png", "sbs3-4-browser.png",
     "MOVE BROWSER", "MOVE BROWSER — 390px"),
    ("2k25-finishers-adam-cole.jpg", "v3-finishers.png", "sbs3-5-finishers.png",
     "SPECIAL MOVES / FINISHERS", "FINISHERS — 390px"),
]

for ref, v2, out, rl, vl in PAIRS:
    composite(os.path.join(REFS, ref), os.path.join(SHOTS, v2),
              os.path.join(SHOTS, out), rl, vl)
print("done")
