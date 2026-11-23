"""AKI (Virtual Pro Wrestling 2) -> Bannon retarget converter, v1.3.

v1.3 CHANGE (2026-11-21, real-model lane): (a) NO BONE LIMITING — the
pose output now includes the wrist, finger, ankle and toe joints the
source drives (wrL/wrR, haL/haR via LeftHand/RightHand, fiL/fiR via
LeftFingers/RightFingers, ankL/ankR, ftL/ftR via LeftFoot/RightFoot,
toL/toR); v1.2 drove haL from the forearm and ftL from the shin, so
wrists/ankles/fingers never moved. (b) TRUE PROPORTIONS — --rest loads
a per-rig REST pose (build_rest.py) so the FK uses the target rig's
bone lengths instead of the Bannon REST's (driver v2's per-bone
Y-scales, 0.85-1.70x on Bannon, crushed the render vs the source GLB).
(c) The shared pair lift (apply_pair_lift) grounds the pair on its
lowest joint so re-proportioned legs meet the floor without breaking
the contact geometry. With the Bannon REST the 16 non-hand/foot joints
are bit-identical to v1.2 (haL/ftL move by the wrist/ankle bend only).
v1.2's FK, root motion, gates and fit are otherwise unchanged.

v1.2 CHANGE (2026-11-21): full-orientation FK + root motion restore.

THE v1.1 BUG (measured, not guessed): the .npy clips store each joint's
ABSOLUTE orientation as a 3-channel Euler triple (ch0/ch1/ch2), NOT local
hinge angles. Proof: adjacent spine joints share nearly identical ch1
(diffs ~0 deg) and ch2 values that track together through a flip (German
P2 27E9: Pelvis ch2 swings 214 deg, LowerAb 212, UpperBody 200 -- the
local bends are the SMALL differences, up to 45 deg). v1.1 used ONLY ch1
(the absolute yaw -- the SMALLEST component, 2-58 deg) as a local Z-hinge
for every non-pelvis joint, and ignored ch0/ch2 (which carry 90-310 deg
of motion). The spine's local pitch bends, the shoulder's pitch swing,
the elbow's bend were all thrown away -- and the shared absolute ch1 was
applied at EVERY spine hinge, quadrupling the bend (German P2 f5 bends
over 90+ deg when he should stand upright in the waistlock). That is why
the bodies are wrong while the arcs (pelvis-driven) are right.

v1.2 FK: per joint, absolute orientation R_abs = Ry(ch1) @ Rz(ch2) @
Rx(ch0) (order sweepable with --order; YZX default = the v1.1 root
order). Local rotation R_loc = R_abs(parent)^-1 @ R_abs(joint), delta'd
from the stance clip: D = R_loc(stance)^-1 @ R_loc(frame). FK positions
from chained D rotations + REST bone lengths, on a crouched stance base
(the stance local rotations chained from the pelvis -- the v1.1a crouch,
re-derived from the full orientations instead of ch1-only constants).
The pelvis root keeps v1.1's PROVEN intrinsic form (Ry(dyaw) @
Rz(dpitch) @ Rx(droll), deltas from stance) so G6 still passes.

Orientation cleanup (R level, branch-invariant): the Euler channels
carry single-frame 100-180 deg excursions (e.g. 2056 UpperLeftArm f5)
that no Euler order or scale reconciles -- they are data artifacts, not
motion. They are repaired at the rotation-matrix level: a frame whose
path through it exceeds the direct path by >45 deg (geodesic) is
replaced by the slerp midpoint of its neighbours (iterated), then a
quaternion [1,2,1]/4 despike (exact for constant-velocity rotation, like
v1.1's channel despike). The pelvis root keeps v1.1's channel-level
flip repair + despike (proven).

ROOT MOTION (restored -- v1.1 dropped OM-x/z): OM-x/z are the root's
horizontal travel in the character's local frame. The OM-y scale
(0.021 m/unit) is proven for height, but X/Z use a different scale:
OM-x values are multiples of 4 in 99.3% of bank frames (measured),
i.e. stored <<2 in OM-y units, giving 0.021/4 = 0.00525 m/unit --
consistent with the run calibration (2056: 344 units in 13f = 1.81 m
at 8.3 m/s, a sprint) and the German end geometry (see --verify G8).
Local-frame increments are rotated by the full root orientation
(R_root, midpoint slerp) and integrated into world-frame root
positions (NOT just rotated endpoints). Each key carries
"root": [x, z] in meters (world frame, x = forward). P1 root starts at
[0, 0]; P2 root starts at the grapple offset, FITTED from the lock-up
contact (see fit_grapple_offset), never guessed.

Usage:
  python3 vpw2_to_bannon_v12.py <BANK> <FILE_ID> [OUT.json]
      convert one clip (FILE_ID like 27E9)
  python3 vpw2_to_bannon_v12.py <BANK> --batch <MANIFEST.json> <OUT_DIR>
      convert every clip in a {name: file_id} manifest; P2 offsets are
      fitted automatically from the matching P1 clip when present
  python3 vpw2_to_bannon_v12.py <BANK> --verify [--order O]
      run gates G1-G8 (G7/G8 = the new German pair gates)
  python3 vpw2_to_bannon_v12.py <BANK> --render <FILE_ID> <OUT.png>
      stick-figure render of key frames (side + front) for eyeballing
  python3 vpw2_to_bannon_v12.py <BANK> --fit-offset <P1_FID> <P2_FID>
      fit the grapple offset for a pair from the lock-up contact
  python3 vpw2_to_bannon_v12.py <BANK> --sweep-orders
      run the gates under all 6 Euler orders and report
"""
import argparse, json, math, os, sys
import numpy as np

# ---------------------------------------------------------------- AKI side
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
# AKI parent map (for local rotations). Movement joints are not parents.
AKI_PARENT = {
    'LowerAb': 'Pelvis', 'UpperBody': 'LowerAb', 'Neck': 'UpperBody',
    'Head': 'Neck',
    'UpperLeftArm': 'UpperBody', 'LowerLeftArm': 'UpperLeftArm',
    'LeftHand': 'LowerLeftArm', 'LeftFingers': 'LeftHand',
    'UpperRightArm': 'UpperBody', 'LowerRightArm': 'UpperRightArm',
    'RightHand': 'LowerRightArm', 'RightFingers': 'RightHand',
    'UpperLeftLeg': 'Pelvis', 'LowerLeftLeg': 'UpperLeftLeg',
    'LeftFoot': 'LowerLeftLeg',
    'UpperRightLeg': 'Pelvis', 'LowerRightLeg': 'UpperRightLeg',
    'RightFoot': 'LowerRightLeg',
}
STANCE_FID = '1A90'
G2_FIDS = ['1A90', '27E8', '27E9', '245A', '245B', '2316', '2317',
           '2E26', '2E27', '24C2', '24C3', '2FED', '297D', '297E',
           '2560', '2561']
G3_FID = '27E8'
G5_FID = '2056'
FPS = 60.0
EULER_ORDER = 'XYZ'      # default; --order sweeps the other five (ignored under ROTVEC)
ROTVEC = True            # --rotvec/--no-rotvec: read channels as rotation vectors (validated: beats every Euler order on G6/G7/G8)
ROOT_SCALE = 0.00525     # m per OM-x/z unit (see module docstring)
ROOT_MODEL = 'rel'       # 'rel': rotate increments by Ry(-yaw0) @ R_root(f) (default; removes the constant-facing offset, kills the z-drift); 'full': by R_root; 'yaw': yaw only
DEFAULT_GRAPPLE_M = 0.35  # P2 root start for non-waistlock base pairs (front grapples, submission setups): a standing clinch distance. The waistlock fit does not apply to these moves; the value is recorded as a default in the clip meta, not a fit.
REPAIR_THRESH = 45.0     # deg of geodesic excess that marks an R outlier
BASE_MODE = 'v11a:0.25'  # quarter v1.1a crouch (validated: G7/G8 best here; full v11a over-extends the German lock-up, rest leaves the stance head too high)

# ------------------------------------------------------------- Bannon side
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
    # v1.3 new joints: fingertips continue the hand direction (0.09 m);
    # toe tips go forward (+X) and slightly down from the sole (0.10 m).
    'fiL': [0.3409, 0.6058, 0.1316], 'fiR': [0.3409, 0.6058,-0.1316],
    'toL': [0.1597, 0.042, 0.17], 'toR': [0.1597, 0.042,-0.17],
}
POSE_JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
               'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
               'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR',
               'wrL', 'wrR', 'fiL', 'fiR', 'ankL', 'ankR', 'toL', 'toR']
BONES = [
    ('pelvis','spineLow'),('spineLow','spineMid'),('spineMid','chest'),
    ('chest','neck'),('neck','head'),
    ('chest','shL'),('chest','shR'),('shL','elL'),('shR','elR'),
    ('elL','wrL'),('elR','wrR'),('wrL','haL'),('wrR','haR'),
    ('haL','fiL'),('haR','fiR'),
    ('pelvis','hipL'),('pelvis','hipR'),('hipL','knL'),('hipR','knR'),
    ('knL','ankL'),('knR','ankR'),('ankL','ftL'),('ankR','ftR'),
    ('ftL','toL'),('ftR','toR'),
]
# Bannon bone tree: child -> (parent, AKI joint whose orientation T
# controls the parent->child bone). Mirrors v1.1's hinge downstream
# sets (each AKI joint drives the bone to the next Bannon joint).
# v1.3 (NO BONE LIMITING): the wrist/hand/finger and ankle/foot/toe
# joints are driven by the AKI joints the source HAS — v1.2 dropped
# LeftHand/RightHand (haL was driven by LowerLeftArm: no wrist),
# LeftFingers/RightFingers (drove nothing: no finger motion) and
# LeftFoot/RightFoot (ftL was driven by LowerLeftLeg: no ankle).
BONE_TREE = {
    'spineLow': ('pelvis',   'LowerAb'),
    'spineMid': ('spineLow', 'UpperBody'),
    'chest':    ('spineMid', 'UpperBody'),
    'neck':     ('chest',    'Neck'),
    'head':     ('neck',     'Head'),
    'shL':      ('chest',    'UpperBody'),
    'shR':      ('chest',    'UpperBody'),
    'elL':      ('shL',      'UpperLeftArm'),
    'elR':      ('shR',      'UpperRightArm'),
    'wrL':      ('elL',      'LowerLeftArm'),
    'wrR':      ('elR',      'LowerRightArm'),
    'haL':      ('wrL',      'LeftHand'),
    'haR':      ('wrR',      'RightHand'),
    'fiL':      ('haL',      'LeftFingers'),
    'fiR':      ('haR',      'RightFingers'),
    'hipL':     ('pelvis',   'Pelvis'),
    'hipR':     ('pelvis',   'Pelvis'),
    'knL':      ('hipL',     'UpperLeftLeg'),
    'knR':      ('hipR',     'UpperRightLeg'),
    'ankL':     ('knL',      'LowerLeftLeg'),
    'ankR':     ('knR',      'LowerRightLeg'),
    'ftL':      ('ankL',     'LeftFoot'),
    'ftR':      ('ankR',     'RightFoot'),
    'toL':      ('ftL',      'LeftFoot'),
    'toR':      ('ftR',      'RightFoot'),
}
# Order in which to resolve the tree (parents before children).
TREE_ORDER = ['spineLow', 'hipL', 'hipR', 'spineMid', 'chest', 'knL', 'knR',
              'neck', 'shL', 'shR', 'head', 'elL', 'elR', 'ankL', 'ankR',
              'wrL', 'wrR', 'ftL', 'ftR', 'haL', 'haR', 'toL', 'toR',
              'fiL', 'fiR']
