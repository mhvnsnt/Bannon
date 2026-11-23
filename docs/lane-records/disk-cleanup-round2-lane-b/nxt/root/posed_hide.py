#!/usr/bin/env python3
"""Render a GLB posed with named meshes hidden (comma-separated list).
Diagnostic tool: isolates whether a render defect comes from one mesh.
Usage: blender -b --python posed_hide.py -- <glb> <mesh1,mesh2> <out.png>
"""
import bpy, sys, math
import importlib.util
import mathutils

spec = importlib.util.spec_from_file_location("rp", "/home/hatch/workspace/bannon-nxt-hunt/render_posed.py")
rp = importlib.util.module_from_spec(spec)
spec.loader.exec_module(rp)
argv = sys.argv[sys.argv.index("--") + 1:]
glb, hide_name, out = argv[0], argv[1], argv[2]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
for o in list(bpy.context.scene.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
if arms:
    rp.pose_model(arms[0], 20.0)
    bpy.context.view_layer.update()
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and o.name in hide_name.split(','):
        o.hide_render = True
        print("HID", o.name)
mins = mathutils.Vector((1e9,) * 3)
maxs = mathutils.Vector((-1e9,) * 3)
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and not o.hide_render:
        for c in o.bound_box:
            w = o.matrix_world @ mathutils.Vector(c)
            mins = mathutils.Vector(map(min, mins, w))
            maxs = mathutils.Vector(map(max, maxs, w))
center = (mins + maxs) / 2
size = maxs - mins
dist = max(size) * 2.2
cam_data = bpy.data.cameras.new("cam")
cam = bpy.data.objects.new("cam", cam_data)
bpy.context.scene.collection.objects.link(cam)
cam.location = (center.x, center.y - dist, center.z)
cam.rotation_euler = (math.radians(90), 0, 0)
bpy.context.scene.camera = cam
sun = bpy.data.lights.new("sun", "SUN")
sun.energy = 3
so = bpy.data.objects.new("sun", sun)
bpy.context.scene.collection.objects.link(so)
so.rotation_euler = (math.radians(50), 0, math.radians(30))
sc = bpy.context.scene
sc.render.engine = 'CYCLES'
sc.cycles.samples = 32
sc.render.resolution_x = 768
sc.render.resolution_y = 1024
sc.render.filepath = out
bpy.ops.render.render(write_still=True)
print("RENDERED", out)
