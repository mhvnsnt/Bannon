#!/usr/bin/env python3
"""Extract selected AKI textures to PNG (Ci8/Ci4 with external palettes).

Generic version of extract_textures.py: file-table constants on the CLI.

Usage: extract_game_textures.py <rom.z64> <ft_addr_hex> <ft_bytes> <first_hex> <outdir> <texfid:palFid> [...]
  Writes <outdir>/tex_<TEXFID>_pal_<PALFID>.png
"""
import os, struct, sys, zlib

sys.path.insert(0, '/home/hatch/workspace/no-mercy-reextract/full-rom/tools')
from lzss import asmik_decode  # noqa: E402


class FileTable:
    def __init__(self, data, ft, first, n_entries):
        self.data, self.ft, self.first, self.n = data, ft, first, n_entries

    def entry(self, i):
        v = struct.unpack('>I', self.data[self.ft + i * 4:self.ft + i * 4 + 4])[0]
        return (v & 0xFFFFFFFE, bool(v & 1))

    def get(self, fid):
        loc, enc = self.entry(fid - 1)
        nloc, _ = self.entry(fid)
        return self.data[self.first + loc:self.first + nloc], enc

    def get_decoded(self, fid):
        raw, enc = self.get(fid)
        return asmik_decode(raw) if enc else raw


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
    rom_path, ft_addr, ft_bytes, first, outdir = sys.argv[1:6]
    specs = sys.argv[6:]
    ft_addr = int(ft_addr, 16)
    first = int(first, 16)
    ft_bytes = int(ft_bytes)
    os.makedirs(outdir, exist_ok=True)
    data = open(rom_path, 'rb').read()
    ft = FileTable(data, ft_addr, first, ft_bytes // 4)
    for spec in specs:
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
