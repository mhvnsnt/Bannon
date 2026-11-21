#!/usr/bin/env python3
"""Re-render FRONT views for the Phase 2 proof set.

The batch (retarget_blender.py) places the camera from the bone-table
facing, which is wrong for 3 of the 5 models: Kinpo's measured facing
renders from BEHIND, Titan/Cornerstone/Michiko's [0,0,1] facings are
defaults (Titan rendered in PROFILE). This script derives the facing
from the IMPORTED armature itself (toe-minus-foot direction in Blender
space), which is robust to all of that, and renders front views:

  renders/<model>_orig_rest_front.png        (original rig, rest)
  renders/<model>_2k26rig_rest_front.png     (retargeted rig, rest)
  renders/<model>_2k26rig_posed_front.png    (retargeted rig, pose test)

Run after the retarget batch finishes (needs proofset/<model>_2k26rig.glb):
  blender -b --python rerender_front.py -- --all
  blender -b --python rerender_front.py -- --models kinpo,titan
"""
import bpy
import math
import os
import sys
from mathutils import Vector

WORKDIR = os.path.expanduser('~/workspace/bannon-2k26-rig-mechanics')
INPUTS = os.path.join(WORKDIR, 'proofset', 'inputs')
OUTDIR = os.path.join(WORKDIR, 'proofset')
RENDERS = os.path.join(WORKDIR, 'renders')

MODELS = ['cain_elias', 'kinpo', 'titan', 'cornerstone', 'michiko']

# Per-model facing overrides, verified by look-check.
# titan: the foot method returns None (his boots are symmetric about
# the ankle axis — foot-shin offset 0.005, threshold 0.02) and the
# torso method points at his BACK (his butt outweighs his belly in
# the torso band — verified: the retargeted rest rendered his back
# from the torso facing (-0.984, 0.180)). Flipping gives his front.
FACING_FLIP = {'titan': True}


def resolve_input(model):
    """Same resolution as retarget_blender.py: plain.glb > plain.gltf > orig."""
    plain_glb = os.path.join(INPUTS, 'plain', f'{model}_attire01.glb')
    plain_gltf = os.path.join(INPUTS, 'plain', f'{model}_attire01.gltf')
    orig = os.path.join(INPUTS, f'{model}_attire01.glb')
    for p in (plain_glb, plain_gltf, orig):
        if os.path.exists(p):
            return p
    raise FileNotFoundError(f'{model}: no input GLB found')


def clear_scene():
    bpy.ops.object.select_all(action='SELECT')
    bpy.ops.object.delete(use_global=False)
    for coll in (bpy.data.meshes, bpy.data.armatures, bpy.data.cameras,
                 bpy.data.lights, bpy.data.materials, bpy.data.images):
        for block in list(coll):
            if block.users == 0:
                coll.remove(block)


def setup_render():
    scene = bpy.context.scene
    scene.render.engine = 'CYCLES'
    scene.cycles.samples = 8
    scene.cycles.device = 'CPU'
    scene.cycles.use_denoising = True
    scene.render.resolution_x = 512
    scene.render.resolution_y = 683
    scene.render.resolution_percentage = 100
    scene.render.image_settings.file_format = 'PNG'
    world = bpy.data.worlds.new('World')
    scene.world = world
    world.use_nodes = True
    bg = world.node_tree.nodes['Background']
    bg.inputs['Color'].default_value = (0.85, 0.85, 0.85, 1.0)
    bg.inputs['Strength'].default_value = 1.0


def mesh_bbox_world(mesh_objs):
    deps = bpy.context.evaluated_depsgraph_get()
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    for o in mesh_objs:
        ev = o.evaluated_get(deps)
        mw = ev.matrix_world
        for corner in ev.bound_box:
            w = mw @ Vector(corner)
            mn = Vector((min(mn.x, w.x), min(mn.y, w.y), min(mn.z, w.z)))
            mx = Vector((max(mx.x, w.x), max(mx.y, w.y), max(mx.z, w.z)))
    return mn, mx


