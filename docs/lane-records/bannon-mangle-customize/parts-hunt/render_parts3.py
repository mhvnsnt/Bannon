"""Re-render small parts with render_fixed.py's PROVEN framing:
move objects to origin, FOV-based distance, look at origin.
(v2's relative-offset framing left small parts as specks.)
Denoising OFF (this build has no OpenImageDenoiser).
Usage: xvfb-run -a blender -b --python render_parts3.py
"""
import glob
import math
import os

import bpy
from mathutils import Vector

PARTS = "/home/hatch/workspace/bannon-mangle-customize/parts"
RENDERS = "/home/hatch/workspace/bannon-mangle-customize/parts-hunt/renders"

import sys

_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
TARGETS = _argv if _argv else [
    "sunglasses_bret_hart",
    "sunglasses_viscera",
    "chain_jeff_hardy",
    "vest_lita",
    "mask_abyss_fallback",
    "wristband_cactus_base",
    "jacket_cactus_nowayout",
]


def clear():
    # Bulletproof: ops-based select+delete does NOT remove the phantom
    # Icosphere Blender's glTF importer spawns for skinned files.
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures,
                 bpy.data.worlds):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def render_one(name, glb_path):
    clear()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES", flush=True)
        return
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = Vector((max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs)))
    print(f"{name}: center={tuple(round(v, 3) for v in center)} "
          f"size={tuple(round(v, 3) for v in size)}", flush=True)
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
    aspect = 1.0
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    dist = max((size.z / 2 * 1.25) / math.tan(fov_v / 2),
               (max(size.x, size.y) / 2 * 1.25) / math.tan(fov_h / 2))
    direction = Vector((0.45, -1.0, 0.22)).normalized()
    cam.location = direction * dist
    cam.data.clip_start = 0.01
    look_at(cam, Vector((0, 0, 0)))
    print(f"{name}: dist={dist:.3f}", flush=True)
    world = bpy.data.worlds.new("W")
    world.use_nodes = True
    bg = world.node_tree.nodes["Background"]
    bg.inputs["Color"].default_value = (0.85, 0.85, 0.85, 1.0)
    bg.inputs["Strength"].default_value = 1.0
    bpy.context.scene.world = world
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
    scene.cycles.samples = 16
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 512
    scene.render.resolution_y = 512
    scene.render.filepath = os.path.join(RENDERS, name + ".png")
    bpy.ops.render.render(write_still=True)
    print(f"{name}: rendered", flush=True)


for name in TARGETS:
    try:
        render_one(name, os.path.join(PARTS, name + ".glb"))
    except Exception as e:
        print(f"{name}: FAILED {e!r}", flush=True)
print("RENDER3 DONE", flush=True)
