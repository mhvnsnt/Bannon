import json, re
from collections import Counter, defaultdict

idx = json.load(open('motion_index.json'))
motions = idx['motions']; clips = idx['clips_by_key']

def norm_cat(c):
    # '16_param' -> '16'; 'mot_param_patch_p10' -> 'patch_p10'; '16_mpc' -> '16'
    c = c.replace('_param', '').replace('_mpc', '')
    c = c.replace('mot_patch_', 'patch_').replace('mot_', '')
    return c

# param motions keyed by (normcat, hexid) — check collisions
pm = {}
collisions = []
for k, v in motions.items():
    cat, hexid = k.split('/', 1)
    nk = (norm_cat(cat), hexid.upper())
    if nk in pm and pm[nk].get('name') != v.get('name'):
        collisions.append((nk, pm[nk].get('name'), v.get('name')))
    pm.setdefault(nk, v)
print('param motions (norm keys):', len(pm), 'name collisions:', len(collisions))
for c in collisions[:10]: print('  COLLISION', c)

# clips keyed by (normcat, hexid)
cm = defaultdict(list)
for k, v in clips.items():
    cat, hexid = k.split('/', 1)
    cm[(norm_cat(cat), hexid.upper())].extend(v)
print('clip motion dirs (norm keys):', len(cm))

# join
joined = set(pm) & set(cm)
print('joined motions (param+clip):', len(joined))
print('param-only:', len(set(pm) - set(cm)), 'clip-only:', len(set(cm) - set(pm)))
print('param categories:', Counter(k[0] for k in pm))
print('clip categories:', Counter(k[0] for k in cm))

# named motions among joined
named = {k: pm[k]['name'] for k in joined if pm[k].get('name')}
print('joined + named:', len(named))

# match against DataTable display names
dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
print('DT moves:', len(moves))

def norm(s):
    return re.sub(r'[^a-z0-9]+', '', s.lower())

name_to_keys = defaultdict(list)
for k, n in named.items():
    name_to_keys[norm(n)].append(k)

exact = {}
for mid, row in moves.items():
    dn = norm(row['DisplayName'])
    if dn in name_to_keys:
        exact[mid] = (row['DisplayName'], name_to_keys[dn])
print('EXACT display-name matches:', len(exact))
for mid, (dn, keys) in sorted(exact.items()):
    print(f'  {mid} <- {dn!r} @ {keys}')

# also try: 2K name variants — strip trailing numbers? show sample of named motions
print()
print('sample named motions:', sorted(set(named.values()))[:40])
json.dump({'exact': {k: {'display': v[0], 'keys': [list(x) for x in v[1]]} for k, v in exact.items()}},
          open('exact_matches.json', 'w'), indent=1)
