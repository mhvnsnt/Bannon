#!/usr/bin/env python3
"""Bake head-and-shoulders portraits for the 11 original cast from their
default GLBs, for the select screen (assets/portraits/<KEY>.png).

Why baked: the select screen's live portrait path renders a procedural
egg-head bust synchronously (or waits on a GLB download + a blocking
WebGL readback). A baked 300x360 PNG shows the REAL model instantly,
better-lit than the in-game portrait camera, with zero load cost.

Framing matches the in-game GLB portrait crop (BANNON_v150.html
pumpGLB): model height normalized to 1.8, feet at 0, camera at
(0, topY*0.82, topY*0.95) looking at (0, topY*0.72, 0), FOV 30.
Lighting is a 3-point rig (warm key, cool fill, warm rim) + a dim
world for ambient fill — the same rig the select screen's init()
uses, plus the rim light added by this lane.

Usage (from the repo root):
    blender -b --python tools/models/render_portraits.py -- [OUTDIR] [KEY ...]
    OUTDIR defaults to assets/portraits; with no KEYs, renders all 11.
"""
import math
import os
import sys

import bpy
from mathutils import Vector

DEFAULTS = {
    'BANNON': 'assets/models/BANNON_rigged.glb',
    'VIPER': 'assets/models/VIPER.glb',
    'KAGE': 'assets/models/KAGE_rigged.glb',
    'BRUTUS': 'assets/models/BRUTUS_repaired.glb',
    'ZEPHYR': 'assets/models/ZEPHYR_rigged.glb',
    'MORTUS': 'assets/models/MORTUS_rigged.glb',
    'TITAN': 'assets/characters/titan/titan_attire01.glb',
    'GOLEM': 'assets/models/GOLEM_rigged.glb',
    'RONIN': 'assets/models/RONIN_rigged.glb',
    'CAIN_ELIAS': 'assets/characters/cain_elias/cain_elias_attire01.glb',
    'ATLAS_VANCE': 'assets/models/ATLAS_VANCE_rigged.glb',
}

W, H = 300, 360

# The five legacy (non-built) sources face +X in Blender; the six built
# No Mercy parts-mix models face -Y. Rather than rotating the models (the
# importer bakes the axis conversion into the mesh data, so object rotation
# does not turn them), the portrait camera orbits to the model's front:
# legacy keys get the camera at +X, built keys at -Y.
CAMERA_X = {'BANNON', 'VIPER', 'BRUTUS', 'TITAN', 'CAIN_ELIAS'}

# Portrait sources differ from the in-match defaults for two characters:
# BANNON_rigged.glb and cain_elias_attire01.glb use EXT_meshopt_compression,
# which Blender 4.0.2's glTF importer cannot read. The substitutes are the
# SAME character's real model — BANNON_repaired.glb is the same Tripo body
# as the rigged default (unrigged), and attire03 is Cain Elias's ring gear
# from the same western-heart batch. The in-match defaults are unchanged;
# only the portrait still comes from the twin file.
PORTRAIT_SOURCES = {
    'BANNON': 'assets/models/BANNON_repaired.glb',
    'CAIN_ELIAS': 'assets/characters/cain_elias/cain_elias_attire03.glb',
}


def clear_scene():
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.materials,
                 bpy.data.images, bpy.data.cameras, bpy.data.lights):
        for block in list(coll):
            try:
                coll.remove(block)
            except Exception:
                pass


def add_light(name, kind, energy, color, loc):
    data = bpy.data.lights.new(name, kind)
    data.energy = energy
    data.color = color
    obj = bpy.data.objects.new(name, data)
    bpy.context.collection.objects.link(obj)
    obj.location = loc
    return obj


def look_at(obj, target):
    d = Vector(target) - obj.location
    obj.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()


