#!/usr/bin/env python3
"""Head zooms only (760x960, 64 samples, front + 3/4). Resumable: views
whose PNG already exists are skipped, so a SIGTERM'd run can just be
relaunched. Split out of render_all_v5.py because the zooms are slow
under CPU contention and the 4-view batch outruns the background-exec
SIGTERM window.

Usage: blender -b --python render_zooms.py -- [glb] [out_dir] [front|threeq]
"""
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
ONLY = None
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
if len(_argv) > 0:
    GLB = _argv[0]
if len(_argv) > 1:
    OUT = _argv[1]
if len(_argv) > 2:
    ONLY = _argv[2]
os.makedirs(OUT, exist_ok=True)

front_png = os.path.join(OUT, "era_head_zoom_front.png")
threeq_png = os.path.join(OUT, "era_head_zoom_threeq.png")
want_front = ONLY in (None, "front") and not (
    os.path.exists(front_png) and os.path.getsize(front_png) > 0)
want_threeq = ONLY in (None, "threeq") and not (
    os.path.exists(threeq_png) and os.path.getsize(threeq_png) > 0)
if not want_front and not want_threeq:
    print("ZOOMS: both exist, nothing to do", flush=True)
    sys.exit(0)

rp.clear_scene()
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
rp.pose_model()
bpy.context.view_layer.update()
head = [o for o in meshes if o.name.startswith(HEAD_PREFIXES)]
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
print(f"head bounds size {tuple(round(v, 3) for v in hsize)}", flush=True)
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location -= hcenter
rp.add_lights()
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = int(os.environ.get("BANNON_ZOOM_SAMPLES", "64"))
scene.cycles.use_denoising = False
scene.render.resolution_x = 760
scene.render.resolution_y = 960
scene.render.image_settings.file_format = "PNG"
if want_front:
    rp.add_camera(hsize, Vector((0.0, -1.0, 0.15)), "CamHeadFront")
    scene.render.filepath = front_png
    bpy.ops.render.render(write_still=True)
    print("rendered head zoom front", flush=True)
if want_threeq:
    rp.add_camera(hsize, Vector((0.45, -1.0, 0.22)), "CamHeadThreeQ")
    scene.render.filepath = threeq_png
    bpy.ops.render.render(write_still=True)
    print("rendered head zoom 3/4", flush=True)
print("ZOOMS DONE", flush=True)
