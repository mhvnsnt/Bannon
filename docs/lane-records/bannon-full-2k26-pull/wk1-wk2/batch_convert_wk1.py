#!/usr/bin/env python3
"""Batch-convert all WK1 wrestler YOBJs (chara/000-016) to textured GLBs.

Drives yobj_ps2.py by DUMY DIP offset (from dumy_scan.py logic inline),
because most model YOBJs live in neighbouring table slots (all.tex /
col.pac), not in their own .ymp bytes. Filters to model-sized YOBJs
(meshes >= 8, bones >= 100) to exclude small drama YOBJs.

Output naming: wk1_<slot>.glb where <slot> is the containing table
file's chara dir + stem, e.g. wk1_001_086.glb (chara/001/086.ymp),
wk1_003_all.glb (chara/003/all.tex), wk1_008_col.glb (chara/008/col.pac).
A second YOBJ in the same slot gets _b, _c suffixes.

Usage: batch_convert_wk1.py DATA.DIP OUTDIR [--limit N] [--only NAME]
Run on the VM. Writes manifest.json in OUTDIR with per-model stats.
"""
import bisect, json, os, struct, sys
sys.path.insert(0, '.')
from dip_extract import parse_table
from yobj_ps2 import YOBJ, convert


def scan_dumys(d, data_start, records, prefix='chara/'):
    files = [(i, r) for i, r in sorted(records.items()) if r[0] == 255]
    spans = []
    off = data_start
    for i, (a, b, name, full) in files:
        size = b * 32
        rel = full[len('root/'):] if full.startswith('root/') else full
        spans.append((off, off + size, rel))
        off += size
    starts = [s[0] for s in spans]
    found = []
    i = data_start
    while True:
        j = d.find(b'DUMY', i)
        if j < 0:
            break
        k = bisect.bisect_right(starts, j) - 1
        s, e, rel = spans[k]
        if rel.startswith(prefix):
            base = j + 0x10
            try:
                mc, bc, mtc = struct.unpack_from('<3I', d, base + 0x10)
            except struct.error:
                mc = bc = mtc = 0
            found.append({'dumy': j, 'rel': rel, 'intra': j - s,
                          'meshes': mc, 'bones': bc, 'mats': mtc})
        i = j + 1
    return found


def slot_name(rel):
    """chara/003/all.tex -> 003_all ; chara/001/086.ymp -> 001_086"""
    parts = rel.split('/')
    if len(parts) >= 3 and parts[0] == 'chara':
        stem = parts[2].rsplit('.', 1)[0]
        return f'{parts[1]}_{stem}'
    return rel.replace('/', '_').rsplit('.', 1)[0]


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
    found = scan_dumys(d, data_start, records)
    # wrestler dirs only: chara/000-016 (drama starts at 017)
    models = [f for f in found
              if f['rel'].startswith('chara/00') or
              f['rel'].startswith('chara/01')]
    models = [f for f in models
              if int(f['rel'].split('/')[1]) <= 16]
    models = [f for f in models
              if f['meshes'] >= 8 and f['bones'] >= 100]
    models.sort(key=lambda f: f['dumy'])
    print(f'{len(models)} model YOBJs in chara/000-016')
    os.makedirs(outdir, exist_ok=True)
    manifest = {}
    used = {}
    for f in models:
        base_name = slot_name(f['rel'])
        name = base_name
        if name in used:
            used[base_name] += 1
            name = f'{base_name}_{chr(96 + used[base_name])}'
        else:
            used[base_name] = 1
        if only and only not in name:
            continue
        out = os.path.join(outdir, f'wk1_{name}.glb')
        if os.path.exists(out):
            print(f'SKIP {name} (exists)')
            continue
        print(f'== {name}: DUMY @{f["dumy"]:#x} in {f["rel"]} '
              f'+{f["intra"]:#x} meshes={f["meshes"]} bones={f["bones"]} '
              f'mats={f["mats"]}')
        try:
            tris = convert(dip_path, f'@{f["dumy"]:#x}', out)
            manifest[name] = {'dumy': hex(f['dumy']), 'rel': f['rel'],
                              'intra': f['intra'], 'meshes': f['meshes'],
                              'bones': f['bones'], 'mats': f['mats'],
                              'tris': tris, 'status': 'ok'}
        except Exception as e:
            print(f'  FAILED {name}: {e}')
            manifest[name] = {'dumy': hex(f['dumy']), 'rel': f['rel'],
                              'status': f'FAILED: {e}'}
        json.dump(manifest,
                  open(os.path.join(outdir, 'manifest.json'), 'w'),
                  indent=1)
        if limit and len(manifest) >= limit:
            break
    print(f'done: {len(manifest)} entries in '
          f'{os.path.join(outdir, "manifest.json")}')


if __name__ == '__main__':
    main()
