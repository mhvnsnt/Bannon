#!/usr/bin/env python3
"""PS-1 scope 2: resolve the 144 Body_Morph u64 hashes against everything in hand."""
import json, re, gzip, collections, os

WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'
regions = json.load(open(f'{WD}/region_hashes.json'))
bmt = json.load(open(f'{WD}/bodymorphtypes.json'))

# target hashes: (source, hash)
targets = {}  # hash -> [sources]
for f, hs in regions.items():
    for j, h in enumerate(hs):
        targets.setdefault(h, []).append(f'{f}[{j}]')
for rec in bmt:
    for j, h in enumerate(rec.get('f0_u64s', [])):
        if h != '0000000000000000':
            targets.setdefault(h, []).append(f"BodyMorphTypes rec{rec['i']}[{j}]")
print(f"target hashes: {len(targets)} distinct "
      f"({sum(len(v) for v in regions.values())} region slots + "
      f"{sum(len(r.get('f0_u64s', [])) for r in bmt) - 13} BMT non-zero)")

# --- source 1: caw2k26-parts.ts CAW2K26_PART_HASHES ---
f13 = {}  # hash -> itemId
ts = open('/home/hatch/workspace/bannon-2k26-part-swap/caw2k26-parts.ts').read()
for m in re.finditer(r'hash: "([0-9a-f]{16})"', ts):
    f13[m.group(1)] = f13.get(m.group(1), 0) + 1
# also the PART_HASHES map form: "itemId": "hash"
for m in re.finditer(r'"([^"]+)":\s*"([0-9a-f]{16})"', ts):
    f13[m.group(2)] = m.group(1)
print(f"catalog f13 hashes: {len(f13)} distinct")
hits = {h: s for h, s in targets.items() if h in f13}
print(f"  direct hits vs catalog f13: {len(hits)}")
for h, s in list(hits.items())[:10]:
    print(f"    {h} <- {s} ; catalog: {f13[h]}")

# --- source 2: BODY_TYPE / HEAD_TYPE f13s (from body_head_type.json) ---
bh = json.load(open(f'{WD}/body_head_type.json'))
extra_f13 = {}
for cat in ('BODY_TYPE', 'HEAD_TYPE'):
    for j, x in enumerate(bh[cat]['f1']['items']):
        hx = x.get('fields', {}).get('13')
        if hx:
            h = bytes.fromhex(hx[:16])[::-1].hex()
            extra_f13[h] = f'{cat}[{j}]'
print(f"BODY/HEAD_TYPE f13 hashes: {len(extra_f13)}")
hits2 = {h: s for h, s in targets.items() if h in extra_f13}
print(f"  direct hits vs BODY/HEAD f13: {len(hits2)}")
for h, s in list(hits2.items())[:10]:
    print(f"    {h} <- {s} ; {extra_f13[h]}")

json.dump({'targets': targets}, open(f'{WD}/hash_targets.json', 'w'), indent=1)
print("wrote hash_targets.json")
