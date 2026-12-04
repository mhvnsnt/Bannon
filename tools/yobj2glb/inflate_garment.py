#!/usr/bin/env python3
"""inflate_garment.py -- push garment verts outward along the skin normal
at the closest skin surface point, in a Y band with cosine falloff.

Companion to tighten_garment.py. Use case (JEAN knee patches): the
tights mesh is COARSE at the knee (patch triangles average 26 mm,
max 91 mm). A flat facet spanning the convex knee is a chord: its
corners sit on the skin (3 mm standoff after the tighten) but its
middle cuts INSIDE the skin's curve, so the skin bulges through the
facet middle in the idle (normal-ray test: 15/570 front-surface skin
verts exposed, clustered y 0.67-0.74, x +/-0.08-0.13). No hole, no
seam split, no flip, weights correct -- pure chord effect. Pushing
the verts out ~5 mm lets the flat facets clear the curve.

Byte-write safety: compute the float32 bytes FIRST, assert the length
matches the bufferView byteLength, then slice-assign. (The float64
nbytes bug destroyed a GLB twice in this lane.)

Usage: inflate_garment.py --target-mat 19 --skin-mats 6,7,8
       --ylo 0.55 --yhi 0.85 --amount 0.005 --falloff 0.05 src dst
"""
import argparse, json, struct
import numpy as np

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
    return np.frombuffer(blob, dtype=dt, count=a['count'] * comps, offset=o).reshape(-1, comps).copy()

def acc_write(js, blob, idx, arr, dt):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    data = np.ascontiguousarray(arr, dtype=dt).tobytes()
    assert len(data) == bv['byteLength'], (
        f"write size {len(data)} != bufferView length {bv['byteLength']}")
    blob[o:o + len(data)] = data

def closest_tri_normal(P, A, B, C):
    """Closest triangle + its unit normal for each point."""
    best_d = np.full(len(P), 1e9)
    best_n = np.zeros((len(P), 3))
    for s in range(0, len(A), 256):
        a, b, c = A[s:s + 256], B[s:s + 256], C[s:s + 256]
        ab, ac = b - a, c - a
        ap = P[:, None, :] - a[None, :, :]
        n = np.cross(ab, ac)
        nl = np.linalg.norm(n, axis=1)
        n = n / np.where(nl[:, None] > 0, nl[:, None], 1)
        dist_plane = np.einsum('nkj,kj->nk', ap, n)
        proj = P[:, None, :] - dist_plane[:, :, None] * n[None, :, :]
        v0, v1 = ab, ac
        v2 = proj - a[None, :, :]
        d00 = np.einsum('kj,kj->k', v0, v0)
        d01 = np.einsum('kj,kj->k', v0, v1)
        d11 = np.einsum('kj,kj->k', v1, v1)
        d20 = np.einsum('nkj,kj->nk', v2, v0)
        d21 = np.einsum('nkj,kj->nk', v2, v1)
        den = d00 * d11 - d01 * d01
        den = np.where(den != 0, den, 1)
        vv = (d11[None, :] * d20 - d01[None, :] * d21) / den[None, :]
        ww = (d00[None, :] * d21 - d01[None, :] * d20) / den[None, :]
        uu = 1.0 - vv - ww
        inside = (uu >= 0) & (vv >= 0) & (ww >= 0)
        d_in = np.where(inside, np.abs(dist_plane), 1e9)
        dv = np.minimum(np.minimum(
            np.linalg.norm(P[:, None, :] - a[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - b[None, :, :], axis=2)),
            np.linalg.norm(P[:, None, :] - c[None, :, :], axis=2))
        d_chunk = np.minimum(d_in, np.where(inside, 1e9, dv))
        m = d_chunk.min(axis=1)
        upd = m < best_d
        ti = d_chunk.argmin(axis=1)
        best_d[upd] = m[upd]
        best_n[upd] = n[ti[upd]]
    return best_d, best_n

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--target-mat', type=int, required=True)
    ap.add_argument('--skin-mats', default='6,7,8')
    ap.add_argument('--ylo', type=float, default=0.55)
    ap.add_argument('--yhi', type=float, default=0.85)
    ap.add_argument('--amount', type=float, default=0.005)
    ap.add_argument('--falloff', type=float, default=0.05)
    args = ap.parse_args()
    skin_mats = [int(x) for x in args.skin_mats.split(',')]

    js, blob = read_glb(args.src)
    skin_pos, skin_tris = [], []
    base = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') in skin_mats:
                pos = acc_data(js, blob, p['attributes']['POSITION'], np.float32, 3).astype(np.float64)
                it = js['accessors'][p['indices']]['componentType']
                idt = np.uint16 if it == 5123 else np.uint32
                idx = acc_data(js, blob, p['indices'], idt, 1).ravel().reshape(-1, 3)
                skin_pos.append(pos)
                skin_tris.append(idx + base)
                base += len(pos)
    skin_pos = np.vstack(skin_pos)
    skin_tris = np.vstack(skin_tris)
    A, B, C = skin_pos[skin_tris[:, 0]], skin_pos[skin_tris[:, 1]], skin_pos[skin_tris[:, 2]]

    total = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            pos = acc_data(js, blob, p['attributes']['POSITION'], np.float32, 3).astype(np.float64)
            new_pos = pos.copy()
            for i in range(0, len(pos), 200):
                chunk = pos[i:i + 200]
                _, nrm = closest_tri_normal(chunk, A, B, C)
                y = chunk[:, 1]
                w = np.ones(len(chunk))
                lo = (y > args.ylo - args.falloff) & (y < args.ylo)
                w[lo] = 0.5 - 0.5 * np.cos(np.pi * (y[lo] - (args.ylo - args.falloff)) / args.falloff)
                hi = (y > args.yhi) & (y < args.yhi + args.falloff)
                w[hi] = 0.5 + 0.5 * np.cos(np.pi * (y[hi] - args.yhi) / args.falloff)
                w[(y <= args.ylo - args.falloff) | (y >= args.yhi + args.falloff)] = 0.0
                new_pos[i:i + 200] = chunk + nrm * (w * args.amount)[:, None]
            moved = int((np.linalg.norm(new_pos - pos, axis=1) > 0).sum())
            acc_write(js, blob, p['attributes']['POSITION'], new_pos.astype(np.float32), np.float32)
            total += moved
            print(f"  {m.get('name')} mat {args.target_mat}: {moved} verts inflated "
                  f"by up to {args.amount * 1000:.0f} mm (y {args.ylo}-{args.yhi})")
    import io
    jstr = json.dumps(js, separators=(',', ':')).encode()
    jstr += b' ' * ((4 - len(jstr) % 4) % 4)
    total_len = 12 + 8 + len(jstr) + 8 + len(blob)
    buf = io.BytesIO()
    buf.write(struct.pack('<III', 0x46546C67, 2, total_len))
    buf.write(struct.pack('<II', len(jstr), 0x4E4F534A))
    buf.write(jstr)
    buf.write(struct.pack('<II', len(blob), 0x004E4942))
    buf.write(bytes(blob))
    open(args.dst, 'wb').write(buf.getvalue())
    print(f"TOTAL: {total} verts inflated -> {args.dst}")

if __name__ == '__main__':
    main()
