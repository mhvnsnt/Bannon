#!/usr/bin/env python3
"""ur_bank_to_bannon.py - Urban Reign motion bank -> Bannon banked-clip converter.

Reads a decoded Urban Reign motion bank and writes Bannon clip JSONs in the
banked-clip format (assets/moves/clips/*.json), following the AKI retarget's
conventions (docs/AKI-RETARGET-PLAN.md): joint POSITIONS per frame from FK,
bone lengths from Bannon REST, 60 fps timing, root motion OM-y-only (v1).

Two input shapes (both are teardown outputs; see docs in the UR teardown):
  1. --bank DIR : ur_bank_convert output (skeleton.json + clips.json +
     rows.pack.json, wh-anim-pack/1: base64 i16 quats xyzw, scale 32767,
     one row per frame, 21 quats in GLB-node order, + parallel root_t).
     Needs --glb: the GLB the bank was converted against (char001 for the
     three general banks) -- the pack's quats are q_bindlocal x q_euler, so
     the storing GLB's node binds are needed to recover the euler deltas.
  2. --glb FILE [--clip NAME] : a game GLB with embedded animations
     (western-heart game/assets/models/street-reign/charNNN.glb, ur_embed
     output). The GLB is its own storing GLB; --clip picks one animation
     (default: all ur_m* animations).

Bone map (game bone -> Bannon joint) and the full derivation live in
ur_bone_map.json (same directory) and are summarized in the module docstring
of BONE_MAP below. The reference skeleton (bind poses per game bone, with
provenance) is ur_reference_skeleton.json; pass --ref to use another copy.

Pipeline (per clip, per frame):
  1. Recover euler deltas: qe[track] = inv(qbind_GLB[track]) x q_stored[track]
     (qbind-swap; the pack/GLB stores q_bindlocal x q_euler). Track index =
     game bone index for rotations (see BONE_MAP note). Track 12 (root) has
     no rotation in the GLB and a bogus position-as-euler quat in the pack:
     ignored in both shapes; the root rotation stays at bind.
  2. FK over PARENT_GAME (the game hierarchy) with the reference skeleton's
     bind rotations and BANNON segment lengths (AKI precedent S3.1c): the
     UR bind supplies only the segment DIRECTIONS. Root translation: vertical
     component only (AKI v1 root rule); horizontal travel is dropped and
     recorded in the _ur metadata block.
  3. Frame map UR -> Bannon: Bannon(x,y,z) = UR(x,z,y). This is a REFLECTION
     (det -1), not a rotation: UR is Z-up with a left-handed (forward, up,
     left) triple, Bannon is Y-up with a right-handed one, so no proper
     rotation preserves forward + up + left at once. The reflection keeps
     the correct arm/leg on the correct side (what the physics and the
     visuals depend on) at the cost of flipping spin chirality. G5 caveat:
     validate handedness against real Urban Reign footage before trusting
     the mapping (AKI-RETARGET-PLAN S5 Q6 / S6.1 G5).
  4. Grounding: the pelvis height at frame 0 is set so the lowest ankle sits
     at Bannon's REST ankle height (0.12 m); later frames ride the root's
     vertical delta (x scale s). No horizontal pelvis motion (AKI v1).
  5. Cleanup: median-3 de-spike (removes single-frame .gyu decode spikes)
     + optional [1,2,1]/4 smoothing pass (AKI cleanup parity; --no-smooth
     off) + per-frame floor clamp (keeps the output above the floor: UR's
     falls/throws drop up to ~5.7 m, which would sink through Bannon's ring
     without it; --no-floor-clamp off). The clamp only engages when a joint
     would penetrate, so jumps are preserved.

Output clip JSON: {dur, keys: [{t, pose: {18 joints}}], _ur: {...}}.
18 joints: pelvis, spineLow, spineMid, chest, neck, head, shL, shR, elL, elR,
haL, haR, hipL, hipR, knL, knR, ftL, ftR. neck is a lerp(chest, head, 0.5135)
(chest->neck / chest->head from REST); the engine's _fillPose derives the
rest (clavicles, scapulae, wrists, ankles) the same way.

Unmapped game bones (recorded, never silently dropped): 7, 11 (hand tips --
no Bannon joint beyond ha; same as the AKI precedent for hands/fingers),
16, 20 (toes -- no Bannon joint beyond ft). Head-cluster bones 30-36 and
accessory bones 38+ have no motion tracks in the 21-track banks and no
Bannon counterpart.

Never invents names: ur_name comes from the caller (--name) or stays null.
"""
import argparse, base64, json, math, os, struct, sys
import numpy as np

