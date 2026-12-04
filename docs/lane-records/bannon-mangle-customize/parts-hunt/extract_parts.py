"""Parts hunt: extract accessory meshes from in-hand GLBs + downloaded barbed wire.
Usage: xvfb-run -a blender -b --python extract_parts.py
Outputs standalone GLBs into ../parts/ + proof renders into ./renders/
"""
import math
import os

import bpy
from mathutils import Vector

WORK = "/home/hatch/workspace/bannon-mangle-customize"
PARTS = os.path.join(WORK, "parts")
RENDERS = os.path.join(WORK, "parts-hunt", "renders")
WS = "/home/hatch/workspace"
os.makedirs(PARTS, exist_ok=True)
os.makedirs(RENDERS, exist_ok=True)


def clear():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures):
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
    # lights
    bpy.ops.object.light_add(type="SUN", location=(2, -3, 5))
    sun = bpy.context.active_object
    sun.data.energy = 3.0
    bpy.ops.object.light_add(type="SUN", location=(-3, 2, 2))
    sun2 = bpy.context.active_object
    sun2.data.energy = 1.0
    # camera: 3/4 front
    bpy.ops.object.camera_add(location=center + Vector((size * 1.2, -size * 1.6, size * 0.6)))
    cam = bpy.context.active_object
    direction = center - cam.location
    cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.camera = cam
    cam.data.lens = 50
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.samples = 16
    scene.cycles.device = "CPU"
    scene.render.resolution_x = 512
    scene.render.resolution_y = 512
    scene.render.film_transparent = False
    scene.world = bpy.data.worlds.new("W")
    scene.world.use_nodes = True
    scene.world.node_tree.nodes["Background"].inputs[0].default_value = (0.85, 0.85, 0.85, 1)
    scene.world.node_tree.nodes["Background"].inputs[1].default_value = 1.0
    scene.render.filepath = os.path.join(RENDERS, name + ".png")
    bpy.ops.render.render(write_still=True)
    print(f"{name}: rendered", flush=True)


def extract(src, keep_names, out_name, render=True):
    clear()
    bpy.ops.import_scene.gltf(filepath=src)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    keep = [o for o in meshes if o.name in keep_names]
    missing = [n for n in keep_names if n not in [o.name for o in meshes]]
    if missing:
        print(f"{out_name}: MISSING meshes {missing} in {os.path.basename(src)}", flush=True)
    mesh_report(out_name, keep)
    bpy.ops.object.select_all(action="DESELECT")
    for o in meshes:
        if o not in keep:
            o.select_set(True)
    bpy.ops.object.delete()
    # drop armatures with no remaining users
    for o in list(bpy.context.scene.objects):
        if o.type == "ARMATURE":
            used = any(m.type == "ARMATURE" and m.object == o
                       for k in keep for m in k.modifiers)
            if not used:
                bpy.data.objects.remove(o, do_unlink=True)
    bpy.ops.object.select_all(action="SELECT")
    out = os.path.join(PARTS, out_name + ".glb")
    bpy.ops.export_scene.gltf(filepath=out, export_format="GLB",
                              use_selection=True)
    print(f"{out_name}: exported {os.path.getsize(out)} bytes", flush=True)
    if render:
        render_current(out_name)
    return out


def grab3d_strands():
    """Grab3D fence is ONE merged mesh: separate by loose parts, keep strands."""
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
        # strands run the 5 m length, thin in Y/Z; posts are tall in Z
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
        render_current("barbed_wire_strands_grab3d")


JOBS = [
    # (source GLB, mesh names to keep, output name)
    (os.path.join(PARTS, "barbed_wire_coil_1designtool.glb"),
     ["coil"], "barbed_wire_coil_1designtool_only"),
    (os.path.join(PARTS, "barbed_wire_coil_1designtool.glb"),
     ["strand-1", "strand-2", "strand-3", "strand-4"],
     "barbed_wire_strands_1designtool"),
    (os.path.join(WS, "joemashups-convert-wave3a/converted-textured",
                  "scott_steiner_default.glb"),
     ["M_Glasses"], "sunglasses_steiner"),
    (os.path.join(WS, "joemashups-convert-wave3e/converted-textured",
                  "jeff_hardy_default.glb"),
     ["M_Chain"], "chain_jeff_hardy"),
    (os.path.join(WS, "joemashups-convert-wave3e/converted-textured",
                  "lita_default.glb"),
     ["M_Vest"], "vest_lita"),
    (os.path.join(WS, "bannon-mangle-customize/base",
                  "cactus_jack_nowayout.glb"),
     ["M_Jacket"], "jacket_cactus_nowayout"),
    (os.path.join(WS, "joemashups-convert-wave3b/converted-textured",
                  "abyss_default.glb"),
     ["M_Mask", "M_Mask2"], "mask_abyss_fallback"),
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

print("EXTRACT DONE", flush=True)
