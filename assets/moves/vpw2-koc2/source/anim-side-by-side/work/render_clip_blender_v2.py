#!/usr/bin/env python3
"""render_clip_blender_v2.py — position-true retarget (two-bone IK + root
motion + bone-length adaptation). Fixes the v1 driver
(render_clip_blender.py), which was DIRECTION-ONLY swing retarget: each bone
got a minimal swing aligning its rest direction to the clip segment
direction, never looking at where the clip's joints actually ARE.

V1's measured failures (German clips, BANNON rig):
  * PROPORTIONS: rig arms 0.468 m vs clip 0.736 m (37% short); rig legs
    0.96 m vs clip 0.838 m (14% long). Direction-only retarget lands the
    hands ~0.27 m short of the clip's hand positions whenever the arm is
    extended. The moves literally cannot connect.
  * NO IK, NO TWIST: minimal swing drops twist; no IK pass — hands/feet land
    wherever the rig's proportions put them, never on the clip's targets.
  * NO ROOT MOTION: the receiver sits at a FIXED --recv-offset.
  * (Found while building v2) WRONG LIMB ROOTS: v1 pivots the legs from the
    Hips tail (spine base), ~0.20 m from the clip hip joint, and the arms
    from the shoulder-bone tail, ~0.21 m from the clip shoulder joint.
    Even with matched segment lengths, v1-style roots cannot reach the
    clip's hand/foot positions (standing leg reach needed ~0.95 m vs the
    clip leg's 0.838 m).

V2 method:
  * Two-bone IK for the 4 limb chains (shoulder->elbow->wrist,
    hip->knee->ankle): the wrist/ankle lands EXACTLY on the clip's ha/ft
    position, with the bend plane (pole) from the clip's elbow/knee
    position. Chain roots are placed AT the clip joints (shL/shR/hipL/
    hipR) — legal because every BANNON bone has use_connect=False — so
    reach is guaranteed by the clip's own geometry (with matched segment
    lengths, |target - root| <= L1+L2 always). Reach-limit clamping
    (extend fully toward unreachable targets) exists as a safety net and
    is counted; it should never bind in clip-root mode.
  * Bone-length adaptation: each driven limb bone gets a pose-bone Y scale
    so its length matches the clip segment length for that move (scale =
    clip max segment length / rig bone length; max, not mean, so the IK
    reach limit never binds on the most-extended frame). The scale is written via
    the pose-bone scale channel, NOT baked into the basis matrix.
  * Scale-aware basis solve: a scaled parent shears its child's world
    matrix (Blender composes parent.matrix @ rest_par^-1 @ rest_child @
    basis). Decomposing a sheary matrix into TRS channels drops the shear
    and the joint lands cm off-target. V2 instead SOLVES for the rigid
    basis (translation + rotation) that produces the desired head +
    direction under the parent's KNOWN evaluated matrix C:
    t = C^-1 @ head_desired, and R takes the bone Y axis to
    normalize(C_lin^-1 @ dir_desired), with the twist kept as close to
    v1's as possible (minimal correction swing on top of the v1-style
    basis rotation). Heads and directions land exactly; only the roll
    (twist) is approximate, and roll does not move joint positions.
    The evaluated parent matrix (including the roll from the C-solve) is
    tracked per bone so children solve against the true parent matrix.
    The bone's own scale channel is set to s * k, where
    k = |C_lin^-1 @ dir| is the parent's stretch along the bone's
    direction — without this the tail lands at s*L/k instead of s*L
    (measured: shin 0.036 m short, k = 1.0923 from the thigh's 0.9
    scale).
  * Root motion: keys[i]["root"] = [x, z] (clip space, x forward, z left)
    is added to all joint positions before posing. Missing root = [0,0]
    (backward-compatible). When the RECEIVER clip has a root channel, its
    root trajectory REPLACES the fixed --recv-offset.
  * Hips-basis orientation + spine direction posing are kept from v1
    (those are correct). The v1 fixes are all ported: the lying-body rule,
    the v1-frozen-hip correction (moved from the grounding target INTO
    the leg joint positions — see below), auto-framing (joint-aware top),
    static-hold frame copy (now also compares the root channel), floor
    clamp (cap +0.30 m).
  * V1-FROZEN-HIP CORRECTION, V2 FORM: v1 corrected the GROUNDING target
    (foot_y += pelvis - 0.90) because its swing-posed legs pivot from the
    lifted pelvis, so its ankles were already near the corrected height.
    With IK the ankles land exactly on the clip foot positions — which for
    frozen-hip clips are WRONG (too low when the pelvis is lifted) — so a
    grounding lift would shove the pelvis to 2*pelvis - 0.90. V2 instead
    reconstructs the TRUE hips (hip_true = pelvis + R_pelvis @
    (hip_frozen - pelvis_rest), pelvis_rest = (0, 0.90, 0)) and shifts
    each side's leg joints (hip/kn/ft) by (hip_true - hip_frozen) BEFORE
    posing, so the IK roots and targets are the true leg geometry and
    the pelvis stays at the clip height. Same detection (hip Y-range <
    1e-3), same 0.90 rest height, better geometry. For UPRIGHT bodies
    (lifts — the case v1 validated) this is exact. For LYING bodies the
    v1 clips are internally inconsistent (the pelvis drops to ~0.19 but
    the spine stays up at ~1.0 — the torso never flattens — so no
    retarget can make all joints right): the corrected feet go below
    the floor, so grounding AND the floor clamp are skipped entirely
    for frozen-hip clips (with corrected legs the ankles are already at
    the corrected heights by construction — the only thing grounding
    would ever "fix" is below-floor feet on sitting/lying/crouching
    bodies, and lifting for that hoists them: measured +0.28 m on the
    sitting camel-clutch attacker, +0.65 m on the lying receiver
    before this rule). The pelvis stays exact and the feet hide under
    the mat (the v1 lying-rule rationale). NOTE: the v11 German clips
    do NOT have frozen hips (hip Y ranges 0.42-0.89 / 0.23-1.23) — the
    correction does not trigger on them; it was validated on the
    legacy work/chained/ camel clutch (lying) and frog splash (dive)
    clips.
  * Hand compensation: a scaled forearm stretches the (undriven) hand
    mesh along the forearm axis by the forearm scale (up to 1.65x = giant
    hands). V2 sets the hand bones' Y scale to the inverse forearm scale
    to cancel it. Feet are NOT compensated (shin scale ~0.85 only flattens
    the foot ~15%, and the foot's Y axis is not the shin axis).

Variants (flags, all default to the v2 primary behavior):
  * --scale-spine: also scale the spine bones to the clip segment lengths
    (Spine 1.70x, Spine1 0.75x, Spine2 1.62x on the German) and place the
    Spine head at the clip spineLow, so chest/neck land at clip positions.
    Hips is NOT scaled (a 1.70x pelvis stretch looked like the grotesque
    risk). Default OFF (task: keep v1 spine posing).
  * --span-shoulders: the shoulder bone spans neck -> clip shoulder joint
    (direction + per-frame length scale), so the arm chain stays connected
    AND the arm root lands exactly on the clip shoulder. Default OFF
    (v1 shoulder swing; the arm head is placed at the clip joint directly
    and the shoulder-bone tail sits ~0.2 m away in bone space).
  * --v1-roots: chain roots from the parent's tail (v1-style) instead of
    the clip joints, IK with reach limits. The fallback if clip-root
    placement looks grotesque. Default OFF.
  * --no-hand-comp: disable the hand scale compensation.

NOTE: the Nakamura driver
(~/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py)
shares v1's direction-only flaw. V2 is built for the BANNON rig first; the
IK core (solve_two_bone + the C-formulation basis solve) is rig-agnostic
and ports to the Nakamura rig by changing the bone/segment map.

Usage: same CLI as v1, plus the variant flags above.
  blender -b --python render_clip_blender_v2.py -- --glb BANNON_repaired.glb \\
      --clip AKI_ROLLING_GERMANS_REPEAT.json [--recv ...__RECV.json] \\
      --out /path/frames/f_ [--recv-offset 0.65] [--fps 60]
"""
import argparse
import json
import math
import os
import shutil
import sys

