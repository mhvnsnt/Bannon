#!/usr/bin/env python3
"""derive_clip_variants.py — derive numbered clip variants from a real base capture.

Variant lane (2026-11-19). The derivations are harvest.py's own recipes
(MIRROR / SNAP / SLOW / KNEELING / SITOUT / HARD / DELAYED) — the same math
the engine's BANNON_CLIP_VARIANTS runs at runtime — applied OFFLINE so each
variant is a real file with its own ID. Mars's rule: every tweak is a new
move with its own animation file; the base clip is never overwritten, and a
variant with no real base does not ship.

Numbered keys (WRESTLING_CHOKESLAM_2), NOT kind-suffixed keys: loadClipFor
tries __deriveVariant FIRST for _SNAP/_SLOW/... keys, which would shadow
the file with a runtime derivation. Numbered keys always fetch the file,
and the kind lives in the library entry + index metadata instead.

Two-performer clips derive BOTH halves with the same recipe (P1 + __RECV),
so the pair stays in step. Deriving is only ever from an ORIGINAL — never
from a derivation (harvest.py's rule: the error compounds).

DIVERGENCE — the owner's test: "especially if they actually look different".
Measured at the same ABSOLUTE TIME (harvest.py's rule — a retimed variant
has an identical pose path and would read as a duplicate under phase
alignment, while on screen it is already finishing as the base is still
winding up). TWO measures, because the clip families differ in shape:
  * pose divergence (harvest.divergence): per-joint displacement, body
    heights. Only defined for clips WITH pose blocks (AKI clips).
  * bones divergence (bones_divergence, this file): per-bone angular
    distance in radians, sampled at absolute times. The WRESTLING clips are
    bones-only (no pose joints), so harvest.divergence() reads 0.0 on them
    and this is the measure that decides.

A variant SHIPS (its files are written) only if it clears the bar below.
Anything under it is reported as QUEUED with its exact numbers and its
files are NOT written — the derivation is deterministic from the spec +
base clip, so nothing is lost by not banking it, and an undistinct variant
must not reach the library as a real move. (harvest.py banks-and-flags
instead; this lane's rule from the task is stricter: do not ship what
cannot be shown distinct.)

Usage:
  python3 tools/moves/derive_clip_variants.py [--family Chokeslam] [--force]
  python3 tools/moves/derive_clip_variants.py --report   # measure only, write nothing
"""
import argparse
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.abspath(os.path.join(HERE, '..', '..'))
CLIPS = os.path.join(REPO, 'assets', 'moves', 'clips')
SPEC = os.path.join(HERE, 'variant_families.json')
sys.path.insert(0, os.path.join(REPO, 'tools', 'mocap'))
import harvest  # noqa: E402  (recipes + clip I/O; the repo's own variant math)

# A variant ships if ANY of these clear: the bar is deliberately OR-shaped
# because the kinds diverge on different axes — a retime diverges in WHEN
# (durDelta + absolute-time pose/bones), a mirror/amplitude in WHERE.
# Bones numbers are radians of Euler rotation per bone; pose numbers are
# body-heights (harvest's units). The bar is calibrated against the
# measured Chokeslam family (see the --report output recorded in
# docs/handoff/web-upgrade-variants.md): every shipped variant clears it
# by a wide margin, so the bar bites only on true near-duplicates.
DISTINCT_BAR = {
    'bones_mean': 0.05,   # mean per-bone angular distance, radians
    'bones_peak': 0.30,   # peak per-bone angular distance, radians
    'pose_mean': 0.06,    # harvest's own bar (body heights)
    'pose_peak': 0.18,    # harvest's bar x3
    'dur_delta': 0.30,    # seconds — a retime that long reads different
}


def sample_bones(clip, t):
    """Bone rotations at an ABSOLUTE time in seconds, clamped at the ends."""
    keys = clip.get('keys') or []
    if not keys:
        return {}
    if t <= keys[0]['t']:
        return keys[0].get('bones', {})
    if t >= keys[-1]['t']:
        return keys[-1].get('bones', {})
    for i in range(1, len(keys)):
        if keys[i]['t'] >= t:
            k0, k1 = keys[i - 1], keys[i]
            span = (k1['t'] - k0['t']) or 1e-6
            a = (t - k0['t']) / span
            b0, b1 = k0.get('bones', {}), k1.get('bones', {})
            out = {}
            for bn in set(list(b0.keys()) + list(b1.keys())):
                r0, r1 = b0.get(bn, {}), b1.get(bn, {})
                m = {}
                for f in ('rx', 'ry', 'rz', 'tx', 'ty', 'tz'):
                    if f in r0 or f in r1:
                        m[f] = r0.get(f, 0) * (1 - a) + r1.get(f, 0) * a
                if m:
                    out[bn] = m
            return out
    return keys[-1].get('bones', {})


