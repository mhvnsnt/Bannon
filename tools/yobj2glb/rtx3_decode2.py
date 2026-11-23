#!/usr/bin/env python3
"""Corrected RTX3 texture decoder (WK1/WK2).

Record layout (reverse-engineered 2026-11-22): records are contiguous
[64B header][pixels][CLUT] from the RTX3 magic. Table offsets are
cumulative record sizes plus the first texture's offset, so:
  header_start = RTX3 + (table_offset - first_table_offset)
(WK1 first offset 0x270, WK2 0x250.)
  pixels_start = header_start + 64
  pixels_len   = header u32[9]
  CLUT follows pixels: 16 entries (4-bit) or 256 (8-bit), RGBA32.
Header u32[8] = (dimA << 16) | dimB (one is width, one height --
determined per texture by the smoothness test below; face is square).
Header u32[7] = 0x14 for 4-bit, 0x13 for 8-bit.
4-bit pixels: low nibble first, row-major. 8-bit: direct indices.

CLUT order: the stored order may be a PS2 swizzle; this script writes
BOTH the as-stored CLUT decode and a luminance-sorted decode so the
correct one can be picked visually.

Usage: rtx3_decode2.py DATA.DIP <relpath-in-dip> <outdir>
"""
import json, os, struct, sys
sys.path.insert(0, '.')
from PIL import Image
from yobj_ps2 import YOBJ, find_ymp, parse_material_table


def lum(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def decode_pixels(raw, w, h, bpp, off):
    """Return a 2D list of palette indices."""
    idx = [[0] * w for _ in range(h)]
    if bpp == 8:
        for y in range(h):
            for x in range(w):
                idx[y][x] = raw[off + y * w + x]
    else:
        for i in range(w * h):
            b = raw[off + i // 2]
            v = (b & 0xF) if i % 2 == 0 else (b >> 4)
            idx[i // w][i % w] = v
    return idx


def smoothness(idx, w, h):
    """Mean abs diff between vertically adjacent pixels (lower = the
    true width aligns rows)."""
    tot, n = 0, 0
    for y in range(h - 1):
        for x in range(w):
            tot += abs(idx[y][x] - idx[y + 1][x])
            n += 1
    return tot / max(n, 1)


def apply_clut(idx, w, h, clut):
    img = Image.new('RGB', (w, h))
    px = img.load()
    for y in range(h):
        for x in range(w):
            c = clut[idx[y][x]]
            px[x, y] = (c[0], c[1], c[2])
    return img


def main():
    dip_path, target, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
    with open(dip_path, 'rb') as f:
        d = f.read()
    off, size = find_ymp(d, target)
    ymp = d[off:off + size]
    dy = ymp.find(b'DUMY')
    base = off + dy + 0x10
    yobj = YOBJ(d, base)
    mats, rtx_off = parse_material_table(d, yobj)
    os.makedirs(outdir, exist_ok=True)
    manifest = {}
    first_off = mats[0][2] if mats else 0
    for name, size, toff in mats:
        hstart = rtx_off + toff - first_off
        hdr = d[hstart:hstart + 64]
        assert hdr[:4] == b'RTX3', f'{name}: header magic not RTX3'
        u32 = struct.unpack_from('<16I', hdr, 0)
        fmt = u32[7]
        bpp = 8 if fmt == 0x13 else 4
        dim_a, dim_b = (u32[8] >> 16) & 0xFFFF, u32[8] & 0xFFFF
        plen = u32[9]
        pstart = hstart + 64
        nclut = 256 if bpp == 8 else 16
        clut_off = pstart + plen
        clut = [struct.unpack_from('<4B', d, clut_off + i * 4)
                for i in range(nclut)]
        # pick (w, h) by vertical smoothness
        best = None
        for (w, h) in [(dim_a, dim_b), (dim_b, dim_a)]:
            if w * h * bpp // 8 != plen:
                continue
            idx = decode_pixels(d, w, h, bpp, pstart)
            s = smoothness(idx, w, h)
            if best is None or s < best[0]:
                best = (s, w, h, idx)
        if best is None:
            print(f'{name}: NO dims fit plen={plen:#x} dims=({dim_a},{dim_b})')
            continue
        s, w, h, idx = best
        sorted_clut = [clut[i] for i in sorted(range(nclut),
                                               key=lambda i: lum(clut[i]))]
        apply_clut(idx, w, h, clut).save(
            os.path.join(outdir, f'{name}.png'))
        apply_clut(idx, w, h, sorted_clut).save(
            os.path.join(outdir, f'{name}_sorted.png'))
        manifest[name] = {'w': w, 'h': h, 'bpp': bpp,
                          'smoothness': round(s, 3),
                          'fmt': hex(fmt), 'plen': plen,
                          'clut_off': hex(clut_off)}
        print(f'{name:12s} {w}x{h} {bpp}-bit smooth={s:.2f} '
              f'clut@{clut_off:#x}')
    json.dump(manifest, open(os.path.join(outdir, 'manifest.json'), 'w'),
              indent=1)
    print(f'wrote {len(manifest)} textures to {outdir}')


if __name__ == '__main__':
    main()
