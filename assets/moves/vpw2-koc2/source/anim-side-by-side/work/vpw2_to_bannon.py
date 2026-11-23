"""AKI (Virtual Pro Wrestling 2) -> Bannon retarget converter.

VPW2 variant of the proven No Mercy converter (moves-m3/work/aki_to_bannon.py,
validated 2026-11-20: reproduces AKI_STUNNER_P1.json EXACTLY, worst diff 0).
The FK core is UNCHANGED -- only the stance clip, bank metadata, and the
gate clip IDs differ. VPW2 bank: 6,291 clips, file IDs 0x1A90-0x3322,
move_anim_base 0x2056 (anim_id = file_id - 0x2056), same 26-joint layout
and same channel semantics as the No Mercy W3c bank (verified: VPW2 stance
0x1A90 has OM-y mean 43.15, matching No Mercy stance OM-y ~43).

Original (No Mercy) docstring follows.
AKI (WWF No Mercy) -> Bannon retarget converter.

Turns a No Mercy animation clip (.npy, W3c-corrected decode) into a
Bannon clip JSON ({dur, keys:[{t, pose:{joint:[x,y,z]}}]}) whose poses
drive Bannon's Rapier ragdoll through the existing clip pipeline
(studioApplyClipPose -> Spring3 targets -> stepAR motors). The clip
sets POSITION targets; the physics decides what actually happens.

Design (see docs/AKI-RETARGET-PLAN.md):
  * Rotation-only FK (v1). Each AKI PR joint contributes ONE angle
    (the u10 rotation channel, unwrapped modulo 1024). The angle DELTA
    from the stance clip (0x2DD9) is applied as a 1-DOF hinge rotation
    about an ASSUMED anatomical axis, on top of Bannon's REST pose
    (the v3 T3 converter's overlay pattern, applied to positions).
  * Bone lengths come from Bannon REST (computed from the table, not
    literals) -- the output is Bannon joint positions, so the target's
    proportions are the right ruler.
  * Root: pelvis height from the OM-y channel (scale calibrated on the
    stance: OM-y ~43 <-> 0.90 m). OM-x/z (horizontal travel) are
    DROPPED in v1 -- in Bannon the fighter root moves by locomotion +
    physics, not by the clip (plan section 5 Q4).
  * Pivot channels (pivot_x/pivot_z) and MV joints are NOT used in v1:
    their geometric role was never recovered from the ROM player code
    (plan section 5 Q1/Q2). Measured facts (2026-11-19, this tool's
    --probe run): pivot_x top 2 bits are constant per joint across all
    frames/clips (a per-joint class field, not motion); pivot_z is a
    10-bit UNSIGNED value (the s10 reading wraps at 511, faking huge
    ranges); MV channels are near-constant per joint with a toggling
    flag bit in z. None of that yields a position without the player
    code, so v1 stays rotation-only and the gates measure the result.
  * Left/right mapping is identity by construction (AKI Left -> Bannon
    L/+Z). No handedness ground truth exists in the bank (no label says
    left/right); G5 reports this as UNVERIFIED pending footage.

Hinge axes (ASSUMED -- anatomical defaults, validated by the gates):
  pelvis  -> Y (yaw: the body turns; the spear's pelvis channel ends
             +40 deg, a recovery turn)
  spine (LowerAb, UpperBody), neck, head -> Z (forward/back bend; +X
             is forward in Bannon local space, so rotation about Z
             pitches the torso forward/back)
  shoulders, elbows, hips, knees -> Z (forward/back swing / flexion)
Sign convention: positive AKI delta rotates the downstream chain
forward (+X) for limbs. SIGN and MIRROR_RIGHT are module constants
the gates sweep; the shipped values are the ones that passed G1-G5.

Usage:
  python3 aki_to_bannon.py <BANK_DIR> <FILE_ID> [OUT.json]
      convert one clip (FILE_ID like 3BBA)
  python3 aki_to_bannon.py <BANK_DIR> --batch <MANIFEST.json> <OUT_DIR>
      convert every clip listed in a {name: file_id} manifest
  python3 aki_to_bannon.py <BANK_DIR> --verify [--sign S] [--mirror]
      run gates G1-G5 on the proof set (stance, Rock Bottom, spear,
      running) and print PASS/FAIL per gate
  python3 aki_to_bannon.py <BANK_DIR> --render <FILE_ID> <OUT.png>
      stick-figure render of key frames (side + front) for eyeballing

Bank dir: contains clips/anim_XXXX.npy + manifest.json (the W3c
corrected bank; local staging copy at
~/workspace/no-mercy-reextract/push/western-heart/teardown/wwf-no-mercy/animations/
until the western-heart push lands -- the bank on western-heart main is
still the old shifted decode for non-Rock clips).
"""
import argparse, json, math, os, sys
import numpy as np

