import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
for obj in bpy.data.objects:
    if obj.type == 'MESH' and obj.name.startswith('yos3_'):
        me = obj.data
        print(obj.name, "vertex colors:", [l.name for l in me.vertex_colors], "uv layers:", len(me.uv_layers))
        if me.vertex_colors:
            vc = me.vertex_colors.active.data
            n = len(vc)
            step = max(1, n // 2000)
            rs, gs, bs = [], [], []
            orange = 0
            sampled = 0
            for i in range(0, n, step):
                c = vc[i].color
                rs.append(c[0]); gs.append(c[1]); bs.append(c[2])
                sampled += 1
                if c[0] > 0.6 and 0.2 < c[1] < 0.6 and c[2] < 0.3:
                    orange += 1
            print("  sampled R: %.2f-%.2f  G: %.2f-%.2f  B: %.2f-%.2f  orange-ish: %d/%d" % (
                min(rs), max(rs), min(gs), max(gs), min(bs), max(bs), orange, sampled))
for mat in bpy.data.materials:
    if mat.name.startswith('MI_'):
        types = sorted(set(n.type for n in mat.node_tree.nodes)) if mat.use_nodes else []
        print(mat.name, "nodes:", types)
        # check what feeds Base Color
        bsdf = next((n for n in mat.node_tree.nodes if n.type == 'BSDF_PRINCIPLED'), None)
        if bsdf:
            inp = bsdf.inputs['Base Color']
            print("   Base Color links:", [(l.from_node.type, l.from_node.label or l.from_node.name) for l in inp.links])
        break
