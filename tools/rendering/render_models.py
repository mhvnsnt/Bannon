"""Render the four Numbered character GLBs to preview PNGs (Blender 4.0, EEVEE).

Paths are repo-relative: the GLBs live in assets/models/dropins/ and the
renders go to assets/models/dropins/renders/ next to them. Run from a repo
checkout (Blender: blender -b -P tools/rendering/render_models.py).
"""
import math
import os

import bpy
from mathutils import Vector

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

MODELS = [
    ("PERK_SPANGLED",
     os.path.join(REPO_ROOT, "assets/models/dropins/PERK_SPANGLED.glb")),
    ("STONE_CORE",
     os.path.join(REPO_ROOT, "assets/models/dropins/STONE_CORE.glb")),
    ("O_GODD_DAMME",
     os.path.join(REPO_ROOT, "assets/models/dropins/O_GODD_DAMME.glb")),
    ("WILDEBEEST",
     os.path.join(REPO_ROOT, "assets/models/dropins/WILDEBEEST.glb")),
]

OUT_DIR = os.path.join(REPO_ROOT, "assets/models/dropins/renders")
os.makedirs(OUT_DIR, exist_ok=True)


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
        return
    # Combined world-space bounds.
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

    # Re-center the whole model at the origin.
    root = bpy.context.scene.objects[0]
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    center = Vector((0, 0, 0))

    # Camera: 3/4 front view, fitted to the model.
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle  # vertical FOV (sensor_fit VERTICAL)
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

    # Lights: key sun + fill sun + dark world.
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
    scene.render.engine = "BLENDER_EEVEE"  # 4.0: EEVEE-Next is plain BLENDER_EEVEE
    scene.eevee.taa_render_samples = 64
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = "PNG"
    out = os.path.join(OUT_DIR, name + ".png")
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"{name}: rendered -> {out}")


for model_name, model_path in MODELS:
    render_one(model_name, model_path)

print("ALL DONE")
