#!/usr/bin/env python3
"""weld_seam_weights.py — unify skin weights across coincident seam verts.

THE DEFECT (found by eye-checking JEAN's idle render2, 2026-11-23):
small skin notches at the hip creases. Diagnosis: the .pac tights
mesh is built from panels joined by coincident-vert SEAMS, not real
holes — 436/443 boundary verts have a coincident (<1mm) partner at
rest, 95/95 in the hip-crease region. The seams OPEN in the idle when
the two sides deform differently, and the weight transfer makes it
worse: coincident seam verts copy weights from DIFFERENT nearest
skin verts (e.g. one from the left-leg skin, the other from the
pelvis), so they swing apart.

THE FIX: for each group of coincident boundary verts (rest distance
< 1 mm), replace every vert's weights with the group's average
(union of joints, weights averaged, top 4 kept, renormalized). The
seam sides then deform identically and the seam stays closed.
Smoothing does NOT fix this (seam verts share no triangle, so they
are not topological neighbours). Run AFTER any weight transfer or
smoothing step, as the final weight operation.

Rewrites JOINTS_0 + WEIGHTS_0 accessor bytes IN PLACE (same sizes,
same offsets). Weight sums stay 1.0 (renormalized after averaging).

Usage: python3 weld_seam_weights.py <in.glb> <out.glb> --target-mat 19
       [--eps 0.001]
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


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--target-mat', type=int, required=True)
    ap.add_argument('--eps', type=float, default=0.001)
    args = ap.parse_args()

    raw = bytearray(open(args.src, 'rb').read())
    magic, ver, length = struct.unpack('<III', raw[:12])
    assert magic == GLB_MAGIC
    jlen, jtype = struct.unpack('<II', raw[12:20])
    js = json.loads(bytes(raw[20:20 + jlen]))
    off = 20 + jlen
    blen, btype = struct.unpack('<II', raw[off:off + 8])
    bin_off = off + 8
    blob = bytes(raw[bin_off:bin_off + blen])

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

    from collections import Counter
    total_groups = 0
    total_verts = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at \
                    or 'indices' not in p:
                print(f'  SKIP {m.get("name")}: not skinned/indexed')
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            idx = acc_data(p['indices']).ravel()
            tris = idx.reshape(-1, 3)
            edges = Counter()
            for t in tris:
                for e in ((t[0], t[1]), (t[1], t[2]), (t[2], t[0])):
                    edges[tuple(sorted((int(e[0]), int(e[1]))))] += 1
            bnd = sorted({v for e, c in edges.items() if c == 1
                          for v in e})
            if not bnd:
                print(f'  {m.get("name")}: no boundary verts')
                continue
            # group coincident boundary verts (union-find over <eps)
            bp = pos[bnd]
            parent = list(range(len(bnd)))

            def find(a):
                while parent[a] != a:
                    parent[a] = parent[parent[a]]
                    a = parent[a]
                return a

            # grid-hash by 1mm cells to avoid O(n^2)
            cell = {}
            for i, pt in enumerate(bp):
                key = tuple(np.floor(pt / args.eps).astype(int))
                cell.setdefault(key, []).append(i)
            for i, pt in enumerate(bp):
                base = np.floor(pt / args.eps).astype(int)
                for dx in (-1, 0, 1):
                    for dy in (-1, 0, 1):
                        for dz in (-1, 0, 1):
                            for j in cell.get((base[0] + dx, base[1] + dy,
                                               base[2] + dz), []):
                                if j <= i:
                                    continue
                                if np.linalg.norm(bp[i] - bp[j]) < args.eps:
                                    ri, rj = find(i), find(j)
                                    if ri != rj:
                                        parent[ri] = rj
            groups = {}
            for i in range(len(bnd)):
                groups.setdefault(find(i), []).append(bnd[i])
            groups = [g for g in groups.values() if len(g) > 1]
            if not groups:
                print(f'  {m.get("name")}: no coincident seam groups')
                continue
            jt = js['accessors'][at['JOINTS_0']]['componentType']
            jdt = np.uint8 if jt == 5121 else np.uint16
            wt = js['accessors'][at['WEIGHTS_0']]['componentType']
            norm_u8 = wt == 5121
            J = acc_data(at['JOINTS_0']).astype(np.int64)
            W = acc_data(at['WEIGHTS_0']).astype(np.float64)
            if norm_u8:
                W = W / 255.0
            changed = 0
            for g in groups:
                # average the group's weight dicts
                acc = {}
                for vi in g:
                    for c in range(J.shape[1]):
                        if W[vi, c] > 0:
                            acc[int(J[vi, c])] = acc.get(
                                int(J[vi, c]), 0.0) + float(W[vi, c])
                n = len(g)
                avg = sorted(((ji, wt / n) for ji, wt in acc.items()),
                             key=lambda t: -t[1])[:4]
                s = sum(wt for _, wt in avg)
                avg = [(ji, wt / s) for ji, wt in avg]
                row_j = np.zeros(4, dtype=np.int64)
                row_w = np.zeros(4, dtype=np.float64)
                for k, (ji, wt) in enumerate(avg):
                    row_j[k] = ji
                    row_w[k] = wt
                for vi in g:
                    if not (np.array_equal(J[vi, :4], row_j)
                            and np.allclose(W[vi, :4], row_w, atol=1e-4)):
                        changed += 1
                    J[vi, :4] = row_j
                    W[vi, :4] = row_w
                total_groups += 1
                total_verts += len(g)
            # weight sums must still be 1.0
            sums = W.sum(1)
            bad = (sums < 0.99) | (sums > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad sums')
                sys.exit(1)
            j_off = acc_off(at['JOINTS_0'])
            w_off = acc_off(at['WEIGHTS_0'])
            raw[bin_off + j_off:bin_off + j_off + J.size * jdt(1).nbytes] = \
                J.astype(jdt).tobytes()
            if norm_u8:
                raw[bin_off + w_off:bin_off + w_off + W.size] = (
                    np.round(W * 255).astype(np.uint8).tobytes())
            else:
                raw[bin_off + w_off:bin_off + w_off + W.size * 4] = (
                    W.astype(np.float32).tobytes())
            print(f'  {m.get("name")} mat {args.target_mat}: '
                  f'{len(groups)} seam groups, {changed} verts unified')
    if not total_groups:
        print('ERROR: no seam groups found')
        sys.exit(1)
    open(args.dst, 'wb').write(bytes(raw))
    print(f'TOTAL: {total_groups} seam groups, {total_verts} verts '
          f'-> {args.dst}')


if __name__ == '__main__':
    main()
