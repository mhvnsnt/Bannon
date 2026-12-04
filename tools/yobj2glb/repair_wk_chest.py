#!/usr/bin/env python3
"""Repair the WK chest-tear skin defect on rigged WK GLBs (v6 recipe,
WK-adapted).

ROOT CAUSE (measured on wk2_015/003): WK chest verts carry most of
their weight on J_Neck/J_Head/J_Shoulder (+ far J_Leg on some) — the
WK source skins the upper torso onto neck/head/shoulder bones. After
the retarget onto Cody's taller rig, the idle shoulder drop (~17 deg)
swings those verts on long levers and the pecs dent/tear. Bare-chested
WK2 models show it (Tanaka + Nishimura BAD, Nakanishi/Tenryu/Murakami/
Yamamoto MODERATE, Kea/Hansen MILD); clothed models hide it.

FIX (v6 gradual transfer, after repair_chest_skin3.py): on chest-region
verts, move f * (stray weight) to the nearest torso joint (J_Chest /
J_Spine2 / J_Spine1 by bind-pose distance), keeping (1 - f) on the
original joints. f = fx * fz * fy with smoothstep falloffs (no hard
boundaries) + f = 0 on rim verts (seam match). Stray = J_Head, J_Neck,
arm chain, leg chain. Renormalized to top-4 influences. POSITION bytes
untouched (V4-safe); only WEIGHTS_0/JOINTS_0 change.

Region is height-normalized (WK bodies 1.75–2.02 m): fy full at
y <= 0.82*H, zero at y >= 0.90*H (H = bind max Y), AND zero below
0.58*H / full above 0.66*H — the lower bound is essential: without it
the transfer hits the legs (their inner verts sit at |x| < 0.28,
z > -0.02 with fy = 1) and the idle mangles the knees (Tanaka pilot
v1: left leg destroyed). fx scaled by the model's torso half-width
(v6 xscale rule).

Usage: repair_wk_chest.py <glb> [glb...] — edits in place.
"""
import json, struct, sys
from collections import Counter
import numpy as np

TORSO = {"J_Chest", "J_Spine2", "J_Spine1"}
KEEP = TORSO | {"J_Hips", "J_Clavicle_L", "J_Clavicle_R"}
ARM_ROOTS = {"J_Shoulder_L", "J_Shoulder_R", "J_Elbow_L", "J_Elbow_R",
             "J_Wrist_L", "J_Wrist_R"}
LEG_ROOTS = {"J_Leg_L", "J_Leg_R", "J_Knee_L", "J_Knee_R",
             "J_Foot_L", "J_Foot_R", "J_Toe_L", "J_Toe_R"}
EXTRA_STRAY = {"J_Head", "J_Neck"}


def sstep(v, a, b):
    if a == b:
        return 1.0 if v >= b else 0.0
    t = (v - a) / (b - a)
    t = max(0.0, min(1.0, t))
    return t * t * (3.0 - 2.0 * t)


def load_glb(path):
    d = bytearray(open(path, 'rb').read())
    ln = struct.unpack_from('<I', d, 12)[0]
    js = json.loads(bytes(d[20:20 + ln]))
    bin_off = 20 + ln + 8
    return d, js, bin_off


def acc_meta(js, ai):
    a = js['accessors'][ai]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    return off, a['count'], a['componentType'], a['type']


def acc_data(d, bin_off, js, ai):
    off, n, ct, typ = acc_meta(js, ai)
    fmt = {5121: ('B', 1), 5123: ('H', 2), 5125: ('I', 4), 5126: ('f', 4)}[ct]
    per = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[typ]
    return np.frombuffer(bytes(d), dtype='<'+fmt[0], count=n*per,
                           offset=bin_off+off).reshape(n, per).copy()


def put_data(d, bin_off, js, ai, arr):
    off, n, ct, typ = acc_meta(js, ai)
    fmt = {5121: ('B', 1), 5123: ('H', 2), 5125: ('I', 4), 5126: ('f', 4)}[ct]
    raw = np.ascontiguousarray(arr, dtype='<'+fmt[0]).tobytes()
    bv = js['bufferViews'][js['accessors'][ai]['bufferView']]
    assert len(raw) == bv['byteLength'], (
        f'byte length mismatch for accessor {ai}')
    d[bin_off+off:bin_off+off+len(raw)] = raw


