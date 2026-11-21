"""Render stick figures from fk_extract FK positions to visually verify poses."""
import sys, json
sys.path.insert(0, '.'); sys.path.insert(0, 'tools')
import fk_extract as F
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt

SEGMENTS = [
    ('J_Hips','J_Spine1'), ('J_Spine1','J_Spine2'), ('J_Spine2','J_Chest'),
    ('J_Chest','J_Neck'), ('J_Neck','J_Head'),
    ('J_Chest','J_Clavicle_L'), ('J_Clavicle_L','J_Shoulder_L'),
    ('J_Shoulder_L','J_Elbow_L'), ('J_Elbow_L','J_Wrist_L'),
    ('J_Chest','J_Clavicle_R'), ('J_Clavicle_R','J_Shoulder_R'),
    ('J_Shoulder_R','J_Elbow_R'), ('J_Elbow_R','J_Wrist_R'),
    ('J_Hips','J_Leg_L'), ('J_Leg_L','J_Knee_L'), ('J_Knee_L','J_Foot_L'),
    ('J_Foot_L','J_Toe_L'),
    ('J_Hips','J_Leg_R'), ('J_Leg_R','J_Knee_R'), ('J_Knee_R','J_Foot_R'),
    ('J_Foot_R','J_Toe_R'),
]

def draw(P, f, ax_f, ax_s, title):
    for a, b in SEGMENTS:
        pa, pb = P[a][f], P[b][f]
        ax_f.plot([pa[0], pb[0]], [-pa[1], -pb[1]], 'b-', lw=1.5)
        ax_s.plot([pa[2], pb[2]], [-pa[1], -pb[1]], 'g-', lw=1.5)
    for ax in (ax_f, ax_s):
        ax.axhline(0, color='k', lw=0.8)
        ax.set_aspect('equal')
        ax.set_xlim(-120, 120)
        ax.set_ylim(-60, 220)
    ax_f.set_title(title + ' front (X vs up)')
    ax_s.set_title(title + ' side (Z vs up)')

jobs = [('superkick', 'attacker', [0, 45, 144]),
        ('running_big_boot', 'attacker', [0, 66, 132]),
        ('camel_clutch_hold', 'attacker', [0, 90, 179]),
        ('suplex', 'receiver', [0, 264, 527])]
fig, axes = plt.subplots(len(jobs) * 3, 2, figsize=(10, 4 * len(jobs)))
for i, (mid, label, frames) in enumerate(jobs):
    r = json.load(open(f'fk/{mid}.json'))
    p = '/home/hatch/workspace/pac-toolchain/' + r['performers'][label]['path']
    fk = F.fk_clip(p)
    for j, f in enumerate(frames):
        row = i * 3 + j
        draw(fk['pos'], f, axes[row, 0], axes[row, 1],
             f'{mid} {label} f{f}')
plt.tight_layout()
plt.savefig('stick_check.png', dpi=80)
print('wrote stick_check.png')
