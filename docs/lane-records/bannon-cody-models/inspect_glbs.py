#!/usr/bin/env python3
"""Inspect Cody GLBs: meshes, tris, verts, skins, images, materials, height."""
import json, struct, sys, os

def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, version, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f'{path}: bad magic'
    clen, ctype = struct.unpack('<II', data[12:20])
    assert ctype == 0x4E4F534A, f'{path}: bad JSON chunk type'
    return json.loads(data[20:20+clen])

def inspect(path):
    g = load_glb(path)
    meshes = g.get('meshes', [])
    accessors = g.get('accessors', [])
    skins = g.get('skins', [])
    images = g.get('images', [])
    materials = g.get('materials', [])
    animations = g.get('animations', [])
    nodes = g.get('nodes', [])
    tris = 0
    verts = 0
    min_y, max_y = 1e9, -1e9
    min_x, max_x = 1e9, -1e9
    min_z, max_z = 1e9, -1e9
    for m in meshes:
        for prim in m.get('primitives', []):
            pos_idx = prim.get('attributes', {}).get('POSITION')
            if pos_idx is not None:
                acc = accessors[pos_idx]
                verts += acc['count']
                mn, mx = acc.get('min', []), acc.get('max', [])
                if len(mn) == 3:
                    min_x, min_y, min_z = min(min_x, mn[0]), min(min_y, mn[1]), min(min_z, mn[2])
                    max_x, max_y, max_z = max(max_x, mx[0]), max(max_y, mx[1]), max(max_z, mx[2])
            idx = prim.get('indices')
            if idx is not None:
                tris += accessors[idx]['count'] // 3
            elif pos_idx is not None:
                tris += accessors[pos_idx]['count'] // 3
    joints = max([len(s.get('joints', [])) for s in skins], default=0)
    img_types = {}
    for im in images:
        img_types[im.get('mimeType', 'external-uri')] = img_types.get(im.get('mimeType', 'external-uri'), 0) + 1
    height = (max_y - min_y) if max_y > -1e8 else 0
    return {
        'file': os.path.basename(path),
        'size': os.path.getsize(path),
        'meshes': len(meshes),
        'tris': tris,
        'verts': verts,
        'skins': len(skins),
        'joints': joints,
        'nodes': len(nodes),
        'images': len(images),
        'img_types': img_types,
        'materials': len(materials),
        'animations': len(animations),
        'height_m': round(height, 3),
        'bbox': [round(v, 2) for v in (min_x, min_y, min_z, max_x, max_y, max_z)] if max_y > -1e8 else None,
    }

if __name__ == '__main__':
    for path in sys.argv[1:]:
        try:
            r = inspect(path)
            print(f"{r['file']:32s} {r['size']:>8,}B meshes={r['meshes']:>2} tris={r['tris']:>6,} verts={r['verts']:>6,} "
                  f"skins={r['skins']} joints={r['joints']:>3} nodes={r['nodes']:>3} images={r['images']:>2} {r['img_types']} "
                  f"mats={r['materials']:>2} anims={r['animations']} height={r['height_m']}m bbox={r['bbox']}")
        except Exception as e:
            print(f"{path}: ERROR {e}")
