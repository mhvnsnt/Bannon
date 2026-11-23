#!/usr/bin/env python3
"""repair_clavicle_anchor.py — remove clavicle weights anchoring inner-arm verts.

THE DEFECT (found by eye-checking SATURN's idle render4, 2026-11-23):
after the shoulder + cross-side repairs, a small skin flap still poked
out of SATURN's right armpit. find_spikes showed the cause: inner-arm
verts (x ~ -0.35, y ~ 1.46-1.48, BELOW the shoulder joint) carrying
0.12-0.33 weight on the SAME-side J_Clavicle_R. The clavicle barely
moves in the idle, so those verts lag behind their arm-weighted
neighbours (which swing 0.21 m) and the triangles between them stretch
into a flap. The cross-side repair correctly leaves same-side weights
alone, so this is a separate, narrower fix.

THE FIX: for a vert clearly on the arm (|x| >= 0.25 m), BELOW its
side's shoulder-joint height, any same-side J_Clavicle weight > 0.05
moves to the same-side J_Shoulder. Deltoid-cap verts ABOVE the
shoulder joint keep their clavicle weight (legitimate there).
Shoulder-joint heights come from the skeleton's bind-pose world
matrices (full T*R*S composition down the node hierarchy), so the
rule scales with the character.

v2 (2026-11-23): the v1 rule also required the vert to be
predominantly arm-weighted (J_Shoulder+J_Elbow >= 0.5) — but the
flap verts that survive it are predominantly CLAVICLE-weighted
(SATURN v265: J_Clavicle_R 0.936, arm 0.064 — pinned at x=-0.332
while shoulder-weighted neighbours swing to x=-0.28). The arm-weight
floor is dropped: anything this far out and this low is arm/armpit,
not chest. CAVEAT: for very wide bodies (chest half-width > 0.25 m
at armpit height) raise X_MIN, or pec verts lose clavicle weight to
the shoulder (the chest-tear class the shoulder repair guards).

Rewrites JOINTS_0/1 + WEIGHTS_0/1 accessor bytes IN PLACE (same
sizes, same offsets). Renormalizes each vertex's weights to sum 1.0.

Usage: python3 repair_clavicle_anchor.py <in.glb> <out.glb>
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}

X_MIN = 0.25      # clearly on the arm, outside the chest half-width
CLAV_MIN = 0.05   # clavicle weight worth moving


def _local_matrix(node):
    """4x4 local transform from a glTF node dict."""
    m = np.eye(4)
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = node.get('translation', [0.0, 0.0, 0.0])
    r = node.get('rotation', [0.0, 0.0, 0.0, 1.0])  # x, y, z, w
    s = node.get('scale', [1.0, 1.0, 1.0])
    x, y, z, w = r
    rot = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ])
    m[:3, :3] = rot * np.array(s)[None, :]
    m[:3, 3] = t
    return m


def main():
    src, dst = sys.argv[1], sys.argv[2]
    raw = bytearray(open(src, 'rb').read())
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

    def world_matrix(ni):
        m = np.eye(4)
        chain = []
        cur = ni
        while True:
            chain.append(cur)
            if cur not in parent:
                break
            cur = parent[cur]
        for ni2 in reversed(chain):
            m = m @ _local_matrix(nodes[ni2])
        return m

    joints = js['skins'][0]['joints']
    names = [nodes[j].get('name') for j in joints]
    jidx = {n: k for k, n in enumerate(names)}
    node_of_joint = {names[k]: joints[k] for k in range(len(joints))}
    shoulder_y = {}
    for side in ('L', 'R'):
        nj = node_of_joint.get(f'J_Shoulder_{side}')
        if nj is None:
            print(f'  ERROR: J_Shoulder_{side} not found')
            sys.exit(1)
        shoulder_y[side] = float(world_matrix(nj)[1, 3])
    print(f'shoulder heights: L={shoulder_y["L"]:.3f} R={shoulder_y["R"]:.3f}')

    def acc_off(ai):
        a = js['accessors'][ai]
        bv = js['bufferViews'][a['bufferView']]
        return bv.get('byteOffset', 0) + a.get('byteOffset', 0)

    def acc_data(ai):
        a = js['accessors'][ai]
        o = acc_off(ai)
        dt = _COMP_DTYPES[a['componentType']]
        n = a['count'] * _COMP_N[a['type']]
        return np.frombuffer(blob, dtype=dt, count=n, offset=o).reshape(
            -1, _COMP_N[a['type']]).copy()

    report = {}
    for m in js['meshes']:
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            sets = []
            for js_name, ws_name in (('JOINTS_0', 'WEIGHTS_0'),
                                     ('JOINTS_1', 'WEIGHTS_1')):
                if js_name not in at:
                    continue
                J = acc_data(at[js_name]).astype(np.int64)
                Wa = js['accessors'][at[ws_name]]
                Wd = acc_data(at[ws_name]).astype(np.float64)
                norm_u8 = Wa['componentType'] == 5121
                if norm_u8:
                    Wd = Wd / 255.0
                sets.append((js_name, ws_name, J, Wd, norm_u8))
            moved = False
            for vi in range(len(pos)):
                x, y = pos[vi, 0], pos[vi, 1]
                if abs(x) < X_MIN:
                    continue
                vside = 'L' if x > 0 else 'R'
                if y >= shoulder_y[vside]:
                    continue  # deltoid cap: clavicle weight is legitimate
                clav = jidx.get(f'J_Clavicle_{vside}')
                sho = jidx.get(f'J_Shoulder_{vside}')
                elb = jidx.get(f'J_Elbow_{vside}')
                if clav is None or sho is None or elb is None:
                    continue
                # gather this vert's weights across sets
                wmap = {}
                for (_, _, J, Wd, _) in sets:
                    for c in range(J.shape[1]):
                        if Wd[vi, c] > 0:
                            wmap[int(J[vi, c])] = wmap.get(
                                int(J[vi, c]), 0.0) + float(Wd[vi, c])
                # v2: no arm-weight floor — a vert this far out and this
                # low is arm/armpit even if the source weighted it
                # almost entirely to the clavicle (SATURN v265: 0.936).
                cw = wmap.get(clav, 0.0)
                if cw <= CLAV_MIN:
                    continue
                tgt = sho  # armpit fold belongs to the shoulder
                key = (names[clav], names[tgt])
                report[key] = report.get(key, [0, 0.0])
                report[key][0] += 1
                report[key][1] += cw
                moved = True
                # zero the clavicle slots, add mass to the target slot
                for (_, _, J, Wd, _) in sets:
                    for c in range(J.shape[1]):
                        if int(J[vi, c]) == clav and Wd[vi, c] > 0:
                            Wd[vi, c] = 0.0
                placed = False
                for (_, _, J2, Wd2, _) in sets:
                    dup = np.where((J2[vi] == tgt) & (Wd2[vi] > 0))[0]
                    if len(dup):
                        Wd2[vi, dup[0]] += cw
                        placed = True
                        break
                if not placed:
                    for (_, _, J2, Wd2, _) in sets:
                        free = np.where(Wd2[vi] <= 0)[0]
                        if len(free):
                            fc = int(free[0])
                            J2[vi, fc] = tgt
                            Wd2[vi, fc] = cw
                            placed = True
                            break
                if not placed:
                    print(f'  ERROR: no slot for vert {vi} in '
                          f'{m.get("name")}')
                    sys.exit(1)
            if not moved:
                continue
            totals = np.zeros(len(pos))
            for (_, _, _, Wd, _) in sets:
                totals += Wd.sum(1)
            bad = (totals < 0.99) | (totals > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad sums '
                      f'after repair (min {totals.min():.3f} max {totals.max():.3f})')
                sys.exit(1)
            for (js_name, ws_name, J, Wd, norm_u8) in sets:
                Wd /= totals[:, None]
                j_off = acc_off(at[js_name])
                w_off = acc_off(at[ws_name])
                jt = js['accessors'][at[js_name]]['componentType']
                jdt = np.uint8 if jt == 5121 else np.uint16
                raw[bin_off + j_off:bin_off + j_off + J.size * jdt(1).nbytes] = \
                    J.astype(jdt).tobytes()
                if norm_u8:
                    raw[bin_off + w_off:bin_off + w_off + Wd.size] = (
                        np.round(Wd * 255).astype(np.uint8).tobytes())
                else:
                    raw[bin_off + w_off:bin_off + w_off + Wd.size * 4] = (
                        Wd.astype(np.float32).tobytes())
    open(dst, 'wb').write(bytes(raw))
    print('clavicle-anchor repair report (from -> to): entries, mass')
    total_v = total_m = 0
    for (frm, to), (nv, mass) in sorted(report.items()):
        if nv <= 0:
            continue
        print(f'  {frm} -> {to}: {nv} weights, {mass:.1f} mass')
        total_v += nv
        total_m += mass
    print(f'TOTAL: {total_v} weights moved, {total_m:.1f} mass -> {dst}')


if __name__ == '__main__':
    main()
