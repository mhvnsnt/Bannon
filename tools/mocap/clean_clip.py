#!/usr/bin/env python3
"""clean_clip.py — mocap cleanup for Bannon clip-JSON: denoise, despike, foot-lock.

WHY THIS EXISTS: every video-mocap and diffusion capture that lands in this repo
is a first pass. mediapipe_to_glb.py says it outright — "feet are *not*
contact-locked — treat output as a first pass for hand animation, the same way
commercial video-mocap output is treated." Cascadeur's whole paid business is
the cleanup pass (physics-based foot planting, pop removal, smoothing); the
free Blender add-ons that do it (BVH Motion Retargeter 5, Mocap Cleanup for
Blender) live inside Blender. This is the same job, as a headless step that
runs on the engine's own clip format, in the pipeline, with no GUI and no
subscription.

WHAT IT DOES, in order:
  1. despike   — single-frame pops replaced by the median of their neighbours
  2. smooth    — centred moving-average denoise on pose positions + bone Eulers
  3. foot-lock — feet that are on the ground STAY on the ground: contact runs
                 are detected (low foot + slow foot) and the foot's ground
                 position is pinned to the run's median, killing foot-slide

Foot-lock only works on WORLD-SPACE clips (the ingest_dataset.cjs format, where
pose{} holds absolute metres with the floor at y~0). Video captures
(video_to_clip.py) store pose{} PELVIS-RELATIVE, so there is no world foot to
pin — the tool detects that (pelvis ~ origin in every key) and skips foot-lock
with a warning instead of silently doing the wrong thing. Smoothing and
despiking work on both.

USAGE
  python3 tools/mocap/clean_clip.py in.json --out out.json
  python3 tools/mocap/clean_clip.py in.json --out out.json --smooth 5 --foot-lock --report
  python3 tools/mocap/clean_clip.py in.json --out out.json --no-foot-lock   # denoise only
  python3 tools/mocap/clean_clip.py --synthetic-test     # smoke test, no input needed

WIRING: video_to_clip.py --clean runs this on every clip it banks.
ingest_dataset.cjs --clean runs it on every clip it converts.
"""
import argparse
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))

POSE_KEYS = ('pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
             'clavL', 'clavR', 'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
             'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR')
BONE_FIELDS = ('rx', 'ry', 'rz')


def load(path):
    with open(path) as fh:
        return json.load(fh)


def save(clip, path):
    with open(path, 'w') as fh:
        json.dump(clip, fh)


def is_pelvis_relative(clip):
    """True when every key's pelvis sits at (or very near) the origin — the
    video_to_clip.py convention. World-space clips have a pelvis that moves."""
    ps = [k['pose']['pelvis'] for k in clip['keys'] if 'pose' in k and 'pelvis' in k['pose']]
    if not ps:
        return True
    return max(abs(v) for p in ps for v in p) < 1e-3


def _series(clip, joint):
    return np.array([k['pose'][joint] for k in clip['keys'] if 'pose' in k and joint in k['pose']],
                    dtype=float)


def _put_series(clip, joint, arr):
    i = 0
    for k in clip['keys']:
        if 'pose' in k and joint in k['pose']:
            k['pose'][joint] = [round(float(v), 4) for v in arr[i]]
            i += 1


def smooth_series(a, w):
    """Centred moving average, window w (forced odd). Edges shrink the window
    instead of padding with zeros, so the first/last frames don't sag."""
    if w <= 1 or len(a) < 3:
        return a
    if w % 2 == 0:
        w += 1
    pad = w // 2
    kernel = np.ones(w) / w
    out = np.empty_like(a)
    for j in range(a.shape[1]):
        padded = np.pad(a[:, j], pad, mode='edge')
        out[:, j] = np.convolve(padded, kernel, mode='valid')
    return out


