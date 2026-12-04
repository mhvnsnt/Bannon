"""Render GLBs to front + back + posed PNG proofs (Cycles CPU, 32 samples,
768x1024, 3/4 front view). Adapted from render_fixed.py (same framing/lights)
plus a modest fighting-stance pose step (pose_test.py method).

Usage: blender -b --python render_mangle.py -- <glb_dir> <out_dir>
Outputs: {name}_front.png, {name}_back.png, {name}_posed.png
"""
import glob, math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB_DIR = _argv[0] if len(_argv) > 0 else os.path.join(WORK, "base")
OUT_DIR = _argv[1] if len(_argv) > 0 else os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)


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


def setup_lights():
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


def frame_and_camera(direction):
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
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*1.12)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*1.12)/math.tan(fov_h/2))
    cam.location = Vector(direction).normalized()*dist
    look_at(cam, Vector((0, 0, 0)))
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 32
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"


def apply_pose():
    """Modest fighting stance: one arm forward, one leg forward, slight twist.
    Same picker as pose_test.py (proven on 2K rigs)."""
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"),
               None)
    if arm is None:
        print("POSE: no armature", flush=True)
        return False
    low = [(b.name.lower(), b.name) for b in arm.data.bones]

    def pick(*keys):
        for kl, kn in low:
            if any(k in kl for k in keys):
                return kn
        return None
    arm_bone = pick("shoulder_l", "shoulderl", "upperarm_l", "upper_arm_l")
    arm_bone = arm_bone or pick("shoulder", "upperarm", "upper_arm", "arm")
    leg_bone = pick("thigh_r", "upperleg_r", "upper_leg_r")
    leg_bone = leg_bone or pick("thigh", "upperleg", "upper_leg", "hip")
    spine_bone = pick("spine", "chest", "torso")
    print("POSE BONES:", arm_bone, leg_bone, spine_bone, flush=True)
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    for bn, axis, ang in ((arm_bone, "X", 0.55), (leg_bone, "X", -0.45),
                          (spine_bone, "Z", 0.25)):
        if bn and bn in arm.pose.bones:
            pb = arm.pose.bones[bn]
            pb.rotation_mode = "XYZ"
            setattr(pb.rotation_euler, axis.lower(), ang)
    bpy.ops.object.mode_set(mode="OBJECT")
    return True


def render_one(name, glb_path):
    # Resume: skip views whose PNG already exists (a daemon restart kills
    # the Blender mid-batch; re-launching resumes instead of redoing).
    front_out = os.path.join(OUT_DIR, name + "_front.png")
    back_out = os.path.join(OUT_DIR, name + "_back.png")
    if os.path.exists(front_out) and os.path.exists(back_out) and \
            os.environ.get("MANGLE_NO_POSE") == "1":
        print(f"rendered {name} (cached front+back)", flush=True)
        return True
    # FRONT + BACK (bind pose)
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    setup_lights()
    if not os.path.exists(front_out):
        frame_and_camera((0.45, -1.0, 0.22))
        bpy.context.scene.render.filepath = front_out
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} front", flush=True)
    else:
        print(f"rendered {name} front (cached)", flush=True)
    # back: re-frame camera from behind (reuse scene)
    for o in list(bpy.context.scene.objects):
        if o.type == "CAMERA":
            bpy.data.objects.remove(o, do_unlink=True)
    if not os.path.exists(back_out):
        frame_and_camera((-0.45, 1.0, 0.22))
        bpy.context.scene.render.filepath = back_out
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} back", flush=True)
    else:
        print(f"rendered {name} back (cached)", flush=True)
    # POSED (fresh import so bind pose is clean) — skip when MANGLE_NO_POSE=1:
    # naive Blender posing dislocates these 2K rigs (Y-down frame artifact);
    # posed proofs come from pose_bake.py (numpy skinning) instead.
    if os.environ.get("MANGLE_NO_POSE") == "1":
        return True
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    setup_lights()
    apply_pose()
    frame_and_camera((0.45, -1.0, 0.22))
    out = os.path.join(OUT_DIR, name + "_posed.png")
    bpy.context.scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} posed", flush=True)
    return True


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    print(f"mangle render: {len(files)} GLBs -> {OUT_DIR}", flush=True)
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
    print(f"MANGLE RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
