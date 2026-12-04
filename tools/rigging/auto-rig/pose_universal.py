#!/usr/bin/env python3
"""pose_universal.py — NUMPY pose test for universal-mode outputs.

Usage:
  python3 pose_universal.py <rigged.glb> <label> [out.json]

Poses one joint at a time (naive local-X rotation, same angles as the
retarget lane: J_Elbow_L 90 / J_Knee_L 90 / J_Shoulder_L 45 / J_Spine2 20)
and measures which vertices move. The test validates the WEIGHTS: the
right anatomical region must move for each joint.

FRAME NOTE (read before judging the numbers): the 2K skeleton is Y-DOWN
(ROTATION_FRAME.md) — naive local rotations swing limbs around pivots in
the Y-down frame, so the posed SHAPE is not anatomically correct under a
naive pose. That is a property of the 2K frame, identical for the donor
and the output. The meaningful check is COMPARATIVE: run this on the
donor (Cody) and on the output with the same poses — the moved regions
and moved fractions must match. If they do, the transferred weights drive
the mesh exactly the way the canonical rig drives its own mesh. The
engine-side FK convention (flip rest translations, YZX deltas) is what
makes naive-clip rotations correct, and it applies identically to both.
"""
import json
import math
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    assert jtype == CHUNK_JSON
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        assert btype == CHUNK_BIN
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, acc_idx, dtype, comps):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = acc['count'] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(-1, comps).copy()


def acc_mat4(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=acc['count'] * 16,
                        offset=off).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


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


def rot_x(deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def joint_world_matrices(js, posed_local=None):
    """node index -> world 4x4. posed_local: node idx -> replacement local 4x4."""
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
            if posed_local and c in posed_local:
                M = M @ posed_local[c]
            else:
                M = M @ trs_matrix(nodes[c])
        W[i] = M
    return W


POSE_TESTS = {'J_Elbow_L': 90.0, 'J_Knee_L': 90.0,
              'J_Shoulder_L': 45.0, 'J_Spine2': 20.0}


def main():
    path, label = sys.argv[1], sys.argv[2]
    out_json = sys.argv[3] if len(sys.argv) > 3 else None
    js, blob = read_glb(path)
    skin = js['skins'][0]
    joints = skin['joints']
    names = [js['nodes'][j].get('name') for j in joints]
    ibm = acc_mat4(js, blob, skin['inverseBindMatrices'])

    # gather all skinned verts (positions + joints + weights + mesh name)
    pos_list, j_list, w_list, m_list = [], [], [], []
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            pos_list.append(acc_data(js, blob, at['POSITION'], np.float32, 3).astype(np.float64))
            j_list.append(acc_data(js, blob, at['JOINTS_0'], np.uint8, 4))
            w_list.append(acc_data(js, blob, at['WEIGHTS_0'], np.float32, 4).astype(np.float64))
            m_list += [m.get('name')] * len(pos_list[-1])
    pos = np.concatenate(pos_list)
    jt = np.concatenate(j_list)
    wt = np.concatenate(w_list)
    mesh_of = np.array(m_list)
    n = len(pos)
    v_h = np.concatenate([pos, np.ones((n, 1))], axis=1)

    def skin(W):
        mats = np.stack([W[j] @ ibm[k] for k, j in enumerate(joints)])
        out = np.zeros((n, 3))
        for c in range(4):
            M = mats[jt[:, c]]
            t = np.einsum('nij,nj->ni', M, v_h)[:, :3]
            out += t * wt[:, c][:, None]
        return out

    W_rest = joint_world_matrices(js)
    rest = skin(W_rest)
    rest_err = float(np.abs(rest - pos).max())
    print(f'{label}: rest skinning max err {rest_err:.3g} m ({n} verts)')

    results = {'label': label, 'rest_err_m': rest_err, 'tests': {}}
    for bname, deg in POSE_TESTS.items():
        if bname not in names:
            print(f'  {bname}: MISSING from skin — skipping')
            results['tests'][bname] = None
            continue
        k = names.index(bname)
        node_idx = joints[k]
        node = js['nodes'][node_idx]
        t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
        R_rest = quat_to_R(*node.get('rotation', [0, 0, 0, 1]))
        s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
        M_new = np.eye(4)
        M_new[:3, :3] = rot_x(deg) @ R_rest * s
        M_new[:3, 3] = t
        W_posed = joint_world_matrices(js, posed_local={node_idx: M_new})
        posed = skin(W_posed)
        disp = np.linalg.norm(posed - pos, axis=1)
        moved = disp > 0.01
        moved10 = disp > 0.10
        nan = bool(not np.isfinite(posed).all())
        cen = pos[moved].mean(0) if moved.any() else np.array([0.0, 0.0, 0.0])
        # top meshes among moved verts
        meshes_moved = {}
        if moved.any():
            for mm in np.unique(mesh_of[moved]):
                meshes_moved[mm] = int((mesh_of[moved] == mm).sum())
        top_meshes = sorted(meshes_moved.items(), key=lambda kv: -kv[1])[:4]
        print(f'  {bname} {deg}deg: moved>1cm {int(moved.sum())}/{n} '
              f'({100 * moved.mean():.1f}%) >10cm {int(moved10.sum())} '
              f'max_disp={disp.max():.3f} m nan={nan} '
              f'moved_centroid={np.round(cen, 3).tolist()} '
              f'top_meshes={top_meshes}')
        results['tests'][bname] = {
            'deg': deg, 'moved_frac': float(moved.mean()),
            'moved10_frac': float(moved10.mean()),
            'max_disp_m': float(disp.max()), 'nan': nan,
            'moved_centroid': [float(x) for x in cen],
            'top_meshes': top_meshes}
    if out_json:
        with open(out_json, 'w') as f:
            json.dump(results, f, indent=1)
        print(f'wrote {out_json}')


if __name__ == '__main__':
    main()
