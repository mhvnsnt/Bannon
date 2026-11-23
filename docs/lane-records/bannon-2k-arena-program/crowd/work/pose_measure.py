# pose_measure.py — apply SEAT_POSE (same code as pose_c00.py) and PRINT the
# posed joint positions/directions instead of rendering. Settles what the
# pose actually does, in numbers.
import sys
import math
import bpy
from mathutils import Vector, Matrix

argv = sys.argv[sys.argv.index('--') + 1:]
GLB = argv[0]

POSE = [
    ('J_Leg_L', (1, 0, 0), -85),
    ('J_Leg_R', (1, 0, 0), -85),
    ('J_Knee_L', (1, 0, 0), 80),
    ('J_Knee_R', (1, 0, 0), 80),
    ('J_Foot_L', (1, 0, 0), 5),
    ('J_Foot_R', (1, 0, 0), 5),
    ('J_Shoulder_L', (0, 1, 0), 80),
    ('J_Shoulder_R', (0, 1, 0), -80),
    ('J_Elbow_L', (1, 0, 0), -15),
    ('J_Elbow_R', (1, 0, 0), -15),
    ('J_Spine1', (1, 0, 0), 4),
    ('J_Spine2', (1, 0, 0), 4),
    ('J_Chest', (1, 0, 0), 2),
    ('J_Head', (1, 0, 0), 5),
]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)
arm = next(o for o in bpy.context.scene.objects if o.type == 'ARMATURE')
print('ARMATURE matrix_world rotation (euler deg):',
      tuple(round(math.degrees(a), 1) for a in arm.matrix_world.to_euler()))
print('ARMATURE location:', tuple(round(v, 3) for v in arm.matrix_world.translation))

# rest joint directions (before posing)
def jdir(name):
    pb = arm.pose.bones[name]
    return (arm.matrix_world @ pb.head, arm.matrix_world @ pb.tail)
for nm in ('J_Leg_L', 'J_Knee_L', 'J_Shoulder_L', 'J_Elbow_L'):
    h, t = jdir(nm)
    d = t - h
    print(f'REST {nm}: head={tuple(round(v,2) for v in h)} dir={tuple(round(v,2) for v in d.normalized())} len={d.length:.2f}')

obj_rot = arm.matrix_world.to_3x3()
obj_rot_inv = obj_rot.inverted()
for name, axis, deg in POSE:
    pb = arm.pose.bones.get(name)
    d_world = Matrix.Rotation(math.radians(deg), 3, Vector(axis))
    d_arm = obj_rot_inv @ d_world @ obj_rot
    rest = pb.bone.matrix_local.to_3x3()
    d_local = rest.inverted() @ d_arm @ rest
    pb.rotation_mode = 'QUATERNION'
    pb.rotation_quaternion = d_local.to_quaternion()

bpy.context.view_layer.update()
deps = bpy.context.evaluated_depsgraph_get()
arm_ev = arm.evaluated_get(deps)
print('--- POSED ---')
for nm in ('J_Leg_L', 'J_Knee_L', 'J_Foot_L', 'J_Shoulder_L', 'J_Elbow_L', 'J_Wrist_L', 'J_Head'):
    pb = arm_ev.pose.bones[nm]
    h = arm_ev.matrix_world @ pb.head
    t = arm_ev.matrix_world @ pb.tail
    d = t - h
    print(f'POSED {nm}: head={tuple(round(v,2) for v in h)} dir={tuple(round(v,2) for v in d.normalized())} len={d.length:.2f}')
# what SHOULD the directions be? thigh forward (0,-1,0), shin down (0,0,-1),
# upper arm down (0,0,-1)
print('EXPECTED: thigh dir ~(0,-1,0)  shin ~(0,0,-1)  upper-arm ~(0,0,-1)')
print('DONE')
