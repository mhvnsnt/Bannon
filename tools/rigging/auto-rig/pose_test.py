import bpy, sys, math, mathutils
# pose_test.py — prove a rigged GLB's weights actually DRIVE the mesh.
# usage: blender --background --python pose_test.py -- <glb> <out_prefix>
# Imports the GLB, lists the armature bones, rotates one arm bone and one
# leg bone in pose mode, and measures how far the mesh vertices move.
# A rig whose weights/IBMs are broken moves ~0 verts; a working rig moves
# a large connected region. Renders rest + posed Workbench images.
argv = sys.argv[sys.argv.index('--')+1:]
path, prefix = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=path)
print('OBJECTS:', [(o.name, o.type) for o in bpy.context.scene.objects])
mesh = next((o for o in bpy.context.scene.objects if o.type == 'MESH'), None)
arm = next((o for o in bpy.context.scene.objects if o.type == 'ARMATURE'), None)
assert mesh is not None, 'NO MESH IMPORTED'
assert arm is not None, 'NO ARMATURE IMPORTED — rig did not survive import'
print('MESH verts:', len(mesh.data.vertices), 'vertex_groups:', len(mesh.vertex_groups))
print('ARMATURE bones:', len(arm.data.bones))
names = [b.name for b in arm.data.bones]
print('BONE NAMES:', names)

def world_verts():
    deps = bpy.context.evaluated_depsgraph_get()
    ev = mesh.evaluated_get(deps)
    me = ev.to_mesh()
    mw = mesh.matrix_world
    vs = [tuple(mw @ mathutils.Vector(v.co)) for v in me.vertices]
    ev.to_mesh_clear()
    return vs

def frame_camera():
    bb = [mesh.matrix_world @ mathutils.Vector(c) for c in mesh.bound_box]
    xs = [v.x for v in bb]; ys = [v.y for v in bb]; zs = [v.z for v in bb]
    cx, cy, cz = (min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2
    h = max(zs)-min(zs); w = max(max(xs)-min(xs), max(ys)-min(ys))
    return cx, cy, cz, h, w

def render(out):
    cx, cy, cz, h, w = frame_camera()
    bpy.context.scene.render.engine = 'BLENDER_WORKBENCH'
    bpy.context.scene.display.shading.type = 'SOLID'
    bpy.context.scene.display.shading.light = 'STUDIO'
    bpy.context.scene.display.shading.color_type = 'TEXTURE'
    cam = bpy.data.cameras.new('C'); cam.lens = 50
    co = bpy.data.objects.new('C', cam); bpy.context.scene.collection.objects.link(co)
    dist = max(h, w) * 1.6 + 1.0
    co.location = (cx + dist*0.55, cy - dist*0.85, cz + h*0.15)
    d = mathutils.Vector((cx, cy, cz)) - co.location
    co.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
    bpy.context.scene.camera = co
    bpy.context.scene.render.resolution_x = 512
    bpy.context.scene.render.resolution_y = 768
    bpy.context.scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print('RENDERED', out)

# rest pose
rest = world_verts()
print(f'REST verts={len(rest)}')
render(prefix + '_rest.png')

# pick pose bones: prefer arm/shoulder + leg/thigh, fall back to any non-root bones
low = [(b.name.lower(), b.name) for b in arm.data.bones]
def pick(*keys):
    for kl, kn in low:
        if any(k in kl for k in keys):
            return kn
    return None
arm_bone = pick('shoulder', 'upperarm', 'upper_arm', 'arm')
leg_bone = pick('thigh', 'upperleg', 'upper_leg', 'hip')
spine_bone = pick('spine', 'chest', 'torso')
print('POSE BONES:', arm_bone, leg_bone, spine_bone)
bpy.context.view_layer.objects.active = arm
bpy.ops.object.mode_set(mode='POSE')
posed = []
for bn, axis, ang in ((arm_bone, 'X', 0.6), (leg_bone, 'X', -0.5), (spine_bone, 'Z', 0.3)):
    if bn and bn in arm.pose.bones:
        pb = arm.pose.bones[bn]
        pb.rotation_mode = 'XYZ'
        setattr(pb.rotation_euler, axis.lower(), ang)
        posed.append((bn, axis, ang))
print('POSED:', posed)
bpy.context.view_layer.update()
new = world_verts()
import math as m
dists = [m.dist(a, b) for a, b in zip(rest, new)]
moved_1cm = sum(1 for d in dists if d > 0.01)
moved_10cm = sum(1 for d in dists if d > 0.10)
print(f'POSE RESULT: mean_move={sum(dists)/len(dists):.4f} m max_move={max(dists):.4f} m '
      f'verts_moved>1cm={moved_1cm}/{len(dists)} ({100*moved_1cm/len(dists):.1f}%) '
      f'>10cm={moved_10cm}')
if moved_1cm < len(dists) * 0.05:
    print('POSE TEST: FAIL — rig does not drive the mesh (weights/IBM broken)')
else:
    print('POSE TEST: PASS — rig drives the mesh')
render(prefix + '_posed.png')
print('DONE')
