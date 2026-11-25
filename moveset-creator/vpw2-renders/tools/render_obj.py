#!/usr/bin/env python3
"""Render one assembled VPW2 OBJ to full-body + headshot PNGs (Blender 4.0 EEVEE).

Usage (inside Blender):
  blender -b --python render_obj.py -- <obj> <out_prefix> [head_top] [chest_top] [scale]
  - <out_prefix>_full.png  (600x800, downscaled to 300x400 by the driver)
  - <out_prefix>_head.png  (600x800 head-and-shoulders)

Style matches ~/workspace/moveset-creator-v2/app/portraits/*.jpg:
straight front view, dark gray-blue background (~0.23/0.24/0.29), flat
orthographic framing, wrestler fills most of the frame.
"""
import math, os, sys
import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index('--') + 1:]
OBJ, OUT = argv[0], argv[1]
HEAD_TOP = float(argv[2]) if len(argv) > 2 else None   # unscaled AKI units
CHEST_TOP = float(argv[3]) if len(argv) > 3 else None
SCALE = float(argv[4]) if len(argv) > 4 else 1.0

# Background: reference portraits measure sRGB (58,60,72). The render uses a
# TRANSPARENT film + bright neutral world for even ambient lighting (the
# reference look is flat/soft, not hard directional sun), and the driver
# composites the exact background color in post (see render_all.convert).
# BG here is only used if film transparency is off.
BG = (0.042, 0.045, 0.065, 1.0)

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.wm.obj_import(filepath=OBJ)

meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
print(f"imported {len(meshes)} meshes")
corners = []
for o in meshes:
    for c in o.bound_box:
        corners.append(o.matrix_world @ Vector(c))
xs = [c.x for c in corners]; ys = [c.y for c in corners]; zs = [c.z for c in corners]
minx, maxx = min(xs), max(xs)
miny, maxy = min(ys), max(ys)
minz, maxz = min(zs), max(zs)
height = maxz - minz
width = maxx - minx
print(f"bounds x[{minx:.1f},{maxx:.1f}] y[{miny:.1f},{maxy:.1f}] z[{minz:.1f},{maxz:.1f}] h={height:.1f} w={width:.1f}")

# Recenter at origin (keep feet on z=0)
cx, cy = (minx + maxx) / 2, (miny + maxy) / 2
offset = Vector((-cx, -cy, -minz))
for o in bpy.context.scene.objects:
    if o.parent is None:
        o.location += offset
center = Vector((0, 0, height / 2))

# World: bright NEUTRAL ambient (the reference look is flat/soft; the N64
# textures carry their own shading). The visible backdrop is composited in
# post, so the world color here only affects lighting, not the background.
scene = bpy.context.scene
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
bg_node = scene.world.node_tree.nodes['Background']
bg_node.inputs[0].default_value = (0.6, 0.6, 0.6, 1.0)
bg_node.inputs[1].default_value = 1.0

# Gentle sun for slight modeling (the ambient does most of the work).
# Model faces -Y after OBJ import, so the sun sits on the -Y side, ABOVE its
# target (a sun below its target points up and lights the underside).
def point_light(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()

bpy.ops.object.light_add(type='SUN', location=(4, -10, height * 1.4))
sun = bpy.context.active_object
sun.data.energy = 2.0
point_light(sun, Vector((0, 0, height * 0.5)))

# Camera: straight front view. Model faces -Y after OBJ import.
def make_camera(loc, target, ortho_scale):
    bpy.ops.object.camera_add(location=loc)
    cam = bpy.context.active_object
    direction = target - cam.location
    cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
    cam.data.type = 'ORTHO'
    cam.data.ortho_scale = ortho_scale
    return cam

scene.render.engine = 'BLENDER_EEVEE'
scene.render.resolution_x = 600
scene.render.resolution_y = 800
scene.render.image_settings.file_format = 'PNG'
# Standard (not Filmic) view transform: N64 textures are flat/saturated and
# Filmic darkens/desaturates them away from the reference portraits.
scene.view_settings.view_transform = 'Standard'
# Transparent film: the bright world lights the model, and the exact
# reference background (58,60,72) is composited in post by the driver.
scene.render.film_transparent = True

# --- full body ---
cam = make_camera(Vector((0, -30, height * 0.52)), Vector((0, 0, height * 0.52)),
                  height * 1.12)
scene.camera = cam
scene.render.filepath = OUT + '_full.png'
bpy.ops.render.render(write_still=True)
print(f"rendered {OUT}_full.png")

# --- headshot: head-and-shoulders ---
if HEAD_TOP is not None and CHEST_TOP is not None:
    head_top_z = HEAD_TOP * SCALE
    chest_top_z = CHEST_TOP * SCALE
    # frame from mid-chest to just above the head
    top = head_top_z * 1.04
    bottom = chest_top_z - (head_top_z - chest_top_z) * 0.55
    hs_height = top - bottom
    hs_center_z = (top + bottom) / 2
else:
    hs_height = height * 0.34
    hs_center_z = height - hs_height / 2 + height * 0.01
bpy.data.objects.remove(cam, do_unlink=True)
cam2 = make_camera(Vector((0, -30, hs_center_z)), Vector((0, 0, hs_center_z)),
                   hs_height * 1.15)
scene.camera = cam2
scene.render.filepath = OUT + '_head.png'
bpy.ops.render.render(write_still=True)
print(f"rendered {OUT}_head.png")
