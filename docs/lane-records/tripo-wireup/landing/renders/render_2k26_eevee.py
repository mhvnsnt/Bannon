"""Render a 2K26 GLB to front + 3/4 proof shots (Blender 4.0 EEVEE).
Adapted from ~/workspace/bannon-2k26-models/tools/render_glb.py (the 2K26 lane's
proven script): same ground plane, lights, world, and EEVEE setup — EEVEE shows
the GLBs' COLOR_0 vertex colors (hair, beard, tattoos), which Workbench ignores.
These converted GLBs carry NO textures (0 images), so vertex color is the only
color there is; the game textures them at runtime via its own system.
Usage: blender -b --python render_2k26_eevee.py -- <glb> <out_prefix>"""
import math, sys
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT_PREFIX = argv[0], argv[1]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
# Blender's glTF importer adds a hidden 2m Icosphere (bone-shape helper) with
# parent=None; real meshes are parented to the armature. Exclude it from bounds.
meshes = [o for o in bpy.context.scene.objects
          if o.type == 'MESH' and o.name != 'Icosphere' and o.parent is not None]
print(f"imported {len(meshes)} meshes")
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
print(f"size={tuple(round(v,3) for v in size)} center={tuple(round(v,3) for v in center)}")
# Recenter at origin (keep feet on ground plane: shift z so min z = 0)
offset = Vector((-center.x, -center.y, -min(zs)))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location += offset
center = Vector((0, 0, (max(zs)-min(zs))/2))
height = max(zs)-min(zs)
# Ground plane + lights
bpy.ops.mesh.primitive_plane_add(size=20, location=(0, 0, 0))
plane = bpy.context.active_object
mat = bpy.data.materials.new('Ground')
mat.use_nodes = True
mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.12, 0.12, 0.14, 1)
plane.data.materials.append(mat)
bpy.ops.object.light_add(type='SUN', location=(3, -4, 6))
sun = bpy.context.active_object
sun.data.energy = 3.0
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
bpy.ops.object.light_add(type='AREA', location=(-4, -3, 3))
fill = bpy.context.active_object
fill.data.energy = 400
fill.data.shape = 'DISK'
fill.rotation_euler = (math.radians(70), 0, math.radians(-50))
# Camera
dist = height * 1.9
bpy.ops.object.camera_add(location=(0, -dist, height*0.55))
cam = bpy.context.active_object
bpy.context.scene.camera = cam
cam.data.lens = 50
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)
scene.world.node_tree.nodes['Background'].inputs[1].default_value = 1.0

for name, loc in (('front', Vector((0, -dist, height*0.55))),
                  ('threequarter', Vector((dist*0.45, -dist*0.85, height*0.62)))):
    cam.location = loc
    direction = center - cam.location
    cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
    scene.render.filepath = OUT_PREFIX + '_' + name + '.png'
    bpy.ops.render.render(write_still=True)
    print(f"rendered {scene.render.filepath}")