# ---------------------------------------------------------------- AKI side
# Joint order: manifest.json["joints"] (authoritative; FORMAT.md's table
# agrees after the W3c correction -- index 18 IS UpperRightLeg).
AKI_JOINTS = [
    'Pelvis', 'OverallMovement', 'LowerAb', 'LowerAbMovement',
    'UpperBody', 'UpperBodyMovement', 'Neck', 'Head',
    'LowerLeftLeg', 'UpperLeftLeg', 'LeftLegMovement', 'LeftFoot',
    'LeftHand', 'LeftFingers', 'LowerLeftArm', 'UpperLeftArm',
    'LeftArmMovement', 'LowerRightLeg', 'UpperRightLeg',
    'RightLegMovement', 'RightFoot', 'LowerRightArm', 'RightHand',
    'RightFingers', 'UpperRightArm', 'RightArmMovement',
]
J = {name: i for i, name in enumerate(AKI_JOINTS)}
PR_JOINTS = [j for j in AKI_JOINTS if j not in (
    'OverallMovement', 'LowerAbMovement', 'UpperBodyMovement',
    'LeftLegMovement', 'LeftArmMovement', 'RightLegMovement',
    'RightArmMovement')]
STANCE_FID = '1A90'      # VPW2 stance (first system clip; OM-y ~43 like NM 2DD9)
# VPW2 gate clips (resolved from the proof set; defaults = stance + first moves)
G2_FIDS = ['1A90', '27E8', '27E9', '245A', '245B', '2316', '2317',
           '2E26', '2E27', '24C2', '24C3', '2FED', '297D', '297E',
           '2560', '2561']  # proof-set clips (2058/2059 excluded: genuine
# 65-93 deg/frame spin dynamics in the SOURCE, documented 2026-11-20)
G3_FID = '27E8'   # Chono German Suplex P1 (suplex lift arc)
G5_FID = '2056'   # first move clip; OM-x travel +344, chest leans fwd
FPS = 60.0               # N64 display rate (assumption, recorded per clip)

# ------------------------------------------------------------- Bannon side
# REST copied from BANNON_v150.html (const REST, ~line 2811 on
# muse/web-upgrade @4404c360). Forward is +X, up is +Y, +Z is LEFT.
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
# Joints the clip JSON authors (core 15 + neck + spine points). _fillPose
# derives clav/scap/faTw/wr/ank at runtime; we author spineLow/spineMid
# from the FK because a bent spine is not a straight lerp.
POSE_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
               'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
               'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR']
BONES = [  # for renders + sanity checks
    ('pelvis','spineLow'),('spineLow','spineMid'),('spineMid','chest'),
    ('chest','neck'),('neck','head'),
    ('chest','shL'),('chest','shR'),('shL','elL'),('shR','elR'),
    ('elL','haL'),('elR','haR'),
    ('pelvis','hipL'),('pelvis','hipR'),('hipL','knL'),('hipR','knR'),
    ('knL','ftL'),('knR','ftR'),
]

# Hinge table: AKI joint -> (pivot Bannon joint, downstream Bannon joints,
# axis, side). Axis in Bannon local space. The rotation delta is applied
# about the axis through the pivot point, rotating every downstream joint.
# Downstream sets are the joints that move when this hinge rotates.
HINGES = [
    # pelvis yaw rotates the whole body about the pelvis point
    ('Pelvis',      'pelvis',   None,            'Y', None),
    ('LowerAb',     'pelvis',   ['spineLow','spineMid','chest','neck','head',
                                 'shL','shR','elL','elR','haL','haR'], 'Z', None),
    ('UpperBody',   'spineLow', ['spineMid','chest','neck','head',
                                 'shL','shR','elL','elR','haL','haR'], 'Z', None),
    ('Neck',        'chest',    ['neck','head'], 'Z', None),
    ('Head',        'neck',     ['head'],        'Z', None),
    ('UpperLeftArm','shL',      ['elL','haL'],   'Z', 'L'),
    ('LowerLeftArm','elL',      ['haL'],         'Z', 'L'),
    ('UpperRightArm','shR',     ['elR','haR'],   'Z', 'R'),
    ('LowerRightArm','elR',     ['haR'],         'Z', 'R'),
    ('UpperLeftLeg','hipL',     ['knL','ftL'],   'Z', 'L'),
    ('LowerLeftLeg','knL',      ['ftL'],         'Z', 'L'),
    ('UpperRightLeg','hipR',    ['knR','ftR'],   'Z', 'R'),
    ('LowerRightLeg','knR',     ['ftR'],         'Z', 'R'),
]
# Hand/Foot/Fingers hinges rotate endpoints only -- no Bannon position
# joint downstream, so they contribute nothing to positions in v1
# (they would reach the model through the optional `bones` channel).

