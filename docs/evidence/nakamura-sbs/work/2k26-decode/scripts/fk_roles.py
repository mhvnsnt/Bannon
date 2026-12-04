#!/usr/bin/env python3
"""Per-record FK world-space role evidence under H1a (Q1 half-angle quats,
no conjugation, absolute; positions Y-up cm -> game by (x,-y,-z)).
Reports: root travel, hips height trajectory, torso pitch (head vs hips),
foot heights. Role guesses are marked as guesses.
"""
import sys, math, json, glob, os
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

WORK = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'
m = MCD('/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd')
BONES = {b['name']: b for b in m.bones}
PARENT = {b['name']: (m.bones[b['parent']]['name'] if b['parent'] >= 0 else None) for b in m.bones}
CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']

def qmul(a, b):
    ax, ay, az, aw = a; bx, by, bz, bw = b
    return np.array([aw*bx + ax*bw + ay*bz - az*by,
                     aw*by - ax*bz + ay*bw + az*bx,
                     aw*bz + ax*by - ay*bx + az*bw,
                     aw*bw - ax*bx - ay*by - az*bz])

def qrot(q, v):
    x, y, z, w = q
    t = 2.0 * np.cross([x, y, z], v)
    return v + w * t + np.cross([x, y, z], t)

def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))

REST_Q = {n: euler_q(*BONES[n]['rot']) for n in BONES}
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}

def fk_world(rec, frame):
    """World positions in Y-UP cm (game Y-down negated for readability)."""
    clip = {t['name']: t for t in rec['tracks']}
    wpos, wrot = {}, {}
    for name in ['J_Root'] + [n for n in CHAIN if n != 'J_Root']:
        p = PARENT[name]
        pw = wpos[p] if p in wpos else np.zeros(3)
        pr = wrot[p] if p in wrot else np.array([0, 0, 0, 1.0])
        if name in clip and name in ('J_Hips', 'J_Root'):
            cp = np.array(clip[name]['pos'][frame], dtype=float)
            t = np.array([cp[0], -cp[1], -cp[2]])
        else:
            t = REST_T[name]
        lq = np.array(clip[name]['quat'][frame], dtype=float) if name in clip else REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    # convert game (Y-down) -> Y-up for reporting: (x,-y,-z)
    return {n: np.array([p[0], -p[1], -p[2]]) for n, p in wpos.items()}

results = {}
for path in sorted(glob.glob(f'{WORK}/output/records/*.json')):
    rec = json.load(open(path))
    key = f"m{rec['motionId']} rec{rec['recordIndex']}"
    n = rec['frames']
    step = max(1, n // 24)
    hips_h, head_h, foot_min, pitch, root_xz = [], [], [], [], []
    prev_root = None
    travel = 0.0
    for f in range(0, n, step):
        w = fk_world(rec, f)
        hips_h.append(w['J_Hips'][1]); head_h.append(w['J_Head'][1])
        foot_min.append(min(w['J_Foot_L'][1], w['J_Foot_R'][1]))
        v = w['J_Head'] - w['J_Hips']
        pitch.append(math.degrees(math.acos(np.clip(v[1] / (np.linalg.norm(v) + 1e-9), -1, 1))))
        r = w['J_Root']
        root_xz.append((r[0], r[2]))
        if prev_root is not None:
            travel += math.hypot(r[0] - prev_root[0], r[2] - prev_root[2])
        prev_root = r
    results[key] = {
        'motion': rec['motionName'], 'frames': n,
        'root_travel': round(travel, 1),
        'root_start': [round(v, 1) for v in root_xz[0]],
        'root_end': [round(v, 1) for v in root_xz[-1]],
        'hips_h_start': round(hips_h[0], 1), 'hips_h_min': round(min(hips_h), 1),
        'hips_h_max': round(max(hips_h), 1), 'hips_h_end': round(hips_h[-1], 1),
        'head_h_min': round(min(head_h), 1), 'head_h_max': round(max(head_h), 1),
        'foot_min_overall': round(min(foot_min), 1),
        'foot_contact_frac': round(sum(1 for x in foot_min if abs(x) < 15) / len(foot_min), 2),
        'pitch_mean': round(float(np.mean(pitch)), 1), 'pitch_max': round(max(pitch), 1),
        'pitch_start': round(pitch[0], 1), 'pitch_end': round(pitch[-1], 1),
    }

for k, r in results.items():
    print(f"{k} {r['motion']} {r['frames']}f: travel={r['root_travel']}cm root {r['root_start']}->{r['root_end']} | "
          f"hipsH {r['hips_h_start']}->{r['hips_h_end']} (min {r['hips_h_min']}, max {r['hips_h_max']}) | "
          f"headH [{r['head_h_min']},{r['head_h_max']}] footMin {r['foot_min_overall']} contact {r['foot_contact_frac']} | "
          f"pitch mean {r['pitch_mean']} max {r['pitch_max']} ({r['pitch_start']}->{r['pitch_end']})")
json.dump(results, open(f'{WORK}/output/fk-role-evidence.json', 'w'), indent=2)
print('wrote output/fk-role-evidence.json')
