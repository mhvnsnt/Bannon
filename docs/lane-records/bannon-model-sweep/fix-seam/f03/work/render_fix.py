#!/usr/bin/env python3
"""render_fix.py — idle-pose before/after renders for the F-S3 seam lane.

Same scene/pose as S1 render_pilot.py (real 2K26 idle frame, Cycles,
same lights/framing) at 768x1024, 24 samples, front + three-quarter.
Optional third view: a close-up detail camera aimed at a seam location
(passed as x,y,z in GLB posed coords; the scene-centering offset is
applied to it the same way as to the model).

Usage:
  blender -b --python render_fix.py -- <glb> <out_dir> <name> [x,y,z]
"""
import json
import math
import os
import sys

import bpy
from mathutils import Quaternion, Vector

POSE = json.load(open(os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws7/tools/idle_pose_2k26.json")))

argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB, OUT_DIR, NAME = argv[0], argv[1], argv[2]
DETAIL = None
if len(argv) > 3 and argv[3]:
    gx, gy, gz = (float(v) for v in argv[3].split(","))
    # glTF coords (Y-up) -> Blender coords (Z-up): (x, -z, y)
    DETAIL = Vector((gx, -gz, gy))
VIEWS = argv[4] if len(argv) > 4 else "all"

RES_X, RES_Y, SAMPLES = 768, 1024, 24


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
    return size, center


def add_camera(size, direction, name):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = RES_X / RES_Y
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    dist = max((size.z / 2 * 1.12) / math.tan(fov_v / 2),
               (max(size.x, size.y) / 2 * 1.12) / math.tan(fov_h / 2))
    cam.location = direction.normalized() * dist
    look_at(cam, Vector((0, 0, 0)))
    return cam


def add_detail_camera(target, name):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    direction = Vector((0.35, -1.0, 0.25)).normalized()
    cam.location = target + direction * 0.55
    look_at(cam, target)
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
    size, center = setup_scene(meshes)
    add_lights()
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = SAMPLES
    scene.cycles.use_denoising = False
    scene.render.resolution_x = RES_X
    scene.render.resolution_y = RES_Y
    scene.render.image_settings.file_format = "PNG"
    if VIEWS in ("all", "front"):
        add_camera(size, Vector((0.0, -1.0, 0.15)), "CamFront")
        scene.render.filepath = os.path.join(OUT_DIR, NAME + "_front.png")
        bpy.ops.render.render(write_still=True)
        print(f"rendered {NAME} front", flush=True)
    if VIEWS in ("all", "threeq"):
        add_camera(size, Vector((0.45, -1.0, 0.22)), "CamThreeQ")
        scene.render.filepath = os.path.join(OUT_DIR, NAME + "_threeq.png")
        bpy.ops.render.render(write_still=True)
        print(f"rendered {NAME} 3/4", flush=True)
    if DETAIL is not None and VIEWS in ("all", "detail"):
        add_detail_camera(DETAIL - center, "CamDetail")
        scene.render.filepath = os.path.join(OUT_DIR, NAME + "_detail.png")
        bpy.ops.render.render(write_still=True)
        print(f"rendered {NAME} detail", flush=True)


main()
