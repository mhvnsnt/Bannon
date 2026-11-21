#!/usr/bin/env python3
"""Probe the AKI bank for the yaw-hinge mechanism (converter v3 diagnosis).

Q1: which joints carry the big rotation deltas in the FAIL clips vs PASS clips?
Q2: are pivot_x/pivot_z constant per joint (geometry) or motion?
Q3: do MV channels carry motion?
Q4: in spin moves, do torso deltas track the pelvis yaw sweep?
"""
import math, os, sys
import numpy as np

BANK = os.path.expanduser('~/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations')

AKI_JOINTS = [
    'Pelvis', 'OverallMovement', 'LowerAb', 'LowerAbMovement',
    'UpperBody', 'UpperBodyMovement', 'Neck', 'Head',
    'LowerLeftLeg', 'UpperLeftLeg', 'LeftLegMovement', 'LeftFoot',
    'LeftHand', 'LeftFingers', 'LowerLeftArm', 'UpperLeftArm',
    'LeftArmMovement', 'LowerRightLeg', 'UpperRightLeg',
    'RightLegMovement', 'RightFoot', 'LowerRightArm', 'RightHand',
    'RightFingers', 'UpperRightArm', 'RightArmMovement',
]
J = {n: i for i, n in enumerate(AKI_JOINTS)}
PR = [j for j in AKI_JOINTS if 'Movement' not in j]

CLIPS = {
    # FAIL (v2 frames)
    'CLOTHESLINE_P1': '3445', 'CLOTHESLINE_HELL_P1': '3B69',
    'LARIAT_P1': '3781', 'FLYING_LARIAT_P1': '3BBE', 'BIG_BOOT': '3AC5',
    'RUNNING_KNEE_P1': '3499', 'DOWNWARD_ELBOW': '3B49',
    'ELBOW_DROP_P1': '409D', 'STRAIGHT_PUNCH': '332F',
    'SPINNING_ELBOW': '3ABF', 'BACK_ELBOW': '3B3E',
    # PASS / controls
    'GORE': '3BBA', 'ROCK_BOTTOM': '37FA', 'FALLAWAY_P1': '33F1',
    'HOOK_PUNCH': '3326', 'TIE_UP_P1': '35B7', 'JAB': '332D',
    'UPPERCUT': '3B5D', 'RUNNING': '2E3F',
}
STANCE = '2DD9'


def load(fid):
    return np.load(os.path.join(BANK, 'clips', f'anim_{fid}.npy')).astype(float)


def unwrap_rot(clip):
    out = {}
    for name in PR:
        raw = clip[:, J[name], 1]
        out[name] = np.unwrap(raw, period=1024.0) * (2 * math.pi / 1024.0)
    return out


def main():
    stance = load(STANCE)
    s_rots = unwrap_rot(stance)
    s_mean = {k: float(np.mean(v)) for k, v in s_rots.items()}

    print('=== Q1: per-joint delta range (deg) from stance mean ===')
    print('clip: nframes | Pelvis | LowerAb | UpperBody | Neck | Head | UArmL | UArmR | LArmL | LArmR | ULegL | ULegR | LLegL | LLegR')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        d = {}
        for k in PR:
            delta = (rots[k] - s_mean[k]) * 180 / math.pi
            d[k] = (delta.max() - delta.min())
        print(f"{name}: {clip.shape[0]}f | Pel {d['Pelvis']:6.0f} | LAb {d['LowerAb']:6.0f} | UBd {d['UpperBody']:6.0f} | Nek {d['Neck']:5.0f} | Hed {d['Head']:5.0f} | UAL {d['UpperLeftArm']:6.0f} | UAR {d['UpperRightArm']:6.0f} | LAL {d['LowerLeftArm']:6.0f} | LAR {d['LowerRightArm']:6.0f} | ULL {d['UpperLeftLeg']:6.0f} | ULR {d['UpperRightLeg']:6.0f} | LLL {d['LowerLeftLeg']:6.0f} | LLR {d['LowerRightLeg']:6.0f}")

    print()
    print('=== Q1b: max ABS delta from stance (deg) — torso joints ===')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        m = {}
        for k in ('Pelvis', 'LowerAb', 'UpperBody', 'Neck', 'Head'):
            delta = (rots[k] - s_mean[k]) * 180 / math.pi
            m[k] = np.max(np.abs(delta))
        print(f"{name}: Pel {m['Pelvis']:6.0f} LAb {m['LowerAb']:6.0f} UBd {m['UpperBody']:6.0f} Nek {m['Neck']:5.0f} Hed {m['Head']:5.0f}")

    print()
    print('=== Q2: pivot channels — within-clip std and cross-clip mean (LowerAb, UpperBody, Pelvis, UpperLeftArm) ===')
    for jname in ('Pelvis', 'LowerAb', 'UpperBody', 'UpperLeftArm', 'Head'):
        print(f'-- {jname}:')
        for name, fid in [('STANCE', STANCE), ('CLOTHESLINE_P1', '3445'), ('GORE', '3BBA'), ('SPINNING_ELBOW', '3ABF')]:
            clip = load(fid)
            px = clip[:, J[jname], 0]
            pz = clip[:, J[jname], 2]
            print(f"   {name}: pivot_x mean {px.mean():8.1f} std {px.std():6.1f} range [{px.min():.0f},{px.max():.0f}] | pivot_z mean {pz.mean():8.1f} std {pz.std():6.1f} range [{pz.min():.0f},{pz.max():.0f}]")

    print()
    print('=== Q3: MV channels — within-clip range (LowerAbMovement, LeftArmMovement) ===')
    for jname in ('LowerAbMovement', 'UpperBodyMovement', 'LeftArmMovement', 'RightLegMovement'):
        print(f'-- {jname}:')
        for name, fid in [('STANCE', STANCE), ('CLOTHESLINE_P1', '3445'), ('GORE', '3BBA')]:
            clip = load(fid)
            ch = clip[:, J[jname], :]
            print(f"   {name}: x range [{ch[:,0].min():.0f},{ch[:,0].max():.0f}] y [{ch[:,1].min():.0f},{ch[:,1].max():.0f}] z [{ch[:,2].min():.0f},{ch[:,2].max():.0f}]")

    print()
    print('=== Q4: spin moves — pelvis yaw sweep vs torso deltas (deg, per frame, every 4th) ===')
    for name, fid in [('SPINNING_ELBOW', '3ABF'), ('BACK_ELBOW', '3B3E')]:
        clip = load(fid)
        rots = unwrap_rot(clip)
        print(f'-- {name} ({clip.shape[0]}f):')
        for f in range(0, clip.shape[0], 4):
            row = ' '.join(f"{k}={(rots[k][f]-s_mean[k])*180/math.pi:+6.0f}"
                           for k in ('Pelvis', 'LowerAb', 'UpperBody', 'Neck', 'Head'))
            print(f'   f{f:2d}: {row}')


if __name__ == '__main__':
    main()
