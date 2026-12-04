#!/usr/bin/env python3
"""Worker 2 — canonical Bannon four-sided ring from the real 2K26 kit.

Replaces stand-in bannon_ring.glb geometry with the real 2K26 ring kit as
the canonical four-sided ring, re-skinned to Bannon canon (#ff7a1a,
THE ARCHITECT) by image-byte replacement ONLY — the same pattern as
bannon-stages-textured/work-bannon/retexture_bannon.py, whose helpers are
imported here. Geometry, UVs, tri counts, normals, skins untouched.
Originals untouched; outputs land in ../glb/ (workspace only, not repo).
"""
import io, json, os, struct, sys
sys.path.insert(0, os.path.expanduser('~/workspace/bannon-stages-textured/work-bannon'))
from retexture_bannon import (read_glb, write_glb, replace_images,
                              mat_texture, apron_texture, solid, jpg_bytes,
                              BRANDS)

def tri_count(g, bin_data):
    n = 0
    for m in g['meshes']:
        for pr in m['primitives']:
            if 'indices' in pr:
                n += g['accessors'][pr['indices']]['count'] // 3
            else:
                n += g['accessors'][pr['attributes']['POSITION']]['count'] // 3
    return n
from PIL import Image
import numpy as np

WS = os.path.expanduser('~/workspace')
SRC = f'{WS}/bannon-actual-arenas/glb'
OUT = f'{WS}/bannon-real-2k26-replacements/glb'
os.makedirs(OUT, exist_ok=True)
B = BRANDS['bannon']

def img_bytes(g, bin_data, name):
    for im in g['images']:
        if im.get('name') == name:
            bv = g['bufferViews'][im['bufferView']]
            off = bv.get('byteOffset', 0)
            return bin_data[off:off + bv['byteLength']]
    raise KeyError(name)

def avg_rgb(data):
    im = Image.open(io.BytesIO(data)).convert('RGB')
    a = np.array(im).reshape(-1, 3).mean(axis=0)
    return tuple(round(float(v), 1) for v in a), im.size

def build(src, out, repl_fn):
    g, bin_data = read_glb(f'{SRC}/{src}')
    in_tris = tri_count(g, bin_data)
    before = {im.get('name'): avg_rgb(img_bytes(g, bin_data, im['name'])) for im in g['images'] if im.get('name')}
    repl = repl_fn(g)
    bin_data = replace_images(g, bin_data, repl)
    write_glb(f'{OUT}/{out}', g, bin_data)
    g2, bin2 = read_glb(f'{OUT}/{out}')
    assert tri_count(g2, bin2) == in_tris, f'{out}: tri count changed {in_tris} -> {tri_count(g2, bin2)}'
    after = {im.get('name'): avg_rgb(img_bytes(g2, bin2, im['name'])) for im in g2['images'] if im.get('name')}
    print(f'{out}: {in_tris} tris OK')
    for k in before:
        print(f'  {k}: before avgRGB {before[k][0]} {before[k][1]} -> after {after[k][0]} {after[k][1]}')
    return in_tris

# 1. mat — real 2K26 canvas geometry, Bannon mat-centre art (2048x2048).
#    Normal map + GI kept byte-identical, so the canvas weave survives.
#    FLIPPED top-bottom: eye-proven 2026-11-22 — unrotated art rendered
#    with top/bottom swapped; a 180deg rotation then fixed top/bottom but
#    swapped left/right, proving the render mapping is a vertical flip,
#    not a rotation (2K26 UVs are v=0-at-bottom vs the stand-in rings).
#    FLIP_TOP_BOTTOM is the exact inverse.
build('2k26_ring_mat.glb', '2k26_ring_mat_bannon.glb',
      lambda g: {0: (jpg_bytes(mat_texture('bannon').transpose(Image.FLIP_TOP_BOTTOM)), 'image/jpeg')})
# 2. apron — real 2K26 apron, Bannon apron-front banner (2048x512).
#    Same vertical flip (eye-proven: banner rendered with top/bottom
#    swapped, 'THE ARCHITECT' above 'BANNON').
build('2k26_apron01.glb', '2k26_apron01_bannon.glb',
      lambda g: {0: (jpg_bytes(apron_texture('bannon').transpose(Image.FLIP_TOP_BOTTOM)), 'image/jpeg')})
# 3. rope — real 2K26 skinned rope (26 joints kept), Bannon orange.
build('2k26_rope.glb', '2k26_rope_bannon.glb',
      lambda g: {0: (jpg_bytes(solid(512, 256, B['accent'])), 'image/jpeg')})
# 4. turnbuckle cover — real 2K26 cover, Bannon orange pads.
build('2k26_turnbuckle_cover.glb', '2k26_turnbuckle_cover_bannon.glb',
      lambda g: {0: (jpg_bytes(solid(512, 512, B['pad'])), 'image/jpeg')})
print('ALL BUILT — originals untouched')
