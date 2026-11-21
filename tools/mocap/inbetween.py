#!/usr/bin/env python3
"""inbetween.py — generate the transition between two clips (or two poses).

WHY THIS EXISTS: harvest.py's splice cross-fades two whole clips at a seam,
but chaining moves in a sequence needs the OPPOSITE job — NEW frames that
carry the body from the end pose of clip A to the start pose of clip B, with
a timing curve and a root path, so a suplex can flow into a pin attempt
without a teleport. Cascadeur's inbetweener and the Harvey et al. "Robust
Motion In-Betweening" work (the LaFAN1 paper) are the reference points; this
is the same idea rebuilt small for the engine's clip format, no model, no
GPU: pose interpolation with easing + pelvis trajectory shaping.

WHAT IT DOES:
  - takes the LAST key of A and the FIRST key of B as the endpoints
  - interpolates every pose joint with the chosen easing curve
  - interpolates bone Eulers the same way (shortest-arc on each axis)
  - shapes the pelvis path: linear by default, or an arc (--arc H lifts the
    pelvis by H metres mid-transition, for a hop between moves)
  - emits a standalone transition clip, OR --splice writes A + transition + B
    as one clip (durations preserved, times re-based)

USAGE
  python3 tools/mocap/inbetween.py --a suplex.json --b pin.json --frames 12 --out trans.json
  python3 tools/mocap/inbetween.py --a suplex.json --b pin.json --frames 12 --splice --out combo.json
  python3 tools/mocap/inbetween.py --a suplex.json --b pin.json --frames 12 --ease snap --arc 0.15
  python3 tools/mocap/inbetween.py --synthetic-test
"""
import argparse
import copy
import json
import math
import os
import sys

EASES = {
    'linear': lambda u: u,
    'smooth': lambda u: u * u * (3 - 2 * u),                       # smoothstep
    'ease-in-out': lambda u: (2 * u * u if u < 0.5 else
                              1 - ((-2 * u + 2) ** 2) / 2),         # quad in-out
    'snap': lambda u: 1 - (1 - u) ** 3,                             # fast start, soft land
    'settle': lambda u: u ** 3,                                     # slow start, fast finish
}


def _lerp(a, b, w):
    return a * (1 - w) + b * w


def _lerp_angle(a, b, w):
    """Shortest-arc interpolation in degrees (bones{} are Euler degrees)."""
    d = (b - a + 180.0) % 360.0 - 180.0
    return a + d * w


def _interp_pose(pa, pb, w):
    out = {}
    for j in set(pa) | set(pb):
        va, vb = pa.get(j), pb.get(j)
        if va is None:
            out[j] = vb
        elif vb is None:
            out[j] = va
        else:
            out[j] = [round(_lerp(va[i], vb[i], w), 4) for i in range(3)]
    return out


def _interp_bones(ba, bb, w):
    out = {}
    for b in set(ba) | set(bb):
        ra, rb = ba.get(b, {}), bb.get(b, {})
        m = {}
        for f in set(ra) | set(rb):
            va, vb = ra.get(f), rb.get(f)
            if va is None:
                m[f] = vb
            elif vb is None:
                m[f] = va
            elif f in ('rx', 'ry', 'rz'):
                m[f] = round(_lerp_angle(va, vb, w), 4)
            else:
                m[f] = round(_lerp(va, vb, w), 4)
        if m:
            out[b] = m
    return out


def inbetween(clip_a, clip_b, frames=12, ease='smooth', arc=0.0, fps=30.0):
    """Build the transition clip. Endpoints are A's last key and B's first key."""
    if ease not in EASES:
        raise ValueError('unknown ease %r (choices: %s)' % (ease, ', '.join(EASES)))
    ka, kb = clip_a['keys'][-1], clip_b['keys'][0]
    pa, pb = ka.get('pose', {}), kb.get('pose', {})
    ba, bb = ka.get('bones', {}), kb.get('bones', {})
    dur = frames / fps
    keys = []
    for i in range(frames):
        u = i / max(1, frames - 1)
        w = EASES[ease](u)
        pose = _interp_pose(pa, pb, w)
        if arc and 'pelvis' in pose:
            # lift the pelvis along a sine hump so the transition reads as a hop
            pose['pelvis'] = [pose['pelvis'][0],
                              round(pose['pelvis'][1] + arc * math.sin(u * math.pi), 4),
                              pose['pelvis'][2]]
        nk = {'t': round(u * dur, 4), 'pose': pose}
        bones = _interp_bones(ba, bb, w)
        if bones:
            nk['bones'] = bones
        keys.append(nk)
    return {'dur': round(dur, 4), 'keys': keys, 'src': 'inbetween',
            'from': clip_a.get('src', '?'), 'to': clip_b.get('src', '?'),
            'frames': frames, 'ease': ease}


