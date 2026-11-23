#!/usr/bin/env python3
"""diag_spike.py — isolate the Bannon boot spike: import a clean GLB, pose
ONLY J_Knee_L +90 deg about local X, then find mesh verts far from every
posed bone segment and report their dominant vertex groups.

Usage: blender -b --python diag_spike.py -- <glb> [bone] [deg]
"""
import bpy
import math
import sys
from mathutils import Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
SRC = argv[0]
BONE = argv[1] if len(argv) > 1 else "J_Knee_L"
DEG = float(argv[2]) if len(argv) > 2 else 90.0

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"
          and o.name != "Icosphere"]

bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
if BONE == "full":
    poses = (("J_Shoulder_L", 45), ("J_Elbow_L", 90),
             ("J_Knee_L", 90), ("J_Spine2", 20))
else:
    poses = ((BONE, DEG),)
for bname, deg in poses:
    pb = arm.pose.bones[bname]
    pb.rotation_mode = "XYZ"
    pb.rotation_euler = (math.radians(deg), 0, 0)
    print(f"posed {bname} +{deg} deg")
bpy.context.view_layer.update()
bpy.ops.object.mode_set(mode='OBJECT')

# posed bone segments (world space)
segs = []
for b in arm.pose.bones:
    h = arm.matrix_world @ b.head
    t = arm.matrix_world @ b.tail
    segs.append((b.name, h, t))


def dist_to_seg(p, a, b):
    ab = b - a
    t = max(0.0, min(1.0, (p - a).dot(ab) / ab.dot(ab))) if ab.length_squared > 0 else 0.0
    return (p - (a + ab * t)).length


for o in meshes:
    deps = bpy.context.evaluated_depsgraph_get()
    ev = o.evaluated_get(deps)
    mesh = ev.data
    mw = ev.matrix_world
    far = []
    for v in mesh.vertices:
        p = mw @ v.co
        best = min((dist_to_seg(p, a, b), nm) for nm, a, b in segs)
        if best[0] > 0.25:
            # dominant vertex group
            groups = sorted(v.groups, key=lambda g: g.weight, reverse=True)
            vgname = o.vertex_groups[groups[0].group].name if groups else "?"
            far.append((best[0], tuple(round(c, 2) for c in p),
                        best[1], vgname,
                        round(groups[0].weight, 2) if groups else 0))
    far.sort(reverse=True)
    print(f"{o.name}: {len(far)} verts >0.25m from any posed bone "
          f"(of {len(mesh.vertices)})")
    for d, p, nb, vg, w in far[:15]:
        print(f"  d={d:.2f} pos={p} nearest_bone={nb} dominant_vg={vg} w={w}")
