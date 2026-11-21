import json, re
from collections import defaultdict

inv = json.load(open('clip_inventory.json'))
# motion-level: name from (v0,r0) clip, else any named clip; takes collected
bymotion = defaultdict(list)
for r in inv:
    bymotion[(r['category'], r['hexid'])].append(r)
motions = {}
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
print('motions:', len(motions), 'named:', sum(1 for m in motions.values() if m['name']))

# clip presence from catalog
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
present = {}  # (cat,hx) -> set of (var,role) with clip file present
for r in inv:
    key = (r['category'], r['hexid'])
    expect = f"{r['variant']:04X}{r['role']:04X}.yanm"
    if key in cm and expect in cm[key]:
        present.setdefault(key, set()).add((r['variant'], r['role']))
print('motions with >=1 clip present:', len(present))
print('clips present (param-described):', sum(len(s) for s in present.values()),
      '/', len(inv))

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
print('FUZZY matches (v4):', len(fuzzy))
for mid, (dn, keys) in sorted(fuzzy.items()):
    det = []
    for k in keys:
        cat, hx = k.split('/')
        npres = len(present.get((cat, hx), set()))
        npar = motions[k]['nclips_param']
        base = (0,0) in present.get((cat,hx), set()) and (0,1) in present.get((cat,hx), set())
        det.append(f"{k} {motions[k]['name']!r} clips {npres}/{npar} baseP1P2={base}")
    print(f'  {mid} <- {dn!r}')
    for d in det: print(f'      {d}')
json.dump({'motions': motions,
           'present': {f"{c}|{h}": sorted([list(x) for x in s]) for (c,h), s in present.items()},
           'fuzzy': {k: {'display': v[0], 'keys': v[1]} for k, v in fuzzy.items()}},
          open('motion_match_v4.json', 'w'), indent=1)
