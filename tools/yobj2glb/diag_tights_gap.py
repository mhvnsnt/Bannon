#!/usr/bin/env python3
"""Tights-vs-skin idle radial-gap diagnostic (JEAN tights chain).

Measures, in the 2K26 idle pose, how many garment verts sit INSIDE the
skin surface (radial gap < 0) in a given height box. A garment whose
weights diverge from the skin's sinks inside the skin and the render
shows skin-colored holes through the fabric.

Usage: diag_tights_gap.py <glb> [target_mat=19] [skin_mats=7,8]
       [ylo=0.75] [yhi=1.05]
Exit 0 always; prints the gap stats.
"""
import json, sys
import numpy as np
sys.path.insert(0, 'tools/auto-rig')
from find_spikes import read_glb, acc_data, acc_mat4, node_local
from clip_fk import quat_mat as qm

path = sys.argv[1]
target_mat = int(sys.argv[2]) if len(sys.argv) > 2 else 19
skin_mats = [int(x) for x in sys.argv[3].split(',')] if len(sys.argv) > 3 else [7, 8]
ylo = float(sys.argv[4]) if len(sys.argv) > 4 else 0.75
yhi = float(sys.argv[5]) if len(sys.argv) > 5 else 1.05

pose = json.load(open('tools/mcd2glb/idle_pose_2k26.json'))
js, blob = read_glb(path)
nodes = js['nodes']
name_of = {i: n.get('name') for i, n in enumerate(nodes)}
skin = js['skins'][0]
joints = skin['joints']
ibms = acc_mat4(js, blob, skin['inverseBindMatrices'])
parent = {}
for i, n in enumerate(nodes):
    for c in n.get('children', []):
        parent[c] = i
rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
pose_R = {}
for name, b in pose['bones'].items():
    q = b['q'][0] if isinstance(b['q'][0], list) else b['q']
    pose_R[name] = qm(np.array(q, dtype=np.float64))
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

def skin_prim(p):
    at = p['attributes']
    pos = acc_data(js, blob, at['POSITION'], np.float32, 3).astype(np.float64)
    jt = js['accessors'][at['JOINTS_0']]['componentType']
    dt = np.uint8 if jt == 5121 else np.uint16
    J0 = acc_data(js, blob, at['JOINTS_0'], dt, 4)
    W0 = acc_data(js, blob, at['WEIGHTS_0'], np.float32, 4)
    v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    out = np.zeros((len(pos), 3))
    for c in range(4):
        w = W0[:, c]
        mm = S[J0[:, c]]
        out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
    return pos, out

for m in js['meshes']:
    for p in m['primitives']:
        if p.get('material') == target_mat:
            pos, out = skin_prim(p)
            it = js['accessors'][p['indices']]['componentType']
            idt = np.uint16 if it == 5123 else np.uint32
            idx = acc_data(js, blob, p['indices'], idt, 1).ravel()
            tris = idx.reshape(-1, 3)
            v0, v1, v2 = out[tris[:,0]], out[tris[:,1]], out[tris[:,2]]
            n = np.cross(v1-v0, v2-v0)
            cen = (v0+v1+v2)/3
            front = (cen[:,1] > 0.7) & (cen[:,1] < 1.1) & (cen[:,2] > 0.02)
            print(f"TIGHTS IDLE: thigh-front tris {front.sum()}, backfacing {(n[:,2] < 0)[front].sum()}")
            skin_idle = []
            for m2 in js['meshes']:
                for p2 in m2['primitives']:
                    if p2.get('material') in skin_mats:
                        _, o2 = skin_prim(p2)
                        skin_idle.append(o2)
            skin_idle = np.vstack(skin_idle)
            sel = (out[:,1] > ylo) & (out[:,1] < yhi) & (out[:,2] > 0.0)
            tp = out[sel]
            gaps = []
            for i in range(0, len(tp), 200):
                chunk = tp[i:i+200]
                d = np.linalg.norm(skin_idle[None,:,:] - chunk[:,None,:], axis=2)
                j = np.argmin(d, axis=1)
                legx = np.where(chunk[:,0] >= 0, 0.11, -0.11)
                tr = np.sqrt((chunk[:,0]-legx)**2 + chunk[:,2]**2)
                sp = skin_idle[j]
                legx2 = np.where(sp[:,0] >= 0, 0.11, -0.11)
                sr = np.sqrt((sp[:,0]-legx2)**2 + sp[:,2]**2)
                gaps.append(tr - sr)
            gaps = np.concatenate(gaps)
            print(f"TIGHTS vs SKIN idle radial gap: min {gaps.min():.4f} m, "
                  f"verts inside skin (gap<0): {(gaps<0).sum()} of {len(gaps)}, "
                  f"mean {gaps.mean():.4f}")
