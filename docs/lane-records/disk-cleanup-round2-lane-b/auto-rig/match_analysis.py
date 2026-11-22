#!/usr/bin/env python3
"""Match analysis: can each unrigged vertex find its weights in the rigged
twin by POSITION? Grid-hash both POSITION arrays (1e-4 m cells), report:
- match rate (unrigged verts with >=1 rigged vert in the same cell)
- weight agreement inside multi-vert rigged cells (same cell, different
  JOINTS/WEIGHTS = ambiguity the transfer must resolve)
Writes results to match_report.txt. Run under nohup (VM reboots kill foreground)."""
import json, struct, sys
import numpy as np
from pygltflib import GLTF2

GRID = 1e-4

def load_acc(path, acc_idx, dtype, comps):
    g = GLTF2().load(path)
    acc = g.accessors[acc_idx]
    with open(path, 'rb') as f:
        data = f.read()
    jlen, = struct.unpack('<I', data[12:16])
    bin_start = 20 + jlen + 8
    bv = g.bufferViews[acc.bufferView]
    off = bin_start + (bv.byteOffset or 0) + (acc.byteOffset or 0)
    return np.frombuffer(data, dtype=dtype, count=acc.count * comps, offset=off).reshape(-1, comps).copy()

def pack_keys(p):
    q = np.round(p / GRID).astype(np.int64) + 32768
    return q[:, 0] | (q[:, 1] << 16) | (q[:, 2] << 32)

def main():
    u_path, r_path = sys.argv[1], sys.argv[2]
    out = open('match_report.txt', 'a')
    def log(*a):
        s = ' '.join(str(x) for x in a)
        print(s, flush=True)
        out.write(s + '\n'); out.flush()
    gu = GLTF2().load(u_path)
    gr = GLTF2().load(r_path)
    mu = gu.meshes[0].primitives[0]
    mr = gr.meshes[0].primitives[0]
    pu = load_acc(u_path, mu.attributes.POSITION, np.float32, 3)
    pr = load_acc(r_path, mr.attributes.POSITION, np.float32, 3)
    log(f'== {u_path} vs {r_path} ==')
    log(f'unrigged verts={len(pu)} rigged verts={len(pr)}')
    log(f'unrigged bounds min={pu.min(0)} max={pu.max(0)}')
    log(f'rigged bounds   min={pr.min(0)} max={pr.max(0)}')
    for name in ('JOINTS_0', 'WEIGHTS_0'):
        a = gr.accessors[getattr(mr.attributes, name)]
        log(f'rigged {name}: type={a.type} comp={a.componentType} count={a.count}')
    ku, kr = pack_keys(pu), pack_keys(pr)
    ur, inv_r, cnt_r = np.unique(kr, return_inverse=True, return_counts=True)
    log(f'rigged unique cells={len(ur)} max dupes/cell={cnt_r.max()} cells>1 vert={(cnt_r > 1).sum()}')
    isin = np.isin(ku, ur)
    log(f'MATCH RATE: {isin.sum()}/{len(pu)} = {100 * isin.mean():.4f}%  unmatched={int((~isin).sum())}')
    # weight agreement inside duplicated rigged cells
    j = load_acc(r_path, mr.attributes.JOINTS_0, np.uint8, 4)
    w = load_acc(r_path, mr.attributes.WEIGHTS_0, np.uint8, 4)
    # order rigged verts by cell, then check runs with >1 vert for identical (j,w)
    order = np.argsort(kr, kind='stable')
    ks = kr[order]; js = j[order]; ws = w[order]
    # find run boundaries
    bounds = np.flatnonzero(np.r_[True, ks[1:] != ks[:-1], True])
    disagree = 0
    multi = 0
    for a, b in zip(bounds[:-1], bounds[1:]):
        if b - a > 1:
            multi += 1
            if not (np.array_equal(js[a:b], js[a]) and np.array_equal(ws[a:b], ws[a])):
                disagree += 1
    log(f'multi-vert cells checked={multi} cells with DISAGREEING weights={disagree}')
    # weight sums (ubyte normalized: sum should be ~255)
    log(f'rigged WEIGHTS_0 row sums: min={w.sum(1).min()} max={w.sum(1).max()} mean={w.sum(1).mean():.2f}')
    log(f'rigged JOINTS_0 max joint index: {j.max()} (joints in skin: check separately)')
    out.close()

if __name__ == '__main__':
    main()
