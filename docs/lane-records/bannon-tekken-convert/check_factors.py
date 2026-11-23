import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
for mat in bpy.data.materials:
    if mat.name.startswith('MI_'):
        bsdf = next((n for n in mat.node_tree.nodes if n.type == 'BSDF_PRINCIPLED'), None)
        bc = bsdf.inputs['Base Color'].default_value
        em = bsdf.inputs['Emission Color'].default_value
        print(f"{mat.name}: BaseColorFactor=({bc[0]:.3f},{bc[1]:.3f},{bc[2]:.3f},{bc[3]:.3f}) EmissionFactor=({em[0]:.3f},{em[1]:.3f},{em[2]:.3f}) Metallic={bsdf.inputs['Metallic'].default_value:.3f} Rough={bsdf.inputs['Roughness'].default_value:.3f}")
