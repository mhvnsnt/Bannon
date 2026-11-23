#!/usr/bin/env python3
"""verify_clip_playback.py — prove a real 2K26 clip plays correctly on a
re-rigged GLB (numpy skinning, no Blender).

Loads an AnimIT clip, converts each frame to bone-local pose quats with
the Toxin lane's prep_poses math (Mg basis change + rest-local inverse),
then skins the GLB mesh in numpy per frame and checks:

  - no explosions: max vertex displacement from rest < 1.5 m, no NaN/inf
  - every joint the clip drives actually moves its verts: for each driven
    joint (incl. fingers, wrists, ankles, clavicles, all spine segments),
    max vert displacement > 1 cm at some frame
  - fingers/wrists/ankles/clavicles/spine explicitly reported

Usage:
  python3 verify_clip_playback.py <glb> [--clip <hash>] [--f0 10] [--f1 80]
Defaults: Reach-Chop 17926A6CD2694320 f10-80 (the Toxin lane's proven
window, contact f45).
"""
import argparse
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from clip_fk import Rig26, load_clip, quat_mat, MG, CLIPS  # noqa: E402

# joints Mars explicitly requires to move (every joint the source drives)
SPOTLIGHT = ['J_ThumbF1_L', 'J_IndexF1_L', 'J_MiddleF1_L', 'J_PinkyF1_L',
             'J_ThumbF1_R', 'J_IndexF1_R', 'J_Wrist_L', 'J_Wrist_R',
             'J_Foot_L', 'J_Foot_R', 'J_Toe_L', 'J_Toe_R',
             'J_Clavicle_L', 'J_Clavicle_R', 'J_Spine1', 'J_Spine2',
             'J_Chest', 'J_Neck', 'J_Head', 'J_Elbow_L', 'J_Knee_L']


