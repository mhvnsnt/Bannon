#!/usr/bin/env python3
"""add_cam_yaw2.py — camera yaw from the ROOT (not the hips).

Why root: the hips TWIST into every strike (the punch rotation lives in the
hips/spine locals), so a hips-yaw camera orbits ~60 deg during the strike and
ends up side-on at contact (seen in the 01-punch-left contact frame). The
root yaw is the body's overall facing and does not twist with the strike.
The root's local -Z is the true forward (root rest rotation is identity),
unlike the hips bone whose local -Z points backward at rest.

The one root-yaw defect is the clothesline snap: J_Root q flips 180 deg at
f54 while the body is continuous (hips local counter-rotates). Fixed here by
de-jumping: unwrap the yaw, zero any per-frame step > 20 deg (a real turn
never exceeds ~8 deg/frame in these windows), re-integrate, then circular
smooth (15f). Writes yaw_root / yaw_root_smooth into camera/<sid>.json.
"""
import json
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, STRIKES, OUT  # noqa: E402

JUMP = np.radians(20.0)


def main():
    rig = Rig26()
    for sid, h, (f0, f1), contact, label in STRIKES:
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        yaws = []
        for f in range(f0, f1 + 1):
            W = fk_subset(rig, named, f, ['J_Root'])
            f2 = W['J_Root'][1] @ np.array([0, 0, -1.0])  # true forward
            fb = np.array([f2[0], f2[2]])  # Blender x, y
            yaws.append(float(np.arctan2(fb[0], -fb[1])))
        yaws = np.array(yaws)
        raw_max_step = float(np.degrees(np.abs(np.diff(np.unwrap(yaws))).max())) if len(yaws) > 1 else 0.0
        # de-jump on the unwrapped yaw
        yu = np.unwrap(yaws)
        d = np.diff(yu)
        jumps = np.where(np.abs(d) > JUMP)[0]
        d2 = d.copy()
        d2[np.abs(d) > JUMP] = 0.0
        yf = np.concatenate([[yu[0]], yu[0] + np.cumsum(d2)])
        # circular smooth, window 15
        k = 15
        pad = k // 2
        yp = np.concatenate([np.repeat(yf[0], pad), yf, np.repeat(yf[-1], pad)])
        sm = np.array([np.arctan2(np.mean(np.sin(yp[i:i + k])),
                                  np.mean(np.cos(yp[i:i + k])))
                       for i in range(len(yf))])
        cam = json.load(open(f'{OUT}/camera/{sid}.json'))
        cam['yaw_root'] = [round(float(v), 4) for v in yf]
        cam['yaw_root_smooth'] = [round(float(v), 4) for v in sm]
        cam['root_yaw_jumps_removed'] = [int(j) + f0 for j in jumps]
        cam['root_yaw_raw_max_step_deg'] = round(raw_max_step, 1)
        json.dump(cam, open(f'{OUT}/camera/{sid}.json', 'w'), indent=1)
        print(f'{sid}: raw max step {raw_max_step:.1f} deg/frame, '
              f'jumps removed at clip frames {[int(j) + f0 for j in jumps]}, '
              f'fixed yaw range {np.degrees(yf.min()):+.0f}..{np.degrees(yf.max()):+.0f}')
    print('root-based camera yaw written.')


if __name__ == '__main__':
    main()
