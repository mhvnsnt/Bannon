#!/usr/bin/env python3
"""Quick look: clip quat axes at hold frames + FK with hips-only fix.

Prints axis-angle of clip quats (Q1) for key joints at rec559 f0 / rec445 f0,
then FKs rec559 f0 under H1a vs H1a+hips-fix (model left, C=X-90 => local =
X(+90)*clip) and reports joint heights.
"""
import sys, math, json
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
def axis_angle(q):
    q = np.array(q, dtype=float); w = np.clip(q[3], -1, 1)
    ang = 2 * math.acos(abs(w)); s = math.sqrt(max(0.0, 1 - w*w))
    if s < 1e-6: return np.array([1.0, 0, 0]), 0.0
    ax = q[:3] / s
    if w < 0: ax = -ax
    return ax, math.degrees(ang)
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

for fname in ['m33025_kinshasa-1_rec559.json', 'm33025_kinshasa-1_rec445.json']:
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    clip = {t['name']: t for t in rec['tracks']}
    print(f"\n=== {fname} f0: clip quat axis-angle (Q1) vs .mcd rest ===")
    for n in ['J_Root', 'J_Hips', 'J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R',
              'J_Shoulder_L', 'J_Shoulder_R', 'J_Elbow_L', 'J_Elbow_R', 'J_Spine1', 'J_Chest']:
        cq = np.array(clip[n]['quat'][0])
        ax, ang = axis_angle(cq)
        rax, rang = axis_angle(REST_Q[n])
        print(f"  {n:12s} clip axis={np.round(ax,2).tolist()} {ang:6.1f}deg | rest axis={np.round(rax,2).tolist()} {rang:6.1f}deg | rotvec={np.round(clip[n]['rot'][0],3).tolist()}")

def fk(rec, frame, fix=None):
    """fix: dict name -> (model, Cquat) to convert clip->local .mcd."""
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
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            if fix and name in fix:
                model, C = fix[name]
                if model == 'conj': lq = qmul(qinv(C), qmul(cq, C))
                elif model == 'left': lq = qmul(qinv(C), cq)
                else: lq = qmul(cq, qinv(C))
            else:
                lq = cq
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

rec = json.load(open(f'{DEC}/output/records/m33025_kinshasa-1_rec559.json'))
print("\n=== rec559 f0 FK, Y-down cm (sane: feet ~0, head ~-180 if standing; hips -71.7 here) ===")
for label, fix in [('H1a (no fix)', None),
                   ('H1a + hips left X-90', {'J_Hips': ('left', axq([1,0,0], -90))}),
                   ('H1a + hips conj X-90', {'J_Hips': ('conj', axq([1,0,0], -90))}),
                   ('H1a + hips left X+90', {'J_Hips': ('left', axq([1,0,0], 90))})]:
    w = fk(rec, 0, fix)
    hips, head = w['J_Hips'], w['J_Head']
    torso = head - hips
    pitch = math.degrees(math.acos(np.clip(-torso[1]/np.linalg.norm(torso), -1, 1)))
    print(f"  {label}:")
    print(f"    hips={np.round(hips,1).tolist()} head={np.round(head,1).tolist()} torso_len={np.linalg.norm(torso):.1f} pitch_from_vertical={pitch:.1f}deg")
    print(f"    footL={np.round(w['J_Foot_L'],1).tolist()} footR={np.round(w['J_Foot_R'],1).tolist()} kneeL={np.round(w['J_Knee_L'],1).tolist()} kneeR={np.round(w['J_Knee_R'],1).tolist()}")
    print(f"    wristL={np.round(w['J_Wrist_L'],1).tolist()} wristR={np.round(w['J_Wrist_R'],1).tolist()}")
