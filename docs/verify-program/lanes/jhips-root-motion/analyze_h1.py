#!/usr/bin/env python3
"""J_Hips Part B analysis: test the displacement hypothesis.

Hypothesis H1: each 8-byte record (x,y,z,dt) stores the root
DISPLACEMENT over the dt-frame interval starting at the keyframe,
so value/dt = per-frame velocity (smooth) and position = cumsum.
"""
import sys, struct, json
import numpy as np
sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe')
from yanm_decode import load

PAC = '/home/hatch/workspace/pac-toolchain/'

def hips_b(path):
    """Return (clip, records ndarray (n,4) as float, trailing floats)."""
    y = load(path)
    b = [x for x in y.bones if x['bone_hash'] == 0xF91A7A26]
    if not b:
        return y, None, None
    b = b[0]
    idx, ln = b['part_b']
    if ln == 0:
        return y, np.zeros((0, 4)), None
    part = y.data[idx + 8: idx + 8 + ln * 2]
    n = len(part) // 8
    recs = np.array([struct.unpack_from('>hhhH', part, j * 8)
                     for j in range(n)], dtype=float)
    return y, recs, None

def frames_of(recs):
    return np.concatenate([[0], np.cumsum(recs[:, 3])[:-1]]).astype(int)

def vel_smoothness(recs):
    """mean |delta| of raw values vs of value/dt (skip dt=0 rows)."""
    v = recs[:, :3]
    raw = np.abs(np.diff(v, axis=0)).mean()
    dt = recs[:, 3:4]
    with np.errstate(divide='ignore', invalid='ignore'):
        vel = np.where(dt > 0, v / np.maximum(dt, 1), 0)
    # only compare consecutive rows where both dt>0
    ok = (recs[1:, 3] > 0) & (recs[:-1, 3] > 0)
    vs = np.abs(np.diff(vel, axis=0))[ok].mean() if ok.any() else float('nan')
    return raw, vs

if __name__ == '__main__':
    # 1. smoothness test on all K2 primary clips
    work = '/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-k2/work/'
    fkdir = work + 'fk/'
    import glob, os
    rows = []
    missing = 0
    dt_ok = 0
    dt_bad = []
    for f in sorted(glob.glob(fkdir + '*.json')):
        fk = json.load(open(f))
        for role in ('attacker', 'receiver'):
            p = fk['performers'].get(role, {})
            rel = p.get('path')
            if not rel:
                continue
            y, recs, _ = hips_b(PAC + rel)
            if recs is None or len(recs) == 0:
                missing += 1
                continue
            dtsum = recs[:, 3].sum()
            if abs(dtsum - y.frame_count) < 0.5:
                dt_ok += 1
            else:
                dt_bad.append((fk['move_id'], role, dtsum, y.frame_count))
            raw, vs = vel_smoothness(recs)
            rows.append((fk['move_id'], role, len(recs), y.frame_count,
                         raw, vs, raw / vs if vs else float('nan')))
    print(f'clips with Part B: {len(rows)}, missing/empty Part B: {missing}')
    print(f'dt-sum == frame count: {dt_ok}/{len(rows)}')
    if dt_bad:
        print('dt mismatches (first 10):', dt_bad[:10])
    arr = np.array([[r[4], r[5], r[6]] for r in rows])
    print('mean|d| raw values:      mean %.0f  median %.0f' %
          (arr[:, 0].mean(), np.median(arr[:, 0])))
    print('mean|d| value/dt (vel):  mean %.0f  median %.0f' %
          (arr[:, 1].mean(), np.median(arr[:, 1])))
    print('smoothness gain raw/vel: mean %.1fx  median %.1fx  min %.1fx' %
          (arr[:, 2].mean(), np.median(arr[:, 2]), arr[:, 2].min()))
    worst = sorted(rows, key=lambda r: r[6])[:8]
    print('lowest-gain clips (move, role, nrec, frames, raw, vel, gain):')
    for r in worst:
        print('  ', r[0], r[1], r[2], r[3], round(r[4]), round(r[5]),
              round(r[6], 1))
