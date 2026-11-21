import json, re
from collections import Counter, defaultdict

inv = json.load(open('clip_inventory.json'))
cat_idx = json.load(open('motion_index.json'))
clips = cat_idx['clips_by_key']
def norm_cat(c):
    c = c.replace('_param','').replace('_mpc','')
    c = c.replace('mot_patch_','patch_').replace('mot_','')
    return c
cm = {}
for k, v in clips.items():
    c, hx = k.split('/', 1)
    cm[(norm_cat(c), hx.upper())] = {x['file'] for x in v}

# dedupe by (cat, hexid, variant, role): check conflicts
groups = defaultdict(list)
for r in inv:
    groups[(r['category'], r['hexid'], r['variant'], r['role'])].append(r)
conflicts = 0
dedup = {}
for k, rows in groups.items():
    names = {(r['yma'], r['name'], r['take']) for r in rows}
    if len(names) > 1:
        conflicts += 1
    dedup[k] = rows[0]
print('dedup clip keys:', len(dedup), 'conflicts (same key, diff name/yma/take):', conflicts)
for k, rows in groups.items():
    names = {(r['yma'], r['name'], r['take']) for r in rows}
    if len(names) > 1:
        print('  CONFLICT', k, names)
        if conflicts > 8: break

# re-verify filename mapping on deduped set
ok = 0; miss = []
for (cat, hx, var, role) in dedup:
    expect = f"{var:04X}{role:04X}.yanm"
    if (cat, hx) in cm and expect in cm[(cat, hx)]:
        ok += 1
    else:
        miss.append((cat, hx, var, role))
print('dedup filename mapping verified:', ok, '/', len(dedup), 'missing:', len(miss))

# motions with base variant (v0) P1+P2 clips present
motions = defaultdict(set)  # (cat,hx) -> set of (var,role) with clip present
for (cat, hx, var, role) in dedup:
    expect = f"{var:04X}{role:04X}.yanm"
    if (cat, hx) in cm and expect in cm[(cat, hx)]:
        motions[(cat, hx)].add((var, role))
base_pair = [k for k, s in motions.items() if (0,0) in s and (0,1) in s]
print('motions with v0 P1+P2 clips present:', len(base_pair))
print('motions with any clip present:', len(motions))

# ambiguous exact matches: take names
fuzzy = json.load(open('fuzzy_matches.json'))
for mid in ['ankle_lock','boston_crab','spear','lariat_takedown','german_suplex','suplex','ddt','powerbomb']:
    print(f'--- {mid} ---')
    for cat, hx, nm in fuzzy[mid]['keys']:
        if nm.lower().rstrip('0123456789 ').strip().lower() != fuzzy[mid]['display'].lower().rstrip():
            pass
        takes = sorted({dedup[k]['take'] for k in dedup if k[0]==cat and k[1]==hx})
        ymas = sorted({dedup[k]['yma'] for k in dedup if k[0]==cat and k[1]==hx})
        nclips = len(motions.get((cat,hx), set()))
        print(f'  {cat}/{hx} {nm!r} clips_present={nclips} takes={takes[:4]}')
json.dump({f"{c}|{h}|{v}|{r}": d for (c,h,v,r), d in dedup.items()}, open('clip_inventory_dedup.json','w'))
