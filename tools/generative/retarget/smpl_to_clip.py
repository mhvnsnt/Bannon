#!/usr/bin/env python3
"""smpl_to_clip.py — SMPL-format motion (.npz) into the Bannon clip-JSON format.

WHY THIS EXISTS: ingest_dataset.cjs registers a SMPL-format source (CombatMotion)
but has NO SMPL converter — its walker only picks up .bvh. And every modern
video-mocap system (WHAM, GVHMR, 4D-Humans/HMR2.0, MotionBERT, VIBE) plus the
big academic archives (AMASS, AIST++, KIT, BMLmovi, Eyes Japan) emit SMPL
parameters, not BVH. Without this bridge, that whole ecosystem is unreadable
to the pipeline. With it, any of those outputs becomes a playable Bannon clip
in one command.

WHAT IT READS (auto-detected):
  - AMASS-style .npz: poses (T,72) axis-angle + trans (T,3), optional betas
  - WHAM / GVHMR / 4D-Humans output .npz: joints (T,24,3) or (T,22,3) + transl
  - HumanML3D-style 22-joint arrays (same order as SMPL joints 0..21)

WHAT IT DOES: forward kinematics through the SMPL 24-joint tree using
built-in approximate rest offsets (plain anthropometry for a 1.70 m body —
this tool does NOT read any SMPL model file, so it never touches the
MPI-licensed body model itself), then maps the joints onto the engine's own
pose keys and normalises to the 1.70 m frame with the floor at y=0, exactly
like ingest_dataset.cjs does for BVH.

LICENCE: the tool is original code (ours). The MOTION it converts carries its
own licence, and most SMPL motion is research-only — AMASS, WHAM/GVHMR/4DHumans
outputs and the KIT/BMLmovi/EyesJapan sets are all non-commercial. The output
clip is stamped with --source and --licence so the licence rides with the
data; --ship-safe refuses to write unless the licence you pass is one of the
known shippable ones (CC BY 4.0 / CC BY 3.0 / CC0 / free-for-all-uses).
AIST++ annotations are the one SMPL source that IS shippable (CC BY 4.0).

USAGE
  python3 tools/generative/retarget/smpl_to_clip.py --npz motion.npz --out clip.json \\
      --source aistpp --licence "CC BY 4.0"
  python3 tools/generative/retarget/smpl_to_clip.py --npz motion.npz --out clip.json \\
      --source amass --licence "research only" --ship-safe    # refuses: not shippable
  python3 tools/generative/retarget/smpl_to_clip.py --synthetic-test

WIRING: ingest_dataset.cjs --name <smpl source> shells out to this for every
.npz it finds (see its SOURCES table). Output lands in assets/moves/datasets/
next to the BVH conversions, with the licence in _manifest.json.
"""
import argparse
import json
import math
import os
import sys

import numpy as np

# SMPL 24-joint tree (published kinematic tree, Loper et al. 2015).
# Index: 0 pelvis, 1 L_hip, 2 R_hip, 3 spine1, 4 L_knee, 5 R_knee, 6 spine2,
# 7 L_ankle, 8 R_ankle, 9 spine3, 10 L_foot, 11 R_foot, 12 neck, 13 L_collar,
# 14 R_collar, 15 head, 16 L_shoulder, 17 R_shoulder, 18 L_elbow, 19 R_elbow,
# 20 L_wrist, 21 R_wrist, 22 L_hand, 23 R_hand.
SMPL_PARENTS = [-1, 0, 0, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 9, 9, 12, 13, 14, 16, 17, 18, 19, 20, 21]
# Rest offsets in metres — plain human proportions for a 1.70 m body, our own
# numbers, NOT the SMPL template mesh values (those live in the MPI model file).
SMPL_OFFSETS = np.array([
    [0.00, 0.00, 0.00],    # 0 pelvis (root; trans applies here)
    [-0.09, -0.04, 0.00],  # 1 L_hip
    [0.09, -0.04, 0.00],   # 2 R_hip
    [0.00, 0.09, 0.00],    # 3 spine1
    [0.00, -0.42, 0.00],   # 4 L_knee
    [0.00, -0.42, 0.00],   # 5 R_knee
    [0.00, 0.11, 0.00],    # 6 spine2
    [0.00, -0.42, 0.00],   # 7 L_ankle
    [0.00, -0.42, 0.00],   # 8 R_ankle
    [0.00, 0.11, 0.00],    # 9 spine3
    [0.00, -0.07, 0.10],   # 10 L_foot
    [0.00, -0.07, 0.10],   # 11 R_foot
    [0.00, 0.12, 0.00],    # 12 neck
    [-0.06, 0.10, 0.00],   # 13 L_collar
    [0.06, 0.10, 0.00],    # 14 R_collar
    [0.00, 0.12, 0.00],    # 15 head
    [-0.13, 0.00, 0.00],   # 16 L_shoulder
    [0.13, 0.00, 0.00],    # 17 R_shoulder
    [-0.28, -0.05, 0.00],  # 18 L_elbow
    [0.28, -0.05, 0.00],   # 19 R_elbow
    [-0.26, -0.02, 0.00],  # 20 L_wrist
    [0.26, -0.02, 0.00],   # 21 R_wrist
    [-0.08, 0.00, 0.00],   # 22 L_hand
    [0.08, 0.00, 0.00],    # 23 R_hand
], dtype=float)