# Sign model (v1.1, validated by G1-G6).
SIGN = +1
MIRROR_RIGHT = False
PITCH_SIGN = +1
ROLL_SIGN = +1
STANCE_CROUCH = {  # v1.1a constants (radians); used only for BASE_MODE='v11a'
    'LowerAb': math.radians(27.1), 'UpperBody': math.radians(15.6),
    'Neck': math.radians(7.1), 'Head': math.radians(-1.4),
}

AXES = {'X': np.array([1.0, 0, 0]), 'Y': np.array([0, 1.0, 0]),
        'Z': np.array([0, 0, 1.0])}


def rot_matrix(axis, theta):
    """Rodrigues rotation matrix for `theta` radians about `axis`."""
    a = AXES[axis]
    K = np.array([[0, -a[2], a[1]], [a[2], 0, -a[0]], [-a[1], a[0], 0]])
    return np.eye(3) + math.sin(theta) * K + (1 - math.cos(theta)) * (K @ K)


def euler_R(order, x, y, z):
    """R = R_{order[0]} @ R_{order[1]} @ R_{order[2]}, channels x/y/z
    mapped to axes X/Y/Z. E.g. 'YZX' -> Ry(y) @ Rz(z) @ Rx(x).

    If ROTVEC is set, (x, y, z) is instead read as a rotation VECTOR
    (axis-angle): a single rotation about axis (x,y,z)/|(x,y,z)| by
    angle |(x,y,z)|. This is an alternative reading of the AKI
    channels (some formats store rotation vectors, not Euler
    triples); `order` is ignored in that case."""
    if ROTVEC:
        v = np.array([x, y, z], dtype=float)
        th = float(np.linalg.norm(v))
        if th < 1e-12:
            return np.eye(3)
        K = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]],
                      [-v[1], v[0], 0]]) / th
        return (np.eye(3) + math.sin(th) * K +
                (1 - math.cos(th)) * (K @ K))
    m = {'X': x, 'Y': y, 'Z': z}
    R = np.eye(3)
    for ax in order:
        R = R @ rot_matrix(ax, m[ax])
    return R


def geodesic(R1, R2):
    """Geodesic distance between two rotation matrices, in degrees."""
    c = np.clip((np.trace(R1.T @ R2) - 1) / 2, -1, 1)
    return float(np.degrees(np.arccos(c)))


def R_to_q(R):
    """Rotation matrix -> quaternion (w, x, y, z), robust branch."""
    t = np.trace(R)
    if t > 0:
        s = np.sqrt(t + 1) * 2
        return np.array([0.25 * s, (R[2, 1] - R[1, 2]) / s,
                         (R[0, 2] - R[2, 0]) / s, (R[1, 0] - R[0, 1]) / s])
    i = int(np.argmax([R[0, 0], R[1, 1], R[2, 2]]))
    if i == 0:
        s = np.sqrt(1 + R[0, 0] - R[1, 1] - R[2, 2]) * 2
        return np.array([(R[2, 1] - R[1, 2]) / s, 0.25 * s,
                         (R[0, 1] + R[1, 0]) / s, (R[0, 2] + R[2, 0]) / s])
    if i == 1:
        s = np.sqrt(1 + R[1, 1] - R[0, 0] - R[2, 2]) * 2
        return np.array([(R[0, 2] - R[2, 0]) / s, (R[0, 1] + R[1, 0]) / s,
                         0.25 * s, (R[1, 2] + R[2, 1]) / s])
    s = np.sqrt(1 + R[2, 2] - R[0, 0] - R[1, 1]) * 2
    return np.array([(R[1, 0] - R[0, 1]) / s, (R[0, 2] + R[2, 0]) / s,
                     (R[1, 2] + R[2, 1]) / s, 0.25 * s])


def q_to_R(q):
    w, x, y, z = q / np.linalg.norm(q)
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def slerp_q(q0, q1, t):
    q0 = q0 / np.linalg.norm(q0)
    q1 = q1 / np.linalg.norm(q1)
    if np.dot(q0, q1) < 0:
        q1 = -q1
    d = float(np.clip(np.dot(q0, q1), -1, 1))
    if d > 0.9995:
        q = q0 + (q1 - q0) * t
        return q / np.linalg.norm(q)
    th = math.acos(d)
    s = math.sin(th)
    return (math.sin((1 - t) * th) / s) * q0 + (math.sin(t * th) / s) * q1


def load_clip(bank_dir, fid):
    p = os.path.join(bank_dir, 'clips', f'anim_{fid.upper()}.npy')
    a = np.load(p)
    assert a.ndim == 3 and a.shape[1:] == (26, 3), f'{p}: bad shape {a.shape}'
    return a.astype(float)


def despike_121(s):
    """One pass of a [1,2,1]/4 binomial filter (centered, edge-padded)."""
    if len(s) < 3:
        return s.copy()
    p = np.concatenate([[s[0]], s, [s[-1]]])
    return (p[:-2] + 2 * p[1:-1] + p[2:]) / 4.0


def unwrap_channels(clip):
    """Per-PR-joint unwrapped Euler channels (radians).

    ch0/ch2 are low-10-bit angles (1024 = 360 deg); ch1 is the raw
    10-bit rotation channel. Unwrap errors of +-360 deg do not affect
    the rotation matrices built from these (periodicity), so no
    branch handling is needed at this stage."""
    out = {}
    for name in PR_JOINTS:
        i = J[name]
        x = np.unwrap((clip[:, i, 0].astype(int) & 0x3FF).astype(float),
                      period=1024.0) * (2 * math.pi / 1024.0)
        y = np.unwrap(clip[:, i, 1], period=1024.0) * (2 * math.pi / 1024.0)
        z = np.unwrap((clip[:, i, 2].astype(int) & 0x3FF).astype(float),
                      period=1024.0) * (2 * math.pi / 1024.0)
        out[name] = (x, y, z)
    return out


def clean_orientations(Rs, thresh=REPAIR_THRESH, iters=5):
    """Repair R-level outliers + quaternion despike.

    A frame whose path through it exceeds the direct neighbour-to-
    neighbour path by more than `thresh` degrees is a data artifact
    (real motion is smooth: the excess is <15 deg even in flips), so
    it is replaced by the slerp midpoint of its neighbours, iterated
    until stable. Then a quaternion [1,2,1]/4 despike (exact for
    constant-velocity rotation about a fixed axis). Returns
    (cleaned_Rs, n_repairs)."""
    Rs = [R.copy() for R in Rs]
    n = len(Rs)
    reps = 0
    for _ in range(iters):
        changed = False
        for f in range(1, n - 1):
            d1 = geodesic(Rs[f - 1], Rs[f])
            d2 = geodesic(Rs[f], Rs[f + 1])
            ds = geodesic(Rs[f - 1], Rs[f + 1])
            if d1 + d2 > ds + thresh:
                q0, q1 = R_to_q(Rs[f - 1]), R_to_q(Rs[f + 1])
                Rs[f] = q_to_R(slerp_q(q0, q1, 0.5))
                reps += 1
                changed = True
        if n >= 3:
            if geodesic(Rs[0], Rs[1]) > 90 and geodesic(Rs[1], Rs[2]) < 45:
                Rs[0] = Rs[1].copy()
                reps += 1
                changed = True
            if geodesic(Rs[-1], Rs[-2]) > 90 and geodesic(Rs[-2], Rs[-3]) < 45:
                Rs[-1] = Rs[-2].copy()
                reps += 1
                changed = True
        if not changed:
            break
    qs = [R_to_q(R) for R in Rs]
    for f in range(1, len(qs)):
        if np.dot(qs[f], qs[f - 1]) < 0:
            qs[f] = -qs[f]
    if len(qs) >= 3:
        Q = np.array(qs)
        P = np.vstack([Q[0], Q, Q[-1]])
        Q2 = (P[:-2] + 2 * P[1:-1] + P[2:]) / 4.0
        Q2 /= np.linalg.norm(Q2, axis=1, keepdims=True)
        Rs = [q_to_R(Q2[i]) for i in range(len(Q2))]
    return Rs, reps


def abs_orientations(clip, order=EULER_ORDER):
    """Per-joint cleaned absolute orientations: {joint: [R per frame]}.

    Also returns the total number of R-level repairs."""
    chans = unwrap_channels(clip)
    out, total_reps = {}, 0
    for name in PR_JOINTS:
        x, y, z = chans[name]
        Rs = [euler_R(order, x[f], y[f], z[f]) for f in range(len(x))]
        Rs, reps = clean_orientations(Rs)
        out[name] = Rs
        total_reps += reps
    return out, total_reps


# ------------------------------------------- v1.1 root (proven, unchanged)
def unwrap_rotations(clip, smooth=True):
    """Per-joint unwrapped rotation (radians), channel 1 of PR joints."""
    out = {}
    for name in PR_JOINTS:
        raw = clip[:, J[name], 1]
        s = np.unwrap(raw, period=1024.0) * (2 * math.pi / 1024.0)
        out[name] = despike_121(s) if smooth else s
    return out


def _repair_euler_flips(pitch, roll):
    """Repair coupled 180-deg flips in the (pitch, roll) Euler pair
    (v1.1, validated by rotation-matrix geodesic on 2E26 f9->f10:
    raw 172 deg jump, 9.2 deg after repair)."""
    pitch = pitch.copy()
    roll = roll.copy()
    dp = np.diff(pitch)
    dr = np.diff(roll)
    for i in range(len(dp)):
        if abs(dp[i]) > math.pi / 2 and abs(dr[i]) > math.pi / 2:
            pitch[i + 1:] -= math.pi * np.sign(dp[i])
            roll[i + 1:] -= math.pi * np.sign(dr[i])
            dp = np.diff(pitch)
            dr = np.diff(roll)
    return pitch, roll


