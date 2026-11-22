#!/usr/bin/env python3
"""scan_punch_right.py — find the real punch throw in A872E43D4D8E115D.
Scan f0-200: right-wrist forward in the ROOT frame + right-finger curl.
The f110-190 window starts at peak extension and captures the reversal
(open hand, arm swept aside) — the throw must be earlier.
"""
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset  # noqa: E402

rig = Rig26()
frames, named, dummy, meta = load_clip(
    CLIPS + 'A872E43D4D8E115D.json', rig)

FING = ['J_IndexF1_R', 'J_MiddleF1_R', 'J_RingF1_R', 'J_PinkyF1_R',
        'J_IndexF2_R', 'J_MiddleF2_R', 'J_RingF2_R', 'J_PinkyF2_R',
        'J_IndexF3_R', 'J_MiddleF3_R', 'J_RingF3_R', 'J_PinkyF3_R']


def curl_at(f):
    angs = []
    for b in FING:
        if b not in named:
            continue
        q = named[b][1][f]
        angs.append(2 * np.degrees(np.arccos(min(1.0, abs(q[0])))))
    return float(np.mean(angs)) if angs else float('nan')


print(' f  | R-curl | wrist ROOT (fwd,lat,up cm) | wrist speed m/s')
prev = None
for f in range(0, 201, 5):
    W = fk_subset(rig, named, f, ['J_Root', 'J_Wrist_R'])
    Rr = W['J_Root'][1]
    pr = W['J_Root'][0]
    wr = Rr.T @ (W['J_Wrist_R'][0] - pr)  # already cm
    wpos = W['J_Wrist_R'][0]
    spd = (np.linalg.norm(wpos - prev) / 0.01 / 5 / 100
           if prev is not None else 0.0)
    prev = wpos
    print(f'{f} | {curl_at(f):5.1f} | '
          f'({-wr[2]:6.1f},{wr[0]:6.1f},{-wr[1]:6.1f}) | {spd:5.1f}')
