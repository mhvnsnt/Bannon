#!/usr/bin/env python3
"""Render one GLB in its BIND pose (no posing), front view. Diagnostic tool:
distinguishes source-geometry defects (visible at bind) from pose-induced
deformation (only visible posed). Usage:
  blender -b --python bind_render.py -- <glb> <out.png>
"""
import bpy, sys, os, math
import mathutils

argv = sys.argv[sys.argv.index("--") + 1:]
glb, out = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
for o in list(bpy.context.scene.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
mins = mathutils.Vector((1e9,) * 3)
maxs = mathutils.Vector((-1e9,) * 3)
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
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
fill = bpy.data.lights.new("fill", "AREA")
fill.energy = 800
fo = bpy.data.objects.new("fill", fill)
bpy.context.scene.collection.objects.link(fo)
fo.location = (center.x - 2, center.y - 3, center.z + 1)
sc = bpy.context.scene
sc.render.engine = 'CYCLES'
sc.cycles.samples = 32
sc.render.resolution_x = 768
sc.render.resolution_y = 1024
sc.render.filepath = out
bpy.ops.render.render(write_still=True)
print("BIND RENDERED", out)
