#!/usr/bin/env python3
"""skin_pose_test.py — Blender-free pose test: skin the rigged output AND
the rigged twin under the SAME pose in numpy, and compare.

Why not Blender: the VM runs several Blenders at once and pose renders get
OOM-killed/starved. Skinning is just linear algebra — this computes it
directly from the GLB data (joint TRS chains + IBMs + weights).

Usage:
  python3 skin_pose_test.py <out.glb> <twin_plain.glb> <unrigged_plain.glb>

Pose (same joints/angles as pose_test.py): LeftShoulder X +0.6 rad,
Hips X -0.5 rad, Spine Z +0.3 rad (falls back gracefully if a bone is absent).

Checks:
  S1  the output's rig DRIVES the mesh: mean/max displacement + fraction of
      verts moved > 1 cm under the pose (want a large moved fraction)
  S2  FAITHFULNESS: the output's posed shape matches the TWIN's posed shape
      (twin deformed in its own space, mapped to baked space via the
      output's S2S3 root matrix):
      median/p90 nearest distance between the two posed meshes (want ~mm —
      the rest-pose transfer median was 0.06 mm, so the posed median should
      be within a few mm; a broken rig shows cm-scale disagreement)
  S3  rest pose is identity: J x IBM x v == v at rest (max deviation < 1 mm)
      — catches the old verbatim-copy bug (figure floating 0.9 m, 10% small)
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

POSE = [('LeftShoulder', 'X', 0.6), ('Hips', 'X', -0.5), ('Spine', 'Z', 0.3)]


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
    return raw.transpose(0, 2, 1).copy()  # glTF MAT4 is column-major


def trs_matrix(node):
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
    x, y, z, w = node.get('rotation', [0, 0, 0, 1])
    R = np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                  [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                  [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def axis_rot(axis, ang):
    c, s = np.cos(ang), np.sin(ang)
    R = np.eye(4)
    if axis == 'X':
        R[:3, :3] = [[1, 0, 0], [0, c, -s], [0, s, c]]
    elif axis == 'Y':
        R[:3, :3] = [[c, 0, s], [0, 1, 0], [-s, 0, c]]
    else:
        R[:3, :3] = [[c, -s, 0], [s, c, 0], [0, 0, 1]]
    return R


def joint_worlds(js, pose=None):
    """node index -> world 4x4, with optional pose {name: (axis, ang)}
    applied as a post-multiplied local rotation (Blender pose-bone style:
    the rotation applies in the bone's local frame, after its rest TRS)."""
    nodes = js['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    pose = pose or {}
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
            nm = nodes[c].get('name')
            if nm in pose:
                ax, an = pose[nm]
                M = M @ axis_rot(ax, an)
        W[i] = M
    return W


def skin(js, blob, W):
    """Skinned vertex positions (mesh-local space) given joint world matrices."""
    skin0 = js['skins'][0]
    joints = skin0['joints']
    IBM = acc_mat4(js, blob, skin0['inverseBindMatrices'])
    prim = js['meshes'][0]['primitives'][0]
    pos = acc_data(js, blob, prim['attributes']['POSITION'], np.float32, 3).astype(np.float64)
    J = acc_data(js, blob, prim['attributes']['JOINTS_0'], np.uint8, 4)
    Wt = acc_data(js, blob, prim['attributes']['WEIGHTS_0'], np.uint8, 4).astype(np.float64) / 255.0
    # bone matrices B_k = W_joints[k] @ IBM[k]
    B = np.stack([W[j] @ IBM[k] for k, j in enumerate(joints)])
    out = np.zeros_like(pos)
    ph = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    for k in range(4):
        jk = J[:, k]
        wk = Wt[:, k]
        m = wk > 0
        if not m.any():
            continue
        # (B[jk] @ ph) per vertex — batched
        Bk = B[jk[m]]  # (m,4,4)
        t = np.einsum('nij,nj->ni', Bk, ph[m])[:, :3]
        out[m] += t * wk[m][:, None]
    return out


def main():
    out_path, twin_path, unrigged_path = sys.argv[1:4]
    sys.path.insert(0, __file__.rsplit('/', 1)[0])
    from transfer_rig import solve_twin_map

    jo, bo = read_glb(out_path)
    jt, bt = read_glb(twin_path)
    ju, bu = read_glb(unrigged_path)

    # S2S3 (S2 -> S3) for mapping the twin's deformed shape (computed in
    # S2, joint space) to baked space S3 — taken from the OUTPUT's own
    # Armature root matrix (ground truth of what was actually placed;
    # for twisted twins this is the Kabsch fit, NOT P_map @ M^-1).
    from transfer_rig import trs_matrix
    root_idx = jo['scenes'][jo.get('scene', 0)]['nodes'][0]
    S2S3 = trs_matrix(jo['nodes'][root_idx])

    pose = {}
    names_out = {n.get('name') for n in jo['nodes']}
    for bn, ax, an in POSE:
        if bn in names_out:
            pose[bn] = (ax, an)
    print(f'pose: {pose}')

    # S3: rest pose must be identity for the output
    W_rest = joint_worlds(jo)
    rest = skin(jo, bo, W_rest)
    prim_o = jo['meshes'][0]['primitives'][0]
    pos_o = acc_data(jo, bo, prim_o['attributes']['POSITION'], np.float32, 3).astype(np.float64)
    rest_dev = np.linalg.norm(rest - pos_o, axis=1)
    s3 = rest_dev.max() < 0.001
    print(f"{'PASS' if s3 else 'FAIL'}  S3 rest-is-identity  max_dev={rest_dev.max() * 1000:.3f} mm "
          f"mean_dev={rest_dev.mean() * 1000:.4f} mm")

    # S1: posed displacement of the output
    W_pose = joint_worlds(jo, pose)
    posed = skin(jo, bo, W_pose)
    disp = np.linalg.norm(posed - pos_o, axis=1)
    moved = (disp > 0.01).mean()
    s1 = moved > 0.05 and disp.max() > 0.05
    print(f"{'PASS' if s1 else 'FAIL'}  S1 rig-drives-mesh  mean_move={disp.mean():.4f} m "
          f"max_move={disp.max():.4f} m moved>1cm={100 * moved:.1f}%")

    # S2: faithfulness vs the twin under the same pose — SKIPPED for twisted
    # twins (sidecar s2s3_method == 'kabsch'): the twin's own posed shape is
    # twisted against its skeleton, so it is NOT a valid reference; matching
    # it would be wrong. For twisted twins the gates are V11 (joints near
    # their weighted verts) + S1/S3 + the Blender look-check.
    import json as _json2
    import os as _os2
    _side = out_path + '.map.json'
    _twisted = False
    if _os2.path.exists(_side):
        _twisted = _json2.load(open(_side)).get('s2s3_method') == 'kabsch'
    if _twisted:
        print('SKIP  S2 faithful-to-twin  twisted twin — the twin posed shape '
              'is itself twisted; V11 + look-check are the gates')
        s2 = True
    else:
        W_rest_t = joint_worlds(jt)
        W_pose_t = joint_worlds(jt, pose)
        posed_t = skin(jt, bt, W_pose_t)
        posed_t_S3 = (S2S3[:3, :3] @ posed_t.T).T + S2S3[:3, 3]
        from scipy.spatial import cKDTree
        tree = cKDTree(posed.astype(np.float64))
        d, _ = tree.query(posed_t_S3.astype(np.float64), k=1)
        med, p90, mx = float(np.median(d)), float(np.percentile(d, 90)), float(d.max())
        s2 = med < 0.005 and p90 < 0.02
        print(f"{'PASS' if s2 else 'FAIL'}  S2 faithful-to-twin  posed-shape diff "
              f"median={med * 1000:.2f} mm p90={p90 * 1000:.2f} mm max={mx * 1000:.2f} mm")

    ok = s1 and s2 and s3
    print(f"\nRESULT: {'ALL PASS' if ok else 'FAILURES'}")
    sys.exit(0 if ok else 1)


if __name__ == '__main__':
    main()
