#!/usr/bin/env python3
"""One Blender session: full-body idle front + 3/4 (768x1024) AND head
zooms front + 3/4 (760x960) for the v5 era build. Reuses render_posed.py
(the fixed idle pipeline — real 2K26 Entrance 8407 frame 1355).

Usage: blender -b --python render_all_v5.py -- [glb] [out_dir]
"""
import math
import os
import sys

import bpy
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import render_posed as rp

HEAD_PREFIXES = ("M_Head", "M_Hair", "M_H_Other")

GLB = os.path.join(HERE, "glbs", "raja_ascendant_era_koc2.glb")
OUT = os.path.join(HERE, "renders")
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
if len(_argv) > 0:
    GLB = _argv[0]
if len(_argv) > 1:
    OUT = _argv[1]
os.makedirs(OUT, exist_ok=True)
NAME = os.path.splitext(os.path.basename(GLB))[0]

rp.clear_scene()
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
print(f"{NAME}: {len(meshes)} meshes after import", flush=True)
rp.pose_model()
size = rp.setup_scene(meshes)
rp.add_lights()
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 64
scene.cycles.use_denoising = False
scene.render.image_settings.file_format = "PNG"

# full body
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
rp.add_camera(size, Vector((0.0, -1.0, 0.15)), "CamFront")
scene.render.filepath = os.path.join(OUT, NAME + "_idle_front.png")
bpy.ops.render.render(write_still=True)
print(f"rendered {NAME} idle front", flush=True)
rp.add_camera(size, Vector((0.45, -1.0, 0.22)), "CamThreeQ")
scene.render.filepath = os.path.join(OUT, NAME + "_idle_threeq.png")
bpy.ops.render.render(write_still=True)
print(f"rendered {NAME} idle 3/4", flush=True)

# head zooms: re-center on the head bounds, tight cameras
bpy.context.view_layer.update()
head = [o for o in meshes
        if o.name.startswith(HEAD_PREFIXES)]
corners = []
for o in head:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]
ys = [c.y for c in corners]
zs = [c.z for c in corners]
hcenter = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                  (min(zs) + max(zs)) / 2))
hsize = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
print(f"head bounds size {tuple(round(v, 3) for v in hsize)} "
      f"center {tuple(round(v, 3) for v in hcenter)}", flush=True)
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location -= hcenter
scene.render.resolution_x = 760
scene.render.resolution_y = 960
rp.add_camera(hsize, Vector((0.0, -1.0, 0.15)), "CamHeadFront")
scene.render.filepath = os.path.join(OUT, "era_head_zoom_front.png")
bpy.ops.render.render(write_still=True)
print("rendered head zoom front", flush=True)
rp.add_camera(hsize, Vector((0.45, -1.0, 0.22)), "CamHeadThreeQ")
scene.render.filepath = os.path.join(OUT, "era_head_zoom_threeq.png")
bpy.ops.render.render(write_still=True)
print("rendered head zoom 3/4", flush=True)
print("RENDER ALL DONE", flush=True)