def despike_series(a, k=4.0):
    """Replace a frame whose jump from BOTH neighbours exceeds k x the local
    median jump with the neighbours' midpoint. Catches single-frame pops
    without touching real fast motion (a real move jumps from one neighbour
    but lands near the next)."""
    if len(a) < 3:
        return a, 0
    out = a.copy()
    fixed = 0
    d = np.linalg.norm(np.diff(a, axis=0), axis=1)
    med = np.median(d) if len(d) else 0.0
    thr = max(k * med, 1e-6)
    for i in range(1, len(a) - 1):
        d0 = np.linalg.norm(a[i] - a[i - 1])
        d1 = np.linalg.norm(a[i + 1] - a[i])
        if d0 > thr and d1 > thr:
            out[i] = (a[i - 1] + a[i + 1]) / 2
            fixed += 1
    return out, fixed


def jitter_rms(a):
    """Second-difference magnitude: zero for smooth motion, large for noise."""
    if len(a) < 3:
        return 0.0
    return float(np.sqrt(np.mean(np.sum(np.diff(a, n=2, axis=0) ** 2, axis=1))))


def foot_slide(clip, foot):
    """Total horizontal distance a foot travels while it should be planted:
    frames where the foot is within 3 cm of the clip's lowest foot height."""
    s = _series(clip, foot)
    if len(s) < 2:
        return 0.0
    ground = float(np.min(s[:, 1]))
    total = 0.0
    for i in range(1, len(s)):
        if s[i][1] < ground + 0.03 and s[i - 1][1] < ground + 0.03:
            total += float(np.hypot(s[i][0] - s[i - 1][0], s[i][2] - s[i - 1][2]))
    return total


def foot_lock_series(s, height_eps=0.03, speed_eps=0.02, min_run=2):
    """Pin each contact run's foot to its median ground position.

    A frame is in contact when the foot is near the ground AND moving slowly
    (both conditions — a fast foot passing low over the mat is a swing, not a
    plant). Runs shorter than min_run frames are ignored as noise. The pin
    eases in/out over one frame at each run edge so the lock doesn't pop.
    Returns (series, n_locked_frames, n_runs).
    """
    if len(s) < 3:
        return s, 0, 0
    ground = float(np.min(s[:, 1]))
    speed = np.zeros(len(s))
    speed[1:] = np.linalg.norm(np.diff(s, axis=0), axis=1)
    contact = (s[:, 1] < ground + height_eps) & (speed < speed_eps)
    contact[0] = s[0][1] < ground + height_eps
    out = s.copy()
    locked, runs = 0, 0
    i = 0
    while i < len(s):
        if not contact[i]:
            i += 1
            continue
        j = i
        while j < len(s) and contact[j]:
            j += 1
        if j - i >= min_run:
            runs += 1
            pin = np.median(s[i:j], axis=0)
            pin[1] = ground
            for t in range(i, j):
                # ease the pin in/out over the first/last frame of the run
                w = 1.0
                if t == i and i > 0:
                    w = 0.5
                if t == j - 1 and j < len(s):
                    w = 0.5
                out[t] = s[t] * (1 - w) + pin * w
                locked += 1
        i = j
    return out, locked, runs