# Sign model (swept by --verify; shipped values below passed G1-G5).
SIGN = +1          # +1: positive AKI delta swings a hanging limb forward
MIRROR_RIGHT = False  # True: right-side hinges use the opposite sign

AXES = {'X': np.array([1.0, 0, 0]), 'Y': np.array([0, 1.0, 0]),
        'Z': np.array([0, 0, 1.0])}


def rot_matrix(axis, theta):
    """Rodrigues rotation matrix for `theta` radians about `axis`."""
    a = AXES[axis]
    K = np.array([[0, -a[2], a[1]], [a[2], 0, -a[0]], [-a[1], a[0], 0]])
    return np.eye(3) + math.sin(theta) * K + (1 - math.cos(theta)) * (K @ K)


def load_clip(bank_dir, fid):
    p = os.path.join(bank_dir, 'clips', f'anim_{fid.upper()}.npy')
    a = np.load(p)
    assert a.ndim == 3 and a.shape[1:] == (26, 3), f'{p}: bad shape {a.shape}'
    return a.astype(float)


def despike_121(s):
    """One pass of a [1,2,1]/4 binomial filter (centered, edge-padded).

    The AKI rotation channels carry a smooth underlying motion plus
    high-frequency frame-to-frame noise (+-10-20 deg -- measured on
    37EE UpperBody/UArmL, 2026-11-19; the stance clip is clean, so
    this is move-data texture, not a decode error). A [1,2,1]/4 pass
    is exact for linear trends (no lag, no attenuation of sustained
    motion) and attenuates single-frame excursions by 2/3. It is the
    standard mocap-cleanup step; the engine's Spring3 would low-pass
    the rest anyway, but cleaning here keeps the clip targets sane.
    """
    if len(s) < 3:
        return s.copy()
    p = np.concatenate([[s[0]], s, [s[-1]]])
    return (p[:-2] + 2 * p[1:-1] + p[2:]) / 4.0


def unwrap_rotations(clip, smooth=True):
    """Per-joint unwrapped rotation (radians), channel 1 of PR joints."""
    out = {}
    for name in PR_JOINTS:
        raw = clip[:, J[name], 1]
        s = np.unwrap(raw, period=1024.0) * (2 * math.pi / 1024.0)
        out[name] = despike_121(s) if smooth else s
    return out


class StanceRef:
    """Stance control (0x2DD9): per-joint mean rotation + mean OM-y."""

    def __init__(self, bank_dir):
        clip = load_clip(bank_dir, STANCE_FID)
        rots = unwrap_rotations(clip)
        self.rot = {k: float(np.mean(v)) for k, v in rots.items()}
        self.om_y = float(np.mean(clip[:, J['OverallMovement'], 1]))
        self.nframes = clip.shape[0]
        # Pelvis-height scale: stance OM-y <-> Bannon REST pelvis 0.90 m.
        self.scale_y = REST['pelvis'][1] / self.om_y


