#!/usr/bin/env python3
"""Variant comparison: validate different fix sets on all records (fast,
every 4th frame). Variants:
  V0 no-fix, V1 hips-only (left X-90), V2 greedy-pass fixes,
  V3 refined (current frame_fixes.json).
Also diagnoses J_Root clip quats per record (per-record root flip?).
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
def axq(axis, deg):
    a = np.array(axis, dtype=float); a /= np.linalg.norm(a)
    r = math.radians(deg) / 2
    return np.array([a[0]*math.sin(r), a[1]*math.sin(r), a[2]*math.sin(r), math.cos(r)])
def axis_angle(q):
    q = np.array(q, dtype=float); w = np.clip(q[3], -1, 1)
    ang = 2 * math.acos(abs(w)); s = math.sqrt(max(0.0, 1 - w*w))
    if s < 1e-6: return np.array([1.0, 0, 0]), 0.0
    ax = q[:3] / s
    if w < 0: ax = -ax
    return ax, math.degrees(ang)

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

V1 = {'J_Hips': ('left', axq([1,0,0], -90))}
V2 = {'J_Hips': ('left', axq([1,0,0], -90)),
      'J_Spine1': ('conj', axq([0,1,0], 90)),
      'J_Spine2': ('conj', axq([0,1,0], 90)),
      'J_Chest': ('conj', axq([1,0,0], -90)),
      'J_Neck': ('conj', axq([0,1,0], 180)),
      'J_Leg_L': ('conj', axq([0,0,1], -90)),
      'J_Knee_L': ('conj', axq([1,-1,1], -120)),
      'J_Knee_R': ('right', axq([1,0,0], 180))}
V3 = {}
for name, fx in json.load(open(f'{FRAME}/output/frame_fixes.json')).items():
    if fx['model'] != 'identity':
        V3[name] = (fx['model'], np.array(fx['quat'], dtype=float))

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

RECS = []
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    RECS.append(rec)

def evaluate(fixes, label):
    below = 0; total = 0; maxd = 0.0; pitches = []; contacts = []
    bad = []
    for rec in RECS:
        n = rec['frames']
        rp, rc = [], []
        for f in range(0, n, 4):
            w = fk(rec, f, fixes)
            for jn in CHAIN:
                total += 1
                if w[jn][1] > 5:
                    below += 1; maxd = max(maxd, float(w[jn][1]))
            if -w['J_Hips'][1] > 85:
                v = w['J_Head'] - w['J_Hips']
                rp.append(math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v), -1, 1))))
                rc.append(min(abs(w['J_Foot_L'][1]), abs(w['J_Foot_R'][1])) < 15)
        pitches += rp; contacts += rc
        if rp and np.mean(rp) > 60:
            bad.append(f"m{rec['motionId']}r{rec['recordIndex']}:{np.mean(rp):.0f}")
    print(f"{label}: below={100*below/total:.2f}% maxd={maxd:.0f}cm | stand pitch mean={np.mean(pitches):.1f} med={np.median(pitches):.1f} | contact={np.mean(contacts):.2f} | bad-pitch recs: {', '.join(bad) if bad else 'none'}")

evaluate({}, 'V0 no-fix   ')
evaluate(V1, 'V1 hips-only')
evaluate(V2, 'V2 greedy   ')
evaluate(V3, 'V3 refined  ')

print("\n=== J_Root clip quat per record (frame 0 + mid-frame): axis-angle ===")
for rec in RECS:
    clip = rec['clip']
    n = rec['frames']
    outs = []
    for f in [0, n // 2]:
        q = np.array(clip['J_Root']['quat'][f])
        ax, ang = axis_angle(q)
        outs.append(f"f{f}:{np.round(ax,2).tolist()}/{ang:.0f}d")
    print(f"  m{rec['motionId']} rec{rec['recordIndex']:4d} {' '.join(outs)}")
