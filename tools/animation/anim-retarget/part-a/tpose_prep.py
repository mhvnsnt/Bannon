#!/usr/bin/env python3
"""tpose_prep.py — pose a rigged GLB's arms to T-pose, bake, strip the rig,
align to the 2K26 reference frame (feet at Z=0, facing Blender -Y = glTF +Z),
export an UNRIGGED plain GLB ready for transfer_rig.py universal mode.

Usage: blender -b --python tpose_prep.py -- <src.glb> <dst.glb> <kind>
  kind: mixamo | gta   (bone names for the upper arms / feet)

v2 fixes (2026-11-21): operate on SCENE meshes only (bpy.data.objects
catches a non-scene mesh that polluted the bbox); set rotation by direct
Euler assignment (Euler.rotate() did not take effect on export); ground
the mesh on its FOOT verts (not the bbox min — a stray vertex sat 6 cm
below the feet); select-then-apply per object.
"""
import bpy
import math
import sys
from mathutils import Matrix, Vector

argv = sys.argv
argv = argv[argv.index("--") + 1:] if "--" in argv else []
SRC, DST, KIND = argv[0], argv[1], argv[2]

ARM_BONES = {
    "mixamo": ("mixamorig:LeftArm", "mixamorig:RightArm"),
    "gta": ("SKEL_L_UpperArm", "SKEL_R_UpperArm"),
}
EYE_PAIRS = {"gta": ("FB_L_Eye", "FB_R_Eye")}
FOOT_BONES = {
    "mixamo": ("mixamorig:LeftFoot", "mixamorig:RightFoot"),
    "gta": ("SKEL_L_Foot", "SKEL_R_Foot"),
}
FOOT_VGROUPS = {
    "mixamo": ("mixamorig:LeftFoot", "mixamorig:RightFoot",
               "mixamorig:LeftToeBase", "mixamorig:RightToeBase"),
    "gta": ("SKEL_L_Foot", "SKEL_R_Foot", "SKEL_L_Toe0", "SKEL_R_Toe0"),
}

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=SRC)
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]
meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
bones = arm.data.bones
print(f"imported {SRC}: armature {arm.name} ({len(bones)} bones), "
      f"scene meshes {[o.name for o in meshes]}")

# ---- facing (driver v3 _facing logic, Blender space, flattened z=0)
pair = EYE_PAIRS.get(KIND)
fwd = None
if pair and all(n in bones for n in pair):
    mid = (Vector(bones[pair[0]].head_local)
           + Vector(bones[pair[1]].head_local)) / 2.0
    head_name = {"mixamo": "mixamorig:Head", "gta": "SKEL_Head"}[KIND]
    head = Vector(bones[head_name].head_local)
    d = mid - head
    d.z = 0
    if d.length > 1e-4:
        fwd = d.normalized()
if fwd is None:
    fwd = Vector((0, 0, 0))
    for bname in FOOT_BONES[KIND]:
        b = bones[bname]
        d = Vector(b.tail_local) - Vector(b.head_local)
        d.z = 0
        fwd += d
    fwd = fwd.normalized() if fwd.length > 1e-6 else Vector((0, 1, 0))
print(f"facing (Blender): {tuple(round(v, 3) for v in fwd)}")

# ---- shoulder-line axis (points to the character's LEFT), horizontal
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
pb = arm.pose.bones
la_name, ra_name = ARM_BONES[KIND]
la, ra = pb[la_name], pb[ra_name]
for b in pb:
    b.rotation_mode = "QUATERNION"
axis = Vector(la.head) - Vector(ra.head)
axis.z = 0
axis.normalize()
print(f"shoulder axis (left): {tuple(round(v, 3) for v in axis)}")

