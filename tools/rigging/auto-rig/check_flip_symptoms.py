#!/usr/bin/env python3
"""Check the retargeted Locomotive GLBs for flip_2k26.py-bug SYMPTOMS.

Context (2026-11-22, perfect-rigs lane): flip_2k26.py's endswith-only
L/R test missed 46 mid-name bones (*_L_stub, H_*_L_* helpers), leaving
the leg ones on the WRONG side (J_Toe_L_stub 0.457 m from its foot
instead of 0.253 m) — the cause of 0.8 m boot spikes and rods in clip
poses. The parent asked this lane to re-flip + re-verify.

This lane's pipeline NEVER runs flip_2k26.py (verified: zero references
in the workdir; the reference skeleton comes verbatim from the fixed
Cody, converted by the skinning lane's ZYX-fixed mcd2glb.py; weights
transfer by EXACT name match — no L/R inference anywhere). Re-flipping
already-upright models would BREAK them. What matters is whether the
SYMPTOMS are present in the outputs, so this script measures them
directly on the 7 retargeted GLBs:

 1. SIDE: every L joint at +X / R joint at -X (or at least mirrored:
    L.x ~= -R.x), for all 46 mid-name joints + the endswith joints.
 2. TOE STUBS: each toe stub nearer its OWN foot than the other foot
    (bug symptom: 0.457 m from own foot).
 3. STUB WEIGHTS: weighted-vert centroid distance for every stub joint
    (a wrong-sided stub's verts sit ~0.4 m+ away).
 4. HAND->THIGH: verts near a wrist weighted to a leg joint (Viper's
    defect: 39 hand verts weighted to thigh bones -> rods at rest).
 5. FACE SPREAD: triangles with max edge > 0.5 m (fingertips fused to
    the thigh in the source mesh -> 0.3 m wires on arm bend).

Usage: python3 tools/check_flip_symptoms.py [glb ...]
Exit 0 = all checks pass on all files; exit 1 = any symptom found.
"""
import json, math, os, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from retarget_named import load_glb, acc_array, joint_world_positions

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_HERE = os.path.dirname(os.path.abspath(__file__))
# core175.json: next to this script in the repo (tools/rigging/auto-rig/),
# else the lane workdir's tools/ copy, else the Sting lane's original.
for _cand in (os.path.join(_HERE, 'core175.json'),
              os.path.join(WORK, 'tools', 'core175.json'),
              os.path.expanduser('~/workspace/bannon-sting-rig/core175.json')):
    if os.path.exists(_cand):
        CORE = json.load(open(_cand))
        break
else:
    raise SystemExit('core175.json not found')
CORE = CORE if isinstance(CORE, list) else CORE.get('joints')

LEG_JOINTS = {'J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R', 'J_Foot_L',
              'J_Foot_R', 'J_Toe_L', 'J_Toe_R', 'J_Toe_L_stub', 'J_Toe_R_stub',
              'H_Toe_L_stub', 'H_Toe_R_stub', 'H_Hip_L_OS1', 'H_Hip_R_OS1',
              'H_Kn_L_OS01', 'H_Kn_L_OS02', 'H_Kn_R_OS01', 'H_Kn_R_OS02'}


