import json, glob, os, sys
sys.path.insert(0, '/home/hatch/workspace/bannon-decrypted/jtable-run')
from decode_jtables import dump_file
from hash64 import fnv1a64
from collections import defaultdict

d = dump_file('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASPartCategories.jsfb')
codes = {}
for r in d['records']:
    f0 = r.get('f0'); f1 = r.get('f1')
    if isinstance(f0, dict) and f0.get('kind') == 'str' and isinstance(f1, dict) and f1.get('kind') == 'str':
        codes[f0['value']] = f1['value']

res = json.load(open('key_resolution.json'))
best_cs = {cat: best[1] for cat, (best, total) in res.items()}

def get_u32(f):
    if isinstance(f, dict):
        v = f.get('value')
        if isinstance(v, dict) and 'u32' in v: return v['u32']
        if isinstance(v, int): return v
    return None

def get_hex(f):
    if isinstance(f, dict):
        v = f.get('value', {})
        if isinstance(v, dict): return v.get('hex')
    return None

r = json.load(open('inputs/island/registries.json'))
reg_f3 = {}
for reg in ('available','purchasable','rewards','dlc'):
    for row in r['cas_parts'].get(reg, []):
        if row.get('part_f3') is not None:
            reg_f3.setdefault(row['f1'], set()).add(row['part_f3'])

# all records
recs = []
for fp in sorted(glob.glob('/home/hatch/workspace/bannon-decrypted/jtable-run/dumps/**/*.jsfb.dump.json', recursive=True)):
    cat = os.path.basename(fp).replace('.jsfb.dump.json', '')
    dd = json.load(open(fp))
    for rec in dd.get('records', []):
        pid = get_u32(rec.get('f0'))
        hx = get_hex(rec.get('f13'))
        if hx:
            recs.append({'cat': cat, 'pid': pid, 'f13': hx, 'idx': rec['_index'],
                         'reg_f3': sorted(reg_f3.get(hx, []))})

resolved = {}
by_method = defaultdict(int)
for rec in recs:
    cs = best_cs.get(rec['cat'], rec['cat'].lower())
    target = int.from_bytes(bytes.fromhex(rec['f13']), 'little')
    ids = {}
    if rec['pid']: ids['f0'] = rec['pid']
    ids['idx'] = rec['idx']
    ids['idx1'] = rec['idx'] + 1
    for i, v in enumerate(rec['reg_f3']):
        ids[f'reg{i}'] = v
    found = None
    for idname, pid in ids.items():
        for pad in (5, 4, 3, 6, 0):
            key = f"cas_{cs}_{pid:0{pad}d}" if pad else f"cas_{cs}_{pid}"
            if fnv1a64(key.encode()) == target:
                found = (key, idname, pad)
                break
        if found: break
    if found:
        resolved[rec['f13']] = {'cat': rec['cat'], 'pid': rec['pid'], 'idx': rec['idx'],
                                'key': found[0], 'id_source': found[1], 'pad': found[2]}
        by_method[(found[1], found[2])] += 1

print(f'mixed resolver: {len(resolved)}/{len(recs)} ({len(resolved)/len(recs):.1%})')
for m, n in sorted(by_method.items(), key=lambda x: -x[1]):
    print(f'  {m}: {n}')
json.dump(resolved, open('resolved_keys.json', 'w'), indent=0)
unres = [rec for rec in recs if rec['f13'] not in resolved]
print('still unresolved:', len(unres))
json.dump(unres, open('key_unresolved_mixed.json', 'w'))
# unresolved by category
uc = defaultdict(int); tc = defaultdict(int)
for rec in recs: tc[rec['cat']] += 1
for rec in unres: uc[rec['cat']] += 1
for cat in sorted(uc, key=lambda c: -uc[c])[:15]:
    print(f'  {cat}: {uc[cat]}/{tc[cat]} unresolved')