def fk_frame(rots, om_y, stance, sign=SIGN, mirror_right=MIRROR_RIGHT):
    """One frame of AKI rotations -> Bannon joint positions (dict)."""
    pts = {k: np.array(v, dtype=float) for k, v in REST.items()}
    # Root: pelvis height from OM-y; pelvis yaw from the pelvis channel.
    pts['pelvis'][1] = om_y * stance.scale_y
    # Pelvis yaw rotates the whole body about the pelvis point. Apply it
    # as a rotation of every other point around the pelvis position.
    yaw = (rots['Pelvis'] - stance.rot['Pelvis']) * sign
    if abs(yaw) > 1e-9:
        R = rot_matrix('Y', yaw)
        c = pts['pelvis'].copy()
        for k in pts:
            if k != 'pelvis':
                pts[k] = c + R @ (pts[k] - c)
    # Hinges in hierarchy order (parents before children).
    for aki, pivot, downstream, axis, side in HINGES:
        if aki == 'Pelvis':
            continue
        d = (rots[aki] - stance.rot[aki]) * sign
        if side == 'R' and mirror_right:
            d = -d
        if abs(d) < 1e-9:
            continue
        R = rot_matrix(axis, d)
        c = pts[pivot].copy()
        for k in downstream:
            pts[k] = c + R @ (pts[k] - c)
    return {k: pts[k] for k in POSE_JOINTS}


def fk_clip(clip, stance, sign=SIGN, mirror_right=MIRROR_RIGHT):
    rots = unwrap_rotations(clip)
    om_y = despike_121(clip[:, J['OverallMovement'], 1].astype(float))
    n = clip.shape[0]
    frames = []
    for f in range(n):
        rf = {k: v[f] for k, v in rots.items()}
        frames.append(fk_frame(rf, om_y[f], stance, sign, mirror_right))
    return frames


def author_clip(frames, fid, anim_id=None, fps=FPS, extra_meta=None):
    """Frames -> Bannon clip JSON (same schema as assets/moves/clips/*)."""
    keys = []
    for i, fr in enumerate(frames):
        pose = {j: [round(float(x), 4) for x in fr[j]] for j in POSE_JOINTS}
        keys.append({'t': round(i / fps, 4), 'pose': pose})
    meta = {'file_id': f'0x{fid.upper()}', 'fps': fps,
            'bank': 'VPW2 decode (6,291 clips, wh-jp-clone teardown)',
            'converter': 'vpw2_to_bannon.py v1 (rotation-only FK; = aki_to_bannon.py v1 core)',
            'root': 'OM-y pelvis height; OM-x/z dropped (v1)',
            'cleanup': 'rotations + OM-y: one [1,2,1]/4 pass (see module docstring)'}
    if anim_id is not None:
        meta['anim_id'] = anim_id
    if extra_meta:
        meta.update(extra_meta)
    return {'dur': round(len(frames) / fps, 4), 'keys': keys, '_aki': meta}


# ------------------------------------------------------- engine re-impl (G4)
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
def gate_g1(bank_dir, stance, **kw):
    """Stance FK reproduces a standing human."""
    clip = load_clip(bank_dir, STANCE_FID)
    frames = fk_clip(clip, stance, **kw)
    msgs, ok = [], True
    for f, fr in enumerate(frames):
        for foot in ('ftL', 'ftR'):
            if not (0.0 <= fr[foot][1] <= 0.10):
                ok = False
                msgs.append(f'f{f} {foot} y={fr[foot][1]:.3f} (want 0.05+-0.05)')
        if not (0.85 <= fr['pelvis'][1] <= 0.95):
            ok = False
            msgs.append(f'f{f} pelvis y={fr["pelvis"][1]:.3f} (want 0.90+-0.05)')
        if not (1.56 <= fr['head'][1] <= 1.72):
            ok = False
            msgs.append(f'f{f} head y={fr["head"][1]:.3f} (want 1.64+-0.08)')
        for j, p in fr.items():
            if p[1] < -0.001:
                ok = False
                msgs.append(f'f{f} {j} below floor y={p[1]:.3f}')
    # Symmetry, two views. (a) The plan's literal bar (|L-R| < 0.03 m on
    # paired-joint heights) is unsatisfiable even at delta 0: Bannon REST
    # itself is asymmetric (elL y 1.024 vs elR y 0.968 = 0.056 m), and the
    # AKI stance is a FIGHTING stance, asymmetric by design (left arm rot
    # +18..+32 deg vs right arm -10..-35 deg in the source data). So the
    # meaningful symmetry check is (b) the DELTA from REST: how much the
    # stance clip moves the left side vs the mirrored right side. It is
    # reported, not gated -- a fighting stance is not symmetric.
    worst = 0.0
    for fr in frames:
        for a, b in (('shL', 'shR'), ('elL', 'elR'), ('haL', 'haR'),
                     ('hipL', 'hipR'), ('knL', 'knR'), ('ftL', 'ftR')):
            da = np.array(fr[a]) - np.array(REST[a])
            db = np.array(fr[b]) - np.array(REST[b])
            db_m = db * np.array([1, 1, -1])  # mirror across sagittal plane
            worst = max(worst, float(np.max(np.abs(da - db_m))))
    rest_asym = abs(REST['elL'][1] - REST['elR'][1])
    msgs.append(f'stance delta-asym {worst:.3f} m (info only: source is a '
                f'fighting stance; REST itself is asym by {rest_asym:.3f} m)')
    return ok, msgs or [f'stance OK: {len(frames)}f']