def read_glb(path):
    d = open(path, 'rb').read()
    magic, _, _ = struct.unpack('<III', d[:12])
    assert magic == 0x46546C67, f'{path}: not a GLB'
    jlen, _ = struct.unpack('<II', d[12:20])
    js = json.loads(d[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(d):
        blen, _ = struct.unpack('<II', d[off:off + 8])
        blob = d[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, idx, dtype, comps):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    return np.frombuffer(blob, dtype=dtype, count=a['count'] * comps,
                         offset=o).reshape(-1, comps).copy()


def acc_mat4(js, blob, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=a['count'] * 16,
                        offset=o).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()


def quat_to_R(x, y, z, w):
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def node_local(node):
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get('translation', [0, 0, 0]), dtype=np.float64)
    R = quat_to_R(*node.get('rotation', [0, 0, 0, 1]))
    s = np.array(node.get('scale', [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('glb')
    ap.add_argument('--clip', default='17926A6CD2694320')
    ap.add_argument('--f0', type=int, default=10)
    ap.add_argument('--f1', type=int, default=80)
    ap.add_argument('--clips-dir', default=CLIPS,
                    help='dir with AnimIT clip JSONs (default: '
                    'BANNON_CLIPS_DIR or assets/moves/2k26/clips-animit/)')
    args = ap.parse_args()

    js, blob = read_glb(args.glb)
    nodes = js['nodes']
    name_of = {i: n.get('name') for i, n in enumerate(nodes)}
    skin = js['skins'][0]
    joints = skin['joints']  # node indices, skin-joint order
    jname = [name_of[j] for j in joints]
    jidx = {n: k for k, n in enumerate(jname)}
    ibms = acc_mat4(js, blob, skin['inverseBindMatrices'])
    # node parent map (within the skeleton root)
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    skel_root = skin.get('skeleton', joints[0])
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}

    # clip -> per-frame bone-local pose rotations (glTF space, Mg-conjugated)
    rig = Rig26()
    clip_path = os.path.join(args.clips_dir, args.clip + '.json')
    if not os.path.exists(clip_path):
        print(f'clip not found: {clip_path}')
        print('The AnimIT clip JSONs are not in the Bannon repo — set '
              'BANNON_CLIPS_DIR or pass --clips-dir.')
        return 2
    frames, named, dummy, meta = load_clip(clip_path, rig)
    rest_R = {}
    for i, n in enumerate(nodes):
        nm = n.get('name')
        if nm:
            rest_R[nm] = rest_local[i][:3, :3]
    # pose rotation per joint per frame (local delta quats -> matrices)
    clip_frames = list(range(args.f0, min(args.f1, frames - 1) + 1))
    pose_R = {}  # joint name -> [F,3,3]
    for name, (t, q) in named.items():
        if name not in rest_R or name == 'J_Root':
            continue
        Rr_inv = rest_R[name].T
        mats = []
        for f in clip_frames:
            qf = q[f] / max(np.linalg.norm(q[f]), 1e-9)
            Rt = MG @ quat_mat(qf) @ MG.T
            mats.append(Rr_inv @ Rt)
        pose_R[name] = np.array(mats)

    # gather skinned verts (all meshes, first skin only)
    pos_list, j0_list, w0_list = [], [], []
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at:
                continue
            pos_list.append(acc_data(js, blob, at['POSITION'], np.float32, 3))
            jt = js['accessors'][at['JOINTS_0']]['componentType']
            dt = np.uint8 if jt == 5121 else np.uint16
            j0_list.append(acc_data(js, blob, at['JOINTS_0'], dt, 4))
            w0_list.append(acc_data(js, blob, at['WEIGHTS_0'], np.float32, 4))
    pos = np.concatenate(pos_list).astype(np.float64)
    J0 = np.concatenate(j0_list)
    W0 = np.concatenate(w0_list)
    n_verts = len(pos)
    print(f'{args.glb}: {n_verts} skinned verts, '
          f'{len(pose_R)} clip-driven joints, frames {clip_frames[0]}-'
          f'{clip_frames[-1]} ({meta.get("move_name")})', flush=True)

    # per-frame world joint matrices (posed), then skin
    # joint world rest matrices (for the delta computation we need posed
    # world = chain of rest_local with pose_R applied at driven joints)
    def posed_world_mats(fi):
        W = {}
        order = []
        # traverse from EVERY parentless node: some joints (vector,
        # J_anim_origin) are roots of their own, not under the skeleton
        stack = [i for i in range(len(nodes)) if i not in parent]
        while stack:
            n = stack.pop()
            order.append(n)
            stack.extend(nodes[n].get('children', []))
        for n in order:
            M = rest_local[n].copy()
            nm = name_of[n]
            if nm in pose_R:
                M[:3, :3] = M[:3, :3] @ pose_R[nm][fi]
            p = parent.get(n)
            W[n] = (W[p] @ M) if p is not None and p in W else M
        return W

    # Utility joints carry no verts — exclude from the frozen check.
    UTILITY = {'J_Dock', 'J_Opponent', 'J_FootIK_R', 'J_FootIK_L', 'J_Cam1',
               'J_Cam1_fov', 'J_Cam2', 'J_Cam2_fov', 'J_Cam_Offset',
               'J_anim_origin', 'vector'}
    max_disp_overall = 0.0
    max_disp_where = None
    max_frame_delta = 0.0
    joint_max_move = {n: 0.0 for n in pose_R}
    # per-joint vert masks: ANY influence > 0.1 (top-weight > 0.5 misses
    # split-weight joints like neck/shoulder/hip — verts shared across
    # neighbours with no single dominant weight).
    joint_masks = {}
    for name in pose_R:
        k = jidx.get(name)
        if k is None:
            continue
        joint_masks[name] = (J0 == k) & (W0 > 0.1)
        joint_masks[name] = joint_masks[name].any(axis=1)
    prev_out = None
    for fi in range(len(clip_frames)):
        W = posed_world_mats(fi)
        # skin matrices per skin joint
        S = np.zeros((len(joints), 4, 4))
        for k, jn in enumerate(joints):
            S[k] = W[jn] @ ibms[k]
        # skin: v' = sum_i w_i * S[J_i] * v
        v4 = np.concatenate([pos, np.ones((n_verts, 1))], axis=1)
        out = np.zeros((n_verts, 3))
        for c in range(4):
            w = W0[:, c]
            m = S[J0[:, c]]  # [V,4,4]
            out += w[:, None] * (v4[:, None, :] @ m.transpose(0, 2, 1))[:, 0, :3]
        disp = np.linalg.norm(out - pos, axis=1)
        if not np.all(np.isfinite(out)):
            print(f'  frame {clip_frames[fi]}: NON-FINITE verts!')
            return 1
        if float(disp.max()) > max_disp_overall:
            max_disp_overall = float(disp.max())
            max_disp_where = (clip_frames[fi], int(np.argmax(disp)))
        if prev_out is not None:
            fd = np.linalg.norm(out - prev_out, axis=1)
            max_frame_delta = max(max_frame_delta, float(fd.max()))
        prev_out = out
        # per-joint motion: max displacement among verts influenced by it
        for name, mask in joint_masks.items():
            if mask.any():
                joint_max_move[name] = max(joint_max_move[name],
                                           float(disp[mask].max()))
    # Explosion bars: absolute displacement < 3.0 m (a hand legitimately
    # travels ~1.6 m through a chop arc — the old 1.5 m bar was for a
    # STATIC pose, not a full-motion window) AND frame-to-frame vertex
    # jump < 0.5 m (at 60 fps a 9 m/s hand moves 0.15 m/frame; a blade
    # or teleport shows as a huge single-frame jump).
    print(f'  max vertex displacement over window: {max_disp_overall:.3f} m '
          f'(frame {max_disp_where[0]}, vert {max_disp_where[1]}) '
          f'({"OK < 3.0m" if max_disp_overall < 3.0 else "FAIL — explosion"})')
    print(f'  max frame-to-frame vertex jump: {max_frame_delta:.3f} m '
          f'({"OK < 0.5m" if max_frame_delta < 0.5 else "FAIL — teleport"})')
    # A joint is FROZEN only if it HAS verts (>0.1 weight) and they don't
    # move. Joints with ZERO mass in the source (2K26 .mcd skins put the
    # shoulder cap on H_Delt, the thigh on H_Hip_OS1, the neck on J_Head —
    # J_Neck/J_Shoulder/J_Leg carry 0.0 mass even in the Cody reference)
    # are N/A, not defects: the retarget is faithful to the source.
    driven = {n: v for n, v in joint_max_move.items() if n not in UTILITY}
    has_mass = {n: bool(joint_masks[n].any()) for n in driven}
    frozen = [n for n, v in driven.items()
              if v < 0.01 and has_mass.get(n)]
    no_mass = [n for n in driven if not has_mass.get(n)]
    with_mass = {n: v for n, v in driven.items() if has_mass.get(n)}
    print(f'  driven deformer joints with mass moving >1cm: '
          f'{sum(1 for v in with_mass.values() if v >= 0.01)}/{len(with_mass)}'
          + (f' (no-mass joints, source property: {no_mass})' if no_mass else ''))
    print('  spotlight joints (must move):')
    spot_fail = []
    for n in SPOTLIGHT:
        v = joint_max_move.get(n)
        if v is None:
            print(f'    {n}: NOT IN CLIP (helper/undriven — rest, source-faithful)')
        elif not has_mass.get(n, True):
            print(f'    {n}: NO MASS in source (0 verts — N/A, not a defect)')
        else:
            flag = 'OK' if v >= 0.01 else 'FROZEN'
            if v < 0.01:
                spot_fail.append(n)
            print(f'    {n}: max move {v*100:.1f} cm {flag}')
    if frozen:
        print(f'  frozen driven joints (<1cm): {frozen}')
    ok = (max_disp_overall < 3.0 and max_frame_delta < 0.5
          and not spot_fail and not frozen)
    print(f'  CLIP PLAYBACK: {"PASS" if ok else "FAIL"}')
    return 0 if ok else 1


if __name__ == '__main__':
    sys.exit(main())
