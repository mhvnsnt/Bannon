"""Diagnose the posed-render rotation: import a 2K GLB, print the elbow
bone's rest frame + wrist position, apply the elbow90 rotation the same way
render_old_vs_new.py does, and print the wrist position after. Tells us
exactly what axis the forearm actually rotated about.
Usage: blender -b --python diagnose_pose.py
"""
import math
import bpy
from mathutils import Quaternion, Vector

GLB = "/home/hatch/workspace/bannon-2k-skinning/converted-textured/flair_clash_default.glb"
X_AXIS = Vector((1, 0, 0))

bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
arm = arms[0]
print(f"armature object rotation: {arm.rotation_euler[:]} scale: {arm.scale[:]}")
print(f"armature matrix_world:\n{arm.matrix_world}")
pb_el = arm.pose.bones["J_Elbow_L"]
pb_wr = arm.pose.bones["J_Wrist_L"]
pb_sh = arm.pose.bones["J_Shoulder_L"]
bpy.context.view_layer.update()

def wpos(pb):
    return arm.matrix_world @ pb.head

print(f"REST J_Shoulder_L head (world): {tuple(round(v,3) for v in wpos(pb_sh))}")
print(f"REST J_Elbow_L head (world): {tuple(round(v,3) for v in wpos(pb_el))}")
print(f"REST J_Wrist_L head (world): {tuple(round(v,3) for v in wpos(pb_wr))}")
print(f"REST elbow->wrist dir (world): {tuple(round(v,3) for v in (wpos(pb_wr)-wpos(pb_el)).normalized())}")
print(f"REST elbow matrix_local rot:\n{pb_el.bone.matrix_local.to_3x3()}")
print(f"REST elbow bone tail_local-head_local (armature space): {tuple(round(v,3) for v in (pb_el.bone.tail_local - pb_el.bone.head_local).normalized())}")

# Apply the render script's rotation.
rest = pb_el.bone.matrix_local.to_quaternion()
qw = Quaternion(X_AXIS, math.radians(-90))
delta = rest.inverted() @ qw @ rest
pb_el.rotation_mode = "QUATERNION"
pb_el.rotation_quaternion = delta
bpy.context.view_layer.update()
print(f"AFTER elbow90: J_Wrist_L head (world): {tuple(round(v,3) for v in wpos(pb_wr))}")
print(f"AFTER elbow->wrist dir (world): {tuple(round(v,3) for v in (wpos(pb_wr)-wpos(pb_el)).normalized())}")
print(f"AFTER elbow pose matrix rot (world):\n{(arm.matrix_world @ pb_el.matrix).to_3x3()}")
print("DIAGNOSE DONE")
