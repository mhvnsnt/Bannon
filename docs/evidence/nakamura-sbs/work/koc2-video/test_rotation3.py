#!/usr/bin/env python3
"""Isolate the matrix_world problem: does a fresh primitive update its
matrix_world after setting rotation_euler? Compare with the imported
armature. Also check view-layer membership."""
import importlib.util
import math

spec = importlib.util.spec_from_file_location(
    "drv", "/home/hatch/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py")
drv = importlib.util.module_from_spec(spec)
spec.loader.exec_module(drv)

import bpy

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.mesh.primitive_cube_add(size=1, location=(0, 0, 0))
cube = bpy.context.active_object
print("cube in scene objects:", cube.name in bpy.context.scene.objects)
print("cube in view_layer objects:", cube.name in bpy.context.view_layer.objects)
cube.rotation_euler = (0, 0, math.radians(90))
bpy.context.view_layer.update()
print("cube matrix_world after rotate+update:")
print(cube.matrix_world)

arm = drv.import_glb("/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb", "Attacker")
print("arm in scene objects:", arm.name in bpy.context.scene.objects)
print("arm in view_layer objects:", arm.name in bpy.context.view_layer.objects)
print("arm hide_viewport:", arm.hide_viewport, "hide_render:", arm.hide_render)
print("arm rotation_mode:", arm.rotation_mode)
print("arm scale:", tuple(arm.scale), "location:", tuple(arm.location))
arm.rotation_euler = (0, 0, math.radians(90))
bpy.context.view_layer.update()
print("arm matrix_world after rotate+update:")
print(arm.matrix_world)
# try frame_set (forces full depsgraph eval)
bpy.context.scene.frame_set(1)
print("arm matrix_world after frame_set(1):")
print(arm.matrix_world)
print("cube matrix_world after frame_set(1):")
print(cube.matrix_world)
