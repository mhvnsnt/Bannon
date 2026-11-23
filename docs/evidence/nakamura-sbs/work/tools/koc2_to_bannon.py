#!/usr/bin/env python3
"""KoC2 MVS motion -> Bannon clip JSON converter (v1, rotation-only FK).

Follows the proven AKI converter pattern (aki_to_bannon_orig.py):
  * Joint-angle DELTAS from a stance reference (MVS file 21, a static
    upright symmetric standing pose), applied as local rotations in a
    hierarchical FK (R_world = R_parent @ R_local). Bone lengths come
    from Bannon REST. File 0 (the idle) was the first reference but is
    a FIGHTING stance (asymmetric knees -37/+21 deg); deltas from it
    tangled the Powerbomb Whip receiver. File 21: root fixed, knees
    +/-20 deg, elbows -10 deg, pelvis +6.5 deg, max excursion 6.4 deg.
    Residual: file 21 is a slight crouch, so v1 poses run ~20 deg more
    bent at the knee than the true motion; symmetric and small.
  * Root: DROPPED in v1 (same as the AKI lane -- clips are local-space;
    the engine handles staging/locomotion). Root x/z travel and the
    rotY range are recorded in metadata. The root rotY is NOT applied
    as a body yaw: during inversions it spins wildly (Powerbomb Whip
    receiver: +830 deg over 18 frames) because the facing is
    ill-defined upside-down; applying it tangled the body. The pelvis
    joint (j1) already carries the body's orientation (B = yaw).
  * Pelvis height: no height channel exists in KoC2 motions (root is
    x/rotY/z only). v1 uses a floor-clamp: after FK, the whole pose is
    raised so the lowest joint sits at y=0. This guarantees no floor
    penetration but UNDERSTATES lift height on throws (a powerbomb
    receiver's pelvis sits ~0.90 m instead of ~1.65 m on the shoulders).
    Flagged as a known v1 limitation; the renderer lane can add
    per-move lift offsets from the paired attacker pose.

Joint mapping (empirical, from angle-range + walk-cycle analysis):
  KoC2 track -> Bannon joint. Left/right assignment assumes j3-6/j13-16
  are LEFT (first-listed side), j7-10/j26-29 RIGHT -- UNVERIFIED, same
  caveat as the AKI lane (no left/right labels in the data; needs
  footage). Fingers (j17-24/j30-37), wrists, ankles, toes, j25/j38,
  j40-50 do not move Bannon POSITION joints in v1 (distal/unknown).

Axis mapping (per joint; see AXIS_MAP). Torso/shoulder/elbow/hip:
  KoC2 (A,B,C) -> Bannon (pitch about Z, yaw about Y, roll about X).
  Evidence: STF receiver prone = j1 A ~88 deg (pitch about Z); Powerbomb
  Whip receiver inverted through a 244-deg A swing with B const -180 deg
  -- only B=yaw keeps the receiver inverted (B=roll would un-invert it
  mid-throw; verified numerically). Knee: (A->Y, B->Z, C->X) -- B is the
  flexion channel (1-DOF, one-sided); mapping B->yaw twisted the shin
  instead of bending the knee (visible in the first walk render).
  Right-side joints: B/C deltas negated (KoC2 mirrors B/C on the right
  side; knee B flexes negative on the left, positive on the right).
  Euler order configurable (ORDER); default 'ZYX'.

Usage:
  python3 koc2_to_bannon.py <MVS_ID> [OUT.json] [--order ZYX|XYZ]
      convert one MVS motion (id like 4309) to a Bannon clip JSON
  python3 koc2_to_bannon.py --move <2011_IDX> <OUT_DIR>
      convert all motions of a MoveBase (2011) move
"""
import argparse
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from koc2_mvs_lzss import decompress
from koc2_mvs_parse import parse_motion, sample_motion
from koc2_movebase import MoveBase

MVS_DIR = "/home/hatch/workspace/grok-declined-items/lane-koc2/extract/kc2firemvs"
FPS = 60.0

