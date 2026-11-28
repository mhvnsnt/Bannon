#!/usr/bin/env python3
"""Parse ALL meshes of a .ymp's embedded YOBJ from the DIP: descriptors,
hashed records, skin-buffer headers/counts, submesh strip counts.
Usage: yobj_all_meshes.py DATA.DIP <relpath-in-dip>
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
base = target_off + dy + 0x10
mesh_c, bone_c, mat_c = struct.unpack_from('<3I', d, base + 0x10)
mesh_ptr, bone_ptr = struct.unpack_from('<2I', d, base + 0x1C)
print(f'{target}: meshes={mesh_c} bones={bone_c} mats={mat_c}')
bone_names = []
for i in range(bone_c):
    bone_names.append(d[base + bone_ptr + i * 0x50: base + bone_ptr + i * 0x50 + 16].split(b'\x00')[0].decode('ascii', 'replace'))
tot_v = tot_w = 0
for mi in range(mesh_c):
    md = base + mesh_ptr + mi * 0x40
    unk, sub, hash_p, face_p, obj_i, unk2, vert_p, skin_p, unk3, faces, verts = struct.unpack_from('<11I', d, md)
    origin = struct.unpack_from('<4f', d, md + 0x30)
    # hashed records (0x20 each, one per submesh)
    hashed = []
    for s in range(sub):
        rec = struct.unpack_from('<8I', d, base + hash_p + s * 0x20)
        hashed.append(rec)
    # skin buffers: walk from skin_p to face_p
    skins = []
    p = skin_p
    while p < face_p:
        b0, b1, cnt, cmd = d[base + p + 0xC: base + p + 0x10]
        skins.append((b0, b1, cnt, cmd))
        p += 0x10 + cnt * 0x10
    skin_ok = (p == face_p)
    wtot = sum(s[2] for s in skins)
    tot_v += verts
    tot_w += wtot
    # submesh strip counts
    subs = []
    for s in range(sub):
        sd = base + face_p + s * 0xD0
        ft, mat_i = struct.unpack_from('<2I', d, sd + 0x24)
        sc = struct.unpack_from('<I', d, sd + 0xC4)[0]
        subs.append((mat_i, sc))
    print(f'm{mi:02d} v={verts:3d} f={faces:3d} sub={sub} org=({origin[0]:6.1f},{origin[1]:6.1f},{origin[2]:6.1f}) '
          f'skin={[(hex(b0), bone_names[b1] if b1 < len(bone_names) else b1, c) for b0, b1, c, _ in skins]} wtot={wtot} '
          f'skin_ok={skin_ok} subs(mat,strips)={subs}')
    for s, rec in enumerate(hashed):
        a, bb, c, dd, e, ff, g, h = rec
        print(f'     hash[{s}]: A={a}({bone_names[a] if a < len(bone_names) else "?"}) B={bb} C={hex(c)} D={hex(dd)} E={e} F={ff} G={g} H={h}')
print(f'TOTAL verts={tot_v} weights={tot_w}')
