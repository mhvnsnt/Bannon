#!/usr/bin/env python3
"""add_root_yaw.py — add per-frame ROOT yaw (smoothed) to the camera JSONs.

The hips-forward facing swings up to 179 deg inside a strike window (the
characters genuinely turn during the approach/strike), so a fixed-direction
camera would film their backs. The render camera orbits on the smoothed
J_Root yaw instead: the root is the character's overall orientation and does
not pitch when the body bends (unlike the hips vector during the
clothesline slide). Circular moving average, window 15 frames.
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
        yaws = []
        for f in range(f0, f1 + 1):
            W = fk_subset(rig, named, f, ['J_Root'])
            f2 = W['J_Root'][1] @ np.array([0, 0, -1.0])  # 2K26 forward
            fb = np.array([f2[0], f2[2]])  # Blender x, y
            yaws.append(np.arctan2(fb[0], -fb[1]))  # 0 = facing -Y
        yaws = np.array(yaws)
        # circular moving average, window 15
        k = 15
        pad = k // 2
        yp = np.concatenate([np.repeat(yaws[0], pad), yaws, np.repeat(yaws[-1], pad)])
        sm = np.array([np.arctan2(np.mean(np.sin(yp[i:i + k])),
                                  np.mean(np.cos(yp[i:i + k])))
                       for i in range(len(yaws))])
        cam = json.load(open(f'{OUT}/camera/{sid}.json'))
        cam['root_yaw'] = [round(float(v), 4) for v in yaws]
        cam['root_yaw_smooth'] = [round(float(v), 4) for v in sm]
        json.dump(cam, open(f'{OUT}/camera/{sid}.json', 'w'), indent=1)
        print(f'{sid}: yaw range {np.degrees(yaws.min()):+.0f}..{np.degrees(yaws.max()):+.0f} '
              f'smooth range {np.degrees(sm.min()):+.0f}..{np.degrees(sm.max()):+.0f}')
    print('root yaw added to camera JSONs.')


if __name__ == '__main__':
    main()
