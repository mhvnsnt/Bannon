#!/usr/bin/env python3
"""FK the decoded clip in GAME space (Y-down, cm) with the CORRECT .mcd
euler order (R = Rz*Ry*Rx, proven by the standing-pose test) and test
rotation hypotheses for the static hold rec559:
  H1a: local = clip quat as-is
  H1b: local = C*clip*C^-1 (180deg-about-X conjugation into game frame)
  H2a: local = clip * rest      H2b: local = clip_conj * rest
  H3a: local = rest * clip      H3b: local = rest * clip_conj
Clip positions are Y-up; converted to game space by (x,-y,-z).
Sane pose: feet y~0, head y~-180, arms out.
"""
import sys, math, json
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
    # R = Rz*Ry*Rx  =>  q = qz * qy * qx
    qx = np.array([math.sin(rx/2), 0, 0, math.cos(rx/2)])
    qy = np.array([0, math.sin(ry/2), 0, math.cos(ry/2)])
    qz = np.array([0, 0, math.sin(rz/2), math.cos(rz/2)])
    return qmul(qz, qmul(qy, qx))

def conj_x180(q):
    # C = 180deg about X: (x,y,z,w) -> (x,-y,-z,w)
    return np.array([q[0], -q[1], -q[2], q[3]])

REST_Q = {n: euler_to_quat(*BONES[n]['rot']) for n in BONES}
REST_T = {n: np.array(BONES[n]['pos'], dtype=float) for n in BONES}

def fk_game(rec, frame, hypo):
    clip = {t['name']: t for t in rec['tracks']}
    wpos, wrot = {}, {}
    for name in ['J_Root'] + [n for n in CHAIN if n != 'J_Root']:
        p = PARENT[name]
        pw = wpos[p] if p in wpos else np.zeros(3)
        pr = wrot[p] if p in wrot else np.array([0, 0, 0, 1.0])
        if name in clip and name in ('J_Hips', 'J_Root'):
            cp = np.array(clip[name]['pos'][frame], dtype=float)
            t = np.array([cp[0], -cp[1], -cp[2]])  # Y-up clip -> Y-down game
        else:
            t = REST_T[name]
        if name in clip:
            cq = np.array(clip[name]['quat'][frame], dtype=float)
            cc = conj_x180(cq)
            rq = REST_Q[name]
            if hypo == 'H1a': lq = cq
            elif hypo == 'H1b': lq = cc
            elif hypo == 'H2a': lq = qmul(cq, rq)
            elif hypo == 'H2b': lq = qmul(cc, rq)
            elif hypo == 'H3a': lq = qmul(rq, cq)
            elif hypo == 'H3b': lq = qmul(rq, cc)
            else: raise ValueError(hypo)
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    return wpos

if __name__ == '__main__':
    rec = json.load(open(f'{WORK}/output/records/m33025_kinshasa-1_rec559.json'))
    print('rec559 frame 0, game space (Y-down; sane = feet y~0, head y~-180):')
    for hypo in ['H1a', 'H1b', 'H2a', 'H2b', 'H3a', 'H3b']:
        w = fk_game(rec, 0, hypo)
        print(f"{hypo}: head={np.round(w['J_Head'],1).tolist()} hips={np.round(w['J_Hips'],1).tolist()} "
              f"footL={np.round(w['J_Foot_L'],1).tolist()} footR={np.round(w['J_Foot_R'],1).tolist()} "
              f"wristL={np.round(w['J_Wrist_L'],1).tolist()} wristR={np.round(w['J_Wrist_R'],1).tolist()}")
