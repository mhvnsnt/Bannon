#!/usr/bin/env python3
"""Render rec559 frame 0 under H1b/H2b/H3b (game space) + print full chains."""
import sys, json
sys.path.insert(0, '/home/hatch/workspace/nakamura-side-by-side/work/2k26-decode/scripts')
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from fk_game import fk_game, CHAIN, WORK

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

rec = json.load(open(f'{WORK}/output/records/m33025_kinshasa-1_rec559.json'))
fig = plt.figure(figsize=(15, 5))
for i, hypo in enumerate(['H1b', 'H2b', 'H3b']):
    w = fk_game(rec, 0, hypo)
    print(f'--- {hypo} full chain (game space, Y-down, cm) ---')
    for n in CHAIN:
        print(f'  {n:14s} {np.round(w[n],1).tolist()}')
    ax = fig.add_subplot(1, 3, i + 1, projection='3d')
    for a, b in SEGMENTS:
        ax.plot([w[a][0], w[b][0]], [w[a][1], w[b][1]], [w[a][2], w[b][2]], 'b-', lw=2)
    for n, p in w.items():
        ax.scatter([p[0]], [p[1]], [p[2]], s=10, c='r')
    ax.set_title(f'{hypo} rec559 f0 (game space)')
    ax.set_xlabel('X'); ax.set_ylabel('Y (down +)'); ax.set_zlabel('Z')
    ax.set_box_aspect((1, 1, 1))
    ax.set_xlim(-120, 120); ax.set_ylim(-200, 40); ax.set_zlim(-120, 120)
    ax.invert_yaxis()
plt.tight_layout()
out = f'{WORK}/output/fk-game-rec559.png'
plt.savefig(out, dpi=100)
print('wrote', out)
