#!/usr/bin/env python3
"""pose_deform_fixed.py — pose a FIXED (ZYX) 2K26 GLB by LBS mesh deformation.

Why this exists (and why it differs from the skinning lane's pose_deform.py):
pose_deform.py was written for BUGGY (XYZ) GLBs, whose skeleton is inverted
vs the mesh — it conjugates everything through the X180 game-frame flip.
The FIXED GLBs are already upright in the native GLB frame (FK-verified:
J_Head 1.776 m), so the X180 flip would DOUBLE-flip them. This script poses
in the native GLB frame directly, with WORLD-frame rotations converted
to local deltas (rotation about the joint's own position, so the joint
stays put while the limb swings). The rotation axes are anatomical:
elbow flex = world Y (forearm +X -> +Z, forward), knee flex = world X
(shin -Y -> -Z, backward). Both the Blender naive local-X pose AND the
numpy parent-frame rot_x turned out to be mostly TWIST axes on this
skeleton (wrist moved ~10 cm for a 90 deg "flex") — the world-frame axes
move the wrist/foot through the full flex arc.
The mesh is deformed by LBS and written back into a COPY of the GLB at the
same accessor offsets — Blender renders the pre-deformed mesh as-is (rest
skinning is identity). No armature posing at render time, so no Blender
pose-axis ambiguity.

Usage:
  python3 pose_deform_fixed.py in.glb out.glb [--elbow DEG] [--knee DEG]
    [--elbow-joint J_Elbow_L] [--knee-joint J_Knee_L]
  Default: elbow +90, knee +90. Signs: pick the sign that moves the wrist
  FORWARD (+Z, toward the chest) and the ankle BACKWARD (-Z) + UP — the
  script prints the posed wrist/ankle positions so the sign can be judged.
"""
import json
import math
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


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


def axis_angle_mat(axis, angle_deg):
    axis = np.asarray(axis, dtype=np.float64)
    axis = axis / np.linalg.norm(axis)
    x, y, z = axis
    a = math.radians(angle_deg)
    c, s = math.cos(a), math.sin(a)
    C = 1 - c
    return np.array([
        [c + x * x * C, x * y * C - z * s, x * z * C + y * s],
        [y * x * C + z * s, c + y * y * C, y * z * C - x * s],
        [z * x * C - y * s, z * y * C + x * s, c + z * z * C],
    ], dtype=np.float64)


def joint_worlds(js, posed_local=None):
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


