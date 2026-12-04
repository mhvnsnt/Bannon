"""Render the full-edit proofs (Cycles CPU, 32 samples, 768x1024 — same
setup as render_morph.py):

1. Hair swap + body change: the Melissa blend GLB with Chyna's hair fitted
   on (out/melissa_hairswap.glb), at morph 0.0 (hair swap alone) and 0.5
   (hair swap + morphed body).
2. Layers past the cap: the Melissa blend GLB at morph 0.5 with the
   80-logo attire texture (out/outfit_color_80logos.png) swapped onto the
   one-piece material, front + back.

Usage:
  blender -b --python render_full_edit.py [-- <names...>]
  With names given (after --), only those renders run — resume support
  after an interrupted run.
"""
import math, os, sys
import bpy
from mathutils import Vector

WORK = os.path.dirname(os.path.abspath(__file__))
OUT_DIR = os.path.join(WORK, "renders")
os.makedirs(OUT_DIR, exist_ok=True)
HAIRSWAP_GLB = os.path.join(WORK, "out", "melissa_hairswap.glb")
BLEND_GLB = os.path.join(WORK, "out", "melissa_kennedy_blend.glb")
LOGOS_PNG = os.path.join(WORK, "out", "outfit_color_80logos.png")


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


def frame_and_render(name, direction=(0.45, -1.0, 0.22)):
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
    d = Vector(direction).normalized()
    cam.location = d*dist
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
                found.append((o.name, kb.name, weight))
    print(f"morph keys set: {found}", flush=True)
    return found


def swap_outfit_texture():
    """Point the one-piece material's base-color image at the 80-logo PNG."""
    img = bpy.data.images.load(LOGOS_PNG, check_existing=True)
    swapped = []
    for mat in bpy.data.materials:
        if not mat.use_nodes:
            continue
        for node in mat.node_tree.nodes:
            if node.type == "TEX_IMAGE" and node.image and "outfit_color" in node.image.name:
                node.image = img
                swapped.append(mat.name)
    print(f"outfit texture swapped on: {swapped}", flush=True)
    return swapped


def main():
    wanted = None
    if "--" in sys.argv:
        wanted = set(sys.argv[sys.argv.index("--") + 1:])

    def want(name):
        return wanted is None or name in wanted

    # 1. hair swap alone (morph 0.0) + hair swap with morphed body (0.5)
    if want("melissa_hairswap_000_front"):
        clear_scene()
        bpy.ops.import_scene.gltf(filepath=HAIRSWAP_GLB)
        set_morph(0.0)
        setup_scene()
        frame_and_render("melissa_hairswap_000_front")

    if want("melissa_hairswap_050_front"):
        clear_scene()
        bpy.ops.import_scene.gltf(filepath=HAIRSWAP_GLB)
        set_morph(0.5)
        setup_scene()
        frame_and_render("melissa_hairswap_050_front")

    # 2. 80-logo attire, front + back
    if want("melissa_layers80_front") or want("melissa_layers80_back"):
        clear_scene()
        bpy.ops.import_scene.gltf(filepath=BLEND_GLB)
        set_morph(0.5)
        swap_outfit_texture()
        setup_scene()
        if want("melissa_layers80_front"):
            frame_and_render("melissa_layers80_front")
        if want("melissa_layers80_back"):
            frame_and_render("melissa_layers80_back", direction=(-0.45, 1.0, 0.22))
    print("ALL FULL-EDIT RENDERS DONE", flush=True)


main()