import bpy
from mathutils import Matrix, Vector

# driven bone -> (head joint, tail joint) in clip space (prefix added at run).
# Spine chain is built dynamically (2- or 3-bone spine).
BONE_SEGMENTS = {
    "Neck": ("neck", "head"),
    "Head": ("neck", "head"),
    "LeftShoulder": ("chest", "shL"),
    "LeftArm": ("shL", "elL"),
    "LeftForeArm": ("elL", "haL"),
    "RightShoulder": ("chest", "shR"),
    "RightArm": ("shR", "elR"),
    "RightForeArm": ("elR", "haR"),
    "LeftUpLeg": ("hipL", "knL"),
    "LeftLeg": ("knL", "ftL"),
    "RightUpLeg": ("hipR", "knR"),
    "RightLeg": ("knR", "ftR"),
}
SPINE_3 = [("Spine", ("spineLow", "spineMid")),
           ("Spine1", ("spineMid", "chest")),
           ("Spine2", ("chest", "neck"))]
SPINE_2 = [("Spine", ("spineLow", "spineMid")),
           ("Spine2", ("spineMid", "chest"))]
# two-bone IK chains: (upper, lower, root joint, mid joint, end joint, kind)
IK_CHAINS = [
    ("LeftArm", "LeftForeArm", "shL", "elL", "haL", "arm"),
    ("RightArm", "RightForeArm", "shR", "elR", "haR", "arm"),
    ("LeftUpLeg", "LeftLeg", "hipL", "knL", "ftL", "leg"),
    ("RightUpLeg", "RightLeg", "hipR", "knR", "ftR", "leg"),
]
LIMB_BONES = ("LeftArm", "LeftForeArm", "RightArm", "RightForeArm",
              "LeftUpLeg", "LeftLeg", "RightUpLeg", "RightLeg")
