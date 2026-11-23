#!/usr/bin/env python3
"""Verify nakamura.glb: re-import, render bind pose + a posed arm (proves the rig deforms).
Usage: blender -b --python verify_glb_blender.py -- <glb> <out_bind.png> <out_pose.png>
"""
import math
import sys

import bpy
from mathutils import Vector

argv = sys.argv[sys.argv.index("--") + 1:]
glb, out_bind, out_pose = argv[0], argv[1], argv[2]

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete()
bpy.ops.import_scene.gltf(filepath=glb)

meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
print(f"imported: {len(meshes)} meshes, {len(arms)} armatures")
for a in arms:
    print(f"  armature {a.name}: {len(a.data.bones)} bones")
    for b in a.data.bones:
        print(f"    {b.name} parent={b.parent.name if b.parent else None}")
obj = meshes[0]
print(f"  mesh {obj.name}: {len(obj.data.vertices)} verts, "
      f"{len(obj.data.polygons)} tris, "
      f"{len(obj.vertex_groups)} vertex groups")
print(f"  modifiers: {[m.type for m in obj.modifiers]}")

# material + lights
mat = bpy.data.materials.new("koc2mat")
mat.use_nodes = True
bsdf = mat.node_tree.nodes["Principled BSDF"]
bsdf.inputs["Base Color"].default_value = (0.75, 0.72, 0.68, 1.0)
bsdf.inputs["Roughness"].default_value = 0.85
obj.data.materials.append(mat)
sun = bpy.data.lights.new("sun", "SUN")
sun.energy = 3.0
sun_obj = bpy.data.objects.new("sun", sun)
bpy.context.scene.collection.objects.link(sun_obj)
sun_obj.rotation_euler = (math.radians(45), math.radians(20), math.radians(30))
world = bpy.data.worlds["World"]
world.use_nodes = True
world.node_tree.nodes["Background"].inputs[0].default_value = (0.05, 0.05, 0.06, 1)
world.node_tree.nodes["Background"].inputs[1].default_value = 1.0

# camera (model is ~1.88 m tall, feet at z=0)
cam_data = bpy.data.cameras.new("cam")
cam_data.lens = 50
cam = bpy.data.objects.new("cam", cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
cam.location = (0, -4.5, 1.0)
d = Vector((0, 0, 1.0)) - cam.location
cam.rotation_euler = d.to_track_quat("-Z", "Z").to_euler()

scene = bpy.context.scene
scene.render.engine = "BLENDER_EEVEE"
scene.render.resolution_x = 960
scene.render.resolution_y = 960
scene.render.image_settings.file_format = "PNG"

# bind pose render
scene.render.filepath = out_bind
bpy.ops.render.render(write_still=True)
print("WROTE", out_bind)

# pose: raise the left arm (rotate left shoulder down 70 deg so the arm points up-ish)
arm = arms[0]
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode="POSE")
pb = arm.pose.bones.get("j3_shoulder_L")
if pb:
    # bone local Y is along the arm (twist); local Z swings it up/down
    pb.rotation_mode = "XYZ"
    pb.rotation_euler = (0, 0, math.radians(70))
    print("posed j3_shoulder_L +70deg about local Z")
pb2 = arm.pose.bones.get("j4_elbow_L")
if pb2:
    pb2.rotation_mode = "XYZ"
    pb2.rotation_euler = (0, 0, math.radians(40))
bpy.ops.object.mode_set(mode="OBJECT")
bpy.context.view_layer.update()
scene.render.filepath = out_pose
bpy.ops.render.render(write_still=True)
print("WROTE", out_pose)
