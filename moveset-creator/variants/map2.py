#!/usr/bin/env python3
"""Inspect inventory entries for known/overlap candidates; check unnamed charIds."""
import json, re

inv = json.load(open('/home/hatch/workspace/bannon-2k26-stock-audit/inventory.json'))
inventory = inv['inventory']
persona_groups = inv.get('persona_groups', {})

# Known charIds from prior work / MEMORY.md
for cid in ['630', '1117', '100', '337', '1301', '707']:
    e = inventory.get(cid)
    print(cid, '=>', json.dumps(e)[:400] if e else 'NOT IN INVENTORY')

print('\npersona_groups keys containing our candidates:')
for k in sorted(persona_groups):
    if any(t in k for t in ('nakamura', 'muta', 'vader', 'rock', 'earthquake', 'liger',
                            'fujinami', 'itami', 'funaki', 'gunn', 'abdullah', 'scorpio',
                            'd-lo', 'awesome', 'laurinaitis', 'umaga', 'jamal', 'hansen',
                            'tenta', 'corino', 'toza', 'kenta', 'kea', 'bart')):
        print(' ', k, '=>', persona_groups[k])

print('\nInventory names matching search terms (name/slug contains term):')
terms = ['nakamura', 'muta', 'earthquake', 'tenta', 'liger', 'fujinami', 'itami',
         'funaki', 'gunn', 'abdullah', 'scorpio', 'd-lo', 'awesome', 'laurinaitis',
         'umaga', 'jamal', 'hansen', 'vader', 'tozawa', 'kenta', 'norton', 'albright',
         'ace', 'corino', 'low ki', 'barnett', 'kea', 'howard', 'buchanan', 'baba',
         'tenryu', 'chono', 'tanahashi', 'suzuki', 'misawa', 'kobashi']
for cid, e in sorted(inventory.items(), key=lambda kv: int(kv[0])):
    hay = ' '.join(str(e.get(f) or '') for f in ('name', 'slug', 'gm_short_name')).lower()
    for t in terms:
        if t in hay:
            print(f"  {cid:5s} name={e.get('name')!r} slug={e.get('slug')!r} gm={e.get('gm_short_name')!r} moveset={e.get('has_moveset')} years={e.get('years')}")
            break

print('\nHow many inventory entries have has_moveset=true:', sum(1 for e in inventory.values() if e.get('has_moveset')))
print('How many named entries have has_moveset=true:', sum(1 for e in inventory.values() if e.get('has_moveset') and e.get('name')))