LEG_JOINTS = ("hipL", "hipR", "knL", "knR", "ftL", "ftR")
Y_AXIS = Vector((0, 1, 0))


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", required=True)
    p.add_argument("--clip", required=True)
    p.add_argument("--recv", default=None)
    p.add_argument("--out", required=True, help="frame file prefix, e.g. /tmp/f/f_")
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--width", type=int, default=960)
    p.add_argument("--height", type=int, default=540)
    p.add_argument("--recv-offset", type=float, default=0.65,
                   help="receiver offset in meters along facing "
                        "(fallback; replaced by the root channel when present)")
    p.add_argument("--recv-side", type=float, default=0.0,
                   help="receiver lateral offset in meters (+ = attacker left)")
    p.add_argument("--every", type=int, default=1, help="render every Nth frame")
    p.add_argument("--max-frames", type=int, default=0, help="0 = all")
    p.add_argument("--cam-dist", type=float, default=0.0,
                   help="0 = auto-frame from the move's max pelvis height")
    p.add_argument("--target-z", type=float, default=0.0,
                   help="0 = auto (midpoint of the move's vertical extent)")
    p.add_argument("--cam-height", type=float, default=1.5)
    p.add_argument("--lens", type=float, default=35.0,
                   help="camera focal length in mm (35 = wider framing)")
    p.add_argument("--center", type=float, default=0.5,
                   help="camera target distance along facing from origin")
    p.add_argument("--cam-side", type=float, default=-1.0,
                   help="-1 = camera on the character's right side")
    p.add_argument("--no-ground", action="store_true")
    # v2 variant flags
    p.add_argument("--scale-spine", action="store_true",
                   help="scale spine bones to clip segment lengths")
    p.add_argument("--span-shoulders", action="store_true",
                   help="shoulder bone spans neck -> clip shoulder joint")
    p.add_argument("--v1-roots", action="store_true",
                   help="IK roots from parent tails (v1-style) + reach limits")
    p.add_argument("--no-hand-comp", action="store_true",
                   help="disable hand scale compensation")
    p.add_argument("--resume", action="store_true",
                   help="skip frames whose output JPG already exists and "
                        "is complete (ends with the JPEG EOI marker) — "
                        "lets a render killed by a runtime restart pick up "
                        "where it stopped instead of starting over")
    return p.parse_args(argv)


# ---------------------------------------------------------------- rig

def load_clip(path):
    with open(path) as f:
        return json.load(f)


def import_glb(path, name):
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    arms = [o for o in new if o.type == "ARMATURE"]
    if not arms:
        raise SystemExit(f"no armature in {path}")
    arm = arms[0]
    arm.name = name
    # drop unskinned junk meshes (e.g. the 2 m Icosphere proxy)
    for o in new:
        if o.type == "MESH" and not any(m.type == "ARMATURE" for m in o.modifiers):
            bpy.data.objects.remove(o, do_unlink=True)
    return arm


class Rig:
    """Per-GLB facts: bone prefix, spine layout, clip->Blender rotation."""

    def __init__(self, arm):
        names = {b.name for b in arm.data.bones}
        self.prefix = "mixamorig:" if "mixamorig:Hips" in names else ""
        self.bone = lambda n: self.prefix + n
        # spine layout
        if self.bone("Spine1") in names:
            spine = SPINE_3
        else:
            spine = SPINE_2
        self.spine = spine
        self.segments = {self.bone(k): v for k, v in BONE_SEGMENTS.items()}
        for k, v in spine:
            self.segments[self.bone(k)] = v
        self.order = ([self.bone(k) for k, _ in spine]
                      + [self.bone(n) for n in
                         ("Neck", "Head",
                          "LeftShoulder", "LeftArm", "LeftForeArm",
                          "RightShoulder", "RightArm", "RightForeArm",
                          "LeftUpLeg", "LeftLeg",
                          "RightUpLeg", "RightLeg")])
        # facing: average foot-bone direction (armature space), flattened to XY
        fwd = Vector((0, 0, 0))
        for side in ("LeftFoot", "RightFoot"):
            b = arm.data.bones.get(self.bone(side))
            if b:
                d = Vector(b.tail_local) - Vector(b.head_local)
                d.z = 0
                fwd += d
        if fwd.length < 1e-6:
            fwd = Vector((0, 1, 0))
        fwd.normalize()
        up = Vector((0, 0, 1))
        left = fwd.cross(up)  # clip convention: left = fwd x up
        # clip->Blender rotation R: R @ +X = fwd, R @ +Y = up, R @ +Z = left
        self.rot = Matrix((fwd, up, left)).transposed()
        self.fwd = fwd
        self.left = left
        print(f"RIG prefix={self.prefix!r} spine={[k for k, _ in spine]} "
              f"fwd={tuple(round(v, 2) for v in fwd)} "
              f"left={tuple(round(v, 2) for v in left)}")

    def convert(self, p):
        return self.rot @ Vector(p)


