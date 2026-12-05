#!/usr/bin/env python3
"""PS-1: CASBodyAdjustments record-order analysis."""
import struct, collections, json
from deep_decode import read_vtable, root_vector, iter_records_raw, u32

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'
d = open(f'{CAS}/CASBodyAdjustments.jsfb', 'rb').read()
vec, count, fid = root_vector(d)

recs = []
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    def val(fi):
        raw = rf.get(fi)
        if raw is None: return None
        if len(raw) >= 4: return u32(raw, 0)
        if len(raw) == 2: return struct.unpack('<H', raw)[0]
        if len(raw) == 1: return raw[0]
        return raw.hex()
    def fval(fi):
        raw = rf.get(fi)
        if raw is None or len(raw) < 4: return None
        return struct.unpack('<f', raw[:4])[0]
    recs.append({'i': i, 'shape': (vlen, olen, len(offs)),
                 'f0': val(0), 'f1': val(1), 'f2': val(2),
                 'f4': fval(4), 'f5': val(5)})

print("first 40 records: idx shape f0 f1 f2 f4 f5")
for r in recs[:40]:
    print(f"  {r['i']:5d} {r['shape']} f0={r['f0']} f1={r['f1']} f2={r['f2']} f4={r['f4']} f5={r['f5']}")
print("last 10 records:")
for r in recs[-10:]:
    print(f"  {r['i']:5d} {r['shape']} f0={r['f0']} f1={r['f1']} f2={r['f2']} f4={r['f4']} f5={r['f5']}")

# f2 vs index: is f2 a cycle of idx?
cyc = collections.Counter()
for r in recs:
    cyc[(r['i'] % 10, r['f2'])] += 1
print("\n(i mod 10) -> f2 mapping (count>0):")
for k in sorted(cyc):
    if cyc[k]: print(f"  i%10={k[0]} f2={k[1]}: {cyc[k]}")

# distinct value sets
for fi in ('f0', 'f1', 'f2'):
    vals = sorted({r[fi] for r in recs if r[fi] is not None})
    print(f"\n{fi}: {len(vals)} distinct: {vals}")

# f4 value distribution (rounded)
f4c = collections.Counter(round(r['f4'], 4) for r in recs if r['f4'] is not None)
print(f"\nf4: {len(f4c)} distinct; top 15: {f4c.most_common(15)}")
print(f"f4 min={min(f4c)} max={max(f4c)}")
non1 = sum(v for k, v in f4c.items() if k != 1.0)
print(f"f4 != 1.0: {non1} records; f4 == 1.0: {f4c[1.0]}")

# f5 presence by shape
print("\nf5 by shape:", collections.Counter((r['shape'], r['f5']) for r in recs))
print("f0 absent by shape:", collections.Counter((r['shape'], r['f0'] is None) for r in recs))

# block structure: runs where (f0,f1) constant?
runs = []
cur = None
for r in recs:
    key = (r['f0'], r['f1'])
    if key != cur:
        runs.append([key, r['i'], r['i']])
        cur = key
    else:
        runs[-1][2] = r['i']
print(f"\n(f0,f1) runs: {len(runs)}")
for run in runs[:40]:
    print(f"  (f0={run[0][0]}, f1={run[0][1]}): idx {run[1]}..{run[2]} len={run[2]-run[1]+1}")
rlens = collections.Counter(run[2]-run[1]+1 for run in runs)
print("run length distribution:", sorted(rlens.items()))

# f0-only runs and f1-only runs
for fi in ('f0', 'f1'):
    runs2 = []
    cur = object()  # sentinel: first record always starts a run
    for r in recs:
        if r[fi] != cur:
            runs2.append([r[fi], r['i'], r['i']]); cur = r[fi]
        else:
            runs2[-1][2] = r['i']
    print(f"\n{fi}-only runs: {len(runs2)}; length dist: {sorted(collections.Counter(x[2]-x[1]+1 for x in runs2).items())[:12]}")
    print(f"  first 15 {fi} runs: {[(x[0], x[1], x[2]) for x in runs2[:15]]}")

json.dump(recs, open('casbodyadjustments_records.json', 'w'))
print("\nwrote casbodyadjustments_records.json")
