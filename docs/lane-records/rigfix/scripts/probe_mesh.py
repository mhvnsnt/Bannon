import bpy
from mathutils import Vector
import sys
argv = sys.argv[sys.argv.index("--") + 1:]
bpy.ops.import_scene.gltf(filepath=argv[0])
print("=== OBJECTS ===")
for o in bpy.context.scene.objects:
    print(f"{o.type:10s} {o.name:40s} loc={tuple(round(v,3) for v in o.location)} scale={tuple(round(v,3) for v in o.scale)}")
    if o.type == "MESH":
        # world-space bbox
        mn = [1e9]*3; mx = [-1e9]*3
        for c in o.bound_box:
            v = o.matrix_world @ Vector(c)
            for i in range(3):
                mn[i] = min(mn[i], v[i]); mx[i] = max(mx[i], v[i])
        print(f"           world bbox min={tuple(round(v,3) for v in mn)} max={tuple(round(v,3) for v in mx)} size={tuple(round(mx[i]-mn[i],3) for i in range(3))} verts={len(o.data.vertices)}")
        # check for extreme vertices
        far = 0
        for vtx in o.data.vertices:
            w = o.matrix_world @ vtx.co
            if max(abs(w.x), abs(w.y), abs(w.z)) > 3.0:
                far += 1
        if far: print(f"           WARNING: {far} vertices beyond 3m from origin")
