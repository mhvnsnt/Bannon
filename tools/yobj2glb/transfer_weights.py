#!/usr/bin/env python3
"""transfer_weights.py — copy skin weights from the body onto a garment mesh.

THE DEFECT (found by eye-checking JEAN's idle render, 2026-11-23):
the tights tore open on both thighs in the idle. Diagnosis proved the
tights mesh is intact at rest (0 degenerate tris, 0 inverted tris in
the thigh region) but in the idle 153 thigh-front triangles flip to
backfacing (vs 40 at rest) and 74/475 thigh-front verts sink INSIDE
the skin surface (min gap -0.027 m). Root cause: the source .pac
weighted the tights differently from the body skin beneath (tights:
J_Leg ~29% avg, J_Hips 25%, J_Knee 8%, NO helper weights; skin:
J_Leg 36%, J_Hips 24%, J_Knee 16%, H_Hip_OS1 11%, H_Leg_Vol_C 5%) —
so in the idle the fabric collapses and buckles while the skin holds
its volume via the helper joints.

THE FIX: for each garment vert, copy the JOINTS_0/WEIGHTS_0 of the
nearest body-skin vert (rest positions). A skin-tight garment then
deforms exactly with the body beneath it. Only the weights change;
positions, UVs, and topology are untouched.

Scope: apply ONLY to the named target mesh(es) (by material index).
Shoes, elbow pads, and wristbands on JEAN rendered fine with their
own weights and are left alone.

Rewrites JOINTS_0 + WEIGHTS_0 accessor bytes IN PLACE (same sizes,
same offsets). Source weights already sum to 1.0, so no renormalization
is needed (verified per-vert after the copy).

Usage: python3 transfer_weights.py <in.glb> <out.glb> --target-mat 19
       [--source-substr skin] [--max-dist 0.05]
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
    ap.add_argument('--source-substr', default='skin')
    ap.add_argument('--max-dist', type=float, default=0.05,
                    help='warn if a target vert is farther than this '
                         'from the nearest skin vert')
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

    # gather source (body skin) verts + weights
    src_pos, src_J, src_W = [], [], []
    for m in js['meshes']:
        if args.source_substr not in m.get('name', ''):
            continue
        for p in m['primitives']:
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                continue
            src_pos.append(acc_data(at['POSITION']).astype(np.float64))
            src_J.append(acc_data(at['JOINTS_0']).astype(np.int64))
            src_W.append(acc_data(at['WEIGHTS_0']).astype(np.float64))
    if not src_pos:
        print(f'ERROR: no source meshes matching {args.source_substr!r}')
        sys.exit(1)
    src_pos = np.vstack(src_pos)
    src_J = np.vstack(src_J)
    src_W = np.vstack(src_W)
    print(f'source: {len(src_pos)} skin verts')

    n_target = 0
    worst_d = 0.0
    far = 0
    for m in js['meshes']:
        for p in m['primitives']:
            if p.get('material') != args.target_mat:
                continue
            at = p['attributes']
            if 'JOINTS_0' not in at or 'WEIGHTS_0' not in at:
                print(f'  SKIP {m.get("name")}: not skinned')
                continue
            pos = acc_data(at['POSITION']).astype(np.float64)
            jt = js['accessors'][at['JOINTS_0']]['componentType']
            jdt = np.uint8 if jt == 5121 else np.uint16
            wt = js['accessors'][at['WEIGHTS_0']]['componentType']
            norm_u8 = wt == 5121
            new_J = np.zeros((len(pos), 4), dtype=np.int64)
            new_W = np.zeros((len(pos), 4), dtype=np.float64)
            # chunked nearest-neighbour search
            for i in range(0, len(pos), 256):
                chunk = pos[i:i + 256]
                d2 = ((src_pos[None, :, :] - chunk[:, None, :]) ** 2).sum(2)
                j = np.argmin(d2, axis=1)
                dist = np.sqrt(d2[np.arange(len(chunk)), j])
                worst_d = max(worst_d, float(dist.max()))
                far += int((dist > args.max_dist).sum())
                new_J[i:i + 256] = src_J[j]
                new_W[i:i + 256] = src_W[j]
            sums = new_W.sum(1)
            bad = (sums < 0.99) | (sums > 1.01)
            if bad.any():
                print(f'  ERROR {m.get("name")}: {int(bad.sum())} bad '
                      f'weight sums after transfer')
                sys.exit(1)
            j_off = acc_off(at['JOINTS_0'])
            w_off = acc_off(at['WEIGHTS_0'])
            raw[bin_off + j_off:bin_off + j_off + new_J.size * jdt(1).nbytes] = \
                new_J.astype(jdt).tobytes()
            if norm_u8:
                raw[bin_off + w_off:bin_off + w_off + new_W.size] = (
                    np.round(new_W * 255).astype(np.uint8).tobytes())
            else:
                raw[bin_off + w_off:bin_off + w_off + new_W.size * 4] = (
                    new_W.astype(np.float32).tobytes())
            n_target += len(pos)
            print(f'  transferred {m.get("name")} mat {args.target_mat}: '
                  f'{len(pos)} verts')
    if not n_target:
        print(f'ERROR: no target mesh with material {args.target_mat}')
        sys.exit(1)
    open(args.dst, 'wb').write(bytes(raw))
    print(f'TOTAL: {n_target} verts transferred -> {args.dst}')
    print(f'nearest-skin distance: worst {worst_d * 1000:.1f} mm, '
          f'{far} verts beyond {args.max_dist * 1000:.0f} mm')


if __name__ == '__main__':
    main()
