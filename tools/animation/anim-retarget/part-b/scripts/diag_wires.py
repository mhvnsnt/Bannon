#!/usr/bin/env python3
"""diag_wires.py — find the vertices forming the wires in Viper's pose2
render: pose ONLY ForeArm_L 90 deg, evaluate the deformed mesh, and
report verts near the hand that barely moved (stayed at rest) with
their vertex groups + weights. Bannon is the control (no wires).
Usage: blender -b --python diag_wires.py -- --out <part-b dir>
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


def diagnose(tag):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(
        filepath=os.path.join(RIGS, f"{tag}_vpw2.glb"))
    arm = next(o for o in bpy.data.objects if o.type == "ARMATURE")
    mesh = next(o for o in bpy.data.objects
                if o.type == "MESH"
                and any(m.type == "ARMATURE" for m in o.modifiers))
    wrist = Vector(arm.data.bones["Hand_L"].head_local)
    # pose only the left forearm
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    pb = arm.pose.bones["ForeArm_L"]
    pb.rotation_mode = "XYZ"
    pb.rotation_euler = (0.0, 0.0, math.radians(90.0))
    bpy.ops.object.mode_set(mode="OBJECT")
    bpy.context.view_layer.update()
    dg = bpy.context.evaluated_depsgraph_get()
    ev = mesh.evaluated_get(dg)
    rest = mesh.data.vertices
    posed = ev.data.vertices
    # verts near the left wrist at rest that barely moved
    stuck = []
    moved = []
    for v0, v1 in zip(rest, posed):
        d = (v1.co - v0.co).length
        if (v0.co - wrist).length < 0.20:
            if d < 0.05:
                stuck.append((v0, d))
            else:
                moved.append((v0, d))
    print(f"DIAG {tag}: {len(stuck)} near-wrist verts STUCK (<0.05 m), "
          f"{len(moved)} moved", flush=True)
    for v0, d in stuck[:15]:
        gs = [(mesh.vertex_groups[g.group].name, round(g.weight, 3))
              for g in v0.groups]
        print(f"  idx={v0.index} disp={d:.3f} co="
              f"{tuple(round(c, 3) for c in v0.co)} groups={gs}",
              flush=True)
    # also: the largest displacements anywhere (the wire stretch)
    disp = sorted(((v1.co - v0.co).length for v0, v1 in zip(rest, posed)),
                  reverse=True)
    print(f"  max displacements: {[round(x, 3) for x in disp[:5]]}",
          flush=True)


def main():
    diagnose("viper")
    diagnose("bannon")
    print("DIAG DONE")


main()
