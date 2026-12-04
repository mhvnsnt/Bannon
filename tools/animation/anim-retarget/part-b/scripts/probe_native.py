#!/usr/bin/env python3
"""probe_native.py — dump everything the native-rig build needs, per GLB:
  * every bone (head/tail/parent, armature space)
  * per-mesh vertex groups (which bones carry weights, n_verts, max w)
  * foot measurements (sole height, toe-tip extent, from foot-weighted verts)
  * fingertip extent (from finger-weighted verts)
  * facing (eye-based + foot-based, driver logic)
  * mesh bbox
Usage (Blender):
  blender -b --python probe_native.py -- --glb A.glb --tag a --out dir/
"""
import argparse
import json
import math
import os
import sys

import bpy
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--glb", action="append", required=True)
p.add_argument("--tag", action="append", required=True)
p.add_argument("--out", required=True)
args = p.parse_args(argv)
os.makedirs(args.out, exist_ok=True)


def probe_one(path):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    arms = [o for o in new if o.type == "ARMATURE"]
    arm = arms[0]
    for o in list(new):
        if o.type == "MESH" and not any(m.type == "ARMATURE"
                                        for m in o.modifiers):
            bpy.data.objects.remove(o, do_unlink=True)
    bones = arm.data.bones
    out = {"path": path, "n_bones": len(bones),
           "arm_location": [round(v, 4) for v in arm.location],
           "bones": {},
           "meshes": {},
           "mesh_bbox": None}
    for b in bones:
        out["bones"][b.name] = {
            "head": [round(v, 4) for v in b.head_local],
            "tail": [round(v, 4) for v in b.tail_local],
            "length": round(b.length, 4),
            "parent": b.parent.name if b.parent else None,
        }
    # facing: eye-based if eyes exist else foot-based (driver logic)
    eye_pairs = [("J_Eye_L", "J_Eye_R"), ("FB_L_Eye", "FB_R_Eye")]
    head_bone = None
    for n in ("mixamorig:Head", "J_Head", "SKEL_Head"):
        if n in bones:
            head_bone = n
            break
    fwd_eye = None
    for pair in eye_pairs:
        if all(n in bones for n in pair):
            mid = (Vector(bones[pair[0]].head_local)
                   + Vector(bones[pair[1]].head_local)) / 2
            d = mid - Vector(bones[head_bone].head_local)
            d.z = 0
            if d.length > 1e-4:
                fwd_eye = d.normalized()
            break
    fwd_foot = Vector((0, 0, 0))
    for b in bones:
        if "oot" in b.name and "Toe" not in b.name and "IK" not in b.name:
            d = Vector(b.tail_local) - Vector(b.head_local)
            d.z = 0
            fwd_foot += d
    fwd_foot = (fwd_foot.normalized() if fwd_foot.length > 1e-6
                else Vector((0, 1, 0)))
    out["facing_eye"] = ([round(v, 3) for v in fwd_eye]
                         if fwd_eye else None)
    out["facing_foot"] = [round(v, 3) for v in fwd_foot]
    # meshes + vertex groups + measurements
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    foot_verts = []   # (co, mesh) weighted to a foot/toe bone
    finger_verts = []  # weighted to a finger bone
    for o in bpy.data.objects:
        if o.type != "MESH":
            continue
        mw = o.matrix_world
        for c in o.bound_box:
            w = mw @ Vector(c)
            mn.x, mn.y, mn.z = min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)
            mx.x, mx.y, mx.z = max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)
        groups = {}
        # vertex -> groups (only nonzero weights)
        for v in o.data.vertices:
            for g in v.groups:
                name = o.vertex_groups[g.group].name
                e = groups.setdefault(name, [0, 0.0, 0.0])
                e[0] += 1
                e[1] = max(e[1], g.weight)
                e[2] += g.weight
        out["meshes"][o.name] = {
            "n_verts": len(o.data.vertices),
            "groups": {k: {"n": v[0], "max": round(v[1], 3),
                           "sum": round(v[2], 1)}
                       for k, v in sorted(groups.items())},
        }
        # foot / finger vertex positions (world == armature space here)
        for v in o.data.vertices:
            names = {o.vertex_groups[g.group].name: g.weight
                     for g in v.groups if g.weight > 0.05}
            co = mw @ v.co
            if any("oot" in n or "Toe" in n for n in names):
                foot_verts.append((co, o.name, max(names.values())))
            if any("inger" in n or n.startswith("bone_") or
                   ("F0" in n or "F1" in n or "F2" in n or "F3" in n)
                   for n in names):
                finger_verts.append((co, o.name))
    out["mesh_bbox"] = {"min": [round(v, 4) for v in mn],
                        "max": [round(v, 4) for v in mx],
                        "size": [round(mx[i] - mn[i], 4) for i in range(3)]}
    if foot_verts:
        zs = [c.z for c, _, _ in foot_verts]
        fwd = fwd_eye if fwd_eye is not None else fwd_foot
        along = [Vector(c).dot(fwd) for c, _, _ in foot_verts]
        out["foot_verts"] = {"n": len(foot_verts),
                             "min_z": round(min(zs), 4),
                             "max_fwd": round(max(along), 4),
                             "min_fwd": round(min(along), 4)}
    if finger_verts:
        out["finger_verts"] = {"n": len(finger_verts)}
    return out


for path, tag in zip(args.glb, args.tag):
    print(f"PROBING {tag}: {path}", flush=True)
    res = probe_one(path)
    dst = os.path.join(args.out, f"probe_{tag}.json")
    with open(dst, "w") as f:
        json.dump(res, f, indent=1)
    print(f"  bones={res['n_bones']} meshes={len(res['meshes'])} "
          f"bbox={res['mesh_bbox']['size']} "
          f"facing_eye={res['facing_eye']} facing_foot={res['facing_foot']} "
          f"foot={res.get('foot_verts')} -> {dst}", flush=True)
print("PROBE DONE")
