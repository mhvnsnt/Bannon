#!/usr/bin/env python3
"""Measure 2K26 arena GLBs: per-mesh + whole-file bounding boxes in local
space, node transforms (to see whether the .mcd node tree / placement
survived conversion), skins, materials.

Usage: python3 measure_glbs.py <dir...> > measure_out.txt
"""
import json, struct, sys, os, math

def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, path
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    return j

def mat4_from_node(n):
    # returns 4x4 row-major list
    if 'matrix' in n:
        m = n['matrix']  # column-major in glTF
        return [[m[0], m[4], m[8], m[12]],
                [m[1], m[5], m[9], m[13]],
                [m[2], m[6], m[10], m[14]],
                [m[3], m[7], m[11], m[15]]]
    t = n.get('translation', [0, 0, 0])
    r = n.get('rotation', [0, 0, 0, 1])
    s = n.get('scale', [1, 1, 1])
    x, y, z, w = r
    # quat -> rotation matrix
    xx, yy, zz = x*x, y*y, z*z
    xy, xz, yz = x*y, x*z, y*z
    wx, wy, wz = w*x, w*y, w*z
    R = [[1-2*(yy+zz), 2*(xy-wz), 2*(xz+wy)],
         [2*(xy+wz), 1-2*(xx+zz), 2*(yz-wx)],
         [2*(xz-wy), 2*(yz+wx), 1-2*(xx+yy)]]
    return [[R[0][0]*s[0], R[0][1]*s[1], R[0][2]*s[2], t[0]],
            [R[1][0]*s[0], R[1][1]*s[1], R[1][2]*s[2], t[1]],
            [R[2][0]*s[0], R[2][1]*s[1], R[2][2]*s[2], t[2]],
            [0, 0, 0, 1]]

def mat_mul(a, b):
    return [[sum(a[i][k]*b[k][j] for k in range(4)) for j in range(4)] for i in range(4)]

def xform_point(m, p):
    return [m[0][0]*p[0]+m[0][1]*p[1]+m[0][2]*p[2]+m[0][3],
            m[1][0]*p[0]+m[1][1]*p[1]+m[1][2]*p[2]+m[1][3],
            m[2][0]*p[0]+m[2][1]*p[1]+m[2][2]*p[2]+m[2][3]]

def measure(path):
    j = load_glb(path)
    nodes = j.get('nodes', [])
    meshes = j.get('meshes', [])
    accessors = j.get('accessors', [])
    scenes = j.get('scenes', [])
    roots = scenes[0]['nodes'] if scenes else []
    # world matrix per node (DFS from roots)
    world = {}
    def walk(idx, parent_m):
        m = mat_mul(parent_m, mat4_from_node(nodes[idx]))
        world[idx] = m
        for c in nodes[idx].get('children', []):
            walk(c, m)
    ident = [[1,0,0,0],[0,1,0,0],[0,0,1,0],[0,0,0,1]]
    for r in roots:
        walk(r, ident)
    # nodes not reachable from scene roots (e.g. skin joints) get identity-ish
    nonident = []
    for i, n in enumerate(nodes):
        t = n.get('translation', [0,0,0])
        r = n.get('rotation', [0,0,0,1])
        s = n.get('scale', [1,1,1])
        if any(abs(v) > 1e-9 for v in t) or r != [0,0,0,1] or s != [1,1,1] or 'matrix' in n:
            nonident.append((i, n.get('name', ''), t, r, s))
    out = {'file': os.path.basename(path), 'meshes': [], 'bbox': None,
           'nodes': len(nodes), 'nonident_nodes': nonident,
           'skins': len(j.get('skins', [])),
           'materials': [m.get('name') for m in j.get('materials', [])],
           'images': len(j.get('images', []))}
    gmin = [1e9]*3; gmax = [-1e9]*3
    for ni, n in enumerate(nodes):
        if 'mesh' not in n:
            continue
        m = world.get(ni, ident)
        mesh = meshes[n['mesh']]
        for prim in mesh['primitives']:
            pos_idx = prim['attributes']['POSITION']
            acc = accessors[pos_idx]
            mn, mx = acc['min'], acc['max']
            corners = [[mn[0],mn[1],mn[2]],[mn[0],mn[1],mx[2]],[mn[0],mx[1],mn[2]],[mn[0],mx[1],mx[2]],
                       [mx[0],mn[1],mn[2]],[mx[0],mn[1],mx[2]],[mx[0],mx[1],mn[2]],[mx[0],mx[1],mx[2]]]
            wc = [xform_point(m, c) for c in corners]
            pmin = [min(c[i] for c in wc) for i in range(3)]
            pmax = [max(c[i] for c in wc) for i in range(3)]
            out['meshes'].append({'node': n.get('name', ''), 'mesh': mesh.get('name', ''),
                                  'min': [round(v,4) for v in pmin],
                                  'max': [round(v,4) for v in pmax]})
            for i in range(3):
                gmin[i] = min(gmin[i], pmin[i]); gmax[i] = max(gmax[i], pmax[i])
    if gmin[0] < 1e8:
        out['bbox'] = {'min': [round(v,4) for v in gmin], 'max': [round(v,4) for v in gmax],
                       'center': [round((gmin[i]+gmax[i])/2,4) for i in range(3)],
                       'size': [round(gmax[i]-gmin[i],4) for i in range(3)]}
    return out

if __name__ == '__main__':
    results = []
    for d in sys.argv[1:]:
        for f in sorted(os.listdir(d)):
            if f.endswith('.glb'):
                try:
                    results.append(measure(os.path.join(d, f)))
                except Exception as e:
                    results.append({'file': f, 'error': str(e)})
    print(json.dumps(results, indent=1))
