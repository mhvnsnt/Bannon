#!/usr/bin/env python3
"""strip_vector_weights.py — remove dead `vector` weights from a rigged GLB.

REPO COPY (bone-twist lane, 2026-11-22): identical logic to the idle/
perfect-rigs lane's tool (~/workspace/bannon-idle-rig-fix/tools/
strip_vector_weights.py), landed here as the permanent repair tool for
GLBs converted before the converter learned to strip `vector` weight
itself (mcd2glb.py). New conversions never need this; run it on
pre-fix GLBs that cannot be re-converted from source.

THE DEFECT (found by the posed render: the boot crumples on knee flex):
`vector` is skin joint 0 in every 2K26 GLB — a STATIC, childless bone at
the origin, parented to the scene root, NOT part of the J_Root skeleton.
No clip drives it; no engine animates it. But the source .mcd puts most
of the SHOE skin on it (Cody's M_Shoes: 76.7% of all shoe weight,
89.7% of shoe verts — the skinning DIAGNOSIS's open "M_Shoes anomaly").
Verts weighted to a static bone stay at rest while the foot moves, so
the shoe splits and crumples on every flex. The nearest-surface transfer
copied the defect into Sting (53.3% of shoe weight on `vector`).

THE FIX: strip the `vector` weight from every vertex and redistribute it
PROPORTIONALLY to the vertex's other joints (same principle as the PR #264
parent-redistribution for top-4 truncation). Verts with ONLY vector weight
(17 in Sting's M_Shoes) get full weight on the nearest foot joint
(J_Foot_L/R, J_Toe_L/R by 3D distance). Weight sums stay exactly 1.0.
The vacated slot keeps its joint index with weight 0 (zero-weight
influences contribute nothing; V5/V9 count weight>0 only).

Rewrites JOINTS_0/WEIGHTS_0 accessor bytes IN PLACE (same sizes, same
offsets) — everything else in the GLB is byte-identical.

Usage: python3 strip_vector_weights.py <in.glb> <out.glb>
Prints a per-mesh report. Exit 1 if any vertex ends with a bad weight sum.
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}
FOOT_JOINTS = ['J_Foot_L', 'J_Foot_R', 'J_Toe_L', 'J_Toe_R']


def quat_to_R(x, y, z, w):
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def trs_matrix(node):
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
    R = quat_to_R(*node.get('rotation', [0, 0, 0, 1]))
    s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def joint_worlds(js):
    nodes = js['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    W = {}
    for i in range(len(nodes)):
        chain = []
        cur = i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        M = np.eye(4)
        for c in reversed(chain):
            M = M @ trs_matrix(nodes[c])
        W[i] = M
    return W


def main():
    src, dst = sys.argv[1], sys.argv[2]
    raw = bytearray(open(src, 'rb').read())
    magic, ver, length = struct.unpack('<III', raw[:12])
    assert magic == GLB_MAGIC
    jlen, jtype = struct.unpack('<II', raw[12:20])
    js = json.loads(bytes(raw[20:20 + jlen]))
    off = 20 + jlen
    blen, btype = struct.unpack('<II', raw[off:off + 8])
    bin_off = off + 8
    blob = bytes(raw[bin_off:bin_off + blen])

    joints = js['skins'][0]['joints']
    names = [js['nodes'][j].get('name') for j in joints]
    vi = names.index('vector')
    W = joint_worlds(js)
    foot_pos = {}
    for fj in FOOT_JOINTS:
        if fj in names:
            foot_pos[names.index(fj)] = W[joints[names.index(fj)]][:3, 3]
    foot_idx = np.array(list(foot_pos.keys()))
    foot_xyz = np.stack([foot_pos[k] for k in foot_idx])

    def acc_off_len(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        return o, bv['byteLength']

    def acc_data(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        dt = _COMP_DTYPES[a['componentType']]
        n = a['count'] * _COMP_N[a['type']]
        return np.frombuffer(blob, dtype=dt, count=n, offset=o).reshape(
            -1, _COMP_N[a['type']]).copy()

    total_stripped = 0
    total_only = 0
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                continue
            J = acc_data(at['JOINTS_0']).astype(np.int64)
            Wacc = js['accessors'][at['WEIGHTS_0']]
            Wd = acc_data(at['WEIGHTS_0']).astype(np.float64)
            normalized_u8 = Wacc['componentType'] == 5121
            if normalized_u8:
                Wd = Wd / 255.0
            is_vec = (J == vi) & (Wd > 0)
            vec_w = np.where(is_vec, Wd, 0.0).sum(1)
            n_aff = int((vec_w > 0).sum())
            if n_aff == 0:
                continue
            other_w = Wd.copy()
            other_w[is_vec] = 0.0
            other_sum = other_w.sum(1)
            only = (vec_w > 0) & (other_sum <= 1e-9)
            n_only = int(only.sum())
            # proportional redistribution for verts with other joints
            has_other = (vec_w > 0) & ~only
            scale = np.ones(len(J))
            scale[has_other] = 1.0 / other_sum[has_other]
            new_W = other_w * scale[:, None]
            # vector-only verts: full weight on the nearest foot joint
            if n_only:
                pos = acc_data(at['POSITION']).astype(np.float64)
                pv = pos[only]
                d = np.linalg.norm(pv[:, None, :] - foot_xyz[None, :, :], axis=2)
                nearest = foot_idx[np.argmin(d, axis=1)]
                rows = np.where(only)[0]
                for r, fj in zip(rows, nearest):
                    J[r] = [fj, fj, fj, fj]
                    new_W[r] = [1.0, 0.0, 0.0, 0.0]
            # (vector slots are already 0 in new_W: other_w zeroed them
            # before scaling; the vector-only rows were fully overwritten.)
            # safety: renormalize any float drift
            s = new_W.sum(1)
            bad = (s < 0.99) | (s > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad sums after strip')
                sys.exit(1)
            new_W = new_W / s[:, None]
            # write back in place (same dtype/layout as source)
            j_off, _ = acc_off_len(at['JOINTS_0'])
            w_off, _ = acc_off_len(at['WEIGHTS_0'])
            raw[bin_off + j_off:bin_off + j_off + J.size] = J.astype(np.uint8).tobytes()
            if normalized_u8:
                raw[bin_off + w_off:bin_off + w_off + new_W.size] = (
                    np.round(new_W * 255).astype(np.uint8).tobytes())
            else:
                raw[bin_off + w_off:bin_off + w_off + new_W.size * 4] = (
                    new_W.astype(np.float32).tobytes())
            total_stripped += n_aff
            total_only += n_only
            print(f'  {m.get("name"):20s} stripped {n_aff:5d} verts '
                  f'(vector-only {n_only}), max vec_w was {vec_w.max():.3f}')
    open(dst, 'wb').write(bytes(raw))
    print(f'stripped {total_stripped} verts ({total_only} vector-only) -> {dst}')


if __name__ == '__main__':
    main()
