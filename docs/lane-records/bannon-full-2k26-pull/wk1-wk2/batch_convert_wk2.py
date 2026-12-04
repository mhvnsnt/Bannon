#!/usr/bin/env python3
"""Batch-convert all WK2 wrestler .mdl files (load/e22/*.mdl) to
textured GLBs.

Unlike WK1 (YOBJs in neighbouring slots), each WK2 .mdl contains its
own DUMY, so the converter is driven by DIP path. Output naming:
wk2_<NNN>.glb / wk2_<NNN>_c.glb (the .mdl stem). The YOBJ object name
(obj 0, e.g. 'tenzan') is recorded in the manifest — it identifies
the wrestler directly.

Usage: batch_convert_wk2.py DATA.DIP OUTDIR [--limit N] [--only NAME]
Run on the VM. Writes manifest.json in OUTDIR with per-model stats.
"""
import json, os, sys
sys.path.insert(0, '.')
from dip_extract import parse_table
from yobj_ps2 import YOBJ, convert, find_ymp


def main():
    dip_path, outdir = sys.argv[1], sys.argv[2]
    limit = 0
    only = None
    if '--limit' in sys.argv:
        limit = int(sys.argv[sys.argv.index('--limit') + 1])
    if '--only' in sys.argv:
        only = sys.argv[sys.argv.index('--only') + 1]
    with open(dip_path, 'rb') as f:
        d = f.read()
    hdr, data_start, records = parse_table(d)
    files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
    mdls = []
    for i, (a, b, name, full) in files:
        rel = full[len('root/'):] if full.startswith('root/') else full
        if rel.startswith('load/e22/') and rel.endswith('.mdl'):
            mdls.append(rel)
    mdls.sort()
    print(f'{len(mdls)} .mdl files under load/e22/')
    os.makedirs(outdir, exist_ok=True)
    manifest = {}
    if os.path.exists(os.path.join(outdir, 'manifest.json')):
        manifest = json.load(open(os.path.join(outdir, 'manifest.json')))
    for rel in mdls:
        stem = rel.split('/')[-1][:-4]  # strip .mdl
        name = f'wk2_{stem}'
        if only and only not in name:
            continue
        out = os.path.join(outdir, f'{name}.glb')
        if os.path.exists(out) and manifest.get(name, {}).get('status') == 'ok':
            print(f'SKIP {name} (exists)')
            continue
        print(f'== {name}: {rel}')
        try:
            # object name (wrestler id) before converting
            off, size = find_ymp(d, rel)
            blob = d[off:off + size]
            dy = blob.find(b'DUMY')
            obj0 = None
            if dy >= 0:
                yobj = YOBJ(d, off + dy + 0x10)
                obj0 = yobj.obj_names[0] if yobj.obj_names else None
            tris = convert(dip_path, rel, out)
            manifest[name] = {'rel': rel, 'obj0': obj0, 'tris': tris,
                              'status': 'ok'}
        except Exception as e:
            print(f'  FAILED {name}: {e}')
            manifest[name] = {'rel': rel, 'status': f'FAILED: {e}'}
        json.dump(manifest,
                  open(os.path.join(outdir, 'manifest.json'), 'w'),
                  indent=1)
        if limit and len([v for v in manifest.values()
                          if v.get('status') == 'ok']) >= limit:
            break
    nok = len([v for v in manifest.values() if v.get('status') == 'ok'])
    print(f'done: {nok} ok / {len(manifest)} entries in '
          f'{os.path.join(outdir, "manifest.json")}')


if __name__ == '__main__':
    main()
