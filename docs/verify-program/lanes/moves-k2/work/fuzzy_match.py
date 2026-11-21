import json, re
from collections import Counter, defaultdict

idx = json.load(open('motion_index.json'))
motions = idx['motions']; clips = idx['clips_by_key']
def norm_cat(c):
    c = c.replace('_param', '').replace('_mpc', '')
    c = c.replace('mot_patch_', 'patch_').replace('mot_', '')
    return c
pm = {}
for k, v in motions.items():
    cat, hexid = k.split('/', 1)
    pm.setdefault((norm_cat(cat), hexid.upper()), v)
cm = defaultdict(list)
for k, v in clips.items():
    cat, hexid = k.split('/', 1)
    cm[(norm_cat(cat), hexid.upper())].extend(v)

# category semantics: sample names per category
bycat = defaultdict(list)
for (cat, hx), v in pm.items():
    if v.get('name'): bycat[cat].append(v['name'])
for cat in sorted(bycat):
    print(f'--- cat {cat} ({len(bycat[cat])} named) ---')
    print('   ', '; '.join(sorted(set(bycat[cat]))[:12]))

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}

def norm(s):
    return re.sub(r'[^a-z0-9]+', '', s.lower())
def norm_fuzzy(s):
    # strip trailing numbers / variant suffixes: 'German Suplex 1' -> 'germansuplex'
    s = s.lower()
    s = re.sub(r'\s+\d+$', '', s)
    s = re.sub(r'\s+0\d$', '', s)
    s = re.sub(r'[^a-z0-9]+', '', s)
    return s

name_to_keys = defaultdict(list)
for (cat, hx), v in pm.items():
    if v.get('name'):
        name_to_keys[norm_fuzzy(v['name'])].append((cat, hx, v['name']))

fuzzy = {}
for mid, row in moves.items():
    dn = norm(row['DisplayName'])
    if dn in name_to_keys:
        fuzzy[mid] = (row['DisplayName'], name_to_keys[dn])
print()
print('FUZZY matches (trailing-number-stripped):', len(fuzzy))
for mid, (dn, keys) in sorted(fuzzy.items()):
    print(f'  {mid} <- {dn!r}')
    for cat, hx, nm in keys:
        nclips = len(cm.get((cat, hx), []))
        print(f'      cat {cat} {hx} {nm!r} clips={nclips}')
json.dump({k: {'display': v[0], 'keys': [[c, h, n] for c, h, n in v[1]]} for k, v in fuzzy.items()},
          open('fuzzy_matches.json', 'w'), indent=1)
