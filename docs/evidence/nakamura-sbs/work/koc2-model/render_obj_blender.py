#!/usr/bin/env python3
"""Render a KoC2 .mdl OBJ in Blender (headless) for eye-verification.
Usage: blender -b --python render_obj_blender.py -- <obj> <out_png> [front|side|back|34]
"""
import bpy
import math
import sys
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
obj_path, out_png = argv[0], argv[1]
view = argv[2] if len(argv) > 2 else "front"

# clean scene
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete()

bpy.ops.wm.obj_import(filepath=obj_path)

# join all imported meshes into one object for easy framing
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
for o in meshes:
    o.select_set(True)
bpy.context.view_layer.objects.active = meshes[0]
bpy.ops.object.join()
obj = bpy.context.active_object

# smooth shading (the .mdl carries real vertex normals)
for poly in obj.data.polygons:
    poly.use_smooth = True

# material: flat light gray, visible normals via shading
mat = bpy.data.materials.new("koc2mat")
mat.use_nodes = True
bsdf = mat.node_tree.nodes["Principled BSDF"]
bsdf.inputs["Base Color"].default_value = (0.75, 0.72, 0.68, 1.0)
bsdf.inputs["Roughness"].default_value = 0.85
obj.data.materials.append(mat)

# OBJ is already Y-up (koc2_mdl_parse rotates KoC2 coords); the importer
# maps it to Blender Z-up, upright. No rotation needed here.

# bounding box -> frame camera
import mathutils
corners = [obj.matrix_world @ Vector(c) for c in obj.bound_box]
xs = [c.x for c in corners]
ys = [c.y for c in corners]
zs = [c.z for c in corners]
cx, cy, cz = (sum(xs) / len(xs), sum(ys) / len(ys), sum(zs) / len(zs))
size = max(max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs))
print(f"bbox center=({cx:.2f},{cy:.2f},{cz:.2f}) size={size:.2f}")
print(f"x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] "
      f"z[{min(zs):.2f},{max(zs):.2f}]")

# lights
sun = bpy.data.lights.new("sun", "SUN")
sun.energy = 3.0
sun_obj = bpy.data.objects.new("sun", sun)
bpy.context.scene.collection.objects.link(sun_obj)
sun_obj.rotation_euler = (math.radians(45), math.radians(20), math.radians(30))
world = bpy.data.worlds["World"]
world.use_nodes = True
world.node_tree.nodes["Background"].inputs[0].default_value = (0.05, 0.05, 0.06, 1)
world.node_tree.nodes["Background"].inputs[1].default_value = 1.0

# camera
cam_data = bpy.data.cameras.new("cam")
cam_data.lens = 50
cam = bpy.data.objects.new("cam", cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
dist = size * 1.7
if view == "front":
    cam.location = (cx, cy - dist, cz)
elif view == "side":
    cam.location = (cx + dist, cy, cz)
elif view == "back":
    cam.location = (cx, cy + dist, cz)
else:  # 3/4
    cam.location = (cx + dist * 0.7, cy - dist * 0.7, cz + dist * 0.25)
# point at center, up = +Z (up=Y is degenerate looking along Y)
d = Vector((cx, cy, cz)) - cam.location
cam.rotation_euler = d.to_track_quat("-Z", "Z").to_euler()

scene = bpy.context.scene
scene.render.engine = "BLENDER_EEVEE"
scene.render.resolution_x = 960
scene.render.resolution_y = 960
scene.render.filepath = out_png
scene.render.image_settings.file_format = "PNG"
bpy.ops.render.render(write_still=True)
print("WROTE", out_png)
