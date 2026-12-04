#!/usr/bin/env python3
"""Check whether a .ymp's YOBJ bone table continues past the .ymp into the
next DIP file. Computes the DIP offset of a given file (record order,
B*32 sizes from header[3]) and reads the YOBJ bone/material tables at
their (base-relative) pointers, which overflow the .ymp itself.
"""
import struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table

dip_path, target = sys.argv[1], sys.argv[2]
with open(dip_path, 'rb') as f:
    d = f.read()
hdr, data_start, records = parse_table(d)
files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
off = data_start
target_off = None
target_size = None
for i, (a, b, name, full) in files:
    size = b * 32
    rel = full[len('root/'):] if full.startswith('root/') else full
    if rel == target:
        target_off, target_size = off, size
        break
    off += size
print(f'{target}: DIP offset {hex(target_off)}, size {target_size}')
ymp = d[target_off:target_off + target_size]
dy = ymp.find(b'DUMY')
print(f'DUMY at .ymp offset {hex(dy)}')
base = dy + 0x10
mesh_c, bone_c, mat_c = struct.unpack_from('<3I', ymp, base + 0x10)
mesh_ptr, bone_ptr, matn_ptr, objn_ptr = struct.unpack_from('<4I', ymp, base + 0x1C)
obj_c = struct.unpack_from('<I', ymp, base + 0x2C)[0]
print(f'meshes={mesh_c} bones={bone_c} mats={mat_c} objs={obj_c}')
print(f'bone_ptr={hex(bone_ptr)} matn_ptr={hex(matn_ptr)} objn_ptr={hex(objn_ptr)}')
# read bone table from the DIP at (ymp DIP start + base + bone_ptr)
for label, ptr, count, stride in (('bones', bone_ptr, bone_c, 0x50),
                                  ('matnames', matn_ptr, mat_c, 0x10),
                                  ('objnames', objn_ptr, obj_c, 0x10)):
    dip_pos = target_off + base + ptr
    print(f'{label}: DIP offset {hex(dip_pos)} (past .ymp end by {dip_pos - (target_off + target_size)})')
    for i in range(min(count, 8)):
        chunk = d[dip_pos + i * stride:dip_pos + (i + 1) * stride]
        if label == 'bones':
            name = chunk[:16].split(b'\x00')[0]
            pos = struct.unpack_from('<4f', chunk, 0x10)
            rot = struct.unpack_from('<3f', chunk, 0x20)
            parent = struct.unpack_from('<i', chunk, 0x30)[0]
            print(f'  bone[{i}] {name!r} pos={[round(x, 2) for x in pos]} rot={[round(x, 2) for x in rot]} parent={parent}')
        else:
            print(f'  {chunk[:16].split(bytes([0]))[0]!r}')
