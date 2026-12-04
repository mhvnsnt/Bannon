#!/usr/bin/env python3
"""make_idle_pose.py — build the single-frame 2K26 idle pose JSON.

The idle frame is Entrance 8407 (C67E01B1A3514C52), frame 1355 — the
final held standing frame of the entrance, found by find_idle_frame.py:
lean 0.9 cm, knees 4.3/8.0 cm, elbows 5.7/7.2 cm, head yaw 7.1 deg,
both feet planted 96.9/97.2 cm below hips, stillness 0.4 cm. There is
NO idle clip in the 97-clip AnimIT bank — this is the closest standing
clip, stated plainly. The pose is REAL 2K26 animation data, not Euler
rotations.

Pose math is the Toxin lane's prep_poses.py verbatim (validated: posed
joints match independent Python FK to <1 cm):
  R_target_gltf = Mg @ R_clip_2k @ Mg.T   (Mg = diag(1,-1,-1))
  pose_q   = R_rest_local^-1 @ R_target_gltf
  pose_loc = R_rest_local^-1 @ (Mg @ t_clip * 0.01)
Rest local rotations are read from the FIXED CODY GLB — every re-rigged
model carries the reference skeleton verbatim, so one pose JSON fits
all of them.

J_Root is DROPPED (rotation + loc): the root track carries the
entrance's walk path (meters of travel + stage height). For a still
render the character stands at origin facing forward; the body pose
(limbs/spine/head relative to the hips) is preserved exactly.

Usage:
  python3 make_idle_pose.py [--clip <json>] [--frame 1355] [--out idle_pose.json]
"""
import argparse
import json
import struct
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-idle-rig-fix/tools')
from clip_fk import Rig26, load_clip, quat_mat, MG  # noqa: E402

CODY = '/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb'
CLIP = ('/home/hatch/workspace/bannon-decrypted/clips-animit/landing/'
        'assets/moves/2k26/clips-animit/C67E01B1A3514C52.json')


def mat_to_quat(R):
    t = np.trace(R)
    if t > 0:
        s = np.sqrt(t + 1.0) * 2
        return np.array([0.25 * s, (R[2, 1] - R[1, 2]) / s,
                         (R[0, 2] - R[2, 0]) / s, (R[1, 0] - R[0, 1]) / s])
    i = int(np.argmax(np.diag(R)))
    if i == 0:
        s = np.sqrt(1.0 + R[0, 0] - R[1, 1] - R[2, 2]) * 2
        return np.array([(R[2, 1] - R[1, 2]) / s, 0.25 * s,
                         (R[0, 1] + R[1, 0]) / s, (R[0, 2] + R[2, 0]) / s])
    if i == 1:
        s = np.sqrt(1.0 + R[1, 1] - R[0, 0] - R[2, 2]) * 2
        return np.array([(R[0, 2] - R[2, 0]) / s, (R[0, 1] + R[1, 0]) / s,
                         0.25 * s, (R[1, 2] + R[2, 1]) / s])
    s = np.sqrt(1.0 + R[2, 2] - R[0, 0] - R[1, 1]) * 2
    return np.array([(R[1, 0] - R[0, 1]) / s, (R[0, 2] + R[2, 0]) / s,
                     (R[1, 2] + R[2, 1]) / s, 0.25 * s])


def glb_rest_local(glb_path):
    d = open(glb_path, 'rb').read()
    ln, _ = struct.unpack('<II', d[12:20])
    g = json.loads(d[20:20 + ln])

    def q2R(x, y, z, w):
        return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                         [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                         [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    out = {}
    for n in g['nodes']:
        name = n.get('name')
        if not name:
            continue
        out[name] = q2R(*n.get('rotation', [0, 0, 0, 1]))
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--clip', default=CLIP)
    ap.add_argument('--frame', type=int, default=1355)
    ap.add_argument('--out', default='/home/hatch/workspace/bannon-idle-rig-fix/idle_pose.json')
    args = ap.parse_args()

    rig = Rig26()
    rest = glb_rest_local(CODY)
    frames, named, dummy, meta = load_clip(args.clip, rig)
    f = args.frame
    assert 0 <= f < frames, f'frame {f} out of range 0..{frames - 1}'
    bones = {}
    max_ang = {}
    for name, (t, q) in named.items():
        if name == 'J_Root':
            continue  # root motion dropped (see docstring)
        if name not in rest:
            print(f'{name} NOT IN CODY REST — skipped (should not happen)')
            continue
        Rr_inv = rest[name].T
        qf = q[f] / max(np.linalg.norm(q[f]), 1e-9)
        Rt = MG @ quat_mat(qf) @ MG.T
        Rp = Rr_inv @ Rt
        qq = mat_to_quat(Rp)
        if qq[0] < 0:
            qq = -qq
        loc = Rr_inv @ (MG @ t[f] * 0.01)
        ang = float(np.degrees(np.arccos(np.clip((np.trace(Rp) - 1) / 2, -1, 1))))
        max_ang[name] = ang
        bones[name] = {'q': [round(float(v), 6) for v in qq],
                       'loc': [round(float(v), 6) for v in loc]}
    out = {
        'source': 'WWE 2K26 AnimIT clip bank — NO idle clip exists; '
                  'closest standing clip used (stated plainly)',
        'clip_hash': meta.get('clip_hash'),
        'move_name': meta.get('move_name'),
        'clip_frame': f,
        'clip_frames': frames,
        'bones': bones,
        'note': 'J_Root dropped (entrance walk path); rest from fixed Cody '
                '— fits every re-rigged model on the universal 175 rig.',
    }
    json.dump(out, open(args.out, 'w'), indent=1)
    top = sorted(max_ang.items(), key=lambda kv: -kv[1])[:8]
    print(f"idle pose written: {args.out}")
    print(f"clip {meta.get('move_name')} f={f}/{frames}, {len(bones)} bones")
    print(f"largest pose angles: {[(k, round(v, 1)) for k, v in top]}")
    print(f"mean pose angle: {np.mean(list(max_ang.values())):.1f} deg")


if __name__ == '__main__':
    main()
