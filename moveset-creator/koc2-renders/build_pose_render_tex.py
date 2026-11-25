#!/usr/bin/env python3
"""Build rigged KoC2 GLBs, pose arms down, render full-body + headshot.

Generalizes build_glb_blender.py (Nakamura) to all 155 manifest entries:
body + face (+ costume, bone-matched by joint position) -> mesh + 55-bone
armature -> pose shoulders -/+80 deg about Y, elbows -15 deg about X ->
render 600x800 full-body + 600x600 headshot PNGs -> clear pose -> export GLB.

Usage (in Blender):
  blender -b --python build_pose_render.py -- <roster_id> [<roster_id> ...]
Outputs: renders/full_png/<id>.png, renders/head_png/<id>.png, glb/<id>.glb,
renders/render_report_<chunk>.json (chunk = first roster_id).
"""
import copy
import json
import math
import os
import sys

WORKDIR = "/home/hatch/workspace/creator-koc2-renders"
sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
sys.path.insert(0, WORKDIR)
from koc2_mdl_parse import parse_file  # noqa: E402

import bpy  # noqa: E402
from mathutils import Matrix, Vector  # noqa: E402

MAN = {e["roster_id"]: e for e in json.load(open(os.path.join(WORKDIR, "manifest.json")))}
TEXDIR = os.path.join(WORKDIR, "tex")
BODY_TEXDIR = os.path.join(TEXDIR, "body")
# Body texture mapping (child lane 6584a9a2, CRACKED + content-verified):
# file = base[slot] + count[slot]*part_id + sub; ELF tables at 0x32FC08 /
# 0x32FC58; per-wrestler part files + TBP0->(part, sub) map in mapping.json.
_BOD = json.load(open("/home/hatch/workspace/koc2-bodytex-map/mapping.json"))
BODMAP = {w["roster_id"]: w["parts"] for w in _BOD["wrestlers"]}
TBP0_MAP = {int(k, 16): (v["part"], v["sub"]) for k, v in _BOD["tbp0_map"].items()}
# Shared face-texture pictures, identified by PNG hash (the picture ORDER
# varies by file — Liger's eye/mouth texture is pic 3, standard files' is
# pic 2 — so identity is by hash, never by index).
EYE_HASH = "e9b0286dfa206524ba98c158c6838b1d24e16d21c2557b5dfd043e4e737372d5"  # eye/mouth details (64x64)
SUN_HASH = "e6557c21ce18cbbd361d864bfd7bcbbb890e3d659c5057d61a0e54273fafe63f"  # sunglasses (256x128)
# Set per wrestler in main().
EYE_PIC = None  # pic index of the eye/mouth texture (None if absent)
SUN_PIC = None  # pic index of the sunglasses texture (None if absent)
SKIP_SUNGLASSES = True  # True when the wrestler's sunglasses == none
# Face texture file = 5136 + face_id (proven: Liger 380->5516 mask, Muta
# 167->5303 paint, Mutoh 97->5233 clean face). Each file is a multi-picture
# TIM2 decoded by kactusken's tim2.py into <fileid>_<pic>.png (pic 0 face,
# pic 1 hair, pic 2 details, pic 3 sunglasses). Per-packet picture = rank
# of the packet's TBP0 (V4-32 word 4 & 0x3FFF) among the face file's
# distinct TBP0s, ascending (main face section uses the lowest = pic 0).
HEAD_FRAC = 0.132
SCALE = 1.88 / 17.88  # KoC2 units -> meters (Nakamura 1.88 m / 17.88 units)
BG = (58 / 255, 60 / 255, 72 / 255, 1.0)  # matches the existing 12 portraits

ROSTER_IDS = sys.argv[sys.argv.index("--") + 1:]
assert ROSTER_IDS, "pass at least one roster_id"


def k2b(p):
    return (p[0] * SCALE, p[2] * SCALE, -p[1] * SCALE)


def k2b_vec(p):
    return (p[0], p[2], -p[1])


def v3(v):
    return v[:3]


def eq(a, b, tol=0.01):
    return all(abs(a[i] - b[i]) < tol for i in range(3))


def vkey(v):
    return (round(v[0], 2), round(v[1], 2), round(v[2], 2))


