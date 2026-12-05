#!/usr/bin/env python3
"""render_tripo.py — Tripo/Mixamo variant of render_posed32.py:
Cameras rotated for +X-facing models (front +X, 3/4 +X/-Y, back -X).
Bind pose (Mixamo skeleton has no 2K26 J_* bones; idle pose applies 0 bones).

Original docstring follows.
render_posed.py — idle renders for GLBs (Cycles CPU, 64 samples,
768x1024, FRONT + 3/4 views).

REPLACED 2026-11-22 (idle-rig-fix lane): the old version applied a FAKE
Euler pose — the wave-3g lineage used one shoulder X +0.6, one thigh
X -0.5, one spine Z +0.3 (a ~17 deg sideways lean on a single spine
joint, asymmetric: one arm up, one down), which tilted EVERY posed
render. The wave-3h lineage was symmetric but still fake. This version
applies a REAL WWE 2K26 animation frame instead: the idle pose JSON
(idle_pose_2k26.json, next to this script — Entrance 8407 frame 1355,
the final held standing frame of the entrance clip; NO idle clip exists
in the 97-clip AnimIT bank, so the closest standing clip is used and
stated plainly in the JSON's source field).

Pose application is the Toxin lane's proven direct method (pose bones
in QUATERNION mode, q + loc per bone; validated to <1 cm vs independent
Python FK). NO Euler rotations are applied to any bone — ever. If a
future render tilts, the pose JSON is wrong, not this script.

pose_model(arm_obj) is kept importable (diagnostic scripts import it):
it now applies the idle pose instead of the fake Euler pose.

Scene is the wave-3h scene (same lights/background/camera math as the
old script) so idle renders are directly comparable to the old ones.

Usage: blender -b --python render_posed.py
           -- [glb_dir] [out_dir] [ONLY names...]
Defaults: glb_dir = ./glbs, out_dir = ./renders (next to this script).
Pose JSON: idle_pose_2k26.json next to this script, or BANNON_IDLE_POSE.
Resumable: GLBs whose idle front+3/4 renders already exist are skipped.
"""
import glob, json, math, os, sys
import bpy
from mathutils import Quaternion, Vector

HERE = os.path.dirname(os.path.abspath(__file__))
GLB_DIR = os.path.join(HERE, "glbs")
OUT_DIR = os.path.join(HERE, "renders")
ONLY = set()
POSE_JSON = os.environ.get("BANNON_IDLE_POSE",
                           os.path.join(HERE, "idle_pose_2k26.json"))

POSE = json.load(open(POSE_JSON))
print(f"IDLE POSE: {POSE.get('move_name')} f={POSE.get('clip_frame')} "
      f"({len(POSE['bones'])} bones)", flush=True)

# Per-file facing (Blender camera dir) from work/facing_probe.py (v1, foot
# dominant) + work/facing_probe2.py (v2, shoulder axis + foot sign).
# Validated: cody +X (U4 render), kiko -Z glTF (side view in +X render).
# scimitar: v1/v2 disagreed (-X @1.21 vs +Z, shoulder ratio 3.29) -> v2 +Z.
# scimitar + silvertongue (weakest v1 ratios) get an extra side view.
FACING = {}
SIDEVIEWS = set()
_FACING_JSON = os.environ.get("BANNON_FACING_JSON", "")
if _FACING_JSON and os.path.exists(_FACING_JSON):
    _fj = json.load(open(_FACING_JSON))
    for _k, _v in _fj.items():
        FACING[_k] = tuple(_v["blender_cam"])
        if _v.get("side"):
            SIDEVIEWS.add(_k)
    print(f"FACING loaded from {_FACING_JSON}: {len(FACING)} files", flush=True)
else:
    print("WARNING: no BANNON_FACING_JSON — defaulting to (1,0)", flush=True)
REST_SUFFIX = "__rest"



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


