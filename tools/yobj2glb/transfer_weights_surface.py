#!/usr/bin/env python3
"""transfer_weights_surface.py -- copy skin weights onto a garment from the
skin SURFACE beneath each garment vert (barycentric interpolation).

Why v2: transfer_weights.py copies from the NEAREST SKIN VERTEX, but the
skin is sparse at the knee (nearest vertex 21-29 mm away while the
surface is ~3 mm away). At the knee the deformation gradient is steep
(thigh vs shin move differently), so a weight copied from 29 mm away
tracks the WRONG local deformation -- the garment slides relative to
the skin beneath it and uncovers it in the idle (JEAN: 126 skin verts
with no tights triangle in front of them in the idle, even after the
tighten put the tights 1.7 mm off the skin). Interpolating from the
nearest skin TRIANGLE (barycentric weights of its 3 verts) gives each
garment vert the weights of the skin DIRECTLY BENEATH it.

Method: for each garment vert, find the nearest skin triangle + closest
point + barycentric coords; union the 3 verts' influences weighted by
the barycentric coords; keep the top 4; renormalize to sum 1.0.
Only JOINTS_0/WEIGHTS_0 are written (retargeted GLBs are set-0-only).

Usage: transfer_weights_surface.py --target-mat 19 [--skin-mats 7,8]
       [--source-substr yCS_skin] src dst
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

def closest_tri(P, A, B, C):
    """Closest triangle + barycentric coords of the closest point.
    Returns (dist, tri_idx, bary (N,3))."""
    best_d = np.full(len(P), 1e9)
    best_t = np.zeros(len(P), dtype=int)
    best_b = np.zeros((len(P), 3))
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
        rows = np.arange(len(P))
        best_d[upd] = m[upd]
        best_t[upd] = s + ti[upd]
        # barycentric of the closest point (projection if inside, else nearest vertex)
        b_chunk = np.stack([uu, vv, ww], axis=2)
        near_v = np.argmin(np.stack([
            np.linalg.norm(P[:, None, :] - a[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - b[None, :, :], axis=2),
            np.linalg.norm(P[:, None, :] - c[None, :, :], axis=2)], axis=2), axis=2)
        b_vert = np.zeros_like(b_chunk)
        b_vert[rows[:, None], np.arange(b_chunk.shape[1])[None, :], near_v] = 1.0
        b_sel = np.where(inside[:, :, None], b_chunk, b_vert)
        best_b[upd] = b_sel[rows[upd], ti[upd]]
    return best_d, best_t, best_b

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('src')
    ap.add_argument('dst')
    ap.add_argument('--target-mat', type=int, required=True)
    ap.add_argument('--skin-mats', default='7,8')
    args = ap.parse_args()
    skin_mats = [int(x) for x in args.skin_mats.split(',')]

    js, blob = read_glb(args.src)
    skin_pos, skin_tris, skin_J, skin_W = [], [], [], []
    base = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') in skin_mats:
                pos = acc_data(js, blob, p['attributes']['POSITION'], np.float32, 3).astype(np.float64)
                it = js['accessors'][p['indices']]['componentType']
                idt = np.uint16 if it == 5123 else np.uint32
                idx = acc_data(js, blob, p['indices'], idt, 1).ravel().reshape(-1, 3)
                jt = js['accessors'][p['attributes']['JOINTS_0']]['componentType']
                jdt = np.uint8 if jt == 5121 else np.uint16
                J = acc_data(js, blob, p['attributes']['JOINTS_0'], jdt, 4)
                W = acc_data(js, blob, p['attributes']['WEIGHTS_0'], np.float32, 4).astype(np.float64)
                skin_pos.append(pos)
                skin_tris.append(idx + base)
                skin_J.append(J)
                skin_W.append(W)
                base += len(pos)
    skin_pos = np.vstack(skin_pos)
    skin_tris = np.vstack(skin_tris)
    skin_J = np.vstack(skin_J)
    skin_W = np.vstack(skin_W)
    A, B, C = skin_pos[skin_tris[:, 0]], skin_pos[skin_tris[:, 1]], skin_pos[skin_tris[:, 2]]
    print(f"source: {len(skin_pos)} skin verts, {len(skin_tris)} skin tris")

    total = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            pos = acc_data(js, blob, p['attributes']['POSITION'], np.float32, 3).astype(np.float64)
            jt = js['accessors'][p['attributes']['JOINTS_0']]['componentType']
            jdt = np.uint8 if jt == 5121 else np.uint16
            new_J = np.zeros((len(pos), 4), dtype=jdt)
            new_W = np.zeros((len(pos), 4), dtype=np.float32)
            worst = 0.0
            for i in range(0, len(pos), 200):
                chunk = pos[i:i + 200]
                dist, tri, bary = closest_tri(chunk, A, B, C)
                worst = max(worst, float(dist.max()))
                for k in range(len(chunk)):
                    t = skin_tris[tri[k]]
                    infl = {}
                    for vi in range(3):
                        sv = t[vi]
                        for c in range(4):
                            w = skin_W[sv, c] * bary[k, vi]
                            if w > 0.001:
                                infl[skin_J[sv, c]] = infl.get(skin_J[sv, c], 0.0) + w
                    top = sorted(infl.items(), key=lambda kv: -kv[1])[:4]
                    tot = sum(w for _, w in top)
                    for c, (j, w) in enumerate(top):
                        new_J[i + k, c] = j
                        new_W[i + k, c] = w / tot if tot > 0 else 0.0
            acc_write(js, blob, p['attributes']['JOINTS_0'], new_J, jdt)
            acc_write(js, blob, p['attributes']['WEIGHTS_0'], new_W, np.float32)
            total += len(pos)
            print(f"  {m.get('name')} mat {args.target_mat}: {len(pos)} verts transferred "
                  f"(worst surface distance {worst * 1000:.1f} mm)")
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
    print(f"TOTAL: {total} verts transferred -> {args.dst}")

if __name__ == '__main__':
    main()
