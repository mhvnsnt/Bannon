import json, glob, os
from hash64 import fnv1a64
from collections import defaultdict

res = json.load(open('key_resolution.json'))
best_cs = {cat: best[1] for cat, (best, total) in res.items()}
resolved = json.load(open('resolved_keys.json'))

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

unres = json.load(open('key_unresolved_mixed.json'))
unres_set = set(r['f13'] for r in unres)
print('unresolved to test:', len(unres_set))

field_hits = defaultdict(int)
newly = {}
for fp in sorted(glob.glob('/home/hatch/workspace/bannon-decrypted/jtable-run/dumps/**/*.jsfb.dump.json', recursive=True)):
    cat = os.path.basename(fp).replace('.jsfb.dump.json', '')
    dd = json.load(open(fp))
    for r in dd.get('records', []):
        hx = get_hex(r.get('f13'))
        if hx not in unres_set:
            continue
        target = int.from_bytes(bytes.fromhex(hx), 'little')
        cs = best_cs.get(cat, cat.lower())
        for fname, fval in r.items():
            if fname.startswith('_'):
                continue
            v = get_u32(fval)
            if v is None or v == 0:
                continue
            if fnv1a64(f'cas_{cs}_{v:05d}'.encode()) == target:
                field_hits[fname] += 1
                newly[hx] = {'cat': cat, 'field': fname, 'id_value': v,
                             'key': f'cas_{cs}_{v:05d}'}
                break
print('newly resolved via other fields:', len(newly))
for f, n in sorted(field_hits.items(), key=lambda x: -x[1]):
    print(f'  {f}: {n}')
json.dump(newly, open('resolved_keys_extra.json', 'w'), indent=0)
print('total resolved would be:', len(resolved) + len(newly), '/', len(resolved) + len(unres_set))