def solve_two_bone(R, T, P, L1, L2, fallback_dir):
    """Two-bone IK. R = chain root, T = end target, P = pole (clip mid
    joint), L1/L2 = segment lengths, fallback_dir = pole direction when the
    clip pole is degenerate (limb straight). Returns (E, upper_dir,
    lower_dir, T_eff, clamped) where E is the solved mid joint and T_eff
    is the reachable target (== T unless the reach limit bound)."""
    d_vec = T - R
    d = d_vec.length
    if d < 1e-6:
        return None
    axis = d_vec / d
    d_min = abs(L1 - L2) + 1e-4
    d_max = L1 + L2 - 1e-4
    d_c = min(max(d, d_min), d_max)
    clamped = (d_c != d)
    T_eff = R + axis * d_c
    a = (L1 * L1 - L2 * L2 + d_c * d_c) / (2.0 * d_c)
    h = math.sqrt(max(L1 * L1 - a * a, 0.0))
    n = P - R - ((P - R).dot(axis)) * axis
    if n.length < 1e-4:
        n = fallback_dir - (fallback_dir.dot(axis)) * axis
    if n.length < 1e-4:
        # axis is parallel to the fallback too; pick any perpendicular
        ref = Vector((0, 0, 1)) if abs(axis.z) < 0.9 else Vector((1, 0, 0))
        n = axis.cross(ref)
    n.normalize()
    E = R + axis * a + n * h
    upper_dir = (E - R).normalized()
    lower_dir = (T_eff - E).normalized()
    return E, upper_dir, lower_dir, T_eff, clamped


