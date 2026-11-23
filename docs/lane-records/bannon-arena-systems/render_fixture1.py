# render_fixture1.py — one Cycles view of light_00 per invocation (keeps each
# Blender run under the ~5 min background SIGTERM). Prints bone positions too.
# Usage: blender -b --python render_fixture1.py -- <glb> <out_png> <view>
#   view: front | side | back | below | top
import sys, math
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT, VIEW = argv[0], argv[1], argv[2]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)

arm = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        arm = o
        break
if arm:
    for b in arm.data.bones:
        print('bone', b.name, 'head', tuple(round(v, 3) for v in (arm.matrix_world @ b.head_local)),
              'tail', tuple(round(v, 3) for v in (arm.matrix_world @ b.tail_local)))
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        print('mesh', o.name, 'verts', len(o.data.vertices),
              'groups', [g.name for g in o.vertex_groups])
        m = bpy.data.materials.new('DarkMetal')
        m.use_nodes = True
        bs = m.node_tree.nodes['Principled BSDF']
        bs.inputs['Base Color'].default_value = (0.05, 0.05, 0.06, 1)
        bs.inputs['Metallic'].default_value = 0.8
        bs.inputs['Roughness'].default_value = 0.45
        o.data.materials.clear()
        o.data.materials.append(m)

bpy.ops.mesh.primitive_plane_add(size=6, location=(0, 0, 0))
g = bpy.context.active_object
gm = bpy.data.materials.new('Ground'); gm.use_nodes = True
gm.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.32, 0.32, 0.34, 1)
g.data.materials.append(gm)
w = bpy.data.worlds.new('World'); bpy.context.scene.world = w; w.use_nodes = True
w.node_tree.nodes['Background'].inputs['Color'].default_value = (0.14, 0.14, 0.18, 1)
sun = bpy.data.lights.new('Sun', 'SUN'); sun.energy = 3.0
so = bpy.data.objects.new('Sun', sun); so.location = (2, -3, 5)
so.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
bpy.context.collection.objects.link(so)
fill = bpy.data.lights.new('Fill', 'POINT'); fill.energy = 20
fo = bpy.data.objects.new('Fill', fill); fo.location = (-2, 2, 2)
bpy.context.collection.objects.link(fo)

cam_data = bpy.data.cameras.new('Cam'); cam_data.lens = 50
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam
TARGET = Vector((0, 0, 0.25))
LOCS = {
    'front': (0, -2.2, 0.35),   # glTF +Z face
    'side': (2.2, 0, 0.35),     # glTF +X face
    'back': (0, 2.2, 0.35),     # glTF -Z face
    'below': (0, -1.6, -1.2),   # from below-front
    'top': (0, -0.6, 2.4),
}
cam.location = Vector(LOCS[VIEW])
d = TARGET - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 24
scene.cycles.use_denoising = True
scene.render.resolution_x = 512
scene.render.resolution_y = 512
scene.render.image_settings.file_format = 'PNG'
scene.render.filepath = OUT
bpy.ops.render.render(write_still=True)
print('rendered', OUT)
print('DONE')
