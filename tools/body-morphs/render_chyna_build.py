"""Render the Melissa Chyna-build morph proof (Cycles CPU, 32 samples,
768x1024 — same setup as the #268 renderers).

FIXED camera for all subjects: framing is computed once from the morphed
0.7 model and reused, feet-aligned, so the side-by-side is a true
scale comparison (the #268 renderer re-framed per render, which would
hide the width change). Straight front + straight side views.

Subjects:
  - the chyna-build GLB at weight 0.0 (pure Stephanie), 0.5 (the old
    50/50 blend, for the "not the blend" check), 0.7 (THE BUILD)
  - chyna_default.glb (reference, no morph)

Usage:
  blender -b --python render_chyna_build.py [-- <names...>]
"""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)
BUILD_GLB = os.path.join(WORK, "out", "melissa_kennedy_chyna_build.glb")
CHYNA_GLB = "/home/hatch/workspace/joemashups-convert-wave3b/converted-textured/chyna_default.glb"

CAM = {}  # fixed camera, computed once from the 0.7 model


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
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 768
    scene.render.resolution_y = 1024
    scene.render.image_settings.file_format = "PNG"


def model_bounds():
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    corners = []
    for o in meshes:
        if o.hide_render:
            continue
        # Blender's glTF importer adds a stray ~1 m 'Icosphere' object that
        # is NOT in the GLB (15 meshes in the file, 16 objects in the
        # scene). It is invisible in the render but its unit-cube-sized
        # bounds pollute the framing — the #268 renders carry the same
        # loose framing for this reason. Exclude it. Match by PREFIX:
        # on the second import in one session Blender names it
        # 'Icosphere.001' (an exact-match check silently stops working
        # after the first frame — that misframed the first tight run,
        # aiming the camera at the legs).
        if o.name.startswith("Icosphere"):
            o.hide_render = True
            print(f"  bounds: excluded importer artifact {o.name}", flush=True)
            continue
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    return (min(xs), max(xs)), (min(ys), max(ys)), (min(zs), max(zs))


def feet_align():
    """Shift the model so its feet-centre sits at the origin."""
    (xmin, xmax), (ymin, ymax), (zmin, zmax) = model_bounds()
    cx, cy = (xmin + xmax) / 2, (ymin + ymax) / 2
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.location -= Vector((cx, cy, zmin))


def compute_camera():
    """Compute the FIXED camera from the current (0.7) model bounds."""
    (xmin, xmax), (ymin, ymax), (zmin, zmax) = model_bounds()
    height = zmax - zmin
    width = max(xmax - xmin, ymax - ymin)
    CAM["target"] = Vector((0, 0, height / 2))
    CAM["height"] = height
    CAM["width"] = width
    print(f"fixed camera: height={height:.3f} width={width:.3f}", flush=True)


def place_camera(direction):
    cam_data = bpy.data.cameras.new("Camera")
    cam_data.lens = 50
    cam_data.sensor_fit = "VERTICAL"
    cam = bpy.data.objects.new("Camera", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    fov_v = cam_data.angle
    aspect = 768 / 1024
    fov_h = 2 * math.atan(math.tan(fov_v / 2) * aspect)
    dist = max((CAM["height"] / 2 * 1.12) / math.tan(fov_v / 2),
               (CAM["width"] / 2 * 1.12) / math.tan(fov_h / 2))
    cam.location = CAM["target"] + Vector(direction).normalized() * dist
    look_at(cam, CAM["target"])


def render_frame(name, direction):
    place_camera(direction)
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
                found.append((o.name, kb.name, weight))
    print(f"morph keys set: {len(found)} keys @ {weight}", flush=True)


def render_build(name, weight, direction):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=BUILD_GLB)
    set_morph(weight)
    feet_align()
    setup_scene()
    render_frame(name, direction)


def render_chyna(name, direction):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=CHYNA_GLB)
    feet_align()
    setup_scene()
    render_frame(name, direction)


def main():
    wanted = None
    if "--" in sys.argv:
        wanted = set(sys.argv[sys.argv.index("--") + 1:])

    # Compute the fixed camera from the 0.7 model first.
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=BUILD_GLB)
    set_morph(0.7)
    feet_align()
    compute_camera()
    clear_scene()

    FRONT = (0.0, -1.0, 0.06)
    SIDE = (1.0, 0.0, 0.06)
    jobs = [
        ("cb_000_front", lambda: render_build("cb_000_front", 0.0, FRONT)),
        ("cb_050_front", lambda: render_build("cb_050_front", 0.5, FRONT)),
        ("cb_070_front", lambda: render_build("cb_070_front", 0.7, FRONT)),
        ("cb_chyna_front", lambda: render_chyna("cb_chyna_front", FRONT)),
        ("cb_000_side", lambda: render_build("cb_000_side", 0.0, SIDE)),
        ("cb_070_side", lambda: render_build("cb_070_side", 0.7, SIDE)),
        ("cb_chyna_side", lambda: render_chyna("cb_chyna_side", SIDE)),
    ]
    for name, fn in jobs:
        if wanted is not None and name not in wanted:
            print(f"skip {name} (not requested)", flush=True)
            continue
        fn()
    print("ALL RENDERS DONE", flush=True)


main()
