#!/usr/bin/env python3
"""Experiments A/B/D for the yaw-hinge diagnosis.

A: (joint_delta - pelvis_delta) trajectories — do torso channels track the
   pelvis (absolute-orientation signature) or move independently?
B: correlation pelvis-vs-torso per clip.
D: OM-x/z travel direction in the clothesline — does the root turn, or run straight?
"""
import math, os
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
    'CLOTHESLINE_P1': '3445', 'LARIAT_P1': '3781', 'SPINNING_ELBOW': '3ABF',
    'BACK_ELBOW': '3B3E', 'BIG_BOOT': '3AC5', 'DOWNWARD_ELBOW': '3B49',
    'STRAIGHT_PUNCH': '332F', 'GORE': '3BBA', 'ROCK_BOTTOM': '37FA',
    'FALLAWAY_P1': '33F1', 'HOOK_PUNCH': '3326',
}


def load(fid):
    return np.load(os.path.join(BANK, 'clips', f'anim_{fid}.npy')).astype(float)


def unwrap_rot(clip):
    return {n: np.unwrap(clip[:, J[n], 1], period=1024.0) * (2 * math.pi / 1024.0)
            for n in PR}


def main():
    stance = load('2DD9')
    s_rots = unwrap_rot(stance)
    s_mean = {k: float(np.mean(v)) for k, v in s_rots.items()}

    print('=== A: (joint_delta - pelvis_delta) in deg: range + max|.| over clip ===')
    print('If torso channels are ABSOLUTE orientations, LowerAb-Pelvis ~ 0.')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        d = {k: (rots[k] - s_mean[k]) * 180 / math.pi for k in PR}
        # branch-align: deltas differing by ~360 from pelvis are the same angle;
        # wrap each joint's delta relative to pelvis into [-180, 180].
        pel = d['Pelvis']
        out = []
        for k in ('LowerAb', 'UpperBody', 'Neck', 'Head'):
            rel = (d[k] - pel + 180) % 360 - 180
            out.append(f"{k}: range {rel.max()-rel.min():5.0f} max|.| {np.max(np.abs(rel)):5.0f}")
        print(f"{name}: " + ' | '.join(out))

    print()
    print('=== A2: parent-relative deltas (deg range): UpperBody-LowerAb, Neck-UpperBody, Head-Neck ===')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        d = {k: (rots[k] - s_mean[k]) * 180 / math.pi for k in PR}
        def rel(a, b):
            r = (d[a] - d[b] + 180) % 360 - 180
            return f"{r.max()-r.min():5.0f} (max|.| {np.max(np.abs(r)):4.0f})"
        print(f"{name}: UBd-LAb {rel('UpperBody','LowerAb')} | Nek-UBd {rel('Neck','UpperBody')} | Hed-Nek {rel('Head','Neck')}")

    print()
    print('=== A3: limb parent-relative deltas (deg range): UArm-UpperBody, LArm-UArm, ULeg-Pelvis, LLeg-ULeg ===')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        d = {k: (rots[k] - s_mean[k]) * 180 / math.pi for k in PR}
        def rel(a, b):
            r = (d[a] - d[b] + 180) % 360 - 180
            return f"{r.max()-r.min():5.0f}"
        print(f"{name}: UAL-UBd {rel('UpperLeftArm','UpperBody')} | LAL-UAL {rel('LowerLeftArm','UpperLeftArm')} | UAR-UBd {rel('UpperRightArm','UpperBody')} | LAR-UAR {rel('LowerRightArm','UpperRightArm')} | ULL-Pel {rel('UpperLeftLeg','Pelvis')} | LLL-ULL {rel('LowerLeftLeg','UpperLeftLeg')}")

    print()
    print('=== B: corr(pelvis_delta, joint_delta) per clip ===')
    for name, fid in CLIPS.items():
        clip = load(fid)
        rots = unwrap_rot(clip)
        d = {k: (rots[k] - s_mean[k]) for k in PR}
        cs = []
        for k in ('LowerAb', 'UpperBody', 'Neck', 'Head'):
            c = np.corrcoef(d['Pelvis'], d[k])[0, 1] if np.std(d[k]) > 0 else 0
            cs.append(f"{k} {c:+.2f}")
        print(f"{name}: " + ' '.join(cs))

    print()
    print('=== D: OM travel — clothesline + lariat + gore (x10/z10 low-10-bit, every 4th frame) ===')
    for name, fid in [('CLOTHESLINE_P1', '3445'), ('LARIAT_P1', '3781'), ('GORE', '3BBA'), ('SPINNING_ELBOW', '3ABF')]:
        clip = load(fid)
        om = clip[:, J['OverallMovement'], :].astype(int)
        x10 = om[:, 0] & 0x3FF
        z10 = om[:, 2] & 0x3FF
        y = om[:, 1]
        print(f"-- {name} ({clip.shape[0]}f): x range {x10.max()-x10.min()} z range {z10.max()-z10.min()} y range {y.max()-y.min()}")
        pts = ' '.join(f"f{f}:(x{x10[f]},z{z10[f]},y{y[f]})" for f in range(0, clip.shape[0], 5))
        print(f"   {pts}")


if __name__ == '__main__':
    main()
