#!/usr/bin/env python3
"""v9 proof: real 2K screen on top, Bannon v9 (390px) below, with the
measured panel boxes drawn on BOTH halves so the geometry comparison is
legible. Ref boxes come from MEASURED_GEOMETRY.md (visual-grounding
measurements, 0-1000 = % of screen); v9 boxes come from shots/
v9-measure.json (getBoundingClientRect, % of the 390x844 viewport),
read live so the boxes always match the shots.
Output: shots/sbs9-*.png

Screens with no direct real-2K ref in refs/ (copy-from, practice) pair
with the CLOSEST real screen and say so in the label — the picker
pattern (roster select) for the pickers, the in-ring browser shot for
the practice session. No fake refs."""
from PIL import Image, ImageDraw, ImageFont
import json
import os

BASE = os.path.expanduser("~/workspace/moveset-creator-features")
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

try:
    MEASURED = json.load(open(os.path.join(SHOTS, "v9-measure.json")))
except Exception:
    MEASURED = {}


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
    """boxes: list of (x0, y0, x1, y1, label[, "below"]) in 0-1000 coords."""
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


def v9_boxes(shot, specs):
    """specs: list of (selector, label). Rects from v9-measure.json,
    % of viewport -> 0-1000 coords. Missing selectors are skipped."""
    m = MEASURED.get(shot, {})
    out = []
    for sel, label in specs:
        r = m.get(sel)
        if not r:
            continue
        out.append((r["x"] * 10, r["y"] * 10, (r["x"] + r["w"]) * 10,
                    (r["y"] + r["h"]) * 10,
                    "%s %d%%w x %d%%h" % (label, round(r["w"]), round(r["h"]))))
    return out


def composite(ref_path, v9_path, out_path, game, ref_label, v9_label, ref_boxes, v9b):
    name = out_path.rsplit("sbs9-", 1)[1].rsplit(".", 1)[0].split("-", 1)[1].upper()
    ref = scale_to(Image.open(ref_path), W)
    ref = draw_boxes(ref, ref_boxes, "#ff3b30")
    v9 = scale_to(Image.open(v9_path), W)
    v9 = draw_boxes(v9, v9b, "#2ecc71")
    total_h = BAR + ref.height + DIV + BAR + v9.height
    out = Image.new("RGB", (W, total_h), "#060608")
    out.paste(label_bar("WWE %s — REAL SCREEN · %s" % (game, name), "measured boxes in red", "#1a1a1e"), (0, 0))
    out.paste(ref, (0, BAR))
    div = Image.new("RGB", (W, DIV), "#e10600")
    out.paste(div, (0, BAR + ref.height))
    out.paste(label_bar("BANNON v9 · %s" % name, "our panels in green · 390px", "#5c0600"), (0, BAR + ref.height + DIV))
    out.paste(v9, (0, BAR + ref.height + DIV + BAR))
    out.save(out_path)
    print(out_path, out.size)


