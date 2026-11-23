#!/usr/bin/env python3
"""Verify the rotation_mode fix: after setting rotation_mode='XYZ' then
rotation_euler, matrix_world must be the +90deg Z rotation and the nose
must point at world +X."""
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
arm.rotation_mode = "XYZ"
arm.rotation_euler = (0, 0, math.radians(90))
bpy.context.view_layer.update()
print("matrix_world:")
print(arm.matrix_world)
for nm in ("j1_pelvis", "j3_shoulder_L", "j7_shoulder_R"):
    b = arm.data.bones[nm]
    w = arm.matrix_world @ Vector(b.head_local)
    print(f"{nm} world head:", tuple(round(v, 2) for v in w))
# nose direction: face-detail bone positions (armature -Y is the front)
nose = arm.data.bones.get("j40_nose")
if nose:
    w = arm.matrix_world @ Vector(nose.head_local)
    print("j40_nose world head:", tuple(round(v, 2) for v in w))
for o in bpy.data.objects:
    if o.type == "MESH" and o.parent == arm:
        mw = o.matrix_world
        xs = [(mw @ Vector(c)).x for c in o.bound_box]
        ys = [(mw @ Vector(c)).y for c in o.bound_box]
        print(f"mesh world bbox x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}]")
