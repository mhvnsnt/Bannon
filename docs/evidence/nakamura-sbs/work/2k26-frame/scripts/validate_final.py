#!/usr/bin/env python3
"""FINAL validation: hips_types_final.json + rootY=0. Per-record metrics +
by-joint breakdown of remaining below-floor violations."""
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
def euler_q(rx, ry, rz):
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))
def axq(axis, deg):
    a = np.array(axis, dtype=float); a /= np.linalg.norm(a)
    r = math.radians(deg) / 2
    return np.array([a[0]*math.sin(r), a[1]*math.sin(r), a[2]*math.sin(r), math.cos(r)])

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
XP90 = axq([1,0,0], 90); XM90 = axq([1,0,0], -90)
TYPES = {k: v['type'] for k, v in json.load(open(f'{FRAME}/output/hips_types_final.json')).items()}

def fk(rec, frame, typ):
    clip = rec['clip']
    wpos, wrot = {}, {}
    for name in ['J_Root'] + [n for n in CHAIN if n != 'J_Root']:
        p = PARENT[name]
        pw = wpos[p] if p in wpos else np.zeros(3)
        pr = wrot[p] if p in wrot else np.array([0, 0, 0, 1.0])
        if name in clip and name in ('J_Hips', 'J_Root'):
            cp = np.array(clip[name]['pos'][frame], dtype=float)
            t = np.array([cp[0], -cp[1], -cp[2]])
            if name == 'J_Root':
                t[1] = 0.0
        else:
            t = REST_T[name]
        if name in clip:
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            lq = qmul(XP90, cq) if (name == 'J_Hips' and typ == 'A') else (
                 qmul(XM90, cq) if (name == 'J_Hips' and typ == 'B') else cq)
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

below = 0; total = 0; maxd = 0.0; pitches = []; contacts = []
worst = []
by_joint = {}
by_joint_depth = {}
print("=== FINAL validation: final types + rootY=0 ===")
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    typ = TYPES[f"m{rec['motionId']} rec{rec['recordIndex']}"]
    n = rec['frames']
    rb = 0; rmax = 0.0; rp, rc = [], []
    for f in range(0, n, 2):
        w = fk(rec, f, typ)
        for jn in CHAIN:
            total += 1
            if w[jn][1] > 5:
                below += 1; rb += 1
                by_joint[jn] = by_joint.get(jn, 0) + 1
                by_joint_depth[jn] = max(by_joint_depth.get(jn, 0.0), float(w[jn][1]))
                if w[jn][1] > maxd:
                    maxd = float(w[jn][1]); worst = [(rec['motionId'], rec['recordIndex'], f, jn, float(w[jn][1]))]
                rmax = max(rmax, float(w[jn][1]))
        if -w['J_Hips'][1] > 85:
            v = w['J_Head'] - w['J_Hips']
            rp.append(math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v), -1, 1))))
            rc.append(min(abs(w['J_Foot_L'][1]), abs(w['J_Foot_R'][1])) < 15)
    pitches += rp; contacts += rc
    pm = float(np.mean(rp)) if rp else float('nan')
    cm = float(np.mean(rc)) if rc else float('nan')
    print(f"  m{rec['motionId']} rec{rec['recordIndex']:4d} [{typ}] below={rb:4d} maxd={rmax:6.1f} standPitch={pm:5.1f} contact={cm:.2f}")
print(f"\nTOTAL: below={100*below/total:.2f}% maxd={maxd:.1f}cm | stand pitch mean={np.mean(pitches):.1f} med={np.median(pitches):.1f} | contact={np.mean(contacts):.2f}")
print("worst joint-sample:", worst)
print("\nbelow-floor counts by joint (threshold 5cm):")
for jn, c in sorted(by_joint.items(), key=lambda kv: -kv[1]):
    print(f"  {jn:16s} {c:5d}  max depth {by_joint_depth[jn]:.1f}cm")
