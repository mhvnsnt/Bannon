#!/usr/bin/env python3
"""Join CharacterMapping/CostumesTable hashes to CAK catalog paths.

Proven: CharacterMapping f3-f8 are FNV-1a 64 of LOWERCASED asset paths
(e.g. characters/1025_cody_rhodes/basemodel/basemodel.mcd).
This script builds the path->hash index over all 7 known catalogs and
labels every hash field by the path pattern it resolves to.
"""
import json, gzip, collections, os

CATALOGS = [
    ('bf00', '/home/hatch/workspace/bannon-2k26-boltin/coverage/bakedfile00-catalog.json.gz'),
    ('bf01', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile01-catalog.json.gz'),
    ('bf02', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile02-catalog.json.gz'),
    ('bf03', '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfile03-catalog.json.gz'),
    ('bf50', '/home/hatch/workspace/bannon-fitgirl-unpack/catalogs/bakedfile50-catalog.json.gz'),
    ('bf52', '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfile52-catalog.json.gz'),
    ('bf90', '/home/hatch/workspace/bannon-2k26-boltin/coverage/bakedfile90-catalog.json.gz'),
]

def fnv1a64(s):
    h = 14695981039346656037
    for b in s.encode('utf-8'):
        h ^= b
        h = (h * 1099511628211) & 0xFFFFFFFFFFFFFFFF
    return h

def fnv1a32(s):
    h = 2166136261
    for b in s.encode('utf-8'):
        h ^= b
        h = (h * 16777619) & 0xFFFFFFFF
    return h

def I(v):
    if isinstance(v, dict):
        return v.get('i')
    return v

def load_paths():
    idx = {}  # fnv1a64(lower path) -> (cak, path)
    idx32 = {}  # fnv1a32(lower path) -> (cak, path)
    n = 0
    for cak, fn in CATALOGS:
        d = json.load(gzip.open(fn, 'rt'))
        files = d['files'] if isinstance(d, dict) else d
        for e in files:
            name = e.get('name') or e.get('nativeName')
            if not name:
                continue
            n += 1
            low = name.lower()
            idx.setdefault(fnv1a64(low), (cak, name))
            idx32.setdefault(fnv1a32(low), (cak, name))
    return idx, idx32, n

def main():
    idx, idx32, n = load_paths()
    print(f'catalog paths indexed: {n} ({len(idx)} distinct fnv1a64)')
    base = os.path.dirname(os.path.abspath(__file__))
    cm = json.load(open(os.path.join(base, '..', 'dumps', 'Characters',
                                     'CharacterMapping.jsfb.dump.json')))['records']
    ct = json.load(open(os.path.join(base, '..', 'dumps', 'Characters',
                                     'CostumesTable.jsfb.dump.json')))['records']
    # per-field resolution
    for f in ['f3', 'f4', 'f5', 'f6', 'f7', 'f8']:
        pats = collections.Counter()
        hit = miss = absent = 0
        for r in cm:
            v = I(r.get(f))
            if v is None:
                absent += 1
                continue
            m = idx.get(v)
            if m:
                hit += 1
                # pattern: strip char folder + filename stem
                p = m[1]
                parts = p.split('/')
                if len(parts) >= 3 and parts[0] == 'Characters':
                    pats[f'Characters/<char>/{parts[2]}/{parts[-1].split(".")[-1]}'] += 1
                else:
                    pats['/'.join(parts[:-1]) + '/*.' + parts[-1].split('.')[-1]] += 1
            else:
                miss += 1
        print(f'CM {f}: hit={hit} miss={miss} absent={absent}')
        for p, c in pats.most_common(12):
            print(f'    {c:5d}  {p}')
    # f1 (u32): try fnv1a32 of paths + folder names + basenames
    hit32 = miss32 = 0
    pat32 = collections.Counter()
    for r in cm:
        v = I(r.get('f1'))
        m = idx32.get(v)
        if m:
            hit32 += 1
            pat32[m[1].split('/')[-1][:40]] += 1
        else:
            miss32 += 1
    print(f'CM f1 fnv1a32(path): hit={hit32} miss={miss32} {pat32.most_common(5)}')
    # f1 vs costume folder names: characters/<id>_<name>/<attire>/
    # build folder-name index
    folder32 = {}
    for h, (cak, p) in idx32.items():
        pass
    # CostumesTable f0 join to CM f1 already known (793/796). Check CT f0
    # against fnv1a32 of attire folder names.
    print(f'CT rows: {len(ct)}')
    return idx, cm, ct

if __name__ == '__main__':
    main()