# SMPL joint index -> engine pose key (video_to_clip.py / ingest_dataset.cjs names)
SMPL_TO_BANNON = {0: 'pelvis', 1: 'hipL', 2: 'hipR', 3: 'spineLow', 4: 'knL',
                  5: 'knR', 6: 'spineMid', 7: 'ftL', 8: 'ftR', 9: 'chest',
                  12: 'neck', 13: 'clavL', 14: 'clavR', 15: 'head',
                  16: 'shL', 17: 'shR', 18: 'elL', 19: 'elR', 20: 'haL', 21: 'haR'}

SHIP_SAFE = ('CC BY 4.0', 'CC BY 3.0', 'CC0', 'CC BY', 'free for all uses')


def _rodrigues(aa):
    """(..., 3) axis-angle -> (..., 3, 3) rotation matrices."""
    aa = np.asarray(aa, dtype=float)
    theta = np.linalg.norm(aa, axis=-1, keepdims=True)
    k = np.zeros_like(aa)
    nz = theta[..., 0] > 1e-8
    k[nz] = aa[nz] / theta[nz]
    kx, ky, kz = k[..., 0], k[..., 1], k[..., 2]
    z = np.zeros_like(kx)
    K = np.stack([np.stack([z, -kz, ky], -1), np.stack([kz, z, -kx], -1),
                  np.stack([-ky, kx, z], -1)], -2)
    I = np.eye(3)
    s = np.sin(theta)[..., None]
    c = np.cos(theta)[..., None]
    return I + s * K + (1 - c) * (K @ K)


def fk(poses, trans):
    """poses (T,72) axis-angle, trans (T,3) -> joint positions (T,24,3)."""
    T = poses.shape[0]
    R = _rodrigues(poses.reshape(T, 24, 3))
    pos = np.zeros((T, 24, 3))
    rot = np.zeros((T, 24, 3, 3))
    for j in range(24):
        p = SMPL_PARENTS[j]
        if p < 0:
            rot[:, j] = R[:, j]
            pos[:, j] = trans
        else:
            rot[:, j] = rot[:, p] @ R[:, j]
            pos[:, j] = pos[:, p] + (rot[:, p] @ SMPL_OFFSETS[j][:, None])[:, :, 0]
    return pos


def load_npz(path):
    """Return (joint_positions (T,24,3), fps guess, kind)."""
    d = np.load(path)
    keys = set(d.files)
    if 'joints' in keys:
        j = np.asarray(d['joints'], dtype=float)
        if j.ndim == 3 and j.shape[1] in (22, 24):
            out = np.zeros((j.shape[0], 24, 3))
            out[:, :j.shape[1]] = j
            if j.shape[1] == 22:  # hands = wrists
                out[:, 22] = j[:, 20]
                out[:, 23] = j[:, 21]
            return out, 30.0, 'joints'
        raise ValueError('joints array has unexpected shape %s' % (j.shape,))
    if 'poses' in keys:
        poses = np.asarray(d['poses'], dtype=float)
        if poses.ndim == 2 and poses.shape[1] == 72:
            trans = (np.asarray(d['trans'], dtype=float) if 'trans' in keys
                     else np.asarray(d['transl'], dtype=float) if 'transl' in keys
                     else np.zeros((poses.shape[0], 3)))
            return fk(poses, trans), 30.0, 'poses'
        raise ValueError('poses array has unexpected shape %s' % (poses.shape,))
    raise ValueError('no poses/joints array in %s (keys: %s)' % (path, sorted(keys)))


