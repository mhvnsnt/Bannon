#!/usr/bin/env python3
"""Our 209 names, library k26 coverage, Kinshasa check, name-pass state."""
import json, os, glob

W = '/home/hatch/workspace/moveset-variants'

# 1. Our 209 display names
r = json.load(open('/home/hatch/workspace/moveset-creator-v2/app/data/roster.json'))
names = [(w['id'], w.get('name')) for w in r['wrestlers']]
open(W + '/our209_names.txt', 'w').write('\n'.join(f'{i}\t{n}' for i, n in names))
print('209 names saved. Sample:')
for i, n in names[:15]:
    print(' ', i, '|', n)

# 2. Library k26 coverage
lib = json.load(open('/home/hatch/workspace/moveset-creator-v2/app/data/library.json'))['moves']
k26_ids = set()
games = {}
for slug, e in lib.items():
    games[e.get('g')] = games.get(e.get('g'), 0) + 1
    if e.get('k26') is not None:
        k26_ids.add(e['k26'])
print('\nlibrary total:', len(lib))
print('games:', games)
print('distinct k26 ids in library:', len(k26_ids))

# 3. Distinct mids in real 2K26 movesets
raw = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json'))
mids = set()
for entry in raw:
    for s in entry['slots']:
        mids.add(s['mid'])
print('distinct mids used across 673 2K26 movesets:', len(mids))
print('mids NOT in our library:', len(mids - k26_ids))

# 4. Kinshasa in 2k26-moves.json
m = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json'))
kin = [rec for rec in m['moves'] if rec.get('display_name') and 'kinshasa' in rec['display_name'].lower()]
print('\nKinshasa records in 2k26-moves.json:', len(kin))
for rec in kin:
    print('  ', json.dumps(rec)[:500])
kin_lib = [(s, e) for s, e in lib.items() if 'kinshasa' in e.get('n', '').lower()]
print('Kinshasa entries in OUR library:', len(kin_lib))
for s, e in kin_lib:
    print('  ', s, '=>', json.dumps(e))

# 5. Which charIds use Kinshasa mids (find Nakamura by signature)
kin_mids = {rec['source']['move_id'] for rec in kin}
print('\nKinshasa move_ids:', sorted(kin_mids))
users = {}
for entry in raw:
    for s in entry['slots']:
        if s['mid'] in kin_mids:
            users.setdefault(entry['char_id'], []).append((s['s'], s['mid']))
print('charIds with a Kinshasa move in their moveset:', sorted(users.keys()))
for cid in sorted(users.keys()):
    print('  char', cid, 'slots:', users[cid])
