#!/usr/bin/env python3
"""verify_contacts.py — root-frame check of every strike's contact.
The hips-frame peaks that picked the windows/contacts can lie when the
hips twist (02-punch-right: hips said '45.9cm fwd @f140', root frame
says the arm was swept aside with an open hand — the real punch was
f30-60). For each strike: striking joint in the ROOT frame around the
contact + fist curl for hand strikes. Prints a verdict per strike.
"""
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, CLIPS  # noqa: E402
from prep_poses import fk_subset, STRIKES  # noqa: E402

# striking joint per strike + whether to check fist curl (R/L)
JOINT = {
    '01-punch-left': ('J_Wrist_L', 'L'),
    '02-punch-right': ('J_Wrist_R', 'R'),
    '03-uppercut': ('J_Wrist_L', 'L'),
    '04-chop': ('J_Wrist_R', 'R'),
    '05-forearm': ('J_Elbow_R', None),  # forearm: check elbow + wrist
    '06-elbow': ('J_Elbow_R', None),
    '07-back-elbow': ('J_Elbow_R', None),
    '08-kick-head': ('J_Foot_R', None),
    '09-kick-mid': ('J_Foot_R', None),
    '10-clothesline': ('J_Wrist_R', 'R'),
}


def curl(rig, named, f, side):
    angs = []
    for b in ['J_IndexF1', 'J_MiddleF1', 'J_RingF1', 'J_PinkyF1',
              'J_IndexF2', 'J_MiddleF2', 'J_RingF2', 'J_PinkyF2',
              'J_IndexF3', 'J_MiddleF3', 'J_RingF3', 'J_PinkyF3']:
        n = f'{b}_{side}'
        if n not in named:
            continue
        q = named[n][1][f]
        angs.append(2 * np.degrees(np.arccos(min(1.0, abs(q[0])))))
    return float(np.mean(angs)) if angs else float('nan')


def main():
    rig = Rig26()
    for sid, h, (f0, f1), contact, label in STRIKES:
        joint, side = JOINT[sid]
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        print(f'--- {sid} ({label}) window f{f0}-{f1} contact f{contact} ---')
        # scan the window every 5f: joint in root frame
        best = None
        for f in range(f0, f1 + 1, 5):
            W = fk_subset(rig, named, f, ['J_Root', joint])
            Rr = W['J_Root'][1]
            pr = W['J_Root'][0]
            w = Rr.T @ (W[joint][0] - pr)
            fwd, lat, up = -w[2], w[0], -w[1]
            if best is None or fwd > best[1]:
                best = (f, fwd, lat, up)
        # contact frame detail + neighbours
        for f in [contact - 10, contact - 5, contact, contact + 5,
                  contact + 10]:
            if f < f0 or f > f1:
                continue
            W = fk_subset(rig, named, f, ['J_Root', joint])
            Rr = W['J_Root'][1]
            pr = W['J_Root'][0]
            w = Rr.T @ (W[joint][0] - pr)
            c = f' curl {curl(rig, named, f, side):5.1f}' if side else ''
            print(f'  f{f} {joint} root (fwd { -w[2]:6.1f}, lat {w[0]:6.1f}, '
                  f'up {-w[1]:6.1f}){c}')
        print(f'  max-fwd in window: f{best[0]} '
              f'(fwd {best[1]:.1f}, lat {best[2]:.1f}, up {best[3]:.1f})')


if __name__ == '__main__':
    main()
