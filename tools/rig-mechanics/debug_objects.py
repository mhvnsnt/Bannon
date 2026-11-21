#!/usr/bin/env python3
"""List mesh + armature objects in a GLB with their verts/bounds/scale."""
import bpy
import sys

argv = sys.argv
args = argv[argv.index('--') + 1:] if '--' in argv else []
glb = args[args.index('--glb') + 1]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=glb)
deps = bpy.context.evaluated_depsgraph_get()
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        ev = o.evaluated_get(deps)
        zs = sorted(round(c[2], 3) for c in ev.bound_box)
        print(f'MESH {o.name!r} verts={len(ev.data.vertices)} '
              f'scale={tuple(round(v, 3) for v in o.scale)} '
              f'loc={tuple(round(v, 3) for v in o.location)} '
              f'bound_z={zs}', flush=True)
    elif o.type == 'ARMATURE':
        print(f'ARMATURE {o.name!r} '
              f'scale={tuple(round(v, 3) for v in o.scale)}', flush=True)