def clean(clip, smooth=5, despike=True, foot_lock=True):
    """Clean in place (on a deep copy) and return (clip, stats)."""
    clip = json.loads(json.dumps(clip))
    stats = {'keys': len(clip['keys']), 'spikes': 0, 'locked': 0, 'runs': 0,
             'jitter_before': 0.0, 'jitter_after': 0.0,
             'slide_before': 0.0, 'slide_after': 0.0, 'foot_lock_skipped': None}
    world = not is_pelvis_relative(clip)
    if foot_lock and not world:
        stats['foot_lock_skipped'] = ('pelvis-relative clip (video_to_clip format): '
                                      'no world foot to pin; smoothing only')
        foot_lock = False
    joints = [j for j in POSE_KEYS if any('pose' in k and j in k['pose'] for k in clip['keys'])]
    jb = []
    for j in joints:
        s = _series(clip, j)
        jb.append(jitter_rms(s))
        if despike:
            s, n = despike_series(s)
            stats['spikes'] += n
        if smooth and smooth > 1:
            s = smooth_series(s, smooth)
        _put_series(clip, j, s)
    stats['jitter_before'] = round(float(np.mean(jb)) if jb else 0.0, 6)
    ja = [jitter_rms(_series(clip, j)) for j in joints]
    stats['jitter_after'] = round(float(np.mean(ja)) if ja else 0.0, 6)
    # bones{} Eulers get the same denoise — a jittery elbow reads as a shaking arm
    if smooth and smooth > 1:
        names = set()
        for k in clip['keys']:
            names.update((k.get('bones') or {}).keys())
        for b in names:
            for f in BONE_FIELDS:
                vals = [k['bones'][b][f] for k in clip['keys']
                        if 'bones' in k and b in k['bones'] and f in k['bones'][b]]
                if len(vals) < 3:
                    continue
                sm = smooth_series(np.array(vals, dtype=float).reshape(-1, 1), smooth).ravel()
                i = 0
                for k in clip['keys']:
                    if 'bones' in k and b in k['bones'] and f in k['bones'][b]:
                        k['bones'][b][f] = round(float(sm[i]), 4)
                        i += 1
    if foot_lock:
        for foot in ('ftL', 'ftR'):
            if not any('pose' in k and foot in k['pose'] for k in clip['keys']):
                continue
            stats['slide_before'] += foot_slide(clip, foot)
            s = _series(clip, foot)
            s2, locked, runs = foot_lock_series(s)
            stats['locked'] += locked
            stats['runs'] += runs
            _put_series(clip, foot, s2)
            stats['slide_after'] += foot_slide(clip, foot)
    stats['slide_before'] = round(stats['slide_before'], 4)
    stats['slide_after'] = round(stats['slide_after'], 4)
    return clip, stats


def synth_walk(n=60, seed=7):
    """A world-space walking clip with realistic video-mocap defects: Gaussian
    jitter on every joint, a stance foot that DRIFTS (foot slide), and two
    single-frame pops. Ground truth is a clean walk: pelvis advances at a
    steady 1.2 m/s, each foot plants at a FIXED world x for its 0.5 s stance
    (a planted foot does not move — that is the whole point of foot-lock)
    and swings 0.6 m forward in the next 0.5 s."""
    rng = np.random.default_rng(seed)
    fps = 30.0

    def foot_pos(t, offset, side):
        """World position of one foot at time t. offset 0 = left, 0.5 = right."""
        u = t - offset
        k = math.floor(u)
        ph = u - k  # 0..1 within this step cycle
        plant = 0.6 * k + (0.3 if side == 'R' else 0.0)
        if ph < 0.5:
            # STANCE: planted, plus the defect — a slow 0.06 m/s drift
            return [plant + 0.06 * ph, 0.0, 0.10 if side == 'L' else -0.10]
        # SWING: smoothstep from this plant to the next, with a lift hump
        s = (ph - 0.5) * 2
        e = s * s * (3 - 2 * s)
        return [plant + 0.6 * e, 0.12 * math.sin(s * math.pi),
                0.10 if side == 'L' else -0.10]

    keys = []
    for i in range(n):
        t = i / fps
        x = 1.2 * t
        ftL = foot_pos(t, 0.0, 'L')
        ftR = foot_pos(t, 0.5, 'R')
        pose = {
            'pelvis': [x, 0.95 + 0.02 * math.sin(t * math.pi * 4), 0.0],
            'spineLow': [x, 1.10, 0.0], 'spineMid': [x, 1.25, 0.0], 'chest': [x, 1.40, 0.0],
            'neck': [x, 1.52, 0.0], 'head': [x, 1.66, 0.0],
            'shL': [x, 1.42, 0.20], 'shR': [x, 1.42, -0.20],
            'elL': [x + 0.05, 1.15, 0.22], 'elR': [x - 0.05, 1.15, -0.22],
            'haL': [x + 0.08, 0.90, 0.22], 'haR': [x - 0.08, 0.90, -0.22],
            'hipL': [x, 0.92, 0.10], 'hipR': [x, 0.92, -0.10],
            'knL': [(ftL[0] + x) / 2, 0.48, 0.10], 'knR': [(ftR[0] + x) / 2, 0.48, -0.10],
            'ftL': ftL, 'ftR': ftR,
        }
        # jitter on every joint, every frame
        for j in pose:
            pose[j] = [round(v + float(rng.normal(0, 0.008)), 4) for v in pose[j]]
        keys.append({'t': round(t, 4), 'pose': pose})
    # two single-frame pops
    keys[20]['pose']['haL'] = [keys[20]['pose']['haL'][0] + 0.6,
                               keys[20]['pose']['haL'][1] + 0.4, keys[20]['pose']['haL'][2]]
    keys[41]['pose']['ftR'] = [keys[41]['pose']['ftR'][0],
                               keys[41]['pose']['ftR'][1] + 0.5, keys[41]['pose']['ftR'][2]]
    return {'dur': round((n - 1) / fps, 4), 'keys': keys, 'joints': 18,
            'src': 'synthetic-test', 'fps': fps}