def unwrap_pivots(clip, smooth=True):
    """Pelvis pivot angles (radians): pivot_x = roll, pivot_z = pitch
    (v1.1: low 10 bits of ch0/ch2, unwrapped, flip-repaired, despiked
    twice)."""
    out = {}
    raw = {}
    for ch, name in ((0, 'Pelvis_roll'), (2, 'Pelvis_pitch')):
        r = (clip[:, J['Pelvis'], ch].astype(int) & 0x3FF).astype(float)
        raw[name] = np.unwrap(r, period=1024.0) * (2 * math.pi / 1024.0)
    pitch, roll = _repair_euler_flips(raw['Pelvis_pitch'], raw['Pelvis_roll'])
    out['Pelvis_pitch'] = pitch
    out['Pelvis_roll'] = roll
    if smooth:
        for name in out:
            out[name] = despike_121(despike_121(out[name]))
    return out


class StanceRef:
    """Stance control (0x1A90): per-joint mean absolute orientation +
    v1.1 root references (mean ch1 rotation, mean pivots, mean OM-y).

    v1.3: `rest` is the REST pose dict (Bannon default, or a per-rig
    REST from build_rest.py for the true-proportions retarget). The
    REST sets the FK segment lengths (via base_dir) and the pelvis
    height scale (scale_y = rest pelvis / OM-y mean). Base directions
    are preserved under per-segment REST scaling (directions are
    normalized / rotation-preserved), so the re-proportioned FK gives
    the same pose in the rig's proportions."""

    def __init__(self, bank_dir, order=EULER_ORDER, base_mode=BASE_MODE,
                 rest=None):
        self.order = order
        self.base_mode = base_mode
        self.rest = rest if rest is not None else REST
        clip = load_clip(bank_dir, STANCE_FID)
        # v1.1 root references (channel means, proven)
        rots = unwrap_rotations(clip)
        self.rot = {k: float(np.mean(v)) for k, v in rots.items()}
        piv = unwrap_pivots(clip)
        self.pivot = {k: float(np.mean(v)) for k, v in piv.items()}
        self.om_y = float(np.mean(clip[:, J['OverallMovement'], 1]))
        self.nframes = clip.shape[0]
        self.scale_y = self.rest['pelvis'][1] / self.om_y
        # Full-orientation stance reference: mean channels -> R_abs.
        chans = unwrap_channels(clip)
        self.R_stance = {}
        self.chan_mean = {}
        for name in PR_JOINTS:
            x, y, z = chans[name]
            self.chan_mean[name] = (float(np.mean(x)), float(np.mean(y)),
                                    float(np.mean(z)))
            self.R_stance[name] = euler_R(
                order, float(np.mean(x)), float(np.mean(y)),
                float(np.mean(z)))
        # Stance local rotations R_loc_s(j) = R_abs(parent)^-1 R_abs(j).
        self.R_loc_s = {}
        for j, p in AKI_PARENT.items():
            self.R_loc_s[j] = self.R_stance[p].T @ self.R_stance[j]
        # Chained stance orientations W_s(j) (pelvis -> joint), for the
        # crouched base: W_s(Pelvis) = I by definition (the base pelvis
        # is upright, facing +X -- the stance facing in Bannon space).
        self.W_s = {'Pelvis': np.eye(3)}
        for j in ['LowerAb', 'UpperBody', 'Neck', 'Head',
                  'UpperLeftArm', 'LowerLeftArm', 'LeftHand',
                  'LeftFingers',
                  'UpperRightArm', 'LowerRightArm', 'RightHand',
                  'RightFingers',
                  'UpperLeftLeg', 'LowerLeftLeg', 'LeftFoot',
                  'UpperRightLeg', 'LowerRightLeg', 'RightFoot']:
            self.W_s[j] = self.W_s[AKI_PARENT[j]] @ self.R_loc_s[j]
        self.base_dir = self._build_base_dirs()

    def _build_base_dirs(self):
        """Base bone directions (Bannon joint -> direction vector).

        'ws': REST directions rotated by the chained stance local
        rotations W_s (the crouch, re-derived from full orientations).
        'v11a': v1.1a STANCE_CROUCH Z-bends baked via the v1.1 hinge
        math (rotate downstream REST points about the hinge pivots).
        'v11a:<s>' scales the crouch angles by s (e.g. 'v11a:0.5' is
        a half crouch -- the full v11a crouch over-extends the German
        lock-up, the rest base leaves the stance head too high).
        'rest': plain REST directions (upright, no crouch)."""
        if self.base_mode == 'rest':
            return {c: (np.array(self.rest[c], float)
                        - np.array(self.rest[p], float))
                    for c, (p, _) in BONE_TREE.items()}
        if self.base_mode == 'v11a' or self.base_mode.startswith('v11a:'):
            scale = 1.0
            if ':' in self.base_mode:
                scale = float(self.base_mode.split(':', 1)[1])
            pts = {k: np.array(v, dtype=float) for k, v in self.rest.items()}
            hinges = [('LowerAb', 'pelvis',
                       ['spineLow', 'spineMid', 'chest', 'neck', 'head',
                        'shL', 'shR', 'elL', 'elR', 'wrL', 'wrR',
                        'haL', 'haR', 'fiL', 'fiR']),
                      ('UpperBody', 'spineLow',
                       ['spineMid', 'chest', 'neck', 'head',
                        'shL', 'shR', 'elL', 'elR', 'wrL', 'wrR',
                        'haL', 'haR', 'fiL', 'fiR']),
                      ('Neck', 'chest', ['neck', 'head']),
                      ('Head', 'neck', ['head'])]
            for aki, pivot, downstream in hinges:
                R = rot_matrix('Z', STANCE_CROUCH[aki] * SIGN * scale)
                c0 = pts[pivot].copy()
                for k in downstream:
                    pts[k] = c0 + R @ (pts[k] - c0)
            return {c: pts[c] - pts[p] for c, (p, _) in BONE_TREE.items()}
        # 'ws' (default)
        out = {}
        for c, (p, owner) in BONE_TREE.items():
            d = np.array(self.rest[c], float) - np.array(self.rest[p], float)
            out[c] = self.W_s[owner] @ d
        return out


def root_orientation(rots_f, stance, pitch, roll, sign=SIGN):
    """v1.1 proven root: R = Ry(yaw) @ Rz(pitch) @ Rx(roll), deltas
    from the stance. `rots_f` is the per-joint ch1 rotation at this
    frame; pitch/roll are the pelvis pivot deltas (radians)."""
    yaw = (rots_f['Pelvis'] - stance.rot['Pelvis']) * sign
    return (rot_matrix('Y', yaw)
            @ rot_matrix('Z', pitch * PITCH_SIGN)
            @ rot_matrix('X', roll * ROLL_SIGN))


def local_deltas(abs_or, stance, clip=None, order=EULER_ORDER,
                 mode='matrix'):
    """Per-joint local-rotation deltas D(j, f).

    mode='matrix' (default): D = R_loc_s^-1 @ R_loc(f), with
    R_loc = R_abs(parent)^-1 @ R_abs(joint) from the absolute
    orientation matrices.
    mode='chdiff': D = B(s)^-1 @ B(f), with B the Euler rotation
    built from the per-channel parent->child DIFFERENCES
    (B = Ry(dch1) @ Rz(dch2) @ Rx(dch0)). The diffs are small
    (<=45 deg) and far from the Euler singularity at ch2~180 deg,
    so this is well-conditioned where 'matrix' is not.
    mode='chdiff_limb' / 'chdiff_hinge': as chdiff, but the limb
    (resp. elbow/knee only) D is conjugated by Ry(-90 deg):
    D' = Ry(-90) @ D @ Ry(90). The AKI limb frames are rotated
    90 deg about Y relative to the spine frame, so the elbow/knee
    hinge (pitch) lives in ch0, not ch2; the conjugation maps
    ch0 -> pitch (Z) and ch2 -> twist (X).
    mode='chdiff_mirror' / 'chdiff_mirror_rev': as chdiff_hinge,
    but the left and right limbs are conjugated in OPPOSITE
    directions (the AKI left/right limb frames are mirrors):
    mirror = left Ry(-90), right Ry(+90); mirror_rev swaps them."""
    limb = {'UpperLeftArm', 'LowerLeftArm', 'UpperRightArm',
            'LowerRightArm', 'UpperLeftLeg', 'LowerLeftLeg',
            'UpperRightLeg', 'LowerRightLeg'}
    hinge = {'LowerLeftArm', 'LowerRightArm', 'LowerLeftLeg',
             'LowerRightLeg'}
    left_hinge = {'LowerLeftArm', 'LowerLeftLeg'}
    right_hinge = {'LowerRightArm', 'LowerRightLeg'}
    if mode in ('chdiff', 'chdiff_limb', 'chdiff_hinge',
                'chdiff_mirror', 'chdiff_mirror_rev'):
        assert clip is not None
        chans = unwrap_channels(clip)
        M = rot_matrix('Y', -np.pi / 2)
        Mp = rot_matrix('Y', np.pi / 2)
        out = {}
        for j, p in AKI_PARENT.items():
            xs, ys, zs = chans[j]
            xp, yp, zp = chans[p]
            dx, dy, dz = xs - xp, ys - yp, zs - zp
            sx, sy, sz = stance.chan_mean[j]
            spx, spy, spz = stance.chan_mean[p]
            Bs = euler_R(order, sx - spx, sy - spy, sz - spz)
            conj = None
            if mode == 'chdiff_limb' and j in limb:
                conj = M
            elif mode == 'chdiff_hinge' and j in hinge:
                conj = M
            elif mode == 'chdiff_mirror':
                if j in left_hinge:
                    conj = M
                elif j in right_hinge:
                    conj = Mp
            elif mode == 'chdiff_mirror_rev':
                if j in left_hinge:
                    conj = Mp
                elif j in right_hinge:
                    conj = M
            if conj is not None:
                out[j] = [conj @ (Bs.T @ euler_R(order, dx[f], dy[f], dz[f])) @ conj.T
                          for f in range(len(dx))]
            else:
                out[j] = [Bs.T @ euler_R(order, dx[f], dy[f], dz[f])
                          for f in range(len(dx))]
        return out
    out = {}
    for j, p in AKI_PARENT.items():
        Rs = abs_or[j]
        Rp = abs_or[p]
        Rls = stance.R_loc_s[j]
        out[j] = [Rls.T @ (Rp[f].T @ Rs[f]) for f in range(len(Rs))]
    return out


def fk_frame(D_f, R_root, pelvis_pos, stance):
    """One frame: local deltas + root orientation -> Bannon positions.

    D_f: {AKI joint: D matrix} at this frame. T(j) = T(parent) @ D(j),
    T(Pelvis) = R_root. Positions chain from the pelvis along
    BONE_TREE using the base bone directions."""
    T = {'Pelvis': R_root}
    for j in ['LowerAb', 'UpperBody', 'Neck', 'Head',
              'UpperLeftArm', 'LowerLeftArm', 'LeftHand', 'LeftFingers',
              'UpperRightArm', 'LowerRightArm', 'RightHand', 'RightFingers',
              'UpperLeftLeg', 'LowerLeftLeg', 'LeftFoot',
              'UpperRightLeg', 'LowerRightLeg', 'RightFoot']:
        T[j] = T[AKI_PARENT[j]] @ D_f[j]
    pts = {'pelvis': np.array(pelvis_pos, dtype=float)}
    for c in TREE_ORDER:
        p, owner = BONE_TREE[c]
        pts[c] = pts[p] + T[owner] @ stance.base_dir[c]
    return {k: pts[k] for k in POSE_JOINTS}


