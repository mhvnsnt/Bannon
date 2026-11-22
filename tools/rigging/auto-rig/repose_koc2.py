#!/usr/bin/env python3
"""repose_koc2.py — rest-pose transfer for KoC2 sources (koc2-celeb lane).

PROBLEM (2026-11-22): KoC2 GLBs are T-posed (arms horizontal: shoulder,
elbow, wrist all at y~=1.59) while the 2K26 universal rig rests A-posed
(Cody's wrist is 0.18 m below his shoulder). Retargeting the T-posed mesh
onto the A-posed rig leaves the mesh hand ~0.25 m from Cody's finger
pivots; the idle pose's 64-degree shoulder rotation then swings the
fingertip verts ~0.2 m off their pivots, stretching the fingers into
30 cm ribbons (measured: finger span 0.145 m at bind -> 0.34 m posed;
find_spikes worst 0.117 m, over the 0.10 m do-not-ship line).

FIX: rotate ONLY the two shoulder joints of the SOURCE skeleton so the
mesh wrist lands on Cody's wrist pivot, skin the source mesh with its
own skeleton (shoulder-only rotation = rigid arm swing, zero shear),
recompute the source IBMs, and write a self-consistent A-posed source
GLB. The standard retarget then runs on the A-posed source, where the
lever arms are ~0.03 m instead of ~0.25 m.

The rotation angle is computed per file from the mesh wrist centroid
(verts dominant on j9/j5_wrist) vs Cody's wrist pivot, signed about Z
in the XY plane. Shoulders only — no elbow/wrist/finger change, so the
hands stay rigid with the arms.

Usage:
  python3 repose_koc2.py <cody.glb> <src_koc2.glb> <out.glb>
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from retarget_named import (acc_array, joint_world_positions, load_glb,
                            quat_to_mat, write_glb)


def mat_to_quat_xyzw(R):
    """Rotation matrix -> (x, y, z, w) quat."""
    m = np.asarray(R, dtype=float)
    t = np.trace(m)
    if t > 0:
        s = math.sqrt(t + 1.0) * 2
        w = 0.25 * s
        x = (m[2, 1] - m[1, 2]) / s
        y = (m[0, 2] - m[2, 0]) / s
        z = (m[1, 0] - m[0, 1]) / s
    elif m[0, 0] > m[1, 1] and m[0, 0] > m[2, 2]:
        s = math.sqrt(1.0 + m[0, 0] - m[1, 1] - m[2, 2]) * 2
        w = (m[2, 1] - m[1, 2]) / s
        x = 0.25 * s
        y = (m[0, 1] + m[1, 0]) / s
        z = (m[0, 2] + m[2, 0]) / s
    elif m[1, 1] > m[2, 2]:
        s = math.sqrt(1.0 + m[1, 1] - m[0, 0] - m[2, 2]) * 2
        w = (m[0, 2] - m[2, 0]) / s
        x = (m[0, 1] + m[1, 0]) / s
        y = 0.25 * s
        z = (m[1, 2] + m[2, 1]) / s
    else:
        s = math.sqrt(1.0 + m[2, 2] - m[0, 0] - m[1, 1]) * 2
        w = (m[1, 0] - m[0, 1]) / s
        x = (m[0, 2] + m[2, 0]) / s
        y = (m[1, 2] + m[2, 1]) / s
        z = 0.25 * s
    q = np.array([x, y, z, w], dtype=float)
    return q / np.linalg.norm(q)


def rz(theta):
    c, s = math.cos(theta), math.sin(theta)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]], dtype=float)


def acc_range(j, ai):
    """(byte offset, byte length) of an accessor's data in the blob."""
    a = j['accessors'][ai]
    bv = j['bufferViews'][a['bufferView']]
    es = {5126: 4, 5123: 2, 5121: 1, 5125: 4}[a['componentType']]
    n = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    return off, a['count'] * n * es