def main():
    args = sys.argv[1:]
    src, dst = args[0], args[1]
    elbow_deg, knee_deg = 90.0, 90.0
    elbow_joint, knee_joint = 'J_Elbow_L', 'J_Knee_L'
    for i, a in enumerate(args):
        if a == '--elbow':
            elbow_deg = float(args[i + 1])
        if a == '--knee':
            knee_deg = float(args[i + 1])
        if a == '--elbow-joint':
            elbow_joint = args[i + 1]
        if a == '--knee-joint':
            knee_joint = args[i + 1]

    raw = bytearray(open(src, 'rb').read())
    magic, ver, length = struct.unpack('<III', raw[:12])
    assert magic == GLB_MAGIC
    jlen, jtype = struct.unpack('<II', raw[12:20])
    js = json.loads(bytes(raw[20:20 + jlen]))
    off = 20 + jlen
    blen, btype = struct.unpack('<II', raw[off:off + 8])
    bin_off = off + 8
    blob = bytes(raw[bin_off:bin_off + blen])
    nodes = js['nodes']
    name_to_node = {n.get('name'): i for i, n in enumerate(nodes)}
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    skin = js['skins'][0]
    joint_nodes = skin['joints']

    def acc_data(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        dt = _COMP_DTYPES[a['componentType']]
        n = a['count'] * _COMP_N[a['type']]
        return np.frombuffer(blob, dtype=dt, count=n, offset=o).reshape(
            -1, _COMP_N[a['type']]).copy()

    def acc_off(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        return bv.get('byteOffset', 0) + a.get('byteOffset', 0)

    def acc_mat4(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        rawm = np.frombuffer(blob, dtype=np.float32, count=a['count'] * 16,
                             offset=o).reshape(-1, 4, 4)
        return rawm.transpose(0, 2, 1).copy()

    ibm = acc_mat4(skin['inverseBindMatrices'])

    # World-frame rotations, converted to local deltas. The rest world
    # matrices come first (parents are unposed, so rest parent worlds
    # are the right base). For a joint j: W'_j = T_j @ R_world @ T_j^-1
    # @ W_j (rotation about the joint's own position — translation
    # unchanged), then L'_j = W_parent^-1 @ W'_j.
    W_rest = joint_worlds(js)
    posed_local = {}
    # elbow: forearm +X -> +Z (forward) = world Y by -90 (for +90 input)
    # knee: shin -Y -> -Z (backward) = world X by +90 (for +90 input)
    pose_defs = ((elbow_joint, elbow_deg, [0, 1, 0], -1.0),
                 (knee_joint, knee_deg, [1, 0, 0], +1.0))
    for jname, deg, axis, sign in pose_defs:
        if deg == 0:
            continue
        ni = name_to_node[jname]
        R_world = axis_angle_mat(axis, sign * deg)
        Wj = W_rest[ni]
        Wp = W_rest[parent[ni]] if parent.get(ni) is not None else np.eye(4)
        W_new = np.eye(4)
        W_new[:3, :3] = R_world @ Wj[:3, :3]
        W_new[:3, 3] = Wj[:3, 3]
        posed_local[ni] = np.linalg.inv(Wp) @ W_new

    W_posed = joint_worlds(js, posed_local)
    # report posed wrist/ankle positions (GLB frame) for the sign check
    for nm in ('J_Wrist_L', 'J_Foot_L', 'J_Toe_L', 'J_Head'):
        if nm in name_to_node:
            ni = name_to_node[nm]
            pr = W_rest[ni][:3, 3]
            pp = W_posed[ni][:3, 3]
            print(f'  {nm:10s} rest ({pr[0]:+.3f},{pr[1]:+.3f},{pr[2]:+.3f})'
                  f' -> posed ({pp[0]:+.3f},{pp[1]:+.3f},{pp[2]:+.3f})')

    skin_mats = np.stack([W_posed[j] @ ibm[k]
                          for k, j in enumerate(joint_nodes)])
    # mesh node world matrices (rest) — usually identity
    mesh_world = {}
    for mi, mesh in enumerate(js['meshes']):
        for ni, n in enumerate(nodes):
            if n.get('mesh') == mi:
                mesh_world[mi] = W_rest[ni]
    for mi, mesh in enumerate(js['meshes']):
        for p in mesh['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at:
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            J = acc_data(at['JOINTS_0']).astype(np.int64)
            Wd = acc_data(at['WEIGHTS_0']).astype(np.float64)
            if js['accessors'][at['WEIGHTS_0']]['componentType'] == 5121:
                Wd = Wd / 255.0
            nrm = (acc_data(at['NORMAL']).astype(np.float64)
                   if 'NORMAL' in at else None)
            v_h = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            out = np.zeros((len(pos), 3))
            out_n = np.zeros((len(pos), 3)) if nrm is not None else None
            for c in range(4):
                M = skin_mats[J[:, c]]
                t = np.einsum('nij,nj->ni', M, v_h)[:, :3]
                out += t * Wd[:, c][:, None]
                if nrm is not None:
                    out_n += np.einsum('nij,nj->ni', M[:, :3, :3], nrm) * Wd[:, c][:, None]
            if nrm is not None:
                ln = np.linalg.norm(out_n, axis=1, keepdims=True)
                out_n = out_n / np.where(ln > 1e-9, ln, 1.0)
            mw = mesh_world.get(mi, np.eye(4))
            if not np.allclose(mw, np.eye(4)):
                pv = np.concatenate([out, np.ones((len(out), 1))], axis=1)
                out = (mw @ pv.T).T[:, :3]
                if nrm is not None:
                    out_n = (mw[:3, :3] @ out_n.T).T
            for ai, arr in ((at['POSITION'], out),
                            (at.get('NORMAL'), out_n)):
                if ai is None or arr is None:
                    continue
                o = acc_off(ai)
                raw[bin_off + o:bin_off + o + arr.size * 4] = (
                    arr.astype(np.float32).tobytes())
    open(dst, 'wb').write(bytes(raw))
    print(f'wrote {dst} ({len(raw)//1024}K) elbow={elbow_deg} knee={knee_deg}')


if __name__ == '__main__':
    main()
