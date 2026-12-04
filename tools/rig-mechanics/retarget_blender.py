#!/usr/bin/env python3
"""Phase 2 — retarget Bannon proof-set models onto the 2K26 universal rig.

Consumes bone_tables.json (175-bone 2K26 tables in glTF space, fitted to each
Bannon model). Per model: import the Bannon GLB, render the ORIGINAL rest
pose, RETARGET IN PLACE — rename the mapped old bones to their 2K26 names,
delete the unmapped/defective old bones, add the derived 2K26 bones from
the table (the live armature object is kept, so its rest matrices, pose,
and object transform are untouched and the rest pose is preserved BY
CONSTRUCTION — building a fresh armature silently changed the rest pose
to an A-pose in v1 [head/tail+roll] and v2 [full matrix copy], both
measuring a 0.86 m rest-pose vertex delta on Cain), transfer skin weights
by renaming/merging vertex groups, verify (rest-pose vertex delta ~0,
rest bbox unchanged, pose test with sane deformation), render rest +
posed frames, export the retargeted GLB, write a JSON report.

Run (background, resumable per model):
  blender -b --python retarget_blender.py -- --models cain_elias,kinpo
  blender -b --python retarget_blender.py -- --all [--force] [--no-render]

--no-render skips the Cycles renders (the batch died 4 times mid-render
under VM load with several concurrent Blenders); visuals then come from
rerender_front.py, which renders front views from the exported GLBs.

Resume: a model is skipped when proofset/<model>_2k26rig.glb AND
proofset/<model>_report.json both exist, unless --force is given.
"""
import bpy
import json
import math
import os
import sys
from mathutils import Matrix, Vector

WORKDIR = os.path.expanduser('~/workspace/bannon-2k26-rig-mechanics')
TABLES = json.load(open(os.path.join(WORKDIR, 'bone_tables.json')))
INPUTS = os.path.join(WORKDIR, 'proofset', 'inputs')
OUTDIR = os.path.join(WORKDIR, 'proofset')
RENDERS = os.path.join(WORKDIR, 'renders')

MODELS = ['cain_elias', 'kinpo', 'titan', 'cornerstone', 'michiko']


def build_bone_map():
    """Bannon joint name -> 2K26 joint name (must match build_bone_tables.py)."""
    m = {'Hips': 'J_Hips', 'Spine': 'J_Spine1', 'Spine1': 'J_Spine2',
         'Spine2': 'J_Chest', 'Neck': 'J_Neck', 'Head': 'J_Head'}
    for s2k, sban in (('L', 'Left'), ('R', 'Right')):
        m[f'{sban}Shoulder'] = f'J_Clavicle_{s2k}'
        m[f'{sban}Arm'] = f'J_Shoulder_{s2k}'
        m[f'{sban}ForeArm'] = f'J_Elbow_{s2k}'
        m[f'{sban}Hand'] = f'J_Wrist_{s2k}'
        m[f'{sban}UpLeg'] = f'J_Leg_{s2k}'
        m[f'{sban}Leg'] = f'J_Knee_{s2k}'
        m[f'{sban}Foot'] = f'J_Foot_{s2k}'
        m[f'{sban}ToeBase'] = f'J_Toe_{s2k}'
        for finger in ('Index', 'Middle', 'Ring', 'Pinky'):
            for i in (1, 2, 3):
                m[f'{sban}Hand{finger}{i}'] = f'J_{finger}F{i}_{s2k}'
        for i in (1, 2, 3):
            m[f'{sban}HandThumb{i}'] = f'J_ThumbF{i}_{s2k}'
        m[f'{sban}ForeArm.001'] = f'H_Elbow_{s2k}_tw01'
        m[f'{sban}UpLeg.001'] = f'H_Quad_Jig_{s2k}'
    return m


BONE_MAP = build_bone_map()