def bones_divergence(base, var, n=24):
    """Mean/peak per-bone angular distance at the same ABSOLUTE time.

    Same sampling rule as harvest.divergence (absolute time, not phase),
    but over bone rotations instead of pose joints — the measure that works
    on bones-only clips (WRESTLING_*). Returns (mean, peak) in radians.
    """
    dur = max(base.get('dur', 1), var.get('dur', 1))
    means, peaks = [], []
    for i in range(n):
        t = dur * i / (n - 1)
        a, b = sample_bones(base, t), sample_bones(var, t)
        shared = [bn for bn in a if bn in b]
        if not shared:
            continue
        d = []
        for bn in shared:
            ra, rb = a[bn], b[bn]
            s = 0.0
            for f in ('rx', 'ry', 'rz'):
                s += (ra.get(f, 0) - rb.get(f, 0)) ** 2
            d.append(math.sqrt(s))
        means.append(sum(d) / len(d))
        peaks.append(max(d))
    if not means:
        return 0.0, 0.0
    return sum(means) / len(means), max(peaks)


def is_distinct(m):
    b = DISTINCT_BAR
    return (m['bones_mean'] >= b['bones_mean'] or m['bones_peak'] >= b['bones_peak']
            or m['pose_mean'] >= b['pose_mean'] or m['pose_peak'] >= b['pose_peak']
            or m['dur_delta'] >= b['dur_delta'])


def derive_family(fam, args):
    base_key = fam['base_clip']
    base = harvest.load_clip(base_key)
    if not base:
        print('  no clip named %s' % base_key)
        return 1
    recv_key = base_key + '__RECV'
    recv = harvest.load_clip(recv_key)
    if not recv:
        print('  no receiver clip %s — single-performer family' % recv_key)
    print('%s  base %s (%.2fs, %d keys%s)' % (
        fam['family'], base_key, base['dur'], len(base['keys']),
        ', +__RECV pair' if recv else ''))
    made, queued = 0, 0
    for v in fam.get('variants', []):
        kind = v['kind'].upper()
        fn = harvest.FAMILY.get(kind)
        if not fn:
            print('    #%d unknown kind %s' % (v['number'], kind))
            continue
        key = '%s_%d' % (base_key, v['number'])
        path = os.path.join(CLIPS, key + '.json')
        if os.path.exists(path) and not args.force:
            print('    %-32s exists (--force to rebuild)' % key)
            continue
        try:
            clip = fn(base, None)
            rclip = fn(recv, None) if recv else None
        except Exception as e:
            print('    %-32s FAILED %s' % (key, str(e)[:60]))
            continue
        if not clip or not clip.get('keys'):
            continue
        bm, bp = bones_divergence(base, clip)
        pm, pp = harvest.divergence(base, clip)
        dt = abs((clip.get('dur') or 0) - (base.get('dur') or 0))
        m = {'bones_mean': round(bm, 4), 'bones_peak': round(bp, 4),
             'pose_mean': round(pm, 4), 'pose_peak': round(pp, 4),
             'dur_delta': round(dt, 3)}
        distinct = is_distinct(m)
        tag = '' if distinct else '   [QUEUED — under the distinctness bar, files NOT written]'
        print('    %-32s %-8s %.2fs  bones mean %.3f peak %.3f  pose mean %.3f peak %.3f  dt %.2fs%s'
              % (key, kind, clip['dur'], bm, bp, pm, pp, dt, tag))
        if not distinct:
            queued += 1
            continue
        if args.report:
            made += 1
            continue
        extra = {'derivedFrom': base_key, 'variant': kind,
                 'variant_number': v['number'], 'variant_of': fam['base_move'],
                 'via': 'derive_clip_variants',
                 'diffMeanBones': m['bones_mean'], 'diffPeakBones': m['bones_peak'],
                 'diffMean': m['pose_mean'], 'diffPeak': m['pose_peak'],
                 'durDelta': m['dur_delta'], 'distinct': True}
        n = harvest.write_clip(key, clip, extra)
        rn = 0
        if rclip:
            rbm, rbp = bones_divergence(recv, rclip)
            rextra = dict(extra)
            rextra.update({'diffMeanBones': round(rbm, 4),
                           'diffPeakBones': round(rbp, 4)})
            rn = harvest.write_clip(key + '__RECV', rclip, rextra)
        print('      wrote %s.json (%.0f KB) + __RECV (%.0f KB)'
              % (key, n / 1024, rn / 1024))
        made += 1
    print('  %s: %d variant(s) %s, %d queued (under the bar)'
          % (fam['family'], made, 'measured' if args.report else 'written', queued))
    return 0 if made else 1


def main():
    ap = argparse.ArgumentParser(description='Derive numbered clip variants from real base captures.')
    ap.add_argument('--family', help='derive only this family (default: all active)')
    ap.add_argument('--force', action='store_true', help='rebuild clips that already exist')
    ap.add_argument('--report', action='store_true', help='measure only, write nothing')
    args = ap.parse_args()

    spec = json.load(open(SPEC))
    rc = 0
    for fam in spec['families']:
        if fam.get('status') != 'active':
            print('%s: %s — skipped' % (fam['family'], fam.get('status', 'no status')))
            continue
        if args.family and fam['family'].lower() != args.family.lower():
            continue
        rc |= derive_family(fam, args)
    return rc


if __name__ == '__main__':
    sys.exit(main())
