#!/usr/bin/env python3
"""Check inventory names for signature-hit charIds + our roster fin/sig for candidates."""
import json

inv = json.load(open('/home/hatch/workspace/bannon-2k26-stock-audit/inventory.json'))
inventory = inv['inventory']
roster = {w['id']: w for w in json.load(open(
    '/home/hatch/workspace/moveset-creator-v2/app/data/roster.json'))['wrestlers']}

print('Inventory entries for signature-hit charIds:')
for cid in ['1353', '762', '1048', '1208', '1300', '1296', '1291', '1292', '123', '955',
            '383', '774', '1101', '1427', '1459', '967', '1281']:
    e = inventory.get(cid)
    if e:
        print(f"  {cid:5s} name={e.get('name')!r} slug={e.get('slug')!r} moveset={e.get('has_moveset')} years={e.get('years')}")
    else:
        print(f'  {cid:5s} NOT IN INVENTORY')

print('\nOur roster fin/sig for overlap candidates:')
for oid in ['shinsuke-nakamura', 'great-muta', 'keiji-mutoh', 'vader', 'd-lo-brown',
            'jamal', 'johnny-ace', 'stan-hansen', 'tatsumi-fujinami', 'the-gladiator',
            'scorpio', 'low-ki', 'kenta', 'masakatsu-funaki', 'jushin-thunder-liger',
            'big-john-tenta', 'mike-barton', 'hiroshi-tanahashi']:
    w = roster.get(oid)
    if w:
        print(f"  {oid:22s} fin={w.get('fin')!r} sig={w.get('sig')} slots={w.get('slots_n')}")
    else:
        print(f'  {oid:22s} NOT IN OUR ROSTER')
