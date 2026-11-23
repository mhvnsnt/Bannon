#!/usr/bin/env python3
"""build_native_rigs.py — build the VPW2 / KoC2 NATIVE armatures and
re-skin the four real models onto them by BONE-MAP WEIGHT TRANSFER.

Native rig = the converter's joint set + hierarchy, with joints at the
SOURCE MODEL's anatomical positions (measured from the source GLB bone
heads; see WORKLOG D1/D2 for why the Bannon REST positions are NOT
used: 7-18 cm pivot offsets would detach the mesh at every joint).

  VPW2 (Bannon + Viper, shared Mixamo skeleton): 26 bones, no clavicle.
  KoC2 (Neville 2K26, Ronye GTA): 28 bones, clavicles (Clavicle_L/R
  = chest->clavL, driven as the generic Shoulder; Shoulder_L/R =
  clavL->shL, undriven connector).

Weight transfer: per vertex, sum the source groups' weights per native
bone (bone map below), renormalize to 1. Per-mesh overrides replicate
the previous lane's 2K26 costume fixes (wristbands -> Hand, kneepads
-> Leg, underwear drops 'vector'). Orphans (no mapped weight) -> Hips.
Any source bone WITH weights that is not in the map/DROP set FAILS the
run loudly (no silent drops).

Outputs per model: part-b/rigs/<model>_<kind>.glb +
part-b/evidence/joints_<model>.json (native joint positions in
armature space + segment lengths, for the REST build).

Usage (Blender):
  blender -b --python build_native_rigs.py -- --out <part-b dir>
"""
import argparse
import json
import math
import os
import sys

import bpy
from mathutils import Matrix, Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
OUT = args.out
RIGS_DIR = os.path.join(OUT, "rigs")
EV_DIR = os.path.join(OUT, "evidence")
os.makedirs(RIGS_DIR, exist_ok=True)
os.makedirs(EV_DIR, exist_ok=True)

WS = "/home/hatch/workspace"
MODELS = {
    # tag: (source GLB, native kind, source rig kind)
    "bannon": (f"{WS}/bannon-wave3e/assets/models/BANNON_repaired.glb",
               "vpw2", "mixamo"),
    "viper": (f"{WS}/bannon-wave3e/assets/models/VIPER.glb",
              "vpw2", "mixamo"),
    "neville": (f"{WS}/anim-real-models/pac_nxt_neville_flipped.glb",
                "koc2", "2k26"),
    "ronye": (f"{WS}/bannon-gta-convert/out/ronye.glb",
              "koc2", "gta"),
}

# ---------------------------------------------------------------- bone maps
# source bone name -> native bone name (exact match wins; patterns after).
MIXAMO_MAP = {}
for _s, _S in (("L", "Left"), ("R", "Right")):
    MIXAMO_MAP.update({
        f"mixamorig:{_S}Shoulder": f"Shoulder_{_s}",
        f"mixamorig:{_S}Arm": f"Arm_{_s}",
        f"mixamorig:{_S}ForeArm": f"ForeArm_{_s}",
        f"mixamorig:{_S}Hand": f"Hand_{_s}",
        f"mixamorig:{_S}UpLeg": f"UpLeg_{_s}",
        f"mixamorig:{_S}Leg": f"Leg_{_s}",
        f"mixamorig:{_S}Foot": f"Foot_{_s}",
        f"mixamorig:{_S}ToeBase": f"Toe_{_s}",
    })
MIXAMO_MAP.update({
    "mixamorig:Hips": "Hips", "mixamorig:Spine": "Spine",
    "mixamorig:Spine1": "Spine1", "mixamorig:Spine2": "Spine2",
    "mixamorig:Neck": "Neck", "mixamorig:Head": "Head",
    # extra middle-finger chains (children of the Hand bones)
    "bone_10": "Finger_R", "bone_11": "Finger_R", "bone_12": "Finger_R",
    "bone_17": "Finger_L", "bone_18": "Finger_L", "bone_19": "Finger_L",
})


