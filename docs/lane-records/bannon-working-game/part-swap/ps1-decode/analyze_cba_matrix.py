#!/usr/bin/env python3
"""PS-1: CASBodyAdjustments — the 885-group matrix structure."""
import struct, collections, json
from deep_decode import root_vector, iter_records_raw, u32

CAS = '/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS'
d = open(f'{CAS}/CASBodyAdjustments.jsfb', 'rb').read()
vec, count, fid = root_vector(d)

groups = []  # (f0, f1, [10 f4 weights], [10 f5 flags], [10 shapes])
cur = None
for i, tpos, vlen, olen, offs, rf in iter_records_raw(d, vec, count):
    def uval(fi):
        raw = rf.get(fi)
        if raw is None: return None
        if len(raw) >= 4: return u32(raw, 0)
        if len(raw) == 2: return struct.unpack('<H', raw)[0]
        return raw[0]
    def fval(fi):
        raw = rf.get(fi)
        if raw is None or len(raw) < 4: return None
        return struct.unpack('<f', raw[:4])[0]
    key = (uval(0), uval(1))
    if cur is None or cur[0] != key:
        cur = (key, [], [], [])
        groups.append(cur)
    cur[1].append(fval(4))
    cur[2].append(uval(5))
    cur[3].append((vlen, olen))

print(f"groups: {len(groups)}")
assert all(len(g[1]) == 10 for g in groups), "not all groups are 10"

# f0 values per f1 family
small_f1 = sorted({g[0][1] for g in groups if g[0][1] < 10000})
big_f1 = sorted({g[0][1] for g in groups if g[0][1] >= 10000})
print(f"small f1 ({len(small_f1)}): {small_f1}")
print(f"10000+ f1 ({len(big_f1)}): {big_f1}")
for fam, f1s in (('small', small_f1), ('big', big_f1)):
    f0s = sorted({g[0][0] for g in groups if g[0][1] in f1s}, key=lambda x: (x is not None, x))
    print(f"  f0 values pairing with {fam} f1 ({len(f0s)}): {f0s}")
    # groups per f1
    per = collections.Counter(g[0][1] for g in groups if g[0][1] in f1s)
    print(f"  groups per f1: {sorted(set(per.values()))}")

# diagonal groups (f0 == f1): all weights 1.0?
diag = [g for g in groups if g[0][0] == g[0][1]]
print(f"\ndiagonal groups (f0==f1): {len(diag)}")
non1_diag = [g for g in diag if any(w != 1.0 for w in g[1])]
print(f"  diagonal groups with any weight != 1.0: {len(non1_diag)}")
for g in non1_diag[:5]:
    print(f"    f0=f1={g[0][0]} weights={[round(w,3) for w in g[1]]}")

# f0=None groups: weights
none_groups = [g for g in groups if g[0][0] is None]
print(f"\nf0=None groups: {len(none_groups)}")
non1_none = [(g[0][1], [round(w,3) for w in g[1]]) for g in none_groups if any(w != 1.0 for w in g[1])]
print(f"  with any weight != 1.0: {len(non1_none)}")
for f1, w in non1_none:
    print(f"    f1={f1}: {w}")

# weight pattern: does weight depend on f2 position? per-position non-1.0 counts
pos_non1 = collections.Counter()
for g in groups:
    for j, w in enumerate(g[1]):
        if w != 1.0: pos_non1[j] += 1
print(f"\nnon-1.0 weights by f2 position (j=0..9 -> f2=2..11): {sorted(pos_non1.items())}")

# distinct weight-vectors: how many unique 10-weight patterns?
pats = collections.Counter(tuple(round(w, 4) for w in g[1]) for g in groups)
print(f"\ndistinct 10-weight patterns: {len(pats)}")
print("most common patterns:")
for p, c in pats.most_common(8):
    print(f"  x{c}: {p}")

# groups where ALL weights are 1.0
all1 = [g for g in groups if all(w == 1.0 for w in g[1])]
print(f"\ngroups all-1.0: {len(all1)} / {len(groups)}")
# are all-1.0 groups exactly the diagonal + f0=None/f1=1?
print("all-1.0 group (f0,f1) sample:", [g[0] for g in all1[:20]])

# f5 flag: which groups have f5=1 on all 10? on some?
f5pat = collections.Counter(tuple(1 if x == 1 else 0 for x in g[2]) for g in groups)
print(f"\nf5 patterns (per group, 10 flags): {len(f5pat)} distinct")
for p, c in f5pat.most_common(6):
    print(f"  x{c}: {p}")

# correlation: f5 present iff weight != 1.0?
mismatch = 0
for g in groups:
    for w, f5 in zip(g[1], g[2]):
        has5 = (f5 == 1)
        non1 = (w != 1.0)
        if has5 != non1: mismatch += 1
print(f"\nrecords where (f5==1) != (weight != 1.0): {mismatch} / 8850")

# save group table
out = [{'f0': g[0][0], 'f1': g[0][1],
        'weights': [round(w, 6) for w in g[1]],
        'f5': g[2]} for g in groups]
json.dump(out, open('casbodyadjustments_groups.json', 'w'), indent=1)
print("\nwrote casbodyadjustments_groups.json")
