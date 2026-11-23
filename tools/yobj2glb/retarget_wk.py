#!/usr/bin/env python3
"""Name-based universal-rig retarget for WK1/WK2 (PS2 YOBJ) sources.

WK1/WK2 extraction lane (2026-11-22): move a rigged WK GLB (3ds Max
Biped skeleton, real YOBJ skin weights) onto 2K26's universal
175-joint rig. Adapted from the locomotive-perfected lane's
retarget_named.py (Mars, 2026-11-21) following the KoC2 lane's
semantic-map pattern (KOC2_MAP): WK Bip names map through WK_MAP
(built from wk_bip_to_j.json, 59 pairs, verified by the retarget
proof at 0.040 deg / 0.0000 m).

WK-specific rules:
- Bip names -> J_ names via WK_MAP (J_Chest <- Bip Spine1; J_Spine2
  has no WK counterpart and takes zero mass — same as KoC2, not a
  defect). Fingers: Finger0=thumb, 1=index, 2=middle, 3=ring,
  4=pinky; 2K26 thumb has no F0.
- Helpers (Bip *_s / *_s_N, UpperArm_ helpers), face bones (hoho /
  ago / lips / eyes / mayu) and object bones (body / sports-shorts /
  Plane11) -> nearest MAPPED ancestor (the ancestor walk consults
  WK_MAP, not just core175, because WK ancestors are Bip names).
- 'null' (WK root bone) is stripped like 'vector' (A10).
- Frame check uses 'Bip Head' (WK has no J_Head). Stray repair uses
  deformer positions resolved through WK_MAP.

Skeleton + IBMs come VERBATIM from the reference (the ZYX-FIXED Cody
GLB from PR #264). Mesh data is byte-identical to the source. Weights
are merged to top-4 per vertex, dropped remainder redistributed,
rows renormalized. Per-body fit is runtime (CHAR_TARGET_HEIGHT +
BANNON_SCALE_2K) — the mesh is NOT bent to a normalized body.

Usage:
  python3 retarget_wk.py <fixed-cody.glb> <wk-src.glb> <out.glb>
      [--core core175.json] [--map-out out.glb.map.json]
      [--rigid-fingers]

  --rigid-fingers: map all WK finger weights to J_Wrist_L/R instead
  of the individual F0-F3 joints. The WK hand sits ~0.12 m from
  Cody's finger pivots (shorter arms + lower shoulders), so
  per-finger weights splay the fingers into spikes under pose; the
  fingers move rigidly with the wrist instead (no finger curl in
  clips, but clean hands). PS2-era fingers are small (~0.1 m); the
  tradeoff is worth it if the renders confirm clean hands.

Writes the retargeted GLB + a .map.json with the joint mapping,
redistribution stats, and truncation report.
"""
import json, struct, sys, os
import numpy as np

