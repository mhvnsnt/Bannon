#!/usr/bin/env python3
"""Explore the 2K26 moveset data shapes + our 209 roster."""
import json, os, glob

W = '/home/hatch/workspace/moveset-variants'
os.makedirs(W, exist_ok=True)

# 1. 2k26-moves.json structure
m = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json'))
print('2k26-moves top keys:', list(m.keys()))
for k, v in m.items():
    if isinstance(v, dict):
        print(' ', k, 'dict len', len(v))
        kk = list(v.keys())[:2]
        for k2 in kk:
            print('   ', k2, '=>', json.dumps(v[k2])[:400])
    elif isinstance(v, list):
        print(' ', k, 'list len', len(v), 'sample:', json.dumps(v[0])[:300])
    else:
        print(' ', k, '=', str(v)[:120])

# 2. Per-charId moveset file shape (CM Punk 312)
p = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/movesets/2k26/312_cm_punk.json'))
print('\npunk file keys:', list(p.keys()))
print(json.dumps(p, indent=1)[:2000])

# 3. Our 209 slugs
fs = sorted(glob.glob('/home/hatch/workspace/moveset-creator-v2/app/data/wrestlers/*.json'))
slugs = [os.path.basename(f)[:-5] for f in fs]
open(W + '/our209.txt', 'w').write('\n'.join(slugs))
print('\nour 209 slugs saved:', len(slugs))

# 4. roster.json structure
r = json.load(open('/home/hatch/workspace/moveset-creator-v2/app/data/roster.json'))
print('\nroster.json keys:', list(r.keys()))
for k, v in r.items():
    if k == 'meta':
        continue
    print(' ', k, type(v).__name__, len(v) if hasattr(v, '__len__') else '')
    if isinstance(v, list):
        print('   sample:', json.dumps(v[0])[:400])
    elif isinstance(v, dict):
        kk = list(v.keys())[:2]
        for k2 in kk:
            print('   ', k2, '=>', json.dumps(v[k2])[:300])
