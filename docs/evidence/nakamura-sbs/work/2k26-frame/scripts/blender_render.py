"""Pose Punk's GLB from solved clip frames and render proof stills (Blender 4.0 EEVEE).
Usage: blender -b --python blender_render.py -- <poses.json> <glb> <outdir> [frames_csv]
Poses JSON: {record, type, rest_world_blender, frames: {frame: {bone: 4x4}}}.
Sets pose_bone.matrix_basis (NOT .matrix — the .matrix setter decomposes
against stale parent matrices and explodes the hierarchy):
  matrix_basis = rest_local^-1 @ parent_target^-1 @ target
Verifies: (1) rest worlds match the imported armature (coordinate conversion),
(2) read-back pose_bone.matrix matches the target after setting.
"""
import math, os, sys, json
import bpy
from mathutils import Matrix, Vector

argv = sys.argv[sys.argv.index('--') + 1:]
POSES_JSON, GLB, OUTDIR = argv[0], argv[1], argv[2]
ONLY = set(argv[3].split(',')) if len(argv) > 3 else None
os.makedirs(OUTDIR, exist_ok=True)

poses = json.load(open(POSES_JSON))
tag = poses['record'].replace('.json', '')

bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.import_scene.gltf(filepath=GLB)
arm = next(o for o in bpy.context.scene.objects if o.type == 'ARMATURE')
print(f"armature: {arm.name}, {len(arm.pose.bones)} pose bones")
print(f"arm matrix_world:\n{arm.matrix_world}")
pbones = {b.name: b for b in arm.pose.bones}
bones = {b.name: b for b in arm.data.bones}
targets0 = poses['frames'][sorted(poses['frames'], key=int)[0]]
print(f"targets cover {len(targets0)} bones; missing in GLB: {[n for n in targets0 if n not in pbones][:10]}")
print(f"GLB bones without targets: {[n for n in pbones if n not in targets0][:10]}")

# (1) verify coordinate conversion: my rest worlds vs imported bone.matrix_local
arm_inv = arm.matrix_world.inverted()
maxdiff = 0.0; worst = None
for n, m in poses['rest_world_blender'].items():
    if n not in bones:
        continue
    mine = arm_inv @ Matrix(m)
    d = max(abs(a - b) for ra, rb in zip(mine, bones[n].matrix_local) for a, b in zip(ra, rb))
    if d > maxdiff:
        maxdiff = d; worst = n
print(f"REST-WORLD CHECK: max |mine - imported| = {maxdiff:.4f} (worst {worst}) — expect ~0")

# hierarchy order (parents first) by depth
def depth(b):
    d = 0
    while b.parent is not None:
        b = b.parent; d += 1
    return d
ordered = sorted(pbones.values(), key=lambda b: depth(bones[b.name]))

meshes = [o for o in bpy.context.scene.objects
          if o.type == 'MESH' and o.name != 'Icosphere' and o.parent is not None]
print(f"{len(meshes)} meshes")

# Ground + lights (as in models lane render_glb.py)
bpy.ops.mesh.primitive_plane_add(size=20, location=(0, 0, 0))
plane = bpy.context.active_object
mat = bpy.data.materials.new('Ground')
mat.use_nodes = True
mat.node_tree.nodes['Principled BSDF'].inputs['Base Color'].default_value = (0.12, 0.12, 0.14, 1)
plane.data.materials.append(mat)
bpy.ops.object.light_add(type='SUN', location=(3, -4, 6))
sun = bpy.context.active_object
sun.data.energy = 3.0
sun.rotation_euler = (math.radians(50), math.radians(10), math.radians(35))
bpy.ops.object.light_add(type='AREA', location=(-4, -3, 3))
fill = bpy.context.active_object
fill.data.energy = 400
fill.data.shape = 'DISK'
fill.rotation_euler = (math.radians(70), 0, math.radians(-50))
scene = bpy.context.scene
scene.render.engine = 'BLENDER_EEVEE'
scene.eevee.taa_render_samples = 32
scene.render.resolution_x = 768
scene.render.resolution_y = 1024
scene.render.image_settings.file_format = 'PNG'
scene.world = bpy.data.worlds.new('World')
scene.world.use_nodes = True
scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.05, 0.05, 0.08, 1)
scene.world.node_tree.nodes['Background'].inputs[1].default_value = 1.0
bpy.ops.object.camera_add()
cam = bpy.context.active_object
scene.camera = cam
cam.data.lens = 50