def pose_model(arm_obj=None):
    """Apply the real 2K26 idle frame to the armature.

    Kept importable for diagnostic scripts (old name, new behavior:
    the fake Euler pose is gone). NO Euler rotations anywhere.
    Returns the number of bones posed.
    """
    arm = arm_obj
    if arm is None:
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
    pose_model()
    size = setup_scene(meshes)
    add_lights()
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 16
    # NOTE: the Blender 4.0.2 build on the lanes' VM has NO
    # OpenImageDenoiser — use_denoising raises a fatal error. 64 samples
    # (2x the old 32) compensates.
    scene.cycles.use_denoising = False
    scene.render.use_persistent_data = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"
    # front view
    fx, fy = FACING.get(name, (1, 0))
    lat = (fy, -fx)  # lateral dir (90 deg from front)
    add_camera(size, Vector((fx, fy, 0.15)), "CamFront")
    scene.render.filepath = os.path.join(OUT_DIR, name + "_true_front.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} true front", flush=True)
    if name.endswith(REST_SUFFIX):
        return True  # rest proof: front view only
    # 3/4 view (front rotated 45 deg toward the lateral side)
    add_camera(size, Vector((fx + 0.45*lat[0], fy + 0.45*lat[1], 0.22)), "CamThreeQ")
    scene.render.filepath = os.path.join(OUT_DIR, name + "_true_threeq.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} true 3/4", flush=True)
    # back view
    add_camera(size, Vector((-fx, -fy, 0.15)), "CamBack")
    scene.render.filepath = os.path.join(OUT_DIR, name + "_true_back.png")
    bpy.ops.render.render(write_still=True)
    print(f"rendered {name} true back", flush=True)
    if name in SIDEVIEWS:
        add_camera(size, Vector((lat[0], lat[1], 0.15)), "CamSide")
        scene.render.filepath = os.path.join(OUT_DIR, name + "_true_side.png")
        bpy.ops.render.render(write_still=True)
        print(f"rendered {name} true side", flush=True)
    return True


def main():
    global GLB_DIR, OUT_DIR, ONLY
    _argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    if len(_argv) > 0:
        GLB_DIR = _argv[0]
    if len(_argv) > 1:
        OUT_DIR = _argv[1]
    if len(_argv) > 2:
        ONLY = set(_argv[2:])
    os.makedirs(OUT_DIR, exist_ok=True)
    files = sorted(glob.glob(os.path.join(GLB_DIR, "*.glb")))
    if ONLY:
        files = [f for f in files
                 if os.path.splitext(os.path.basename(f))[0] in ONLY]
    print(f"idle batch render: {len(files)} GLBs", flush=True)
    ok = fail = skipped = 0
    for glb in files:
        name = os.path.splitext(os.path.basename(glb))[0]
        # Resumable: skip GLBs whose idle renders already exist
        # (runtime restarts kill long batches; relaunch just continues).
        front = os.path.join(OUT_DIR, f"{name}_true_front.png")
        threeq = os.path.join(OUT_DIR, f"{name}_true_threeq.png")
        back = os.path.join(OUT_DIR, f"{name}_true_back.png")
        if name.endswith(REST_SUFFIX):
            need = [front]
        else:
            need = [front, threeq, back]
        if all(os.path.exists(p) and os.path.getsize(p) > 0 for p in need):
            print(f"{name}: SKIP (renders exist)", flush=True)
            skipped += 1
            continue
        try:
            if render_one(name, glb):
                ok += 1
            else:
                fail += 1
        except Exception as e:
            print(f"{name}: FAILED: {e}", flush=True)
            fail += 1
    print(f"IDLE BATCH RENDER DONE: {ok} ok, {fail} failed, "
          f"{skipped} skipped", flush=True)


if __name__ == "__main__":
    # Guarded: diagnostic scripts import pose_model from this module, and
    # an unguarded main() would run the batch render on import (it did —
    # it created stray dirs named after the diagnostics' argv).
    main()
