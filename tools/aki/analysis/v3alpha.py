#!/usr/bin/env python3
"""v3-alpha harness: test converter designs against the fold (S4) + G3 + Gore.

Design axes under test:
  relativize: hinge delta = (joint - parent) channel minus stance ditto
              (channels are absolute orientations; v2 stacks them as relative)
  frame:      world (v2: fixed axes) vs local (axis carried by parent chain)
  torso_axis: Z (pitch) or Y (yaw) for LowerAb/UpperBody
  neck_axis:  Z or Y for Neck/Head
  limb_axis:  Z (v2) — limbs keep Z in all variants here

Scoring per variant:
  S4 fold% + worst pitch on the 11 FAIL clips (want fold ~0, pitch < ~70)
  G3 Rock Bottom lean gain (want >= 0.03 m)
  G5 Gore: chest leans forward at impact dip (want lean > lean0)
  G1 stance + G6 worst bone err (want PASS / <= 0.02)
"""
import math, os, sys
import numpy as np

sys.path.insert(0, os.path.expanduser('~/workspace/bannon-upgrade-retargetfix/tools/aki'))
import aki_to_bannon as v2

BANK = os.path.expanduser('~/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations')

FAIL11 = {
    'CLOTHESLINE_P1': '3445', 'CLOTHESLINE_HELL_P1': '3B69',
    'LARIAT_P1': '3781', 'FLYING_LARIAT_P1': '3BBE', 'BIG_BOOT': '3AC5',
    'RUNNING_KNEE_P1': '3499', 'DOWNWARD_ELBOW': '3B49',
    'ELBOW_DROP_P1': '409D', 'STRAIGHT_PUNCH': '332F',
    'SPINNING_ELBOW': '3ABF', 'BACK_ELBOW': '3B3E',
}
# v2 fold% (frame_verdicts.md) for comparison
V2_FOLD = {'CLOTHESLINE_P1': 61, 'CLOTHESLINE_HELL_P1': 38, 'LARIAT_P1': 53,
           'FLYING_LARIAT_P1': 25, 'BIG_BOOT': 52, 'RUNNING_KNEE_P1': 68,
           'DOWNWARD_ELBOW': 30, 'ELBOW_DROP_P1': 65, 'STRAIGHT_PUNCH': 33,
           'SPINNING_ELBOW': None, 'BACK_ELBOW': None}

PARENT = {'LowerAb': 'Pelvis', 'UpperBody': 'LowerAb', 'Neck': 'UpperBody',
          'Head': 'Neck', 'UpperLeftArm': 'UpperBody', 'LowerLeftArm': 'UpperLeftArm',
          'UpperRightArm': 'UpperBody', 'LowerRightArm': 'UpperRightArm',
          'UpperLeftLeg': 'Pelvis', 'LowerLeftLeg': 'UpperLeftLeg',
          'UpperRightLeg': 'Pelvis', 'LowerRightLeg': 'UpperRightLeg'}
TORSO = {'LowerAb', 'UpperBody'}
NECKHEAD = {'Neck', 'Head'}


def wrap_pi(a):
    return (a + math.pi) % (2 * math.pi) - math.pi


def fk_frame_v3(rots, om_y, stance, relativize=True, frame='world',
                torso_axis='Z', neck_axis='Z', limb_axis='Z'):
    pts = {k: np.array(v, dtype=float) for k, v in v2.REST.items()}
    dy = om_y * stance.scale_y - v2.REST['pelvis'][1]
    for k in pts:
        pts[k][1] += dy
    R_acc = {k: np.eye(3) for k in pts}
    # Pelvis yaw (absolute, never relativized, never wrapped).
    yaw = (rots['Pelvis'] - stance.rot['Pelvis']) * v2.SIGN
    if abs(yaw) > 1e-9:
        R = v2.rot_matrix('Y', yaw)
        c = pts['pelvis'].copy()
        for k in pts:
            if k != 'pelvis':
                pts[k] = c + R @ (pts[k] - c)
        for k in R_acc:
            R_acc[k] = R @ R_acc[k]

    def delta_for(aki):
        if relativize and aki in PARENT:
            par = PARENT[aki]
            rel = (rots[aki] - rots[par]) - (stance.rot[aki] - stance.rot[par])
            return wrap_pi(rel) * v2.SIGN
        return (rots[aki] - stance.rot[aki]) * v2.SIGN

    for aki, pivot, downstream, axis, side in v2.HINGES:
        if aki == 'Pelvis':
            continue
        d = delta_for(aki)
        if side == 'R' and v2.MIRROR_RIGHT:
            d = -d
        if abs(d) < 1e-9:
            continue
        ax = axis
        if aki in TORSO:
            ax = torso_axis
        elif aki in NECKHEAD:
            ax = neck_axis
        elif aki not in TORSO and aki not in NECKHEAD:
            ax = limb_axis
        if frame == 'local':
            a_world = R_acc[pivot] @ v2.AXES[ax]
            a_world = a_world / (np.linalg.norm(a_world) or 1.0)
            # Rodrigues about arbitrary unit axis
            K = np.array([[0, -a_world[2], a_world[1]],
                          [a_world[2], 0, -a_world[0]],
                          [-a_world[1], a_world[0], 0]])
            R = np.eye(3) + math.sin(d) * K + (1 - math.cos(d)) * (K @ K)
        else:
            R = v2.rot_matrix(ax, d)
        c = pts[pivot].copy()
        for k in downstream:
            pts[k] = c + R @ (pts[k] - c)
        for k in downstream:
            R_acc[k] = R @ R_acc[k]
    return {k: pts[k] for k in v2.POSE_JOINTS}


