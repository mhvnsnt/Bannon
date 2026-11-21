"""Head close-up render for eye verification (Cycles CPU, 32 samples).

Usage: blender -b --python closeup_head.py -- <glb> <out.png>
Frames the head (y ~1.58-1.95) from the front.
"""
import math
import os
import sys

import bpy
from mathutils import Vector

_argv = sys.argv[sys.argv.index("--") + 1:]
GLB = _argv[0]
OUT = _argv[1]

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)

# Camera: front of the head, ~0.55m away, looking at (0, 1.78, 0.05)
cam_data = bpy.data.cameras.new("Camera")
cam_data.lens = 50
cam = bpy.data.objects.new("Camera", cam_data)
bpy.context.collection.objects.link(cam)
cam.location = Vector((0.12, -0.62, 1.78))
target = Vector((0, -0.05, 1.78))
direction = target - cam.location
cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
bpy.context.scene.camera = cam

# Key light (front-top-right) + fill (front-left)
sun = bpy.data.lights.new("Sun", "SUN")
sun.energy = 3.0
sun_obj = bpy.data.objects.new("Sun", sun)
bpy.context.collection.objects.link(sun_obj)
sun_obj.rotation_euler = (math.radians(30), math.radians(10), math.radians(20))
fill = bpy.data.lights.new("Fill", "SUN")
fill.energy = 1.0
fill_obj = bpy.data.objects.new("Fill", fill)
bpy.context.collection.objects.link(fill_obj)
fill_obj.location = Vector((-0.5, -0.8, 1.9))
fill_obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()

scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.samples = 32
scene.cycles.device = "CPU"
scene.render.resolution_x = 768
scene.render.resolution_y = 768
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print(f"closeup rendered -> {OUT}", flush=True)