def main():
    ref_path, src_path, out_path = sys.argv[1:4]
    rj, _ = load_glb(ref_path)
    sj, sbin = load_glb(src_path)
    assert len(sj.get('skins', [])) == 1
    sskin = sj['skins'][0]
    snames = [sj['nodes'][k].get('name', '?') for k in sskin['joints']]
    assert 'j39_head' in snames, 'not a KoC2 source (no j39_head)'

    rskin = rj['skins'][0]
    rnames = [rj['nodes'][k].get('name', '?') for k in rskin['joints']]
    rworld = joint_world_positions(rj)
    sworld = joint_world_positions(sj)

    def rpos(name):
        return rworld[rskin['joints'][rnames.index(name)]][:3, 3]

    def spos(name):
        return sworld[sskin['joints'][snames.index(name)]][:3, 3]

    # --- shoulder rotation: 3D shortest-arc alignment ---
    # Landmark: the j10_hand joint (it sits AT the anatomical wrist —
    # mesh hand verts start at x≈-0.76, j10 at -0.773). The j9_wrist
    # joint is useless as a landmark: it sits mid-forearm (x=-0.498)
    # because the KoC2 skeleton's elbow/wrist joints are shifted ~0.25 m
    # toward the shoulder vs the mesh anatomy. Target: Cody's wrist
    # pivot. The 3D alignment also closes the 0.12 m Z gap (Cody's
    # forearm angles forward; KoC2's arm is flat in the XY plane) —
    # a Z-only rotation left a 0.165 m residual, the 3D rotation leaves
    # only the radial length mismatch (~0.05 m).
    def align_rot(src_vec, ref_vec):
        a = np.asarray(src_vec, dtype=float)
        b = np.asarray(ref_vec, dtype=float)
        a = a / np.linalg.norm(a)
        b = b / np.linalg.norm(b)
        axis = np.cross(a, b)
        n = np.linalg.norm(axis)
        if n < 1e-9:
            return np.eye(3), 0.0
        axis = axis / n
        ang = math.acos(float(np.clip(np.dot(a, b), -1, 1)))
        K = np.array([[0, -axis[2], axis[1]],
                      [axis[2], 0, -axis[0]],
                      [-axis[1], axis[0], 0]])
        R = np.eye(3) + math.sin(ang) * K + (1 - math.cos(ang)) * (K @ K)
        return R, ang

    world_rots = {}
    for side, sh, hand, csh, cwr in (
            ('R', 'j7_shoulder_R', 'j10_hand_R', 'J_Shoulder_R', 'J_Wrist_R'),
            ('L', 'j3_shoulder_L', 'j6_hand_L', 'J_Shoulder_L', 'J_Wrist_L')):
        src_vec = spos(hand) - spos(sh)
        ref_vec = rpos(cwr) - rpos(csh)
        R, ang = align_rot(src_vec, ref_vec)
        world_rots[side] = R
        print(f'  {side}: src arm len {np.linalg.norm(src_vec):.3f} m, '
              f'ref {np.linalg.norm(ref_vec):.3f} m, '
              f'alignment rotation {math.degrees(ang):.1f} deg')

    # --- new shoulder local rotations (conjugate world-Z by parent) ---
    snodes = sj['nodes']
    sparent = {}
    for ni, n in enumerate(snodes):
        for c in n.get('children', []):
            sparent[c] = ni
    new_nodes = json.loads(json.dumps(snodes))  # deep copy
    for side, sh in (('R', 'j7_shoulder_R'), ('L', 'j3_shoulder_L')):
        ni = sskin['joints'][snames.index(sh)]
        # parent world rotation (3x3, scale ~1)
        pw = np.eye(4)
        cur = ni
        chain = []
        while cur in sparent:
            cur = sparent[cur]
            chain.append(cur)
        for anc in reversed(chain):
            pw = pw @ _local_mat(snodes[anc])
        Rp = pw[:3, :3]
        # orthonormalize (strip the ~1.0 scale)
        U, _, Vt = np.linalg.svd(Rp)
        Rp = U @ Vt
        delta = Rp.T @ world_rots[side] @ Rp
        old_q = np.array(snodes[ni].get('rotation', [0, 0, 0, 1]), dtype=float)
        old_R = quat_to_mat(old_q)
        new_R = delta @ old_R
        new_nodes[ni]['rotation'] = [float(v) for v in mat_to_quat_xyzw(new_R)]
    sj2 = dict(sj)
    sj2['nodes'] = new_nodes
    world2 = joint_world_positions(sj2)

    # --- skin POSITION + NORMAL with source IBMs under the new pose ---
    ibm = acc_array(sj, sbin, sskin['inverseBindMatrices']).astype(np.float64)
    ibm_m = np.array([ibm[k].reshape(4, 4, order='F')
                      for k in range(len(snames))])
    skin_m = np.zeros((len(snames), 4, 4))
    for k, ni in enumerate(sskin['joints']):
        skin_m[k] = world2[ni] @ ibm_m[k]
    # sanity: NON-arm joints must be identity (only shoulders moved)
    arm_sub = set()
    for sh in ('j7_shoulder_R', 'j3_shoulder_L'):
        stack = [sskin['joints'][snames.index(sh)]]
        while stack:
            cur = stack.pop()
            arm_sub.add(cur)
            stack.extend(snodes[cur].get('children', []))
    non_arm = [k for k, ni in enumerate(sskin['joints']) if ni not in arm_sub]
    ident = float(np.abs(skin_m[non_arm] - np.eye(4)).max())
    arm_max = float(np.abs(skin_m[[k for k, ni in enumerate(sskin['joints'])
                                   if ni in arm_sub]] - np.eye(4)).max())
    new_buf = bytearray(sbin)
    replaced = []
    max_disp = 0.0
    for mi, m in enumerate(sj['meshes']):
        for pi, p in enumerate(m['primitives']):
            pos = acc_array(sj, sbin, p['attributes']['POSITION']).astype(np.float64)
            J = acc_array(sj, sbin, p['attributes']['JOINTS_0'])
            W = acc_array(sj, sbin, p['attributes']['WEIGHTS_0']).astype(np.float64)
            v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            skinned = np.zeros_like(pos)
            for k in range(J.shape[1]):
                sv = np.einsum('nij,nj->ni', skin_m[J[:, k]], v4)[:, :3]
                skinned += W[:, k, None] * sv
            max_disp = max(max_disp, float(np.linalg.norm(skinned - pos, axis=1).max()))
            off, ln = acc_range(sj, p['attributes']['POSITION'])
            raw = skinned.astype('<f4').tobytes()
            assert len(raw) == ln
            new_buf[off:off + ln] = raw
            replaced.append((off, ln))
            if 'NORMAL' in p['attributes']:
                nrm = acc_array(sj, sbin, p['attributes']['NORMAL']).astype(np.float64)
                sk_n = np.zeros_like(nrm)
                for k in range(J.shape[1]):
                    R = skin_m[J[:, k]][:, :3, :3]
                    sk_n += W[:, k, None] * np.einsum('nij,nj->ni', R, nrm)
                sk_n /= np.linalg.norm(sk_n, axis=1, keepdims=True).clip(1e-9)
                off, ln = acc_range(sj, p['attributes']['NORMAL'])
                raw = sk_n.astype('<f4').tobytes()
                assert len(raw) == ln
                new_buf[off:off + ln] = raw
                replaced.append((off, ln))
    # --- recompute IBMs from the new rest pose ---
    ibm_new = np.zeros((len(snames), 16), dtype='<f4')
    for k, ni in enumerate(sskin['joints']):
        ibm_new[k] = np.linalg.inv(world2[ni]).reshape(16, order='F')
    off, ln = acc_range(sj, sskin['inverseBindMatrices'])
    raw = ibm_new.tobytes()
    assert len(raw) == ln
    new_buf[off:off + ln] = raw
    replaced.append((off, ln))
    # overlap check on replaced ranges
    replaced.sort()
    for (o1, l1), (o2, l2) in zip(replaced, replaced[1:]):
        assert o1 + l1 <= o2, 'replaced byte ranges overlap!'

    out_j = dict(sj)
    out_j['nodes'] = new_nodes
    out_j['asset'] = dict(sj.get('asset', {}))
    out_j['asset']['generator'] = 'repose_koc2 (Bannon koc2-celeb lane)'
    write_glb(out_j, bytes(new_buf), out_path)
    print(f'wrote {out_path} ({os.path.getsize(out_path)} bytes)')
    print(f'  max vert displacement from re-pose: {max_disp:.3f} m')
    print(f'  max |skin_m - I| non-arm joints: {ident:.2e} '
          f'(arm joints: {arm_max:.2f})')

    # --- report: anatomical hand/fingertip offsets vs Cody pivots ---
    # (measured on the actual skinned mesh, not the rigid estimate)
    oj2, ob2 = load_glb(out_path)
    oworld = joint_world_positions(oj2)
    oskin = oj2['skins'][0]
    onames = [oj2['nodes'][k].get('name', '?') for k in oskin['joints']]
    hand_c = {'R': [], 'L': []}
    fing_c = {'R': [], 'L': []}
    for m in oj2['meshes']:
        for p in m['primitives']:
            if 'JOINTS_0' not in p['attributes']:
                continue
            pos = acc_array(oj2, ob2, p['attributes']['POSITION']).astype(np.float64)
            J = acc_array(oj2, ob2, p['attributes']['JOINTS_0'])
            W = acc_array(oj2, ob2, p['attributes']['WEIGHTS_0']).astype(np.float64)
            dom = J[np.arange(len(pos)), W.argmax(1)]
            for side, hj in (('R', 'j10_hand_R'), ('L', 'j6_hand_L')):
                hand_c[side].append(pos[dom == onames.index(hj)])
            for side in ('R', 'L'):
                fj = [onames.index(n) for n in onames
                      if f'finger_{side}' in n]
                fing_c[side].append(pos[np.isin(dom, fj)])
    print('  reposed mesh landmarks vs Cody pivots:')
    for side, cwr, cf2 in (('R', 'J_Wrist_R', 'J_MiddleF2_R'),
                           ('L', 'J_Wrist_L', 'J_MiddleF2_L')):
        hc = np.vstack(hand_c[side]).mean(axis=0)
        fc = np.vstack(fing_c[side]).mean(axis=0)
        print(f'    {side}: hand centroid -> wrist pivot '
              f'{np.linalg.norm(hc - rpos(cwr)):.3f} m; '
              f'finger centroid -> F2 pivot '
              f'{np.linalg.norm(fc - rpos(cf2)):.3f} m')


def _local_mat(n):
    t = np.array(n.get('translation', [0, 0, 0]), dtype=float)
    q = np.array(n.get('rotation', [0, 0, 0, 1]), dtype=float)
    sc = np.array(n.get('scale', [1, 1, 1]), dtype=float)
    Lm = np.eye(4)
    Lm[:3, :3] = quat_to_mat(q) * sc
    Lm[:3, 3] = t
    return Lm


if __name__ == '__main__':
    main()
