#!/usr/bin/env python3
"""align_scale.py — span-match a T-pose target mesh to the 2K26 reference
bbox (per-axis scale about the bbox center + translate to the reference
bbox center), so the universal transfer's nearest-surface matcher sees
anatomically corresponding surfaces (head->head, hands->hands).

This is the SAME alignment the transfer tool's twin mode does internally
(span-matched affine map); universal mode assumes same pose/scale, which
does not hold for Mixamo/GTA models (Bannon 1.88 m, Viper 1.80 m, Ronye
1.84 m vs Cody 1.98 m — the 14 cm height gap put Ronye's head verts on
Cody's neck). The alignment is used ONLY for weight matching: the
transferred weights are transplanted back onto the UNSCALED mesh by
restore_positions.py, so true proportions are preserved.

Usage: align_scale.py <target.glb> <reference.glb> <out_aligned.glb>
"""
import json
import struct
import sys

import numpy as np


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def write_glb(path, js, blob):
    jb = json.dumps(js, separators=(',', ':')).encode('utf-8')
    jb += b' ' * ((4 - len(jb) % 4) % 4)
    blob = bytes(blob) + b'\x00' * ((4 - len(blob) % 4) % 4)
    total = 12 + 8 + len(jb) + 8 + len(blob)
    with open(path, 'wb') as f:
        f.write(struct.pack('<III', 0x46546C67, 2, total))
        f.write(struct.pack('<II', len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack('<II', len(blob), 0x004E4942))
        f.write(blob)


def acc_view(js, blob, ai):
    a = js['accessors'][ai]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    stride = bv.get('byteStride')
    n = a['count']
    return a, off, stride, n


def acc_positions(js, blob):
    """All POSITION arrays (as float32 views/copies) + their accessors."""
    out = []
    for m in js.get('meshes', []):
        for p in m['primitives']:
            ai = p['attributes']['POSITION']
            a, off, stride, n = acc_view(js, blob, ai)
            assert a['componentType'] == 5126, 'POSITION must be float32'
            if stride is None or stride == 12:
                arr = np.frombuffer(blob, dtype='<f4', count=n * 3,
                                    offset=off).reshape(n, 3).copy()
            else:
                raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                                    offset=off).reshape(n, stride)
                arr = raw[:, :12].copy().view('<f4').reshape(n, 3)
            out.append((ai, arr))
    return out


def mesh_bbox(js, blob):
    P = np.concatenate([arr for _, arr in acc_positions(js, blob)])
    return P.min(0), P.max(0)


def main():
    tgt_path, ref_path, out_path = sys.argv[1], sys.argv[2], sys.argv[3]
    jt, bt = read_glb(tgt_path)
    jr, br = read_glb(ref_path)
    tmin, tmax = mesh_bbox(jt, bt)
    rmin, rmax = mesh_bbox(jr, br)
    tc, rc = (tmin + tmax) / 2, (rmin + rmax) / 2
    ts, rs = tmax - tmin, rmax - rmin
    scale = rs / ts
    print(f'target bbox min={tmin.round(3)} max={tmax.round(3)}')
    print(f'ref    bbox min={rmin.round(3)} max={rmax.round(3)}')
    print(f'scale={scale.round(4)} (per-axis, about bbox center)')
    blob = bytearray(bt)
    for ai, arr in acc_positions(jt, blob):
        new = (arr - tc) * scale + rc
        a, off, stride, n = acc_view(jt, blob, ai)
        if stride is None or stride == 12:
            blob[off:off + n * 12] = new.astype('<f4').tobytes()
        else:
            raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                                offset=off).reshape(n, stride).copy()
            raw[:, :12] = new.astype('<f4').view(np.uint8).reshape(n, 12)
            blob[off:off + n * stride] = raw.tobytes()
        jt['accessors'][ai]['min'] = new.min(0).tolist()
        jt['accessors'][ai]['max'] = new.max(0).tolist()
    write_glb(out_path, jt, blob)
    print(f'wrote {out_path}')


if __name__ == '__main__':
    main()
