#!/usr/bin/env python3
"""Western-heart Tekken animation -> Bannon retarget converter.

Turns a western-heart Tekken clip (T3 wh-anim-pack/1 rows baked onto the
Pantera leoman rig, T7 wh-t7-moves/1 clips, or a wh-anim/1 file -- which
covers the MADE Pantera adaptations too) into a Bannon clip JSON
({dur, keys:[{t, pose:{joint:[x,y,z]}}]}) whose poses drive Bannon's
Rapier ragdoll through the existing clip pipeline (studioApplyClipPose
-> Spring3 targets -> stepAR motors). The clip sets POSITION targets;
the physics decides what actually happens.

Design (same philosophy as tools/aki/aki_to_bannon.py, fuller data):
  * DIRECTION retarget. The source gives full per-bone local quaternions
    (xyzw) + a root-translation track, on a rig whose rest pose is a
    T-pose with identity rest rotations (wh-anim-skel/1). We FK the
    source rig to world positions, take the DIRECTION of each bone
    segment, and re-run FK on Bannon's REST skeleton with Bannon bone
    lengths along those directions. Rotations transfer; proportions
    come from Bannon. This is robust to the rest-pose difference
    (T-pose vs Bannon's fighting stance) because directions, not
    rotations, cross the gap.
  * Root: pelvis height from the root track (delta from the source
    root's rest height, added to Bannon's pelvis rest 0.90 m). Root
    horizontal travel is DROPPED in v1 -- in Bannon the fighter root
    moves by locomotion + physics, not by the clip (same rule as AKI).
  * Coordinates: source is glTF space (faces +Z, character left = +X,
    meters). Bannon local is forward +X, up +Y, left +Z. So a source
    vector (x, y, z) becomes Bannon (z, y, x). Left/right mapping is
    identity by construction (source Left -> Bannon L/+Z) -- and unlike
    AKI this IS verifiable: Tekken commands are labeled by limb
    (1 = left punch, 2 = right punch, 3 = left kick, 4 = right kick),
    so gate T5 checks a left punch moves the LEFT hand forward.
  * Root yaw is NOT removed: bone directions are world-space, so a
    spinning move's targets sweep around in Bannon space exactly as
    the AKI converter's pelvis-yaw hinge does for the heel kick.

Inputs:
  * wh-anim-pack/1 (T3): rows.pack.json -- rows keyed by T3 row number,
    each with base64 int16 q [n][bones][4] (quaternion * 32767, xyzw,
    frame-major) + rx/ry/rz base64 int16 [n] root translation in mm.
    See western-heart tools/anim/t3_row_bake.py for the format's own
    documentation. Skeleton: the pack's sibling skeleton.json.
  * wh-anim/1 (T3 per-state files, T7 stance, MADE files): float
    rot_xyzw {bone: [[x,y,z,w], ...]} + root_t [[x,y,z], ...] in m.
  * wh-t7-moves/1 (T7): moves.pack.json -- moves keyed by input with a
    `clip` name; clip data embedded under `clips` as wh-anim/1.
    Skeleton: the T7 skeleton.json (21 joints, root = Hips).

Segment map (source segment -> Bannon segment). Where Bannon splits a
source segment (spine: 2 source segments -> 3 Bannon), the source
direction is shared across the Bannon sub-segments. Where the source
segment is degenerate at rest (T7 Hips->Spine has zero length -- Hips
and Spine share a rest position), the next non-degenerate segment down
the chain is used instead.
  Hips->Spine        pelvis->spineLow, spineLow->spineMid
  Spine->Chest       spineMid->chest
  Chest->Neck        chest->neck
  Neck->Head         neck->head
  Chest->LeftArm     chest->shL        Chest->RightArm     chest->shR
  LeftArm->LeftForeArm  shL->elL       RightArm->RightForeArm shR->elR
  LeftForeArm->LeftHand elL->haL       RightForeArm->RightHand elR->haR
  Hips->LeftUpLeg    pelvis->hipL      Hips->RightUpLeg    pelvis->hipR
  LeftUpLeg->LeftLeg hipL->knL        RightUpLeg->RightLeg hipR->knR
  LeftLeg->LeftFoot  knL->ftL          RightLeg->RightFoot  knR->ftR
  (ftL is the ankle's floor projection in Bannon REST, not the toe --
  so the knee->ankle direction is used, not knee->toe.)

MADE clips (Pantera's Battle Itself / Honest Hold / Tail-Tip Lunge)
are ADAPTATIONS of decoded T3 clips, not decoded motion. They convert
through the same path, but the clip metadata records source MADE and
the moveset registry labels them MADE -- never described as decoded
(see western-heart game/assets/anim/made/pantera/README-MADE.md).

Usage:
  python3 whanim_to_bannon.py --pack <rows.pack.json> --skel <skeleton.json>
      --row 110 [--out OUT.json] [--name NAME]
      convert one T3 pack row
  python3 whanim_to_bannon.py --anim <clip.json> --skel <skeleton.json>
      [--out OUT.json] [--name NAME]
      convert one wh-anim/1 file (T3 state clip / T7 stance / MADE)
  python3 whanim_to_bannon.py --t7pack <moves.pack.json> --skel <skeleton.json>
      --clip kgkb_s3_lp00 [--out OUT.json]
      convert one T7 clip by name
  python3 whanim_to_bannon.py --batch-t3 <rows.pack.json> --skel <skeleton.json>
      --rows 35,45,99 [--outdir DIR]
      convert a list of T3 rows (names T3_KING_R<row>)
  python3 whanim_to_bannon.py --batch-t7 <moves.pack.json> --skel <skeleton.json>
      [--outdir DIR]
      convert every T7 clip in the pack (names T7_KING_<clip>)
  python3 whanim_to_bannon.py --verify --pack <rows.pack.json>
      --skel <skeleton.json> --t7pack <moves.pack.json> --t7skel <skel.json>
      run gates T1-T5
  python3 whanim_to_bannon.py --render ... (same selectors as convert)
      stick-figure render of key frames for eyeballing
"""
import argparse, base64, json, math, os, sys
import numpy as np

