#!/usr/bin/env python3
"""Hexagon geometry diagram: DJV vs TNA six-sided rings vs Bannon's rect ring."""
import math
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt


def hex_corners(apothem):
    to_corner = apothem / math.cos(math.radians(30))
    return [(math.sin(math.radians(90 - 60 * k)) * to_corner,
             math.cos(math.radians(90 - 60 * k)) * to_corner) for k in range(6)]


fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(13, 6.2))
fig.suptitle('Six-sided ring geometry — Def Jam Vendetta recomp (DJV) vs Bannon TNA ring vs Bannon rect ring',
             fontsize=13, fontweight='bold')

djv = hex_corners(3.5 * 1.20)
tna = hex_corners(2.376 * 1.75)
djv_true = hex_corners(3.5)
for corners, color, ls, lbl in [
    (djv_true, '#aa44ff', '--', 'DJV true size (apothem 3.50 m)'),
    (djv, '#aa44ff', '-', 'DJV in Bannon x1.20 (apothem 4.20 m)'),
    (tna, '#ff7a1a', '-', 'Bannon TNA in Bannon x1.75 (apothem 4.16 m)'),
]:
    xs = [c[0] for c in corners] + [corners[0][0]]
    zs = [c[1] for c in corners] + [corners[0][1]]
    ax1.plot(xs, zs, color=color, ls=ls, lw=2, label=lbl)
    ax1.scatter([c[0] for c in corners], [c[1] for c in corners], s=40, color=color, zorder=5)
rect = plt.Rectangle((-3.5, -2.5), 7.0, 5.0, fill=False, edgecolor='#22aa66', lw=2,
                     label='Bannon gameplay rect 7.0 x 5.0 m')
ax1.add_patch(rect)
ax1.scatter([3.35, -3.35, 3.35, -3.35], [2.35, 2.35, -2.35, -2.35], s=60, marker='s',
            color='#22aa66', zorder=5, label='Rect ring posts (+-3.35, +-2.35)')
ax1.set_aspect('equal')
ax1.set_xlim(-6.5, 6.5)
ax1.set_ylim(-5.6, 5.6)
ax1.set_xlabel('X (m) - hardcam left/right')
ax1.set_ylabel('Z (m) - stage is -Z')
ax1.set_title('TOP VIEW - the hexagon must contain the rect\n(rect corner sits 4.076 m out on the nearest edge)')
ax1.grid(alpha=0.3)
ax1.legend(fontsize=8, loc='lower right')

specs = [
    ('Bannon rect', [0.65, 1.11, 1.57], '#22aa66'),
    ('DJV Face Club', [0.40, 0.88, 1.36], '#aa44ff'),
    ('Bannon TNA', [0.508, 0.965, 1.422], '#ff7a1a'),
]
for i, (name, heights, color) in enumerate(specs):
    x = i * 2.0
    ax2.plot([x - 0.7, x + 0.7], [0, 0], color='#888', lw=6, solid_capstyle='butt')
    for h in heights:
        ax2.plot([x - 0.7, x + 0.7], [h, h], color=color, lw=2.5)
        ax2.text(x + 0.8, h, f'{h:.2f} m', va='center', fontsize=9, color=color)
    ax2.plot([x - 0.7, x - 0.7], [0, 1.65], color='#bbb', lw=2)
    ax2.plot([x + 0.7, x + 0.7], [0, 1.65], color='#bbb', lw=2)
    ax2.text(x, -0.18, name, ha='center', fontsize=10, fontweight='bold')
ax2.set_xlim(-1.3, 5.6)
ax2.set_ylim(-0.35, 1.95)
ax2.set_ylabel('height above the mat (m)')
ax2.set_title('SIDE VIEW - rope heights above the mat\n(DJV heights from arena.json; TNA from PR #146)')
ax2.set_xticks([])
ax2.grid(axis='y', alpha=0.3)

plt.tight_layout(rect=[0, 0, 1, 0.94])
plt.savefig('evidence/hexagon_geometry.png', dpi=130)
print('saved evidence/hexagon_geometry.png')
