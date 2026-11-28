#!/usr/bin/env python3
"""Probe PS2 YOBJ mesh data layout for one mesh of a .ymp's embedded YOBJ.

Reads the DIP directly (the YOBJ extends past the .ymp's table size).
Usage: yobj_mesh_probe.py DATA.DIP <relpath-in-dip> <mesh-index>
"""
import struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table

dip_path, target, mi = sys.argv[1], sys.argv[2], int(sys.argv[3])
with open(dip_path, 'rb') as f:
    d = f.read()
hdr, data_start, records = parse_table(d)
files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
off = data_start
target_off = target_size = None
for i, (a, b, name, full) in files:
    size = b * 32
    rel = full[len('root/'):] if full.startswith('root/') else full
    if rel == target:
        target_off, target_size = off, size
        break
    off += size
ymp = d[target_off:target_off + target_size]
dy = ymp.find(b'DUMY')
base = target_off + dy + 0x10  # DIP offset of YOBJ doc-base
print(f'{target} DIP@{hex(target_off)} DUMY@{hex(dy)} base(DIP)={hex(base)}')
mesh_c, bone_c, mat_c = struct.unpack_from('<3I', d, base + 0x10)
mesh_ptr = struct.unpack_from('<I', d, base + 0x1C)[0]
print(f'meshes={mesh_c} bones={bone_c} mats={mat_c} mesh_ptr={hex(mesh_ptr)}')
md = base + mesh_ptr + mi * 0x40
v = struct.unpack_from('<11I', d, md)
unk, sub, hash_p, face_p, obj_i, unk2, vert_p, skin_p, unk3, faces, verts = v
origin = struct.unpack_from('<4f', d, md + 0x30)
print(f'mesh[{mi}] sub={sub} hash={hex(hash_p)} face={hex(face_p)} obj={obj_i} '
      f'vert={hex(vert_p)} skin={hex(skin_p)} faces={faces} verts={verts} '
      f'origin={[round(x, 1) for x in origin]}')
def show(label, ptr, n=0x80):
    p = base + ptr
    print(f'--- {label} @base+{hex(ptr)} (DIP {hex(p)}) ---')
    chunk = d[p:p + n]
    for i in range(0, len(chunk), 16):
        print(f'  +{i:04x}: {chunk[i:i+16].hex()}  {chunk[i:i+16]!r}')
show('hashed', hash_p, 0x40)
show('vertex', vert_p, 0xA0)
show('skin', skin_p, 0x80)
show('face/submesh-desc', face_p, 0xE0)
# submesh descriptor fields
sd = base + face_p
face_type, mat_idx = struct.unpack_from('<2I', d, sd + 0x24)
strip_c, strip_desc_p, strip_data_p = struct.unpack_from('<3I', d, sd + 0xC4)
print(f'submesh[0]: face_type={face_type} mat_idx={mat_idx} strips={strip_c} '
      f'strip_desc_ptr={hex(strip_desc_p)} strip_data_ptr={hex(strip_data_p)}')
for s in range(min(strip_c, 6)):
    sp = base + strip_desc_p + s * 0x10
    fvc, u, sfc, sdp = struct.unpack_from('<4I', d, sp)
    print(f'  strip[{s}] face_vert_count={fvc} unk={u} face_count={sfc} data_ptr={hex(sdp)}')
if strip_c:
    show('strip data (first strip)', struct.unpack_from('<I', d, base + strip_desc_p + 0xC)[0], 0xA0)
