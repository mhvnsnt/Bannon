import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
mat = bpy.data.materials['MI_CH_cml_bdf_3_Arms']
print("=== MI_CH_cml_bdf_3_Arms node links ===")
for link in mat.node_tree.links:
    print(f"  {link.from_node.type}({link.from_node.label or link.from_node.name}).{link.from_socket.name} -> {link.to_node.type}({link.to_node.label or link.to_node.name}).{link.to_socket.name}")
print("=== BSDF input defaults ===")
bsdf = next(n for n in mat.node_tree.nodes if n.type == 'BSDF_PRINCIPLED')
for inp in bsdf.inputs:
    if hasattr(inp, 'default_value'):
        v = inp.default_value
        if isinstance(v, (tuple, list)):
            print(f"  {inp.name}: {tuple(round(x,3) for x in v)}")
        else:
            print(f"  {inp.name}: {v}")
