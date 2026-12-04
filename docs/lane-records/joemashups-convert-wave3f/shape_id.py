#!/usr/bin/env python3
"""Shape-ID renders: ONE front view per GLB, clay, low samples.

For identifying untextured JBOY parts (which yobj is the jacket, the
shoes, the eyelashes) by silhouette. NOT a deliverable render.
Usage: blender -b --python shape_id.py -- <glb_dir> <out_dir>
"""
import bpy
import math
import os
import sys

argv = sys.argv[sys.argv.index("--") + 1:]
GLB_DIR, OUT_DIR = argv[0], argv[1]
os.makedirs(OUT_DIR, exist_ok=True)


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.materials,
                 bpy.data.images, bpy.data.cameras, bpy.data.lights):
        for x in list(coll):
            try:
                coll.remove(x)
            except Exception:
                pass


def setup():
    scene = bpy.context.scene
    scene.render.engine = "CYCLES"
    scene.cycles.device = "CPU"
    scene.cycles.samples = 8
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 384
    scene.render.resolution_y = 512
    scene.render.film_transparent = False
    world = bpy.data.worlds["World"]
    world.use_nodes = True
    world.node_tree.nodes["Background"].inputs[0].default_value = (
        0.16, 0.16, 0.18, 1.0)
    world.node_tree.nodes["Background"].inputs[1].default_value = 1.0
    key = bpy.data.lights.new("key", "SUN")
    key.energy = 3.0
    o = bpy.data.objects.new("key", key)
    bpy.context.collection.objects.link(o)
    o.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill = bpy.data.lights.new("fill", "SUN")
    fill.energy = 1.0
    o2 = bpy.data.objects.new("fill", fill)
    bpy.context.collection.objects.link(o2)
    o2.rotation_euler = (math.radians(70), 0, math.radians(-120))


def frame_and_cam():
    depsgraph = bpy.context.evaluated_depsgraph_get()
    mn = [1e9] * 3
    mx = [-1e9] * 3
    for o in bpy.context.scene.objects:
        if o.type != "MESH":
            continue
        ev = o.evaluated_get(depsgraph)
        me = ev.to_mesh()
        mw = o.matrix_world
        for v in me.vertices:
            p = mw @ v.co
            for i in range(3):
                mn[i] = min(mn[i], p[i])
                mx[i] = max(mx[i], p[i])
        ev.to_mesh_clear()
    cx = (mn[0] + mx[0]) / 2
    cy = (mn[1] + mx[1]) / 2
    cz = (mn[2] + mx[2]) / 2
    for o in bpy.context.scene.objects:
        if o.parent is None and o.type in ("MESH", "ARMATURE", "EMPTY"):
            o.location.x -= cx
            o.location.y -= cy
            o.location.z -= cz
    h = mx[2] - mn[2]
    w = max(mx[0] - mn[0], mx[1] - mn[1])
    size = max(h, w * 512 / 384)
    cam_data = bpy.data.cameras.new("cam")
    cam_data.type = "ORTHO"
    cam_data.ortho_scale = size * 1.2
    cam = bpy.data.objects.new("cam", cam_data)
    bpy.context.collection.objects.link(cam)
    bpy.context.scene.camera = cam
    cam.location = (0, -size * 2.0, 0)
    cam.rotation_euler = (math.radians(90), 0, 0)
    print(f"  bounds h={h:.3f} w={w:.3f} center=({cx:.2f},{cy:.2f},{cz:.2f})")


def main():
    setup()
    for fn in sorted(os.listdir(GLB_DIR)):
        if not fn.lower().endswith(".glb"):
            continue
        clear_scene()
        setup()
        path = os.path.join(GLB_DIR, fn)
        bpy.ops.import_scene.gltf(filepath=path)
        stem = os.path.splitext(fn)[0]
        frame_and_cam()
        out = os.path.join(OUT_DIR, stem + "_shape.png")
        bpy.context.scene.render.filepath = out
        bpy.ops.render.render(write_still=True)
        print(f"shape {stem} -> {out}")


main()
