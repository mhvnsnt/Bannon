#!/usr/bin/env python3
"""Extract selected VPW2 textures to PNG (Ci8/Ci4 with external palettes).

Adapted from the No Mercy lane's wh_extract_textures.py (same formats):
- Ci8Texture/Ci4Texture: 8-byte header (u8 w-1, u8 h-1, u16BE numpal, ...),
  then raw indices (1 px/byte CI8, 2 px/byte CI4).
- Palette: external file, RGBA5551 entries (512 B = 256 entries for CI8,
  32 B = 16 entries for CI4).

Usage: extract_textures.py <outdir> <texfid:palFid> [<texfid:palFid> ...]
  Writes <outdir>/tex_<TEXFID>_pal_<PALFID>.png + prints dimensions.
"""
import os, struct, sys, zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from vpw2ft import FileTable, load_rom


def rgba5551(v):
    r = (v >> 11) & 0x1F; g = (v >> 6) & 0x1F; b = (v >> 1) & 0x1F
    a = 255 if (v & 1) else 0
    return ((r << 3) | (r >> 2), (g << 3) | (g >> 2), (b << 3) | (b >> 2), a)


def write_png(path, w, h, rgba):
    def chunk(t, d):
        c = t + d
        return struct.pack('>I', len(d)) + c + struct.pack('>I', zlib.crc32(c))
    ihdr = struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)
    rows = b''.join(b'\x00' + rgba[y * w * 4:(y + 1) * w * 4] for y in range(h))
    png = (b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', ihdr) +
           chunk(b'IDAT', zlib.compress(rows, 6)) + chunk(b'IEND', b''))
    open(path, 'wb').write(png)


def decode_ci(ft, tex_fid, pal_fid, ci4=False):
    raw = ft.get_decoded(tex_fid)
    w, h = raw[0] + 1, raw[1] + 1
    pal_raw = ft.get_decoded(pal_fid)
    npc = len(pal_raw) // 2
    pal = [rgba5551(v) for v in struct.unpack('>' + 'H' * npc, pal_raw[:npc * 2])]
    data = raw[8:]
    px = bytearray(w * h)
    if ci4:
        for i in range(0, w * h, 2):
            b = data[i // 2]
            px[i] = (b & 0xF0) >> 4
            px[i + 1] = b & 0x0F
    else:
        px[:] = data[:w * h]
    rgba = bytearray(w * h * 4)
    for i, idx in enumerate(px):
        rgba[i * 4:i * 4 + 4] = bytes(pal[idx] if idx < len(pal) else (255, 0, 255, 255))
    return w, h, bytes(rgba)


def main():
    outdir = sys.argv[1]
    os.makedirs(outdir, exist_ok=True)
    data = load_rom()
    ft = FileTable(data)
    # Ci4 vs Ci8: decide by decoded length (Ci4 = w*h/2 + 8, Ci8 = w*h + 8)
    for spec in sys.argv[2:]:
        tf, pf = spec.split(':')
        tex_fid, pal_fid = int(tf, 16), int(pf, 16)
        raw = ft.get_decoded(tex_fid)
        w, h = raw[0] + 1, raw[1] + 1
        ci4 = len(raw) == 8 + (w * h) // 2
        ww, hh, rgba = decode_ci(ft, tex_fid, pal_fid, ci4)
        path = os.path.join(outdir, f'tex_{tex_fid:04X}_pal_{pal_fid:04X}.png')
        write_png(path, ww, hh, rgba)
        print(f'{path} {ww}x{hh} {"CI4" if ci4 else "CI8"}')


if __name__ == '__main__':
    main()
