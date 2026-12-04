#!/usr/bin/env python3
"""prep_poses.py — precompute per-frame Blender pose data for the 10 strike
windows (plain python3 + numpy; Blender only applies it).

Pose math (verified: GLB rest == 2K26 rest conjugated by Mg, 0.0000 deg):
  R_target_gltf = Mg @ R_clip_2k @ Mg.T        (quaternion: (w,x,y,z)->(w,x,-y,-z))
  pose_q   = R_rest_local^-1 @ R_target_gltf   (Blender pose rotation, bone-local)
  pose_loc = R_rest_local^-1 @ (Mg @ t_clip * 0.01)
R_rest_local is read from the GLB node rotations directly (exact).

Camera data: per-frame J_Root world position in Blender space + window-mean
facing (from the hips forward vector) + facing swing, for the tracking camera.

2K26 (cm) -> Blender (m): (x, y, z) -> (x, z, -y) * 0.01.
"""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, quat_mat, CLIPS, MG  # noqa: E402

OUT = '/home/hatch/workspace/bannon-toxin-perfected/strikes'
GLB = '/home/hatch/workspace/bannon-toxin-perfected/rigged/sting_havoc89_rigged_fixed.glb'

# strike_id, clip hash, window [first, last] clip frames (inclusive, 60fps),
# contact frame, label
# CORRECTED 2026-11-21 ~20:30 UTC: the hips-frame peaks that picked the
# original punch windows/contacts LIED when the hips twist (see
# scan_punches.py + RETARGET_REPORT.md §4). True-fist-curl (vs rest) +
# wrist speed + world height are the reliable punch signals:
# - 01: A86BD03D4D87D0B3 has NO fist (left curl constant 26.6 deg) and
#   f70-130 is a reversal flail (arm whipped up to 1.79 m, hand loose).
#   REPLACED by 5D92D84640BB2601: left fist clenches to 74 deg, rises
#   from a low guard (1.01 m) to head height (1.65 m) at 6.5 m/s and
#   sweeps across the face, elbow bent — a LEFT HOOK, not a straight
#   (contact f54, fist across the face, still clenched; the hand opens
#   at f60 when the reversal catches it).
# - 02: A872E43D4D8E115D's real punch is f30-60 (fist 74 deg, 68 cm fwd,
#   8-9 m/s), NOT f110-190 (reversal: hand opens to 21 deg, arm swept
#   aside). Re-windowed f25-85. The punch is an OVERHAND (fist rises
#   above the head, 182 cm at f50, drives down-forward; contact f59,
#   fist extended forward at chest height, still clenched) — labelled
#   "Right overhand punch", not "straight".
# - 03-uppercut CUT: 5D99464640C04C99 is a DOWNWARD open-hand swipe
#   (curl constant 8.5 deg, wrist 1.82 -> 0.84 m) — no uppercut in the 97.
STRIKES = [
    ('01-punch-left',   '5D92D84640BB2601', (20, 80), 54,   'Left hook'),
    ('02-punch-right',  'A872E43D4D8E115D', (25, 85), 59,   'Right overhand punch'),
    ('03-chop',         '17926A6CD2694320', (10, 80), 45,   'Overhand chop'),
    ('04-back-elbow',   'A4ABFD99BAB14590', (170, 230), 200, 'Back elbow to gut'),
    ('05-kick-mid',     '08DB847A3CFCA4A5', (0, 70), 32,    'Mid kick'),
    ('06-clothesline',  '650300B75FD7102D', (0, 90), 16,    'Sliding clothesline'),
]


def mat_to_quat(R):
    """3x3 rotation matrix -> (w,x,y,z)."""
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
    """node name -> (R_rest_local 3x3, t_rest_local) from the GLB file."""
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
        out[name] = (q2R(*n.get('rotation', [0, 0, 0, 1])),
                     np.array(n.get('translation', [0, 0, 0]), dtype=float))
    return out


