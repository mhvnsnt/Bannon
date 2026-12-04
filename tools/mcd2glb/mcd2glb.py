"""2K26 .mcd -> glTF 2.0 binary (.glb). Combines baseModel + attire .mcd files
into one rigged character GLB.

Conventions (verified against real files):
- Game units are cm, Y-down-ish (head at y~-195, feet at y~0), face toward -Z.
  glTF conversion: pos_gltf = (x, -y, -z) * 0.01  (180deg rotation about X + cm->m)
- Bone local rotation euler (rx,ry,rz) -> glTF euler (rx,-ry,-rz), ZYX order
  (R = Rz*Ry*Rx). The old XYZ reading built the skeleton upside-down
  (head at 0.40m, feet at -2.07m) — bind skinning stayed exact because
  the IBMs used the same wrong convention, but EVERY pose was broken:
  Blender posing, the engine's _aimLocal retarget, and the scale
  brick's bone-span estimate all read the inverted joint positions.
  ZYX proven by FK vs the mesh 2026-11-21 (head 1.78m, wrist 2.3cm).
- Indices: 2K stores triangles wound clockwise (D3D convention; stored normals
  verified outward-pointing, geometric face normals disagree 200/0) — each
  triangle's index order is reversed on export for glTF CCW front faces.
- Skin: trailing block [u16 pal][u16 N][nv*N u16 idx][nv*N u8 weights][nv*4 u8 aux].
  ALL influences are exported, up to 16 per vertex, across JOINTS_0..3 /
  WEIGHTS_0..3 (4 per set, strongest first, so JOINTS_0 holds the top 4).
  2K stores up to 16 influences/vertex (N=8 on body/jacket, 3 on shoes);
  the pre-2026-11-22 converter kept only the top 4 and REDISTRIBUTED the
  dropped weight to the dropped bone's nearest kept ancestor (parent walk)
  — a lossy stand-in that cost body mean 2.3% (max 34%), jacket mean 7.7%.
  Redistribution survives ONLY as the >16 fallback (defensive: the parser
  caps N at 16, so it should never fire). Only sets the mesh actually
  needs are emitted (N<=4 -> JOINTS_0 only). Consumers that read only
  JOINTS_0 (three.js r128, the web engine) get the top 4, which three
  renormalizes at load; full-fidelity consumers (Blender, UE5, the
  universal-rig retarget) get all 16.
- `vector` weight is STRIPPED at conversion (bone-twist lane, 2026-11-22):
  `vector` is a static childless bone at the origin (skin joint 0) that
  the source loads with shoe skin; verts weighted to it stay at rest
  while the foot moves, so boots fold/explode on knee flex. Its weight
  redistributes proportionally to the vertex's other influences;
  vector-only verts take their nearest foot joint. The idle lane's
  strip_vector_weights.py does the same repair on already-converted GLBs.
- Skeletons: an attire .mcd's skeleton is a SUPERSET of the baseModel skeleton
  by bone NAME (verified: 0 base bones missing in any attire; parents match by
  name; rotations identical; positions differ by <=4.6cm on a few bones), but
  the ORDER differs (only the first 29 bones line up) and attire files add
  hair/cloth bones (up to +188). Skin indices are file-local, so the GLB uses
  a UNIFIED skeleton (base bones first, then each file's new bones by name)
  and every mesh's skin indices are remapped through bone names. Without this,
  attire verts bound to bones >= 175 pointed at joints that don't exist.
  JOINTS_* are u16 when the unified skeleton exceeds 256 bones, else u8.
"""
import struct, json, sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mcd import MCD

def euler_xyz_to_quat(rx, ry, rz):
    # R = Rx * Ry * Rz (column-vector). Quaternion via matrix.
    cx, sx = math.cos(rx/2), math.sin(rx/2)
    cy, sy = math.cos(ry/2), math.sin(ry/2)
    cz, sz = math.cos(rz/2), math.sin(rz/2)
    # q = qx * qy * qz
    def mul(a, b):
        ax, ay, az, aw = a; bx, by, bz, bw = b
        return (aw*bx + ax*bw + ay*bz - az*by,
                aw*by - ax*bz + ay*bw + az*bx,
                aw*bz + ax*by - ay*bx + az*bw,
                aw*bw - ax*bx - ay*by - az*bz)
    qx = (sx, 0, 0, cx); qy = (0, sy, 0, cy); qz = (0, 0, sz, cz)
    return mul(mul(qx, qy), qz)

