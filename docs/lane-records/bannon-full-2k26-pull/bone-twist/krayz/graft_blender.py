"""Graft the Kray-Z (Jay-Z) GTA head + teef onto the Titus suit body (2K26). v3.

Fixes vs v2: (1) transform_apply now runs on SELECTED meshes and is
verified (v2 left the node transform in place -> double transform on the
head + skin=None); (2) meshes are NOT parented to the armature object
(modifier only — parenting added a spurious "vector" neutral joint);
(3) mesh data-blocks renamed (exporter uses data names, not object names);
(4) neck band from measured geometry with joint-position debug prints.
"""
import bpy, os
import numpy as np
from mathutils import Vector
from collections import Counter

WORK = os.path.dirname(os.path.abspath(__file__))
BODY = "/home/hatch/workspace/bannon-full-2k26-pull/bone-twist/krayz/converted-textured/titus_oneil_suit.glb"  # re-converted with the FIXED converter (bone-twist lane) — upright skeleton
HEAD = "/home/hatch/workspace/bannon-gta-convert/out/kray_z_head.glb"
TEEF = "/home/hatch/workspace/bannon-gta-convert/out/kray_z_teef.glb"
OUT = os.path.join(WORK, "kray_z_default.glb")
SCALE = 0.385/0.366
LOC = (0.0, -0.037, 1.954 - 0.814*SCALE)
GAIN = 1.43
print(f"GRAFT v3 scale={SCALE:.4f} loc={LOC} gain={GAIN}", flush=True)

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=BODY)
body_arm = next(o for o in bpy.context.scene.objects if o.type == "ARMATURE")
print("body armature:", body_arm.name, "bones:", len(body_arm.data.bones), flush=True)
bpy.ops.import_scene.gltf(filepath=HEAD)
bpy.ops.import_scene.gltf(filepath=TEEF)

for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and "Icosphere" in o.name:
        bpy.data.objects.remove(o, do_unlink=True)

def find_mesh(substr):
    for o in bpy.context.scene.objects:
        if o.type == "MESH" and substr.lower() in o.name.lower():
            return o
    return None

head_mesh = find_mesh("head_mesh")
teef_mesh = find_mesh("teef_mesh")

HEAD_PARTS = ["M_Head", "M_EYE", "M_Head_Caruncle", "M_Tongue", "M_Teeth",
              "M_MouthBag", "M_transB_eyeshadow", "M_transB_eyelash"]
for o in list(bpy.context.scene.objects):
    if o.type == "MESH" and o.name in HEAD_PARTS:
        nm = o.name
        bpy.data.objects.remove(o, do_unlink=True)
        print("deleted body head part:", nm, flush=True)

gta_arms = [o for o in bpy.context.scene.objects
            if o.type == "ARMATURE" and o is not body_arm]
for mesh in (head_mesh, teef_mesh):
    bpy.ops.object.select_all(action="DESELECT")
    mesh.select_set(True)
    bpy.context.view_layer.objects.active = mesh
    for mod in list(mesh.modifiers):
        if mod.type == "ARMATURE":
            bpy.ops.object.modifier_apply(modifier=mod.name)
    mesh.vertex_groups.clear()
    mesh.parent = None
    mesh.matrix_parent_inverse.identity()
for arm in gta_arms:
    nm = arm.name
    bpy.data.objects.remove(arm, do_unlink=True)
    print("removed GTA armature:", nm, flush=True)

for mesh in (head_mesh, teef_mesh):
    bpy.ops.object.select_all(action="DESELECT")
    mesh.select_set(True)
    bpy.context.view_layer.objects.active = mesh
    mesh.scale = (SCALE, SCALE, SCALE)
    mesh.location = LOC
    bpy.ops.object.transform_apply(location=True, rotation=False, scale=True)
    print(mesh.name, "after apply: loc", tuple(round(v,4) for v in mesh.location),
          "scale", tuple(round(v,4) for v in mesh.scale),
          "v0", tuple(round(v,3) for v in mesh.data.vertices[0].co), flush=True)
    bb = [mesh.matrix_world @ Vector(c) for c in mesh.bound_box]
    xs=[v.x for v in bb]; ys=[v.y for v in bb]; zs=[v.z for v in bb]
    print(mesh.name, "Blender bbox X", round(min(xs),3), round(max(xs),3),
          "Y", round(min(ys),3), round(max(ys),3),
          "Z", round(min(zs),3), round(max(zs),3), flush=True)

