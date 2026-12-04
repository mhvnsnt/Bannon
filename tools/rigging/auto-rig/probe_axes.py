#!/usr/bin/env python3
"""Probe which Blender pose-bone local axis flexes each 2K26 joint.

Blender re-orients glTF bones (Y along the bone), so the glTF-space
flexion axis (local Y negative, per pose_test.py) is NOT the Blender
axis — this script finds the Blender axis empirically, with no render:
import the GLB, rotate each joint about each local axis +/-90 deg, and
print the probe joint's world delta. Blender world: character faces
-Y (forward), down is -Z.

  elbow flex  = wrist moves -Y (forward) and -Z (down)
  knee flex   = ankle moves +Y (backward) and +Z (up)
  shoulder fwd raise = wrist moves -Y (forward) and +Z (up)

Usage: blender -b --python probe_axes.py -- <glb>
"""
import math, sys
import bpy
from mathutils import Vector

glb = sys.argv[sys.argv.index("--") + 1]
bpy.ops.import_scene.gltf(filepath=glb)
arm = next(o for o in bpy.context.scene.objects if o.type == "ARMATURE")
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode="POSE")


def probe_world(name):
    pb = arm.pose.bones[name]
    return arm.matrix_world @ pb.head


TESTS = [
    ("J_Elbow_L", "J_Wrist_L", "elbow flex: want -Y,-Z"),
    ("J_Knee_L", "J_Foot_L", "knee flex: want +Y,+Z"),
    ("J_Shoulder_L", "J_Wrist_L", "shoulder raise: want -Y,+Z"),
    ("J_Spine1", "J_Head", "spine bend: want sideways"),
]
for joint, probe_name, want in TESTS:
    p0 = probe_world(probe_name)
    print(f"-- {joint} (probe {probe_name} rest "
          f"{[round(v, 3) for v in p0]}, {want})")
    pb = arm.pose.bones[joint]
    pb.rotation_mode = "XYZ"
    for axis in ("x", "y", "z"):
        for sign in (+1, -1):
            pb.rotation_euler = (0, 0, 0)
            setattr(pb.rotation_euler, axis, sign * math.pi / 2)
            bpy.context.view_layer.update()
            p1 = probe_world(probe_name)
            d = p1 - p0
            print(f"   {axis.upper()} {sign:+d}*90: delta "
                  f"[{d.x:+.3f} {d.y:+.3f} {d.z:+.3f}] |d|={d.length:.3f}")
    pb.rotation_euler = (0, 0, 0)
print("PROBE DONE")