# ------------------------------------------------------------- Bannon side
# REST copied from BANNON_v150.html (const REST, ~line 2811 on
# muse/web-upgrade @4404c360). Forward is +X, up is +Y, +Z is LEFT.
# (Same table as tools/aki/aki_to_bannon.py -- the engine is the source
# of truth for both; keep the two copies in sync.)
REST = {
    'pelvis':   [0,    0.90, 0],
    'spineLow': [0,    1.05, 0],
    'spineMid': [0.04, 1.22, 0],
    'chest':    [0,    1.30, 0],
    'neck':     [0.01, 1.49, 0],
    'head':     [0,    1.67, 0],
    'clavL':    [0.02, 1.33, 0.13],  'clavR':    [0.02, 1.33,-0.13],
    'scapL':    [-0.04,1.28, 0.22],  'scapR':    [-0.04,1.28,-0.22],
    'shL': [0.04, 1.36, 0.22],  'shR': [0.04, 1.36,-0.22],
    'elL': [0.14, 1.024, 0.232], 'elR': [0.14, 0.968,-0.232],
    'faTwL': [0.224, 0.87, 0.204], 'faTwR': [0.224, 0.842,-0.204],
    'wrL': [0.28, 0.758, 0.162], 'wrR': [0.28, 0.758,-0.162],
    'haL': [0.308, 0.688, 0.148], 'haR': [0.308, 0.688,-0.148],
    'hipL': [0, 0.885, 0.175], 'hipR': [0, 0.885,-0.175],
    'knL': [0.04, 0.46, 0.16], 'knR': [0.04, 0.46,-0.16],
    'ankL': [0.06, 0.12, 0.17], 'ankR': [0.06, 0.12,-0.17],
    'ftL': [0.06, 0.05, 0.17], 'ftR': [0.06, 0.05,-0.17],
}
POSE_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
               'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
               'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR']
BONES = [
    ('pelvis','spineLow'),('spineLow','spineMid'),('spineMid','chest'),
    ('chest','neck'),('neck','head'),
    ('chest','shL'),('chest','shR'),('shL','elL'),('shR','elR'),
    ('elL','haL'),('elR','haR'),
    ('pelvis','hipL'),('pelvis','hipR'),('hipL','knL'),('hipR','knR'),
    ('knL','ftL'),('knR','ftR'),
]
# Bannon segment lengths, computed from REST (not literals).
SEG_LEN = {b: float(np.linalg.norm(np.array(REST[b[1]]) - np.array(REST[b[0]])))
           for b in BONES}
# Source segment -> Bannon segments. Order matters: parents first.
SEG_MAP = [
    (('Hips', 'Spine'),       [('pelvis', 'spineLow'), ('spineLow', 'spineMid')]),
    (('Spine', 'Chest'),      [('spineMid', 'chest')]),
    (('Chest', 'Neck'),       [('chest', 'neck')]),
    (('Neck', 'Head'),        [('neck', 'head')]),
    (('Chest', 'LeftArm'),    [('chest', 'shL')]),
    (('Chest', 'RightArm'),   [('chest', 'shR')]),
    (('LeftArm', 'LeftForeArm'),  [('shL', 'elL')]),
    (('RightArm', 'RightForeArm'), [('shR', 'elR')]),
    (('LeftForeArm', 'LeftHand'),  [('elL', 'haL')]),
    (('RightForeArm', 'RightHand'), [('elR', 'haR')]),
    (('Hips', 'LeftUpLeg'),   [('pelvis', 'hipL')]),
    (('Hips', 'RightUpLeg'),  [('pelvis', 'hipR')]),
    (('LeftUpLeg', 'LeftLeg'),  [('hipL', 'knL')]),
    (('RightUpLeg', 'RightLeg'), [('hipR', 'knR')]),
    (('LeftLeg', 'LeftFoot'),   [('knL', 'ftL')]),
    (('RightLeg', 'RightFoot'), [('knR', 'ftR')]),
]


# ------------------------------------------------------------------ quats
def quat_mul(a, b):
    """Hamilton product a*b for xyzw quaternions (numpy arrays)."""
    ax, ay, az, aw = a[..., 0], a[..., 1], a[..., 2], a[..., 3]
    bx, by, bz, bw = b[..., 0], b[..., 1], b[..., 2], b[..., 3]
    return np.stack([
        aw * bx + ax * bw + ay * bz - az * by,
        aw * by - ax * bz + ay * bw + az * bx,
        aw * bz + ax * by - ay * bx + az * bw,
        aw * bw - ax * bx - ay * by - az * bz], axis=-1)


def quat_rot(q, v):
    """Rotate vector(s) v by unit quaternion(s) q (xyzw)."""
    qv = q[..., :3]
    t = 2.0 * np.cross(qv, v)
    return v + q[..., 3:4] * t + np.cross(qv, t)


