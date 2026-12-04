#!/usr/bin/env python3
"""Multi-frame 2D side/front renders under H1b (game space) for a dynamic
record. Side view: Z horizontal (facing -Z is left), Y vertical (up = up).
INTERNAL verification only."""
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

def draw(ax, w, title):
    for a, b in SEGMENTS:
        ax.plot([w[a][2], w[b][2]], [-w[a][1], -w[b][1]], 'b-', lw=2)
    for n, p in w.items():
        ax.plot([p[2]], [-p[1]], 'ro', ms=3)
    ax.set_title(title)
    ax.set_xlabel('Z cm (facing -Z = left)')
    ax.set_ylabel('height cm (up)')
    ax.set_aspect('equal')
    ax.grid(True, alpha=0.3)

def render_record(fname, frames, outname):
    rec = json.load(open(f'{WORK}/output/records/{fname}'))
    n = len(frames)
    fig, axes = plt.subplots(1, n, figsize=(4 * n, 5))
    if n == 1: axes = [axes]
    for ax, f in zip(axes, frames):
        w = fk_game(rec, f, 'H1b')
        draw(ax, w, f'{fname}\nf{f} / {rec["frames"]}')
        print(f'{fname} f{f}: hips={np.round(w["J_Hips"],1).tolist()} head={np.round(w["J_Head"],1).tolist()} '
              f'footL={np.round(w["J_Foot_L"],1).tolist()} footR={np.round(w["J_Foot_R"],1).tolist()} '
              f'root={np.round(w["J_Root"],1).tolist()}')
    plt.tight_layout()
    plt.savefig(f'{WORK}/output/{outname}', dpi=100)
    print('wrote', outname)

if __name__ == '__main__':
    render_record('m33025_kinshasa-1_rec238.json', [0, 56, 113, 170, 225], 'fk-h1b-rec238-side.png')
    render_record('m33025_kinshasa-1_rec518.json', [0, 56, 113, 170, 225], 'fk-h1b-rec518-side.png')
    render_record('m33025_kinshasa-1_rec445.json', [0, 15, 30], 'fk-h1b-rec445-side.png')
