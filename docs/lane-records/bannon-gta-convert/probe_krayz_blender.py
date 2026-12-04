"""Probe: what does Blender see in the kray_z GLBs? No render."""
import os
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
import bpy

bpy.ops.wm.read_factory_settings(use_empty=True)
print("AFTER FACTORY RESET:", [(o.name, o.type) for o in bpy.data.objects])
bpy.ops.import_scene.gltf(filepath=os.path.join(HERE, "out", "kray_z_head.glb"))
print("AFTER HEAD IMPORT:")
for o in bpy.data.objects:
    extra = ""
    if o.type == "MESH":
        mn = Vector((1e9, 1e9, 1e9))
        mx = Vector((-1e9, -1e9, -1e9))
        for v in o.data.vertices:
            w = o.matrix_world @ v.co
            mn = Vector((min(mn[i], w[i]) for i in range(3)))
            mx = Vector((max(mx[i], w[i]) for i in range(3)))
        extra = (" | verts %d | vtx-bbox min %s max %s | obj.bound_box world min %s max %s"
                 % (len(o.data.vertices),
                    tuple(round(v, 3) for v in mn), tuple(round(v, 3) for v in mx),
                    tuple(round(v, 3) for v in (o.matrix_world @ Vector(o.bound_box[0]))),
                    tuple(round(v, 3) for v in (o.matrix_world @ Vector(o.bound_box[6])))))
    print("  ", o.name, o.type, "| loc", tuple(round(v, 3) for v in o.location),
          "| scale", tuple(round(v, 3) for v in o.scale), extra)
bpy.ops.import_scene.gltf(filepath=os.path.join(HERE, "out", "kray_z_teef.glb"))
print("AFTER TEEF IMPORT:")
for o in bpy.data.objects:
    if o.type != "MESH":
        continue
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    for v in o.data.vertices:
        w = o.matrix_world @ v.co
        mn = Vector((min(mn[i], w[i]) for i in range(3)))
        mx = Vector((max(mx[i], w[i]) for i in range(3)))
    print("  ", o.name, "| verts", len(o.data.vertices),
          "| vtx-bbox min", tuple(round(v, 3) for v in mn),
          "max", tuple(round(v, 3) for v in mx))
print("PROBE DONE")