def quat_norm(q):
    n = np.linalg.norm(q, axis=-1, keepdims=True)
    return q / np.where(n > 1e-9, n, 1.0)


def slerp_mid(q0, q1):
    """Midpoint (t=0.5) slerp between unit quaternions q0, q1 (xyzw),
    shortest-path (sign-flip on negative dot). Works on [..., 4] arrays.

    Computed via the delta quaternion's axis-angle, NOT the classic
    sin-weighted formula: at near-180-degree jumps (T3 limb whips up
    to 179 deg between stride-2 samples) sin(theta) ~ 0.017 amplifies
    the int16 quantization noise ~57x and the midpoint lands off the
    true swing path, manufacturing an out-and-back spike (row 257
    LeftArm, measured 2026-11-19). The delta's axis stays
    well-conditioned at any angle (at 179 deg, |delta.xyz| ~ 1), so
    the midpoint is the arm halfway through its whip, on the true
    rotation axis."""
    dot = np.sum(q0 * q1, axis=-1, keepdims=True)
    q1 = np.where(dot < 0, -q1, q1)
    dot = np.abs(dot)
    # Near-identical quats: plain lerp + normalize (axis undefined).
    close = dot > 0.9995
    lin = quat_norm(q0 + q1)
    # delta = q1 * conj(q0): the rotation taking q0 to q1.
    qc = q0 * np.array([-1.0, -1.0, -1.0, 1.0])
    delta = quat_mul(q1, qc)
    half_ang = np.arccos(np.clip(delta[..., 3:4], -1.0, 1.0))  # theta/2
    axis = delta[..., :3]
    n = np.linalg.norm(axis, axis=-1, keepdims=True)
    axis = axis / np.where(n > 1e-9, n, 1.0)
    # Half the delta rotation: axis-angle (axis, half_ang/2).
    hd = np.concatenate([axis * np.sin(half_ang / 2.0),
                         np.cos(half_ang / 2.0)], axis=-1)
    sph = quat_norm(quat_mul(hd, q0))
    return np.where(close, lin, sph)


def upsample_60(q, root_t, fps):
    """Reconstruct the 60fps stream from a stride-2 30fps sample.

    The T3 pack (and the T3 wh-anim/1 state files) were baked with
    sample_clip(step=2) -- every 2nd frame of the 60fps T3 stream, so
    fps 30 is a SAMPLING, not the native rate (western-heart
    lab/tools/t3_motion_bake.py: fps = 60/step). A fighting-game hit
    extends over ~2 stream frames; at stride 2 that aliases into a
    single 0.9 m key-to-key jump (measured: row 203 RightHand 0.901 m,
    LeftFoot 0.797 m -- the jumps are in the SOURCE quaternions, up to
    124 deg/frame, not an FK artifact). Slerp midpoints reconstruct
    the missing odd frames: the hit peak is preserved, the steps halve,
    and the physics motors chase smoother targets. 60fps sources pass
    through untouched. Returns (q, root_t, fps, did_upsample).
    """
    if abs(fps - 30.0) > 1e-6 or q.shape[0] < 2:
        return q, root_t, fps, False
    mid_q = slerp_mid(q[:-1], q[1:])
    mid_r = (root_t[:-1] + root_t[1:]) / 2.0
    n = q.shape[0]
    q2 = np.empty((2 * n - 1,) + q.shape[1:])
    r2 = np.empty((2 * n - 1, 3))
    q2[0::2], q2[1::2] = q, mid_q
    r2[0::2], r2[1::2] = root_t, mid_r
    return quat_norm(q2), r2, 60.0, True


# -------------------------------------------------------------- skeletons
class Skeleton:
    """A wh-anim-skel/1 rig: joint order, parents, rest positions."""

    def __init__(self, path):
        d = json.load(open(path))
        assert d.get('format') == 'wh-anim-skel/1', f'{path}: not wh-anim-skel/1'
        self.name = os.path.basename(path)
        self.root = d['root']
        self.joints = [j['name'] for j in d['joints']]
        self.index = {n: i for i, n in enumerate(self.joints)}
        self.parent = {j['name']: j['parent'] for j in d['joints']}
        self.rest = {j['name']: np.array(j['rest'], float) for j in d['joints']}
        self.root_rest_y = float(self.rest[self.root][1])
        # parents-before-children order (the file already lists them so,
        # but verify rather than assume)
        order = []
        seen = set()
        def visit(n):
            if n in seen:
                return
            p = self.parent[n]
            if p is not None:
                visit(p)
            seen.add(n)
            order.append(n)
        for n in self.joints:
            visit(n)
        self.order = order
        # degenerate segments at rest (length < 1 cm): T7 Hips->Spine.
        self.degenerate = set()
        for a, b in [(s[0], s[1]) for s, _ in SEG_MAP]:
            if a in self.rest and b in self.rest:
                if np.linalg.norm(self.rest[b] - self.rest[a]) < 0.01:
                    self.degenerate.add((a, b))


# ------------------------------------------------------------- clip loads
def b64_i16(s):
    return np.frombuffer(base64.b64decode(s), dtype='<i2')


