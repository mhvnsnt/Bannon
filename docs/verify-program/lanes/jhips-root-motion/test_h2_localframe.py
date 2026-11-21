#!/usr/bin/env python3
"""Test H2: J_Hips Part B displacements are expressed in the HIPS-LOCAL
frame (rotating with the body), so world displacement = R_hips(t) @ d.
Compare integration modes:
  (c) identity (world frame) -- drifts
  (b) yaw-only rotation (Ch_rotation)
  (a) full hips world rotation from Part A (flip-resolved)
Ground truth: taunts (roar/wakeup) must end near origin; german P2
receiver must rise then fall to ~lying height and stay; german P1
attacker ends bridged.
"""
import sys, struct, json, math
import numpy as np
sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe')
sys.path.insert(0, '/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-k2/work')
from yanm_decode import load
from yanm_to_gltf import unwrap_keys
from analyze_h1 import hips_b, frames_of
from fk_extract import load_skeleton, anim_matrices, sample_track, REST, OFF

PAC = '/home/hatch/workspace/pac-toolchain/'
WORK = '/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-k2/work/'

def hips_rotations(path, flip, n_frames):
    """Per-frame hips world rotation matrices (n,3,3) from Part A."""
    clip = load(path)
    b = [x for x in clip.bones if x['bone_hash'] == 0xF91A7A26][0]
    keys = clip.track(b, 'part_a')
    if flip:
        keys = [(f, v0 - 128 if v0 >= 0 else v0 + 128, v1, v2)
                for (f, v0, v1, v2) in keys]
    keys = unwrap_keys(keys)
    vals = sample_track(keys, n_frames)
    Ranim = anim_matrices(vals)
    return REST['J_Hips'] @ Ranim

def ch_yaw_rotations(path, n_frames):
    """Per-frame yaw-only rotation from Ch_rotation Part A v0."""
    clip = load(path)
    b = [x for x in clip.bones if x['bone_hash'] == 0x0DAECC2E]
    if not b:
        return None
    keys = clip.track(b[0], 'part_a')
    if keys is None:
        return None
    keys = unwrap_keys(keys)
    vals = sample_track(keys, n_frames)
    u = math.radians(360.0 / 256.0)
    yaw = vals[:, 0] * u
    c, s = np.cos(yaw), np.sin(yaw)
    z, o = np.zeros_like(yaw), np.ones_like(yaw)
    # rotation about file Y axis (up is -Y, but yaw about Y either way)
    return np.stack([np.stack([c, z, s], -1), np.stack([z, o, z], -1),
                     np.stack([-s, z, c], -1)], -2)

def integrate(recs, key_frames, R):
    """Cumulative sum of rotated displacements. R: (n_frames,3,3) or None.
    Returns positions at keyframes (forward convention)."""
    d = recs[:, :3]
    if R is not None:
        Rf = R[key_frames]  # (nrec,3,3)
        d = np.einsum('nij,nj->ni', Rf, d)
    pos = np.vstack([np.zeros(3), np.cumsum(d[:-1], axis=0)])
    return pos

def report(name, rel, flip, scale):
    y, recs, _ = hips_b(PAC + rel)
    n = y.frame_count
    kf = frames_of(recs)
    kf = np.clip(kf, 0, n - 1)
    out = {}
    out['identity'] = integrate(recs, kf, None)
    Ry = ch_yaw_rotations(PAC + rel, n)
    if Ry is not None:
        out['yaw'] = integrate(recs, kf, Ry)
    Rh = hips_rotations(PAC + rel, flip, n)
    out['hips'] = integrate(recs, kf, Rh)
    print(f'=== {name} frames={n} flip={flip} scale={scale:.6f}')
    for mode, pos in out.items():
        p = pos * scale
        print(f'  {mode:8s} end=({p[-1,0]:7.1f},{p[-1,1]:7.1f},{p[-1,2]:7.1f}) '
              f'range=({p[:,0].max()-p[:,0].min():6.1f},{p[:,1].max()-p[:,1].min():6.1f},{p[:,2].max()-p[:,2].min():6.1f}) '
              f'|end|={np.linalg.norm(p[-1]):6.1f} cm')
    return out

if __name__ == '__main__':
    def trail_floats(path):
        y = load(path)
        off = 0x10
        for i in range(y.bone_count_field - 1):
            hlen = struct.unpack_from('>H', y.data, off + 2)[0]
            h = struct.unpack_from('>I', y.data, off + 4)[0]
            if h == 0xF91A7A26:
                t = y.data[off + 0x18:off + hlen]
                return struct.unpack('>4f', t[:16]) if len(t) >= 16 else None
            off += hlen
        return None

    cases = [
        ('roar', 'unpack-moves/ingame/motion/body/37_mpc/6AAFD9B677C64E52/91A0/00000000.yanm', 'crowd_roar', 'attacker'),
        ('wakeup', 'unpack-moves/ingame/motion/body/16_mpc/66BB18C13362B108/3E85/00000000.yanm', 'rise_and_shine', 'attacker'),
        ('german_P1', 'unpack-moves/ingame/motion/body/51_mpc/0C324C622A061EB5/C779/00000000.yanm', 'german_suplex', 'attacker'),
        ('german_P2', 'unpack-moves/ingame/motion/body/51_mpc/0C324C622A061EB5/C779/00000001.yanm', 'german_suplex', 'receiver'),
    ]
    for name, rel, mid, role in cases:
        fk = json.load(open(WORK + f'fk/{mid}.json'))
        flip = fk['performers'][role]['hips_root_frame_flip_applied']
        tf = trail_floats(PAC + rel)
        report(name, rel, flip, tf[0])
