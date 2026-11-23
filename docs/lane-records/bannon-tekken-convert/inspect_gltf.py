# inspect_gltf.py — Blender 4.0.2 headless: import umodel GLTF(s), apply the
# community scale fix, and REPORT the structure (no render yet).
# Usage: blender --background --python inspect_gltf.py -- <gltf-dir>
# The T8 community guide (Amaso): import GLTF (Ryn's modified plugin),
# scene scale 0.01, model x100, Apply Scale, rename skeleton "Armature".
import bpy
import sys
import os

argv = sys.argv[sys.argv.index("--") + 1:]
gltf_dir = argv[0]

# Enable Ryn's modified glTF importer (fixes umodel skeleton issues);
# fall back to the stock importer if it's unavailable.
try:
    bpy.ops.preferences.addon_enable(module="io_scene_gltf2_ue4")
    importer = "io_scene_gltf2_ue4"
    print("IMPORTER: io_scene_gltf2_ue4 (Ryn modified)")
except Exception as e:
    print("IMPORTER: modified addon failed (%s), using stock io_scene_gltf2" % e)
    bpy.ops.preferences.addon_enable(module="io_scene_gltf2")
    importer = "io_scene_gltf2"

# Scene scale fix (community guide step 2)
bpy.context.scene.unit_settings.scale_length = 0.01

gltfs = sorted(f for f in os.listdir(gltf_dir) if f.lower().endswith(".gltf"))
print("GLTF FILES:", gltfs)
for g in gltfs:
    path = os.path.join(gltf_dir, g)
    print("IMPORTING:", path)
    if importer == "io_scene_gltf2_ue4":
        bpy.ops.import_scene.gltf_ue4(filepath=path)
    else:
        bpy.ops.import_scene.gltf(filepath=path)

# Scale fix (community guide steps 3-4): x100 + apply scale, per root object.
for obj in list(bpy.context.scene.objects):
    if obj.parent is None:
        obj.scale = (100.0, 100.0, 100.0)
        bpy.context.view_layer.objects.active = obj
        bpy.ops.object.transform_apply(location=False, rotation=False, scale=True)

# Rename armatures to "Armature" (community guide step 5).
arm_count = 0
for obj in bpy.data.objects:
    if obj.type == 'ARMATURE':
        arm_count += 1
        obj.name = "Armature" if arm_count == 1 else "Armature_%d" % arm_count

print("=== STRUCTURE REPORT ===")
print("objects:", len(bpy.data.objects))
for obj in bpy.data.objects:
    extra = ""
    if obj.type == 'MESH':
        me = obj.data
        mats = [m.name if m else "(none)" for m in me.materials]
        extra = "verts=%d faces=%d mats=%s" % (len(me.vertices), len(me.polygons), mats)
    elif obj.type == 'ARMATURE':
        extra = "bones=%d" % len(obj.data.bones)
    print("  %-10s %-40s %s" % (obj.type, obj.name, extra))
print("materials:", [m.name for m in bpy.data.materials])
print("images:", [(i.name, i.size[0], i.size[1]) for i in bpy.data.images])
# Bounding box of all meshes (after scale fix) — sanity check on size.
import mathutils
mins = mathutils.Vector((1e9, 1e9, 1e9))
maxs = mathutils.Vector((-1e9, -1e9, -1e9))
for obj in bpy.data.objects:
    if obj.type == 'MESH':
        for c in obj.bound_box:
            w = obj.matrix_world @ mathutils.Vector(c)
            mins = mathutils.Vector((min(mins[i], w[i]) for i in range(3)))
            maxs = mathutils.Vector((max(maxs[i], w[i]) for i in range(3)))
print("bbox min:", tuple(round(v, 3) for v in mins), "max:", tuple(round(v, 3) for v in maxs))
print("height (Z): %.3f m" % (maxs.z - mins.z))
print("=== END REPORT ===")
