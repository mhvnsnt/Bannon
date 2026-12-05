#!/usr/bin/env python3
"""PS-1: per-category record counts for all 54 jtables (root f0=u8 cat, f1=records)."""
import struct, json, os, glob, collections
from deep_decode import read_vtable, u32

CAS1 = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/jtables'
CAS2 = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile02-CAS/jtables'

def jtable_counts(fn):
    d = open(fn, 'rb').read()
    root_off = u32(d, 0)
    _, _, _, offs = read_vtable(d, root_off)
    out = {'file': os.path.basename(fn), 'size': len(d), 'file_id': d[4:8].decode('latin1'),
           'root_offs': offs}
    present = sorted(o for o in offs if o)
    for fi, fo in enumerate(offs):
        if fo == 0:
            continue
        fp = root_off + fo
        idx = present.index(fo)
        nxt = present[idx + 1] if idx + 1 < len(present) else None
        width = (nxt - fo) if nxt else None
        if width == 1:
            out[f'f{fi}_u8'] = d[fp]
            continue
        u = u32(d, fp)
        tgt = fp + u
        if 0 < u < len(d) and tgt + 4 <= len(d):
            cnt = u32(d, tgt)
            if 0 < cnt <= 100000 and tgt + 4 + 4 * cnt <= len(d):
                out[f'f{fi}_vec_count'] = cnt
            else:
                out[f'f{fi}_u32'] = u
        else:
            out[f'f{fi}_u32'] = u
    return out

results = {}
for fn in sorted(glob.glob(f'{CAS2}/*.jsfb')) + sorted(glob.glob(f'{CAS1}/*.jsfb')):
    if os.path.basename(fn).startswith('_'):
        continue
    try:
        r = jtable_counts(fn)
    except Exception as e:
        r = {'file': os.path.basename(fn), 'error': str(e)}
    results[os.path.basename(fn)[:-5]] = r
    print(f"{r['file']:28s} id={r.get('file_id')} size={r.get('size')} "
          f"cat_u8={r.get('f0_u8')} recs={r.get('f1_vec_count')} f2vec={r.get('f2_vec_count')} "
          f"{r.get('error', '')}")

total = sum(r.get('f1_vec_count') or r.get('f0_vec_count') or 0 for r in results.values())
print(f"\ntotal records (f1_vec_count + CASTextures/SkinColors f0): {total}")
json.dump(results, open('jtable_counts.json', 'w'), indent=1)
print("wrote jtable_counts.json")
