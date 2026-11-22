#!/usr/bin/env python3
"""check_facing.py — root yaw vs hips yaw per strike.
The root yaw fails when the body's turn lives in the hips (03-chop:
root yaw constant 0, body turns 180 deg). The hips yaw fails when the
hips twist extra during the strike (punches). Compare the ranges to
pick the right camera driver per strike. Hips forward = local +Z
(the hips bone's local -Z points backward at rest — verified from the
rest rotation).
"""
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, STRIKES  # noqa: E402


def yaw_of(W, joint, axis):
    R = W[joint][1]
    f = R @ np.array(axis, dtype=float)
    fb = np.array([f[0], f[2]])  # Blender x, y
    return float(np.arctan2(fb[0], -fb[1]))


def main():
    rig = Rig26()
    for sid, h, (f0, f1), contact, label in STRIKES:
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        yr, yh = [], []
        for f in range(f0, f1 + 1):
            W = fk_subset(rig, named, f, ['J_Root', 'J_Hips'])
            yr.append(yaw_of(W, 'J_Root', [0, 0, -1]))
            yh.append(yaw_of(W, 'J_Hips', [0, 0, +1]))
        yr, yh = np.unwrap(yr), np.unwrap(yh)
        # contact-frame yaws
        ic = contact - f0
        print(f'{sid}: root yaw range '
              f'{np.degrees(yr.min()):+.0f}..{np.degrees(yr.max()):+.0f} '
              f'(swing {np.degrees(yr.max() - yr.min()):.0f}) | '
              f'hips yaw range '
              f'{np.degrees(yh.min()):+.0f}..{np.degrees(yh.max()):+.0f} '
              f'(swing {np.degrees(yh.max() - yh.min()):.0f}) | '
              f'@contact root {np.degrees(yr[ic]):+.0f} '
              f'hips {np.degrees(yh[ic]):+.0f} '
              f'diff {np.degrees(yh[ic] - yr[ic]):+.0f}')


if __name__ == '__main__':
    main()
