#!/usr/bin/env python3
"""v11 step 1: verify the German mapping (2011 move 3491, motions 7641-7646).

Checks, per motion:
  * root keys (t, x, rotY, z) + sampled root trajectory shape
  * j1 (pelvis) A/B/C trajectories: flip magnitude/direction, yaw behaviour
  * root-increment direction vs j1 B yaw (is the root track per-frame-local
    or fixed-start-frame?)
  * FK poses at key frames (lock-up / mid-flip / bridge) for geometry

Also covers the 3499 candidate (7707-7712), the walk (file 4, stride
calibration), and the powerbomb pair (7125-7130, 3.5-unit check).

Usage: python3 v11_analysis.py [motion_id ...]   (default: the German set)
"""
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import koc2_to_bannon as k2b

MVS = os.path.join(HERE, "v11_mvs")
k2b.MVS_DIR = MVS

from koc2_mvs_lzss import decompress  # noqa: E402
from koc2_mvs_parse import parse_motion, sample_motion  # noqa: E402


def load(mid):
    d = decompress(open(f"{MVS}/file{mid:05d}.bin", "rb").read())
    return parse_motion(d)


def deg(x):
    return math.degrees(x)


def analyze(mid, stance, fk_frames=()):
    m = load(mid)
    total = m["total"]
    print(f"\n=== MVS {mid}: total={total}f ({total/60:.2f}s) "
          f"tracks={len(m['tracks'])} events={m.get('events', [])}")
    print(f"  root keys ({len(m['root'])}):")
    for t, x, y, z in m["root"]:
        print(f"    t={t:4d} x={x:+8.3f} rotY={y:+8.3f} z={z:+8.3f}")
    # sample j1 + root per frame
    j1 = []
    root = []
    for t in range(total + 1):
        s = sample_motion(m, t)
        j1.append(s["joints"][1])
        root.append(s["root"])
    j1 = np.array(j1)
    root = np.array(root)
    for c, name in enumerate("ABC"):
        v = j1[:, c]
        print(f"  j1 {name}: min {deg(v.min()):+7.1f} max {deg(v.max()):+7.1f} "
              f"range {deg(v.max()-v.min()):6.1f} deg | "
              f"f0 {deg(v[0]):+7.1f} fN {deg(v[-1]):+7.1f}")
    # root trajectory stats
    dx = root[-1, 0] - root[0, 0]
    dz = root[-1, 2] - root[0, 2]
    path = np.sum(np.hypot(np.diff(root[:, 0]), np.diff(root[:, 2])))
    print(f"  root end-start: dx={dx:+.3f} dz={dz:+.3f} "
          f"|dist|={math.hypot(dx, dz):.3f} path_len={path:.3f} "
          f"rotY delta={root[-1,1]-root[0,1]:+.3f} rad "
          f"({deg(root[-1,1]-root[0,1]):+.1f} deg)")
    # per-frame root increments vs j1 B yaw: if the track is per-frame
    # local, increment direction (fixed frame) should track the yaw;
    # if fixed-start-frame, increments stay aligned to one axis while
    # the yaw wanders.
    inc = np.diff(root[:, [0, 2]], axis=0)  # (n-1, 2) in (x, z)
    mag = np.hypot(inc[:, 0], inc[:, 1])
    big = mag > 0.05
    if big.sum() > 3:
        ang = np.degrees(np.arctan2(inc[big, 1], inc[big, 0]))
        yaw = np.degrees(j1[:-1, 1][big])
        # circular correlation proxy: increment angle minus yaw
        diff = (ang - yaw + 180) % 360 - 180
        print(f"  root increments (n={big.sum()}): angle mean "
              f"{np.mean(ang):+.1f} std {np.std(ang):.1f} deg; "
              f"j1B yaw mean {np.mean(yaw):+.1f} std {np.std(yaw):.1f}; "
              f"(inc_angle - yaw): mean {np.mean(diff):+.1f} "
              f"std {np.std(diff):.1f} deg")
        # also: increment angle relative to yaw=0 frame (fixed-frame test):
        # if increments keep a constant world direction while yaw changes
        # a lot, the track is fixed-frame.
    # FK poses at requested frames
    for f in fk_frames:
        if f > total:
            continue
        s = sample_motion(m, f)
        fr = k2b.fk_frame(s, stance, 0.0)
        p = fr["pelvis"]
        h = fr["head"]
        print(f"  FK f{f:3d}: pelvis=({p[0]:+.2f},{p[1]:+.2f},{p[2]:+.2f}) "
              f"head=({h[0]:+.2f},{h[1]:+.2f},{h[2]:+.2f}) "
              f"head-pel=({h[0]-p[0]:+.2f},{h[1]-p[1]:+.2f},{h[2]-p[2]:+.2f}) "
              f"haL=({fr['haL'][0]:+.2f},{fr['haL'][1]:+.2f},{fr['haL'][2]:+.2f}) "
              f"haR=({fr['haR'][0]:+.2f},{fr['haR'][1]:+.2f},{fr['haR'][2]:+.2f})")
    return m, j1, root


def main():
    ids = [int(a) for a in sys.argv[1:]] or [7641, 7642, 7643, 7644, 7645,
                                            7646, 7707, 7708, 7709, 7710,
                                            7711, 7712, 4, 21, 7125, 7126]
    stance = k2b.StanceRef()
    print(f"stance ref: file 21, total={stance.total}")
    print(f"stance j1: {[round(deg(v),1) for v in stance.rot[1]]} deg (A,B,C)")
    for mid in ids:
        fk = ()
        if mid in (7641, 7642):
            fk = (0, 5, 10, 16, 24, 32, 40, 48, 56, 64)
        elif mid in (7707, 7708):
            fk = (0, 10, 20, 30, 40, 50, 60)
        elif mid == 4:
            fk = (0, 30, 60, 90, 120)
        analyze(mid, stance, fk)


if __name__ == "__main__":
    main()