# --- scoop taper (v5): the neck scoop pokes 14mm through the jacket
# front at glTF Y=1.68 (scoop front Z 0.091 vs jacket front 0.077) --
# visible as a skin patch on the lapel in the close-up render. Pull the
# scoop's DEPTH (Blender Y) toward the neck center below the collar.
# X untouched (scoop width 0.288 is inside the jacket's 0.331). Above
# Z=1.70 the neck is legitimately visible (throat in the shirt V) --
# no change there.
NECK_CY = -0.01
for v in head_mesh.data.vertices:
    z = v.co.z
    if z >= 1.705:
        f = 1.0
    elif z <= 1.685:
        f = 0.60
    else:
        f = 0.60 + 0.40 * (z - 1.685) / 0.02
    if f < 1.0:
        v.co.y = NECK_CY + (v.co.y - NECK_CY) * f
print("scoop taper applied (v6: f=0.60 below 1.685, full by 1.705)", flush=True)

# --- collar-band shrink (v7): the GTA neck cross-section is squarer than
# the 2K neck -- its side corners (X=+/-0.08, Y=1.71-1.72) sit 9mm proud
# of the jacket's lapel edge and read as a skin patch on the lapel.
# (Front-center and width match the 2K neck; only the corners differ.)
# Shrink the neck cross-section 12% across Y 1.685-1.765, tapering to 0
# at the band edges. The collar covers the sides there; the throat front
# pulls back ~15mm inside the open shirt V (invisible from the front).
import math as _math
for v in head_mesh.data.vertices:
    z = v.co.z
    if 1.685 <= z <= 1.765:
        t = (z - 1.685) / 0.08
        env = _math.sin(_math.pi * min(max(t, 0.0), 1.0))  # 0 at edges, 1 mid-band
        f = 1.0 - 0.12 * env
        v.co.x *= f
        v.co.y = NECK_CY + (v.co.y - NECK_CY) * f
print("collar-band shrink applied (v7)", flush=True)

# --- scoop wing X-taper (v8): the raycast proved the lapel patch is the
# scoop's side wing tip (glTF X=+0.137, Y=1.678) -- it protrudes past
# the jacket's curving chest side at that height. The Z-based poke tests
# missed it because the wing is BEHIND the jacket's front surface in Z
# but OUTSIDE it laterally (the chest curves back at the sides). Narrow
# the scoop in X below the collar: 0.70 below Y=1.66, linear to 1.0 at
# Y=1.72 (neck above untouched). The wing tip moves from X=0.137 to
# ~0.108, well inside the chest surface there.
for v in head_mesh.data.vertices:
    z = v.co.z
    if z <= 1.66:
        fx = 0.70
    elif z >= 1.72:
        fx = 1.0
    else:
        fx = 0.70 + 0.30 * (z - 1.66) / 0.06
    if fx < 1.0:
        v.co.x *= fx
print("scoop wing X-taper applied (v8)", flush=True)

def mesh_width_at(mesh, z, tol=0.01):
    xs = [v.co.x for v in mesh.data.vertices if abs(v.co.z - z) < tol]
    ys = [v.co.y for v in mesh.data.vertices if abs(v.co.z - z) < tol]
    if not xs: return None
    return (round(max(xs)-min(xs),3), round(max(ys)-min(ys),3))
body_torso = find_mesh("M_Body")
for z in (1.60, 1.65, 1.68, 1.72):
    print(f"neck width at Z={z}: head={mesh_width_at(head_mesh, z)} body={mesh_width_at(body_torso, z)}", flush=True)

img = bpy.data.images.get("body_color")
if img is None:
    print("WARNING: body_color image not found:", [i.name for i in bpy.data.images], flush=True)