def facing_from_feet(mesh_objs, mn, mx):
    """Forward direction from the FOOT MESH, fully mesh-based (no
    skeleton dependence): the foot extends ~10-15 cm forward of the
    ankle (toe box) and only ~5 cm behind it (heel), so the centroid
    of the mesh at the bottom of the bounding box sits forward of the
    centroid of the shin band above it. This is the most robust
    facing signal: it works for heavy body types (where the
    torso-centroid sign flips — Titan's butt outweighed his belly and
    the chest method rendered his BACK), for models with degenerate
    toe bones (Titan's toe bones are directly below his foot bones),
    and for models whose mesh and skeleton are misaligned (Titan's
    mesh spans z -0.49..0.49 while his skeleton spans 1.68 units —
    the old absolute z band [0, 0.25] caught his SHINS, not his
    feet). Bands are fractions of the mesh bbox height, so the
    model's vertical placement doesn't matter."""
    height = mx.z - mn.z
    if height < 0.5:
        return None
    z_foot_hi = mn.z + 0.15 * height
    z_shin_hi = mn.z + 0.35 * height
    fx = fy = fn = 0
    sx = sy = sn = 0
    # EVALUATED verts (current pose), not the raw mesh (bind pose):
    # for the original file the authored pose can face a different way
    # than the bind (Kinpo's bind faces +X, her authored stance -Y),
    # and the render needs the CURRENT pose's facing.
    deps = bpy.context.evaluated_depsgraph_get()
    for o in mesh_objs:
        ev = o.evaluated_get(deps)
        verts = ev.data.vertices
        mw_mesh = ev.matrix_world
        stride = max(1, len(verts) // 20000)
        for i in range(0, len(verts), stride):
            w = mw_mesh @ verts[i].co
            if mn.z <= w.z <= z_foot_hi:
                fx += w.x
                fy += w.y
                fn += 1
            elif z_foot_hi < w.z <= z_shin_hi:
                sx += w.x
                sy += w.y
                sn += 1
    if fn < 100 or sn < 100:
        return None
    foot_c = Vector((fx / fn, fy / fn, 0.0))
    shin_c = Vector((sx / sn, sy / sn, 0.0))
    f = foot_c - shin_c
    f.z = 0.0
    if f.length < 0.02:
        return None
    return f.normalized()


def facing_from_mesh(mesh_objs, arm_obj):
    """Forward direction from the TORSO MESH: at chest height the mesh
    centroid sits forward of the spine (pecs/breasts + belly protrude
    forward, the back is flatter). This is the primary facing signal:
    the toe direction fails whenever the feet don't point forward —
    Kinpo's toes point BACKWARD relative to her face in the authored
    pose, and 90deg off her body in the bind pose (her retargeted rest
    rendered as a PROFILE from the toe facing). The chest protrusion
    is a property of the body, not the feet or the pose, so it works
    for both the original (authored pose) and the retargeted (bind
    pose) file. Uses the EVALUATED mesh verts (current pose) + the
    REST joint positions for the torso band."""
    bones = arm_obj.data.bones
    chest = bones.get('J_Chest') or bones.get('Spine2')
    hips = bones.get('J_Hips') or bones.get('Hips')
    if chest is None or hips is None:
        return None
    mw = arm_obj.matrix_world
    chest_w = mw @ chest.head_local
    hips_w = mw @ hips.head_local
    z_lo, z_hi = min(hips_w.z, chest_w.z), max(hips_w.z, chest_w.z)
    spine_mid = Vector(((chest_w.x + hips_w.x) / 2,
                        (chest_w.y + hips_w.y) / 2, 0.0))
    sx = sy = n = 0
    # EVALUATED verts (current pose) — see facing_from_feet.
    deps = bpy.context.evaluated_depsgraph_get()
    for o in mesh_objs:
        ev = o.evaluated_get(deps)
        verts = ev.data.vertices
        mw_mesh = ev.matrix_world
        stride = max(1, len(verts) // 20000)
        for i in range(0, len(verts), stride):
            w = mw_mesh @ verts[i].co
            if z_lo <= w.z <= z_hi:
                sx += w.x
                sy += w.y
                n += 1
    if n < 100:
        return None
    c = Vector((sx / n, sy / n, 0.0))
    f = c - spine_mid
    f.z = 0.0
    if f.length < 0.005:
        return None
    return f.normalized()


def facing_from_armature(arm_obj):
    """Forward direction from the imported armature: mean toe-minus-foot
    direction (toes point forward), horizontalized. Handles both the
    Bannon names (LeftToeBase/LeftFoot) and the 2K26 names (J_Toe_L /
    J_Foot_L). Returns None if the toe bones are missing/degenerate."""
    bones = arm_obj.data.bones
    pairs = [('LeftToeBase', 'LeftFoot'), ('RightToeBase', 'RightFoot'),
             ('J_Toe_L', 'J_Foot_L'), ('J_Toe_R', 'J_Foot_R')]
    dirs = []
    for toe_name, foot_name in pairs:
        toe = bones.get(toe_name)
        foot = bones.get(foot_name)
        if toe is None or foot is None:
            continue
        # bone head in armature space -> world (armature object transform)
        mw = arm_obj.matrix_world
        d = (mw @ toe.head_local) - (mw @ foot.head_local)
        d.z = 0.0
        if d.length > 0.01:
            dirs.append(d.normalized())
    if not dirs:
        return None
    f = sum(dirs, Vector((0, 0, 0))).normalized()
    return f


def setup_camera_lights(target, height, facing_b):
    dist = max(height * 1.7, 2.6)
    cam_pos = Vector((target.x + facing_b.x * dist + 0.3,
                      target.y + facing_b.y * dist,
                      target.z + height * 0.10))
    cam_data = bpy.data.cameras.new('Camera')
    cam_data.lens = 50
    cam = bpy.data.objects.new('Camera', cam_data)
    bpy.context.collection.objects.link(cam)
    cam.location = cam_pos
    direction = target - cam_pos
    cam.rotation_euler = direction.to_track_quat('-Z', 'Y').to_euler()
    bpy.context.scene.camera = cam
    sun = bpy.data.lights.new('Sun', 'SUN')
    sun.energy = 3.0
    sun_obj = bpy.data.objects.new('Sun', sun)
    bpy.context.collection.objects.link(sun_obj)
    sun_obj.location = (2.0, -3.0, 5.0)
    sun_obj.rotation_euler = (math.radians(50), 0, math.radians(30))
    fill = bpy.data.lights.new('Fill', 'AREA')
    fill.energy = 150.0
    fill.shape = 'DISK'
    fill_obj = bpy.data.objects.new('Fill', fill)
    bpy.context.collection.objects.link(fill_obj)
    fill_obj.location = (-3.0, -2.0, 2.0)
    fill_obj.rotation_euler = (math.radians(70), 0, math.radians(-40))
    return cam


def render(path):
    bpy.context.scene.render.filepath = path
    bpy.ops.render.render(write_still=True)
    print(f'  rendered {path}', flush=True)


def live_armature(mesh_objs, arm_objs):
    """The armature the mesh is actually skinned to (via its ARMATURE
    modifier). Titan's ORIGINAL file has TWO armatures (MixamoRig +
    MixamoRig.001) and arm_objs[0] may be the unused one, whose
    joints give a degenerate torso band — the torso method then
    returns None and the render falls back to -Y (profile)."""
    for o in mesh_objs:
        for mod in o.modifiers:
            if mod.type == 'ARMATURE' and mod.object is not None:
                return mod.object
    return arm_objs[0] if arm_objs else None


def import_and_frame(path, model=None):
    clear_scene()
    setup_render()
    bpy.ops.import_scene.gltf(filepath=path)
    print(f'  imported {path}', flush=True)
    mesh_objs = [o for o in bpy.context.scene.objects if o.type == 'MESH']
    arm_objs = [o for o in bpy.context.scene.objects if o.type == 'ARMATURE']
    # drop importer artifacts: the glTF importer adds a 42-vert
    # 'Icosphere' helper object for some files (verified on Titan's
    # retargeted GLB: the GLB JSON has exactly 1 mesh, so the
    # Icosphere is created by the importer, not stored in the file).
    # It inflates the bbox to a 2-unit cube and breaks the
    # bbox-relative facing bands (Titan's foot band caught 6 verts).
    # Real model meshes have 95K+ verts; anything under 1000 is junk.
    deps0 = bpy.context.evaluated_depsgraph_get()
    real_meshes = []
    for o in mesh_objs:
        ev = o.evaluated_get(deps0)
        if len(ev.data.vertices) >= 1000:
            real_meshes.append(o)
        else:
            print(f'  dropping importer artifact {o.name!r} '
                  f'({len(ev.data.vertices)} verts)', flush=True)
            bpy.data.objects.remove(o, do_unlink=True)
    mesh_objs = real_meshes
    mn, mx = mesh_bbox_world(mesh_objs)
    height = mx.z - mn.z
    center = (mn + mx) * 0.5
    # facing: torso mesh first (most reliable across the set — correct
    # for Cain, Kinpo, Cornerstone, Michiko; only Titan's sign flips,
    # fixed by FACING_FLIP), foot mesh second, toe bones third, -Y
    # last resort. The foot method was first until Michiko proved its
    # sign unreliable (her feet point backward relative to her face
    # in the authored pose — the foot facing rendered her BACK).
    facing = None
    if arm_objs:
        live = live_armature(mesh_objs, arm_objs)
        facing = facing_from_mesh(mesh_objs, live) if live else None
        if facing is not None:
            print(f'  facing from torso mesh', flush=True)
    if facing is None:
        facing = facing_from_feet(mesh_objs, mn, mx)
        if facing is not None:
            print(f'  facing from foot mesh', flush=True)
    if facing is None:
        for a in arm_objs:
            facing = facing_from_armature(a)
            if facing is not None:
                print(f'  facing from toe bones (mesh methods failed)',
                      flush=True)
                break
    if facing is None:
        print('  WARNING: no facing found, camera falls back to -Y',
              flush=True)
        facing = Vector((0.0, -1.0, 0.0))
    if model in FACING_FLIP:
        facing = -facing
        print(f'  facing flipped per FACING_FLIP[{model}]', flush=True)
    print(f'  facing (Blender): ({facing.x:.3f}, {facing.y:.3f}, '
          f'{facing.z:.3f})', flush=True)
    setup_camera_lights(center, height, facing)
    return mesh_objs, arm_objs


def rerender_model(model):
    print(f'=== {model} ===', flush=True)
    # 1. original rest, front view
    orig_png = os.path.join(RENDERS, f'{model}_orig_rest_front.png')
    if not os.path.exists(orig_png):
        import_and_frame(resolve_input(model), model)
        render(orig_png)
    else:
        print('  orig rest front already exists, skipping', flush=True)
    # 2. retargeted rest + posed, front views
    rigged = os.path.join(OUTDIR, f'{model}_2k26rig.glb')
    if not os.path.exists(rigged):
        print(f'  !!! {model}: no retargeted GLB yet, skipping', flush=True)
        return
    rest_png = os.path.join(RENDERS, f'{model}_2k26rig_rest_front.png')
    posed_png = os.path.join(RENDERS, f'{model}_2k26rig_posed_front.png')
    if os.path.exists(rest_png) and os.path.exists(posed_png):
        print('  retargeted front views already exist, skipping', flush=True)
        return
    mesh_objs, arm_objs = import_and_frame(rigged, model)
    arm_obj = arm_objs[0]
    if not os.path.exists(rest_png):
        render(rest_png)
    # pose test (same 4 bones as the retarget script)
    bpy.context.view_layer.objects.active = arm_obj
    bpy.ops.object.mode_set(mode='POSE')
    pose_tests = {'J_Elbow_L': 90.0, 'J_Knee_L': 90.0,
                  'J_Shoulder_L': 45.0, 'J_Spine2': 20.0}
    for name, deg in pose_tests.items():
        pb = arm_obj.pose.bones.get(name)
        if pb is None:
            print(f'  WARNING: pose bone {name} missing', flush=True)
            continue
        pb.rotation_mode = 'XYZ'
        pb.rotation_euler = (math.radians(deg), 0.0, 0.0)
    bpy.context.view_layer.update()
    if not os.path.exists(posed_png):
        render(posed_png)
    for pb in arm_obj.pose.bones:
        pb.rotation_euler = (0.0, 0.0, 0.0)
        pb.location = (0.0, 0.0, 0.0)
        pb.scale = (1.0, 1.0, 1.0)
    bpy.ops.object.mode_set(mode='OBJECT')
    print(f'  {model} front views done', flush=True)


def main():
    argv = sys.argv
    args = argv[argv.index('--') + 1:] if '--' in argv else []
    wanted = MODELS
    for i, a in enumerate(args):
        if a == '--models' and i + 1 < len(args):
            wanted = [m.strip() for m in args[i + 1].split(',') if m.strip()]
    for model in wanted:
        if model not in MODELS:
            print(f'unknown model {model}, skipping', flush=True)
            continue
        try:
            rerender_model(model)
        except Exception as e:
            print(f'!!! {model} FAILED: {e}', flush=True)
            import traceback
            traceback.print_exc()
    print('ALL DONE', flush=True)


main()
