#!/usr/bin/env python3
"""Direct test: does the +90deg Z object rotation actually turn the
Nakamura mesh? Import the GLB, rotate, print nose/pelvis world positions
and the mesh bounding box, render one bind-pose frame."""
import importlib.util
import math

spec = importlib.util.spec_from_file_location(
    "drv", "/home/hatch/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py")
drv = importlib.util.module_from_spec(spec)
spec.loader.exec_module(drv)

import bpy
from mathutils import Vector

bpy.ops.wm.read_factory_settings(use_empty=True)
arm = drv.import_glb("/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb", "Attacker")
print("arm parent:", arm.parent.name if arm.parent else None)
print("arm rotation before:", tuple(round(v, 3) for v in arm.rotation_euler))
arm.rotation_euler = (0, 0, math.radians(90))
bpy.context.view_layer.update()
print("arm rotation after:", tuple(round(v, 3) for v in arm.rotation_euler))
print("matrix_world:\n", arm.matrix_world)

def world(bone_name):
    b = arm.data.bones[bone_name]
    return arm.matrix_world @ Vector(b.head_local)

for nm in ("j1_pelvis", "j39_head", "j3_shoulder_L", "j7_shoulder_R"):
    print(f"{nm} world head:", tuple(round(v, 2) for v in world(nm)))
# nose: find the face-detail bone nearest the face front
for nm in ("j40_nose", "j41_nose_tip", "j42_nose_bridge"):
    if nm in arm.data.bones:
        print(f"{nm} world head:", tuple(round(v, 2) for v in world(nm)))
# mesh world bbox
for o in bpy.data.objects:
    if o.type == "MESH" and o.parent == arm:
        print("mesh parented to arm:", o.name)
        mw = o.matrix_world
        xs = [ (mw @ Vector(c)).x for c in o.bound_box ]
        ys = [ (mw @ Vector(c)).y for c in o.bound_box ]
        zs = [ (mw @ Vector(c)).z for c in o.bound_box ]
        print(f"mesh world bbox x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] z[{min(zs):.2f},{max(zs):.2f}]")
    elif o.type == "MESH":
        print("mesh NOT parented to arm:", o.name, "parent:", o.parent.name if o.parent else None)