def synthetic_test(outdir=None):
    clip = synth_walk()
    before_slide = foot_slide(clip, 'ftL') + foot_slide(clip, 'ftR')
    before_jit = float(np.mean([jitter_rms(_series(clip, j)) for j in POSE_KEYS
                                if any('pose' in k and j in k['pose'] for k in clip['keys'])]))
    cleaned, stats = clean(clip, smooth=5, despike=True, foot_lock=True)
    print('synthetic walk: %d keys, slide %.3f m -> %.3f m, jitter %.5f -> %.5f, '
          'spikes fixed %d, foot frames locked %d in %d runs'
          % (stats['keys'], before_slide, stats['slide_after'],
             before_jit, stats['jitter_after'], stats['spikes'],
             stats['locked'], stats['runs']))
    assert stats['spikes'] >= 2, 'expected both planted pops to be despiked'
    assert stats['jitter_after'] < before_jit, 'smoothing must reduce jitter'
    assert stats['slide_after'] < before_slide * 0.5, 'foot-lock must cut slide by half or more'
    assert stats['runs'] >= 2, 'expected at least two contact runs'
    if outdir:
        os.makedirs(outdir, exist_ok=True)
        save(clip, os.path.join(outdir, 'synth_walk_raw.json'))
        save(cleaned, os.path.join(outdir, 'synth_walk_clean.json'))
        print('wrote %s/synth_walk_{raw,clean}.json' % outdir)
    print('PASS clean_clip synthetic test')
    return 0


def main():
    ap = argparse.ArgumentParser(description='Denoise, despike and foot-lock a Bannon clip-JSON.')
    ap.add_argument('input', nargs='?', help='input clip JSON')
    ap.add_argument('--out', help='output clip JSON (default: <input stem>_clean.json)')
    ap.add_argument('--smooth', type=int, default=5, help='moving-average window (0/1 disables)')
    ap.add_argument('--no-despike', action='store_true')
    ap.add_argument('--no-foot-lock', action='store_true')
    ap.add_argument('--report', action='store_true', help='print before/after stats')
    ap.add_argument('--synthetic-test', action='store_true')
    ap.add_argument('--test-out', default=None, help='dir for synthetic test outputs')
    args = ap.parse_args()
    if args.synthetic_test:
        return synthetic_test(args.test_out)
    if not args.input:
        ap.error('input clip required (or --synthetic-test)')
    clip = load(args.input)
    cleaned, stats = clean(clip, smooth=args.smooth, despike=not args.no_despike,
                           foot_lock=not args.no_foot_lock)
    out = args.out or (os.path.splitext(args.input)[0] + '_clean.json')
    save(cleaned, out)
    if args.report or stats.get('foot_lock_skipped'):
        print('%s -> %s' % (args.input, out))
        print('  keys %d · spikes fixed %d · foot frames locked %d in %d runs'
              % (stats['keys'], stats['spikes'], stats['locked'], stats['runs']))
        print('  jitter RMS %.5f -> %.5f · foot slide %.3f m -> %.3f m'
              % (stats['jitter_before'], stats['jitter_after'],
                 stats['slide_before'], stats['slide_after']))
        if stats.get('foot_lock_skipped'):
            print('  NOTE: ' + stats['foot_lock_skipped'])
    return 0


if __name__ == '__main__':
    sys.exit(main())
