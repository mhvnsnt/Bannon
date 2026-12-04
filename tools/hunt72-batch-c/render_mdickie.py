"""One-off front render for MDICKIE_LEGEND.

The WR3D model is authored at 665.79 units tall, so render_fixed.py's
AABB framing puts the camera ~1022 units out — beyond Blender's default
far clip (1000) — and the frame comes out empty. This script scales the
imported model to its 1.80 m in-game target height first (exactly what
the engine's bind hook does at load), then renders with the same scene
as render_fixed.py (Cycles CPU, 32 samples, 768x1024, 3/4 front view).

Usage: blender -b --python render_mdickie.py -- <glb> <out.png>
"""
import math
import os
import sys

import bpy
from mathutils import Vector

_argv = sys.argv[sys.argv.index("--") + 1:]
GLB = _argv[0]
OUT = _argv[1]
SCALE = 1.80 / 665.794  # target / measured, as the bind hook computes it

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
assert meshes, "NO MESHES after import"
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.scale = (SCALE, SCALE, SCALE)
bpy.context.view_layer.update()
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]
ys = [c.y for c in corners]
zs = [c.z for c in corners]
center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                 (min(zs) + max(zs)) / 2))
size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location -= center


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


cam_data = bpy.data.cameras.new("Camera")
cam_data.lens = 50
cam_data.sensor_fit = "VERTICAL"
cam = bpy.data.objects.new("Camera", cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
fov_v = cam_data.angle
aspect = 768 / 1024
fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
dist = max((size.z / 2 * 1.12) / math.tan(fov_v / 2),
           (max(size.x, size.y) / 2 * 1.12) / math.tan(fov_h / 2))
direction = Vector((0.45, -1.0, 0.22)).normalized()
cam.location = direction * dist
look_at(cam, Vector((0, 0, 0)))
world = bpy.data.worlds["World"]
world.use_nodes = True
bg = world.node_tree.nodes["Background"]
bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
bg.inputs["Strength"].default_value = 1.0
sun_data = bpy.data.lights.new("Key", "SUN")
sun_data.energy = 3.0
sun = bpy.data.objects.new("Key", sun_data)
bpy.context.scene.collection.objects.link(sun)
sun.rotation_euler = (math.radians(50), 0, math.radians(30))
fill_data = bpy.data.lights.new("Fill", "SUN")
fill_data.energy = 1.0
fill = bpy.data.objects.new("Fill", fill_data)
bpy.context.scene.collection.objects.link(fill)
fill.rotation_euler = (math.radians(70), 0, math.radians(-120))
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 32
scene.cycles.use_denoising = True
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = "PNG"
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print(f"rendered MDICKIE_LEGEND -> {OUT}", flush=True)