def load_pack_row(pack_path, row):
    """One row of a wh-anim-pack/1 file -> (quats [n][bones][4] xyzw
    float, root_t [n][3] m, fps, row_meta)."""
    d = json.load(open(pack_path))
    assert d.get('format') == 'wh-anim-pack/1', f'{pack_path}: not wh-anim-pack/1'
    r = d['rows'][str(row)]
    n, bones = r['n'], d['bones']
    q = b64_i16(r['q']).astype(float).reshape(n, len(bones), 4) / 32767.0
    q = quat_norm(q)
    root_t = np.stack([b64_i16(r['rx']).astype(float),
                       b64_i16(r['ry']).astype(float),
                       b64_i16(r['rz']).astype(float)], axis=1) / 1000.0
    fps = float(d['fps'])
    q, root_t, fps, up = upsample_60(q, root_t, fps)
    r = dict(r)
    r['_upsampled_60'] = up
    return q, root_t, fps, bones, r


def load_wh_anim(path):
    """A wh-anim/1 file (or an embedded T7 clip dict) -> (quats, root_t,
    fps, bones, meta). Accepts a path or an already-loaded dict."""
    d = json.load(open(path)) if isinstance(path, str) else path
    assert d.get('format') == 'wh-anim/1', 'not wh-anim/1'
    bones = d['bones']
    rots = d['rot_xyzw']
    n = len(rots[bones[0]])
    q = np.stack([np.array([rots[b][f] for b in bones], float)
                  for f in range(n)])
    q = quat_norm(q)
    root_t = np.array(d['root_t'], float)
    fps = float(d['fps'])
    q, root_t, fps, up = upsample_60(q, root_t, fps)
    d = dict(d)
    d['_upsampled_60'] = up
    return q, root_t, fps, bones, d


MOVES_PACK_FORMATS = ('wh-t7-moves/1', 'wh-dw-moves/1')


def load_moves_pack_clip(pack_path, clip_name):
    """One embedded wh-anim/1 clip from a wh-t7-moves/1 or wh-dw-moves/1
    pack. Returns (q, root_t, fps, bones, meta, pack_meta)."""
    d = json.load(open(pack_path))
    assert d.get('format') in MOVES_PACK_FORMATS, \
        f'{pack_path}: not a moves pack ({d.get("format")})'
    c = d['clips'][clip_name]
    q, root_t, fps, bones, meta = load_wh_anim(c)
    return q, root_t, fps, bones, meta, d


def load_t7_clip(pack_path, clip_name):
    q, root_t, fps, bones, meta, _ = load_moves_pack_clip(pack_path, clip_name)
    return q, root_t, fps, bones, meta


# --------------------------------------------------------------------- FK
def fk_source(skel, q, root_t):
    """Full FK on the source rig -> world positions [n][bones][3] (glTF
    space). q is [n][bones][4] local xyzw, root_t [n][3] is the ROOT
    joint's world position. Rest rotations are identity (skeleton note),
    so world_rot[bone] = world_rot[parent] * local_q[bone]."""
    n = q.shape[0]
    nb = len(skel.joints)
    assert q.shape[1] == nb, f'clip has {q.shape[1]} bones, skeleton {nb}'
    wrot = np.zeros((n, nb, 4))
    wpos = np.zeros((n, nb, 3))
    for name in skel.order:
        i = skel.index[name]
        p = skel.parent[name]
        if p is None:
            wrot[:, i, :] = q[:, i, :]
            wpos[:, i, :] = root_t
        else:
            j = skel.index[p]
            wrot[:, i, :] = quat_norm(quat_mul(wrot[:, j, :], q[:, i, :]))
            off = skel.rest[name] - skel.rest[p]
            wpos[:, i, :] = wpos[:, j, :] + quat_rot(wrot[:, j, :], off)
    return wpos


def gltf_to_bannon(v):
    """glTF vector (x, y, z) -> Bannon local (z, y, x): glTF +Z (forward)
    becomes Bannon +X, glTF +X (left) becomes Bannon +Z, up stays up."""
    return np.stack([v[..., 2], v[..., 1], v[..., 0]], axis=-1)


def retarget_frame(skel, wpos_f, root_y_f):
    """One frame of source world positions -> Bannon joint positions."""
    def sdir(a, b):
        """Unit direction a->b in Bannon space (from source world pos)."""
        d = wpos_f[skel.index[b]] - wpos_f[skel.index[a]]
        n = np.linalg.norm(d)
        if n < 1e-9:
            return None
        return gltf_to_bannon(d / n)
    pts = {}
    # Pelvis: root height delta from source rest, on Bannon's 0.90 m.
    # Root x/z dropped (v1) -- locomotion + physics own the root.
    pts['pelvis'] = np.array([0.0, REST['pelvis'][1] + (root_y_f - skel.root_rest_y), 0.0])
    # Spine direction fallback: if Hips->Spine is degenerate at rest
    # (T7), use Spine->Chest for the whole lower spine.
    spine_dir = sdir('Hips', 'Spine')
    if ('Hips', 'Spine') in skel.degenerate or spine_dir is None:
        spine_dir = sdir('Spine', 'Chest')
    seg_dir = {('Hips', 'Spine'): spine_dir}
    for (a, b), targets in SEG_MAP:
        d = seg_dir.get((a, b))
        if d is None:
            d = sdir(a, b)
        if d is None:
            # Zero-length segment this frame: fall back to the REST
            # direction of the Bannon segment (holds the pose still
            # rather than producing NaN).
            for (u, v) in targets:
                pts[v] = pts[u] + (np.array(REST[v]) - np.array(REST[u]))
            continue
        for (u, v) in targets:
            pts[v] = pts[u] + d * SEG_LEN[(u, v)]
    return {j: pts[j] for j in POSE_JOINTS}


