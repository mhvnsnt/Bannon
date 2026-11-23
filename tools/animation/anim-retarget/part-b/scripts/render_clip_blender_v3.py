#!/usr/bin/env python3
"""render_clip_blender_v3.py — real-model driver (v2 + no-bone-limiting +
true proportions + multi-rig).

V3 changes vs driver v2 (render_clip_blender_v2.py):
  * MULTI-RIG: rig-kind auto-detect by bone names (mixamorig:Hips ->
    mixamo; J_Hips -> 2k26; SKEL_Pelvis -> gta) + per-kind bone maps from
    GENERIC bone names (Hips/Spine/Arm_L/Foot_R/...) to the actual bones.
    The 2K26 GLBs ship with an UPSIDE-DOWN skeleton (J_Head at the knees,
    J_Foot above the head — proven by bone-marker render
    neville_bone_markers.png); they MUST be pre-flipped (see
    flip_2k26_v2.py -> pac_nxt_neville_flipped.glb) before use here.
  * NO BONE SCALING (S=1.0 everywhere): the v1.3/v1.2 clips are
    re-proportioned to each rig's bone lengths at the converter level, so
    the driver must NOT stretch bones (v2's Y-scales + --scale-spine are
    what SQUASHED the proof render: arms stretched 50-65%, spine
    1.70x/0.75x/1.62x). Clip/rig segment ratios are logged as validation
    (should be ~1.00; far from 1.00 means the REST is wrong).
  * NO BONE LIMITING: IK chains end at the WRIST/ANKLE (wrL/ankL), and
    the hand/foot/toe/finger bones are posed from the extended clip
    joints (haL/fiL/ftL/toL): wrist bend, ankle bend, toe bend, and
    finger curl (the clip's (haL->fiL) bend distributed over the finger
    segments) all move. Clavicles move with the (chest, shL) segment.
  * Bone lengths + rest directions from REST JOINT GEOMETRY
    (head-to-child-head), not b.length / the bone Y axis: the 2K26 and
    GTA rigs have STUB bones (J_Knee_L b.length 0.037 vs geometry 0.485;
    J_Shoulder_L 0.070 vs 0.282; SKEL_L_Forearm 0.130 vs 0.259) whose Y
    axes point sideways — b.length and rest_dir are wrong for them.
  * Pelvis basis: RELATIVE ROTATION (R_rel = F_clip @ F_rest^-1,
    Rw = R_rel @ rest_rot) — the twist error in a flipped rest
    (2K26) cancels in the deformation because Rw includes rest_rot
    (v2's direct construction does NOT cancel it: the pelvis mesh
    twisted 166 deg). F_rest uses the mirrored L/R convention
    ((UpLeg_R - UpLeg_L) in generic names) so R_rel has no 180 deg
    flip. (First attempt used (UpLeg_L - UpLeg_R) and flipped 180
    deg; second attempt (v2 direct) twisted the flipped pelvis.)
  * Facing: EYE-based when eye bones exist (2K26 J_Eye_L/R, GTA
    FB_L/R_Eye), else FOOT-based (Mixamo). The 2K26 foot bones point
    +X while the face points -Y (90 deg apart) — foot-derived facing
    is WRONG for that rig.
  * SHARED convert rotation R (the attacker's) for both characters:
    otherwise the receiver's root trajectory rotates wrong relative to
    the attacker. --recv-glb takes a different model for the receiver.
  * apply(): parent fallback for undriven parents (J_Root, SKEL_ROOT,
    SKEL_Spine_Root, GTA Spine1, 2K26 F0): the undriven parent's
    EVALUATED matrix is composed from its nearest driven ancestor
    (P[D] @ rest[D]^-1 @ rest[parent]) — using its rest matrix is
    wrong when a driven ancestor sits above it (it misplaced the GTA
    torso + the 2K26 fingers). q_corr SKIPPED (with S=1.0 there is no
    parent stretch/shear, so R_v1 is exact; q_corr would be a harmful
    ~90 deg twist for stub bones).
  * Grounding: SHARED dz across both characters (the pair moves as a
    unit; dz = max over non-lying drivers, 0 if both lying). ankle_z
    uses the Foot bone's HEAD (tails are sideways for stub bones).
    Floor clamp uses the clip joints' min z (not bone tails).
  * Toe/finger clamp: if the clip's toL/fiL tip goes below the floor
    (Blender z < 0.02), the Toe/last-finger-segment direction is
    clamped to horizontal and the toe-base z to >= 0.02, so the tip
    lands on the mat instead of clipping through it (the KoC2 v1.2
    clips exclude the tips from the pair lift, leaving residual tip
    penetration: Mixamo P2 toes -0.292 m, GTA P2 -0.210 m).
  * L/R: NOT swapped in the clips — renders stay mirrored exactly like
    the proof (Mars hasn't ruled on the mirror). BUT the bone map
    auto-detects the rig's L/R convention: the convert R mirrors L/R
    (the clip frame is left-handed), so the clip's left joints land on
    the rig's anatomical right. Mixamo's "Left" bones are already on
    that side (no swap); the flipped 2K26 rig and the GTA rig have
    their "Left" on the anatomical left, so their _L/_R map entries
    are swapped (detected from the UpLeg heads vs the convert left).
    Without the swap the left bones swing ~160 deg across the body
    and the mesh crumples.

PART B (anim-perfect-rigs/part-b) — NATIVE RIGS ('vpw2' / 'koc2'):
  * The models are re-skinned onto armatures built from the CONVERTER
    joint sets (VPW2 v1.3: 26 joints; KoC2 v1.2: 28 joints incl.
    clavicles) at the models' own anatomical joint positions, so the
    clip joints map nearly 1:1 to bones. Generic names map to bare
    native bone names (Shoulder_L -> Clavicle_L on koc2; the koc2
    Shoulder_L bone itself is the undriven clavL->shL connector).
  * Facing is TOE-based for native kinds: the native Foot bones point
    DOWN (ankle->sole), so foot-based facing is degenerate; the Toe
    bones (sole->toe-tip) point forward. The L/R lateral components
    cancel in the L+R average.
  * ONE Finger bone per hand (haL->fiL), posed 1:1 from the clip's
    (haL->fiL) direction — the per-finger-segment loop is skipped.
  * Foot/Toe posed 1:1 from (ankL->ftL)/(ftL->toL) — the v3
    _toe_base logic (Foot bone spans ankle->toe-base FORWARD) is
    wrong for the native ankle->sole Foot bone.
  * Validation ratios use the native segments: Foot vs (ank, ft),
    Toe vs (ft, to), Finger vs (ha, fi).

Usage:
  blender -b --python render_clip_blender_v3.py -- --glb ATTACKER.glb \\
      --recv-glb RECEIVER.glb --clip P1.json --recv P2.json \\
      --out /path/frames/f_ [--fps 60]
"""
import argparse
import json
import math
import os
import shutil
import sys

import bpy
from mathutils import Matrix, Vector

