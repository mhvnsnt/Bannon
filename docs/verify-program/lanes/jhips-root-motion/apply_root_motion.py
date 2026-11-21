#!/usr/bin/env python3
"""Apply the decoded J_Hips root motion to the 138 PARTIAL per-move
JSONs (K2 lane output), flipping them to FULL.

For each PARTIAL file:
  - decode root motion for attacker + receiver (yanm_root.py)
  - sample both absolute trajectories per frame over the common
    frames (min of the two clip lengths)
  - add relative-translation keyframes + derived metrics to the
    positioning section (facing + event tables kept intact)
  - coverage partial -> full; gap_reason -> null
  - minimal prose updates where the file asserts the decode does
    not exist (ik.method, ik.limitations[0], reaction_note) --
    all IK/reaction DATA (numbers, keyframes, metrics) untouched.

Writes updated files to out/ik/2k/ (mirror of the K2 out dir).
Usage: apply_root_motion.py [--moves a,b] [--all]
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe')
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from yanm_root import load as load_root  # noqa: E402

LANE = os.path.dirname(os.path.abspath(__file__))
K2 = '/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-k2/work'
SRC = os.path.join(K2, 'out', 'ik', '2k')
PAC = '/home/hatch/workspace/pac-toolchain/'
OUT = os.path.join(LANE, 'out', 'ik', '2k')
FPS = 60
# Hips height above the mat ~= HEIGHT_REF - y (calibrated 2026-11-19:
# standing starts give float2 + footY median 95.7 over 59 planted-
# upright clips; see J_HIPS_ROOT_MOTION.md).
HEIGHT_REF = 96.0
# y at/above this = hips on/near the mat (lying y is ~90-95).
MAT_Y = 80.0

METHOD = (
    "J_Hips Part B root motion, decoded 2026-11-19 (yanm_root.py v1): "
    "8-byte big-endian records (i16 dx, dy, dz, u16 dt); dt sums to the "
    "clip frame count; value = root displacement over [frame, frame+dt), "
    "so position is the forward cumulative sum; scale = first trailing "
    "float of the J_Hips entry (cm/unit); absolute start = next three "
    "trailing floats. 0x5100 clips carry the track in the third pair. "
    "Max speeds are 5-frame smoothed: one record per clip sits at "
    "|value| 32766 (a single-frame spike; meaning open -- see "
    "saturated_records in decoder_validation). "
    "Validated on run/moonwalk/dance/suplex/spear (see "
    "lanes/jhips-root-motion/J_HIPS_ROOT_MOTION.md)."
)
COORDS = (
    "Shared pair frame, cm, 60 fps. Origin at the receiver's start ground "
    "position (receiver starts at x~=0, z~=0). x = lateral, y = vertical "
    "(+down: standing ~=3-10, lying ~=90-95; hips height above the mat is "
    "about 96 - y cm, +/-10 cm), z = forward. Both performers' clips share "
    "the frame."
)


def r1(v):
    return round(float(v), 1)


def rv(v):
    return [r1(x) for x in v]


def build_positioning(move_id, doc, fk):
    """Compute the new positioning section for one PARTIAL move."""
    pair = doc['source_game_clips']['pair']
    n_a = pair['attacker_frames']
    n_r = pair['receiver_frames']
    n = min(n_a, n_r)
    paths = {}
    for role in ('attacker', 'receiver'):
        paths[role] = fk['performers'][role]['path']
    roots = {}
    val = {}
    for role in ('attacker', 'receiver'):
        rt = load_root(os.path.join(PAC, paths[role]))
        roots[role] = rt
        val[role] = {
            'variant': rt.variant,
            'starting_id': hex(rt.starting_id),
            'scale_cm_per_unit': round(rt.scale, 6),
            'n_records': rt.n_records,
            'n_records_in_clip': rt.n_in_clip,
            'dt_sum': rt.dt_sum,
            'frames': rt.frames,
            'dt_sum_equals_frame_count': rt.dt_valid,
            'truncated_take': rt.truncated,
            'saturated_records': rt.saturated,
        }
    pos_a = np.array(roots['attacker'].sample_all(n))
    pos_r = np.array(roots['receiver'].sample_all(n))
    rel = pos_r - pos_a
    dist = np.linalg.norm(rel, axis=1)
    hdist = np.linalg.norm(rel[:, [0, 2]], axis=1)

    # keyframe frames: fractions + receiver fall onset + max incl
    # + shared event frames (dedup, in range)
    fracs = [0.0, 0.25, 0.5, 0.75, 1.0]
    kf_frames = {int(round(f * (n - 1))) for f in fracs}
    reac = doc.get('reaction') or {}
    for k in ('fall_onset_frame', 'max_inclination_frame'):
        v = reac.get(k)
        if isinstance(v, int) and 0 <= v < n:
            kf_frames.add(v)
    for _fn, evs in (pair.get('shared_event_frames') or {}).items():
        for ev in evs:
            f = ev.get('frame')
            if isinstance(f, int) and 0 <= f < n:
                kf_frames.add(f)
    keyframes = []
    for f in sorted(kf_frames):
        keyframes.append({
            'frame': f,
            't_s': round(f / FPS, 2),
            'attacker_cm': rv(pos_a[f]),
            'receiver_cm': rv(pos_r[f]),
            'relative_cm': rv(rel[f]),
            'horizontal_distance_cm': r1(hdist[f]),
            'distance_cm': r1(dist[f]),
        })

    def path_length(p):
        return float(np.linalg.norm(np.diff(p, axis=0), axis=1).sum())

    def max_speed(p):
        # 5-frame central difference: robust to the single-frame
        # saturated-record spike (one record per clip sits at
        # |value| 32766; the raw 1-frame speed there is not a
        # sustained velocity).
        if len(p) < 5:
            sp = np.linalg.norm(np.diff(p, axis=0), axis=1) * FPS
            i = int(sp.argmax()) if len(sp) else 0
            return (float(sp[i]) if len(sp) else 0.0, i)
        sp = np.linalg.norm(p[4:] - p[:-4], axis=1) / 4.0 * FPS
        i = int(sp.argmax())
        return (float(sp[i]), i + 2)

    # heights from y (height ~= 94 - y)
    h_a = HEIGHT_REF - pos_a[:, 1]
    h_r = HEIGHT_REF - pos_r[:, 1]
    apex_r = int(h_r.argmax())
    landing = None
    if h_r[apex_r] > 54.0:  # genuinely airborne (apex > ~54 cm)
        after = np.where(h_r[apex_r:] < (HEIGHT_REF - MAT_Y))[0]
        if len(after):
            landing = apex_r + int(after[0])
    sp_a, sp_a_f = max_speed(pos_a)
    sp_r, sp_r_f = max_speed(pos_r)
    metrics = {
        'common_frames': n,
        'attacker_frames': n_a,
        'receiver_frames': n_r,
        'initial_separation_cm': r1(dist[0]),
        'initial_horizontal_separation_cm': r1(hdist[0]),
        'end_separation_cm': r1(dist[-1]),
        'end_horizontal_separation_cm': r1(hdist[-1]),
        'min_separation_cm': r1(dist.min()),
        'min_separation_frame': int(dist.argmin()),
        'max_separation_cm': r1(dist.max()),
        'max_separation_frame': int(dist.argmax()),
        'attacker_path_length_cm': r1(path_length(pos_a)),
        'receiver_path_length_cm': r1(path_length(pos_r)),
        'attacker_net_displacement_cm': r1(np.linalg.norm(pos_a[-1] - pos_a[0])),
        'receiver_net_displacement_cm': r1(np.linalg.norm(pos_r[-1] - pos_r[0])),
        'attacker_max_speed_cm_s': r1(sp_a),
        'attacker_max_speed_frame': sp_a_f,
        'receiver_max_speed_cm_s': r1(sp_r),
        'receiver_max_speed_frame': sp_r_f,
        'attacker_end_height_cm': r1(h_a[-1]),
        'receiver_end_height_cm': r1(h_r[-1]),
        'attacker_max_height_cm': r1(h_a.max()),
        'attacker_max_height_frame': int(h_a.argmax()),
        'receiver_max_height_cm': r1(h_r.max()),
        'receiver_apex_frame': apex_r,
        'receiver_landing_frame': landing,
    }
    checks = []
    for role in ('attacker', 'receiver'):
        v = val[role]
        if v['dt_sum_equals_frame_count']:
            checks.append(f"{role}: root dt-sum {v['dt_sum']} == "
                          f"{v['frames']} frames")
        else:
            checks.append(f"{role}: TRUNCATED take (root dt-sum "
                          f"{v['dt_sum']} > {v['frames']} frames); "
                          f"records past the clip end excluded")
    checks.append("receiver starts at the pair origin "
                  f"(x={r1(pos_r[0][0])}, z={r1(pos_r[0][2])})")
    checks.append(f"end separation {r1(dist[-1])} cm; "
                  f"receiver end height {r1(h_r[-1])} cm "
                  f"({'lying' if h_r[-1] < 25 else 'standing' if h_r[-1] > 60 else 'crouched/bridged'})")

    old = doc['positioning']
    new = {
        'status': 'decoded',
        'reason': ('Attacker-receiver relative translation over time, '
                   'decoded from the J_Hips Part B root-motion tracks '
                   '(yanm_root.py v1). Keyframes below give both '
                   'performers\' absolute hips positions and their '
                   'relative translation at 0/25/50/75/100% plus the '
                   'receiver fall-onset / max-inclination frames and the '
                   'shared event frames.'),
        'method': METHOD,
        'coordinate_frame': COORDS,
        'decoder_validation': {'clips': val, 'checks': checks},
        'root_motion': {
            'attacker': {
                'start_cm': rv(pos_a[0]),
                'end_cm': rv(pos_a[-1]),
                'frames': n_a,
            },
            'receiver': {
                'start_cm': rv(pos_r[0]),
                'end_cm': rv(pos_r[-1]),
                'frames': n_r,
            },
        },
        'translation_keyframes': keyframes,
        'metrics': metrics,
        'facing_at_fractions': old.get('facing_at_fractions'),
        'shared_event_frames': old.get('shared_event_frames'),
        'event_tables': old.get('event_tables'),
    }
    if n_a != n_r:
        new['frame_note'] = (
            f"Attacker and receiver clips are not equal-length "
            f"({n_a} vs {n_r} frames); relative positioning is sampled "
            f"over the {n} common frames (frame-aligned by index from "
            f"the shared clip start).")
    return new


OLD_IK_SENTENCE = (
    "No root motion (J_Hips Part B undecoded) -- figures animate in "
    "place, hips height constant, so falls are measured by spine "
    "inclination + head height relative to the hips, not by descent."
)
NEW_IK_SENTENCE = (
    "Root motion decoded (J_Hips Part B; see positioning) -- the joint "
    "positions in this section remain root-relative (hips fixed at the "
    "rest offset), so falls are still measured here by spine inclination "
    "+ head height relative to the hips; absolute hips height over time "
    "is in positioning."
)
OLD_LIMITATION = ("No root motion: figures animate in place; "
                  "hips height is constant.")
NEW_LIMITATION = ("Joint positions are root-relative (hips fixed at the "
                  "rest offset); the absolute hips trajectory is in "
                  "positioning (root motion decoded).")
OLD_REACTION_TAIL = " No descent or bounce is measurable without root motion."
NEW_REACTION_TAIL = (" Descent, apex height, and landing frame are in "
                     "positioning (root motion decoded).")


def update_file(move_id):
    src = os.path.join(SRC, f'{move_id}.json')
    doc = json.load(open(src))
    assert doc['coverage'] == 'partial', f'{move_id}: not partial'
    fk = json.load(open(os.path.join(K2, 'fk', f'{move_id}.json')))
    doc['positioning'] = build_positioning(move_id, doc, fk)
    doc['coverage'] = 'full'
    doc['gap_reason'] = None
    # Minimal prose updates where the file asserts the decode does
    # not exist. All IK/reaction DATA is untouched.
    m = doc['ik']['method']
    assert OLD_IK_SENTENCE in m, f'{move_id}: ik.method sentence not found'
    doc['ik']['method'] = m.replace(OLD_IK_SENTENCE, NEW_IK_SENTENCE)
    lims = doc['ik']['limitations']
    assert OLD_LIMITATION in lims, f'{move_id}: limitation not found'
    lims[lims.index(OLD_LIMITATION)] = NEW_LIMITATION
    rn = doc.get('reaction_note') or ''
    if OLD_REACTION_TAIL in rn:
        doc['reaction_note'] = rn.replace(OLD_REACTION_TAIL,
                                          NEW_REACTION_TAIL)
    os.makedirs(OUT, exist_ok=True)
    dst = os.path.join(OUT, f'{move_id}.json')
    json.dump(doc, open(dst, 'w'), indent=1)
    return dst


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument('--moves', default=None)
    ap.add_argument('--all', action='store_true')
    args = ap.parse_args()
    if args.all:
        todo = sorted(f[:-5] for f in os.listdir(SRC)
                      if f.endswith('.json')
                      and json.load(open(os.path.join(SRC, f)))['coverage'] == 'partial')
    else:
        todo = [m.strip() for m in (args.moves or '').split(',') if m.strip()]
    print(f'{len(todo)} PARTIAL moves to update')
    ok, fail = 0, []
    for mid in todo:
        try:
            update_file(mid)
            ok += 1
        except Exception as e:  # noqa: BLE001 - report and continue
            fail.append((mid, f'{type(e).__name__}: {e}'))
            print(f'  FAIL {mid}: {e}')
    print(f'updated {ok}/{len(todo)}')
    if fail:
        print('failures:')
        for mid, e in fail:
            print(f'  {mid}: {e}')


if __name__ == '__main__':
    main()
