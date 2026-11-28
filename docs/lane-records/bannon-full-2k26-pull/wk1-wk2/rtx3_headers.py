#!/usr/bin/env python3
"""Dump the 64B header of each texture record in an RTX3 blob.

Texture records are contiguous [64B header][pixels][CLUT] from the RTX3
magic. header_start = RTX3 + table_offset - 0x270.
Usage: rtx3_headers.py DATA.DIP <relpath-in-dip>
"""
import struct, sys
sys.path.insert(0, '.')
from yobj_ps2 import YOBJ, find_ymp, parse_material_table

dip_path, target = sys.argv[1], sys.argv[2]
with open(dip_path, 'rb') as f:
    d = f.read()
off, size = find_ymp(d, target)
ymp = d[off:off + size]
dy = ymp.find(b'DUMY')
base = off + dy + 0x10
yobj = YOBJ(d, base)
mats, rtx_off = parse_material_table(d, yobj)
for name, size, toff in mats:
    h = rtx_off + toff - 0x270
    hdr = d[h:h + 64]
    u32 = struct.unpack_from('<16I', hdr, 0)
    print(f'{name:12s} hdr @{h:#x} magic={hdr[:4]!r}')
    print(f'             u32: {[hex(x) for x in u32]}')