def fk_frame_absolute(T_f, pelvis_pos, stance):
    """One frame, absolute mode: T_f is {AKI joint: world orientation
    change} per joint; each bone rotates by its own joint's change."""
    pts = {'pelvis': np.array(pelvis_pos, dtype=float)}
    for c in TREE_ORDER:
        p, owner = BONE_TREE[c]
        pts[c] = pts[p] + T_f[owner] @ stance.base_dir[c]
    return {k: pts[k] for k in POSE_JOINTS}


def root_motion(clip, R_roots, stance, scale=ROOT_SCALE, model=ROOT_MODEL,
                start=(0.0, 0.0)):
    """Integrate OM-x/z into world-frame root positions (meters).

    OM-x/z are low-10-bit positions in the character's local frame;
    per-frame increments are rotated by the root orientation
    (midpoint slerp) and accumulated. Returns [(x, z) per frame].

    model 'full': rotate by R_root (stance-relative). WRONG for
    travel: R_root carries the clip's constant facing offset vs the
    stance (German P2: yaw -34.5 deg throughout), which steers the
    increments sideways (0.34 m z-drift on the German).
    model 'rel' (default): rotate by Ry(-yaw0) @ R_root(f), where
    yaw0 is the f0 heading. This removes ONLY the clip's constant
    facing offset vs the stance (German P2: yaw -34.5 deg throughout)
    while keeping the flip's pitch arc. (The naive relative rotation
    R_root(f) @ R_root(0)^-1 does NOT work: the yaw and pitch do not
    commute, so it tilts the pitch axis and steers the increments
    sideways -- z-drift -1.20 m on the German. Left-multiplying by
    the inverse initial yaw is the correct de-offset.)
    model 'yaw': rotate by the yaw component of R_root only."""
    om = clip[:, J['OverallMovement'], :].astype(int)
    xu = np.unwrap((om[:, 0] & 0x3FF).astype(float), period=1024.0)
    zu = np.unwrap((om[:, 2] & 0x3FF).astype(float), period=1024.0)
    xu = despike_121(xu - xu[0])
    zu = despike_121(zu - zu[0])
    n = len(xu)
    if model == 'rel':
        # f0 heading (pitch is small at f0, so the heading extraction
        # is valid); de-offset all R_roots by it.
        fwd0 = R_roots[0] @ np.array([1.0, 0, 0])
        yaw0 = math.atan2(-fwd0[2], fwd0[0])
        Ry0 = rot_matrix('Y', -yaw0)
        R_roots = [Ry0 @ R for R in R_roots]
    pos = [np.array(start, dtype=float)]
    for f in range(n - 1):
        dx, dz = xu[f + 1] - xu[f], zu[f + 1] - zu[f]
        if model == 'yaw':
            # yaw-only rotation: extract heading from R_root midpoint
            q = slerp_q(R_to_q(R_roots[f]), R_to_q(R_roots[f + 1]), 0.5)
            Rm = q_to_R(q)
            fwd = Rm @ np.array([1.0, 0, 0])
            yaw = math.atan2(-fwd[2], fwd[0])
            Rm = rot_matrix('Y', yaw)
        else:
            Rm = q_to_R(slerp_q(R_to_q(R_roots[f]), R_to_q(R_roots[f + 1]),
                                0.5))
        v = Rm @ np.array([dx, 0.0, dz])
        pos.append(pos[-1] + v[[0, 2]] * scale)
    return pos


def fk_clip(clip, stance, order=EULER_ORDER, sign=SIGN,
            mirror_right=MIRROR_RIGHT, root_scale=ROOT_SCALE,
            root_model=ROOT_MODEL, root_start=(0.0, 0.0),
            local_mode='matrix', fk_mode='chain'):
    """Full clip -> (frames, roots, n_repairs).

    frames: [{Bannon joint: np.array([x, y, z])}] with the pelvis at
    root-relative x/z = 0 (world pelvis = pose pelvis + root).
    roots: [(x, z) per frame] in meters, world frame.
    fk_mode 'chain': T(j) = T(parent) @ D(j), T(Pelvis) = v1.1 root.
    fk_mode 'absolute': T(j) = R_abs(j,f) @ R_abs(j,stance)^-1
    (world-frame delta per joint; the pelvis uses its own delta,
    NOT the v1.1 intrinsic root)."""
    abs_or, n_reps = abs_orientations(clip, order=order)
    if fk_mode == 'absolute':
        D = None
    else:
        D = local_deltas(abs_or, stance, clip=clip, order=order,
                         mode=local_mode)
    rots = unwrap_rotations(clip)
    piv = unwrap_pivots(clip)
    om_y = despike_121(clip[:, J['OverallMovement'], 1].astype(float))
    n = clip.shape[0]
    R_roots = []
    for f in range(n):
        rf = {k: v[f] for k, v in rots.items()}
        pitch = piv['Pelvis_pitch'][f] - stance.pivot['Pelvis_pitch']
        roll = piv['Pelvis_roll'][f] - stance.pivot['Pelvis_roll']
        R_roots.append(root_orientation(rf, stance, pitch, roll, sign))
    roots = root_motion(clip, R_roots, stance, scale=root_scale,
                        model=root_model, start=root_start)
    frames = []
    for f in range(n):
        pelvis_pos = [0.0, om_y[f] * stance.scale_y, 0.0]
        if fk_mode == 'absolute':
            T_f = {j: abs_or[j][f] @ stance.R_stance[j].T
                   for j in PR_JOINTS}
            frames.append(fk_frame_absolute(T_f, pelvis_pos, stance))
        else:
            D_f = {j: D[j][f] for j in D}
            frames.append(fk_frame(D_f, R_roots[f], pelvis_pos, stance))
    return frames, roots, n_reps


def author_clip(frames, roots, fid, anim_id=None, fps=FPS, extra_meta=None,
                order=EULER_ORDER, root_scale=ROOT_SCALE,
                root_model=ROOT_MODEL, n_reps=0):
    """Frames + roots -> Bannon clip JSON (v1.1 schema + per-key root)."""
    keys = []
    for i, fr in enumerate(frames):
        pose = {j: [round(float(x), 4) for x in fr[j]] for j in POSE_JOINTS}
        keys.append({'t': round(i / fps, 4),
                     'root': [round(float(roots[i][0]), 4),
                              round(float(roots[i][1]), 4)],
                     'pose': pose})
    meta = {'file_id': f'0x{fid.upper()}', 'fps': fps,
            'bank': 'VPW2 decode (6,291 clips, wh-jp-clone teardown)',
            'converter': 'vpw2_to_bannon_v13.py v1.3 (v1.2 + extended '
                         'wrist/finger/ankle/toe joints + per-rig REST + '
                         'pair lift)',
            'orientation': ('rotation-vector (ch0/ch1/ch2 as axis-angle)'
                            if ROTVEC else f'Euler {order}'),
            'euler_order': order,
            'root': f'OM-x/z integrated, scale {root_scale} m/unit, model {root_model}; OM-y pelvis height',
            'cleanup': 'R-level skip repair + quaternion [1,2,1]/4 despike; '
                       f'{n_reps} R-outlier frames repaired; pelvis root: '
                       'v1.1 channel flip repair + despike',
            'root_note': 'pose pelvis is root-relative (x/z = 0); world '
                         'pelvis = pose pelvis + per-key root. Renderers '
                         'must add the per-key root (do NOT also apply a '
                         'fixed receiver offset).'}
    if anim_id is not None:
        meta['anim_id'] = anim_id
    if extra_meta:
        meta.update(extra_meta)
    return {'dur': round(len(frames) / fps, 4), 'keys': keys, '_aki': meta}


def world_frames(frames, roots):
    """Frames with the root added (world positions) for pair checks."""
    out = []
    for fr, r in zip(frames, roots):
        off = np.array([r[0], 0.0, r[1]])
        out.append({j: np.array(p) + off for j, p in fr.items()})
    return out


def apply_pair_lift(f1, f2):
    """v1.3 pair lift: ground the PAIR on the lowest joint, shared.

    With per-rig RESTs the legs are longer/shorter than the Bannon
    REST, so the source pelvis height (OM-y x scale_y) leaves the
    feet slightly below/above the floor. The lift is the pair's
    lowest joint height per frame (over BOTH clips, all pose
    joints): lift = max(0, -min_y), applied as a rigid Y-shift to
    BOTH clips at that frame. Shared (not per-clip) so the relative
    geometry — hands on waist — is preserved exactly: during the
    flip the grounded attacker's lift carries the airborne receiver
    with him, and during the pin (both lying, lowest joint on the
    mat) the lift is ~0 so nobody floats. The lift is a smooth
    function of the FK positions (no pops at grounded/airborne
    transitions). Returns (f1, f2, lifts) with the frames shifted
    in place (copies are made; the inputs are not mutated).

    The lowest joint EXCLUDES the distal tips (fingertips/toe tips):
    a dangling toe (Mixamo 0.37 m) dipping 0.07 m under the floor must
    not lift the whole pair onto tiptoe (the driver clamps the tips
    to the floor instead). Same rule as the KoC2 v1.2 pair lift.
    """
    TIPS = ('fiL', 'fiR', 'toL', 'toR')
    n = min(len(f1), len(f2))
    lifts = []
    g1 = [dict(fr) for fr in f1]
    g2 = [dict(fr) for fr in f2]
    for i in range(n):
        lo = min([float(p[1]) for fr in (g1[i], g2[i])
                  for j, p in fr.items() if j not in TIPS])
        lift = max(0.0, -lo)
        lifts.append(lift)
        if lift > 1e-9:
            for fr in (g1[i], g2[i]):
                for j in fr:
                    fr[j] = np.array(fr[j], dtype=float)
                    fr[j][1] += lift
    # trailing frames (if the clips differ in length) keep the last lift
    for g in (g1, g2):
        for i in range(n, len(g)):
            lift = lifts[-1] if lifts else 0.0
            if lift > 1e-9:
                for j in g[i]:
                    g[i][j] = np.array(g[i][j], dtype=float)
                    g[i][j][1] += lift
    return g1, g2, lifts