def find_neck(sections):
    pelvis = None
    for i, s in enumerate(sections):
        if eq(v3(s["vec4"]), (0, 0, 0)) and not eq(v3(s["vecs"][2]), (0, 0, 0)):
            pelvis = i
            break
    cur = pelvis
    chain = [cur]
    for _ in range(10):
        cur_v2 = v3(sections[cur]["vecs"][2])
        nxt = None
        for i, s in enumerate(sections):
            if i == cur:
                continue
            if (eq(v3(s["vec4"]), cur_v2)
                    and abs(v3(s["vecs"][2])[0]) < 0.1
                    and not eq(v3(s["vecs"][2]), cur_v2)):
                nxt = i
                break
        if nxt is None:
            break
        chain.append(nxt)
        cur = nxt
    return chain


def yrange(sections):
    ys = [v["pos"][1] for s in sections for p in s["packets"] for v in p["verts"]]
    return min(ys), max(ys)


def face_height(face):
    """VISIBLE head height for the face scale: top of head to the neck JOINT
    (y=0 in face-local space, where y is DOWN and the origin is the neck
    joint = chin level). F' = -min_y over verts at or above the neck line
    (y <= 0.6). Verts below the neck line are hair/beard/cape pieces hanging
    off the head — still excluded (Kaiser: full-range F=6.12 gave scale
    0.394 and a tiny head).
    FIX 2026-11-21 (Mars: "head is super small"): the old version measured
    the FULL y-range (max-min), which included ~0.55 units of neck stub
    BELOW the joint — counting neck as head. The calibration's "13.2% head"
    was really ~11.4% visible head on every wrestler (audit: 155/155
    affected, vis 0.112-0.117). Measuring top-to-joint makes the VISIBLE
    head (top to chin) 13.2% of total height. Nakamura: F 3.64 -> 3.09,
    scale 0.663 -> 0.781."""
    ys = [v["pos"][1] for s in face["sections"] for p in s["packets"]
          for v in p["verts"] if v["pos"][1] <= 0.6]
    return -min(ys)


def assemble_parts(entry):
    # Explicit scales: the parser auto-detects scale from the first 3
    # section sizes (16.0 if all 112, else 4096.0) and MISDETECTS body
    # 6604 (Kantaro Hoshino — 4096 instead of 16, verts 256x too small,
    # degenerate blob). Bodies are /16, faces are /4096 — always.
    body = parse_file(os.path.join(WORKDIR, "mdl", f"file{entry['body_file']:05d}.bin"), scale=16.0)
    face = parse_file(os.path.join(WORKDIR, "mdl", f"file{entry['face_file']:05d}.bin"), scale=4096.0)
    # NO costume: entrance_gear is entrance-only attire (robe/jacket/cape).
    # Renders are the MATCH look (body + face) — the costume hides the
    # wrestler (Kobashi's hooded robe covers his whole head) or bulks the
    # torso (Taue's puffy jacket). Costume files stay in mdl/ for later.
    cost = None
    chain = find_neck(body["sections"])
    neck = v3(body["sections"][chain[-1]]["vecs"][2])
    _, body_max_y = yrange(body["sections"])
    B = body_max_y - neck[1]
    F = face_height(face)
    scale = (HEAD_FRAC / (1.0 - HEAD_FRAC)) * B / F
    f2 = copy.deepcopy(face)
    for s in f2["sections"]:
        for p in s["packets"]:
            for v in p["verts"]:
                x, y, z = v["pos"]
                v["pos"] = (neck[0] + x * scale, neck[1] + y * scale, neck[2] + z * scale)
        s["vecs"] = [tuple([neck[i] + c * scale for i, c in enumerate(vec[:3])] + [vec[3]])
                     for vec in s["vecs"]]
        s["vec4"] = tuple([neck[i] + c * scale for i, c in enumerate(s["vec4"][:3])] + [s["vec4"][3]])
    return body, cost, f2, neck, scale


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


