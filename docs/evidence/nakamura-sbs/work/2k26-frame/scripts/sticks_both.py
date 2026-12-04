#!/usr/bin/env python3
"""Diagnostic stick renders (INTERNAL ONLY, never proof) for ambiguous hips
types: A row vs B row, yaw-normalized side profile, rootY=0.
Records: 238, 21, 563, 310, 1239, 1248, 1131, 1245.
"""
import sys, math, json
sys.path.insert(0, '/home/hatch/workspace/bannon-2k26-models/tools')
import numpy as np
from mcd import MCD
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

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
SEGMENTS = [('J_Root', 'J_Hips'), ('J_Hips', 'J_Spine1'), ('J_Spine1', 'J_Spine2'),
            ('J_Spine2', 'J_Chest'), ('J_Chest', 'J_Neck'), ('J_Neck', 'J_Head'),
            ('J_Chest', 'J_Clavicle_L'), ('J_Clavicle_L', 'J_Shoulder_L'),
            ('J_Shoulder_L', 'J_Elbow_L'), ('J_Elbow_L', 'J_Wrist_L'),
            ('J_Chest', 'J_Clavicle_R'), ('J_Clavicle_R', 'J_Shoulder_R'),
            ('J_Shoulder_R', 'J_Elbow_R'), ('J_Elbow_R', 'J_Wrist_R'),
            ('J_Hips', 'J_Leg_L'), ('J_Leg_L', 'J_Knee_L'), ('J_Knee_L', 'J_Foot_L'),
            ('J_Foot_L', 'J_Toe_L'),
            ('J_Hips', 'J_Leg_R'), ('J_Leg_R', 'J_Knee_R'), ('J_Knee_R', 'J_Foot_R'),
            ('J_Foot_R', 'J_Toe_R')]
XP90 = axq([1,0,0], 90); XM90 = axq([1,0,0], -90)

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
    return wpos, wrot['J_Root']

def load(fname):
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    return rec

def draw_profile(ax, w, rootq, title):
    # rotate XZ by -yaw so the character faces -Z in the plot (true profile)
    yaw = 2 * math.atan2(rootq[1], rootq[3])
    c, s = math.cos(-yaw), math.sin(-yaw)
    def P(p):
        x, y, z = p - w['J_Root']
        return np.array([c*x - s*z, y, s*x + c*z])
    for a, b in SEGMENTS:
        pa, pb = P(w[a]), P(w[b])
        ax.plot([pa[2], pb[2]], [-pa[1], -pb[1]], 'b-', lw=1.5)
    for n, p in w.items():
        pp = P(p)
        ax.plot([pp[2]], [-pp[1]], 'ro', ms=2)
    # head marker: bigger dot at head
    ph = P(w['J_Head'])
    ax.plot([ph[2]], [-ph[1]], 'go', ms=6)
    ax.axhline(0, color='g', lw=1)
    ax.set_title(title, fontsize=8)
    ax.set_aspect('equal'); ax.grid(True, alpha=0.3)
    ax.set_xlim(-250, 250); ax.set_ylim(-60, 220)

CASES = [
    'm33025_kinshasa-1_rec238.json',
    'm33400_kinshasa-3_rec21.json',
    'm33025_kinshasa-1_rec563.json',
    'm50821_landslide_rec310.json',
    'm50821_landslide_rec1239.json',
    'm50821_landslide_rec1248.json',
    'm50821_landslide_rec1131.json',
    'm50821_landslide_rec1245.json',
]
for fname in CASES:
    rec = load(fname)
    n = rec['frames']
    frames = sorted(set([0, n//4, n//2, 3*n//4, n-1]))
    fig, axes = plt.subplots(2, len(frames), figsize=(4*len(frames), 9))
    tag = fname.replace('.json', '')
    for row, typ in enumerate(['A', 'B']):
        for j, f in enumerate(frames):
            w, rq = fk(rec, f, typ)
            draw_profile(axes[row, j], w, rq, f'{tag} [{typ}] f{f}')
    plt.tight_layout()
    out = f"{FRAME}/output/stick-both-{tag}.png"
    plt.savefig(out, dpi=90)
    print('wrote', out)
    plt.close()
