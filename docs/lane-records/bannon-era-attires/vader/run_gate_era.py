#!/usr/bin/env python3
"""Gate runner for the Vader VPW2-era GLB.

Canonical checks from bannon-2k-skinning/converter/verify_gate.py (PR #264):
  A0 indices, A1 structure, A5/A6 normals+winding, A7 skin-complete, A2 UVs.
A3 (source-DDS pixel match) + A4 (parts vs source .mcd): N/A — no .mcd
source; the base Cubist GLB already passed 8/8 as THE_CUBIST's default,
and V4b below proves geometry bytes are identical to that base.
Plus build-specific checks: hidden mask/outfit nodes, underwear recolor
applied (and ONLY that image changed), vector joint-0 weight == 0,
weight sums == 1.0.
Usage: python3 run_gate_era.py
Exit 0 = all applicable checks pass.
"""
import json
import struct
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-2k-skinning/converter')
import verify_gate as vg

ERA = 'out/vader_vpw2_2000.glb'
BASE = 'src/the_cubist_vader_raw_12.glb'


def acc_bytes(js, binary, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    size = {5126: 4, 5123: 2, 5125: 4, 5121: 1, 5122: 2, 5120: 1}[a['componentType']]
    return binary[off:off + a['count'] * ncomp * size]


def img_bytes(js, binary, img):
    bv = js['bufferViews'][img['bufferView']]
    off = bv.get('byteOffset', 0)
    return binary[off:off + bv['byteLength']]


def main():
    js, binary = vg.load_glb(ERA)
    log = []
    vg.check_indices(js, binary, log)
    vg.check_structure(js, binary, log)
    vg.check_normals_winding(js, binary, log)
    vg.check_skin_complete(js, log)
    vg.check_uv_orientation(js, binary, log)

    # V4b: geometry accessor bytes identical to the Cubist base
    sjs, sbin = vg.load_glb(BASE)
    v4b_ok, v4b_detail = True, []
    for mi, m in enumerate(js['meshes']):
        for pi, p in enumerate(m['primitives']):
            sp = sjs['meshes'][mi]['primitives'][pi]
            for attr in ('POSITION', 'NORMAL', 'TEXCOORD_0', 'JOINTS_0', 'WEIGHTS_0'):
                if attr in p['attributes'] and attr in sp['attributes']:
                    if acc_bytes(js, binary, p['attributes'][attr]) != \
                       acc_bytes(sjs, sbin, sp['attributes'][attr]):
                        v4b_ok = False
                        v4b_detail.append(f"{m['name']}.{attr} differs")
            if 'indices' in p and 'indices' in sp:
                if acc_bytes(js, binary, p['indices']) != \
                   acc_bytes(sjs, sbin, sp['indices']):
                    v4b_ok = False
                    v4b_detail.append(f"{m['name']}.indices differ")
    log.append(('V4b-geometry-bytes', v4b_ok,
                'POSITION/NORMAL/TEXCOORD_0/JOINTS_0/WEIGHTS_0/indices identical to base'
                if v4b_ok else '; '.join(v4b_detail)))

    # Build checks: mask + outfit hidden, everything else still referenced
    mesh_idx = {m['name']: i for i, m in enumerate(js['meshes'])}
    hidden_ok = all(not any(n.get('mesh') == mesh_idx[nm] for n in js['nodes'])
                    for nm in ('M_Mask', 'M_Outfit'))
    shown_ok = all(any(n.get('mesh') == mesh_idx[nm] for n in js['nodes'])
                   for nm in ('M_Body', 'M_Head', 'M_Underwear', 'M_Shoes'))
    log.append(('B1-hidden-nodes', hidden_ok and shown_ok,
                'M_Mask+M_Outfit unreferenced; M_Body/M_Head/M_Underwear/M_Shoes referenced'
                if hidden_ok and shown_ok else 'node refs wrong'))

    # Only the underwear image changed vs base
    changed = []
    for i, img in enumerate(js['images']):
        if img_bytes(js, binary, img) != img_bytes(sjs, sbin, sjs['images'][i]):
            changed.append(img.get('name'))
    log.append(('B2-only-underwear-retextured', changed == ['underwear_color'],
                'changed images: %s' % changed))

    # Vector joint-0 weight == 0 on every mesh (inherited from base, re-verified)
    vmax = 0.0
    for m in js['meshes']:
        for p in m['primitives']:
            attrs = p['attributes']
            if 'JOINTS_0' in attrs and 'WEIGHTS_0' in attrs:
                jj = vg.accessor_data(js, binary, attrs['JOINTS_0'])
                ww = vg.accessor_data(js, binary, attrs['WEIGHTS_0'])
                for jrow, wrow in zip(jj, ww):
                    for j, w in zip(jrow, wrow):
                        if j == 0 and w > vmax:
                            vmax = w
    log.append(('B3-vector-weight-zero', vmax == 0.0,
                'max joint-0 weight %.4f' % vmax))

    # Weight sums == 1.0
    worst = 0.0
    for m in js['meshes']:
        for p in m['primitives']:
            attrs = p['attributes']
            if 'WEIGHTS_0' in attrs:
                ww = vg.accessor_data(js, binary, attrs['WEIGHTS_0'])
                for wrow in ww:
                    s = sum(wrow)
                    worst = max(worst, abs(s - 1.0))
    log.append(('B4-weight-sums', worst < 1e-4,
                'max |sum-1| = %.2e' % worst))

    ok = all(cok for _, cok, _ in log)
    print('[%s] vader_vpw2_2000.glb' % ('PASS' if ok else 'FAIL'))
    for cname, cok, detail in log:
        print('    %s %s: %s' % ('ok ' if cok else 'BAD', cname, detail))
    print('A3/A4: N/A (no .mcd source; base GLB passed 8/8 as THE_CUBIST default)')
    sys.exit(0 if ok else 1)


if __name__ == '__main__':
    main()