Y_AXIS = Vector((0, 1, 0))
# generic bone -> (head joint, tail joint) in clip space.
BONE_SEGMENTS = {
    "Spine": ("spineLow", "spineMid"),
    "Spine1": ("spineMid", "chest"),
    "Spine2": ("chest", "neck"),
    "Neck": ("neck", "head"),
    "Head": ("neck", "head"),
    "Shoulder_L": ("chest", "shL"),
    "Shoulder_R": ("chest", "shR"),
    "Arm_L": ("shL", "elL"),
    "Arm_R": ("shR", "elR"),
    "ForeArm_L": ("elL", "wrL"),
    "ForeArm_R": ("elR", "wrR"),
    "Hand_L": ("wrL", "haL"),
    "Hand_R": ("wrR", "haR"),
    # native rigs only (single Finger bone per hand; the original
    # kinds have no "Finger_L" in the map, so the validation skips it)
    "Finger_L": ("haL", "fiL"),
    "Finger_R": ("haR", "fiR"),
    "UpLeg_L": ("hipL", "knL"),
    "UpLeg_R": ("hipR", "knR"),
    "Leg_L": ("knL", "ankL"),
    "Leg_R": ("knR", "ankR"),
    "Foot_L": ("ankL", "toL"),
    "Foot_R": ("ankR", "toR"),
    "Toe_L": ("toL", "toL"),  # direction from (toL - toe_base); see pose
    "Toe_R": ("toR", "toR"),
}
# two-bone IK chains: (upper, lower, root, mid, end, kind). End at the
# WRIST/ANKLE (v3) — the hand/foot are posed by swing, not IK.
IK_CHAINS = [
    ("Arm_L", "ForeArm_L", "shL", "elL", "wrL", "arm"),
    ("Arm_R", "ForeArm_R", "shR", "elR", "wrR", "arm"),
    ("UpLeg_L", "Leg_L", "hipL", "knL", "ankL", "leg"),
    ("UpLeg_R", "Leg_R", "hipR", "knR", "ankR", "leg"),
]
# generic bone -> generic child bone (for rest length / rest_seg_dir).
# Terminal bones (Head, Toe, finger tips) have no child: length = b.length,
# rest_seg_dir = rest_dir (except Head: (Head head - Neck head)).
CHILD = {
    "Hips": "Spine",
    "Spine": "Spine1",
    "Spine1": "Spine2",
    "Spine2": "Neck",
    "Neck": "Head",
    "Shoulder_L": "Arm_L",
    "Shoulder_R": "Arm_R",
    "Arm_L": "ForeArm_L",
    "Arm_R": "ForeArm_R",
    "ForeArm_L": "Hand_L",
    "ForeArm_R": "Hand_R",
    # native rigs only: Hand's child is the single Finger bone (the
    # original kinds take the finger-base-centroid branch first, so
    # this entry is never reached for them)
    "Hand_L": "Finger_L",
    "Hand_R": "Finger_R",
    "UpLeg_L": "Leg_L",
    "UpLeg_R": "Leg_R",
    "Leg_L": "Foot_L",
    "Leg_R": "Foot_R",
    "Foot_L": "Toe_L",
    "Foot_R": "Toe_R",
}
FINGERS = ("Thumb", "Index", "Middle", "Ring", "Pinky")
# finger generic names: Finger_L_Thumb_1/2/3 (Mixamo/GTA: 3 segs),
# 2K26: F0 rigid with hand, F1/F2/F3 curl (generic _1/2/3 = F1/F2/F3).


def finger_generic(side, finger, seg):
    return f"Finger_{side}_{finger}_{seg}"


def build_bone_map(kind):
    """Generic bone name -> actual armature bone name, per rig kind."""
    if kind == "mixamo":
        p = "mixamorig:"
        m = {
            "Hips": p + "Hips", "Spine": p + "Spine",
            "Spine1": p + "Spine1", "Spine2": p + "Spine2",
            "Neck": p + "Neck", "Head": p + "Head",
            "Shoulder_L": p + "LeftShoulder",
            "Shoulder_R": p + "RightShoulder",
            "Arm_L": p + "LeftArm", "Arm_R": p + "RightArm",
            "ForeArm_L": p + "LeftForeArm",
            "ForeArm_R": p + "RightForeArm",
            "Hand_L": p + "LeftHand", "Hand_R": p + "RightHand",
            "UpLeg_L": p + "LeftUpLeg", "UpLeg_R": p + "RightUpLeg",
            "Leg_L": p + "LeftLeg", "Leg_R": p + "RightLeg",
            "Foot_L": p + "LeftFoot", "Foot_R": p + "RightFoot",
            "Toe_L": p + "LeftToeBase", "Toe_R": p + "RightToeBase",
        }
        for side, s in (("L", "Left"), ("R", "Right")):
            for f in FINGERS:
                for seg in (1, 2, 3):
                    m[finger_generic(side, f, seg)] = \
                        f"{p}{s}Hand{f}{seg}"
        return m
    if kind == "2k26":
        m = {
            "Hips": "J_Hips", "Spine": "J_Spine1",
            "Spine1": "J_Spine2", "Spine2": "J_Chest",
            "Neck": "J_Neck", "Head": "J_Head",
            "Shoulder_L": "J_Clavicle_L",
            "Shoulder_R": "J_Clavicle_R",
            "Arm_L": "J_Shoulder_L", "Arm_R": "J_Shoulder_R",
            "ForeArm_L": "J_Elbow_L", "ForeArm_R": "J_Elbow_R",
            "Hand_L": "J_Wrist_L", "Hand_R": "J_Wrist_R",
            "UpLeg_L": "J_Leg_L", "UpLeg_R": "J_Leg_R",
            "Leg_L": "J_Knee_L", "Leg_R": "J_Knee_R",
            "Foot_L": "J_Foot_L", "Foot_R": "J_Foot_R",
            "Toe_L": "J_Toe_L", "Toe_R": "J_Toe_R",
        }
        # 2K26: F0 (metacarpal) rigid with the hand; curl over F1/F2/F3.
        # Generic _1/2/3 = F1/F2/F3. Thumb has no F0.
        #
        # FINGERS EXCLUDED for 2K26 (2026-11-21): the 2K26 finger
        # bones' heads are OFFSET from the finger joints (the F3 head
        # sits 0.26 m from its fingertip vertex — the bones are stubs
        # whose heads are not at the joints), so posing them swings
        # the fingertips on a 0.26 m lever and stretches the finger
        # mesh into wires. The source finger motion in the German is
        # ~0-5 deg (VPW2) / 0 deg (KoC2) — negligible — so the fingers
        # stay undriven and rigid with the hand (they inherit the
        # Hand's rotation via the parent chain, which is correct).
        # Mixamo/GTA fingers ARE in the map (well-formed heads).
        return m
    if kind == "gta":
        m = {
            "Hips": "SKEL_Pelvis", "Spine": "SKEL_Spine0",
            "Spine1": "SKEL_Spine2", "Spine2": "SKEL_Spine3",
            "Neck": "SKEL_Neck_1", "Head": "SKEL_Head",
            "Shoulder_L": "SKEL_L_Clavicle",
            "Shoulder_R": "SKEL_R_Clavicle",
            "Arm_L": "SKEL_L_UpperArm", "Arm_R": "SKEL_R_UpperArm",
            "ForeArm_L": "SKEL_L_Forearm",
            "ForeArm_R": "SKEL_R_Forearm",
            "Hand_L": "SKEL_L_Hand", "Hand_R": "SKEL_R_Hand",
            "UpLeg_L": "SKEL_L_Thigh", "UpLeg_R": "SKEL_R_Thigh",
            "Leg_L": "SKEL_L_Calf", "Leg_R": "SKEL_R_Calf",
            "Foot_L": "SKEL_L_Foot", "Foot_R": "SKEL_R_Foot",
            "Toe_L": "SKEL_L_Toe0", "Toe_R": "SKEL_R_Toe0",
        }
        # GTA fingers: SKEL_L_Finger{digit}{seg}, digit 0-4 = finger,
        # seg 0-2. All fingers get the same curl, so the digit order
        # (which finger is 0) does not affect the pose.
        for side in ("L", "R"):
            for i, f in enumerate(FINGERS):
                for seg in (1, 2, 3):
                    m[finger_generic(side, f, seg)] = \
                        f"SKEL_{side}_Finger{i}{seg - 1}"
        return m
    if kind in ("vpw2", "koc2"):
        # Native rigs: generic names map to bare native bone names.
        # koc2 differs only in the shoulder: the generic Shoulder is
        # the CLAVICLE bone (chest->clavL, driven); the bone named
        # Shoulder_L (clavL->shL) is the undriven connector, rigid
        # with the clavicle via apply()'s driven-ancestor walk.
        # vpw2 has no clavicle: Shoulder = chest->shL.
        sh = ("Clavicle_L", "Clavicle_R") if kind == "koc2" \
            else ("Shoulder_L", "Shoulder_R")
        return {
            "Hips": "Hips", "Spine": "Spine", "Spine1": "Spine1",
            "Spine2": "Spine2", "Neck": "Neck", "Head": "Head",
            "Shoulder_L": sh[0], "Shoulder_R": sh[1],
            "Arm_L": "Arm_L", "Arm_R": "Arm_R",
            "ForeArm_L": "ForeArm_L", "ForeArm_R": "ForeArm_R",
            "Hand_L": "Hand_L", "Hand_R": "Hand_R",
            "Finger_L": "Finger_L", "Finger_R": "Finger_R",
            "UpLeg_L": "UpLeg_L", "UpLeg_R": "UpLeg_R",
            "Leg_L": "Leg_L", "Leg_R": "Leg_R",
            "Foot_L": "Foot_L", "Foot_R": "Foot_R",
            "Toe_L": "Toe_L", "Toe_R": "Toe_R",
        }
    raise SystemExit(f"unknown rig kind {kind!r}")


