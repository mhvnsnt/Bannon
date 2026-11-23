import bpy
from mathutils import Vector
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/bannon-mangle-customize/parts/vest_lita.glb")
for o in bpy.context.scene.objects:
    extra = ""
    if o.type == "MESH":
        bb = [o.matrix_world @ Vector(c) for c in o.bound_box]
        xs=[c.x for c in bb]; ys=[c.y for c in bb]; zs=[c.z for c in bb]
        extra = f"verts={len(o.data.vertices)} worldbbox=({max(xs)-min(xs):.3f},{max(ys)-min(ys):.3f},{max(zs)-min(zs):.3f}) loc={tuple(round(v,2) for v in o.location)} scale={tuple(round(v,2) for v in o.scale)} parent={o.parent.name if o.parent else None}"
    print("OBJ:", o.type, repr(o.name), extra, flush=True)
print("MESH DATA:", [(m.name, len(m.vertices)) for m in bpy.data.meshes], flush=True)
