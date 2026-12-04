#!/usr/bin/env python3
"""probe_strikes.py — Blender probe: validate the clip->Blender retarget math
on ONE frame (chop, contact f45) before committing to full renders.

Checks:
 1. Import convention: is bone.matrix_local in glTF space (K=I) or converted
    to Blender space (K=C, +90 deg about X)? Determined empirically per bone
    from the GLB node world matrices; K must be ONE rotation for all bones.
 2. Pose application: pose_q = R_rest_local^-1 @ (K @ R_target_gltf @ K^T),
    pose_loc = R_rest_local^-1 @ (K @ t_offset_gltf), with R_rest_local read
    from Blender's own bone matrices (no assumption about the importer).
 3. Validation: posed bone world positions vs independent Python FK of the
    same clip frame (clip_fk), converted to Blender space. Max error printed.
 4. Renders: rest pose + chop contact frame (Workbench, 960x540).

Usage: blender -b --python probe_strikes.py
"""
import json
import math
import os
import struct
import sys

import bpy
from mathutils import Matrix, Quaternion, Vector

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
import numpy as np  # noqa: E402
from clip_fk import Rig26, load_clip, quat_mat, CLIPS, MG  # noqa: E402

WORK = '/home/hatch/workspace/bannon-toxin-perfected/strikes'
GLB = ('/home/hatch/workspace/bannon-toxin-perfected/rigged/'
       'sting_havoc89_rigged_fixed.glb')
CLIP = '17926A6CD2694320'  # Reach - Chop
FRAME = 45  # contact frame


