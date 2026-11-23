#!/usr/bin/env python3
"""repair_far_weights.py — strip weights on joints far from the vertex.

THE DEFECT (found by eye-checking JEAN's idle render3, 2026-11-23):
skin flaps jut out sideways from both outer calves just below the
knee. Diagnosis: 39 left-leg + 37 right-leg skin verts at rest
y 0.87-0.91 carry 0.56-0.93 weight on J_Foot_L / J_Toe_R — joints
~0.8 m away at the foot. In the idle the foot/toe joints rotate far
more than the calf, flinging the verts 0.14-0.17 m outward past the
tights. Same vertex indices on both legs (942-945, 971-974): a
systematic retarget mis-mapping of a 2K19 source joint onto foot/toe.
The weight transfer spread the same defect onto the tights (copied
from the skin), so the repair must cover ALL meshes, not just skin.

THE FIX: for each vert, any influence > 0.05 on a joint whose
bind-pose world position is more than 0.40 m from the vert moves to
the vert's largest influence on a joint within 0.40 m (else the
nearest joint overall). Joint positions come from the skeleton's
bind-pose world matrices (full T*R*S composition). 0.40 m has wide
margins both ways: the flap weights sit at 0.75-0.85 m, while every
legitimate influence is well under 0.40 m -- EXCEPT long hair, which
legitimately hangs 0.6 m+ from the head joint (MAGDALENA: 1,097 hair
verts 100% J_Head-weighted would have been moved to torso joints).
Hair meshes are skipped by default (--skip-substr hair).
Other legitimate influences (thigh->hips ~0.2 m, calf->knee ~0.25 m,
scalp->neck ~0.25 m) are well inside. Run AFTER the weight transfer
(or before it — either way the transferred weights inherit the fix
if the source skin is repaired first).

Rewrites JOINTS_0/1 + WEIGHTS_0/1 accessor bytes IN PLACE (same
sizes, same offsets). Renormalizes each vertex's weights to sum 1.0.

Usage: python3 repair_far_weights.py <in.glb> <out.glb> [--max-dist 0.40]
"""
import argparse
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


def _local_matrix(node):
    m = np.eye(4)
    if 'matrix' in node:
        return np.array(node['matrix'], dtype=np.float64).reshape(4, 4).T
    t = node.get('translation', [0.0, 0.0, 0.0])
    r = node.get('rotation', [0.0, 0.0, 0.0, 1.0])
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
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--max-dist', type=float, default=0.40)
    ap.add_argument('--min-weight', type=float, default=0.05)
    ap.add_argument('--skip-substr', default='hair',
                    help='comma-separated substrings; skip meshes whose name '
                    'contains any of them (case-insensitive); long hair '
                    'legitimately hangs far from its joint')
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
        mname = (m.get('name') or '').lower()
        if any(s in mname for s in skip):
            print(f"  skip {m.get('name')} (matches --skip-substr)", flush=True)
            continue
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
                # distances from this vert to every joint it uses
                wmap = {}
                for (_, _, J, Wd, _) in sets:
                    for c in range(J.shape[1]):
                        if Wd[vi, c] > 0:
                            wmap[int(J[vi, c])] = wmap.get(
                                int(J[vi, c]), 0.0) + float(Wd[vi, c])
                if not wmap:
                    continue
                d = {ji: float(np.linalg.norm(pos[vi] - jpos[ji]))
                     for ji in wmap}
                far = [ji for ji, wt in wmap.items()
                       if wt > args.min_weight
                       and d[ji] > args.max_dist]
                if not far:
                    continue
                near = [(wt, ji) for ji, wt in wmap.items()
                        if d[ji] <= args.max_dist]
                if near:
                    tgt = max(near)[1]
                else:
                    tgt = int(np.argmin(
                        np.linalg.norm(jpos - pos[vi], axis=1)))
                for ji in far:
                    w = wmap[ji]
                    key = (names[ji], names[tgt])
                    report[key] = report.get(key, [0, 0.0])
                    report[key][0] += 1
                    report[key][1] += w
                    moved = True
                    for (_, _, J, Wd, _) in sets:
                        for c in range(J.shape[1]):
                            if int(J[vi, c]) == ji and Wd[vi, c] > 0:
                                Wd[vi, c] = 0.0
                    placed = False
                    for (_, _, J2, Wd2, _) in sets:
                        dup = np.where((J2[vi] == tgt) & (Wd2[vi] > 0))[0]
                        if len(dup):
                            Wd2[vi, dup[0]] += w
                            placed = True
                            break
                    if not placed:
                        for (_, _, J2, Wd2, _) in sets:
                            free = np.where(Wd2[vi] <= 0)[0]
                            if len(free):
                                fc = int(free[0])
                                J2[vi, fc] = tgt
                                Wd2[vi, fc] = w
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
            # Renormalize FIRST, verify AFTER (FIX 2026-11-23, crush
            # lane): the old code verified BEFORE renormalizing, so a
            # GLB whose INPUT weights were already unnormalized (the
            # converter emits min sums of 0.75-0.88 on YOBJ hands/gear)
            # failed the repair even though the renormalize below
            # would have fixed it. Yone's sub00 gear (202 verts, min
            # 0.919) failed this way. Zero-sum verts (no weights at
            # all — a converter defect) cannot be renormalized; they
            # are reported and left alone for the gate's C3 check.
            zero = totals <= 0
            if zero.any():
                print(f'  WARN {m.get("name")}: {int(zero.sum())} '
                      f'zero-sum verts (unskinned — gate C3 will flag)')
            nz = ~zero
            for (_, _, _, Wd, _) in sets:
                Wd[nz] /= totals[nz, None]
            totals2 = np.zeros(len(pos))
            for (_, _, _, Wd, _) in sets:
                totals2 += Wd.sum(1)
            bad = nz & ((totals2 < 0.99) | (totals2 > 1.01))
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad sums '
                      f'after renormalize (min {totals2[nz].min():.3f} max '
                      f'{totals2[nz].max():.3f})')
                sys.exit(1)
            for (js_name, ws_name, J, Wd, norm_u8) in sets:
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
    open(args.dst, 'wb').write(bytes(raw))
    print('far-weight repair report (from -> to): entries, mass')
    total_v = total_m = 0
    for (frm, to), (nv, mass) in sorted(report.items()):
        if nv <= 0:
            continue
        print(f'  {frm} -> {to}: {nv} weights, {mass:.1f} mass')
        total_v += nv
        total_m += mass
    print(f'TOTAL: {total_v} weights moved, {total_m:.1f} mass -> {args.dst}')


if __name__ == '__main__':
    main()
