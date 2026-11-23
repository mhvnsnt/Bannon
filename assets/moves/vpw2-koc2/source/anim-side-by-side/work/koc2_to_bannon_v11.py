#!/usr/bin/env python3
"""KoC2 MVS motion -> Bannon clip JSON converter (v1.1: root motion restored).

v1 (koc2_to_bannon.py) dropped the root track, so clips were local-space and
throws flipped in place. v1.1 keeps v1's hierarchical FK, AXIS_MAP, Euler
order ZYX, stance ref (file 21) and pelvis-height heuristic UNCHANGED and
adds the root channel.

ROOT FINDINGS (measured 2026-11-21 on motions 7641-7646 / 7707-7712 /
7125-7126 / 7646, see work/v11_analysis.py output + VALIDATION report):
  * The root track is in a FIXED, SHARED frame per move -- NOT per-motion
    local and NOT per-frame local:
      - Phase seams match EXACTLY (P1 phase1 end == phase2 start ==
        phase3 start: (0.110, rotY 5.896, 1.823); P2: (0.002, 6.771,
        8.863)); the 6 motions of a move are slices of one continuous
        trajectory in one frame, shared by attacker and receiver.
      - Root increments do NOT rotate with the body yaw: 7646's root
        moves in a near-constant world direction (increment-angle std
        6.5 deg) while j1 B swings 99.8 deg. Rotating increments by the
        j1 yaw (the first v1.1 draft idea) would be WRONG -- and the
        powerbomb receiver (7126, j1 B = -179.8 deg const) proves the
        root frame is independent of the character's facing.
    So: NO per-frame rotation. Root positions map directly, fixed frame.
  * Axis mapping (rotation-consistent, no reflection):
        Bannon_x = -SCALE * (koc2_z - origin_z)
        Bannon_z = +SCALE * (koc2_x - origin_x)
    i.e. KoC2 characters face -Z; +z is their backward. Evidence: the
    German receiver starts 3.185 units in -z from the attacker (in
    FRONT of him, +X) and ends 7.040 units in +z (BEHIND him, -X),
    flipping backward the whole way -- only the negated mapping makes
    the travel agree with the flip direction and the lock-up geometry.
  * Scale SCALE = 0.10 m/unit, calibrated three ways (all agree):
      - Bridge head coincidence: at the bridge pin the receiver's head
        lands at the attacker's head x iff s = 0.71/7.04 = 0.1009.
      - Grapple distance: the 3.185-unit start gap is a chest-to-back
        clinch, 0.30-0.35 m in reality -> s = 0.094-0.110.
      - Walk (file 4) is an IN-PLACE loop (net displacement 0), so no
        stride calibration exists; its lateral root wobble (0.53 units
        peak-to-peak vs ~0.05 m real pelvis sway) gives s ~ 0.09-0.10.
  * Root rotY is NOT used (it spins wildly during inversions: P1 +140
    deg and P2 +249 deg across phase 1 while j1 B stays ~0; it is the
    root bone tumbling, not the facing). Facing comes from j1 B in the
    FK, as in v1.
  * Hold phases are static in root (phase-2 end-start exactly 0.000;
    P1 has an 0.08-unit / 8 mm mid-hold breathing wobble, kept as-is).

Per-key output adds "root": [x, z] in meters, world frame, x = forward.
P1's root starts at [0, 0]; P2's starts at the MEASURED grapple offset
(shared frame -- the offset is in the data, not fitted): German P2
starts at [+0.319, +0.009]. Poses stay local-space (v1 style); the
driver composes pose + root. Phase clips of one move share the origin
(P1 phase-1 f0 root), so chained roots are continuous by construction.

Usage:
  python3 koc2_to_bannon_v11.py <MVS_ID> [OUT.json]
  python3 koc2_to_bannon_v11.py --move <2011_IDX> --outdir DIR [--name NAME]
      convert all motions of a MoveBase move with the shared origin;
      with --name, writes <name>__<phase>__<side>.json (6-motion layout)
  MVS source dir: work/v11_mvs/ (recovered from the JP ISO 2026-11-21;
  SHA256 25/25 match vs the repo-landing manifest). Override with
  KOC2_MVS_DIR. MoveBase: work/v11_mvs/kc2fire000/file02006.bin.
"""
import argparse
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import koc2_to_bannon as k2b
from koc2_mvs_parse import sample_motion

MVS_DIR = os.environ.get(
    "KOC2_MVS_DIR", os.path.join(HERE, "v11_mvs"))
k2b.MVS_DIR = MVS_DIR
MOVEBASE = os.path.join(MVS_DIR, "kc2fire000", "file02006.bin")

FPS = 60.0
ROOT_SCALE = 0.10  # m per KoC2 root unit (calibrated, see docstring)

# 6-motion phase layout: (phase, side) per motion index.
PHASES_6 = [("phase1", "P1"), ("phase1", "P2"),
            ("phase2_hold", "P1"), ("phase2_hold", "P2"),
            ("phase3_release", "P1"), ("phase3_release", "P2")]


def root_to_world(root, origin):
    """KoC2 root (x, rotY, z) -> Bannon world [x, z] in meters.

    Fixed shared frame: Bannon_x = -s*(z - oz), Bannon_z = +s*(x - ox).
    rotY is ignored (see docstring).
    """
    x, _, z = root
    ox, oz = origin
    return [-ROOT_SCALE * (z - oz), ROOT_SCALE * (x - ox)]


