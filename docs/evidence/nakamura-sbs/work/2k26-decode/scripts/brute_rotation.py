#!/usr/bin/env python3
"""Brute-force the clip rotation conversion: which combination of
  - quat rule: Q1 half-angle (Aurora) vs Q2 full-angle
  - axis permutation of the rot-vec (6)
  - conjugation: none / X180 / Y180 / Z180
  - absolute vs delta-from-rest (rest*clip, clip*rest)
yields plausible poses (feet near ground, head above hips, torso upright,
arms symmetric) on near-static frames?
"""
import sys, math, json, itertools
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

def euler_to_quat(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))

REST_Q = {n: euler_to_quat(*BONES[n]['rot']) for n in BONES}
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}

def rotvec_to_quat(v, rule):
    v = np.array(v, dtype=float)
    ln = np.linalg.norm(v)
    if ln < 1e-9: return np.array([0, 0, 0, 1.0])
    if rule == 'Q1':  # len = half-angle
        s = math.sin(ln) / ln
        return np.array([s*v[0], s*v[1], s*v[2], math.cos(ln)])
    else:  # Q2: len = full angle
        s = math.sin(ln/2) / ln
        return np.array([s*v[0], s*v[1], s*v[2], math.cos(ln/2)])

CONJ = {
    'none': lambda q: q,
    'X180': lambda q: np.array([q[0], -q[1], -q[2], q[3]]),
    'Y180': lambda q: np.array([-q[0], q[1], -q[2], q[3]]),
    'Z180': lambda q: np.array([-q[0], -q[1], q[2], q[3]]),
}
PERMS = list(itertools.permutations([0, 1, 2]))

def fk(rec, frame, rule, perm, conj, mode):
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
        if name in clip:
            rv = np.array(clip[name]['rot'][frame], dtype=float)
            rv = np.array([rv[perm[0]], rv[perm[1]], rv[perm[2]]])
            cq = CONJ[conj](rotvec_to_quat(rv, rule))
            rq = REST_Q[name]
            if mode == 'abs': lq = cq
            elif mode == 'rest*clip': lq = qmul(rq, cq)
            elif mode == 'clip*rest': lq = qmul(cq, rq)
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

def score(w):
    # Y-down game space: ground y=0, up = negative y.
    hips, head = w['J_Hips'], w['J_Head']
    fl, fr = w['J_Foot_L'], w['J_Foot_R']
    wl, wr = w['J_Wrist_L'], w['J_Wrist_R']
    # 1. at least one foot near ground (within 25cm)
    foot = min(abs(fl[1]), abs(fr[1]))
    # 2. head above hips by ~85cm (upright torso)
    head_above = -(head[1] - hips[1])
    # 3. head horizontally near hips (torso vertical)
    horiz = math.hypot(head[0]-hips[0], head[2]-hips[2])
    # 4. arm symmetry (mirror x)
    sym = np.linalg.norm(np.array([wl[0], wl[1], wl[2]]) - np.array([-wr[0], wr[1], wr[2]]))
    return foot, abs(head_above - 85), horiz, sym

TESTS = [
    ('m33025_kinshasa-1_rec559.json', 0),
    ('m33025_kinshasa-1_rec518.json', 113),
    ('m33025_kinshasa-1_rec518.json', 170),
    ('m33025_kinshasa-1_rec445.json', 0),
    ('m42582_kinshasa-2_rec207.json', 185),
]
recs = [(json.load(open(f'{WORK}/output/records/{f}')), fr) for f, fr in TESTS]

results = []
for rule in ['Q1', 'Q2']:
    for perm in PERMS:
        for conj in CONJ:
            for mode in ['abs', 'rest*clip', 'clip*rest']:
                tot = np.zeros(4)
                for rec, fr in recs:
                    w = fk(rec, fr, rule, perm, conj, mode)
                    tot += np.array(score(w))
                avg = tot / len(recs)
                # combined: weight foot + head-height + horizontal + symmetry
                combined = avg[0] + avg[1] + avg[2] + 0.5 * avg[3]
                results.append((combined, rule, perm, conj, mode, avg))
results.sort(key=lambda r: r[0])
print('top 12 combos (combined, rule, perm, conj, mode, [foot, headH, horiz, sym]):')
for r in results[:12]:
    print(f'  {r[0]:7.1f} {r[1]} perm={r[2]} {r[3]:5s} {r[4]:10s} avg={np.round(r[5],1).tolist()}')
print('...')
print('H1b equivalent (Q1, identity perm, X180, abs):')
for r in results:
    if r[1] == 'Q1' and r[2] == (0, 1, 2) and r[3] == 'X180' and r[4] == 'abs':
        print(f'  {r[0]:7.1f} avg={np.round(r[5],1).tolist()} rank={[i for i, x in enumerate(results) if x is r][0]+1}/{len(results)}')
