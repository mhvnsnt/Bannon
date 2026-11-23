#!/usr/bin/env python3
"""strip_vector.py — remove all skin weights on the STATIC 'vector' bone
(joint 0) from a flipped 2K26 GLB.

Root cause (measured 2026-11-21): Cody Rhodes' M_Shoes carries 2,192 verts
weighted to 'vector' (a static root bone — a 2K26 converter artifact).
The universal transfer copies those weights onto the target's foot verts,
so the feet would stay frozen at the origin while the legs move (2.1 m
stretch). Fix:
  - verts with other joints: drop 'vector', renormalize the row to 1.0.
  - verts with ONLY 'vector': reassign weight 1.0 to the nearest
    deformable joint head (excludes vector/root/camera/IK-target joints).

Usage: strip_vector.py <in.glb> <out.glb>
"""
import json
import struct
import sys

import numpy as np

EXCLUDE = {'vector', 'J_Root', 'J_Dock', 'J_Opponent', 'J_Cam_Offset',
           'J_Cam1', 'J_Cam1_fov', 'J_Cam2', 'J_Cam2_fov',
           'J_FootIK_L', 'J_FootIK_R'}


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


def write_glb(path, js, blob):
    jb = json.dumps(js, separators=(',', ':')).encode('utf-8')
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    blob = bytes(blob) + b'\x00' * ((4 - len(blob) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(blob)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(blob), 0x004E4942))
        f.write(blob)


def acc_info(js, ai):
    a = js['accessors'][ai]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    stride = bv.get('byteStride')
    return a, off, stride


def acc_arr(js, blob, ai):
    a, off, stride = acc_info(js, ai)
    n = a['count']
    comps = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[a['type']]
    dt = {5120: '<i1', 5121: 'u1', 5122: '<i2', 5123: '<u2',
          5125: '<u4', 5126: '<f4'}[a['componentType']]
    esz = np.dtype(dt).itemsize
    if stride is None or stride == comps * esz:
        return np.frombuffer(blob, dtype=dt, count=n * comps,
                             offset=off).reshape(n, comps).copy()
    raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                        offset=off).reshape(n, stride)
    return raw[:, :comps * esz].copy().view(dt).reshape(n, comps)


def write_acc(blob, js, ai, arr):
    a, off, stride = acc_info(js, ai)
    n = a['count']
    comps = arr.shape[1]
    esz = arr.dtype.itemsize
    if stride is None or stride == comps * esz:
        blob[off:off + n * comps * esz] = arr.tobytes()
    else:
        raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                            offset=off).reshape(n, stride).copy()
        raw[:, :comps * esz] = arr.view(np.uint8).reshape(n, comps * esz)
        blob[off:off + n * stride] = raw.tobytes()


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
    src, dst = sys.argv[1], sys.argv[2]
    js, blob = read_glb(src)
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
    vi = names.index('vector')
    jpos = np.array([world(j)[:3, 3] for j in joints])
    ok = np.array([nm not in EXCLUDE for nm in names])
    print(f'{src}: vector idx={vi}, {len(joints)} joints, '
          f'{int(ok.sum())} deformable')
    blob = bytearray(blob)
    n_stripped = n_reassigned = 0
    for m in js.get('meshes', []):
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at:
                continue
            P = acc_arr(js, blob, at['POSITION']).astype(np.float64)
            J = acc_arr(js, blob, at['JOINTS_0'])
            W = acc_arr(js, blob, at['WEIGHTS_0']).astype(np.float64)
            has_vec = (J == vi) & (W > 0)
            rows = has_vec.any(1)
            if not rows.any():
                continue
            # only-vector rows: all weight is on 'vector'
            w_vec = np.where(has_vec, W, 0.0).sum(1)
            w_other = W.sum(1) - w_vec
            only = rows & (w_other < 1e-6)
            mixed = rows & ~only
            # mixed rows: zero the vector slot(s), renormalize
            W[mixed] = np.where(has_vec[mixed], 0.0, W[mixed])
            s = W[mixed].sum(1, keepdims=True)
            W[mixed] = W[mixed] / np.maximum(s, 1e-9)
            n_stripped += int(mixed.sum())
            # only-vector rows: nearest deformable joint, weight 1.0
            if only.any():
                idx = np.where(only)[0]
                d = np.linalg.norm(
                    P[idx][:, None, :] - jpos[None, :, :], axis=2)
                d[:, ~ok] = np.inf
                nearest = d.argmin(1)
                J[idx] = 0
                W[idx] = 0.0
                J[idx, 0] = nearest
                W[idx, 0] = 1.0
                n_reassigned += int(only.sum())
                import collections
                print(f"  {m.get('name')}: reassigned {int(only.sum())} "
                      f"only-vector verts to "
                      f"{collections.Counter(names[j] for j in nearest).most_common(5)}")
            write_acc(blob, js, at['JOINTS_0'], J)
            write_acc(blob, js, at['WEIGHTS_0'],
                      W.astype(np.float32))
            # verify row sums
            rs = W.sum(1)
            assert rs.min() > 0.999 and rs.max() < 1.001, \
                f"row sums out of range on {m.get('name')}: [{rs.min()}, {rs.max()}]"
    print(f'stripped (renormalized): {n_stripped}, '
          f'reassigned (only-vector): {n_reassigned}')
    write_glb(dst, js, blob)
    print(f'wrote {dst}')


if __name__ == '__main__':
    main()
