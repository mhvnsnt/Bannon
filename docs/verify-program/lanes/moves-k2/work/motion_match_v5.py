"""v5: presence with the CORRECTED filename formula (raw digit strings)."""
import json, re
from collections import defaultdict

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
# full yanm path lookup: (cat,hx,file) -> path
path_lookup = {}
for k, v in clips.items():
    c, hx = k.split('/', 1)
    for x in v:
        path_lookup[(norm_cat(c), hx.upper(), x['file'])] = x['path']

def yanm_file(var, role):
    return f"{str(var).zfill(4)}{str(role).zfill(4)}.yanm"

bymotion = defaultdict(list)
for r in inv:
    bymotion[(r['category'], r['hexid'])].append(r)
motions = {}
present = {}
for k, rows in bymotion.items():
    v0r0 = [r for r in rows if r['variant'] == 0 and r['role'] == 0]
    name = v0r0[0]['name'] if v0r0 and v0r0[0]['name'] else ''
    if not name:
        for r in rows:
            if r['name']:
                name = r['name']; break
    takes = sorted({r['take'] for r in rows if r['take']})
    motions[f"{k[0]}/{k[1]}"] = {'category': k[0], 'hexid': k[1], 'name': name,
                                 'takes': takes, 'nclips_param': len(rows)}
    s = set()
    for r in rows:
        if yanm_file(r['variant'], r['role']) in cm.get(k, set()):
            s.add((r['variant'], r['role']))
    present[k] = s
print('motions:', len(motions), 'named:', sum(1 for m in motions.values() if m['name']))
print('clips present:', sum(len(s) for s in present.values()), '/', len(inv))
print('motions with >=1 clip:', sum(1 for s in present.values() if s))
print('motions with v0 P1+P2:', sum(1 for s in present.values() if (0,0) in s and (0,1) in s))
print('motions with ANY complete pair:', sum(1 for s in present.values()
      if any((v,0) in s and (v,1) in s for v,_ in s)))

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
def norm_fuzzy(s):
    s = s.lower()
    s = re.sub(r'\s+\d+$', '', s)
    s = re.sub(r'[^a-z0-9]+', '', s)
    return s
name_to_keys = defaultdict(list)
for key, m in motions.items():
    if m['name']:
        name_to_keys[norm_fuzzy(m['name'])].append(key)
fuzzy = {}
for mid, row in moves.items():
    dn = re.sub(r'[^a-z0-9]+', '', row['DisplayName'].lower())
    if dn in name_to_keys:
        fuzzy[mid] = (row['DisplayName'], name_to_keys[dn])
print('FUZZY matches (v5):', len(fuzzy))
for mid, (dn, keys) in sorted(fuzzy.items()):
    print(f'  {mid} <- {dn!r}')
    for k in keys:
        cat, hx = k.split('/')
        s = present.get((cat, hx), set())
        byvar = defaultdict(set)
        for v, r in s: byvar[v].add(r)
        complete = sorted(v for v, rs in byvar.items() if 0 in rs and 1 in rs)
        print(f"      {k} {motions[k]['name']!r} present {len(s)}/{motions[k]['nclips_param']} complete_pair_variants={complete}")
json.dump({'motions': motions,
           'present': {f"{c}|{h}": sorted([list(x) for x in s]) for (c,h), s in present.items()},
           'fuzzy': {k: {'display': v[0], 'keys': v[1]} for k, v in fuzzy.items()},
           'path_lookup': {f"{c}|{h}|{f}": p for (c,h,f), p in path_lookup.items()}},
          open('motion_match_v5.json', 'w'), indent=1)
