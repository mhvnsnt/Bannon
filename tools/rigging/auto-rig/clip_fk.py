#!/usr/bin/env python3
"""clip_fk.py — 2K26 AnimIT clip FK + retarget math for the Sting STRIKE SHOWCASE.

Verified facts (2026-11-21, measured, not assumed):
- Clip bone hashes are FNV-1a 64 of the bone name (72/73 matched in the chop
  clip; the 1 unmatched hash per clip is an identity dummy track).
- skeleton_ref_26.json (166 joints) is a strict SUBSET of the universal 175:
  the 9 extra universal joints are the face rig (J_Eye_L/R, J_Jaw, J_Tongue1-4,
  J_lowerTeeth, J_upperTeeth) — no clip ever drives them.
- The fixed GLB's rest pose == the 2K26 rest conjugated by Mg = diag(1,-1,-1)
  with cm->m: rotation error 0.0000 deg, translation error 0.000 cm on all 166
  joints (measured against skeleton_ref_26.json). So:
    R_target_gltf = Mg @ R_clip_2k @ Mg^T   <=> quaternion (w,x,y,z) -> (w,x,-y,-z)
    t_target_gltf = Mg @ t_clip_2k * 0.01   <=> (x,y,z) -> (x,-y,-z) * 0.01
  NO extra flip applies on the clip side: the old "upside-down" defect was a
  bug in the OLD converter (XYZ Euler), not a property of the clip data.
- Clips drive 72 bones max (the full body chain incl. every finger, toe,
  clavicle, all 3 spine segments, wrists, ankles). The other 94 of the 166 are
  engine-driven helpers (H_* jiggle/RBF/twist/volume + finger/toe stubs) that
  never appear in any clip — they stay at rest, which is source-faithful, not
  bone limiting.
"""
import json
import math
import os

import numpy as np

_HERE = os.path.dirname(os.path.abspath(__file__))
# skeleton_ref_26.json ships next to this file in the repo.
REF26 = os.path.join(_HERE, 'skeleton_ref_26.json')
# AnimIT clip JSONs are NOT in the Bannon repo (69 MB / 99 files) — they
# live in the workspace staging / WWE-2k-repo. Point BANNON_CLIPS_DIR at
# a checkout, or pass explicit clip paths to load_clip().
REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(_HERE)))
CLIPS = os.environ.get(
    'BANNON_CLIPS_DIR',
    os.path.join(REPO_ROOT, 'assets', 'moves', '2k26', 'clips-animit') + os.sep)

MG = np.diag([1.0, -1.0, -1.0])  # 2K26 -> glTF basis change (180 deg about X)


def fnv(s):
    h = 0xcbf29ce484222325
    for c in s.encode():
        h = ((h ^ c) * 0x100000001b3) & 0xffffffffffffffff
    return h


def quat_mat(q):
    """[w,x,y,z] -> 3x3 rotation matrix."""
    w, x, y, z = q
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - w * z), 2 * (x * z + w * y)],
                     [2 * (x * y + w * z), 1 - 2 * (x * x + z * z), 2 * (y * z - w * x)],
                     [2 * (x * z - w * y), 2 * (y * z + w * x), 1 - 2 * (x * x + y * y)]])


def euler_zyx(a):
    x, y, z = a
    cx, sx, cy, sy, cz, sz = (math.cos(x), math.sin(x), math.cos(y),
                              math.sin(y), math.cos(z), math.sin(z))
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


class Rig26:
    """The 2K26 model skeleton (166 joints): rest local transforms, rest world."""

    def __init__(self, path=REF26):
        self.sk = json.load(open(path))
        self.names = {fnv(n): n for n in self.sk}
        self.rest_t = {n: np.array(b['transform'][:3], dtype=float) for n, b in self.sk.items()}
        self.rest_r = {n: euler_zyx(b['transform'][3:]) for n, b in self.sk.items()}
        self.parent = {n: b['parent'] for n, b in self.sk.items()}
        self.rest_world = {}
        for n in self.sk:
            self._rw(n)

    def _rw(self, n):
        if n not in self.rest_world:
            p = self.sk[n]['parent']
            pp, pr = self._rw(p) if p else (np.zeros(3), np.eye(3))
            self.rest_world[n] = (pp + pr @ self.rest_t[n], pr @ self.rest_r[n])
        return self.rest_world[n]


def load_clip(path, rig):
    """-> (frames, {bone_name: (t_offsets_cm [F,3], quats [F,4])}). t None entries
    carry forward the last value (masked-translation rule from k26.py)."""
    c = json.load(open(path))
    named = {}
    dummy = []
    for b in c['bones']:
        n = rig.names.get(int(b['hash'], 16))
        if n is None:
            dummy.append(b['hash'])
            continue
        t, last = [], None
        for v in b['t']:
            last = v if v is not None else last
            t.append(last)
        first = next((v for v in t if v is not None), [0.0, 0.0, 0.0])
        t = np.array([v if v is not None else first for v in t], dtype=float)
        q = np.array(b['q'], dtype=float)
        named[n] = (t, q)
    return c['frames'], named, dummy, c


def fk_frame(rig, named, f):
    """World (pos cm, rot 3x3) per joint at frame f, in 2K26 space."""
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

    for n in rig.sk:
        get(n)
    return W


def fk_all(rig, named, frames, joints):
    """World positions (cm) for `joints` at every frame -> {joint: [F,3] array}."""
    out = {j: np.zeros((frames, 3)) for j in joints}
    for f in range(frames):
        W = fk_frame(rig, named, f)
        for j in joints:
            out[j][f] = W[j][0]
    return out


def clip_to_gltf_pose(rig, named, f):
    """Per-bone target LOCAL rotation (glTF space, 3x3) + local translation offset
    (glTF space, metres) for frame f. Only bones the clip drives; everything else
    stays at rest. Returns {bone: (R_target_3x3, t_offset_m_3)}."""
    out = {}
    for n, (t, q) in named.items():
        R2 = quat_mat(q[f])
        Rg = MG @ R2 @ MG.T
        tg = MG @ t[f] * 0.01
        out[n] = (Rg, tg)
    return out
