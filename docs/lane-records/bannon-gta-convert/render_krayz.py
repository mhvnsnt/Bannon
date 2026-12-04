"""Render kray_z_head.glb + kray_z_teef.glb TOGETHER in one scene.

Proves the two parts align: teeth inside the mouth, eyeballs in the
sockets. The head is a PART (no body) — the render frames the head only.
Blender space: glTF (x,y,z) -> Blender (x,-z,y); face toward -Y.
"""
import math
import os
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "out", "renders")
os.makedirs(OUT, exist_ok=True)

import bpy

bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene
scene.render.engine = "CYCLES"
scene.cycles.device = "CPU"
scene.cycles.samples = 64
scene.cycles.use_denoising = True
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
if scene.world is None:
    scene.world = bpy.data.worlds.new("World")
scene.world.use_nodes = True
scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.16, 0.16, 0.18, 1.0)
scene.world.node_tree.nodes["Background"].inputs[1].default_value = 1.0

bpy.ops.import_scene.gltf(filepath=os.path.join(HERE, "out", "kray_z_head.glb"))
bpy.ops.import_scene.gltf(filepath=os.path.join(HERE, "out", "kray_z_teef.glb"))

# Blender's glTF importer synthesizes a radius-1 "Icosphere" mesh per
# import (not in the GLB — trimesh/pygltflib confirm 1 mesh per file).
# It sits at the origin and swallows the camera + the bbox. Delete it.
for o in list(bpy.data.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)

# combined bbox of all mesh objects, from VERTEX data (bound_box can
# lie on imported skinned meshes; vertices don't)
mins = Vector((1e9, 1e9, 1e9))
maxs = Vector((-1e9, -1e9, -1e9))
for o in bpy.data.objects:
    if o.type != "MESH":
        continue
    for v in o.data.vertices:
        w = o.matrix_world @ v.co
        mins = Vector((min(mins[i], w[i]) for i in range(3)))
        maxs = Vector((max(maxs[i], w[i]) for i in range(3)))
CENTER = (mins + maxs) / 2
SIZE = maxs - mins
print("HEAD BBOX mins", tuple(round(v, 3) for v in mins),
      "maxs", tuple(round(v, 3) for v in maxs),
      "size", tuple(round(v, 3) for v in SIZE))

def add_light(name, ltype, energy, loc, rot):
    d = bpy.data.lights.new(name, ltype)
    d.energy = energy
    o = bpy.data.objects.new(name, d)
    bpy.context.collection.objects.link(o)
    o.location = loc
    o.rotation_euler = rot
    return o

add_light("Key", "AREA", 60, (0.6, -0.8, CENTER.z + 0.4), (math.radians(50), 0, math.radians(-35)))
add_light("Fill", "AREA", 25, (-0.8, -0.6, CENTER.z + 0.1), (math.radians(70), 0, math.radians(40)))
add_light("Rim", "AREA", 40, (0.2, 0.9, CENTER.z + 0.5), (math.radians(120), 0, math.radians(180)))

cam_data = bpy.data.cameras.new("Cam")
cam_data.lens = 50
cam = bpy.data.objects.new("Cam", cam_data)
bpy.context.collection.objects.link(cam)
scene.camera = cam


def aim(loc, target):
    cam.location = loc
    d = target - cam.location
    cam.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()


def render(name):
    scene.render.filepath = os.path.join(OUT, name)
    bpy.ops.render.render(write_still=True)
    print("RENDERED", name)


dist = 0.85
aim(Vector((CENTER.x, CENTER.y - dist, CENTER.z)), CENTER)
render("kray_z_head_front.png")
aim(Vector((CENTER.x + dist, CENTER.y, CENTER.z)), CENTER)
render("kray_z_head_side.png")
print("KRAYZ RENDERS DONE")
