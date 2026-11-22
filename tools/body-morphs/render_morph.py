"""Render the Melissa blend morph proof (Cycles CPU, 32 samples, 768x1024,
3/4 front view — same setup as the wave renderers).

Imports the morphed GLB, drives the Body_Chyna shape key to a given weight,
renders. Also renders a body-only variant (outfit hidden) to show the pure
body morph, and the baked static 50% GLB as a cross-check.

Usage:
  blender -b --python render_morph.py [-- <names...>]
  With names given (after --), only those renders run — resume support
  after an interrupted run (e.g. -- melissa_bodyonly_050_front).
"""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)
MORPH_GLB = os.path.join(WORK, "out", "melissa_kennedy_blend.glb")
BAKED_GLB = os.path.join(WORK, "out", "melissa_kennedy_baked50.glb")

OUTFIT_NAMES = ["outfit:skinned", "outfit", "M_Kneepads",
                "M_R_Elbowpad", "M_L_Elbowpad", "M_Shoes"]


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def setup_scene():
    scene = bpy.context.scene
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.07, 0.07, 0.09, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    sun_data = bpy.data.lights.new("Key", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("Key", sun_data)
    scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill_data = bpy.data.lights.new("Fill", "SUN")
    fill_data.energy = 1.0
    fill = bpy.data.objects.new("Fill", fill_data)
    scene.collection.objects.link(fill)
    fill.rotation_euler = (math.radians(70), 0, math.radians(-120))
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"


def frame_and_render(name):
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    corners = []
    for o in meshes:
        if o.hide_render:
            continue
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2,
                     (min(zs)+max(zs))/2))
    size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= center
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    direction = Vector((0.45, -1.0, 0.22)).normalized()
    cam.location = direction*dist
    look_at(cam, Vector((0, 0, 0)))
    out = os.path.join(OUT_DIR, name + ".png")
    bpy.context.scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} -> {out}", flush=True)


def set_morph(weight):
    """Set the Body_Chyna shape key on the M_Body mesh object."""
    found = []
    for o in bpy.context.scene.objects:
        if o.type != "MESH" or not o.data.shape_keys:
            continue
        for kb in o.data.shape_keys.key_blocks:
            if kb.name != "Basis":
                kb.value = weight
                found.append((o.name, kb.name, weight))
    print(f"morph keys set: {found}", flush=True)
    return found


def hide_outfit():
    hidden = []
    for o in bpy.context.scene.objects:
        if o.type == "MESH" and o.name in OUTFIT_NAMES:
            o.hide_render = True
            hidden.append(o.name)
    print(f"outfit hidden: {hidden}", flush=True)


def render_morph(name, weight, body_only=False):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=MORPH_GLB)
    set_morph(weight)
    if body_only:
        hide_outfit()
    setup_scene()
    frame_and_render(name)


def render_baked(name):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=BAKED_GLB)
    setup_scene()
    frame_and_render(name)


def main():
    wanted = None
    if "--" in sys.argv:
        wanted = set(sys.argv[sys.argv.index("--") + 1:])
    jobs = [
        ("melissa_morph_000_front", lambda: render_morph("melissa_morph_000_front", 0.0)),
        ("melissa_morph_050_front", lambda: render_morph("melissa_morph_050_front", 0.5)),
        ("melissa_morph_100_front", lambda: render_morph("melissa_morph_100_front", 1.0)),
        ("melissa_bodyonly_050_front", lambda: render_morph("melissa_bodyonly_050_front", 0.5, body_only=True)),
        ("melissa_baked50_front", lambda: render_baked("melissa_baked50_front")),
    ]
    for name, fn in jobs:
        if wanted is not None and name not in wanted:
            print(f"skip {name} (not requested)", flush=True)
            continue
        fn()
    print("ALL RENDERS DONE", flush=True)


main()
