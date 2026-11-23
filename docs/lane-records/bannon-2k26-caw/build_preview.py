#!/usr/bin/env python3
"""Build the standalone 2K26 CAW browser preview (preview/preview.html).

This is a PREVIEW of the wired UI, rendered from the real catalog JSON —
it is NOT Bannon itself (the game could not be run in this lane: the
fetched tree was flagged by an execution-risk check). It shows exactly
what the Creation Suite's 2K26 category browser will contain once the
payload lands: all 54 real categories, their real table sizes, their
Bannon screens, and the honest 'decode pending' state for part counts.

Run: python3 build_preview.py
Screenshot: chrome-headless-shell --headless --screenshot=... --window-size=1280,2200 file://.../preview.html
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
CAT = json.load(open(os.path.join(HERE, "payload/assets/creation/wwe2k26-caw-catalog.json")))

SECTIONS = [
    ("face", "FACE", "Head, eyes, scars, paint, hair — 18 categories"),
    ("body", "BODY", "Body type, skin, body hair, body paint, veins — 12 categories"),
    ("attire", "ATTIRE", "Tops, bottoms, boots, masks, pads, accessories — 24 categories"),
]

def fmt_bytes(n):
    if n is None: return "—"
    if n >= 1024 * 1024: return f"{n / 1024 / 1024:.2f} MB"
    if n >= 1024: return f"{n / 1024:.1f} KB"
    return f"{n} B"

def card(j):
    size = max((c["expandedSize"] or 0) for c in j["copies"])
    return f"""<div class="card">
      <div class="cat">{j['category']}</div>
      <div class="lbl">{j.get('label', j['category'])}</div>
      <div class="meta">{j['bannonView']} · {j['bannonTarget']}</div>
      <div class="meta">table {fmt_bytes(size)} · {j['copies'][0]['bakedfile']}</div>
      <div class="pending">parts: decode pending</div>
    </div>"""

# Labels from the TS module (kept in sync by hand — same source of truth).
LABELS = {
    "HEAD_TYPE": "Head Shape", "HEAD_OTHER": "Head (Other)", "EYE": "Eyes",
    "EYEBROW": "Eyebrows", "EYELASHE": "Eyelashes", "LIP": "Lips", "TEETH": "Teeth",
    "HEAD_BLEMISHES": "Blemishes", "HEADWRINKLE": "Wrinkles",
    "MARKS_SCARS": "Marks & Scars", "SCARS": "Scars",
    "FACE_PAINT": "Face Paint", "MAKE_UP": "Makeup",
    "HAIR": "Hair", "HAIR_SHAVE_DESIGNS": "Shave Designs", "GOATEE": "Goatee",
    "MUSTACHE": "Mustache", "SIDEBURNS": "Sideburns",
    "BODY_TYPE": "Body Type", "SkinColors": "Skin Colour", "CASTextures": "Skin Texture",
    "BODY_HAIR_ARM": "Arm Hair", "BODY_HAIR_BACK": "Back Hair",
    "BODY_HAIR_FRONT": "Chest Hair", "BODY_HAIR_LEG": "Leg Hair",
    "BODY_PAINT_ARM": "Arm Paint", "BODY_PAINT_BACK": "Back Paint",
    "BODY_PAINT_FRONT": "Chest Paint", "BODY_PAINT_LEG": "Leg Paint",
    "BODY_VEIN": "Veins",
    "TOPS": "Tops", "JACKETS": "Jackets", "OUTFITS": "Outfits",
    "COMBINATION": "Combinations", "BRASSIERE": "Brassiere",
    "ELBOW_PADS": "Elbow Pads", "WRIST": "Wristbands",
    "ARM_ACCESSORY": "Arm Accessories", "UPPER_ACCESSORY": "Upper Accessories",
    "BOTTOMS": "Bottoms", "TIGHTS": "Tights", "UNDERWEAR": "Underwear",
    "UNDERWEAR_DESIGN": "Underwear Designs", "KNEE_PADS": "Knee Pads",
    "KICKPADS": "Kickpads", "SOCKS": "Socks", "SHOES": "Shoes & Boots",
    "CAP_HATS": "Caps & Hats", "HORN": "Horns",
    "MASK": "Masks", "MASK_DESIGN": "Mask Designs",
    "GLASSES": "Glasses", "PIERCE": "Piercings", "BELT": "Belts",
}
for j in CAT["jtables"]:
    j["label"] = LABELS.get(j["category"], j["category"])

sections_html = ""
# UI order = the order in src/data/caw2k26.ts (head -> details -> makeup ->
# hair; body type first; attire upper -> lower -> headwear -> masks -> acc).
ORDER = [
    "HEAD_TYPE", "HEAD_OTHER", "EYE", "EYEBROW", "EYELASHE", "LIP", "TEETH",
    "HEAD_BLEMISHES", "HEADWRINKLE", "MARKS_SCARS", "SCARS",
    "FACE_PAINT", "MAKE_UP",
    "HAIR", "HAIR_SHAVE_DESIGNS", "GOATEE", "MUSTACHE", "SIDEBURNS",
    "BODY_TYPE", "SkinColors", "CASTextures",
    "BODY_HAIR_ARM", "BODY_HAIR_BACK", "BODY_HAIR_FRONT", "BODY_HAIR_LEG",
    "BODY_PAINT_ARM", "BODY_PAINT_BACK", "BODY_PAINT_FRONT", "BODY_PAINT_LEG",
    "BODY_VEIN",
    "TOPS", "JACKETS", "OUTFITS", "COMBINATION", "BRASSIERE",
    "ELBOW_PADS", "WRIST", "ARM_ACCESSORY", "UPPER_ACCESSORY",
    "BOTTOMS", "TIGHTS", "UNDERWEAR", "UNDERWEAR_DESIGN",
    "KNEE_PADS", "KICKPADS", "SOCKS", "SHOES",
    "CAP_HATS", "HORN", "MASK", "MASK_DESIGN",
    "GLASSES", "PIERCE", "BELT",
]
order_idx = {c: i for i, c in enumerate(ORDER)}
for sec_id, sec_title, sec_sub in SECTIONS:
    items = sorted([j for j in CAT["jtables"] if j["bannonSection"] == sec_id],
                   key=lambda j: order_idx.get(j["category"], 99))
    cards = "\n".join(card(j) for j in items)
    sections_html += f"""
    <h2>{sec_title} <span class="sub">{sec_sub}</span></h2>
    <div class="grid">{cards}</div>"""

morph_rows = "\n".join(
    f"<tr><td>{m['region']}</td><td>{m['bannonSlider']}</td><td>{m['note']}</td></tr>"
    for m in CAT["body_morph_regions"]
)

html = f"""<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>2K26 CAW Browser — Preview</title>
<style>
  * {{ box-sizing: border-box; margin: 0; padding: 0; }}
  body {{ background: #0a0a0a; color: #e5e5e5; font-family: system-ui, sans-serif; padding: 24px; }}
  .banner {{ background: #312e81; border: 1px solid #6366f1; border-radius: 12px; padding: 16px 20px; margin-bottom: 20px; }}
  .banner h1 {{ font-size: 20px; letter-spacing: .08em; }}
  .banner p {{ font-size: 13px; color: #c7d2fe; margin-top: 6px; line-height: 1.5; }}
  .banner .warn {{ color: #fbbf24; font-weight: 700; }}
  .stats {{ display: flex; gap: 12px; margin-bottom: 24px; flex-wrap: wrap; }}
  .stat {{ background: #171717; border: 1px solid #262626; border-radius: 10px; padding: 12px 16px; }}
  .stat b {{ display: block; font-size: 22px; color: #818cf8; }}
  .stat span {{ font-size: 11px; text-transform: uppercase; letter-spacing: .12em; color: #a3a3a3; }}
  h2 {{ font-size: 15px; letter-spacing: .14em; margin: 26px 0 12px; color: #fff; }}
  h2 .sub {{ font-size: 12px; letter-spacing: 0; color: #a3a3a3; font-weight: 400; margin-left: 8px; }}
  .grid {{ display: grid; grid-template-columns: repeat(auto-fill, minmax(210px, 1fr)); gap: 10px; }}
  .card {{ background: #171717; border: 1px solid #262626; border-radius: 10px; padding: 12px; }}
  .card .cat {{ font-size: 11px; font-weight: 800; letter-spacing: .08em; color: #818cf8; }}
  .card .lbl {{ font-size: 15px; font-weight: 700; margin: 4px 0 6px; }}
  .card .meta {{ font-size: 11px; color: #a3a3a3; line-height: 1.5; }}
  .card .pending {{ font-size: 11px; color: #fbbf24; margin-top: 6px; font-weight: 600; }}
  table {{ width: 100%; border-collapse: collapse; margin-top: 8px; font-size: 12px; }}
  th, td {{ text-align: left; padding: 8px 10px; border-bottom: 1px solid #262626; }}
  th {{ color: #a3a3a3; text-transform: uppercase; letter-spacing: .1em; font-size: 10px; }}
  .vs {{ display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 8px; }}
  .vs div {{ background: #171717; border: 1px solid #262626; border-radius: 10px; padding: 14px; font-size: 13px; line-height: 1.7; }}
  .vs b {{ color: #818cf8; }}
  .foot {{ margin-top: 28px; font-size: 11px; color: #737373; line-height: 1.6; }}
</style></head><body>
  <div class="banner">
    <h1>WWE 2K26 CREATE-A-SUPERSTAR &mdash; CATEGORY BROWSER</h1>
    <p><span class="warn">PREVIEW &mdash; NOT IN-GAME.</span> Standalone render of the wired UI design,
    built from the real catalog (<code>wwe2k26-caw-catalog.json</code>). The game itself could not be
    run in this lane, so this shows the design for approval &mdash; it is not a screenshot of Bannon.</p>
  </div>
  <div class="stats">
    <div class="stat"><b>54</b><span>2K26 part categories</span></div>
    <div class="stat"><b>18 / 12 / 24</b><span>Face / Body / Attire</span></div>
    <div class="stat"><b>12</b><span>Body-morph regions</span></div>
    <div class="stat"><b>12.4 MB</b><span>Jtable data (expanded)</span></div>
    <div class="stat"><b>200</b><span>2K26 CAW save slots</span></div>
    <div class="stat"><b>40+</b><span>2K26 body templates</span></div>
  </div>
  <h2>WHAT CHANGES <span class="sub">today&rsquo;s hardcoded placeholders vs the 2K26 tables</span></h2>
  <div class="vs">
    <div><b>Today (hardcoded in CreationSuite.tsx)</b><br>
    Hair: 4 styles &middot; Facial hair: 4 &middot; Scars: 8 &middot; Blemishes: 5 &middot;
    Face paint: 4 &middot; Teeth: 3 &middot; Head shapes: 5 &middot; Headwear: 3 &middot;
    Masks: 3 &middot; Accessories: 5 &middot; Body templates: 4</div>
    <div><b>After the 2K26 decode</b><br>
    Every panel driven by its real 2K26 table &mdash; HAIR, GOATEE, MUSTACHE, SIDEBURNS,
    SCARS, FACE_PAINT, TEETH, HEAD_TYPE, CAP_HATS, MASK, GLASSES, PIERCE, BELT,
    BODY_TYPE (40+ templates) and 40 more categories. Part counts land with the decode.</div>
  </div>
  {sections_html}
  <h2>BODY MORPHING <span class="sub">2K26&rsquo;s 12 regions &rarr; Bannon body sliders (6 are new)</span></h2>
  <table><tr><th>2K26 region</th><th>Bannon slider</th><th>Note</th></tr>{morph_rows}</table>
  <div class="foot">Source: WWE 2K26 v1.06 CAK catalogs (bakedfile01/02/03) + extracted CAS subsets.
  Part counts per category are null until tools/caw2k26/decode_jtables.py runs (approval pending).
  No part names are invented anywhere in this preview.</div>
</body></html>"""

os.makedirs(os.path.join(HERE, "preview"), exist_ok=True)
out = os.path.join(HERE, "preview", "preview.html")
open(out, "w").write(html)
print(f"wrote {out} ({len(html):,} bytes)")
