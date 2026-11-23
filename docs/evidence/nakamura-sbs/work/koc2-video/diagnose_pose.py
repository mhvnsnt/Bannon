#!/usr/bin/env python3
"""Diagnose the Nakamura driver math (no rendering): bake Golden Left frame
42 (punch key 41) and print posed bone directions in armature + world space
vs the clip's expected directions. Run with the workspace Blender."""
import importlib.util
import json
import math
import sys

spec = importlib.util.spec_from_file_location(
    "drv", "/home/hatch/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py")
drv = importlib.util.module_from_spec(spec)
spec.loader.exec_module(drv)

import bpy
from mathutils import Matrix, Vector

bpy.ops.wm.read_factory_settings(use_empty=True)
arm = drv.import_glb("/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb", "Attacker")
rig = drv.Rig(arm)
print(f"RIG kind={rig.kind} fwd={tuple(rig.fwd)} left={tuple(rig.left)}")
rot_z = math.radians(90)
arm.rotation_euler = (0, 0, rot_z)
Rz = Matrix.Rotation(rot_z, 3, "Z")
print(f"WORLD fwd={tuple((Rz @ rig.fwd).normalized())} left={tuple((Rz @ rig.left).normalized())}")

clip = drv.load_clip("/home/hatch/workspace/nakamura-side-by-side/work/koc2-video/test/golden_left.json")
d = drv.Driver(arm, rig, clip, (0, 0, 0))
print(f"hips_z_is_facing={d.hips_z_is_facing}")

key = clip["keys"][41]  # punch frame
joints = {j: rig.convert(v) for j, v in key["pose"].items()}
M = d.pose_frame(joints)
# grounding, same as bake()
foot_y = min(key["pose"]["ftL"][1], key["pose"]["ftR"][1])
dz = foot_y - d.ankle_z(M)
print(f"foot_y={foot_y:.3f} ankle_z={d.ankle_z(M):.3f} dz={dz:.3f}")
for name in M:
    M[name].translation.z += dz

def bone_dir_world(name):
    m = M[name]
    head_w = Rz @ m.translation
    tail_w = Rz @ (m @ Vector((0, d.length[name], 0)))
    return head_w, (tail_w - head_w).normalized()

print("posed bone directions (WORLD space; +X=fwd, +Z=up, +Y=cam side):")
for canon in ["Hips", "Spine", "Spine2", "Neck", "Head",
              "LeftShoulder", "LeftArm", "LeftForeArm",
              "RightShoulder", "RightArm", "RightForeArm",
              "LeftUpLeg", "LeftLeg", "RightUpLeg", "RightLeg"]:
    name = rig.bone(canon)
    h, dd = bone_dir_world(name)
    print(f"  {canon:14s} {name:16s} head=({h.x:+.2f},{h.y:+.2f},{h.z:+.2f}) dir=({dd.x:+.2f},{dd.y:+.2f},{dd.z:+.2f})")
print("clip segment directions (WORLD space, for comparison):")
segs = {"LeftArm(shL->elL)": ("shL", "elL"), "LeftForeArm(elL->haL)": ("elL", "haL"),
        "LeftUpLeg(hipL->knL)": ("hipL", "knL"), "LeftLeg(knL->ftL)": ("knL", "ftL"),
        "Spine(spineLow->spineMid)": ("spineLow", "spineMid")}
for nm, (a, b) in segs.items():
    dd = (Rz @ (joints[b] - joints[a])).normalized()
    print(f"  {nm:28s} dir=({dd.x:+.2f},{dd.y:+.2f},{dd.z:+.2f})")
# pelvis rest orientation detail
print("pelvis rest: dir=", tuple(round(v, 2) for v in d.rest_dir[rig.bone("Hips")]),
      " hips_z_is_facing=", d.hips_z_is_facing)
