import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
# 1. Are PRP's 19 extra verts referenced by any face?
prp = bpy.data.objects['yos3_PRP'].data
used = set()
for p in prp.polygons:
    used.update(p.vertices)
extra = [i for i in range(150225, 150244) if i in used]
print("PRP extra verts referenced by faces:", len(extra), extra if extra else "(none - orphaned)")
# 2. Bone name overlap: MSL vs KAT armatures
msl_bones = set(b.name for b in bpy.data.objects['yos3_MSL.ao'].data.bones)
kat_bones = set(b.name for b in bpy.data.objects['yos3_KAT.ao'].data.bones)
prp_bones = set(b.name for b in bpy.data.objects['yos3_PRP.ao'].data.bones)
print("MSL bones:", len(msl_bones), "KAT bones:", len(kat_bones), "PRP bones:", len(prp_bones))
print("KAT - MSL (bones only in KAT):", sorted(kat_bones - msl_bones))
print("MSL - KAT (bones only in MSL):", len(msl_bones - kat_bones), sorted(msl_bones - kat_bones)[:10])
print("PRP subset of MSL?", prp_bones <= msl_bones, "| PRP-MSL:", sorted(prp_bones - msl_bones)[:10])
# 3. KAT mesh: which bones does it actually weight to?
kat_mesh = bpy.data.objects['yos3_KAT'].data
vg_names = set(vg.name for vg in bpy.data.objects['yos3_KAT'].vertex_groups)
print("KAT vertex groups (weighted bones):", len(vg_names))
print("KAT weighted bones NOT in MSL armature:", sorted(vg_names - msl_bones))