# WK semantic joint map (Bip -> J_), reverse of wk_bip_to_j.json.
WK_MAP = {
    'Bip': 'J_Hips',
    'Bip Spine': 'J_Spine1',
    'Bip Spine1': 'J_Chest',
    'Bip Neck': 'J_Neck',
    'Bip Head': 'J_Head',
    'Bip L Thigh': 'J_Leg_L', 'Bip R Thigh': 'J_Leg_R',
    'Bip L Calf': 'J_Knee_L', 'Bip R Calf': 'J_Knee_R',
    'Bip L Foot': 'J_Foot_L', 'Bip R Foot': 'J_Foot_R',
    'Bip L Toe0': 'J_Toe_L', 'Bip R Toe0': 'J_Toe_R',
    'Bip L Clavicle': 'J_Clavicle_L', 'Bip R Clavicle': 'J_Clavicle_R',
    'Bip L UpperArm': 'J_Shoulder_L', 'Bip R UpperArm': 'J_Shoulder_R',
    'Bip L Forearm': 'J_Elbow_L', 'Bip R Forearm': 'J_Elbow_R',
    'Bip L Hand': 'J_Wrist_L', 'Bip R Hand': 'J_Wrist_R',
    'Bip L Finger0': 'J_ThumbF1_L', 'Bip R Finger0': 'J_ThumbF1_R',
    'Bip L Finger01': 'J_ThumbF2_L', 'Bip R Finger01': 'J_ThumbF2_R',
    'Bip L Finger02': 'J_ThumbF3_L', 'Bip R Finger02': 'J_ThumbF3_R',
    'Bip L Finger1': 'J_IndexF0_L', 'Bip R Finger1': 'J_IndexF0_R',
    'Bip L Finger11': 'J_IndexF1_L', 'Bip R Finger11': 'J_IndexF1_R',
    'Bip L Finger12': 'J_IndexF2_L', 'Bip R Finger12': 'J_IndexF2_R',
    'Bip L Finger1Nu': 'J_IndexF3_L', 'Bip R Finger1Nu': 'J_IndexF3_R',
    'Bip L Finger2': 'J_MiddleF0_L', 'Bip R Finger2': 'J_MiddleF0_R',
    'Bip L Finger21': 'J_MiddleF1_L', 'Bip R Finger21': 'J_MiddleF1_R',
    'Bip L Finger22': 'J_MiddleF2_L', 'Bip R Finger22': 'J_MiddleF2_R',
    'Bip L Finger2Nu': 'J_MiddleF3_L', 'Bip R Finger2Nu': 'J_MiddleF3_R',
    'Bip L Finger3': 'J_RingF0_L', 'Bip R Finger3': 'J_RingF0_R',
    'Bip L Finger31': 'J_RingF1_L', 'Bip R Finger31': 'J_RingF1_R',
    'Bip L Finger32': 'J_RingF2_L', 'Bip R Finger32': 'J_RingF2_R',
    'Bip L Finger3Nu': 'J_RingF3_L', 'Bip R Finger3Nu': 'J_RingF3_R',
    'Bip L Finger4': 'J_PinkyF0_L', 'Bip R Finger4': 'J_PinkyF0_R',
    'Bip L Finger41': 'J_PinkyF1_L', 'Bip R Finger41': 'J_PinkyF1_R',
    'Bip L Finger42': 'J_PinkyF2_L', 'Bip R Finger42': 'J_PinkyF2_R',
    'Bip L Finger4Nu': 'J_PinkyF3_L', 'Bip R Finger4Nu': 'J_PinkyF3_R',
}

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
    rigid_fingers = False
    i = 3
    while i < len(argv):
        if argv[i] == '--core':
            core_path = argv[i+1]; i += 2
        elif argv[i] == '--map-out':
            map_out = argv[i+1]; i += 2
        elif argv[i] == '--rigid-fingers':
            rigid_fingers = True; i += 1
        else:
            i += 1
    if rigid_fingers:
        # Finger weights go to the wrist: override the Finger entries
        # in the working map (WK_MAP itself is untouched).
        for _k in list(WK_MAP):
            if 'Finger' in _k:
                _side = 'L' if ' L ' in _k else 'R'
                WK_MAP[_k] = f'J_Wrist_{_side}'
        print('rigid-fingers: WK finger weights -> J_Wrist_L/R')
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
    # WK sources carry Bip names, not J_ names — the head bone for the
    # frame check is 'Bip Head' there (and 'J_Head' would NameError the
    # print below if left unassigned).
    is_wk = 'Bip Head' in src_names
    _head_name = 'Bip Head' if is_wk else 'J_Head'
    src_upright = False
    _hy = float('nan')
    if _head_name in src_names:
        _hy = float(sworld[sskin['joints'][src_names.index(_head_name)]][1, 3])
        src_upright = _hy > 1.5
    print(f'source frame: {_head_name} y={_hy:.3f} -> '
          f'{"upright (distance steps ON)" if src_upright else "INVERTED (distance steps OFF)"}')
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
    # in-core deformer rest positions in the SRC frame (for m* remap +
    # stray repair). WK sources carry Bip names, so resolve each
    # deformer through the reverse WK_MAP (J_ -> Bip) first.
    wk_rev = {v: k for k, v in WK_MAP.items()}
    deformer_pos = {}
    for name in DEFORMER_ALLOW:
        src_name = name
        if src_name not in src_names and name in wk_rev:
            src_name = wk_rev[name]
        if src_name in src_names:
            ji = src_names.index(src_name)
            ni = sskin['joints'][ji]
            deformer_pos[name] = sworld[ni][:3, 3]

    # --- build the joint map: src joint index -> core joint name (or None) ---
    jmap = {}          # src joint idx -> core name
    jmap_kind = {}     # src joint idx -> identity | wk | ancestor | position | strip

    def nearest_mapped_ancestor(ji):
        """Walk up the src hierarchy for the nearest ancestor with a
        core mapping — via identity (core name) or WK_MAP (Bip name)."""
        cur = sskin['joints'][ji]
        while cur in sparent:
            cur = sparent[cur]
            pname = snodes[cur].get('name', '?')
            if pname in core_set:
                return pname
            if is_wk and pname in WK_MAP:
                return WK_MAP[pname]
        return None

    for ji, name in enumerate(src_names):
        if name in core_set:
            jmap[ji] = name
            jmap_kind[ji] = 'identity'
        elif is_wk and name in WK_MAP:
            jmap[ji] = WK_MAP[name]
            jmap_kind[ji] = 'wk'
        elif name in ('vector', 'null'):
            # 'null' is the WK root bone (bone 0) — stripped like
            # 'vector' (A10: zero weight on the static root).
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
                target = nearest_mapped_ancestor(ji)
                jmap[ji] = target
                jmap_kind[ji] = 'ancestor-inverted' if target else 'strip:no-ancestor'
            else:
                jmap[ji] = None
                jmap_kind[ji] = 'strip:no-mass'
        else:
            # helper/attachment: nearest mapped ancestor (WK-aware).
            target = nearest_mapped_ancestor(ji)
            jmap[ji] = target
            jmap_kind[ji] = 'ancestor' if target else 'strip:no-ancestor'

    n_identity = sum(1 for k in jmap_kind.values() if k == 'identity')
    n_wk = sum(1 for k in jmap_kind.values() if k == 'wk')
    n_ancestor = sum(1 for k in jmap_kind.values() if k.startswith('ancestor'))
    n_position = sum(1 for k in jmap_kind.values() if k.startswith('position'))
    n_strip = sum(1 for k in jmap_kind.values() if k.startswith('strip'))
    strip_mass = sum(masses.get(ji, 0.0) for ji in jmap if jmap[ji] is None)
    total_mass = sum(masses.values())
    print(f'joint map: {n_identity} identity, {n_wk} wk, '
          f'{n_ancestor} ancestor, {n_position} position, {n_strip} strip; '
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
    # root node: copy src node 0 (name/children rebuilt below)
    src_root = dict(sj['nodes'][0])
    src_root.pop('children', None)
    out_nodes.append(src_root)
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
    # src mesh nodes (non-joint nodes except root)
    sjoint_set = set(sskin['joints'])
    mesh_node_map = {}
    for ni, n in enumerate(sj['nodes']):
        if ni == 0 or ni in sjoint_set:
            continue
        mn = dict(n)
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
                  'generator': 'retarget_wk (Bannon WK1/WK2 lane, from locomotive retarget_named)'},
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
        'joint_map': {'identity': n_identity, 'wk': n_wk,
                      'ancestor': n_ancestor,
                      'position': n_position, 'strip': n_strip},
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
