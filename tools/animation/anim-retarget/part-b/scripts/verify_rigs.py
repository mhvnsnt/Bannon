#!/usr/bin/env python3
"""verify_rigs.py — check the re-skinned native GLBs:
  1. bone list + vertex groups are native-only; every vertex's weights
     sum to ~1.0.
  2. rest render of the re-skinned GLB vs the source GLB (same camera)
     — the mesh must look identical.
  3. pose test: bend elbow 90 / knee 90 / spine 20 / shoulder 45 /
     finger 30 / toe 30 on the re-skinned GLB — the mesh must follow
     cleanly, no explosions, no detached pieces.
Outputs: part-b/evidence/{rest,pose}_<tag>_{native,orig}.png + stdout.
Usage: blender -b --python verify_rigs.py -- --out <part-b dir>
"""
import argparse
import math
import os
import sys

import bpy
from mathutils import Matrix, Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
EV = os.path.join(args.out, "evidence")
RIGS = os.path.join(args.out, "rigs")
WS = "/home/hatch/workspace"
MODELS = {
    "bannon": (f"{WS}/bannon-wave3e/assets/models/BANNON_repaired.glb",
               f"{RIGS}/bannon_vpw2.glb", Vector((1, 0, 0))),
    "viper": (f"{WS}/bannon-wave3e/assets/models/VIPER.glb",
              f"{RIGS}/viper_vpw2.glb", Vector((1, 0, 0))),
    "neville": (f"{WS}/anim-real-models/pac_nxt_neville_flipped.glb",
                f"{RIGS}/neville_koc2.glb", Vector((0, -1, 0))),
    "ronye": (f"{WS}/bannon-gta-convert/out/ronye.glb",
              f"{RIGS}/ronye_koc2.glb", Vector((0, -1, 0))),
}


def setup_render(tag):
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.render.resolution_x = 640
    scene.render.resolution_y = 480
    scene.render.resolution_percentage = 100
    scene.eevee.taa_render_samples = 32
    scene.render.film_transparent = False
    world = bpy.data.worlds.new("W")
    scene.world = world
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (
        0.55, 0.55, 0.58, 1.0)
    world.node_tree.nodes["Background"].inputs[1].default_value = 1.0


def add_lights():
    sun = bpy.data.lights.new("sun", "SUN")
    sun.energy = 3.0
    o = bpy.data.objects.new("sun", sun)
    bpy.context.scene.collection.objects.link(o)
    o.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill = bpy.data.lights.new("fill", "SUN")
    fill.energy = 1.0
    o2 = bpy.data.objects.new("fill", fill)
    bpy.context.scene.collection.objects.link(o2)
    o2.rotation_euler = (math.radians(120), 0, math.radians(210))


def frame_camera(meshes, facing):
    mn = Vector((1e9,) * 3)
    mx = Vector((-1e9,) * 3)
    for o in meshes:
        for c in o.bound_box:
            w = o.matrix_world @ Vector(c)
            mn = Vector(map(min, mn, w))
            mx = Vector(map(max, mx, w))
    center = (mn + mx) / 2
    size = (mx - mn).length
    cam_pos = center + facing * (size * 1.6) + Vector((0, 0, size * 0.15))
    cam = bpy.data.cameras.new("cam")
    cam.lens = 50
    co = bpy.data.objects.new("cam", cam)
    bpy.context.scene.collection.objects.link(co)
    co.location = cam_pos
    d = (center - cam_pos).normalized()
    co.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.camera = co
    return center


def check_weights(meshes):
    bad = 0
    for o in meshes:
        for v in o.data.vertices:
            s = sum(g.weight for g in v.groups)
            if abs(s - 1.0) > 0.02:
                bad += 1
    return bad


def pose_bone_world(pb, axis, angle_deg):
    """Rotate a pose bone about a WORLD axis through its head."""
    H = Vector(pb.bone.head_local)
    R = Matrix.Rotation(math.radians(angle_deg), 4, axis)
    pb.matrix = (Matrix.Translation(H) @ R @ Matrix.Translation(-H)
                 @ pb.bone.matrix_local)


def pose_test(arm, facing):
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    up = Vector((0, 0, 1))
    tests = [("ForeArm_L", 90.0), ("Leg_L", 90.0), ("Spine1", 20.0),
             ("Arm_R", -45.0), ("Finger_L", 30.0), ("Toe_L", 30.0)]
    for bname, ang in tests:
        pb = arm.pose.bones.get(bname)
        if pb is None:
            print(f"  POSE: missing bone {bname}", flush=True)
            continue
        D = (Vector(pb.bone.tail_local)
             - Vector(pb.bone.head_local)).normalized()
        axis = D.cross(facing)
        if axis.length < 0.1:
            axis = D.cross(up)
        axis.normalize()
        pose_bone_world(pb, axis, ang)
        print(f"  POSE: {bname} rotated {ang} deg about "
              f"{tuple(round(x, 2) for x in axis)}", flush=True)
    bpy.ops.object.mode_set(mode="OBJECT")


def render_one(src, dst, tag, facing, pose=False):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=src)
    arms = [o for o in bpy.data.objects if o.type == "ARMATURE"]
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    if arms:
        print(f"  bones({len(arms[0].data.bones)}): "
              f"{sorted(b.name for b in arms[0].data.bones)}",
              flush=True)
    groups = set()
    for o in meshes:
        groups |= {vg.name for vg in o.vertex_groups}
    print(f"  vertex groups({len(groups)}): {sorted(groups)}",
          flush=True)
    bad = check_weights(meshes)
    print(f"  verts with weight-sum off 1.0 by >0.02: {bad}", flush=True)
    if pose and arms:
        pose_test(arms[0], facing)
    setup_render(tag)
    add_lights()
    frame_camera(meshes, facing)
    bpy.context.scene.render.filepath = dst
    bpy.ops.render.render(write_still=True)
    print(f"  rendered {dst}", flush=True)


def main():
    for tag, (src, native, facing) in MODELS.items():
        print(f"=== {tag}: SOURCE rest ===", flush=True)
        render_one(src, os.path.join(EV, f"rest_{tag}_orig.png"),
                   tag, facing, pose=False)
        print(f"=== {tag}: NATIVE rest ===", flush=True)
        render_one(native, os.path.join(EV, f"rest_{tag}_native.png"),
                   tag, facing, pose=False)
        print(f"=== {tag}: NATIVE pose test ===", flush=True)
        render_one(native, os.path.join(EV, f"pose_{tag}_native.png"),
                   tag, facing, pose=True)
    print("VERIFY DONE")


main()
