"""Render the FIXED (ZYX) rigged Sting GLBs: Cycles rest fronts + naive-posed
frames for ALL 7 attires (posed renders are required — bind-pose renders
alone don't prove the skinning), plus the fixed Cody donor posed under the
identical pose for comparison.

Same setup as the sting lane's render_sting.py (so the fixed renders are
directly comparable to the old rigged renders), except: resolution
640x853 (skinning lane's posed-render size), and the script SKIPS any
render whose PNG already exists (idempotent — safe to re-run after a
restart).

With the Euler fix, the naive local-X elbow/knee pose should now flex
anatomically (forearm forward, shin back) — the old lane's naive pose
looked wrong on both files because the skeleton was upside-down.

Usage: blender -b --python render_toxin.py -- <out_dir> [front|posed|cody|all]
"""
import math, os, sys
import bpy
from mathutils import Vector

OUT_DIR = sys.argv[sys.argv.index("--") + 1]
WHICH = sys.argv[sys.argv.index("--") + 2] if len(sys.argv) > sys.argv.index("--") + 2 else "all"
os.makedirs(OUT_DIR, exist_ok=True)
WORK = os.path.expanduser('~/workspace/bannon-toxin-perfected')
RIGGED = os.path.join(WORK, 'rigged')
CODY = os.path.join(WORK, 'glbs', 'cody_default_fixed.glb')

ATTIREs = ['havoc89', 'havoc93', 'iquit', 'njpw_rude', 'cotc_xv', 'poster', 'vs_rich91']


def clear_scene():
    # Robust clear: remove EVERY object directly (the ops-based clear left
    # one mesh object behind per import — mesh counts grew 16,17,18...).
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
    direction = Vector((0.45, -1.0, 0.22)).normalized()
    cam.location = direction*dist
    look_at(cam, Vector((0, 0, 0)))


def render_one(name, glb_path, pose=None):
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
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
    print(f"{name}: meshes={len(meshes)} armature={'yes ' + str(len(arm.data.bones)) + ' bones' if arm else 'NONE'}", flush=True)
    if pose and arm:
        bpy.context.view_layer.objects.active = arm
        bpy.ops.object.mode_set(mode='POSE')
        for bn, deg in pose.items():
            pb = arm.pose.bones.get(bn)
            if pb is None:
                print(f"  pose bone {bn} MISSING", flush=True)
                continue
            pb.rotation_mode = 'XYZ'
            pb.rotation_euler = (math.radians(deg), 0.0, 0.0)
        bpy.context.view_layer.update()
        print(f"  posed {pose}", flush=True)
    setup_scene()
    frame_camera()
    bpy.context.scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} -> {out}", flush=True)
    return True


def main():
    ok = fail = 0
    pose = {'J_Elbow_L': 90.0, 'J_Knee_L': 90.0}
    jobs = []
    if WHICH in ('front', 'all'):
        for att in ATTIREs:
            jobs.append((f"sting_{att}_fixed_front",
                         os.path.join(RIGGED, f"sting_{att}_rigged_fixed.glb"), None))
    if WHICH in ('posed', 'all'):
        for att in ATTIREs:
            jobs.append((f"sting_{att}_fixed_posed",
                         os.path.join(RIGGED, f"sting_{att}_rigged_fixed.glb"), pose))
    if WHICH in ('cody', 'all'):
        jobs.append(("cody_fixed_posed", CODY, pose))
    for name, glb, pose in jobs:
        try:
            if render_one(name, glb, pose=pose):
                ok += 1
            else:
                fail += 1
        except Exception as e:
            print(f"{name}: FAILED: {e}", flush=True)
            fail += 1
    print(f"TOXIN RENDER DONE ({WHICH}): {ok} ok, {fail} failed", flush=True)


main()
