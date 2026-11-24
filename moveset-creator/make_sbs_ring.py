#!/usr/bin/env python3
"""Creator 2K Ring proof: real WWE 2K26 RAW ring on top, our creator ring
below. Output: shots/sbs-ring-*.png"""
from PIL import Image, ImageDraw, ImageFont
import os

BASE = os.path.expanduser("~/workspace/moveset-creator-v2")
REFS = os.path.join(BASE, "refs", "2k26ring")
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


def composite(ref_path, ours_path, out_path, ref_label, ours_label):
    ref = scale_to(Image.open(ref_path), W)
    ours = scale_to(Image.open(ours_path), W)
    total_h = BAR + ref.height + DIV + BAR + ours.height
    out = Image.new("RGB", (W, total_h), "#060608")
    out.paste(label_bar("WWE 2K26 — REAL RAW RING", ref_label, "#1a1a1e"), (0, 0))
    out.paste(ref, (0, BAR))
    out.paste(Image.new("RGB", (W, DIV), "#e10600"), (0, BAR + ref.height))
    out.paste(label_bar("BANNON CREATOR", ours_label, "#5c0600"),
              (0, BAR + ref.height + DIV))
    out.paste(ours, (0, BAR + ref.height + DIV + BAR))
    out.save(out_path)
    print(out_path, out.size)


REF = os.path.join(REFS, "ref-raw-gamerant.jpg")
PAIRS = [
    ("arena26-default.png", "sbs-ring-arena26.png", "GameRant Ringside Report #4",
     "creator MOVES view · real 2K26 ring + FleetCenter arena"),
    ("arena26-high.png", "sbs-arena26-high.png", "GameRant Ringside Report #4",
     "creator high view · ring + barricade + stage + titantron"),
    ("arena26-led.png", "sbs-ring-led26.png", "GameRant Ringside Report #4",
     "creator MOVES view · LED apron variant"),
    ("ring2k26-creator-wide.png", "sbs-ring-creator.png", "GameRant Ringside Report #4",
     "creator MOVES view, 1280px · cloth apron (2K19 arena, superseded)"),
    ("ring2k26-cloth-wide.png", "sbs-ring-blender.png", "GameRant Ringside Report #4",
     "Blender verification render · cloth apron + LED barricade"),
    ("ring-legacy-creator-wide.png", "sbs-ring-legacy.png", "GameRant Ringside Report #4",
     "creator MOVES view, 1280px · LEGACY procedural ring (back option)"),
]

for ours, out, ref_sub, ours_sub in PAIRS:
    ours_path = os.path.join(SHOTS, ours)
    if not os.path.exists(ours_path):
        print("skip (missing):", ours)
        continue
    composite(REF, ours_path, os.path.join(SHOTS, out), ref_sub, ours_sub)
print("done")
