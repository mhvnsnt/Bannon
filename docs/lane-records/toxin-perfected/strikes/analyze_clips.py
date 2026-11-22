#!/usr/bin/env python3
"""analyze_clips.py — FK-analyze the strike-candidate 2K26 AnimIT clips.

For each candidate: root travel, hips-height range (on feet vs on the ground),
fist forward-extension peaks + speed (punch/chop/forearm/clothesline/elbow),
foot-height peaks (kicks), and the frame of each peak (for contact frames).
Attacker-vs-receiver is read from the motion itself: the striker stays on their
feet and throws a limb; the receiver is on the ground or reacting.
"""
import json
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, quat_mat, CLIPS  # noqa: E402

KEY = ['J_Root', 'J_Hips', 'J_Chest', 'J_Head', 'J_Wrist_L', 'J_Wrist_R',
       'J_Elbow_L', 'J_Elbow_R', 'J_Foot_L', 'J_Foot_R', 'J_Knee_L', 'J_Knee_R',
       'J_Shoulder_L', 'J_Shoulder_R']


def fk_subset(rig, named, f, joints):
    """World (pos, rot) for `joints` + ancestors only, 2K26 space."""
    W = {}

    def get(n):
        if n in W:
            return W[n]
        p = rig.parent.get(n)
        pp, pr = get(p) if p else (np.zeros(3), np.eye(3))
        b = named.get(n)
        lt = rig.rest_t[n] + (b[0][f] if b else 0.0)
        lr = quat_mat(b[1][f]) if b else rig.rest_r[n]
        W[n] = (pp + pr @ lt, pr @ lr)
        return W[n]

    return {j: get(j) for j in joints}


def analyze(path):
    rig = analyze.rig
    frames, named, dummy, meta = load_clip(path, rig)
    pos = {j: np.zeros((frames, 3)) for j in KEY}
    rot = {j: np.zeros((frames, 3, 3)) for j in ['J_Hips']}
    for f in range(frames):
        W = fk_subset(rig, named, f, KEY)
        for j in KEY:
            pos[j][f] = W[j][0]
        rot['J_Hips'][f] = W['J_Hips'][1]
    # dummy-hash identity check
    dummy_ok = True
    if dummy:
        c = json.load(open(path))
        for b in c['bones']:
            if b['hash'] in dummy:
                qs = {tuple(q) for q in b['q']}
                ts = {tuple(t) for t in b['t'] if t is not None}
                if qs != {(1, 0.0, 0.0, 0.0)} or ts - {(0.0, 0.0, 0.0)}:
                    dummy_ok = False
    # root travel (horizontal, cm)
    root = pos['J_Root'][:, [0, 2]]
    travel = float(np.linalg.norm(root.max(0) - root.min(0)))
    # hips height above ground (cm; -Y is up, ground y=0)
    hips_h = -pos['J_Hips'][:, 1]
    # fist forward extension in hips frame: forward = -Z of hips frame
    fwd = {}
    speed = {}
    for side in ('L', 'R'):
        w = pos[f'J_Wrist_{side}']
        rel = np.einsum('fij,fj->fi', np.transpose(rot['J_Hips'], (0, 2, 1)),
                        w - pos['J_Hips'])
        fwd[side] = -rel[:, 2]  # cm forward of hips centre
        v = np.linalg.norm(np.diff(w, axis=0), axis=1) * 60 / 100  # m/s
        speed[side] = float(v.max())
    foot_h = {s: -pos[f'J_Foot_{s}'][:, 1] for s in ('L', 'R')}
    # t-offset magnitudes (non-root bones)
    tmax = 0.0
    tmax_bone = None
    for n, (t, q) in named.items():
        m = float(np.abs(t).max()) if len(t) else 0.0
        if n != 'J_Root' and m > tmax:
            tmax, tmax_bone = m, n
    root_tmax = float(np.abs(named['J_Root'][0]).max()) if 'J_Root' in named else 0.0
    return {
        'file': path.split('/')[-1], 'move': meta.get('move_name'),
        'frames': frames, 'tracks': meta.get('tracks'), 'bones': len(named),
        'dummy': dummy, 'dummy_identity': dummy_ok,
        'root_travel_cm': round(travel, 1),
        'hips_h_min': round(float(hips_h.min()), 1),
        'hips_h_max': round(float(hips_h.max()), 1),
        'hips_h_mean': round(float(hips_h.mean()), 1),
        'fist_fwd_L_cm': round(float(fwd['L'].max()), 1),
        'fist_fwd_L_frame': int(fwd['L'].argmax()),
        'fist_fwd_R_cm': round(float(fwd['R'].max()), 1),
        'fist_fwd_R_frame': int(fwd['R'].argmax()),
        'fist_speed_L_ms': round(speed['L'], 1),
        'fist_speed_R_ms': round(speed['R'], 1),
        'foot_h_L_cm': round(float(foot_h['L'].max()), 1),
        'foot_h_L_frame': int(foot_h['L'].argmax()),
        'foot_h_R_cm': round(float(foot_h['R'].max()), 1),
        'foot_h_R_frame': int(foot_h['R'].argmax()),
        'tmax_nonroot_cm': round(tmax, 3), 'tmax_bone': tmax_bone,
        'root_tmax_cm': round(root_tmax, 2),
    }


