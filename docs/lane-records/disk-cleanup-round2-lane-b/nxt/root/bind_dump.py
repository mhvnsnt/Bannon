import bpy, sys, json
argv = sys.argv[sys.argv.index("--") + 1:]
glb, out = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
for o in list(bpy.context.scene.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
bpy.context.view_layer.update()
deps = bpy.context.evaluated_depsgraph_get()
data = {}
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and o.name in ('sub02_yCS_gear','sub07_yCS_skin','sub08_yCS_skin'):
        ev = o.evaluated_get(deps)
        me = ev.to_mesh()
        data[o.name] = [[v.co.x, v.co.y, v.co.z] for v in me.vertices]
        ev.to_mesh_clear()
json.dump(data, open(out, 'w'))
print("DUMPED", out, {k: len(v) for k, v in data.items()})