def retarget_clip(skel, q, root_t):
    wpos = fk_source(skel, q, root_t)
    frames = []
    for f in range(q.shape[0]):
        frames.append(retarget_frame(skel, wpos[f], root_t[f][1]))
    return frames


def author_clip(frames, name, fps, meta):
    """Frames -> Bannon clip JSON (same schema as assets/moves/clips/*)."""
    keys = []
    for i, fr in enumerate(frames):
        pose = {j: [round(float(x), 4) for x in fr[j]] for j in POSE_JOINTS}
        keys.append({'t': round(i / fps, 4), 'pose': pose})
    m = {'fps': fps, 'converter': 'tools/tekken/whanim_to_bannon.py v1 '
          '(direction retarget: source FK -> bone directions -> Bannon FK)',
         'root': 'root-y pelvis height (delta from source rest); root x/z dropped (v1)'}
    m.update(meta)
    return {'dur': round(len(frames) / fps, 4), 'keys': keys, '_tekken': m}


# ------------------------------------------- engine re-impl (T4, = AKI G4)
def sample_pose_py(clip_json, t):
    """Faithful re-implementation of BANNON_v150.html samplePose()."""
    ks = clip_json['keys']
    if len(ks) == 1 or t <= ks[0]['t']:
        return ks[0]['pose']
    last = ks[-1]
    if t >= last['t']:
        return last['pose']
    i = 0
    while i < len(ks) - 1 and ks[i + 1]['t'] < t:
        i += 1
    a, b = ks[i], ks[i + 1]
    span = (b['t'] - a['t']) or 1e-6
    f = (t - a['t']) / span
    f = f * f * (3 - 2 * f)
    out = {}
    for j, pa in a['pose'].items():
        pb = b['pose'].get(j, pa)
        out[j] = [pa[k] + (pb[k] - pa[k]) * f for k in range(3)]
    return out


# ------------------------------------------------------------------- gates
def _spike_check(frames, label, step_cap=1.25):
    """Shared temporal check: no spikes, no teleports. Returns
    (ok, msgs, worst_step). The teleport bar is 1.25 m (not AKI's 1.0):
    Tekken's stylized kicks reach 1.11 m/frame at 60fps IN THE SOURCE
    data (T7 rotsm_524 ftL, single fast step, no return -- a real kick
    extension, active frame the next frame), so 1.0 would flag real
    motion. 1.25 still catches decode errors and splice seams (the
    MADE Battle Itself flurry seams hit 1.65 m)."""
    ok, msgs, worst, worst_at = True, [], 0.0, None
    P = {j: np.array([fr[j] for fr in frames]) for j in POSE_JOINTS}
    for j in POSE_JOINTS:
        steps = np.diff(P[j], axis=0)
        mags = np.linalg.norm(steps, axis=1)
        if len(mags) == 0:
            continue
        m = int(np.argmax(mags))
        if mags[m] > worst:
            worst, worst_at = float(mags[m]), f'{label} f{m + 1} {j}'
        if mags.max() >= step_cap:
            ok = False
            msgs.append(f'{label} {j} step {mags.max():.3f} m >= {step_cap} (teleport)')
        for f in range(len(steps) - 1):
            if mags[f] > 0.25 and mags[f + 1] > 0.25:
                cos = float(np.dot(steps[f], steps[f + 1])
                            / (mags[f] * mags[f + 1]))
                if cos < -0.5:
                    ok = False
                    msgs.append(f'{label} f{f + 1} {j} spike: {mags[f]:.2f}m '
                                f'then {mags[f + 1]:.2f}m back (cos {cos:.2f})')
    return ok, msgs, worst, worst_at


def gate_t1(skel, pack_path):
    """T3 neutral row 0 (slot 3) FK reproduces a standing human.

    Row 0 is a BOUNCING idle, not a static pose (the render shows the
    Tekken idle bounce: pelvis dips to 0.71, a foot lifts to 0.15), so
    the bars are the bounce envelope, not a statue's: pelvis 0.70-0.97,
    feet 0-0.20, head 1.45-1.75, nothing below the floor."""
    q, root_t, fps, bones, _ = load_pack_row(pack_path, 0)
    frames = retarget_clip(skel, q, root_t)
    msgs, ok = [], True
    for f, fr in enumerate(frames):
        for foot in ('ftL', 'ftR'):
            if not (0.0 <= fr[foot][1] <= 0.20):
                ok = False
                msgs.append(f'f{f} {foot} y={fr[foot][1]:.3f} (want 0-0.20, idle bounce)')
        if not (0.70 <= fr['pelvis'][1] <= 0.97):
            ok = False
            msgs.append(f'f{f} pelvis y={fr["pelvis"][1]:.3f} (want 0.70-0.97, idle bounce)')
        if not (1.45 <= fr['head'][1] <= 1.75):
            ok = False
            msgs.append(f'f{f} head y={fr["head"][1]:.3f} (want 1.45-1.75)')
        for j, p in fr.items():
            if p[1] < -0.001:
                ok = False
                msgs.append(f'f{f} {j} below floor y={p[1]:.3f}')
    py = [fr['pelvis'][1] for fr in frames]
    return ok, msgs or [f'neutral row 0 OK: {len(frames)}f @ {fps}fps, '
                        f'pelvis {min(py):.2f}-{max(py):.2f} m (idle bounce)']


