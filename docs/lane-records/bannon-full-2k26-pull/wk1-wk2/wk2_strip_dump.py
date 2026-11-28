#!/usr/bin/env python3
"""Dump raw bytes of one WK2 strip (header + entries) to find the
entry layout. WK1 entries are 0x20 bytes; WK2's strip gap (0x120 for
16 entries) implies 0x10-byte entries + 0x20 header.
Usage: wk2_strip_dump.py DATA.DIP <relpath> [mesh] [sub] [strip]
"""
import struct, sys
sys.path.insert(0, '.')
from yobj_ps2 import YOBJ, find_ymp

dip_path, target = sys.argv[1], sys.argv[2]
mi = int(sys.argv[3]) if len(sys.argv) > 3 else 0
si = int(sys.argv[4]) if len(sys.argv) > 4 else 0
ki = int(sys.argv[5]) if len(sys.argv) > 5 else 0
with open(dip_path, 'rb') as f:
    d = f.read()
off, size = find_ymp(d, target)
blob = d[off:off + size]
dy = blob.find(b'DUMY')
base = off + dy + 0x10
yobj = YOBJ(d, base)
md = yobj.mesh_desc(mi)
sd = base + md['face_ptr'] + si * 0xD0
strip_c = struct.unpack_from('<I', d, sd + 0xC4)[0]
strip_desc_p = struct.unpack_from('<I', d, sd + 0xC8)[0]
sp = base + strip_desc_p + ki * 0x10
fvc, _u, nent, dp = struct.unpack_from('<4I', d, sp)
print(f'mesh {mi} sub {si} strip {ki}: nent={nent} dp={dp:#x}')
print('header (0x20 bytes at dp-0x20):')
hdr = d[base + dp - 0x20:base + dp]
print('  u32:', [hex(x) for x in struct.unpack('<8I', hdr)])
print('  f32:', [round(x, 3) for x in struct.unpack('<8f', hdr)])
print(f'entries at dp ({nent} x 0x10):')
for e in range(min(nent, 16)):
    raw = d[base + dp + e * 0x10: base + dp + (e + 1) * 0x10]
    u = struct.unpack('<4I', raw)
    fl = struct.unpack('<4f', raw)
    print(f'  e{e:02d} u32={[hex(x) for x in u]} f32={[round(x,3) for x in fl]}')
