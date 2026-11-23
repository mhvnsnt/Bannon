import bpy
from mathutils import Vector
import sys
sys.path.insert(0, '.')
# replicate render script funcs exactly
def clear_scene():
    bpy.ops.object.select_all(action="SELECT")
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.cameras, bpy.data.lights,
                 bpy.data.materials, bpy.data.images, bpy.data.armatures):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)
def bounds(tag):
    objs=[(o.name,o.type) for o in bpy.context.scene.objects]
    print(f"{tag}: objects={objs}", flush=True)
    cs=[]
    for o in bpy.context.scene.objects:
        if o.type!="MESH": continue
        for c in o.bound_box: cs.append(o.matrix_world @ Vector(c))
    if not cs:
        print(f"{tag}: no meshes", flush=True); return
    xs=[c.x for c in cs]; ys=[c.y for c in cs]; zs=[c.z for c in cs]
    print(f"{tag}: x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] z[{min(zs):.2f},{max(zs):.2f}] h={max(zs)-min(zs):.2f}", flush=True)
clear_scene()
bounds("after clear")
bpy.ops.import_scene.gltf(filepath="out/melissa_kennedy_chyna_build.glb")
bounds("after import")
for o in bpy.context.scene.objects:
    if o.type=="MESH" and o.data.shape_keys:
        for kb in o.data.shape_keys.key_blocks:
            if kb.name!="Basis": kb.value=0.7
bounds("after morph 0.7")
