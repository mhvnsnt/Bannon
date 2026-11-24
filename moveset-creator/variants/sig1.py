#!/usr/bin/env python3
"""Signature-verify 2K26 charIds for our overlap candidates via finisher-block moves."""
import json

m = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json'))
raw = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json'))

# display_name (lower) -> set of move_ids
name2mid = {}
for rec in m['moves']:
    dn = rec.get('display_name')
    if dn:
        name2mid.setdefault(dn.lower(), set()).add(rec['source']['move_id'])

# charId -> {finisher-block mids (slots 38-47), all mids}
fin = {}
allm = {}
for entry in raw:
    cid = entry['char_id']
    f, a = set(), set()
    for s in entry['slots']:
        a.add(s['mid'])
        if 38 <= s['s'] <= 47:
            f.add(s['mid'])
    fin[cid] = f
    allm[cid] = a


def query(label, names):
    print(f'--- {label} ---')
    for n in names:
        mids = name2mid.get(n.lower(), set())
        # also substring fallback
        if not mids:
            for dn, ms in name2mid.items():
                if n.lower() in dn:
                    mids |= ms
        if not mids:
            print(f'  {n!r}: NO 2K26 move by that name')
            continue
        in_fin = sorted(cid for cid, f in fin.items() if f & mids)
        in_any = sorted(cid for cid, a in allm.items() if a & mids)
        print(f'  {n!r}: mids={sorted(mids)} finisher-block charIds={in_fin} any-slot charIds={len(in_any)}')


query('Vader (expect 337)', ['Vader Bomb', 'Vader Splash'])
query('D-Lo Brown (expect 1328)', ['Lo Down'])
query('Johnny Ace (expect 1281?)', ['Ace Crusher'])
query('Mike Awesome / The Gladiator', ['Awesome Bomb', 'Awesome Splash'])
query('Great Muta / Mutoh (expect 1117)', ['Shining Wizard', 'Poison Mist'])
query('Low Ki', ['Ki Krusher', 'Ki Krusher 99'])
query('Scorpio', ['Tumbleweed', 'Scorpio Splash'])
query('Tanahashi NEGATIVE CONTROL (expect no finisher match)', ['High Fly Flow'])
query('Jamal / Samoan', ['Samoan Drop', 'Samoan Splash'])
query('Chono STF (generic check)', ['STF'])
query('Hansen (Lariat - generic check)', ['Lariat'])
query('KENTA / Itami', ['Go 2 Sleep', 'GTS'])
query('Funaki', ['Rising Sun'])
query('Fujinami', ['Dragon Sleeper', 'Dragon Suplex'])
query('Liger', ['Liger Bomb', 'Brainbuster'])
