#!/usr/bin/env python3
"""Debug the foot-mesh facing method on one GLB.

Prints the bbox, the foot/shin band vert counts + centroids, and the
offset vector — so a None result can be traced to its cause.
Usage: blender -b --python debug_facing.py -- --glb <path>
"""
import bpy
import os
import sys
from mathutils import Vector

argv = sys.argv
args = argv[argv.index('--') + 1:] if '--' in argv else []
glb = args[args.index('--glb') + 1]

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=glb)
print(f'imported {glb}', flush=True)

mesh_objs = [o for o in bpy.context.scene.objects if o.type == 'MESH']
arm_objs = [o for o in bpy.context.scene.objects if o.type == 'ARMATURE']
print(f'meshes: {len(mesh_objs)}, armatures: {len(arm_objs)}', flush=True)

deps = bpy.context.evaluated_depsgraph_get()
# drop importer artifacts (<1000 verts), same as rerender_front.py
real = []
for o in mesh_objs:
    ev = o.evaluated_get(deps)
    if len(ev.data.vertices) >= 1000:
        real.append(o)
    else:
        print(f'dropping {o.name!r} ({len(ev.data.vertices)} verts)',
              flush=True)
        bpy.data.objects.remove(o, do_unlink=True)
mesh_objs = real

mn = Vector((1e9, 1e9, 1e9))
mx = Vector((-1e9, -1e9, -1e9))
for o in mesh_objs:
    ev = o.evaluated_get(deps)
    mw = ev.matrix_world
    for corner in ev.bound_box:
        w = mw @ Vector(corner)
        mn = Vector((min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)))
        mx = Vector((max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)))
height = mx.z - mn.z
print(f'bbox min=({mn.x:.3f}, {mn.y:.3f}, {mn.z:.3f}) '
      f'max=({mx.x:.3f}, {mx.y:.3f}, {mx.z:.3f}) height={height:.3f}',
      flush=True)

z_foot_hi = mn.z + 0.15 * height
z_shin_hi = mn.z + 0.35 * height
print(f'foot band z [{mn.z:.3f}, {z_foot_hi:.3f}], '
      f'shin band z ({z_foot_hi:.3f}, {z_shin_hi:.3f}]', flush=True)

fx = fy = fn = 0
sx = sy = sn = 0
for o in mesh_objs:
    ev = o.evaluated_get(deps)
    verts = ev.data.vertices
    mw_mesh = ev.matrix_world
    stride = max(1, len(verts) // 20000)
    print(f'  mesh {o.name}: {len(verts)} verts, stride {stride}', flush=True)
    for i in range(0, len(verts), stride):
        w = mw_mesh @ verts[i].co
        if mn.z <= w.z <= z_foot_hi:
            fx += w.x
            fy += w.y
            fn += 1
        elif z_foot_hi < w.z <= z_shin_hi:
            sx += w.x
            sy += w.y
            sn += 1
print(f'foot verts: {fn}, shin verts: {sn}', flush=True)
if fn and sn:
    foot_c = Vector((fx / fn, fy / fn, 0.0))
    shin_c = Vector((sx / sn, sy / sn, 0.0))
    f = foot_c - shin_c
    print(f'foot centroid: ({foot_c.x:.4f}, {foot_c.y:.4f})', flush=True)
    print(f'shin centroid: ({shin_c.x:.4f}, {shin_c.y:.4f})', flush=True)
    print(f'offset: ({f.x:.4f}, {f.y:.4f}) length={f.length:.4f} '
          f'(threshold 0.02)', flush=True)
    if f.length >= 0.02:
        print(f'facing: {f.normalized()}', flush=True)
