#!/usr/bin/env python3
"""Characterize the 6 GLBs to pull: rigged? (skins), nodes, meshes, animations,
and what makes the CDN variant different from the rigged one."""
import json, struct

DL = '/home/hatch/workspace/bannon-wh-pullover/dl'

def glb_json(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, version, total = struct.unpack_from('<III', data, 0)
    clen, ctype = struct.unpack_from('<II', data, 12)
    return json.loads(data[20:20+clen]), len(data), total

FILES = [
    ('WH cain a1 rigged-CDN (PULL)', 'wh/cain_a1_rigged_cdn.glb'),
    ('WH cain a1 unrigged (PULL)', 'wh/cain_a1_unrigged.glb'),
    ('WH cain a1 rigged (SKIP ref)', 'wh/cain_a1_rigged.glb'),
    ('WH vain a1 unrigged (PULL)', 'wh/vain_a1_unrigged.glb'),
    ('WH vain a2 unrigged (PULL)', 'wh/vain_a2_unrigged.glb'),
    ('WH vain a3 unrigged (PULL)', 'wh/vain_a3_unrigged.glb'),
    ('WH vain a4 unrigged (PULL)', 'wh/vain_a4_unrigged.glb'),
    ('WH vain a1 rigged (SKIP ref)', 'wh/vain_a1_rigged.glb'),
]

for name, rel in FILES:
    j, disk, header = glb_json(f'{DL}/{rel}')
    skins = j.get('skins', [])
    print(f'{name}:')
    print(f'  disk {disk} B, header {header} B, trailing={disk-header}')
    print(f'  nodes={len(j.get("nodes", []))} meshes={len(j.get("meshes", []))} '
          f'skins={len(skins)} animations={len(j.get("animations", []))} '
          f'materials={len(j.get("materials", []))} textures={len(j.get("textures", []))} '
          f'images={len(j.get("images", []))}')
    print(f'  generator: {j.get("asset", {}).get("generator", "?")}')
    if skins:
        print(f'  skin joints: {len(skins[0].get("joints", []))}, skeleton: {skins[0].get("skeleton")}')
    print()