# ---- rotate each upper arm to the horizontal shoulder-line direction
# Current direction is GEOMETRY (child head - bone head), NOT bone tail:
# GTA bones are stubs whose tails point sideways, not along the limb
# (Ronye's upper-arm tail pointed forward; tail-based rotation gave a
# zombie pose). Mixamo tails coincide with child heads, so this is
# identical there and correct everywhere.
ARM_CHILD = {
    "mixamo": ("mixamorig:LeftForeArm", "mixamorig:RightForeArm"),
    "gta": ("SKEL_L_Forearm", "SKEL_R_Forearm"),
}
la_c = pb[ARM_CHILD[KIND][0]]
ra_c = pb[ARM_CHILD[KIND][1]]
la_cur = (Vector(la_c.head) - Vector(la.head)).normalized()
ra_cur = (Vector(ra_c.head) - Vector(ra.head)).normalized()
for bone, target, cur in ((la, axis, la_cur), (ra, -axis, ra_cur)):
    q = cur.rotation_difference(target)
    ang = math.degrees(q.angle)
    head = Vector(bone.head)
    m = (Matrix.Translation(head) @ q.to_matrix().to_4x4()
         @ Matrix.Translation(-head) @ bone.matrix)
    bone.matrix = m
    print(f"  {bone.name}: dir {tuple(round(v, 2) for v in cur)} -> "
          f"{tuple(round(v, 2) for v in target)} (rot {ang:.1f} deg)")
bpy.context.view_layer.update()
bpy.ops.object.mode_set(mode='OBJECT')

# ---- bake the pose: apply armature modifiers
for o in meshes:
    bpy.context.view_layer.objects.active = o
    for mod in [m for m in o.modifiers if m.type == "ARMATURE"]:
        bpy.ops.object.modifier_apply(modifier=mod.name)
        print(f"applied armature modifier on {o.name}")

# ---- ground = min Z of foot-weighted verts (feet on the floor, not the
# bbox min — a stray vertex can sit below the feet)
ground_z = None
for o in meshes:
    mw = o.matrix_world
    for vg_name in FOOT_VGROUPS[KIND]:
        vg = o.vertex_groups.get(vg_name)
        if vg is None:
            continue
        for v in o.data.vertices:
            for g in v.groups:
                if g.group == vg.index and g.weight > 0.1:
                    z = (mw @ v.co).z
                    ground_z = z if ground_z is None else min(ground_z, z)
                    break
if ground_z is None:
    ground_z = min(min((o.matrix_world @ Vector(c)).z
                       for c in o.bound_box) for o in meshes)
    print(f"WARNING: no foot verts found, using bbox min-Z {ground_z:.3f}")
else:
    print(f"ground (foot verts min-Z): {ground_z:.3f}")

for o in meshes:
    o.vertex_groups.clear()
bpy.data.objects.remove(arm, do_unlink=True)
print("armature removed, vertex groups cleared")

# ---- align to the 2K26 reference frame: face Blender -Y, feet at Z=0
target_fwd = Vector((0, -1, 0))
ang = math.atan2(fwd.x * target_fwd.y - fwd.y * target_fwd.x,
                 fwd.dot(target_fwd))
rz = Matrix.Rotation(ang, 4, 'Z')
if ((rz @ fwd) - target_fwd).length > 0.01:
    ang = -ang
print(f"align rotation about Z: {math.degrees(ang):.1f} deg")
for o in meshes:
    o.rotation_mode = 'XYZ'
    o.rotation_euler = (0.0, 0.0, ang)
    o.location.z -= ground_z
    print(f"  {o.name}: rot_z={math.degrees(o.rotation_euler.z):.1f} "
          f"loc_z={o.location.z:.3f}")
bpy.context.view_layer.update()
for o in meshes:
    bpy.ops.object.select_all(action='DESELECT')
    o.select_set(True)
    bpy.context.view_layer.objects.active = o
    bpy.ops.object.transform_apply(location=True, rotation=True,
                                   scale=True)
bpy.context.view_layer.update()
# final per-object bbox report (world == object space now)
for o in meshes:
    xs = [c[0] for c in o.bound_box]
    ys = [c[1] for c in o.bound_box]
    zs = [c[2] for c in o.bound_box]
    print(f"final {o.name}: X {min(xs):.3f}..{max(xs):.3f} "
          f"Y {min(ys):.3f}..{max(ys):.3f} Z {min(zs):.3f}..{max(zs):.3f}")

bpy.ops.export_scene.gltf(filepath=DST, export_format='GLB')
print(f"exported {DST}")
