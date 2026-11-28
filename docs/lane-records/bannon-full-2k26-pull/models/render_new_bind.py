#!/usr/bin/env python3
"""Lane (b)4 — BIND renders only for the 19 new textured GLBs.

Idle jobs REMOVED: render_new.py applied the idle pose DIRECTLY, which
mangles raw-converter GLBs (mirrored rest frames). Posed renders live in
render_posed.py (conjugation retarget). This script does bind only.

Original docstring:
Lane (b)2 — batch renders for the 19 new textured GLBs.

Bind pose for all (the male idle clip explodes female rigs — proven on
Alexa/Bianca/Iyo; bind is the honest texture/proportion check), plus
idle-front for the 4 male pre-extracted models (male rigs take the clip
fine, proven on Cody/Punk), plus a bind-front of Kelly Kelly's existing
JOEMASHUPS mod GLB for the default-vs-backport visual comparison.

Jobs: 5 prex bind front+3/4, 14 refs bind front, 4 men idle front,
1 Kelly-mod bind front = 29 renders.
"""
import json, math, os, sys
import bpy
from mathutils import Quaternion, Vector

MODELS = "/home/hatch/workspace/bannon-full-2k26-pull/models"
POSE = json.load(open("/home/hatch/workspace/bannon-idle-rig-fix/idle_pose.json"))
OUT = os.path.join(MODELS, "renders-new")
os.makedirs(OUT, exist_ok=True)

REFS = ["referee_f_00", "referee_f_20", "referee_f_30", "referee_f_40",
        "referee_f_50", "referee_f_60", "referee_f_70", "referee_f_80",
        "referee_f_90", "referee_f_2_00", "referee_f_2_10",
        "referee_f_2_20", "referee_f_2_30", "referee_f_2_40"]
PREX = [("goldust", "default_attire", True),
        ("daniel_garcia", "default_attire", True),
        ("eddie_guerrero", "summerslam_2005", True),
        ("shawn_michaels", "survivor_series_1997", True),
        ("kelly_kelly", "2k26_stock", False)]

JOBS = []  # (name, glb_path, mode, views)
for slug in REFS:
    JOBS.append((f"{slug}__base",
                 os.path.join(MODELS, "textured-femref", slug, "base.glb"),
                 "bind", ["front"]))
for slug, att, male in PREX:
    JOBS.append((f"{slug}__{att}",
                 os.path.join(MODELS, "textured-prex", slug, att + ".glb"),
                 "bind", ["front", "threeq"]))
JOBS.append(("kelly_kelly__mod_default",
             os.path.join(MODELS, "compare", "kelly_kelly_default.glb"),
             "bind", ["front"]))


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def apply_idle_pose():
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        return 0
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    applied = 0
    for name, tr in POSE["bones"].items():
        if name in pb:
            q = tr["q"]
            loc = tr["loc"]
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            pb[name].location = Vector((loc[0], loc[1], loc[2]))
            applied += 1
    bpy.context.view_layer.update()
    return applied


def render_job(name, glb_path, mode, views):
    tag = f"{name}_{mode}"
    done = all(os.path.exists(os.path.join(OUT, f"{tag}_{v}.png"))
               for v in views)
    if done:
        print(f"skip {tag} (exists)", flush=True)
        return
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if mode == "idle":
        n = apply_idle_pose()
        print(f"  {tag}: idle applied {n} bones", flush=True)
    bpy.context.view_layer.update()
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2,
                     (min(zs)+max(zs))/2))
    size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
    print(f"  {tag}: bbox={tuple(round(v, 2) for v in size)}", flush=True)
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    sun_data = bpy.data.lights.new("Key", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Key", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill_data = bpy.data.lights.new("Fill", "SUN")
    fill_data.energy = 1.0
    fill = bpy.data.objects.new("Fill", fill_data)
    bpy.context.scene.collection.objects.link(fill)
    fill.rotation_euler = (math.radians(70), 0, math.radians(-120))
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 24
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 576
    scene.render.resolution_y = 768
    scene.render.image_settings.file_format = "PNG"
    dirs = {"front": Vector((0.0, -1.0, 0.15)),
            "threeq": Vector((0.45, -1.0, 0.22))}
    for v in views:
        out_path = os.path.join(OUT, f"{tag}_{v}.png")
        if os.path.exists(out_path):
            continue
        cam_data = bpy.data.cameras.new("Cam" + v)
        cam_data.lens = 50
        cam_data.sensor_fit = "VERTICAL"
        cam = bpy.data.objects.new("Cam" + v, cam_data)
        bpy.context.scene.collection.objects.link(cam)
        scene.camera = cam
        fov_v = cam_data.angle
        aspect = 768/1024
        fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
        dist = max((size.z/2*1.12)/math.tan(fov_v/2),
                   (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
        cam.location = dirs[v].normalized()*dist
        look_at(cam, Vector((0, 0, 0)))
        scene.render.filepath = out_path
        bpy.ops.render.render(write_still=True)
        print(f"rendered {tag} {v}", flush=True)


for name, path, mode, views in JOBS:
    try:
        render_job(name, path, mode, views)
    except Exception as e:
        print(f"{name} {mode}: FAILED: {e}", flush=True)
print("RENDER-NEW DONE", flush=True)
