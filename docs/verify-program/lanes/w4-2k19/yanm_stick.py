"""Render a YANM pose as a matplotlib 3D stick figure (validation aid)."""
import sys
sys.path.insert(0, '.')
from yanm_fk_test import load_skeleton, fk
import numpy as np
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from yanm_decode import load as load_yanm

BONES = [
    ('J_Hips','J_Spine1'), ('J_Spine1','J_Neck'), ('J_Neck','J_Head'),
    ('J_Spine1','J_Clavicle_L'), ('J_Clavicle_L','J_Shoulder_L'), ('J_Shoulder_L','J_Elbow_L'),
    ('J_Elbow_L','J_Wrist_L'),
    ('J_Spine1','J_Clavicle_R'), ('J_Clavicle_R','J_Shoulder_R'), ('J_Shoulder_R','J_Elbow_R'),
    ('J_Elbow_R','J_Wrist_R'),
    ('J_Hips','J_Leg_L'), ('J_Leg_L','J_Knee_L'), ('J_Knee_L','J_Foot_L'), ('J_Foot_L','J_Toe_L'),
    ('J_Hips','J_Leg_R'), ('J_Leg_R','J_Knee_R'), ('J_Knee_R','J_Foot_R'), ('J_Foot_R','J_Toe_R'),
]

def render(clip, frames, mode='rest_anim', out='/tmp/yanmcheck/stick.png', **kw):
    yobj, parent, name2idx, off, rest = load_skeleton()
    yanm = load_yanm(clip)
    n = len(frames)
    fig = plt.figure(figsize=(5*n, 5))
    for k, f in enumerate(frames):
        T = fk(yobj, parent, name2idx, off, rest, yanm, f, mode, **kw)
        ax = fig.add_subplot(1, n, k+1, projection='3d')
        # file coords: x=lateral, y=up is NEGATIVE, z=depth. Plot (x, z, -y) so up is +Z.
        for a, b in BONES:
            if a in name2idx and b in name2idx:
                pa = T[name2idx[a]]; pb = T[name2idx[b]]
                ax.plot([pa[0], pb[0]], [pa[2], pb[2]], [-pa[1], -pb[1]], 'b-', lw=2)
        for name, idx in name2idx.items():
            if name.startswith('J_') or name == 'Ch_rotation':
                p = T[idx]
                ax.scatter([p[0]], [p[2]], [-p[1]], c='r', s=12)
        # ground plane grid at z=0 (file y=0)
        xx, zz = np.meshgrid(np.linspace(-100, 100, 5), np.linspace(-100, 100, 5))
        ax.plot_surface(xx, zz, np.zeros_like(xx), alpha=0.08, color='gray')
        ax.set_xlim(-120, 120); ax.set_ylim(-120, 120); ax.set_zlim(0, 220)
        ax.set_xlabel('X'); ax.set_ylabel('Z'); ax.set_zlabel('up (cm)')
        ax.set_title(f'frame {f}')
        ax.view_init(elev=10, azim=-60)
    plt.tight_layout()
    plt.savefig(out, dpi=90)
    print("wrote", out)

if __name__ == '__main__':
    clip = sys.argv[1]
    frames = [int(x) for x in sys.argv[2].split(',')]
    mode = sys.argv[3] if len(sys.argv) > 3 else 'rest_anim'
    out = sys.argv[4] if len(sys.argv) > 4 else '/tmp/yanmcheck/stick.png'
    render(clip, frames, mode, out)
