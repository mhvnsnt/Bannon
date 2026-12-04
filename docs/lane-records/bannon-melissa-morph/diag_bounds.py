import bpy
from mathutils import Vector
def bounds(tag):
    cs=[]
    for o in bpy.context.scene.objects:
        if o.type!="MESH": continue
        for c in o.bound_box: cs.append(o.matrix_world @ Vector(c))
    xs=[c.x for c in cs]; ys=[c.y for c in cs]; zs=[c.z for c in cs]
    print(f"{tag}: x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] z[{min(zs):.2f},{max(zs):.2f}] h={max(zs)-min(zs):.2f} w={max(max(xs)-min(xs),max(ys)-min(ys)):.2f}", flush=True)
bpy.ops.import_scene.gltf(filepath="out/melissa_kennedy_chyna_build.glb")
bounds("after import")
for o in bpy.context.scene.objects:
    if o.type=="MESH" and o.data.shape_keys:
        for kb in o.data.shape_keys.key_blocks:
            if kb.name!="Basis": kb.value=0.7
bounds("after set_morph 0.7 (no update)")
bpy.context.view_layer.update()
bounds("after view_layer.update()")
# depsgraph-evaluated bounds
dg=bpy.context.evaluated_depsgraph_get()
cs=[]
for o in bpy.context.scene.objects:
    if o.type!="MESH": continue
    ev=o.evaluated_get(dg)
    me=ev.to_mesh()
    for v in me.vertices: cs.append(ev.matrix_world @ v.co)
    ev.to_mesh_clear()
xs=[c.x for c in cs]; ys=[c.y for c in cs]; zs=[c.z for c in cs]
print(f"evaluated mesh verts: z[{min(zs):.2f},{max(zs):.2f}] h={max(zs)-min(zs):.2f}", flush=True)
