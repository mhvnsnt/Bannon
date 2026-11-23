"""Visibility test: are the LED apron's _movie planes visible from outside,
or occluded by the panel's outer face? Imports led_apron.glb alone, hides
_caa_scroll, paints the _movie planes bright red, renders from outside.

If the render shows red -> the screens are visible (the brick's canvas
will show in-game). If it shows only the dot grid -> the planes are
occluded and the LED apron needs a different treatment.
"""
import math
import os
import sys

import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT = argv[0], argv[1]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)

bpy.ops.import_scene.gltf(filepath=GLB)

# bright red emissive material, assigned ONLY to the _movie meshes
red = bpy.data.materials.new('TEST_RED')
red.use_nodes = True
bsdf = red.node_tree.nodes['Principled BSDF']
bsdf.inputs['Base Color'].default_value = (1, 0, 0, 1)
bsdf.inputs['Emission Color'].default_value = (1, 0, 0, 1)
bsdf.inputs['Emission Strength'].default_value = 1.0

for o in bpy.context.scene.objects:
    if o.type != 'MESH':
        continue
    base = o.name.split('.')[0]
    if base == '_caa_scroll':
        o.hide_render = True
        print('hidden', o.name)
    if base in ('_movie_810', '_movie_811'):
        o.material_slots[0].material = red
        print('red', o.name)

# light + world (same as the assembly render)
bpy.ops.object.light_add(type='SUN', location=(3, -4, 6))
bpy.context.active_object.data.energy = 3.0
bpy.context.active_object.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.eevee.taa_render_samples = 32
scene.render.resolution_x = 1280
scene.render.resolution_y = 720
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)

# camera outside the LEFT apron: glTF -x is Blender -x; the panel is at
# Blender x ~ -3.03, so the camera sits at x = -8 looking at the panel.
bpy.ops.object.camera_add(location=(-8, 0.5, 1.2))
cam = bpy.context.active_object
direction = Vector((-3.0, 0, 0.5)) - cam.location
cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
scene.camera = cam
cam.data.lens = 50
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print('rendered', OUT)
