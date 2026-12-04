#!/usr/bin/env python3
"""H1a (Q1, no conjugation, abs) vs H1b (Q1, X180 conjugation, abs) in the
ROOT frame (yaw removed): side views for rec559, rec445, rec518-f113.
INTERNAL verification only."""
import sys, json
sys.path.insert(0, '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/scripts')
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from fk_game import fk_game, CHAIN, WORK, qmul, qrot, REST_Q, REST_T, PARENT, conj_x180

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

def qinv(q):
    return np.array([-q[0], -q[1], -q[2], q[3]])

def fk_rootframe(rec, frame, hypo):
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
            lq = conj_x180(cq) if hypo == 'H1b' else cq
        else:
            lq = REST_Q[name]
        wrot[name] = qmul(pr, lq)
        wpos[name] = pw + qrot(pr, t)
    rp, rr = wpos['J_Root'], wrot['J_Root']
    return {n: qrot(qinv(rr), wpos[n] - rp) for n in wpos}

def draw(ax, w, title):
    for a, b in SEGMENTS:
        ax.plot([w[a][2], w[b][2]], [-w[a][1], -w[b][1]], 'b-', lw=2)
    for n, p in w.items():
        ax.plot([p[2]], [-p[1]], 'ro', ms=3)
    ax.axhline(0, color='g', lw=1)
    ax.set_title(title, fontsize=9)
    ax.set_xlabel('root-frame Z (facing -Z = left)')
    ax.set_ylabel('height cm')
    ax.set_aspect('equal')
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-150, 150); ax.set_ylim(-60, 220)

tests = [('m33025_kinshasa-1_rec559.json', 0, 'rec559 f0'),
         ('m33025_kinshasa-1_rec445.json', 0, 'rec445 f0'),
         ('m33025_kinshasa-1_rec518.json', 113, 'rec518 f113')]
fig, axes = plt.subplots(2, 3, figsize=(15, 10))
for j, (fname, fr, label) in enumerate(tests):
    rec = json.load(open(f'{WORK}/output/records/{fname}'))
    for i, hypo in enumerate(['H1a', 'H1b']):
        w = fk_rootframe(rec, fr, hypo)
        draw(axes[i, j], w, f'{hypo} {label} (root frame)')
        print(f'{hypo} {label}: head={np.round(w["J_Head"],1).tolist()} footL={np.round(w["J_Foot_L"],1).tolist()} footR={np.round(w["J_Foot_R"],1).tolist()}')
plt.tight_layout()
out = f'{WORK}/output/compare-h1a-h1b-rootframe.png'
plt.savefig(out, dpi=100)
print('wrote', out)