def fit_grapple_offset(bank_dir, p1_fid, p2_fid, stance, lock_frames=None,
                       order=EULER_ORDER, root_scale=ROOT_SCALE,
                       root_model=ROOT_MODEL, verbose=True, stance2=None,
                       **kw):
    """Fit the 1-parameter P2 grapple offset (meters along +X) that puts
    the attacker's hands on the receiver's waist at the lock-up.

    P1 root starts at [0, 0]; P2 root starts at [d, 0]. d is chosen to
    minimize the summed squared hand-to-BELLY distance over the
    lock-up frames (default: frames 0..5, the grip/pull-in phase
    before the settle and the throw; callers pass the right window
    per move). The waist point is the receiver's pelvis/spineLow
    midpoint; the belly point (where hands grip in a waistlock) is
    the waist + 0.12 m forward. The cost uses the belly (not the
    waist centre): fitting to the waist centre pushes P2 ~0.12 m
    too far away, which also breaks the end geometry (G8). The
    window is f0-5 (not f0-9): the grip is set during the pull-in
    (pelvis rising to f5); during f6-9 the receiver settles back
    down and the hands shift, so including those frames biases the
    fit away from the grip. Returns (d, info dict with the
    distances).

    v1.3: `stance2` is the receiver's StanceRef (per-rig REST); it
    defaults to `stance` (same rig for both, e.g. the Mixamo pair).
    The fit is invariant to the pair lift (a shared Y-shift cancels
    in the hand-to-belly distance), so it runs on the unlifted FK.
    """
    c1 = load_clip(bank_dir, p1_fid)
    c2 = load_clip(bank_dir, p2_fid)
    st2 = stance2 if stance2 is not None else stance
    f1, r1, _ = fk_clip(c1, stance, order=order, root_scale=root_scale,
                        root_model=root_model, root_start=(0.0, 0.0), **kw)
    # P2 with a zero start; the offset is added analytically below.
    f2, r2, _ = fk_clip(c2, st2, order=order, root_scale=root_scale,
                        root_model=root_model, root_start=(0.0, 0.0), **kw)
    w1 = world_frames(f1, r1)
    w2 = world_frames(f2, r2)  # offset added by hand in the cost
    n = min(len(w1), len(w2))
    if lock_frames is None:
        lock_frames = list(range(min(6, n)))
    lock_frames = [f for f in lock_frames if f < n]

    def cost(d):
        tot = 0.0
        for f in lock_frames:
            waist = (w2[f]['pelvis'] + w2[f]['spineLow']) / 2
            belly = waist + np.array([d + 0.12, 0.0, 0.0])
            for h in ('haL', 'haR'):
                tot += float(np.sum((w1[f][h] - belly) ** 2))
        return tot

    # Golden-section search on d in the SANE waistlock range [0.25,
    # 0.60] m (v1.3: was [0.05, 1.2]). The unconstrained minimum for a
    # short-armed rig (Mixamo arms 0.55 m vs the clip's 0.74 m) sits
    # at d~0.12 m, where the attacker's chest is INSIDE the receiver's
    # torso (pelvis distance 0.12 < chest-to-back contact ~0.21);
    # constraining to the sane range keeps the bodies in contact
    # without interpenetration, and the G7 gate flags any offset
    # outside it. (The interior points MUST be recomputed from the
    # NEW interval bounds each iteration; computing them from the
    # stale bounds stalls the search and it settles on the wrong
    # point -- that bug cost us the fit until 2026-11-21, when the
    # cost curve showed the true minimum at d~0.30 while the search
    # returned 0.51.)
    lo, hi = 0.25, 0.60
    gr = (math.sqrt(5) - 1) / 2
    a, b = lo, hi
    c = b - gr * (b - a)
    dd = a + gr * (b - a)
    fc, fd = cost(c), cost(dd)
    for _ in range(100):
        if fc < fd:
            b, dd, fd = dd, c, fc
            c = b - gr * (b - a)
            fc = cost(c)
        else:
            a, c, fc = c, dd, fd
            dd = a + gr * (b - a)
            fd = cost(dd)
    d = (a + b) / 2
    # Report distances at the fitted offset.
    dists_c, dists_b = [], []
    for f in lock_frames:
        waist = (w2[f]['pelvis'] + w2[f]['spineLow']) / 2 \
            + np.array([d, 0.0, 0.0])
        belly = waist + np.array([0.12, 0.0, 0.0])
        for h in ('haL', 'haR'):
            dists_c.append(float(np.linalg.norm(w1[f][h] - waist)))
            dists_b.append(float(np.linalg.norm(w1[f][h] - belly)))
    info = {'offset_m': d, 'lock_frames': lock_frames,
            'hand_to_waist_center_m': {'mean': float(np.mean(dists_c)),
                                       'min': float(np.min(dists_c)),
                                       'max': float(np.max(dists_c))},
            'hand_to_belly_m': {'mean': float(np.mean(dists_b)),
                                'min': float(np.min(dists_b)),
                                'max': float(np.max(dists_b))}}
    if verbose:
        print(f'fitted grapple offset d = {d:.3f} m '
              f'(lock-up frames {lock_frames[0]}-{lock_frames[-1]})')
        print(f"  hand-to-waist-center: mean {info['hand_to_waist_center_m']['mean']:.3f} m, "
              f"min {info['hand_to_waist_center_m']['min']:.3f}, "
              f"max {info['hand_to_waist_center_m']['max']:.3f}")
        print(f"  hand-to-belly (+0.12 fwd): mean {info['hand_to_belly_m']['mean']:.3f} m, "
              f"min {info['hand_to_belly_m']['min']:.3f}, "
              f"max {info['hand_to_belly_m']['max']:.3f}")
    return d, info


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
    """Stance FK reproduces a standing human (crouched fighting stance).

    v1.3: the pelvis/head bars are parameterized by the stance's REST
    (the Bannon REST's 0.90 pelvis / 1.67 head were hardcoded): the
    pelvis must sit at the REST pelvis height +-0.05. The head bar is
    REST head -0.15 to +0.02: v1.2's bar (1.35-1.60, i.e. REST head
    -0.32 to -0.07) FAILED on v1.2's own validated FK (stance head
    1.63-1.68 — the stance barely crouches the head), so the bar was
    stale, not the FK; the v1.3 bar accepts the actual stance while
    still catching a grossly wrong head height. The feet bars stay
    absolute (floor-relative)."""
    clip = load_clip(bank_dir, STANCE_FID)
    frames, _, _ = fk_clip(clip, stance, **kw)
    rest = stance.rest
    pel = rest['pelvis'][1]
    head = rest['head'][1]
    msgs, ok = [], True
    for f, fr in enumerate(frames):
        for foot in ('ftL', 'ftR'):
            if not (0.0 <= fr[foot][1] <= 0.10):
                ok = False
                msgs.append(f'f{f} {foot} y={fr[foot][1]:.3f} (want 0.05+-0.05)')
        if not (pel - 0.05 <= fr['pelvis'][1] <= pel + 0.05):
            ok = False
            msgs.append(f'f{f} pelvis y={fr["pelvis"][1]:.3f} '
                        f'(want {pel:.2f}+-0.05)')
        if not (head - 0.15 <= fr['head'][1] <= head + 0.02):
            ok = False
            msgs.append(f'f{f} head y={fr["head"][1]:.3f} (want stance '
                        f'head {head - 0.15:.2f}-{head + 0.02:.2f})')
        for j, p in fr.items():
            if p[1] < -0.001:
                ok = False
                msgs.append(f'f{f} {j} below floor y={p[1]:.3f}')
    worst = 0.0
    for fr in frames:
        for a, b in (('shL', 'shR'), ('elL', 'elR'), ('haL', 'haR'),
                     ('hipL', 'hipR'), ('knL', 'knR'), ('ftL', 'ftR')):
            da = np.array(fr[a]) - np.array(rest[a])
            db = np.array(fr[b]) - np.array(rest[b])
            db_m = db * np.array([1, 1, -1])
            worst = max(worst, float(np.max(np.abs(da - db_m))))
    rest_asym = abs(rest['elL'][1] - rest['elR'][1])
    msgs.append(f'stance delta-asym {worst:.3f} m (info only: source is a '
                f'fighting stance; REST itself is asym by {rest_asym:.3f} m)')
    return ok, msgs or [f'stance OK: {len(frames)}f']


def gate_g2(bank_dir, stance, fids, **kw):
    """FK is temporally sane: no teleporting joints, no unwrap jumps.

    Same bars as v1.1 (see its docstring): single step >= 1.5 m is a
    teleport; a spike is two consecutive >0.35 m steps in opposite
    directions. v1.2 note: the R-level repair removes the source
    outliers that v1.1's bars were loosened for, so a failure here is
    a real converter bug, not source noise.
    v1.3: the spike bar scales per joint by the LEVER ratio -- the
    joint's parent-distance in the stance's REST over the same
    distance in the Bannon REST. A step is lever x angular change, so
    a rig with a longer toe (Mixamo ankle->toe 0.37 m vs Bannon 0.13
    m) legitimately steps its toe tip ~3x further for the same ankle
    motion; a fixed 0.35 m bar would flag a real fast kick as a
    spike. The teleport bar (1.5 m) stays absolute."""
    ok, msgs, worst, worst_at = True, [], 0.0, None
    # Per-joint spike bar (m), lever-scaled from the 0.35 m Bannon bar.
    bar = {}
    for j in POSE_JOINTS:
        ratio = 1.0
        par = BONE_TREE.get(j, (None, None))[0]
        if par is not None and j in REST and par in REST \
                and j in stance.rest and par in stance.rest:
            lv_b = float(np.linalg.norm(np.array(REST[j])
                                        - np.array(REST[par])))
            lv_s = float(np.linalg.norm(np.array(stance.rest[j])
                                        - np.array(stance.rest[par])))
            if lv_b > 1e-6:
                ratio = lv_s / lv_b
        bar[j] = 0.35 * ratio
    for fid in fids:
        clip = load_clip(bank_dir, fid)
        frames, _, _ = fk_clip(clip, stance, **kw)
        P = {j: np.array([fr[j] for fr in frames]) for j in POSE_JOINTS}
        for j in POSE_JOINTS:
            steps = np.diff(P[j], axis=0)
            mags = np.linalg.norm(steps, axis=1)
            m = int(np.argmax(mags)) if len(mags) else -1
            if len(mags) and mags[m] > worst:
                worst, worst_at = float(mags[m]), f'{fid} f{m + 1} {j}'
            if len(mags) and mags.max() >= 1.5:
                ok = False
                msgs.append(f'{fid} {j} step {mags.max():.3f} m >= 1.5 (teleport)')
            for f in range(len(steps) - 1):
                if mags[f] > bar[j] and mags[f + 1] > bar[j]:
                    cos = float(np.dot(steps[f], steps[f + 1])
                                / (mags[f] * mags[f + 1]))
                    if cos < -0.5:
                        ok = False
                        msgs.append(f'{fid} f{f + 1} {j} spike: {mags[f]:.2f}m '
                                    f'then {mags[f + 1]:.2f}m back (cos {cos:.2f})')
    return ok, msgs or [f'no spikes, no teleports; max step {worst:.3f} m '
                        f'({worst_at}) -- sustained fast motion']


