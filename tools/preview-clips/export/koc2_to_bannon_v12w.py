#!/usr/bin/env python3
"""KoC2 MVS motion -> Bannon clip JSON converter (v1.2 wrapper: root motion restored).

v1.2 wrapper over koc2_to_bannon_v12.py (distal joints + per-rig REST).
Keeps v1.1's root handling UNCHANGED (fixed shared move frame, SCALE 0.10,
rotY ignored, origin = P1 phase-1 f0 root) and adds per-side RESTs:
P1 motions convert with --rest, P2 motions with --rest2 (default = --rest).
"""
import argparse
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = "/home/hatch/workspace/koc2-vpw2-moveside/anim-side-by-side/work"
sys.path.insert(0, HERE)
sys.path.insert(0, WORK)
import koc2_to_bannon_v12 as k2b
from koc2_mvs_parse import sample_motion

MVS_DIR = os.environ.get(
    "KOC2_MVS_DIR", os.path.join(WORK, "v11_mvs"))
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


def convert_motion(mvs_id, stance, origin=None, order="ZYX", step=1,
                   rest=None, rest_name=None):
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
        fr = k2b.fk_frame(s, stance, root_yaw0, order, rest=rest)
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
        'converter': 'koc2_to_bannon_v12w.py v1.2 (v1.2 FK + restored root)',
        'stance_ref': 'MVS file 21 mean angles (static upright stand)',
        'axis_map': 'per-joint (see AXIS_MAP): torso/shldr/elbow/wrist/hand/ankle/toe (Z,Y,X); hip (Z,X,Y); knee (Y,Z,X); right-side B/C negated',
        'euler_order': order,
        'rest': rest_name or 'Bannon',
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


def convert_move(move2011, outdir, name=None, order="ZYX", step=1,
                 rest=None, rest2=None, rest_name=None, rest2_name=None):
    """Convert all motions of a 2011 move with the shared origin.

    Origin = the FIRST motion's f0 root (P1 phase-1 start), so P1's root
    starts at [0,0] and P2's starts at the measured grapple offset.
    P1 motions use `rest`, P2 motions use `rest2` (default = `rest`).
    Returns {filename: path}.
    """
    from koc2_movebase import MoveBase
    mb = MoveBase(MOVEBASE)
    t, motions = mb.motions_for_move2011(move2011)
    stance = k2b.StanceRef()
    m0 = k2b.load_motion(motions[0])
    r0 = sample_motion(m0, 0)["root"]
    origin = (r0[0], r0[2])
    if rest2 is None:
        rest2, rest2_name = rest, rest_name
    os.makedirs(outdir, exist_ok=True)
    out = {}
    for i, mid in enumerate(motions):
        side = PHASES_6[i][1] if len(motions) == 6 else "P1"
        r = rest if side == "P1" else rest2
        rn = rest_name if side == "P1" else rest2_name
        clip, m = convert_motion(mid, stance, origin, order, step,
                                 rest=r, rest_name=rn)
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
    ap.add_argument("--rest", default=None,
                    help="REST pose JSON for P1 (default: Bannon REST)")
    ap.add_argument("--rest2", default=None,
                    help="REST pose JSON for P2 (default: --rest)")
    args = ap.parse_args()
    rest = k2b.load_rest(args.rest)
    rest2 = k2b.load_rest(args.rest2)
    if args.move is not None:
        outdir = args.outdir or args.out or f"move_{args.move}_v12"
        convert_move(args.move, outdir, args.name, args.order, args.step,
                     rest=rest, rest2=rest2,
                     rest_name=args.rest or 'Bannon',
                     rest2_name=(args.rest2 or args.rest or 'Bannon'))
        return
    stance = k2b.StanceRef()
    clip, m = convert_motion(args.mvs_id, stance, None,
                             args.order, args.step,
                             rest=rest, rest_name=args.rest or 'Bannon')
    out = args.out or f"mvs_{args.mvs_id:05d}_v11.json"
    with open(out, "w") as f:
        json.dump(clip, f, indent=1)
    print(f"wrote {out} ({m['total']}f, dur {clip['dur']}s)")


if __name__ == "__main__":
    main()
