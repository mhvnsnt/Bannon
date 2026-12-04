#!/usr/bin/env python3
"""Lane (b)4 — POSED renders for the 19 new-batch GLBs via the conjugation
retarget (Goldust kit method).

NEVER apply a pose directly to these GLBs: raw-converter skeletons have
MIRRORED rest frames vs the fixed universal rig (spine rest orientations
differ by exactly 180 deg) and direct application MANGLERS the pose.
Per joint: T_g = B_g^-1 . B_r . T_r . B_r^-1 . B_g, with B_r from
ref_rest_world.json (fixed rig) and B_g from the GLB's own rest frame.
Verified numerically first by verify_retarget_batch.py (must be 19 PASS
before this runs).

Pose: idle_pose_2k26.json (Entrance 8407 frame 1355, the final held
standing frame; NO true idle clip exists in the 97-clip bank).
Jobs: idle front for all 19 + idle 3/4 for the 5 pre-extracted models.
Prex: 64 samples, 768x1024 (goldust-kit standard). Refs: 24 samples,
576x768 (pose check only — bind renders already prove texture).
Resumable: existing outputs are skipped.
"""
import json, math, os, sys
import bpy
from mathutils import Matrix, Quaternion, Vector

MODELS = "/home/hatch/workspace/bannon-full-2k26-pull/models"
SHOWME = "/home/hatch/workspace/bannon-goldust-showme"
OUT = os.path.join(MODELS, "renders-new")
os.makedirs(OUT, exist_ok=True)

POSE = json.load(open(os.path.join(SHOWME, "idle_pose_2k26.json")))
REF_REST = json.load(open(os.path.join(SHOWME, "ref_rest_world.json")))
print(f"IDLE POSE: {POSE.get('move_name')} f={POSE.get('clip_frame')} "
      f"({len(POSE['bones'])} bones)", flush=True)
print(f"REF REST: {len(REF_REST)} bones", flush=True)

REFS = ["referee_f_00", "referee_f_20", "referee_f_30", "referee_f_40",
        "referee_f_50", "referee_f_60", "referee_f_70", "referee_f_80",
        "referee_f_90", "referee_f_2_00", "referee_f_2_10",
        "referee_f_2_20", "referee_f_2_30", "referee_f_2_40"]
PREX = [("goldust", "default_attire"), ("daniel_garcia", "default_attire"),
        ("eddie_guerrero", "summerslam_2005"),
        ("shawn_michaels", "survivor_series_1997"),
        ("kelly_kelly", "2k26_stock")]

# (name, glb_path, views, samples, res)
JOBS = []
for slug in REFS:
    JOBS.append((f"{slug}__base",
                 os.path.join(MODELS, "textured-femref", slug, "base.glb"),
                 ["front"], 24, (576, 768)))
for slug, att in PREX:
    JOBS.append((f"{slug}__{att}",
                 os.path.join(MODELS, "textured-prex", slug, att + ".glb"),
                 ["front", "threeq"], 64, (768, 1024)))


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


def pose_retarget():
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        print("  IDLE: no armature — bind pose render", flush=True)
        return 0
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    applied = 0
    for name, tr in POSE["bones"].items():
        if name in pb and name in REF_REST:
            q_r = Quaternion((tr["q"][0], tr["q"][1], tr["q"][2], tr["q"][3]))
            loc_r = Vector((tr["loc"][0], tr["loc"][1], tr["loc"][2]))
            T_r = Matrix.Translation(loc_r) @ q_r.to_matrix().to_4x4()
            B_r = Matrix(REF_REST[name])
            B_g = Matrix(pb[name].bone.matrix_local)
            T_g = B_g.inverted() @ B_r @ T_r @ B_r.inverted() @ B_g
            pb[name].rotation_quaternion = T_g.to_quaternion()
            pb[name].location = T_g.to_translation()
            applied += 1
    bpy.context.view_layer.update()
    print(f"  IDLE-RETARGET: applied {applied} bones", flush=True)
    return applied


def render_job(name, glb_path, views, samples, res):
    tag = f"{name}_idle"
    done = all(os.path.exists(os.path.join(OUT, f"{tag}_{v}.png"))
               and os.path.getsize(os.path.join(OUT, f"{tag}_{v}.png")) > 0
               for v in views)
    if done:
        print(f"skip {tag} (exists)", flush=True)
        return
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    for o in list(bpy.context.scene.objects):
        if o.type == "MESH" and o.name == "Icosphere":
            bpy.data.objects.remove(o, do_unlink=True)
            print("  removed importer Icosphere artifact", flush=True)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return
    pose_retarget()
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
    scene.cycles.samples = samples
    scene.cycles.use_denoising = False
    scene.render.resolution_x = res[0]
    scene.render.resolution_y = res[1]
    scene.render.image_settings.file_format = "PNG"
    dirs = {"front": Vector((0.0, -1.0, 0.15)),
            "threeq": Vector((0.45, -1.0, 0.22))}
    for v in views:
        out_path = os.path.join(OUT, f"{tag}_{v}.png")
        if os.path.exists(out_path) and os.path.getsize(out_path) > 0:
            continue
        cam_data = bpy.data.cameras.new("Cam" + v)
        cam_data.lens = 50
        cam_data.sensor_fit = "VERTICAL"
        cam = bpy.data.objects.new("Cam" + v, cam_data)
        bpy.context.scene.collection.objects.link(cam)
        scene.camera = cam
        fov_v = cam_data.angle
        aspect = res[0]/res[1]
        fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
        dist = max((size.z/2*1.12)/math.tan(fov_v/2),
                   (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
        cam.location = dirs[v].normalized()*dist
        look_at(cam, Vector((0, 0, 0)))
        scene.render.filepath = out_path
        bpy.ops.render.render(write_still=True)
        print(f"rendered {tag} {v}", flush=True)


for name, path, views, samples, res in JOBS:
    try:
        render_job(name, path, views, samples, res)
    except Exception as e:
        print(f"{name} idle: FAILED: {e}", flush=True)
print("RENDER-POSED DONE", flush=True)
