#!/usr/bin/env python3
"""Post-process AI assets (method c) into shippable game files.

- hero backgrounds (2240x1120) -> final Titantrons (1024x512): resize, darken
  edges, composite the show logo centered (same layout as the PIL trons).
- tattoos / shirt graphics (1600x1600 on white) -> transparent 512x512 PNGs:
  white-keyed alpha (luminance feather), cropped to content, centered square.
"""
import glob, os
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
GEN = os.path.join(HERE, 'gen')
AI = os.path.join(HERE, 'ai')

def one(pattern):
    fs = sorted(glob.glob(os.path.join(AI, pattern)))
    assert len(fs) == 1, (pattern, fs)
    return fs[0]

def composite_tron(show):
    hero = Image.open(one(f'media-generation-hero-{show}-*.png')).convert('RGB')
    hero = hero.resize((1024, 512), Image.LANCZOS)
    # darken edges for logo legibility
    vig = Image.new('L', (1024, 512), 0)
    vd = ImageDraw.Draw(vig)
    vd.ellipse([-256, -205, 1280, 717], fill=255)
    vig = vig.filter(ImageFilter.GaussianBlur(90))
    dark = Image.new('RGB', (1024, 512), (0, 0, 0))
    hero = Image.composite(hero, Image.blend(hero, dark, 0.45), vig)
    # scanlines (LED feel, matches the PIL trons)
    d = ImageDraw.Draw(hero, 'RGBA')
    for y in range(0, 512, 4):
        d.line([(0, y), (1024, y)], fill=(0, 0, 0, 22), width=1)
    logo = Image.open(os.path.join(GEN, f'logo_{show}.png')).convert('RGBA')
    logo.thumbnail((430, 430), Image.LANCZOS)
    hero.paste(logo, (512 - logo.width // 2, 30), logo)
    # AI trons are opaque photographic art: JPG (2K26's DDS is compressed too)
    out = os.path.join(GEN, f'titantron_{show}.jpg')
    hero.save(out, quality=88, optimize=True)
    print('tron', out, os.path.getsize(out))

def white_key(im, lo=190, hi=250):
    """White background -> transparent. Alpha from luminance, feathered."""
    rgb = im.convert('RGB')
    lum = rgb.convert('L')
    alpha = lum.point(lambda v: 0 if v >= hi else (255 if v <= lo else int(255 * (hi - v) / (hi - lo))))
    out = rgb.convert('RGBA')
    out.putalpha(alpha)
    return out

def decal(kind, name, src_name=None):
    src = Image.open(one(f'media-generation-{kind}-{src_name or name}-*.png'))
    keyed = white_key(src)
    # crop to content bbox (alpha > 8) with padding, then center on 512 square
    bbox = keyed.split()[3].point(lambda a: 255 if a > 8 else 0).getbbox()
    assert bbox, name
    pad = 24
    bbox = (max(0, bbox[0] - pad), max(0, bbox[1] - pad),
            min(keyed.width, bbox[2] + pad), min(keyed.height, bbox[3] + pad))
    crop = keyed.crop(bbox)
    crop.thumbnail((480, 480), Image.LANCZOS)
    out = Image.new('RGBA', (512, 512), (0, 0, 0, 0))
    out.paste(crop, ((512 - crop.width) // 2, (512 - crop.height) // 2), crop)
    p = os.path.join(GEN, f'{kind}_{name}.png')
    out.save(p, optimize=True)
    print('decal', p, os.path.getsize(p))

for s in ['buc', 'bannon', 'awe', 'shinobi', 'stickup', 'lucha']:
    composite_tron(s)
for n in ['crown', 'shuriken', 'mask', 'octagon', 'hood']:
    decal('tattoo', n)
decal('tattoo', 'rose_chain', 'rose-chain')
for n in ['buc', 'shinobi', 'lucha', 'stickup']:
    decal('shirt', n)
print('AI post-processing complete')
