# render_fixture.py — inspect the real 2K26 light_00 spot fixture: which way
# does the lens face, where is the yoke pivot, what does the head look like?
# Renders front (+Z), side (+X), top, and below-front views + prints bone
# world positions and vertex-group membership.
# Usage: blender -b --python render_fixture.py -- <glb> <out_prefix>
import sys, math
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, PREFIX = argv[0], argv[1]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)

arm = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        arm = o
        break
print('armature:', arm.name if arm else None)
if arm:
    for b in arm.data.bones:
        print('bone', b.name, 'head', tuple(round(v, 3) for v in (arm.matrix_world @ b.head_local)),
              'tail', tuple(round(v, 3) for v in (arm.matrix_world @ b.tail_local)))
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        print('mesh', o.name, 'verts', len(o.data.vertices),
              'groups', [g.name for g in o.vertex_groups])
        # dark-metal stand-in (the conversion is untextured — honest label)
        m = bpy.data.materials.new('DarkMetal')
        m.use_nodes = True
        bs = m.node_tree.nodes['Principled BSDF']
        bs.inputs['Base Color'].default_value = (0.05, 0.05, 0.06, 1)
        bs.inputs['Metallic'].default_value = 0.8
        bs.inputs['Roughness'].default_value = 0.45
        o.data.materials.clear()
        o.data.materials.append(m)

# ground + world + lights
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
def aim(loc):
    cam.location = Vector(loc)
    d = TARGET - cam.location
    cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 768
scene.render.resolution_y = 768
scene.render.image_settings.file_format = 'PNG'

# Blender axes: glTF +Z -> Blender -Y; glTF +X -> Blender +X; glTF +Y -> Blender +Z.
views = [
    ('front_gltf_plusZ', (0, -2.2, 0.35)),   # looking at the glTF +Z face
    ('side_gltf_plusX', (2.2, 0, 0.35)),     # looking at the glTF +X face
    ('back_gltf_minusZ', (0, 2.2, 0.35)),    # looking at the glTF -Z face
    ('below', (0, -1.6, -1.2)),              # from below-front (lens check)
    ('top', (0, -0.6, 2.4)),                 # from above
]
for name, loc in views:
    aim(loc)
    scene.render.filepath = PREFIX + '_' + name + '.png'
    bpy.ops.render.render(write_still=True)
    print('rendered', scene.render.filepath)
print('DONE')
