#!/usr/bin/env python3
"""A1 lane: render merged arena GLBs with Blender (validation + screenshots).

Usage: blender --background --python render_arena_glb.py -- <glb> <out.png> [glb out.png ...]
One 3/4 wide render per GLB: camera fitted to the scene bounds, sun +
hemisphere fill, EEVEE. Also prints mesh/vertex counts from the import
as a validation check.
"""
import math
import os
import sys

import bpy


def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.armatures, bpy.data.materials):
        for x in list(coll):
            try:
                coll.remove(x)
            except Exception:
                pass


def render_one(glb, out_png):
    clear_scene()
    bpy.ops.import_scene.gltf(filepath=glb)
    meshes = [o for o in bpy.context.scene.objects if o.type == "MESH"]
    n_verts = sum(len(o.data.vertices) for o in meshes)
    n_tris = sum(len(o.data.polygons) for o in meshes)
    print(f"IMPORT {os.path.basename(glb)}: {len(meshes)} meshes, "
          f"{n_verts} verts, {n_tris} tris")
    # Scene bounds (world space).
    import mathutils
    mn = mathutils.Vector((1e9, 1e9, 1e9))
    mx = mathutils.Vector((-1e9, -1e9, -1e9))
    for o in meshes:
        for c in o.bound_box:
            w = o.matrix_world @ mathutils.Vector(c)
            mn = mathutils.Vector(map(min, mn, w))
            mx = mathutils.Vector(map(max, mx, w))
    center = (mn + mx) / 2
    size = max((mx - mn).x, (mx - mn).y, (mx - mn).z, 1.0)
    print(f"  bounds min {tuple(round(v, 1) for v in mn)} "
          f"max {tuple(round(v, 1) for v in mx)} size {size:.1f} m")
    # Lights: sun + weak fill.
    sun_data = bpy.data.lights.new("sun", "SUN")
    sun_data.energy = 3.0
    sun = bpy.data.objects.new("sun", sun_data)
    bpy.context.scene.collection.objects.link(sun)
    sun.rotation_euler = (math.radians(50), 0, math.radians(35))
    # Camera: 3/4 view from front-right-above, fitted to size.
    cam_data = bpy.data.cameras.new("cam")
    cam_data.lens = 35
    cam = bpy.data.objects.new("cam", cam_data)
    bpy.context.scene.collection.objects.link(cam)
    dist = size * 1.15
    cam.location = (center.x + dist * 0.75, center.y - dist * 0.75,
                    center.z + dist * 0.55)
    direction = center - cam.location
    cam.rotation_euler = direction.to_track_quat("-Z", "Y").to_euler()
    bpy.context.scene.camera = cam
    # Render settings.
    scene = bpy.context.scene
    scene.render.engine = "BLENDER_EEVEE"
    scene.render.resolution_x = 1280
    scene.render.resolution_y = 720
    scene.render.filepath = out_png
    scene.render.image_settings.file_format = "PNG"
    scene.world = bpy.data.worlds.new("world")
    scene.world.use_nodes = True
    bg = scene.world.node_tree.nodes["Background"]
    bg.inputs[0].default_value = (0.05, 0.05, 0.07, 1.0)
    bg.inputs[1].default_value = 0.6
    bpy.ops.render.render(write_still=True)
    print(f"  rendered {out_png} ({os.path.getsize(out_png)} bytes)")


def main():
    argv = sys.argv[sys.argv.index("--") + 1:]
    pairs = [(argv[i], argv[i + 1]) for i in range(0, len(argv), 2)]
    for glb, out_png in pairs:
        render_one(glb, out_png)


main()
