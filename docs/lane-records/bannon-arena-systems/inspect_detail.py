#!/usr/bin/env python3
"""Detailed read-only GLB inspector: per-mesh verts/tris/bbox/material + skins.

Reads only the JSON chunk (+ accessor min/max already stored in it). No
extraction, no modification, no execution of repo content.
Usage: python3 inspect_detail.py <glb> [glb ...]
"""
import json, struct, sys

def load_json(path):
    with open(path, 'rb') as f:
        hdr = f.read(12)
        magic, ver, length = struct.unpack('<III', hdr)
        assert magic == 0x46546C67, path
        clen, ctype = struct.unpack('<II', f.read(8))
        raw = f.read(clen)
        return json.loads(raw.decode('utf-8'))

def inspect(path):
    g = load_json(path)
    accs = g.get('accessors', [])
    mats = g.get('materials', [])
    meshes = g.get('meshes', [])
    skins = g.get('skins', [])
    nodes = g.get('nodes', [])
    print(f'== {path.split("/")[-1]} ==')
    print(f'  meshes={len(meshes)} materials={len(mats)} skins={len(skins)} nodes={len(nodes)}')
    tot_v = tot_t = 0
    for mi, m in enumerate(meshes):
        for pi, prim in enumerate(m.get('primitives', [])):
            pa = accs[prim['attributes']['POSITION']]
            nv = pa['count']
            nt = None
            if 'indices' in prim:
                ia = accs[prim['indices']]
                nt = ia['count'] // 3
            else:
                nt = nv // 3
            tot_v += nv; tot_t += nt
            mn, mx = pa.get('min'), pa.get('max')
            mat = ''
            if 'material' in prim:
                mm = mats[prim['material']]
                mat = f" mat={mm.get('name','?')}"
                # note emissive + texture presence
                pbr = mm.get('pbrMetallicRoughness', {})
                if 'baseColorTexture' in pbr: mat += ' [tex]'
                if mm.get('emissiveFactor', [0,0,0]) != [0,0,0]: mat += f" emissive={mm.get('emissiveFactor')}"
            bb = ''
            if mn and mx:
                bb = (f" bbox x[{mn[0]:.3f},{mx[0]:.3f}] y[{mn[1]:.3f},{mx[1]:.3f}] "
                      f"z[{mn[2]:.3f},{mx[2]:.3f}] size=({mx[0]-mn[0]:.3f},{mx[1]-mn[1]:.3f},{mx[2]-mn[2]:.3f})")
            print(f'  [{mi}.{pi}] {m.get("name","?")}{mat} verts={nv} tris={nt}{bb}')
    print(f'  TOTAL verts={tot_v} tris={tot_t}')
    for si, s in enumerate(skins):
        jn = [nodes[j].get('name','?') for j in s.get('joints', [])]
        print(f'  skin[{si}] joints={len(jn)}: {jn}')
    # node transforms for root-level nodes (placement info)
    for ni, n in enumerate(nodes):
        if 'mesh' in n:
            t = n.get('translation'); r = n.get('rotation'); sc = n.get('scale')
            extra = ''
            if t: extra += f' t={t}'
            if r: extra += f' r={r}'
            if sc: extra += f' s={sc}'
            if extra:
                print(f'  node[{ni}] {n.get("name","?")} mesh={n["mesh"]}{extra}')
    print()

if __name__ == '__main__':
    for p in sys.argv[1:]:
        try:
            inspect(p)
        except Exception as e:
            print(f'!! {p}: {e}')
