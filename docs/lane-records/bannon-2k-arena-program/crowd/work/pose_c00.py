# pose_c00.py — apply the SEAT_POSE (world-space spec, same numbers the
# BANNON_CROWD_2K_REAL brick uses) to C_00 in Blender and render front + side.
# Verifies the pose reads as "seated" before the brick ships it.
# Usage: blender -b --python pose_c00.py -- <glb> <out_prefix>
#
# Pose spec is WORLD-space (glTF axes): bone -> (axis, degrees).
#   thighs forward, knees bent, feet flat, arms hang, slight lean.
# Blender axes: glTF X -> Blender X, glTF Z -> Blender -Y (so a glTF-Z
# rotation by t becomes a Blender-Y rotation by -t).
import sys
import math
import bpy
from mathutils import Vector, Matrix, Quaternion

argv = sys.argv[sys.argv.index('--') + 1:]
GLB, PREFIX = argv[0], argv[1]

# (bone, blender-world axis, degrees) — glTF spec converted to Blender axes.
POSE = [
    ('J_Leg_L', (1, 0, 0), -85),
    ('J_Leg_R', (1, 0, 0), -85),
    ('J_Knee_L', (1, 0, 0), 80),
    ('J_Knee_R', (1, 0, 0), 80),
    ('J_Foot_L', (1, 0, 0), 5),
    ('J_Foot_R', (1, 0, 0), 5),
    ('J_Shoulder_L', (0, 1, 0), 80),    # glTF Z -80
    ('J_Shoulder_R', (0, 1, 0), -80),   # glTF Z +80
    ('J_Elbow_L', (1, 0, 0), -15),
    ('J_Elbow_R', (1, 0, 0), -15),
    ('J_Spine1', (1, 0, 0), 4),
    ('J_Spine2', (1, 0, 0), 4),
    ('J_Chest', (1, 0, 0), 2),
    ('J_Head', (1, 0, 0), 5),
]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=GLB)

arm = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        arm = o
        break
assert arm is not None, 'no armature imported'

# Apply the pose: world rotation -> armature space -> bone-local delta.
obj_rot = arm.matrix_world.to_3x3()
obj_rot_inv = obj_rot.inverted()
for name, axis, deg in POSE:
    pb = arm.pose.bones.get(name)
    assert pb is not None, 'missing pose bone ' + name
    d_world = Matrix.Rotation(math.radians(deg), 3, Vector(axis))
    d_arm = obj_rot_inv @ d_world @ obj_rot
    rest = pb.bone.matrix_local.to_3x3()
    d_local = rest.inverted() @ d_arm @ rest
    pb.rotation_mode = 'QUATERNION'
    pb.rotation_quaternion = d_local.to_quaternion()
    print('posed', name, 'axis', axis, 'deg', deg)

bpy.context.view_layer.update()

# --- measurements (for the brick's seat anchor) ---
deps = bpy.context.evaluated_depsgraph_get()
hip_heads = []
for nm in ('J_Leg_L', 'J_Leg_R'):
    pb = arm.pose.bones[nm]
    hip_heads.append(arm.matrix_world @ pb.head)
hip_c = (hip_heads[0] + hip_heads[1]) / 2
print('HIP_CENTER world:', tuple(round(v, 3) for v in hip_c))
lo = Vector((1e9, 1e9, 1e9))
hi = Vector((-1e9, -1e9, -1e9))
for o in bpy.context.scene.objects:
    if o.type != 'MESH':
        continue
    ev = o.evaluated_get(deps)
    me = ev.to_mesh()
    mw = ev.matrix_world
    for v in me.vertices:
        w = mw @ v.co
        lo.x = min(lo.x, w.x); lo.y = min(lo.y, w.y); lo.z = min(lo.z, w.z)
        hi.x = max(hi.x, w.x); hi.y = max(hi.y, w.y); hi.z = max(hi.z, w.z)
    ev.to_mesh_clear()
print('POSED BBOX min:', tuple(round(v, 3) for v in lo),
      'max:', tuple(round(v, 3) for v in hi))
print('hip height above bbox floor: %.3f' % (hip_c.z - lo.z))

# --- scene: ground, lights, cameras ---
bpy.ops.mesh.primitive_plane_add(size=20, location=(0, 0, 0))
ground = bpy.context.active_object
gmat = bpy.data.materials.new('Ground')
gmat.use_nodes = True
gmat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.35, 0.35, 0.36, 1)
ground.data.materials.append(gmat)

world = bpy.data.worlds.new('World')
bpy.context.scene.world = world
world.use_nodes = True
world.node_tree.nodes['Background'].inputs['Color'].default_value = (0.16, 0.16, 0.20, 1)

sun_data = bpy.data.lights.new('Sun', 'SUN')
sun_data.energy = 3.0
sun = bpy.data.objects.new('Sun', sun_data)
sun.location = (3, -4, 6)
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
bpy.context.collection.objects.link(sun)

cam_data = bpy.data.cameras.new('Cam')
cam_data.lens = 50
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam

TARGET = Vector((0, 0, 1.0))

def aim(loc):
    cam.location = Vector(loc)
    d = TARGET - cam.location
    cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 48
scene.cycles.use_denoising = True
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = 'PNG'

# front (model faces Blender -Y)
aim((0, -4.6, 1.05))
scene.render.filepath = PREFIX + '_seated_front.png'
bpy.ops.render.render(write_still=True)
print('rendered', scene.render.filepath)

# side (profile shows the seated pose)
aim((4.6, 0, 1.05))
scene.render.filepath = PREFIX + '_seated_side.png'
bpy.ops.render.render(write_still=True)
print('rendered', scene.render.filepath)
print('DONE')