PAIRS = [
    ("2k25-category-list-alex-shelley.jpg", "v9-chono-moves.png", "sbs9-1-moves.png",
     "2K25", "MOVES — full-screen ring, menu left",
     "MOVES — COPY row added below SYSTEM — 390px",
     [(49, 131, 312, 825, "menu 26%w x 69%h"),
      (315, 175, 566, 430, "sub 25%w"),
      (313, 458, 819, 800, "ring")],
     [(".fp-moves", "menu"), (".fp-sub", "sub")]),
    ("2k25-front-rear-slots-veronica.jpg", "v9-chono-front.png", "sbs9-2-slots-front.png",
     "2K25", "SLOT CARDS — ring visible centre-right",
     "STANDING / FRONT — input lines + AI chips — 390px",
     [(317, 175, 580, 842, "slots 26%w x 67%h"),
      (250, 463, 820, 797, "ring")],
     [(".fp-slots-sub", "subcats"), (".fp-slots", "slots")]),
    ("2k25-front-rear-slots-veronica.jpg", "v9-chono-ground.png", "sbs9-3-slots-ground.png",
     "2K25", "SLOT CARDS — same family, ground list",
     "GROUND — AI chips on every card — 390px",
     [(317, 175, 580, 842, "slots 26%w x 67%h"),
      (250, 463, 820, 797, "ring")],
     [(".fp-slots", "slots")]),
    ("2k25-finishers-adam-cole.jpg", "v9-chono-finishers.png", "sbs9-4-finishers.png",
     "2K25", "SPECIAL MOVES / FINISHERS",
     "FINISHERS — select-then-act, footer SELECT/SWAP/PREVIEW — 390px",
     [(25, 179, 283, 761, "panel 26%w x 58%h")],
     [(".fp-fin", "panel")]),
    ("2k25-finishers-adam-cole.jpg", "v9-chono-signatures.png", "sbs9-5-signatures.png",
     "2K25", "FINISHERS layout (signatures share it)",
     "SIGNATURES — Y input line on every card — 390px",
     [(25, 179, 283, 761, "panel 26%w x 58%h")],
     [(".fp-fin", "panel")]),
    ("2k26-finisher-browser-leaping-stomp.webp", "v9-browser.png", "sbs9-6-browser.png",
     "2K26", "MOVE BROWSER — wrestler performing the move",
     "MOVE BROWSER — PREVIEW button in footer — 390px",
     [(48, 122, 312, 905, "list 26%w x 78%h"),
      (464, 75, 761, 746, "wrestler 30%w")],
     [("#br-list", "list"), ("#br-compare", "add/replace")]),
    ("2k26-finisher-browser-leaping-stomp.webp", "v9-browser-preview.png", "sbs9-7-browser-preview.png",
     "2K26", "MOVE BROWSER — the move plays on the body",
     "PREVIEW pressed, no clip yet — honest pending state — 390px",
     [(48, 122, 312, 905, "list 26%w x 78%h"),
      (464, 75, 761, 746, "wrestler 30%w")],
     [("#br-list", "list"), ("#pv-chip", "pending chip")]),
    ("2k25-ai-settings-panel.png", "v9-ai.png", "sbs9-8-ai.png",
     "2K25", "AI SETTINGS — centred panel, 3 rows, SAVE bar",
     "AI SETTINGS — same 3 rows, explanation below — 390px",
     [(310, 220, 690, 700, "panel ~38%w")],
     [(".fp-ai", "AI panel")]),
    ("2k25-roster-select-john-cena-03.png", "v9-copyfrom.png", "sbs9-9-copyfrom.png",
     "2K25", "ROSTER PICKER (closest real screen — no 2K copy shot in refs)",
     "COPY FROM SUPERSTAR — picker + confirm strip — 390px",
     [(24, 171, 308, 888, "list 28%w")],
     [(".fp-copy", "picker"), (".fp-copy-detail", "detail")]),
    ("2k25-roster-select-john-cena-03.png", "v9-practice-opts.png", "sbs9-10-practice-opts.png",
     "2K25", "ROSTER PICKER (closest real screen — opponent pick)",
     "PRACTICE PLAY — opponent picker + VS strip — 390px",
     [(24, 171, 308, 888, "list 28%w")],
     [(".fp-practice", "picker"), (".fp-pv-detail", "VS detail")]),
    ("2k26-finisher-browser-leaping-stomp.webp", "v9-practice.png", "sbs9-11-practice.png",
     "2K26", "IN-RING (closest real screen — two bodies in the ring)",
     "PRACTICE — both bodies staged, trial list — 390px",
     [(464, 75, 761, 746, "wrestler 30%w")],
     [(".fp-practice", "trial list"), (".fp-pv-detail", "move card")]),
    ("2k25-roster-select-john-cena-03.png", "v9-roster-chono.png", "sbs9-12-roster.png",
     "2K25", "ROSTER SELECT — model dominates right",
     "SELECT SUPERSTAR — unchanged in v9, re-shot — 390px",
     [(24, 171, 308, 888, "list 28%w"),
      (642, 38, 996, 1000, "model 35%w x 96%h")],
     [(".fp-roster", "list"), (".fp-detail", "detail strip")]),
]

for ref, v9, out, game, rl, vl, rb, vb in PAIRS:
    rp, vp = os.path.join(REFS, ref), os.path.join(SHOTS, v9)
    if not os.path.exists(vp):
        print("SKIP (missing v9 shot):", vp)
        continue
    if not os.path.exists(rp):
        print("SKIP (missing ref):", rp)
        continue
    composite(rp, vp, os.path.join(SHOTS, out), game, rl, vl, rb, v9_boxes(v9, vb))
print("done")