# ---------------------------------------------------------------------------
# Bone map: game bone id -> (Bannon joint, parent game bone, Bannon seg len m)
# Segment lengths: spine/shoulder/pelvis->hip from Bannon REST straight lines
# (BANNON_v150.html); limbs from AKI-RETARGET-PLAN S3.1c (upper arm 0.34,
# forearm 0.34, thigh 0.45, shin 0.40 -- REST straight lines are foreshortened
# by the guard bend, so the plan's canonical lengths are used instead).
#   pelvis->spineLow 0.15 | spineLow->spineMid 0.1746 | spineMid->chest 0.0894
#   chest->head 0.37 | spineMid->sh 0.2608 | pelvis->hip 0.176
# Parent map (game hierarchy, from ur_skin_bake PARENT_GAME):
PARENT_GAME = {12: None, 0: 12, 1: 0, 2: 1, 3: 2, 4: 1, 5: 4, 6: 5, 7: 6,
               8: 1, 9: 8, 10: 9, 11: 10, 13: 12, 14: 13, 15: 14, 16: 15,
               17: 12, 18: 17, 19: 18, 20: 19}
BONE_MAP = {
    12: ('pelvis', None, 0.0),
    0: ('spineLow', 12, 0.15),
    1: ('spineMid', 0, 0.1746),
    2: ('chest', 1, 0.0894),
    3: ('head', 2, 0.37),
    4: ('shR', 1, 0.2608),
    5: ('elR', 4, 0.34),
    6: ('haR', 5, 0.34),
    8: ('shL', 1, 0.2608),
    9: ('elL', 8, 0.34),
    10: ('haL', 9, 0.34),
    13: ('hipR', 12, 0.176),
    14: ('knR', 13, 0.45),
    15: ('ftR', 14, 0.40),
    17: ('hipL', 12, 0.176),
    18: ('knL', 17, 0.45),
    19: ('ftL', 18, 0.40),
}
# ft is authored from the ankle position shifted down 0.07 m (Bannon ank->ft):
# the UR ankle is the ankle joint (REST y 0.12) while Bannon's ft is the
# foot-bottom joint (REST y 0.05). See convert_clip.
UNMAPPED = {
    7: 'hand tip R: no Bannon joint beyond ha (AKI precedent: fingers dropped)',
    11: 'hand tip L: no Bannon joint beyond ha (AKI precedent: fingers dropped)',
    16: 'toes R: no Bannon joint beyond ft (AKI precedent: ToeBase dropped)',
    20: 'toes L: no Bannon joint beyond ft (AKI precedent: ToeBase dropped)',
}
NECK_LERP = 0.1903 / 0.3706  # chest->neck / chest->head (REST)
ANKLE_REST_Y = 0.12          # Bannon REST ankle height (grounding reference)
FPS = 60
# Track index -> game bone for rotations: identity (the pack/GLB track at
# index n holds the rotation for game bone n -- the MB2NODE shift in
# ur_bank_convert/ur_embed cancels: game node n uses motion bone node2mb[n],
# and track n stores motion bone node2mb[n]). Root (12) has no rotation
# track: the .gyu's 21 tracks are mb0 = root POSITION + mb1-20 rotations for
# game bones 0-11, 13-20. Verified three ways: the bake code, the lariat
# euler analysis (knee 52 deg swing on track 14, elbows 50/57 deg on 5/9),
# and the lariat arm-swing mechanism (elbow bend raises the wrist).

