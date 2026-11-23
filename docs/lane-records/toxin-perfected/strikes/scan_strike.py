#!/usr/bin/env python3
"""scan_strike.py — find the real strike in a clip.
Usage: scan_strike.py <clip_hash> <joint> <side|-> <fmax>
Per frame (every 5): TRUE finger curl (vs rest, if side given), joint
world speed, joint height above ground, joint horizontal distance from
the root's ground position. A punch throw = fist clenches (curl > 50)
+ wrist fast (> 5 m/s) + wrist well forward of the body.
"""
import sys

import numpy as np
from scipy.spatial.transform import Rotation as Rot

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, to_blender  # noqa: E402

h, joint, side, fmax = sys.argv[1], sys.argv[2], sys.argv[3], int(sys.argv[4])
rig = Rig26()
frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
print(f'clip {h}: {frames} frames, {len(named)} named bones')

FING = ['J_IndexF1', 'J_MiddleF1', 'J_RingF1', 'J_PinkyF1',
        'J_IndexF2', 'J_MiddleF2', 'J_RingF2', 'J_PinkyF2',
        'J_IndexF3', 'J_MiddleF3', 'J_RingF3', 'J_PinkyF3']


def true_curl(f):
    angs = []
    for b in FING:
        n = f'{b}_{side}'
        if n not in named:
            continue
        q = named[n][1][f]
        Rc = Rot.from_quat([q[1], q[2], q[3], q[0]]).as_matrix()
        Rd = rig.rest_r[n].T @ Rc
        angs.append(np.degrees(np.arccos(np.clip((np.trace(Rd) - 1) / 2, -1, 1))))
    return float(np.mean(angs)) if angs else float('nan')


print(' f  | curl | speed | height | horiz-dist-from-root')
prev = None
for f in range(0, min(fmax, frames), 5):
    W = fk_subset(rig, named, f, ['J_Root', joint])
    wp = to_blender(W[joint][0])  # metres, Blender space (z = up)
    rp = to_blender(W['J_Root'][0])
    spd = (np.linalg.norm(wp - prev) / (5 / 60.0)
           if prev is not None else 0.0)
    prev = wp
    hd = float(np.linalg.norm(wp[:2] - rp[:2]))
    c = f'{true_curl(f):5.1f}' if side != '-' else '  -- '
    flag = ' <<<' if (side != '-' and true_curl(f) > 50 and spd > 5) else ''
    print(f'{f} | {c} | {spd:5.1f} | {wp[2]:6.2f} | {hd:5.2f}{flag}')
