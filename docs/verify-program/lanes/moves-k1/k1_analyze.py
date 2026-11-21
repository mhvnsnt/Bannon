#!/usr/bin/env python3
"""K1 lane, Stage A: per-clip IK/positioning/reaction analysis for the AKI banks.

Analyzes every clip in the No Mercy bank (5,787, W3c-corrected, game-exact)
and the VPW2 bank (6,291) with the sibling converter's own FK
(tools/aki/aki_to_bannon.py, fetched from Bannon muse/web-upgrade via the
GitHub API -- reused, not rebuilt).

Per clip it derives, from the clip data only (no guessing):
  * IK: per-joint rotation deltas from the stance clip (deg), ranges,
    peak frames, max angular speeds; FK reach targets (hand/foot height,
    forward reach, speed in Bannon meters).
  * Positioning: OM trajectories (height in meters via stance calibration;
    x/z travel in raw 10-bit units -- scale unrecovered, see README),
    pelvis-height events (peak/impact), FK poses at keyframes.
  * Reaction: pelvis trajectory, fall speed, bounce count/height,
    motion-onset (contact) frame, sell joints.

Outputs (into OUT_DIR):
  clip_summaries_<game>.json   per-file_id stats (rounded)
  fk_frames_<game>.npz         per-frame FK positions, 7 key joints
                               (pelvis, chest, head, haL, haR, ftL, ftR)
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, '/tmp/k1/sibling')
import aki_to_bannon as ak  # noqa: E402  (sibling converter, reused)

LANE = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/moves-k1')
OUT_DIR = os.path.join(LANE, 'build')
os.makedirs(OUT_DIR, exist_ok=True)

BANKS = {
    'no-mercy': {
        'dir': os.path.expanduser('~/workspace/no-mercy-reextract/out/animations'),
        'stance': '2DD9',
    },
    'vpw2': {
        'dir': os.path.expanduser(
            '~/workspace/grok-declined-items/wh-jp-clone/teardown/'
            'virtual-pro-wrestling-2/animations'),
        'stance': '1A90',  # [Stance] Wrestling (move_anim_map.json)
    },
}

# FK joints kept per-frame (Bannon-space meters).
FK_JOINTS = ['pelvis', 'chest', 'head', 'haL', 'haR', 'ftL', 'ftR']
# Hinge joints reported in the IK joint table.
IK_JOINTS = ['Pelvis', 'LowerAb', 'UpperBody', 'Neck', 'Head',
             'UpperLeftArm', 'LowerLeftArm', 'UpperRightArm', 'LowerRightArm',
             'UpperLeftLeg', 'LowerLeftLeg', 'UpperRightLeg', 'LowerRightLeg',
             'LeftHand', 'RightHand', 'LeftFoot', 'RightFoot']
FPS = 60.0


def r3(x):
    return round(float(x), 3)


def analyze_clip(clip, stance):
    """Full per-clip analysis. clip: (n, 26, 3) float array."""
    n = clip.shape[0]
    rots = ak.unwrap_rotations(clip)  # radians, despiked, per PR joint
    # Rotation deltas from stance, in degrees.
    deltas = {}
    for name in ak.PR_JOINTS:
        d = (rots[name] - stance.rot[name]) * 180.0 / math.pi
        deltas[name] = d
    # Per-joint rotation stats (delta-from-stance).
    joint_stats = {}
    for name in IK_JOINTS:
        d = deltas[name]
        vel = np.abs(np.diff(d)) if n > 1 else np.array([0.0])
        joint_stats[name] = {
            'min': r3(d.min()), 'max': r3(d.max()),
            'range': r3(d.max() - d.min()),
            'start': r3(d[0]), 'end': r3(d[-1]),
            'peak_frame': int(np.argmax(np.abs(d))),
            'max_deg_per_frame': r3(vel.max()) if vel.size else 0.0,
        }
    # Motion onset: first frame where any joint's |angular velocity|
    # exceeds 5 deg/frame for 2 consecutive frames (receiver contact proxy).
    maxvel = np.zeros(max(n - 1, 0))
    for name in ak.PR_JOINTS:
        v = np.abs(np.diff(deltas[name]))
        maxvel = np.maximum(maxvel, v)
    onset = None
    for f in range(len(maxvel) - 1):
        if maxvel[f] > 5.0 and maxvel[f + 1] > 5.0:
            onset = int(f)
            break
    # OM channels.
    om = clip[:, ak.J['OverallMovement'], :].astype(np.int32)
    om_y_units = clip[:, ak.J['OverallMovement'], 1].astype(float)
    om_y = ak.despike_121(om_y_units) * stance.scale_y  # meters
    x10 = ak.np.unwrap((om[:, 0] & 0x3FF).astype(float), period=1024.0)
    z10 = ak.np.unwrap((om[:, 2] & 0x3FF).astype(float), period=1024.0)
    x10 = x10 - x10[0]
    z10 = z10 - z10[0]
    om_y_vel = np.diff(om_y) * FPS if n > 1 else np.array([0.0])  # m/s
    peak_f = int(np.argmax(om_y))
    # Impact: lowest pelvis after the peak (only meaningful if it rose first).
    impact_f = None
    if om_y[peak_f] - om_y[0] > 0.05:
        impact_f = peak_f + int(np.argmin(om_y[peak_f:]))
    elif n > 1:
        impact_f = int(np.argmin(om_y))
    # Bounces: post-impact local maxima rising >=0.05 m above the impact low.
    bounces = 0
    max_rebound = 0.0
    if impact_f is not None and impact_f < n - 1:
        low = om_y[impact_f]
        seg = om_y[impact_f:]
        # count upward excursions of >=0.05 m that then fall back
        rising = False
        seg_max = low
        for v in seg[1:]:
            if v > seg_max:
                seg_max = v
            if seg_max - low >= 0.05:
                rising = True
            if rising and v < seg_max - 0.03:
                bounces += 1
                max_rebound = max(max_rebound, seg_max - low)
                rising = False
                low = v
                seg_max = v
    om_stats = {
        'y_start_m': r3(om_y[0]), 'y_end_m': r3(om_y[-1]),
        'y_min_m': r3(om_y.min()), 'y_max_m': r3(om_y.max()),
        'y_range_m': r3(om_y.max() - om_y.min()),
        'peak_frame': peak_f,
        'impact_frame': impact_f,
        'max_down_speed_mps': r3(-om_y_vel.min()) if om_y_vel.size else 0.0,
        'max_up_speed_mps': r3(om_y_vel.max()) if om_y_vel.size else 0.0,
        'x_travel_units': r3(x10.max() - x10.min()),
        'z_travel_units': r3(z10.max() - z10.min()),
        'x_end_units': r3(x10[-1]), 'z_end_units': r3(z10[-1]),
        'bounces': bounces, 'max_rebound_m': r3(max_rebound),
    }
    # Contact (receiver reaction onset): first frame where the body has
    # actually moved from its frame-0 pose -- pelvis height deviates
    # >0.05 m from start OR any joint delta deviates >20 deg from its
    # frame-0 value. (Velocity onset fires at frame 0 on most clips:
    # AKI clips start mid-action, so position deviation is the signal.)
    contact = None
    contact_signal = None
    d0 = {name: deltas[name][0] for name in ak.PR_JOINTS}
    for f in range(n):
        if abs(om_y[f] - om_y[0]) > 0.05:
            contact, contact_signal = int(f), 'pelvis'
            break
        hit = None
        for name in ak.PR_JOINTS:
            if abs(deltas[name][f] - d0[name]) > 20.0:
                hit = name
                break
        if hit is not None:
            contact, contact_signal = int(f), 'joint:' + hit
            break
    # FK: full frames, 7 key joints.
    frames = ak.fk_clip(clip, stance)
    fk = np.zeros((n, len(FK_JOINTS), 3), dtype=np.float32)
    for i, fr in enumerate(frames):
        for j, jn in enumerate(FK_JOINTS):
            fk[i, j] = fr[jn]
    # Reach stats from FK (hands/feet/head/chest).
    reach = {}
    jidx = {jn: i for i, jn in enumerate(FK_JOINTS)}
    for jn in ('haL', 'haR', 'ftL', 'ftR', 'head', 'chest'):
        p = fk[:, jidx[jn], :].astype(float)
        spd = (np.linalg.norm(np.diff(p, axis=0), axis=1) * FPS
               if n > 1 else np.array([0.0]))
        reach[jn] = {
            'max_height_m': r3(p[:, 1].max()),
            'min_height_m': r3(p[:, 1].min()),
            'max_forward_m': r3(p[:, 0].max()),
            'max_speed_mps': r3(spd.max()) if spd.size else 0.0,
        }
    return {
        'nframes': n,
        'duration_s': round(n / FPS, 3),
        'joints': joint_stats,
        'onset_frame': onset,
        'contact_frame': contact,
        'contact_signal': contact_signal,
        'om': om_stats,
        'reach': reach,
    }, fk


def main():
    for game, cfg in BANKS.items():
        bank_dir = cfg['dir']
        manifest = json.load(open(os.path.join(bank_dir, 'manifest.json')))
        stance = ak.StanceRef.__new__(ak.StanceRef)
        # StanceRef hardcodes STANCE_FID; build the equivalent manually.
        clip = ak.load_clip(bank_dir, cfg['stance'])
        rots = ak.unwrap_rotations(clip)
        stance.rot = {k: float(np.mean(v)) for k, v in rots.items()}
        stance.om_y = float(np.mean(clip[:, ak.J['OverallMovement'], 1]))
        stance.nframes = clip.shape[0]
        stance.scale_y = ak.REST['pelvis'][1] / stance.om_y
        print(f'{game}: stance {cfg["stance"]} om_y={stance.om_y:.2f} '
              f'scale_y={stance.scale_y:.5f}', flush=True)
        summaries = {}
        fk_store = {}
        clips = manifest['clips']
        for i, c in enumerate(clips):
            fid = c['file_id'][2:].upper()
            arr = ak.load_clip(bank_dir, fid)
            summ, fk = analyze_clip(arr, stance)
            summ['file_id'] = c['file_id']
            summ['kind'] = c.get('kind')
            summ['anim_id'] = c.get('anim_id')
            summaries[fid] = summ
            fk_store[fid] = fk
            if (i + 1) % 1000 == 0:
                print(f'  {game}: {i + 1}/{len(clips)} clips', flush=True)
        out_json = os.path.join(OUT_DIR, f'clip_summaries_{game}.json')
        json.dump(summaries, open(out_json, 'w'))
        out_npz = os.path.join(OUT_DIR, f'fk_frames_{game}.npz')
        np.savez_compressed(out_npz, **fk_store)
        print(f'{game}: wrote {out_json} ({len(summaries)} clips) + {out_npz}',
              flush=True)


if __name__ == '__main__':
    main()
