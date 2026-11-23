"""Parts hunt round 2: remaining extractions + proof renders for ALL parts.
Fixes vs round 1: strip ARMATURE modifiers before export (glTF exporter
neutral-bones crash on partially-selected skins), Cycles denoising OFF
(this Blender build has no OpenImageDenoiser).
Usage: xvfb-run -a blender -b --python extract_parts2.py  (run backgrounded)
"""
import glob
import os

import bpy
from mathutils import Vector

WORK = "/home/hatch/workspace/bannon-mangle-customize"
PARTS = os.path.join(WORK, "parts")
RENDERS = os.path.join(WORK, "parts-hunt", "renders")
WS = "/home/hatch/workspace"
os.makedirs(RENDERS, exist_ok=True)


def clear():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures,
                 bpy.data.worlds):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def mesh_report(tag, objs):
    for o in objs:
        bb = [o.matrix_world @ Vector(c) for c in o.bound_box]
        xs = [c.x for c in bb]
        ys = [c.y for c in bb]
        zs = [c.z for c in bb]
        print(f"{tag}: {o.name} verts={len(o.data.vertices)} "
              f"tris={len(o.data.polygons)} "
              f"size=({max(xs)-min(xs):.3f}, {max(ys)-min(ys):.3f}, "
              f"{max(zs)-min(zs):.3f})m", flush=True)


def strip_armature(objs):
    for o in objs:
        for m in list(o.modifiers):
            if m.type == "ARMATURE":
                o.modifiers.remove(m)


def render_current(name):
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    if not meshes:
        print(f"{name}: NO MESHES to render", flush=True)
        return
    corners = []
    for o in meshes:
        for c in o.bound_box:
            corners.append(o.matrix_world @ Vector(c))
    xs = [c.x for c in corners]
    ys = [c.y for c in corners]
    zs = [c.z for c in corners]
    center = Vector(((min(xs) + max(xs)) / 2, (min(ys) + max(ys)) / 2,
                     (min(zs) + max(zs)) / 2))
    size = max(max(xs) - min(xs), max(ys) - min(ys), max(zs) - min(zs))
    bpy.ops.object.light_add(type="SUN", location=(2, -3, 5))
    bpy.context.active_object.data.energy = 3.0
    bpy.ops.object.light_add(type="SUN", location=(-3, 2, 2))
    bpy.context.active_object.data.energy = 1.0
    bpy.ops.object.camera_add(
        location=center + Vector((size * 1.2, -size * 1.6, size * 0.6)))
    cam = bpy.context.active_object
    direction = center - cam.location
    cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.camera = cam
    cam.data.lens = 50
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.samples = 16
    scene.cycles.device = "CPU"
    scene.cycles.use_denoising = False
    scene.render.resolution_x = 512
    scene.render.resolution_y = 512
    scene.world = bpy.data.worlds.new("W")
    scene.world.use_nodes = True
    scene.world.node_tree.nodes["Background"].inputs[0].default_value = (
        0.85, 0.85, 0.85, 1)
    scene.world.node_tree.nodes["Background"].inputs[1].default_value = 1.0
    scene.render.filepath = os.path.join(RENDERS, name + ".png")
    bpy.ops.render.render(write_still=True)
    print(f"{name}: rendered", flush=True)


def extract(src, keep_names, out_name):
    clear()
    bpy.ops.import_scene.gltf(filepath=src)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    keep = [o for o in meshes if o.name in keep_names]
    missing = [n for n in keep_names if n not in [o.name for o in meshes]]
    if missing:
        print(f"{out_name}: MISSING {missing} in {os.path.basename(src)}",
              flush=True)
    mesh_report(out_name, keep)
    bpy.ops.object.select_all(action="DESELECT")
    for o in meshes:
        if o not in keep:
            o.select_set(True)
    bpy.ops.object.delete()
    strip_armature(keep)
    for o in list(bpy.context.scene.objects):
        if o.type == "ARMATURE":
            bpy.data.objects.remove(o, do_unlink=True)
    bpy.ops.object.select_all(action="SELECT")
    out = os.path.join(PARTS, out_name + ".glb")
    bpy.ops.export_scene.gltf(filepath=out, export_format="GLB",
                              use_selection=True)
    print(f"{out_name}: exported {os.path.getsize(out)} bytes", flush=True)
    return out