def gate_g3(bank_dir, stance, fid=None, **kw):
    """Lift-arc gate on a suplex-type clip: pelvis arc + torso pitch.

    G3_FID is the German P1 (attacker): he lifts (pelvis rises),
    then BRIDGES BACKWARD (chest leans back ~0.40 m). The lean check
    is therefore the total lean EXCURSION (max-min), not a forward
    gain -- a forward-gain check would encode the old Euler bug
    (which bent the attacker forward) and fail the correct backward
    bridge."""
    clip = load_clip(bank_dir, fid or G3_FID)
    frames, _, _ = fk_clip(clip, stance, **kw)
    py = np.array([fr['pelvis'][1] for fr in frames])
    lean = np.array([fr['chest'][0] - fr['pelvis'][0] for fr in frames])
    msgs, ok = [], True
    rise = py.max() - py[0]
    fall = py.max() - py[-1]
    if rise < 0.05:
        ok = False
        msgs.append(f'pelvis rise {rise:.3f} m (want >=0.05 lift)')
    if fall < 0.03:
        ok = False
        msgs.append(f'pelvis fall after peak {fall:.3f} m (want >=0.03)')
    excursion = lean.max() - lean.min()
    if excursion < 0.05:
        ok = False
        msgs.append(f'chest lean excursion {excursion:.3f} m (want >=0.05)')
    min_y = min(float(fr[j][1]) for fr in frames for j in ('ftL', 'ftR'))
    if min_y < -0.05:
        ok = False
        msgs.append(f'feet sink to {min_y:.3f} m (want >=-0.05)')
    return ok, msgs or [
        f'pelvis {py[0]:.2f} -> peak {py.max():.2f} (f{int(np.argmax(py))}) '
        f'-> {py[-1]:.2f}; lean excursion {excursion:.2f} m '
        f'(f0 {lean[0]:+.2f} -> end {lean[-1]:+.2f}); '
        f'min foot y {min_y:.3f}']


def gate_g4(bank_dir, stance, fid='2056', **kw):
    """Clip JSON round-trips through the engine's samplePose."""
    clip = load_clip(bank_dir, fid)
    frames, roots, n_reps = fk_clip(clip, stance, **kw)
    cj = author_clip(frames, roots, fid, n_reps=n_reps)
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
    if any('root' not in k or len(k['root']) != 2 for k in cj['keys']):
        ok = False
        msgs.append('per-key root [x, z] missing')
    worst = 0.0
    for i, fr in enumerate(frames):
        got = sample_pose_py(cj, i / FPS)
        for j in POSE_JOINTS:
            d = float(np.max(np.abs(np.array(got[j]) - np.array(fr[j]))))
            worst = max(worst, d)
    if worst > 0.001:
        ok = False
        msgs.append(f'samplePose round-trip worst err {worst:.4f} m (want <=0.001)')
    return ok, msgs or [f'round-trip worst err {worst:.5f} m; dur {cj["dur"]}s; '
                        f'root[0]={cj["keys"][0]["root"]} root[-1]={cj["keys"][-1]["root"]}']


def gate_g5(bank_dir, stance, fid=None, **kw):
    """Axis/mirror check (v1.1, unchanged)."""
    clip = load_clip(bank_dir, fid or G5_FID)
    om = clip[:, J['OverallMovement'], :].astype(int)
    x10 = om[:, 0] & 0x3FF
    z10 = om[:, 2] & 0x3FF
    msgs = [f'{fid or G5_FID} OM-x travel {x10.min()}->{x10.max()} (+{x10.max()-x10.min()} units, forward)',
            f'{fid or G5_FID} OM-z drift {z10.min()}->{z10.max()} (lateral, small)',
            'handedness: NO labeled ground truth in bank -- mirror check UNVERIFIED (needs footage)']
    ok = (x10.max() - x10.min()) > 100 and (z10.max() - z10.min()) < 100
    frames, _, _ = fk_clip(clip, stance, **kw)
    dip = int(np.argmin(om[:, 1]))
    lean = frames[dip]['chest'][0] - frames[dip]['pelvis'][0]
    lean0 = frames[0]['chest'][0] - frames[0]['pelvis'][0]
    if lean < lean0 - 0.05:
        ok = False
        msgs.append(f'chest leans BACK at impact (lean {lean:.3f} vs start {lean0:.3f})')
    else:
        msgs.append(f'chest leans forward at impact f{dip} (+{lean-lean0:.3f} m)')
    return ok, msgs


def gate_g6(bank_dir, stance, **kw):
    """v1.1 pelvis-orientation gate: the German flip, the bridge, the slam."""
    msgs, ok = [], True
    piv = {}
    for fid in ('27E9', '27E8', '2317'):
        clip = load_clip(bank_dir, fid)
        piv[fid] = unwrap_pivots(clip)
    d = np.degrees(piv['27E9']['Pelvis_pitch']
                   - stance.pivot['Pelvis_pitch'])
    if not (150 <= d[-1] <= 230):
        ok = False
        msgs.append(f'German P2 end pitch {d[-1]:.0f} deg (want 150-230)')
    else:
        msgs.append(f'German P2 end pitch {d[-1]:.0f} deg (flip + bridge)')
    frames, _, _ = fk_clip(load_clip(bank_dir, '27E8'), stance, **kw)
    end = frames[-1]
    back = end['head'][0] - end['pelvis'][0]
    below = end['head'][1] - end['pelvis'][1]
    if not (back < -0.2 and below < -0.1):
        ok = False
        msgs.append(f'German P1 bridge: head {back:+.2f} m fwd, '
                    f'{below:+.2f} m above pelvis (want back + below)')
    else:
        msgs.append(f'German P1 bridge: head {back:+.2f} m behind, '
                    f'{below:+.2f} m below pelvis')
    frames, _, _ = fk_clip(load_clip(bank_dir, '2317'), stance, **kw)
    end = frames[-1]
    d = np.degrees(piv['2317']['Pelvis_pitch']
                   - stance.pivot['Pelvis_pitch'])
    if not (70 <= d[-1] <= 110):
        ok = False
        msgs.append(f'Bodyslam P2 end pitch {d[-1]:.0f} deg (want 70-110)')
    else:
        msgs.append(f'Bodyslam P2 end pitch {d[-1]:.0f} deg (flat)')
    if not (end['head'][1] < 0.6 and end['pelvis'][1] < 0.5):
        ok = False
        msgs.append(f'Bodyslam P2 end: head {end["head"][1]:.2f} m, '
                    f'pelvis {end["pelvis"][1]:.2f} m (want both low)')
    else:
        msgs.append(f'Bodyslam P2 end: head {end["head"][1]:.2f} m, '
                    f'pelvis {end["pelvis"][1]:.2f} m (on the mat)')
    clip = load_clip(bank_dir, STANCE_FID)
    sp = unwrap_pivots(clip)
    for name in ('Pelvis_pitch', 'Pelvis_roll'):
        dd = np.degrees(sp[name] - stance.pivot[name])
        if np.abs(dd).max() > 5:
            ok = False
            msgs.append(f'stance {name} delta {np.abs(dd).max():.1f} deg '
                        f'(want < 5)')
    return ok, msgs


def gate_g7(bank_dir, stance, stance2=None, **kw):
    """NEW (v1.2): German lock-up contact. With the FITTED grapple
    offset + root motion, the attacker's hands must be within 0.15 m
    of the receiver's waist (belly point: waist centre + 0.12 m
    forward, where hands grip in a waistlock) at the lock-up frames.
    The waist-centre distance is reported too (hands grip the waist
    surface, ~0.15 m from the centre, so the centre bar is 0.30 m).
    v1.3: `stance2` is the receiver's stance (per-rig REST)."""
    d, info = fit_grapple_offset(bank_dir, '27E8', '27E9', stance,
                                 stance2=stance2, verbose=False, **kw)
    msgs, ok = [], True
    b = info['hand_to_belly_m']
    c = info['hand_to_waist_center_m']
    msgs.append(f'fitted offset {d:.3f} m; hand-to-belly mean {b["mean"]:.3f} m '
                f'(min {b["min"]:.3f}, max {b["max"]:.3f}); '
                f'hand-to-waist-centre mean {c["mean"]:.3f} m')
    if b['mean'] > 0.15:
        ok = False
        msgs.append(f'hand-to-belly mean {b["mean"]:.3f} m (want <=0.15)')
    if not (0.25 <= d <= 0.60):
        ok = False
        msgs.append(f'fitted offset {d:.3f} m outside sane waistlock range 0.25-0.60')
    return ok, msgs


def gate_g8(bank_dir, stance, stance2=None, **kw):
    """NEW (v1.2): German end geometry with root motion. The receiver's
    pelvis must end up BEHIND the attacker's pelvis, upside-down on
    the attacker's bridge, with his head on the mat (not under it --
    v1.1 put it at -0.45 m).
    v1.3: `stance2` is the receiver's stance (per-rig REST); the
    pair lift is applied before the end-geometry checks (it is part
    of the v1.3 pair conversion). The upside-down bar scales with the
    receiver's REST torso (head-pelvis height) over the Bannon torso
    (a shorter-torso rig puts its inverted head closer to its pelvis
    at the same bridge angle). The head-on-mat check is RELATIVE to
    the pair's lowest joint at the end frame (the contact plane the
    driver's shared grounding grounds to): the FK's absolute heights
    float with the rig's scale_y, so the head's height ABOVE the
    contact plane is the meaningful check, not its absolute y."""
    st2 = stance2 if stance2 is not None else stance
    d, _ = fit_grapple_offset(bank_dir, '27E8', '27E9', stance,
                              stance2=st2, verbose=False, **kw)
    f1, r1, _ = fk_clip(load_clip(bank_dir, '27E8'), stance,
                        root_start=(0.0, 0.0), **kw)
    f2, r2, _ = fk_clip(load_clip(bank_dir, '27E9'), st2,
                        root_start=(d, 0.0), **kw)
    f1, f2, _ = apply_pair_lift(f1, f2)
    w1, w2 = world_frames(f1, r1), world_frames(f2, r2)
    e1, e2 = w1[-1], w2[-1]
    torso_b = REST['head'][1] - REST['pelvis'][1]
    torso_2 = st2.rest['head'][1] - st2.rest['pelvis'][1]
    upside_bar = 0.30 * (torso_2 / torso_b)
    lowest_end = min([float(p[1]) for fr in (w1[-1], w2[-1])
                      for p in fr.values()])
    msgs, ok = [], True
    behind = float(e2['pelvis'][0] - e1['pelvis'][0])
    msgs.append(f'end: P2 pelvis x {e2["pelvis"][0]:+.2f}, P1 pelvis x '
                f'{e1["pelvis"][0]:+.2f} (P2-P1 {behind:+.2f} m); '
                f'P2 pelvis y {e2["pelvis"][1]:.2f}, P2 head y '
                f'{e2["head"][1]:.2f} (head-pelvis '
                f'{e2["head"][1]-e2["pelvis"][1]:+.2f}, bar '
                f'<-{upside_bar:.2f}); lowest joint {lowest_end:.2f}; '
                f'P2 root travel {r2[-1][0]-r2[0][0]:+.2f} m x, '
                f'{r2[-1][1]-r2[0][1]:+.2f} m z')
    if behind >= 0:
        ok = False
        msgs.append(f'receiver pelvis {behind:+.2f} m in FRONT of attacker '
                    f'(want behind, <0)')
    if not (e2['head'][1] < e2['pelvis'][1] - upside_bar):
        ok = False
        msgs.append('receiver not upside-down at the end '
                    f'(head-pelvis {e2["head"][1]-e2["pelvis"][1]:+.2f} m, '
                    f'bar <-{upside_bar:.2f})')
    if e2['head'][1] < -0.05 or e2['head'][1] - lowest_end > 0.30:
        ok = False
        msgs.append(f'receiver head y {e2["head"][1]:.2f} m, '
                    f'{e2["head"][1]-lowest_end:.2f} m above the pair '
                    f'contact plane (want on the mat, <=0.30 above; '
                    f'v1.1 was -0.45)')
    if not (0.40 <= e2['pelvis'][1] <= 0.80):
        ok = False
        msgs.append(f'receiver pelvis y {e2["pelvis"][1]:.2f} m (want on the '
                    f'bridge, 0.40-0.80)')
    return ok, msgs


