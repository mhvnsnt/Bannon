#!/usr/bin/env python3
"""Lane 3 — Bannon show/brand logo + wordmark + show image art.

Deterministic PIL vector-style text art (no AI generation, no rate-limit risk),
at the exact measured canvases from ~/workspace/bannon-branding-measurements.md:
  logo       512x512   1:1  registry logo slot 200xx (menu tile, mat-centre composite)
  wordmark   2048x512  4:1  Bannon-defined horizontal lockup (apron family: apron canvas
                            1024x256 is 4:1; wordmark is the 2x-scale lockup)
  show image 1024x512  2:1  titantron / mini-tron / stage wall / arena banner canvas
Palettes/taglines/slogans from ~/workspace/bannon-branded-rings-rebrand.md §2.1-2.2.
No WWE/AAA/IMPACT/TNA branding. New files only; nothing overwritten.
"""
import os
import colorsys
from PIL import Image, ImageDraw, ImageFont

OUT = os.path.expanduser("~/workspace/bannon-universe-gm-rosters-shows/images")
BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
WHITE = (245, 245, 245)
LIGHT = (200, 200, 200)
DARK = (10, 10, 10)


def hx(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def mix(c1, c2, t):
    return tuple(int(a + (b - a) * t) for a, b in zip(c1, c2))


def fit(text, path, max_w, start, minimum=12):
    size = start
    while size > minimum:
        f = ImageFont.truetype(path, size)
        if f.getlength(text) <= max_w:
            return f
        size -= 2
    return ImageFont.truetype(path, minimum)


def wrap(text, font, max_w):
    lines, cur = [], ""
    for w in text.split():
        t = (cur + " " + w).strip()
        if font.getlength(t) <= max_w:
            cur = t
        else:
            if cur:
                lines.append(cur)
            cur = w
    if cur:
        lines.append(cur)
    return lines


def sat_boost(rgb, min_s=0.45):
    """Same hue/value, minimum saturation — used ONLY for the background
    gradient tint so canon-grey brands (IRONDOJO #8895a5, PROVING #7f8c8d)
    don't read as flat grey. All bars, rings and text stay exact canon hex."""
    r, g, b = (c / 255 for c in rgb)
    h, s, v = colorsys.rgb_to_hsv(r, g, b)
    if s < min_s:
        r, g, b = colorsys.hsv_to_rgb(h, min_s, v)
        return (int(r * 255), int(g * 255), int(b * 255))
    return rgb


def chroma(rgb):
    return max(rgb) - min(rgb)


def lum(rgb):
    return 0.2126 * rgb[0] + 0.7152 * rgb[1] + 0.0722 * rgb[2]


def readable(accent):
    """Small accent-coloured text must stay legible on near-black: dark canon
    accents (e.g. JPCW show navy #2c3e78) are lightened toward white, same hue.
    Bars/rings keep the exact canon hex."""
    return mix(accent, WHITE, 0.55) if lum(accent) < 70 else accent


def gradient(w, h, top, bottom):
    img = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(h - 1, 1)
        d.line([(0, y), (w, y)], fill=mix(top, bottom, t))
    return img


def centre_text(d, cx, y, text, font, fill):
    d.text((cx - font.getlength(text) / 2, y), text, font=font, fill=fill)
    return y + font.size + int(font.size * 0.25)


def accent_bars(d, w, h, accent, thick):
    d.rectangle([0, 0, w, thick], fill=accent)
    d.rectangle([0, h - thick, w, h], fill=accent)


# ---------------------------------------------------------------- data
# BANNON first (Bannon-first ordering). code = monogram, sub = full/short name.
BRANDS = [
    ("bannon",   "BANNON",   "BANNON",                              "THE ARCHITECT",        "#ff7a1a", None),
    ("buc",      "BUC",      "UNDERGROUND CHAMPIONSHIP",            "UNDERGROUND",          "#ffcf33", None),
    ("awe",      "AWE",      "APEX WRESTLING ENTERTAINMENT",        "GLOBAL SPECTACLE",     "#ffcc33", None),
    ("jpcw",     "JPCW",     "JAPAN PRORESU",                       "STRONG STYLE",         "#33ccff", None),
    ("nwc",      "NWC",      "NWC",                                 "HOSTILE TAKEOVER",     "#22ff88", None),
    ("lucha",    "LUCHA",    "LUCHA ETERNAL",                       "LUCHA ETERNAL",        "#e67e22", "#ffd24a"),
    ("rising",   "RISING",   "RISING SUN CIRCUIT",                  "KING'S ROAD",          "#ff3b3b", None),
    ("maple",    "MAPLE",    "MAPLE CHAIN",                         "THE DUNGEON",          "#16a085", None),
    ("irondojo", "IRON DOJO","IRON DOJO",                           "SHOOT-STYLE",          "#8895a5", None),
    ("sandlot",  "SANDLOT",  "SANDLOT",                             "BACKYARD WARFARE",     "#b8862f", None),
    ("octagon",  "OCTAGON",  "OCTAGON LEAGUE",                      "NO ESCAPE",            "#11cfff", None),
    ("legacy",   "LEGACY",   "LEGACY TERRITORIES",                  "TERRITORY DAYS",       "#b8912f", None),
    ("netfed",   "NETFED",   "NETFED",                              "GONE VIRAL",           "#2980f0", None),
    ("proving",  "PROVING",  "THE PROVING GROUND",                  "PROVE IT",             "#7f8c8d", None),
    ("stickup",  "THE CULT", "STICK-UP CULT",                       "THE CONGREGATION",     "#ff2222", None),
    ("hollywood","HOLLYWOOD","HOLLYWOOD",                           "BOX OFFICE",           "#d4af37", None),
    ("shinobi",  "SHINOBI 99","SHINOBI 99",                         "LEVEL 99",             "#39ff14", None),
]
BRAND = {b[0]: b for b in BRANDS}

# slug, show name, day, brand slug, slogan, accent, secondary
SHOWS = [
    ("monday-night-nwc", "MONDAY NIGHT NWC", "MONDAY",
     "nwc", "They fight for honor. We fight for equity.", "#7a3ad0", "#22ff88"),
    ("wednesday-night-slaughterhouse", "WEDNESDAY NIGHT SLAUGHTERHOUSE", "WEDNESDAY",
     "stickup", "Blood for the Martyr.", "#ff2222", "#1e1e1e"),
    ("friday-night-jpcw", "FRIDAY NIGHT JPCW", "FRIDAY",
     "jpcw", "We are the bone-breakers. We are the architects of pain.", "#2c3e78", "#33ccff"),
    ("saturday-night-level-99", "SATURDAY NIGHT LEVEL 99", "SATURDAY",
     "shinobi", "I am the meta. I am the frame rate.", "#39ff14", "#0a0a0a"),
    ("sunday-night-core-unlocked", "SUNDAY NIGHT CORE UNLOCKED", "SUNDAY",
     "buc", "You can't delete the root directory.", "#ffcf33", "#111111"),
    ("monday-night-iron", "MONDAY NIGHT IRON", "MONDAY",
     "irondojo", "We don't fight for ratings. We fight for rations.", "#8895a5", "#34495e"),
    ("wednesday-night-vogue", "WEDNESDAY NIGHT VOGUE", "WEDNESDAY",
     "hollywood", "Tonight we don't wrestle. We perform.", "#d4af37", "#111111"),
]


def make_logo(code, top, sub, tagline, accent, secondary, path):
    """512x512, transparent corners, dark disc backing, accent ring."""
    S = 512
    img = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([14, 14, S - 14, S - 14], radius=64, fill=DARK + (255,),
                        outline=accent + (255,), width=10)
    # inner accent ring (saturation-boosted same-hue tint for canon-grey accents,
    # so the mark reads as steel/teal, not flat grey; outer frame stays exact canon)
    inner = sat_boost(accent) if (secondary is None and chroma(accent) < 40) else accent
    d.ellipse([52, 52, S - 52, S - 52], outline=inner + (255,), width=4)
    if secondary:
        d.ellipse([64, 64, S - 64, S - 64], outline=secondary + (255,), width=3)
    cx = S / 2
    # measure first, then vertically centre the main block in the disc
    top_f = fit(top, BOLD, 380, 44) if top else None
    code_f = fit(code, BOLD, 400, 132)
    sub_f = fit(sub, BOLD, 400, 40) if (sub and sub != code) else None
    tag_f = fit(tagline, BOLD, 400, 34)
    block = (top_f.size + 10 if top_f else 0) + (code_f.size + 8) + 26 + \
            (sub_f.size + 10 if sub_f else 0)
    y = (S - block) / 2 - 20
    small = readable(accent)
    if top_f:
        y = centre_text(d, cx, y, top, top_f, small)
    y = centre_text(d, cx, y + 8, code, code_f, WHITE)
    # accent rule under monogram
    d.rectangle([cx - 90, y + 4, cx + 90, y + 10], fill=accent)
    y += 26
    if sub_f:
        y = centre_text(d, cx, y, sub, sub_f, LIGHT)
    centre_text(d, cx, S - 108, tagline, tag_f, small)
    img.save(path)
    return path


def make_wordmark(name, sub, accent, secondary, path):
    """2048x512, 4:1 horizontal lockup."""
    W, H = 2048, 512
    top_mix = 0.55 if chroma(accent) < 40 else 0.82
    img = gradient(W, H, mix(sat_boost(accent), (0, 0, 0), top_mix), DARK)
    d = ImageDraw.Draw(img)
    accent_bars(d, W, H, accent, 14)
    if secondary:
        d.rectangle([0, 14, W, 22], fill=secondary)
        d.rectangle([0, H - 22, W, H - 14], fill=secondary)
    cx = W / 2
    f = fit(name, BOLD, 1900, 168)
    # vertical centre of name block (name + sub)
    sub_lines = wrap(sub, ImageFont.truetype(REG, 62), 1800) if sub else []
    name_h = f.size
    sub_h = len(sub_lines) * 78
    y = (H - name_h - sub_h - 20) / 2
    y = centre_text(d, cx, y, name, f, WHITE)
    d.rectangle([cx - 260, y + 2, cx + 260, y + 8], fill=accent)
    y += 22
    sf = ImageFont.truetype(REG, 62)
    for line in sub_lines:
        y = centre_text(d, cx, y, line, sf, LIGHT)
    img.save(path)
    return path


def make_show_image(chip, name, sub, accent, secondary, path):
    """1024x512, 2:1 titantron / arena-banner image."""
    W, H = 1024, 512
    top_mix = 0.55 if chroma(accent) < 40 else 0.80
    img = gradient(W, H, mix(sat_boost(accent), (0, 0, 0), top_mix), DARK)
    d = ImageDraw.Draw(img)
    # diagonal accent band top-right
    d.polygon([(W - 420, 0), (W, 0), (W, 150), (W - 570, 0)], fill=mix(sat_boost(accent), (0, 0, 0), 0.45))
    accent_bars(d, W, H, accent, 10)
    if secondary:
        d.rectangle([0, 10, W, 16], fill=secondary)
    cx = W / 2
    cf = fit(chip, BOLD, 900, 40)
    nf = fit(name, BOLD, 940, 108)
    name_lines = wrap(name, nf, 940)
    # if wrap produced >1 line the font may be oversized; re-fit per line
    while len(name_lines) > 2:
        nf = ImageFont.truetype(BOLD, nf.size - 6)
        name_lines = wrap(name, nf, 940)
    sf = ImageFont.truetype(REG, 44)
    sub_lines = wrap(sub, sf, 880)
    total = cf.size + 18 + len(name_lines) * (nf.size + 12) + 16 + len(sub_lines) * 56 + 30
    y = (H - total) / 2
    y = centre_text(d, cx, y, chip, cf, readable(accent))
    y += 10
    for line in name_lines:
        y = centre_text(d, cx, y, line, nf, WHITE)
    d.rectangle([cx - 150, y + 2, cx + 150, y + 7], fill=accent)
    y += 18
    for line in sub_lines:
        y = centre_text(d, cx, y, line, sf, LIGHT)
    img.save(path)
    return path


made = []
for slug, code, sub, tagline, acc, sec in BRANDS:
    accent, secondary = hx(acc), hx(sec) if sec else None
    made.append(make_logo(code, None, sub, tagline, accent, secondary,
                          f"{OUT}/brands/{slug}-logo-512x512.png"))
    made.append(make_wordmark(sub if sub != code else code, tagline, accent, secondary,
                              f"{OUT}/brands/{slug}-wordmark-2048x512.png"))
    made.append(make_show_image("BANNON CANON BRAND", sub, tagline, accent, secondary,
                                f"{OUT}/brands/{slug}-show-image-1024x512.png"))

for slug, name, day, brand_slug, slogan, acc, sec in SHOWS:
    b = BRAND[brand_slug]
    brand_tagline = b[3]
    accent, secondary = hx(acc), hx(sec) if sec else None
    # show logo: day-night line on top, brand code centre, brand tagline base
    daynight = f"{day} NIGHT"
    made.append(make_logo(b[1], daynight, name, brand_tagline, accent, secondary,
                          f"{OUT}/shows/{slug}-logo-512x512.png"))
    made.append(make_wordmark(name, slogan, accent, secondary,
                              f"{OUT}/shows/{slug}-wordmark-2048x512.png"))
    made.append(make_show_image(f"{daynight}  •  {b[1]}", name, slogan, accent, secondary,
                                f"{OUT}/shows/{slug}-show-image-1024x512.png"))

print(f"made {len(made)} images")
for p in made:
    print(p)