def grab3d_strands():
    clear()
    bpy.ops.import_scene.gltf(
        filepath=os.path.join(PARTS, "barbed_wire_fence_grab3d.glb"))
    mesh = [o for o in bpy.context.scene.objects if o.type == "MESH"][0]
    bpy.context.view_layer.objects.active = mesh
    mesh.select_set(True)
    bpy.ops.object.mode_set(mode="EDIT")
    bpy.ops.mesh.separate(type="LOOSE")
    bpy.ops.object.mode_set(mode="OBJECT")
    parts = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    print(f"grab3d: {len(parts)} loose parts", flush=True)
    strands = []
    for o in parts:
        bb = [o.matrix_world @ Vector(c) for c in o.bound_box]
        sx = max(c.x for c in bb) - min(c.x for c in bb)
        sy = max(c.y for c in bb) - min(c.y for c in bb)
        sz = max(c.z for c in bb) - min(c.z for c in bb)
        print(f"  loose: {o.name} verts={len(o.data.vertices)} "
              f"size=({sx:.2f},{sy:.2f},{sz:.2f})", flush=True)
        if sx > 1.0 and sz < 0.5:
            strands.append(o)
    print(f"grab3d: {len(strands)} strand parts", flush=True)
    bpy.ops.object.select_all(action="DESELECT")
    for o in parts:
        if o not in strands:
            o.select_set(True)
    bpy.ops.object.delete()
    if strands:
        bpy.context.view_layer.objects.active = strands[0]
        for o in strands:
            o.select_set(True)
        bpy.ops.object.join()
        joined = bpy.context.active_object
        joined.name = "barbed_wire_strands"
        mesh_report("grab3d_strands", [joined])
        out = os.path.join(PARTS, "barbed_wire_strands_grab3d.glb")
        bpy.ops.object.select_all(action="SELECT")
        bpy.ops.export_scene.gltf(filepath=out, export_format="GLB",
                                  use_selection=True)
        print(f"barbed_wire_strands_grab3d: exported "
              f"{os.path.getsize(out)} bytes", flush=True)


JOBS = [
    (os.path.join(WS, "joemashups-convert-wave3f/converted-textured",
                  "bret_hart_1997.glb"),
     ["M_Glasses"], "sunglasses_bret_hart"),
    (os.path.join(WS, "joemashups-convert-wave3d/converted-textured",
                  "gorgon_viscera_1999.glb"),
     ["M_Glasses"], "sunglasses_viscera"),
    (os.path.join(WS, "joemashups-convert-wave3e/converted-textured",
                  "lita_default.glb"),
     ["M_Vest"], "vest_lita"),
    (os.path.join(WS, "bannon-mangle-customize/base",
                  "cactus_jack_default.glb"),
     ["M_L_Wrist"], "wristband_cactus_base"),
]

for src, names, out in JOBS:
    try:
        extract(src, names, out)
    except Exception as e:
        print(f"{out}: FAILED {e!r}", flush=True)

try:
    grab3d_strands()
except Exception as e:
    print(f"grab3d_strands: FAILED {e!r}", flush=True)

# Proof renders for every part GLB in parts/
for path in sorted(glob.glob(os.path.join(PARTS, "*.glb"))):
    name = os.path.splitext(os.path.basename(path))[0]
    try:
        clear()
        bpy.ops.import_scene.gltf(filepath=path)
        strip_armature([o for o in bpy.context.scene.objects
                        if o.type == "MESH"])
        render_current(name)
    except Exception as e:
        print(f"render {name}: FAILED {e!r}", flush=True)

print("EXTRACT2 DONE", flush=True)
