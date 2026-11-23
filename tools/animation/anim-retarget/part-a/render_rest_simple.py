#!/usr/bin/env python3
"""render_rest_simple.py — rest renders (front + side) for any GLB,
rigged or not. Same scene setup as render_check.py.

Usage: blender -b --python render_rest_simple.py -- <glb> <out_prefix>
"""
import bpy
import sys
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
SRC, PREFIX = argv[0], argv[1]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)

sc = bpy.context.scene
sc.render.engine = "BLENDER_WORKBENCH"
sc.display.shading.light = "STUDIO"
sc.display.shading.color_type = "TEXTURE"
sc.render.resolution_x = 960
sc.render.resolution_y = 540
sc.render.image_settings.file_format = "JPEG"
sc.render.image_settings.quality = 90
sc.world = bpy.data.worlds.new("w")
sc.world.color = (0.10, 0.10, 0.12)
bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
plane = bpy.context.active_object
plane.name = "Mat"
mat = bpy.data.materials.new("Mat")
mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
plane.data.materials.append(mat)

cam_data = bpy.data.cameras.new("cam")
cam_data.lens = 35.0
cam = bpy.data.objects.new("cam", cam_data)
sc.collection.objects.link(cam)
sc.camera = cam


def shoot(name, loc, target):
    cam.location = Vector(loc)
    cam.rotation_euler = (Vector(target) - cam.location).to_track_quat(
        "-Z", "Y").to_euler()
    sc.render.filepath = f"{PREFIX}_{name}.jpg"
    bpy.ops.render.render(write_still=True)
    print(f"rendered {PREFIX}_{name}.jpg")


shoot("rest_front", (0, -4.5, 1.1), (0, 0, 1.0))
shoot("rest_side", (-4.5, 0, 1.1), (0, 0, 1.0))
print("done")