def repair(path):
    d, js, bin_off = load_glb(path)
    nodes = js['nodes']
    skin = js['skins'][0]
    jnames = [nodes[j]['name'] for j in skin['joints']]
    jindex = {nm: i for i, nm in enumerate(jnames)}
    parent = {}
    children = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
            children.setdefault(i, []).append(c)
    node_to_joint = {ni: i for i, ni in enumerate(skin['joints'])}
    stray = set()
    for nm in EXTRA_STRAY:
        if nm in jindex:
            stray.add(jindex[nm])

    def add_desc(i):
        if i in node_to_joint:
            stray.add(node_to_joint[i])
        for c in children.get(i, []):
            add_desc(c)

    for i, n in enumerate(nodes):
        if n.get('name') in ARM_ROOTS | LEG_ROOTS:
            add_desc(i)
    keep = {jindex[nm] for nm in KEEP if nm in jindex}
    torso_idx = [jindex[nm] for nm in TORSO if nm in jindex]
    # torso joint rest positions from IBMs (column-major)
    ibms = acc_data(d, bin_off, js, skin['inverseBindMatrices'])
    rest = {}
    for i in torso_idx:
        m = ibms[i].reshape(4, 4, order='F')
        rest[i] = np.linalg.inv(m)[:3, 3]
    rest_idx = np.array(list(rest.keys()))
    rest_xyz = np.stack([rest[i] for i in rest_idx])

    # model height + torso half-width (xscale). The |x| < 0.35 cut is
    # essential: at T-pose the arms hang in the torso Y band out to
    # |x| ~0.85 and would inflate xscale to ~3 (v6 computed it from
    # the chest mesh alone, so arms never entered).
    H = 0.0
    torso_x = 0.0
    for m in js['meshes']:
        for p in m['primitives']:
            pos = acc_data(d, bin_off, js, p['attributes']['POSITION'])
            H = max(H, float(pos[:, 1].max()))
    for m in js['meshes']:
        for p in m['primitives']:
            pos = acc_data(d, bin_off, js, p['attributes']['POSITION'])
            band = ((pos[:, 1] > 0.55*H) & (pos[:, 1] < 0.85*H)
                    & (np.abs(pos[:, 0]) < 0.35))
            if band.any():
                torso_x = max(torso_x, float(np.abs(pos[band, 0]).max()))
    xscale = max(torso_x / 0.27, 0.5)
    fy_full, fy_zero = 0.82*H, 0.90*H
    fy_lo_zero, fy_lo_full = 0.58*H, 0.66*H

    total_touched = 0
    total_moved = 0.0
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at:
                continue
            pos = acc_data(d, bin_off, js, at['POSITION'])
            j0 = acc_data(d, bin_off, js, at['JOINTS_0']).astype(np.int64)
            w0 = acc_data(d, bin_off, js, at['WEIGHTS_0']).astype(np.float64)
            # rim verts (boundary edges) keep weights
            rim = set()
            if 'indices' in p:
                idx = acc_data(d, bin_off, js, p['indices']).reshape(-1, 3)
                ecnt = Counter()
                for a, b, c in idx:
                    for u, w in ((a, b), (b, c), (c, a)):
                        ecnt[(min(u, w), max(u, w))] += 1
                for (u, w), n in ecnt.items():
                    if n == 1:
                        rim.add(int(u))
                        rim.add(int(w))
            # nearest torso joint per vert
            diff = pos[:, None, :] - rest_xyz[None, :, :]
            nearest = rest_idx[np.argmin((diff**2).sum(axis=2), axis=1)]
            new_j = j0.copy()
            new_w = w0.copy()
            for v in range(len(pos)):
                x, y, z = pos[v]
                f = ((1.0 - sstep(abs(x), 0.10*xscale, 0.22*xscale))
                     * sstep(z, -0.02, 0.10)
                     * (1.0 - sstep(y, fy_full, fy_zero))
                     * sstep(y, fy_lo_zero, fy_lo_full))
                if f <= 0.0 or v in rim:
                    continue
                js_v = j0[v]
                ws_v = w0[v]
                stray_w = sum(ws_v[k] for k in range(4)
                              if js_v[k] in stray)
                if stray_w <= 0.0:
                    continue
                # redistribute: move f*stray_w to nearest torso joint
                tgt = int(nearest[v])
                wmap = {}
                for k in range(4):
                    jidx = int(js_v[k])
                    w = float(ws_v[k])
                    if jidx in stray:
                        w *= (1.0 - f)
                    if w > 1e-6:
                        wmap[jidx] = wmap.get(jidx, 0.0) + w
                wmap[tgt] = wmap.get(tgt, 0.0) + f * stray_w
                top = sorted(wmap.items(), key=lambda kv: -kv[1])[:4]
                s = sum(w for _, w in top)
                new_j[v] = [t[0] for t in top] + [0]*(4-len(top))
                new_w[v] = [t[1]/s for t in top] + [0.0]*(4-len(top))
                total_touched += 1
                total_moved += f * stray_w
            put_data(d, bin_off, js, at['JOINTS_0'], new_j)
            put_data(d, bin_off, js, at['WEIGHTS_0'],
                     new_w.astype(np.float32))
    open(path, 'wb').write(bytes(d))
    print(f'{path}: H={H:.3f} xscale={xscale:.2f} fy=[{fy_full:.2f},'
          f'{fy_zero:.2f}] fy_lo=[{fy_lo_zero:.2f},{fy_lo_full:.2f}] '
          f'touched={total_touched} moved={total_moved:.1f}')


if __name__ == '__main__':
    for path in sys.argv[1:]:
        repair(path)
