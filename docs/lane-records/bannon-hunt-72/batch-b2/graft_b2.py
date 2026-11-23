#!/usr/bin/env python3
"""Graft a head onto thirteen's Chris Bey (batch-b2, KRUSHA_P stand-in).

WHY: thirteen's 2K26 baseModel.mcd ships NO M_Head geometry (MBfD nmodels=8,
8 ENDMs, gap 0 — verified by binary inspection). M_Body tops out at the neck
(y=1.686) and the only head-region meshes are beard/hair/eyes/teeth, so the
converted GLB renders with a black void where the face should be — even though
the mod ships a complete head_color.dds face texture (verified: real face with
beard) and a head.jmtl material. The mod's in-game face comes from the 2K26
slot's donor head, which the mod does not include.

DONOR: Trick Williams' M_Head from the batch-b2 Trick RR26 2K26 GLB (same
175-bone 2K26 base skeleton — bone names AND order verified identical;
J_Head=17, J_Neck=16 in both). The donor head is skinned by bone NAME, so its
vertex groups transfer to Chris Bey's armature unchanged. The head is textured
afterward by texture_b2.py with CHRIS BEY's own head_color.dds (the face
texture carries the identity), not Trick's.

ALSO: deletes the Plane mesh (the mirror-panel vest shell) — its vest body
(the 2,595-vert M_Tops_ENTRANCE) was lost to the converter's same-name dedup,
so the panels float in mid-air over the chest. Without them the model is the
clean shirtless ring look from the mod's own preview 2.

Runs on the UNTEXTURED converted GLBs; re-texture + re-gate + re-render after.
Usage: blender -b --python graft_b2.py
"""
import bpy
import os
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
BODY = os.path.join(WORK, "converted", "chris_bey_default.glb")
DONOR = os.path.join(WORK, "converted", "trick_williams_rr26.glb")
OUT = os.path.join(WORK, "converted", "chris_bey_default.grafted.glb")

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=BODY)
body_arm = next(o for o in bpy.context.scene.objects if o.type == "ARMATURE")
print("body armature:", body_arm.name, "bones:", len(body_arm.data.bones), flush=True)
bpy.ops.import_scene.gltf(filepath=DONOR)
donor_arm = next(o for o in bpy.context.scene.objects
                 if o.type == "ARMATURE" and o is not body_arm)
print("donor armature:", donor_arm.name, "bones:", len(donor_arm.data.bones), flush=True)

# --- keep only the donor M_Head; delete every other donor mesh + armature
def find_mesh(substr, exclude=None):
    for o in bpy.context.scene.objects:
        if o.type == "MESH" and substr.lower() in o.name.lower():
            if exclude and o is exclude:
                continue
            return o
    return None

donor_head = None
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and o.name == "M_Head":
        donor_head = o
assert donor_head is not None, "donor M_Head not found"
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and o is not donor_head and o.name not in (
            "M_Body", "M_Tongue", "M_MouthBag", "M_Teeth", "head_wrap",
            "M_EYE", "M_TransB_eyelash", "M_Hair", "M_Combinations",
            "M_Pierce", "M_L_Wrist", "M_R_Wrist", "M_L_Elbowpad",
            "M_R_Elbowpad", "M_Shoes", "M_Tights", "M_L_Kneepad",
            "M_R_Kneepad", "M_Glasses", "M_Jacket", "M_Tops_ENTRANCE",
            "M_U_Acce"):
        # Anything not the donor head and not a Chris Bey mesh is donor junk.
        print("deleting donor mesh:", o.name, flush=True)
        bpy.data.objects.remove(o, do_unlink=True)
bpy.data.objects.remove(donor_arm, do_unlink=True)
print("donor head kept:", donor_head.name,
      "verts:", len(donor_head.data.vertices), flush=True)