def gate_t2(skel, pack_path, t7pack_path, t7skel, rows):
    """Temporal sanity over a sample of T3 rows + T7 clips."""
    ok, msgs, worst, worst_at = True, [], 0.0, None
    for row in rows:
        q, root_t, fps, bones, _ = load_pack_row(pack_path, row)
        frames = retarget_clip(skel, q, root_t)
        o, m, w, at = _spike_check(frames, f'T3 row {row}')
        ok &= o
        msgs += m
        if w > worst:
            worst, worst_at = w, at
    if t7pack_path and t7skel:
        d = json.load(open(t7pack_path))
        for name in list(d['clips'].keys())[:12]:
            q, root_t, fps, bones, _ = load_wh_anim(d['clips'][name])
            frames = retarget_clip(t7skel, q, root_t)
            o, m, w, at = _spike_check(frames, f'T7 {name}')
            ok &= o
            msgs += m
            if w > worst:
                worst, worst_at = w, at
    return ok, msgs or [f'no spikes, no teleports; max step {worst:.3f} m ({worst_at})']


def gate_t3(skel, pack_path):
    """A known move reads: T3 row 230 (King f+2, hit_frames active
    [28,31] of 70 stream frames) -- a forward-diving attack: the source
    root travels +2.6 m forward and ends at y 0.15, and the render
    shows launch -> horizontal airborne -> flat on the floor. The
    Bannon FK must end on the floor with the body horizontal."""
    q, root_t, fps, bones, _ = load_pack_row(pack_path, 230)
    frames = retarget_clip(skel, q, root_t)
    py = np.array([fr['pelvis'][1] for fr in frames])
    hy = np.array([fr['head'][1] for fr in frames])
    msgs, ok = [], True
    if py[-1] > 0.30:
        ok = False
        msgs.append(f'pelvis ends at {py[-1]:.3f} m (want <=0.30 -- flat on the floor)')
    if hy[-1] > 0.50:
        ok = False
        msgs.append(f'head ends at {hy[-1]:.3f} m (want <=0.50 -- body horizontal)')
    if py.min() > 0.30:
        ok = False
        msgs.append(f'pelvis never drops below 0.30 (min {py.min():.3f})')
    return ok, msgs or [f'pelvis {py[0]:.2f} -> {py[-1]:.2f} (min {py.min():.2f}); '
                        f'head ends {hy[-1]:.2f} m -- dive reads']


def gate_t4(skel, pack_path, row=110):
    """Clip JSON round-trips through the engine's samplePose."""
    q, root_t, fps, bones, _ = load_pack_row(pack_path, row)
    frames = retarget_clip(skel, q, root_t)
    cj = author_clip(frames, f'T3_KING_R{row}', fps,
                     {'bank': 'T3 King (divmot03)', 'row': row})
    msgs, ok = [], True
    ts = [k['t'] for k in cj['keys']]
    if any(b <= a for a, b in zip(ts, ts[1:])):
        ok = False
        msgs.append('keys not monotonic in t')
    if abs(cj['dur'] - round(len(frames) / fps, 4)) > 1e-9:
        ok = False
        msgs.append('dur != round(nframes/fps, 4)')
    worst = 0.0
    for i, fr in enumerate(frames):
        got = sample_pose_py(cj, i / fps)
        for j in POSE_JOINTS:
            d = float(np.max(np.abs(np.array(got[j]) - np.array(fr[j]))))
            worst = max(worst, d)
    if worst > 0.001:
        ok = False
        msgs.append(f'samplePose round-trip worst err {worst:.4f} m (want <=0.001)')
    return ok, msgs or [f'round-trip worst err {worst:.5f} m; dur {cj["dur"]}s @ {fps}fps']


def gate_t5(t7pack_path, t7skel):
    """Handedness, with labeled ground truth: Tekken 1 = LEFT punch,
    2 = RIGHT punch. The T7 pack's move '1' maps to clip kgkb_s3_lp00
    (LP) and '2' to kgkb_s3_rp00 (RP). The punching hand must travel
    forward (+X) further than the other hand in its own clip."""
    d = json.load(open(t7pack_path))
    moves = d['moves']
    lp = moves['1~t7.king']['clip']
    rp = moves['2~t7.king']['clip']
    msgs, ok = [], True
    for label, clip, hand, other in (('LP (1)', lp, 'haL', 'haR'),
                                     ('RP (2)', rp, 'haR', 'haL')):
        q, root_t, fps, bones, _ = load_wh_anim(d['clips'][clip])
        frames = retarget_clip(t7skel, q, root_t)
        fx = np.array([fr[hand][0] for fr in frames])
        ox = np.array([fr[other][0] for fr in frames])
        reach_h = fx.max() - fx[0]
        reach_o = ox.max() - ox[0]
        msgs.append(f'{label} {clip}: {hand} forward reach +{reach_h:.3f} m, '
                    f'{other} +{reach_o:.3f} m')
        if reach_h <= reach_o:
            ok = False
            msgs.append(f'  -> {hand} does NOT lead (handedness WRONG)')
    return ok, msgs