def detect_kind(arm):
    names = {b.name for b in arm.data.bones}
    # native rigs: bare Hips + a single Finger_L bone; koc2 also has
    # Clavicle_L, vpw2 does not
    if "Hips" in names and "Finger_L" in names:
        return "koc2" if "Clavicle_L" in names else "vpw2"
    if "mixamorig:Hips" in names:
        return "mixamo"
    if "J_Hips" in names:
        return "2k26"
    if "SKEL_Pelvis" in names:
        return "gta"
    raise SystemExit("unrecognized rig (no Hips+Finger_L / "
                     "mixamorig:Hips / J_Hips / SKEL_Pelvis)")


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", required=True, help="attacker GLB")
    p.add_argument("--recv-glb", default=None,
                   help="receiver GLB (default: same as --glb)")
    p.add_argument("--clip", required=True)
    p.add_argument("--recv", default=None)
    p.add_argument("--out", required=True, help="frame file prefix")
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--width", type=int, default=960)
    p.add_argument("--height", type=int, default=540)
    p.add_argument("--recv-offset", type=float, default=0.65,
                   help="receiver offset along facing (fallback; replaced "
                        "by the root channel when present)")
    p.add_argument("--recv-side", type=float, default=0.0,
                   help="receiver lateral offset (+ = attacker left)")
    p.add_argument("--every", type=int, default=1)
    p.add_argument("--max-frames", type=int, default=0, help="0 = all")
    p.add_argument("--cam-dist", type=float, default=0.0)
    p.add_argument("--target-z", type=float, default=0.0)
    p.add_argument("--cam-height", type=float, default=1.5)
    p.add_argument("--lens", type=float, default=35.0)
    p.add_argument("--center", type=float, default=0.5)
    p.add_argument("--cam-side", type=float, default=-1.0)
    p.add_argument("--no-ground", action="store_true")
    p.add_argument("--resume", action="store_true",
                   help="skip frames whose output JPG already exists and "
                        "is complete")
    return p.parse_args(argv)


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
    for o in new:
        if o.type == "MESH" and not any(m.type == "ARMATURE"
                                        for m in o.modifiers):
            bpy.data.objects.remove(o, do_unlink=True)
    return arm


