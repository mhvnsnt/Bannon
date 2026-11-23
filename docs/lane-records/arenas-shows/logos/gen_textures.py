#!/usr/bin/env python3
"""Method (a): generative/procedural textures (PIL).

- apron: 1024x128, matches the game's existing _makeApronCanvas slot (repeated
  show label + accent trim). Adds a subtle diagonal weave + mark watermark.
- titantron: 1024x512 (2:1, matches the in-game 8.4x4.2 m tron), radial accent
  glow + show logo composited center + tagline + LED scanlines.
- floor/wall: 1024x1024 arena textures for the 6 flagship shows (2K26
  Commonness Floor/Wall surfaces), procedural concrete/panel + faint logo.
"""
import json, math, os, random
from PIL import Image, ImageDraw, ImageFont, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
shows = json.load(open(os.path.join(HERE, 'src', 'shows.json')))['shows']
GEN = os.path.join(HERE, 'gen')
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
FLAGSHIPS = {'BUC', 'BANNON', 'AWE', 'SHINOBI', 'STICKUP', 'LUCHA'}

def hx(c):
    h = c.lstrip('#')
    return tuple(int(h[i:i+2], 16) for i in (0, 2, 4))

def mix(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))

def noise_overlay(img, amt=10, seed=7):
    rnd = random.Random(seed)
    px = img.load()
    w, h = img.size
    for _ in range(w * h // 40):
        x, y = rnd.randrange(w), rnd.randrange(h)
        v = rnd.randint(-amt, amt)
        r, g, b = px[x, y][:3]
        px[x, y] = (max(0, min(255, r + v)), max(0, min(255, g + v)), max(0, min(255, b + v))) + ((px[x, y][3],) if len(px[x, y]) > 3 else ())
    return img

def fit_font(text, max_w, start, font_path=FONT):
    size = start
    while size > 8:
        f = ImageFont.truetype(font_path, size)
        if f.getlength(text) <= max_w:
            return f
        size -= 2
    return ImageFont.truetype(font_path, 8)

def apron(s):
    W, H = 1024, 128
    # mirror _makeApronCanvas: backyard/glam moods get a dark apron band, not the light venue bg
    bg = hx('#141008') if s['mood'] in ('backyard', 'glam') else hx(s['bg'])
    acc = hx(s['accent'])
    img = Image.new('RGB', (W, H), mix(bg, (0, 0, 0), 0.3))
    d = ImageDraw.Draw(img, 'RGBA')
    # diagonal weave
    for x in range(-H, W, 18):
        d.line([(x, H), (x + H, 0)], fill=acc + (14,), width=6)
    # trim strips
    d.rectangle([0, 0, W, 8], fill=acc)
    d.rectangle([0, H - 8, W, H], fill=acc)
    # repeated label
    label = s['label']
    f = fit_font(label, 220, 62)
    for i in range(4):
        cx = 128 + i * 256
        d.text((cx, H // 2 + 2), label, font=f, fill=(0, 0, 0, 160), anchor='mm')
        d.text((cx, H // 2), label, font=f, fill=acc + (255,), anchor='mm')
    noise_overlay(img, 8, seed=hash(s['id']) % 999)
    img.save(os.path.join(GEN, f"apron_{s['id'].lower()}.png"), optimize=True)

def titantron(s):
    W, H = 1024, 512
    bg, acc = mix(hx(s['bg']), (0, 0, 0), 0.7), hx(s['accent'])  # dark base like _makeTronCanvas '#05060a'
    img = Image.new('RGB', (W, H), bg)
    d = ImageDraw.Draw(img, 'RGBA')
    # radial glow
    glow = Image.new('RGB', (W, H), (0, 0, 0))
    gd = ImageDraw.Draw(glow)
    for r in range(420, 0, -6):
        t = 1 - r / 420
        gd.ellipse([W // 2 - r, 210 - r * 0.62, W // 2 + r, 210 + r * 0.62], fill=mix(bg, acc, t * 0.55))
    img = Image.blend(img, Image.blend(img, glow, 0.85), 0.9)
    d = ImageDraw.Draw(img, 'RGBA')
    # LED scanlines
    for y in range(0, H, 4):
        d.line([(0, y), (W, y)], fill=(0, 0, 0, 26), width=1)
    # vignette
    vig = Image.new('L', (W, H), 0)
    vd = ImageDraw.Draw(vig)
    vd.ellipse([-W * 0.25, -H * 0.4, W * 1.25, H * 1.4], fill=255)
    vig = vig.filter(ImageFilter.GaussianBlur(90))
    black = Image.new('RGB', (W, H), (0, 0, 0))
    img = Image.composite(img, black, vig)
    # logo composited center
    logo = Image.open(os.path.join(GEN, f"logo_{s['id'].lower()}.png")).convert('RGBA')
    logo.thumbnail((430, 430), Image.LANCZOS)
    img.paste(logo, (W // 2 - logo.width // 2, 30), logo)
    img.save(os.path.join(GEN, f"titantron_{s['id'].lower()}.png"), optimize=True)

def floor_tex(s):
    W = H = 1024
    bg, acc = hx(s['bg']), hx(s['accent'])
    img = Image.new('RGB', (W, H), mix(bg, (28, 28, 32), 0.65))
    d = ImageDraw.Draw(img, 'RGBA')
    # concrete panel seams
    for x in range(0, W, 256):
        d.line([(x, 0), (x, H)], fill=(0, 0, 0, 70), width=3)
    for y in range(0, H, 256):
        d.line([(0, y), (W, y)], fill=(0, 0, 0, 70), width=3)
    # scuff arcs
    rnd = random.Random(42)
    for _ in range(40):
        x, y = rnd.randrange(W), rnd.randrange(H)
        r = rnd.randrange(20, 120)
        d.arc([x - r, y - r, x + r, y + r], rnd.randrange(360), rnd.randrange(360), fill=(255, 255, 255, 10), width=2)
    # faint center logo watermark
    logo = Image.open(os.path.join(GEN, f"logo_{s['id'].lower()}.png")).convert('RGBA')
    logo.thumbnail((560, 560), Image.LANCZOS)
    wm = Image.new('RGBA', logo.size, (0, 0, 0, 0))
    alpha = logo.split()[3].point(lambda a: int(a * 0.38))
    wm.putalpha(alpha)
    tint = Image.new('RGBA', logo.size, acc + (255,))
    tint.putalpha(alpha)
    img.paste(tint, (W // 2 - logo.width // 2, H // 2 - logo.height // 2), tint)
    noise_overlay(img.convert('RGB'), 7, seed=11)
    img.convert('RGB').save(os.path.join(GEN, f"floor_{s['id'].lower()}.png"), optimize=True)

def wall_tex(s):
    W = H = 1024
    bg, acc = hx(s['bg']), hx(s['accent'])
    img = Image.new('RGB', (W, H), mix(bg, (0, 0, 0), 0.4))
    d = ImageDraw.Draw(img, 'RGBA')
    # vertical panels
    for x in range(0, W, 128):
        d.rectangle([x, 0, x + 126, H], fill=mix(bg, (255, 255, 255), 0.03 if (x // 128) % 2 else 0.0))
        d.line([(x, 0), (x, H)], fill=(0, 0, 0, 80), width=2)
    # LED strip
    d.rectangle([0, 120, W, 150], fill=acc)
    d.rectangle([0, 150, W, 158], fill=mix(acc, (255, 255, 255), 0.5))
    # repeated label band
    f = fit_font(s['label'], 300, 72)
    for i in range(3):
        d.text((170 + i * 342, 560), s['label'], font=f, fill=acc + (70,), anchor='mm')
    noise_overlay(img, 7, seed=13)
    img.save(os.path.join(GEN, f"wall_{s['id'].lower()}.png"), optimize=True)

for s in shows:
    apron(s)
    titantron(s)
    if s['id'] in FLAGSHIPS:
        floor_tex(s)
        wall_tex(s)
    print('done', s['id'])
print('textures complete')
