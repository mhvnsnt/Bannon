# render_c00.py — Cycles front + back renders of a C_00 GLB (768x1024).
# Usage: blender -b --python render_c00.py -- <glb> <out_prefix>
import sys
import math
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, PREFIX = argv[0], argv[1]
VIEWS = argv[2] if len(argv) > 2 else 'both'  # front | back | both

# --- clean scene ---
bpy.ops.wm.read_factory_settings(use_empty=True)

bpy.ops.import_scene.gltf(filepath=GLB)

# --- ground + backdrop (match the earlier C_00 renders) ---
bpy.ops.mesh.primitive_plane_add(size=20, location=(0, 0, 0))
ground = bpy.context.active_object
gmat = bpy.data.materials.new('Ground')
gmat.use_nodes = True
gmat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.35, 0.35, 0.36, 1)
gmat.node_tree.nodes['Principled BSDF'].inputs['Roughness'].default_value = 0.9
ground.data.materials.append(gmat)

world = bpy.data.worlds.new('World')
bpy.context.scene.world = world
world.use_nodes = True
world.node_tree.nodes['Background'].inputs['Color'].default_value = (0.16, 0.16, 0.20, 1)
world.node_tree.nodes['Background'].inputs['Strength'].default_value = 1.0

# --- lights ---
sun_data = bpy.data.lights.new('Sun', 'SUN')
sun_data.energy = 3.0
sun = bpy.data.objects.new('Sun', sun_data)
sun.location = (3, -4, 6)
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
bpy.context.collection.objects.link(sun)

fill_data = bpy.data.lights.new('Fill', 'AREA')
fill_data.energy = 400
fill_data.shape = 'DISK'
fill = bpy.data.objects.new('Fill', fill_data)
fill.location = (-3, -5, 2.5)
fill.rotation_euler = (math.radians(80), 0, math.radians(180))
bpy.context.collection.objects.link(fill)

# --- camera: model front faces Blender -Y (glTF +Z) ---
cam_data = bpy.data.cameras.new('Cam')
cam_data.lens = 50
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam

TARGET = Vector((0, 0, 1.0))

def aim(loc):
    cam.location = Vector(loc)
    d = TARGET - cam.location
    cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

# --- render settings: Cycles CPU ---
scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 64
scene.cycles.use_denoising = True
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = 'PNG'

if VIEWS in ('front', 'both'):
    aim((0, -4.6, 1.05))
    scene.render.filepath = PREFIX + '_front.png'
    bpy.ops.render.render(write_still=True)
    print('rendered', scene.render.filepath)

if VIEWS in ('back', 'both'):
    aim((0, 4.6, 1.05))
    scene.render.filepath = PREFIX + '_back.png'
    bpy.ops.render.render(write_still=True)
    print('rendered', scene.render.filepath)
print('DONE')
