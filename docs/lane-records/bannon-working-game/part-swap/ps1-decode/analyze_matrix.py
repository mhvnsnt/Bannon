#!/usr/bin/env python3
"""PS-1: decode BodyTypeMatrixData inner vec_tables + BodyMorphTypes + region files."""
import struct, collections, json
from deep_decode import read_vtable, root_vector, iter_records_raw, u32, i32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'

def decode_inner_vec(d, tpos, fo):
    """Follow a uoffset field to a vector of tables; return list of raw-field dicts."""
    fp = tpos + fo
    u = u32(d, fp)
    tgt = fp + u
    cnt = u32(d, tgt)
    out = []
    for j in range(cnt):
        epos = tgt + 4 + 4*j
        tp = epos + u32(d, epos)
        try:
            _, vlen, olen, offs = read_vtable(d, tp)
        except Exception:
            out.append({'error': 'vtable'}); continue
        out.append({'vlen': vlen, 'olen': olen, 'nfields': len(offs),
                    'fields': {fi: raw.hex() for fi, raw in raw_fields(d, tp, olen, offs).items()}})
    return cnt, out

# ---- BodyTypeMatrixData ----
print("=" * 78)
print("BodyTypeMatrixData.jsfb")
d = open(f'{CAS}/BodyTypeMatrixData.jsfb', 'rb').read()
vec, count, fid = root_vector(d)
print(f"records={count} id={fid}")
matrix = []
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    f0raw = rf.get(0)
    f0 = u32(f0raw, 0) if f0raw and len(f0raw) >= 4 else None
    cnt, inner = decode_inner_vec(d, tpos, offs[1]) if len(offs) > 1 and offs[1] else (0, [])
    matrix.append({'i': i, 'f0': f0, 'inner_count': cnt, 'inner': inner})
    shapes = collections.Counter((x.get('vlen'), x.get('olen'), x.get('nfields')) for x in inner)
    print(f"  rec {i}: f0={f0} inner_vec_count={cnt} inner_shapes={dict(shapes)}")
json.dump(matrix, open('bodytypematrix.json', 'w'), indent=1)

# Show full inner fields of first 3 records
for m in matrix[:3]:
    print(f"  --- rec {m['i']} f0={m['f0']} inner tables:")
    for j, t in enumerate(m['inner']):
        print(f"      [{j}] vlen={t['vlen']} olen={t['olen']} fields={t['fields']}")

# Collect all inner-table field value sets
inner_f = collections.defaultdict(collections.Counter)
for m in matrix:
    for t in m['inner']:
        for fi, hx in t['fields'].items():
            inner_f[fi][hx] += 1
print("  inner field value distributions:")
for fi in sorted(inner_f, key=lambda x: int(x)):
    c = inner_f[fi]
    print(f"    inner f{fi}: {len(c)} distinct; top: {c.most_common(8)}")
