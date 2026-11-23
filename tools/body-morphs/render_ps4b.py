"""Render the PS-4b proof blend (Sting havoc89 + Body_Tensai): Cycles CPU,
32 samples, 768x1024, 3/4 front — same setup as the Melissa render_morph.py
and the Sting render_sting.py, so these renders are directly comparable to
both precedents.

Jobs: bind 0.0 / 0.5 / 1.0, posed 0.0 / 1.0 (elbow + knee bend, the
render_sting.py pose on this exact GLB family), body-only 0.5 (outfit
hidden — the bare morphed body), baked-static 0.5 (cross-check).

Usage:
  blender -b --python render_ps4b.py [-- <names...>]
  With names given (after --), only those renders run — resume support.
"""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.environ.get("PS4B_OUT_DIR", os.path.join(WORK, "renders"))
os.makedirs(OUT_DIR, exist_ok=True)
# In the repo this script lives in tools/body-morphs/ while the GLBs live
# in assets/models/ — point at them with env vars (defaults are the
# workdir layout, where out/ sits next to the script).
MORPH_GLB = os.environ.get(
    "PS4B_MORPH_GLB", os.path.join(WORK, "out", "sting_havoc89_tensai_blend.glb"))
BAKED_GLB = os.environ.get(
    "PS4B_BAKED_GLB", os.path.join(WORK, "out", "sting_havoc89_tensai_baked50.glb"))

OUTFIT_NAMES = ["M_Jacket", "M_Tights", "M_Shoes", "M_R_A_Acce", "M_U_Acce"]
# The render_sting.py pose, proven on this GLB family.
POSE = {"J_Elbow_L": 90.0, "J_Knee_L": 90.0}
# The fuller pose_universal.py set — stresses chest/jacket under a spine
# twist + shoulder raise, where morph+pose interaction matters most.
POSE2 = {"J_Elbow_L": 90.0, "J_Knee_L": 90.0, "J_Shoulder_L": 45.0,
         "J_Spine2": 20.0}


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
    # Ubuntu's Blender build has no OpenImageDenoiser — denoising aborts
    # the render (RuntimeError). Keep it off; 32 samples is the proof bar.
    scene.cycles.use_denoising = False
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
    found = []
    for o in bpy.context.scene.objects:
        if o.type != "MESH" or not o.data.shape_keys:
            continue
        for kb in o.data.shape_keys.key_blocks:
            if kb.name != "Basis":
                kb.value = weight
                found.append((o.name, kb.name))
    print(f"morph keys set to {weight}: {found}", flush=True)
    return found


def apply_pose(pose):
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"), None)
    if arm is None:
        print("NO ARMATURE — cannot pose", flush=True)
        return False
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    for bn, deg in pose.items():
        pb = arm.pose.bones.get(bn)
        if pb is None:
            print(f"  pose bone {bn} MISSING", flush=True)
            continue
        pb.rotation_mode = "XYZ"
        pb.rotation_euler = (math.radians(deg), 0.0, 0.0)
    bpy.ops.object.mode_set(mode="OBJECT")
    bpy.context.view_layer.update()
    print(f"posed {pose}", flush=True)
    return True


def hide_outfit():
    hidden = []
    for o in bpy.context.scene.objects:
        if o.type == "MESH" and o.name in OUTFIT_NAMES:
            o.hide_render = True
            hidden.append(o.name)
    print(f"outfit hidden: {hidden}", flush=True)


def render_morph(name, weight, pose=False, body_only=False, pose_set=None):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=MORPH_GLB)
    set_morph(weight)
    if pose:
        apply_pose(pose_set or POSE)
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
        ("sting_tensai_000_bind", lambda: render_morph("sting_tensai_000_bind", 0.0)),
        ("sting_tensai_050_bind", lambda: render_morph("sting_tensai_050_bind", 0.5)),
        ("sting_tensai_100_bind", lambda: render_morph("sting_tensai_100_bind", 1.0)),
        ("sting_tensai_000_posed", lambda: render_morph("sting_tensai_000_posed", 0.0, pose=True)),
        ("sting_tensai_100_posed", lambda: render_morph("sting_tensai_100_posed", 1.0, pose=True)),
        ("sting_tensai_000_posed2", lambda: render_morph("sting_tensai_000_posed2", 0.0, pose=True, pose_set=POSE2)),
        ("sting_tensai_100_posed2", lambda: render_morph("sting_tensai_100_posed2", 1.0, pose=True, pose_set=POSE2)),
        ("sting_tensai_050_bodyonly", lambda: render_morph("sting_tensai_050_bodyonly", 0.5, body_only=True)),
        ("sting_tensai_baked50", lambda: render_baked("sting_tensai_baked50")),
    ]
    for name, fn in jobs:
        if wanted is not None and name not in wanted:
            print(f"skip {name} (not requested)", flush=True)
            continue
        fn()
    print("ALL RENDERS DONE", flush=True)


main()
