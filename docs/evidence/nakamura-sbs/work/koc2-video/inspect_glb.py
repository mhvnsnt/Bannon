import bpy, sys
from mathutils import Vector

def show(path, label, bones_of_interest):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    before = set(bpy.data.objects)
    bpy.ops.import_scene.gltf(filepath=path)
    new = [o for o in bpy.data.objects if o not in before]
    arm = [o for o in new if o.type == "ARMATURE"][0]
    print(f"===== {label}: {path}")
    print(f"armature object: {arm.name} loc={tuple(round(v,3) for v in arm.location)} rot={tuple(round(v,3) for v in arm.rotation_euler)} scale={tuple(round(v,3) for v in arm.scale)}")
    for o in new:
        print(f"  obj {o.type} {o.name} parent={o.parent.name if o.parent else None}")
    print(f"bones: {len(arm.data.bones)}")
    for b in arm.data.bones:
        if b.name in bones_of_interest:
            h, t = Vector(b.head_local), Vector(b.tail_local)
            d = (t - h)
            print(f"  {b.name:28s} head=({h.x:+.3f},{h.y:+.3f},{h.z:+.3f}) tail=({t.x:+.3f},{t.y:+.3f},{t.z:+.3f}) dir=({d.x:+.2f},{d.y:+.2f},{d.z:+.2f}) len={b.length:.3f} parent={b.parent.name if b.parent else None}")
    # facing from foot bones (driver formula)
    fwd = Vector((0,0,0))
    for side in bones_of_interest:
        if "oot" in side:
            b = arm.data.bones.get(side)
            if b:
                d = Vector(b.tail_local) - Vector(b.head_local); d.z = 0; fwd += d
    if fwd.length > 1e-6:
        fwd.normalize()
        up = Vector((0,0,1)); left = fwd.cross(up)
        print(f"  FOOT-FACING fwd=({fwd.x:+.2f},{fwd.y:+.2f},{fwd.z:+.2f}) computed-left=({left.x:+.2f},{left.y:+.2f},{left.z:+.2f})")
    # mesh bounds
    meshes = [o for o in new if o.type == "MESH"]
    for m in meshes:
        dims = m.dimensions
        print(f"  mesh {m.name} dims=({dims.x:.2f},{dims.y:.2f},{dims.z:.2f}) materials={[mt.name if mt else None for mt in m.data.materials]}")

NAK = ["j1_pelvis","j2_spine","j11_chest","j12_neck","j39_head",
       "j3_shoulder_L","j4_elbow_L","j5_wrist_L","j7_shoulder_R","j8_elbow_R","j9_wrist_R",
       "j13_hip_L","j14_knee_L","j15_ankle_L","j16_foot_L",
       "j26_hip_R","j27_knee_R","j28_ankle_R","j29_foot_R"]
BAN = ["mixamorig:Hips","mixamorig:Spine","mixamorig:Spine1","mixamorig:Spine2",
       "mixamorig:Neck","mixamorig:Head",
       "mixamorig:LeftShoulder","mixamorig:LeftArm","mixamorig:LeftForeArm",
       "mixamorig:RightShoulder","mixamorig:RightArm","mixamorig:RightForeArm",
       "mixamorig:LeftUpLeg","mixamorig:LeftLeg","mixamorig:LeftFoot",
       "mixamorig:RightUpLeg","mixamorig:RightLeg","mixamorig:RightFoot"]
show("/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb", "NAKAMURA", NAK)
show("/home/hatch/workspace/nakamura-side-by-side/work/models/BANNON_repaired.glb", "BANNON", BAN)
