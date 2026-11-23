# render_rig.py — the real 2K26 ceiling rig, LIGHTING meshes only (_tube00 +
# _strobe), as the brick ships them. View from the ring floor looking up, and
# a 3/4 view. The strobe bar gets an emissive lens strip so it reads as a
# light, not a gray bar (stand-in material — the conversion is untextured).
# Usage: blender -b --python render_rig.py -- <glb> <out_prefix> <view>
#   view: below | threeq
import sys, math
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, PREFIX, VIEW = argv[0], argv[1], argv[2]
KEEP = ('_tube00', '_strobe')

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)

kept = []
for o in list(bpy.context.scene.objects):
    if o.type == 'MESH':
        if o.name in KEEP:
            kept.append(o.name)
        else:
            bpy.data.objects.remove(o, do_unlink=True)
print('kept meshes:', kept)

metal = bpy.data.materials.new('TrussMetal')
metal.use_nodes = True
bs = metal.node_tree.nodes['Principled BSDF']
bs.inputs['Base Color'].default_value = (0.04, 0.04, 0.05, 1)
bs.inputs['Metallic'].default_value = 0.85
bs.inputs['Roughness'].default_value = 0.4
lens = bpy.data.materials.new('StrobeLens')
lens.use_nodes = True
lb = lens.node_tree.nodes['Principled BSDF']
lb.inputs['Base Color'].default_value = (0.9, 0.9, 0.85, 1)
lb.inputs['Emission Color'].default_value = (1.0, 0.95, 0.8, 1)
lb.inputs['Emission Strength'].default_value = 6.0
for o in bpy.context.scene.objects:
    if o.type != 'MESH':
        continue
    o.data.materials.clear()
    # the strobe bar is the light — emissive; the tubes are dark truss metal
    o.data.materials.append(lens if o.name == '_strobe' else metal)

# a ring-sized floor plane at y=0 (2K coords) for scale + the mat square
bpy.ops.mesh.primitive_plane_add(size=60, location=(0, 0, 0))
g = bpy.context.active_object
gm = bpy.data.materials.new('Ground'); gm.use_nodes = True
gm.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.10, 0.10, 0.12, 1)
g.data.materials.append(gm)
bpy.ops.mesh.primitive_cube_add(size=1, location=(0, 0, 0.55))
mat = bpy.context.active_object
mat.scale = (5.96, 5.96, 1.067)
mm = bpy.data.materials.new('Mat'); mm.use_nodes = True
mm.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.15, 0.15, 0.35, 1)
mat.data.materials.append(mm)

w = bpy.data.worlds.new('World'); bpy.context.scene.world = w; w.use_nodes = True
w.node_tree.nodes['Background'].inputs['Color'].default_value = (0.05, 0.05, 0.07, 1)
sun = bpy.data.lights.new('Sun', 'SUN'); sun.energy = 2.0
so = bpy.data.objects.new('Sun', sun); so.location = (5, -5, 20)
so.rotation_euler = (math.radians(40), math.radians(10), math.radians(20))
bpy.context.collection.objects.link(so)

cam_data = bpy.data.cameras.new('Cam'); cam_data.lens = 35
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam
if VIEW == 'below':
    # standing in the ring, looking up at the rig
    cam.location = Vector((2.5, -2.5, 1.6))
    tgt = Vector((0, 0, 10.5))
else:
    # 3/4 from the side, ring + rig in frame
    cam.location = Vector((16, -16, 6))
    tgt = Vector((0, 0, 6))
d = tgt - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 24
scene.cycles.use_denoising = True
scene.render.resolution_x = 1024
scene.render.resolution_y = 768
scene.render.image_settings.file_format = 'PNG'
scene.render.filepath = PREFIX + '_rig_' + VIEW + '.png'
bpy.ops.render.render(write_still=True)
print('rendered', scene.render.filepath)
print('DONE')
