#!/usr/bin/env python3
"""probe_weights.py — (1) identify the 42 verts with weight-sum off 1.0
in the native + source Bannon GLBs; (2) re-run the pose test with
PARENT-RELATIVE rotations (rotation_euler), fixing the absolute-matrix
bug in verify_rigs.py (children of posed bones were left at their rest
position, stretching finger/toe verts into wires).
Usage: blender -b --python probe_weights.py -- --out <part-b dir>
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
EV = os.path.join(args.out, "evidence")
RIGS = os.path.join(args.out, "rigs")
WS = "/home/hatch/workspace"


def probe_sums(path, tag):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    bad = []
    for o in meshes:
        for v in o.data.vertices:
            s = sum(g.weight for g in v.groups)
            if abs(s - 1.0) > 0.02:
                bad.append((o.name, v.index, s, len(v.groups),
                            tuple(round(c, 3) for c in v.co)))
    print(f"PROBE {tag}: {len(bad)} verts off 1.0", flush=True)
    for b in bad[:12]:
        print(f"  mesh={b[0]} idx={b[1]} sum={b[2]:.4f} ngroups={b[3]} "
              f"co={b[4]}", flush=True)
    if bad:
        sums = sorted(b[2] for b in bad)
        print(f"  sum range: {sums[0]:.4f} .. {sums[-1]:.4f}", flush=True)


def pose_test_render(path, tag, facing):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=path)
    arms = [o for o in bpy.data.objects if o.type == "ARMATURE"]
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    arm = arms[0]
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    # parent-relative bends about the bone's LOCAL Z (perpendicular to
    # the bone by construction, so always a bend, never a twist)
    for bname, ang in (("ForeArm_L", 90.0), ("Leg_L", 90.0),
                       ("Spine1", 20.0), ("Arm_R", -45.0),
                       ("Finger_L", 30.0), ("Toe_L", 30.0)):
        pb = arm.pose.bones.get(bname)
        if pb is None:
            print(f"  POSE2 {tag}: missing {bname}", flush=True)
            continue
        pb.rotation_mode = "XYZ"
        pb.rotation_euler = (0.0, 0.0, math.radians(ang))
        print(f"  POSE2 {tag}: {bname} local-Z {ang} deg", flush=True)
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
    dst = os.path.join(EV, f"pose2_{tag}_native.png")
    sc.render.filepath = dst
    bpy.ops.render.render(write_still=True)
    print(f"  rendered {dst}", flush=True)


def main():
    probe_sums(f"{RIGS}/bannon_vpw2.glb", "bannon NATIVE")
    probe_sums(f"{WS}/bannon-wave3e/assets/models/BANNON_repaired.glb",
               "bannon SOURCE")
    for tag, facing in (("bannon", Vector((1, 0, 0))),
                        ("viper", Vector((1, 0, 0))),
                        ("neville", Vector((0, -1, 0))),
                        ("ronye", Vector((0, -1, 0)))):
        kind = "vpw2" if tag in ("bannon", "viper") else "koc2"
        print(f"=== POSE2 {tag} ===", flush=True)
        pose_test_render(f"{RIGS}/{tag}_{kind}.glb", tag, facing)
    print("PROBE DONE")


main()
