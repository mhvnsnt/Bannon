"""Render the pre-deformed LBS flex GLBs (posed/*_flex.glb) — the TRUE posed
proof: elbow 90 deg flex + knee 90 deg flex, deformed by pose_deform_fixed.py
(world-frame anatomical axes). No armature posing at render time: the mesh
is already deformed and rest skinning is identity, so Blender renders it
as-is.

Camera is a front-LEFT 3/4 view (direction (1.0, -0.7, 0.25)) so both
flexes read: the left forearm swings toward the camera-front and the left
shin swings back behind the body. The plain front view foreshortens both.

Usage: blender -b --python render_flex.py -- <out_dir>
Idempotent — skips existing PNGs.
"""
import math, os, sys
import bpy
from mathutils import Vector

OUT_DIR = sys.argv[sys.argv.index("--") + 1]
os.makedirs(OUT_DIR, exist_ok=True)
WORK = os.path.expanduser('~/workspace/bannon-toxin-perfected')
POSED = os.path.join(WORK, 'posed')

ATTIREs = ['havoc89', 'havoc93', 'iquit', 'njpw_rude', 'cotc_xv', 'poster', 'vs_rich91']


def clear_scene():
    for obj in list(bpy.data.objects):
        bpy.data.objects.remove(obj, do_unlink=True)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.cameras,
                 bpy.data.lights, bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def look_at(obj, target):
    direction = target - obj.location
    obj.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()


def setup_scene():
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
    scene.render.resolution_x = 640
    scene.render.resolution_y = 853
    scene.render.image_settings.file_format = "PNG"


def frame_camera():
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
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
    aspect = 640/853
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    # front-LEFT 3/4: left arm is at Blender +X; the flexes swing along Y
    direction = Vector((1.0, -0.7, 0.25)).normalized()
    cam.location = direction*dist
    look_at(cam, Vector((0, 0, 0)))


def render_one(name, glb_path):
    out = os.path.join(OUT_DIR, name + ".png")
    if os.path.exists(out):
        print(f"SKIP {name} (exists)", flush=True)
        return True
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    print(f"{name}: meshes={len(meshes)} (pre-deformed flex)", flush=True)
    setup_scene()
    frame_camera()
    bpy.context.scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} -> {out}", flush=True)
    return True


def main():
    ok = fail = 0
    jobs = [(f"sting_{att}_fixed_flex",
             os.path.join(POSED, f"sting_{att}_flex.glb")) for att in ATTIREs]
    jobs.append(("cody_fixed_flex", os.path.join(POSED, "cody_flex.glb")))
    # stripped donor: proves the vector-strip fixes the SOURCE defect too
    jobs.append(("cody_stripped_flex",
                 os.path.join(POSED, "cody_stripped_flex.glb")))
    for name, glb in jobs:
        try:
            if render_one(name, glb):
                ok += 1
            else:
                fail += 1
        except Exception as e:
            print(f"{name}: FAILED: {e}", flush=True)
            fail += 1
    print(f"TOXIN FLEX RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