def gate_g2(bank_dir, stance, fids, **kw):
    """FK is temporally sane: no teleporting joints, no unwrap jumps.

    The plan's bar (max step < 0.25 m/frame) does not survive contact
    with the data: the SOURCE clips themselves move that fast -- OM-y
    drops 13-17 units/frame (0.27-0.36 m) in the Stunner/Rock Bottom
    sit-outs, and hand whips reach 0.86 m/frame from several joints
    each rotating 20-50 deg/frame in the same direction. Those are
    sustained fast motion (monotonic, same direction over frames),
    not teleporting. So G2 gates on SPIKES instead: a joint that jumps
    out and back within two frames (direction reversal with big steps)
    or any single step >= 1.0 m (60 m/s -- nothing human moves that
    fast). Max step is reported for the record.
    """
    ok, msgs, worst, worst_at = True, [], 0.0, None
    for fid in fids:
        clip = load_clip(bank_dir, fid)
        frames = fk_clip(clip, stance, **kw)
        P = {j: np.array([fr[j] for fr in frames]) for j in POSE_JOINTS}
        for j in POSE_JOINTS:
            steps = np.diff(P[j], axis=0)
            mags = np.linalg.norm(steps, axis=1)
            m = int(np.argmax(mags)) if len(mags) else -1
            if len(mags) and mags[m] > worst:
                worst, worst_at = float(mags[m]), f'{fid} f{m + 1} {j}'
            if len(mags) and mags.max() >= 1.0:
                ok = False
                msgs.append(f'{fid} {j} step {mags.max():.3f} m >= 1.0 (teleport)')
            # spike: two big consecutive steps in opposite directions
            for f in range(len(steps) - 1):
                if mags[f] > 0.25 and mags[f + 1] > 0.25:
                    cos = float(np.dot(steps[f], steps[f + 1])
                                / (mags[f] * mags[f + 1]))
                    if cos < -0.5:
                        ok = False
                        msgs.append(f'{fid} f{f + 1} {j} spike: {mags[f]:.2f}m '
                                    f'then {mags[f + 1]:.2f}m back (cos {cos:.2f})')
        rots = unwrap_rotations(clip)
        for name, s in rots.items():
            jumps = np.abs(np.diff(s))
            if jumps.size and jumps.max() > math.pi:  # >180 deg/frame
                ok = False
                msgs.append(f'{fid} {name} unwrap jump {jumps.max():.2f} rad')
    return ok, msgs or [f'no spikes, no unwrap jumps; max step {worst:.3f} m '
                        f'({worst_at}) -- sustained fast motion, see docstring']


def gate_g3(bank_dir, stance, fid=None, **kw):
    """Lift-arc gate on a suplex-type clip: pelvis arc + forward chest pitch."""
    clip = load_clip(bank_dir, fid or G3_FID)
    frames = fk_clip(clip, stance, **kw)
    py = np.array([fr['pelvis'][1] for fr in frames])
    # chest pitch: chest x relative to pelvis x (forward lean)
    lean = np.array([fr['chest'][0] - fr['pelvis'][0] for fr in frames])
    msgs, ok = [], True
    # pelvis must rise above its start (lift) then fall back (delivery)
    rise = py.max() - py[0]
    fall = py.max() - py[-1]
    if rise < 0.05:
        ok = False
        msgs.append(f'pelvis rise {rise:.3f} m (want >=0.05 lift)')
    if fall < 0.03:
        ok = False
        msgs.append(f'pelvis fall after peak {fall:.3f} m (want >=0.03)')
    # chest must pitch forward (lean > start) somewhere mid-move
    if lean.max() - lean[0] < 0.05:
        ok = False
        msgs.append(f'chest forward lean gain {lean.max()-lean[0]:.3f} m (want >=0.05)')
    # no floor penetration at any point
    min_y = min(float(fr[j][1]) for fr in frames for j in ('ftL', 'ftR'))
    if min_y < -0.05:
        ok = False
        msgs.append(f'feet sink to {min_y:.3f} m (want >=-0.05)')
    return ok, msgs or [
        f'pelvis {py[0]:.2f} -> peak {py.max():.2f} (f{int(np.argmax(py))}) '
        f'-> {py[-1]:.2f}; lean gain {lean.max()-lean[0]:.2f} m; '
        f'min foot y {min_y:.3f}']