class Rig:
    """Per-GLB facts: kind, bone map, rest geometry, clip->Blender R."""

    def __init__(self, arm, rot_override=None):
        self.arm = arm
        self.kind = detect_kind(arm)
        self.map = build_bone_map(self.kind)
        self.rev_map = {a: g for g, a in self.map.items()}
        bones = arm.data.bones
        missing = [g for g, a in self.map.items() if a not in bones]
        # fingers may be absent on some rigs; core bones must all exist
        core_missing = [g for g in missing
                        if not g.startswith("Finger_")]
        if core_missing:
            raise SystemExit(f"{self.kind} rig missing core bones: "
                             f"{core_missing}")
        if missing:
            print(f"RIG {self.kind}: {len(missing)} finger bones absent "
                  f"(ok): {missing[:6]}")
        # facing: eye-based when eye bones exist, else foot-based
        fwd = self._facing(bones)
        up = Vector((0, 0, 1))
        left = fwd.cross(up)
        if rot_override is not None:
            # shared R (the attacker's): the receiver's root trajectory
            # must live in the attacker's frame
            self.rot = rot_override
        else:
            self.rot = Matrix((fwd, up, left)).transposed()
        self.fwd = fwd
        self.left = left
        # L/R MIRROR AUTO-DETECT: the convert R maps the clip's left
        # (+Z) to `left` = fwd x up. The clip frame (x fwd, y up,
        # z left) is LEFT-handed, so a rotation R necessarily maps the
        # clip's left onto the rig's anatomical RIGHT (the known v2
        # mirror). The render is coherent only if the rig's "Left"
        # bones sit on the side the converted clip's left lands on.
        # Mixamo's "Left" bones ARE on that side (LeftUpLeg at -Y,
        # left=(0,-1,0)) — no swap. The flipped 2K26 rig (Left leg at
        # +X, left=(-1,0,0)) and the GTA rig (Left thigh at +X) have
        # their "Left" on the opposite side — the clip's left joints
        # land on the rig's right, the left bones swing ~160 deg across
        # the body, and the mesh crumples. Detect it from the UpLeg
        # heads and swap the _L/_R map entries when they disagree.
        lu = Vector(bones[self.map["UpLeg_L"]].head_local)
        ru = Vector(bones[self.map["UpLeg_R"]].head_local)
        self.lr_swapped = (lu - ru).dot(left) < 0
        if self.lr_swapped:
            swapped = {}
            for g, a in self.map.items():
                if g.endswith("_L"):
                    swapped[g] = self.map[g[:-2] + "_R"]
                elif g.endswith("_R"):
                    swapped[g] = self.map[g[:-2] + "_L"]
                else:
                    swapped[g] = a
            # finger generics are Finger_{L,R}_{name}_{seg}
            for g, a in list(self.map.items()):
                if g.startswith("Finger_L_"):
                    swapped[g] = self.map["Finger_R_" + g[len("Finger_L_"):]]
                elif g.startswith("Finger_R_"):
                    swapped[g] = self.map["Finger_L_" + g[len("Finger_R_"):]]
            self.map = swapped
            self.rev_map = {a: g for g, a in self.map.items()}
            print(f"RIG {self.kind}: L/R SWAPPED in the bone map "
                  f"(rig Left is opposite the converted clip left)")
        # rest geometry, keyed by GENERIC name
        self.rest = {}
        self.rest_rot = {}
        self.rest_dir = {}
        self.rest_head = {}
        self.rest_by_actual = {}
        for b in bones:
            self.rest_by_actual[b.name] = Matrix(b.matrix_local)
        for g, a in self.map.items():
            if a not in bones:
                continue
            b = bones[a]
            self.rest[g] = Matrix(b.matrix_local)
            self.rest_rot[g] = self.rest[g].to_3x3()
            self.rest_dir[g] = (self.rest_rot[g] @ Y_AXIS).normalized()
            self.rest_head[g] = Vector(b.head_local)
        # armature parent, by generic name -> ACTUAL parent bone name
        # (None for roots). Needed by apply()'s C-formulation.
        self.arm_parent = {}
        # actual -> actual parent map (ALL bones, for the undriven-parent
        # walk in apply()).
        self.parent_by_actual = {}
        for b in bones:
            self.parent_by_actual[b.name] = (b.parent.name
                                             if b.parent else None)
        for g, a in self.map.items():
            if a not in bones:
                continue
            par = bones[a].parent
            self.arm_parent[g] = par.name if par else None
        # lengths + rest segment dirs from head-to-child-head geometry
        self.length = {}
        self.rest_seg_dir = {}
        for g in self.rest:
            child = CHILD.get(g)
            # per-finger-segment generics are Finger_{L,R}_{name}_{seg}
            # (4 parts); the native single Finger_L/R bones (2 parts)
            # take the normal CHILD/else path below
            if g.startswith("Finger_") and len(g.split("_")) == 4:
                # finger seg k -> seg k+1; tip -> b.length / rest_dir
                parts = g.split("_")
                seg = int(parts[-1])
                if seg < 3:
                    nxt = finger_generic(parts[1], parts[2], seg + 1)
                    if nxt in self.rest_head:
                        d = (self.rest_head[nxt]
                             - self.rest_head[g])
                        self.length[g] = d.length
                        self.rest_seg_dir[g] = d.normalized()
                        continue
                a = self.map[g]
                self.length[g] = bones[a].length
                self.rest_seg_dir[g] = self.rest_dir[g]
                continue
            if g == "Hand_L" or g == "Hand_R":
                # hand direction: toward the finger-base centroid
                side = g.split("_")[1]
                pts = []
                for f in FINGERS:
                    fg = finger_generic(side, f, 1)
                    if fg in self.rest_head:
                        pts.append(self.rest_head[fg])
                if not pts and self.kind == "2k26":
                    # 2K26 fingers are not in the map (excluded) — use
                    # the F0 knuckle bones directly (actual names, post
                    # L/R swap: generic Hand_L maps to J_Wrist_R, so
                    # its finger bases are the _R F0 bones).
                    actual_side = self.map[g].rsplit("_", 1)[-1]
                    f0_names = [f"J_{f}F0_{actual_side}"
                                for f in ("Index", "Middle", "Ring",
                                          "Pinky")]
                    f0_names.append(f"J_ThumbF1_{actual_side}")
                    for fn in f0_names:
                        if fn in bones:
                            pts.append(Vector(bones[fn].head_local))
                if pts:
                    c = sum(pts, Vector((0, 0, 0))) / len(pts)
                    d = c - self.rest_head[g]
                    self.length[g] = d.length
                    self.rest_seg_dir[g] = d.normalized()
                    continue
            if g == "Head":
                # head direction: (Head head - Neck head) in the rest
                d = self.rest_head["Head"] - self.rest_head["Neck"]
                self.length[g] = bones[self.map[g]].length
                self.rest_seg_dir[g] = d.normalized()
                continue
            if child and child in self.rest_head:
                d = self.rest_head[child] - self.rest_head[g]
                self.length[g] = d.length
                self.rest_seg_dir[g] = d.normalized()
            else:
                a = self.map[g]
                self.length[g] = bones[a].length
                self.rest_seg_dir[g] = self.rest_dir[g]
        # pose/apply order: generic, parent-first
        self.order = ["Hips", "Spine", "Spine1", "Spine2", "Neck", "Head",
                      "Shoulder_L", "Shoulder_R",
                      "Arm_L", "ForeArm_L", "Hand_L", "Finger_L",
                      "Arm_R", "ForeArm_R", "Hand_R", "Finger_R",
                      "UpLeg_L", "Leg_L", "Foot_L", "Toe_L",
                      "UpLeg_R", "Leg_R", "Foot_R", "Toe_R"]
        for side in ("L", "R"):
            for f in FINGERS:
                for seg in (1, 2, 3):
                    self.order.append(finger_generic(side, f, seg))
        self.order = [g for g in self.order if g in self.rest]
        # rest pelvis frame F_rest (columns: right, up, fwd) for the
        # relative-rotation pelvis basis. The "right" column MUST use
        # the same (mirrored) convention as F_clip: F_clip's "right"
        # is (hipR - hipL) converted, and the convert R mirrors L/R,
        # so it points from the generic-_L side to the generic-_R
        # side — i.e. (UpLeg_R head - UpLeg_L head) in GENERIC names
        # (post-swap). Using (UpLeg_L - UpLeg_R) instead gives a 180
        # deg flip in R_rel (the first v3 pelvis-basis bug).
        rh = self.rest_head
        up_r = (rh["Spine"] - rh["Hips"]).normalized()
        right_r = (rh["UpLeg_R"] - rh["UpLeg_L"]).normalized()
        fwd_r = right_r.cross(up_r).normalized()
        right_r = up_r.cross(fwd_r).normalized()
        self.F_rest = Matrix((right_r, up_r, fwd_r)).transposed()
        print(f"RIG {self.kind}: fwd={tuple(round(v, 2) for v in fwd)} "
              f"left={tuple(round(v, 2) for v in left)} "
              f"rot_override={rot_override is not None}")
        segs = ", ".join(
            f"{g}={self.length[g]:.3f}" for g in
            ("Arm_L", "ForeArm_L", "UpLeg_L", "Leg_L", "Foot_L")
            if g in self.length)
        print(f"RIG {self.kind} geometry lengths: {segs}")

    def _facing(self, bones):
        if self.kind in ("vpw2", "koc2"):
            # TOE-based (native rigs): the native Foot bones point DOWN
            # (ankle->sole), so foot-based facing is degenerate; the
            # Toe bones (sole->toe-tip) point forward. The L/R lateral
            # components cancel in the L+R average.
            fwd = Vector((0, 0, 0))
            for g in ("Toe_L", "Toe_R"):
                a = self.map[g]
                if a in bones:
                    b = bones[a]
                    d = Vector(b.tail_local) - Vector(b.head_local)
                    d.z = 0
                    fwd += d
            if fwd.length < 1e-6:
                fwd = Vector((0, 1, 0))
            return fwd.normalized()
        # eye-based: (eye midpoint - head head), flattened to XY
        eye_pairs = {"2k26": ("J_Eye_L", "J_Eye_R"),
                     "gta": ("FB_L_Eye", "FB_R_Eye")}
        pair = eye_pairs.get(self.kind)
        if pair and all(n in bones for n in pair):
            mid = (Vector(bones[pair[0]].head_local)
                   + Vector(bones[pair[1]].head_local)) / 2.0
            head = Vector(bones[self.map["Head"]].head_local)
            d = mid - head
            d.z = 0
            if d.length > 1e-4:
                return d.normalized()
        # foot-based (Mixamo): average foot-bone direction, flattened
        fwd = Vector((0, 0, 0))
        for g in ("Foot_L", "Foot_R"):
            a = self.map[g]
            if a in bones:
                b = bones[a]
                d = Vector(b.tail_local) - Vector(b.head_local)
                d.z = 0
                fwd += d
        if fwd.length < 1e-6:
            fwd = Vector((0, 1, 0))
        return fwd.normalized()

    def convert(self, p):
        return self.rot @ Vector(p)

    def actual(self, generic):
        return self.map[generic]


