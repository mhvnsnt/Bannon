#!/usr/bin/env python3
"""Name-based universal-rig retarget for RIGGED 2K sources.

Locomotive-perfected lane (Mars, 2026-11-21): move a rigged 2K GLB (mod
skeleton, real skin weights) onto 2K26's universal 175-joint rig.

Why not transfer_rig.py universal mode? That mode is for STATIC models:
it copies the skeleton verbatim and transfers weights by NEAREST SURFACE
from the reference. Locomotive's GLBs already carry REAL skin weights
from the mods — nearest-surface would throw them away. This tool keeps
the real weights and remaps them by JOINT NAME onto the universal rig:

- src joint name in core175 -> that core joint (identity).
- src H_*/FA_* helper with no core counterpart -> nearest mapped
  ANCESTOR in the src hierarchy (parent-redistribution, PR #264's
  principle). Verified sane: H_Delt_*_OS01 -> J_Shoulder_*,
  H_Pec_* -> J_Chest, FA_Pierce* -> J_Head.
- src m* joints (2K19 .pac bones JBOY could not name) -> nearest
  in-core DEFORMER joint by weighted-vert-centroid position. Parent
  redistribution is WRONG for these (m000_0103's parent is J_Tongue2
  but its 7,562 verts are head/hair -> J_Head). Only used on upright
  sources (the .pac/JBOY path is upright; the .mdl path is inverted
  so m* remap never runs there — .mdl files have no m* joints anyway).
- 'vector' (static bone) -> stripped (mass is 0.0 on all 7 Locomotive
  GLBs; the strip is a safety, per the arcade lane's finding that
  stray 'vector' weights stretch into blades).

Skeleton + IBMs come VERBATIM from the reference (the ZYX-FIXED Cody
GLB from PR #264 — head 1.776 m, feet 0.099 m; the pre-fix reference
is upside-down and must NOT be used). Mesh data (POSITION / NORMAL /
TEXCOORD_0 / indices / materials / textures) is byte-identical to the
source. Weights are merged to top-4 per vertex (JOINTS_0/WEIGHTS_0
only); dropped remainder is redistributed proportionally across the
kept joints, rows renormalized to sum 1.0.

Usage:
  python3 retarget_named.py <ref_fixed_cody.glb> <src.glb> <out.glb>
      [--core core175.json] [--map-out out.glb.map.json]

Writes the retargeted GLB + a .map.json with the joint mapping,
redistribution stats, and truncation report.
"""
import json, struct, sys, os
import numpy as np

# In-core deformer joints allowed as position-remap targets for m* joints.
# Excludes utility (Root/Dock/Cam/Opponent/FootIK/anim_origin), RBF drivers,
# finger/toe tip stubs, and interior joints (tongue/teeth/eyes) — head skin
# must follow J_Head, not J_Tongue2.
DEFORMER_ALLOW = {
    'J_Hips', 'J_Spine1', 'J_Spine2', 'J_Chest', 'J_Neck', 'J_Head', 'J_Jaw',
    'J_Clavicle_L', 'J_Clavicle_R', 'J_Shoulder_L', 'J_Shoulder_R',
    'J_Elbow_L', 'J_Elbow_R', 'J_Wrist_L', 'J_Wrist_R',
    'J_Leg_L', 'J_Leg_R', 'J_Knee_L', 'J_Knee_R', 'J_Foot_L', 'J_Foot_R',
    'J_Toe_L', 'J_Toe_R',
}
for _f in ('Index', 'Middle', 'Ring', 'Pinky'):
    for _s in ('L', 'R'):
        for _i in ('0', '1', '2', '3'):
            DEFORMER_ALLOW.add(f'J_{_f}F{_i}_{_s}')