def mixamo_pattern(name):
    # any LeftHand*/RightHand* finger bone -> the Finger bone
    if name.startswith("mixamorig:LeftHand") and name != "mixamorig:LeftHand":
        return "Finger_L"
    if name.startswith("mixamorig:RightHand") and name != "mixamorig:RightHand":
        return "Finger_R"
    return None


KOC2_2K26_MAP = {
    "J_Hips": "Hips", "J_Spine1": "Spine", "J_Spine2": "Spine1",
    "J_Chest": "Spine2", "J_Neck": "Neck", "J_Head": "Head",
    "J_Jaw": "Head", "J_Hair": "Head", "J_Hair_b": "Head",
    "J_lowerTeeth": "Head", "J_upperTeeth": "Head",
    "J_Tongue1": "Head", "J_Tongue2": "Head", "J_Tongue3": "Head",
    "J_Tongue4": "Head",
}
for _s in ("L", "R"):
    KOC2_2K26_MAP.update({
        f"J_Clavicle_{_s}": f"Clavicle_{_s}",
        f"J_Shoulder_{_s}": f"Arm_{_s}",
        f"J_Elbow_{_s}": f"ForeArm_{_s}",
        f"J_Wrist_{_s}": f"Hand_{_s}",
        f"J_Leg_{_s}": f"UpLeg_{_s}",
        f"J_Knee_{_s}": f"Leg_{_s}",
        f"J_Foot_{_s}": f"Foot_{_s}",
        f"J_Toe_{_s}": f"Toe_{_s}",
        f"J_Eye_{_s}": "Head",
        f"H_Bicep_{_s}_1": f"Arm_{_s}",
        f"H_Delt_{_s}_1": f"Arm_{_s}", f"H_Delt_{_s}_2": f"Arm_{_s}",
        f"H_Ebw_Out_{_s}": f"Arm_{_s}",
        f"H_Elbow_{_s}_tw01": f"ForeArm_{_s}",
        f"H_Elbow_{_s}_tw02": f"ForeArm_{_s}",
        f"H_Hip_{_s}_OS1": f"UpLeg_{_s}",
        f"H_Kn_{_s}_OS01": f"UpLeg_{_s}",
        f"H_Kn_{_s}_OS02": f"UpLeg_{_s}",
        f"H_Knee_Lower_{_s}": f"Leg_{_s}",
        f"H_Knee_Upper_{_s}": f"UpLeg_{_s}",
        f"H_Lat_{_s}_1": "Spine1", f"H_Lat_{_s}_2": "Spine1",
        f"H_Lat_{_s}_3": "Spine1",
        f"H_Leg_Vol_B_{_s}": "Hips", f"H_Leg_Vol_C_{_s}": "Hips",
        f"H_Leg_Vol_F_{_s}": "Hips", f"H_Leg_Vol_S_{_s}": "Hips",
        f"H_Neck_{_s}_1": "Spine2", f"H_Neck_{_s}_2": "Head",
        f"H_Pec_{_s}_1": "Spine2", f"H_Pec_{_s}_2": "Spine2",
        f"H_Pec_{_s}_3": "Spine2",
        f"H_Quad_Jig_{_s}": f"UpLeg_{_s}",
        f"H_Trap_{_s}": "Neck",
    })
KOC2_2K26_MAP.update({
    "H_Gut_Jig_C": "Spine", "H_Gut_Jig_L": "Spine", "H_Gut_Jig_R": "Spine",
    "H_Neck_tw": "Neck",
})


def koc2_2k26_pattern(name):
    if name.startswith("Hair_"):
        return "Head"
    # J_<Finger>F<0-3>_<L/R> + J_ThumbF<1-3>_<L/R>
    if name.startswith("J_") and ("F0_" in name or "F1_" in name
                                  or "F2_" in name or "F3_" in name):
        return "Finger_L" if name.endswith("_L") else "Finger_R"
    return None