def solve_two_bone(R, T, P, L1, L2, fallback_dir):
    """Two-bone IK (v2, unchanged). Returns (E, upper_dir, lower_dir,
    T_eff, clamped) or None when the target sits on the root."""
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
        ref = Vector((0, 0, 1)) if abs(axis.z) < 0.9 else Vector((1, 0, 0))
        n = axis.cross(ref)
    n.normalize()
    E = R + axis * a + n * h
    upper_dir = (E - R).normalized()
    lower_dir = (T_eff - E).normalized()
    return E, upper_dir, lower_dir, T_eff, clamped


class Driver:
    """Drives one armature from one clip (v3: multi-rig, S=1.0,
    extended joints, shared-R aware)."""

    def __init__(self, arm, rig, clip, offset):
        self.arm = arm
        self.rig = rig
        self.clip = clip
        self.offset = Vector(offset)
        self.pb = arm.pose.bones
        for b in self.pb:
            b.rotation_mode = "QUATERNION"
        # 2K26 costume weight fixups (2026-11-21): the 2K26 GLB's
        # costume meshes carry stray weights that stretch them into
        # blades when the bones move:
        # - M_L/R_Wrist: mostly elbow-twist bones + a STATIC bone
        #   named 'vector' (110 verts) — the band stretches 0.6 m.
        # - M_L/R_kneepad: mostly H_Hip_*_OS1 (529 verts, at the HIP,
        #   0.4 m from the knee) — the pad stretches from the hip.
        # - M_Underwear: 142 verts on 'vector', a root bone sitting at
        #   (0,0,2.123) — the trunks stretch UP toward it.
        # Wristbands + kneepads are small rigid pieces: keep only the
        # joint bone (weight 1.0). Underwear: drop 'vector' only (the
        # remaining hip/leg weights follow the body); any vertex left
        # unweighted gets J_Hips.
        if rig.kind == "2k26":
            def _mesh_for(name):
                for o in bpy.data.objects:
                    if o.type != "MESH":
                        continue
                    if not o.name.startswith(name):
                        continue
                    if any(m.type == "ARMATURE" and m.object == arm
                           for m in o.modifiers):
                        return o
                return None
            for mesh_name, keep_bone in (
                    ("M_L_Wrist", "J_Wrist_L"),
                    ("M_R_Wrist", "J_Wrist_R"),
                    ("M_L_kneepad", "J_Knee_L"),
                    ("M_R_kneepad", "J_Knee_R")):
                mesh = _mesh_for(mesh_name)
                if mesh is None:
                    continue
                keep = mesh.vertex_groups.get(keep_bone)
                if keep is None:
                    continue
                for vg in list(mesh.vertex_groups):
                    if vg.name != keep_bone:
                        mesh.vertex_groups.remove(vg)
                for v in mesh.data.vertices:
                    keep.add([v.index], 1.0, "REPLACE")
                print(f"DRIVER {arm.name}: stripped {mesh.name} weights "
                      f"to {keep_bone} only")
            mesh = _mesh_for("M_Underwear")
            if mesh is not None:
                vg = mesh.vertex_groups.get("vector")
                if vg is not None:
                    mesh.vertex_groups.remove(vg)
                    hips = mesh.vertex_groups.get("J_Hips")
                    if hips is None:
                        hips = mesh.vertex_groups.new(name="J_Hips")
                    n_orphan = 0
                    for v in mesh.data.vertices:
                        if not v.groups:
                            hips.add([v.index], 1.0, "REPLACE")
                            n_orphan += 1
                    print(f"DRIVER {arm.name}: dropped 'vector' from "
                          f"{mesh.name} ({n_orphan} orphans -> J_Hips)")
        # v1-frozen-hip detection (kept from v2; v1.3/v1.2 clips do not
        # trigger it — the German clips have moving hips)
        hip_ys = [k["pose"]["hipL"][1] for k in clip["keys"]]
        hip_ys += [k["pose"]["hipR"][1] for k in clip["keys"]]
        self.v1_frozen_hips = (max(hip_ys) - min(hip_ys)) < 1e-3
        self.has_root = any("root" in k for k in clip["keys"])
        print(f"DRIVER {arm.name}: v1_frozen_hips={self.v1_frozen_hips} "
              f"has_root={self.has_root}")
        # VALIDATION: clip/rig segment ratios (should be ~1.00 — the
        # clips are re-proportioned to the rig, so S=1.0 must hold).
        # A ratio far from 1.00 means the converter REST is wrong.
        # Native rigs validate the native segments: Foot vs (ank, ft)
        # (the sole — the (ank, to) diagonal is meaningless against
        # the sole-length Foot bone), Toe vs (ft, to), Finger vs
        # (ha, fi). NOTE: koc2_gta Finger ratios are expected off 1.00
        # (0.86 L / 1.19 R) — Ronye's right fingers are genuinely
        # shorter/curled in the source GTA rig, and the REST averages
        # L/R; the finger curl is ~0 deg, so it is cosmetic.
        ratios = {}
        segs = BONE_SEGMENTS
        if rig.kind in ("vpw2", "koc2"):
            segs = dict(BONE_SEGMENTS)
            segs["Foot_L"] = ("ankL", "ftL")
            segs["Foot_R"] = ("ankR", "ftR")
            segs["Toe_L"] = ("ftL", "toL")
            segs["Toe_R"] = ("ftR", "toR")
        for bone, (j0, j1) in segs.items():
            if bone in ("Toe_L", "Toe_R") and rig.kind not in ("vpw2",
                                                               "koc2"):
                continue
            if bone not in rig.length:
                continue
            cl = self._max_seg(j0, j1)
            ratios[bone] = cl / rig.length[bone]
        worst = sorted(ratios.items(), key=lambda kv: abs(kv[1] - 1.0),
                       reverse=True)[:6]
        print(f"DRIVER {arm.name}: clip/rig ratios "
              + ", ".join(f"{k}={v:.2f}" for k, v in worst))
        self.ik_clamps = 0
        self.ik_total = 0
        self.dz_log = {}
        arm.animation_data_create()
        arm.animation_data.action = bpy.data.actions.new(
            name=arm.name + "_clip")

    def _max_seg(self, j0, j1):
        return max(math.dist(k["pose"][j0], k["pose"][j1])
                   for k in self.clip["keys"])

    def _swing_world(self, name, d):
        """World rotation: swing from the bone's REST SEGMENT direction
        (child-head minus bone-head — stub-safe) to clip direction d,
        composed with the rest rotation. The minimal swing
        (rotation_difference) is used everywhere EXCEPT the Neck/Head:
        for the tucked head the minimal axis can point along the
        facing (a TWIST — measured on the GTA neck: rest_seg_dir
        (0,-0.23,0.97) vs d (-0.29,0.14,-0.94), 161 deg apart, minimal
        axis (0.27,-0.93,-0.22) = mostly facing, rolling the head 180
        deg instead of tucking it). For Neck/Head the swing axis is
        the pitch axis (the component of the character's facing
        perpendicular to rest_seg_dir), so the head rotates THROUGH
        the facing (a forward pitch). The hint must NOT be used for
        the limbs/hands: their large swings (hand wrapping 128 deg)
        are yaws, not pitches, and forcing a pitch breaks them."""
        a = self.rig.rest_seg_dir[name]
        if name in ("Neck", "Head"):
            cosang = max(-1.0, min(1.0, a.dot(d)))
            hint = getattr(self, "_hips_fwd", Vector((0, -1, 0)))
            axis = hint - hint.dot(a) * a
            if axis.length < 1e-6:
                ref = (Vector((0, 0, 1)) if abs(a.z) < 0.9
                       else Vector((1, 0, 0)))
                axis = a.cross(ref)
            axis.normalize()
            from mathutils import Quaternion
            q = Quaternion(axis, math.acos(cosang))
        else:
            q = a.rotation_difference(d)
        return q.to_matrix() @ self.rig.rest_rot[name]

    def _pelvis_basis(self, joints):
        """Hips orientation via RELATIVE ROTATION: R_rel rotates the
        rig's rest pelvis frame (F_rest) into the clip's pelvis frame
        (F_clip); the Hips bone's posed rotation is R_rel @ rest_rot.
        The twist error in a flipped rest (2K26) CANCELS in the
        deformation (M @ M_rest^-1) because Rw includes rest_rot —
        v2's direct construction (Rw from the clip basis alone) does
        NOT cancel it, and the pelvis mesh twisted 166 deg. F_rest
        uses the mirrored L/R convention (see Rig) so R_rel has no
        180 deg flip. Returns (Rw, up, right, fwd)."""
        up = joints["spineLow"] - joints["pelvis"]
        up = up.normalized() if up.length > 1e-6 else Vector((0, 0, 1))
        right = joints["hipR"] - joints["hipL"]
        right = right.normalized() if right.length > 1e-6 else -self.rig.left
        fwd = right.cross(up)
        fwd = fwd.normalized() if fwd.length > 1e-6 else self.rig.fwd
        right = up.cross(fwd).normalized()
        F_clip = Matrix((right, up, fwd)).transposed()
        R_rel = F_clip @ self.rig.F_rest.inverted()
        Rw = R_rel @ self.rig.rest_rot["Hips"]
        return Rw, up, right, fwd

    def prepare_joints(self, key):
        """Blender-space joint positions for one clip key: convert + root
        motion + armature offset + (frozen-hip clips) the true-hip leg
        shift. The single source of truth for posing."""
        pose = key["pose"]
        joints = {j: self.rig.convert(v) for j, v in pose.items()}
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
        if "root" in key:
            rv = self.rig.convert((key["root"][0], 0.0, key["root"][1]))
            joints = {j: v + rv for j, v in joints.items()}
        if self.offset.length > 1e-9:
            joints = {j: v + self.offset for j, v in joints.items()}
        return joints

    def _toe_base(self, joints, side):
        """Toe-base (MTP joint) position + foot direction for one foot.
        The clip's ftL is the SOLE (below the ankle) but the rig's Foot
        bone spans ankle->toe-base (forward), so the foot direction
        comes from (toL - ankL). The toe-base z is clamped to >= 0.02
        so a dangling toe in the clip does not bury the MTP joint."""
        ank, to = f"ank{side}", f"to{side}"
        foot_len = self.rig.length[f"Foot_{side}"]
        d = joints[to] - joints[ank]
        if d.length < 1e-6:
            d = self.rig.rest_seg_dir[f"Foot_{side}"]
        else:
            d = d.normalized()
        base = joints[ank] + d * foot_len
        if base.z < 0.02:
            base.z = 0.02
        foot_dir = base - joints[ank]
        foot_dir = (foot_dir.normalized() if foot_dir.length > 1e-6
                    else d)
        return base, foot_dir

    def pose_frame(self, joints):
        """Compute desired rigid world matrices M for the driven bones
        (S=1.0 everywhere — no scaling in v3). joints are Blender-space,
        already including the armature offset, root motion, and the
        frozen-hip leg correction."""
        M = {}
        rig = self.rig
        # --- Hips: v2 pelvis basis (clip basis + hips-axis check)
        pelvis = joints["pelvis"]
        Rw, up, right, fwd = self._pelvis_basis(joints)
        M["Hips"] = Matrix.Translation(pelvis) @ Rw.to_4x4()
        hips_fwd = fwd
        # facing hint for large swings (see _swing_world)
        self._hips_fwd = hips_fwd

        # --- spine / neck / head / shoulders: swing posing, heads AT
        # the clip joints (v3 — no parent-tail chaining, no scaling).
        for name in ("Spine", "Spine1", "Spine2", "Neck",
                     "Shoulder_L", "Shoulder_R"):
            if name not in rig.rest:
                continue
            j0, j1 = BONE_SEGMENTS[name]
            d = joints[j1] - joints[j0]
            d = (d.normalized() if d.length > 1e-6
                 else rig.rest_seg_dir[name])
            M[name] = (Matrix.Translation(joints[j0])
                       @ self._swing_world(name, d).to_4x4())
        # Head: head at the Neck's tail (neck + dir * L_neck — matches
        # the rest geometry, where the Head bone starts at the top of
        # the Neck bone), direction (head - neck).
        if "Head" in rig.rest and "Neck" in M:
            d = joints["head"] - joints["neck"]
            d = (d.normalized() if d.length > 1e-6
                 else rig.rest_seg_dir["Head"])
            neck_tail = (joints["neck"] + d * rig.length["Neck"])
            M["Head"] = (Matrix.Translation(neck_tail)
                         @ self._swing_world("Head", d).to_4x4())

        # --- IK chains (end at wrist/ankle)
        for upper, lower, j_root, j_mid, j_end, kind in IK_CHAINS:
            if upper not in rig.rest or lower not in rig.rest:
                continue
            R = joints[j_root]
            T = joints[j_end]
            P = joints[j_mid]
            L1 = rig.length[upper]
            L2 = rig.length[lower]
            fallback = -hips_fwd if kind == "arm" else hips_fwd
            sol = solve_two_bone(R, T, P, L1, L2, fallback)
            self.ik_total += 1
            if sol is None:
                for nm, (a, b) in ((upper, (j_root, j_mid)),
                                   (lower, (j_mid, j_end))):
                    d = joints[b] - joints[a]
                    d = (d.normalized() if d.length > 1e-6
                         else rig.rest_seg_dir[nm])
                    head = R if nm == upper else M[upper] @ Vector(
                        (0, L1, 0))
                    M[nm] = (Matrix.Translation(head)
                             @ self._swing_world(nm, d).to_4x4())
                continue
            E, upper_dir, lower_dir, T_eff, clamped = sol
            if clamped:
                self.ik_clamps += 1
            M[upper] = (Matrix.Translation(R)
                        @ self._swing_world(upper, upper_dir).to_4x4())
            M[lower] = (Matrix.Translation(E)
                        @ self._swing_world(lower, lower_dir).to_4x4())

        # --- hands: swing from (wrL -> haL); fingers curl from the
        # (haL -> fiL) bend distributed over the segments.
        for side, wr, ha, fi in (("L", "wrL", "haL", "fiL"),
                                 ("R", "wrR", "haR", "fiR")):
            hg = f"Hand_{side}"
            if hg not in rig.rest:
                continue
            hand_dir = joints[ha] - joints[wr]
            hand_dir = (hand_dir.normalized() if hand_dir.length > 1e-6
                        else rig.rest_seg_dir[hg])
            M[hg] = (Matrix.Translation(joints[wr])
                     @ self._swing_world(hg, hand_dir).to_4x4())
            if rig.kind in ("vpw2", "koc2"):
                # native rigs: ONE Finger bone per hand, posed 1:1 from
                # the clip's (ha -> fi) direction; the per-finger-
                # segment loop below is skipped (no Finger_*_* bones).
                fg = f"Finger_{side}"
                if fg in rig.rest:
                    d = joints[fi] - joints[ha]
                    d = (d.normalized() if d.length > 1e-6
                         else rig.rest_seg_dir[fg])
                    if joints[fi].z < 0.02:
                        # finger clamp: flatten to the hand direction
                        d = hand_dir
                    off = (rig.rest_head[fg] - rig.rest_head[hg])
                    head = (M[hg].translation
                            + M[hg].to_3x3() @ off)
                    M[fg] = (Matrix.Translation(head)
                             @ self._swing_world(fg, d).to_4x4())
                continue
            # finger curl: bend between the hand dir and the finger dir
            fdir = joints[fi] - joints[ha]
            if fdir.length < 1e-6:
                curl, axis = 0.0, Vector((1, 0, 0))
            else:
                fdir = fdir.normalized()
                cosang = max(-1.0, min(1.0, hand_dir.dot(fdir)))
                curl = math.acos(cosang)
                axis = hand_dir.cross(fdir)
                axis = (axis.normalized() if axis.length > 1e-6
                        else Vector((1, 0, 0)))
            # finger clamp: a below-floor fingertip flattens the curl
            if joints[fi].z < 0.02:
                curl = 0.0
            # finger segment heads chain from the hand: seg k's head is
            # at the rotated rest offset (seg0) / the previous tail.
            for f in FINGERS:
                prev_head = None
                prev_dir = hand_dir
                for seg in (1, 2, 3):
                    fg = finger_generic(side, f, seg)
                    if fg not in rig.rest:
                        continue
                    if seg == 1:
                        # seg0 head: hand matrix applied to the rest
                        # offset of the finger base from the wrist
                        off = (rig.rest_head[fg]
                               - rig.rest_head[hg])
                        head = (M[hg].translation
                                + M[hg].to_3x3() @ off)
                    else:
                        head = prev_head + prev_dir * rig.length[
                            finger_generic(side, f, seg - 1)]
                    # 2K26 F1 == generic _1: curl applies from seg 1
                    # (the rigid F0 is not in the generic map).
                    ang = curl * seg / 3.0
                    d = (Matrix.Rotation(ang, 3, axis) @ hand_dir
                         if curl > 1e-6 else hand_dir)
                    M[fg] = (Matrix.Translation(head)
                             @ self._swing_world(fg, d).to_4x4())
                    prev_head, prev_dir = head, d

        # --- feet + toes: Foot bone spans ankle -> toe-base (forward);
        # Toe bone spans toe-base -> clip toe tip (clamped horizontal
        # when the clip tip is below the floor). NATIVE rigs differ:
        # Foot = ankle->sole (DOWN), Toe = sole->toe-tip — both posed
        # 1:1 from the clip joints (the _toe_base logic assumes the
        # Foot bone spans ankle->toe-base FORWARD).
        for side, ank, to in (("L", "ankL", "toL"),
                              ("R", "ankR", "toR")):
            fg, tg = f"Foot_{side}", f"Toe_{side}"
            if fg not in rig.rest:
                continue
            if rig.kind in ("vpw2", "koc2"):
                foot_dir = joints[f"ft{side}"] - joints[ank]
                foot_dir = (foot_dir.normalized()
                            if foot_dir.length > 1e-6
                            else rig.rest_seg_dir[fg])
                M[fg] = (Matrix.Translation(joints[ank])
                         @ self._swing_world(fg, foot_dir).to_4x4())
                if tg in rig.rest:
                    d = joints[to] - joints[f"ft{side}"]
                    d = (d.normalized() if d.length > 1e-6 else foot_dir)
                    if joints[to].z < 0.02:
                        # toe clamp: flatten to horizontal so the tip
                        # lands on the mat instead of clipping through
                        d = Vector((d.x, d.y, 0.0))
                        d = (d.normalized() if d.length > 1e-6
                             else foot_dir)
                    M[tg] = (Matrix.Translation(joints[f"ft{side}"])
                             @ self._swing_world(tg, d).to_4x4())
                continue
            base, foot_dir = self._toe_base(joints, side)
            M[fg] = (Matrix.Translation(joints[ank])
                     @ self._swing_world(fg, foot_dir).to_4x4())
            if tg not in rig.rest:
                continue
            d = joints[to] - base
            if d.length < 1e-6:
                d = foot_dir
            else:
                d = d.normalized()
            if joints[to].z < 0.02:
                # toe clamp: flatten to horizontal so the tip lands on
                # the mat instead of clipping through it
                d = Vector((d.x, d.y, 0.0))
                d = (d.normalized() if d.length > 1e-6 else foot_dir)
            M[tg] = (Matrix.Translation(base)
                     @ self._swing_world(tg, d).to_4x4())
        return M

    def ankle_z(self, M):
        """Lowest posed ankle height (Foot bone HEAD — tails are
        sideways for stub bones)."""
        zs = []
        for g in ("Foot_L", "Foot_R"):
            if g in M:
                zs.append(M[g].translation.z)
        return min(zs) if zs else 0.0

    def grounding_dz(self, M, joints, no_ground=False):
        """Per-driver grounding lift (before sharing): the IK error at
        the ankle + the floor clamp from the clip joints' min z.
        Returns 0 for lying / frozen-hip / no-ground bodies."""
        if self.v1_frozen_hips or no_ground:
            return 0.0
        up_v = joints["spineLow"] - joints["pelvis"]
        vert = abs(up_v.normalized().z) if up_v.length > 1e-6 else 1.0
        lying = joints["pelvis"].z < 0.6 and vert < 0.5
        if lying:
            return 0.0
        # ankle IK error: clip ankle height vs posed ankle height
        clip_ank = min(joints["ankL"].z, joints["ankR"].z)
        dz = clip_ank - self.ankle_z(M)
        # floor clamp: lowest CLIP joint (tips excluded — the toe clamp
        # handles them) must clear the floor, capped at +0.30 m
        tips = {"fiL", "fiR", "toL", "toR"}
        min_z = min(v.z for j, v in joints.items() if j not in tips)
        need = -(min_z + dz)
        if need > 0:
            dz += min(need, 0.30)
        return max(dz, 0.0)

    def apply(self, M, frame):
        """Write desired rigid matrices M to pose bones via matrix_basis
        (v2's C-formulation, S=1.0: no scaling, no q_corr — R_v1 is
        exact when there is no parent stretch/shear). Undriven parents
        fall back to their rest matrix."""
        rig = self.rig
        P = {}  # evaluated matrix per bone (rigid part)
        order = [g for g in rig.order if g in M]
        for g in order:
            actual = rig.actual(g)
            pb = self.pb[actual]
            m = M[g]
            par_actual = rig.arm_parent[g]
            if par_actual is None:
                basis = rig.rest[g].inverted() @ m
                A = m
            else:
                # parent's evaluated matrix. If the parent is driven,
                # P[generic parent]. If UNDRIVEN, its evaluated matrix
                # is NOT its rest matrix when a DRIVEN ancestor sits
                # above it (GTA Spine1 under driven Spine0; 2K26 F0
                # under the driven Wrist): walk up to the nearest
                # driven ancestor D and compose
                # P[D] @ rest[D]^-1 @ rest[parent] (the intermediate
                # rest^-1 @ rest pairs cancel). No driven ancestor ->
                # the parent's rest matrix (correct: all ancestors at
                # rest). Mpar (the parent's desired) = its evaluated.
                par_g = rig.rev_map.get(par_actual)
                if par_g is not None and par_g in P:
                    Ppar = P[par_g]
                    Mpar = M[par_g]
                else:
                    Ppar = rig.rest_by_actual[par_actual]
                    Mpar = Ppar
                    # walk up from the undriven parent to the nearest
                    # driven ancestor (already in P: parent-first order)
                    anc = rig.parent_by_actual.get(par_actual)
                    while anc is not None:
                        anc_g = rig.rev_map.get(anc)
                        if anc_g is not None and anc_g in P:
                            Ppar = (P[anc_g]
                                    @ rig.rest[anc_g].inverted()
                                    @ rig.rest_by_actual[par_actual])
                            Mpar = Ppar
                            break
                        anc = rig.parent_by_actual.get(anc)
                rest_par = rig.rest_by_actual[par_actual]
                rest_b = rig.rest[g]
                C = Ppar @ rest_par.inverted() @ rest_b
                head = m.translation
                t = C.inverted() @ head
                # v3: R_v1 is exact (S=1.0, no shear) — no q_corr
                R_v1 = (rig.rest_rot[g].inverted()
                        @ rest_par.to_3x3()
                        @ Mpar.to_3x3().inverted()
                        @ m.to_3x3())
                basis = Matrix.Translation(t) @ R_v1.to_4x4()
                A = C @ basis
            P[g] = A
            pb.matrix_basis = basis
            pb.keyframe_insert(data_path="location", frame=frame)
            pb.keyframe_insert(data_path="rotation_quaternion",
                               frame=frame)

    def pose_frame_for_key(self, key):
        """(M, joints) for one clip key, with NO grounding applied —
        the pair-level bake loop shares the dz before apply()."""
        joints = self.prepare_joints(key)
        M = self.pose_frame(joints)
        return M, joints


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
    top = max(max_head + 0.35,
              (max_joint if max_joint is not None else max_pelvis) + 0.35)
    target_z = args.target_z if args.target_z else min(max(top / 2, 0.9), 1.8)
    if args.cam_dist:
        dist = args.cam_dist
    else:
        half = max(top - target_z, target_z) * 1.20
        dist = min(half / 0.289, 7.0)
    print(f"FRAMING max_pelvis={max_pelvis:.2f} max_joint={max_joint} "
          f"top={top:.2f} target_z={target_z:.2f} dist={dist:.2f}")
    cf = args.center if center_f is None else center_f
    center = rig.fwd * cf + rig.left * center_l + Vector((0, 0, target_z))
    cam.location = center + rig.left * (args.cam_side * dist) \
        + Vector((0, 0, args.cam_height - 0.9))
    cam.rotation_euler = (center - cam.location).to_track_quat(
        "-Z", "Y").to_euler()
    return sc


