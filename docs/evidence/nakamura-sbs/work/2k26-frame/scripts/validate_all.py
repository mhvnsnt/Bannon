#!/usr/bin/env python3
"""Validate the solved frame fixes on ALL 37 records (all frames, sampled).

Metrics per record: joints-below-floor count/depth, torso pitch on standing
frames (hips height > 85cm), foot contact on standing frames. Compare
no-fix (H1a) vs solved. A real solution generalizes; an overfit one fails
on dynamic records.
"""
import sys, math, json, glob
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

MCD_PATH = '/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd'
DEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'
FRAME = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-frame'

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
def qinv(q): return np.array([-q[0], -q[1], -q[2], q[3]])
def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))

m = MCD(MCD_PATH)
BONES = {b['name']: b for b in m.bones}
PARENT = {b['name']: (m.bones[b['parent']]['name'] if b['parent'] >= 0 else None) for b in m.bones}
REST_Q = {n: euler_q(*BONES[n]['rot']) for n in BONES}
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}
CHAIN = ['J_Root', 'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head',
         'J_Clavicle_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L',
         'J_Clavicle_R', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
         'J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Toe_L',
         'J_Leg_R', 'J_Knee_R', 'J_Foot_R', 'J_Toe_R']

FIXES_RAW = json.load(open(f'{FRAME}/output/frame_fixes.json'))
FIXES = {}
for name, fx in FIXES_RAW.items():
    if fx['model'] == 'identity': continue
    FIXES[name] = (fx['model'], np.array(fx['quat'], dtype=float))

def apply_fix(cq, fix):
    if fix is None: return cq
    model, C = fix
    if model == 'left': return qmul(qinv(C), cq)
    if model == 'right': return qmul(cq, qinv(C))
    return qmul(qinv(C), qmul(cq, C))

def fk(rec, frame, fixes):
    clip = rec['clip']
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
            lq = apply_fix(np.array(clip[name]['quat'][frame], dtype=float), fixes.get(name))
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

def evaluate(fixes, label):
    print(f"\n=== {label} ===")
    tot = {'below': 0, 'samples': 0, 'maxdepth': 0.0, 'pitch': [], 'footcontact': [], 'standframes': 0}
    per = {}
    for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
        rec = json.load(open(path))
        rec['clip'] = {t['name']: t for t in rec['tracks']}
        n = rec['frames']
        below = 0; maxd = 0.0; pitches = []; contacts = []; stand = 0
        for f in range(0, n, 2):
            w = fk(rec, f, fixes)
            for jn in CHAIN:
                if w[jn][1] > 5:
                    below += 1
                    maxd = max(maxd, float(w[jn][1]))
            hips_h = -w['J_Hips'][1]  # Y-down -> height
            if hips_h > 85:
                stand += 1
                v = w['J_Head'] - w['J_Hips']
                pitches.append(math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v), -1, 1))))
                contacts.append(min(abs(w['J_Foot_L'][1]), abs(w['J_Foot_R'][1])) < 15)
        key = f"m{rec['motionId']} rec{rec['recordIndex']}"
        per[key] = {'below': below, 'maxdepth': round(maxd, 1),
                    'stand': stand, 'pitch_mean': round(float(np.mean(pitches)), 1) if pitches else None,
                    'contact': round(float(np.mean(contacts)), 2) if contacts else None}
        tot['below'] += below; tot['samples'] += n // 2
        tot['maxdepth'] = max(tot['maxdepth'], maxd)
        tot['pitch'] += pitches; tot['footcontact'] += contacts; tot['standframes'] += stand
    print(f"  TOTAL: joint-samples below floor(>5cm): {tot['below']} / {tot['samples']*len(CHAIN)} "
          f"({100*tot['below']/(tot['samples']*len(CHAIN)):.2f}%), max depth {tot['maxdepth']:.1f}cm")
    print(f"  standing frames: {tot['standframes']}, mean torso pitch {np.mean(tot['pitch']):.1f}deg "
          f"(median {np.median(tot['pitch']):.1f}), foot contact frac {np.mean(tot['footcontact']):.2f}")
    for k, v in per.items():
        print(f"  {k:22s} below={v['below']:4d} maxd={v['maxdepth']:6.1f} stand={v['stand']:3d} "
              f"pitch={v['pitch_mean']} contact={v['contact']}")
    return tot

evaluate({}, 'H1a NO-FIX (baseline)')
evaluate(FIXES, 'SOLVED (fk_opt frame_fixes.json)')
