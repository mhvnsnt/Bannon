#!/usr/bin/env python3
"""Test-decode RTX3 texture blobs as DXT1 (with/without a 128B header).

Writes PNGs for visual inspection. Usage:
  rtx3_decode.py <bin> <width> <height> <skip> <out.png>
  rtx3_decode.py --batch <bindir>   (tries the size-implied dims)
"""
import struct, sys, os
from PIL import Image


def rgb565(c):
    r = (c >> 11) & 31
    g = (c >> 5) & 63
    b = c & 31
    return ((r * 255) // 31, (g * 255) // 63, (b * 255) // 31)


def decode_dxt1(data, w, h):
    img = Image.new('RGB', (w, h))
    px = img.load()
    off = 0
    for by in range(0, h, 4):
        for bx in range(0, w, 4):
            c0, c1, idx = struct.unpack_from('<HHI', data, off)
            off += 8
            col0 = rgb565(c0)
            col1 = rgb565(c1)
            if c0 > c1:
                col2 = tuple((2 * col0[i] + col1[i]) // 3 for i in range(3))
                col3 = tuple((col0[i] + 2 * col1[i]) // 3 for i in range(3))
            else:
                col2 = tuple((col0[i] + col1[i]) // 2 for i in range(3))
                col3 = (0, 0, 0)
            cols = [col0, col1, col2, col3]
            for yy in range(4):
                for xx in range(4):
                    code = (idx >> (2 * (yy * 4 + xx))) & 3
                    if bx + xx < w and by + yy < h:
                        px[bx + xx, by + yy] = cols[code]
    return img


DIMS = {0x880: [(64, 64)], 0x1080: [(128, 64), (64, 128)],
        0x2080: [(128, 128), (256, 64), (64, 256)],
        0x4080: [(256, 128), (128, 256)],
        0x8080: [(256, 256), (512, 128), (128, 512)],
        0x10080: [(512, 256), (256, 512)],
        0x280: [(32, 32)]}


def main():
    if sys.argv[1] == '--batch':
        bindir = sys.argv[2]
        outdir = sys.argv[3] if len(sys.argv) > 3 else bindir + '_png'
        os.makedirs(outdir, exist_ok=True)
        for fn in sorted(os.listdir(bindir)):
            if not fn.endswith('.bin'):
                continue
            raw = open(os.path.join(bindir, fn), 'rb').read()
            name = fn[:-4]
            cands = DIMS.get(len(raw), [])
            if not cands:
                print(f'{name}: size {len(raw):#x} — no DXT1 dims')
                continue
            for (w, h) in cands:
                for skip in (128, 0):
                    if len(raw) - skip < w * h // 2:
                        continue
                    try:
                        img = decode_dxt1(raw[skip:skip + w * h // 2], w, h)
                    except struct.error:
                        continue
                    out = os.path.join(outdir, f'{name}_{w}x{h}_s{skip}.png')
                    img.save(out)
                    print(f'{name}: {w}x{h} skip={skip} -> {out}')
    else:
        raw = open(sys.argv[1], 'rb').read()
        w, h, skip = int(sys.argv[2]), int(sys.argv[3]), int(sys.argv[4])
        img = decode_dxt1(raw[skip:skip + w * h // 2], w, h)
        img.save(sys.argv[5])
        print(f'wrote {sys.argv[5]}')


if __name__ == '__main__':
    main()
