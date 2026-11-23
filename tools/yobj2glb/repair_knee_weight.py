#!/usr/bin/env python3
"""repair_knee_weight.py -- cap J_Knee weight on upper-thigh verts.

THE DEFECT (found by eye-checking MAGDALENA's idle render, 2026-11-23):
a bulge/crease on the inner thigh at mid-thigh height. Diagnosis: 54
upper-thigh verts per leg (y 0.70-0.90, 12-32 cm above the knee pivot)
carry >0.5 weight on J_Knee. In the idle the knee rotates (R: 16 deg,
L: 7 deg -- the pose is asymmetric), so those verts swing 86-109 mm
while their low-knee-weight neighbours move ~40 mm, and the boundary
between the two groups creases into a visible lump. The knee is only
0.21 m from the verts, so the far-weight repair (0.40 m threshold)
does not catch it -- this is a weight-DISTRIBUTION defect, the leg
analogue of the shoulder repair's chest defect.

THE FIX (a height FALLOFF, not a reassignment -- same lesson as the
shoulder repair's v2-v6: no hard cutoffs through smooth neighbourhoods):
for every vert with J_Knee weight w: keep = 1 below knee_y + 0.10 m,
falling linearly to 0 at knee_y + 0.25 m; the removed w*(1-keep) goes
to J_Leg (same side). Knee weight near the knee itself (where it
belongs) is untouched.

Rewrites JOINTS_0/1 + WEIGHTS_0/1 accessor bytes IN PLACE (same sizes,
same offsets). Renormalizes each vertex's weights to sum 1.0.

Usage: python3 repair_knee_weight.py [--lo 0.10] [--hi 0.25] <in.glb> <out.glb>
"""
import argparse, json, struct
import numpy as np

GLB_MAGIC = 0x46546C67
_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}

def _local_matrix(n):
    m = np.eye(4)
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=np.float64).reshape(4, 4).T
    t = n.get('translation', [0, 0, 0])
    r = n.get('rotation', [0, 0, 0, 1])
    s = n.get('scale', [1, 1, 1])
    x, y, z, w = r
    R = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    m[:3, :3] = R * np.array(s)
    m[:3, 3] = t
    return m

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--lo', type=float, default=0.10)
    ap.add_argument('--hi', type=float, default=0.25)
    ap.add_argument('--skip-substr', default='hair,ydefault')
    args = ap.parse_args()
    skip = [s.strip().lower() for s in args.skip_substr.split(',') if s.strip()]

    raw = bytearray(open(args.src, 'rb').read())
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
    jpos = np.array([world_matrix(j)[:3, 3] for j in joints])
    knee_y = {}
    pairs = {}
    for side in ('L', 'R'):
        ki = names.index(f'J_Knee_{side}')
        li = names.index(f'J_Leg_{side}')
        knee_y[side] = jpos[ki][1]
        pairs[ki] = li
    print(f"knee heights: L {knee_y['L']:.3f} R {knee_y['R']:.3f}")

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

    total_w, total_m = 0, 0.0
    for m in js['meshes']:
        if any(s in (m.get('name') or '').lower() for s in skip):
            continue
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            for js_name, ws_name in (('JOINTS_0', 'WEIGHTS_0'),
                                     ('JOINTS_1', 'WEIGHTS_1')):
                if js_name not in at:
                    continue
                J = acc_data(at[js_name])
                W = acc_data(at[ws_name]).astype(np.float64)
                changed = False
                for ki, li in pairs.items():
                    side = 'L' if names[ki].endswith('_L') else 'R'
                    ky = knee_y[side]
                    # keep factor per vert from height above the knee
                    h = pos[:, 1] - ky
                    keep = np.ones(len(pos))
                    mid = (h > args.lo) & (h < args.hi)
                    keep[mid] = 1.0 - (h[mid] - args.lo) / (args.hi - args.lo)
                    keep[h >= args.hi] = 0.0
                    for c in range(J.shape[1]):
                        msk = (J[:, c] == ki) & (W[:, c] > 0.01) & (keep < 1.0)
                        if not msk.any():
                            continue
                        removed = W[msk, c] * (1.0 - keep[msk])
                        W[msk, c] -= removed
                        # add to J_Leg: existing slot or first empty/zero slot
                        tgt = np.where(J[msk] == li)[1] if (J[msk] == li).any() else None
                        # per-vert handling (small counts, loop is fine)
                        idxs = np.where(msk)[0]
                        for k, v in enumerate(idxs):
                            row = J[v]
                            if li in row:
                                W[v, list(row).index(li)] += removed[k]
                            else:
                                zeros = np.where(W[v] <= 0.001)[0]
                                if len(zeros):
                                    z = zeros[0]
                                    J[v, z] = li
                                    W[v, z] = removed[k]
                                else:
                                    # no free slot: put it on the smallest influence
                                    z = int(np.argmin(W[v]))
                                    J[v, z] = li
                                    W[v, z] += removed[k]
                        total_w += int(msk.sum())
                        total_m += float(removed.sum())
                        changed = True
                if changed:
                    # renormalize + drop zero-weight slots (keep joint indices)
                    sums = W.sum(axis=1, keepdims=True)
                    W = W / np.where(sums > 0, sums, 1)
                    # SAFETY: compute the bytes FIRST and slice-assign exactly
                    # len(data) -- using W.nbytes (float64) as the slice
                    # length while writing float32 bytes DELETES bytes from
                    # the BIN (same bug that destroyed jean_martin.glb once).
                    a = js['accessors'][at[js_name]]
                    bv = js['bufferViews'][a['bufferView']]
                    o = bin_off + bv.get('byteOffset', 0) + a.get('byteOffset', 0)
                    jd = J.astype(_COMP_DTYPES[a['componentType']]).tobytes()
                    assert len(jd) == bv['byteLength']
                    raw[o:o + len(jd)] = jd
                    a2 = js['accessors'][at[ws_name]]
                    bv2 = js['bufferViews'][a2['bufferView']]
                    o2 = bin_off + bv2.get('byteOffset', 0) + a2.get('byteOffset', 0)
                    wd = W.astype(np.float32).tobytes()
                    assert len(wd) == bv2['byteLength']
                    raw[o2:o2 + len(wd)] = wd
    print(f"TOTAL: {total_w} weights moved, {total_m:.1f} mass -> {args.dst}")
    open(args.dst, 'wb').write(bytes(raw))

if __name__ == '__main__':
    main()
