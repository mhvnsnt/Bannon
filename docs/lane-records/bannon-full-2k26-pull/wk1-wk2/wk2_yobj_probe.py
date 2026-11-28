#!/usr/bin/env python3
"""Probe a WK2 .mdl's embedded YOBJ mesh/strip layout vs WK1.

Dumps: header counts, per-mesh descriptor fields, first submesh strip
entries (vi range vs vert count) — to find why the WK1 converter's
strip expansion hits an out-of-range vertex index on WK2 files.
Usage: wk2_yobj_probe.py DATA.DIP <relpath-in-dip> [max_meshes]
"""
import struct, sys
sys.path.insert(0, '.')
from yobj_ps2 import YOBJ, find_ymp

dip_path, target = sys.argv[1], sys.argv[2]
max_meshes = int(sys.argv[3]) if len(sys.argv) > 3 else 4
with open(dip_path, 'rb') as f:
    d = f.read()
off, size = find_ymp(d, target)
blob = d[off:off + size]
dy = blob.find(b'DUMY')
print(f'{target}: DIP off {off:#x} size {size} DUMY @{dy:#x}')
base = off + dy + 0x10
yobj = YOBJ(d, base)
print(f'meshes={yobj.mesh_c} bones={yobj.bone_c} mats={yobj.mat_c} '
      f'objs={yobj.obj_names}')
print(f'mat names: {yobj.mat_names[:8]}')
print(f'bone[0..3]: {[b["name"] for b in yobj.bones[:4]]}')
for mi in range(min(max_meshes, yobj.mesh_c)):
    md = yobj.mesh_desc(mi)
    print(f'-- mesh {mi}: sub={md["sub"]} hash={md["hash_ptr"]:#x} '
          f'face={md["face_ptr"]:#x} obj={md["obj"]} vert={md["vert_ptr"]:#x} '
          f'skin={md["skin_ptr"]:#x} skin_vecs={md["skin_vecs"]} '
          f'verts={md["verts"]} origin={tuple(round(v,1) for v in md["origin"][:3])}')
    # first submesh, first strip, first entries
    sd = base + md['face_ptr']
    mat_idx = struct.unpack_from('<I', d, sd + 0x28)[0]
    strip_c = struct.unpack_from('<I', d, sd + 0xC4)[0]
    strip_desc_p = struct.unpack_from('<I', d, sd + 0xC8)[0]
    print(f'   sub0: mat={mat_idx} strips={strip_c} desc={strip_desc_p:#x}')
    for k in range(min(3, strip_c)):
        sp = base + strip_desc_p + k * 0x10
        fvc, _u, nent, dp = struct.unpack_from('<4I', d, sp)
        vis = []
        for e in range(min(nent, 8)):
            vi = struct.unpack_from('<I', d, base + dp + e * 0x20 + 0xC)[0]
            vis.append(vi)
        print(f'   strip {k}: fvc={fvc} nent={nent} dp={dp:#x} '
              f'first vis={vis} (verts={md["verts"]})')
