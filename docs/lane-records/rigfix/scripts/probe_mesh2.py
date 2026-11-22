import bpy
from mathutils import Vector
import sys
argv = sys.argv[sys.argv.index("--") + 1:]
# same clear as rigfix_step1.py
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
print("after clear, objects:", [o.name for o in bpy.context.scene.objects])
bpy.ops.import_scene.gltf(filepath=argv[0])
print("=== OBJECTS AFTER IMPORT ===")
for o in bpy.context.scene.objects:
    print(f"{o.type:10s} {o.name:40s} loc={tuple(round(v,3) for v in o.location)}")
    if o.type == "MESH":
        mn = [1e9]*3; mx = [-1e9]*3
        for c in o.bound_box:
            v = o.matrix_world @ Vector(c)
            for i in range(3):
                mn[i] = min(mn[i], v[i]); mx[i] = max(mx[i], v[i])
        print(f"           world bbox size={tuple(round(mx[i]-mn[i],3) for i in range(3))} verts={len(o.data.vertices)}")
