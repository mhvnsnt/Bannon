#!/usr/bin/env python3
"""diag_stray.py — find STRAY weights on Viper's (and Bannon's) hands:
verts near the hand at rest that carry weight on bones other than
Hand/Finger/ForeArm (e.g. Spine/Hips/Arm) — these stay at rest when
the arm bends and stretch into the wires seen in pose2. Also checks
the SOURCE Viper GLB (same verts, Mixamo bone names) to confirm the
defect is pre-existing in the source model, not from the transfer.
Usage: blender -b --python diag_stray.py -- --out <part-b dir>
"""
import argparse
import os
import sys

import bpy
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")
WS = "/home/hatch/workspace"


def check(path, tag, hand_bones, allowed):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    meshes = [o for o in bpy.data.objects
              if o.type == "MESH"
              and any(m.type == "ARMATURE" for m in o.modifiers)]
    wrist = Vector(arm.data.bones[hand_bones[0]].head_local)
    tip = Vector(arm.data.bones[hand_bones[1]].tail_local)
    print(f"STRAY {tag}: wrist {tuple(round(c,2) for c in wrist)} "
          f"fingertip {tuple(round(c,2) for c in tip)}", flush=True)
    n_stray = 0
    for o in meshes:
        for v in o.data.vertices:
            near_hand = (min((v.co - wrist).length,
                             (v.co - tip).length) < 0.15)
            if not near_hand:
                continue
            bad = [(o.vertex_groups[g.group].name, round(g.weight, 3))
                   for g in v.groups
                   if o.vertex_groups[g.group].name not in allowed
                   and g.weight > 0.05]
            if bad:
                n_stray += 1
                if n_stray <= 20:
                    print(f"  idx={v.index} co="
                          f"{tuple(round(c,3) for c in v.co)} "
                          f"stray={bad}", flush=True)
    print(f"STRAY {tag}: {n_stray} hand verts with stray weights",
          flush=True)


def main():
    check(os.path.join(RIGS, "viper_vpw2.glb"), "viper NATIVE",
          ("Hand_L", "Finger_L"),
          {"Hand_L", "Finger_L", "ForeArm_L", "Hand_R", "Finger_R",
           "ForeArm_R"})
    check(os.path.join(RIGS, "bannon_vpw2.glb"), "bannon NATIVE",
          ("Hand_L", "Finger_L"),
          {"Hand_L", "Finger_L", "ForeArm_L", "Hand_R", "Finger_R",
           "ForeArm_R"})
    check(f"{WS}/bannon-wave3e/assets/models/VIPER.glb", "viper SOURCE",
          ("mixamorig:LeftHand", "mixamorig:LeftHandMiddle3"),
          {f"mixamorig:LeftHand{f}{s}" for f in
           ("Thumb", "Index", "Middle", "Ring", "Pinky") for s in (1, 2, 3)}
          | {"mixamorig:LeftHand", "mixamorig:LeftForeArm",
             "mixamorig:RightHand", "mixamorig:RightForeArm",
             "bone_10", "bone_11", "bone_12",
             "bone_17", "bone_18", "bone_19"})
    print("STRAY DONE")


main()
