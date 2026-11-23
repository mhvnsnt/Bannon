#!/usr/bin/env python3
"""Probe why the +90deg object rotation does not reach matrix_world:
check animation data / actions on the imported armature, and the
evaluated depsgraph matrix."""
import importlib.util
import math

spec = importlib.util.spec_from_file_location(
    "drv", "/home/hatch/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py")
drv = importlib.util.module_from_spec(spec)
spec.loader.exec_module(drv)

import bpy

bpy.ops.wm.read_factory_settings(use_empty=True)
arm = drv.import_glb("/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb", "Attacker")
print("animation_data:", arm.animation_data)
if arm.animation_data and arm.animation_data.action:
    act = arm.animation_data.action
    print("action:", act.name)
    for fc in act.fcurves:
        print("  fcurve:", fc.data_path, "index", fc.array_index,
              "keys", len(fc.keyframe_points))
print("actions in file:", [a.name for a in bpy.data.actions])
arm.rotation_euler = (0, 0, math.radians(90))
print("rotation_euler set to:", tuple(round(v, 3) for v in arm.rotation_euler))
bpy.context.view_layer.update()
print("matrix_world after view_layer.update:")
print(arm.matrix_world)
dg = bpy.context.evaluated_depsgraph_get()
arm_eval = arm.evaluated_get(dg)
print("evaluated matrix_world:")
print(arm_eval.matrix_world)
print("evaluated rotation_euler:", tuple(round(v, 3) for v in arm_eval.rotation_euler))
# try forcing via matrix_basis / update_tag
arm.update_tag()
bpy.context.view_layer.update()
print("matrix_world after update_tag + view_layer.update:")
print(arm.matrix_world)
