#!/usr/bin/env python3
"""measure_rig.py — dump rig geometry + mesh bbox for one or more GLBs.

Usage (Blender):
  blender -b --python measure_rig.py -- --glb A.glb --glb B.glb --out out.json

Per GLB reports:
  * mesh bbox (skinned meshes only, world space, rest pose): size + center
  * armature object matrix (rotation/scale — catches upside-down armatures)
  * every bone: head_local, tail_local, length, parent
The segment-length / scale math happens in plain Python afterwards.
"""
import argparse
import json
import sys

import bpy
from mathutils import Vector


def parse_args():
    argv = sys.argv
    argv = argv[argv.index("--") + 1:] if "--" in argv else []
    p = argparse.ArgumentParser()
    p.add_argument("--glb", action="append", required=True)
    p.add_argument("--out", required=True)
    return p.parse_args(argv)


def measure_one(path):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    arms = [o for o in new if o.type == "ARMATURE"]
    if not arms:
        return {"path": path, "error": "no armature"}
    arm = arms[0]
    # drop unskinned junk meshes (2 m Icosphere proxy etc.)
    for o in list(new):
        if o.type == "MESH" and not any(m.type == "ARMATURE"
                                        for m in o.modifiers):
            bpy.data.objects.remove(o, do_unlink=True)
    # mesh bbox in world space (rest pose)
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    n_mesh = 0
    for o in bpy.data.objects:
        if o.type != "MESH":
            continue
        n_mesh += 1
        mw = o.matrix_world
        for c in o.bound_box:
            w = mw @ Vector(c)
            mn.x, mn.y, mn.z = min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)
            mx.x, mx.y, mx.z = max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)
    bones = {}
    for b in arm.data.bones:
        bones[b.name] = {
            "head": [round(v, 4) for v in b.head_local],
            "tail": [round(v, 4) for v in b.tail_local],
            "length": round(b.length, 4),
            "parent": b.parent.name if b.parent else None,
        }
    am = arm.matrix_world
    return {
        "path": path,
        "n_bones": len(bones),
        "n_meshes": n_mesh,
        "mesh_bbox_min": [round(v, 4) for v in mn],
        "mesh_bbox_max": [round(v, 4) for v in mx],
        "mesh_size": [round(mx.x - mn.x, 4), round(mx.y - mn.y, 4),
                      round(mx.z - mn.z, 4)],
        "arm_matrix_world": [[round(v, 4) for v in row] for row in am],
        "arm_location": [round(v, 4) for v in arm.location],
        "arm_scale": [round(v, 4) for v in arm.scale],
        "bones": bones,
    }


def main():
    args = parse_args()
    out = {}
    for path in args.glb:
        print(f"MEASURING {path}")
        out[path] = measure_one(path)
        print(f"  bones={out[path].get('n_bones')} "
              f"mesh_size={out[path].get('mesh_size')}")
    with open(args.out, "w") as f:
        json.dump(out, f, indent=1)
    print(f"wrote {args.out}")


if __name__ == "__main__":
    main()
