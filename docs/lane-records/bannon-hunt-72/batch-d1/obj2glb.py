"""VPW2 assembled OBJ -> unrigged plain GLB (Blender).

The assembled OBJs are Y-up centimetres, feet at Y=0. Blender's OBJ
importer converts to Z-up internally; the glTF exporter converts back
to Y-up, so orientation round-trips. We only apply the cm->m scale
(0.01) before export. Materials come from the .mtl (PNG textures
embedded on export). No normals in the OBJ: Blender computes them.

Usage: blender -b --python obj2glb.py -- <obj> <out.glb>
"""
import os
import sys

import bpy

argv = sys.argv[sys.argv.index("--") + 1:]
OBJ, OUT = argv[0], argv[1]

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.wm.obj_import(filepath=OBJ)

objs = [o for o in bpy.context.scene.objects if o.type == "MESH"]
print(f"imported {len(objs)} mesh objects from {OBJ}")
for o in objs:
    print(f"  {o.name}: {len(o.data.vertices)} verts, "
          f"{len(o.data.polygons)} polys, "
          f"{len(o.data.materials)} materials")
    o.scale = (0.01, 0.01, 0.01)
    bpy.context.view_layer.objects.active = o
    o.select_set(True)
    bpy.ops.object.transform_apply(location=False, rotation=False,
                                   scale=True)
    o.select_set(False)

# report bounds after scaling (feet should sit at Z~0 in Blender space,
# height ~1.8 m along Z)
import mathutils  # noqa: E402
mins = [1e9] * 3
maxs = [-1e9] * 3
for o in objs:
    for c in o.bound_box:
        w = o.matrix_world @ mathutils.Vector(c)
        for i in range(3):
            mins[i] = min(mins[i], w[i])
            maxs[i] = max(maxs[i], w[i])
print(f"bounds X[{mins[0]:.3f},{maxs[0]:.3f}] Y[{mins[1]:.3f},{maxs[1]:.3f}] "
      f"Z[{mins[2]:.3f},{maxs[2]:.3f}] height(Z) {maxs[2] - mins[2]:.3f} m")

os.makedirs(os.path.dirname(OUT) or ".", exist_ok=True)
bpy.ops.export_scene.gltf(filepath=OUT, export_format="GLB",
                          export_yup=True)
print(f"exported {OUT} ({os.path.getsize(OUT)} bytes)")