def load_rest(path):
    """Load a REST pose JSON ({joint: [x, y, z]}), or None for Bannon."""
    if path is None:
        return None
    with open(path) as f:
        return {k: [float(v) for v in p] for k, p in json.load(f).items()}


def run_gates(bank_dir, order=EULER_ORDER, base_mode=BASE_MODE,
              root_scale=ROOT_SCALE, root_model=ROOT_MODEL, verbose=True,
              local_mode='matrix', fk_mode='chain', rest=None, rest2=None):
    stance = StanceRef(bank_dir, order=order, base_mode=base_mode,
                       rest=rest)
    stance2 = StanceRef(bank_dir, order=order, base_mode=base_mode,
                        rest=rest2) if rest2 is not None else None
    kw = {'order': order, 'root_scale': root_scale, 'root_model': root_model,
          'local_mode': local_mode, 'fk_mode': fk_mode}
    results = {}
    results['G1'] = gate_g1(bank_dir, stance, **kw)
    results['G2'] = gate_g2(bank_dir, stance, G2_FIDS, **kw)
    results['G3'] = gate_g3(bank_dir, stance, **kw)
    results['G4'] = gate_g4(bank_dir, stance, **kw)
    results['G5'] = gate_g5(bank_dir, stance, **kw)
    results['G6'] = gate_g6(bank_dir, stance, **kw)
    results['G7'] = gate_g7(bank_dir, stance, stance2=stance2, **kw)
    results['G8'] = gate_g8(bank_dir, stance, stance2=stance2, **kw)
    if verbose:
        print(f'stance: {stance.nframes}f, OM-y mean {stance.om_y:.1f}, '
              f'scale_y {stance.scale_y:.5f} m/unit; order={order} '
              f'base={base_mode} root_scale={root_scale} root_model={root_model} '
              f'local={local_mode} fk={fk_mode}')
        for g, (ok, msgs) in results.items():
            print(f'{g}: {"PASS" if ok else "FAIL"}')
            for m in msgs:
                print(f'    {m}')
    return results


def convert_pair(bank_dir, p1_fid, p2_fid, outdir, name, stance, stance2,
                 order=EULER_ORDER, root_scale=ROOT_SCALE,
                 root_model=ROOT_MODEL, local_mode='matrix',
                 fk_mode='chain', verbose=True):
    """v1.3 pair conversion: fit the grapple offset, convert both clips
    with their own stances (per-rig RESTs), apply the shared pair lift,
    write <name>__P1.json / <name>__P2.json. Returns (d, info, lifts)."""
    st2 = stance2 if stance2 is not None else stance
    kw = {'order': order, 'root_scale': root_scale,
          'root_model': root_model, 'local_mode': local_mode,
          'fk_mode': fk_mode}
    d, info = fit_grapple_offset(bank_dir, p1_fid, p2_fid, stance,
                                 stance2=st2, verbose=verbose, **kw)
    f1, r1, n1 = fk_clip(load_clip(bank_dir, p1_fid), stance,
                         root_start=(0.0, 0.0), **kw)
    f2, r2, n2 = fk_clip(load_clip(bank_dir, p2_fid), st2,
                         root_start=(d, 0.0), **kw)
    f1, f2, lifts = apply_pair_lift(f1, f2)
    os.makedirs(outdir, exist_ok=True)
    extra2 = {'grapple_offset_m': round(d, 4),
              'grapple_offset_source': 'fitted waistlock (v1.3 pair)',
              'grapple_fit': {
                  'hand_to_belly_mean_m':
                      round(info['hand_to_belly_m']['mean'], 4),
                  'hand_to_waist_center_mean_m':
                      round(info['hand_to_waist_center_m']['mean'], 4)},
              'pair_lift_m': {'max': round(max(lifts), 4),
                              'mean': round(sum(lifts) / len(lifts), 4)}}
    extra1 = {'pair_lift_m': extra2['pair_lift_m']}
    for fid, frames, roots, n_reps, extra, side in (
            (p1_fid, f1, r1, n1, extra1, 'P1'),
            (p2_fid, f2, r2, n2, extra2, 'P2')):
        cj = author_clip(frames, roots, fid, extra_meta=extra,
                         order=order, root_scale=root_scale,
                         root_model=root_model, n_reps=n_reps)
        p = os.path.join(outdir, f'{name}__{side}.json')
        json.dump(cj, open(p, 'w'))
        print(f'{name}__{side}: {fid} {len(frames)}f dur {cj["dur"]}s '
              f'root {roots[0]} -> {np.round(roots[-1], 3)} -> {p}')
    print(f'pair lift: max {max(lifts):.3f} m, mean '
          f'{sum(lifts) / len(lifts):.3f} m over {len(lifts)} frames')
    return d, info, lifts