KOC2_GTA_MAP = {
    "SKEL_Pelvis": "Hips", "SKEL_Spine0": "Spine",
    "SKEL_Spine1": "Spine1", "SKEL_Spine2": "Spine1",
    "SKEL_Spine3": "Spine2", "SKEL_Neck_1": "Neck",
    "SKEL_Head": "Head", "RB_Neck_1": "Neck",
    "FACIAL_facialRoot": "Head",
}
for _s in ("L", "R"):
    KOC2_GTA_MAP.update({
        f"SKEL_{_s}_Clavicle": f"Clavicle_{_s}",
        f"SKEL_{_s}_UpperArm": f"Arm_{_s}",
        f"SKEL_{_s}_Forearm": f"ForeArm_{_s}",
        f"SKEL_{_s}_Hand": f"Hand_{_s}",
        f"SKEL_{_s}_Thigh": f"UpLeg_{_s}",
        f"SKEL_{_s}_Calf": f"Leg_{_s}",
        f"SKEL_{_s}_Foot": f"Foot_{_s}",
        f"SKEL_{_s}_Toe0": f"Toe_{_s}",
        f"RB_{_s}_ArmRoll": f"Arm_{_s}",
        f"RB_{_s}_ForeArmRoll": f"ForeArm_{_s}",
        f"RB_{_s}_ThighRoll": f"UpLeg_{_s}",
        f"MH_{_s}_Elbow": f"Arm_{_s}",
        f"MH_{_s}_Knee": f"UpLeg_{_s}",
    })


def koc2_gta_pattern(name):
    if name.startswith("FB_"):
        return "Head"
    if "_Finger" in name:
        return "Finger_L" if "_L_" in name else "Finger_R"
    return None


MAPS = {
    "mixamo": (MIXAMO_MAP, mixamo_pattern),
    "2k26": (KOC2_2K26_MAP, koc2_2k26_pattern),
    "gta": (KOC2_GTA_MAP, koc2_gta_pattern),
}
DROP = {"vector"}  # 2K26 static bone (see WORKLOG: costume fixups)
# per-mesh FORCE overrides (mesh name start -> native bone, weight 1.0):
# the previous lane's 2K26 costume fixes, applied at transfer time.
FORCE = {
    "M_L_Wrist": "Hand_L", "M_R_Wrist": "Hand_R",
    "M_L_kneepad": "Leg_L", "M_R_kneepad": "Leg_R",
}
ORPHAN_BONE = "Hips"

# ---------------------------------------------------------------- joints
# Native joint positions from the source bone heads (+ mesh measurements).
# Returns {joint: Vector} in ARMATURE space + facing vector.


def mesh_measurements(meshes, arm, facing):
    """sole_z (mesh min z), toe-tip + fingertip vertex positions."""
    mn_z = 1e9
    for o in meshes:
        mw = o.matrix_world
        for c in o.bound_box:
            mn_z = min(mn_z, (mw @ Vector(c)).z)
    return mn_z


def foot_verts(meshes, arm):
    """Vertices weighted to a Foot/Toe bone: (co, mesh_name)."""
    out = []
    for o in meshes:
        mw = o.matrix_world
        for v in o.data.vertices:
            for g in v.groups:
                nm = o.vertex_groups[g.group].name
                if ("oot" in nm or "Toe" in nm) and g.weight > 0.05:
                    out.append(mw @ v.co)
                    break
    return out


def finger_verts(meshes, arm, side_names):
    """Vertices weighted to one side's finger bones."""
    out = []
    for o in meshes:
        mw = o.matrix_world
        for v in o.data.vertices:
            for g in v.groups:
                nm = o.vertex_groups[g.group].name
                if nm in side_names and g.weight > 0.05:
                    out.append(mw @ v.co)
                    break
    return out