class Driver:
    """Drives one armature from one clip (v2: IK + root motion + scales)."""

    def __init__(self, arm, rig, clip, offset, opts=None):
        self.arm = arm
        self.rig = rig
        self.clip = clip
        self.offset = Vector(offset)
        self.opts = opts or {}
        self.scale_spine = bool(self.opts.get("scale_spine"))
        self.span_shoulders = bool(self.opts.get("span_shoulders"))
        self.v1_roots = bool(self.opts.get("v1_roots"))
        self.hand_comp = not bool(self.opts.get("no_hand_comp"))
        self.pb = arm.pose.bones
        for b in self.pb:
            b.rotation_mode = "QUATERNION"
        self.rest = {}
        self.rest_rot = {}
        self.rest_dir = {}
        self.length = {}
        self.parent = {}
        for b in arm.data.bones:
            self.rest[b.name] = Matrix(b.matrix_local)
            self.rest_rot[b.name] = self.rest[b.name].to_3x3()
            self.rest_dir[b.name] = (self.rest_rot[b.name] @ Y_AXIS).normalized()
            self.length[b.name] = b.length
            self.parent[b.name] = b.parent.name if b.parent else None
        hips = rig.bone("Hips")
        hips_rest = self.rest_rot[hips]
        z_world = hips_rest @ Vector((0, 0, 1))
        x_world = hips_rest @ Vector((1, 0, 0))
        # which rest local axis points along the rig's facing?
        self.hips_z_is_facing = abs(z_world.dot(rig.fwd)) >= abs(x_world.dot(rig.fwd))
        self.hips = hips
        # V1 frozen-hip detection: AKI v1 clips never move the hip joints
        # (see v1 docstring). V2 corrects the LEG JOINT POSITIONS for them
        # (see module docstring), not the grounding target.
        hip_ys = [k["pose"]["hipL"][1] for k in clip["keys"]]
        hip_ys += [k["pose"]["hipR"][1] for k in clip["keys"]]
        self.v1_frozen_hips = (max(hip_ys) - min(hip_ys)) < 1e-3
        self.has_root = any("root" in k for k in clip["keys"])
        print(f"DRIVER {arm.name}: v1_frozen_hips={self.v1_frozen_hips} "
              f"(hip Y range {max(hip_ys) - min(hip_ys):.4f} m) "
              f"has_root={self.has_root}")
        # bone-length adaptation: clip mean segment length / rig bone length
        self.scale = {}
        for bone in LIMB_BONES:
            name = rig.bone(bone)
            if name not in self.length:
                continue
            j0, j1 = BONE_SEGMENTS[bone]
            cl = self._mean_seg(j0, j1)
            self.scale[name] = cl / self.length[name]
        if self.scale_spine:
            for bone, (j0, j1) in rig.spine:
                name = rig.bone(bone)
                cl = self._mean_seg(j0, j1)
                self.scale[name] = cl / self.length[name]
        print(f"DRIVER {arm.name}: scales "
              + ", ".join(f"{n.replace(rig.prefix, '')}={s:.3f}"
                          for n, s in sorted(self.scale.items())))
        # IK stats
        self.ik_clamps = 0
        self.ik_total = 0
        self.dz_log = {}
        self.clamp_log = {}
        arm.animation_data_create()
        arm.animation_data.action = bpy.data.actions.new(name=arm.name + "_clip")

    def _mean_seg(self, j0, j1):
        # MAX segment length over keys (not the mean): the scale must cover
        # the most-extended frame, or the IK reach limit binds by a hair
        # (measured: mean-based scales clamped 1/644 chain-frames on the
        # German receiver, knee off 0.0035 m; max-based: 0 clamps).
        return max(math.dist(k["pose"][j0], k["pose"][j1])
                   for k in self.clip["keys"])

    def _swing_world(self, name, d):
        """V1-style world rotation: minimal swing from the bone's rest
        direction to clip direction d, composed with the rest rotation."""
        q = self.rest_dir[name].rotation_difference(d)
        return q.to_matrix() @ self.rest_rot[name]

    def _pelvis_basis(self, joints):
        """Hips orientation from the clip pelvis basis (v1 math, kept):
        returns (Rw, up, right, fwd). Translation-invariant (uses joint
        differences), so root/offset do not affect it."""
        up = joints["spineLow"] - joints["pelvis"]
        up = up.normalized() if up.length > 1e-6 else Vector((0, 0, 1))
        right = joints["hipR"] - joints["hipL"]
        right = right.normalized() if right.length > 1e-6 else -self.rig.left
        fwd = right.cross(up)
        fwd = fwd.normalized() if fwd.length > 1e-6 else self.rig.fwd
        right = up.cross(fwd).normalized()
        if self.hips_z_is_facing:
            zt, yt = fwd, up
            xt = yt.cross(zt).normalized()
        else:
            xt, yt = fwd, up
            zt = xt.cross(yt).normalized()
        Rw = Matrix((xt, yt, zt)).transposed()
        return Rw, up, right, fwd

    def prepare_joints(self, key):
        """Blender-space joint positions for one clip key: convert + root
        motion + armature offset + (frozen-hip clips) the true-hip leg
        shift. This is the single source of truth for what the driver
        poses from — bake() and the measurement harness both use it."""
        pose = key["pose"]
        joints = {j: self.rig.convert(v) for j, v in pose.items()}
        # v1-frozen-hip correction, v2 form (see module docstring):
        # reconstruct the TRUE hips and shift each side's leg joints.
        # Computed in the convert-only frame (root/offset are pure
        # translations and commute with the shift).
        if self.v1_frozen_hips:
            Rw, _, _, _ = self._pelvis_basis(joints)
            pelvis_rest = self.rig.convert((0.0, 0.90, 0.0))
            pelvis = joints["pelvis"]
            for hip, kn, ft in (("hipL", "knL", "ftL"),
                                ("hipR", "knR", "ftR")):
                o = joints[hip] - pelvis_rest
                hip_true = pelvis + Rw.to_3x3() @ o
                shift = hip_true - joints[hip]
                joints[hip] += shift
                joints[kn] += shift
                joints[ft] += shift
        # root motion (backward-compatible: missing root = [0,0])
        if "root" in key:
            rv = self.rig.convert((key["root"][0], 0.0, key["root"][1]))
            joints = {j: v + rv for j, v in joints.items()}
        # armature offset (receiver placement) applies to ALL joints
        # in v2 — positions matter now, not just directions.
        if self.offset.length > 1e-9:
            joints = {j: v + self.offset for j, v in joints.items()}
        return joints

    def pose_frame(self, joints):
        """Compute desired rigid world matrices M and Y-scales S for the
        driven bones. joints are Blender-space, already including the
        armature offset, root motion, and the frozen-hip leg correction."""
        M = {}
        S = {}
        rig = self.rig
        # --- Hips: full orientation from the clip pelvis basis (v1, kept)
        pelvis = joints["pelvis"]
        Rw, up, right, fwd = self._pelvis_basis(joints)
        M[self.hips] = Matrix.Translation(pelvis) @ Rw.to_4x4()
        S[self.hips] = 1.0
        hips_fwd = fwd

        def parent_tail(par):
            return M[par] @ Vector((0, self.length[par] * S[par], 0))

        # --- spine / neck / head / shoulders: v1 swing posing (kept),
        # heads at the parent's SCALED tail so scaled chains stay connected.
        for name in rig.order:
            if name not in self.pb:
                continue
            base = name.replace(rig.prefix, "")
            if base in ("LeftArm", "LeftForeArm", "RightArm", "RightForeArm",
                        "LeftUpLeg", "LeftLeg", "RightUpLeg", "RightLeg"):
                continue  # IK chains below
            j0, j1 = rig.segments[name]
            par = self.parent[name]
            if self.scale_spine and base == "Spine":
                # Spine head goes straight to the clip spineLow (Hips is
                # NOT scaled — a 1.70x pelvis stretch is the grotesque
                # risk; the 0.06 m Hips-tail/Spine-head gap is covered by
                # the lower-torso mesh volume).
                head = joints["spineLow"]
            else:
                head = parent_tail(par) if par in M else Vector((0, 0, 0))
            if self.span_shoulders and base in ("LeftShoulder", "RightShoulder"):
                # shoulder bone spans neck -> clip shoulder joint
                target = joints[j1]
                dvec = target - head
                s = dvec.length / self.length[name] if self.length[name] > 0 else 1.0
                d = dvec.normalized() if dvec.length > 1e-6 else self.rest_dir[name]
                S[name] = s
            else:
                d = joints[j1] - joints[j0]
                d = d.normalized() if d.length > 1e-6 else self.rest_dir[name]
                S[name] = self.scale.get(name, 1.0)
            Rw = self._swing_world(name, d)
            M[name] = Matrix.Translation(head) @ Rw.to_4x4()

        # --- IK chains
        for upper, lower, j_root, j_mid, j_end, kind in IK_CHAINS:
            un = rig.bone(upper)
            ln = rig.bone(lower)
            if un not in self.pb or ln not in self.pb:
                continue
            if self.v1_roots:
                R = parent_tail(self.parent[un])
            else:
                R = joints[j_root]
            T = joints[j_end]
            P = joints[j_mid]
            L1 = self.length[un] * self.scale.get(un, 1.0)
            L2 = self.length[ln] * self.scale.get(ln, 1.0)
            fallback = -hips_fwd if kind == "arm" else hips_fwd
            sol = solve_two_bone(R, T, P, L1, L2, fallback)
            self.ik_total += 1
            if sol is None:
                # degenerate (target on the root): fall back to v1 swing
                for nm, (a, b) in ((un, (j_root, j_mid)), (ln, (j_mid, j_end))):
                    d = joints[b] - joints[a]
                    d = d.normalized() if d.length > 1e-6 else self.rest_dir[nm]
                    head = R if nm == un else M[un] @ Vector((0, L1, 0))
                    M[nm] = Matrix.Translation(head) @ self._swing_world(nm, d).to_4x4()
                    S[nm] = self.scale.get(nm, 1.0)
                continue
            E, upper_dir, lower_dir, T_eff, clamped = sol
            if clamped:
                self.ik_clamps += 1
            M[un] = Matrix.Translation(R) @ self._swing_world(un, upper_dir).to_4x4()
            S[un] = self.scale.get(un, 1.0)
            M[ln] = Matrix.Translation(E) @ self._swing_world(ln, lower_dir).to_4x4()
            S[ln] = self.scale.get(ln, 1.0)
        return M, S

    def ankle_z(self, M, S):
        zs = []
        for leg in ("LeftLeg", "RightLeg"):
            name = self.rig.bone(leg)
            if name in M:
                zs.append((M[name] @ Vector(
                    (0, self.length[name] * S[name], 0))).z)
        return min(zs) if zs else 0.0

    def apply(self, M, S, frame):
        """Write desired rigid matrices M + Y-scales S to pose bones via
        matrix_basis, solving each basis against the parent's TRUE
        evaluated matrix (see module docstring: scale-aware basis solve).
        Bones are processed parent-first so P[par] is available."""
        P = {}  # evaluated matrix per bone (rigid part incl. roll, x scale)
        order = [self.hips] + [n for n in self.rig.order if n in M]
        for name in order:
            pb = self.pb[name]
            m = M[name]
            s = S[name]
            par = self.parent[name]
            if par is None:
                basis = self.rest[name].inverted() @ m
                A = m
                s_c = s  # no parent stretch for a root bone (k = 1)
            else:
                Ppar = P[par]
                rest_par = self.rest[par]
                rest_b = self.rest[name]
                C = Ppar @ rest_par.inverted() @ rest_b
                head = m.translation
                t = C.inverted() @ head
                dir_w = (m.to_3x3() @ Y_AXIS).normalized()
                y_t_raw = C.to_3x3().inverted() @ dir_w
                # k = the parent's stretch along this bone's direction:
                # the evaluated Y column is s_c * dir / k, so the tail
                # lands at s_c * L / k. Set the channel scale to s * k
                # so the tail lands exactly at the target length s * L.
                # (Measured 2026-11-21: without this the shin tail was
                # 0.036 m short — eval Y-scale 0.775 vs stored 0.847,
                # k = 1.0923 from the thigh's 0.9 scale.)
                k = y_t_raw.length
                y_t = y_t_raw / k
                s_c = s * k
                # v1-style basis rotation as the twist reference
                R_v1 = (self.rest_rot[name].inverted()
                        @ self.rest_rot[par]
                        @ M[par].to_3x3().inverted()
                        @ m.to_3x3())
                q_corr = (R_v1 @ Y_AXIS).rotation_difference(y_t)
                R = q_corr.to_matrix() @ R_v1
                basis = Matrix.Translation(t) @ R.to_4x4()
                A = C @ basis
            P[name] = A @ Matrix.Scale(s_c, 4, Y_AXIS)
            pb.matrix_basis = basis
            pb.scale = (1.0, s_c, 1.0)
            pb.keyframe_insert(data_path="location", frame=frame)
            pb.keyframe_insert(data_path="rotation_quaternion", frame=frame)
            pb.keyframe_insert(data_path="scale", frame=frame)
        # hand compensation: cancel the forearm scale's stretch of the
        # (undriven) hand mesh (see module docstring).
        if self.hand_comp:
            for side, fore in (("LeftHand", "LeftForeArm"),
                               ("RightHand", "RightForeArm")):
                hn = self.rig.bone(side)
                fn = self.rig.bone(fore)
                if hn in self.pb and fn in S:
                    sf = S[fn]
                    if abs(sf - 1.0) > 1e-6:
                        self.pb[hn].scale = (1.0, 1.0 / sf, 1.0)
                        self.pb[hn].keyframe_insert(data_path="scale",
                                                    frame=frame)

    def bake(self, fps, no_ground=False):
        keys = self.clip["keys"]
        for k in keys:
            pose = k["pose"]
            joints = self.prepare_joints(k)
            M, S = self.pose_frame(joints)
            # grounding: lowest ankle -> clip's lowest foot height (never
            # < 0). With exact IK this is ~0; it survives as a safety net
            # for reach-limited frames. Foot target comes from the
            # (possibly frozen-hip-corrected) joints.
            foot_y = max(min(joints["ftL"].z, joints["ftR"].z), 0.0)
            # LYING-BODY RULE (v1.1, ported): when the pelvis is low and
            # the torso is horizontal, the feet are not load-bearing --
            # foot grounding would hoist a lying body back to standing
            # height. For a lying body the clip's pelvis height is the
            # truth: skip the foot grounding AND the floor clamp lift.
            # (Frozen-hip clips skip grounding/clamping entirely — see
            # below — so the lying test only runs for normal clips.)
            up_v = joints["spineLow"] - joints["pelvis"]
            vert = abs(up_v.normalized().z) if up_v.length > 1e-6 else 1.0
            lying = pose["pelvis"][1] < 0.6 and vert < 0.5
            # Grounding + floor clamp are SKIPPED for frozen-hip clips:
            # with corrected legs the ankles already sit at the corrected
            # foot heights by construction (IK is exact), so the only
            # thing grounding/clamping would ever "fix" is corrected feet
            # below the floor on sitting/lying/crouching bodies — and
            # lifting the body for that hoists it (measured: +0.28 m on
            # the sitting camel-clutch attacker, +0.65 m on the lying
            # receiver before this rule). The pelvis is the truth for
            # these clips; below-floor feet hide under the mat.
            if self.v1_frozen_hips:
                dz = 0.0
                clamp_lift = 0.0
            else:
                dz = 0.0 if (no_ground or lying) else foot_y - self.ankle_z(M, S)
                # floor clamp (v1, ported): lift the whole body so the lowest
                # POSED bone point clears the floor, capped at +0.30 m above
                # the foot-grounded height. Skipped for lying bodies.
                min_z = min([m.translation.z for m in M.values()] +
                            [(m @ Vector((0, self.length[n] * S[n], 0))).z
                             for n, m in M.items()])
                need = -(min_z + dz)
                clamp_lift = 0.0
                if need > 0 and not lying:
                    clamp_lift = min(need, 0.30)
                    dz += clamp_lift
            if abs(dz) > 1e-6:
                for name in M:
                    M[name].translation.z += dz
            frame = int(round(k["t"] * fps)) + 1
            self.dz_log[frame] = dz
            self.clamp_log[frame] = clamp_lift
            self.apply(M, S, frame)
        print(f"DRIVER {self.arm.name}: IK reach clamps "
              f"{self.ik_clamps}/{self.ik_total} chain-frames; "
              f"max |dz|={max(abs(v) for v in self.dz_log.values()):.4f} m; "
              f"max floor-clamp lift="
              f"{max(self.clamp_log.values()):.4f} m")
        return len(keys)


