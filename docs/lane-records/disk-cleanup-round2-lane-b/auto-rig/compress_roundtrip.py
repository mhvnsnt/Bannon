#!/usr/bin/env python3
"""compress_roundtrip.py — compress rigged outputs with gltfpack -c -vpf -vtf -vnf (meshopt, float attributes) and
prove the compressed files still carry the exact rig.

Why compress: the Git Data API blob limit is 100 MB and base64 inflates by
4/3, so a 74–88 MB plain GLB is at/over the limit (Vain plain ~88 MB ->
~117 MB base64). gltfpack -c (meshopt, NO quantization) brings them to
~27–30 MB.

Why -c and NOT -cc: gltfpack -cc's quantization RESTRUCTURES the file — it
inserts a dequantization node (scale+translation) above the mesh, moves the
mesh node, and re-expresses the IBMs for quantized integer coordinates (the
rotation part scales by ~1e-4). The -cc file is still valid glTF and still
skins correctly, but the rig is no longer verifiable by verbatim comparison
(R2 fails with max_diff ~1.0 — a re-expression, not corruption). -c
(meshopt only) preserves the nodes, IBMs, and weights exactly, so the
round-trip test below proves the compressed file carries the identical rig,
and ~28 MB still fits the blob limit comfortably (base64 ~37 MB).

NOTE: plain `-c` STILL quantizes (gltfpack 1.3 quantizes by default) — the
flags `-vpf -vtf -vnf` are what disable quantization and keep positions,
texcoords, and normals as floats. With `-c -vpf -vtf -vnf` the round trip
is EXACT: positions bit-identical, IBM max diff 0.0, root matrix identical
(verified on Cain 2026-11-21). Without the -vf flags, R2 fails (max_diff
0.9999) and the rest-skinning check shows an ~11% scale inconsistency.

Usage:
  python3 compress_roundtrip.py <plain_out.glb> <compressed.glb> <rt_decoded.glb>

Steps:
  1. gltfpack -c -vpf -vtf -vnf plain -> compressed
  2. gltfpack decode (NOT gltf-transform: decode_plain.mjs produces NaN
     POSITIONs on meshopt+quantized files — see TOOL.md) compressed ->
     rt_decoded (plain again)
  3. Compare rt_decoded vs plain:
     R1  vertex count (gltfpack may weld duplicates — report, tolerate <=0.1%)
     R2  IBM matrices EXACT (max diff 0 — meshopt is lossless for MAT4)
     R3  joint names + order EXACT
     R4  weights/joints: nearest-position match (<=1 mm); mismatch rate of
         (joints, weights) tuples must be 0 — quantization moves positions
         ~0.1 mm, far below the match radius
     R5  positions: nearest-match distance p99 <= 1 mm
  Any R2/R3/R4 failure = the compressed file is NOT landable.
"""
import json
import struct
import subprocess
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942
GLTFPACK = '/home/hatch/workspace/bin/gltfpack'


def read_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == GLB_MAGIC, f'{path}: not a GLB'
    jlen, jtype = struct.unpack('<II', data[12:20])
    assert jtype == CHUNK_JSON
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        assert btype == CHUNK_BIN
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, acc_idx, dtype, comps):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    n = acc['count'] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(-1, comps).copy()


