#!/usr/bin/env python3
"""Build v2 contact sheets: real converted-model renders where they exist,
PWM listing previews elsewhere (clearly labeled 'preview - render coming').

Reads version metadata + sheet layout from preview_manifest.json (v1 data).
Renders live in renders-src/ (copied from the Bannon conversion lane's
renders/ dirs with Mars's go-ahead). Output: sheets-v2/ (v1 sheets untouched).
"""
import json, os
from PIL import Image, ImageChops, ImageDraw, ImageFont

WD = os.path.expanduser("~/workspace/version-gallery")
PV = os.path.join(WD, "previews")
RS = os.path.join(WD, "renders-src")
SH = os.path.join(WD, "sheets-v2")
os.makedirs(SH, exist_ok=True)

data = json.load(open(os.path.join(WD, "preview_manifest.json")))
versions = {v["key"]: v for v in data["versions"]}
manifest = data["manifest"]

# ---- version key -> list of (render file in renders-src/, cell label) -----
RENDER_MAP = {
    "kobashi": [("hammer_front.png", "Orange attire"),
              ("kobashi_rigged.png", "Black attire")],
    "kaval": [("ebb_front.png", None)],
    "extreme_pack": [("spartan_cross_front.png", "Gladiator"),
                     ("acid_tongue_front.png", "Vansack Acid"),
                     ("hank_heater_front.png", "Mike Awesome"),
                     ("trent_acid_front.png", "Trent Acid"),
                     ("sabu_front.png", "Sabu")],
    "tenta": [("big_top_tanner_default_idle_front.png", "Tag attire"),
              ("big_top_tanner_sumo_idle_front.png", "Sumo attire")],
    "tanahashi": [("sky_bridge_front.png", None)],
    "kenta": [("orange_bullet_front.png", None)],
    "chono": [("summer_butterfly_front.png", None)],
    "norton": [("north_sterling_front.png", "Default"),
               ("north_sterling_attire2_front.png", "Attire 2")],
    "buchanan": [("buckshot_baker_default_idle_front.png", None)],
    "cwanderson": [("c_w_ashford_default_idle_front.png", "Default"),
                   ("c_w_ashford_alt1_idle_front.png", "Alt 1")],
    "goto": [("flank_default_idle_front.png", None)],
    "tenzan": [("anaconda_default_idle_front.png", None)],
    "liger_2k25": [("marco_danger_default_idle_front.png", "Red"),
                   ("marco_danger_blackgold_idle_front.png", "Black & gold"),
                   ("marco_danger_iridescent_idle_front.png", "Iridescent"),
                   ("marco_danger_leopard_idle_front.png", "Leopard")],
    "nakamura_1519": [("raja_ascendant_1519_01_idle_front.png", "2015 NXT"),
                      ("raja_ascendant_1519_02_idle_front.png", "2016 TakeOver"),
                      ("raja_ascendant_1519_03_idle_front.png", "2017 MITB"),
                      ("raja_ascendant_1519_04_idle_front.png", "2017 SummerSlam"),
                      ("raja_ascendant_1519_05_idle_front.png", "2018 WM 34"),
                      ("raja_ascendant_1519_06_idle_front.png", "2019")],
    "nakamura_noah": [("raja_ascendant_default_idle_front.png", None)],
    "muta_noah": [("kiko_tanaka_noah_idle_front.png", None)],
    "suicide_tna_2k22": [("suicide_tna_2k22_idle_front.png", None)],
    # --- second wave: renders that landed during the v2 build (36-file set) ---
    "baba": [("baba.png", None)],
    "kanemoto": [("kanemoto.png", None)],
    "sasaki": [("sasaki.png", None)],
    "tanaka": [("tanaka_retarget.png", None)],
    "yone": [("yone.png", None)],
    "omori": [("omori.png", None)],
    "sugiura": [("sugiura.png", None)],
    "ogawa": [("ogawa.png", None)],
    "shibata": [("shibata.png", None)],
    "abdullah": [("abdullah.png", "Alt attire")],
    "hashimoto": [("hashimoto_rigged.png", None)],
    "nakajima": [("nakajima_rigged.png", None)],
    "tigermask_classic": [("jack_hyde.png", None)],
    "morrison_2k25": [("morrison_2k25.png", None)],
    "morrison_09": [("morrison_09.png", None)],
    "morrison_2k24": [("morrison_2k24.png", None)],
    "morrison_2k23": [("morrison_2k23.png", None)],
    "suicide_tna_2k23": [("suicide_tna_2k23.png", None)],
    "nagata": [("nagata.png", None)],
    # --- re-sweep 2026-11-22 ~19:15 EST: EIP rest + WS7 renders ---
    "eip_brain_damage": [("brain_damage_front.png", None)],
    "eip_sawyer_wreck": [("sawyer_wreck_front.png", None)],
    "eip_super_dragon": [("super_dragon_front.png", None)],
    "mil_muertes": [("mil_muertes_default_idle_front.png", None)],
    "morrison_21": [("john_morrison_21_01_idle_front.png", "Attire 1"),
                    ("john_morrison_21_02_idle_front.png", "Attire 2"),
                    ("john_morrison_21_03_idle_front.png", "Attire 3")],
    "johnny_nitro": [("john_morrison_nitro_idle_front.png", None)],
    "johnny_elite": [("john_morrison_elite_idle_front.png", None)],
}