# Bannon REST (copied from aki_to_bannon_orig.py, from BANNON_v150.html).
# Forward +X, up +Y, +Z is LEFT.
REST = {
    'pelvis':   [0,    0.90, 0],
    'spineLow': [0,    1.05, 0],
    'spineMid': [0.04, 1.22, 0],
    'chest':    [0,    1.30, 0],
    'neck':     [0.01, 1.49, 0],
    'head':     [0,    1.67, 0],
    'clavL':    [0.02, 1.33, 0.13],  'clavR':    [0.02, 1.33, -0.13],
    'shL': [0.04, 1.36, 0.22],  'shR': [0.04, 1.36, -0.22],
    'elL': [0.14, 1.024, 0.232], 'elR': [0.14, 0.968, -0.232],
    'haL': [0.308, 0.688, 0.148], 'haR': [0.308, 0.688, -0.148],
    'hipL': [0, 0.885, 0.175], 'hipR': [0, 0.885, -0.175],
    'knL': [0.04, 0.46, 0.16], 'knR': [0.04, 0.46, -0.16],
    'ftL': [0.06, 0.05, 0.17], 'ftR': [0.06, 0.05, -0.17],
}
POSE_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
               'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
               'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR',
               'clavL', 'clavR']
# Hinge table: KoC2 track -> (pivot Bannon joint, downstream Bannon joints).
# Parents before children. Pelvis (j1) rotates everything.
HINGES = [
    (1,  'pelvis',   None),  # None = all other joints
    (2,  'pelvis',   ['spineLow', 'spineMid', 'chest', 'neck', 'head',
                      'shL', 'shR', 'elL', 'elR', 'haL', 'haR']),
    (11, 'spineLow', ['spineMid', 'chest', 'neck', 'head',
                      'shL', 'shR', 'elL', 'elR', 'haL', 'haR']),
    (12, 'chest',    ['neck', 'head']),
    (39, 'neck',     ['head']),
    (3,  'shL',      ['elL', 'haL']),
    (4,  'elL',      ['haL']),
    (7,  'shR',      ['elR', 'haR']),
    (8,  'elR',      ['haR']),
    (13, 'hipL',     ['knL', 'ftL']),
    (14, 'knL',      ['ftL']),
    (26, 'hipR',     ['knR', 'ftR']),
    (27, 'knR',      ['ftR']),
]

AXES = {'X': np.array([1.0, 0, 0]), 'Y': np.array([0, 1.0, 0]),
        'Z': np.array([0, 0, 1.0])}


def rot_matrix(axis, theta):
    a = AXES[axis]
    K = np.array([[0, -a[2], a[1]], [a[2], 0, -a[0]], [-a[1], a[0], 0]])
    return np.eye(3) + math.sin(theta) * K + (1 - math.cos(theta)) * (K @ K)


# Per-joint channel -> Bannon axis mapping (empirical, from the walk cycle
# file 4 + angle ranges + STF/PBWhip ground truth + render comparison).
#   torso (pelvis/spine/neck/head), shoulder, elbow: (A->Z, B->Y, C->X)
#     - pelvis: A=pitch (STF prone at A~88), B=yaw (PBWhip stays inverted
#       only if B is yaw), C=roll.
#     - elbow: A is flexion (1-DOF in the walk, B/C amplitude 0).
#   hip: (A->Z, B->X, C->Y) -- A is the leg swing (anti-phase between
#     hips in the walk); C is twist about the leg axis (mapping C->roll
#     splayed the legs 64 deg in the powerbomb front view; C->twist
#     keeps them together).
#   knee: (A->Y, B->Z, C->X) -- B is flexion (1-DOF, one-sided, mirrored
#     sign between sides); mapping B->yaw twisted the shin instead of
#     bending the knee (visible in the first walk render).
AXIS_MAP = {
    1: ('Z', 'Y', 'X'), 2: ('Z', 'Y', 'X'), 11: ('Z', 'Y', 'X'),
    12: ('Z', 'Y', 'X'), 39: ('Z', 'Y', 'X'),
    3: ('Z', 'Y', 'X'), 7: ('Z', 'Y', 'X'),
    4: ('Z', 'Y', 'X'), 8: ('Z', 'Y', 'X'),
    13: ('Z', 'X', 'Y'), 26: ('Z', 'X', 'Y'),
    14: ('Y', 'Z', 'X'), 27: ('Y', 'Z', 'X'),
}
# Right-side joints (mirror of the left in KoC2's data): the B and C
# channels are negated relative to the left side for the same anatomical
# pose (knee B: left flexes 0..-138, right 0..+107; hip C: left +56,
# right -56). Negate the right side's B/C deltas so both sides rotate
# the same anatomical way. (Which physical side is "right" is unverified
# -- see the handedness note; the flip is symmetric, so a swap only
# relabels L/R.)
RIGHT_SIDE = {7, 8, 9, 10, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36, 37}


