#!/usr/bin/env python3
"""audit_weights.py — check transferred skin weights on a flipped 2K26 GLB:
for each vertex, distance from the vertex to its DOMINANT joint's head.
A correct rig has the dominant joint near the vertex (limb radius +
segment length). Flags verts whose dominant joint is far away (wrong
body part) and any weights on the static 'vector' bone.

Usage: audit_weights.py <glb> [threshold_m]
"""
import json
import struct
import sys

import numpy as np


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    jlen, jtype = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_arr(js, blob, ai):
    a = js['accessors'][ai]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    stride = bv.get('byteStride')
    n = a['count']
    ct = a['componentType']
    typ = a['type']
    comps = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[typ]
    dt = {5120: '<i1', 5121: 'u1', 5122: '<i2', 5123: '<u2',
          5125: '<u4', 5126: '<f4'}[ct]
    esz = np.dtype(dt).itemsize
    if stride is None or stride == comps * esz:
        return np.frombuffer(blob, dtype=dt, count=n * comps,
                             offset=off).reshape(n, comps)
    raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                        offset=off).reshape(n, stride)
    return raw[:, :comps * esz].copy().view(dt).reshape(n, comps)


def node_mat(n):
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=float).reshape(4, 4).T
    M = np.eye(4)
    t = n.get('translation', [0, 0, 0])
    r = n.get('rotation', [0, 0, 0, 1])
    s = n.get('scale', [1, 1, 1])
    x, y, z, w = r
    R = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    M[:3, :3] = R * np.array(s)
    M[:3, 3] = t
    return M


def main():
    path = sys.argv[1]
    thresh = float(sys.argv[2]) if len(sys.argv) > 2 else 0.35
    js, blob = read_glb(path)
    nodes = js['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i

    def world(i):
        M = np.eye(4)
        chain = []
        while i is not None:
            chain.append(i)
            i = parent.get(i)
        for j in reversed(chain):
            M = M @ node_mat(nodes[j])
        return M

    skin = js['skins'][0]
    joints = skin['joints']
    names = [nodes[j].get('name') for j in joints]
    jpos = np.array([world(j)[:3, 3] for j in joints])
    print(f'{path}: {len(joints)} joints, '
          f"vector idx={names.index('vector') if 'vector' in names else None}")
    all_d = []
    all_dom = []
    all_pos = []
    vec_verts = 0
    for m in js.get('meshes', []):
        for p in m['primitives']:
            at = p['attributes']
            P = acc_arr(js, blob, at['POSITION']).astype(np.float64)
            J = acc_arr(js, blob, at['JOINTS_0']).astype(np.int64)
            W = acc_arr(js, blob, at['WEIGHTS_0']).astype(np.float64)
            dom = J[np.arange(len(J)), W.argmax(1)]
            d = np.linalg.norm(P - jpos[dom], axis=1)
            all_d.append(d)
            all_dom.append(dom)
            all_pos.append(P)
            if 'vector' in names:
                vi = names.index('vector')
                vec_verts += int(((J == vi) & (W > 0)).any(1).sum())
    D = np.concatenate(all_d)
    DOM = np.concatenate(all_dom)
    P = np.concatenate(all_pos)
    print(f'verts={len(D)} dominant-joint distance: median={np.median(D) * 1000:.0f}mm '
          f'p90={np.percentile(D, 90) * 1000:.0f}mm p99={np.percentile(D, 99) * 1000:.0f}mm '
          f'max={D.max() * 1000:.0f}mm')
    print(f'verts > {thresh * 1000:.0f}mm from dominant joint: '
          f'{int((D > thresh).sum())} ({100 * (D > thresh).mean():.1f}%)')
    print(f"verts weighted to 'vector': {vec_verts}")
    # worst offenders
    idx = np.argsort(D)[::-1][:20]
    print('worst 20 (dist mm, vertex pos, dominant joint):')
    for i in idx:
        print(f'  {D[i] * 1000:6.0f}  pos={P[i].round(2)} joint={names[DOM[i]]}')
    # per-joint dominant counts (top 15)
    import collections
    cnt = collections.Counter(DOM.tolist())
    print('top dominant joints:')
    for j, c in cnt.most_common(15):
        print(f'  {names[j]}: {c}')


if __name__ == '__main__':
    main()
