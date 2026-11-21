#!/usr/bin/env python3
"""motion_match.py — lightweight motion matching over the banked clip library.

WHY THIS EXISTS: motion matching is how the top of the field drives locomotion
and transitions now — Ubisoft's LaFAN1 work, Unreal's Motion Matching plugin,
the Learned Motion Matching papers. Instead of a hand-built state machine
("if running, play run cycle"), every frame the runtime asks the library:
"given where the body is and where it needs to go, which clip continues best?"
Bannon's locomotion is procedural pose math today (harvest.py --plan says so
deliberately); this is the indexing + query half that lets real captures
answer that question when the library is big enough to deserve it.

WHAT IT DOES (deliberately small — the query half, not a runtime):
  --index  scan a directory of clip-JSONs and build an index of per-clip
           features: mean root (pelvis) velocity + direction, mean pose
           signature (joint positions relative to pelvis), duration, keys.
  --query  given a desired root velocity (speed + heading) and optionally a
           current pose, rank the clips by feature distance and print the
           best matches. The caller blends the winner in; this tool only
           answers "which clip".

FEATURES (all from pose{} — no model, no GPU, runs anywhere):
  root velocity: pelvis displacement over the clip / duration (m/s, 2D)
  pose signature: mean joint positions, pelvis-relative, flattened
  distance: weighted sum of velocity error + pose error (pose weight is
  tunable; velocity dominates by default because a wrong-direction clip
  reads worse than a wrong-pose one)

USAGE
  python3 tools/mocap/motion_match.py --index assets/moves/clips --out mm_index.json
  python3 tools/mocap/motion_match.py --index mm_index.json --vel 1.4 --heading 0 --top 5
  python3 tools/mocap/motion_match.py --index mm_index.json --vel 0 --pose idle.json --top 3
  python3 tools/mocap/motion_match.py --synthetic-test
"""
import argparse
import json
import math
import os
import sys

import numpy as np

POSE_KEYS = ('pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
             'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
             'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR')


def _pose_array(clip):
    """(nkeys, njoints, 3) for the joints present in every key."""
    joints = [j for j in POSE_KEYS
              if all('pose' in k and j in k['pose'] for k in clip['keys'])]
    if not joints:
        return None, []
    arr = np.array([[k['pose'][j] for j in joints] for k in clip['keys']], dtype=float)
    return arr, joints


def features(clip):
    """Per-clip motion-matching features. Returns None for unusable clips."""
    if not isinstance(clip, dict) or 'keys' not in clip or len(clip['keys']) < 2:
        return None
    arr, joints = _pose_array(clip)
    if arr is None or len(arr) < 2:
        return None
    dur = max(clip.get('dur', 0.0), 1e-6)
    pi = joints.index('pelvis') if 'pelvis' in joints else None
    if pi is None:
        return None
    pelvis = arr[:, pi, :]
    vel = (pelvis[-1] - pelvis[0]) / dur  # m/s, world xz + y
    # pose signature: mean joint positions relative to the mean pelvis
    rel = arr - pelvis[:, None, :]
    sig = rel.mean(axis=0).ravel()
    return {'vel': [round(float(vel[0]), 4), round(float(vel[2]), 4)],
            'vel_y': round(float(vel[1]), 4),
            'sig': [round(float(v), 4) for v in sig],
            'joints': joints, 'dur': round(dur, 4), 'keys': len(arr)}


def build_index(clip_dir):
    index = {}
    skipped = []
    for name in sorted(os.listdir(clip_dir)):
        if not name.endswith('.json') or name.startswith('_') or name == 'index.json':
            continue
        path = os.path.join(clip_dir, name)
        try:
            clip = json.load(open(path))
            f = features(clip)
        except Exception as e:  # noqa: BLE001 — a bad clip must not kill the index
            skipped.append((name, '%s: %s' % (type(e).__name__, e)))
            continue
        if f is None:
            skipped.append((name, 'fewer than 2 keys or no pelvis'))
            continue
        f['file'] = name
        index[os.path.splitext(name)[0]] = f
    return index, skipped


def query(index, vel=0.0, heading=0.0, pose_clip=None, top=5, pose_weight=0.3):
    """Rank clips. vel: desired speed m/s; heading: radians, 0 = +x.
    pose_clip: a clip whose mean pose the match should continue from."""
    want = np.array([vel * math.cos(heading), vel * math.sin(heading)])
    want_sig = None
    if pose_clip is not None:
        f = features(pose_clip)
        if f is not None:
            want_sig = np.array(f['sig'])
    rows = []
    for key, f in index.items():
        v = np.array(f['vel'])
        dv = float(np.linalg.norm(v - want))
        dp = 0.0
        if want_sig is not None and len(f['sig']) == len(want_sig):
            dp = float(np.linalg.norm(np.array(f['sig']) - want_sig))
        rows.append((dv + pose_weight * dp, dv, dp, key, f))
    rows.sort(key=lambda r: r[0])
    return rows[:top]


