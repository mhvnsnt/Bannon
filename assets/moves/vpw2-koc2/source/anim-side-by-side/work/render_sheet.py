#!/usr/bin/env python3
"""render_sheet.py — INTERNAL verification contact sheet for a Bannon clip JSON.

Draws the 20-joint skeleton at N evenly spaced frames, side + front views,
using matplotlib (cv2 is not installed). Same purpose as
Bannon/tools/mocap/render_clip.py; skeleton renders are INTERNAL ONLY
(Mars rejected stick figures as move proof).

Usage: python3 render_sheet.py CLIP.json OUT.png [--frames 8]
"""
import argparse
import json
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

LINKS = [
    ('pelvis', 'spineLow'), ('spineLow', 'spineMid'), ('spineMid', 'chest'),
    ('chest', 'neck'), ('neck', 'head'),
    ('chest', 'clavL'), ('clavL', 'shL'), ('shL', 'elL'), ('elL', 'haL'),
    ('chest', 'clavR'), ('clavR', 'shR'), ('shR', 'elR'), ('elR', 'haR'),
    ('pelvis', 'hipL'), ('hipL', 'knL'), ('knL', 'ftL'),
    ('pelvis', 'hipR'), ('hipR', 'knR'), ('knR', 'ftR'),
]
LEFT = {'clavL', 'shL', 'elL', 'haL', 'hipL', 'knL', 'ftL'}


def draw_pose(ax, pose, view):
    # side view: x horizontal (forward), y vertical. front view: z horizontal.
    def xy(p):
        if view == 'side':
            return p[0], p[1]
        return p[2], p[1]
    for a, b in LINKS:
        xa, ya = xy(pose[a])
        xb, yb = xy(pose[b])
        color = '#2a7fff' if a in LEFT or b in LEFT else '#d62728'
        ax.plot([xa, xb], [ya, yb], color=color, lw=2)
    for j, p in pose.items():
        x, y = xy(p)
        ax.plot([x], [y], 'ko', ms=3)
    ax.set_aspect('equal')
    ax.set_xlim(-1.3, 1.3)
    ax.set_ylim(-0.1, 2.1)
    ax.set_xticks([])
    ax.set_yticks([])
    for s in ax.spines.values():
        s.set_visible(False)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('clip')
    ap.add_argument('out')
    ap.add_argument('--frames', type=int, default=8)
    a = ap.parse_args()
    clip = json.load(open(a.clip))
    keys = clip['keys']
    n = min(a.frames, len(keys))
    idx = [round(i * (len(keys) - 1) / (n - 1)) if n > 1 else 0 for i in range(n)]
    fig, axes = plt.subplots(2, n, figsize=(3 * n, 6))
    if n == 1:
        axes = axes.reshape(2, 1)
    for col, i in enumerate(idx):
        t = keys[i]['t']
        draw_pose(axes[0, col], keys[i]['pose'], 'side')
        axes[0, col].set_title(f'side t={t:.2f}s', fontsize=9)
        draw_pose(axes[1, col], keys[i]['pose'], 'front')
        axes[1, col].set_title(f'front t={t:.2f}s', fontsize=9)
    fig.suptitle(f"{a.clip}  dur={clip.get('dur', '?')}s  {len(keys)} keys",
                 fontsize=11)
    fig.tight_layout()
    fig.savefig(a.out, dpi=90)
    print(f"wrote {a.out}")


if __name__ == '__main__':
    main()