# ---------------------------------------------------------------- scene

def build_scene(args, rig, n_frames, max_pelvis=0.9, max_head=1.67,
                max_joint=None, center_f=None, center_l=0.0):
    sc = bpy.context.scene
    sc.render.fps = args.fps
    sc.frame_start = 1
    sc.frame_end = n_frames
    sc.render.engine = "BLENDER_WORKBENCH"
    sc.display.shading.light = "STUDIO"
    sc.display.shading.color_type = "TEXTURE"
    sc.render.resolution_x = args.width
    sc.render.resolution_y = args.height
    # JPEG frames: ~5x smaller than PNG (workspace is at its disk quota)
    sc.render.image_settings.file_format = "JPEG"
    sc.render.image_settings.quality = 90
    sc.world = bpy.data.worlds.new("w")
    sc.world.color = (0.10, 0.10, 0.12)
    if not args.no_ground:
        bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
        plane = bpy.context.active_object
        plane.name = "Mat"
        mat = bpy.data.materials.new("Mat")
        mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
        plane.data.materials.append(mat)
    cam_data = bpy.data.cameras.new("cam")
    cam_data.lens = args.lens
    cam = bpy.data.objects.new("cam", cam_data)
    sc.collection.objects.link(cam)
    sc.camera = cam
    # AUTO-FRAMING (v1, ported incl. the joint-aware top): top = true joint
    # max + 0.35; margin 1.20, dist cap 7.0 m, target_z cap 1.8 m.
    import math
    top = max(max_head + 0.35,
              (max_joint if max_joint is not None else max_pelvis) + 0.35)
    target_z = args.target_z if args.target_z else min(max(top / 2, 0.9), 1.8)
    if args.cam_dist:
        dist = args.cam_dist
    else:
        half = max(top - target_z, target_z) * 1.20
        dist = min(half / 0.289, 7.0)  # cap: never frame from > 7 m
    print(f"FRAMING max_pelvis={max_pelvis:.2f} max_joint={max_joint} "
          f"top={top:.2f} target_z={target_z:.2f} dist={dist:.2f}")
    # profile view: action runs along facing, camera sits on the side axis.
    # With root motion the action center drifts, so center on the action's
    # horizontal midpoint (center_f/center_l) instead of args.center.
    cf = args.center if center_f is None else center_f
    center = rig.fwd * cf + rig.left * center_l + Vector((0, 0, target_z))
    cam.location = center + rig.left * (args.cam_side * dist) \
        + Vector((0, 0, args.cam_height - 0.9))
    cam.rotation_euler = (center - cam.location).to_track_quat("-Z", "Y").to_euler()
    return sc


