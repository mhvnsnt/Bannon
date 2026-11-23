#!/usr/bin/env python3
"""Run the permanent verification gate (A0/A1/A2/A5/A6/A7) on the
retargeted Locomotive GLBs, importing the check functions from the
skinning converter's verify_gate.py (PR #264's gate — the canonical
one). A3 (source-DDS pixel match) and A4 (parts vs source .mcd) are
NOT applicable here: this lane retargets GLBs, it has no .mcd sources
— the geometry/textures are byte-identical to the wave-3h GLBs that
already passed A3/A4, proven by the V4b check below.

A2 (UV orientation) needs an M_Body mesh by name: the .pac GLBs use
JBOY subNN names, so A2 is N/A for them (UVs are byte-identical to
the 3h GLBs + the renders are look-checked).

Usage: python3 run_gate.py [glb_dir] [src_dir]
Defaults: rigged/ glbs/ next to this script's workdir.
Exit 0 = all applicable checks pass on all 7.
"""
import glob, json, os, struct, sys

sys.path.insert(0, '/home/hatch/workspace/bannon-2k-skinning/converter')
import verify_gate as vg

WORK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GLB_DIR = sys.argv[1] if len(sys.argv) > 1 else os.path.join(WORK, 'rigged')
SRC_DIR = sys.argv[2] if len(sys.argv) > 2 else os.path.join(WORK, 'glbs')


def acc_bytes(js, binary, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[a['type']]
    size = {5126: 4, 5123: 2, 5125: 4, 5121: 1}[a['componentType']]
    return binary[off:off + a['count'] * ncomp * size]


def main():
    files = sorted(glob.glob(os.path.join(GLB_DIR, '*.glb')))
    all_ok = True
    for path in files:
        name = os.path.basename(path)
        src_path = os.path.join(SRC_DIR, name)
        js, binary = vg.load_glb(path)
        log = []
        vg.check_indices(js, binary, log)
        vg.check_structure(js, binary, log)
        vg.check_normals_winding(js, binary, log)
        vg.check_skin_complete(js, log)
        # A2: only meaningful with an M_Body mesh
        names = [m['name'] for m in js.get('meshes', [])]
        has_body = any(n.lower() in ('m_body', 'm_body2', 'body')
                       for n in names)
        if has_body:
            vg.check_uv_orientation(js, binary, log)
        else:
            log.append(('A2-uv-orientation', True,
                        'N/A — JBOY subNN names (no M_Body); UVs '
                        'byte-identical to wave-3h GLB, renders look-checked'))
        # V4b: geometry accessor bytes identical to the source GLB
        sjs, sbin = vg.load_glb(src_path)
        v4b_ok = True
        v4b_detail = []
        for mi, m in enumerate(js['meshes']):
            for pi, p in enumerate(m['primitives']):
                sp = sjs['meshes'][mi]['primitives'][pi]
                for attr in ('POSITION', 'NORMAL', 'TEXCOORD_0'):
                    if attr in p['attributes'] and attr in sp['attributes']:
                        if acc_bytes(js, binary, p['attributes'][attr]) != \
                           acc_bytes(sjs, sbin, sp['attributes'][attr]):
                            v4b_ok = False
                            v4b_detail.append(f'{m["name"]}.{attr} differs')
                if 'indices' in p and 'indices' in sp:
                    if acc_bytes(js, binary, p['indices']) != \
                       acc_bytes(sjs, sbin, sp['indices']):
                        v4b_ok = False
                        v4b_detail.append(f'{m["name"]}.indices differ')
        log.append(('V4b-geometry-bytes', v4b_ok,
                    'POSITION/NORMAL/TEXCOORD_0/indices identical to src'
                    if v4b_ok else '; '.join(v4b_detail)))
        ok = all(cok for _, cok, _ in log)
        all_ok = all_ok and ok
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in log:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
    print(f"GATE {'PASS' if all_ok else 'FAIL'}: {len(files)} GLBs")
    sys.exit(0 if all_ok else 1)


if __name__ == '__main__':
    main()