# ---------------------------------------------------------------------------
# quat / matrix helpers (xyzw quats)
def quat_to_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])

def mat_to_quat(R):
    t = np.trace(R)
    if t > 0:
        s = np.sqrt(t + 1.0) * 2
        return np.array([(R[2, 1] - R[1, 2]) / s, (R[0, 2] - R[2, 0]) / s,
                         (R[1, 0] - R[0, 1]) / s, 0.25 * s])
    i = int(np.argmax(np.diag(R)))
    if i == 0:
        s = np.sqrt(1.0 + R[0, 0] - R[1, 1] - R[2, 2]) * 2
        return np.array([0.25 * s, (R[0, 1] + R[1, 0]) / s,
                         (R[0, 2] + R[2, 0]) / s, (R[2, 1] - R[1, 2]) / s])
    if i == 1:
        s = np.sqrt(1.0 + R[1, 1] - R[0, 0] - R[2, 2]) * 2
        return np.array([(R[0, 1] + R[1, 0]) / s, 0.25 * s,
                         (R[1, 2] + R[2, 1]) / s, (R[0, 2] - R[2, 0]) / s])
    s = np.sqrt(1.0 + R[2, 2] - R[0, 0] - R[1, 1]) * 2
    return np.array([(R[0, 2] + R[2, 0]) / s, (R[1, 2] + R[2, 1]) / s,
                     0.25 * s, (R[1, 0] - R[0, 1]) / s])

def qmul(a, b):
    x1, y1, z1, w1 = a; x2, y2, z2, w2 = b
    return np.array([w1 * x2 + x1 * w2 + y1 * z2 - z1 * y2,
                     w1 * y2 - x1 * z2 + y1 * w2 + z1 * x2,
                     w1 * z2 + x1 * y2 - y1 * x2 + z1 * w2,
                     w1 * w2 - x1 * x2 - y1 * y2 - z1 * z2])

def qinv(q):
    return np.array([-q[0], -q[1], -q[2], q[3]])

def qnorm(q):
    n = np.linalg.norm(q)
    return q / n if n > 0 else np.array([0.0, 0.0, 0.0, 1.0])

# ---------------------------------------------------------------------------
# GLB reading (JSON chunk + accessors; no Blender needed)
def load_glb(path):
    data = open(path, 'rb').read()
    ln = struct.unpack('<I', data[12:16])[0]
    g = json.loads(data[20:20 + ln])
    off = 20 + ln
    bln = struct.unpack('<I', data[off:off + 4])[0]
    return g, data[off + 8:off + 8 + bln]