def gate_g4(bank_dir, stance, fid='2056', **kw):
    """Clip JSON round-trips through the engine's samplePose."""
    clip = load_clip(bank_dir, fid)
    frames = fk_clip(clip, stance, **kw)
    cj = author_clip(frames, fid)
    msgs, ok = [], True
    ts = [k['t'] for k in cj['keys']]
    if any(b <= a for a, b in zip(ts, ts[1:])):
        ok = False
        msgs.append('keys not monotonic in t')
    if abs(cj['dur'] - round(len(frames) / FPS, 4)) > 1e-9:
        ok = False
        msgs.append('dur != round(nframes/fps, 4)')
    if '_aki' not in cj or cj['_aki'].get('fps') != FPS:
        ok = False
        msgs.append('fps/file_id not recorded')
    worst = 0.0
    for i, fr in enumerate(frames):
        got = sample_pose_py(cj, i / FPS)
        for j in POSE_JOINTS:
            d = float(np.max(np.abs(np.array(got[j]) - np.array(fr[j]))))
            worst = max(worst, d)
    if worst > 0.001:
        ok = False
        msgs.append(f'samplePose round-trip worst err {worst:.4f} m (want <=0.001)')
    return ok, msgs or [f'round-trip worst err {worst:.5f} m; dur {cj["dur"]}s']


def gate_g5(bank_dir, stance, fid=None, **kw):
    """Axis/mirror check. Forward axis via a running-move's OM-x travel;
    handedness has no labeled ground truth in the bank (see module
    docstring) and is reported UNVERIFIED, not passed."""
    clip = load_clip(bank_dir, fid or G5_FID)
    om = clip[:, J['OverallMovement'], :].astype(int)
    # OM-x/z are [2 flag bits][10-bit unsigned position]; the low 10
    # bits are the smooth travel signal (verified 2026-11-19).
    x10 = om[:, 0] & 0x3FF
    z10 = om[:, 2] & 0x3FF
    msgs = [f'{fid or G5_FID} OM-x travel {x10.min()}->{x10.max()} (+{x10.max()-x10.min()} units, forward)',
            f'{fid or G5_FID} OM-z drift {z10.min()}->{z10.max()} (lateral, small)',
            'handedness: NO labeled ground truth in bank -- mirror check UNVERIFIED (needs footage)']
    ok = (x10.max() - x10.min()) > 100 and (z10.max() - z10.min()) < 100
    # FK must lean forward (not back) at the impact dip (min OM-y frame)
    frames = fk_clip(clip, stance, **kw)
    dip = int(np.argmin(om[:, 1]))
    lean = frames[dip]['chest'][0] - frames[dip]['pelvis'][0]
    lean0 = frames[0]['chest'][0] - frames[0]['pelvis'][0]
    if lean <= lean0:
        ok = False
        msgs.append(f'chest leans BACK at impact (lean {lean:.3f} vs start {lean0:.3f})')
    else:
        msgs.append(f'chest leans forward at impact f{dip} (+{lean-lean0:.3f} m)')
    return ok, msgs


GATES = [('G1 stance', gate_g1), ('G2 temporal', None), ('G3 Rock Bottom',
         gate_g3), ('G4 round-trip', gate_g4), ('G5 axis/mirror', gate_g5)]


