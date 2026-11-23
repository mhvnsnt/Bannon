"""Diagnostic: isolate the fabric apron. Import apron01.glb alone, print
mesh/material/UV facts, apply the NWC banded canvas exactly as the
assembly render does (fresh material, NO UV flip — the assembly's flip
is suspected to cancel out on shared duplicate meshes), render one
frame from the same camera as part_apron_fabric.png.

Usage: blender -b --python diag_apron.py -- <apron01.glb> <apron_fabric.png> <out.png>
"""
import math
import sys

import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, TEX, OUT = argv[0], argv[1], argv[2]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)

for o in bpy.context.scene.objects:
    if o.type != 'MESH':
        continue
    slots = [(s.material.name if s.material else None) for s in o.material_slots]
    print('MESH', o.name, 'mesh=', o.data.name, 'slots=', slots)
    if o.data.uv_layers:
        uvs = o.data.uv_layers.active.data
        us = [uv.uv.x for uv in uvs]
        vs = [uv.uv.y for uv in uvs]
        print('  UV U %.4f..%.4f V %.4f..%.4f loops %d' % (min(us), max(us), min(vs), max(vs), len(uvs)))
    # hide the GI bake proxy, as the assembly script does
    if 'GI' in o.name.split('.')[0].upper():
        o.hide_render = True
        print('  hidden (GI proxy)')

# place at the front plane, as the assembly script does
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location = (0, -3.03, 0)

img = bpy.data.images.load(TEX)
print('texture loaded:', img.name, img.size[0], 'x', img.size[1])
m = bpy.data.materials.new('DIAG_apron')
m.use_nodes = True
bsdf = m.node_tree.nodes['Principled BSDF']
tex = m.node_tree.nodes.new('ShaderNodeTexImage')
tex.image = img
m.node_tree.links.new(tex.outputs['Color'], bsdf.inputs['Base Color'])
bsdf.inputs['Roughness'].default_value = 0.85
n = 0
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and o.name.split('.')[0] == 'M_apron_01':
        o.material_slots[0].material = m
        n += 1
print('assigned material to', n, 'objects')

bpy.ops.object.light_add(type='SUN', location=(3, -4, 6))
bpy.context.active_object.data.energy = 3.0
bpy.context.active_object.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
bpy.ops.object.light_add(type='AREA', location=(-4, -3, 3))
fill = bpy.context.active_object
fill.data.energy = 400
fill.data.shape = 'DISK'
fill.rotation_euler = (math.radians(70), 0, math.radians(-50))
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.eevee.taa_render_samples = 32
scene.render.resolution_x = 1280
scene.render.resolution_y = 720
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)

bpy.ops.object.camera_add(location=(0, -7, 1.0))
cam = bpy.context.active_object
direction = Vector((0, -3, 0.55)) - cam.location
cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
scene.camera = cam
cam.data.lens = 60
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print('rendered', OUT)
