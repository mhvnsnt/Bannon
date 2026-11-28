#!/usr/bin/env python3
"""Probe the RTX3 texture blob of a .ymp's model package (WK1/WK2).

Locates the package via the DIP + YOBJ (POF0 -> material table -> RTX3),
dumps the RTX3 header + each texture's first bytes, and tests the
leading hypothesis (DXT1: payload = w*h/2, +128B header per texture).
Extracts each texture's raw bytes to <outdir>/<mat>.bin for inspection.

Usage: rtx3_probe.py DATA.DIP <relpath-in-dip> <outdir>
"""
import os, struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table
from yobj_ps2 import YOBJ, find_ymp, parse_material_table

dip_path, target, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
with open(dip_path, 'rb') as f:
    d = f.read()
off, size = find_ymp(d, target)
ymp = d[off:off + size]
dy = ymp.find(b'DUMY')
base = off + dy + 0x10
yobj = YOBJ(d, base)
mats, rtx_off = parse_material_table(d, yobj)
print(f'{target}: {len(mats)} materials, RTX3 @{rtx_off:#x}')
print('RTX3 magic:', d[rtx_off:rtx_off + 4])
print('RTX3 header 128B:', d[rtx_off:rtx_off + 128].hex())
hdr_u32 = struct.unpack_from('<16I', d, rtx_off + 4)
print('RTX3 header u32s:', [hex(x) for x in hdr_u32])
os.makedirs(outdir, exist_ok=True)
for name, size, toff in mats:
    p = rtx_off + toff
    raw = d[p:p + size]
    print(f'  {name:12s} size={size:#x} off={toff:#x} '
          f'head={raw[:32].hex()}')
    open(os.path.join(outdir, f'{name}.bin'), 'wb').write(raw)
    # DXT1 hypothesis: payload after a 128B header, w*h/2 bytes.
    # Try common dimensions.
    for (w, h) in [(64, 64), (128, 64), (128, 128), (256, 128),
                   (256, 256), (512, 256), (32, 32), (64, 32),
                   (256, 64), (512, 128)]:
        if w * h // 2 + 128 == size:
            print(f'      DXT1 candidate: {w}x{h} (+128B hdr)')
        if w * h // 2 == size:
            print(f'      DXT1 candidate (no hdr): {w}x{h}')
        if w * h == size:
            print(f'      8-bit candidate: {w}x{h}')
        if w * h * 2 == size:
            print(f'      16-bit candidate: {w}x{h}')
        if w * h * 4 == size:
            print(f'      32-bit candidate: {w}x{h}')
print(f'extracted {len(mats)} textures to {outdir}')