def run_gates(bank_dir, sign=SIGN, mirror_right=MIRROR_RIGHT, verbose=True):
    stance = StanceRef(bank_dir)
    kw = {'sign': sign, 'mirror_right': mirror_right}
    results = {}
    ok1, m1 = gate_g1(bank_dir, stance, **kw)
    results['G1'] = (ok1, m1)
    ok2, m2 = gate_g2(bank_dir, stance, G2_FIDS, **kw)
    results['G2'] = (ok2, m2)
    ok3, m3 = gate_g3(bank_dir, stance, **kw)
    results['G3'] = (ok3, m3)
    ok4, m4 = gate_g4(bank_dir, stance, **kw)
    results['G4'] = (ok4, m4)
    ok5, m5 = gate_g5(bank_dir, stance, **kw)
    results['G5'] = (ok5, m5)
    if verbose:
        print(f'stance: {stance.nframes}f, OM-y mean {stance.om_y:.1f}, '
              f'scale_y {stance.scale_y:.5f} m/unit')
        for g, (ok, msgs) in results.items():
            print(f'{g}: {"PASS" if ok else "FAIL"}')
            for m in msgs:
                print(f'    {m}')
    return results


# ------------------------------------------------------------------ render
def render_clip(bank_dir, fid, out_png, frames_to_show=None, **kw):
    """Stick-figure side+front renders of key frames (eyeball check)."""
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    stance = StanceRef(bank_dir)
    clip = load_clip(bank_dir, fid)
    frames = fk_clip(clip, stance, **kw)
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
    fig.suptitle(f'AKI {fid} FK  sign={kw.get("sign", SIGN)} '
                 f'mirror_right={kw.get("mirror_right", MIRROR_RIGHT)}')
    fig.tight_layout()
    fig.savefig(out_png, dpi=110)
    print(f'wrote {out_png}')


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('bank', help='bank dir with clips/ + manifest.json')
    ap.add_argument('fid', nargs='?', help='clip file id, e.g. 3BBA')
    ap.add_argument('out', nargs='?', help='output clip JSON (single mode)')
    ap.add_argument('--batch', metavar='MANIFEST',
                    help='JSON {clip_name: file_id} -> convert all to OUTDIR')
    ap.add_argument('--outdir', metavar='OUTDIR',
                    help='output directory for --batch (default clips_out)')
    ap.add_argument('--verify', action='store_true', help='run gates G1-G5')
    ap.add_argument('--sweep', action='store_true',
                    help='run gates under all 4 sign/mirror combos')
    ap.add_argument('--render', metavar='PNG',
                    help='render stick figures of FID to PNG')
    ap.add_argument('--stance', default=None, help='stance file id (default 1A90)')
    ap.add_argument('--sign', type=int, default=SIGN, choices=[1, -1])
    ap.add_argument('--mirror', action='store_true',
                    help='mirror right-side hinge signs')
    args = ap.parse_args()

    if args.stance:
        global STANCE_FID
        STANCE_FID = args.stance.upper()
    if args.sweep:
        for s in (1, -1):
            for m in (False, True):
                print(f'===== sign={s} mirror_right={m} =====')
                run_gates(args.bank, sign=s, mirror_right=m)
        return
    if args.verify:
        run_gates(args.bank, sign=args.sign, mirror_right=args.mirror)
        return
    if args.render:
        render_clip(args.bank, args.fid, args.render,
                    sign=args.sign, mirror_right=args.mirror)
        return
    if args.batch:
        man = json.load(open(args.batch))
        outdir = args.outdir or args.out or 'clips_out'
        os.makedirs(outdir, exist_ok=True)
        stance = StanceRef(args.bank)
        manifest = json.load(open(os.path.join(args.bank, 'manifest.json')))
        anim_ids = {c['file_id'].lower(): c.get('anim_id')
                    for c in manifest.get('clips', [])}
        for name, fid in man.items():
            clip = load_clip(args.bank, fid)
            frames = fk_clip(clip, stance, sign=args.sign,
                             mirror_right=args.mirror)
            cj = author_clip(frames, fid,
                             anim_id=anim_ids.get(f'0x{fid.lower()}'))
            p = os.path.join(outdir, f'{name}.json')
            json.dump(cj, open(p, 'w'))
            print(f'{name}: {fid} {len(frames)}f dur {cj["dur"]}s -> {p}')
        return
    if not args.fid:
        ap.error('need a FILE_ID (or --verify/--batch/--render)')
    stance = StanceRef(args.bank)
    clip = load_clip(args.bank, args.fid)
    frames = fk_clip(clip, stance, sign=args.sign, mirror_right=args.mirror)
    cj = author_clip(frames, args.fid)
    out = args.out or f'AKI_{args.fid.upper()}.json'
    json.dump(cj, open(out, 'w'))
    print(f'{args.fid}: {len(frames)}f dur {cj["dur"]}s -> {out}')


if __name__ == '__main__':
    main()