# Bannon bones with no 2K26 bone: their skin weights merge into the nearest
# 2K26 bone (nothing is dropped silently — every merge is logged).
WEIGHT_MERGES = {}
for s2k, sban in (('L', 'Left'), ('R', 'Right')):
    WEIGHT_MERGES[f'{sban}Breast'] = 'J_Chest'
    WEIGHT_MERGES[f'{sban}Arm.001'] = f'J_Shoulder_{s2k}'
    WEIGHT_MERGES[f'{sban}Leg.001'] = f'J_Knee_{s2k}'
    for i in (1, 2, 3, 4):
        WEIGHT_MERGES[f'{sban}HandPalm{i}'] = f'J_Wrist_{s2k}'
WEIGHT_MERGES['HeadTop'] = 'J_Head'
# pelvis helpers (73-joint family) have no 2K26 bone — their weights
# merge into the hips. Missing these cost Cornerstone a 0.1325 m rest
# shift: the unmerged pelvis verts snapped to their raw positions when
# their bones were deleted.
WEIGHT_MERGES['LeftPelvis'] = 'J_Hips'
WEIGHT_MERGES['RightPelvis'] = 'J_Hips'


def resolve_input(model):
    """Blender 4.0.2 can't read EXT_meshopt_compression, so the meshopt
    models were decoded to plain files (auto-rig lane's decode_plain.mjs):
    plain/*.glb for cain/michiko/cornerstone, plain/*.gltf for kinpo
    (its source GLB has 2 buffers, so it decodes to .gltf + .bin).
    Titan has no compression — use the original."""
    plain_glb = os.path.join(INPUTS, 'plain', f'{model}_attire01.glb')
    plain_gltf = os.path.join(INPUTS, 'plain', f'{model}_attire01.gltf')
    orig = os.path.join(INPUTS, f'{model}_attire01.glb')
    for cand in (plain_glb, plain_gltf, orig):
        if os.path.exists(cand):
            return cand
    raise FileNotFoundError(f'no input GLB for {model}')


def g2b(p):
    """glTF (Y-up) position -> Blender (Z-up) position."""
    return Vector((p[0], -p[2], p[1]))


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
    # 8 samples / 512x683: halved from 16/640x854 after the batch died
    # twice mid-render of Cornerstone's orig-rest frame under VM load
    # 40+ with 2 other Blenders running (silent kills, no traceback).
    # Still plenty for a look-check.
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
    bg.inputs['Color'].default_value = (0.85, 0.85, 0.87, 1.0)
    bg.inputs['Strength'].default_value = 1.0


def setup_camera_lights(target, height, facing_b):
    """Camera IN FRONT of the model (along its facing), lights: key sun + fill."""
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
    # key sun from up-front-right
    sun = bpy.data.lights.new('Sun', 'SUN')
    sun.energy = 3.0
    sun_obj = bpy.data.objects.new('Sun', sun)
    bpy.context.collection.objects.link(sun_obj)
    sun_obj.location = (2.0, -3.0, 5.0)
    sun_obj.rotation_euler = (math.radians(50), 0, math.radians(30))
    # soft fill from the left
    fill = bpy.data.lights.new('Fill', 'AREA')
    fill.energy = 150.0
    fill.shape = 'DISK'
    fill_obj = bpy.data.objects.new('Fill', fill)
    bpy.context.collection.objects.link(fill_obj)
    fill_obj.location = (-3.0, -2.0, 2.0)
    fill_obj.rotation_euler = (math.radians(70), 0, math.radians(-40))
    return cam


def mesh_bbox_world(mesh_objs):
    """World-space bounding box over depsgraph-evaluated meshes.
    Uses the evaluated bound_box (8 corners) — iterating ~1M verts in
    Python is minutes per call on these dense models."""
    dg = bpy.context.evaluated_depsgraph_get()
    mn = Vector((1e9, 1e9, 1e9))
    mx = Vector((-1e9, -1e9, -1e9))
    for obj in mesh_objs:
        ev = obj.evaluated_get(dg)
        mw = ev.matrix_world
        for corner in ev.bound_box:
            p = mw @ Vector(corner)
            mn.x = min(mn.x, p.x); mn.y = min(mn.y, p.y); mn.z = min(mn.z, p.z)
            mx.x = max(mx.x, p.x); mx.y = max(mx.y, p.y); mx.z = max(mx.z, p.z)
    return mn, mx