def fk_subset(rig, named, f, joints):
    W = {}

    def get(n):
        if n in W:
            return W[n]
        p = rig.parent.get(n)
        pp, pr = get(p) if p else (np.zeros(3), np.eye(3))
        b = named.get(n)
        lt = rig.rest_t[n] + (b[0][f] if b else 0.0)
        lr = quat_mat(b[1][f]) if b else rig.rest_r[n]
        W[n] = (pp + pr @ lt, pr @ lr)
        return W[n]

    return {j: get(j) for j in joints}


def to_blender(p_cm):
    """2K26 cm -> Blender m: (x,y,z) -> (x, z, -y) * 0.01."""
    return np.array([p_cm[0], p_cm[2], -p_cm[1]]) * 0.01


def main():
    rig = Rig26()
    rest = glb_rest_local(GLB)
    os.makedirs(f'{OUT}/poses', exist_ok=True)
    os.makedirs(f'{OUT}/camera', exist_ok=True)
    for sid, h, (f0, f1), contact, label in STRIKES:
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        clip_frames = list(range(f0, f1 + 1))
        bones = {}
        max_ang = {}
        for name, (t, q) in named.items():
            if name not in rest:
                print(f'{sid}: {name} NOT IN GLB — skipped (should not happen)')
                continue
            Rr, _ = rest[name]
            Rr_inv = Rr.T
            qs, locs = [], []
            for f in clip_frames:
                qf = q[f] / max(np.linalg.norm(q[f]), 1e-9)
                R2 = quat_mat(qf)
                Rt = MG @ R2 @ MG.T
                Rp = Rr_inv @ Rt
                qq = mat_to_quat(Rp)
                if qq[0] < 0:
                    qq = -qq
                qs.append([round(float(v), 6) for v in qq])
                loc = Rr_inv @ (MG @ t[f] * 0.01)
                locs.append([round(float(v), 6) for v in loc])
                ang = np.degrees(np.arccos(np.clip((np.trace(Rp) - 1) / 2, -1, 1)))
                max_ang[name] = max(max_ang.get(name, 0.0), float(ang))
            bones[name] = {'q': qs, 'loc': locs}
        # camera: root trajectory + facing per frame (Blender space)
        roots, fwds = [], []
        for f in clip_frames:
            W = fk_subset(rig, named, f, ['J_Root', 'J_Hips'])
            roots.append(to_blender(W['J_Root'][0]))
            # hips forward in 2K26 = -Z of hips world rotation
            f2 = W['J_Hips'][1] @ np.array([0, 0, -1.0])
            fb = np.array([f2[0], f2[2], -f2[1]])
            fb[2] = 0
            n = np.linalg.norm(fb)
            fwds.append(fb / n if n > 1e-6 else np.array([0, -1.0, 0]))
        roots = np.array(roots)
        fwds = np.array(fwds)
        mean_fwd = fwds.mean(0)
        mean_fwd /= max(np.linalg.norm(mean_fwd), 1e-9)
        swing = float(np.degrees(np.arccos(np.clip(
            np.min(fwds @ mean_fwd), -1, 1))))
        cam = {'frames': clip_frames,
               'root': [[round(float(v), 4) for v in p] for p in roots],
               'mean_fwd': [round(float(v), 4) for v in mean_fwd],
               'facing_swing_deg': round(swing, 1),
               'root_travel_m': round(float(np.linalg.norm(
                   roots.max(0) - roots.min(0))), 2)}
        json.dump({'strike': sid, 'label': label, 'clip_hash': h,
                   'move': meta.get('move_name'), 'frames': clip_frames,
                   'contact': contact, 'bones': bones},
                  open(f'{OUT}/poses/{sid}.json', 'w'))
        json.dump(cam, open(f'{OUT}/camera/{sid}.json', 'w'), indent=1)
        top = sorted(max_ang.items(), key=lambda kv: -kv[1])[:5]
        print(f'{sid} {label}: {len(clip_frames)}f {len(bones)} bones | '
              f'root travel {cam["root_travel_m"]}m facing swing {cam["facing_swing_deg"]}deg | '
              f'max pose angles: {[(k, round(v)) for k, v in top]}')
    print('poses + camera data written.')


if __name__ == '__main__':
    main()
