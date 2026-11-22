"""Render a ring-kit GLB to a PNG proof shot (Blender 4.0 EEVEE).
Fixed framing for FLAT/WIDE arena parts (render_glb.py frames on height only,
which puts the camera inside a flat mat or 6 cm from a rope).
Also hides 2K GI bake-proxy meshes (names containing GI) — they are light-bake
data, not visible surfaces, and z-fight/occlude the real meshes in PBR.
Usage: blender -b --python render_ring_glb.py -- <glb> <out.png> [full|detail] [distMult]"""
import math, sys
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, OUT = argv[0], argv[1]
MODE = argv[2] if len(argv) > 2 else 'full'
DISTMULT = float(argv[3]) if len(argv) > 3 else 1.0

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
meshes = [o for o in bpy.context.scene.objects
          if o.type == 'MESH' and o.name != 'Icosphere' and o.parent is not None]
# GI proxies + CAA scroll overlays: hide from render AND exclude from bounds.
# GI meshes are light-bake data, not visible surfaces (they z-fight/occlude).
# _caa_scroll is 2K's arena-creator scrolling-pattern layer: without 2K's
# shader it renders as an opaque white slab over the LED/movie surface.
vis = []
for o in meshes:
    if 'GI' in o.name.upper() or o.name == '_caa_scroll':
        o.hide_render = True
        print(f"proxy hidden: {o.name}")
    else:
        vis.append(o)
print(f"imported {len(meshes)} meshes, {len(vis)} visible")
corners = []
for o in vis:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
print(f"size={tuple(round(v,3) for v in size)} center={tuple(round(v,3) for v in center)}")
offset = Vector((-center.x, -center.y, -min(zs)))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location += offset
span = max(size.x, size.y)
height = size.z
center = Vector((0, 0, height/2))
# Ground plane (skip for huge arenas — the floor IS the ground)
if span <= 25:
    bpy.ops.mesh.primitive_plane_add(size=max(20, span*2.5), location=(0, 0, 0))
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
# Camera: frame the WIDEST dimension (50mm lens, ~40 deg horizontal FOV).
# 3/4 elevated view so flat parts (mat, floor) read.
if MODE == 'detail':
    dist = 2.0 * DISTMULT
    cam_loc = Vector((dist*0.55, -dist*0.8, center.z + dist*0.45))
else:
    dist = max(span*1.55, height*2.2, 1.2) * DISTMULT
    cam_loc = Vector((dist*0.5, -dist*0.8, center.z + dist*0.42))
bpy.ops.object.camera_add(location=cam_loc)
cam = bpy.context.active_object
direction = center - cam.location
cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
bpy.context.scene.camera = cam
cam.data.lens = 50
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.eevee.taa_render_samples = 16
scene.render.resolution_x = 640
scene.render.resolution_y = 854
scene.render.filepath = OUT
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)
scene.world.node_tree.nodes['Background'].inputs[1].default_value = 1.0
bpy.ops.render.render(write_still=True)
print(f"rendered {OUT}")