def q2R(x, y, z, w):
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def glb_node_worlds(path):
    """node name -> 4x4 world matrix in glTF space."""
    d = open(path, 'rb').read()
    ln, _ = struct.unpack('<II', d[12:20])
    g = json.loads(d[20:20 + ln])
    nodes = g['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    W = {}
    for i in range(len(nodes)):
        chain, cur = [], i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        M = np.eye(4)
        for c in reversed(chain):
            n = nodes[c]
            t = np.array(n.get('translation', [0, 0, 0]), dtype=float)
            R = q2R(*n.get('rotation', [0, 0, 0, 1]))
            Mm = np.eye(4)
            Mm[:3, :3] = R
            Mm[:3, 3] = t
            M = M @ Mm
        W[nodes[i].get('name')] = M
    return W


def mat3_to_blender(R):
    return Matrix(((R[0, 0], R[0, 1], R[0, 2]),
                   (R[1, 0], R[1, 1], R[1, 2]),
                   (R[2, 0], R[2, 1], R[2, 2])))


def main():
    bpy.ops.wm.read_factory_settings(use_empty=True)
    bpy.ops.import_scene.gltf(filepath=GLB)
    arm = next(o for o in bpy.data.objects if o.type == 'ARMATURE')
    print(f'PROBE: armature {arm.name}, {len(arm.data.bones)} bones, '
          f'matrix_world rot:\n{arm.matrix_world.to_3x3()}')
    for n in ('J_Head', 'J_Hips', 'J_Foot_L', 'J_Wrist_R'):
        b = arm.data.bones[n]
        print(f'  {n}: head_local={[round(v, 3) for v in b.head_local]} '
              f'tail_local={[round(v, 3) for v in b.tail_local]}')

    # --- 1. determine K: Blender bone space vs glTF node space
    gw = glb_node_worlds(GLB)
    Ks = []
    for n in ('J_Hips', 'J_Head', 'J_Shoulder_L', 'J_Elbow_L', 'J_Knee_R',
              'J_Foot_L', 'J_Wrist_R', 'J_Spine2', 'J_Neck', 'J_Leg_L'):
        b = arm.data.bones[n]
        Rb = np.array(b.matrix_local.to_3x3())
        Rg = gw[n][:3, :3]
        K = Rb @ Rg.T
        Ks.append(K)
        det = np.linalg.det(K)
        orth = np.abs(K @ K.T - np.eye(3)).max()
        print(f'  K[{n}]: det={det:.4f} orth_err={orth:.2e}\n{K.round(3)}')
    K0 = Ks[0]
    spread = max(np.abs(K - K0).max() for K in Ks)
    print(f'PROBE: K spread across bones: {spread:.2e} (must be ~0)')
    # is K identity or +90deg-about-X?
    Cx = np.array([[1, 0, 0], [0, 0, -1], [0, 1, 0]], dtype=float)  # glTF->Blender
    print(f'  |K - I| = {np.abs(K0 - np.eye(3)).max():.2e}, '
          f'|K - Cx| = {np.abs(K0 - Cx).max():.2e}')
    K = K0

    # --- 2. apply the chop contact pose from the precomputed pose JSON.
    # The pose JSON stores BONE-LOCAL quantities (pose_q = R_rest^-1 @ R_target,
    # pose_loc = R_rest^-1 @ t_offset, both in glTF/parent-relative terms).
    # Bone-local quantities are INVARIANT under the importer's global K
    # rotation (K cancels in every parent-relative product), so they apply
    # DIRECTLY in Blender — no K conjugation. (K only matters for world-space
    # conversions: camera + the FK validation below.) The K-spread check in
    # step 1 is what licenses this: if the importer had rebuilt bone axes
    # per-bone (roll adjustments), K would not be uniform and a per-bone
    # correction would be needed instead.
    pose = json.load(open(f'{WORK}/poses/04-chop.json'))
    idx = pose['frames'].index(FRAME)
    pb = arm.pose.bones
    for b in pb:
        b.rotation_mode = 'QUATERNION'
    n_applied = 0
    for name, tr in pose['bones'].items():
        if name not in pb:
            print(f'  pose bone {name} MISSING in armature')
            continue
        q = tr['q'][idx]
        loc = tr['loc'][idx]
        p = pb[name]
        p.rotation_quaternion = Quaternion((q[0], q[1], q[2], q[3]))
        p.location = Vector((loc[0], loc[1], loc[2]))
        n_applied += 1
    print(f'PROBE: applied pose to {n_applied} bones at clip frame {FRAME}')
    bpy.context.view_layer.update()

    # --- 3. validate vs independent Python FK (same frame)
    rig = Rig26()
    frames, named, dummy, meta = load_clip(CLIPS + CLIP + '.json', rig)
    W = {}

    def get(n):
        if n in W:
            return W[n]
        par = rig.parent.get(n)
        pp, pr = get(par) if par else (np.zeros(3), np.eye(3))
        b = named.get(n)
        lt = rig.rest_t[n] + (b[0][FRAME] if b else 0.0)
        lr = quat_mat(b[1][FRAME]) if b else rig.rest_r[n]
        W[n] = (pp + pr @ lt, pr @ lr)
        return W[n]

    def to_blender(p_cm):
        return np.array([p_cm[0], p_cm[2], -p_cm[1]]) * 0.01

    print('PROBE validation (Blender posed world pos vs Python FK):')
    worst = 0.0
    for n in ('J_Hips', 'J_Head', 'J_Shoulder_R', 'J_Elbow_R', 'J_Wrist_R',
              'J_Wrist_L', 'J_Foot_L', 'J_Foot_R', 'J_Knee_L', 'J_Toe_R'):
        exp = to_blender(get(n)[0])
        got = np.array(arm.matrix_world @ pb[n].head)
        err = float(np.linalg.norm(exp - got)) * 100  # cm
        worst = max(worst, err)
        print(f'  {n:12s} expected {np.round(exp, 3)} got {np.round(got, 3)} '
              f'err {err:.2f} cm')
    print(f'PROBE: worst joint error {worst:.2f} cm')

    # --- 4. renders (rest + posed)
    sc = bpy.context.scene
    sc.render.engine = 'BLENDER_WORKBENCH'
    sc.display.shading.light = 'STUDIO'
    sc.display.shading.color_type = 'TEXTURE'
    sc.render.resolution_x = 960
    sc.render.resolution_y = 540
    sc.render.image_settings.file_format = 'PNG'
    sc.world = bpy.data.worlds.new('w')
    sc.world.color = (0.10, 0.10, 0.12)
    bpy.ops.mesh.primitive_plane_add(size=30, location=(0, 0, 0))
    plane = bpy.context.active_object
    plane.name = 'Mat'
    mat = bpy.data.materials.new('Mat')
    mat.diffuse_color = (0.16, 0.18, 0.22, 1.0)
    plane.data.materials.append(mat)
    cam_data = bpy.data.cameras.new('cam')
    cam_data.lens = 35
    cam = bpy.data.objects.new('cam', cam_data)
    sc.collection.objects.link(cam)
    sc.camera = cam
    # character faces -Y at rest; camera 3/4 front
    root = np.array(arm.matrix_world @ pb['J_Root'].head)
    target = Vector((root[0], root[1], 1.0))
    cam.location = Vector((root[0] + 2.0, root[1] - 3.8, 1.6))
    cam.rotation_euler = (target - cam.location).to_track_quat('-Z', 'Y').to_euler()
    sc.render.filepath = f'{WORK}/probe_chop_f45.png'
    bpy.ops.render.render(write_still=True)
    print(f'PROBE: rendered {WORK}/probe_chop_f45.png')
    # rest frame: clear pose
    for b in pb:
        b.rotation_quaternion = Quaternion((1, 0, 0, 0))
        b.location = Vector((0, 0, 0))
    bpy.context.view_layer.update()
    sc.render.filepath = f'{WORK}/probe_rest.png'
    bpy.ops.render.render(write_still=True)
    print(f'PROBE: rendered {WORK}/probe_rest.png')


main()