def joints_mixamo(bones, meshes):
    B = bones
    H = lambda n: Vector(B[n].head_local)
    T = lambda n: Vector(B[n].tail_local)
    j = {
        "pelvis": H("mixamorig:Hips"),
        "spineLow": H("mixamorig:Spine"),
        "spineMid": H("mixamorig:Spine1"),
        "chest": H("mixamorig:Spine2"),
        "neck": H("mixamorig:Neck"),
        "head": H("mixamorig:Head"),
        "head_top": T("mixamorig:Head"),
    }
    facing = Vector((1, 0, 0))  # feet point +X (probe-verified)
    sole_z = mesh_measurements(meshes, None, facing)
    fv = foot_verts(meshes, None)
    for s, S in (("L", "Left"), ("R", "Right")):
        j[f"sh{s}"] = H(f"mixamorig:{S}Arm")
        j[f"el{s}"] = H(f"mixamorig:{S}ForeArm")
        j[f"wr{s}"] = H(f"mixamorig:{S}Hand")
        tip = T(f"mixamorig:{S}HandMiddle3")
        d = (tip - j[f"wr{s}"]).normalized()
        half = (tip - j[f"wr{s}"]).length / 2.0
        j[f"ha{s}"] = j[f"wr{s}"] + d * half
        j[f"fi{s}"] = tip
        j[f"hip{s}"] = H(f"mixamorig:{S}UpLeg")
        j[f"kn{s}"] = H(f"mixamorig:{S}Leg")
        j[f"ank{s}"] = H(f"mixamorig:{S}Foot")
        j[f"ft{s}"] = Vector((j[f"ank{s}"].x, j[f"ank{s}"].y, sole_z))
        # toe tip: the foot vert farthest along the facing, on this side
        side_fv = [c for c in fv
                   if (c.y < 0) == (s == "L")]
        tip_v = max(side_fv, key=lambda c: c.dot(facing))
        j[f"to{s}"] = tip_v
    return j, facing


def joints_2k26(bones, meshes):
    B = bones
    H = lambda n: Vector(B[n].head_local)
    j = {
        "pelvis": H("J_Hips"),
        "spineLow": H("J_Spine1"),
        "spineMid": H("J_Spine2"),
        "chest": H("J_Chest"),
        "neck": H("J_Neck"),
        "head": H("J_Head"),
        "head_top": H("J_Head") + Vector((0, 0, 0.12)),
    }
    facing = Vector((0, -1, 0))  # eyes face -Y (probe-verified)
    sole_z = mesh_measurements(meshes, None, facing)
    fv = foot_verts(meshes, None)
    for s in ("L", "R"):
        j[f"sh{s}"] = H(f"J_Shoulder_{s}")
        j[f"clav{s}"] = j["chest"] + 0.59 * (j[f"sh{s}"] - j["chest"])
        j[f"el{s}"] = H(f"J_Elbow_{s}")
        j[f"wr{s}"] = H(f"J_Wrist_{s}")
        # fingertip: middle-finger verts farthest along the arm (+/-X)
        mid_names = {f"J_MiddleF{k}_{s}" for k in (0, 1, 2, 3)}
        mv = finger_verts(meshes, None, mid_names)
        sgn = 1.0 if s == "L" else -1.0
        tip = max(mv, key=lambda c: sgn * c.x)
        d = (tip - j[f"wr{s}"]).normalized()
        half = (tip - j[f"wr{s}"]).length / 2.0
        j[f"ha{s}"] = j[f"wr{s}"] + d * half
        j[f"fi{s}"] = tip
        j[f"hip{s}"] = H(f"J_Leg_{s}")
        j[f"kn{s}"] = H(f"J_Knee_{s}")
        j[f"ank{s}"] = H(f"J_Foot_{s}")
        j[f"ft{s}"] = Vector((j[f"ank{s}"].x, j[f"ank{s}"].y, sole_z))
        side_fv = [c for c in fv if (c.x > 0) == (s == "L")]
        tip_v = max(side_fv, key=lambda c: c.dot(facing))
        j[f"to{s}"] = tip_v
    return j, facing


