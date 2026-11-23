#!/usr/bin/env python3
"""strip_vector_weights_8inf.py — vector-strip for multi-influence GLBs.

The repo strip_vector_weights.py handles JOINTS_0/WEIGHTS_0 only. The
2k19 .pac Edge coat GLBs carry EIGHT influences (JOINTS_0 + JOINTS_1),
and 2K25/2K26 .mcd conversions carry up to SIXTEEN (JOINTS_0..3):
WEIGHTS_0 alone sums to <1.0 on most verts of the gear meshes, so the
4-influence tool aborts with "bad sums after strip" — and its
J.astype(np.uint8) write-back would corrupt the uint16 JOINTS accessors
(780 joints) even if it got that far.

(The filename says 8inf for history — the tool now handles ANY number
of influence sets present, JOINTS_0..JOINTS_3 and beyond.)

This variant:
- strips `vector` weight from EVERY joint set and redistributes it
  proportionally across ALL other influences in all sets (scale
  1/(1-v_total) per vertex, so the total still sums to exactly 1.0);
- vector-only verts (no weight anywhere else) get full weight on the
  nearest foot joint (J_Foot_L/R, J_Toe_L/R; falls back to the nearest
  joint in the skeleton by world position);
- validates TOTAL (all sets) sums == 1.0 after the strip;
- preserves accessor dtypes on write-back (uint8/uint16 JOINTS, float32
  or normalized-u8 WEIGHTS).

Rewrites skin accessor bytes IN PLACE — everything else byte-identical.

Usage: python3 strip_vector_weights_8inf.py <in.glb> <out.glb>
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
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
    if not foot_pos:
        # fallback: nearest joint in the skeleton by world position
        for k, j in enumerate(joints):
            foot_pos[k] = W[j][:3, 3]
    foot_idx = np.array(list(foot_pos.keys()))
    foot_xyz = np.stack([foot_pos[k] for k in foot_idx])

    def acc_off(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        return bv.get('byteOffset', 0) + a.get('byteOffset', 0)

    def acc_data(ai):
        a = js['accessors'][ai]
        o = acc_off(ai)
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
            # EVERY influence set present (JOINTS_0..JOINTS_3 for 16-inf
            # 2K26 GLBs; the old code hardcoded sets 0+1 and left hidden
            # vector weight in JOINTS_2/3 — the Brodie Lee class).
            set_ids = sorted(int(a.split("_")[1]) for a in at
                             if a.startswith("JOINTS_")
                             and a.split("_")[1].isdigit())
            sets = [(n, f"JOINTS_{n}", f"WEIGHTS_{n}") for n in set_ids
                    if f"WEIGHTS_{n}" in at]
            J = {}
            Wd = {}
            for s, ja, wa in sets:
                J[s] = acc_data(at[ja]).astype(np.int64)
                wacc = js['accessors'][at[wa]]
                w = acc_data(at[wa]).astype(np.float64)
                if wacc['componentType'] == 5121:
                    w = w / 255.0
                Wd[s] = w
            nverts = len(J[0])
            # vector weight per vert across ALL sets
            vec_w = np.zeros(nverts)
            is_vec = {}
            for s, _, _ in sets:
                is_vec[s] = (J[s] == vi) & (Wd[s] > 0)
                vec_w += np.where(is_vec[s], Wd[s], 0.0).sum(1)
            n_aff = int((vec_w > 0).sum())
            if n_aff == 0:
                continue
            other = {s: np.where(is_vec[s], 0.0, Wd[s]) for s, _, _ in sets}
            other_sum = sum(other[s].sum(1) for s, _, _ in sets)
            only = (vec_w > 0) & (other_sum <= 1e-9)
            n_only = int(only.sum())
            has_other = (vec_w > 0) & ~only
            scale = np.ones(nverts)
            scale[has_other] = 1.0 / (1.0 - vec_w[has_other])
            new_W = {s: other[s] * scale[:, None] for s, _, _ in sets}
            if n_only:
                pos = acc_data(at['POSITION']).astype(np.float64)
                pv = pos[only]
                d = np.linalg.norm(pv[:, None, :] - foot_xyz[None, :, :], axis=2)
                nearest = foot_idx[np.argmin(d, axis=1)]
                rows = np.where(only)[0]
                for r, fj in zip(rows, nearest):
                    J[0][r] = [fj, fj, fj, fj]
                    new_W[0][r] = [1.0, 0.0, 0.0, 0.0]
                    for s in new_W:
                        if s != 0:
                            new_W[s][r] = [0.0, 0.0, 0.0, 0.0]
            # validate TOTAL sums
            tot = sum(new_W[s].sum(1) for s, _, _ in sets)
            bad = (tot < 0.99) | (tot > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad total sums after strip')
                sys.exit(1)
            # renormalize float drift, then write back preserving dtypes
            for s, ja, wa in sets:
                jacc = js['accessors'][at[ja]]
                wacc = js['accessors'][at[wa]]
                jdt = _COMP_DTYPES[jacc['componentType']]
                j_off = acc_off(at[ja])
                w_off = acc_off(at[wa])
                raw[bin_off + j_off:bin_off + j_off + J[s].size * np.dtype(jdt).itemsize] = \
                    J[s].astype(jdt).tobytes()
                w = new_W[s] / tot[:, None]
                if wacc['componentType'] == 5121:
                    raw[bin_off + w_off:bin_off + w_off + w.size] = \
                        np.round(w * 255).astype(np.uint8).tobytes()
                else:
                    raw[bin_off + w_off:bin_off + w_off + w.size * 4] = \
                        w.astype(np.float32).tobytes()
            total_stripped += n_aff
            total_only += n_only
            print(f'  {m.get("name"):20s} stripped {n_aff:5d} verts '
                  f'(vector-only {n_only}), max vec_w was {vec_w.max():.3f}')
    open(dst, 'wb').write(bytes(raw))
    print(f'stripped {total_stripped} verts ({total_only} vector-only) -> {dst}')


if __name__ == '__main__':
    main()
