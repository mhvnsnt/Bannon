# render_faced_chair.py — FACED C_00 seated IN the real arena_chair.
# Copied verbatim from bannon-arena-systems/render_seated.py (same SEAT_POSE,
# same 1.20 m child scale, same 0.39 m seat + 0.145*scale hip placement math),
# with a 'threeq' view added. Only the C_00 input changes: the faced
# C_00_head_textured.glb (PR #283) instead of the flat-head C_00.
# Usage: blender -b --python render_faced_chair.py -- <c00_glb> <chair_glb> <out_prefix> <view>
#   view: front | side | threeq
import sys, math
import bpy
from mathutils import Vector, Matrix

argv = sys.argv[sys.argv.index('--') + 1:]
C00, CHAIR, PREFIX, VIEW = argv[0], argv[1], argv[2], argv[3]

POSE = [
    ('J_Leg_L', (1, 0, 0), -85), ('J_Leg_R', (1, 0, 0), -85),
    ('J_Knee_L', (1, 0, 0), 80), ('J_Knee_R', (1, 0, 0), 80),
    ('J_Foot_L', (1, 0, 0), 5), ('J_Foot_R', (1, 0, 0), 5),
    ('J_Shoulder_L', (0, 1, 0), 80), ('J_Shoulder_R', (0, 1, 0), -80),
    ('J_Elbow_L', (1, 0, 0), -15), ('J_Elbow_R', (1, 0, 0), -15),
    ('J_Spine1', (1, 0, 0), 4), ('J_Spine2', (1, 0, 0), 4),
    ('J_Chest', (1, 0, 0), 2), ('J_Head', (1, 0, 0), 5),
]
FILE_HEIGHT_M = 2.016
CHILD_H_M = 1.20
SCALE = CHILD_H_M / FILE_HEIGHT_M
SEAT_H = 0.39            # measured chair seat surface (both chairs)
HIP_ABOVE_SEAT = 0.145   # measured hip-joint-to-buttocks (crowd brick)

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=CHAIR)
chair_objs = [o for o in bpy.context.scene.objects if o.type == 'MESH']
print('chair meshes:', [(o.name, len(o.data.vertices)) for o in chair_objs])
# keep only the HIGH LOD mesh for the render; hide the rest
for o in chair_objs:
    if 'high' not in o.name.lower():
        o.hide_render = True
        o.hide_viewport = True
# chair faces glTF +Z -> Blender -Y. The sitter faces -Y too.

bpy.ops.import_scene.gltf(filepath=C00)
arm = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        arm = o
        break
assert arm is not None, 'no armature'
arm.scale = (SCALE, SCALE, SCALE)
bpy.context.view_layer.update()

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
bpy.context.view_layer.update()

# seat the figure: hip centre goes to SEAT_H + HIP_ABOVE_SEAT*SCALE above the
# chair origin (chair origin = floor, y=0). Blender Z is glTF Y.
deps = bpy.context.evaluated_depsgraph_get()
hip_heads = []
for nm in ('J_Leg_L', 'J_Leg_R'):
    pb = arm.pose.bones[nm]
    hip_heads.append(arm.matrix_world @ pb.head)
hip_c = (hip_heads[0] + hip_heads[1]) / 2
target_hip_z = SEAT_H + HIP_ABOVE_SEAT * SCALE
dz = target_hip_z - hip_c.z
# centre the hips over the chair seat (chair seat centre ~ (0, 0) in x, z~-0.05
# in glTF = Blender y +0.05; the chair seat spans z -0.21..+0.22 glTF)
arm.location.x -= hip_c.x
arm.location.y -= hip_c.y
arm.location.z += dz
bpy.context.view_layer.update()
print('SCALE', round(SCALE, 4), 'hip target z', round(target_hip_z, 3),
      'moved dz', round(dz, 3))

# measurements: posed bbox + feet height. Skip the converter's Icosphere
# bounds helper (a 1 m sphere at the origin — invisible in renders, but it
# corrupts a naive bbox) and any non-skinned helper mesh.
def is_real_mesh(o):
    if o.type != 'MESH' or o.hide_render:
        return False
    if 'icosphere' in o.name.lower():
        return False
    return True
deps = bpy.context.evaluated_depsgraph_get()
lo = Vector((1e9, 1e9, 1e9)); hi = Vector((-1e9, -1e9, -1e9))
for o in bpy.context.scene.objects:
    if not is_real_mesh(o):
        continue
    ev = o.evaluated_get(deps)
    me = ev.to_mesh(); mw = ev.matrix_world
    for v in me.vertices:
        w = mw @ v.co
        lo.x = min(lo.x, w.x); lo.y = min(lo.y, w.y); lo.z = min(lo.z, w.z)
        hi.x = max(hi.x, w.x); hi.y = max(hi.y, w.y); hi.z = max(hi.z, w.z)
    ev.to_mesh_clear()
print('POSED BBOX min:', tuple(round(v, 3) for v in lo),
      'max:', tuple(round(v, 3) for v in hi))
# feet: lowest verts of the C_00 skinned meshes only
lo_f = 1e9
for o in bpy.context.scene.objects:
    if not is_real_mesh(o) or 'chair' in o.name.lower():
        continue
    if not any(m.type == 'ARMATURE' for m in o.modifiers):
        continue
    ev = o.evaluated_get(deps)
    me = ev.to_mesh(); mw = ev.matrix_world
    for v in me.vertices:
        w = mw @ v.co
        lo_f = min(lo_f, w.z)
    ev.to_mesh_clear()
print('C_00 lowest point (feet) z: %.3f (floor is 0; a 1.20 m child in a 0.39 m chair dangles ~0.12 m — anatomically correct, adults reach)' % lo_f)

# scene
bpy.ops.mesh.primitive_plane_add(size=12, location=(0, 0, 0))
g = bpy.context.active_object
gm = bpy.data.materials.new('Ground'); gm.use_nodes = True
gm.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.30, 0.30, 0.33, 1)
g.data.materials.append(gm)
w = bpy.data.worlds.new('World'); bpy.context.scene.world = w; w.use_nodes = True
w.node_tree.nodes['Background'].inputs['Color'].default_value = (0.15, 0.15, 0.19, 1)
sun = bpy.data.lights.new('Sun', 'SUN'); sun.energy = 3.0
so = bpy.data.objects.new('Sun', sun); so.location = (3, -4, 6)
so.rotation_euler = (math.radians(50), math.radians(10), math.radians(30))
bpy.context.collection.objects.link(so)

cam_data = bpy.data.cameras.new('Cam'); cam_data.lens = 50
cam = bpy.data.objects.new('Cam', cam_data)
bpy.context.collection.objects.link(cam)
bpy.context.scene.camera = cam
TARGET = Vector((0, 0, 0.55))
LOCS = {'front': (0, -3.4, 0.75), 'side': (3.4, 0, 0.75),
        'threeq': (2.4, -2.4, 0.85)}
cam.location = Vector(LOCS[VIEW])
d = TARGET - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 32
scene.cycles.use_denoising = True
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = 'PNG'
scene.render.filepath = PREFIX + '_seated_' + VIEW + '.png'
bpy.ops.render.render(write_still=True)
print('rendered', scene.render.filepath)
print('DONE')
