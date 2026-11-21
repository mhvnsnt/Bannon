#!/usr/bin/env python3
"""Measure AABB of GLB files (pure stdlib). Walks node hierarchy, applies
node world transforms to POSITION accessor min/max corners, unions all."""
import struct, json, sys, os, math

def mat_mult(a, b):
    # 4x4 column-major lists (16 floats)
    out = [0.0]*16
    for c in range(4):
        for r in range(4):
            out[c*4+r] = sum(a[k*4+r]*b[c*4+k] for k in range(4))
    return out

def trs_matrix(node):
    if 'matrix' in node:
        return list(node['matrix'])
    t = node.get('translation', [0,0,0])
    r = node.get('rotation', [0,0,0,1])  # x,y,z,w
    s = node.get('scale', [1,1,1])
    x,y,z,w = r
    m = [0.0]*16
    m[0] = 1-2*(y*y+z*z); m[1] = 2*(x*y+z*w);     m[2] = 2*(x*z-y*w);     m[3] = 0
    m[4] = 2*(x*y-z*w);   m[5] = 1-2*(x*x+z*z);   m[6] = 2*(y*z+x*w);     m[7] = 0
    m[8] = 2*(x*z+y*w);   m[9] = 2*(y*z-x*w);     m[10]= 1-2*(x*x+y*y);   m[11]= 0
    m[12]= t[0];          m[13]= t[1];            m[14]= t[2];           m[15]= 1
    # apply scale: M = T * R * S
    sm = [s[0],0,0,0, 0,s[1],0,0, 0,0,s[2],0, 0,0,0,1]
    return mat_mult(m, sm)

def xform_point(m, p):
    x,y,z = p
    return (m[0]*x+m[4]*y+m[8]*z+m[12],
            m[1]*x+m[5]*y+m[9]*z+m[13],
            m[2]*x+m[6]*y+m[10]*z+m[14])

def measure_glb(path):
    with open(path,'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack_from('<III', data, 0)
    assert magic == 0x46546C67, path
    off = 12
    js = None
    while off < len(data):
        clen, ctype = struct.unpack_from('<II', data, off)
        chunk = data[off+8:off+8+clen]
        if ctype == 0x4E4F534A:
            js = json.loads(chunk)
        off += 8 + clen
    nodes = js.get('nodes', [])
    meshes = js.get('meshes', [])
    accessors = js.get('accessors', [])
    scenes = js.get('scenes', [])
    # node world matrices
    world = {}
    def walk(idx, parent):
        node = nodes[idx]
        m = trs_matrix(node)
        wm = mat_mult(parent, m) if parent else m
        world[idx] = wm
        for c in node.get('children', []):
            walk(c, wm)
    roots = []
    for s in scenes:
        roots += s.get('nodes', [])
    if not roots:
        # nodes with no parent
        childset = set()
        for n in nodes:
            childset.update(n.get('children', []))
        roots = [i for i in range(len(nodes)) if i not in childset]
    ident = [1,0,0,0, 0,1,0,0, 0,0,1,0, 0,0,0,1]
    for r in roots:
        walk(r, ident)
    mn = [float('inf')]*3
    mx = [float('-inf')]*3
    nprim = 0
    for ni, node in enumerate(nodes):
        if 'mesh' not in node:
            continue
        wm = world.get(ni, ident)
        mesh = meshes[node['mesh']]
        for prim in mesh.get('primitives', []):
            pa = prim['attributes'].get('POSITION')
            if pa is None:
                continue
            acc = accessors[pa]
            if 'min' not in acc or 'max' not in acc:
                continue
            nprim += 1
            lo, hi = acc['min'], acc['max']
            for cx in (lo[0], hi[0]):
                for cy in (lo[1], hi[1]):
                    for cz in (lo[2], hi[2]):
                        p = xform_point(wm, (cx, cy, cz))
                        for i in range(3):
                            mn[i] = min(mn[i], p[i])
                            mx[i] = max(mx[i], p[i])
    if nprim == 0:
        return None
    return {'min': mn, 'max': mx,
            'size': [mx[i]-mn[i] for i in range(3)],
            'center': [(mn[i]+mx[i])/2 for i in range(3)],
            'prims': nprim, 'nodes': len(nodes)}

if __name__ == '__main__':
    import glob
    root = sys.argv[1]
    files = sorted(glob.glob(os.path.join(root, '**', '*.glb'), recursive=True))
    out = {}
    for f in files:
        try:
            r = measure_glb(f)
        except Exception as e:
            print(f"ERR {f}: {e}", file=sys.stderr)
            continue
        rel = os.path.relpath(f, root)
        out[rel] = r
        if r:
            s = r['size']
            print(f"{rel:60s} X={s[0]:7.3f} Y={s[1]:7.3f} Z={s[2]:7.3f}  ymin={r['min'][1]:7.3f} ymax={r['max'][1]:7.3f}")
        else:
            print(f"{rel:60s} NO POSITION DATA")
    json.dump(out, open(sys.argv[2], 'w'), indent=1)
