#!/usr/bin/env python3
"""Build the labeled grids for the VPW2 hidden-25 renders.

1. hidden-25-models-grid.jpg — 5x5, same layout/order as the hidden-25 photo
   grid (moveset-file order 0x2a6-0x2be). 21 wrestlers have renders (7 VPW2 +
   12 VPW64 + 2 Revenge); the 4 with no AKI N64 model get placeholder cells.
2. vpw2-seven-grid.jpg — clean 4x2 grid of just the 7 VPW2 wrestlers.
"""
import os
from PIL import Image, ImageDraw, ImageFont

SRC = '/home/hatch/workspace/showcase/hidden-25-models'
OUT = SRC

# moveset order (0x2a6-0x2be): (display name, render file or None, placeholder lines or None)
ORDER = [
    ('Jun Izumida', 'izumida.png', None),
    ('Raven', 'raven.png', None),
    ('Atsushi Onita', 'onita.png', None),
    ('Jinsei Shinzaki', 'shinzaki.png', None),
    ('Hiroyoshi Tenzan', 'tenzan.png', None),
    ('Genichiro Tenryu', 'tenryu.png', None),
    ('Big Show', 'big_show.png', None),
    ('Jun Akiyama', 'akiyama.png', None),
    ('Akira Taue', 'taue.png', None),
    ('Bruiser Brody', 'brody.png', None),
    ('Vader', 'vader.png', None),
    ('Kenta Kobashi', 'kobashi.png', None),
    ('Mitsuharu Misawa', 'misawa.png', None),
    ('Satoshi Kojima', None, ['NO AKI MODEL FOUND', 'not in VPW2 / VPW64 /', 'Revenge / World Tour / WM2K', 'likely in KoC2 (PS2)']),
    ('Kendo Ka Shin', None, ['NO AKI MODEL FOUND', 'not in VPW2 / VPW64 /', 'Revenge / World Tour / WM2K', 'likely in KoC2 (PS2)']),
    ('Kazuo Yamazaki', 'yamazaki.png', None),
    ('Masahiro Chono', 'chono.png', None),
    ('Shinya Hashimoto', 'hashimoto.png', None),
    ('Akira Maeda', 'maeda.png', None),
    ('Toshiaki Kawada', 'kawada.png', None),
    ('Hayabusa', 'hayabusa.png', None),
    ('Mil Mascaras', 'mil_mascaras.png', None),
    ('Great Sasuke', 'sasuke.png', None),
    ('Shinjiro Ohtani', None, ['NO AKI MODEL FOUND', 'not in VPW2 / VPW64 /', 'Revenge / World Tour / WM2K', 'likely in KoC2 (PS2)']),
    ('CIMA', None, ['NO AKI MODEL FOUND', 'not in VPW2 / VPW64 /', 'Revenge / World Tour / WM2K', 'likely in KoC2 (PS2)']),
]

SEVEN = ['Jun Izumida', 'Jun Akiyama', 'Akira Taue', 'Vader',
         'Kenta Kobashi', 'Mitsuharu Misawa', 'Toshiaki Kawada']

CELL_W, IMG_H, LABEL_H = 360, 470, 34
ROW_H = IMG_H + LABEL_H


def font(size):
    for p in ('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',
              '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'):
        if os.path.exists(p):
            return ImageFont.truetype(p, size)
    return ImageFont.load_default()


def label_bar(draw, x, y, w, name, color=(255, 255, 255)):
    f = font(22)
    draw.rectangle([x, y, x + w, y + LABEL_H], fill=(15, 15, 20))
    tw = draw.textlength(name, font=f)
    draw.text((x + (w - tw) / 2, y + 5), name, font=f, fill=color)


def paste_cell(grid, x, y, fn):
    im = Image.open(os.path.join(SRC, fn)).convert('RGB')
    im = im.resize((CELL_W, int(CELL_W * im.height / im.width)), Image.LANCZOS)
    if im.height > IMG_H:
        top = (im.height - IMG_H) // 2
        im = im.crop((0, top, CELL_W, top + IMG_H))
    grid.paste(im, (x, y))


def build_5x5():
    grid = Image.new('RGB', (5 * CELL_W, 5 * ROW_H), (15, 15, 20))
    draw = ImageDraw.Draw(grid)
    missing = []
    for i, (name, fn, lines) in enumerate(ORDER):
        r, c = divmod(i, 5)
        x, y = c * CELL_W, r * ROW_H
        if fn and os.path.exists(os.path.join(SRC, fn)):
            paste_cell(grid, x, y, fn)
            label_bar(draw, x, y + IMG_H, CELL_W, name)
        elif fn:
            missing.append(name)
            draw.rectangle([x, y, x + CELL_W, y + IMG_H], fill=(35, 35, 42))
            f = font(20)
            msg = 'RENDER PENDING'
            tw = draw.textlength(msg, font=f)
            draw.text((x + (CELL_W - tw) / 2, y + IMG_H // 2), msg, font=f,
                      fill=(255, 180, 120))
            label_bar(draw, x, y + IMG_H, CELL_W, name, color=(140, 140, 150))
        else:
            draw.rectangle([x, y, x + CELL_W, y + IMG_H], fill=(35, 35, 42))
            yy = y + IMG_H // 2 - 60
            draw.text((x + CELL_W // 2 - draw.textlength(name, font=font(22)) / 2, yy),
                      name, font=font(22), fill=(200, 200, 200))
            yy += 36
            for ln in lines:
                f = font(19)
                tw = draw.textlength(ln, font=f)
                col = (255, 180, 120) if ln.startswith('NO AKI') else (150, 150, 160)
                draw.text((x + (CELL_W - tw) / 2, yy), ln, font=f, fill=col)
                yy += 30
            label_bar(draw, x, y + IMG_H, CELL_W, name, color=(140, 140, 150))
    grid.save(os.path.join(OUT, 'hidden-25-models-grid.jpg'), quality=92)
    print('wrote hidden-25-models-grid.jpg', grid.size,
          ('missing renders: ' + ', '.join(missing)) if missing else '')


def build_seven():
    seven = [(n, f) for (n, f, _) in ORDER if n in SEVEN and f]
    cols = 4
    rows = (len(seven) + cols - 1) // cols
    grid = Image.new('RGB', (cols * CELL_W, rows * ROW_H), (15, 15, 20))
    draw = ImageDraw.Draw(grid)
    for i, (name, fn) in enumerate(seven):
        r, c = divmod(i, cols)
        x, y = c * CELL_W, r * ROW_H
        paste_cell(grid, x, y, fn)
        label_bar(draw, x, y + IMG_H, CELL_W, name)
    grid.save(os.path.join(OUT, 'vpw2-seven-grid.jpg'), quality=92)
    print('wrote vpw2-seven-grid.jpg', grid.size)


if __name__ == '__main__':
    build_5x5()
    build_seven()
