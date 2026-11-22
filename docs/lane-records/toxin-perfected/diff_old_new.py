#!/usr/bin/env python3
"""diff_old_new.py — prove the re-rig changed ONLY what the Euler fix affects.

Usage: python3 diff_old_new.py <old_rigged.glb> <new_rigged.glb>

Compares: mesh accessor bytes (POSITION/NORMAL/TEXCOORD_0/indices),
JOINTS_0/WEIGHTS_0 bytes, joint names/order, joint TRS, IBM bytes.
Expected: mesh + weights BYTE-IDENTICAL; joint names/order identical;
joint rotations + IBMs DIFFER (the Euler fix); joint translations identical.
"""
import json
import struct
import sys

import numpy as np

GLB_MAGIC = 0x46546C67
CHUNK_JSON = 0x4E4F534A
CHUNK_BIN = 0x004E4942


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


def acc_bytes(js, blob, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    off = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    return blob[off:off + bv['byteLength']]


def main():
    old_p, new_p = sys.argv[1], sys.argv[2]
    jo, bo = read_glb(old_p)
    jn, bn = read_glb(new_p)
    print(f'OLD {old_p}\nNEW {new_p}')

    # mesh + skin accessor bytes per primitive
    def prims(js):
        for m in js['meshes']:
            for p in m['primitives']:
                yield m.get('name'), p
    mesh_same, skin_same = True, True
    for (mo, po), (mn, pn) in zip(prims(jo), prims(jn)):
        for key in ('POSITION', 'NORMAL', 'TEXCOORD_0'):
            if acc_bytes(jo, bo, po['attributes'][key]) != acc_bytes(jn, bn, pn['attributes'][key]):
                mesh_same = False
                print(f'  MESH DIFF {mo} {key}')
        if acc_bytes(jo, bo, po['indices']) != acc_bytes(jn, bn, pn['indices']):
            mesh_same = False
            print(f'  MESH DIFF {mo} indices')
        for key in ('JOINTS_0', 'WEIGHTS_0'):
            if acc_bytes(jo, bo, po['attributes'][key]) != acc_bytes(jn, bn, pn['attributes'][key]):
                skin_same = False
                print(f'  SKIN DIFF {mo} {key}')
    print(f'mesh bytes identical: {mesh_same}')
    print(f'JOINTS_0/WEIGHTS_0 bytes identical: {skin_same}')

    # joint names/order
    oj = jo['skins'][0]['joints']
    nj = jn['skins'][0]['joints']
    on = [jo['nodes'][j].get('name') for j in oj]
    nn = [jn['nodes'][j].get('name') for j in nj]
    print(f'joint names/order identical: {on == nn} (n={len(on)})')

    # joint TRS diffs
    t_same, r_diff, s_same = 0, 0, 0
    for a, b in zip(oj, nj):
        na, nb = jo['nodes'][a], jn['nodes'][b]
        if na.get('translation') == nb.get('translation'):
            t_same += 1
        if na.get('rotation') != nb.get('rotation'):
            r_diff += 1
        if na.get('scale') == nb.get('scale'):
            s_same += 1
    print(f'joint translations identical: {t_same}/{len(oj)}')
    print(f'joint rotations DIFFER: {r_diff}/{len(oj)} (expected: most — the Euler fix)')
    print(f'joint scales identical: {s_same}/{len(oj)}')

    # IBMs
    ibm_o = acc_bytes(jo, bo, jo['skins'][0]['inverseBindMatrices'])
    ibm_n = acc_bytes(jn, bn, jn['skins'][0]['inverseBindMatrices'])
    print(f'IBM bytes identical: {ibm_o == ibm_n} (expected: False — recomputed with ZYX)')

    # materials/images/textures counts
    print(f"materials {len(jo.get('materials', []))} vs {len(jn.get('materials', []))}, "
          f"images {len(jo.get('images', []))} vs {len(jn.get('images', []))}, "
          f"textures {len(jo.get('textures', []))} vs {len(jn.get('textures', []))}")


if __name__ == '__main__':
    main()
