#!/usr/bin/env python3
"""flip_2k26.py — flip a 2K26 GLB's UPSIDE-DOWN skeleton right-side-up.

The pre-#264 converter read bone rest Eulers as XYZ instead of ZYX and
built every skeleton upside-down (J_Head at the knees, J_Foot above the
head) while the mesh is right-side-up, so any pose explodes the mesh
(bone heads 0.7-1.4 m from the mesh joints). This flips every bone's
head/tail (z' = -z + C in Blender space) with a per-bone L/R rule: char
left = +X; a _L bone whose head is at -X (wrong side — the LEGS were
L/R-swapped in the original) gets the X-swap (x -> -x); a _L bone at +X
(correct side — the ARMS) keeps X (Z-reflection only).

THE SIDE RULE (fixed 2026-11-22, bone-twist lane): a bone is LEFT if its
name ends with "_L" OR contains "_L_" mid-name, and RIGHT likewise
("_R" / "_R_"). The old endswith-only rule missed 46 mid-name bones
(*_L_stub, H_*_L_* helpers) and left toe stubs 0.457 m from the foot on
the wrong side. A bare substring test ("_R" in name) is still WRONG: it
misfires on "J_RingF*" ("_Ring" contains "_R") and "J_Collar_RBF_*"
("_RBF") — the "_L_"/"_R_" token (underscore on BOTH sides, or at the
end) is what distinguishes a side marker from "_Ring"/"_RBF".

THE CONSTANT C (fixed 2026-11-22): C is derived PER FILE as 2x the
J_Hips head height — the inversion is a reflection about the hips plane
(measured on re-converted Benoit/Miz: old_y + new_y = 2.174 = 2 x 1.087
for head, hips, knees and feet). The old hardcoded C=2.123 was
PAC-specific and put every other character's skeleton ~5 cm low.

THE ORIGIN ANCHORS (fixed 2026-11-22): bones whose head sits at the
origin in the source (`vector`, `J_Root`, `J_anim_origin`, `J_Opponent`,
`J_FootIK_L/R`, `J_Dock`, `J_Cam_Offset`, `J_Cam1/2` + fov) are NOT
flipped — the Euler error never moved them (they sit at exactly 0,0,0
in BOTH the inverted and the correct skeleton), so flipping would fling
them 2.17 m up. `J_Root` is the skeleton root and carries clip root
motion; `J_FootIK_*` are IK targets. The skip rule is positional (head
within 5 cm of the origin), not by name, so it holds across rig
variants: the lowest real body bone in an inverted skeleton is the eye
at ~0.33 m, so the separation is clean. Skipped bones keep head AND
tail untouched.

APPROXIMATION — READ THIS: the inversion is a rotation error, not a
pure reflection, so the flip is exact for the spine/legs (head/hips
within 1 mm of a re-conversion, feet within 6 cm) but leaves a residual
down the arm chains that no reflection recovers (measured vs a
re-conversion of the same file: median joint error 1.9 cm, p90 24.8 cm,
worst the fingertip F3 stubs at ~33 cm). RE-CONVERT from the source
.mcd/.mdl with the fixed converter whenever the sources exist — the
flip is the repair path for GLBs whose sources are gone (grafts like
Kray-Z, hand-built merges).
Verify every flipped GLB with tools/rigging/auto-rig/
check_flip_symptoms.py (side + toe-stub + stub-weight + hand-thigh +
face-spread) and the A9 gate check.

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


def side(name):
    """'L' / 'R' / None. Mid-name aware: '_L_'/'_R_' tokens count, but
    '_Ring' and '_RBF' do not (no trailing underscore)."""
    is_L = name.endswith("_L") or "_L_" in name
    is_R = name.endswith("_R") or "_R_" in name
    if is_L and not is_R:
        return "L"
    if is_R and not is_L:
        return "R"
    return None


bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='EDIT')

# C from the hips: the inversion mirrors about the hips plane.
hips = arm.data.edit_bones.get("J_Hips")
if hips is None:
    raise SystemExit("flip_2k26: no J_Hips — not a 2K26 rig, refusing")
C = 2.0 * hips.head.z
print(f"flip_2k26: J_Hips z={hips.head.z:.3f} -> C={C:.3f}")

n_swap = n_keep = n_swap_mid = n_skip = 0
for eb in arm.data.edit_bones:
    h = eb.head
    t = eb.tail
    # Origin anchors are NOT flipped (see docstring): the Euler error
    # never moved them, so flipping would fling them 2.17 m up. The
    # lowest real body bone in an inverted skeleton is the eye at
    # ~0.33 m, so 5 cm separates cleanly. Un-connect first: a connected
    # child would drag its parent's tail along.
    eb.use_connect = False
    if h.length < 0.05:
        n_skip += 1
        continue
    s = side(eb.name)
    mid = ("_L_" in eb.name or "_R_" in eb.name) and not (
        eb.name.endswith("_L") or eb.name.endswith("_R"))
    if (s == "L" and h.x < -0.01) or (s == "R" and h.x > 0.01):
        swap = True
    else:
        swap = False
    if swap:
        eb.head = (-h.x, h.y, -h.z + C)
        eb.tail = (-t.x, t.y, -t.z + C)
        n_swap += 1
        if mid:
            n_swap_mid += 1
    else:
        eb.head = (h.x, h.y, -h.z + C)
        eb.tail = (t.x, t.y, -t.z + C)
        n_keep += 1
bpy.ops.object.mode_set(mode='OBJECT')
print(f"flipped: {n_swap} swapped-X ({n_swap_mid} mid-name), "
      f"{n_keep} preserved-X, {n_skip} origin anchors skipped")
for n in ("J_Head", "J_Hips", "J_Foot_L", "J_Foot_R", "J_Shoulder_L",
          "J_Shoulder_R", "J_Wrist_L", "J_Wrist_R", "J_Knee_L",
          "J_RingF1_L", "J_RingF1_R", "J_IndexF1_L",
          "J_Toe_L_stub", "J_Toe_R_stub"):
    b = arm.data.bones.get(n)
    if b is not None:
        print(f"  {n}: head={[round(c, 3) for c in b.head_local]}")
# toe-stub verification: each stub nearer its OWN foot than the other
import mathutils  # noqa: E402
for stub, own, other in (("J_Toe_L_stub", "J_Foot_L", "J_Foot_R"),
                         ("J_Toe_R_stub", "J_Foot_R", "J_Foot_L")):
    sb = arm.data.bones.get(stub)
    ob = arm.data.bones.get(own)
    xb = arm.data.bones.get(other)
    if sb is not None and ob is not None and xb is not None:
        d_own = (sb.head_local - ob.head_local).length
        d_other = (sb.head_local - xb.head_local).length
        flag = "OK" if d_own < d_other and d_own < 0.35 else "BAD"
        print(f"  {stub}: own-foot {d_own:.3f} m, other-foot "
              f"{d_other:.3f} m [{flag}]")
bpy.ops.export_scene.gltf(filepath=DST, export_format='GLB')
print(f"exported {DST}")
