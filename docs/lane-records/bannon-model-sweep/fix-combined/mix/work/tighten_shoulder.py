#!/usr/bin/env python3
"""tighten_shoulder.py -- tighten_garment v2 + |x| envelope.

Same as tighten_garment.py v2 (pull loose garment verts toward the
skin SURFACE) plus an absolute-X envelope so only the shoulder zone
is tightened and the chest centre of the jersey keeps its loose
drape: env_x = 0 at |x| <= --xlo, 1 at |x| >= --xhi, cosine between.

tighten_garment.py v2 -- pull loose garment verts toward the skin SURFACE.

Why: a garment sitting far off the skin (JEAN's tights: ~16 mm standoff
at the knee) lets the skin poke through in the idle -- the knee-cap skin
bulges forward as the knee flexes, and linear-blend skinning compresses
the garment's offset (74 skin verts up to 18 mm outside the tights
surface in the idle, even though the garment weights EXACTLY match the
skin's via transfer). Pulling the garment to a ~3 mm standoff removes
the gap the skin can cross. Wrestling tights hug the body, so a tight
fit is visually correct.

v2 vs v1: v1 moved verts toward the nearest skin VERTEX, but the skin
is sparse at the knee (nearest vertex 21-29 mm away while the surface
is ~5 mm away), so the direction was wrong and the 20 mm cap left the
patches half-fixed. v2 moves toward the closest point on the nearest
skin TRIANGLE (proper surface distance), which is the correct target.

Method: for each garment vert in the Y band, find the closest point on
the nearest skin triangle; move toward it until the distance is
`standoff` (or leave it if already closer). A cosine falloff at the
band edges avoids a visible step. Only POSITION changes -- weights,
UVs, indices untouched.

Usage: tighten_garment.py --target-mat 19 [--skin-mats 7,8] [--ylo 0.40]
       [--yhi 0.75] [--standoff 0.003] [--falloff 0.05] [--max-move 0.04]
       src dst

SAFETY (2026-11-23 lesson -- the v1 acc_write bug destroyed a GLB):
the writer computes the float32 bytes FIRST, asserts the length equals
the bufferView byteLength, then slice-assigns exactly that many bytes.
verify_glb() re-checks the output before it is returned.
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

def closest_on_tris(P, A, B, C):
    """Closest point on triangles to points P. Returns (dist, point, tri)."""
    best_d = np.full(len(P), 1e9)
    best_pt = np.zeros((len(P), 3))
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
        inside = (vv >= 0) & (ww >= 0) & (vv + ww <= 1)
        d_in = np.where(inside, np.abs(dist_plane), 1e9)
        # outside: closest vertex (good approximation for near points)
        dv = np.minimum(np.minimum(
            np.linalg.norm(P[:, None, :] - a[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - b[None, :, :], axis=2)),
            np.linalg.norm(P[:, None, :] - c[None, :, :], axis=2))
        d_chunk = np.minimum(d_in, np.where(inside, 1e9, dv))
        d_chunk[:, nl <= 1e-12] = 1e9  # degenerate-tri guard (WS3 fix; folded in by the crush program 2026-11-23 — without it the tool no-ops on EBB files)
        # closest point: projection if inside, else nearest vertex
        near_v = np.argmin(np.stack([
            np.linalg.norm(P[:, None, :] - a[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - b[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - c[None, :, :], axis=2)], axis=2), axis=2)
        verts = np.stack([a, b, c], axis=1)  # (T,3,3)
        pt_vert = verts[np.arange(len(a))[None, :], near_v]  # (N,T,3)
        pt_chunk = np.where(inside[:, :, None], proj, pt_vert)
        m = d_chunk.min(axis=1)
        upd = m < best_d
        ti = d_chunk.argmin(axis=1)
        best_d[upd] = m[upd]
        best_pt[upd] = pt_chunk[np.arange(len(P))[upd], ti[upd]]
    return best_d, best_pt

def verify_glb(js, blob):
    blen = len(blob)
    mx = max(bv.get('byteOffset', 0) + bv['byteLength'] for bv in js['bufferViews'])
    assert mx <= blen, f"bufferView end {mx} exceeds BIN {blen}"
    njoints = len(js['skins'][0]['joints'])
    for m in js['meshes']:
        for p in m['primitives']:
            if 'JOINTS_0' in p['attributes']:
                a = js['accessors'][p['attributes']['JOINTS_0']]
                bv = js['bufferViews'][a['bufferView']]
                o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
                j0 = np.frombuffer(blob, dtype=np.uint16, count=a['count'] * 4, offset=o)
                assert j0.max() < njoints, f"JOINTS_0 max {j0.max()} >= {njoints}"

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--target-mat', type=int, required=True)
    ap.add_argument('--skin-mats', default='7,8')
    ap.add_argument('--ylo', type=float, default=0.40)
    ap.add_argument('--yhi', type=float, default=0.75)
    ap.add_argument('--xlo', type=float, default=0.0)
    ap.add_argument('--xhi', type=float, default=0.0)
    ap.add_argument('--standoff', type=float, default=0.003)
    ap.add_argument('--falloff', type=float, default=0.05)
    ap.add_argument('--max-move', type=float, default=0.04)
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
    print(f"source: {len(skin_pos)} skin verts, {len(skin_tris)} skin tris")

    total_moved, max_move = 0, 0.0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            pos = acc_data(js, blob, p['attributes']['POSITION'], np.float32, 3).astype(np.float64)
            new = pos.copy()
            y = pos[:, 1]
            env = np.zeros(len(pos))
            inside = (y >= args.ylo) & (y <= args.yhi)
            env[inside] = 1.0
            lo = (y >= args.ylo - args.falloff) & (y < args.ylo)
            env[lo] = 0.5 - 0.5 * np.cos(np.pi * (y[lo] - (args.ylo - args.falloff)) / args.falloff)
            hi = (y > args.yhi) & (y <= args.yhi + args.falloff)
            env[hi] = 0.5 + 0.5 * np.cos(np.pi * (y[hi] - args.yhi) / args.falloff)
            if args.xhi > args.xlo:
                ax = np.abs(pos[:, 0])
                envx = np.zeros(len(pos))
                envx[ax >= args.xhi] = 1.0
                mid = (ax > args.xlo) & (ax < args.xhi)
                envx[mid] = 0.5 - 0.5 * np.cos(
                    np.pi * (ax[mid] - args.xlo) / (args.xhi - args.xlo))
                env = env * envx
            sel = np.where(env > 0)[0]
            for i in range(0, len(sel), 200):
                chunk = sel[i:i + 200]
                dist, pt = closest_on_tris(pos[chunk], A, B, C)
                direction = pt - pos[chunk]
                dn = np.linalg.norm(direction, axis=1, keepdims=True)
                direction = direction / np.where(dn > 0, dn, 1)
                move = np.clip(dist - args.standoff, 0, args.max_move)[:, None] * env[chunk][:, None]
                new[chunk] = pos[chunk] + direction * move
                moved = np.linalg.norm(move, axis=1)
                total_moved += int((moved > 0.0005).sum())
                max_move = max(max_move, float(moved.max()) if len(moved) else 0.0)
            acc_write(js, blob, p['attributes']['POSITION'], new)
            print(f"  {m.get('name')} mat {args.target_mat}: {len(sel)} verts in band, "
                  f"{total_moved} moved, max move {max_move * 1000:.1f} mm")
    verify_glb(js, blob)
    import io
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
    print(f"TOTAL: {total_moved} verts moved, max {max_move * 1000:.1f} mm -> {args.dst} (verified)")

if __name__ == '__main__':
    main()