def euler_matrix(dA, dB, dC, joint, order="ZYX"):
    """KoC2 (A,B,C) delta -> Bannon rotation matrix for one joint.

    order 'ZYX': R = R(C) @ R(B) @ R(A) (apply A first, fixed frame).
    order 'XYZ': R = R(A) @ R(B) @ R(C) (apply C first, fixed frame).
    """
    axA, axB, axC = AXIS_MAP.get(joint, ('Z', 'Y', 'X'))
    if joint in RIGHT_SIDE:
        dB = -dB
        dC = -dC
    RA = rot_matrix(axA, dA)
    RB = rot_matrix(axB, dB)
    RC = rot_matrix(axC, dC)
    if order == "ZYX":
        return RC @ RB @ RA
    return RA @ RB @ RC


def wrap_delta(a, b):
    d = b - a
    while d > math.pi:
        d -= 2 * math.pi
    while d < -math.pi:
        d += 2 * math.pi
    return d


class StanceRef:
    """Stance control: mean joint angles of MVS file 21 (static stand)."""

    def __init__(self, mvs_id=21):
        d = decompress(open(f"{MVS_DIR}/file{mvs_id:05d}.bin", "rb").read())
        m = parse_motion(d)
        self.rot = {}
        for j in range(53):
            if j >= len(m["tracks"]):
                self.rot[j] = (0.0, 0.0, 0.0)
                continue
            acc = [0.0, 0.0, 0.0]
            n = 0
            for t in range(0, m["total"] + 1, 5):
                s = sample_motion(m, t)["joints"][j]
                for c in range(3):
                    acc[c] += s[c]
                n += 1
            self.rot[j] = tuple(a / n for a in acc)
        self.total = m["total"]


# Bannon joint hierarchy: (joint, parent, KoC2 track driving its local rot).
# spineMid, clavL/R, haL/ftL have no KoC2 driver (R_local = I).
PARENT = {
    'pelvis': None,
    'spineLow': 'pelvis', 'spineMid': 'spineLow', 'chest': 'spineMid',
    'neck': 'chest', 'head': 'neck',
    'clavL': 'chest', 'shL': 'clavL', 'elL': 'shL', 'haL': 'elL',
    'clavR': 'chest', 'shR': 'clavR', 'elR': 'shR', 'haR': 'elR',
    'hipL': 'pelvis', 'knL': 'hipL', 'ftL': 'knL',
    'hipR': 'pelvis', 'knR': 'hipR', 'ftR': 'knR',
}
DRIVER = {
    'pelvis': 1, 'spineLow': 2, 'chest': 11, 'neck': 12, 'head': 39,
    'shL': 3, 'elL': 4, 'shR': 7, 'elR': 8,
    'hipL': 13, 'knL': 14, 'hipR': 26, 'knR': 27,
}
# Hierarchy order (parents before children).
ORDER_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
                'clavL', 'shL', 'elL', 'haL', 'clavR', 'shR', 'elR', 'haR',
                'hipL', 'knL', 'ftL', 'hipR', 'knR', 'ftR']
# Rest bone vectors (child - parent in REST).
REST_OFF = {j: np.array(REST[j]) - np.array(REST[PARENT[j]])
            for j in ORDER_JOINTS if PARENT[j] is not None}


def fk_frame(sample, stance, root_yaw0, order="ZYX"):
    """One sampled KoC2 frame -> Bannon joint positions (dict).

    Proper hierarchical FK: R_world(j) = R_world(parent) @ R_local(j),
    pos(j) = pos(parent) + R_world(parent) @ R_local(j) @ rest_off(j).
    (The earlier pivot-rotation approach applied child rotations in
    WORLD axes, which tangles the body once the pelvis rotates far --
    the Powerbomb Whip receiver came out as a broken ragdoll.)
    """
    joints = sample["joints"]
    # Local rotations from KoC2 deltas.
    Rloc = {}
    for jname, track in DRIVER.items():
        if track >= len(joints):
            Rloc[jname] = np.eye(3)
            continue
        a, b, cc = joints[track]
        ra, rb, rc = stance.rot[track]
        dA = wrap_delta(ra, a)
        dB = wrap_delta(rb, b)
        dC = wrap_delta(rc, cc)
        if abs(dA) < 1e-9 and abs(dB) < 1e-9 and abs(dC) < 1e-9:
            Rloc[jname] = np.eye(3)
        else:
            Rloc[jname] = euler_matrix(dA, dB, dC, track, order)
    for jname in ORDER_JOINTS:
        if jname not in Rloc:
            Rloc[jname] = np.eye(3)
    # Root yaw is NOT applied (see module docstring): the root rotY spins
    # wildly during inversions and the pelvis joint carries orientation.
    # Forward kinematics.
    pts = {}
    Rworld = {}
    pts['pelvis'] = np.array(REST['pelvis'], dtype=float)
    Rworld['pelvis'] = Rloc['pelvis']
    for jname in ORDER_JOINTS[1:]:
        p = PARENT[jname]
        Rworld[jname] = Rworld[p] @ Rloc[jname]
        pts[jname] = pts[p] + Rworld[p] @ REST_OFF[jname]
    # Pelvis height (v1 heuristic -- KoC2 has no root-Y channel):
    #  * body horizontal (prone/supine, |head_y - pelvis_y| <= 0.3):
    #    ground the lowest joint to y=0 (lying on the mat).
    #  * otherwise (upright / inverted / airborne): keep the pelvis at
    #    REST height and only clamp penetration (raise if below 0).
    #    An inverted body is being held up (powerbomb); grounding it
    #    would wrongly drop the head onto the mat.
    hdiff = float(pts['head'][1] - pts['pelvis'][1])
    ymin = min(float(pts[k][1]) for k in POSE_JOINTS)
    if abs(hdiff) <= 0.3:
        shift = -ymin
    else:
        shift = -ymin if ymin < 0 else 0.0
    if abs(shift) > 1e-9:
        for k in pts:
            pts[k][1] += shift
    return {k: pts[k] for k in POSE_JOINTS}


