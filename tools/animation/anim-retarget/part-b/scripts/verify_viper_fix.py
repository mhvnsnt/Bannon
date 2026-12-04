#!/usr/bin/env python3
"""verify_viper_fix.py — re-run the pose2 test + a rest render on the
fusion-fixed viper_vpw2.glb. Same pose as probe_weights.py.
Writes evidence/pose2_viper_fixed.png + evidence/rest_viper_fixed.png.
Usage: blender -b --python verify_viper_fix.py -- --out <part-b dir>
"""
import argparse
import math
import os
import sys

import bpy
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")
EV = os.path.join(args.out, "evidence")
POSE = (("ForeArm_L", 90.0), ("Leg_L", 90.0), ("Spine1", 20.0),
        ("Arm_R", -45.0), ("Finger_L", 30.0), ("Toe_L", 30.0))


def render(path, tag, poses, facing):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    if poses:
        bpy.context.view_layer.objects.active = arm
        bpy.ops.object.mode_set(mode="POSE")
        for bname, ang in poses:
            pb = arm.pose.bones.get(bname)
            pb.rotation_mode = "XYZ"
            pb.rotation_euler = (0.0, 0.0, math.radians(ang))
        bpy.ops.object.mode_set(mode="OBJECT")
    sc = bpy.context.scene
    sc.render.engine = "BLENDER_EEVEE"
    sc.render.resolution_x = 640
    sc.render.resolution_y = 480
    sc.eevee.taa_render_samples = 32
    world = bpy.data.worlds.new("W")
    sc.world = world
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (
        0.55, 0.55, 0.58, 1.0)
    sun = bpy.data.lights.new("sun", "SUN")
    sun.energy = 3.0
    o = bpy.data.objects.new("sun", sun)
    sc.collection.objects.link(o)
    o.rotation_euler = (math.radians(50), 0, math.radians(30))
    mn = Vector((1e9,) * 3)
    mx = Vector((-1e9,) * 3)
    for o in meshes:
        for c in o.bound_box:
            w = o.matrix_world @ Vector(c)
            mn = Vector(map(min, mn, w))
            mx = Vector(map(max, mx, w))
    center = (mn + mx) / 2
    size = (mx - mn).length
    cam = bpy.data.cameras.new("cam")
    cam.lens = 50
    co = bpy.data.objects.new("cam", cam)
    sc.collection.objects.link(co)
    co.location = center + facing * (size * 1.6) + Vector((0, 0, size * 0.15))
    co.rotation_euler = (center - co.location).to_track_quat(
        "-Z", "Y").to_euler()
    sc.camera = co
    dst = os.path.join(EV, f"{tag}.png")
    sc.render.filepath = dst
    bpy.ops.render.render(write_still=True)
    print(f"  rendered {dst}", flush=True)


def main():
    path = os.path.join(RIGS, "viper_vpw2.glb")
    render(path, "rest_viper_fixed", None, Vector((1, 0, 0)))
    render(path, "pose2_viper_fixed", POSE, Vector((1, 0, 0)))
    print("VERIFY FIX DONE")


main()
