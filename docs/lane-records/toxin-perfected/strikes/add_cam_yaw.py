#!/usr/bin/env python3
"""add_cam_yaw.py — per-frame CAMERA yaw from the HIPS world forward (smoothed).

Why hips, not root: in the clothesline clip the J_Root yaw SNAPS 180 deg at
f54 (q 0.932,-0.362 -> -0.360,-0.933) while the body is continuous — the
hips local counter-rotates exactly (hips world forward turns only ~3 deg /
frame through the snap). The root yaw is a re-based representation, not the
body facing. The hips forward is the continuous body facing in every window.
Guard: where the horizontal projection is small (|h| < 0.3, body near
horizontal) the previous yaw is held. Circular moving average, window 15.
"""
import json
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, STRIKES, OUT  # noqa: E402


def main():
    rig = Rig26()
    for sid, h, (f0, f1), contact, label in STRIKES:
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        yaws, hmin = [], 1.0
        prev = None
        for f in range(f0, f1 + 1):
            W = fk_subset(rig, named, f, ['J_Hips'])
            f2 = W['J_Hips'][1] @ np.array([0, 0, -1.0])
            fb = np.array([f2[0], f2[2]])  # Blender x, y
            n = np.linalg.norm(fb)
            hmin = min(hmin, float(n))
            if n < 0.3:
                yaws.append(prev if prev is not None else 0.0)
            else:
                prev = float(np.arctan2(fb[0], -fb[1]))
                yaws.append(prev)
        yaws = np.array(yaws)
        k = 15
        pad = k // 2
        yp = np.concatenate([np.repeat(yaws[0], pad), yaws,
                             np.repeat(yaws[-1], pad)])
        sm = np.array([np.arctan2(np.mean(np.sin(yp[i:i + k])),
                                  np.mean(np.cos(yp[i:i + k])))
                       for i in range(len(yaws))])
        cam = json.load(open(f'{OUT}/camera/{sid}.json'))
        cam['yaw'] = [round(float(v), 4) for v in yaws]
        cam['yaw_smooth'] = [round(float(v), 4) for v in sm]
        cam['hips_fwd_h_min'] = round(hmin, 3)
        mx = float(np.degrees(np.abs(np.diff(np.unwrap(sm))).max())) if len(sm) > 1 else 0.0
        cam['yaw_max_step_deg'] = round(mx, 2)
        json.dump(cam, open(f'{OUT}/camera/{sid}.json', 'w'), indent=1)
        print(f'{sid}: hips |h| min {hmin:.2f} yaw range '
              f'{np.degrees(yaws.min()):+.0f}..{np.degrees(yaws.max()):+.0f} '
              f'max smooth step {mx:.1f} deg/frame')
    print('camera yaw (hips-based) written.')


if __name__ == '__main__':
    main()
