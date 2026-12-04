#!/usr/bin/env python3
"""render_idle.py — idle renders for re-rigged GLBs (Cycles CPU, 32 samples,
768x1024, FRONT + 3/4 front views).

THE FIX for the posed-render tilt: the old render_posed.py applied a FAKE
Euler pose (one shoulder X +0.6, one thigh X -0.5, one spine Z +0.3 ≈ 17°
sideways lean on a single spine joint, asymmetric — one arm up, one down).
This script applies a REAL WWE 2K26 animation frame instead: the idle pose
JSON (idle_pose.json — Entrance 8407 f=1355, the final held standing frame;
no idle clip exists in the 97-clip AnimIT bank, so the closest standing
clip is used and stated plainly). Pose application is the Toxin lane's
proven direct method (pose bones in QUATERNION mode, q + loc per bone;
validated to <1 cm vs independent Python FK).

Scene is the wave-3h scene (same lights/background/camera math as
render_posed.py) so idle renders are directly comparable to the old ones.

Usage: blender -b --python render_idle.py [-- <glb_dir> <out_dir> <pose_json>]
Defaults: rigged/ -> renders/ next to this script's workdir, idle_pose.json.
"""
import glob, json, math, os, sys
import bpy
from mathutils import Quaternion, Vector

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB_DIR = _argv[0] if len(_argv) > 0 else os.path.join(WORK, "rigged")
OUT_DIR = _argv[1] if len(_argv) > 1 else os.path.join(WORK, "renders")
POSE_JSON = _argv[2] if len(_argv) > 2 else os.path.join(WORK, "idle_pose.json")
os.makedirs(OUT_DIR, exist_ok=True)

POSE = json.load(open(POSE_JSON))
print(f"IDLE POSE: {POSE.get('move_name')} f={POSE.get('clip_frame')} "
      f"({len(POSE['bones'])} bones)", flush=True)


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
    """Apply the real 2K26 idle frame. NO Euler rotations anywhere."""
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        print("  IDLE: no armature — bind pose render", flush=True)
        return 0
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = "QUATERNION"
    applied = 0
    missing = []
    for name, tr in POSE["bones"].items():
        if name in pb:
            q = tr["q"]
            loc = tr["loc"]
            pb[name].rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
            pb[name].location = Vector((loc[0], loc[1], loc[2]))
            applied += 1
        else:
            missing.append(name)
    bpy.context.view_layer.update()
    print(f"  IDLE: applied {applied} bones"
          + (f", missing {len(missing)}: {missing[:5]}" if missing else ""),
          flush=True)
    return applied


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
    return size


def add_camera(size, direction, name):
    cam_data = bpy.data.cameras.new(name)
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new(name, cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    cam.location = direction.normalized()*dist
    look_at(cam, Vector((0, 0, 0)))
    return cam


def add_lights():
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


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    apply_idle_pose()
    size = setup_scene(meshes)
    add_lights()
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 16  # bone-twist: 16 samples is plenty for
    # pose/geometry eye-checks (textures are gate-A3-verified); 64
    # under the current load would take hours for the batch.
    # NOTE: this Blender build has NO OpenImageDenoiser — use_denoising
    # raises a fatal error. 64 samples (2x the old 32) compensates.
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"
    # front view
    cam_f = add_camera(size, Vector((0.0, -1.0, 0.15)), "CamFront")
    scene.render.filepath = os.path.join(OUT_DIR, name + "_idle_front.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} idle front", flush=True)
    # 3/4 view (same direction as the old posed renders) — just add a
    # second camera and switch to it; removing the first camera breaks
    # the RNA reference to its data block.
    add_camera(size, Vector((0.45, -1.0, 0.22)), "CamThreeQ")
    scene.render.filepath = os.path.join(OUT_DIR, name + "_idle_threeq.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} idle 3/4", flush=True)
    return True


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    print(f"idle batch render: {len(files)} GLBs", flush=True)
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
    print(f"IDLE BATCH RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