def setup_scene():
    scene = bpy.context.scene
    scene.render.engine = 'BLENDER_EEVEE'
    scene.render.resolution_x = W
    scene.render.resolution_y = H
    scene.render.resolution_percentage = 100
    scene.render.film_transparent = True
    scene.render.image_settings.file_format = 'PNG'
    scene.render.image_settings.color_mode = 'RGBA'
    try:
        scene.eevee.use_soft_shadows = True
    except Exception:
        pass
    # Dim world = ambient fill (transparent in the output, still lights).
    world = bpy.data.worlds.new('PortraitWorld')
    world.use_nodes = True
    bg = world.node_tree.nodes['Background']
    bg.inputs['Color'].default_value = (0.32, 0.34, 0.40, 1.0)
    bg.inputs['Strength'].default_value = 0.55
    scene.world = world
    # 3-point rig: warm key, cool fill, warm rim (matches select init() + rim).
    key = add_light('Key', 'SUN', 2.2, (1.0, 0.96, 0.88), (1.4, 2.2, 2.6))
    look_at(key, (0, 1.2, 0))
    fill = add_light('Fill', 'SUN', 0.9, (0.55, 0.68, 1.0), (-1.6, 1.2, 1.0))
    look_at(fill, (0, 1.2, 0))
    rim = add_light('Rim', 'SUN', 1.4, (1.0, 0.85, 0.65), (-0.6, 2.0, -2.2))
    look_at(rim, (0, 1.4, 0))
    cam_data = bpy.data.cameras.new('PortraitCam')
    cam_data.lens = 75  # ~30 deg vertical FOV at this aspect
    cam = bpy.data.objects.new('PortraitCam', cam_data)
    bpy.context.collection.objects.link(cam)
    scene.camera = cam
    return scene, cam


def bbox_of(objs):
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    for o in objs:
        if o.type != 'MESH':
            continue
        for c in o.bound_box:
            w = o.matrix_world @ Vector(c)
            mn = Vector((min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)))
            mx = Vector((max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)))
    return mn, mx


def render_one(key, glb_path, outdir):
    clear_scene()
    scene, cam = setup_scene()
    bpy.ops.import_scene.gltf(filepath=glb_path)
    # Blender's glTF importer creates a unit Icosphere (42 verts, 0 materials)
    # as the shared custom bone shape for skinned armatures. It is NOT part
    # of the GLB's mesh, but it pollutes the bbox (2 m across) and would
    # shrink the real model to a dot. Delete every material-less mesh.
    for o in list(bpy.context.scene.objects):
        if o.type == 'MESH' and len(o.data.materials) == 0:
            bpy.data.objects.remove(o, do_unlink=True)
    roots = [o for o in bpy.context.scene.objects
             if o.parent is None and o.type in ('MESH', 'ARMATURE', 'EMPTY')]
    bpy.context.view_layer.update()
    meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH']
    if not meshes:
        raise RuntimeError(f'{key}: no meshes in {glb_path}')
    mn, mx = bbox_of(meshes)
    h = mx.z - mn.z
    if h <= 0:
        raise RuntimeError(f'{key}: degenerate bbox height {h}')
    s = 1.8 / h
    # Normalize: height 1.8, feet at z=0, centred on x/y.
    cx, cy = (mn.x + mx.x) / 2, (mn.y + mx.y) / 2
    for o in roots:
        o.scale = (o.scale.x * s, o.scale.y * s, o.scale.z * s)
        o.location = ((o.location.x - cx) * s,
                      (o.location.y - cy) * s,
                      (o.location.z - mn.z) * s)
    bpy.context.view_layer.update()
    # Head + shoulders crop. (The in-game GLB portrait aims at topY*0.72
    # from topY*0.95, which slices the top of the head off; aim higher and
    # stand further back so the whole head fits with shoulders below.)
    # The model faces -Y (built) or +X (legacy) - the camera orbits to its front.
    if key in CAMERA_X:
        cam.location = (1.90, 0, 1.55)
    else:
        cam.location = (0, -1.90, 1.55)
    look_at(cam, (0, 0, 1.45))
    out = os.path.join(outdir, f'{key}.png')
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f'PORTRAIT {key}: src_h={h:.3f} scale={s:.3f} -> {out}')
    return out


def main():
    argv = sys.argv[sys.argv.index('--') + 1:] if '--' in sys.argv else []
    outdir = argv[0] if argv and not argv[0].isupper() and argv[0] != '' else 'assets/portraits'
    keys = [a for a in argv[1:] if a in DEFAULTS] if len(argv) > 1 else None
    if argv and argv[0] in DEFAULTS:  # first arg was a KEY, not an outdir
        keys = [a for a in argv if a in DEFAULTS]
        outdir = 'assets/portraits'
    if not keys:
        keys = list(DEFAULTS)
    os.makedirs(outdir, exist_ok=True)
    for key in keys:
        glb = PORTRAIT_SOURCES.get(key, DEFAULTS[key])
        if not os.path.exists(glb):
            print(f'PORTRAIT {key}: MISSING {glb} — skipped')
            continue
        try:
            render_one(key, glb, outdir)
        except Exception as e:
            print(f'PORTRAIT {key}: FAILED {e} — skipped')
    print('PORTRAITS DONE')


if __name__ == '__main__':
    main()
