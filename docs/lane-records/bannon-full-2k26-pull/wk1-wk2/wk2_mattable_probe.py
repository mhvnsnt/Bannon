#!/usr/bin/env python3
"""Probe the WK2 material-table / RTX3 region.

WK1: POF0 at pof0_ptr, then the material table at the next 0x800
boundary after POF0's end (u32 count + 0x10 header + count x 0x20
records starting with name + 'txc'), then the RTX3 blob. WK2's
001.mdl fails the 'txc' check at that computed offset — find where
the table actually is (search for 'txc' + 'RTX3' after the YOBJ).
Usage: wk2_mattable_probe.py DATA.DIP <relpath>
"""
import struct, sys
sys.path.insert(0, '.')
from yobj_ps2 import YOBJ, find_ymp

dip_path, target = sys.argv[1], sys.argv[2]
with open(dip_path, 'rb') as f:
    d = f.read()
off, size = find_ymp(d, target)
blob = d[off:off + size]
dy = blob.find(b'DUMY')
base = off + dy + 0x10
yobj = YOBJ(d, base)
print(f'base={base:#x} pof0_ptr={yobj.pof0_ptr:#x}')
pof = base + yobj.pof0_ptr
print(f'POF0 at {pof:#x}: magic={d[pof:pof+4]} '
      f'len={struct.unpack_from("<I", d, pof+4)[0]:#x}')
mt_wk1 = (pof + 8 + struct.unpack_from('<I', d, pof + 4)[0] + 0x7FF) & ~0x7FF
print(f'WK1-rule material table would be at {mt_wk1:#x}:')
print(f'  first 64 bytes: {d[mt_wk1:mt_wk1+64].hex()}')
print(f'  count u32: {struct.unpack_from("<I", d, mt_wk1)[0]}')
# search for 'txc\x00' and 'RTX3' in the 512KB after the YOBJ base
region = d[base:base + 0x80000]
txc = []
i = 0
while True:
    j = region.find(b'txc\x00', i)
    if j < 0:
        break
    txc.append(base + j)
    i = j + 1
print(f"'txc' occurrences after base: {len(txc)}")
for t in txc[:25]:
    name = d[t - 16:t].split(b'\x00')[0]
    print(f'  txc @{t:#x} name={name!r} '
          f'size={struct.unpack_from("<I", d, t+4)[0]:#x} '
          f'off={struct.unpack_from("<I", d, t+8)[0]:#x}')
rtx = []
i = 0
while True:
    j = region.find(b'RTX3', i)
    if j < 0:
        break
    rtx.append(base + j)
    i = j + 1
print(f"'RTX3' occurrences after base: {len(rtx)} (first 5: "
      f'{[hex(x) for x in rtx[:5]]})')
