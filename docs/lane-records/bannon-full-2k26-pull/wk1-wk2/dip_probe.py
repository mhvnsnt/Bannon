#!/usr/bin/env python3
"""Probe the Yuke's PS2 DATA.DIP archive format (Wrestle Kingdom 1/2).

Hypothesis from hexdump: header 0x20 bytes, then 0x2C-byte records:
u32 A, u32 B, char name[36]. Directories first (root, audience, chara,
drama, edit, ...). Prints the first N records and hunts for structure.
"""
import struct, sys

path = sys.argv[1]
n = int(sys.argv[2]) if len(sys.argv) > 2 else 40
with open(path, 'rb') as f:
    d = f.read()

print('file size:', len(d))
print('header u32 LE:', [hex(x) for x in struct.unpack('<8I', d[:32])])
print('header u32 BE:', [hex(x) for x in struct.unpack('>8I', d[:32])])

STRIDE = 0x2C
for i in range(n):
    off = 0x20 + i * STRIDE
    if off + STRIDE > len(d):
        break
    a, b = struct.unpack_from('<2I', d, off)
    name = d[off + 8:off + STRIDE].split(b'\x00')[0]
    try:
        name = name.decode('ascii')
    except UnicodeDecodeError:
        name = repr(name)
    print(f'{i:4d} @{off:#x} A={a:<8d} B={b:<8d} name={name!r}')
