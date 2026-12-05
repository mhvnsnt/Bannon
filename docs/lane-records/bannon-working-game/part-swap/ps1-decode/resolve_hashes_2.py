#!/usr/bin/env python3
"""PS-1 scope 2b: match the 144 morph hashes against CAK catalog hashes (bf01/02/50/52)."""
import json, gzip, collections

WD = '/home/hatch/workspace/bannon-working-game/part-swap/ps1-decode'
targets = json.load(open(f'{WD}/hash_targets.json'))['targets']
print(f"targets: {len(targets)}")

# also try byte-reversed orientation
rev = {bytes.fromhex(h)[::-1].hex(): h for h in targets}

catalogs = [
    ('bf01', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile01-catalog.json.gz'),
    ('bf02', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile02-catalog.json.gz'),
    ('bf50', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile50-catalog.json.gz'),
    ('bf52', '/home/hatch/workspace/bannon-fenix-stock/bakedfile52-catalog.json.gz'),
    ('bf50-fenix', '/home/hatch/workspace/bannon-fenix-stock/bakedfile50-catalog.json.gz'),
]

results = {}  # target hash -> list of (catalog, name, type)
for name, path in catalogs:
    try:
        d = json.load(gzip.open(path, 'rt'))
    except Exception as e:
        print(f"{name}: ERROR {e}"); continue
    if isinstance(d, dict) and 'files' in d:
        d = d['files']
    n_hash = 0
    hits = 0
    for e in d:
        h = e.get('hash')
        if not h: continue
        n_hash += 1
        if h in targets:
            results.setdefault(h, []).append((name, e.get('name') or e.get('nativeName'), e.get('type')))
            hits += 1
        if h in rev:
            results.setdefault(rev[h], []).append((name + ' [byte-reversed]', e.get('name') or e.get('nativeName'), e.get('type')))
            hits += 1
    print(f"{name}: {len(d)} entries, {n_hash} with hash, {hits} target hits")

print(f"\nresolved targets: {len(results)} / {len(targets)}")
for h, locs in sorted(results.items()):
    print(f"  {h} <- {targets[h]}")
    for loc in locs:
        print(f"      {loc}")

# how many catalog entries are .mcd / jsfb / morph-ish?
json.dump({h: v for h, v in results.items()}, open(f'{WD}/hash_resolution_catalog.json', 'w'), indent=1)
print("\nwrote hash_resolution_catalog.json")