def glb_acc(g, binx, ai):
    a = g['accessors'][ai]; bv = g['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    ct = {5126: '<f4', 5123: '<u2', 5125: '<u4', 5121: '<u1'}[a['componentType']]
    nc = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    arr = np.frombuffer(binx, dtype=ct, count=a['count'] * nc, offset=o)
    return arr.reshape(a['count'], nc) if nc > 1 else arr

def glb_qbind(g, binx):
    """Per-node local bind quats (GLB hierarchy) from the inverse bind matrices.
    This is the qbind ur_bank_convert/ur_embed composed with (q_local =
    q_bindlocal x q_euler), so it is the frame the qbind-swap inverts."""
    skin = g['skins'][0]; joints = skin['joints']
    ibm = [np.array(m).reshape(4, 4).T
           for m in glb_acc(g, binx, skin['inverseBindMatrices'])]
    W = {ji: np.linalg.inv(ibm[k]) for k, ji in enumerate(joints)}
    parent = {}
    for i, n in enumerate(g['nodes']):
        for c in n.get('children', []):
            parent[c] = i
    qbind = {}
    for ji in joints:
        par = parent.get(ji)
        L = W[ji] if par is None else np.linalg.inv(W[par]) @ W[ji]
        qbind[ji] = qnorm(mat_to_quat(L[:3, :3]))
    return qbind, W

def glb_animations(g, binx):
    """name -> {'rotation': {node: (times, quats xyzw)}, 'translation': {...}}"""
    out = {}
    for anim in g.get('animations', []):
        chans = {'rotation': {}, 'translation': {}}
        for c in anim['channels']:
            path = c['target']['path']
            if path not in chans:
                continue
            s = anim['samplers'][c['sampler']]
            times = glb_acc(g, binx, s['input'])
            vals = glb_acc(g, binx, s['output'])
            chans[path][c['target']['node']] = (times, vals)
        out[anim['name']] = chans
    return out

def sample_track(times, vals, t, is_rot):
    if t <= times[0]:
        return vals[0]
    if t >= times[-1]:
        return vals[-1]
    i = int(np.searchsorted(times, t)) - 1
    fr = (t - times[i]) / (times[i + 1] - times[i])
    if is_rot:
        # nlerp with sign alignment: q and -q are the same rotation, and a
        # naive lerp across a sign flip passes through zero and spikes.
        a, b = vals[i], vals[i + 1]
        if np.dot(a, b) < 0:
            b = -b
        return qnorm(a * (1 - fr) + b * fr)
    return vals[i] * (1 - fr) + vals[i + 1] * fr

# ---------------------------------------------------------------------------
# Bank reading (ur_bank_convert output: wh-anim/1 + wh-anim-pack/1)
def load_bank(bank_dir):
    skel = json.load(open(os.path.join(bank_dir, 'skeleton.json')))
    clips = json.load(open(os.path.join(bank_dir, 'clips.json')))['clips']
    pack = json.load(open(os.path.join(bank_dir, 'rows.pack.json')))
    return skel, clips, pack

def unpack_clip_rows(pack, name, nframes):
    """rows.pack.json rows[name]: base64 i16 quats, per frame 21 quats xyzw.
    Returns (nframes, 21, 4) float quats + (nframes, 3) root_t."""
    raw = base64.b64decode(pack['rows'][name])
    i16 = np.frombuffer(raw, dtype='<i2').astype(np.float64) / 32767.0
    q = i16.reshape(nframes, 21, 4)
    q = q / np.linalg.norm(q, axis=2, keepdims=True)
    rt = np.array(pack['root_t'][name], dtype=np.float64)
    return q, rt

# ---------------------------------------------------------------------------
# Reference skeleton -> FK tables
class RefSkel:
    def __init__(self, path):
        doc = json.load(open(path))
        self.scale = float(doc['scale_root'])
        self.bind = {int(k): np.array(v['bind_world'], dtype=float)
                     for k, v in doc['bones'].items()}
        # Local bind rotations under PARENT_GAME + segment directions.
        self.Rbind_local = {}
        self.seg_dir = {}   # game bone -> unit dir (parent->bone) in parent frame
        for b in range(21):
            par = PARENT_GAME[b]
            if par is None:
                self.Rbind_local[b] = self.bind[b][:3, :3].copy()
                continue
            Wp, Wb = self.bind[par], self.bind[b]
            L = np.linalg.inv(Wp) @ Wb
            self.Rbind_local[b] = L[:3, :3].copy()
            t = L[:3, 3]
            n = np.linalg.norm(t)
            if n < 1e-6:
                # Bone 0 coincides with the root in the bind: take the spine
                # axis (bone 0 -> bone 1) as the pelvis->spineLow direction.
                t = np.linalg.inv(Wp) @ np.append(self.bind[1][:3, 3], 1.0)
                t = t[:3] - np.linalg.inv(Wp)[:3, 3] * 0  # parent-frame dir
                t = (self.bind[1][:3, 3] - self.bind[0][:3, 3])
                t = np.linalg.inv(Wp[:3, :3]) @ t
                n = np.linalg.norm(t)
            self.seg_dir[b] = t / n
        # Bannon segment lengths (parent -> bone) from BONE_MAP.
        self.seg_len = {b: BONE_MAP[b][2] for b in BONE_MAP if b != 12}

TOPO = [12, 0, 13, 17, 1, 14, 18, 2, 4, 8, 15, 19, 3, 5, 9, 16, 20, 6, 10, 7, 11]

def fk_frame(ref, qe, root_delta_up):
    """One FK frame in UR space (Z-up). qe: game bone -> delta quat (or None
    for bind). root_delta_up: root vertical travel in UR units (frame - f0).
    Returns {game bone: (3,) position in UR space, root-relative + grounded
    so the pelvis sits at z=0 and the legs hang down in -Z}."""
    Rw = {}; Pw = {}
    Pw[12] = np.array([0.0, 0.0, root_delta_up * ref.scale])
    Rw[12] = ref.bind[12][:3, :3].copy()  # root rotation: bind-only (no track)
    for b in TOPO[1:]:
        if b not in ref.seg_len:
            continue  # unmapped leaf (hand tip / toes): no Bannon joint below
        par = PARENT_GAME[b]
        Rb = ref.Rbind_local[b]
        if qe.get(b) is not None:
            Rl = Rb @ quat_to_mat(qe[b])
        else:
            Rl = Rb
        Rw[b] = Rw[par] @ Rl
        Pw[b] = Pw[par] + Rw[par] @ (ref.seg_dir[b] * ref.seg_len[b])
    return Pw

def ur_to_bannon(p):
    """Frame map UR GLB space -> Bannon space (reflection, see docstring)."""
    return np.array([p[0], p[2], p[1]])

def smooth_poses(poses):
    """[1,2,1]/4 pass (AKI cleanup parity). poses: (nframes, njoints, 3)."""
    if len(poses) < 3:
        return poses
    out = poses.copy()
    out[1:-1] = (poses[:-2] + 2 * poses[1:-1] + poses[2:]) / 4.0
    return out

def median3_poses(poses):
    """3-tap median per joint per axis. Removes the single-frame spikes in the
    teardown's .gyu decode (e.g. char001 ur_m000: the spine track jumps 57 deg
    in one frame at key 20 and back at key 21 -- physically impossible, a
    decode artifact, present in both the GLB-embedded and pack shapes). A
    3-tap median only removes isolated one-frame excursions; it preserves
    steps (impacts) and smooth fast motion."""
    if len(poses) < 3:
        return poses
    out = poses.copy()
    out[1:-1] = np.median(
        np.stack([poses[:-2], poses[1:-1], poses[2:]]), axis=0)
    return out

JOINTS18 = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
            'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
            'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR']