def build_model(rid, entry):
    """Returns (mesh_obj, arm_obj, head_center_blender, head_h_m)."""
    body, cost, face, neck, fscale = assemble_parts(entry)
    name = rid
    bones = []
    root_pos = body["sections"][1]["vecs"][2][:3]
    bones.append({"name": "j1_pelvis", "head": root_pos, "parent": None, "sec": None})
    name_by_sec = {}
    vec2_to_name = {vkey(root_pos): "j1_pelvis"}
    for si, s in enumerate(body["sections"]):
        if si < 3:
            continue
        if not any(p["verts"] for p in s["packets"]):
            continue
        bname = BODY_NAMES.get(si, f"body_s{si}")
        bones.append({"name": bname, "head": s["vecs"][2][:3],
                      "parent_vec4": s["vec4"][:3], "sec": ("body", si)})
        name_by_sec[("body", si)] = bname
        vec2_to_name[vkey(s["vecs"][2][:3])] = bname
    # face bones
    neck_name = BODY_NAMES[39]
    for fi, s in enumerate(face["sections"]):
        if not any(p["verts"] for p in s["packets"]):
            continue
        bname = "j39_head" if fi in (0, 1) else f"face_s{fi}"
        if fi == 1 and name_by_sec.get(("face", 0)) == "j39_head":
            name_by_sec[("face", fi)] = "j39_head"
            continue
        bones.append({"name": bname, "head": s["vecs"][2][:3],
                      "parent_vec4": s["vec4"][:3], "sec": ("face", fi)})
        name_by_sec[("face", fi)] = bname
        vec2_to_name.setdefault(vkey(s["vecs"][2][:3]), bname)
    # resolve parents
    for b in bones:
        if b.get("parent") is not None or "parent_vec4" not in b:
            continue
        p = vec2_to_name.get(vkey(b["parent_vec4"]))
        if p is None:
            p = neck_name if b["sec"][0] == "face" else "j1_pelvis"
        b["parent"] = p
    children = {}
    for b in bones:
        if b.get("parent"):
            children.setdefault(b["parent"], []).append(b["name"])
    by_name = {b["name"]: b for b in bones}
    for b in bones:
        ch = children.get(b["name"])
        if ch:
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
        h, t = b["head"], b["tail"]
        if math.sqrt(sum((t[i] - h[i]) ** 2 for i in range(3))) < 0.05:
            b["tail"] = (h[0], h[1] - 0.5, h[2])

    # ---- mesh (provenance-tagged sections) ----
    tagged = ([("body", i, s) for i, s in enumerate(body["sections"])]
              + [("face", i, s) for i, s in enumerate(face["sections"])])
    # face picture assignment: distinct TBP0s of the FACE file, ascending
    face_tbp0s = sorted({p["blk6c"] & 0x3FFF for s in face["sections"]
                         for p in s["packets"] if p.get("blk6c") is not None})
    tbp0_to_pic = {t: i for i, t in enumerate(face_tbp0s)}
    npics = len(face_tbp0s)
    # Underlay skip: face sections using ONLY the eye/mouth texture with
    # all UVs in the right half (u > 0.5) are the face-front underlay panel
    # (sec 16 in every sampled face, incl. Liger) — it samples the
    # eye/mouth texture's red/maroon quadrants and shows through as a mask;
    # the detail sections cover it. Skipping it leaves no hole (verified
    # on Nakamura: forehead/eyes/nose all render from the detail sections).
    eye_tbp0 = face_tbp0s[EYE_PIC] if EYE_PIC is not None and EYE_PIC < len(face_tbp0s) else None
    skip_face_secs = set()
    if eye_tbp0 is not None:
        for si, s in enumerate(face["sections"]):
            st = {p["blk6c"] & 0x3FFF for p in s["packets"] if p.get("blk6c") is not None}
            if st == {eye_tbp0}:
                us = [v["uv"][0] for p in s["packets"] for v in p["verts"]]
                if us and min(us) > 0.5:
                    skip_face_secs.add(si)
    verts, normals, uvs, faces, skin, mat_keys = [], [], [], [], [], []
    for kind, si, s in tagged:
        if kind == "face" and si in skip_face_secs:
            continue
        bone_name = name_by_sec.get((kind, si))
        parent_name = by_name[bone_name]["parent"] if bone_name else None
        for p in s["packets"]:
            tbp0 = p["blk6c"] & 0x3FFF if p.get("blk6c") is not None else None
            if kind == "face":
                pic = tbp0_to_pic.get(tbp0, 0) if tbp0 is not None else 0
                pic = min(pic, npics - 1)
                pkt_key = ("face", pic)
                # Sunglasses mesh: skip when the wrestler has no sunglasses
                # (else the shared sunglasses texture renders across the
                # eyes). Keyed on the sunglasses picture's hash identity.
                if SUN_PIC is not None and pic == SUN_PIC and SKIP_SUNGLASSES:
                    continue
                # V flip is per-picture: the eye/mouth texture is stored
                # opposite to the other pictures (proven by test renders:
                # with it flipped, the forehead sampled its red quadrant;
                # unflipped, forehead=skin, eyes=eyes, mouth=teeth).
                vflip = (pic != EYE_PIC)
            else:
                # Body: TBP0 -> (part, sub) -> texture file id.
                vflip = True  # PS2 convention; verified by test render
                pkt_key = ("gray",)
                if tbp0 is not None and tbp0 in TBP0_MAP:
                    part, sub = TBP0_MAP[tbp0]
                    try:
                        fid = BODMAP[rid][part]["files"][str(sub)]
                        pkt_key = ("body", fid)
                    except KeyError:
                        print(f"WARN {rid}: no body file for {part}/{sub} (tbp0 {tbp0:#x})")
            base = len(verts)
            for v in p["verts"]:
                verts.append(k2b(v["pos"]))
                normals.append(k2b_vec(v["nrm"]))
                # PS2 UVs: v=0 is the TOP of the texture (v grows downward);
                # Blender/GLTF: v=0 is the BOTTOM. Flip V (proven by the
                # first test render: unflipped, the beard landed on the
                # forehead and hair on the neck). Eye/mouth pic excepted.
                uvs.append((v["uv"][0], 1.0 - v["uv"][1] if vflip else v["uv"][1]))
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
                mat_keys.append(pkt_key)

    mesh = bpy.data.meshes.new(name + "_mesh")
    mesh.from_pydata(verts, [], faces)
    mesh.update()
    # material_index is set by main() after it creates the materials from
    # mat_keys (returned below).
    uv_layer = mesh.uv_layers.new(name="UVMap")
    for loop in mesh.loops:
        uv_layer.data[loop.index].uv = uvs[loop.vertex_index]
    for poly in mesh.polygons:
        poly.use_smooth = True
    mesh.normals_split_custom_set_from_vertices(normals)
    mesh.update()
    obj = bpy.data.objects.new(name, mesh)
    bpy.context.scene.collection.objects.link(obj)
    groups = {}
    for vi, wlist in enumerate(skin):
        for bname, w in wlist:
            g = groups.get(bname)
            if g is None:
                g = obj.vertex_groups.new(name=bname)
                groups[bname] = g
            g.add([vi], w, "REPLACE")

    # --- shoulder pivot correction (source-truth fix, 2026-11-21) ---
    # The .mdl shoulder joint (vec2, x=+/-0.82) sits buried inside the
    # torso (chest half-width ~1.8-2.2). Rotating the arm 80 deg about
    # that buried pivot swings the elbow inward to x~+/-1.1 -- inside
    # the torso silhouette -- so the deltoid collapses and the arms
    # read as "squashed into the torso" (Mars, 2026-11-21). The real
    # game renders the elbow directly below the shoulder point
    # (GameSpot KoC2 select-screen shot of Tenta, verified 2026-11-21:
    # elbow x == shoulder x within 2%). The effective pivot is the
    # deltoid center: the midpoint between the .mdl joint and the
    # upper-arm section's outer extent, both from the game's own mesh
    # data. The bind-pose mesh is untouched; only the rotation pivot
    # moves, so the T-pose is identical and the arms-down pose matches
    # the game's rendered geometry. Applied after tails are computed
    # so no other bone's geometry changes.
    for b in bones:
        if b["name"] in ("j7_shoulder_R", "j3_shoulder_L") and b.get("sec"):
            si = b["sec"][1]
            s = body["sections"][si]
            xs = [v["pos"][0] for p in s["packets"] for v in p["verts"]]
            jx = b["head"][0]
            extreme = min(xs) if jx < 0 else max(xs)
            b["head"] = ((jx + extreme) / 2.0, b["head"][1], b["head"][2])

    arm_data = bpy.data.armatures.new(name + "_arm")
    arm = bpy.data.objects.new(name + "_arm", arm_data)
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
    bpy.context.view_layer.objects.active = arm
    obj.select_set(True)
    arm.select_set(True)
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.parent_set(type="ARMATURE", keep_transform=True)
    bpy.ops.object.select_all(action="DESELECT")

    # head center (Blender coords, meters): neck + ~45% of head height up
    _, fmax = yrange(face["sections"])  # face already in body space; y DOWN
    head_top_koc2 = min(v["pos"][1] for s in face["sections"]
                        for p in s["packets"] for v in p["verts"])
    head_h_units = neck[1] - head_top_koc2
    head_h_m = head_h_units * SCALE
    neck_b = k2b(neck)
    head_center = (neck_b[0], neck_b[1], neck_b[2] + head_h_m * 0.45)
    return obj, arm, head_center, head_h_m, len(bones), len(verts), len(faces), npics, mat_keys


