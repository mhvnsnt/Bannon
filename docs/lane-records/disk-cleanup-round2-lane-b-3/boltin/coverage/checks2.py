#!/usr/bin/env python3
"""Small checks: torrent .pck vs catalogs, moveset counts, clip 973 hunt."""
import gzip, json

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
    files = []
    for fe in info[b'files']:
        p = '/'.join(x.decode('utf-8', 'replace') for x in fe[b'path'])
        files.append((p, fe[b'length']))
    return files

files = torrent_files('wwe2k26-gamedrive.torrent')
noncak = [(p, s) for p, s in files if not p.lower().endswith('.cak')]
print("NONPCK-NONCAK:")
for p, s in sorted((p, s) for p, s in noncak if not p.lower().endswith('.pck')):
    print(f"  {s}  {p}")

S = '/home/hatch/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/'
def load(p):
    with gzip.open(p, 'rt') as f:
        d = json.load(f)
    return d.get('files', []) if isinstance(d, dict) else d

pck_cat = {}
for fl in [load('bakedfile00-catalog.json.gz'), load(S + 'bakedfile50-catalog.json.gz')]:
    for x in fl:
        pck_cat[x.get('name')] = x.get('expandedSize')
tor_pck = {p: s for p, s in files if p.lower().endswith('.pck')}
print("PCK-COMPARE catalogued=%d torrent=%d" % (len(pck_cat), len(tor_pck)))
print("  torrent-not-catalogued:", sorted(set(tor_pck) - set(pck_cat)))
print("  catalogued-not-torrent:", sorted(set(pck_cat) - set(tor_pck)))
mm = [(p, pck_cat[p], tor_pck[p]) for p in set(pck_cat) & set(tor_pck) if pck_cat[p] != tor_pck[p]]
print("  mismatches:", len(mm), mm[:3])
print("  bytes cat=%d tor=%d" % (sum(pck_cat.values()), sum(tor_pck.values())))

idx = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/index.json'))
c = idx.get('counts', {})
print("MOVESET-COUNTS:", json.dumps(c)[:900])
print("MOVESET-INDEX-KEYS:", list(idx.keys()))

li = json.load(open('/home/hatch/workspace/bannon-2k26-clip-link/linkage-index.json'))
print("LINKAGE-INDEX:", json.dumps(li)[:700])