def check_file(path):
    j, b = load_glb(path)
    nodes = j['nodes']
    names = [n.get('name', '') for n in nodes]
    wpos = joint_world_positions(j)  # node idx -> 4x4 matrix
    name_pos = {names[i]: wpos[i][:3, 3] for i in wpos if names[i]}
    problems = []
    notes = []

    # FRAME GATE (same principle as retarget_named.py): on an INVERTED
    # source skeleton (J_Head y < 1.0 — the .mdl sources) the joint
    # positions are meaningless vs the upright mesh: the SIDE check reads
    # the inversion itself (L/R look swapped), and the stub-weight /
    # hand-thigh checks compare inverted joints to upright verts. Those
    # three are NOT APPLICABLE there — only the toe-stub check (relative
    # distances, both points inverted together) and the face-spread check
    # (pure geometry) mean anything. An inverted source is NOT a flip-bug
    # symptom: no flip was ever applied to it. The retarget discards
    # source skeletons entirely, so source inversion cannot reach the
    # outputs (verified: all 7 outputs are upright + CLEAN).
    head_y = float(name_pos['J_Head'][1]) if 'J_Head' in name_pos else 99.0
    inverted = head_y < 1.0
    if inverted:
        notes.append(f'INVERTED SOURCE (J_Head y={head_y:.3f} m): checks '
                     f'1/3/4 not applicable — see frame gate')

    # --- 1. SIDE: L at +X, R at -X (character left = +X) ---
    if not inverted:
        side_bad = []
        for n in CORE:
            if n not in name_pos:
                continue
            is_L = n.endswith('_L') or '_L_' in n
            is_R = n.endswith('_R') or '_R_' in n
            if is_L and not is_R:
                if name_pos[n][0] < -0.01:
                    side_bad.append((n, round(float(name_pos[n][0]), 3)))
            elif is_R and not is_L:
                if name_pos[n][0] > 0.01:
                    side_bad.append((n, round(float(name_pos[n][0]), 3)))
        if side_bad:
            problems.append(f'SIDE: {len(side_bad)} joints on the wrong side: {side_bad[:8]}')

    # --- 2. TOE STUBS: nearer own foot than the other foot ---
    for stub, own, other in [('J_Toe_L_stub', 'J_Foot_L', 'J_Foot_R'),
                             ('J_Toe_R_stub', 'J_Foot_R', 'J_Foot_L'),
                             ('H_Toe_L_stub', 'J_Foot_L', 'J_Foot_R'),
                             ('H_Toe_R_stub', 'J_Foot_R', 'J_Foot_L')]:
        if stub in name_pos and own in name_pos and other in name_pos:
            d_own = float(np.linalg.norm(name_pos[stub] - name_pos[own]))
            d_other = float(np.linalg.norm(name_pos[stub] - name_pos[other]))
            if d_own > d_other:
                problems.append(f'TOE-STUB: {stub} nearer the OTHER foot '
                                f'(own {d_own:.3f} m, other {d_other:.3f} m)')
            elif d_own > 0.35:
                problems.append(f'TOE-STUB: {stub} {d_own:.3f} m from its own '
                                f'foot (bug symptom is 0.457 m)')

    # --- gather skin weights + positions for checks 3-5 ---
    skin = j['skins'][0]
    joint_idx = skin['joints']
    joint_names = [names[i] for i in joint_idx]
    pos_all, w_all, j_all = [], [], []
    max_edge = 0.0
    n_long_tris = 0
    for mesh in j['meshes']:
        for prim in mesh['primitives']:
            pos = acc_array(j, b, prim['attributes']['POSITION']).astype(np.float64)
            ji = acc_array(j, b, prim['attributes']['JOINTS_0'])
            w = acc_array(j, b, prim['attributes']['WEIGHTS_0']).astype(np.float64)
            if 'JOINTS_1' in prim['attributes']:
                ji1 = acc_array(j, b, prim['attributes']['JOINTS_1'])
                w1 = acc_array(j, b, prim['attributes']['WEIGHTS_1']).astype(np.float64)
                ji = np.concatenate([ji, ji1], axis=1)
                w = np.concatenate([w, w1], axis=1)
            pos_all.append(pos)
            w_all.append(w)
            j_all.append(ji)
            if 'indices' in prim:
                idx = acc_array(j, b, prim['indices']).reshape(-1, 3)
                tri = pos[idx]  # (T,3,3)
                e01 = np.linalg.norm(tri[:, 0] - tri[:, 1], axis=1)
                e12 = np.linalg.norm(tri[:, 1] - tri[:, 2], axis=1)
                e20 = np.linalg.norm(tri[:, 2] - tri[:, 0], axis=1)
                emax = np.maximum(np.maximum(e01, e12), e20)
                max_edge = max(max_edge, float(emax.max()))
                n_long_tris += int((emax > 0.5).sum())
    # pad JOINTS/WEIGHTS to a uniform width (sources mix 4- and
    # 8-influence prims; the retarget always writes both sets)
    width = max(a.shape[1] for a in w_all)
    w_all = [np.pad(a, ((0, 0), (0, width - a.shape[1]))) for a in w_all]
    j_all = [np.pad(a, ((0, 0), (0, width - a.shape[1]))) for a in j_all]
    pos = np.concatenate(pos_all)
    w = np.concatenate(w_all)
    ji = np.concatenate(j_all)

    # --- 3. STUB WEIGHTS: weighted-vert centroid distance ---
    # (not applicable on inverted sources — see frame gate)
    if not inverted:
        for s in [n for n in CORE if 'stub' in n]:
            if s not in joint_names:
                continue
            col = joint_names.index(s)
            mask = (ji == col)
            weights = np.where(mask, w, 0.0).sum(axis=1)
            nz = weights > 0.01
            if nz.sum() == 0:
                continue
            centroid = (pos[nz] * weights[nz, None]).sum(axis=0) / weights[nz].sum()
            d = float(np.linalg.norm(centroid - name_pos[s]))
            if d > 0.35:
                problems.append(f'STUB-WEIGHT: {s} centroid {d:.3f} m from joint '
                                f'({int(nz.sum())} verts)')

    # --- 4. HAND->THIGH: verts near a wrist weighted to a leg joint ---
    # (not applicable on inverted sources — see frame gate)
    if not inverted:
        wrist_L = name_pos.get('J_Wrist_L')
        wrist_R = name_pos.get('J_Wrist_R')
        if wrist_L is not None and wrist_R is not None:
            d_wrist = np.minimum(np.linalg.norm(pos - wrist_L, axis=1),
                                 np.linalg.norm(pos - wrist_R, axis=1))
            near_hand = d_wrist < 0.20
            # top-weight joint per vertex
            top = ji[np.arange(len(pos)), w.argmax(axis=1)]
            top_names = np.array([joint_names[t] if t < len(joint_names) else '' for t in top])
            leg_mask = np.array([t in LEG_JOINTS for t in top_names])
            bad = near_hand & leg_mask & (w.max(axis=1) > 0.1)
            if bad.sum() > 0:
                ex = [(top_names[i], round(float(w[i].max()), 2),
                       round(float(d_wrist[i]), 3)) for i in np.where(bad)[0][:5]]
                problems.append(f'HAND-THIGH: {int(bad.sum())} hand-region verts '
                                f'top-weighted to leg joints: {ex}')

    # --- 5. FACE SPREAD ---
    if n_long_tris > 0:
        problems.append(f'FACE-SPREAD: {n_long_tris} triangles with max edge '
                        f'> 0.5 m (max edge {max_edge:.3f} m)')

    return problems, {'max_edge': max_edge, 'n_long_tris': n_long_tris,
                      'notes': notes}


def main():
    files = sys.argv[1:]
    if not files:
        files = sorted(os.path.join(WORK, 'rigged', f)
                       for f in os.listdir(os.path.join(WORK, 'rigged'))
                       if f.endswith('.glb'))
    all_ok = True
    for path in files:
        problems, stats = check_file(path)
        base = os.path.basename(path)
        if problems:
            all_ok = False
            print(f'{base}: SYMPTOMS FOUND')
            for p in problems:
                print(f'  - {p}')
        else:
            print(f'{base}: CLEAN (max tri edge {stats["max_edge"]:.3f} m, '
                  f'{stats["n_long_tris"]} tris > 0.5 m)')
        for nt in stats.get('notes', []):
            print(f'  NOTE: {nt}')
    print('RESULT: ' + ('ALL CLEAN' if all_ok else 'SYMPTOMS FOUND'))
    return 0 if all_ok else 1


if __name__ == '__main__':
    sys.exit(main())