def joints_gta(bones, meshes):
    B = bones
    H = lambda n: Vector(B[n].head_local)
    T = lambda n: Vector(B[n].tail_local)
    j = {
        "pelvis": H("SKEL_Pelvis"),
        "spineLow": H("SKEL_Spine0"),
        "spineMid": H("SKEL_Spine2"),
        "chest": H("SKEL_Spine3"),
        "neck": H("SKEL_Neck_1"),
        "head": H("SKEL_Head"),
        "head_top": H("SKEL_Head") + Vector((0, 0, 0.12)),
    }
    facing = Vector((0, -1, 0))  # eyes face -Y (probe-verified)
    sole_z = mesh_measurements(meshes, None, facing)
    fv = foot_verts(meshes, None)
    for s in ("L", "R"):
        j[f"sh{s}"] = H(f"SKEL_{s}_UpperArm")
        j[f"clav{s}"] = j["chest"] + 0.59 * (j[f"sh{s}"] - j["chest"])
        j[f"el{s}"] = H(f"SKEL_{s}_Forearm")
        j[f"wr{s}"] = H(f"SKEL_{s}_Hand")
        tip = T(f"SKEL_{s}_Finger22")
        d = (tip - j[f"wr{s}"]).normalized()
        half = (tip - j[f"wr{s}"]).length / 2.0
        j[f"ha{s}"] = j[f"wr{s}"] + d * half
        j[f"fi{s}"] = tip
        j[f"hip{s}"] = H(f"SKEL_{s}_Thigh")
        j[f"kn{s}"] = H(f"SKEL_{s}_Calf")
        j[f"ank{s}"] = H(f"SKEL_{s}_Foot")
        j[f"ft{s}"] = Vector((j[f"ank{s}"].x, j[f"ank{s}"].y, sole_z))
        side_fv = [c for c in fv if (c.x > 0) == (s == "L")]
        tip_v = max(side_fv, key=lambda c: c.dot(facing))
        j[f"to{s}"] = tip_v
    return j, facing


JOINT_FNS = {"mixamo": joints_mixamo, "2k26": joints_2k26,
             "gta": joints_gta}

# native bone spec: name -> (head joint, tail joint, parent bone or None)
# VPW2 has no clavicle: Shoulder = chest->shL. KoC2: Clavicle = chest->
# clavL (driven as the generic Shoulder), Shoulder = clavL->shL (undriven).


def bone_spec(kind):
    spec = [
        ("Hips", "pelvis", "spineLow", None),
        ("Spine", "spineLow", "spineMid", "Hips"),
        ("Spine1", "spineMid", "chest", "Spine"),
        ("Spine2", "chest", "neck", "Spine1"),
        ("Neck", "neck", "head", "Spine2"),
        ("Head", "head", "head_top", "Neck"),
    ]
    for s in ("L", "R"):
        if kind == "koc2":
            spec.append((f"Clavicle_{s}", "chest", f"clav{s}", "Spine2"))
            spec.append((f"Shoulder_{s}", f"clav{s}", f"sh{s}",
                         f"Clavicle_{s}"))
        else:
            spec.append((f"Shoulder_{s}", "chest", f"sh{s}", "Spine2"))
        spec += [
            (f"Arm_{s}", f"sh{s}", f"el{s}", f"Shoulder_{s}"),
            (f"ForeArm_{s}", f"el{s}", f"wr{s}", f"Arm_{s}"),
            (f"Hand_{s}", f"wr{s}", f"ha{s}", f"ForeArm_{s}"),
            (f"Finger_{s}", f"ha{s}", f"fi{s}", f"Hand_{s}"),
            (f"Hip_{s}", "pelvis", f"hip{s}", "Hips"),
            (f"UpLeg_{s}", f"hip{s}", f"kn{s}", f"Hip_{s}"),
            (f"Leg_{s}", f"kn{s}", f"ank{s}", f"UpLeg_{s}"),
            (f"Foot_{s}", f"ank{s}", f"ft{s}", f"Leg_{s}"),
            (f"Toe_{s}", f"ft{s}", f"to{s}", f"Foot_{s}"),
        ]
    return spec