def acc_mat4(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    return np.frombuffer(blob, dtype=np.float32, count=acc['count'] * 16,
                         offset=off).reshape(-1, 4, 4).copy()


def main():
    plain_path, comp_path, rt_path = sys.argv[1:4]
    fails = []

    def check(name, ok, detail=''):
        print(f"{'PASS' if ok else 'FAIL'}  {name}  {detail}")
        if not ok:
            fails.append(name)

    print(f'== compress {plain_path} -> {comp_path}')
    r = subprocess.run([GLTFPACK, '-c', '-vpf', '-vtf', '-vnf',
                        '-i', plain_path, '-o', comp_path],
                       capture_output=True, text=True, timeout=1200)
    if r.returncode != 0:
        print('gltfpack FAILED:', r.stdout[-2000:], r.stderr[-2000:])
        sys.exit(1)
    import os
    print(f'compressed: {os.path.getsize(plain_path)} -> {os.path.getsize(comp_path)} B '
          f'({100 * os.path.getsize(comp_path) / os.path.getsize(plain_path):.1f}%)')

    print(f'== decode {comp_path} -> {rt_path} (gltfpack — gltf-transform '
          f'produces NaN positions on meshopt files, see TOOL.md)')
    r = subprocess.run([GLTFPACK, '-i', comp_path, '-o', rt_path,
                        '-vpf', '-vtf', '-vnf'],
                       capture_output=True, text=True, timeout=1200)
    if r.returncode != 0:
        print('decode FAILED:', r.stdout[-2000:], r.stderr[-2000:])
        sys.exit(1)

    jp, bp = read_glb(plain_path)
    jr, br = read_glb(rt_path)
    mp = jp['meshes'][0]['primitives'][0]
    mr = jr['meshes'][0]['primitives'][0]
    p_plain = acc_data(jp, bp, mp['attributes']['POSITION'], np.float32, 3)
    p_rt = acc_data(jr, br, mr['attributes']['POSITION'], np.float32, 3)

    # R1: vertex count
    dn = abs(len(p_plain) - len(p_rt))
    check('R1 vertex count', dn <= 0.001 * len(p_plain),
          f'plain={len(p_plain)} rt={len(p_rt)} diff={dn}')

    # R2: IBM exact
    ibm_p = acc_mat4(jp, bp, jp['skins'][0]['inverseBindMatrices'])
    ibm_r = acc_mat4(jr, br, jr['skins'][0]['inverseBindMatrices'])
    md = float(np.abs(ibm_p - ibm_r).max()) if ibm_p.shape == ibm_r.shape else float('inf')
    check('R2 IBM exact', md == 0.0, f'max_diff={md} shape={ibm_r.shape}')

    # R3: joint names/order exact
    np_ = [jp['nodes'][j].get('name') for j in jp['skins'][0]['joints']]
    nr = [jr['nodes'][j].get('name') for j in jr['skins'][0]['joints']]
    check('R3 joint names/order', np_ == nr, f'joints={len(nr)}')

    # R4/R5: nearest-position match of weights/joints + positions
    # NOTE (2026-11-21): the plain files contain DUPLICATE positions — two
    # verts at identical coordinates whose weights differ by 1 unit
    # (e.g. vain_a1 plain 515870 [229,26] vs 479538 [230,25] at the same
    # point). A k=1 nearest query can pick the wrong twin, so R4 matches
    # against the k=5 nearest and counts a mismatch only if NONE matches.
    from scipy.spatial import cKDTree
    tree = cKDTree(p_plain.astype(np.float64))
    d, idx = tree.query(p_rt.astype(np.float64), k=1)
    p99 = float(np.percentile(d, 99))
    check('R5 positions (nearest p99)', p99 <= 0.001, f'p99={p99 * 1000:.3f} mm max={d.max() * 1000:.3f} mm')
    j_plain = acc_data(jp, bp, mp['attributes']['JOINTS_0'], np.uint8, 4)
    w_plain = acc_data(jp, bp, mp['attributes']['WEIGHTS_0'], np.uint8, 4)
    j_rt = acc_data(jr, br, mr['attributes']['JOINTS_0'], np.uint8, 4)
    w_rt = acc_data(jr, br, mr['attributes']['WEIGHTS_0'], np.uint8, 4)
    ok_d = d <= 0.001
    d5, idx5 = tree.query(p_rt.astype(np.float64), k=5)
    match_any = np.zeros(len(p_rt), dtype=bool)
    for k in range(5):
        same = ((j_rt == j_plain[idx5[:, k]]) & (w_rt == w_plain[idx5[:, k]])).all(1)
        match_any |= same & (d5[:, k] <= 0.001)
    mism = int((~match_any & ok_d).sum())
    check('R4 weights/joints by position', mism == 0,
          f'mismatched verts={mism}/{len(p_rt)} (of {int(ok_d.sum())} matched <=1mm, k=5)')

    print(f'\nRESULT: {"ALL PASS" if not fails else "FAILURES: " + ",".join(fails)}')
    sys.exit(0 if not fails else 1)


if __name__ == '__main__':
    main()
