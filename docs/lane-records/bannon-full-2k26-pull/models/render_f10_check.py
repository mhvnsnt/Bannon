#!/usr/bin/env python3
"""Lane (b)4 one-off: bind-front render of the LANDED stock referee_f_10
(textured-glb/, PR #366) to compare against the 14 new female refs.
Same scene/framing as render_new_bind.py.
"""
import math, os
import bpy
from mathutils import Vector

GLB = "/home/hatch/workspace/bannon-full-2k26-pull/models/textured-glb/referee_f_10/base.glb"
OUT = "/home/hatch/workspace/bannon-full-2k26-pull/models/renders-new/referee_f_10__base_bind_front.png"

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
bpy.context.view_layer.update()
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location -= center
world = bpy.data.worlds["World"]
world.use_nodes = True
bg = world.node_tree.nodes["Background"]
bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
bg.inputs["Strength"].default_value = 1.0
sun_data = bpy.data.lights.new("Key", "SUN"); sun_data.energy = 3.0
sun = bpy.data.objects.new("Key", sun_data)
bpy.context.scene.collection.objects.link(sun)
sun.rotation_euler = (math.radians(50), 0, math.radians(30))
fill_data = bpy.data.lights.new("Fill", "SUN"); fill_data.energy = 1.0
fill = bpy.data.objects.new("Fill", fill_data)
bpy.context.scene.collection.objects.link(fill)
fill.rotation_euler = (math.radians(70), 0, math.radians(-120))
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 24
scene.cycles.use_denoising = False
scene.render.resolution_x = 576
scene.render.resolution_y = 768
scene.render.image_settings.file_format = "PNG"
cam_data = bpy.data.cameras.new("Cam")
cam_data.lens = 50
cam_data.sensor_fit = "VERTICAL"
cam = bpy.data.objects.new("Cam", cam_data)
bpy.context.scene.collection.objects.link(cam)
scene.camera = cam
fov_v = cam_data.angle
aspect = 768/1024
fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
dist = max((size.z/2*1.12)/math.tan(fov_v/2),
           (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
direction = Vector((0.0, -1.0, 0.15))
cam.location = direction.normalized()*dist
cam.rotation_euler = (Vector((0, 0, 0)) - cam.location).to_track_quat("-Z", "Y").to_euler()
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print("rendered referee_f_10 bind front", flush=True)