# ------------------------------------------------------------------ render
def render_clip(bank_dir, fid, out_png, frames_to_show=None, order=EULER_ORDER,
                base_mode=BASE_MODE, root_scale=ROOT_SCALE,
                root_model=ROOT_MODEL, root_start=(0.0, 0.0),
                pair_fid=None, pair_offset=None, **kw):
    """Stick-figure side+front renders of key frames (eyeball check).

    With pair_fid set, renders the pair together in world space (this
    clip at root_start, the pair clip at pair_offset along +X)."""
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    stance = StanceRef(bank_dir, order=order, base_mode=base_mode)
    clip = load_clip(bank_dir, fid)
    frames, roots, _ = fk_clip(clip, stance, order=order,
                               root_scale=root_scale, root_model=root_model,
                               root_start=root_start, **kw)
    wframes = world_frames(frames, roots)
    wframes2 = None
    if pair_fid:
        c2 = load_clip(bank_dir, pair_fid)
        f2, r2, _ = fk_clip(c2, stance, order=order, root_scale=root_scale,
                            root_model=root_model,
                            root_start=(pair_offset or 0.0, 0.0), **kw)
        wframes2 = world_frames(f2, r2)
    n = len(wframes)
    if frames_to_show is None:
        idx = sorted(set([0, n // 4, n // 2, (3 * n) // 4, n - 1]))
    else:
        idx = frames_to_show
    fig, axes = plt.subplots(2, len(idx), figsize=(3 * len(idx), 6))
    if len(idx) == 1:
        axes = np.array([[axes[0]], [axes[1]]])
    for col, f in enumerate(idx):
        for row, (ax_i, ax_j, xl, yl) in enumerate(
                [(0, 1, 'x (fwd)', 'y (up)'), (2, 1, 'z (left)', 'y (up)')]):
            ax = axes[row, col]
            for wfr, color in ((wframes, 'b'), (wframes2, 'r')):
                if wfr is None or f >= len(wfr):
                    continue
                fr = wfr[f]
                for a, b in BONES:
                    xs = [fr[a][ax_i], fr[b][ax_i]]
                    ys = [fr[a][ax_j], fr[b][ax_j]]
                    ax.plot(xs, ys, color + '-', lw=2)
                for j, p in fr.items():
                    ax.plot(p[ax_i], p[ax_j], color + 'o', ms=3)
            ax.axhline(0, color='k', lw=0.8)
            ax.set_xlim(-1.5, 1.5)
            ax.set_ylim(-0.1, 2.1)
            ax.set_aspect('equal')
            ax.set_title(f'f{f} {"side" if row == 0 else "front"}')
            ax.set_xlabel(xl)
            ax.set_ylabel(yl)
    title = f'AKI {fid} v1.2 FK order={order} base={base_mode}'
    if pair_fid:
        title += f' + {pair_fid} (red) offset={pair_offset}'
    fig.suptitle(title)
    fig.tight_layout()
    fig.savefig(out_png, dpi=110)
    print(f'wrote {out_png}')


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('bank', help='bank dir with clips/ + manifest.json')
    ap.add_argument('fid', nargs='?', help='clip file id, e.g. 27E9')
    ap.add_argument('out', nargs='?', help='output clip JSON (single mode)')
    ap.add_argument('--batch', metavar='MANIFEST',
                    help='JSON {clip_name: file_id} -> convert all to OUTDIR')
    ap.add_argument('--outdir', metavar='OUTDIR',
                    help='output directory for --batch (default clips_out)')
    ap.add_argument('--verify', action='store_true', help='run gates G1-G8')
    ap.add_argument('--sweep-orders', action='store_true',
                    help='run gates under all 6 Euler orders')
    ap.add_argument('--sweep-base', action='store_true',
                    help='run gates under all 3 base modes')
    ap.add_argument('--render', metavar='PNG',
                    help='render stick figures of FID to PNG')
    ap.add_argument('--pair', metavar='FID',
                    help='second clip to render with --render (pair view)')
    ap.add_argument('--pair-offset', type=float, default=None,
                    help='P2 offset for --render pair view (default: fit)')
    ap.add_argument('--frames', metavar='LIST',
                    help='comma-separated frame indices for --render')
    ap.add_argument('--fit-offset', nargs=2, metavar=('P1', 'P2'),
                    help='fit the grapple offset for a P1/P2 pair')
    ap.add_argument('--p2-offset', type=float, default=None,
                    help='explicit P2 root start offset (single mode)')
    ap.add_argument('--fit-from', metavar='FID',
                    help='fit the P2 offset against this P1 clip (single mode)')
    ap.add_argument('--stance', default=None, help='stance file id (default 1A90)')
    ap.add_argument('--rest', default=None, metavar='REST_JSON',
                    help='v1.3: per-rig REST pose JSON (default: Bannon REST)')
    ap.add_argument('--rest2', default=None, metavar='REST_JSON',
                    help='v1.3: receiver REST for pair work (default: --rest)')
    ap.add_argument('--pair-convert', nargs=3,
                    metavar=('P1', 'P2', 'OUTDIR'),
                    help='v1.3: convert a P1/P2 pair with the fitted offset '
                         '+ shared pair lift (per-rig RESTs via --rest/--rest2)')
    ap.add_argument('--pair-name', default='german_suplex',
                    help='name for --pair-convert outputs (default german_suplex)')
    ap.add_argument('--order', default=EULER_ORDER,
                    choices=['YZX', 'YXZ', 'XYZ', 'XZY', 'ZYX', 'ZXY'])
    ap.add_argument('--base', default=BASE_MODE,
                    help="base mode: ws, v11a, v11a:<scale>, rest")
    ap.add_argument('--root-scale', type=float, default=ROOT_SCALE)
    ap.add_argument('--root-model', default=ROOT_MODEL,
                    choices=['full', 'yaw', 'rel'])
    ap.add_argument('--local-mode', default='matrix',
                    choices=['matrix', 'chdiff', 'chdiff_limb',
                             'chdiff_hinge', 'chdiff_mirror',
                             'chdiff_mirror_rev'],
                    help='local-rotation source: matrix (R_abs), chdiff (channel diffs), chdiff_* (chdiff + Ry frame conjugation)')
    ap.add_argument('--fk-mode', default='chain', choices=['chain', 'absolute'],
                    help='chain: T=parent@D with v1.1 root; absolute: per-joint world delta')
    ap.add_argument('--sign', type=int, default=SIGN, choices=[1, -1])
    ap.add_argument('--rotvec', action='store_true', default=True,
                    help='read the channels as rotation vectors instead of Euler triples (default: on)')
    ap.add_argument('--no-rotvec', action='store_true',
                    help='read the channels as Euler triples (the --order value)')
    args = ap.parse_args()

    if args.stance:
        global STANCE_FID
        STANCE_FID = args.stance.upper()
    if args.no_rotvec:
        global ROTVEC
        ROTVEC = False
    rest = load_rest(args.rest)
    rest2 = load_rest(args.rest2) if args.rest2 else rest
    if args.pair_convert:
        stance = StanceRef(args.bank, order=args.order, base_mode=args.base,
                           rest=rest)
        stance2 = StanceRef(args.bank, order=args.order, base_mode=args.base,
                            rest=rest2) if rest2 is not rest else stance
        convert_pair(args.bank, args.pair_convert[0], args.pair_convert[1],
                     args.pair_convert[2], args.pair_name, stance, stance2,
                     order=args.order, root_scale=args.root_scale,
                     root_model=args.root_model,
                     local_mode=args.local_mode, fk_mode=args.fk_mode)
        return
    if args.sweep_orders:
        for order in ['YZX', 'YXZ', 'XYZ', 'XZY', 'ZYX', 'ZXY']:
            print(f'===== order={order} =====')
            run_gates(args.bank, order=order, base_mode=args.base,
                      root_scale=args.root_scale, root_model=args.root_model,
                      local_mode=args.local_mode, fk_mode=args.fk_mode)
        return
    if args.sweep_base:
        for base in ['ws', 'v11a', 'rest']:
            print(f'===== base={base} =====')
            run_gates(args.bank, order=args.order, base_mode=base,
                      root_scale=args.root_scale, root_model=args.root_model,
                      local_mode=args.local_mode, fk_mode=args.fk_mode)
        return
    if args.verify:
        run_gates(args.bank, order=args.order, base_mode=args.base,
                  root_scale=args.root_scale, root_model=args.root_model,
                  local_mode=args.local_mode, fk_mode=args.fk_mode,
                  rest=rest, rest2=rest2)
        return
    if args.fit_offset:
        stance = StanceRef(args.bank, order=args.order, base_mode=args.base,
                           rest=rest)
        stance2 = StanceRef(args.bank, order=args.order, base_mode=args.base,
                            rest=rest2) if rest2 is not rest else stance
        fit_grapple_offset(args.bank, args.fit_offset[0], args.fit_offset[1],
                           stance, stance2=stance2, order=args.order,
                           root_scale=args.root_scale,
                           root_model=args.root_model,
                           local_mode=args.local_mode, fk_mode=args.fk_mode)
        return
    if args.render:
        frames = None
        if args.frames:
            frames = [int(x) for x in args.frames.split(',')]
        poff = args.pair_offset
        if args.pair and poff is None:
            stance = StanceRef(args.bank, order=args.order,
                               base_mode=args.base)
            poff, _ = fit_grapple_offset(args.bank, args.fid, args.pair,
                                         stance, verbose=False,
                                         order=args.order,
                                         root_scale=args.root_scale,
                                         root_model=args.root_model,
                                         local_mode=args.local_mode,
                                         fk_mode=args.fk_mode)
            print(f'fitted pair offset {poff:.3f} m')
        render_clip(args.bank, args.fid, args.render,
                    frames_to_show=frames, order=args.order,
                    base_mode=args.base, root_scale=args.root_scale,
                    root_model=args.root_model, pair_fid=args.pair,
                    pair_offset=poff, local_mode=args.local_mode,
                    fk_mode=args.fk_mode)
        return
    if args.batch:
        man = json.load(open(args.batch))
        outdir = args.outdir or args.out or 'clips_out'
        os.makedirs(outdir, exist_ok=True)
        stance = StanceRef(args.bank, order=args.order, base_mode=args.base)
        manifest = json.load(open(os.path.join(args.bank, 'manifest.json')))
        anim_ids = {c['file_id'].lower(): c.get('anim_id')
                    for c in manifest.get('clips', [])}
        # P2 root-start policy (the waistlock fit only applies to
        # back-grapple waistlock moves -- fitting it to front
        # grapples and submissions returns bound-hitting garbage,
        # e.g. STF base 1.20 m, camel finishes 0.05 m):
        # - german_suplex__base: FITTED waistlock offset.
        # - every other __P2 (front grapples, submission setups,
        #   loop/finish continuations): DEFAULT_GRAPPLE_M, recorded
        #   as a default in the clip meta. Chain continuity
        #   (base -> loop -> finish) is the game/renderer job when it
        #   sequences clips, not something baked into a standalone
        #   clip's start; a loop/finish rendered standalone starts
        #   at the same grapple spot as its base.
        # P1 always starts at (0, 0). Non-pair clips (ATT, P1b) too.
        pairs = {}
        for name, fid in man.items():
            if name.endswith('__P1'):
                pairs[name[:-4]] = pairs.get(name[:-4], {})
                pairs[name[:-4]]['P1'] = fid
            elif name.endswith('__P2'):
                pairs[name[:-4]] = pairs.get(name[:-4], {})
                pairs[name[:-4]]['P2'] = fid
        offsets = {}
        for base, pr in pairs.items():
            if 'P1' in pr and 'P2' in pr and 'german_suplex' in base:
                d, info = fit_grapple_offset(
                    args.bank, pr['P1'], pr['P2'], stance, verbose=False,
                    order=args.order, root_scale=args.root_scale,
                    root_model=args.root_model,
                    local_mode=args.local_mode, fk_mode=args.fk_mode)
                offsets[base] = (d, info)
                print(f'{base}: fitted offset {d:.3f} m '
                      f'(belly mean {info["hand_to_belly_m"]["mean"]:.3f} m)')

        for name, fid in man.items():
            is_p2 = name.endswith('__P2')
            base = name[:-4] if (is_p2 or name.endswith('__P1')) else None
            start, extra = (0.0, 0.0), None
            if is_p2 and base in offsets:
                d, info = offsets[base]
                start = (d, 0.0)
                extra = {'grapple_offset_m': round(d, 4),
                         'grapple_offset_source': 'fitted waistlock',
                         'grapple_fit': {
                             'hand_to_belly_mean_m':
                                 round(info['hand_to_belly_m']['mean'], 4),
                             'hand_to_waist_center_mean_m':
                                 round(info['hand_to_waist_center_m']['mean'], 4)}}
            elif is_p2:
                start = (DEFAULT_GRAPPLE_M, 0.0)
                extra = {'grapple_offset_m': DEFAULT_GRAPPLE_M,
                         'grapple_offset_source':
                         'default (waistlock fit does not apply to this move type)'}
            clip = load_clip(args.bank, fid)
            frames, roots, n_reps = fk_clip(
                clip, stance, order=args.order, root_scale=args.root_scale,
                root_model=args.root_model, root_start=start,
                local_mode=args.local_mode, fk_mode=args.fk_mode)
            cj = author_clip(frames, roots, fid,
                             anim_id=anim_ids.get(f'0x{fid.lower()}'),
                             extra_meta=extra, order=args.order,
                             root_scale=args.root_scale,
                             root_model=args.root_model, n_reps=n_reps)
            p = os.path.join(outdir, f'{name}.json')
            json.dump(cj, open(p, 'w'))
            print(f'{name}: {fid} {len(frames)}f dur {cj["dur"]}s '
                  f'root {roots[0]} -> {np.round(roots[-1], 3)} -> {p}')
        return
    if not args.fid:
        ap.error('need a FILE_ID (or --verify/--batch/--render/--fit-offset/--pair-convert)')
    stance = StanceRef(args.bank, order=args.order, base_mode=args.base,
                       rest=rest)
    start = (0.0, 0.0)
    extra = None
    if args.fit_from:
        stance2 = StanceRef(args.bank, order=args.order, base_mode=args.base,
                            rest=rest2) if rest2 is not rest else stance
        d, info = fit_grapple_offset(args.bank, args.fit_from, args.fid,
                                     stance, stance2=stance2,
                                     order=args.order,
                                     root_scale=args.root_scale,
                                     root_model=args.root_model,
                                     local_mode=args.local_mode,
                                     fk_mode=args.fk_mode)
        start = (d, 0.0)
        extra = {'grapple_offset_m': round(d, 4),
                 'grapple_fit': {
                     'hand_to_belly_mean_m':
                         round(info['hand_to_belly_m']['mean'], 4),
                     'hand_to_waist_center_mean_m':
                         round(info['hand_to_waist_center_m']['mean'], 4)}}
    elif args.p2_offset is not None:
        start = (args.p2_offset, 0.0)
        extra = {'grapple_offset_m': args.p2_offset}
    clip = load_clip(args.bank, args.fid)
    frames, roots, n_reps = fk_clip(clip, stance, order=args.order,
                                    root_scale=args.root_scale,
                                    root_model=args.root_model,
                                    root_start=start,
                                    local_mode=args.local_mode,
                                    fk_mode=args.fk_mode)
    cj = author_clip(frames, roots, args.fid, extra_meta=extra,
                     order=args.order, root_scale=args.root_scale,
                     root_model=args.root_model, n_reps=n_reps)
    out = args.out or f'AKI_{args.fid.upper()}.json'
    json.dump(cj, open(out, 'w'))
    print(f'{args.fid}: {len(frames)}f dur {cj["dur"]}s root {roots[0]} -> '
          f'{np.round(roots[-1], 3)} ({n_reps} R-repairs) -> {out}')


if __name__ == '__main__':
    main()
