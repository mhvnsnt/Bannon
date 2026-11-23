#!/usr/bin/env python3
"""fk_check.py — rest-pose FK joint world positions for a skinned GLB.

Usage: python3 fk_check.py <glb> [glb ...]

Prints the world position of the key joints at rest. A CORRECT 2K26
skeleton (ZYX Euler fix, PR #264) reads J_Hips ~(0,1.09,0),
J_Head ~(0,1.78,0), J_Foot_L ~(0.19,0.10,0). A BUGGY (XYZ) skeleton
reads J_Head ~0.40 m and feet at negative Y (upside-down).
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

KEY = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck',
       'J_Head', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
       'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L']


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        blob = data[off + 8:off + 8 + blen]
    return js, blob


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
    for path in sys.argv[1:]:
        js, blob = read_glb(path)
        skins = js.get('skins', [])
        print(f'== {path}')
        print(f'   skins={len(skins)} nodes={len(js["nodes"])} meshes={len(js.get("meshes", []))}')
        if not skins:
            continue
        joints = skins[0]['joints']
        names = [js['nodes'][j].get('name') for j in joints]
        print(f'   joints={len(joints)}')
        W = joint_worlds(js)
        for k in KEY:
            if k in names:
                j = joints[names.index(k)]
                p = W[j][:3, 3]
                print(f'   {k:14s} ({p[0]:+.3f}, {p[1]:+.3f}, {p[2]:+.3f})')
            else:
                print(f'   {k:14s} MISSING')
        # verdict
        if 'J_Head' in names and 'J_Foot_L' in names:
            hy = W[joints[names.index('J_Head')]][1, 3]
            fy = W[joints[names.index('J_Foot_L')]][1, 3]
            if hy > 1.5 and 0.0 < fy < 0.3:
                print('   VERDICT: CORRECT (ZYX) skeleton')
            else:
                print('   VERDICT: BUGGY (XYZ / upside-down) skeleton')


if __name__ == '__main__':
    main()
