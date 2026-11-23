#!/usr/bin/env python3
"""Compare H1b vs the best brute-force combo across a full dynamic clip
(rec238, Kinshasa 1, 226f): side-view strip, every 28th frame.
INTERNAL verification only."""
import sys, json
sys.path.insert(0, '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/scripts')
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from fk_game import fk_game, CHAIN, WORK
import brute_rotation as br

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

def draw(ax, w, title):
    for a, b in SEGMENTS:
        ax.plot([w[a][2], w[b][2]], [-w[a][1], -w[b][1]], 'b-', lw=1.5)
    for n, p in w.items():
        ax.plot([p[2]], [-p[1]], 'ro', ms=2)
    ax.axhline(0, color='g', lw=1)  # ground
    ax.set_title(title, fontsize=8)
    ax.set_aspect('equal')
    ax.grid(True, alpha=0.3)
    ax.set_xlim(-350, 250); ax.set_ylim(-80, 220)

rec = json.load(open(f'{WORK}/output/records/m33025_kinshasa-1_rec238.json'))
frames = [0, 28, 56, 84, 112, 140, 168, 196, 225]
fig, axes = plt.subplots(2, len(frames), figsize=(4 * len(frames), 8))
for j, f in enumerate(frames):
    w1 = fk_game(rec, f, 'H1b')
    draw(axes[0, j], w1, f'H1b f{f}')
    w2 = br.fk(rec, f, 'Q2', (2, 1, 0), 'none', 'rest*clip')
    draw(axes[1, j], w2, f'Q2/210/rest*clip f{f}')
plt.tight_layout()
out = f'{WORK}/output/compare-rec238-h1b-vs-top.png'
plt.savefig(out, dpi=90)
print('wrote', out)
# also print per-frame floor violations + foot heights under both
for name, fn in [('H1b', lambda f: fk_game(rec, f, 'H1b')),
                 ('TOP', lambda f: br.fk(rec, f, 'Q2', (2, 1, 0), 'none', 'rest*clip'))]:
    below = 0; miny = 0
    for f in range(0, 226, 5):
        w = fn(f)
        for n in CHAIN:
            if w[n][1] > 5:  # below floor (Y-down: positive y = below ground)
                below += 1
                miny = max(miny, w[n][1])
    print(f'{name}: joints-below-floor(>5cm) count over sampled frames: {below}, max depth {miny:.1f}cm')