GAME2JOINT = {b: BONE_MAP[b][0] for b in BONE_MAP}

def convert_clip(ref, qe_frames, root_t, meta, do_smooth=True, do_despike=True,
                 do_floor_clamp=True):
    """qe_frames: list per frame of {game bone: delta quat}; root_t: (n,3)
    root translation (UR space, absolute as stored). Returns (clip_dict, stats)."""
    nframes = len(qe_frames)
    root_t = np.asarray(root_t, dtype=float)
    # Vertical root travel only (AKI v1); horizontal is dropped + recorded.
    up_travel = root_t[:, 2] - root_t[0, 2]
    horiz = root_t[:, :2] - root_t[0, :2]
    horiz_dist = float(np.max(np.linalg.norm(horiz, axis=1))) if nframes else 0.0
    horiz_dir = None
    if horiz_dist > 1e-6:
        k = int(np.argmax(np.linalg.norm(horiz, axis=1)))
        horiz_dir = [round(float(x), 3) for x in horiz[k]]
    # FK all frames (root-relative; pelvis z carries the vertical travel).
    raw = []
    for f in range(nframes):
        raw.append(fk_frame(ref, qe_frames[f], up_travel[f]))
    # Grounding: shift so the lowest ankle at frame 0 sits at ANKLE_REST_Y.
    # (FK is in UR space, Z-up; ankle z is the height.)
    ank0 = min(raw[0][15][2], raw[0][19][2])
    z_off = ANKLE_REST_Y - ank0 * 1.0  # FK already in metres (Bannon segs)
    # NOTE: FK positions are metres (Bannon segment lengths); the root travel
    # is scaled by ref.scale. The bind positions enter only as directions.
    poses = np.zeros((nframes, len(JOINTS18), 3))
    for f in range(nframes):
        Pw = raw[f]
        jpos = {}
        for b, jn in GAME2JOINT.items():
            p = Pw[b].copy()
            p[2] += z_off
            jpos[jn] = ur_to_bannon(p)
        # pelvis x/z forced to 0 (AKI v1: OM-x/z dropped; the FK pelvis is
        # already at x=z=0 by construction, this just guards the invariant)
        jpos['pelvis'][0] = 0.0
        jpos['pelvis'][2] = 0.0
        # ft is the foot-BOTTOM joint (Bannon REST ft y 0.05, ank y 0.12):
        # the UR ankle sits at ankle height, so shift ft down by the Bannon
        # ank->ft offset (0.07) so planted feet touch the floor (AKI clips
        # have ft y 0.05 at rest). ha stays at the wrist (AKI parity).
        jpos['ftR'][1] -= 0.07
        jpos['ftL'][1] -= 0.07
        jpos['neck'] = jpos['chest'] + NECK_LERP * (jpos['head'] - jpos['chest'])
        for j, jn in enumerate(JOINTS18):
            poses[f, j] = jpos[jn]
    if do_despike:
        poses = median3_poses(poses)
    if do_smooth:
        poses = smooth_poses(poses)
    # Per-frame floor clamp (last step, so the output never goes under the
    # floor). UR's falls/throws drop the root up to ~5.7 m (rooftop falls);
    # the AKI clips never need this (their vertical motion is bounded), but
    # without it a UR fall sinks straight through Bannon's ring floor. The
    # clamp only engages when a joint would penetrate (it never touches
    # airborne frames, so jumps are preserved): the body falls to the floor
    # and rests there, which is what the engine's physics would do anyway.
    # It does NOT fix the missing root rotation (a falling body can't tumble,
    # a lying body can't lie flat) -- it only guarantees playability.
    max_lift = 0.0
    if do_floor_clamp:
        for f in range(nframes):
            lowest = float(poses[f, :, 1].min())
            if lowest < 0.05:
                lift = 0.05 - lowest
                poses[f, :, 1] += lift
                max_lift = max(max_lift, lift)
    # Per-frame facing yaw (AKI plan S5 Q5), from the shoulder line of the
    # CLEANED poses (so the .gyu decode spikes don't pollute it).
    J = {jn: i for i, jn in enumerate(JOINTS18)}
    yaw = []
    for f in range(nframes):
        right = poses[f, J['shR']] - poses[f, J['shL']]
        fwd = np.cross(right, np.array([0.0, 1.0, 0.0]))
        n = np.linalg.norm(fwd)
        yaw.append(math.degrees(math.atan2(fwd[2], fwd[0])) if n > 1e-9 else 0.0)
    yaw = np.array(yaw)
    keys = []
    for f in range(nframes):
        pose = {jn: [round(float(x), 4) for x in poses[f, j]]
                for j, jn in enumerate(JOINTS18)}
        keys.append({'t': round(f / FPS, 4), 'pose': pose})
    yaw_total = float(yaw[-1] - yaw[0]) if nframes else 0.0
    # unwrap for the total (a spin may cross +-180)
    if nframes:
        yaw_total = float(np.degrees(np.angle(np.exp(1j * np.radians(yaw[-1] - yaw[0])))))
    stats = {
        'frames': nframes,
        'pelvis_y_min': round(float(poses[:, 0, 1].min()), 4),
        'pelvis_y_max': round(float(poses[:, 0, 1].max()), 4),
        'pelvis_y_f0': round(float(poses[0, 0, 1]), 4),
        'min_joint_y': round(float(poses[:, :, 1].min()), 4),
        'max_step_m': round(float(np.max(np.linalg.norm(np.diff(poses, axis=0), axis=2))) if nframes > 1 else 0.0, 4),
        'nan_count': int(np.isnan(poses).sum()),
        'yaw_total_deg': round(yaw_total, 1),
        'root_travel_m': round(horiz_dist * ref.scale, 3),
        'root_travel_dir_ur': horiz_dir,
        'ground_offset_m': round(float(z_off), 4),
    }
    clip = {
        'dur': round(nframes / FPS, 3),
        'keys': keys,
        '_ur': {
            'file_id': meta.get('file_id'),
            'fps': FPS,
            'bank': meta.get('bank'),
            'fighter': meta.get('fighter'),
            'ur_name': meta.get('ur_name'),
            'motion_index': meta.get('motion_index'),
            'converter': 'tools/moves/ur_bank_to_bannon.py v1 (rotation-only FK, Bannon lengths)',
            'root': 'OM-y pelvis height only; OM-x/z dropped (v1, AKI parity)',
            'cleanup': ('median-3 despike + ' if do_despike else '') + (
                '[1,2,1]/4 pass' if do_smooth else 'none'),
            'scale': round(ref.scale, 4),
            'frame_map': 'Bannon(x,y,z) = UR(x,z,y) [reflection; see converter docstring]',
            'yaw_total_deg': stats['yaw_total_deg'],
            'yaw_deg': [round(float(y), 1) for y in yaw],
            'root_travel_m': stats['root_travel_m'],
            'root_travel_dir_ur': horiz_dir,
            'floor_clamp_max_lift_m': round(float(max_lift), 3),
            'unmapped': UNMAPPED,
        },
    }
    return clip, stats