def set_pose(frame_mats):
    # Joint-space targets -> BONE-space targets: Blender's importer rotates
    # each bone so +Y points along the bone (head->tail). bone.matrix_local =
    # joint_rest_world @ R_align (same translation, different rotation).
    # The skinned deformation is pose*rest^-1, so the bone-frame pose must be
    # joint_pose @ R_align for the R_align to cancel in the deformation.
    targ = {}
    for n, m in frame_mats.items():
        if n in bones:
            joint_rest = Matrix(poses['rest_world_blender'][n])
            r_align = joint_rest.inverted() @ bones[n].matrix_local
            targ[n] = (arm_inv @ Matrix(m)) @ r_align
        else:
            targ[n] = arm_inv @ Matrix(m)
    for pb in ordered:
        n = pb.name
        if n not in targ:
            pb.matrix_basis = Matrix.Identity(4)
            continue
        b = bones[n]
        if b.parent is None:
            rest_local = b.matrix_local
            parent_targ = Matrix.Identity(4)
        else:
            rest_local = b.parent.matrix_local.inverted() @ b.matrix_local
            parent_targ = targ.get(b.parent.name)
            if parent_targ is None:
                # parent not in targets: use its rest (identity basis => parent pose = rest)
                parent_targ = b.parent.matrix_local
        pb.matrix_basis = rest_local.inverted() @ parent_targ.inverted() @ targ[n]
    bpy.context.view_layer.update()
    # (2) read-back verification on a few chain bones
    errs = []
    for n in ['J_Hips', 'J_Head', 'J_Foot_L', 'J_Foot_R']:
        if n in pbones and n in targ:
            d = max(abs(a - b) for ra, rb in zip(pbones[n].matrix, targ[n]) for a, b in zip(ra, rb))
            errs.append(d)
    return max(errs) if errs else -1

def mesh_center():
    # TRUE deformed bounds via the evaluated depsgraph (bound_box is the
    # UNDEFORMED bind bounds — wrong center/size for crouched/down poses).
    dg = bpy.context.evaluated_depsgraph_get()
    pts = []
    for o in meshes:
        ev = o.evaluated_get(dg)
        mw = ev.matrix_world
        for v in ev.data.vertices:
            pts.append(mw @ v.co)
    xs = [p.x for p in pts]; ys = [p.y for p in pts]; zs = [p.z for p in pts]
    center = Vector(((min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2))
    size = Vector((max(xs)-min(xs), max(ys)-min(ys), max(zs)-min(zs)))
    return center, size

def render_view(center, size, view, out):
    dist = max(2.2, max(size) * 1.9)
    if view == 'side':
        cam_loc = center + Vector((dist, 0, 0.25))
    else:
        cam_loc = center + Vector((dist*0.55, -dist*0.8, size.z*0.25))
    cam.location = cam_loc
    direction = Vector((center.x, center.y, center.z)) - cam.location
    cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
    scene.render.filepath = out
    bpy.ops.render.render(write_still=True)
    print(f"rendered {out}")

for frame, mats in sorted(poses['frames'].items(), key=lambda kv: int(kv[0])):
    if ONLY is not None and frame not in ONLY:
        continue
    err = set_pose(mats)
    center, size = mesh_center()
    print(f"frame {frame}: pose read-back max err={err:.4f} mesh center={tuple(round(v,2) for v in center)} size={tuple(round(v,2) for v in size)}")
    for view in ['side', 'front34']:
        render_view(center, size, view, f"{OUTDIR}/{tag}_f{frame}_{view}.png")
print("DONE")