def fk_clip_v3(clip, stance, **kw):
    rots = v2.unwrap_rotations(clip)
    om_y = v2.despike_121(clip[:, v2.J['OverallMovement'], 1].astype(float))
    frames = []
    for f in range(clip.shape[0]):
        rf = {k: v[f] for k, v in rots.items()}
        fr = fk_frame_v3(rf, om_y[f], stance, **kw)
        v2.repair_floor(fr)
        frames.append(fr)
    return frames


def s4_metrics(frames):
    """fold% (head below chest-0.05), worst pitch (pelvis->chest from vertical),
    hdlow, fly2 counts — the easymoves S4 definitions."""
    n = len(frames)
    fold = hdlow = fly2 = 0
    worst_pitch = 0.0
    for fr in frames:
        if fr['head'][1] < fr['chest'][1] - 0.05:
            fold += 1
        if fr['head'][1] < 1.0 and fr['pelvis'][1] > 0.8:
            hdlow += 1
        if fr['ftL'][1] > 0.5 and fr['ftR'][1] > 0.5 and fr['pelvis'][1] > 0.85:
            fly2 += 1
        v = fr['chest'] - fr['pelvis']
        vn = np.linalg.norm(v)
        if vn > 1e-9:
            ang = math.degrees(math.acos(max(-1.0, min(1.0, v[1] / vn))))
            worst_pitch = max(worst_pitch, ang)
    return {'fold_pct': 100.0 * fold / n, 'fold_n': fold, 'n': n,
            'worst_pitch': worst_pitch, 'hdlow': hdlow, 'fly2': fly2}


def g3_lean(stance, **kw):
    clip = v2.load_clip(BANK, '37FA')
    frames = fk_clip_v3(clip, stance, **kw)
    lean = np.array([fr['chest'][0] - fr['pelvis'][0] for fr in frames])
    py = np.array([fr['pelvis'][1] for fr in frames])
    return lean.max() - lean[0], py.max() - py[0], py.max() - py[-1]


def gore_lean(stance, **kw):
    clip = v2.load_clip(BANK, '3BBA')
    frames = fk_clip_v3(clip, stance, **kw)
    om = clip[:, v2.J['OverallMovement'], :].astype(int)
    dip = int(np.argmin(om[:, 1]))
    lean = frames[dip]['chest'][0] - frames[dip]['pelvis'][0]
    lean0 = frames[0]['chest'][0] - frames[0]['pelvis'][0]
    py = np.array([fr['pelvis'][1] for fr in frames])
    return lean - lean0, py.min(), dip


def g6_worst(stance, fids, **kw):
    worst = 0.0
    for fid in fids:
        clip = v2.load_clip(BANK, fid)
        frames = fk_clip_v3(clip, stance, **kw)
        for fr in frames:
            for a, b in v2.BONES:
                rest = float(np.linalg.norm(np.array(v2.REST[a]) - np.array(v2.REST[b])))
                got = float(np.linalg.norm(fr[a] - fr[b]))
                worst = max(worst, abs(got - rest))
    return worst


VARIANTS = [
    ('v2-baseline (abs, world Z)', dict(relativize=False, frame='world', torso_axis='Z', neck_axis='Z')),
    ('rel + world Z', dict(relativize=True, frame='world', torso_axis='Z', neck_axis='Z')),
    ('rel + local Z', dict(relativize=True, frame='local', torso_axis='Z', neck_axis='Z')),
    ('rel + world Z torso / Y neck', dict(relativize=True, frame='world', torso_axis='Z', neck_axis='Y')),
    ('rel + local Z torso / Y neck', dict(relativize=True, frame='local', torso_axis='Z', neck_axis='Y')),
    ('rel + world Y torso / Y neck', dict(relativize=True, frame='world', torso_axis='Y', neck_axis='Y')),
    ('rel + local Y torso / Y neck', dict(relativize=True, frame='local', torso_axis='Y', neck_axis='Y')),
]


def main():
    stance = v2.StanceRef(BANK)
    for label, kw in VARIANTS:
        print(f'===== {label} =====')
        tot_fold = 0
        tot_n = 0
        worst_all = 0.0
        for name, fid in FAIL11.items():
            clip = v2.load_clip(BANK, fid)
            frames = fk_clip_v3(clip, stance, **kw)
            m = s4_metrics(frames)
            tot_fold += m['fold_n']
            tot_n += m['n']
            worst_all = max(worst_all, m['worst_pitch'])
            v2f = V2_FOLD[name]
            v2s = f'{v2f}%' if v2f is not None else 'n/a'
            print(f"  {name:22s} fold {m['fold_n']:2d}/{m['n']:2d} ({m['fold_pct']:4.0f}%, v2 {v2s}) pitch {m['worst_pitch']:5.0f} hdlow {m['hdlow']:2d} fly2 {m['fly2']:2d}")
        lg, rise, fall = g3_lean(stance, **kw)
        gl, gminy, dip = gore_lean(stance, **kw)
        g6 = g6_worst(stance, ['2DD9', '3BBA', '37FA'], **kw)
        print(f"  TOTAL fold {tot_fold}/{tot_n} ({100*tot_fold/tot_n:.0f}%) worst pitch {worst_all:.0f} | "
              f"G3 lean gain {lg:.3f} (want >=0.03) rise {rise:.2f} fall {fall:.2f} | "
              f"Gore impact lean {gl:+.3f} (want >0) min pelvis {gminy:.2f} | G6 worst {g6:.4f} (want <=0.02)")


if __name__ == '__main__':
    main()