# ---------------------------------------------------------------------------
# Input adapters: both shapes yield (qe_frames, root_t, nframes) per clip.
def deltas_from_stored(qbind, q_stored):
    """qbind-swap per track: qe = inv(qbind) x q_stored. q_stored: (21,4)."""
    qe = {}
    for ji in range(21):
        if ji == 12:
            continue  # root: no rotation (GLB) / bogus (pack) -- bind-only
        qe[ji] = qnorm(qmul(qinv(qbind[ji]), q_stored[ji]))
    return qe

def iter_bank_clips(bank_dir, glb_path, only=None):
    skel, clips_meta, pack = load_bank(bank_dir)
    g, binx = load_glb(glb_path)
    qbind, _ = glb_qbind(g, binx)
    bank_name = os.path.basename(os.path.abspath(bank_dir))
    for cm in clips_meta:
        name = cm['name']
        if only and name not in only:
            continue
        nframes = cm['frames']
        q, rt = unpack_clip_rows(pack, name, nframes)
        qe_frames = [deltas_from_stored(qbind, q[f]) for f in range(nframes)]
        yield name, qe_frames, rt, {'bank': bank_name, 'file_id': name,
                                    'motion_index': cm['motion'],
                                    'fighter': None, 'ur_name': None}

def iter_glb_clips(glb_path, only=None):
    g, binx = load_glb(glb_path)
    qbind, _ = glb_qbind(g, binx)
    anims = glb_animations(g, binx)
    fighter = os.path.splitext(os.path.basename(glb_path))[0]
    for name, chans in sorted(anims.items()):
        if only and name not in only:
            continue
        if name == 'Idle':
            continue
        rot = chans['rotation']
        # frame count from the longest rotation track (times are seconds)
        nframes = 0
        for node, (times, vals) in rot.items():
            nframes = max(nframes, int(round(times[-1] * FPS)) + 1)
        if nframes == 0:
            continue
        tr = chans['translation'].get(12)
        root_t = []
        qe_frames = []
        for f in range(nframes):
            t = f / FPS
            q_stored = np.zeros((21, 4))
            for ji in range(21):
                if ji in rot:
                    q_stored[ji] = sample_track(*rot[ji], t, True)
                else:
                    q_stored[ji] = qbind[ji]  # no channel -> bind (delta 0)
            qe_frames.append(deltas_from_stored(qbind, q_stored))
            root_t.append(sample_track(*tr, t, False) if tr is not None
                          else np.zeros(3))
        yield name, qe_frames, np.array(root_t), {
            'bank': None, 'file_id': name,
            'motion_index': int(name[4:]) if name.startswith('ur_m') else None,
            'fighter': fighter, 'ur_name': None}