# KoC2 semantic joint map (koc2-celeb lane, 2026-11-22). KoC2 GLBs carry
# 55 joints named j<N>_<body> (e.g. j1_pelvis, j26_hip_R, j39_head) plus
# face_s2..s17 (zero mass, morph-driven). The generic branches cannot
# handle these: no name is in core175, none matches the m* position
# pattern, and the ancestor walk finds no core ancestor — so WITHOUT
# this map every KoC2 joint strips and the output is unskinned.
# Finger numbering verified by joint world positions on Hashimoto
# (2026-11-22): R1 sits back toward the wrist at max +Z (thumb),
# R2..R5 fan +Z -> -Z (index -> pinky). Hand (palm) -> J_Wrist_*;
# KoC2 has no J_Spine2/J_Clavicle equivalents (zero mass there -> N/A
# in clip playback, not a defect). Face bones -> J_Head.
KOC2_MAP = {
    'j1_pelvis': 'J_Hips',
    'j2_spine': 'J_Spine1',
    'j11_chest': 'J_Chest',
    'j12_neck': 'J_Neck',
    'j39_head': 'J_Head',
    'j26_hip_R': 'J_Leg_R', 'j27_knee_R': 'J_Knee_R',
    'j28_ankle_R': 'J_Foot_R', 'j29_foot_R': 'J_Toe_R',
    'j13_hip_L': 'J_Leg_L', 'j14_knee_L': 'J_Knee_L',
    'j15_ankle_L': 'J_Foot_L', 'j16_foot_L': 'J_Toe_L',
    'j7_shoulder_R': 'J_Shoulder_R', 'j8_elbow_R': 'J_Elbow_R',
    'j9_wrist_R': 'J_Wrist_R', 'j10_hand_R': 'J_Wrist_R',
    'j3_shoulder_L': 'J_Shoulder_L', 'j4_elbow_L': 'J_Elbow_L',
    'j5_wrist_L': 'J_Wrist_L', 'j6_hand_L': 'J_Wrist_L',
    'j30_finger_R1': 'J_ThumbF1_R',
    'j31_finger_R2a': 'J_IndexF1_R', 'j32_finger_R2b': 'J_IndexF2_R',
    'j33_finger_R3a': 'J_MiddleF1_R', 'j34_finger_R3b': 'J_MiddleF2_R',
    'j35_finger_R4a': 'J_RingF1_R', 'j36_finger_R4b': 'J_RingF2_R',
    'j37_finger_R5a': 'J_PinkyF1_R', 'finger_R5b': 'J_PinkyF2_R',
    'j17_finger_L1': 'J_ThumbF1_L',
    'j18_finger_L2a': 'J_IndexF1_L', 'j19_finger_L2b': 'J_IndexF2_L',
    'j20_finger_L3a': 'J_MiddleF1_L', 'j21_finger_L3b': 'J_MiddleF2_L',
    'j22_finger_L4a': 'J_RingF1_L', 'j23_finger_L4b': 'J_RingF2_L',
    'j24_finger_L5a': 'J_PinkyF1_L', 'finger_L5b': 'J_PinkyF2_L',
}
for _s in ('L', 'R'):
    for _i in ('1', '2', '3'):
        DEFORMER_ALLOW.add(f'J_ThumbF{_i}_{_s}')


def load_glb(path):
    data = open(path, 'rb').read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f'{path}: not a GLB'
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    boff = 20 + clen
    blen, btype = struct.unpack('<II', data[boff:boff+8])
    assert btype == 0x004E4942, f'{path}: no BIN chunk'
    return j, data[boff+8:boff+8+blen]


def write_glb(j, bin_data, path):
    jb = json.dumps(j, separators=(',', ':')).encode('utf-8')
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    bin_pad = (4 - len(bin_data) % 4) % 4
    bin_data = bytes(bin_data) + b'\x00' * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bin_data)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(bin_data), 0x004E4942))
        f.write(bin_data)


def acc_array(j, bin_data, idx):
    a = j['accessors'][idx]
    bv = j['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    n = a['count']
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    dt = {5126: np.float32, 5123: np.uint16, 5125: np.uint32,
          5121: np.uint8}[a['componentType']]
    return np.frombuffer(bin_data, dtype=dt, count=n*ncomp,
                         offset=off).reshape(n, ncomp).copy()


def quat_to_mat(q):
    x, y, z, w = q
    return np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
        [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])


