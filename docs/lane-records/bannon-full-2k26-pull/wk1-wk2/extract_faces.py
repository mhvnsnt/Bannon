#!/usr/bin/env python3
"""Extract face textures from converted WK GLBs for ID mapping.

Each converted GLB embeds its RTX3 textures as PNGs. The face texture
is the 256x256 8-bit one (usually named 'face' / 'kaomae' / 'kao*').
This script extracts the most likely face texture per GLB and builds
a labeled contact sheet for visual identification.

Usage: extract_faces.py <glb_dir> <out_dir>
Writes <out_dir>/faces/<name>.png + <out_dir>/faces_sheet.png.
"""
import glob, io, json, math, os, struct, sys
sys.path.insert(0, '.')
from PIL import Image, ImageDraw
from retarget_named import load_glb


def glb_images(path):
    j, b = load_glb(path)
    out = {}
    for img in j.get('images', []):
        bv = j['bufferViews'][img['bufferView']]
        off = bv.get('byteOffset', 0)
        raw = b[off:off + bv['byteLength']]
        out[img.get('name', '?')] = Image.open(io.BytesIO(raw))
    return out, j


def pick_face(images):
    """Face texture: prefer a 256x256 image named face/kao*; else the
    largest square image; else the largest image."""
    cands = [(n, im) for n, im in images.items()]
    for n, im in cands:
        if im.size == (256, 256) and ('face' in n.lower() or
                                      'kao' in n.lower()):
            return n, im
    sq = [(n, im) for n, im in cands if im.size[0] == im.size[1]]
    if sq:
        return max(sq, key=lambda kv: kv[1].size[0])
    return max(cands, key=lambda kv: kv[1].size[0] * kv[1].size[1])


def main():
    glb_dir, out_dir = sys.argv[1], sys.argv[2]
    faces_dir = os.path.join(out_dir, 'faces')
    os.makedirs(faces_dir, exist_ok=True)
    files = sorted(glob.glob(os.path.join(glb_dir, '*.glb')))
    picks = {}
    for src in files:
        name = os.path.splitext(os.path.basename(src))[0]
        try:
            images, j = glb_images(src)
        except Exception as e:
            print(f'{name}: FAILED to read GLB: {e}')
            continue
        if not images:
            print(f'{name}: no embedded images')
            continue
        fname, fim = pick_face(images)
        fim.save(os.path.join(faces_dir, f'{name}.png'))
        picks[name] = {'face_tex': fname, 'size': fim.size,
                       'n_images': len(images)}
        print(f'{name}: face={fname} {fim.size} ({len(images)} images)')
    # contact sheet: 5 columns, 256px cells + label bar
    names = sorted(picks)
    cols = 5
    rows = math.ceil(len(names) / cols)
    cell, label = 256, 28
    sheet = Image.new('RGB', (cols * cell, rows * (cell + label)),
                      (40, 40, 48))
    dr = ImageDraw.Draw(sheet)
    for i, name in enumerate(names):
        im = Image.open(os.path.join(faces_dir, f'{name}.png'))
        im = im.resize((cell, cell))
        x, y = (i % cols) * cell, (i // cols) * (cell + label)
        sheet.paste(im, (x, y))
        dr.text((x + 6, y + cell + 6), name, fill=(255, 255, 120))
    sheet.save(os.path.join(out_dir, 'faces_sheet.png'))
    json.dump(picks, open(os.path.join(out_dir, 'faces_manifest.json'),
                          'w'), indent=1)
    print(f'sheet: {len(names)} faces -> '
          f'{os.path.join(out_dir, "faces_sheet.png")}')


if __name__ == '__main__':
    main()
