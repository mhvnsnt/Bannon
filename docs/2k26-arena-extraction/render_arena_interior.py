"""Render a 2K26 arena GLB to a PNG proof shot (Blender 4.0 EEVEE).
Arena-scale variant of render_glb.py: camera distance from max dimension,
no parent filter (arena GLBs are boneless), landscape frame.
Usage: blender -b --python render_arena.py -- <glb> <out.png>"""
import math, os, sys
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT = argv[0], argv[1]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects
          if o.type == 'MESH' and o.name != 'Icosphere']
print(f"imported {len(meshes)} meshes")
tris = sum(len(o.data.polygons) for o in meshes)
print(f"total tris: {tris}")
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
print(f"size={tuple(round(v,3) for v in size)} center={tuple(round(v,3) for v in center)}")
# Recenter at origin, feet on ground plane
offset = Vector((-center.x, -center.y, -min(zs)))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location += offset
height = max(zs)-min(zs)
span = max(size.x, size.y)
center = Vector((0, 0, height/2))
# Ground plane sized to the model
bpy.ops.mesh.primitive_plane_add(size=max(span*1.5, 20), location=(0, 0, -0.5))
plane = bpy.context.active_object
mat = bpy.data.materials.new('Ground')
mat.use_nodes = True
mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.12, 0.12, 0.14, 1)
plane.data.materials.append(mat)
# Interior fill: point light at bowl center
bpy.ops.object.light_add(type='POINT', location=(0, 0, height*0.55))
pl = bpy.context.active_object
pl.data.energy = 300000
# Key light
bpy.ops.object.light_add(type='SUN', location=(span*0.4, -span*0.5, span*0.8))
sun = bpy.context.active_object
sun.data.energy = 3.0
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
# Fill
bpy.ops.object.light_add(type='AREA', location=(-span*0.5, -span*0.4, span*0.4))
fill = bpy.context.active_object
fill.data.energy = 400
fill.data.shape = 'DISK'
fill.rotation_euler = (math.radians(70), 0, math.radians(-50))
# Camera: INSIDE the bowl, +Y end at ring level, looking across to -Y end
cam_loc = Vector((0, 0, height*0.25))
bpy.ops.object.camera_add(location=cam_loc)
cam = bpy.context.active_object
direction = Vector((0, -span*0.40, height*0.35)) - cam.location
cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
bpy.context.scene.camera = cam
cam.data.lens = 35
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 1024
scene.render.resolution_y = 768
scene.render.filepath = OUT
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)
scene.world.node_tree.nodes['Background'].inputs[1].default_value = 2.5
bpy.ops.render.render(write_still=True)
print(f"rendered {OUT}")
