#!/usr/bin/env python3
"""scan_punches.py — scan motion-40 clips for REAL punches (both hands).
For each clip: per frame (every 5f) TRUE curl L/R + wrist speed L/R +
wrist height L/R + horiz-dist L/R. Flags frames where a fist is clenched
(curl > 50) and the wrist is fast (> 5 m/s) — punch-throw candidates.
Usage: scan_punches.py <hash> [<hash> ...]
"""
import sys

import numpy as np
from scipy.spatial.transform import Rotation as Rot

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, to_blender  # noqa: E402

FING = ['J_IndexF1', 'J_MiddleF1', 'J_RingF1', 'J_PinkyF1',
        'J_IndexF2', 'J_MiddleF2', 'J_RingF2', 'J_PinkyF2',
        'J_IndexF3', 'J_MiddleF3', 'J_RingF3', 'J_PinkyF3']


def true_curl(rig, named, f, side):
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


def main():
    rig = Rig26()
    for h in sys.argv[1:]:
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        print(f'=== {h} ({frames}f) ===')
        print(' f  | curlL curlR | spdL spdR | hgtL hgtR | distL distR')
        prev = {}
        for f in range(0, frames, 5):
            W = fk_subset(rig, named, f,
                          ['J_Root', 'J_Wrist_L', 'J_Wrist_R'])
            rp = to_blender(W['J_Root'][0])
            row = [f]
            flags = []
            for side, j in [('L', 'J_Wrist_L'), ('R', 'J_Wrist_R')]:
                wp = to_blender(W[j][0])
                spd = (np.linalg.norm(wp - prev[j]) / (5 / 60.0)
                       if j in prev else 0.0)
                prev[j] = wp
                hd = float(np.linalg.norm(wp[:2] - rp[:2]))
                c = true_curl(rig, named, f, side)
                row += [c, spd, wp[2], hd]
                if c > 50 and spd > 5:
                    flags.append(side)
            print(f'{row[0]:3d} | {row[1]:5.1f} {row[5]:5.1f} | '
                  f'{row[2]:4.1f} {row[6]:4.1f} | '
                  f'{row[3]:4.2f} {row[7]:4.2f} | '
                  f'{row[4]:4.2f} {row[8]:4.2f}'
                  + (f'  <<< PUNCH? {",".join(flags)}' if flags else ''))


if __name__ == '__main__':
    main()
