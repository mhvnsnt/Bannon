#!/usr/bin/env python3
"""AKI (WWF No Mercy) -> Bannon retarget converter.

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
  * v2 (retarget fix, 2026-11-20): the WHOLE BODY rides the pelvis
    translation. v1 moved ONLY the pelvis point and left every other
    joint at REST height, so a pelvis drop STRETCHED the spine
    (pelvis->chest 0.40 m -> 0.92 m at the spear's launch, frame 13)
    and left the hips floating at 0.885 while the pelvis sat at 0.37
    -- a physically impossible pose the engine's physics then fought
    (pelvis motor vs hip joints), which is why the Gore's launch
    never showed in-game. v2 translates every joint by the pelvis
    delta BEFORE the yaw/hinges, so all bone lengths stay at REST
    and the hips stay attached to the pelvis. The hinges then rotate
    about the moved pivots exactly as before.
  * v2 floor repair: the 1-DOF hinge model under-articulates the
    legs (it recovers ~46 deg of knee flexion where a 0.53 m pelvis
    drop needs ~90+), so after the pelvis ride the feet can sit
    BELOW the floor (spear frame 13: -0.32/-0.43 m). A 2-bone IK
    pass plants any sub-floor foot back on the mat (y = 0.05),
    keeping the FK foot x/z and the hip: the knee bends to absorb
    the drop, which is what the real animation necessarily does
    (the N64 model cannot penetrate the floor either). Only
    sub-floor feet are touched; grounded and airborne frames keep
    their FK exactly. Legs only -- hands are never repaired.
  * v3 (yaw-capable, 2026-11-20): v1/v2 treated every AKI rotation
    channel as a PARENT-RELATIVE hinge angle. That is wrong: the
    channels are (near-)ABSOLUTE segment orientations. Proof
    (measured 2026-11-20, probe_relative.py): corr(pelvis delta,
    LowerAb delta) is +0.92..+0.99 in EVERY clip, and
    (LowerAb - Pelvis) spans only 7-31 deg while the raw LowerAb
    channel spans 57-168 deg -- the lower torso barely twists
    relative to the pelvis, so its channel is the pelvis's yaw
    plus a small relative motion. v1/v2 applied the absolute
    channel as a relative pitch hinge AND stacked the chain
    (pelvis yaw + LowerAb pitch + UpperBody pitch + neck + head),
    so a yaw-dominant move (clothesline, lariat, spin) folded
    the torso forward by the compounded 100-200 deg -- the torso
    folds the easymoves harness frames proved (clothesline 61%
    folded keys, worst pitch 139 deg; downward elbow 153 deg).
    v3 RELATIVIZES: hinge delta = (joint - parent) channel minus
    its stance value, wrapped to [-180, 180] (kills the ~360 deg
    branch offsets the absolute channels carry). The pelvis stays
    absolute (it IS the root yaw; never wrapped -- spins need the
    full sweep). Neck/Head hinges move from Z to Y: after
    relativization the head's relative motion in spins is yaw
    (the head tracks the target while the body turns), and Y
    clears the last fold key on the Spinning Elbow. Torso stays
    Z: after relativization the torso's relative motion IS pitch
    (G3 Rock Bottom lean gain rises 0.035 -> 0.078; Y-torso
    zeroes it). Result on the 11 failing clips: 142/275 folded
    keys -> 0/275, worst pitch 153 -> 50 deg, G1-G6 still PASS.
    Supporting (not proof): the pivot_x top-2-bit class field
    (constant per joint, all frames/clips) clusters exactly along
    the v3 axis split -- pelvis class 2 alone, spine + proximal
    limbs class 3, neck/head + distal limbs class 1.
    v3 keeps v2's pelvis ride + floor IK + despike + gates G1-G6
    unchanged, and adds gate G7 (posture: the S4 fold/pitch
    metrics the easymoves lane derived from the harness frames).
  * v3.1 (leg-hinge correction, 2026-11-20): the frame eyeball caught
    what the gates could not -- v3's Big Boot had no boot (foot peaked
    0.33 m; the kick was invisible in the frames). Cause: v3
    relativized the HIP hinges against the pelvis channel, but the
    pelvis channel is a YAW and the thigh channel is a PITCH --
    subtracting a yaw from a pitch is a category error, and the Big
    Boot's -57 deg pelvis pivot collapsed the hip hinge from -79 deg
    to -22 deg. Same-axis rule: subtract the parent's rotation only
    when parent and child channels are the same kind (torso yaw<-yaw,
    distal pitch<-pitch, arm yaw<-yaw). Proximal leg hinges now use
    raw - stance (the thigh's own pitch excursion); everything else
    keeps v3 relativization. The arms stay relativized (proven by the
    frames: six arm-heavy moves read correctly, including the
    full-spin Spinning Elbow). Verification adds a limb-extension
    check (V7): Big Boot foot >= 0.7 m, Running Knee knee >= 0.8 m.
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
  spine (LowerAb, UpperBody) -> Z (forward/back bend; +X is forward
             in Bannon local space, so rotation about Z pitches the
             torso forward/back). v3: the RELATIVE spine delta is
             pitch -- G3 proves it (Y-torso zeroes the Rock Bottom
             lean gain; Z-torso gives 0.078 m).
  neck, head -> Y (v3: the head's relative motion is yaw -- it
             tracks the target while the body turns; Z-neck left
             one fold key on the Spinning Elbow, Y-neck clears it)
  shoulders, elbows, hips, knees -> Z (forward/back swing / flexion)
Sign convention: positive AKI delta rotates the downstream chain
forward (+X) for limbs. SIGN and MIRROR_RIGHT are module constants
the gates sweep; the shipped values are the ones that passed G1-G5.
v3 relativization: every hinge delta is (joint - parent) minus its
stance value (see PARENT below); the pelvis is the root and stays
absolute. Relative deltas are wrapped to [-180, 180] deg -- a
relative joint excursion past 180 deg is never anatomical, and the
wrap kills the ~360 deg branch offsets the absolute channels carry
(the pelvis delta is NEVER wrapped: a spin's yaw sweep is real).

Usage:
  python3 aki_to_bannon.py <BANK_DIR> <FILE_ID> [OUT.json]
      convert one clip (FILE_ID like 3BBA)
  python3 aki_to_bannon.py <BANK_DIR> --batch <MANIFEST.json> <OUT_DIR>
      convert every clip listed in a {name: file_id} manifest
  python3 aki_to_bannon.py <BANK_DIR> --verify [--sign S] [--mirror]
      run gates G1-G7 on the proof set (stance, Rock Bottom, spear,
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
STANCE_FID = '1A92'      # VPW2 stance (empirical, this lane): system clip closest to the move-start consensus (mean circ. dist 20.5 u10 units = 7.2 deg over 19 PR joints; OM-y 43.2). See other-banks.md. NOT a labeled stance clip.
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
    ('Neck',        'chest',    ['neck','head'], 'Y', None),
    ('Head',        'neck',     ['head'],        'Y', None),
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

# v3 relativization: AKI rotation channels are (near-)absolute segment
# orientations, so the hinge delta for a joint is its channel minus its
# PARENT's channel (both minus their stance values). The pelvis has no
# parent -- it is the root, and its channel is the body yaw.
#
# v3.1 correction (frame eyeball, 2026-11-20): subtract the parent's
# rotation ONLY when parent and child channels are the SAME KIND of
# angle. The pelvis channel is a YAW; the thigh channels are PITCH
# (the leg's forward swing). Subtracting the pelvis yaw from a thigh
# pitch is a category error -- in the Big Boot the pelvis yaws -57 deg
# (the attacker pivots into the kick) and v3's hip hinge collapsed from
# the true -79 deg to -22 deg, so the foot peaked at 0.33 m instead of
# face height and the kick vanished from the frames. The proximal LEG
# hinges therefore use raw - stance (the v2 formula: the thigh's own
# pitch excursion; the pelvis barely pitches, so the pelvis-pitch leak
# into the thigh channel is ~0). The proximal ARM hinges STAY
# relativized: the arm channel tracks the torso yaw (corr 0.95 with
# UpperBody in the clothesline) and all six arm-heavy moves read
# correctly under v3 -- including the full-spin Spinning Elbow, whose
# arm would break if the channel were pitch-like. Distal limbs stay
# relativized (both segments pitch-like: the relative angle IS the
# elbow/knee angle -- the standing knee's residual is only ~21 deg).
PARENT = {'LowerAb': 'Pelvis', 'UpperBody': 'LowerAb', 'Neck': 'UpperBody',
          'Head': 'Neck',
          'UpperLeftArm': 'UpperBody', 'LowerLeftArm': 'UpperLeftArm',
          'UpperRightArm': 'UpperBody', 'LowerRightArm': 'UpperRightArm',
          'LowerLeftLeg': 'UpperLeftLeg',
          'LowerRightLeg': 'UpperRightLeg'}
# NOTE: UpperLeftLeg/UpperRightLeg have NO parent entry (v3.1): their
# hinge is raw - stance. Do not re-add a Pelvis parent -- see above.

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


def _wrap_pi(a):
    """Wrap an angle to [-pi, pi] (kills ~360 deg branch offsets)."""
    return (a + math.pi) % (2 * math.pi) - math.pi


def fk_frame(rots, om_y, stance, sign=SIGN, mirror_right=MIRROR_RIGHT):
    """One frame of AKI rotations -> Bannon joint positions (dict)."""
    pts = {k: np.array(v, dtype=float) for k, v in REST.items()}
    # Root (v2): the WHOLE BODY rides the pelvis translation. v1 set only
    # pts['pelvis'][1] here, which stretched the spine by the full drop and
    # stranded the hips at REST height (see module docstring).
    dy = om_y * stance.scale_y - REST['pelvis'][1]
    for k in pts:
        pts[k][1] += dy
    # Pelvis yaw rotates the whole body about the pelvis point. Apply it
    # as a rotation of every other point around the pelvis position.
    # The pelvis channel is ABSOLUTE (the root yaw) -- never relativized,
    # never wrapped: a spin's yaw sweep is real motion.
    yaw = (rots['Pelvis'] - stance.rot['Pelvis']) * sign
    if abs(yaw) > 1e-9:
        R = rot_matrix('Y', yaw)
        c = pts['pelvis'].copy()
        for k in pts:
            if k != 'pelvis':
                pts[k] = c + R @ (pts[k] - c)
    # Hinges in hierarchy order (parents before children).
    # v3: hinge delta = (joint - parent) channel minus its stance value
    # -- the AKI channels are absolute orientations, and applying them
    # as relative hinges stacked the pelvis yaw into every torso joint
    # as forward pitch (the fold). Wrapped to [-pi, pi]: a relative
    # joint excursion past 180 deg is never anatomical.
    for aki, pivot, downstream, axis, side in HINGES:
        if aki == 'Pelvis':
            continue
        par = PARENT.get(aki)
        if par is not None:
            rel = (rots[aki] - rots[par]) - (stance.rot[aki] - stance.rot[par])
            d = _wrap_pi(rel) * sign
        else:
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


# Leg segment lengths (REST) for the floor-repair IK.
_THIGH = float(np.linalg.norm(np.array(REST['knL']) - np.array(REST['hipL'])))
_SHIN = float(np.linalg.norm(np.array(REST['ftL']) - np.array(REST['knL'])))
_FLOOR_Y = 0.05   # REST foot height: the mat surface for a planted foot


def _two_bone_knee(hip, foot, l1, l2, pole):
    """Knee position for a 2-bone leg (hip -> knee -> foot).

    Analytic solution: the knee sits on the circle where the two segment
    spheres meet, on the pole side of the hip->foot axis. `pole` is the
    bend direction (knees point forward, +X, in Bannon local space).
    If the foot is out of reach the leg extends straight at it (knee on
    the hip->foot line); if it is too close the knee folds to the
    minimum-reach sphere. Returns (knee, foot) with foot clamped to reach.
    """
    hip = np.asarray(hip, dtype=float)
    foot = np.asarray(foot, dtype=float)
    pole = np.asarray(pole, dtype=float)
    d_vec = foot - hip
    d = float(np.linalg.norm(d_vec))
    d_max = l1 + l2 - 1e-6
    d_min = abs(l1 - l2) + 1e-6
    if d > d_max:
        # Out of reach: straight leg toward the foot, foot at max reach.
        u = d_vec / d
        foot = hip + u * d_max
        d = d_max
        d_vec = foot - hip
    elif d < d_min:
        # Too close: push the foot out to minimum reach along the axis.
        u = d_vec / d if d > 1e-9 else np.array([1.0, 0.0, 0.0])
        foot = hip + u * d_min
        d = d_min
        d_vec = foot - hip
    u = d_vec / d
    # Pole component perpendicular to the hip->foot axis.
    p = pole - np.dot(pole, u) * u
    pn = float(np.linalg.norm(p))
    if pn < 1e-6:  # pole parallel to the axis: fall back to +X cross up
        p = np.array([1.0, 0.0, 0.0]) - np.dot([1.0, 0.0, 0.0], u) * u
        pn = float(np.linalg.norm(p))
        if pn < 1e-6:
            p = np.array([0.0, 0.0, 1.0]) - np.dot([0.0, 0.0, 1.0], u) * u
            pn = float(np.linalg.norm(p)) or 1.0
    p = p / pn
    a = (l1 * l1 - l2 * l2 + d * d) / (2 * d)   # hip->knee-plane distance
    h = math.sqrt(max(0.0, l1 * l1 - a * a))   # knee offset from the axis
    knee = hip + a * u + h * p
    return knee, foot


def _slew_pole(prev, target, max_deg=20.0):
    """Slerp `prev` toward `target` by at most `max_deg` (unit vectors).

    The IK pole is a direction, not a position: it may not teleport.
    A genuine knee-side change passes through the hip->foot axis over
    several frames, so a per-frame pole swing past ~20 deg is either
    noise (a near-axis FK knee, whose direction is meaningless) or the
    hip->foot axis itself whipping -- both spike the repaired knee
    (37EE f23/f24: 0.34-0.48 m out-and-back, a G2 failure). Slew-limiting
    the pole bounds the knee's per-frame move from pole changes to
    ~thigh_len * sin(20deg) ~= 0.15 m and makes the pole track genuine
    swings within a few frames (invisible at 60 fps). Opposite poles
    (angle ~180 deg) hold the previous pole: there is no defined slerp
    path, and the FK knee is on the axis anyway.
    """
    prev = np.asarray(prev, dtype=float)
    target = np.asarray(target, dtype=float)
    prev = prev / (np.linalg.norm(prev) or 1.0)
    target = target / (np.linalg.norm(target) or 1.0)
    cosang = max(-1.0, min(1.0, float(np.dot(prev, target))))
    ang = math.acos(cosang)
    if ang <= math.radians(max_deg) or ang < 1e-9:
        return target
    if ang > math.pi - 1e-6:
        return prev
    t = math.radians(max_deg) / ang
    s = math.sin(ang)
    out = (math.sin((1 - t) * ang) / s) * prev + (math.sin(t * ang) / s) * target
    return out / (np.linalg.norm(out) or 1.0)


def repair_floor(fr, prev_poles=None):
    """Plant sub-floor feet (v2 floor repair, legs only; v3 pole tracking).

    Mutates `fr` (a POSE_JOINTS dict of np arrays) in place. For each leg
    whose FK foot is below _FLOOR_Y, the foot is lifted to the mat keeping
    its FK x/z, and the knee is re-solved with 2-bone IK so the leg stays
    anatomically valid. The IK pole is the FK knee's own off-axis
    direction -- NOT a fixed +X -- so the repaired knee stays on the same
    side of the hip->foot axis as the FK knee: a fixed pole teleports the
    knee when the FK leg trails (381C f26: FK knee points -X, +X pole put
    the repaired knee 0.49 m away, a G2 spike). Feet at or above the floor
    are untouched. Returns the number of legs repaired.

    v3: the pole is TRACKED across frames (`prev_poles`, a dict the
    caller threads through fk_clip; mutated in place). Two guards:
      * weak signal: when the FK knee sits within 2 cm of the
        hip->foot axis its direction is noise (37EE f24: 1.3 cm
        off-axis, pole pointing -Z while its neighbours point +Y) --
        the previous pole is held instead.
      * slew limit: the pole may swing at most 20 deg/frame toward
        the FK pole (see _slew_pole). Without this the pole flips
        sides when the pelvis is near the floor and the legs are
        near full extension, teleporting the repaired knee out and
        back within two frames (37EE f23/f24 under v3's relativized
        legs). Unrepaired legs still update the tracker with their
        FK pole (when the signal is strong), so the tracker follows
        the leg's real bend side between repairs. A single-arg call
        (prev_poles=None) behaves exactly like v2.
    """
    if prev_poles is None:
        prev_poles = {}
    n = 0
    for leg, (hip_j, kn_j, ft_j) in (
            ('L', ('hipL', 'knL', 'ftL')), ('R', ('hipR', 'knR', 'ftR'))):
        # FK pole: the FK knee's direction off the hip->foot axis.
        # (For an unrepaired leg the target is the FK foot itself; the
        # pole still tracks the leg's bend side for later frames.)
        tgt_y = _FLOOR_Y if fr[ft_j][1] < _FLOOR_Y else fr[ft_j][1]
        target = np.array([fr[ft_j][0], tgt_y, fr[ft_j][2]])
        axis = target - fr[hip_j]
        alen = float(np.linalg.norm(axis))
        fk_pole, off_mag = None, 0.0
        if alen > 1e-9:
            u = axis / alen
            off = fr[kn_j] - fr[hip_j] - np.dot(fr[kn_j] - fr[hip_j], u) * u
            off_mag = float(np.linalg.norm(off))
            if off_mag > 1e-3:
                fk_pole = off / off_mag
        if fr[ft_j][1] >= _FLOOR_Y:
            # Unrepaired: keep the tracker warm with a strong FK signal.
            if fk_pole is not None and off_mag >= 0.02:
                prev_poles[leg] = fk_pole
            continue
        if fk_pole is None or off_mag < 0.02:
            # Weak signal: hold the previous pole (or +X on first use).
            pole = prev_poles.get(leg, np.array([1.0, 0.0, 0.0]))
        elif leg in prev_poles:
            pole = _slew_pole(prev_poles[leg], fk_pole)
        else:
            pole = fk_pole
        knee, foot = _two_bone_knee(fr[hip_j], target, _THIGH, _SHIN, pole)
        fr[kn_j] = knee
        fr[ft_j] = foot
        prev_poles[leg] = pole
        n += 1
    return n


def fk_clip(clip, stance, sign=SIGN, mirror_right=MIRROR_RIGHT):
    rots = unwrap_rotations(clip)
    om_y = despike_121(clip[:, J['OverallMovement'], 1].astype(float))
    n = clip.shape[0]
    frames = []
    prev_poles = {}  # v3: thread the IK pole tracker across frames
    for f in range(n):
        rf = {k: v[f] for k, v in rots.items()}
        fr = fk_frame(rf, om_y[f], stance, sign, mirror_right)
        repair_floor(fr, prev_poles)  # v2: plant sub-floor feet (legs only)
        frames.append(fr)
    return frames


def author_clip(frames, fid, anim_id=None, fps=FPS, extra_meta=None):
    """Frames -> Bannon clip JSON (same schema as assets/moves/clips/*)."""
    keys = []
    for i, fr in enumerate(frames):
        pose = {j: [round(float(x), 4) for x in fr[j]] for j in POSE_JOINTS}
        keys.append({'t': round(i / fps, 4), 'pose': pose})
    meta = {'file_id': f'0x{fid.upper()}', 'fps': fps,
            'bank': 'VPW2 W2 decode (6,291 clips, western-heart teardown/virtual-pro-wrestling-2/animations, commit fd055e8b)',
            'converter': 'tools/aki/aki_to_bannon.py v3.1 adapted for VPW2 (stance 1A92; same FK, see vpw2_to_bannon.py header)',
            'root': 'OM-y pelvis height, whole body rides; OM-x/z dropped (v1)',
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
    v3 refines the spike rule: a direction reversal alone is NOT a
    spike -- the apex of a fast whip reverses direction legitimately
    (Spinning Elbow haR: up 0.28 m to the strike's peak, then down
    0.28 m; the hand's 2-frame displacement is 0.25 m of continued
    motion, not a return). A spike is out-AND-BACK: the joint must
    also return to near where it started (|p[f+1] - p[f-1]| small
    against the path it took). The 37EE pole-flip spikes still trip
    the refined rule (out 0.34 m, back 0.47 m, net displacement 0.13 m
    vs a 0.81 m path); the whip apex does not.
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
            # AND back to near the start (out-and-back; a whip apex
            # reverses direction but keeps travelling -- see docstring).
            for f in range(len(steps) - 1):
                if mags[f] > 0.25 and mags[f + 1] > 0.25:
                    cos = float(np.dot(steps[f], steps[f + 1])
                                / (mags[f] * mags[f + 1]))
                    net = float(np.linalg.norm(P[j][f + 2] - P[j][f]))
                    if cos < -0.5 and net < 0.25 * (mags[f] + mags[f + 1]):
                        ok = False
                        msgs.append(f'{fid} f{f + 1} {j} spike: {mags[f]:.2f}m '
                                    f'then {mags[f + 1]:.2f}m back (cos {cos:.2f}, '
                                    f'net {net:.2f}m)')
        rots = unwrap_rotations(clip)
        for name, s in rots.items():
            jumps = np.abs(np.diff(s))
            if jumps.size and jumps.max() > math.pi:  # >180 deg/frame
                ok = False
                msgs.append(f'{fid} {name} unwrap jump {jumps.max():.2f} rad')
    return ok, msgs or [f'no spikes, no unwrap jumps; max step {worst:.3f} m '
                        f'({worst_at}) -- sustained fast motion, see docstring']


def gate_g3(bank_dir, stance, **kw):
    """Rock Bottom FK shows the move: pelvis arc + forward chest pitch."""
    clip = load_clip(bank_dir, '37FA')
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
    # v2 threshold 0.03 (was 0.05): the v1 value was stretch-inflated --
    # v1's gain (0.166) came from f52, where the pelvis sat at 0.283 and
    # the chest lever was 1.017 m vs the true 0.40 (2.5x inflation). The
    # true forward-lean gain is 0.035 at the setup (f2); the gate's intent
    # is unchanged, only the number is honest.
    if lean.max() - lean[0] < 0.03:
        ok = False
        msgs.append(f'chest forward lean gain {lean.max()-lean[0]:.3f} m (want >=0.03)')
    # no floor penetration at any point
    min_y = min(float(fr[j][1]) for fr in frames for j in ('ftL', 'ftR'))
    if min_y < -0.05:
        ok = False
        msgs.append(f'feet sink to {min_y:.3f} m (want >=-0.05)')
    return ok, msgs or [
        f'pelvis {py[0]:.2f} -> peak {py.max():.2f} (f{int(np.argmax(py))}) '
        f'-> {py[-1]:.2f}; lean gain {lean.max()-lean[0]:.2f} m; '
        f'min foot y {min_y:.3f}']


def gate_g4(bank_dir, stance, fid='3BBA', **kw):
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


def gate_g5(bank_dir, stance, **kw):
    """Axis/mirror check. Forward axis via the spear's OM-x travel;
    handedness has no labeled ground truth in the bank (see module
    docstring) and is reported UNVERIFIED, not passed."""
    clip = load_clip(bank_dir, '3BBA')
    om = clip[:, J['OverallMovement'], :].astype(int)
    # OM-x/z are [2 flag bits][10-bit unsigned position]; the low 10
    # bits are the smooth travel signal (verified 2026-11-19).
    x10 = om[:, 0] & 0x3FF
    z10 = om[:, 2] & 0x3FF
    msgs = [f'spear OM-x travel {x10.min()}->{x10.max()} (+{x10.max()-x10.min()} units, forward)',
            f'spear OM-z drift {z10.min()}->{z10.max()} (lateral, small)',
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


def gate_g6(bank_dir, stance, fids=None, **kw):
    """v2 geometry: bone lengths preserved, feet above the floor, hips ride
    the pelvis. v1 FAILED this gate on every clip with a pelvis excursion
    (spear frame 13: pelvis->chest 0.92 m vs 0.40 REST, hips at 0.885 while
    the pelvis sat at 0.37) -- the stretch the engine's physics then fought.
    """
    if fids is None:
        fids = ['2DD9', '3BBA', '3BB9', '37FA', '37EE', '381C']
    ok, msgs = True, []
    worst_stretch, worst_at = 0.0, None
    worst_sink, sink_at = 0.0, None
    worst_hip, hip_at = 0.0, None
    for fid in fids:
        clip = load_clip(bank_dir, fid)
        frames = fk_clip(clip, stance, **kw)
        for f, fr in enumerate(frames):
            for a, b in BONES:
                rest = float(np.linalg.norm(np.array(REST[a]) - np.array(REST[b])))
                got = float(np.linalg.norm(fr[a] - fr[b]))
                err = abs(got - rest)
                if err > worst_stretch:
                    worst_stretch, worst_at = err, f'{fid} f{f} {a}->{b} {got:.3f} vs REST {rest:.3f}'
                if err > 0.02:
                    ok = False
                    msgs.append(f'{fid} f{f} {a}->{b} stretched {got:.3f} m (REST {rest:.3f})')
            for foot in ('ftL', 'ftR'):
                if fr[foot][1] < -0.01:
                    ok = False
                    msgs.append(f'{fid} f{f} {foot} below floor y={fr[foot][1]:.3f}')
                if fr[foot][1] < worst_sink:
                    worst_sink, sink_at = float(fr[foot][1]), f'{fid} f{f} {foot}'
            # Hips ride the pelvis: hip y == pelvis y + (REST hip y - REST pelvis y).
            for hip in ('hipL', 'hipR'):
                want = fr['pelvis'][1] + (REST[hip][1] - REST['pelvis'][1])
                err = abs(fr[hip][1] - want)
                if err > worst_hip:
                    worst_hip, hip_at = err, f'{fid} f{f} {hip}'
                if err > 0.02:
                    ok = False
                    msgs.append(f'{fid} f{f} {hip} y={fr[hip][1]:.3f} (pelvis rides at {want:.3f})')
    msgs.append(f'worst bone-length err {worst_stretch:.4f} m ({worst_at}); '
                f'lowest foot y {worst_sink:.3f} ({sink_at}); '
                f'worst hip-ride err {worst_hip:.4f} m ({hip_at})')
    return ok, msgs


def posture_metrics(frames):
    """S4 posture metrics on FK frames (the easymoves definitions, from
    the harness frame verdicts 2026-11-20). fold = head below chest -
    0.05 m; worst pitch = max angle of the pelvis->chest vector from
    vertical; hdlow = head < 1.0 m while pelvis > 0.8 m; fly2 = both
    feet > 0.5 m while pelvis > 0.85 m. Returns a dict of counts."""
    n = len(frames)
    fold = hdlow = fly2 = 0
    worst_pitch = 0.0
    for fr in frames:
        if fr['head'][1] < fr['chest'][1] - 0.05:
            fold += 1
        if fr['head'][1] < 1.0 and fr['pelvis'][1] > 0.8:
            hdlow += 1
        if fr['ftL'][1] > 0.5 and fr['ftR'][1] > 0.5 and fr['pelvis'][1] > 0.85:
            fly2 += 1
        v = fr['chest'] - fr['pelvis']
        vn = float(np.linalg.norm(v))
        if vn > 1e-9:
            ang = math.degrees(math.acos(max(-1.0, min(1.0, v[1] / vn))))
            worst_pitch = max(worst_pitch, ang)
    return {'fold': fold, 'n': n, 'fold_pct': 100.0 * fold / n,
            'worst_pitch': worst_pitch, 'hdlow': hdlow, 'fly2': fly2}


# G7 clip set: (file_id, name, gated?). Standing strikes are GATED --
# they must stay upright (a strike that folds is not a strike). Throws,
# dives, ground attacks and receivers are REPORTED, never gated: they
# fold/fly legitimately (a dive is horizontal by design; a thrown man
# tumbles). The gate threshold (fold/hdlow > 25% of keys) is the
# easymoves S4 calibration: it catches 8 of the 9 v2-broken strikes.
G7_CLIPS = [
    ('3445', 'Clothesline P1', True),
    ('3B69', 'Clothesline from Hell P1', True),
    ('3781', 'Lariat P1', True),
    ('3AC5', 'Big Boot', True),
    ('3499', 'Running Knee P1', True),
    ('3B49', 'Downward Elbow', True),
    ('332F', 'Straight Punch', True),
    ('3ABF', 'Spinning Elbow', True),
    ('3B3E', 'Back Elbow', True),
    ('3BBE', 'Flying Lariat P1', False),   # dive: horizontal is the move
    ('409D', 'Elbow Drop P1', False),      # ground attack: leap + drop
    ('3BBA', 'Gore (spear)', False),       # launch is horizontal by design
    ('37FA', 'Rock Bottom', False),        # throw
    ('3326', 'Hook Punch', True),
    ('332D', 'Jab', True),
    ('3B5D', 'Uppercut', True),
]


def gate_g7(bank_dir, stance, **kw):
    """v3 posture: no torso folds on standing strikes. The S3 spike
    check does NOT catch posture defects -- a smooth torso fold is not
    a spike -- so G7 measures the fold directly (see posture_metrics).
    v2 FAILED this gate on every yaw-dominant strike (clothesline 61%
    folded, worst pitch 139 deg); v3 must hold 0 folded keys on the
    gated set. Throws/dives/receivers are reported, never gated."""
    ok, msgs = True, []
    for fid, name, gated in G7_CLIPS:
        clip = load_clip(bank_dir, fid)
        frames = fk_clip(clip, stance, **kw)
        m = posture_metrics(frames)
        tag = 'GATED' if gated else 'report'
        msgs.append(f"{name} ({fid}): fold {m['fold']}/{m['n']} "
                    f"({m['fold_pct']:.0f}%) pitch {m['worst_pitch']:.0f}deg "
                    f"hdlow {m['hdlow']} fly2 {m['fly2']} [{tag}]")
        if gated and (m['fold_pct'] > 25.0 or 100.0 * m['hdlow'] / m['n'] > 25.0):
            ok = False
            msgs.append(f'  ^ FAILS G7: standing strike folds '
                        f'({m["fold_pct"]:.0f}% keys / hdlow {m["hdlow"]}/{m["n"]})')
    return ok, msgs


GATES = [('G1 stance', gate_g1), ('G2 temporal', None), ('G3 Rock Bottom',
         gate_g3), ('G4 round-trip', gate_g4), ('G5 axis/mirror', gate_g5),
        ('G6 geometry', gate_g6), ('G7 posture', gate_g7)]


def run_gates(bank_dir, sign=SIGN, mirror_right=MIRROR_RIGHT, verbose=True):
    stance = StanceRef(bank_dir)
    kw = {'sign': sign, 'mirror_right': mirror_right}
    results = {}
    ok1, m1 = gate_g1(bank_dir, stance, **kw)
    results['G1'] = (ok1, m1)
    ok2, m2 = gate_g2(bank_dir, stance,
                      ['2DD9', '3BBA', '37FA', '2E3F', '37EE', '381C'], **kw)
    results['G2'] = (ok2, m2)
    ok3, m3 = gate_g3(bank_dir, stance, **kw)
    results['G3'] = (ok3, m3)
    ok4, m4 = gate_g4(bank_dir, stance, **kw)
    results['G4'] = (ok4, m4)
    ok5, m5 = gate_g5(bank_dir, stance, **kw)
    results['G5'] = (ok5, m5)
    ok6, m6 = gate_g6(bank_dir, stance, **kw)
    results['G6'] = (ok6, m6)
    ok7, m7 = gate_g7(bank_dir, stance, **kw)
    results['G7'] = (ok7, m7)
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
    ap.add_argument('--verify', action='store_true', help='run gates G1-G7')
    ap.add_argument('--sweep', action='store_true',
                    help='run gates under all 4 sign/mirror combos')
    ap.add_argument('--render', metavar='PNG',
                    help='render stick figures of FID to PNG')
    ap.add_argument('--sign', type=int, default=SIGN, choices=[1, -1])
    ap.add_argument('--mirror', action='store_true',
                    help='mirror right-side hinge signs')
    args = ap.parse_args()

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
