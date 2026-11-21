#!/usr/bin/env python3
"""v5 layout proof: real 2K screen on top, Bannon v5 (390px) below.
Same builder as make_sbs.py but with a per-pair game label (2K25/2K26)
and v5 shots. Output: shots/sbs5-*.png"""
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


def composite(ref_path, v5_path, out_path, game, ref_label, v5_label):
    ref = scale_to(Image.open(ref_path), W)
    v5 = scale_to(Image.open(v5_path), W)
    total_h = BAR + ref.height + DIV + BAR + v5.height
    out = Image.new("RGB", (W, total_h), "#060608")
    out.paste(label_bar("WWE %s — REAL SCREEN" % game, ref_label, "#1a1a1e"), (0, 0))
    out.paste(ref, (0, BAR))
    div = Image.new("RGB", (W, DIV), "#e10600")
    out.paste(div, (0, BAR + ref.height))
    out.paste(label_bar("BANNON v5", v5_label, "#5c0600"), (0, BAR + ref.height + DIV))
    out.paste(v5, (0, BAR + ref.height + DIV + BAR))
    out.save(out_path)
    print(out_path, out.size)


PAIRS = [
    ("2k25-category-list-alex-shelley.jpg", "v5-chono-moves.png", "sbs5-1-moves.png",
     "2K25", "MOVES / CATEGORIES — ringside ring, menu left",
     "MOVES — ring band on top, menu below — 390px"),
    ("2k25-front-rear-slots-veronica.jpg", "v5-chono-ground.png", "sbs5-2-slots.png",
     "2K25", "SLOT CARDS — ring visible centre-right",
     "GROUND SLOTS — ring band pinned — 390px"),
    ("2k25-finishers-adam-cole.jpg", "v5-chono-finishers.png", "sbs5-3-finishers.png",
     "2K25", "SPECIAL MOVES / FINISHERS",
     "FINISHERS — KoC2 STF — 390px"),
    ("2k26-finisher-browser-leaping-stomp.webp", "v5-chono-bannon.png", "sbs5-4-preview.png",
     "2K26", "CLOSE-UP PREVIEW — dummies large, ropes in shot",
     "BANNON IN RING — close-up framing — 390px"),
    ("2k25-roster-select-john-cena-03.png", "v5-roster.png", "sbs5-5-roster.png",
     "2K25", "ROSTER SELECT", "SELECT SUPERSTAR — unchanged — 390px"),
]

for ref, v5, out, game, rl, vl in PAIRS:
    composite(os.path.join(REFS, ref), os.path.join(SHOTS, v5),
              os.path.join(SHOTS, out), game, rl, vl)
print("done")