else:
    w, h = img.size
    px = np.array(img.pixels[:], dtype=np.float64).reshape(-1, 4)
    rgb = px[:, :3]
    # NOTE: Blender's image buffer holds sRGB-encoded values here
    # (proven: a gamma round-trip overshot 2.18x). Gain applies directly.
    px[:, :3] = np.clip(rgb * GAIN, 0, 1)
    img.pixels = px.ravel().tolist()
    img.update()
    print(f"body_color lightened x{GAIN} ({w}x{h})", flush=True)

# --- joint positions: debug all the readings ------------------------------
bpy.context.view_layer.update()
for bn in ("J_Neck", "J_Head"):
    b = body_arm.data.bones.get(bn)
    pb = body_arm.pose.bones.get(bn)
    print(bn, "bone.head", tuple(round(v,3) for v in b.head),
          "head_local", tuple(round(v,3) for v in b.head_local),
          "pose.head", tuple(round(v,3) for v in (body_arm.matrix_world @ pb.head)),
          flush=True)
# neck band from MEASURED geometry: M_Body top 1.688 (collarbone), eyes 1.81.
# J_Neck sits ~1.70, J_Head ~1.84. Blend band [1.68, 1.82].
Z_NECK, Z_HEAD = 1.68, 1.82

def skin_manual(mesh, bands):
    for bn in set([b for _, _, b, _ in bands] + [b for _, _, _, b in bands]):
        if bn not in mesh.vertex_groups:
            mesh.vertex_groups.new(name=bn)
    for v in mesh.data.vertices:
        z = v.co.z
        w = {}
        for (zlo, zhi, blo, bhi) in bands:
            if z <= zlo:
                w[blo] = w.get(blo, 0.0) + 1.0
            elif z >= zhi:
                w[bhi] = w.get(bhi, 0.0) + 1.0
            else:
                t = (z - zlo) / (zhi - zlo)
                w[blo] = w.get(blo, 0.0) + (1.0 - t)
                w[bhi] = w.get(bhi, 0.0) + t
        tot = sum(w.values())
        for bn, wt in w.items():
            if wt > 0:
                mesh.vertex_groups[bn].add([v.index], wt / tot, "REPLACE")
    mod = mesh.modifiers.new(name="Armature", type="ARMATURE")
    mod.object = body_arm
    print(f"skinned {mesh.name}: groups={[g.name for g in mesh.vertex_groups]}", flush=True)

skin_manual(head_mesh, [(Z_NECK, Z_HEAD, "J_Neck", "J_Head")])
skin_manual(teef_mesh, [(10.0, 11.0, "J_Head", "J_Head")])

for mesh in (head_mesh, teef_mesh):
    c = Counter()
    bad = 0
    for v in mesh.data.vertices:
        if not v.groups:
            bad += 1
            continue
        top = max(v.groups, key=lambda g: g.weight)
        c[mesh.vertex_groups[top.group].name] += 1
    print(mesh.name, "dominant bones:", c.most_common(6), "unweighted verts:", bad, flush=True)

for me in list(bpy.data.meshes):
    if me.users == 0:
        bpy.data.meshes.remove(me)
body_arm.name = "Kray-Z"
head_mesh.name = "M_Head"
head_mesh.data.name = "M_Head"
teef_mesh.name = "M_Teef"
teef_mesh.data.name = "M_Teef"

# pre-export verification: every mesh at identity transform, modifier set
for o in bpy.context.scene.objects:
    if o.type == "MESH":
        mods = [m.type for m in o.modifiers]
        print("PRE-EXPORT", o.name, "loc", tuple(round(v,3) for v in o.location),
              "scale", tuple(round(v,3) for v in o.scale),
              "parent", o.parent.name if o.parent else None, "mods", mods, flush=True)

bpy.ops.object.select_all(action="SELECT")
bpy.ops.export_scene.gltf(filepath=OUT, export_format="GLB", export_yup=True)
print("EXPORTED", OUT, os.path.getsize(OUT), "bytes", flush=True)