def make_pic_material(pic_path, name):
    """Principled BSDF with an image texture (sRGB, the game's own colors)."""
    mat = bpy.data.materials.new(name)
    mat.use_nodes = True
    bsdf = mat.node_tree.nodes["Principled BSDF"]
    bsdf.inputs["Roughness"].default_value = 0.9
    tex = mat.node_tree.nodes.new("ShaderNodeTexImage")
    tex.image = bpy.data.images.load(pic_path)
    tex.image.colorspace_settings.name = "sRGB"
    mat.node_tree.links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    return mat


def rotate_bone_about_head(arm, bone_name, angle_rad, axis):
    pb = arm.pose.bones[bone_name]
    head = Vector(pb.head)  # armature space (armature at origin)
    M = (Matrix.Translation(head)
         @ Matrix.Rotation(angle_rad, 4, axis)
         @ Matrix.Translation(-head))
    pb.matrix = M @ pb.matrix
    bpy.context.view_layer.update()


def pose_arms_down(arm):
    # shoulders: arms along +/-X -> down (-Z), 10 deg out from vertical
    rotate_bone_about_head(arm, "j7_shoulder_R", math.radians(-80), "Y")
    rotate_bone_about_head(arm, "j3_shoulder_L", math.radians(80), "Y")
    # elbows: forearms tip slightly forward (-Y)
    rotate_bone_about_head(arm, "j8_elbow_R", math.radians(-15), "X")
    rotate_bone_about_head(arm, "j4_elbow_L", math.radians(-15), "X")