# ---- verify every render source opens -------------------------------------
for key, items in RENDER_MAP.items():
    for f, _ in items:
        p = os.path.join(RS, f)
        im = Image.open(p)
        im.verify()
print("render sources verified:", sum(len(v) for v in RENDER_MAP.values()),
      "files across", len(RENDER_MAP), "versions")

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
F_BADGE = font(True, 22)
F_CELL = font(False, 19)

BG = (18, 19, 22)
PANEL = (36, 37, 42)
WHITE = (240, 240, 240)
MUTED = (170, 172, 180)
ACCENT = (255, 190, 60)
NOTE_C = (140, 200, 255)
REAL_C = (120, 220, 130)
PREV_C = (255, 190, 60)

PANEL_W = 540
IMG_H = 400
LABEL_H = 200
GAP = 16
MARGIN = 20
HEADER_H = 110
FOOTER_H = 56

NOTES = {
    "blacktiger_mask": "Mask only — not a full character",
    "sasaki": "Also covers Power Warrior (same person)",
    "extreme_pack": "Rest of the pack converted — see below",
    "muta_masktrim": "CAS part only — not a character",
    "suicide_tna_2k22": "Pack preview replaced by real render",
    "suicide_tna_2k23": "Pack preview — Suicide is one of several in the pack",
    "suicide_gfx_2k19": "Entrance graphics only — no character model",
    "suicide_gfx_2k24": "Entrance graphics only — no character model",
    "suicide_gfx_2k25": "Entrance graphics only — no character model",
    "mil_muertes_gfx": "Entrance graphics + theme — no character model",
    "johnny_elite": "Attire retexture only — uses the stock 2K22 Morrison base",
    "johnny_elite_theme": "Sound file only — no character model",
    "morrison_gfx": "Entrance graphics only — no character model",
    "morrison_2k25": "Includes moveset + titantron / music / stage extras",
    "tanaka": "Boot glitch fixed — pec marks remain",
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

def autocrop(im, thresh=15, margin=10):
    """Crop a render to the figure: background is the solid corner colour."""
    rgb = im.convert("RGB")
    bg = rgb.getpixel((0, 0))
    diff = ImageChops.difference(rgb, Image.new("RGB", rgb.size, bg))
    mask = diff.convert("L").point(lambda p: 255 if p > thresh else 0)
    box = mask.getbbox()
    if not box:
        return rgb
    x0 = max(0, box[0] - margin)
    y0 = max(0, box[1] - margin)
    x1 = min(rgb.width, box[2] + margin)
    y1 = min(rgb.height, box[3] + margin)
    return rgb.crop((x0, y0, x1, y1))

def letterbox(im, box_w, box_h):
    """Scale im to fit box, return (image, x_off, y_off) centered."""
    im2 = im.copy()
    im2.thumbnail((box_w, box_h), Image.LANCZOS)
    return im2, (box_w - im2.width) // 2, (box_h - im2.height) // 2

def build_panel_image(key, box_w=PANEL_W - 16, box_h=IMG_H - 16):
    """Return (PIL image sized box_w x box_h, is_real_render)."""
    items = RENDER_MAP.get(key)
    if not items:
        im = Image.open(os.path.join(PV, manifest[key]["file"])).convert("RGB")
        canvas = Image.new("RGB", (box_w, box_h), (12, 12, 14))
        s, ox, oy = letterbox(im, box_w, box_h)
        canvas.paste(s, (ox, oy))
        return canvas, False
    if len(items) == 1:
        im = autocrop(Image.open(os.path.join(RS, items[0][0])))
        canvas = Image.new("RGB", (box_w, box_h), (12, 12, 14))
        label = items[0][1]
        label_h = 26 if label else 0
        s, ox, oy = letterbox(im, box_w, box_h - label_h)
        canvas.paste(s, (ox, oy))
        if label:
            d = ImageDraw.Draw(canvas)
            tw = d.textlength(label, font=F_CELL)
            d.text(((box_w - tw) // 2, box_h - label_h + 2),
                   label, font=F_CELL, fill=(255, 220, 100))
        return canvas, True
    # composite grid
    n = len(items)
    if n == 2:
        rows = [[0, 1]]
    elif n == 4:
        rows = [[0, 1], [2, 3]]
    elif n == 5:
        rows = [[0, 1, 2], [3, 4]]
    elif n == 6:
        rows = [[0, 1, 2], [3, 4, 5]]
    else:
        rows = [list(range(n))]
    canvas = Image.new("RGB", (box_w, box_h), (12, 12, 14))
    d = ImageDraw.Draw(canvas)
    rh = box_h // len(rows)
    for r, row in enumerate(rows):
        cw = box_w // len(row)
        for c, idx in enumerate(row):
            f, label = items[idx]
            im = autocrop(Image.open(os.path.join(RS, f)))
            label_h = 26 if label else 0
            s, ox, oy = letterbox(im, cw - 6, rh - label_h - 4)
            x0 = c * cw + 3 + ox
            y0 = r * rh + 2 + oy
            canvas.paste(s, (x0, y0))
            if label:
                tw = d.textlength(label, font=F_CELL)
                d.text((c * cw + (cw - tw) // 2, r * rh + rh - label_h + 2),
                       label, font=F_CELL, fill=WHITE)
    return canvas, True

def build_sheet(sheet_key, title, subtitle, keys):
    n_real = sum(1 for k in keys if k in RENDER_MAP)
    sub = "%s — %d of %d real renders" % (subtitle, n_real, len(keys))
    cols = 2
    rows = (len(keys) + cols - 1) // cols
    W = MARGIN * 2 + PANEL_W * cols + GAP * (cols - 1)
    H = HEADER_H + MARGIN + rows * (IMG_H + LABEL_H) + GAP * (rows - 1) + FOOTER_H + MARGIN
    sheet = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(sheet)
    d.text((MARGIN, 18), title, font=F_TITLE, fill=WHITE)
    d.text((MARGIN, 70), sub, font=F_SUB, fill=MUTED)
    d.line([(MARGIN, HEADER_H - 8), (W - MARGIN, HEADER_H - 8)], fill=(70, 71, 78), width=2)
    for i, key in enumerate(keys):
        v = versions[key]
        r, c = divmod(i, cols)
        x = MARGIN + c * (PANEL_W + GAP)
        y = HEADER_H + MARGIN + r * (IMG_H + LABEL_H + GAP)
        d.rounded_rectangle([x, y, x + PANEL_W, y + IMG_H + LABEL_H], radius=10, fill=PANEL)
        img, is_real = build_panel_image(key)
        sheet.paste(img, (x + 8, y + 8))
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
            ly += 28
        badge = "● REAL RENDER — converted model" if is_real else "○ LISTING PREVIEW — render coming"
        d.text((lx, ly), badge, font=F_BADGE, fill=REAL_C if is_real else PREV_C)
    d.text((MARGIN, H - FOOTER_H + 8),
           "● = real render of the converted model  •  ○ = listing preview, render coming  •  gallery v2",
           font=F_META, fill=MUTED)
    out = os.path.join(SH, sheet_key + ".jpg")
    sheet.save(out, "JPEG", quality=88)
    print("sheet", out, sheet.size, os.path.getsize(out), "bytes",
          "| real:", n_real, "/", len(keys))
    return out

SHEETS = [
    ("01-nakamura", "Shinsuke Nakamura", "2 versions — round 1", ["nakamura_noah", "nakamura_1519"]),
    ("02-muta", "Great Muta / Keiji Muto", "5 versions — round 2", ["muta_tkn57_2k23", "muta_noah", "muto_tkn57_2k22", "muta_nwo", "muta_masktrim"]),
    ("03-liger-tigermask", "Jushin Thunder Liger + Tiger Mask", "3 versions — rounds 1 + 2", ["liger_2k25", "liger_bundle_2k24", "tigermask_classic"]),
    ("04-lowki", "Low Ki", "4 versions — rounds 1 + 2", ["kaval", "lowki_dimma", "lowki_hitman", "senshi"]),
    ("05-newer", "Newer 2K26 / 2K25 / 2K24 / 2K23", "10 versions — round 1 + EIP rest", ["kobashi", "extreme_pack", "tenta", "tanahashi", "kenta", "chono", "norton", "eip_brain_damage", "eip_sawyer_wreck", "eip_super_dragon"]),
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

# verify outputs
bad = 0
for m in made:
    try:
        im = Image.open(m)
        im.verify()
    except Exception as e:
        print("BAD SHEET", m, e)
        bad += 1
print("sheets:", len(made), "| panels:", sum(len(s[3]) for s in SHEETS),
      "| real renders:", len(RENDER_MAP), "| still preview:",
      sum(len(s[3]) for s in SHEETS) - len(RENDER_MAP), "| bad:", bad)

json.dump({"sheets": [os.path.basename(m) for m in made], "sheet_of": sheet_of,
           "render_map": {k: [f for f, _ in v] for k, v in RENDER_MAP.items()}},
          open(os.path.join(WD, "sheets_v2_manifest.json"), "w"), indent=1)
