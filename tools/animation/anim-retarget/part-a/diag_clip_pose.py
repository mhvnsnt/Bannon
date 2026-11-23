#!/usr/bin/env python3
"""diag_clip_pose.py — find mesh verts far from any bone in a DRIVER-posed
frame (the actual clip pose, not the test pose).

The smoke render shows thin black lines at the boots that persist with
--no-ground, so they are mesh, not shadows. This script reproduces the
driver's f1 pose for the m1 VPW2 pair and lists every evaluated mesh
vertex >0.25 m from the nearest posed bone segment, with its dominant
vertex group — the same analysis as diag_spike.py, but in the real
clip pose.

Usage: blender -b --python diag_clip_pose.py -- <key_index>
"""
import os
import sys

import bpy
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "shared"))
import render_clip_blender_v3 as drv

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
KEY = int(argv[0]) if argv else 0

bpy.ops.wm.read_factory_settings(use_empty=True)

# parse_args() reads sys.argv after "--" — feed it the driver args.
sys.argv = ["blender", "--",
            "--glb", os.path.join(HERE, "bannon_2k26_clean.glb"),
            "--recv-glb", os.path.join(HERE, "viper_2k26_clean.glb"),
            "--clip", os.path.join(HERE,
                                  "vpw2-clips-2k26/german_suplex__P1.json"),
            "--recv", os.path.join(HERE,
                                  "vpw2-clips-2k26/german_suplex__P2.json"),
            "--out", os.path.join(HERE, "frames/diag/f"),
            "--cam-dist", "4.5", "--target-z", "1.1"]
args = drv.parse_args()
clip = drv.load_clip(args.clip)
recv_clip = drv.load_clip(args.recv)
arm = drv.import_glb(args.glb, "Attacker")
rig = drv.Rig(arm)
drivers = [drv.Driver(arm, rig, clip, (0, 0, 0))]
arm2 = drv.import_glb(args.recv_glb, "Receiver")
rig2 = drv.Rig(arm2, rot_override=rig.rot)
drivers.append(drv.Driver(arm2, rig2, recv_clip, Vector((0, 0, 0))))

# Replicate main()'s bake loop EXACTLY (all keys, shared dz, keyframed)
# — the single-key application may differ from the baked pose the
# renderer evaluates.
n_keys = max(len(clip["keys"]), len(recv_clip["keys"]))
for i in range(n_keys):
    k1 = clip["keys"][min(i, len(clip["keys"]) - 1)]
    k2 = recv_clip["keys"][min(i, len(recv_clip["keys"]) - 1)]
    frame = int(round(k1["t"] * 60)) + 1
    M1, j1 = drivers[0].pose_frame_for_key(k1)
    M2, j2 = drivers[1].pose_frame_for_key(k2)
    dz1 = drivers[0].grounding_dz(M1, j1, False)
    dz2 = drivers[1].grounding_dz(M2, j2, False)
    dz = max(dz1, dz2)
    for M in (M1, M2):
        for name in M:
            M[name].translation.z += dz
    drivers[0].apply(M1, frame)
    drivers[1].apply(M2, frame)
print(f"baked {n_keys} keys; analyzing frame {KEY + 1}")
bpy.context.scene.frame_set(KEY + 1)
bpy.context.view_layer.update()
print(f"IK clamps: {drivers[0].ik_clamps}/{drivers[0].ik_total} attacker, "
      f"{drivers[1].ik_clamps}/{drivers[1].ik_total} receiver")


def seg_dist(p, a, b):
    ab = b - a
    t = max(0.0, min(1.0, (p - a).dot(ab) / ab.dot(ab))) if ab.length > 1e-9 else 0.0
    return (p - (a + t * ab)).length


deps = bpy.context.evaluated_depsgraph_get()
for arm_obj, label in ((arm, "BANNON"), (arm2, "VIPER")):
    bones = []
    for pb in arm_obj.pose.bones:
        bones.append((pb.name, pb.head.copy(), pb.tail.copy()))
    for o in bpy.data.objects:
        if o.type != "MESH" or o.parent != arm_obj:
            continue
        ev = o.evaluated_get(deps)
        mesh = ev.data
        vgs = {g.index: g.name for g in o.vertex_groups}
        far = []
        for v in mesh.vertices:
            p = ev.matrix_world @ v.co
            d = min(seg_dist(p, a, b) for _, a, b in bones)
            if d > 0.25:
                best = max(v.groups, key=lambda g: g.weight, default=None)
                gn = vgs.get(best.group, "?") if best else "?"
                w = best.weight if best else 0.0
                far.append((d, tuple(round(c, 3) for c in p), gn, round(w, 2)))
        far.sort(reverse=True)
        print(f"{label} {o.name}: {len(far)} verts >0.25m from any posed "
              f"bone (of {len(mesh.vertices)})")
        for d, pos, gn, w in far[:15]:
            print(f"  d={d:.2f} pos={pos} dominant_vg={gn} w={w}")
