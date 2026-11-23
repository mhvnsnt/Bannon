"""Render wave-3f GLBs to proof PNGs (Cycles CPU, 32 samples, 768x1024):
front 3/4, back 3/4, and a POSED front (new standing rule — posed renders
reveal skinning defects bind pose hides).

Pose (skinning stress): both shoulders raised ~70 deg, elbows bent ~60 deg,
left knee bent ~50 deg with the thigh lifted, slight spine twist. Uses the
2K joint names (J_Shoulder_L/R, J_Elbow_L/R, J_Leg_L, J_Knee_L, J_Spine1).

Usage: blender -b --python render_wave3f.py [-- <glb_dir> <out_dir>]
Defaults: converted-textured/ -> renders/ next to this script.

Run detached: nohup xvfb-run -a blender -b --python render_wave3f.py > render_wave3f.log 2>&1 &
"""
import glob, math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB_DIR = _argv[0] if len(_argv) > 0 else os.path.join(WORK, "converted-textured")
OUT_DIR = _argv[1] if len(_argv) > 1 else os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)

# (bone, (rx, ry, rz)) in radians, pose space. Signs verified by eye on the
# first posed render — if a limb bends backwards, flip that bone's sign.
POSE = [
    ("J_Shoulder_L", (0.0, 0.0, 1.2)),
    ("J_Shoulder_R", (0.0, 0.0, -1.2)),
    ("J_Elbow_L", (0.0, -1.0, 0.0)),
    ("J_Elbow_R", (0.0, 1.0, 0.0)),
    ("J_Leg_L", (-0.5, 0.0, 0.0)),
    ("J_Knee_L", (0.9, 0.0, 0.0)),
    ("J_Spine1", (0.0, 0.0, 0.25)),
]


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


def apply_pose():
    arm = next((o for o in bpy.context.scene.objects if o.type == "ARMATURE"),
               None)
    if arm is None:
        print("  posed: NO ARMATURE", flush=True)
        return False
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    applied = []
    for name, euler in POSE:
        pb = arm.pose.bones.get(name)
        if pb is None:
            continue
        pb.rotation_mode = "XYZ"
        pb.rotation_euler = euler
        applied.append(name)
    bpy.ops.object.mode_set(mode="OBJECT")
    bpy.context.view_layer.update()
    print(f"  posed: {len(applied)}/{len(POSE)} bones: {applied}", flush=True)
    return bool(applied)


def frame_and_light(margin=1.12):
    """Center the figure at origin, frame the camera, add lights. Returns
    (center, size). Uses evaluated-mesh bounds so a pose is framed right."""
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    depsgraph = bpy.context.evaluated_depsgraph_get()
    corners = []
    for o in meshes:
        eval_mesh = o.evaluated_get(depsgraph).to_mesh()
        try:
            for v in eval_mesh.vertices:
                corners.append(o.matrix_world @ v.co)
        finally:
            o.evaluated_get(depsgraph).to_mesh_clear()
    if not corners:  # fall back to rest-pose bound boxes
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
    return center, size


def setup_camera(size, direction, margin=1.12):
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768/1024
    fov_h = 2*math.atan(math.tan(fov_v/2)*aspect)
    dist = max((size.z/2*margin)/math.tan(fov_v/2),
               (max(size.x, size.y)/2*margin)/math.tan(fov_h/2))
    cam.location = Vector(direction).normalized()*dist
    look_at(cam, Vector((0, 0, 0)))
    return cam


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
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 16
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 640
    scene.render.resolution_y = 854
    scene.render.image_settings.file_format = "PNG"


def render_view(name, out_path, direction, margin=1.12):
    center, size = frame_and_light(margin)
    cam = setup_camera(size, direction, margin)
    scene = bpy.context.scene
    scene.render.filepath = out_path
    bpy.ops.render.render(write_still=True)
    bpy.data.objects.remove(cam, do_unlink=True)
    print(f"rendered {name} -> {out_path}", flush=True)


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    setup_lights()
    render_view(name, os.path.join(OUT_DIR, name + "_front.png"),
                (0.45, -1.0, 0.22))
    render_view(name, os.path.join(OUT_DIR, name + "_back.png"),
                (-0.45, 1.0, 0.22))
    if apply_pose():
        render_view(name, os.path.join(OUT_DIR, name + "_posed.png"),
                    (0.45, -1.0, 0.22), margin=1.25)
    return True


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    print(f"wave-3f render: {len(files)} GLBs x 3 views", flush=True)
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
    print(f"WAVE-3F RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