def load_motion(mvs_id):
    d = decompress(open(f"{MVS_DIR}/file{mvs_id:05d}.bin", "rb").read())
    return parse_motion(d)


def convert_motion(mvs_id, stance, order="ZYX", step=1):
    """MVS id -> (clip dict, info dict). Samples every `step` frames."""
    m = load_motion(mvs_id)
    total = m["total"]
    root_yaw0 = sample_motion(m, 0)["root"][1]
    root0 = sample_motion(m, 0)["root"]
    rootN = sample_motion(m, total)["root"]
    keys = []
    for t in range(0, total + 1, step):
        s = sample_motion(m, t)
        fr = fk_frame(s, stance, root_yaw0, order)
        pose = {j: [round(float(x), 4) for x in fr[j]] for j in POSE_JOINTS}
        keys.append({'t': round(t / FPS, 4), 'pose': pose})
    dur = round(total / FPS, 4)
    meta = {
        'mvs_file': mvs_id,
        'frames': total,
        'fps': FPS,
        'converter': 'koc2_to_bannon.py v1 (rotation-only FK)',
        'stance_ref': 'MVS file 21 mean angles (static upright stand)',
        'axis_map': 'per-joint (see AXIS_MAP): torso/shldr/elbow (Z,Y,X); hip (Z,X,Y); knee (Y,Z,X); right-side B/C negated',
        'euler_order': order,
        'root': 'DROPPED in v1 (local-space clip; engine handles staging)',
        'root_travel_m': [round(rootN[0] - root0[0], 3),
                          round(rootN[2] - root0[2], 3)],
        'root_yaw_delta_rad': round(rootN[1] - root0[1], 3),
        'pelvis_height': 'floor-clamp heuristic (v1); lift understated',
        'handedness': 'UNVERIFIED (j3-6/j13-16 assumed LEFT)',
        'events': m.get("events", []),
    }
    return {'dur': dur, 'keys': keys, '_koc2': meta}, m


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("mvs_id", nargs="?", type=int)
    ap.add_argument("out", nargs="?")
    ap.add_argument("--order", default="ZYX")
    ap.add_argument("--step", type=int, default=1)
    ap.add_argument("--move", type=int, default=None,
                    help="2011 move index: convert all its motions")
    ap.add_argument("--outdir", default=None,
                    help="output dir for --move mode")
    args = ap.parse_args()
    stance = StanceRef()
    if args.move is not None:
        mb = MoveBase()
        t, motions = mb.motions_for_move2011(args.move)
        outdir = args.outdir or args.out or f"move_{args.move}"
        os.makedirs(outdir, exist_ok=True)
        for mid in motions:
            clip, m = convert_motion(mid, stance, args.order, args.step)
            p = os.path.join(outdir, f"mvs_{mid:05d}.json")
            json.dump(clip, open(p, "w"), indent=1)
            print(f"wrote {p} ({m['total']}f, dur {clip['dur']}s)")
        return
    clip, m = convert_motion(args.mvs_id, stance, args.order, args.step)
    out = args.out or f"mvs_{args.mvs_id:05d}.json"
    json.dump(clip, open(out, "w"), indent=1)
    print(f"wrote {out} ({m['total']}f, dur {clip['dur']}s)")


if __name__ == "__main__":
    main()
