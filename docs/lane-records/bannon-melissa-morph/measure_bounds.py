import bpy
from mathutils import Vector
bpy.ops.import_scene.gltf(filepath="out/melissa_kennedy_chyna_build.glb")
for o in bpy.context.scene.objects:
    if o.type != "MESH": continue
    cs=[o.matrix_world @ Vector(c) for c in o.bound_box]
    xs=[c.x for c in cs]; ys=[c.y for c in cs]; zs=[c.z for c in cs]
    print(f"{o.name}: x[{min(xs):.2f},{max(xs):.2f}] y[{min(ys):.2f},{max(ys):.2f}] z[{min(zs):.2f},{max(zs):.2f}]")
