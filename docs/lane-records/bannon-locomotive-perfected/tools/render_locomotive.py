#!/usr/bin/env python3
"""Bind + posed renders for Locomotive's retargeted GLBs (Cycles CPU,
32 samples, 768x1024, 3/4 front view) — same scene as the wave-3h
render_posed.py, but the pose uses EXPLICIT 2K26 joint names and the
angles that prove anatomically-correct deformation on the universal
rig: elbow flexes the forearm forward, knee folds the shin back,
shoulder raises the arm, spine bends. If any axis bends the wrong way
the look-check catches it and the POSE table below gets corrected —
that correction is part of the template.

Usage: blender -b --python render_locomotive.py [-- <glb_dir> <out_dir>]
Defaults: rigged/ -> renders/ next to this script's workdir.
"""
import glob, math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB_DIR = _argv[0] if len(_argv) > 0 else os.path.join(WORK, "rigged")
OUT_DIR = _argv[1] if len(_argv) > 1 else os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)

# (joint, axis, radians) — pose-bone local space (Blender import of glTF).
# PROBED (tools/probe_axes.py, 2026-11-21): on the 2K26 rig the bone
# axis is local X, so X rotations are TWISTS (zero positional change
# for elbow/knee) — flexion is local Y NEGATIVE for all three joints:
#   elbow Y-90: wrist -0.35 X, -0.17 Y (forward), +0.09 Z (up)
#   knee  Y-90: ankle +0.47 Y (backward), +0.50 Z (up)
#   shoulder Y-90: wrist -0.62 X, -0.45 Y (forward), +0.17 Z (up)
# Blender preserves the glTF local axes (probe deltas match pose_test.py
# exactly under the (x,y,z)->(x,-z,y) frame map). The first batch used X
# axes (copied from the 3h mod-rig script) and produced no flexion —
# corrected here. Spine Z is a lateral bend (head +/-0.62 X at 90 deg).
POSE = [
    ("J_Shoulder_L", "Y", -0.6),   # arm raises forward (~35 deg)
    ("J_Elbow_L", "Y", -1.4),      # forearm folds forward/up (~80 deg)
    ("J_Knee_L", "Y", -1.2),       # shin folds back/up (~70 deg)
    ("J_Spine1", "Z", 0.3),        # slight lateral bend (~17 deg)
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


def pose_armature():
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        print("  POSE: no armature — bind pose render", flush=True)
        return []
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    posed = []
    for bn, axis, ang in POSE:
        if bn in arm.pose.bones:
            pb = arm.pose.bones[bn]
            pb.rotation_mode = "XYZ"
            setattr(pb.rotation_euler, axis.lower(), ang)
            posed.append((bn, axis, ang))
        else:
            print(f"  POSE: {bn} NOT FOUND", flush=True)
    bpy.ops.object.mode_set(mode="OBJECT")
    print(f"  POSE: {posed}", flush=True)
    return posed


def setup_scene(meshes):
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
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    setup_scene(meshes)
    scene = bpy.context.scene
    # bind pose
    scene.render.filepath = os.path.join(OUT_DIR, name + "_bind.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} bind", flush=True)
    # posed
    pose_armature()
    bpy.context.view_layer.update()
    scene.render.filepath = os.path.join(OUT_DIR, name + "_posed.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} posed", flush=True)
    return True


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    print(f"locomotive batch render: {len(files)} GLBs", flush=True)
    ok = fail = 0
    for glb in files:
        name = os.path.splitext(os.path.basename(glb))[0]
        try:
            if render_one(name, glb):
                ok += 1
            else:
                fail += 1
        except Exception as e:
            print(f"{name}: FAILED: {e}", flush=True)
            fail += 1
    print(f"BATCH RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
