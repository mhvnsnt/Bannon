#!/usr/bin/env python3
"""v8 proof: real 2K screen on top, Bannon v8 (390px) below, with the
measured panel boxes drawn on BOTH halves so the geometry comparison is
legible. Ref boxes come from MEASURED_GEOMETRY.md (visual-grounding
measurements, 0-1000 = % of screen); v8 boxes come from shots/
v8-measure.json (getBoundingClientRect, % of the 390x844 viewport).
Output: shots/sbs8-*.png"""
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
    FONT_BOX = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 15)
except Exception:
    FONT = ImageFont.load_default()
    FONT_SM = FONT
    FONT_BOX = FONT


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


def draw_boxes(img, boxes, color="#ff3b30"):
    """boxes: list of (x0, y0, x1, y1, label[, "below"]) in 0-1000 coords.
    "below" puts the label inside the box's top edge instead of above it
    (for boxes whose top sits on the header, e.g. the roster render)."""
    d = ImageDraw.Draw(img)
    w, h = img.size
    for b in boxes:
        x0, y0, x1, y1, label = b[0], b[1], b[2], b[3], b[4]
        below = len(b) > 5 and b[5] == "below"
        px0, py0 = x0 / 1000 * w, y0 / 1000 * h
        px1, py1 = x1 / 1000 * w, y1 / 1000 * h
        d.rectangle([px0, py0, px1, py1], outline=color, width=3)
        if label:
            tw = d.textlength(label, font=FONT_BOX)
            tx = min(max(px0, 0), w - tw - 8)
            ty = py0 + 4 if below else max(py0 - 20, 0)
            d.rectangle([tx, ty, tx + tw + 8, ty + 19], fill=color)
            d.text((tx + 4, ty + 2), label, font=FONT_BOX, fill="#ffffff")
    return img


def composite(ref_path, v8_path, out_path, game, ref_label, v8_label, ref_boxes, v8_boxes):
    name = out_path.rsplit("sbs8-", 1)[1].rsplit(".", 1)[0].split("-", 1)[1].upper()
    ref = scale_to(Image.open(ref_path), W)
    ref = draw_boxes(ref, ref_boxes, "#ff3b30")
    v8 = scale_to(Image.open(v8_path), W)
    v8 = draw_boxes(v8, v8_boxes, "#2ecc71")
    total_h = BAR + ref.height + DIV + BAR + v8.height
    out = Image.new("RGB", (W, total_h), "#060608")
    out.paste(label_bar("WWE %s — REAL SCREEN · %s" % (game, name), "measured boxes in red", "#1a1a1e"), (0, 0))
    out.paste(ref, (0, BAR))
    div = Image.new("RGB", (W, DIV), "#e10600")
    out.paste(div, (0, BAR + ref.height))
    out.paste(label_bar("BANNON v8 · %s" % name, "our panels in green · 390px", "#5c0600"), (0, BAR + ref.height + DIV))
    out.paste(v8, (0, BAR + ref.height + DIV + BAR))
    out.save(out_path)
    print(out_path, out.size)


# v8 boxes: filled from shots/v8-measure.json after the shot run
# (getBoundingClientRect % of 390x844, x10 into 0-1000 coords).
PAIRS = [
    ("2k25-category-list-alex-shelley.jpg", "v8-chono-moves.png", "sbs8-1-moves.png",
     "2K25", "MOVES — full-screen ring, menu left",
     "MOVES — full-screen 2K19 arena + Bannon — 390px",
     [(49, 131, 312, 825, "menu 26%w x 69%h"),
      (315, 175, 566, 430, "sub 25%w"),
      (313, 458, 819, 800, "ring")],
     [(20, 90, 360, 624, "menu 34%w x 53%h"),
      (380, 90, 700, 264, "sub 32%w")]),
    ("2k25-front-rear-slots-veronica.jpg", "v8-chono-front.png", "sbs8-2-slots.png",
     "2K25", "SLOT CARDS — ring visible centre-right",
     "STANDING / FRONT SLOTS — 390px",
     [(317, 175, 580, 842, "slots 26%w x 67%h"),
      (250, 463, 820, 797, "ring")],
     [(20, 90, 280, 261, "subcats 26%w"),
      (300, 90, 640, 890, "slots 34%w x 80%h")]),
    ("2k25-finishers-adam-cole.jpg", "v8-chono-finishers.png", "sbs8-3-finishers.png",
     "2K25", "SPECIAL MOVES / FINISHERS",
     "FINISHERS — 390px",
     [(25, 179, 283, 761, "panel 26%w x 58%h")],
     [(20, 90, 380, 770, "panel 36%w x 68%h")]),
    ("2k26-finisher-browser-leaping-stomp.webp", "v8-browser.png", "sbs8-4-browser.png",
     "2K26", "MOVE BROWSER — wrestler performing the move",
     "MOVE BROWSER — Bannon standing (no move preview yet) — 390px",
     [(48, 122, 312, 905, "list 26%w x 78%h"),
      (464, 75, 761, 746, "wrestler 30%w")],
     [(20, 210, 420, 760, "list 40%w x 55%h"),
      (20, 818, 780, 915, "add/replace 76%w")]),
    ("2k25-roster-select-john-cena-03.png", "v8-roster-chono.png", "sbs8-5-roster.png",
     "2K25", "ROSTER SELECT — model dominates right",
     "SELECT SUPERSTAR — render right, list small — 390px",
     [(24, 171, 308, 888, "list 28%w"),
      (642, 38, 996, 1000, "model 35%w x 96%h")],
     [(20, 90, 420, 730, "list 40%w x 64%h"),
      (220, 30, 1000, 730, "render 78%w x 70%h", "below"),
      (20, 772, 980, 930, "detail strip")]),
]

for ref, v8, out, game, rl, vl, rb, vb in PAIRS:
    rp, vp = os.path.join(REFS, ref), os.path.join(SHOTS, v8)
    if not os.path.exists(vp):
        print("SKIP (missing v8 shot):", vp)
        continue
    composite(rp, vp, os.path.join(SHOTS, out), game, rl, vl, rb, vb)
print("done")
