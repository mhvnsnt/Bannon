"""2D front+side stick figures for YANM pose validation (clean, large)."""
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
MAJOR = set(sum(([a,b] for a,b in BONES), []))

def draw(ax, T, name2idx, title, view):
    for a, b in BONES:
        pa = T[name2idx[a]]; pb = T[name2idx[b]]
        if view == 'front':  # x horizontal, up vertical
            ax.plot([pa[0], pb[0]], [-pa[1], -pb[1]], 'b-', lw=2.5)
        else:  # side: z horizontal, up vertical
            ax.plot([pa[2], pb[2]], [-pa[1], -pb[1]], 'b-', lw=2.5)
    for name in MAJOR:
        p = T[name2idx[name]]
        if view == 'front':
            ax.plot(p[0], -p[1], 'ro', ms=5)
        else:
            ax.plot(p[2], -p[1], 'ro', ms=5)
    ax.axhline(0, color='gray', lw=1)
    ax.set_aspect('equal')
    ax.set_xlim(-130, 130); ax.set_ylim(-20, 230)
    ax.set_title(title)

def render(clip, frame, variants, out):
    yobj, parent, name2idx, off, rest = load_skeleton()
    yanm = load_yanm(clip)
    n = len(variants)
    fig, axes = plt.subplots(2, n, figsize=(5*n, 9))
    if n == 1: axes = axes.reshape(2, 1)
    for k, (label, kw) in enumerate(variants):
        T = fk(yobj, parent, name2idx, off, rest, yanm, frame, **kw)
        draw(axes[0][k], T, name2idx, f'{label} front', 'front')
        draw(axes[1][k], T, name2idx, f'{label} side', 'side')
    plt.tight_layout()
    plt.savefig(out, dpi=100)
    print("wrote", out)

if __name__ == '__main__':
    clip = '/home/hatch/workspace/pac-toolchain/unpack-moves/ingame/motion/body/45_mpc/C05784EC95E0A00D/B018/00000000.yanm'
    variants = [
        ('rest_anim id', dict(mode='rest_anim')),
        ('rest_anim p201', dict(mode='rest_anim', perm=(2,0,1))),
        ('anim_rest p201 s-1', dict(mode='anim_rest', perm=(2,0,1), sign=-1)),
    ]
    render(clip, 0, variants, '/tmp/yanmcheck/stick-variants-f0.png')