def to_clip(joints, fps=30.0, max_keys=28, source='smpl', licence='unknown'):
    """Joint positions (T,24,3) -> engine clip-JSON, ingest_dataset format:
    metres, 1.70 m frame, floor at y=0, resampled to max_keys."""
    T = joints.shape[0]
    # scale by the skeleton's own height so any unit system lands at our scale
    p0 = joints[0]
    span = float(np.max(p0[:, 1]) - np.min(p0[:, 1]))
    scale = 1.70 / max(span, 1e-6)
    frames = []
    for f in range(T):
        o = {}
        for idx, name in SMPL_TO_BANNON.items():
            q = joints[f, idx] * scale
            o[name] = [round(float(q[0]), 4), round(float(q[1]), 4), round(float(q[2]), 4)]
        frames.append(o)
    # floor at y=0: lowest foot height over the whole clip
    min_y = min(min(fr['ftL'][1], fr['ftR'][1]) for fr in frames)
    for fr in frames:
        for name in fr:
            fr[name][1] = round(fr[name][1] - min_y, 4)
    dur = T / fps
    step = max(1, math.ceil(T / max_keys))
    keys = []
    for f in range(0, T, step):
        keys.append({'t': round(f / max(1, T - 1) * dur, 4), 'pose': frames[f]})
    if keys and keys[-1]['t'] < dur:
        keys.append({'t': round(dur, 4), 'pose': frames[-1]})
    return {'keys': keys, 'dur': round(dur, 4), 'joints': len(SMPL_TO_BANNON),
            'src': source, 'fps': fps, 'licence': licence,
            'shipSafe': any(s in licence for s in SHIP_SAFE)}


def convert(npz_path, out_path, source='smpl', licence='unknown', max_keys=28,
            ship_safe=False):
    if ship_safe and not any(s in licence for s in SHIP_SAFE):
        raise SystemExit('REFUSED: licence "%s" is not shippable (--ship-safe). '
                         'Convert without the flag for a dev-only clip.' % licence)
    joints, fps, kind = load_npz(npz_path)
    clip = to_clip(joints, fps=fps, max_keys=max_keys, source=source, licence=licence)
    with open(out_path, 'w') as fh:
        json.dump(clip, fh)
    print('%s (%s, %d frames) -> %s: %d keys, %.2fs, %d joints, licence "%s"%s'
          % (os.path.basename(npz_path), kind, joints.shape[0], out_path,
             len(clip['keys']), clip['dur'], clip['joints'], licence,
             ' SHIP-SAFE' if clip['shipSafe'] else ' DEV-ONLY'))
    return clip


def synthetic_test(outdir=None):
    """A synthetic AMASS-style .npz: a standing figure whose left knee bends
    and straightens (a squat-ish leg swing) while the root stays put."""
    import tempfile
    T = 60
    poses = np.zeros((T, 72))
    for t in range(T):
        swing = math.sin(t / T * math.pi * 2) * 0.9
        poses[t, 1 * 3 + 0] = swing * 0.5   # L_hip flex
        poses[t, 4 * 3 + 0] = -swing        # L_knee bend
        poses[t, 7 * 3 + 0] = swing * 0.5   # L_ankle
        poses[t, 16 * 3 + 2] = swing * 0.3  # L_shoulder raise
    trans = np.zeros((T, 3))
    trans[:, 1] = 0.95
    d = outdir or tempfile.mkdtemp(prefix='smpl_test_')
    os.makedirs(d, exist_ok=True)
    npz = os.path.join(d, 'synth_smpl.npz')
    np.savez(npz, poses=poses, trans=trans, betas=np.zeros(10))
    out = os.path.join(d, 'synth_smpl_clip.json')
    clip = convert(npz, out, source='synthetic-test', licence='ours (synthetic)')
    # the knee must actually move: foot height range well above zero
    fty = [k['pose']['ftL'][1] for k in clip['keys']]
    assert max(fty) - min(fty) > 0.05, 'synthetic leg swing did not move the foot'
    assert len(clip['keys']) <= 28 and len(clip['keys']) >= 10
    assert clip['joints'] == 20  # len(SMPL_TO_BANNON)
    print('PASS smpl_to_clip synthetic test (%s)' % d)
    return 0


def main():
    ap = argparse.ArgumentParser(description='SMPL .npz motion -> Bannon clip-JSON.')
    ap.add_argument('--npz', help='input .npz (AMASS poses/trans or joints)')
    ap.add_argument('--out', help='output clip JSON')
    ap.add_argument('--source', default='smpl')
    ap.add_argument('--licence', default='unknown',
                    help='licence of the MOTION (stamped on the clip)')
    ap.add_argument('--keys', type=int, default=28)
    ap.add_argument('--ship-safe', action='store_true',
                    help='refuse unless --licence is a known shippable one')
    ap.add_argument('--synthetic-test', action='store_true')
    ap.add_argument('--test-out', default=None)
    args = ap.parse_args()
    if args.synthetic_test:
        return synthetic_test(args.test_out)
    if not args.npz or not args.out:
        ap.error('--npz and --out are required (or --synthetic-test)')
    convert(args.npz, args.out, source=args.source, licence=args.licence,
            max_keys=args.keys, ship_safe=args.ship_safe)
    return 0


if __name__ == '__main__':
    sys.exit(main())
