#!/usr/bin/env python3
"""weight_diff.py — per-vertex (joint, weight) SET comparison old vs new rig.

Usage: python3 weight_diff.py <old.glb> <new.glb>

Byte diffs in JOINTS_0/WEIGHTS_0 can be mere reordering within the VEC4
(the fixed converter re-sorts after parent-redistribution). This compares
the SETS: for each vertex, the sorted (joint, weight) pairs. Reports:
  - verts with identical joint sets
  - verts with different joint sets (and the worst examples)
  - max |weight delta| on matching joints
  - distribution of weight deltas
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC
    jlen, jtype = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_typed(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    dt = _COMP_DTYPES[acc['componentType']]
    n = acc['count'] * _COMP_N[acc['type']]
    return np.frombuffer(blob, dtype=dt, count=n, offset=off).reshape(
        -1, _COMP_N[acc['type']]).copy()


def main():
    jo, bo = read_glb(sys.argv[1])
    jn, bn = read_glb(sys.argv[2])
    tot = same_set = diff_set = 0
    max_delta = 0.0
    deltas = []
    worst = []
    for mo, mn in zip(jo['meshes'], jn['meshes']):
        for po, pn in zip(mo['primitives'], mn['primitives']):
            ao, an = po['attributes'], pn['attributes']
            j_o = acc_typed(jo, bo, ao['JOINTS_0']).astype(np.int64)
            w_o = acc_typed(jo, bo, ao['WEIGHTS_0']).astype(np.float64)
            j_n = acc_typed(jn, bn, an['JOINTS_0']).astype(np.int64)
            w_n = acc_typed(jn, bn, an['WEIGHTS_0']).astype(np.float64)
            # normalize u8 weights to 0..1 for comparison
            if acc_typed.__doc__ and jo['accessors'][ao['WEIGHTS_0']]['componentType'] == 5121:
                w_o = w_o / 255.0
            if jn['accessors'][an['WEIGHTS_0']]['componentType'] == 5121:
                w_n = w_n / 255.0
            for i in range(len(j_o)):
                so = dict(zip(j_o[i].tolist(), w_o[i].tolist()))
                sn = dict(zip(j_n[i].tolist(), w_n[i].tolist()))
                # drop zero weights
                so = {k: v for k, v in so.items() if v > 0}
                sn = {k: v for k, v in sn.items() if v > 0}
                tot += 1
                if set(so) == set(sn):
                    same_set += 1
                    d = max((abs(so[k] - sn[k]) for k in so), default=0.0)
                    deltas.append(d)
                    if d > max_delta:
                        max_delta = d
                        worst = [(mo.get('name'), i, dict(so), dict(sn), d)]
                else:
                    diff_set += 1
                    if len(worst) < 5:
                        worst.append((mo.get('name'), i, dict(so), dict(sn), None))
    deltas = np.array(deltas) if deltas else np.array([0.0])
    print(f'verts total={tot} same_joint_set={same_set} ({100*same_set/tot:.2f}%) '
          f'diff_joint_set={diff_set} ({100*diff_set/tot:.2f}%)')
    print(f'on same-set verts: max |weight delta|={max_delta:.4f} '
          f'mean={deltas.mean():.4f} p90={np.percentile(deltas, 90):.4f} '
          f'p99={np.percentile(deltas, 99):.4f}')
    print('worst/examples:')
    for w in worst[:5]:
        print(f'  {w}')


if __name__ == '__main__':
    main()
