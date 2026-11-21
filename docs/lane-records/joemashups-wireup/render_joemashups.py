"""Render all JOEMASHUPS 2K26 GLBs to front-view PNGs (Blender 4.0, EEVEE).
Adapted from ~/workspace/bannon-renders/render_models.py.
Run under xvfb-run: xvfb-run -a blender -b --python render_joemashups.py
"""
import math
import os
import sys

import bpy
from mathutils import Vector

GLB_DIR = "/home/hatch/workspace/joemashups-wireup/converted"
OUT_DIR = "/home/hatch/workspace/joemashups-wireup/renders"
os.makedirs(OUT_DIR, exist_ok=True)

# Main models only (skip outfit-only variants + props).
MODELS = [
    "austin_theory_vision",
    "big_e_nxt",
    "bron_breakker_backlash",
    "cm_punk_joemashups",
    "cm_punk_wm42",
    "edge_rated_rko",
    "el_grande_americano_default",
    "finn_balor_2026",
    "ishowspeed_wm42",
    "john_cena_snme",
    "kelly_kelly_default",
    "kendal_grey_default",
    "logan_paul_vision",
    "nic_nemeth_2026",
    "pac_26_default",
    "pac_nxt_neville",
    "randy_orton_rated_rko",
    "randy_orton_wm42",
    "roman_reigns_joemashups",
    "roman_reigns_wm42",
    "rusev_wm42",
    "test_default",
    "torrie_wilson_default",
]

# Optional: render only names passed on the command line after "--".
argv = sys.argv
if "--" in argv:
    only = argv[argv.index("--") + 1:]
    if only:
        MODELS = [m for m in MODELS if m in only]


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


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)

    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import")
        return False
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2,
                     (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    print(f"{name}: {len(meshes)} meshes, size={tuple(round(v, 3) for v in size)}")

    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    center = Vector((0, 0, 0))

    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    height = size.z
    width = max(size.x, size.y)
    dist_v = (height / 2 * 1.12) / math.tan(fov_v / 2)
    dist_h = (width / 2 * 1.12) / math.tan(fov_h / 2)
    dist = max(dist_v, dist_h)
    direction = Vector((0.45, -1.0, 0.22)).normalized()
    cam.location = center + direction * dist
    look_at(cam, center)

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
    # Cycles CPU: EEVEE is broken right now (libEGL.so.1 wiped by the
    # ~14:32 VM restart; apt is locked by the system os-intent replay).
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = "PNG"
    out = os.path.join(OUT_DIR, name + ".png")
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"{name}: rendered -> {out}")
    return True


done = 0
failed = []
for model_name in MODELS:
    path = os.path.join(GLB_DIR, model_name + ".glb")
    if not os.path.exists(path):
        print(f"{model_name}: MISSING {path}")
        failed.append(model_name)
        continue
    try:
        if render_one(model_name, path):
            done += 1
        else:
            failed.append(model_name)
    except Exception as e:
        print(f"{model_name}: FAILED {e}")
        failed.append(model_name)

print(f"ALL DONE: {done} rendered, {len(failed)} failed: {failed}")
