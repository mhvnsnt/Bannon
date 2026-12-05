#!/usr/bin/env python3
"""inflate_garment.py -- push garment verts OUT along their normals.

The counterpart to tighten_garment.py, for the case where the skin
bulges outward past a garment under pose because the garment is
skinned to DIFFERENT bones than the skin (jersey follows J_Chest,
delt skin follows J_Shoulder): tightening in bind REDUCES the
clearance and makes the poke worse (proven on Jericho 2003: shoulder
59 -> 192). Inflating adds clearance where the skin excursion
happens. Only POSITION changes; weights, UVs, indices untouched.

Zone: Y band + |x| envelope (cosine falloffs on both), so the
change tapers to zero at the zone edges and the rest of the garment
keeps its drape. Normal direction is verified per-vert against the
nearest skin point (flip if it points inward).

Usage: inflate_garment.py --target-mat 25 [--skin-mats 0,1,2,3]
       [--ylo 1.50] [--yhi 1.70] [--falloff 0.05]
       [--xlo 0.10] [--xhi 0.16] [--amount 0.016] src dst
"""
import argparse
import io
import json
import struct

import numpy as np
from scipy.spatial import cKDTree


def read_glb(path):
    raw = open(path, 'rb').read()
    jlen = struct.unpack('<I', raw[12:16])[0]
    js = json.loads(raw[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack('<I', raw[off:off + 4])[0]
    blob = bytearray(raw[off + 8:off + 8 + blen])
    return js, blob


def acc_data(js, blob, idx, dt, comps):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    return np.frombuffer(blob, dtype=dt, count=a['count'] * comps,
                         offset=o).reshape(-1, comps).copy()


def acc_write(js, blob, idx, arr):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    data = np.ascontiguousarray(arr, dtype=np.float32).tobytes()
    assert len(data) == bv['byteLength'], (
        f"write size {len(data)} != bufferView length {bv['byteLength']}")
    blob[o:o + len(data)] = data
    a['min'] = arr.min(axis=0).tolist()
    a['max'] = arr.max(axis=0).tolist()


def verify_glb(js, blob):
    blen = len(blob)
    mx = max(bv.get('byteOffset', 0) + bv['byteLength']
             for bv in js['bufferViews'])
    assert mx <= blen, f"bufferView end {mx} exceeds BIN {blen}"
    njoints = len(js['skins'][0]['joints'])
    for m in js['meshes']:
        for p in m['primitives']:
            if 'JOINTS_0' in p['attributes']:
                a = js['accessors'][p['attributes']['JOINTS_0']]
                bv = js['bufferViews'][a['bufferView']]
                o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
                j0 = np.frombuffer(blob, dtype=np.uint16,
                                   count=a['count'] * 4, offset=o)
                assert j0.max() < njoints, f"JOINTS_0 max {j0.max()}"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--target-mat', type=int, required=True)
    ap.add_argument('--skin-mats', default='0,1,2,3')
    ap.add_argument('--ylo', type=float, default=1.50)
    ap.add_argument('--yhi', type=float, default=1.70)
    ap.add_argument('--falloff', type=float, default=0.05)
    ap.add_argument('--xlo', type=float, default=0.10)
    ap.add_argument('--xhi', type=float, default=0.16)
    ap.add_argument('--top-lo', type=float, default=None,
                    help='y at which the envelope starts ramping down '
                    'toward the top edge (prevents rim-tri flips)')
    ap.add_argument('--top-hi', type=float, default=None,
                    help='y at/above which the envelope is 0')
    ap.add_argument('--seam-x', type=float, default=0.0,
                    help='boundary verts with |x| <= seam_x and '
                    'z <= seam_z inflate (centre-back seam exception); '
                    '0 disables')
    ap.add_argument('--seam-z', type=float, default=0.0)
    ap.add_argument('--zback', type=float, default=None,
                    help='z at/below which the |x| envelope is bypassed '
                    '(full inflation at the back, e.g. collar zone)')
    ap.add_argument('--zfront', type=float, default=0.0,
                    help='z at/above which the |x| envelope fully applies')
    ap.add_argument('--amount', type=float, default=0.016)
    args = ap.parse_args()
    skin_mats = [int(x) for x in args.skin_mats.split(',')]

    js, blob = read_glb(args.src)
    skin_pos = []
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') in skin_mats:
                skin_pos.append(acc_data(js, blob,
                                         p['attributes']['POSITION'],
                                         np.float32, 3).astype(np.float64))
    skin_pos = np.vstack(skin_pos)
    stree = cKDTree(skin_pos)
    print(f"source: {len(skin_pos)} skin verts")

    total_moved, max_move, n_flip = 0, 0.0, 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            pos = acc_data(js, blob, p['attributes']['POSITION'],
                           np.float32, 3).astype(np.float64)
            if 'NORMAL' in p['attributes']:
                nrm = acc_data(js, blob, p['attributes']['NORMAL'],
                               np.float32, 3).astype(np.float64)
            else:
                raise RuntimeError(f"{m.get('name')}: no NORMAL accessor")
            new = pos.copy()
            y = pos[:, 1]
            env = np.zeros(len(pos))
            inside = (y >= args.ylo) & (y <= args.yhi)
            env[inside] = 1.0
            lo = (y >= args.ylo - args.falloff) & (y < args.ylo)
            env[lo] = 0.5 - 0.5 * np.cos(
                np.pi * (y[lo] - (args.ylo - args.falloff)) / args.falloff)
            hi = (y > args.yhi) & (y <= args.yhi + args.falloff)
            env[hi] = 0.5 + 0.5 * np.cos(
                np.pi * (y[hi] - args.yhi) / args.falloff)
            ax = np.abs(pos[:, 0])
            envx = np.zeros(len(pos))
            envx[ax >= args.xhi] = 1.0
            mid = (ax > args.xlo) & (ax < args.xhi)
            envx[mid] = 0.5 - 0.5 * np.cos(
                np.pi * (ax[mid] - args.xlo) / (args.xhi - args.xlo))
            if args.top_lo is not None:
                # ramp the envelope DOWN toward the top edge so the
                # rim tris do not fold (16mm on a boundary row inverts
                # the last tri row — proven on Jericho: 20 rim flips)
                envt = np.ones(len(pos))
                envt[y >= args.top_hi] = 0.0
                midt = (y > args.top_lo) & (y < args.top_hi)
                envt[midt] = 0.5 + 0.5 * np.cos(
                    np.pi * (y[midt] - args.top_lo)
                    / (args.top_hi - args.top_lo))
                env = env * envt
            # boundary-edge verts (mesh rim) stay put: moving a rim
            # row along its normal folds the last tri row
            idx = acc_data(js, blob, p['indices'],
                           np.uint16 if js['accessors'][p['indices']]['componentType'] == 5123 else np.uint32,
                           1).ravel().reshape(-1, 3)
            from collections import Counter as _C
            ec = _C()
            for t in idx:
                for e in ((t[0], t[1]), (t[1], t[2]), (t[2], t[0])):
                    ec[tuple(sorted(e))] += 1
            bnd = set()
            for e, n in ec.items():
                if n == 1:
                    bnd.add(e[0]); bnd.add(e[1])
            if bnd:
                # interior seams (e.g. the jersey's centre-back seam)
                # are boundary edges too, but their verts have a
                # COINCIDENT TWIN (the other half's edge at the same
                # bind position). Excluding them leaves an un-inflated
                # valley the skin pokes through (Jericho speck). Only
                # TRUE rim verts (no twin) stay put; twinned seam
                # verts inflate with the panel (both twins move
                # together, so the seam stays closed).
                # Panelized YOBJ garments twin nearly every
                # boundary vert (v6: 580/582), so topology cannot
                # separate rims from interior seams. The centre-back
                # seam is identified by LOCATION instead: |x| ~ 0 on
                # the back (z < seam_z). Its verts inflate with the
                # panel (both halves move together, seam stays
                # closed); every other boundary vert is held.
                rim_only = [v for v in sorted(bnd)
                            if not (abs(pos[v, 0]) <= args.seam_x
                                    and pos[v, 2] <= args.seam_z)]
                if rim_only:
                    env[np.array(rim_only)] = 0.0
                    print(f"    rim verts held: {len(rim_only)} "
                          f"(twinned seam verts inflated: "
                          f"{len(bnd) - len(rim_only)})")
            if args.zback is not None:
                # back verts bypass the |x| envelope (cosine ramp
                # between zback and zfront so there is no step)
                z = pos[:, 2]
                envz = np.zeros(len(pos))
                envz[z <= args.zback] = 1.0
                midz = (z > args.zback) & (z < args.zfront)
                envz[midz] = 0.5 + 0.5 * np.cos(
                    np.pi * (z[midz] - args.zback)
                    / (args.zfront - args.zback))
                envx = np.maximum(envx, envz)
            env = env * envx
            sel = np.where(env > 0)[0]
            # verify normal direction: must point AWAY from the skin
            _, nearest = stree.query(pos[sel], k=1, workers=1)
            away = pos[sel] - skin_pos[nearest]
            dot = np.einsum('ij,ij->i', nrm[sel], away)
            flip = dot < 0
            n_flip += int(flip.sum())
            direction = nrm[sel].copy()
            direction[flip] *= -1.0
            ln = np.linalg.norm(direction, axis=1, keepdims=True)
            direction = direction / np.where(ln > 0, ln, 1)
            move = direction * (args.amount * env[sel])[:, None]
            new[sel] = pos[sel] + move
            moved = np.linalg.norm(move, axis=1)
            total_moved += int((moved > 0.0005).sum())
            max_move = max(max_move, float(moved.max()) if len(moved) else 0.0)
            acc_write(js, blob, p['attributes']['POSITION'], new)
            print(f"  {m.get('name')} mat {args.target_mat}: "
                  f"{len(sel)} verts in zone, {total_moved} moved, "
                  f"max move {max_move * 1000:.1f} mm, "
                  f"normals flipped {int(flip.sum())}")
    verify_glb(js, blob)
    jstr = json.dumps(js, separators=(',', ':')).encode()
    jstr += b' ' * ((4 - len(jstr) % 4) % 4)
    total = 12 + 8 + len(jstr) + 8 + len(blob)
    buf = io.BytesIO()
    buf.write(struct.pack('<III', 0x46546C67, 2, total))
    buf.write(struct.pack('<II', len(jstr), 0x4E4F534A))
    buf.write(jstr)
    buf.write(struct.pack('<II', len(blob), 0x004E4942))
    buf.write(bytes(blob))
    open(args.dst, 'wb').write(buf.getvalue())
    print(f"TOTAL: {total_moved} verts moved, max {max_move * 1000:.1f} mm, "
          f"normals flipped {n_flip} -> {args.dst} (verified)")


if __name__ == '__main__':
    main()
