#!/usr/bin/env python3
"""Parse 2K26 torrents + CAK catalogs for the coverage measurement.
Reads only; prints evidence to stdout."""
import gzip, json, sys

def bdecode(data, i=0):
    c = data[i:i+1]
    if c == b'i':
        j = data.index(b'e', i)
        return int(data[i+1:j]), j + 1
    if c == b'l':
        out, i = [], i + 1
        while data[i:i+1] != b'e':
            v, i = bdecode(data, i)
            out.append(v)
        return out, i + 1
    if c == b'd':
        out, i = {}, i + 1
        while data[i:i+1] != b'e':
            k, i = bdecode(data, i)
            v, i = bdecode(data, i)
            out[k] = v
        return out, i + 1
    j = data.index(b':', i)
    n = int(data[i:j])
    return data[j+1:j+1+n], j + 1 + n

def torrent_files(path):
    with open(path, 'rb') as f:
        t, _ = bdecode(f.read())
    info = t[b'info']
    name = info.get(b'name', b'').decode('utf-8', 'replace')
    files = []
    if b'files' in info:
        for fe in info[b'files']:
            p = '/'.join(x.decode('utf-8', 'replace') for x in fe[b'path'])
            files.append((p, fe[b'length']))
    else:
        files.append((name, info[b'length']))
    return name, files

for tp in ['wwe2k26-gamedrive.torrent', 'wwe2k26-fitgirl.torrent']:
    name, files = torrent_files(tp)
    total = sum(s for _, s in files)
    print(f'== {tp} == root={name} files={len(files)} total_bytes={total} ({total/1e9:.2f} GB)')
    caks = [(p, s) for p, s in files if p.lower().endswith('.cak')]
    print(f'  CAK files in torrent: {len(caks)}')
    for p, s in sorted(caks):
        print(f'    {s:>14,}  {p}')
    noncak = [(p, s) for p, s in files if not p.lower().endswith('.cak')]
    print(f'  non-CAK files: {len(noncaks := noncak)} total={sum(s for _, s in noncak):,}')
    for p, s in sorted(noncaks, key=lambda x: -x[1])[:15]:
        print(f'    {s:>14,}  {p}')

# --- catalogs ---
def load_cat(path):
    with gzip.open(path, 'rt') as f:
        d = json.load(f)
    if isinstance(d, dict):
        return d.get('files', [])
    return d

print()
print('== CATALOGS ==')
SOURCING = '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/'
tot_files, tot_exp, tot_stored = 0, 0, 0
for label, path in [('bf00(new)', 'bakedfile00-catalog.json.gz'),
                    ('bf01(sourcing)', SOURCING + 'bakedfile01-catalog.json.gz'),
                    ('bf01(re-read)', 'bakedfile01-catalog.json.gz'),
                    ('bf02(sourcing)', SOURCING + 'bakedfile02-catalog.json.gz'),
                    ('bf03(sourcing)', SOURCING + 'bakedfile03-catalog.json.gz'),
                    ('bf50(sourcing)', SOURCING + 'bakedfile50-catalog.json.gz'),
                    ('bf52(sourcing)', SOURCING + 'bakedfile52-catalog.json.gz'),
                    ('bf90(new)', 'bakedfile90-catalog.json.gz')]:
    fl = load_cat(path)
    exp = sum(x.get('expandedSize') or 0 for x in fl)
    sto = sum(x.get('storedSize') or 0 for x in fl)
    print(f'  {label}: files={len(fl)} expanded={exp:,} ({exp/1e9:.2f} GB) stored={sto:,}')
    if 'sourcing' in label or '(new)' in label and label.startswith('bf00') or label.startswith('bf90'):
        tot_files += len(fl); tot_exp += exp; tot_stored += sto
print(f'  KNOWN-CATALOG TOTAL (00,01,02,03,50,52,90): files={tot_files} expanded={tot_exp:,} ({tot_exp/1e9:.2f} GB)')

# diff bf01 re-read vs sourcing
a = load_cat(SOURCING + 'bakedfile01-catalog.json.gz')
b = load_cat('bakedfile01-catalog.json.gz')
na = {(x.get('name'), x.get('expandedSize')) for x in a}
nb = {(x.get('name'), x.get('expandedSize')) for x in b}
print(f'  bf01 diff: sourcing-only={len(na-nb)} reread-only={len(nb-na)} identical={na==nb}')

# bf90 detail
f90 = load_cat('bakedfile90-catalog.json.gz')
from collections import Counter
print('  bf90 by folder:', Counter((x.get('name','').split('/')[0]) for x in f90))
print('  bf90 sample names:', [x.get('name') for x in f90[:5]])
print('  bf90 UI sample:', [x.get('name') for x in f90 if x.get('name','').startswith('UI')][:5])
