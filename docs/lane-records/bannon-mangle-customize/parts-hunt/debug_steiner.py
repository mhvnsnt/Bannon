import bpy
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/joemashups-convert-wave3a/converted-textured/scott_steiner_default.glb")
for o in bpy.context.scene.objects:
    print("OBJ:", o.type, repr(o.name), "mesh" if o.type=='MESH' else "", len(o.data.vertices) if o.type=='MESH' else "")