# ---------------------------------------------------------------------------
def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    src = ap.add_mutually_exclusive_group(required=True)
    src.add_argument('--bank', help='ur_bank_convert output dir')
    src.add_argument('--glb', help='game GLB with embedded animations')
    ap.add_argument('--glb-for-bank', dest='glb_for_bank',
                    help='storing GLB for --bank (default: char001 lookup)')
    ap.add_argument('--clip', action='append', dest='clips',
                    help='convert only this clip (repeatable; default: all)')
    ap.add_argument('--ref', default=os.path.join(
        os.path.dirname(os.path.abspath(__file__)), 'ur_reference_skeleton.json'),
        help='reference skeleton sidecar')
    ap.add_argument('--map', dest='map_path', default=None,
                    help='bone map JSON (default: built-in BONE_MAP, identical '
                         'to ur_bone_map.json shipped alongside)')
    ap.add_argument('--name', default=None,
                    help='ur_name for a single clip (never guessed; omit for null)')
    ap.add_argument('--out', default='.',
                    help='output directory for clip JSONs')
    ap.add_argument('--dry-run', action='store_true',
                    help='decode every row/clip without writing files')
    ap.add_argument('--no-smooth', action='store_true',
                    help='skip the [1,2,1]/4 smoothing pass')
    ap.add_argument('--no-despike', action='store_true',
                    help='skip the median-3 de-spike pass (not recommended: '
                         'the .gyu decode has single-frame spikes)')
    ap.add_argument('--no-floor-clamp', action='store_true',
                    help='skip the per-frame floor clamp (falls/throws will '
                         'sink through the floor)')
    args = ap.parse_args(argv)

    if args.map_path:
        # The map file documents the same table; the converter's built-in
        # BONE_MAP is authoritative for segment lengths (validated).
        mdoc = json.load(open(args.map_path))
        assert mdoc['format'] == 'ur-bone-map/1', 'not a ur-bone-map/1 file'

    ref = RefSkel(args.ref)
    only = set(args.clips) if args.clips else None
    if args.bank:
        glb_path = args.glb_for_bank or args.glb
        if not glb_path:
            ap.error('--bank needs --glb-for-bank (the GLB the bank was '
                     'converted against; char001 for the general banks)')
        it = iter_bank_clips(args.bank, glb_path, only)
    else:
        it = iter_glb_clips(args.glb, only)

    n_ok = 0
    for name, qe_frames, root_t, meta in it:
        if args.name and len(qe_frames):
            meta['ur_name'] = args.name
        if args.dry_run:
            bad = sum(1 for fr in qe_frames for q in fr.values()
                      if not np.all(np.isfinite(q)))
            print(f'{name}: {len(qe_frames)} frames, '
                  f'root_t {np.asarray(root_t).shape}, non-finite deltas: {bad}')
            n_ok += 1
            continue
        clip, stats = convert_clip(ref, qe_frames, root_t, meta,
                                   do_smooth=not args.no_smooth,
                                   do_despike=not args.no_despike,
                                   do_floor_clamp=not args.no_floor_clamp)
        os.makedirs(args.out, exist_ok=True)
        out_path = os.path.join(args.out, f'UR_{name}.json')
        json.dump(clip, open(out_path, 'w'), indent=1)
        print(f'{name}: {stats["frames"]}f pelvis_y '
              f'{stats["pelvis_y_min"]:.2f}..{stats["pelvis_y_max"]:.2f} '
              f'max_step {stats["max_step_m"]:.3f} yaw {stats["yaw_total_deg"]:+.1f}deg '
              f'travel {stats["root_travel_m"]:.2f}m -> {out_path}')
        n_ok += 1
    print(f'{"decoded" if args.dry_run else "converted"} {n_ok} clip(s)')
    return 0

if __name__ == '__main__':
    sys.exit(main())
