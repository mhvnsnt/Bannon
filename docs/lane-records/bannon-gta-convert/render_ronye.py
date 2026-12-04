"""Render ronye.glb in Blender 4.0.2 (Cycles CPU).

Shots: front, back, side, head close-up, and a POSED shot (arms raised
+ elbows bent, proving the skin deforms). 768x1024 like the wave lanes.

Facing: the ped faces +Z in glTF space after the converter's rotation
(verified from the eye-bone offset: eyes sit +0.09 in Z ahead of the
head joint).

COORDINATES: Blender is Z-up; the glTF importer maps glTF (x, y, z) to
Blender (x, -z, y). So in Blender space the figure stands along Z,
faces -Y, and every camera/light/pose axis below is in BLENDER space:
front camera at -Y, head at z ~= 0.66, bbox center (0, 0.05, -0.09).

Run with the AGENTS.md Blender env fixes under xvfb-run -a.
"""
import math
import os
import sys
from mathutils import Matrix, Vector

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "out", "renders")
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
scene.render.film_transparent = False
if scene.world is None:
    scene.world = bpy.data.worlds.new("World")
scene.world.use_nodes = True
scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.16, 0.16, 0.18, 1.0)
scene.world.node_tree.nodes["Background"].inputs[1].default_value = 1.0

GLB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "out", "ronye.glb")
bpy.ops.import_scene.gltf(filepath=GLB)

# --- lights ---
def add_light(name, ltype, energy, loc, rot):
    d = bpy.data.lights.new(name, ltype)
    d.energy = energy
    o = bpy.data.objects.new(name, d)
    bpy.context.collection.objects.link(o)
    o.location = loc
    o.rotation_euler = rot
    return o

add_light("Key", "AREA", 900, (2.5, -3.0, 1.5), (math.radians(50), 0, math.radians(-35)))
add_light("Fill", "AREA", 350, (-3.0, -2.5, 0.5), (math.radians(70), 0, math.radians(40)))
add_light("Rim", "AREA", 600, (0.5, 3.5, 2.0), (math.radians(120), 0, math.radians(180)))

# --- camera rig: frame the bbox in BLENDER space ---
# glTF bbox center (0,-0.09,-0.05) -> Blender (0, 0.05, -0.09); height 1.84 along Z
CENTER = Vector((0.0, 0.05, -0.09))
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


# bind-pose shots (Blender space: front is -Y, back is +Y)
aim(Vector((0.0, -3.4, -0.05)), CENTER)   # front
render("ronye_front.png")
aim(Vector((0.0, 3.4, -0.05)), CENTER)    # back
render("ronye_back.png")
aim(Vector((3.4, 0.05, -0.05)), CENTER)   # side (+X)
render("ronye_side.png")
# head close-up: head center Blender (0, 0, 0.66), distance 1.1
aim(Vector((0.0, -1.15, 0.66)), Vector((0.0, 0.0, 0.66)))
render("ronye_head.png")

# --- posed shot: raise both arms out to the sides, bend elbows ---
arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode="POSE")


def rotate_bone_world(bone_name, axis, angle_deg):
    pb = arm.pose.bones[bone_name]
    bpy.context.view_layer.update()
    head = arm.matrix_world @ pb.head
    R = Matrix.Rotation(math.radians(angle_deg), 4, axis)
    T = Matrix.Translation(head)
    # pb.matrix is armature-space; armature has identity world matrix here
    pb.matrix = T @ R @ T.inverted() @ pb.matrix
    bpy.context.view_layer.update()


# arms hang along -Z (Blender up); rotating about the facing axis (Y)
# swings them out. L arm sits at +X so it takes -65 about Y, R arm +65.
rotate_bone_world("SKEL_L_UpperArm", Vector((0, 1, 0)), -65)
rotate_bone_world("SKEL_R_UpperArm", Vector((0, 1, 0)), 65)
# bend elbows forward (about world X through the elbow; forward is -Y)
rotate_bone_world("SKEL_L_Forearm", Vector((1, 0, 0)), -50)
rotate_bone_world("SKEL_R_Forearm", Vector((1, 0, 0)), -50)
bpy.ops.object.mode_set(mode="OBJECT")

aim(Vector((0.0, -3.4, -0.05)), CENTER)
render("ronye_posed.png")
print("ALL RENDERS DONE")