def build_armature(name, kind, joints):
    data = bpy.data.armatures.new(name)
    arm = bpy.data.objects.new(name, data)
    bpy.context.scene.collection.objects.link(arm)
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="EDIT")
    ebones = {}
    for bname, hj, tj, parent in bone_spec(kind):
        eb = data.edit_bones.new(bname)
        eb.head = joints[hj]
        eb.tail = joints[tj]
        eb.use_connect = False
        ebones[bname] = eb
    for bname, hj, tj, parent in bone_spec(kind):
        if parent:
            ebones[bname].parent = ebones[parent]
    bpy.ops.object.mode_set(mode="OBJECT")
    return arm


def transfer_weights(meshes, src_kind, log):
    """Bone-map weight transfer (sum + renormalize). Returns stats."""
    exact, pattern = MAPS[src_kind]
    stats = {"verts": 0, "orphans": 0, "unmapped": {}}
    for o in meshes:
        # which source groups exist on this mesh (with any weight)?
        present = {}
        for v in o.data.vertices:
            for g in v.groups:
                if g.weight > 0:
                    present.setdefault(o.vertex_groups[g.group].name,
                                       0)
                    present[o.vertex_groups[g.group].name] += 1
        # resolve every present bone or FAIL
        resolved = {}
        for src in present:
            if src in exact:
                resolved[src] = exact[src]
            elif src in DROP:
                resolved[src] = None
            else:
                m = pattern(src)
                if m is not None:
                    resolved[src] = m
                else:
                    stats["unmapped"][src] = present[src]
        if stats["unmapped"]:
            raise SystemExit(
                f"UNMAPPED weighted bones on {o.name}: "
                f"{stats['unmapped']} — add them to the map, do not "
                f"silently drop")
        force = None
        for prefix, bone in FORCE.items():
            if o.name.startswith(prefix):
                force = bone
                break
        # build the new weights per vertex
        new_groups = {}  # native bone -> {vert_index: weight}
        n_orphan = 0
        for v in o.data.vertices:
            if force is not None:
                new_groups.setdefault(force, {})[v.index] = 1.0
                continue
            acc = {}
            for g in v.groups:
                if g.weight <= 0:
                    continue
                tgt = resolved[o.vertex_groups[g.group].name]
                if tgt is None:
                    continue
                acc[tgt] = acc.get(tgt, 0.0) + g.weight
            if not acc:
                acc = {ORPHAN_BONE: 1.0}
                n_orphan += 1
            tot = sum(acc.values())
            for tgt, w in acc.items():
                new_groups.setdefault(tgt, {})[v.index] = w / tot
        # replace the vertex groups
        for vg in list(o.vertex_groups):
            o.vertex_groups.remove(vg)
        for tgt, vd in new_groups.items():
            vg = o.vertex_groups.new(name=tgt)
            for idx, w in vd.items():
                vg.add([idx], w, "REPLACE")
        stats["verts"] += len(o.data.vertices)
        stats["orphans"] += n_orphan
        log.append(f"  {o.name}: {len(o.data.vertices)} verts, "
                   f"{len(new_groups)} native groups, "
                   f"{n_orphan} orphans->{ORPHAN_BONE}"
                   + (f", FORCED->{force}" if force else ""))
    return stats