def mesh_verts_world(mesh_objs, stride=7):
    """Sampled evaluated vertex world positions (every `stride`th vertex —
    ~140k samples on Cain, plenty to catch an explosion without iterating
    ~1M verts in Python)."""
    dg = bpy.context.evaluated_depsgraph_get()
    out = []
    for obj in mesh_objs:
        ev = obj.evaluated_get(dg)
        me = ev.data
        mw = ev.matrix_world
        verts = me.vertices
        # NOTE: bpy_prop_collection does NOT support slice steps
        # (me.vertices[::stride] raises) — index explicitly.
        out.append([mw @ verts[i].co for i in range(0, len(verts), stride)])
    return out


def has_nan(mesh_objs):
    dg = bpy.context.evaluated_depsgraph_get()
    for obj in mesh_objs:
        ev = obj.evaluated_get(dg)
        for v in ev.data.vertices:
            if not all(math.isfinite(c) for c in v.co):
                return True
    return False


def render(path):
    bpy.context.scene.render.filepath = path
    bpy.ops.render.render(write_still=True)
    print(f'  rendered {path}', flush=True)


def retarget_model(model, no_render=False):
    table = TABLES['models'][model]
    bones = table['table']
    stats = table['stats']
    src = resolve_input(model)
    report = {'model': model, 'source': src, 'scale': stats['scale'],
              'facing': stats['facing'], 'mapped': stats['mapped'],
              'derived': stats['derived'], 'defects': table['defects']}
    print(f'=== {model} ===', flush=True)

    clear_scene()
    setup_render()
    bpy.ops.import_scene.gltf(filepath=src)
    print(f'  imported {src}', flush=True)

    mesh_objs = [o for o in bpy.context.scene.objects if o.type == 'MESH']
    arm_objs = [o for o in bpy.context.scene.objects if o.type == 'ARMATURE']
    print(f'  meshes: {len(mesh_objs)}, armatures: {len(arm_objs)}', flush=True)
    # the live old armature(s): those referenced by a mesh armature modifier
    live_old = []
    for o in mesh_objs:
        for mod in o.modifiers:
            if mod.type == 'ARMATURE' and mod.object is not None:
                if mod.object not in live_old:
                    live_old.append(mod.object)
    report['mesh_count'] = len(mesh_objs)
    report['armature_count'] = len(arm_objs)
    report['live_old_armatures'] = [a.name for a in live_old]
    if not live_old:
        raise RuntimeError(f'{model}: no armature modifier found on any mesh')
    old_arm = live_old[0]

    # rest bbox BEFORE (original rig)
    mn0, mx0 = mesh_bbox_world(mesh_objs)
    report['rest_bbox_before'] = {'min': list(mn0), 'max': list(mx0)}
    # sample rest-pose vertices BEFORE — the real rest-preservation gate.
    # The bbox check is too coarse: Cain's first run passed it (0.0094 m)
    # while the rest pose silently changed from a stride to an A-pose.
    verts0 = mesh_verts_world(mesh_objs)
    report['rest_verts_before'] = sum(len(v) for v in verts0)
    height = mx0.z - mn0.z
    center = (mn0 + mx0) * 0.5
    facing_b = g2b(stats['facing'])
    setup_camera_lights(center, height, facing_b)

    # render the ORIGINAL rest pose (side-by-side reference) — skip if a
    # previous run already produced it (VM reboots kill mid-model runs),
    # or if --no-render was given (renders come from rerender_front.py,
    # which derives the camera facing from the armature itself).
    orig_png = os.path.join(RENDERS, f'{model}_orig_rest.png')
    if no_render:
        print(f'  --no-render: skipping orig rest render', flush=True)
        report['orig_rest_render'] = (orig_png if os.path.exists(orig_png)
                                      else None)
    elif os.path.exists(orig_png):
        print(f'  orig rest render already exists, skipping', flush=True)
        report['orig_rest_render'] = orig_png
    else:
        render(orig_png)
        report['orig_rest_render'] = orig_png

    print(f'  old armature {old_arm.name}: '
          f'{len(old_arm.data.bones)} bones', flush=True)

    # RETARGET IN PLACE — rename the mapped old bones to their 2K26 names,
    # delete the unmapped/defective old bones, add the derived 2K26 bones
    # from the table. The live armature object is KEPT (same object, same
    # rest matrices, same pose, same object transform), so the rest pose
    # is preserved by construction. Building a fresh armature (v1: head/
    # tail+roll; v2: full matrix copy) both silently changed Cain's rest
    # pose from a stride to an A-pose (0.86 m vertex delta).
    bpy.context.view_layer.objects.active = old_arm
    bpy.ops.object.mode_set(mode='EDIT')
    rev_map = {v: k for k, v in BONE_MAP.items()}
    edit_bones = old_arm.data.edit_bones
    # mapped 2K26 bone -> Bannon bone (table source 'mapped' ONLY — a
    # defective Bannon bone's 2K26 counterpart is derived, not renamed)
    mapped_pairs = {}
    derived_entries = []
    for b in bones:
        if b['source'] == 'mapped':
            ban = rev_map.get(b['name'])
            if ban and ban in edit_bones:
                mapped_pairs[b['name']] = ban
            else:
                print(f'  WARNING: mapped {b["name"]} has no Bannon bone '
                      f'{ban!r} in the armature — adding from table',
                      flush=True)
                derived_entries.append(b)
        else:
            derived_entries.append(b)
    for new_name, ban in mapped_pairs.items():
        edit_bones[ban].name = new_name
    renamed = len(mapped_pairs)
    # delete unmapped old bones (breasts, palms, .001 twists whose weights
    # merge away, defective bones whose 2K26 counterpart is derived).
    # Deleting re-parents their children to the deleted bone's parent —
    # the parent pass below re-parents everything per the table.
    keep = set(mapped_pairs)
    deleted = []
    for eb in list(edit_bones):
        if eb.name not in keep:
            deleted.append(eb.name)
            edit_bones.remove(eb)
    # add the derived 2K26 bones from the table
    for b in derived_entries:
        eb = edit_bones.new(b['name'])
        eb.head = g2b(b['head'])
        eb.tail = g2b(b['tail'])
    # parents for EVERY table entry (mapped + derived) per the 2K26
    # hierarchy — this also repairs children of deleted defective bones
    # (e.g. Michiko's F2 re-parents to the derived F1).
    for b in bones:
        if b['parent'] and b['parent'] in edit_bones:
            edit_bones[b['name']].parent = edit_bones[b['parent']]
    # NOTE: count bones HERE — the edit_bones collection is empty outside
    # edit mode, so reading len(edit_bones) after mode_set(OBJECT)
    # reports 0 (bug in the first v3 run: the GLBs were correct, the
    # reports said 0 bones).
    bone_count = len(edit_bones)
    bpy.ops.object.mode_set(mode='OBJECT')
    arm_obj = old_arm
    arm_obj.name = f'{model}_2k26rig'
    arm_obj.data.name = f'{model}_2k26rig'
    report['new_bone_count'] = bone_count
    report['bones_renamed'] = renamed
    report['bones_deleted'] = deleted
    report['bones_added'] = len(derived_entries)
    print(f'  retargeted armature: {bone_count} bones '
          f'({renamed} renamed, {len(deleted)} deleted, '
          f'{len(derived_entries)} added)', flush=True)

    # weight transfer: rename vertex groups per the bone map, merge per the
    # merge map, log everything unmapped (nothing dropped silently)
    merges = []
    unmapped = []
    renamed = 0
    for obj in mesh_objs:
        vgs = obj.vertex_groups
        # merges first (a merge target may also be a rename target).
        # SINGLE PASS over the verts: collect each merge-source group's
        # (vert, weight) pairs from v.groups, then add them to the
        # target group. The old code did one full vertex scan PER merge
        # with a try/except per vertex (15 merges x 1.47M verts = 22M
        # exception-heavy iterations — 10-30 min under load, and the
        # batch was killed mid-merge twice; this is one pass + only the
        # actually-weighted verts get added).
        merge_srcs = {s: t for s, t in WEIGHT_MERGES.items() if s in vgs}
        if merge_srcs:
            idx_to_src = {vgs[s].index: s for s in merge_srcs}
            collected = {s: [] for s in merge_srcs}
            for v in obj.data.vertices:
                for g in v.groups:
                    s = idx_to_src.get(g.group)
                    if s is not None and g.weight > 0:
                        collected[s].append((v.index, g.weight))
            for src_name, tgt_name in merge_srcs.items():
                if tgt_name not in vgs:
                    vgs.new(name=tgt_name)
                tgt_vg = vgs[tgt_name]
                for vi, w in collected[src_name]:
                    tgt_vg.add([vi], w, 'ADD')
                merges.append({'mesh': obj.name, 'from': src_name,
                               'to': tgt_name,
                               'verts': len(collected[src_name])})
                vgs.remove(vgs[src_name])
        # renames
        for vg in list(vgs):
            if vg.name in BONE_MAP:
                vg.name = BONE_MAP[vg.name]
                renamed += 1
            elif vg.name not in {b['name'] for b in bones}:
                unmapped.append({'mesh': obj.name, 'group': vg.name})
    report['weight_merges'] = merges
    report['weight_renames'] = renamed
    report['unmapped_groups'] = unmapped
    print(f'  weights: {renamed} renamed, {len(merges)} merges, '
          f'{len(unmapped)} unmapped', flush=True)
    for u in unmapped:
        print(f'    UNMAPPED group kept as-is: {u}', flush=True)

    # the meshes already point at (and are parented to) the retargeted
    # armature — nothing to re-point. Delete only armatures no mesh uses
    # (e.g. Titan's unused second one). If more than one armature is live
    # that is a problem for the report, not a silent delete.
    if len(live_old) > 1:
        print(f'  WARNING: {len(live_old)} live armatures: '
              f'{[a.name for a in live_old]}', flush=True)
    for a in arm_objs:
        if a is not arm_obj and a not in live_old:
            # capture the name BEFORE removing — reading a.name after
            # remove() raises "StructRNA of type Object has been removed"
            # (killed Titan's first v3 run after a successful retarget)
            dead_name = a.name
            bpy.data.objects.remove(a, do_unlink=True)
            print(f'  removed unused armature {dead_name}', flush=True)

    # verify: rest POSE preserved (vertex-level — the bbox check is too
    # coarse and passed a stride→A-pose change on Cain's first run)
    verts1 = mesh_verts_world(mesh_objs)
    rest_disp = 0.0
    for v0, v1 in zip(verts0, verts1):
        for a, b in zip(v0, v1):
            rest_disp = max(rest_disp, (a - b).length)
    report['rest_pose_max_delta_m'] = rest_disp
    print(f'  rest pose max vertex delta: {rest_disp:.4f} m', flush=True)

    # verify: rest bbox unchanged + no NaN (secondary signal only)
    mn1, mx1 = mesh_bbox_world(mesh_objs)
    report['rest_bbox_after'] = {'min': list(mn1), 'max': list(mx1)}
    bbox_delta = max(abs((mx1 - mx0).x), abs((mx1 - mx0).y),
                     abs((mx1 - mx0).z), abs((mn1 - mn0).x),
                     abs((mn1 - mn0).y), abs((mn1 - mn0).z))
    report['rest_bbox_max_delta_m'] = bbox_delta
    report['rest_nan'] = has_nan(mesh_objs)
    print(f'  rest bbox delta: {bbox_delta:.4f} m, NaN: {report["rest_nan"]}',
          flush=True)

    # pose test: elbow 90 / knee 90 / shoulder 45 / spine 20 (local X).
    # rest_verts reuses the post-retarget sample from the verify above
    # (same state — nothing changed between the two).
    rest_verts = verts1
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
    posed_verts = mesh_verts_world(mesh_objs)
    max_disp = 0.0
    for rv, pv in zip(rest_verts, posed_verts):
        for a, b in zip(rv, pv):
            max_disp = max(max_disp, (a - b).length)
    report['pose_test'] = {'bones': pose_tests,
                           'max_displacement_m': max_disp,
                           'nan': has_nan(mesh_objs)}
    print(f'  pose test max displacement: {max_disp:.3f} m, '
          f'NaN: {report["pose_test"]["nan"]}', flush=True)

    # render the POSED frame, then clear the pose and render the new rest
    # (--no-render skips both renders; the pose clear still runs so the
    # export is clean, and rerender_front.py produces the visuals).
    posed_png = os.path.join(RENDERS, f'{model}_2k26rig_posed.png')
    if no_render:
        print(f'  --no-render: skipping posed render', flush=True)
        report['posed_render'] = None
    else:
        render(posed_png)
        report['posed_render'] = posed_png
    for pb in arm_obj.pose.bones:
        pb.rotation_euler = (0.0, 0.0, 0.0)
        pb.location = (0.0, 0.0, 0.0)
        pb.scale = (1.0, 1.0, 1.0)
    bpy.ops.object.mode_set(mode='OBJECT')
    bpy.context.view_layer.update()
    rest_png = os.path.join(RENDERS, f'{model}_2k26rig_rest.png')
    if no_render:
        print(f'  --no-render: skipping rest render', flush=True)
        report['rest_render'] = None
    else:
        render(rest_png)
        report['rest_render'] = rest_png

    # export the retargeted GLB (meshes + new armature only)
    bpy.ops.object.select_all(action='DESELECT')
    for o in mesh_objs:
        o.select_set(True)
    arm_obj.select_set(True)
    out_glb = os.path.join(OUTDIR, f'{model}_2k26rig.glb')
    bpy.ops.export_scene.gltf(filepath=out_glb, export_format='GLB',
                              use_selection=True, export_skins=True,
                              export_animations=False, export_cameras=False,
                              export_lights=False, export_yup=True)
    report['export_glb'] = out_glb
    report['export_bytes'] = os.path.getsize(out_glb)
    print(f'  exported {out_glb} ({report["export_bytes"]} bytes)', flush=True)

    report_path = os.path.join(OUTDIR, f'{model}_report.json')
    with open(report_path, 'w') as f:
        json.dump(report, f, indent=1)
    print(f'  report {report_path}', flush=True)
    return report


def main():
    argv = sys.argv
    args = argv[argv.index('--') + 1:] if '--' in argv else []
    force = '--force' in args
    no_render = '--no-render' in args
    wanted = MODELS
    for i, a in enumerate(args):
        if a == '--models' and i + 1 < len(args):
            wanted = [m.strip() for m in args[i + 1].split(',') if m.strip()]
    for model in wanted:
        if model not in MODELS:
            print(f'unknown model {model}, skipping', flush=True)
            continue
        glb = os.path.join(OUTDIR, f'{model}_2k26rig.glb')
        rep = os.path.join(OUTDIR, f'{model}_report.json')
        if not force and os.path.exists(glb) and os.path.exists(rep):
            print(f'=== {model}: already done, skipping (use --force) ===',
                  flush=True)
            continue
        try:
            retarget_model(model, no_render)
        except Exception as e:
            print(f'!!! {model} FAILED: {e}', flush=True)
            import traceback
            traceback.print_exc()
    print('ALL DONE', flush=True)


main()
