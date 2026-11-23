#!/usr/bin/env python3
"""Build labeled contact sheets (JPG) + GALLERY.md + gallery.html for the 71 versions."""
import json, os, textwrap
from PIL import Image, ImageDraw, ImageFont

WD = os.path.expanduser("~/workspace/version-gallery")
PV = os.path.join(WD, "previews")
SH = os.path.join(WD, "sheets")
os.makedirs(SH, exist_ok=True)

data = json.load(open(os.path.join(WD, "preview_manifest.json")))
versions = {v["key"]: v for v in data["versions"]}
manifest = data["manifest"]

# ---- verify every preview opens ------------------------------------------
verified = {}
for key, m in manifest.items():
    if m["status"] != "ok":
        continue
    p = os.path.join(PV, m["file"])
    try:
        im = Image.open(p)
        im.verify()
        im2 = Image.open(p)
        verified[key] = {"file": m["file"], "size": im2.size, "mode": im2.mode}
    except Exception as e:
        print("BAD IMAGE", key, e)
print("verified images:", len(verified), "/", len(manifest))

# ---- fonts ----------------------------------------------------------------
def font(bold=False, size=28):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf" if bold else "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
              "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()

F_TITLE = font(True, 44)
F_SUB = font(False, 26)
F_NAME = font(True, 30)
F_VER = font(False, 25)
F_META = font(False, 23)
F_NOTE = font(False, 22)

BG = (18, 19, 22)
PANEL = (36, 37, 42)
IMG_BG = (12, 12, 14)
WHITE = (240, 240, 240)
MUTED = (170, 172, 180)
ACCENT = (255, 190, 60)
NOTE_C = (140, 200, 255)

PANEL_W = 540
IMG_H = 400
LABEL_H = 162
GAP = 16
MARGIN = 20
HEADER_H = 110
FOOTER_H = 56

NOTES = {
    "blacktiger_mask": "Mask only — not a full character",
    "sasaki": "Also covers Power Warrior (same person)",
    "extreme_pack": "Pack preview — Gladiator + Acid + Mike Awesome, Trent Acid, Sabu + more",
    "muta_masktrim": "CAS part only — not a character",
    "suicide_tna_2k22": "Pack preview — Suicide is one of several in the pack",
    "suicide_tna_2k23": "Pack preview — Suicide is one of several in the pack",
    "suicide_gfx_2k19": "Entrance graphics only — no character model",
    "suicide_gfx_2k24": "Entrance graphics only — no character model",
    "suicide_gfx_2k25": "Entrance graphics only — no character model",
    "mil_muertes": "Pack preview — Mil Muertes is one of 16 in the pack",
    "mil_muertes_gfx": "Entrance graphics + theme — no character model",
    "johnny_elite": "Attire retexture only — uses the stock 2K22 Morrison base",
    "johnny_elite_theme": "Sound file only — no character model",
    "morrison_gfx": "Entrance graphics only — no character model",
    "morrison_2k25": "Includes moveset + titantron / music / stage extras",
}

def wrap(draw, text, fnt, width):
    words = text.split()
    lines, cur = [], ""
    for w in words:
        t = (cur + " " + w).strip()
        if draw.textlength(t, font=fnt) <= width:
            cur = t
        else:
            if cur:
                lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines

def build_sheet(sheet_key, title, subtitle, keys):
    cols = 2
    rows = (len(keys) + cols - 1) // cols
    W = MARGIN * 2 + PANEL_W * cols + GAP * (cols - 1)
    H = HEADER_H + MARGIN + rows * (IMG_H + LABEL_H) + GAP * (rows - 1) + FOOTER_H + MARGIN
    sheet = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((MARGIN, 18), title, font=F_TITLE, fill=WHITE)
    d.text((MARGIN, 70), subtitle, font=F_SUB, fill=MUTED)
    d.line([(MARGIN, HEADER_H - 8), (W - MARGIN, HEADER_H - 8)], fill=(70, 71, 78), width=2)
    for i, key in enumerate(keys):
        v = versions[key]
        m = manifest[key]
        r, c = divmod(i, cols)
        x = MARGIN + c * (PANEL_W + GAP)
        y = HEADER_H + MARGIN + r * (IMG_H + LABEL_H + GAP)
        d.rounded_rectangle([x, y, x + PANEL_W, y + IMG_H + LABEL_H], radius=10, fill=PANEL)
        # image (letterboxed)
        img_path = os.path.join(PV, m["file"])
        im = Image.open(img_path).convert("RGB")
        im.thumbnail((PANEL_W - 16, IMG_H - 16), Image.LANCZOS)
        ix = x + (PANEL_W - im.width) // 2
        iy = y + 8 + (IMG_H - 16 - im.height) // 2
        sheet.paste(im, (ix, iy))
        # label
        ly = y + IMG_H + 10
        lx = x + 14
        lw = PANEL_W - 28
        d.text((lx, ly), v["person"], font=F_NAME, fill=WHITE)
        ly += 38
        for ln in wrap(d, v["version"], F_VER, lw)[:2]:
            d.text((lx, ly), ln, font=F_VER, fill=MUTED)
            ly += 30
        d.text((lx, ly), "%s  •  %s" % (v["game"], v["author"]), font=F_META, fill=ACCENT)
        ly += 30
        note = NOTES.get(key)
        if note:
            for ln in wrap(d, note, F_NOTE, lw)[:1]:
                d.text((lx, ly), ln, font=F_NOTE, fill=NOTE_C)
    d.text((MARGIN, H - FOOTER_H + 8), "Source: PWM listing previews (prowrestlingmods.io)  •  Bannon version gallery 2026-11-22",
           font=F_META, fill=MUTED)
    out = os.path.join(SH, sheet_key + ".jpg")
    sheet.save(out, "JPEG", quality=88)
    print("sheet", out, sheet.size, os.path.getsize(out), "bytes")
    return out

