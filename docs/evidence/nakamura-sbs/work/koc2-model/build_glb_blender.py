#!/usr/bin/env python3
"""Build Nakamura's rigged KoC2 model in Blender and export GLB.

Bones come from the .mdl section vec chains (vec2 = joint, vec4 = parent
joint). Skinning is the game's own 2-bone blend: vertex weight t = w2/4096
for its section bone, (1-t) for the parent bone (t correlates +0.78..+0.94
with position along the parent->child bone axis).
Mesh is scaled to meters: 17.88 KoC2 units = Nakamura's 1.88 m.
Run: blender -b --python build_glb_blender.py -- [out.glb]
"""
import math
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from assemble_nakamura import assemble

import bpy
from mathutils import Vector

OUT = sys.argv[sys.argv.index("--") + 1] if "--" in sys.argv and len(sys.argv) > sys.argv.index("--") + 1 else "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb"

# KoC2 (x, y-down, z-back) -> Blender (x, z, -y), then to meters.
SCALE = 1.88 / 17.88


def k2b(p):
    return (p[0] * SCALE, p[2] * SCALE, -p[1] * SCALE)


def k2b_vec(p):
    # directions (normals): same rotation, no scale effect
    return (p[0], p[2], -p[1])


# ------------------------------------------------------------------ parse
merged, body, face = assemble()
BODY_NSEC = merged["body_nsec"]
sections = merged["sections"]

# ------------------------------------------------------------------ bones
# Bone per mesh section + a root (pelvis). Parent = section whose vec2
# equals this section's vec4 (within tolerance). Face root attaches to neck.
TOL = 0.01


def vkey(v):
    return (round(v[0], 2), round(v[1], 2), round(v[2], 2))


# body bone names by section. L/R is PROVEN by the pose render (KoC2 -x
# appears on the viewer's left in a front view = the model's RIGHT side),
# and the MVS numbers follow the MVS lane's convention (j3-6/j13-16 LEFT,
# j7-10/j26-29 RIGHT — itself UNVERIFIED, see koc2_to_bannon.py). So the
# KoC2 -x sections (s3-6, s13-25) are RIGHT = j7/j26/j30, and the KoC2 +x
# sections (s7-10, s26-38) are LEFT = j3/j13/j17. If the MVS lane's L/R
# convention flips, swap the j-numbers (the anatomical L/R stays right).
BODY_NAMES = {
    3: "j26_hip_R", 4: "j27_knee_R", 5: "j28_ankle_R", 6: "j29_foot_R",
    7: "j13_hip_L", 8: "j14_knee_L", 9: "j15_ankle_L", 10: "j16_foot_L",
    11: "j2_spine", 12: "j11_chest",
    13: "j7_shoulder_R", 14: "j8_elbow_R", 15: "j9_wrist_R", 16: "j10_hand_R",
    17: "j30_finger_R1", 18: "j31_finger_R2a", 19: "j32_finger_R2b",
    20: "j33_finger_R3a", 21: "j34_finger_R3b", 22: "j35_finger_R4a",
    23: "j36_finger_R4b", 24: "j37_finger_R5a", 25: "finger_R5b",
    26: "j3_shoulder_L", 27: "j4_elbow_L", 28: "j5_wrist_L", 29: "j6_hand_L",
    30: "j17_finger_L1", 31: "j18_finger_L2a", 32: "j19_finger_L2b",
    33: "j20_finger_L3a", 34: "j21_finger_L3b", 35: "j22_finger_L4a",
    36: "j23_finger_L4b", 37: "j24_finger_L5a", 38: "finger_L5b",
    39: "j12_neck",
}

# bones: list of dicts {name, head (KoC2), parent_name, section_index or None}
bones = []
# root = pelvis at body s1 vec2
root_pos = body["sections"][1]["vecs"][2][:3]
bones.append({"name": "j1_pelvis", "head": root_pos, "parent": None, "sec": None})
name_by_sec = {}  # (is_face, sec_idx) -> bone name
# map vec2 -> bone name for parent lookup (body sections first)
vec2_to_name = {vkey(root_pos): "j1_pelvis"}
for si, s in enumerate(body["sections"]):
    if si < 3:
        continue
    if not any(p["verts"] for p in s["packets"]):
        continue
    name = BODY_NAMES.get(si, f"body_s{si}")
    bones.append({"name": name, "head": s["vecs"][2][:3],
                  "parent_vec4": s["vec4"][:3], "sec": ("body", si)})
    name_by_sec[("body", si)] = name
    vec2_to_name[vkey(s["vecs"][2][:3])] = name
# face bones (vecs already transformed into body space by assemble)
neck_name = BODY_NAMES[39]
for fi, s in enumerate(face["sections"]):
    if not any(p["verts"] for p in s["packets"]):
        continue
    name = "j39_head" if fi in (0, 1) else f"face_s{fi}"
    # face s0/s1 share the head joint; keep one bone for both
    if fi == 1 and name_by_sec.get(("face", 0)) == "j39_head":
        name_by_sec[("face", fi)] = "j39_head"
        continue
    bones.append({"name": name, "head": s["vecs"][2][:3],
                  "parent_vec4": s["vec4"][:3], "sec": ("face", fi)})
    name_by_sec[("face", fi)] = name
    vec2_to_name.setdefault(vkey(s["vecs"][2][:3]), name)
