#!/usr/bin/env python3
"""repair_pac_shoulder.py — fix the .pac position-remap shoulder defect.

THE DEFECT (found by eye-checking Iron Tusk's idle render, 2026-11-22):
the named retarget's position remap assigns each .pac m* joint to the
nearest core deformer by CENTROID distance. Chest/pec verts near the
shoulder landed on J_Shoulder (193 mass/side). When the idle pose
rotates J_Shoulder ~60 deg (arm drops from T-pose), those chest verts
swing with the arm and the chest pinches/collapses.

THE FIX (v7 — a weight FALLOFF, not a reassignment): the arm's
influence must fall off with distance from the arm segment. For every
vert with J_Shoulder weight w: keep = 1 inside the 8 cm arm cylinder,
falling linearly to 0 at 20 cm off-axis; the removed w*(1-keep) goes
to the nearest torso joint (J_Chest / J_Clavicle / J_Spine2 by 3D
distance). Adjacent verts have similar d_arm, so similar keep — no
hard boundary anywhere, smooth neighbourhoods stay smooth.

WHY (the v2-v6 lesson, learned the hard way 2026-11-22):
the v1 retarget's deltoid/arm weights are SMOOTH shoulder/elbow splits
(e.g. vert 236: J_Elbow 0.66 + J_Shoulder 0.34, neighbours all similar
blends) and are CORRECT — do not touch them.
  - v2 moved the cap to H_Delt_L_1: SPIKED (the helper stays at rest in
    Blender and in any engine that doesn't solve helpers, so outer cap
    verts float where the T-pose arm was). Cap stays on J_Shoulder.
  - v3/v4/v5 moved upper-arm J_Shoulder weight to J_Elbow with a hard
    d_arm < 0.10 cutoff: SPIKED WORSE. The cutoff sliced through smooth
    neighbourhoods — vert 236 (d_arm 0.0996) went to the arm while its
    2 cm-distant neighbour 116 (d_arm 0.105) went to the torso, so one
    swung 21 cm while the other stayed, stretching tris 16 cm into
    visible flaps. The stage-2 junction blend couldn't reunite them
    (both sat outside its t<=0.15 band). The spikes in v2-v5 were
    CREATED BY THE REPAIR, not by the retarget.
  - v6 (torso-only move, t < 0.02) fixed the chest pinch and the
    deltoid, but MISSED the rear shoulder patch: a smooth patch of
    lat-insertion verts (sub01 verts 1621/754, d_arm ~0.18, 0.8-1.0
    shoulder) sits BELOW the joint, so the down-tilted arm axis gives
    them positive t (0.034) and the t-rule skipped them. They swing as
    a rigid patch and tear 15 cm at their medial edge. The d_arm
    falloff catches them (keep ~0.17) AND the chest (keep 0-0.4) in one
    gradient, with no hard boundary to slice.
Only J_Shoulder weights are touched; J_Elbow splits are left alone.

Rewrites JOINTS_0/1 + WEIGHTS_0/1 accessor bytes IN PLACE (same sizes,
same offsets). Merges duplicate target entries in a set; renormalizes
each vertex's 8 weights to sum 1.0. Prints a per-category report.

Usage: python3 repair_pac_shoulder.py <in.glb> <out.glb>
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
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
    jidx = {n: k for k, n in enumerate(names)}
    W = joint_worlds(js)
    jpos = {n: W[joints[jidx[n]]][:3, 3] for n in
            ['J_Shoulder_L', 'J_Shoulder_R', 'J_Elbow_L', 'J_Elbow_R',
             'J_Chest', 'J_Clavicle_L', 'J_Clavicle_R', 'J_Spine2']
            if n in jidx}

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

    report = {}
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            sets = []
            for js_name, ws_name in (('JOINTS_0', 'WEIGHTS_0'),
                                     ('JOINTS_1', 'WEIGHTS_1')):
                if js_name not in at:
                    continue
                J = acc_data(at[js_name]).astype(np.int64)
                Wa = js['accessors'][at[ws_name]]
                Wd = acc_data(at[ws_name]).astype(np.float64)
                norm_u8 = Wa['componentType'] == 5121
                if norm_u8:
                    Wd = Wd / 255.0
                sets.append((js_name, ws_name, J, Wd, norm_u8))
            moved = False
            for side in ('L', 'R'):
                sh = jidx[f'J_Shoulder_{side}']
                S = jpos[f'J_Shoulder_{side}']
                E = jpos[f'J_Elbow_{side}']
                a = E - S
                seg_len = np.linalg.norm(a)
                a = a / seg_len
                # v7 falloff: keep = 1 inside the 8 cm arm cylinder,
                # 0 at 20 cm off-axis, linear between. The removed
                # weight goes to the nearest torso joint.
                rel = pos - S
                t = rel @ a
                tc = np.clip(t, 0.0, seg_len)
                closest = S + np.outer(tc, a)
                d_arm = np.linalg.norm(pos - closest, axis=1)
                keep = np.clip((0.20 - d_arm) / (0.20 - 0.08), 0.0, 1.0)
                torso_names = ['J_Chest', f'J_Clavicle_{side}', 'J_Spine2']
                torso_idx = [jidx[n] for n in torso_names]
                torso_xyz = np.stack([jpos[n] for n in torso_names])
                d_torso = np.linalg.norm(
                    pos[:, None, :] - torso_xyz[None, :, :], axis=2)
                torso_tgt = np.array(torso_idx)[np.argmin(d_torso, axis=1)]
                for (js_name, ws_name, J, Wd, norm_u8) in sets:
                    hit = (J == sh) & (Wd > 0) & (keep < 1.0)[:, None]
                    if not hit.any():
                        continue
                    moved = True
                    rows, cols = np.where(hit)
                    for r, c in zip(rows, cols):
                        w = Wd[r, c]
                        k = keep[r]
                        move_w = w * (1.0 - k)
                        if move_w < 1e-6:
                            continue
                        tgt = torso_tgt[r]
                        key = (side, 'falloff->torso')
                        report[key] = report.get(key, [0, 0.0])
                        report[key][0] += 1
                        report[key][1] += move_w
                        Wd[r, c] = w * k
                        dup = np.where((J[r] == tgt) & (Wd[r] > 0))[0]
                        if len(dup):
                            Wd[r, dup[0]] += move_w
                        else:
                            # place the moved weight in a free slot of
                            # either set, else overwrite the (now tiny)
                            # shoulder slot only if keep is ~0
                            placed = False
                            for (_, _, J2, Wd2, _) in sets:
                                free = np.where(Wd2[r] <= 0)[0]
                                if len(free):
                                    fc = int(free[0])
                                    J2[r, fc] = tgt
                                    Wd2[r, fc] = move_w
                                    placed = True
                                    break
                            if not placed and k < 1e-6:
                                J[r, c] = tgt
                                Wd[r, c] = move_w
                            elif not placed:
                                # no free slot and keep > 0: fold the
                                # moved share back (blend lost for
                                # this one vert, mass preserved)
                                Wd[r, c] = w
            if not moved:
                continue
            # renormalize each vertex across both sets to sum 1.0
            totals = np.zeros(len(pos))
            for (_, _, _, Wd, _) in sets:
                totals += Wd.sum(1)
            bad = (totals < 0.99) | (totals > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad sums '
                      f'after repair (min {totals.min():.3f} max {totals.max():.3f})')
                sys.exit(1)
            for (js_name, ws_name, J, Wd, norm_u8) in sets:
                Wd /= totals[:, None]
                j_off = acc_off(at[js_name])
                w_off = acc_off(at[ws_name])
                jt = js['accessors'][at[js_name]]['componentType']
                jdt = np.uint8 if jt == 5121 else np.uint16
                raw[bin_off + j_off:bin_off + j_off + J.size * jdt(1).nbytes] = \
                    J.astype(jdt).tobytes()
                if norm_u8:
                    raw[bin_off + w_off:bin_off + w_off + Wd.size] = (
                        np.round(Wd * 255).astype(np.uint8).tobytes())
                else:
                    raw[bin_off + w_off:bin_off + w_off + Wd.size * 4] = (
                        Wd.astype(np.float32).tobytes())
    open(dst, 'wb').write(bytes(raw))
    print('shoulder repair report (side, category): verts, mass')
    total_v = total_m = 0
    for (side, cat), (nv, mass) in sorted(report.items()):
        print(f'  {side} {cat}: {nv} weights, {mass:.1f} mass')
        total_v += nv
        total_m += mass
    print(f'TOTAL: {total_v} weights moved, {total_m:.1f} mass -> {dst}')


if __name__ == '__main__':
    main()
