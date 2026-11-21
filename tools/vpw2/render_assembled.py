#!/usr/bin/env python3
"""Render one assembled OBJ, front view, dark background, ortho, framed to bounds.
Usage: blender --background --python render_assembled.py -- <in.obj> <out.png> [w] [h]
"""
import sys, math
import bpy

argv = sys.argv[sys.argv.index('--') + 1:]
in_obj, out_path = argv[0], argv[1]
W = int(argv[2]) if len(argv) > 2 else 768
H = int(argv[3]) if len(argv) > 3 else 1024

bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = W
scene.render.resolution_y = H
scene.render.film_transparent = False
world = bpy.data.worlds.new('World') if 'World' not in bpy.data.worlds else bpy.data.worlds['World']
scene.world = world
world.use_nodes = True
world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.07, 1)
world.node_tree.nodes['Background'].inputs[1].default_value = 1.0

sun = bpy.data.lights.new('Sun', 'SUN')
sun.energy = 3.0
sun_obj = bpy.data.objects.new('Sun', sun)
sun_obj.rotation_euler = (math.radians(50), 0, math.radians(30))
bpy.context.collection.objects.link(sun_obj)
fill = bpy.data.lights.new('Fill', 'SUN')
fill.energy = 1.2
fill_obj = bpy.data.objects.new('Fill', fill)
fill_obj.rotation_euler = (math.radians(70), 0, math.radians(-120))
bpy.context.collection.objects.link(fill_obj)
fill2 = bpy.data.lights.new('Fill2', 'SUN')
fill2.energy = 0.8
fill2_obj = bpy.data.objects.new('Fill2', fill2)
fill2_obj.rotation_euler = (math.radians(60), 0, math.radians(120))
bpy.context.collection.objects.link(fill2_obj)

bpy.ops.wm.obj_import(filepath=in_obj)
meshes = [o for o in bpy.data.objects if o.type == 'MESH']
# keep the MTL-imported materials (textured); only add a fallback plain
# material to meshes that came in with none
for o in meshes:
    if not o.data.materials:
        mat = bpy.data.materials.new('Plain')
        mat.use_nodes = True
        bsdf = mat.node_tree.nodes['Principled BSDF']
        bsdf.inputs['Base Color'].default_value = (0.8, 0.75, 0.7, 1)
        bsdf.inputs['Roughness'].default_value = 0.7
        o.data.materials.append(mat)
bpy.context.view_layer.update()
import mathutils
mins = [1e9]*3; maxs = [-1e9]*3
for o in meshes:
    for c in o.bound_box:
        w = o.matrix_world @ mathutils.Vector(c)
        for a in range(3):
            mins[a] = min(mins[a], w[a]); maxs[a] = max(maxs[a], w[a])
cx = (mins[0]+maxs[0])/2; cy = (mins[1]+maxs[1])/2; cz = (mins[2]+maxs[2])/2

cam_data = bpy.data.cameras.new('Cam')
cam_data.type = 'ORTHO'
cam_data.sensor_fit = 'VERTICAL'  # ortho_scale = view HEIGHT
cam_obj = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam_obj)
scene.camera = cam_obj
from mathutils import Vector
target = Vector((cx, cy, cz))
cam_pos = Vector((cx, cy - 200, cz))
cam_obj.location = cam_pos
cam_obj.rotation_euler = (target - cam_pos).to_track_quat('-Z', 'Z').to_euler()
# frame height to the body; widen if the body is wider than the frame
span_h = maxs[2]-mins[2]
span_w = maxs[0]-mins[0]
ortho_h = span_h * 1.08
if span_w * 1.08 > ortho_h * W / H:
    ortho_h = span_w * 1.08 * H / W
cam_data.ortho_scale = ortho_h
scene.render.filepath = out_path
bpy.ops.render.render(write_still=True)
print(f'rendered {out_path}')