def splice(clip_a, trans, clip_b):
    """A + transition + B as one clip, times re-based, endpoint keys deduped
    (the transition's first key IS A's last pose, its last key IS B's first)."""
    out = {'dur': 0.0, 'keys': [], 'src': 'inbetween-splice'}
    t = 0.0
    for clip in (clip_a, trans, clip_b):
        keys = clip['keys']
        if out['keys']:
            keys = keys[1:]  # drop the duplicate endpoint
        base = t
        for k in keys:
            nk = copy.deepcopy(k)
            nk['t'] = round(base + k['t'], 4)
            out['keys'].append(nk)
        t += clip['dur']
    out['dur'] = round(t, 4)
    return out


def _synth_clip(pose_a, pose_b, n=8, dur=0.5, src='synthetic'):
    keys = []
    for i in range(n):
        u = i / (n - 1)
        keys.append({'t': round(u * dur, 4),
                     'pose': {j: [round(pose_a[j][c] * (1 - u) + pose_b[j][c] * u, 4)
                                  for c in range(3)] for j in pose_a}})
    return {'dur': dur, 'keys': keys, 'src': src}


def synthetic_test(outdir=None):
    stand = {'pelvis': [0.0, 0.95, 0.0], 'chest': [0.0, 1.40, 0.0],
             'head': [0.0, 1.66, 0.0], 'ftL': [-0.30, 0.0, 0.10], 'ftR': [0.30, 0.0, -0.10]}
    crouch = {'pelvis': [0.40, 0.55, 0.0], 'chest': [0.45, 0.95, 0.0],
              'head': [0.45, 1.15, 0.0], 'ftL': [0.10, 0.0, 0.10], 'ftR': [0.70, 0.0, -0.10]}
    a = _synth_clip(stand, stand, src='stand')
    b = _synth_clip(crouch, crouch, src='crouch')
    tr = inbetween(a, b, frames=12, ease='smooth', arc=0.15)
    assert len(tr['keys']) == 12, 'expected 12 transition frames'
    # endpoints must match exactly — a gap here is a pop in the game
    assert tr['keys'][0]['pose']['pelvis'] == stand['pelvis'], 'first frame must be A end'
    assert tr['keys'][-1]['pose']['pelvis'] == crouch['pelvis'], 'last frame must be B start'
    # the arc must lift the middle above the straight line
    mid = tr['keys'][6]['pose']['pelvis'][1]
    straight = (stand['pelvis'][1] + crouch['pelvis'][1]) / 2
    assert mid > straight + 0.10, 'arc lift missing (mid %.3f vs straight %.3f)' % (mid, straight)
    # monotonic easing: smoothstep never goes backwards
    xs = [k['pose']['pelvis'][0] for k in tr['keys']]
    assert all(xs[i + 1] >= xs[i] - 1e-9 for i in range(len(xs) - 1)), 'easing went backwards'
    full = splice(a, tr, b)
    assert len(full['keys']) == len(a['keys']) + len(tr['keys']) + len(b['keys']) - 2
    assert abs(full['dur'] - (a['dur'] + tr['dur'] + b['dur'])) < 1e-6
    assert all(full['keys'][i + 1]['t'] > full['keys'][i]['t'] for i in range(len(full['keys']) - 1)), \
        'spliced times must increase'
    if outdir:
        os.makedirs(outdir, exist_ok=True)
        for name, clip in (('synth_trans.json', tr), ('synth_spliced.json', full)):
            with open(os.path.join(outdir, name), 'w') as fh:
                json.dump(clip, fh)
        print('wrote %s/synth_{trans,spliced}.json' % outdir)
    print('PASS inbetween synthetic test (12 frames, endpoints exact, arc +0.15 m, splice clean)')
    return 0


def main():
    ap = argparse.ArgumentParser(description='Generate the transition between two clips.')
    ap.add_argument('--a', help='first clip JSON')
    ap.add_argument('--b', help='second clip JSON')
    ap.add_argument('--out', help='output clip JSON')
    ap.add_argument('--frames', type=int, default=12)
    ap.add_argument('--fps', type=float, default=30.0)
    ap.add_argument('--ease', default='smooth', choices=sorted(EASES))
    ap.add_argument('--arc', type=float, default=0.0, help='pelvis hop height in metres')
    ap.add_argument('--splice', action='store_true', help='write A + transition + B as one clip')
    ap.add_argument('--synthetic-test', action='store_true')
    ap.add_argument('--test-out', default=None)
    args = ap.parse_args()
    if args.synthetic_test:
        return synthetic_test(args.test_out)
    if not args.a or not args.b or not args.out:
        ap.error('--a, --b and --out are required (or --synthetic-test)')
    ca = json.load(open(args.a))
    cb = json.load(open(args.b))
    tr = inbetween(ca, cb, frames=args.frames, ease=args.ease, arc=args.arc, fps=args.fps)
    out = splice(ca, tr, cb) if args.splice else tr
    with open(args.out, 'w') as fh:
        json.dump(out, fh)
    print('%s + %s -> %s: %d keys, %.2fs%s'
          % (os.path.basename(args.a), os.path.basename(args.b), args.out,
             len(out['keys']), out['dur'], ' (spliced)' if args.splice else ' (transition only)'))
    return 0


if __name__ == '__main__':
    sys.exit(main())
