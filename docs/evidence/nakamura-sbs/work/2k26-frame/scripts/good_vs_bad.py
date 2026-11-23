#!/usr/bin/env python3
"""Compare clip quats (axis-angle) at a standing frame between GOOD records
(V1 torso pitch small) and BAD records (V1 torso pitch ~170) to find the
per-record difference. Also prints clip J_Hips Y (standing height check)
and the V1 FK torso pitch per record.
"""
import sys, math, json, glob
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD

MCD_PATH = '/home/hatch/workspace/bannon-2k26-models/mcd-pull/samples/cm_punk_baseModel.mcd'
DEC = '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode'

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
CX90 = axq([1,0,0], -90)

def fk_v1(rec, frame):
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
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            lq = qmul(qinv(CX90), cq) if name == 'J_Hips' else cq
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

KEYS = ['J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R']
print("per record: standing frame (first f with clip hipsY>85), V1 torso pitch, clip quat axis/angle")
print("format: bone: axis/angle  (rest angle in parens)")
for path in sorted(glob.glob(f'{DEC}/output/records/*.json')):
    rec = json.load(open(path))
    clip = {t['name']: t for t in rec['tracks']}
    rec['clip'] = clip
    n = rec['frames']
    # first standing frame
    sf = None
    for f in range(n):
        if clip['J_Hips']['pos'][f][1] > 85:
            sf = f; break
    if sf is None:
        print(f"m{rec['motionId']} rec{rec['recordIndex']:4d}: NO standing frame"); continue
    w = fk_v1(rec, sf)
    v = w['J_Head'] - w['J_Hips']
    pitch = math.degrees(math.acos(np.clip(-v[1]/np.linalg.norm(v), -1, 1)))
    parts = []
    for k in KEYS:
        ax, ang = axis_angle(np.array(clip[k]['quat'][sf]))
        rax, rang = axis_angle(REST_Q[k])
        parts.append(f"{k[2:]}:{np.round(ax,1).tolist()}/{ang:.0f} (r{rang:.0f})")
    print(f"m{rec['motionId']} rec{rec['recordIndex']:4d} f{sf:3d} pitch={pitch:5.1f} hipsY={clip['J_Hips']['pos'][sf][1]:.0f} | {' '.join(parts)}")
