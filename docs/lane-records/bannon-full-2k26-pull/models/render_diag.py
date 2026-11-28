#!/usr/bin/env python3
"""Diagnostic: render female GLBs in BIND pose and ROTATIONS-ONLY idle pose.

The full idle application (rotation + location from the male entrance clip
8407) explodes female rigs — limbs stretch 3x. Test whether the GLBs are
clean in bind pose (proves the GLB is fine; the render harness is at fault)
and whether rotations-only idle works on female rigs.
"""
import glob, json, math, os, sys
import bpy
from mathutils import Quaternion, Vector

MODELS = "/home/hatch/workspace/bannon-full-2k26-pull/models"
POSE = json.load(open("/home/hatch/workspace/bannon-idle-rig-fix/idle_pose.json"))
OUT = os.path.join(MODELS, "renders-diag")
os.makedirs(OUT, exist_ok=True)

TARGETS = [
    ("alexa_bliss_2019__default_attire",
     os.path.join(MODELS, "textured-glb/alexa_bliss_2019/default_attire.glb")),
    ("bianca_belair_2019__default_attire",
     os.path.join(MODELS, "textured-glb/bianca_belair_2019/default_attire.glb")),
]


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


def apply_pose(rot_only):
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
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            if not rot_only:
                loc = tr["loc"]
                pb[name].location = Vector((loc[0], loc[1], loc[2]))
            applied += 1
    bpy.context.view_layer.update()
    return applied


def render_one(name, glb_path, mode):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if mode == "bind":
        print(f"{name} bind: no pose", flush=True)
    else:
        n = apply_pose(rot_only=True)
        print(f"{name} rotonly: applied {n} bones", flush=True)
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
    print(f"  {name} {mode}: bbox size={tuple(round(v, 2) for v in size)}",
          flush=True)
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
    cam_data = bpy.data.cameras.new("Cam")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Cam", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    cam.location = Vector((0.0, -1.0, 0.15)).normalized()*dist
    look_at(cam, Vector((0, 0, 0)))
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 24
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 576
    scene.render.resolution_y = 768
    scene.render.image_settings.file_format = "PNG"
    scene.render.filepath = os.path.join(OUT, f"{name}_{mode}_front.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} {mode}", flush=True)


for name, path in TARGETS:
    render_one(name, path, "bind")
    render_one(name, path, "rotonly")
print("DIAG DONE", flush=True)
