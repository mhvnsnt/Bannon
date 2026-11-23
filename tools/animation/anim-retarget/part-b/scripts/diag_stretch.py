#!/usr/bin/env python3
"""diag_stretch.py — pose the (fusion-fixed) Viper GLB with ForeArm_L
90 deg and find the triangles that stretch the most (deformed area /
rest area). Prints the worst triangles' vertex indices, positions and
weights, so the fix can target exactly the verts that still wire.
Usage: blender -b --python diag_stretch.py -- --out <part-b dir>
"""
import argparse
import os
import sys

import bpy
from mathutils import Vector
import math

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--out", required=True)
args = p.parse_args(argv)
RIGS = os.path.join(args.out, "rigs")


def area(a, b, c):
    return ((b - a).cross(c - a)).length / 2.0


def main():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(
        filepath=os.path.join(RIGS, "viper_vpw2.glb"))
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    mesh = next(o for o in bpy.data.objects
                if o.type == "MESH"
                and any(m.type == "ARMATURE" for m in o.modifiers))
    me = mesh.data
    rest = [Vector(v.co) for v in me.vertices]
    # pose
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    pb = arm.pose.bones["ForeArm_L"]
    pb.rotation_mode = "XYZ"
    pb.rotation_euler = (0.0, 0.0, math.radians(90.0))
    bpy.ops.object.mode_set(mode="OBJECT")
    bpy.context.view_layer.update()
    deps = bpy.context.evaluated_depsgraph_get()
    ev = mesh.evaluated_get(deps)
    em = ev.data
    posed = [Vector(v.co) for v in em.vertices]
    # per-triangle stretch
    worst = []
    for poly in me.polygons:
        idx = poly.vertices
        if len(idx) != 3:
            continue
        a0 = area(rest[idx[0]], rest[idx[1]], rest[idx[2]])
        if a0 < 1e-8:
            continue
        a1 = area(posed[idx[0]], posed[idx[1]], posed[idx[2]])
        ratio = a1 / a0
        if ratio > 5.0:
            worst.append((ratio, idx, a0, a1))
    worst.sort(reverse=True)
    print(f"STRETCH: {len(worst)} triangles with area ratio > 5",
          flush=True)
    for ratio, idx, a0, a1 in worst[:15]:
        print(f"  ratio={ratio:.1f} rest_area={a0:.2e} verts={list(idx)}",
              flush=True)
        for i in idx:
            groups = [(mesh.vertex_groups[g.group].name,
                       round(g.weight, 2))
                      for g in me.vertices[i].groups]
            print(f"    v{i} rest={tuple(round(c,3) for c in rest[i])} "
                  f"posed={tuple(round(c,3) for c in posed[i])} "
                  f"groups={groups}", flush=True)
    print("STRETCH DONE")


main()
