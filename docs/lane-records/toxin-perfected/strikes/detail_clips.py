#!/usr/bin/env python3
"""detail_clips.py — per-clip strike detail: elbow/fist trajectories in the hips
frame (forward/lateral/up), foot height, hips-height trace. Resolves
attacker-vs-receiver and finds the contact frame for each shortlisted clip.
"""
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, quat_mat, CLIPS  # noqa: E402
from analyze_clips import fk_subset  # noqa: E402

KEY = ['J_Root', 'J_Hips', 'J_Chest', 'J_Wrist_L', 'J_Wrist_R',
       'J_Elbow_L', 'J_Elbow_R', 'J_Foot_L', 'J_Foot_R', 'J_Knee_L', 'J_Knee_R']

SHORTLIST = [
    ('PUNCH?', 'A86BD03D4D87D0B3'), ('PUNCH?', 'A872E43D4D8E115D'),
    ('PUNCH? hook?', '5D99464640C04C99'),
    ('FOREARM', 'FB73B9FF458A72A1'), ('FOREARM', 'FB73BBFF458A7607'),
    ('KICK-HEAD', '3AF6984C790147DF'), ('KICK-HEAD?', '3B0E224C7915113E'),
    ('ELBOW', '3DE78AB6642334E4'), ('ELBOW', '3E067FB6643DD2C2'),
    ('ELBOW', '48A34DD0A120E584'), ('ELBOW', '48A34ED0A120E737'),
    ('BACKELBOW', '70B2E1B22167D543'), ('BACKELBOW', 'A4ABFD99BAB14590'),
    ('BACKELBOW', 'A4AC0099BAB14AA9'), ('BACKELBOW', 'ADC23899BFF5A95B'),
    ('CHOP', '17926A6CD2694320'),
    ('CLOTHESLINE', '650300B75FD7102D'),
    ('KICK?', '08DB847A3CFCA4A5'), ('KICK?', 'FE2DB860000B2216'),
    ('KICK-HOLD?', '1064A0600A9CFFE7'),
]


def detail(rig, h):
    frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
    pos = {j: np.zeros((frames, 3)) for j in KEY}
    hipsR = np.zeros((frames, 3, 3))
    for f in range(frames):
        W = fk_subset(rig, named, f, KEY)
        for j in KEY:
            pos[j][f] = W[j][0]
        hipsR[f] = W['J_Hips'][1]
    Rinv = np.transpose(hipsR, (0, 2, 1))

    def rel(j):
        return np.einsum('fij,fj->fi', Rinv, pos[j] - pos['J_Hips'])

    # hips frame: -Z forward, +X left, -Y up  (same handedness as 2K26)
    out = {}
    for j in ['J_Wrist_L', 'J_Wrist_R', 'J_Elbow_L', 'J_Elbow_R', 'J_Knee_L', 'J_Knee_R']:
        r = rel(j)
        out[j] = {'fwd': -r[:, 2], 'lat': r[:, 0], 'up': -r[:, 1]}
    hips_h = -pos['J_Hips'][:, 1]
    foot_h = {s: -pos[f'J_Foot_{s}'][:, 1] for s in ('L', 'R')}
    # speeds
    spd = {}
    for j in ['J_Wrist_L', 'J_Wrist_R', 'J_Elbow_L', 'J_Elbow_R', 'J_Foot_L', 'J_Foot_R']:
        spd[j] = np.linalg.norm(np.diff(pos[j], axis=0), axis=1) * 60 / 100
    return {'frames': frames, 'move': meta.get('move_name'), 'out': out,
            'hips_h': hips_h, 'foot_h': foot_h, 'spd': spd, 'pos': pos}


def main():
    rig = Rig26()
    for label, h in SHORTLIST:
        d = detail(rig, h)
        o, f = d['out'], d['frames']
        print(f"== {label} {h} {f}f | {d['move']}")
        for j in ['J_Elbow_R', 'J_Elbow_L', 'J_Wrist_R', 'J_Wrist_L']:
            fw, la, up = o[j]['fwd'], o[j]['lat'], o[j]['up']
            print(f"  {j}: fwd max {fw.max():6.1f}@{fw.argmax():3d}  lat range {la.min():6.1f}..{la.max():6.1f}  "
                  f"up max {up.max():6.1f}@{up.argmax():3d}  speed max {d['spd'][j].max():5.1f} m/s")
        print(f"  footH L max {d['foot_h']['L'].max():6.1f}@{d['foot_h']['L'].argmax():3d} "
              f"R max {d['foot_h']['R'].max():6.1f}@{d['foot_h']['R'].argmax():3d}  "
              f"foot speed L {d['spd']['J_Foot_L'].max():5.1f} R {d['spd']['J_Foot_R'].max():5.1f} m/s")
        hh = d['hips_h']
        step = max(1, f // 24)
        trace = ' '.join(f'{hh[i]:.0f}' for i in range(0, f, step))
        print(f"  hips_h trace (every {step}f): {trace}")
        print(f"  hips_h min {hh.min():.0f}@f{hh.argmin()} max {hh.max():.0f} mean {hh.mean():.0f}")


if __name__ == '__main__':
    main()
