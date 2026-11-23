#!/usr/bin/env python3
"""flip_2k26.py — flip a 2K26 GLB's UPSIDE-DOWN skeleton right-side-up.

The 2K26 GLBs ship with an upside-down skeleton (J_Head at the knees,
J_Foot above the head) while the mesh is right-side-up, so any pose
explodes the mesh (bone heads 0.7-1.4 m from the mesh joints). This flips
every bone's head/tail (z' = -z + C, C=2.123: ankle ~0.05, hips ~1.036,
head ~1.725) with a per-bone L/R rule: char left = +X; a _L bone whose
head is at -X (wrong side — the LEGS were L/R-swapped in the original)
gets the Y-flip (x -> -x); a _L bone at +X (correct side — the ARMS)
keeps X (Z-reflection). The side test MUST use endswith("_L") /
endswith("_R"): a substring test ("_R" in name) misfires on "J_RingF*"
("_Ring" contains "_R") and "J_Collar_RBF_*" ("_RBF"), swapping the
left Ring fingers onto the right side (found 2026-11-21: J_RingF1_L
landed at -0.755, coincident with J_RingF1_R, 1.4 m from its wrist,
and its fingertip flew 2.7 m in the render).

FIX 2026-11-22 (perfect-rigs lane): the endswith-only test MISSED 46
bones whose side marker is MID-NAME ("*_L_stub", "*_R_stub",
"H_*_L_1/_2/_3", "H_Elbow_*_tw01/02", "H_*_L_OS1/OS01/OS02") — they
were never X-mirrored, so the leg ones (toe stubs, hip/knee helpers)
stayed on the WRONG side of the body (J_Toe_L_stub 0.457 m from its
foot instead of 0.253 m) and verts weighted to them swung into
0.8 m spikes in clip poses (the 0.4 m lever arm from stub head to
foot amplifies any rotation). The side test now also accepts "_L_"
and "_R_" (BOTH underscores): safe against "_Ring" ("_Ri"), "_RBF"
("_RB"), "_Root", "_Lat"/"_Leg" ("_La"/"_Le") — verified over all
175 joints: 67 L + 67 R + 41 center, none classified both.

Usage: blender -b --python flip_2k26.py -- <src.glb> <dst.glb>
"""
import bpy
import sys

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
SRC = argv[0] if len(argv) > 0 else \
    "/home/hatch/workspace/bannon-upgrade/assets/models/2k26/pac/pac_nxt_neville.glb"
DST = argv[1] if len(argv) > 1 else \
    "/home/hatch/workspace/anim-real-models/pac_nxt_neville_flipped.glb"
C = 2.123

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='EDIT')
n_swap = n_keep = 0
for eb in arm.data.edit_bones:
    h = eb.head; t = eb.tail
    name = eb.name
    # Side test: endswith ("_L"/"_R") OR mid-name ("_L_"/"_R_" with BOTH
    # underscores — safe against "_Ring"/"_RBF"/"_Root"/"_Lat"). The
    # endswith-only test missed 46 mid-name bones (stubs, H_ helpers),
    # leaving the leg ones on the wrong side (see docstring).
    is_L = name.endswith("_L") or "_L_" in name
    is_R = name.endswith("_R") or "_R_" in name
    if is_L and h.x < -0.01:
        swap = True
    elif is_R and h.x > 0.01:
        swap = True
    else:
        swap = False
    if swap:
        eb.head = (-h.x, h.y, -h.z + C)
        eb.tail = (-t.x, t.y, -t.z + C)
        n_swap += 1
    else:
        eb.head = (h.x, h.y, -h.z + C)
        eb.tail = (t.x, t.y, -t.z + C)
        n_keep += 1
bpy.ops.object.mode_set(mode='OBJECT')
print(f"flipped: {n_swap} swapped-X, {n_keep} preserved-X")
for n in ("J_Head", "J_Hips", "J_Foot_L", "J_Foot_R", "J_Shoulder_L",
          "J_Shoulder_R", "J_Wrist_L", "J_Wrist_R", "J_Knee_L",
          "J_RingF1_L", "J_RingF1_R", "J_IndexF1_L"):
    b = arm.data.bones[n]
    print(f"  {n}: head={[round(c, 3) for c in b.head_local]}")
bpy.ops.export_scene.gltf(filepath=DST, export_format='GLB')
print(f"exported {DST}")