SHEETS = [
    ("01-nakamura", "Shinsuke Nakamura", "2 versions — round 1", ["nakamura_noah", "nakamura_1519"]),
    ("02-muta", "Great Muta / Keiji Muto", "5 versions — round 2", ["muta_tkn57_2k23", "muta_noah", "muto_tkn57_2k22", "muta_nwo", "muta_masktrim"]),
    ("03-liger-tigermask", "Jushin Thunder Liger + Tiger Mask", "3 versions — rounds 1 + 2", ["liger_2k25", "liger_bundle_2k24", "tigermask_classic"]),
    ("04-lowki", "Low Ki", "4 versions — rounds 1 + 2", ["kaval", "lowki_dimma", "lowki_hitman", "senshi"]),
    ("05-newer", "Newer 2K26 / 2K25 / 2K24 / 2K23", "7 versions — round 1", ["kobashi", "extreme_pack", "tenta", "tanahashi", "kenta", "chono", "norton"]),
    ("06-2k19-a", "2K19 Japanese Legends (1 of 5)", "7 versions — round 1", ["abdullah", "blacktiger_mask", "buchanan", "cwanderson", "gedo", "baba", "goto"]),
    ("07-2k19-b", "2K19 Japanese Legends (2 of 5)", "7 versions — round 1", ["tenzan", "jado", "nakajima", "shibata", "kaz", "sasaki", "kanemoto"]),
    ("08-2k19-c", "2K19 Japanese Legends (3 of 5)", "7 versions — round 1", ["funaki", "tanaka", "yone", "marufuji", "choshu", "taguchi", "kojima"]),
    ("09-2k19-d", "2K19 Japanese Legends (4 of 5)", "6 versions — round 1", ["hashimoto", "omori", "sugiura", "morishima", "rikio", "fujinami"]),
    ("10-2k19-e", "2K19 Japanese Legends (5 of 5)", "6 versions — round 1", ["yano", "kawada", "takayama", "ogawa", "kanemaru", "nagata"]),
    ("11-suicide", "Suicide / Manik", "6 versions — round 2", ["suicide_2attire", "suicide_tna_2k22", "suicide_tna_2k23", "suicide_gfx_2k19", "suicide_gfx_2k24", "suicide_gfx_2k25"]),
    ("12-mil-muertes", "Mil Muertes", "2 versions — round 2", ["mil_muertes", "mil_muertes_gfx"]),
    ("13-morrison-a", "John Morrison (1 of 2)", "5 versions — round 2", ["morrison_2k25", "morrison_09", "morrison_2k24", "morrison_2k23", "johnny_elite"]),
    ("14-morrison-b", "John Morrison (2 of 2)", "4 versions — round 2", ["johnny_elite_theme", "morrison_21", "johnny_nitro", "morrison_gfx"]),
]

sheet_of = {}
made = []
for sk, title, sub, keys in SHEETS:
    made.append(build_sheet(sk, title, sub, keys))
    for k in keys:
        sheet_of[k] = sk + ".jpg"

json.dump({"sheets": [os.path.basename(m) for m in made], "sheet_of": sheet_of, "verified": verified},
          open(os.path.join(WD, "sheets_manifest.json"), "w"), indent=1)
print("sheets:", len(made), "| panels:", sum(len(s[3]) for s in SHEETS))