def clear_pose(arm):
    for pb in arm.pose.bones:
        pb.matrix_basis.identity()
    bpy.context.view_layer.update()


def posed_bbox(obj):
    dg = bpy.context.evaluated_depsgraph_get()
    ev = obj.evaluated_get(dg)
    me = ev.to_mesh()
    xs = [v.co.x for v in me.vertices]
    ys = [v.co.y for v in me.vertices]
    zs = [v.co.z for v in me.vertices]
    ev.to_mesh_clear()
    return (min(xs), max(xs)), (min(ys), max(ys)), (min(zs), max(zs))


def setup_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete()
    # material (shared)
    mat = bpy.data.materials.new("koc2mat")
    mat.use_nodes = True
    bsdf = mat.node_tree.nodes["Principled BSDF"]
    bsdf.inputs["Base Color"].default_value = (0.70, 0.68, 0.65, 1.0)
    bsdf.inputs["Roughness"].default_value = 0.9
    # world background = existing portraits' bg
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = BG
    world.node_tree.nodes["Background"].inputs[1].default_value = 1.0
    # lights: key sun + fill sun
    sun = bpy.data.lights.new("sun", "SUN")
    sun.energy = 3.5
    sun_obj = bpy.data.objects.new("sun", sun)
    bpy.context.scene.collection.objects.link(sun_obj)
    sun_obj.rotation_euler = (math.radians(45), math.radians(20), math.radians(30))
    fill = bpy.data.lights.new("fill", "SUN")
    fill.energy = 0.8
    fill_obj = bpy.data.objects.new("fill", fill)
    bpy.context.scene.collection.objects.link(fill_obj)
    fill_obj.rotation_euler = (math.radians(60), math.radians(-35), math.radians(-20))
    # camera
    cam_data = bpy.data.cameras.new("cam")
    cam_data.lens = 50
    cam = bpy.data.objects.new("cam", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    # Software EEVEE (llvmpipe, no GPU) dominates the runtime (~230s per
    # wrestler at 64 samples / 600x800). 16 samples is plenty for a flat
    # material + 2 suns (no AO/volumetrics); verified visually vs 64.
    scene.eevee.taa_render_samples = 16
    scene.render.image_settings.file_format = "PNG"
    return mat, cam


def frame_camera(cam, target, visible_height, res_x, res_y):
    """Position camera on -Y (front), distance from vertical FOV.
    Sensor fit is set explicitly: Blender's AUTO fit does not do what the
    docs imply for portrait renders (verified: model came out at ~56%
    instead of 88% height with AUTO + assumed 24mm vertical sensor)."""
    scene = bpy.context.scene
    scene.render.resolution_x = res_x
    scene.render.resolution_y = res_y
    if res_y > res_x:
        cam.data.sensor_fit = "VERTICAL"
        cam.data.sensor_height = 24.0
        sensor_h = 24.0
    else:
        cam.data.sensor_fit = "HORIZONTAL"
        cam.data.sensor_width = 36.0
        sensor_h = 36.0 * res_y / res_x
    vfov = 2 * math.atan(sensor_h / (2 * 50.0))
    dist = visible_height / (2 * math.tan(vfov / 2))
    cam.location = (target[0], target[1] - dist, target[2])
    d = Vector(target) - cam.location
    cam.rotation_euler = d.to_track_quat("-Z", "Z").to_euler()
    return dist


def main():
    global EYE_PIC, SUN_PIC, SKIP_SUNGLASSES
    import hashlib
    mat, cam = setup_scene()
    # BATCH outputs (do not overwrite the gray originals until validated):
    # renders/color_png/<id>.png (full-body), renders/color_head/<id>.png
    # (headshot), glb_tex/<id>.glb (textured GLB, rest pose).
    out_full = os.path.join(WORKDIR, "renders", "fullcolor_png")
    out_head = os.path.join(WORKDIR, "renders", "fullcolor_head")
    out_glb = os.path.join(WORKDIR, "glb_fullcolor")
    os.makedirs(out_full, exist_ok=True)
    os.makedirs(out_head, exist_ok=True)
    os.makedirs(out_glb, exist_ok=True)
    report = {}
    import time
    for rid in ROSTER_IDS:
        t0 = time.time()
        entry = MAN[rid]
        # Identify the eye/mouth + sunglasses pictures by hash (the pic
        # order varies by file). Also sets how many pic materials to make.
        texfile = 5136 + entry["face_id"]
        EYE_PIC, SUN_PIC = None, None
        npics_on_disk = 0
        while os.path.exists(os.path.join(TEXDIR, f"{texfile:05d}_{npics_on_disk}.png")):
            npics_on_disk += 1
        for pi in range(npics_on_disk):
            h = hashlib.sha256(open(os.path.join(TEXDIR, f"{texfile:05d}_{pi}.png"), "rb").read()).hexdigest()
            if h == EYE_HASH:
                EYE_PIC = pi
            elif h == SUN_HASH:
                SUN_PIC = pi
        # TODO(batch): SKIP_SUNGLASSES from rosterdb appearance.sunglasses
        # (True when id == 0/None). Test wrestlers all have none.
        # PROVEN 2026-11-21: 0/155 manifest wrestlers have sunglasses != 0.
        SKIP_SUNGLASSES = True
        obj, arm, head_center, head_h_m, nbones, nverts, nfaces, npics, mat_keys = build_model(rid, entry)
        t_build = time.time() - t0
        # materials, keyed in first-appearance order:
        #   ("gray",)            -> shared flat gray (untextured fallback)
        #   ("face", pic)        -> face picture pi from tex/<fileid>_<pi>.png
        #   ("body", fileid)     -> body part texture tex/body/<fileid>_0.png
        key_mats = {}
        key_order = []
        for k in mat_keys:
            if k in key_mats:
                continue
            if k[0] == "gray":
                m_ = mat
            elif k[0] == "face":
                pp = os.path.join(TEXDIR, f"{texfile:05d}_{k[1]}.png")
                if os.path.exists(pp):
                    m_ = make_pic_material(pp, f"{rid}_face{k[1]}")
                else:
                    print(f"WARN {rid}: missing {pp}, using gray for face pic {k[1]}")
                    m_ = mat
            else:  # body
                pp = os.path.join(BODY_TEXDIR, f"{k[1]:05d}_0.png")
                if os.path.exists(pp):
                    m_ = make_pic_material(pp, f"{rid}_body{k[1]}")
                else:
                    print(f"WARN {rid}: missing {pp}, using gray for body file {k[1]}")
                    m_ = mat
            key_mats[k] = m_
            key_order.append(k)
        for k in key_order:
            obj.data.materials.append(key_mats[k])
        key_idx = {k: i for i, k in enumerate(key_order)}
        for poly, k in zip(obj.data.polygons, mat_keys):
            poly.material_index = key_idx[k]
        nmats = len(key_order)
        nbody = sum(1 for k in key_order if k[0] == "body")
        nface = sum(1 for k in key_order if k[0] == "face")
        print(f"MATS {rid}: {nmats} total ({nbody} body, {nface} face, "
              f"{'gray' if ('gray',) in key_mats else 'no-gray'})")
        pose_arms_down(arm)
        (xmin, xmax), (ymin, ymax), (zmin, zmax) = posed_bbox(obj)
        cx, cy, cz = (xmin + xmax) / 2, (ymin + ymax) / 2, (zmin + zmax) / 2
        H = zmax - zmin
        W = xmax - xmin
        # full-body: model fills 88% of frame height (450x600: still 1.5x
        # supersampled vs the 300x400 target, ~1.8x faster than 600x800)
        full_path = os.path.join(out_full, rid + ".png")
        dist = frame_camera(cam, (cx, cy, cz), H / 0.88, 450, 600)
        bpy.context.scene.render.filepath = full_path
        bpy.ops.render.render(write_still=True)
        t_full = time.time() - t0 - t_build
        # headshot: head + shoulders, visible height = head_h * 2.4
        head_path = os.path.join(out_head, rid + ".png")
        dist_h = frame_camera(cam, head_center, head_h_m * 2.4, 450, 450)
        bpy.context.scene.render.filepath = head_path
        bpy.ops.render.render(write_still=True)
        t_head = time.time() - t0 - t_build - t_full
        # clear pose, export TEXTURED GLB (rest pose; face textures embedded)
        clear_pose(arm)
        glb_path = os.path.join(out_glb, rid + ".glb")
        bpy.ops.object.select_all(action="DESELECT")
        obj.select_set(True)
        arm.select_set(True)
        bpy.context.view_layer.objects.active = arm
        bpy.ops.export_scene.gltf(filepath=glb_path, export_format="GLB",
                                  export_yup=True, export_apply=True,
                                  use_selection=True)
        t_exp = time.time() - t0 - t_build - t_full - t_head
        report[rid] = {"bones": nbones, "verts": nverts, "faces": nfaces,
                       "npics": npics, "texfile": texfile,
                       "nmats": nmats, "nbody_mats": nbody, "nface_mats": nface,
                       "posed_H_m": round(H, 3), "posed_W_m": round(W, 3),
                       "head_h_m": round(head_h_m, 3),
                       "full_dist": round(dist, 2), "head_dist": round(dist_h, 2),
                       "glb_bytes": os.path.getsize(glb_path),
                       "t_build": round(t_build, 1), "t_full": round(t_full, 1),
                       "t_head": round(t_head, 1), "t_export": round(t_exp, 1)}
        print(f"DONE {rid}: {nbones} bones, {nverts} verts, npics={npics} texfile={texfile} "
              f"mats={nmats} (body {nbody}, face {nface}) "
              f"H={H:.2f}m W={W:.2f}m "
              f"[build {t_build:.0f}s full {t_full:.0f}s head {t_head:.0f}s exp {t_exp:.0f}s]")
        # clean model objects + per-wrestler materials (keep lights/camera/world/gray mat)
        bpy.ops.object.select_all(action="DESELECT")
        obj.select_set(True)
        arm.select_set(True)
        bpy.ops.object.delete()
        for pm in key_mats.values():
            if pm is not mat:
                bpy.data.materials.remove(pm)
    rp = os.path.join(WORKDIR, "renders", f"render_report_fullcolor_{ROSTER_IDS[0]}.json")
    json.dump(report, open(rp, "w"), indent=1)
    print("WROTE", rp)


main()
