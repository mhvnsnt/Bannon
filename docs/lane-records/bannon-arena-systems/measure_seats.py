#!/usr/bin/env python3
"""Measure chair seat-pan height + bone layouts from GLB binary data (read-only).

1. Chair seat pan: histogram of POSITION.y for the seat mesh. The seat pan is
   the flat horizontal surface a sitter's buttocks rest on — it shows up as a
   dense cluster of verts at one Y in the 0.35-0.55 band. Also reports the
   lowest Y (floor contact) and the Y of the widest X/Z cross-section.
2. Bone layout: node translations for every joint in every skin, so the mat
   (19 bones) and apron (66 bones) grids can be mapped.
Usage: python3 measure_seats.py <glb> [glb ...]
"""
import json, struct, sys
from collections import Counter

def load(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, path
    clen, ctype = struct.unpack('<II', data[12:20])
    g = json.loads(data[20:20+clen].decode('utf-8'))
    off = 20 + clen
    blen, btype = struct.unpack('<II', data[off:off+8])
    binchunk = data[off+8:off+8+blen]
    return g, binchunk

COMP = {5120: ('b',1), 5121: ('B',1), 5122: ('h',2), 5123: ('H',2), 5125: ('I',4), 5126: ('f',4)}
NCOMP = {'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT2':4,'MAT3':9,'MAT4':16}

def read_acc(g, binchunk, idx):
    a = g['accessors'][idx]
    bv = g['bufferViews'][a['bufferView']]
    fmt, sz = COMP[a['componentType']]
    n = NCOMP[a['type']]
    stride = bv.get('byteStride', sz*n)
    base = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    out = []
    for i in range(a['count']):
        vals = struct.unpack_from('<' + fmt*n, binchunk, base + i*stride)
        out.append(vals)
    return out

def chair_seat(path):
    g, binchunk = load(path)
    print(f'== {path.split("/")[-1]} ==')
    for mi, m in enumerate(g.get('meshes', [])):
        for prim in m.get('primitives', []):
            pos = read_acc(g, binchunk, prim['attributes']['POSITION'])
            ys = [p[1] for p in pos]
            # histogram in 1cm bins
            hist = Counter(round(y, 2) for y in ys)
            top = hist.most_common(8)
            print(f'  mesh {m.get("name")} verts={len(pos)} y[{min(ys):.3f},{max(ys):.3f}]')
            print(f'    top Y bins (1cm): {top}')
            # widest X/Z extent per Y band (seat pan is wide + flat)
            bands = {}
            for p in pos:
                b = round(p[1], 1)
                bands.setdefault(b, []).append(p)
            for b in sorted(bands):
                pts = bands[b]
                xs = [p[0] for p in pts]; zs = [p[2] for p in pts]
                print(f'    y~{b:.1f}: n={len(pts):4d} x-span={max(xs)-min(xs):.3f} z-span={max(zs)-min(zs):.3f}')
    print()

def bones(path):
    g, binchunk = load(path)
    print(f'== {path.split("/")[-1]} bones ==')
    nodes = g.get('nodes', [])
    for si, s in enumerate(g.get('skins', [])):
        print(f'  skin[{si}]:')
        for j in s.get('joints', []):
            n = nodes[j]
            t = n.get('translation', [0,0,0])
            print(f'    {n.get("name","?"):10s} t=({t[0]:+.3f},{t[1]:+.3f},{t[2]:+.3f}) children={n.get("children",[])}')
    print()

if __name__ == '__main__':
    mode = sys.argv[1]
    for p in sys.argv[2:]:
        if mode == 'seat':
            chair_seat(p)
        elif mode == 'bones':
            bones(p)
