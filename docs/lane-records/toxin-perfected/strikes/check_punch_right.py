#!/usr/bin/env python3
"""check_punch_right.py — what is the 02 clip actually doing?
Finger curl timeline + wrist/elbow in the ROOT frame (not hips frame),
frames 110-190 of A872E43D4D8E115D. The renders show an OPEN right hand
sweeping laterally — check whether this is a straight punch at all.
"""
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset  # noqa: E402

rig = Rig26()
frames, named, dummy, meta = load_clip(
    CLIPS + 'A872E43D4D8E115D.json', rig)
print('clip frames:', frames, 'named bones:', len(named))

FING = ['J_IndexF1_R', 'J_MiddleF1_R', 'J_RingF1_R', 'J_PinkyF1_R',
        'J_IndexF2_R', 'J_MiddleF2_R', 'J_RingF2_R', 'J_PinkyF2_R',
        'J_IndexF3_R', 'J_MiddleF3_R', 'J_RingF3_R', 'J_PinkyF3_R']


def curl_at(f):
    """mean finger-joint rotation angle (deg) at frame f — 0 = straight."""
    angs = []
    for b in FING:
        if b not in named:
            continue
        q = named[b][1][f]  # named[b] = (t_array, q_array); q is [w,x,y,z]
        # rotation angle of the local quaternion
        w = min(1.0, abs(q[0]))
        angs.append(2 * np.degrees(np.arccos(w)))
    return float(np.mean(angs)) if angs else float('nan')


print(' f  | R-curl | wrist in ROOT frame (fwd,lat,up cm) | elbow (fwd,lat,up cm)')
for f in range(110, 191, 5):
    W = fk_subset(rig, named, f, ['J_Root', 'J_Wrist_R', 'J_Elbow_R',
                                  'J_Hips'])
    Rr = W['J_Root'][1]
    pr = W['J_Root'][0]
    wr = Rr.T @ (W['J_Wrist_R'][0] - pr) * 100
    er = Rr.T @ (W['J_Elbow_R'][0] - pr) * 100
    # root local: -Z fwd, +X left, -Y up -> fwd=-z, lat=x, up=-y
    print(f'{f} | {curl_at(f):5.1f} | '
          f'({-wr[2]:6.1f},{wr[0]:6.1f},{-wr[1]:6.1f}) | '
          f'({-er[2]:6.1f},{er[0]:6.1f},{-er[1]:6.1f})')
