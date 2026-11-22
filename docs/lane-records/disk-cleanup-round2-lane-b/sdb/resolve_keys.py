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

def get_u32(f):
    if isinstance(f, dict):
        v = f.get('value', {})
        if isinstance(v, dict): return v.get('u32')
        return v if isinstance(v, int) else None
    return f if isinstance(f, int) else None

def get_hex(f):
    if isinstance(f, dict):
        v = f.get('value', {})
        if isinstance(v, dict): return v.get('hex')
    return None

# registry part_f3 by f13
reg_f3 = {}
r = json.load(open('inputs/island/registries.json'))
for reg in ('available','purchasable','rewards','dlc'):
    for row in r['cas_parts'].get(reg, []):
        if row.get('part_f3') is not None:
            reg_f3.setdefault(row['f1'], set()).add(row['part_f3'])

# all records with f13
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
print('records with f13:', len(recs))

def catstrs(cat):
    name = cat.lower()
    code = codes.get(cat, cat).lower()
    out = {name, code}
    out.add(name + 's')
    out.add(code + 's')
    if name.endswith('s'): out.add(name[:-1])
    if code.endswith('s'): out.add(code[:-1])
    # handle _design -> _designs etc. already covered by +s
    return sorted(out)

def idcands(rec):
    out = {}
    if rec['pid']: out['f0'] = rec['pid']
    out['idx'] = rec['idx']
    out['idx1'] = rec['idx'] + 1
    for i, v in enumerate(rec['reg_f3']):
        out[f'reg{i}'] = v
    return out

# per-category: try all (catstr, id-source, pad) combos, find best
by_cat = defaultdict(list)
for rec in recs:
    by_cat[rec['cat']].append(rec)

results = {}
unresolved = []
for cat, rs in sorted(by_cat.items()):
    best = None
    for cs in catstrs(cat):
        for idname in ('f0', 'idx', 'idx1', 'reg0', 'reg1'):
            for pad in (5, 4, 0):
                n = 0
                for rec in rs:
                    ids = idcands(rec)
                    if idname not in ids:
                        continue
                    pid = ids[idname]
                    key = f"cas_{cs}_{pid:0{pad}d}" if pad else f"cas_{cs}_{pid}"
                    if fnv1a64(key.encode()) == int.from_bytes(bytes.fromhex(rec['f13']), 'little'):
                        n += 1
                if best is None or n > best[0]:
                    best = (n, cs, idname, pad)
    results[cat] = (best, len(rs))
    print(f"{cat}: best {best[0]}/{len(rs)} with cas_{best[1]}_<{best[2]}:{best[3] and str(best[3])+'d' or 'raw'}>")
    # collect unresolved under best combo
    n, cs, idname, pad = best
    for rec in rs:
        ids = idcands(rec)
        ok = False
        if idname in ids:
            pid = ids[idname]
            key = f"cas_{cs}_{pid:0{pad}d}" if pad else f"cas_{cs}_{pid}"
            ok = fnv1a64(key.encode()) == int.from_bytes(bytes.fromhex(rec['f13']), 'little')
        if not ok:
            unresolved.append(rec)

tot_best = sum(v[0][0] for v in results.values())
print(f'\nTOTAL best-combo verified: {tot_best}/{len(recs)} ({tot_best/len(recs):.1%})')
print('unresolved:', len(unresolved))
json.dump(results, open('key_resolution.json', 'w'), indent=1, default=str)
json.dump(unresolved, open('key_unresolved.json', 'w'))
