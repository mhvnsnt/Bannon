#!/usr/bin/env python3
"""PS-1 correlation pass 1: CASPartTags hashes <-> jtable f13 hashes."""
import struct, json, collections, re
from deep_decode import read_vtable, root_vector, iter_records_raw, u32, raw_fields

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'
WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'

# catalog f13 set (itemId -> hash) + reverse
ts = open('/home/hatch/workspace/bannon-2k26-part-swap/caw2k26-parts.ts').read()
f13_to_item = {}
for m in re.finditer(r'\{ category: "([A-Z_0-9]+)", name: null(?:, partId: (\d+))?, hash: "([0-9a-f]{16})", rec: (\d+) \}', ts):
    cat, pid, h, rec = m.group(1), m.group(2), m.group(3), m.group(4)
    f13_to_item[h] = (cat, pid, rec)
print(f"catalog f13 entries parsed: {len(f13_to_item)}")
# also the PART_HASHES map (itemId -> hash) if present
for m in re.finditer(r'"([^"]+)":\s*"([0-9a-f]{16})"', ts):
    f13_to_item.setdefault(m.group(2), ('MAP', m.group(1), None))

# CASPartTags raw + f10 inner tables
d = open(f'{CAS}/CASPartTags.jsfb', 'rb').read()
vec, count, fid = root_vector(d)

def u32r(raw): return struct.unpack('<I', bytes.fromhex(raw))[0] if raw else None

tags = json.load(open(f'{WD}/casparttags_raw.json'))
# decode f10 inner tables
f10_inner = []
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    inner = []
    if offs[10]:
        fp = tpos + offs[10]
        tgt = fp + u32(d, fp)
        cnt = u32(d, tgt)
        for j in range(cnt):
            ep = tgt + 4 + 4*j
            tp = ep + u32(d, ep)
            _, vl, ol, of = read_vtable(d, tp)
            inner.append({fi: raw.hex() for fi, raw in raw_fields(d, tp, ol, of).items()})
    f10_inner.append(inner)

# f10 inner table shapes/values
print("\nf10 inner table counts:", collections.Counter(len(x) for x in f10_inner))
inner_f = collections.defaultdict(collections.Counter)
for inner in f10_inner:
    for t in inner:
        for fi, hx in t.items():
            inner_f[fi][hx] += 1
for fi in sorted(inner_f, key=int):
    c = inner_f[fi]
    print(f"  inner f{fi}: {len(c)} distinct; top {c.most_common(6)}")

# f0 distribution (category index hypothesis)
f0c = collections.Counter(r['f0']['u8'] for r in tags if 'f0' in r)
print(f"\nf0 (u8) distribution: {sorted(f0c.items())}")

# f4/f5 distributions
for fi in ('f4', 'f5'):
    c = collections.Counter(r[fi]['u32'] for r in tags if fi in r)
    print(f"{fi} (u32): {sorted(c.items())}")
for fi in ('f1', 'f6', 'f7', 'f8'):
    c = collections.Counter(r[fi]['u8'] for r in tags if fi in r)
    print(f"{fi} (u8): {sorted(c.items())}")

# composite-hash tests: f2|f3 in both orders, f9|f2, f2|f9, f3|f9, f9|f3
def comp(lo, hi):
    return f'{hi:08x}{lo:08x}'
tests = {}
for r in tags:
    f2 = r.get('f2', {}).get('u32'); f3 = r.get('f3', {}).get('u32'); f9 = r.get('f9', {}).get('u32')
    combos = {}
    if f2 is not None and f3 is not None:
        combos['f3f2'] = comp(f2, f3)
        combos['f2f3'] = comp(f3, f2)
    if f2 is not None and f9 is not None:
        combos['f9f2'] = comp(f2, f9)
        combos['f2f9'] = comp(f9, f2)
    if f3 is not None and f9 is not None:
        combos['f9f3'] = comp(f3, f9)
        combos['f3f9'] = comp(f9, f3)
    for k, h in combos.items():
        if h in f13_to_item:
            tests.setdefault(k, []).append((r['i'], h, f13_to_item[h]))
print("\ncomposite-hash matches vs catalog f13:")
for k, v in tests.items():
    print(f"  {k}: {len(v)} matches")
    for m in v[:8]: print(f"    tag rec {m[0]} hash {m[1]} -> {m[2]}")
if not tests:
    print("  NONE — no (f2,f3,f9) 64-bit composite matches any catalog f13")

# 32-bit half tests: does f2 or f3 or f9 equal the low/high half of any f13?
lo32 = collections.defaultdict(list); hi32 = collections.defaultdict(list)
for h, item in f13_to_item.items():
    lo32[h[8:]].append((h, item))
    hi32[h[:8]].append((h, item))
for fi in ('f2', 'f3', 'f9'):
    hits = 0
    for r in tags:
        if fi in r:
            hx = f"{r[fi]['u32']:08x}"
            if hx in lo32 or hx in hi32: hits += 1
    print(f"  {fi} as 32-bit half of an f13: {hits}/{sum(1 for r in tags if fi in r)} records")

# f9 grouping: how many distinct f9, group sizes
f9c = collections.Counter(r['f9']['u32'] for r in tags if 'f9' in r)
print(f"\nf9: {len(f9c)} distinct over {sum(f9c.values())} records; "
      f"largest groups: {f9c.most_common(5)}")
# f2 == f9 records?
eq = sum(1 for r in tags if r.get('f2', {}).get('u32') == r.get('f9', {}).get('u32') and 'f2' in r)
print(f"records with f2 == f9: {eq}")
json.dump(f10_inner, open(f'{WD}/casparttags_f10.json', 'w'))
print("wrote casparttags_f10.json")
