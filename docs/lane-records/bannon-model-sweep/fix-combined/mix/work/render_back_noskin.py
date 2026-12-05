#!/usr/bin/env python3
"""render_pilot.py — fast single-file idle renders for S1 threshold validation.

Same scene/pose as conv-ws7/tools/render_posed.py (real 2K26 idle frame,
Cycles, same lights/framing) but one GLB, 24 samples, 512x680 — fast
enough to fit a foreground exec window. Black seam wedges are visible
at any sample count; these renders decide the fix threshold, not beauty.

Usage:
  blender -b --python render_pilot.py -- <glb> <out_dir> <name>
"""
import json
import math
import os
import sys

import bpy
from mathutils import Quaternion, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
POSE = json.load(open(os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws7/tools/idle_pose_2k26.json")))

argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB, OUT_DIR, NAME = argv[0], argv[1], argv[2]


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def pose_model():
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        print("  IDLE: no armature — bind pose render", flush=True)
        return 0
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    applied = 0
    for name, tr in POSE["bones"].items():
        if name in pb:
            q = tr["q"]
            loc = tr["loc"]
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            pb[name].location = Vector((loc[0], loc[1], loc[2]))
            applied += 1
    bpy.context.view_layer.update()
    print(f"  IDLE: applied {applied} bones", flush=True)
    return applied


def setup_scene(meshes):
    bpy.context.view_layer.update()
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    return size


def add_camera(size, direction, name):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    dist = max((size.z / 2 * 1.12) / math.tan(fov_v / 2),
               (max(size.x, size.y) / 2 * 1.12) / math.tan(fov_h / 2))
    cam.location = direction.normalized() * dist
    look_at(cam, Vector((0, 0, 0)))
    return cam


def add_lights():
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    sun_data = bpy.data.lights.new("Key", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Key", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill_data = bpy.data.lights.new("Fill", "SUN")
    fill_data.energy = 1.0
    fill = bpy.data.objects.new("Fill", fill_data)
    bpy.context.scene.collection.objects.link(fill)
    fill.rotation_euler = (math.radians(70), 0, math.radians(-120))


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    bpy.ops.import_scene.gltf(filepath=GLB)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    pose_model()
    size = setup_scene(meshes)
    add_lights()
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 24
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"
    for o in bpy.context.scene.objects:
        if o.type == "MESH" and "_skin" in o.name:
            o.hide_render = True
    print("  hid skin meshes for speck test", flush=True)
    add_camera(size, Vector((0.0, -1.0, 0.15)), "CamFront")
    scene.render.filepath = os.path.join(OUT_DIR, NAME + "_idle_front.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {NAME} idle front", flush=True)
    add_camera(size, Vector((0.0, 1.0, 0.15)), "CamBack")
    scene.render.filepath = os.path.join(OUT_DIR, NAME + "_idle_back.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {NAME} idle back", flush=True)


main()