def euler_zyx_to_quat(rx, ry, rz):
    # R = Rz * Ry * Rx (column-vector) — the .mcd BONE rest-Euler order,
    # proven by FK against the mesh (2026-11-21, 2k-skinning lane):
    # ZYX puts the head at 1.78m / wrist within 2.3cm of the wrist mesh,
    # while XYZ puts the head at 0.40m and the feet at -2.07m (the
    # skeleton builds upside-down). NOTE: the .clips animation Eulers
    # use YZX (ROTATION_FRAME.md) — rest Eulers and clip Eulers are
    # different conventions; do not "unify" them.
    cx, sx = math.cos(rx/2), math.sin(rx/2)
    cy, sy = math.cos(ry/2), math.sin(ry/2)
    cz, sz = math.cos(rz/2), math.sin(rz/2)
    def mul(a, b):
        ax, ay, az, aw = a; bx, by, bz, bw = b
        return (aw*bx + ax*bw + ay*bz - az*by,
                aw*by - ax*bz + ay*bw + az*bx,
                aw*bz + ax*by - ay*bx + az*bw,
                aw*bw - ax*bx - ay*by - az*bz)
    qx = (sx, 0, 0, cx); qy = (0, sy, 0, cy); qz = (0, 0, sz, cz)
    return mul(mul(qz, qy), qx)

def mat4_from_trs(t, q):
    x, y, z, w = q
    xx, yy, zz = x*x, y*y, z*z
    xy, xz, yz = x*y, x*z, y*z
    wx, wy, wz = w*x, w*y, w*z
    return [
        [1-2*(yy+zz), 2*(xy-wz), 2*(xz+wy), t[0]],
        [2*(xy+wz), 1-2*(xx+zz), 2*(yz-wx), t[1]],
        [2*(xz-wy), 2*(yz+wx), 1-2*(xx+yy), t[2]],
        [0, 0, 0, 1],
    ]

def mat4_mul(a, b):
    return [[sum(a[i][k]*b[k][j] for k in range(4)) for j in range(4)] for i in range(4)]

def mat4_inv(m):
    # Gauss-Jordan
    n = 4
    a = [row[:] + [1.0 if i == j else 0.0 for j in range(n)] for i, row in enumerate(m)]
    for c in range(n):
        p = max(range(c, n), key=lambda r: abs(a[r][c]))
        if abs(a[p][c]) < 1e-12:
            return [[1,0,0,0],[0,1,0,0],[0,0,1,0],[0,0,0,1]]
        a[c], a[p] = a[p], a[c]
        d = a[c][c]
        a[c] = [v/d for v in a[c]]
        for r in range(n):
            if r != c and a[r][c] != 0:
                f = a[r][c]
                a[r] = [v - f*w for v, w in zip(a[r], a[c])]
    return [row[n:] for row in a]

def convert_pos(p):
    return (p[0]*0.01, -p[1]*0.01, -p[2]*0.01)

def convert_dir(v):
    return (v[0], -v[1], -v[2])

class GLBWriter:
    def __init__(self):
        self.bin = bytearray()
        self.buffer_views = []
        self.accessors = []
    def add_data(self, data, target=None):
        off = len(self.bin)
        self.bin += data
        while len(self.bin) % 4:
            self.bin += b'\x00'
        bv = {'buffer': 0, 'byteOffset': off, 'byteLength': len(data)}
        if target is not None:
            bv['target'] = target
        self.buffer_views.append(bv)
        return len(self.buffer_views) - 1
    def add_accessor(self, bv, comp_type, count, type_, min_=None, max_=None):
        acc = {'bufferView': bv, 'componentType': comp_type, 'count': count, 'type': type_}
        if min_ is not None:
            acc['min'] = min_; acc['max'] = max_
        self.accessors.append(acc)
        return len(self.accessors) - 1

