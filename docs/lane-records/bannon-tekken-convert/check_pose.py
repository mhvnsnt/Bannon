import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
msl_arm = bpy.data.objects['yos3_MSL.ao']
kat_arm = bpy.data.objects['yos3_KAT.ao']
print("MSL armature object: loc=%s scale=%s" % (tuple(round(v,4) for v in msl_arm.location), tuple(round(v,4) for v in msl_arm.scale)))
print("KAT armature object: loc=%s scale=%s" % (tuple(round(v,4) for v in kat_arm.location), tuple(round(v,4) for v in kat_arm.scale)))
print("MSL mesh object: loc=%s scale=%s" % (tuple(round(v,4) for v in bpy.data.objects['yos3_MSL'].location), tuple(round(v,4) for v in bpy.data.objects['yos3_MSL'].scale)))
print("KAT mesh object: loc=%s scale=%s" % (tuple(round(v,4) for v in bpy.data.objects['yos3_KAT'].location), tuple(round(v,4) for v in bpy.data.objects['yos3_KAT'].scale)))
# Sample diffs for key bones
for bname in ['Root', 'Pelvis', 'Spine', 'Spine1', 'Neck', 'Head', 'ADR_Head_bnd_hlf', 'UpperArm_L', 'Hand_L', 'Hand_R', 'Thigh_L', 'Foot_L']:
    b1 = msl_arm.data.bones.get(bname)
    b2 = kat_arm.data.bones.get(bname)
    if b1 and b2:
        d = (b1.head_local - b2.head_local).length
        print(f"{bname}: MSL head {tuple(round(v,3) for v in b1.head_local)} KAT head {tuple(round(v,3) for v in b2.head_local)} diff {d:.4f}")
    elif b1:
        print(f"{bname}: only in MSL")
    elif b2:
        print(f"{bname}: only in KAT")
# Root bone names
print("MSL root bones:", [b.name for b in msl_arm.data.bones if b.parent is None])
print("KAT root bones:", [b.name for b in kat_arm.data.bones if b.parent is None])
# Check parent of a sword bone in KAT
for bname in ['ATH_katanaR_1st', 'ATH_katasaya_1st', 'ATH_katatuka']:
    b = kat_arm.data.bones.get(bname)
    if b:
        print(f"{bname}: parent={b.parent.name if b.parent else None} head={tuple(round(v,3) for v in b.head_local)}")