def run_gates(pack_path, skel_path, t7pack_path=None, t7skel_path=None):
    skel = Skeleton(skel_path)
    t7skel = Skeleton(t7skel_path) if t7skel_path else None
    results = {}
    ok1, m1 = gate_t1(skel, pack_path)
    results['T1'] = (ok1, m1)
    ok2, m2 = gate_t2(skel, pack_path, t7pack_path, t7skel,
                      [0, 45, 99, 110, 203, 220, 230, 281, 287])
    results['T2'] = (ok2, m2)
    ok3, m3 = gate_t3(skel, pack_path)
    results['T3'] = (ok3, m3)
    ok4, m4 = gate_t4(skel, pack_path)
    results['T4'] = (ok4, m4)
    if t7pack_path and t7skel:
        ok5, m5 = gate_t5(t7pack_path, t7skel)
        results['T5'] = (ok5, m5)
    else:
        results['T5'] = (None, ['skipped (no T7 pack given)'])
    for g, (ok, msgs) in results.items():
        tag = 'PASS' if ok else ('SKIP' if ok is None else 'FAIL')
        print(f'{g}: {tag}')
        for m in msgs:
            print(f'    {m}')
    return results


# ------------------------------------------------------------------ render
def render_frames(frames, out_png, title, frames_to_show=None):
    """Stick-figure side+front renders of key frames (eyeball check)."""
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    n = len(frames)
    if frames_to_show is None:
        idx = sorted(set([0, n // 4, n // 2, (3 * n) // 4, n - 1]))
    else:
        idx = frames_to_show
    fig, axes = plt.subplots(2, len(idx), figsize=(3 * len(idx), 6))
    if len(idx) == 1:
        axes = np.array([[axes[0]], [axes[1]]])
    for col, f in enumerate(idx):
        fr = frames[f]
        for row, (ax_i, ax_j, xl, yl) in enumerate(
                [(0, 1, 'x (fwd)', 'y (up)'), (2, 1, 'z (left)', 'y (up)')]):
            ax = axes[row, col]
            for a, b in BONES:
                xs = [fr[a][ax_i], fr[b][ax_i]]
                ys = [fr[a][ax_j], fr[b][ax_j]]
                ax.plot(xs, ys, 'b-', lw=2)
            for j, p in fr.items():
                ax.plot(p[ax_i], p[ax_j], 'ro', ms=3)
            ax.axhline(0, color='k', lw=0.8)
            ax.set_xlim(-1.2, 1.2)
            ax.set_ylim(-0.1, 2.0)
            ax.set_aspect('equal')
            ax.set_title(f'f{f} {"side" if row == 0 else "front"}')
            ax.set_xlabel(xl)
            ax.set_ylabel(yl)
    fig.suptitle(title)
    fig.tight_layout()
    fig.savefig(out_png, dpi=110)
    print(f'wrote {out_png}')


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('--pack', help='wh-anim-pack/1 rows.pack.json (T3)')
    ap.add_argument('--skel', help='wh-anim-skel/1 skeleton.json for --pack/--anim')
    ap.add_argument('--row', type=int, help='T3 row number to convert')
    ap.add_argument('--anim', help='wh-anim/1 file to convert')
    ap.add_argument('--t7pack', help='wh-t7-moves/1 moves.pack.json')
    ap.add_argument('--t7skel', help='wh-anim-skel/1 skeleton.json for --t7pack')
    ap.add_argument('--clip', help='T7 clip name to convert')
    ap.add_argument('--name', help='clip name for metadata/output')
    ap.add_argument('--out', help='output clip JSON (single mode)')
    ap.add_argument('--batch-t3', action='store_true',
                    help='convert --rows from --pack into --outdir')
    ap.add_argument('--rows', help='comma list of T3 rows for --batch-t3, or "all"')
    ap.add_argument('--batch-t7', action='store_true',
                    help='convert every clip in --t7pack into --outdir')
    ap.add_argument('--batch-moves', action='store_true',
                    help='convert every clip in a wh-t7-moves/1 or '
                    'wh-dw-moves/1 pack given by --moves-pack, with '
                    '--moves-skel, --prefix and --bank-note')
    ap.add_argument('--moves-pack', help='moves pack file for --batch-moves')
    ap.add_argument('--moves-skel', help='skeleton for --batch-moves')
    ap.add_argument('--prefix', default='T7_KING',
                    help='clip name prefix for --batch-moves')
    ap.add_argument('--bank-note', default='Tekken 7 King (motbin)',
                    help='bank label recorded in clip metadata')
    ap.add_argument('--outdir', help='output directory for batch modes')
    ap.add_argument('--verify', action='store_true', help='run gates T1-T5')
    ap.add_argument('--render', metavar='PNG',
                    help='render stick figures of the selected clip to PNG')
    ap.add_argument('--made', action='store_true',
                    help='mark the clip MADE (adapt, not decoded motion)')
    args = ap.parse_args()

    if args.verify:
        if not args.pack or not args.skel:
            ap.error('--verify needs --pack and --skel')
        run_gates(args.pack, args.skel, args.t7pack, args.t7skel)
        return

    # ---- select one clip
    def select():
        if args.row is not None:
            if not args.pack or not args.skel:
                ap.error('--row needs --pack and --skel')
            skel = Skeleton(args.skel)
            q, root_t, fps, bones, meta = load_pack_row(args.pack, args.row)
            name = args.name or f'T3_KING_R{args.row}'
            m = {'bank': 'Tekken 3 King (divmot03_king.bin, via western-heart '
                          'game/assets/anim/t3/king_on_pantera_leoman)',
                 'row': args.row, 'slot': meta.get('slot'),
                 'stream_frames': meta.get('stream_frames'),
                 'source': 'REAL decoded Tekken 3 motion (owner disc teardown)'}
            if meta.get('_upsampled_60'):
                m['upsampled'] = 'slerp 30->60fps (pack is stride-2 of the 60fps T3 stream)'
            return skel, q, root_t, fps, name, m
        if args.anim:
            if not args.skel:
                ap.error('--anim needs --skel')
            skel = Skeleton(args.skel)
            q, root_t, fps, bones, meta = load_wh_anim(args.anim)
            name = args.name or os.path.splitext(os.path.basename(args.anim))[0]
            m = {'source_file': os.path.basename(args.anim)}
            if args.made or meta.get('provenance') or 'made' in str(meta.get('made_from', '')).lower():
                m['source'] = 'MADE (adapt of decoded T3 King clip -- NOT decoded motion)'
                m['made'] = True
                m['made_from'] = meta.get('made_from')
                m['move'] = meta.get('move')
            else:
                m['source'] = meta.get('source', 'wh-anim/1 file')
            if meta.get('_upsampled_60'):
                m['upsampled'] = 'slerp 30->60fps (file is stride-2 of the 60fps T3 stream)'
            return skel, q, root_t, fps, name, m
        if args.clip:
            if not args.t7pack or not args.t7skel:
                ap.error('--clip needs --t7pack and --t7skel')
            skel = Skeleton(args.t7skel)
            q, root_t, fps, bones, meta = load_t7_clip(args.t7pack, args.clip)
            name = args.name or f'T7_KING_{args.clip}'
            m = {'bank': 'Tekken 7 King (motbin, via western-heart '
                          'game/assets/anim/t7/king)',
                 'clip': args.clip, 'anim_set': meta.get('anim_set'),
                 'source': 'REAL decoded Tekken 7 motion (owner teardown)'}
            return skel, q, root_t, fps, name, m
        return None

    if args.batch_t3:
        if not args.pack or not args.skel or not args.rows:
            ap.error('--batch-t3 needs --pack --skel --rows')
        skel = Skeleton(args.skel)
        d = json.load(open(args.pack))
        rows = sorted(map(int, d['rows'].keys())) if args.rows == 'all' \
            else [int(x) for x in args.rows.split(',')]
        outdir = args.outdir or 'clips_out'
        os.makedirs(outdir, exist_ok=True)
        for row in rows:
            q, root_t, fps, bones, meta = load_pack_row(args.pack, row)
            frames = retarget_clip(skel, q, root_t)
            name = f'T3_KING_R{row}'
            m = {'bank': 'Tekken 3 King (divmot03_king.bin)',
                 'row': row, 'slot': meta.get('slot'),
                 'stream_frames': meta.get('stream_frames'),
                 'source': 'REAL decoded Tekken 3 motion (owner disc teardown)'}
            if meta.get('_upsampled_60'):
                m['upsampled'] = 'slerp 30->60fps (pack is stride-2 of the 60fps T3 stream)'
            cj = author_clip(frames, name, fps, m)
            p = os.path.join(outdir, f'{name}.json')
            json.dump(cj, open(p, 'w'))
            print(f'{name}: {len(frames)}f dur {cj["dur"]}s -> {p}')
        return
    if args.batch_t7 or args.batch_moves:
        if args.batch_moves:
            pack_path, skel_path = args.moves_pack, args.moves_skel
            prefix, bank_note = args.prefix, args.bank_note
            if not pack_path or not skel_path:
                ap.error('--batch-moves needs --moves-pack --moves-skel')
        else:
            pack_path, skel_path = args.t7pack, args.t7skel
            prefix, bank_note = 'T7_KING', 'Tekken 7 King (motbin)'
            if not pack_path or not skel_path:
                ap.error('--batch-t7 needs --t7pack --t7skel')
        skel = Skeleton(skel_path)
        d = json.load(open(pack_path))
        outdir = args.outdir or 'clips_out'
        os.makedirs(outdir, exist_ok=True)
        for clip_name, c in d['clips'].items():
            q, root_t, fps, bones, meta = load_wh_anim(c)
            frames = retarget_clip(skel, q, root_t)
            name = f'{prefix}_{clip_name}'
            m = {'bank': bank_note, 'clip': clip_name,
                 'anim_set': meta.get('anim_set'),
                 'source': f'REAL decoded motion (owner teardown, {d.get("format")})'}
            if meta.get('_upsampled_60'):
                m['upsampled'] = 'slerp 30->60fps (pack is 30fps sampling)'
            cj = author_clip(frames, name, fps, m)
            p = os.path.join(outdir, f'{name}.json')
            json.dump(cj, open(p, 'w'))
            print(f'{name}: {len(frames)}f dur {cj["dur"]}s -> {p}')
        return

    sel = select()
    if sel is None:
        ap.error('need --row / --anim / --clip (or --batch-t3/--batch-t7/--verify)')
    skel, q, root_t, fps, name, meta = sel
    frames = retarget_clip(skel, q, root_t)
    if args.render:
        render_frames(frames, args.render, f'{name} ({len(frames)}f @ {fps}fps)')
        return
    cj = author_clip(frames, name, fps, meta)
    out = args.out or f'{name}.json'
    json.dump(cj, open(out, 'w'))
    print(f'{name}: {len(frames)}f dur {cj["dur"]}s -> {out}')


if __name__ == '__main__':
    main()