def _synth_clip(kind, n=30, dur=1.0):
    """Synthetic clips with known velocities: idle (0 m/s), walk (1.2),
    run (3.0), backstep (-1.0 in x)."""
    speed = {'idle': 0.0, 'walk': 1.2, 'run': 3.0, 'back': -1.0}[kind]
    keys = []
    for i in range(n):
        t = i / (n - 1) * dur
        x = speed * t
        bob = 0.0 if kind == 'idle' else 0.03 * math.sin(t * math.pi * 6)
        pose = {'pelvis': [x, 0.95 + bob, 0.0], 'chest': [x, 1.40 + bob, 0.0],
                'head': [x, 1.66 + bob, 0.0],
                'ftL': [x - 0.2, 0.0, 0.10], 'ftR': [x + 0.2, 0.0, -0.10],
                'shL': [x, 1.42, 0.20], 'shR': [x, 1.42, -0.20],
                'elL': [x, 1.15, 0.22], 'elR': [x, 1.15, -0.22],
                'haL': [x, 0.90, 0.22], 'haR': [x, 0.90, -0.22],
                'hipL': [x, 0.92, 0.10], 'hipR': [x, 0.92, -0.10],
                'knL': [x - 0.1, 0.48, 0.10], 'knR': [x + 0.1, 0.48, -0.10],
                'spineLow': [x, 1.10, 0.0], 'spineMid': [x, 1.25, 0.0],
                'neck': [x, 1.52, 0.0]}
        keys.append({'t': round(t, 4), 'pose': pose})
    return {'dur': dur, 'keys': keys, 'src': 'synthetic-' + kind}


def synthetic_test(outdir=None):
    import tempfile
    d = outdir or tempfile.mkdtemp(prefix='mm_test_')
    clipdir = os.path.join(d, 'clips')
    os.makedirs(clipdir, exist_ok=True)
    clips = {}
    for kind in ('idle', 'walk', 'run', 'back'):
        c = _synth_clip(kind)
        clips[kind] = c
        with open(os.path.join(clipdir, kind + '.json'), 'w') as fh:
            json.dump(c, fh)
    index, skipped = build_index(clipdir)
    assert not skipped, 'synthetic clips should all index: %s' % skipped
    assert len(index) == 4
    # a 1.2 m/s forward query must return the walk, not the run or the idle
    top = query(index, vel=1.2, heading=0.0, top=1)
    assert top[0][3] == 'walk', 'vel 1.2 query returned %s, expected walk' % top[0][3]
    # a standstill query must return the idle
    top = query(index, vel=0.0, heading=0.0, top=1)
    assert top[0][3] == 'idle', 'vel 0 query returned %s, expected idle' % top[0][3]
    # a backwards query must return the backstep
    top = query(index, vel=1.0, heading=math.pi, top=1)
    assert top[0][3] == 'back', 'backwards query returned %s, expected back' % top[0][3]
    # pose continuity: querying from the run's own pose at run speed returns run
    top = query(index, vel=3.0, heading=0.0, pose_clip=clips['run'], top=1)
    assert top[0][3] == 'run', 'pose+vel query returned %s, expected run' % top[0][3]
    with open(os.path.join(d, 'mm_index.json'), 'w') as fh:
        json.dump(index, fh)
    print('PASS motion_match synthetic test (4 clips indexed; walk/idle/back/run all win their query)')
    return 0


def main():
    ap = argparse.ArgumentParser(description='Index clip-JSONs and motion-match a query.')
    ap.add_argument('--index', help='clip directory to index, or an index JSON to query')
    ap.add_argument('--out', help='where to write the index JSON (index mode)')
    ap.add_argument('--vel', type=float, default=None, help='desired speed m/s (query mode)')
    ap.add_argument('--heading', type=float, default=0.0, help='desired heading, radians (0=+x)')
    ap.add_argument('--pose', help='clip JSON to continue from (query mode)')
    ap.add_argument('--top', type=int, default=5)
    ap.add_argument('--pose-weight', type=float, default=0.3)
    ap.add_argument('--synthetic-test', action='store_true')
    ap.add_argument('--test-out', default=None)
    args = ap.parse_args()
    if args.synthetic_test:
        return synthetic_test(args.test_out)
    if not args.index:
        ap.error('--index is required (or --synthetic-test)')
    if os.path.isdir(args.index):
        index, skipped = build_index(args.index)
        print('indexed %d clips from %s (%d skipped)' % (len(index), args.index, len(skipped)))
        for name, why in skipped[:10]:
            print('  skip %s: %s' % (name, why))
        if args.out:
            with open(args.out, 'w') as fh:
                json.dump(index, fh)
            print('wrote %s' % args.out)
        if args.vel is None:
            return 0
    else:
        index = json.load(open(args.index))
    if args.vel is None:
        ap.error('--vel is required in query mode')
    pose_clip = json.load(open(args.pose)) if args.pose else None
    for score, dv, dp, key, f in query(index, vel=args.vel, heading=args.heading,
                                       pose_clip=pose_clip, top=args.top,
                                       pose_weight=args.pose_weight):
        print('  %-28s score %.3f (vel err %.2f m/s, pose err %.2f) dur %.2fs %d keys'
              % (key, score, dv, dp, f['dur'], f['keys']))
    return 0


if __name__ == '__main__':
    sys.exit(main())