CANDIDATES = [
    # punch reversal (motion 40) — attacker or receiver TBD by FK
    '5D8F564640B81344', '5D92D84640BB2601', '5D95D84640BD5BD8',
    '5D99464640C04C99', 'A86BD03D4D87D0B3', 'A872E43D4D8E115D',
    # running forearm (54)
    'FB7035FF45875C7E', 'FB73B9FF458A72A1', 'FB73BAFF458A7454',
    'FB73BBFF458A7607', 'FB73BDFF458A796D',
    # kick to head breaker (130)
    '3AF6984C790147DF', '3B0E224C7915113E', '85E4344385DFB247', '85E4364385DFB5AD',
    # right elbow breaker (132)
    '3DE78AB6642334E4', '3E067FB6643DD2C2', '48A34DD0A120E584', '48A34ED0A120E737',
    # back elbow breaker (133)
    '70B2E1B22167D543', 'A4ABFD99BAB14590', 'A4AC0099BAB14AA9', 'ADC23899BFF5A95B',
    # chop (4662)
    '17926A6CD2694320',
    # clotheslines — attackers (names identified by FNV)
    '650300B75FD7102D', '64FF7AB75FD3F6A4', '651AEBB75FEB7E5F',  # 11704a
    'BD06C923BF4124D3', 'BD036323BF3E41AA',  # 11706a
    'DDA853BB4CF3A88D', 'DDA4CDBB4CF08F04', 'DDA4CEBB4CF090B7',  # 18152a
    # kick reversal (825) — kicker or holder TBD by FK (sample 6 of 16)
    '07367460054423B8', '08DB847A3CFCA4A5', '08E28F7A3D02D604',
    '1064A0600A9CFFE7', 'FFD2E47A37C3D297', 'FE2DB860000B2216',
]


def main():
    analyze.rig = Rig26()
    out = []
    for h in CANDIDATES:
        r = analyze(CLIPS + h + '.json')
        out.append(r)
        print(f"{r['file']} {r['frames']:4d}f {r['tracks']}tr | {r['move']}")
        print(f"  root_travel={r['root_travel_cm']}cm hips_h={r['hips_h_min']}..{r['hips_h_max']} (mean {r['hips_h_mean']})")
        print(f"  fistFwd L={r['fist_fwd_L_cm']}cm@f{r['fist_fwd_L_frame']} R={r['fist_fwd_R_cm']}cm@f{r['fist_fwd_R_frame']} speed L={r['fist_speed_L_ms']} R={r['fist_speed_R_ms']} m/s")
        print(f"  footH L={r['foot_h_L_cm']}cm@f{r['foot_h_L_frame']} R={r['foot_h_R_cm']}cm@f{r['foot_h_R_frame']} | tmax_nonroot={r['tmax_nonroot_cm']}cm ({r['tmax_bone']}) root_t={r['root_tmax_cm']}cm | dummy={r['dummy']} identity={r['dummy_identity']}")
    json.dump(out, open('/home/hatch/workspace/bannon-toxin-perfected/strikes/clip_analysis.json', 'w'), indent=1)
    print('wrote clip_analysis.json')


if __name__ == '__main__':
    main()