def joint_world_positions(j):
    """Rest world position of every node (FK through node hierarchy)."""
    nodes = j['nodes']
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    world = {}

    def compute(i, Mpar):
        n = nodes[i]
        t = np.array(n.get('translation', [0, 0, 0]), dtype=float)
        q = np.array(n.get('rotation', [0, 0, 0, 1]), dtype=float)
        sc = np.array(n.get('scale', [1, 1, 1]), dtype=float)
        Lm = np.eye(4)
        Lm[:3, :3] = quat_to_mat(q) * sc
        Lm[:3, 3] = t
        M = Mpar @ Lm
        world[i] = M
        for c in n.get('children', []):
            compute(c, M)

    for r in [i for i in range(len(nodes)) if i not in parent]:
        compute(r, np.eye(4))
    return world


def main():
    argv = sys.argv[1:]
    if len(argv) < 3:
        print(__doc__)
        sys.exit(2)
    ref_path, src_path, out_path = argv[:3]
    core_path = None
    map_out = out_path + '.map.json'
    i = 3
    while i < len(argv):
        if argv[i] == '--core':
            core_path = argv[i+1]; i += 2
        elif argv[i] == '--map-out':
            map_out = argv[i+1]; i += 2
        else:
            i += 1
    if core_path is None:
        core_path = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                 '..', 'core175.json')
        if not os.path.exists(core_path):
            core_path = '/home/hatch/workspace/bannon-sting-rig/core175.json'
    core175 = json.load(open(core_path))
    core_set = set(core175)
    assert len(core175) == 175, f'core175 has {len(core175)} joints, want 175'

    rj, rbin = load_glb(ref_path)
    sj, sbin = load_glb(src_path)
    assert len(rj.get('skins', [])) == 1, 'ref must have exactly 1 skin'
    assert len(sj.get('skins', [])) == 1, 'src must have exactly 1 skin'
    assert not sj.get('animations'), 'src has animations; not handled'
    rskin = rj['skins'][0]
    sskin = sj['skins'][0]
    ref_names = [rj['nodes'][k].get('name', '?') for k in rskin['joints']]
    assert set(ref_names) == core_set, (
        f'ref joints != core175: ref-only={sorted(set(ref_names)-core_set)[:5]} '
        f'core-only={sorted(core_set-set(ref_names))[:5]}')
    assert len(ref_names) == 175
    src_names = [sj['nodes'][k].get('name', '?') for k in sskin['joints']]

    # --- sanity: reference must be UPRIGHT (the ZYX fix). ---
    rworld = joint_world_positions(rj)
    rjoint_node = {name: rskin['joints'][ref_names.index(name)]
                   for name in ('J_Head', 'J_Foot_L')}
    head_y = float(rworld[rjoint_node['J_Head']][1, 3])
    foot_y = float(rworld[rjoint_node['J_Foot_L']][1, 3])
    assert head_y > 1.5 and foot_y < 0.3, (
        f'reference skeleton is NOT upright: head y={head_y:.3f}, '
        f'foot y={foot_y:.3f} — use the ZYX-FIXED reference (PR #264), '
        f'not the pre-fix one')
    print(f'reference upright: head y={head_y:.3f} foot y={foot_y:.3f}')

    # --- src skeleton info: parents + world positions + weight centroids ---
    snodes = sj['nodes']
    sparent = {}
    for ni, n in enumerate(snodes):
        for c in n.get('children', []):
            sparent[c] = ni
    sworld = joint_world_positions(sj)
    # FRAME CHECK (critical): distance-based steps (m* position remap,
    # stray repair) compare MESH positions against JOINT positions, so
    # they are only valid when the source skeleton and mesh share a
    # frame. In .mdl GLBs the skeleton is UPSIDE-DOWN (J_Head y=0.40)
    # while the mesh is UPRIGHT — the IBMs compensate at rest, but
    # joint-vs-vert distances are garbage there (the first stray-repair
    # attempt "repaired" ~10% of .mdl mass to wrong joints). In .pac
    # GLBs both are upright. Gate ALL distance steps on this.
    src_upright = False
    _hy = None
    _head_name = None
    for _hn in ('J_Head', 'j39_head'):
        if _hn in src_names:
            _head_name = _hn
            _hy = float(sworld[sskin['joints'][src_names.index(_hn)]][1, 3])
            src_upright = _hy > 1.5
            break
    if _hy is not None:
        print(f'source frame: {_head_name} y={_hy:.3f} -> '
              f'{"upright (distance steps ON)" if src_upright else "INVERTED (distance steps OFF)"}')
    else:
        print('source frame: no head joint found -> frame unknown '
              '(distance steps OFF)')
    # per-src-joint weighted vert centroid (for m* position remap)
    cents = {}
    masses = {}
    for m in sj['meshes']:
        for p in m['primitives']:
            if 'JOINTS_0' not in p['attributes']:
                continue
            pos = acc_array(sj, sbin, p['attributes']['POSITION']).astype(np.float64)
            sets = [(acc_array(sj, sbin, p['attributes']['JOINTS_0']),
                     acc_array(sj, sbin, p['attributes']['WEIGHTS_0']).astype(np.float64))]
            if 'JOINTS_1' in p['attributes']:
                sets.append((acc_array(sj, sbin, p['attributes']['JOINTS_1']),
                             acc_array(sj, sbin, p['attributes']['WEIGHTS_1']).astype(np.float64)))
            for Jm, Wm in sets:
                for k in range(Jm.shape[1]):
                    jk = Jm[:, k]; wk = Wm[:, k]
                    for ji in np.unique(jk):
                        msk = jk == ji
                        wsum = float(wk[msk].sum())
                        if wsum <= 0:
                            continue
                        wpos = (pos[msk] * wk[msk, None]).sum(axis=0)
                        if ji in cents:
                            cents[ji] += wpos; masses[ji] += wsum
                        else:
                            cents[ji] = wpos; masses[ji] = wsum
    # in-core deformer rest positions in the SRC frame (for m* remap)
    deformer_pos = {}
    for name in DEFORMER_ALLOW:
        if name in src_names:
            ji = src_names.index(name)
            ni = sskin['joints'][ji]
            deformer_pos[name] = sworld[ni][:3, 3]

    # --- build the joint map: src joint index -> core joint name (or None) ---
    jmap = {}          # src joint idx -> core name
    jmap_kind = {}     # src joint idx -> identity | ancestor | position | strip | koc2
    is_koc2 = 'j39_head' in src_names
    for ji, name in enumerate(src_names):
        if name in core_set:
            jmap[ji] = name
            jmap_kind[ji] = 'identity'
        elif is_koc2 and name in KOC2_MAP:
            jmap[ji] = KOC2_MAP[name]
            jmap_kind[ji] = 'koc2'
        elif is_koc2 and name.startswith('face_'):
            jmap[ji] = 'J_Head'
            jmap_kind[ji] = 'koc2-face'
        elif name == 'vector':
            jmap[ji] = None
            jmap_kind[ji] = 'strip'
        elif name.startswith('m') and len(name) > 1 and name[1].isdigit():
            # .pac unnamed bone: nearest in-core deformer to the
            # weighted-vert centroid. ONLY valid on upright sources
            # (see FRAME CHECK above); on inverted sources fall through
            # to the ancestor walk below.
            if src_upright and ji in cents and masses[ji] > 0 and deformer_pos:
                cen = cents[ji] / masses[ji]
                best, bestd = None, 1e9
                for dn, dp in deformer_pos.items():
                    d = float(np.linalg.norm(cen - dp))
                    if d < bestd:
                        best, bestd = dn, d
                jmap[ji] = best
                jmap_kind[ji] = f'position:{bestd:.3f}m'
            elif not src_upright:
                cur = sskin['joints'][ji]
                target = None
                while cur in sparent:
                    cur = sparent[cur]
                    pname = snodes[cur].get('name', '?')
                    if pname in core_set:
                        target = pname
                        break
                jmap[ji] = target
                jmap_kind[ji] = 'ancestor-inverted' if target else 'strip:no-ancestor'
            else:
                jmap[ji] = None
                jmap_kind[ji] = 'strip:no-mass'
        else:
            # helper/attachment: nearest mapped ancestor.
            cur = sskin['joints'][ji]
            target = None
            while cur in sparent:
                cur = sparent[cur]
                pname = snodes[cur].get('name', '?')
                if pname in core_set:
                    target = pname
                    break
            jmap[ji] = target
            jmap_kind[ji] = 'ancestor' if target else 'strip:no-ancestor'

    n_identity = sum(1 for k in jmap_kind.values() if k == 'identity')
    n_ancestor = sum(1 for k in jmap_kind.values() if k.startswith('ancestor'))
    n_position = sum(1 for k in jmap_kind.values() if k.startswith('position'))
    n_strip = sum(1 for k in jmap_kind.values() if k.startswith('strip'))
    n_koc2 = sum(1 for k in jmap_kind.values() if k.startswith('koc2'))
    strip_mass = sum(masses.get(ji, 0.0) for ji in jmap if jmap[ji] is None)
    total_mass = sum(masses.values())
    print(f'joint map: {n_identity} identity, {n_ancestor} ancestor, '
          f'{n_position} position, {n_strip} strip, {n_koc2} koc2; '
          f'stripped mass {strip_mass:.1f} / {total_mass:.0f} '
          f'({100*strip_mass/max(total_mass,1):.2f}%)')

    # core index lookup (ref skin order)
    core_index = {name: k for k, name in enumerate(ref_names)}

    # --- stray-weight repair (JBOY .pac damage) ---
    # The 2K19 .pac path mis-assigns some weights: e.g. in Prince Albert
    # 2K18 the RIGHT thumb's verts (x=-0.84) are weighted to J_ThumbF3_L
    # (x=+0.79, 1.6 m away), chest gear verts to J_ThumbF3_R (1.0 m),
    # and in Bernard left-arm verts to J_Tongue2 (up to 0.9 m). Verified
    # identical in source and output — source damage, not a retarget
    # error. A weight is stray only when it is EGREGIOUS: the vertex is
    # >500 mm from its assigned joint while a deformer joint sits
    # <150 mm away and >5x closer. Legitimate long spans (shin verts on
    # J_Knee at ~450 mm, belly on J_Spine2 at ~300 mm, long hair on
    # J_Head at ~400 mm) all fail the 500 mm floor and are untouched.
    # Stray weights are reassigned to the nearest deformer BY VERTEX
    # (per-vertex, not per-joint — J_ThumbF2_L's patch spans both hands).
    # FRAME-GATED: only runs when the source skeleton is upright (see
    # FRAME CHECK above) — on inverted .mdl sources the joint-vs-vert
    # distances are meaningless and the repair would corrupt clean
    # weights. Applied to every file; clean files report 0 repairs.
    deformer_names = sorted(deformer_pos.keys())
    deformer_arr = np.array([deformer_pos[n] for n in deformer_names]) \
        if deformer_names else np.zeros((0, 3))
    # src-frame rest position of every mapped core joint
    mapped_pos = {}
    for name in set(jmap.values()):
        if name is None:
            continue
        if name in src_names:
            mapped_pos[name] = sworld[sskin['joints'][src_names.index(name)]][:3, 3]
    repair_count = 0
    repair_mass = 0.0
    repair_from = {}

    # --- remap weights per primitive (merge JOINTS_0/1 -> top-4) ---
    trunc_verts = 0
    trunc_mass = 0.0
    total_verts = 0
    zero_rows = 0
    new_joint_data = {}   # (mesh idx, prim idx) -> (J0 uint16 array, W0 float32 array)
    for mi, m in enumerate(sj['meshes']):
        for pi, p in enumerate(m['primitives']):
            if 'JOINTS_0' not in p['attributes']:
                continue
            nv = sj['accessors'][p['attributes']['POSITION']]['count']
            total_verts += nv
            pos = acc_array(sj, sbin, p['attributes']['POSITION']).astype(np.float64)
            J0 = acc_array(sj, sbin, p['attributes']['JOINTS_0'])
            W0 = acc_array(sj, sbin, p['attributes']['WEIGHTS_0']).astype(np.float64)
            pairs = [(J0, W0)]
            if 'JOINTS_1' in p['attributes']:
                pairs.append((acc_array(sj, sbin, p['attributes']['JOINTS_1']),
                              acc_array(sj, sbin, p['attributes']['WEIGHTS_1']).astype(np.float64)))
            outJ = np.zeros((nv, 4), dtype=np.uint16)
            outW = np.zeros((nv, 4), dtype=np.float32)
            for v in range(nv):
                acc = {}
                for Jm, Wm in pairs:
                    for k in range(Jm.shape[1]):
                        w = float(Wm[v, k])
                        if w <= 0:
                            continue
                        tgt = jmap.get(int(Jm[v, k]))
                        if tgt is None:
                            continue
                        # stray-weight repair (upright sources only)
                        mp = mapped_pos.get(tgt)
                        if src_upright and mp is not None and len(deformer_names) > 0:
                            d_assigned = float(np.linalg.norm(pos[v] - mp))
                            if d_assigned > 0.500:
                                dd = np.linalg.norm(deformer_arr - pos[v], axis=1)
                                ni = int(np.argmin(dd))
                                d_near = float(dd[ni])
                                if d_near < 0.150 and d_assigned > 5 * d_near:
                                    repair_from[tgt] = repair_from.get(tgt, 0) + 1
                                    repair_count += 1
                                    repair_mass += w
                                    tgt = deformer_names[ni]
                        acc[tgt] = acc.get(tgt, 0.0) + w
                if not acc:
                    zero_rows += 1
                    continue
                items = sorted(acc.items(), key=lambda kv: -kv[1])
                if len(items) > 4:
                    trunc_verts += 1
                    dropped = sum(w for _, w in items[4:])
                    trunc_mass += dropped
                    items = items[:4]
                    s = sum(w for _, w in items)
                    items = [(n, w + dropped * (w / s)) for n, w in items]
                s = sum(w for _, w in items)
                for k, (n, w) in enumerate(items):
                    outJ[v, k] = core_index[n]
                    outW[v, k] = w / s
            new_joint_data[(mi, pi)] = (outJ, outW)
    print(f'weights: {total_verts} verts, {trunc_verts} truncated to top-4 '
          f'({trunc_mass:.1f} mass redistributed), {zero_rows} zero rows')
    print(f'stray repair: {repair_count} weights repaired '
          f'({repair_mass:.1f} mass), from: {repair_from}')

    # --- rebuild the GLB ---
    # buffer: copy src bufferViews (except replaced JOINTS/WEIGHTS + old IBM),
    # then ref IBMs, then new joint/weight arrays.
    replaced_acc = set()
    for m in sj['meshes']:
        for p in m['primitives']:
            for attr in ('JOINTS_0', 'WEIGHTS_0', 'JOINTS_1', 'WEIGHTS_1'):
                if attr in p['attributes']:
                    replaced_acc.add(p['attributes'][attr])
    replaced_acc.add(sskin['inverseBindMatrices'])
    skip_bv = set()
    for ai in replaced_acc:
        skip_bv.add(sj['accessors'][ai]['bufferView'])

    new_buf = bytearray()
    bv_map = {}   # old bv idx -> new bv idx
    new_bvs = []

    def add_bytes(raw, target=None):
        off = len(new_buf)
        pad = (4 - len(raw) % 4) % 4
        new_buf.extend(raw)
        new_buf.extend(b'\x00' * pad)
        bv = {'buffer': 0, 'byteOffset': off, 'byteLength': len(raw)}
        if target is not None:
            bv['target'] = target
        new_bvs.append(bv)
        return len(new_bvs) - 1

    def bv_bytes(bvi):
        bv = sj['bufferViews'][bvi]
        off = bv.get('byteOffset', 0)
        return sbin[off:off+bv['byteLength']]

    for bvi in range(len(sj['bufferViews'])):
        if bvi in skip_bv:
            continue
        bv_map[bvi] = add_bytes(bv_bytes(bvi),
                                sj['bufferViews'][bvi].get('target'))

    # ref IBMs (MAT4 float32, 175) — copy raw bytes from the ref buffer.
    ribm_acc = rj['accessors'][rskin['inverseBindMatrices']]
    ribm_bv = rj['bufferViews'][ribm_acc['bufferView']]
    roff = ribm_bv.get('byteOffset', 0) + ribm_acc.get('byteOffset', 0)
    ibm_raw = rbin[roff:roff + 175*64]
    assert len(ibm_raw) == 175*64
    ibm_bv = add_bytes(ibm_raw)

    # new joint/weight arrays per primitive
    new_acc = {}   # (mi, pi, 'J'|'W') -> new accessor idx
    new_accs = []
    for (mi, pi), (outJ, outW) in sorted(new_joint_data.items()):
        jbv = add_bytes(outJ.astype('<u2').tobytes(), 34963)
        wbv = add_bytes(outW.astype('<f4').tobytes(), 34963)
        new_accs.append({'bufferView': jbv, 'componentType': 5123,
                         'count': int(outJ.shape[0]), 'type': 'VEC4',
                         'max': [int(v) for v in outJ.max(axis=0)],
                         'min': [int(v) for v in outJ.min(axis=0)]})
        new_acc[(mi, pi, 'J')] = len(new_accs) - 1
        new_accs.append({'bufferView': wbv, 'componentType': 5126,
                         'count': int(outW.shape[0]), 'type': 'VEC4',
                         'max': [float(v) for v in outW.max(axis=0)],
                         'min': [float(v) for v in outW.min(axis=0)]})
        new_acc[(mi, pi, 'W')] = len(new_accs) - 1
    ibm_acc_idx = len(new_accs)
    new_accs.append({'bufferView': ibm_bv, 'componentType': 5126,
                     'count': 175, 'type': 'MAT4'})

    # accessors: copy src accessors except replaced ones (remap bufferViews),
    # then append the new ones.
    out_accessors = []
    acc_map = {}
    for ai, a in enumerate(sj['accessors']):
        if ai in replaced_acc:
            continue
        na = dict(a)
        na['bufferView'] = bv_map[a['bufferView']]
        acc_map[ai] = len(out_accessors)
        out_accessors.append(na)
    base_new = len(out_accessors)
    for na in new_accs:
        out_accessors.append(na)
    for k in new_acc:
        new_acc[k] += base_new
    ibm_acc_idx += base_new

    # nodes: [root] + [ref joints in ref order] + [src mesh nodes]
    ref_joint_nodes = rskin['joints']
    node_map = {}   # ref node idx -> out node idx
    out_nodes = []
    # root node: IDENTITY transform, named after the source scene.
    # (BUG 2026-11-22: copying src node 0 assumed it is the armature
    # root. In KoC2 GLBs node 0 is joint j29_foot_R with translation
    # +0.513 m Y, which became the parent transform of the whole Cody
    # skeleton — J*IBM = T(0,0.513,0) for 174/175 joints, V7 failed on
    # all 7 KoC2 files. 2K sources have an identity node 0, so this is
    # behavior-preserving for them.)
    out_nodes.append({'name': sj['scenes'][0].get('name', 'Scene')})
    for k, rni in enumerate(ref_joint_nodes):
        rn = dict(rj['nodes'][rni])
        node_map[rni] = len(out_nodes)
        out_nodes.append(rn)
    # fix children indices inside joint nodes
    for k, rni in enumerate(ref_joint_nodes):
        rn = out_nodes[1 + k]
        if 'children' in rn:
            rn['children'] = [node_map[c] for c in rn['children']
                              if c in node_map]
    # src mesh nodes (MESH nodes only — container/armature nodes must NOT
    # be copied: their 'children' are SOURCE indices, which in the
    # output point at Cody joints or the root and corrupt the hierarchy.
    # KoC2 node 56 ('shinya-hashimoto_arm', children [55,54]) hijacked
    # output joints 54/55 and broke J_RingF*_L J*IBM (err 1.449);
    # chris_bey node 296 (children [..., 0, 273]) made a 0<->198 cycle
    # that left J_Root unreachable and crashed V6/V7 + clip playback.)
    sjoint_set = set(sskin['joints'])
    mesh_node_map = {}
    for ni, n in enumerate(sj['nodes']):
        if ni == 0 or ni in sjoint_set or 'mesh' not in n:
            continue
        mn = dict(n)
        mn.pop('children', None)
        mn['skin'] = 0
        mesh_node_map[ni] = len(out_nodes)
        out_nodes.append(mn)
    # root children: skeleton root + mesh nodes
    ref_skel = rskin['skeleton']
    out_nodes[0]['children'] = [node_map[ref_skel]] + \
        [mesh_node_map[ni] for ni in sorted(mesh_node_map)]

    # meshes: copy src, replace joint/weight accessors
    out_meshes = []
    for mi, m in enumerate(sj['meshes']):
        nm = {'name': m.get('name', f'mesh_{mi}'), 'primitives': []}
        for pi, p in enumerate(m['primitives']):
            np_ = dict(p)
            attrs = dict(p['attributes'])
            for attr, old_ai in list(attrs.items()):
                if attr in ('JOINTS_0', 'WEIGHTS_0', 'JOINTS_1', 'WEIGHTS_1'):
                    continue
                attrs[attr] = acc_map[old_ai]
            if (mi, pi) in new_joint_data:
                attrs['JOINTS_0'] = new_acc[(mi, pi, 'J')]
                attrs['WEIGHTS_0'] = new_acc[(mi, pi, 'W')]
            attrs.pop('JOINTS_1', None)
            attrs.pop('WEIGHTS_1', None)
            np_['attributes'] = attrs
            if 'indices' in np_:
                np_['indices'] = acc_map[np_['indices']]
            # morph targets: remap every target accessor through acc_map.
            # (BUG 2026-11-21: the shallow dict(p) copy left target indices
            # unmapped — after the replaced JOINTS/WEIGHTS accessors were
            # removed, target N pointed at source accessor N+4, so the last
            # targets of each morph prim pointed into a different mesh's
            # accessors; Blender died importing the .pac attires with
            # "index 1735 is out of bounds for axis 0 with size 1735".)
            if 'targets' in np_:
                np_['targets'] = [
                    {k: acc_map[v] for k, v in t.items()}
                    for t in np_['targets']
                ]
            nm['primitives'].append(np_)
        out_meshes.append(nm)

    # images: copy, remap bufferViews
    out_images = []
    for img in sj.get('images', []):
        ni = dict(img)
        if 'bufferView' in ni:
            ni['bufferView'] = bv_map[ni['bufferView']]
        out_images.append(ni)

    out = {
        'asset': {'version': '2.0',
                  'generator': 'retarget_named (Bannon locomotive-perfected)'},
        'scene': 0,
        'scenes': [{'nodes': [0], 'name': sj['scenes'][0].get('name', 'Scene')}],
        'nodes': out_nodes,
        'meshes': out_meshes,
        'skins': [{'inverseBindMatrices': ibm_acc_idx,
                   'joints': [1 + k for k in range(175)],
                   'skeleton': node_map[ref_skel]}],
        'accessors': out_accessors,
        'bufferViews': new_bvs,
        'buffers': [{'byteLength': len(new_buf)}],
    }
    for key in ('materials', 'textures', 'samplers'):
        if key in sj:
            out[key] = sj[key]
    # animations are NOT copied: source clips target the mod skeleton (node
    # indices + sampler accessors would both be wrong on the universal rig).
    # The engine drives this rig with its own clip system instead.
    if sj.get('animations'):
        print(f"WARNING: dropping {len(sj['animations'])} source animation(s) "
              f"(mod-skeleton clips do not map onto the universal rig)")
    if out_images:
        out['images'] = out_images
    if sj.get('extensionsUsed'):
        out['extensionsUsed'] = sj['extensionsUsed']
    if sj.get('extensionsRequired'):
        out['extensionsRequired'] = sj['extensionsRequired']

    write_glb(out, bytes(new_buf), out_path)
    print(f'wrote {out_path} ({os.path.getsize(out_path)} bytes)')

    # --- map report ---
    report = {
        'method': 'named-universal-retarget',
        'reference': os.path.basename(ref_path),
        'reference_upright': {'head_y': head_y, 'foot_y': foot_y},
        'source': os.path.basename(src_path),
        'source_joints': len(src_names),
        'core_joints': 175,
        'joint_map': {'identity': n_identity, 'ancestor': n_ancestor,
                      'position': n_position, 'strip': n_strip,
                      'koc2': n_koc2},
        'stripped_mass': strip_mass,
        'total_mass': total_mass,
        'truncated_verts': trunc_verts,
        'truncated_mass': trunc_mass,
        'total_verts': total_verts,
        'zero_rows': zero_rows,
        'stray_repair': {'weights_repaired': repair_count,
                         'mass_repaired': round(repair_mass, 1),
                         'from_joints': repair_from},
        'remapped_joints': [
            {'src': src_names[ji], 'mass': round(masses.get(ji, 0.0), 1),
             'target': jmap[ji], 'kind': jmap_kind[ji]}
            for ji in range(len(src_names)) if jmap_kind[ji] != 'identity'
        ],
    }
    json.dump(report, open(map_out, 'w'), indent=1)
    print(f'wrote {map_out}')


if __name__ == '__main__':
    main()
