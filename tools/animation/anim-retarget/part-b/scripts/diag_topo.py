#!/usr/bin/env python3
"""diag_topo.py — are Viper's UpLeg-weighted verts near the hand THUMB
verts (connected to the hand mesh) or THIGH verts (connected to the
thigh)? Follows the mesh edges from the stray verts and reports what
their neighbours are weighted to. Also isolates the wire: renders
Viper with (a) ForeArm_L only, (b) Finger_L only, to see which pose
produces the wires.
Usage: blender -b --python diag_topo.py -- --out <part-b dir>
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
STRAY = [490, 491, 492, 493, 494, 497, 498, 499, 500, 501, 502, 503,
         505]


def topology():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(
        filepath=os.path.join(RIGS, "viper_vpw2.glb"))
    mesh = next(o for o in bpy.data.objects
                if o.type == "MESH"
                and any(m.type == "ARMATURE" for m in o.modifiers))
    # edge adjacency
    nbrs = {}
    for e in mesh.data.edges:
        nbrs.setdefault(e.vertices[0], set()).add(e.vertices[1])
        nbrs.setdefault(e.vertices[1], set()).add(e.vertices[0])
    for idx in STRAY[:6]:
        v = mesh.data.vertices[idx]
        own = [(mesh.vertex_groups[g.group].name, round(g.weight, 2))
               for g in v.groups]
        nb_groups = {}
        for n in nbrs.get(idx, ()):
            for g in mesh.data.vertices[n].groups:
                nm = mesh.vertex_groups[g.group].name
                nb_groups[nm] = nb_groups.get(nm, 0) + 1
        print(f"TOPO idx={idx} co={tuple(round(c,3) for c in v.co)} "
              f"own={own} neighbour-groups={nb_groups}", flush=True)


def render_isolation(tag, poses):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(
        filepath=os.path.join(RIGS, "viper_vpw2.glb"))
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    meshes = [o for o in bpy.data.objects if o.type == "MESH"]
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    for bname, ang in poses:
        pb = arm.pose.bones[bname]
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
    facing = Vector((1, 0, 0))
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
    dst = os.path.join(EV, f"diag_{tag}.png")
    sc.render.filepath = dst
    bpy.ops.render.render(write_still=True)
    print(f"  rendered {dst}", flush=True)


def main():
    topology()
    print("=== isolation: ForeArm_L only ===", flush=True)
    render_isolation("viper_forearm_only", [("ForeArm_L", 90.0)])
    print("=== isolation: Finger_L only ===", flush=True)
    render_isolation("viper_finger_only", [("Finger_L", 30.0)])
    print("TOPO DONE")


main()