# --- delete the floating mirror panels (Plane) from the body
plane = find_mesh("Plane")
if plane is not None:
    bpy.data.objects.remove(plane, do_unlink=True)
    print("deleted Plane (floating mirror panels)", flush=True)

# --- alignment diagnostics: J_Head / J_Neck world positions, both armatures
bpy.context.view_layer.update()
# (donor armature is gone; its rest pose == body rest pose for the base 175,
# verified by joint-name/order equality — print body joints only)
for bn in ("J_Neck", "J_Head"):
    b = body_arm.data.bones.get(bn)
    print(bn, "bone.head_local", tuple(round(v, 3) for v in b.head_local), flush=True)

def mesh_zrange(mesh):
    zs = [v.co.z for v in mesh.data.vertices]
    return round(min(zs), 3), round(max(zs), 3)

def mesh_width_at(mesh, z, tol=0.01):
    xs = [v.co.x for v in mesh.data.vertices if abs(v.co.z - z) < tol]
    ys = [v.co.y for v in mesh.data.vertices if abs(v.co.z - z) < tol]
    if not xs:
        return None
    return (round(max(xs) - min(xs), 3), round(max(ys) - min(ys), 3))

body_torso = find_mesh("M_Body")
print("donor M_Head Z range:", mesh_zrange(donor_head), flush=True)
print("body M_Body Z range:", mesh_zrange(body_torso), flush=True)
for z in (1.60, 1.65, 1.68, 1.72, 1.80):
    print(f"width at Z={z}: head={mesh_width_at(donor_head, z)} "
          f"body={mesh_width_at(body_torso, z)}", flush=True)

# --- neck seam: if the donor neck is wider than the body neck below the
# collar, taper the scoop (same fix as the Jay-Z graft's collar-band shrink).
# Measure at Z=1.66 (inside the body); taper only the below-collar band.
import math as _math
hw = mesh_width_at(donor_head, 1.66)
bw = mesh_width_at(body_torso, 1.66)
if hw and bw and hw[0] > bw[0] * 1.02:
    f = (bw[0] * 0.98) / hw[0]
    print(f"neck taper: head width {hw[0]} > body {bw[0]}, shrinking x{f:.3f} "
          "below Z=1.69", flush=True)
    for v in donor_head.data.vertices:
        z = v.co.z
        if z <= 1.69:
            env = 1.0 if z <= 1.64 else (1.69 - z) / 0.05
            ff = 1.0 - (1.0 - f) * env
            v.co.x *= ff
            v.co.y *= ff
else:
    print("neck taper: not needed (head inside body at seam)", flush=True)

# --- re-skin the donor head onto the body armature (groups are bone names)
bpy.ops.object.select_all(action="DESELECT")
donor_head.select_set(True)
bpy.context.view_layer.objects.active = donor_head
for mod in list(donor_head.modifiers):
    if mod.type == "ARMATURE":
        mod.object = body_arm
        print("donor head armature modifier ->", body_arm.name, flush=True)
print("donor head vertex groups:",
      [g.name for g in donor_head.vertex_groups], flush=True)

# --- verify every head vertex is weighted
bad = sum(1 for v in donor_head.data.vertices if not v.groups)
print("donor head unweighted verts:", bad, flush=True)

donor_head.name = "M_Head"
donor_head.data.name = "M_Head"
for me in list(bpy.data.meshes):
    if me.users == 0:
        bpy.data.meshes.remove(me)

for o in bpy.context.scene.objects:
    if o.type == "MESH":
        print("PRE-EXPORT", o.name, "loc",
              tuple(round(v, 3) for v in o.location), "scale",
              tuple(round(v, 3) for v in o.scale),
              "mods", [m.type for m in o.modifiers], flush=True)

bpy.ops.object.select_all(action="SELECT")
bpy.ops.export_scene.gltf(filepath=OUT, export_format="GLB", export_yup=True)
print("EXPORTED", OUT, os.path.getsize(OUT), "bytes", flush=True)