def convert_motion(mvs_id, stance, origin=None, order="ZYX", step=1):
    """MVS id -> (clip dict, info dict). Adds per-key 'root': [x, z]."""
    m = k2b.load_motion(mvs_id)
    total = m["total"]
    root0 = sample_motion(m, 0)["root"]
    rootN = sample_motion(m, total)["root"]
    if origin is None:
        origin = (root0[0], root0[2])  # lone motion: root starts at [0,0]
    root_yaw0 = root0[1]
    keys = []
    for t in range(0, total + 1, step):
        s = sample_motion(m, t)
        fr = k2b.fk_frame(s, stance, root_yaw0, order)
        pose = {j: [round(float(x), 4) for x in fr[j]]
                for j in k2b.POSE_JOINTS}
        rw = root_to_world(s["root"], origin)
        keys.append({'t': round(t / FPS, 4), 'pose': pose,
                     'root': [round(rw[0], 4), round(rw[1], 4)]})
    dur = round(total / FPS, 4)
    meta = {
        'mvs_file': mvs_id,
        'frames': total,
        'fps': FPS,
        'converter': 'koc2_to_bannon_v11.py v1.1 (v1 FK + restored root)',
        'stance_ref': 'MVS file 21 mean angles (static upright stand)',
        'axis_map': 'per-joint (see AXIS_MAP): torso/shldr/elbow (Z,Y,X); hip (Z,X,Y); knee (Y,Z,X); right-side B/C negated',
        'euler_order': order,
        'root': 'RESTORED v1.1: fixed shared move frame, '
                'Bannon_x=-0.10*(z-oz), Bannon_z=+0.10*(x-ox); '
                'rotY NOT applied (tumbles in inversions); '
                'per-key root [x,z] m, world frame, x=forward',
        'root_scale_m_per_unit': ROOT_SCALE,
        'root_origin_koc2': [round(origin[0], 3), round(origin[1], 3)],
        'root_start_world_m': [round(keys[0]['root'][0], 3),
                               round(keys[0]['root'][1], 3)],
        'root_end_world_m': [round(keys[-1]['root'][0], 3),
                             round(keys[-1]['root'][1], 3)],
        'root_travel_units': [round(rootN[0] - root0[0], 3),
                              round(rootN[2] - root0[2], 3)],
        'root_yaw_delta_rad': round(rootN[1] - root0[1], 3),
        'pelvis_height': 'floor-clamp heuristic (v1); lift understated',
        'handedness': 'UNVERIFIED (j3-6/j13-16 assumed LEFT)',
        'events': m.get("events", []),
    }
    return {'dur': dur, 'keys': keys, '_koc2': meta}, m


def convert_move(move2011, outdir, name=None, order="ZYX", step=1):
    """Convert all motions of a 2011 move with the shared origin.

    Origin = the FIRST motion's f0 root (P1 phase-1 start), so P1's root
    starts at [0,0] and P2's starts at the measured grapple offset.
    Returns {filename: path}.
    """
    from koc2_movebase import MoveBase
    mb = MoveBase(MOVEBASE)
    t, motions = mb.motions_for_move2011(move2011)
    stance = k2b.StanceRef()
    m0 = k2b.load_motion(motions[0])
    r0 = sample_motion(m0, 0)["root"]
    origin = (r0[0], r0[2])
    os.makedirs(outdir, exist_ok=True)
    out = {}
    for i, mid in enumerate(motions):
        clip, m = convert_motion(mid, stance, origin, order, step)
        if name and len(motions) == 6:
            phase, side = PHASES_6[i]
            fn = f"{name}__{phase}__{side}.json"
        else:
            fn = f"mvs_{mid:05d}.json"
        p = os.path.join(outdir, fn)
        with open(p, "w") as f:
            json.dump(clip, f, indent=1)
        print(f"wrote {p} ({m['total']}f, dur {clip['dur']}s, "
              f"root {clip['_koc2']['root_start_world_m']} -> "
              f"{clip['_koc2']['root_end_world_m']})")
        out[fn] = p
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("mvs_id", nargs="?", type=int)
    ap.add_argument("out", nargs="?")
    ap.add_argument("--order", default="ZYX")
    ap.add_argument("--step", type=int, default=1)
    ap.add_argument("--move", type=int, default=None,
                    help="2011 move index: convert all its motions")
    ap.add_argument("--outdir", default=None)
    ap.add_argument("--name", default=None,
                    help="move name for --move phase filenames")
    args = ap.parse_args()
    if args.move is not None:
        outdir = args.outdir or args.out or f"move_{args.move}_v11"
        convert_move(args.move, outdir, args.name, args.order, args.step)
        return
    stance = k2b.StanceRef()
    clip, m = convert_motion(args.mvs_id, stance, None,
                             args.order, args.step)
    out = args.out or f"mvs_{args.mvs_id:05d}_v11.json"
    with open(out, "w") as f:
        json.dump(clip, f, indent=1)
    print(f"wrote {out} ({m['total']}f, dur {clip['dur']}s)")


if __name__ == "__main__":
    main()
