#!/usr/bin/env python3
"""render_bind.py — single front render in BIND pose (no idle pose applied).

Diagnostic: distinguishes bind-geometry defects from skinning/pose defects.
Usage: blender -b --python render_bind.py -- <glb> <out.jpg>
"""
import os, sys
import bpy
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import render_gap as rg

glb, out = sys.argv[sys.argv.index("--") + 1:][:2]
rg.clear_scene()
bpy.ops.import_scene.gltf(filepath=glb)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
print(f"meshes: {len(meshes)}", flush=True)
arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
print(f"armature: {arm.name if arm else None}, "
      f"bones: {len(arm.data.bones) if arm else 0}", flush=True)
# NO pose_model() call — bind pose render.
size = rg.setup_scene(meshes)
rg.add_lights()
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 16
scene.cycles.use_denoising = False
scene.render.resolution_x = 640
scene.render.resolution_y = 854
scene.render.image_settings.file_format = "JPEG"
scene.render.image_settings.quality = 85
rg.add_camera(size, Vector((0.0, -1.0, 0.15)), "CamFront")
scene.render.filepath = out
bpy.ops.render.render(write_still=True)
print(f"rendered bind {out}", flush=True)