# resolve parents
for b in bones:
    if b.get("parent") is not None or "parent_vec4" not in b:
        continue
    p = vec2_to_name.get(vkey(b["parent_vec4"]))
    if p is None:
        # face root (vec4 ~ neck joint) or unmatched -> neck for face, pelvis for body
        p = neck_name if b["sec"][0] == "face" else "j1_pelvis"
    b["parent"] = p
# tails: child head, else head + small offset along parent->head dir
children = {}
for b in bones:
    if b.get("parent"):
        children.setdefault(b["parent"], []).append(b["name"])
by_name = {b["name"]: b for b in bones}
for b in bones:
    ch = children.get(b["name"])
    if ch:
        # tail = average of child heads
        pts = [by_name[c]["head"] for c in ch]
        b["tail"] = tuple(sum(p[i] for p in pts) / len(pts) for i in range(3))
    else:
        h = b["head"]
        if b.get("parent"):
            ph = by_name[b["parent"]]["head"]
            d = [h[i] - ph[i] for i in range(3)]
            L = math.sqrt(sum(c * c for c in d)) or 1.0
            b["tail"] = tuple(h[i] + d[i] / L * 0.5 for i in range(3))
        else:
            b["tail"] = (h[0], h[1], h[2] + 0.5)
    # zero-length guard (neck bone's child head coincides with its own):
    # point the tail upward (KoC2 -y is up)
    h, t = b["head"], b["tail"]
    if math.sqrt(sum((t[i] - h[i]) ** 2 for i in range(3))) < 0.05:
        b["tail"] = (h[0], h[1] - 0.5, h[2])

print(f"bones: {len(bones)}")
for b in bones:
    print(f"  {b['name']:20s} parent={str(b.get('parent')):20s} head={tuple(round(c,2) for c in b['head'])}")

# ------------------------------------------------------------------ mesh
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete()

verts = []      # Blender coords, meters
normals = []
uvs = []
faces = []
# per-vertex skinning: list of (bone_name, weight) pairs
skin = []
for si, s in enumerate(sections):
    is_face = si >= BODY_NSEC
    sec_key = ("face", si - BODY_NSEC) if is_face else ("body", si)
    bone_name = name_by_sec.get(sec_key)
    parent_name = by_name[bone_name]["parent"] if bone_name else None
    for p in s["packets"]:
        base = len(verts)
        for v in p["verts"]:
            verts.append(k2b(v["pos"]))
            normals.append(k2b_vec(v["nrm"]))
            uvs.append(v["uv"])
            t = v["w2"] / 4096.0
            w = []
            if bone_name and t > 0.001:
                w.append((bone_name, t))
            if parent_name and (1.0 - t) > 0.001:
                w.append((parent_name, 1.0 - t))
            if not w and bone_name:
                w.append((bone_name, 1.0))
            skin.append(w)
        nv = len(p["verts"])
        for i in range(nv - 2):
            if i % 2 == 0:
                a, b2, c = base + i + 1, base + i, base + i + 2
            else:
                a, b2, c = base + i, base + i + 1, base + i + 2
            va, vb, vc = verts[a], verts[b2], verts[c]
            ux, uy, uz = vb[0] - va[0], vb[1] - va[1], vb[2] - va[2]
            vx, vy, vz = vc[0] - va[0], vc[1] - va[1], vc[2] - va[2]
            cx = uy * vz - uz * vy; cy = uz * vx - ux * vz; cz = ux * vy - uy * vx
            if cx * cx + cy * cy + cz * cz < 1e-14:
                continue
            faces.append((a, b2, c))

mesh = bpy.data.meshes.new("nakamura_mesh")
mesh.from_pydata(verts, [], faces)
mesh.update()
# UVs
uv_layer = mesh.uv_layers.new(name="UVMap")
for loop in mesh.loops:
    uv_layer.data[loop.index].uv = uvs[loop.vertex_index]
# smooth shading + custom normals
for poly in mesh.polygons:
    poly.use_smooth = True
mesh.normals_split_custom_set_from_vertices(normals)
mesh.update()

obj = bpy.data.objects.new("nakamura", mesh)
bpy.context.scene.collection.objects.link(obj)

# vertex groups from skinning
groups = {}
for vi, wlist in enumerate(skin):
    for bname, w in wlist:
        g = groups.get(bname)
        if g is None:
            g = obj.vertex_groups.new(name=bname)
            groups[bname] = g
        g.add([vi], w, "REPLACE")

# ------------------------------------------------------------------ armature
arm_data = bpy.data.armatures.new("nakamura_arm")
arm = bpy.data.objects.new("nakamura_arm", arm_data)
bpy.context.scene.collection.objects.link(arm)
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode="EDIT")
for b in bones:
    eb = arm_data.edit_bones.new(b["name"])
    eb.head = Vector(k2b(b["head"]))
    eb.tail = Vector(k2b(b["tail"]))
    if b.get("parent"):
        eb.parent = arm_data.edit_bones[b["parent"]]
bpy.ops.object.mode_set(mode="OBJECT")

# parent mesh to armature (armature modifier, keep vertex groups)
bpy.context.view_layer.objects.active = arm
obj.select_set(True)
arm.select_set(True)
bpy.context.view_layer.objects.active = arm
bpy.ops.object.parent_set(type="ARMATURE", keep_transform=True)

print(f"mesh: {len(verts)} verts, {len(faces)} tris, {len(groups)} vertex groups")
print(f"armature: {len(bones)} bones")

# ------------------------------------------------------------------ export
bpy.ops.export_scene.gltf(filepath=OUT, export_format="GLB",
                          export_yup=True, export_apply=True)
print("WROTE", OUT)
