#!/usr/bin/env python3
"""Diagnostic stick renders (INTERNAL ONLY, never proof) of solved poses +
rec310 root/hips trajectory inspection (J_Root 202cm anomaly).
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
TYPES = json.load(open(f'{FRAME}/output/hips_types_fk.json'))
# rec445: FK score tied 0-0; median discriminator decisive for A
TYPES['m33025 rec445'] = 'A'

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

def load(fname):
    rec = json.load(open(f'{DEC}/output/records/{fname}'))
    rec['clip'] = {t['name']: t for t in rec['tracks']}
    return rec

# ---- rec310 anomaly inspection ----
rec = load('m50821_landslide_rec310.json')
rp = np.array(rec['clip']['J_Root']['pos'])
hp = np.array(rec['clip']['J_Hips']['pos'])
print("rec310 J_Root pos Y: min", rp[:,1].min(), "max", rp[:,1].max(), "at f260:", rp[260])
print("rec310 J_Hips pos Y: min", hp[:,1].min(), "max", hp[:,1].max(), "at f260:", hp[260])
print("rec310 J_Root pos at f250-270 (x,y,z):")
for f in range(250, 271, 5):
    print(f"  f{f}: root={np.round(rp[f],1).tolist()} hips={np.round(hp[f],1).tolist()}")
# check all records' root Y range
print("\nJ_Root pos Y range per record (clip Y-up cm):")
import glob as _g
for path in sorted(_g.glob(f'{DEC}/output/records/*.json')):
    r = json.load(open(path))
    c = {t['name']: t for t in r['tracks']}
    ry = np.array(c['J_Root']['pos'])[:,1]
    hy = np.array(c['J_Hips']['pos'])[:,1]
    flag = '  <-- ROOT Y NONZERO' if abs(ry).max() > 0.01 else ''
    print(f"  m{r['motionId']} rec{r['recordIndex']:4d} rootY [{ry.min():7.1f},{ry.max():7.1f}] hipsY [{hy.min():6.1f},{hy.max():6.1f}]{flag}")

# ---- stick renders ----
def draw_side(ax, w, title):
    for a, b in SEGMENTS:
        ax.plot([w[a][2], w[b][2]], [-w[a][1], -w[b][1]], 'b-', lw=1.5)
    for n, p in w.items():
        ax.plot([p[2]], [-p[1]], 'ro', ms=2)
    ax.axhline(0, color='g', lw=1)
    ax.set_title(title, fontsize=8)
    ax.set_aspect('equal'); ax.grid(True, alpha=0.3)
    ax.set_xlim(-250, 250); ax.set_ylim(-60, 220)

CASES = [
    ('m42582_kinshasa-2_rec207.json', 'A', [0, 44, 88, 130, 150, 170, 185], 'K2 rec207 attacker [A]'),
    ('m33025_kinshasa-1_rec518.json', 'A', [0, 40, 80, 113, 150, 190, 225], 'K1 rec518 attacker [A]'),
    ('m33025_kinshasa-1_rec443.json', 'B', [0, 100, 200, 300, 405], 'K1 rec443 down+slide [B]'),
    ('m50821_landslide_rec310.json', 'B', [0, 93, 180, 260, 350, 490], 'Landslide rec310 flip [B]'),
    ('m50821_landslide_rec1239.json', 'B', [0, 50, 100], 'Landslide rec1239 [B]'),
    ('m50821_landslide_rec1239.json', 'A', [0, 50, 100], 'Landslide rec1239 [A]'),
]
for fname, typ, frames, title in CASES:
    rec = load(fname)
    fig, axes = plt.subplots(1, len(frames), figsize=(4*len(frames), 4.5))
    if len(frames) == 1: axes = [axes]
    for ax, f in zip(axes, frames):
        w = fk(rec, f, typ)
        draw_side(ax, w, f'{title} f{f}')
    plt.tight_layout()
    out = f"{FRAME}/output/stick-{fname.split('_rec')[0].split('_',1)[1]}-rec{fname.split('_rec')[1].split('.')[0]}-{typ}.png"
    plt.savefig(out, dpi=90)
    print('wrote', out)
    plt.close()