def build_glb(mcds, out_path, name='character', lod0_only=False):
    """mcds: list of MCD objects (first = skeleton source, usually baseModel).
    lod0_only: crowd files carry 6 LOD levels (C0/L0-L4) that overlap in
    space; a near-use GLB keeps LOD0 (C0_*) only. Applied PER FILE and
    only when that file actually has C0_* models, so character files in
    the same call are unaffected."""
    # ---- unified skeleton (see module docstring): base bones first, then each
    # file's extra bones by name; parents resolved by name. First-seen local
    # transform wins for shared bones (base body pose is canonical).
    uni_names = []          # unified bone names in order
    uni_index = {}          # name -> unified index
    uni_bones = []          # {name, pos, rot, parent_name}
    remaps = []             # per-mcd: file-local bone idx -> unified idx
    for mcd in mcds:
        remap = []
        for b in mcd.bones:
            pname = None
            if 0 <= b['parent'] < len(mcd.bones):
                pname = mcd.bones[b['parent']]['name']
            if b['name'] in uni_index:
                remap.append(uni_index[b['name']])
            else:
                uni_index[b['name']] = len(uni_names)
                uni_names.append(b['name'])
                uni_bones.append({'name': b['name'], 'pos': b['pos'],
                                  'rot': b['rot'], 'parent_name': pname})
                remap.append(uni_index[b['name']])
        remaps.append(remap)
    bones = []
    for ub in uni_bones:
        p = ub['parent_name']
        bones.append({'name': ub['name'], 'pos': ub['pos'], 'rot': ub['rot'],
                      'parent': uni_index[p] if p in uni_index else -1})
    nbones = len(bones)
    if len(mcds) > 1 and nbones != len(mcds[0].bones):
        print(f"  unified skeleton: {len(mcds[0].bones)} base + "
              f"{nbones - len(mcds[0].bones)} attire bones = {nbones}")
    w = GLBWriter()
    meshes = []
    mesh_nodes = []
    # ---- skeleton: local transforms + inverse bind matrices ----
    # (boneless files — static arena props — skip the skin entirely)
    local_mats = []
    for b in bones:
        t = (b['pos'][0]*0.01, -b['pos'][1]*0.01, -b['pos'][2]*0.01)
        rx, ry, rz = b['rot']
        # Bone rest Eulers are ZYX order (R = Rz*Ry*Rx), NOT XYZ — the
        # XYZ reading built the skeleton upside-down (head at 0.40m,
        # feet at -2.07m) and broke every pose. The X180 frame flip
        # negates the Y/Z Euler components under either order.
        q = euler_zyx_to_quat(rx, -ry, -rz)
        local_mats.append((t, q, mat4_from_trs(t, q)))
    global_mats = []
    for i, b in enumerate(bones):
        p = b['parent']
        if p is None or p < 0 or p >= nbones:
            global_mats.append(local_mats[i][2])
        else:
            global_mats.append(mat4_mul(global_mats[p], local_mats[i][2]))
    ibm = []
    for g in global_mats:
        inv = mat4_inv(g)
        ibm += [inv[r][c] for c in range(4) for r in range(4)]  # column-major
    ibm_acc = None
    if nbones:
        ibm_data = struct.pack(f'<{len(ibm)}f', *ibm)
        ibm_bv = w.add_data(ibm_data)
        ibm_acc = w.add_accessor(ibm_bv, 5126, nbones, 'MAT4')
    # ---- meshes ----
    # 2K attire files pack VARIANT meshes toggled by flags at runtime; a static
    # GLB shows all of them at once (z-fighting + double hoods). Keep one clean
    # default look per attire:
    #   * S_* models are low-poly shadow/LOD proxies of the M_* part — skip
    #     when the M_* counterpart exists in the same file.
    #   * *_Entrance* = entrance-only variants; *_withBelt = title-holder
    #     variants (same part + belt geometry) — skip, base part is kept.
    #   * M_HoodUp when M_HoodDown exists — hood-up is the alternate state.
    # Skipped variants stay in the source .mcd for a later entrance-attire pass.
    all_parts = []
    seen = {}  # mesh name -> (file idx, position in all_parts); last file wins
    # Per-file model lists (the --lod0 filter applies here, per file).
    file_models = []
    for mcd in mcds:
        mods = mcd.models
        if lod0_only and any(mo['name'].startswith('C0_') for mo in mods):
            mods = [mo for mo in mods if mo['name'].startswith('C0_')]
        file_models.append(mods)
    for mi, mcd in enumerate(mcds):
        names = {mo['name'] for mo in file_models[mi]}
        for mod in file_models[mi]:
            nm = mod['name']
            if nm.startswith('S_') and ('M_' + nm[2:]) in names:
                print(f"  skip proxy {nm} (M_ counterpart present)")
                continue
            if '_Entrance' in nm or nm.endswith('_withBelt'):
                print(f"  skip variant {nm}")
                continue
            if nm == 'M_HoodUp' and 'M_HoodDown' in names:
                print(f"  skip variant {nm} (HoodDown kept)")
                continue
            if nm in seen:
                # Same part in a later file overrides the earlier one.
                # 2K *_Outfit.mcd files carry ONE mesh (M_Outfit) meant to
                # layer over the default attire — pass [base, default,
                # outfit] and the outfit's piece wins. (Without this, an
                # outfit-only conversion renders a bald barefoot mannequin
                # with singlet fragments — proven on PAC's outfit, 2026-11-20.)
                print(f"  override {nm} (file {seen[nm][0]} -> file {mi})")
                all_parts[seen[nm][1]] = (mi, mcd, mod)
                seen[nm] = (mi, seen[nm][1])
            else:
                seen[nm] = (mi, len(all_parts))
                all_parts.append((mi, mcd, mod))
    if not all_parts:
        all_parts = [(mi, mcd, mod) for mi, mcd in enumerate(mcds)
                     for mod in file_models[mi]]
    for (mi, mcd, mod) in all_parts:
        nv = mod['verts']
        if mod.get('lod_error'):
            # The LOD parse dropped this model's indices — it is emitted
            # unindexed, and the gate (A0) will fail the GLB. Warn loudly
            # here so a broken conversion is never mistaken for a good one.
            print(f"  WARNING {mod['name']}: {mod['lod_error']} "
                  f"(emitted unindexed — the gate will fail this GLB)")
        remap = remaps[mi]
        pos = mcd.positions(mod)
        nrm = mcd.normals(mod)
        uvs = mcd.uvs(mod)
        idx = mod.get('indices', [])
        sidx, sw = mcd.skin_data(mod)
        attrs = {}
        # POSITION
        pdata = bytearray()
        mn = [1e9]*3; mx = [-1e9]*3
        for p in pos:
            cp = convert_pos(p)
            pdata += struct.pack('<3f', *cp)
            for k in range(3):
                mn[k] = min(mn[k], cp[k]); mx[k] = max(mx[k], cp[k])
        bv = w.add_data(bytes(pdata), 34962)
        attrs['POSITION'] = w.add_accessor(bv, 5126, nv, 'VEC3', mn, mx)
        # NORMAL
        if nrm:
            ndata = bytearray()
            for v in nrm:
                cv = convert_dir(v)
                ndata += struct.pack('<3f', *cv)
            bv = w.add_data(bytes(ndata), 34962)
            attrs['NORMAL'] = w.add_accessor(bv, 5126, nv, 'VEC3')
        # TEXCOORD_0
        if uvs:
            tdata = bytearray()
            for u, v in uvs:
                tdata += struct.pack('<2f', u, v)
            bv = w.add_data(bytes(tdata), 34962)
            attrs['TEXCOORD_0'] = w.add_accessor(bv, 5126, nv, 'VEC2')
        # COLOR_0 (first COLOR attr, R8_G8_B8_A8 unorm -> float)
        colors = [a for a in mod['attr_list'] if a['semantic'] == 'COLOR']
        if colors:
            # 4th channel is a mask/AO value, NOT alpha (body verts have alpha 2-4
            # yet are opaque). Pure red (255,0,0) is a region mask, not a color
            # (verified: 57 red verts on M_R_ElbowPad render as a stray red triangle).
            a = colors[0]
            cdata = bytearray()
            for i in range(nv):
                r, g, b, al = mcd.d[a['off']+4*i:a['off']+4*i+4]
                if r == 255 and g == 0 and b == 0:
                    r, g, b = 255, 255, 255
                cdata += struct.pack('<3f', r/255.0, g/255.0, b/255.0)
            bv = w.add_data(bytes(cdata), 34962)
            attrs['COLOR_0'] = w.add_accessor(bv, 5126, nv, 'VEC3')
        # JOINTS_0..3 / WEIGHTS_0..3 (ALL influences, up to 16) — only when
        # a skeleton exists. Skin indices are remapped through bone names
        # into the unified skeleton (attire files number shared bones
        # differently).
        # 16-INFLUENCE (2026-11-22): 2K stores up to 16 influences/vertex
        # and the old converter kept only the top 4, REDISTRIBUTING the
        # dropped weight to the dropped bone's nearest KEPT ancestor. That
        # was lossy (body mean 2.3%, jacket mean 7.7%, max 34% moved onto
        # stand-in bones) and it made every downstream repair that read
        # only JOINTS_0 blind to the dropped helper weight — the Brodie
        # Lee pants tears were 135/7,395 triangles flipping from hidden
        # JOINTS_1 weight. Now every influence is emitted (strongest
        # first, 4 per set); redistribution survives only as the >16
        # fallback (the parser caps N at 16, so it should never fire).
        if sidx and sw and nbones:
            src_parents = [b['parent'] for b in mcd.bones]
            # VECTOR STRIP (bone-twist lane, 2026-11-22): `vector` is a
            # STATIC, childless bone at the origin (skin joint 0) that the
            # source loads with shoe skin (Cody's M_Shoes: 76.7% of all
            # shoe weight). Verts weighted to a static bone stay at rest
            # while the foot moves, so boots fold/explode on every knee
            # flex. Strip its weight at conversion and let the later
            # tot-normalization redistribute it proportionally to the
            # vertex's other influences. A vertex weighted ONLY to
            # `vector` takes its nearest foot joint (J_Foot/J_Toe, by
            # rest-pose distance in game coords) at full weight. This is
            # the permanent in-converter form of the idle lane's
            # strip_vector_weights.py (kept as a repair tool for
            # already-converted GLBs); stripping BEFORE selection also
            # lets a real influence into the emitted sets instead of
            # wasting a slot on the static bone.
            vector_idx = next((i for i, b in enumerate(mcd.bones)
                               if b['name'] == 'vector'), None)
            foot_idx = [i for i, b in enumerate(mcd.bones)
                        if b['name'] in ('J_Foot_L', 'J_Foot_R',
                                         'J_Toe_L', 'J_Toe_R')]
            wide = nbones > 256
            redistributed = 0.0; unassigned = 0.0; total_w = 0.0
            stripped_vec = 0.0; vec_only = 0
            rows = []  # per-vertex ([joints], [weights]), <=16, strongest first
            max_inf = 0
            for v in range(nv):
                # Merge duplicate source bones FIRST: the .mcd skin block can
                # list the same bone twice for one vertex (288/731 kneepad
                # verts list bone 0 twice). The old code exported both slots,
                # wasting a top-4 slot on a duplicate. Merging first lets the
                # 5th distinct influence in when a duplicate is in the top 4.
                merged = {}
                for k in range(len(sidx[v])):
                    s = sidx[v][k]
                    merged[s] = merged.get(s, 0.0) + sw[v][k]
                if vector_idx is not None and vector_idx in merged:
                    vw = merged.pop(vector_idx)
                    stripped_vec += vw
                    if not merged:
                        # vector-only vert: nearest foot joint, full weight
                        pv = pos[v]
                        if foot_idx:
                            best = min(
                                foot_idx,
                                key=lambda fi: sum(
                                    (pv[c] - mcd.bones[fi]['pos'][c]) ** 2
                                    for c in range(3)))
                            merged[best] = vw
                        elif len(mcd.bones) > 1:
                            # no foot joints in this file (non-character
                            # skeleton): pin to bone 1, the skeleton root
                            merged[1] = vw
                        else:
                            merged[vector_idx] = vw
                        vec_only += 1
                # Drop zero-weight influences (they carry nothing; the old
                # top-4 code let them occupy slots). Degenerate all-zero
                # verts are handled below.
                merged = {s: wt for s, wt in merged.items() if wt > 0}
                total_w += sum(merged.values())
                order = sorted(merged, key=lambda s: -merged[s])
                if len(order) > 16:
                    # >16 fallback (defensive — the parser caps N at 16, so
                    # this should never fire): keep the top 16, redistribute
                    # the rest to the nearest kept ancestor (the old top-4
                    # rule, extended to 16).
                    kept = order[:16]
                    kept_set = set(kept)
                    acc = {s: merged[s] for s in kept}
                    for s in order[16:]:
                        w_drop = merged[s]
                        # walk up the parent chain to the nearest kept ancestor
                        anc = s
                        target = None
                        seen_chain = set()
                        while 0 <= anc < len(src_parents):
                            p = src_parents[anc]
                            if p < 0 or p in seen_chain:
                                break
                            seen_chain.add(p)
                            if p in kept_set:
                                target = p
                                break
                            anc = p
                        if target is not None:
                            acc[target] = acc.get(target, 0.0) + w_drop
                            redistributed += w_drop
                        else:
                            unassigned += w_drop
                else:
                    acc = merged
                tot = sum(acc.values()) or 1.0
                # order slots by final (accumulated) weight, descending
                final = sorted(acc.items(), key=lambda kv: -kv[1])
                joints = [remap[s] if s < len(remap) else 0 for s, _ in final]
                weights = [wt / tot for _, wt in final]
                if not joints or sum(weights) == 0.0:
                    # Degenerate source vertex (all-zero weights; 4 exist in
                    # Iyo Sky's hair/pierce). Pin it rigidly to its first
                    # influence instead of letting it collapse to the origin
                    # when animated — and silence Blender's "not assigned to
                    # bone(s)" error.
                    first = sidx[v][0] if len(sidx[v]) else 0
                    joints = [remap[first] if first < len(remap) else 0]
                    weights = [1.0]
                rows.append((joints, weights))
                max_inf = max(max_inf, len(joints))
            nsets = (max_inf + 3) // 4
            if total_w > 0 and (redistributed + unassigned + stripped_vec) > 0:
                pre = total_w + stripped_vec
                print(f"  skin {mod['name']}: {max_inf} max influences "
                      f"({nsets} set(s)); redistributed "
                      f"{100*redistributed/pre:.1f}% to kept ancestors, "
                      f"{100*unassigned/pre:.1f}% unassigned (renormalized), "
                      f"{100*stripped_vec/pre:.1f}% vector stripped "
                      f"({vec_only} vector-only verts -> foot joints)")
            elif max_inf > 4:
                print(f"  skin {mod['name']}: {max_inf} max influences "
                      f"({nsets} set(s)), lossless")
            for si in range(nsets):
                jdata = bytearray(); wdata = bytearray()
                for joints, weights in rows:
                    js = joints[si*4:(si+1)*4]
                    ws = weights[si*4:(si+1)*4]
                    while len(js) < 4:
                        js.append(0); ws.append(0.0)
                    if wide:
                        jdata += struct.pack('<4H', *js)
                    else:
                        jdata += struct.pack('<4B', *js)
                    wdata += struct.pack('<4f', *ws)
                bv = w.add_data(bytes(jdata), 34962)
                attrs[f'JOINTS_{si}'] = w.add_accessor(
                    bv, 5123 if wide else 5121, nv, 'VEC4')
                bv = w.add_data(bytes(wdata), 34962)
                attrs[f'WEIGHTS_{si}'] = w.add_accessor(bv, 5126, nv, 'VEC4')
        # indices (2K stores triangles wound clockwise / D3D convention; stored
        # normals verified outward-pointing, so reverse each triangle for glTF CCW)
        if idx:
            idx = [v for t in range(0, len(idx) - 2, 3) for v in (idx[t], idx[t+2], idx[t+1])]
            maxidx = max(idx)
            if maxidx < 65536:
                idata = struct.pack(f'<{len(idx)}H', *idx)
                bv = w.add_data(idata, 34963)
                iacc = w.add_accessor(bv, 5123, len(idx), 'SCALAR')
            else:
                idata = struct.pack(f'<{len(idx)}I', *idx)
                bv = w.add_data(idata, 34963)
                iacc = w.add_accessor(bv, 5125, len(idx), 'SCALAR')
        else:
            iacc = None
        prim = {'attributes': attrs, 'material': 0, 'mode': 4}
        if iacc is not None:
            prim['indices'] = iacc
        meshes.append({'name': mod['name'], 'primitives': [prim]})
    # ---- nodes ----
    nodes = []
    # node 0: character root
    joint_node_index = {}
    nodes.append({'name': name, 'children': []})
    root_children = []
    for i, b in enumerate(bones):
        t, q, _ = local_mats[i]
        node = {'name': b['name'], 'translation': list(t), 'rotation': list(q)}
        joint_node_index[i] = len(nodes)
        nodes.append(node)
    for i, b in enumerate(bones):
        ni = joint_node_index[i]
        p = b['parent']
        if p is None or p < 0 or p >= nbones:
            root_children.append(ni)
        else:
            nodes[joint_node_index[p]].setdefault('children', []).append(ni)
    # mesh nodes (children of root, skinned when a skeleton exists)
    skin_joints = [joint_node_index[i] for i in range(nbones)]
    for mi, mesh in enumerate(meshes):
        node = {'name': mesh['name'], 'mesh': mi}
        if nbones:
            node['skin'] = 0
        mesh_nodes.append(len(nodes))
        nodes.append(node)
        root_children.append(len(nodes)-1)
    nodes[0]['children'] = root_children
    gltf = {
        'asset': {'version': '2.0', 'generator': 'mcd2glb (Bannon 2K26 pull)'},
        'scene': 0,
        'scenes': [{'nodes': [0], 'name': name}],
        'nodes': nodes,
        'meshes': meshes,
        'materials': [{'name': '2k26_default', 'pbrMetallicRoughness': {'baseColorFactor': [1, 1, 1, 1], 'metallicFactor': 0.0, 'roughnessFactor': 0.8}}],
        'accessors': w.accessors,
        'bufferViews': w.buffer_views,
        'buffers': [{'byteLength': len(w.bin)}],
    }
    if nbones:
        # skeleton root: bone 1 when it exists (bone 0 is the scene root in
        # 2K rigs), else bone 0 (single-bone files, e.g. arena lights)
        skel_root = joint_node_index[1] if nbones > 1 else joint_node_index[0]
        gltf['skins'] = [{'inverseBindMatrices': ibm_acc, 'joints': skin_joints, 'skeleton': skel_root}]
    js = json.dumps(gltf).encode('utf-8')
    while len(js) % 4:
        js += b' '
    total = 12 + 8 + len(js) + 8 + len(w.bin)
    with open(out_path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(js), 0x4E4F534A))
        f.write(js)
        f.write(struct.pack('<II', len(w.bin), 0x004E4942))
        f.write(bytes(w.bin))
    tris = sum(len(m.get('indices', [])) // 3 for _, _, m in all_parts)
    return out_path, len(meshes), sum(m['verts'] for _, _, m in all_parts), tris

if __name__ == '__main__':
    import glob
    # usage: mcd2glb.py [--lod0] <out.glb> <name> <mcd1> [mcd2...]
    # --lod0 keeps LOD0 (C0_*) models only, for crowd files whose 6 LOD
    # levels would otherwise overlap in one GLB.
    argv = sys.argv[1:]
    lod0_only = False
    if '--lod0' in argv:
        argv.remove('--lod0')
        lod0_only = True
    out, name = argv[0], argv[1]
    mcds = [MCD(p) for p in argv[2:]]
    path, nm, nv, tris = build_glb(mcds, out, name, lod0_only=lod0_only)
    print(f"{path}: {nm} meshes, {nv} verts, {tris} tris, {os.path.getsize(path)} bytes")
