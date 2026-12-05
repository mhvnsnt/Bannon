#!/usr/bin/env python3
"""diag_pose_bones.py — import a GLB, apply the idle pose, print the posed
skeleton's arm-bone head positions + the posed mesh bbox.

Decides: skeleton wrong under pose (rig/pose mismatch -> render artifact)
vs skeleton fine but mesh stretched (weights/skin defect -> model defect).
Usage: blender -b --python diag_pose_bones.py -- <glb>
"""
import os, sys
import bpy
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import render_gap as rg

glb = sys.argv[sys.argv.index("--") + 1]
rg.clear_scene()
bpy.ops.import_scene.gltf(filepath=glb)
arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
print(f"armature: {arm.name}, bones: {len(arm.data.bones)}", flush=True)
# rest-pose bone heads (armature space)
for name in ("J_Shoulder_L", "J_Elbow_L", "J_Wrist_L", "J_MiddleF1_L",
             "J_Shoulder_R", "J_Elbow_R", "J_Wrist_R"):
    b = arm.data.bones.get(name)
    if b:
        print(f"REST {name}: head={tuple(round(v, 3) for v in b.head_local)} "
              f"tail={tuple(round(v, 3) for v in b.tail_local)} "
              f"len={b.length:.3f}", flush=True)
rg.pose_model(arm)
bpy.context.view_layer.update()
for name in ("J_Shoulder_L", "J_Elbow_L", "J_Wrist_L", "J_MiddleF1_L",
             "J_MiddleF3_L", "J_Shoulder_R", "J_Elbow_R", "J_Wrist_R",
             "J_Hips", "J_Head"):
    pb = arm.pose.bones.get(name)
    if pb:
        h = arm.matrix_world @ pb.head
        t = arm.matrix_world @ pb.tail
        print(f"POSED {name}: head={tuple(round(v, 3) for v in h)} "
              f"tail={tuple(round(v, 3) for v in t)}", flush=True)
# posed mesh bbox (depsgraph evaluated)
deps = bpy.context.evaluated_depsgraph_get()
xs, ys, zs = [], [], []
for o in bpy.context.scene.objects:
    if o.type != "MESH":
        continue
    ev = o.evaluated_get(deps)
    me = ev.to_mesh()
    mw = ev.matrix_world
    for v in me.vertices:
        p = mw @ v.co
        xs.append(p.x); ys.append(p.y); zs.append(p.z)
    ev.to_mesh_clear()
print(f"POSED MESH BBOX x[{min(xs):.2f},{max(xs):.2f}] "
      f"y[{min(ys):.2f},{max(ys):.2f}] z[{min(zs):.2f},{max(zs):.2f}]", flush=True)
