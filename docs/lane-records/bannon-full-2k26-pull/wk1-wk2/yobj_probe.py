#!/usr/bin/env python3
"""Probe an embedded PS2-era YOBJ section inside a .ymp/.ypc file.

Per xMcacutt/Yukes-YOBJ-Format-Documentation:
  +0x00 'DUMY' (non-.yobj files), +0x04 padding[4]
  +0x08 'YOBJ', +0x0C u32 file-length-minus-POF0
  +0x10 header (0x40 bytes, offsets rebased: doc 0x0 == file +0x10):
    +0x00 u32 Unk, +0x04 POF0 ptr, +0x08 pad[8],
    +0x10 Mesh Count, +0x14 Bone Count, +0x18 Material Count,
    +0x1C Mesh Descriptors Ptr, +0x20 Bone Descriptors Ptr,
    +0x24 Material Names Ptr, +0x28 Object Names Ptr, +0x2C Object Count
All LE (PS2).
"""
import struct, sys

path = sys.argv[1]
off = int(sys.argv[2], 0) if len(sys.argv) > 2 else None
d = open(path, 'rb').read()
if off is None:
    off = d.find(b'DUMY')
    if off < 0:
        off = d.find(b'YOBJ') - 8
print(f'{path} size={len(d)} DUMY@{hex(off)}')
print('pre-header:', d[off:off + 16])
base = off + 0x10  # doc offset 0
unk, pof0, _, _, mesh_c, bone_c, mat_c, mesh_ptr, bone_ptr, matn_ptr, objn_ptr, obj_c = struct.unpack_from('<12I', d, base)
print(f'Unk={unk} POF0ptr={hex(pof0)} MeshCount={mesh_c} BoneCount={bone_c} '
      f'MatCount={mat_c} ObjCount={obj_c}')
print(f'MeshDescPtr={hex(mesh_ptr)} BoneDescPtr={hex(bone_ptr)} '
      f'MatNamesPtr={hex(matn_ptr)} ObjNamesPtr={hex(objn_ptr)}')
print(f'file-len field @+0xC: {struct.unpack_from("<I", d, off + 0xC)[0]} '
      f'(remaining bytes: {len(d) - off})')
# mesh descriptors (0x40 each)
for i in range(min(mesh_c, 12)):
    mo = base + mesh_ptr + i * 0x40
    vals = struct.unpack_from('<8I', d, mo)
    sub_c, hash_ptr, face_ptr, obj_idx = vals[1], vals[2], vals[3], vals[4]
    v_ptr, skin_ptr = vals[6], vals[7]
    face_c, vert_c = struct.unpack_from('<2I', d, mo + 0x24)
    origin = struct.unpack_from('<4f', d, mo + 0x30)
    print(f'  mesh[{i}] sub={sub_c} hashPtr={hex(hash_ptr)} facePtr={hex(face_ptr)} '
          f'objIdx={obj_idx} vertPtr={hex(v_ptr)} skinPtr={hex(skin_ptr)} '
          f'faces={face_c} verts={vert_c} origin={[round(x, 1) for x in origin]}')
# bone descriptors (0x50 each)
for i in range(min(bone_c, 12)):
    bo = base + bone_ptr + i * 0x50
    name = d[bo:bo + 16].split(b'\x00')[0].decode('ascii', 'replace')
    pos = struct.unpack_from('<4f', d, bo + 0x10)
    rot = struct.unpack_from('<3f', d, bo + 0x20)
    parent = struct.unpack_from('<i', d, bo + 0x30)[0]
    gpos = struct.unpack_from('<3f', d, bo + 0x40)
    print(f'  bone[{i}] {name!r} pos={[round(x, 2) for x in pos]} '
          f'rot={[round(x, 2) for x in rot]} parent={parent} '
          f'gpos={[round(x, 2) for x in gpos]}')
# material names
print('  material names:')
for i in range(min(mat_c, 12)):
    mo = base + matn_ptr + i * 0x10
    print('   ', d[mo:mo + 16].split(b'\x00')[0])
print('  object names:')
for i in range(min(obj_c, 12)):
    oo = base + objn_ptr + i * 0x10
    print('   ', d[oo:oo + 16].split(b'\x00')[0])
