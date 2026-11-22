import bpy, sys
argv = sys.argv[sys.argv.index("--") + 1:]
glb = argv[0]
verts = [int(x) for x in argv[1].split(',')]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
for o in list(bpy.context.scene.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and o.name == 'sub02_yCS_gear':
        me = o.data
        for v in verts:
            groups = [(g.group, round(g.weight, 2)) for g in me.vertices[v].groups]
            names = [(o.vertex_groups[g].name, w) for g, w in groups]
            print(f"vert {v}: {names}")
        break