def build_one(tag, src_glb, kind, src_kind):
    print(f"=== BUILD {tag} ({src_kind} -> {kind}) from {src_glb}",
          flush=True)
    bpy.ops.wm.read_factory_settings(use_empty=True)
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=src_glb)
    new = [o for o in bpy.data.objects if o not in before]
    arms = [o for o in new if o.type == "ARMATURE"]
    old_arm = arms[0]
    meshes = [o for o in new if o.type == "MESH"
              and any(m.type == "ARMATURE" for m in o.modifiers)]
    for o in list(new):
        if o.type == "MESH" and o not in meshes:
            bpy.data.objects.remove(o, do_unlink=True)
    joints, facing = JOINT_FNS[src_kind](old_arm.data.bones, meshes)
    # sanity: every bone has nonzero length
    for bname, hj, tj, _par in bone_spec(kind):
        L = (joints[tj] - joints[hj]).length
        assert L > 0.01, f"native bone {bname} too short ({L:.4f})"
    # build the native armature (same world transform as the old one)
    arm = build_armature(f"NATIVE_{kind}_{tag}", kind, joints)
    arm.matrix_world = old_arm.matrix_world
    # transfer the weights, then re-point the modifiers + parents
    log = []
    stats = transfer_weights(meshes, src_kind, log)
    for line in log:
        print(line, flush=True)
    for o in meshes:
        for m in o.modifiers:
            if m.type == "ARMATURE":
                m.object = arm
        if o.parent == old_arm:
            o.parent = arm
            o.matrix_parent_inverse = Matrix.Identity(4)
    bpy.data.objects.remove(old_arm, do_unlink=True)
    # drop any other non-mesh objects (cameras/lights from the import)
    for o in list(bpy.data.objects):
        if o.type not in ("MESH", "ARMATURE"):
            bpy.data.objects.remove(o, do_unlink=True)
    # record the joints + segment lengths
    jl = {k: [round(v, 4) for v in j] for k, j in joints.items()}
    segs = {}
    for a, b in (("pelvis", "spineLow"), ("spineLow", "spineMid"),
                 ("spineMid", "chest"), ("chest", "neck"),
                 ("neck", "head"),
                 ("hipL", "knL"), ("hipR", "knR"),
                 ("knL", "ankL"), ("knR", "ankR"),
                 ("ankL", "ftL"), ("ankR", "ftR"),
                 ("ftL", "toL"), ("ftR", "toR"),
                 ("shL", "elL"), ("shR", "elR"),
                 ("elL", "wrL"), ("elR", "wrR"),
                 ("wrL", "haL"), ("wrR", "haR"),
                 ("haL", "fiL"), ("haR", "fiR")):
        segs[f"{a}->{b}"] = round((joints[b] - joints[a]).length, 4)
    segs["hip_halfwidth"] = round(
        abs(joints["hipL"].y - joints["hipR"].y) / 2
        if src_kind == "mixamo"
        else abs(joints["hipL"].x - joints["hipR"].x) / 2, 4)
    segs["sh_halfwidth"] = round(
        abs(joints["shL"].y - joints["shR"].y) / 2
        if src_kind == "mixamo"
        else abs(joints["shL"].x - joints["shR"].x) / 2, 4)
    with open(os.path.join(EV_DIR, f"joints_{tag}.json"), "w") as f:
        json.dump({"tag": tag, "kind": kind, "src_kind": src_kind,
                   "facing": [round(v, 3) for v in facing],
                   "joints": jl, "segments": segs}, f, indent=1)
    print(f"  segments: {segs}", flush=True)
    dst = os.path.join(RIGS_DIR, f"{tag}_{kind}.glb")
    bpy.ops.export_scene.gltf(filepath=dst, export_format="GLB")
    print(f"  exported {dst} ({os.path.getsize(dst)} bytes), "
          f"{stats['verts']} verts, {stats['orphans']} orphans",
          flush=True)
    return dst


def main():
    for tag, (src_glb, kind, src_kind) in MODELS.items():
        build_one(tag, src_glb, kind, src_kind)
    print("BUILD DONE")


main()
