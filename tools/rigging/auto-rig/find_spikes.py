#!/usr/bin/env python3
"""find_spikes.py — locate spike/flap verts in the idle pose and report
which joints weight them.

Skins the GLB in the idle pose (numpy, same math as verify_clip_playback)
and flags verts whose idle displacement is large AND whose displacement
differs sharply from their triangle neighbours (a spike tip moves away
from the surface its neighbours stay on). Prints the worst offenders
with their mesh, rest position, idle position, and full weight list.

Usage: python3 find_spikes.py <glb> <idle_pose.json>
"""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clip_fk import quat_mat  # noqa: E402


def read_glb(path):
    d = open(path, 'rb').read()
    jlen, _ = struct.unpack('<II', d[12:20])
    js = json.loads(d[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(d):
        blen, _ = struct.unpack('<II', d[off:off + 8])
        blob = d[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, idx, dtype, comps):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    return np.frombuffer(blob, dtype=dtype, count=a['count'] * comps,
                         offset=o).reshape(-1, comps).copy()


def acc_mat4(js, blob, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=a['count'] * 16,
                        offset=o).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


def quat_to_R(x, y, z, w):
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def node_local(node):
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
    R = quat_to_R(*node.get('rotation', [0, 0, 0, 1]))
    s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def main():
    glb_path, pose_path = sys.argv[1], sys.argv[2]
    pose = json.load(open(pose_path))
    js, blob = read_glb(glb_path)
    nodes = js['nodes']
    name_of = {i: n.get('name') for i, n in enumerate(nodes)}
    skin = js['skins'][0]
    joints = skin['joints']
    jname = [name_of[j] for j in joints]
    ibms = acc_mat4(js, blob, skin['inverseBindMatrices'])
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
    # pose rotations: idle_pose.json bones {name: {'q': [w,x,y,z], ...}}
    pose_R = {}
    for name, b in pose['bones'].items():
        q = b['q'][0] if isinstance(b['q'][0], list) else b['q']
        pose_R[name] = quat_mat(np.array(q, dtype=np.float64))
    # posed world matrices
    W = {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get('children', []))
    for n in order:
        M = rest_local[n].copy()
        nm = name_of[n]
        if nm in pose_R:
            M[:3, :3] = M[:3, :3] @ pose_R[nm]
        p = parent.get(n)
        W[n] = (W[p] @ M) if p is not None and p in W else M
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W[jn] @ ibms[k]

    # per-primitive: skin, find spike candidates
    print(f'{glb_path}: idle-pose spike scan')
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'indices' not in p:
                continue
            pos = acc_data(js, blob, at['POSITION'], np.float32, 3).astype(np.float64)
            jt = js['accessors'][at['JOINTS_0']]['componentType']
            dt = np.uint8 if jt == 5121 else np.uint16
            J0 = acc_data(js, blob, at['JOINTS_0'], dt, 4)
            W0 = acc_data(js, blob, at['WEIGHTS_0'], np.float32, 4)
            it = js['accessors'][p['indices']]['componentType']
            idt = np.uint16 if it == 5123 else np.uint32
            idx = acc_data(js, blob, p['indices'], idt, 1).ravel()
            v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            out = np.zeros((len(pos), 3))
            for c in range(4):
                w = W0[:, c]
                mm = S[J0[:, c]]
                out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
            disp = np.linalg.norm(out - pos, axis=1)
            # neighbour-displacement divergence: for each tri, max |disp
            # spread| across its 3 verts; a spike tip's disp differs
            # hugely from its neighbours'.
            tris = idx.reshape(-1, 3)
            d0, d1, d2 = disp[tris[:, 0]], disp[tris[:, 1]], disp[tris[:, 2]]
            spread = np.maximum(np.maximum(np.abs(d0 - d1), np.abs(d1 - d2)),
                                np.abs(d0 - d2))
            worst = np.argsort(spread)[-5:][::-1]
            for wi in worst:
                if spread[wi] < 0.05:
                    continue
                tri = tris[wi]
                tip = tri[np.argmax(disp[tri])]
                js_list = [(jname[J0[tip, c]], round(float(W0[tip, c]), 3))
                           for c in range(4) if W0[tip, c] > 0]
                print(f'  {m.get("name")}: spread {spread[wi]:.3f}m '
                      f'tip vert {tip} rest {np.round(pos[tip], 3)} '
                      f'idle {np.round(out[tip], 3)} weights {js_list}')


if __name__ == '__main__':
    main()
