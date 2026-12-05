#!/usr/bin/env python3
"""PS-1 correlation pass 3: CASFacialParts (112) <-> axel_hatchett morph names (112)."""
import struct, json, collections
from deep_decode import read_vtable, root_vector, iter_records_raw, u32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'
WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'
face = json.load(open(f'{WD}/casfacialparts_raw.json'))
names = json.load(open(f'{WD}/axel_morph_names.json'))

# f0/f1 cross-tab
print("f0 distinct:", sorted({r['f0']['u32'] for r in face if 'f0' in r}))
print("f0 absent:", sum(1 for r in face if 'f0' not in r))
f1vals = collections.Counter(r['f1']['u32'] for r in face)
print("f1 distinct:", {f'{k:08x}': v for k, v in f1vals.items()})
# runs of f1
runs = []
cur = None
for r in face:
    v = r['f1']['u32']
    if v != cur:
        runs.append([v, r['i'], r['i']]); cur = v
    else:
        runs[-1][2] = r['i']
print(f"f1 runs: {len(runs)}")
for run in runs:
    print(f"  f1={run[0]:08x} idx {run[1]}..{run[2]} len={run[2]-run[1]+1}")
# f0 within each f1 run
print("\nf0 values per f1 run:")
for run in runs:
    f0s = [face[i].get('f0', {}).get('u32') for i in range(run[1], run[2]+1)]
    print(f"  f1={run[0]:08x}: f0={f0s}")

# FNV-1a tests: f2 (u64) vs morph names; f1 (u32) vs region names
MASK64 = (1 << 64) - 1; OFF64 = 0xcbf29ce484222325; PRIME64 = 0x100000001b3
MASK32 = (1 << 32) - 1; OFF32 = 0x811c9dc5; PRIME32 = 0x01000193
def fnv64(b):
    h = OFF64
    for x in b: h = ((h ^ x) * PRIME64) & MASK64
    return h
def fnv32(b):
    h = OFF32
    for x in b: h = ((h ^ x) * PRIME32) & MASK32
    return h

f2set = {}
for r in face:
    raw = r['f2']['raw'][:16]  # first 8 bytes (rest is padding)
    h = struct.unpack('<Q', bytes.fromhex(raw))[0]
    f2set[f'{h:016x}'] = r['i']
print(f"\nf2 u64 values: {len(f2set)} distinct")
hits = []
for i, n in enumerate(names):
    if n == '- empty -': continue
    for form, s in {'as-is': n, 'lower': n.lower(), 'upper': n.upper()}.items():
        h = f'{fnv64(s.encode()):016x}'
        if h in f2set:
            hits.append((i, n, form, f2set[h]))
print(f"FNV-1a-64(morph name) vs CASFacialParts f2: {len(hits)} hits")
for h in hits[:20]: print("  ", h)

# f1 (u32) vs region-name hashes
regions = ['Brow', 'Cheek', 'Eye', 'Jaw', 'Lip', 'Mouth', 'Neck', 'Nose', 'Squint',
           'BrowInn', 'BrowMid', 'BrowOut', 'EyeLwr', 'EyeUpr', 'LipCnr', 'LipLwr',
           'LipUpr', 'cLip', 'Face', 'Head', 'forehead', 'brow', 'cheek', 'eye',
           'jaw', 'lip', 'mouth', 'neck', 'nose', 'FACE', 'BROW', 'CHEEK', 'EYE',
           'JAW', 'LIP', 'MOUTH', 'NECK', 'NOSE']
f1set = {r['f1']['u32'] for r in face}
rhits = []
for rn in regions:
    for form, s in {'as-is': rn, 'lower': rn.lower(), 'upper': rn.upper()}.items():
        if fnv32(s.encode()) in f1set:
            rhits.append((rn, form, f'{fnv32(s.encode()):08x}'))
print(f"FNV-1a-32(region name) vs f1: {rhits if rhits else 'NONE'}")

# positional test: if record i <-> morph name i, do f0/f1 patterns align with name groups?
# name-group boundaries (by prefix run)
print("\nmorph-name prefix runs (for comparison with f1 runs):")
nruns = []
cur = None
for i, n in enumerate(names):
    p = n.split('_')[0] if n != '- empty -' else '- empty -'
    if p != cur:
        nruns.append([p, i, i]); cur = p
    else:
        nruns[-1][2] = i
for nr in nruns:
    print(f"  {nr[0]}: idx {nr[1]}..{nr[2]} len={nr[2]-nr[1]+1}")

# decode f3 inner tables
d = open(f'{CAS}/CASFacialParts.jsfb', 'rb').read()
vec, count, fid = root_vector(d)
print("\nf3 inner tables (first 3 records):")
shown = 0
inner_shapes = collections.Counter()
inner_f = collections.defaultdict(collections.Counter)
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    if not offs[3]:
        continue
    fp = tpos + offs[3]
    tgt = fp + u32(d, fp)
    cnt = u32(d, tgt)
    inner = []
    for j in range(cnt):
        ep = tgt + 4 + 4*j
        tp = ep + u32(d, ep)
        _, vl, ol, of = read_vtable(d, tp)
        inner_shapes[(vl, ol, len(of))] += 1
        flds = {fi: raw.hex() for fi, raw in raw_fields(d, tp, ol, of).items()}
        inner.append(flds)
        for fi, hx in flds.items():
            inner_f[fi][hx] += 1
    if shown < 3:
        print(f"  rec {i} count={cnt}: {inner}")
        shown += 1
print("inner shapes:", dict(inner_shapes))
for fi in sorted(inner_f, key=int):
    c = inner_f[fi]
    print(f"  inner f{fi}: {len(c)} distinct; top {c.most_common(6)}")
