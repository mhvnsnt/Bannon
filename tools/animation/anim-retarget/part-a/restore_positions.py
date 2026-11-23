#!/usr/bin/env python3
"""restore_positions.py — transplant transferred weights back onto the
UNSCALED mesh: take a transfer_rig.py universal output (built from an
align_scale.py-aligned mesh) and replace its POSITION accessors with the
original unscaled mesh's positions, so the model keeps its true
proportions while carrying the correctly-matched weights.

The vertex order/count is identical between the aligned and original
meshes (align_scale only rewrites POSITION bytes in place), and the
transfer preserves mesh/primitive order, so POSITION accessors pair up
1:1 in order. JOINTS_0/WEIGHTS_0, joints, IBMs, normals, UVs, materials
are untouched.

Usage: restore_positions.py <transfer_out.glb> <orig_tpose.glb> <final.glb>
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


def pos_accessors(js):
    out = []
    for m in js.get('meshes', []):
        for p in m['primitives']:
            out.append(p['attributes']['POSITION'])
    return out


def acc_bytes(js, blob, ai):
    a = js['accessors'][ai]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    stride = bv.get('byteStride')
    n = a['count']
    if stride is None or stride == 12:
        return bytes(blob[off:off + n * 12]), off, None
    raw = np.frombuffer(blob, dtype=np.uint8, count=n * stride,
                        offset=off).reshape(n, stride)
    return raw[:, :12].copy().tobytes(), off, stride


def main():
    tout_path, orig_path, final_path = sys.argv[1], sys.argv[2], sys.argv[3]
    jt, bt = read_glb(tout_path)
    jo, bo = read_glb(orig_path)
    pa_t = pos_accessors(jt)
    pa_o = pos_accessors(jo)
    assert len(pa_t) == len(pa_o), \
        f'prim count mismatch: transfer {len(pa_t)} vs orig {len(pa_o)}'
    blob = bytearray(bt)
    for ai_t, ai_o in zip(pa_t, pa_o):
        at, ao = jt['accessors'][ai_t], jo['accessors'][ai_o]
        assert at['count'] == ao['count'], 'vertex count mismatch'
        obytes, _, _ = acc_bytes(jo, bo, ai_o)
        _, off_t, stride_t = acc_bytes(jt, blob, ai_t)
        n = at['count']
        if stride_t is None or stride_t == 12:
            blob[off_t:off_t + n * 12] = obytes
        else:
            raw = np.frombuffer(blob, dtype=np.uint8,
                                count=n * stride_t,
                                offset=off_t).reshape(n, stride_t).copy()
            raw[:, :12] = np.frombuffer(obytes, dtype=np.uint8).reshape(n, 12)
            blob[off_t:off_t + n * stride_t] = raw.tobytes()
        jt['accessors'][ai_t]['min'] = ao['min']
        jt['accessors'][ai_t]['max'] = ao['max']
        print(f"restored POSITION acc {ai_t} ({n} verts) from orig acc {ai_o}")
    write_glb(final_path, jt, blob)
    print(f'wrote {final_path}')


if __name__ == '__main__':
    main()
