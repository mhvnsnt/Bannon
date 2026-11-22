import bpy
from mathutils import Vector
import sys
argv = sys.argv[sys.argv.index("--") + 1:]
bpy.ops.import_scene.gltf(filepath=argv[0])
arm = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"][0]
print("armature object matrix_world:")
print(arm.matrix_world)
print("armature object location:", arm.location, "rotation:", arm.rotation_euler, "scale:", arm.scale)
print("armature parent:", arm.parent.name if arm.parent else None)
for name in ["mixamorig:Hips", "mixamorig:Spine", "mixamorig:LeftArm", "mixamorig:LeftForeArm"]:
    b = arm.data.bones.get(name)
    if not b:
        print(name, "NOT FOUND"); continue
    print(f"\n{name}:")
    print("  head:", tuple(round(v,4) for v in b.head), " tail:", tuple(round(v,4) for v in b.tail))
    print("  parent:", b.parent.name if b.parent else None)
    print("  matrix_local translation:", tuple(round(v,4) for v in b.matrix_local.translation))
    y = b.matrix_local.to_3x3() @ Vector((0,1,0))
    print("  local Y in armature space:", tuple(round(v,3) for v in y))
    ht = (b.tail - b.head)
    print("  head->tail dir:", tuple(round(v,3) for v in ht.normalized()) if ht.length>1e-9 else None, " len:", round(ht.length,4))
    pb = arm.pose.bones.get(name)
    print("  pose bone head:", tuple(round(v,4) for v in pb.head), " tail:", tuple(round(v,4) for v in pb.tail))
    print("  pose bone matrix (local):", tuple(round(v,3) for v in pb.matrix.translation))
