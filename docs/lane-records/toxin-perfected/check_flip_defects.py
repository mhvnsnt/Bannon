#!/usr/bin/env python3
"""check_flip_defects.py — check a GLB for the flip_2k26.py bug symptoms
+ the two Viper source defects (parent task 2026-11-21 ~23:30 EST).

The flip bug: flip_2k26.py's endswith-only L/R test missed 46 mid-name
bones (*_L_stub, H_*_L_* helpers), leaving the leg ones on the WRONG
side (J_Toe_L_stub 0.457 m from its foot instead of 0.253 m) — verts
weighted to them swing into 0.8 m spikes in clip poses. This lane's
re-rig does NOT use flip_2k26.py (universal transfer from the PR #264
fixed Cody), but the DONOR might carry the bug — so measure the
symptoms directly on the donor + the outputs:

1. Stub/helper side check: every *_L_stub, *_R_stub, H_*_L_*, H_*_R_*
   joint's FK world X must be on its own side (L = +X, R = -X).
   Toe stubs must be near their toe joint (<= 0.30 m).
2. Ring-finger check (the old substring bug): J_RingF1_L must be at
   +X near J_Wrist_L, not at -0.755.
3. Hand-verts-on-thigh (Viper defect 1): verts within 0.15 m of a hand
   joint (J_Hand_L/R, finger joints) carrying weight on J_Thigh_* /
   J_Leg_* / J_Knee_*.
4. Fingertips-fused-to-thigh (Viper defect 2, mesh-level): edges in the
   hand region longer than 0.15 m, and any face spanning hand->thigh
   (a vertex near a hand joint sharing a face with a vertex near a
   thigh joint).

Usage: python3 check_flip_defects.py <glb> [label]
Exit 0 = clean, 1 = defects found.
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942
_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


def quat_to_R(x, y, z, w):
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def trs_matrix(node):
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
    src = sys.argv[1]
    label = sys.argv[2] if len(sys.argv) > 2 else src
    raw = open(src, 'rb').read()
    magic, ver, length = struct.unpack('<III', raw[:12])
    assert magic == GLB_MAGIC
    jlen, jtype = struct.unpack('<II', raw[12:20])
    js = json.loads(bytes(raw[20:20 + jlen]))
    off = 20 + jlen
    blen, btype = struct.unpack('<II', raw[off:off + 8])
    bin_off = off + 8
    blob = bytes(raw[bin_off:bin_off + blen])
    nodes = js['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    W = {}
    for i in range(len(nodes)):
        chain = []
        cur = i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        M = np.eye(4)
        for c in reversed(chain):
            M = M @ trs_matrix(nodes[c])
        W[i] = M
    name_to_node = {n.get('name'): i for i, n in enumerate(nodes)}
    joint_pos = {nm: W[ni][:3, 3] for nm, ni in name_to_node.items()}
    defects = 0

    def side(nm):
        if nm.endswith('_L') or '_L_' in nm:
            return 'L'
        if nm.endswith('_R') or '_R_' in nm:
            return 'R'
        return None

    print(f'== {label} ==')
    # 1. stub/helper side check
    wrong_side = []
    for nm, p in joint_pos.items():
        s = side(nm)
        if s is None or ('stub' not in nm and not nm.startswith('H_')):
            continue
        if s == 'L' and p[0] < -0.01:
            wrong_side.append((nm, p))
        elif s == 'R' and p[0] > 0.01:
            wrong_side.append((nm, p))
    n_mid = sum(1 for nm in joint_pos if ('stub' in nm or nm.startswith('H_')) and side(nm))
    print(f'  mid-name sided joints checked: {n_mid}, wrong side: {len(wrong_side)}')
    for nm, p in wrong_side[:10]:
        print(f'    WRONG SIDE {nm}: ({p[0]:+.3f},{p[1]:+.3f},{p[2]:+.3f})')
        defects += 1
    # toe stub distances
    for toe, stub in (('J_Toe_L', 'J_Toe_L_stub'), ('J_Toe_R', 'J_Toe_R_stub')):
        if toe in joint_pos and stub in joint_pos:
            d = np.linalg.norm(joint_pos[stub] - joint_pos[toe])
            flag = ' <-- BUG (expect ~0.25)' if d > 0.30 else ''
            print(f'  {stub} to {toe}: {d:.3f} m{flag}')
            if d > 0.30:
                defects += 1
    # 2. ring finger check
    for nm in ('J_RingF1_L', 'J_RingF1_R', 'J_Wrist_L', 'J_Wrist_R'):
        if nm in joint_pos:
            p = joint_pos[nm]
            print(f'  {nm}: ({p[0]:+.3f},{p[1]:+.3f},{p[2]:+.3f})')
    if 'J_RingF1_L' in joint_pos and 'J_Wrist_L' in joint_pos:
        d = np.linalg.norm(joint_pos['J_RingF1_L'] - joint_pos['J_Wrist_L'])
        print(f'  J_RingF1_L to J_Wrist_L: {d:.3f} m')
        if d > 0.30 or joint_pos['J_RingF1_L'][0] < 0:
            print('    <-- RING FINGER ON WRONG SIDE')
            defects += 1

    def acc_data(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        dt = _COMP_DTYPES[a['componentType']]
        n = a['count'] * _COMP_N[a['type']]
        return np.frombuffer(blob, dtype=dt, count=n, offset=o).reshape(
            -1, _COMP_N[a['type']]).copy()

    joints = js['skins'][0]['joints'] if js.get('skins') else []
    names = [js['nodes'][j].get('name') for j in joints]
    # 2K26 has no J_Thigh — the thigh bone is J_Leg (hips -> leg -> knee)
    thigh_idx = {i for i, nm in enumerate(names)
                 if nm in ('J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R')}
    hand_joints = [nm for nm in joint_pos
                   if nm in ('J_Hand_L', 'J_Hand_R') or 'F1_' in nm
                   or 'F2_' in nm or 'F3_' in nm or 'Thumb' in nm]
    hand_pos = np.stack([joint_pos[nm] for nm in hand_joints]) if hand_joints else None
    thigh_pos = np.stack([joint_pos[nm] for nm in
                          ('J_Leg_L', 'J_Leg_R') if nm in joint_pos])
    # 3+4. per-mesh checks
    bad_hand_thigh = 0
    long_edges = 0
    fused_faces = 0
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            pos = acc_data(at['POSITION']).astype(np.float64)
            if hand_pos is not None and len(hand_pos):
                d_hand = np.linalg.norm(pos[:, None, :] - hand_pos[None, :, :], axis=2).min(1)
                near_hand = d_hand < 0.15
            else:
                near_hand = np.zeros(len(pos), bool)
            if 'JOINTS_0' in at and thigh_idx:
                J = acc_data(at['JOINTS_0']).astype(np.int64)
                Wd = acc_data(at['WEIGHTS_0']).astype(np.float64)
                if js['accessors'][at['WEIGHTS_0']]['componentType'] == 5121:
                    Wd = Wd / 255.0
                on_thigh = np.isin(J, list(thigh_idx)) & (Wd > 0.01)
                bad = near_hand & on_thigh.any(1)
                bad_hand_thigh += int(bad.sum())
            if 'indices' in p:
                idx = acc_data(p['indices']).reshape(-1)
                tris = idx.reshape(-1, 3)
                # long edges in the hand region
                for a, b in ((0, 1), (1, 2), (2, 0)):
                    e = np.linalg.norm(pos[tris[:, a]] - pos[tris[:, b]], axis=1)
                    near = near_hand[tris[:, a]] | near_hand[tris[:, b]]
                    long_edges += int(((e > 0.15) & near).sum())
                # faces spanning hand -> thigh
                d_thigh = np.linalg.norm(pos[:, None, :] - thigh_pos[None, :, :], axis=2).min(1)
                near_thigh = d_thigh < 0.15
                span = ((near_hand[tris].any(1)) & (near_thigh[tris].any(1)))
                fused_faces += int(span.sum())
    print(f'  hand-region verts weighted to thigh/leg/knee: {bad_hand_thigh}')
    if bad_hand_thigh:
        defects += 1
    print(f'  long edges (>0.15 m) in hand region: {long_edges}')
    if long_edges:
        defects += 1
    print(f'  faces spanning hand->thigh: {fused_faces}')
    if fused_faces:
        defects += 1
    print(f'  RESULT: {"CLEAN" if defects == 0 else f"{defects} DEFECT(S)"}')
    sys.exit(0 if defects == 0 else 1)


if __name__ == '__main__':
    main()
