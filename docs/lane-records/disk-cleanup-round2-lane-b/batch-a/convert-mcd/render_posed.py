# DEPRECATED 2026-11-22 (idle-rig-fix lane): the fake Euler pose in this
# script tilts every posed render ~17 deg sideways (spine Z +0.3 on a
# single joint, asymmetric). The pose function below now raises.
# Use tools/mcd2glb/render_posed.py in the Bannon repo instead — it
# applies a REAL 2K26 idle frame (Entrance 8407 f1355).
"""Posed renders for wave-3g GLBs (Cycles CPU, 32 samples, 768x1024,
3/4 front view) — the same scene as render_fixed.py, but the armature
is posed first (one arm + one leg + spine, same picks/angles as the
auto-rig lane's pose_test.py). A bind-pose render alone doesn't prove
a model — Mars's standing rule — so every wave-3g GLB gets a posed
render look-checked against the mod's own previews.

Usage: blender -b --python render_posed.py [-- <glb_dir> <out_dir>]
Defaults: converted-textured/ -> renders/ next to this script's workdir.
"""
import glob, math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
_argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
GLB_DIR = _argv[0] if len(_argv) > 0 else os.path.join(WORK, "converted-textured")
OUT_DIR = _argv[1] if len(_argv) > 1 else os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)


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
    raise RuntimeError(
        "DEPRECATED 2026-11-22 (idle-rig-fix): this script's fake Euler pose "
        "tilts every render sideways. Use the fixed tools/mcd2glb/render_posed.py "
        "in the Bannon repo (real 2K26 idle frame) instead.")
    """Rotate one arm + one leg + spine bone (pose_test.py's picks)."""
    arm = next((o for o in bpy.context.scene.objects
                if o.type == "ARMATURE"), None)
    if arm is None:
        print("  POSE: no armature — bind pose render", flush=True)
        return []
    low = [(b.name.lower(), b.name) for b in arm.data.bones]

    def pick(*keys):
        for kl, kn in low:
            if any(k in kl for k in keys):
                return kn
        return None

    arm_bone = pick("shoulder", "upperarm", "upper_arm", "arm")
    leg_bone = pick("thigh", "upperleg", "upper_leg", "hip")
    spine_bone = pick("spine", "chest", "torso")
    bpy.context.view_layer.objects.active = arm
    bpy.ops.object.mode_set(mode="POSE")
    posed = []
    for bn, axis, ang in ((arm_bone, "X", 0.6), (leg_bone, "X", -0.5),
                          (spine_bone, "Z", 0.3)):
        if bn and bn in arm.pose.bones:
            pb = arm.pose.bones[bn]
            pb.rotation_mode = "XYZ"
            setattr(pb.rotation_euler, axis.lower(), ang)
            posed.append((bn, axis, ang))
    bpy.ops.object.mode_set(mode="OBJECT")
    print(f"  POSE: {posed}", flush=True)
    return posed


def render_one(name, glb_path):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES after import", flush=True)
        return False
    pose_armature()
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
    out = os.path.join(OUT_DIR, name + "_posed.png")
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} -> {out}", flush=True)
    return True


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    print(f"posed batch render: {len(files)} GLBs", flush=True)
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
    print(f"POSED BATCH RENDER DONE: {ok} ok, {fail} failed", flush=True)


main()