def poses_equal(p1, p2, tol=1e-6):
    """True when two FK poses are identical (static hold frames)."""
    if p1.keys() != p2.keys():
        return False
    for j in p1:
        for a, b in zip(p1[j], p2[j]):
            if abs(a - b) > tol:
                return False
    return True


def keys_equal(k1, k2, tol=1e-6):
    """True when two clip keys drive the identical frame: same pose AND
    same root (a moving root is not a static hold)."""
    if not poses_equal(k1["pose"], k2["pose"], tol):
        return False
    r1 = k1.get("root", [0.0, 0.0])
    r2 = k2.get("root", [0.0, 0.0])
    return all(abs(a - b) <= tol for a, b in zip(r1, r2))


def key_at(clip, frame):
    """Key driving Blender frame `frame` (1-based): key frame-1, holding
    the last key past the clip end (Blender holds the last keyframe)."""
    keys = clip["keys"]
    idx = min(max(frame - 1, 0), len(keys) - 1)
    return keys[idx]


def has_root_channel(clip):
    return any("root" in k for k in clip["keys"])


def main():
    args = parse_args()
    bpy.ops.wm.read_factory_settings(use_empty=True)
    opts = {"scale_spine": args.scale_spine,
            "span_shoulders": args.span_shoulders,
            "v1_roots": args.v1_roots,
            "no_hand_comp": args.no_hand_comp}
    clip = load_clip(args.clip)
    arm = import_glb(args.glb, "Attacker")
    rig = Rig(arm)
    drivers = [Driver(arm, rig, clip, (0, 0, 0), opts)]
    n = drivers[0].bake(args.fps, args.no_ground)
    recv_clip = None
    if args.recv:
        recv_clip = load_clip(args.recv)
        arm2 = import_glb(args.glb, "Receiver")
        if has_root_channel(recv_clip):
            # the receiver's root trajectory REPLACES the fixed offset
            off = Vector((0, 0, 0))
            print("RECV root channel present: --recv-offset ignored")
        else:
            off = rig.fwd * args.recv_offset + rig.left * args.recv_side
        drivers.append(Driver(arm2, rig, recv_clip, off, opts))
        n = max(n, drivers[1].bake(args.fps, args.no_ground))
    if args.max_frames:
        n = min(n, args.max_frames)
    max_pelvis = max(k["pose"]["pelvis"][1] for k in clip["keys"])
    max_head = max(k["pose"]["head"][1] for k in clip["keys"])
    max_joint = max(v[1] for k in clip["keys"] for v in k["pose"].values())
    if recv_clip:
        max_pelvis = max(max_pelvis,
                         max(k["pose"]["pelvis"][1]
                             for k in recv_clip["keys"]))
        max_head = max(max_head,
                       max(k["pose"]["head"][1]
                           for k in recv_clip["keys"]))
        max_joint = max(max_joint,
                        max(v[1] for k in recv_clip["keys"]
                            for v in k["pose"].values()))
    # root-aware camera centering: midpoint of the action's horizontal
    # extent (pelvis + root, both clips) along facing / lateral.
    center_f = None
    center_l = 0.0
    if has_root_channel(clip) or (recv_clip and has_root_channel(recv_clip)):
        fwd_vals, lat_vals = [], []
        for c in [clip] + ([recv_clip] if recv_clip else []):
            for k in c["keys"]:
                r = k.get("root", [0.0, 0.0])
                fwd_vals.append(k["pose"]["pelvis"][0] + r[0])
                lat_vals.append(k["pose"]["pelvis"][2] + r[1])
        center_f = (min(fwd_vals) + max(fwd_vals)) / 2.0
        center_l = (min(lat_vals) + max(lat_vals)) / 2.0
        print(f"ROOT-FRAMING center_f={center_f:.2f} center_l={center_l:.2f}")
    sc = build_scene(args, rig, n, max_pelvis, max_head, max_joint,
                     center_f, center_l)
    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    # Static-hold skip: hold phases (pin/submission holds) repeat the exact
    # same pose for dozens of frames. Re-rendering them is pure waste --
    # copy the previous frame's JPG instead (pixel-identical: same scene,
    # same pose, same camera). Timing is preserved (all frames exist).
    clips = [clip] + ([recv_clip] if recv_clip else [])
    prev_f, prev_path = None, None
    n_copied = 0
    n_skipped = 0

    def jpg_complete(path):
        try:
            with open(path, "rb") as fh:
                fh.seek(-2, 2)
                return fh.read(2) == b"\xff\xd9"
        except OSError:
            return False

    for f in range(1, n + 1, args.every):
        path = f"{args.out}{f:04d}.jpg"
        if args.resume and jpg_complete(path):
            n_skipped += 1
        else:
            static = (prev_f is not None and all(
                keys_equal(key_at(c, f), key_at(c, prev_f)) for c in clips))
            if static:
                shutil.copyfile(prev_path, path)
                n_copied += 1
            else:
                sc.frame_set(f)
                sc.render.filepath = path
                bpy.ops.render.render(write_still=True)
        prev_f, prev_path = f, path
    print(f"RENDERED {n} frames -> {args.out}*.jpg "
          f"({n_copied} static copies, {n_skipped} resumed)")


if __name__ == "__main__":
    main()
