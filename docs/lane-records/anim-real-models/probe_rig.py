#!/usr/bin/env python3
"""probe_rig.py — import a GLB in Blender and print armature facts:
bone head/tail/parent (armature space), foot-bone facing, eye-vs-head
offset (true front), mesh bbox. Run inside Blender:
  blender -b --python probe_rig.py -- --glb <path> [--bones a,b,c]
"""
import argparse
import sys

import bpy
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
p = argparse.ArgumentParser()
p.add_argument("--glb", required=True)
p.add_argument("--bones", default="")
args = p.parse_args(argv)

bpy.ops.wm.read_factory_settings(use_empty=True)
before = set(bpy.data.objects)
bpy.ops.import_scene.gltf(filepath=args.glb)
new = [o for o in bpy.data.objects if o not in before]
arms = [o for o in new if o.type == "ARMATURE"]
print(f"GLB {args.glb}: {len(arms)} armature(s), "
      f"{len([o for o in new if o.type == 'MESH'])} mesh(es)")
arm = arms[0]
print(f"ARMATURE {arm.name} at {tuple(round(v, 3) for v in arm.location)} "
      f"rot {tuple(round(v, 3) for v in arm.rotation_euler)} "
      f"scale {tuple(round(v, 3) for v in arm.scale)}")
bones = arm.data.bones
print(f"BONES: {len(bones)}")
want = set(args.bones.split(",")) if args.bones else None
for b in bones:
    if want and b.name not in want:
        continue
    par = b.parent.name if b.parent else None
    print(f"  {b.name}: head={tuple(round(v, 3) for v in b.head_local)} "
          f"tail={tuple(round(v, 3) for v in b.tail_local)} "
          f"len={b.length:.3f} parent={par} "
          f"connected={b.use_connect}")

# foot-bone facing (driver's method): avg foot-bone dir, flattened to XY
fwd = Vector((0, 0, 0))
for nm in [n for n in bones if "oot" in n.name and "IK" not in n.name
           and "Toe" not in n.name and "PH_" not in n.name]:
    d = Vector(nm.tail_local) - Vector(nm.head_local)
    d.z = 0
    fwd += d
    print(f"  FOOTDIR {nm.name}: {tuple(round(v, 3) for v in d)}")
if fwd.length > 1e-6:
    fwd.normalize()
    print(f"  FOOT-FWD (XY): {tuple(round(v, 3) for v in fwd)}")
else:
    print("  FOOT-FWD: none")

# eye-vs-head offset = true front
def bone(n):
    return bones.get(n)

head = None
for n in ("mixamorig:Head", "Head", "J_Head", "SKEL_Head"):
    if bone(n):
        head = bone(n)
        break
eyes = [b for b in bones if "Eye" in b.name and "Brow" not in b.name
        and "Lid" not in b.name]
if head and eyes:
    for e in eyes:
        off = Vector(e.head_local) - Vector(head.head_local)
        print(f"  EYE {e.name} offset from head: "
              f"{tuple(round(v, 3) for v in off)}")

# mesh bbox in armature space (world == armature space here)
mins = [1e9] * 3
maxs = [-1e9] * 3
for o in new:
    if o.type != "MESH":
        continue
    for c in o.bound_box:
        w = o.matrix_world @ Vector(c)
        for i in range(3):
            mins[i] = min(mins[i], w[i])
            maxs[i] = max(maxs[i], w[i])
print(f"  MESH BBOX min={tuple(round(v, 3) for v in mins)} "
      f"max={tuple(round(v, 3) for v in maxs)} "
      f"size={tuple(round(maxs[i] - mins[i], 3) for i in range(3))}")