def poses_equal(p1, p2, tol=1e-6):
    if p1.keys() != p2.keys():
        return False
    for j in p1:
        for a, b in zip(p1[j], p2[j]):
            if abs(a - b) > tol:
                return False
    return True


def keys_equal(k1, k2, tol=1e-6):
    if not poses_equal(k1["pose"], k2["pose"], tol):
        return False
    r1 = k1.get("root", [0.0, 0.0])
    r2 = k2.get("root", [0.0, 0.0])
    return all(abs(a - b) <= tol for a, b in zip(r1, r2))


def key_at(clip, frame):
    keys = clip["keys"]
    idx = min(max(frame - 1, 0), len(keys) - 1)
    return keys[idx]


def has_root_channel(clip):
    return any("root" in k for k in clip["keys"])


def main():
    args = parse_args()
    bpy.ops.wm.read_factory_settings(use_empty=True)
    clip = load_clip(args.clip)
    arm = import_glb(args.glb, "Attacker")
    rig = Rig(arm)
    drivers = [Driver(arm, rig, clip, (0, 0, 0))]
    recv_clip = None
    recv_glb = args.recv_glb or args.glb
    if args.recv:
        recv_clip = load_clip(args.recv)
        arm2 = import_glb(recv_glb, "Receiver")
        # SHARED convert rotation R (the attacker's)
        rig2 = Rig(arm2, rot_override=rig.rot)
        if has_root_channel(recv_clip):
            off = Vector((0, 0, 0))
            print("RECV root channel present: --recv-offset ignored")
        else:
            off = rig.fwd * args.recv_offset + rig.left * args.recv_side
        drivers.append(Driver(arm2, rig2, recv_clip, off))
    # --- pair-level bake: shared dz across both characters
    n_keys = max(len(c["keys"]) for c in
                 [clip] + ([recv_clip] if recv_clip else []))
    n_frames = 0
    for i in range(n_keys):
        k1 = clip["keys"][min(i, len(clip["keys"]) - 1)]
        frame = int(round(k1["t"] * args.fps)) + 1
        n_frames = max(n_frames, frame)
        M1, joints1 = drivers[0].pose_frame_for_key(k1)
        dz1 = drivers[0].grounding_dz(M1, joints1, args.no_ground)
        if len(drivers) > 1:
            k2 = recv_clip["keys"][min(i, len(recv_clip["keys"]) - 1)]
            M2, joints2 = drivers[1].pose_frame_for_key(k2)
            dz2 = drivers[1].grounding_dz(M2, joints2, args.no_ground)
            dz = max(dz1, dz2)
        else:
            dz = dz1
            M2 = None
        if abs(dz) > 1e-6:
            for M in (M1, M2):
                if M is None:
                    continue
                for name in M:
                    M[name].translation.z += dz
        drivers[0].dz_log[frame] = dz
        drivers[0].apply(M1, frame)
        if len(drivers) > 1:
            drivers[1].dz_log[frame] = dz
            drivers[1].apply(M2, frame)
    for d in drivers:
        print(f"DRIVER {d.arm.name}: IK reach clamps "
              f"{d.ik_clamps}/{d.ik_total} chain-frames; "
              f"max shared |dz|="
              f"{max(abs(v) for v in d.dz_log.values()):.4f} m")
    n = n_frames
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
