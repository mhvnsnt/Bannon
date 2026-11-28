#!/usr/bin/env python3
"""Lane (i) PERSONAS — survey all 40 persona groups / 102 charIds.

Joins lane (f)'s character-assembly table (base/attire .mcd FNV-1a 64 hashes)
against all 7 catalogued CAK catalogs (hash field = FNV-1a 64 of lowercase
path), plus the stock audit's per-charId model status and lane (b)'s on-disk
.mcd set. Classifies each persona charId: IN HAND (on disk / catalogued in
bf01/bf03) vs TIER4-GATED (hash unresolved in every catalogued CAK).
"""
import gzip, json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
REF = os.path.join(HERE, 'ref')

def fnv1a64(s):
    h = 0xcbf29ce484222325
    for b in s.encode('utf-8'):
        h ^= b
        h = (h * 0x100000001b3) & 0xFFFFFFFFFFFFFFFF
    return '%016x' % h

# --- 1. catalog hash map: hash -> (cak, path); path map: lower path -> (cak, path) ---
hashmap = {}
pathmap = {}
cak_mcd_counts = {}
for cak in ['bf00', 'bf01', 'bf02', 'bf03', 'bf50', 'bf52', 'bf90']:
    p = os.path.join(REF, f'{cak}-catalog.json.gz')
    if not os.path.exists(p):
        print(f'WARN: missing {p}', file=sys.stderr)
        continue
    d = json.load(gzip.open(p, 'rt'))
    files = d['files'] if isinstance(d, dict) else d
    n_mcd = 0
    for e in files:
        h = e.get('hash')
        name = e.get('name') or e.get('nativeName')
        if not name:
            continue
        if h and h not in hashmap:
            hashmap[h] = (cak, name)
        if name.lower() not in pathmap:
            pathmap[name.lower()] = (cak, name)
        if name.lower().endswith('.mcd'):
            n_mcd += 1
    cak_mcd_counts[cak] = n_mcd
print('catalog hash entries:', len(hashmap), 'path entries:', len(pathmap),
      'mcd counts:', cak_mcd_counts)

# sanity: verify FNV-1a 64 claim on one entry
d = json.load(gzip.open(os.path.join(REF, 'bf01-catalog.json.gz'), 'rt'))
sample = [e for e in d if e.get('name', '').lower().endswith('.mcd')][0]
calc = fnv1a64(sample['name'].lower())
print('FNV check:', sample['name'], '| catalog hash:', sample['hash'],
      '| computed:', calc, '| MATCH' if calc == sample['hash'] else '| MISMATCH')

# --- 2. assembly ---
asm = json.load(open(os.path.join(REF, 'character-assembly.json')))
asm_by_id = {c['charId']: c for c in asm['characters']}
print('assembly chars:', len(asm_by_id))

# --- 3. stock audit ---
audit = json.load(open(os.path.expanduser(
    '~/workspace/bannon-2k26-stock-audit/inventory.json')))
inv = audit['inventory']
groups = audit['persona_groups']
print('persona groups:', len(groups),
      'persona charids:', sum(len(v) for v in groups.values()))

# --- 4. lane (b) on-disk .mcd set (VM list = local set, byte-identical) ---
ondisk = set()
vm_list = os.path.expanduser(
    '~/workspace/bannon-full-2k26-pull/models/vm-mcd-list.txt')
if os.path.exists(vm_list):
    for line in open(vm_list):
        line = line.strip()
        if line:
            ondisk.add(line.lower())
print('on-disk .mcd entries (vm list):', len(ondisk))
# also local mcd-pull dir listing
local_dir = os.path.expanduser('~/workspace/bannon-2k26-models/mcd-pull/all')
local_files = set()
if os.path.isdir(local_dir):
    for root, _, files in os.walk(local_dir):
        for f in files:
            local_files.add(os.path.join(root, f).lower())
print('local mcd-pull files:', len(local_files))

def resolve(h):
    return hashmap.get(h)

rows = []
for gname in sorted(groups):
    for cid in groups[gname]:
        a = inv.get(str(cid), {})
        asm_c = asm_by_id.get(cid)
        attires = asm_c['attires'] if asm_c else []
        base_res, att_res = [], []
        for at in attires:
            # Assembly has TWO shapes: resolved rows carry baseModelMcd (path
            # string); unresolved rows carry baseModelMcdHash (hash string).
            if at.get('baseModelMcd'):
                b = pathmap.get(at['baseModelMcd'].lower())
            else:
                b = resolve(at.get('baseModelMcdHash', ''))
            if at.get('attireMcd'):
                t = pathmap.get(at['attireMcd'].lower())
            else:
                t = resolve(at.get('attireMcdHash', ''))
            base_res.append(b)
            att_res.append(t)
        # on-disk check: any resolved path whose leaf is in the local set
        on_disk_paths = []
        for r in base_res + att_res:
            if r:
                leaf = r[1].split('/')[-1].lower()
                if any(f.endswith('/' + leaf) or f.endswith(leaf) for f in local_files):
                    on_disk_paths.append(r[1])
        n_base_res = sum(1 for b in base_res if b)
        n_att_res = sum(1 for t in att_res if t)
        if attires and n_base_res == len(attires):
            status = 'IN-HAND' if on_disk_paths else 'CATALOGUED (bf01/bf03, not pulled)'
        elif attires and n_base_res > 0:
            status = 'PARTIAL'
        elif attires:
            status = 'TIER4-GATED'
        else:
            status = 'NOT-IN-ASSEMBLY'
        rows.append({
            'group': gname, 'charId': cid,
            'name': a.get('name'), 'slug': a.get('slug'),
            'audit_model': a.get('model'),
            'has_moveset': a.get('has_moveset'),
            'in_assembly': bool(asm_c),
            'n_attires': len(attires),
            'base_resolved': n_base_res,
            'attire_resolved': n_att_res,
            'base_paths': [b[1] if b else None for b in base_res],
            'base_caks': [b[0] if b else None for b in base_res],
            'attire_paths': [t[1] if t else None for t in att_res],
            'on_disk_paths': on_disk_paths,
            'status': status,
        })

json.dump(rows, open(os.path.join(HERE, 'persona-survey.json'), 'w'), indent=1)

# --- summary ---
from collections import Counter
print('\n== STATUS COUNTS ==')
print(Counter(r['status'] for r in rows))
print('in assembly:', sum(1 for r in rows if r['in_assembly']), '/ 102')
print('with moveset:', sum(1 for r in rows if r['has_moveset']), '/ 102')
print('\n== NON-GATED ROWS ==')
for r in rows:
    if r['status'] != 'TIER4-GATED':
        print(r['charId'], r['group'], '|', r['name'], '|', r['status'],
              '| attires:', r['n_attires'], '| base:', r['base_paths'],
              '| audit:', r['audit_model'])
print('\n== NOT-IN-ASSEMBLY ==')
for r in rows:
    if not r['in_assembly']:
        print(r['charId'], r['group'], '|', r['name'], '| audit:', r['audit_model'],
              '| moveset:', r['has_moveset'])
