import bpy
import sys
argv = sys.argv[sys.argv.index("--") + 1:]
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=argv[0])
for o in bpy.context.scene.objects:
    if "Ico" in o.name or o.type == "MESH":
        print(f"{o.name}: type={o.type} hide_render={o.hide_render} hide_viewport={o.hide_viewport} mats={[m.name if m else None for m in o.data.materials] if o.type=='MESH' else '-'} parent={o.parent.name if o.parent else None} users_coll={[c.name for c in o.users_collection]}")
        if o.type == "MESH":
            print(f"   verts={len(o.data.vertices)} polys={len(o.data.polygons)}")
# what does the file contain besides nodes/meshes?
import json, struct
with open(argv[0], 'rb') as f:
    data = f.read()
clen, ctype = struct.unpack('<II', data[12:20])
g = json.loads(data[20:20+clen])
print("top-level keys:", sorted(g.keys()))
print("extensionsUsed:", g.get("extensionsUsed"))
print("lights:", g.get("extensions", {}).get("KHR_lights_punctual"))
print("cameras:", g.get("cameras"))
print("animations:", len(g.get("animations", [])))
