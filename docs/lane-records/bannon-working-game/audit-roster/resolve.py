#!/usr/bin/env python3
"""Resolve every one of the 591 to: ms_key, roster_id, index_key, rm_key.
Writes resolution.json + prints a coverage report."""
import json, re
from collections import Counter, defaultdict
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
by_id = {e['char_id']: e for e in entries}
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
rm = json.load(open(WD + 'current_roster_movesets.json'))
ms_by_key = {c['key']: c for c in ms['characters']}
ms_by_canon = {}
for c in ms['characters']:
    if c.get('canon_name'):
        ms_by_canon.setdefault(c['canon_name'], []).append(c['key'])
roster_by_id = {r['id']: r for r in roster}
roster_by_canon = {r.get('canon_name'): r['id'] for r in roster if r.get('canon_name')}
idx_charid = {}
for k, v in idx['characters'].items():
    for ci in v['char_ids']:
        idx_charid.setdefault(ci['char_id'], []).append(k)
rm_keys = set(rm['sets'].keys())

def clean_label(e):
    return re.sub(r'\s*\(short name only\)\s*$', '', e['proposed_working_label']).strip()

def slug(s):
    s = s.lower()
    s = re.sub(r"['\u2019]", '', s)
    s = re.sub(r'[^a-z0-9]+', '_', s)
    return s.strip('_') or 'unknown'

def key_of(e):
    return slug(clean_label(e)).upper()

people = [e for e in entries if e['proposed_use'] in ('NEW_CHARACTER','REFEREE','BACKGROUND_STAFF','CANON_CHARACTER','EXISTING_CHARACTER')]

# Which ms keys have roster_movesets sets?
print('rm sets keyed by ms key:', len(rm_keys & set(ms_by_key)))
print('rm sets NOT ms keys:', sorted(rm_keys - set(ms_by_key))[:20])
print('ms keys WITHOUT rm sets:', len(set(ms_by_key) - rm_keys))
for k in ['STONE_CORE','THE_ROCK','VAIN_ABEL','PERK_SPANGLED','O_GODD_DAMME','KIKO_TANAKA','CAIN_ELIAS','FINXSSE','VADER','ABYSS','GREAT_KHALI','THE_BOULDER','BRADSHAW','CODY_RHODES','MICHAEL_COLE','REFEREE_00_2019']:
    print(f'  set {k}: {k in rm_keys} | in ms: {k in ms_by_key}')

res = {}
problems = []
for e in people:
    cid = e['char_id']
    lab = clean_label(e)
    dkey = key_of(e)
    dslug = slug(lab)
    wired = [w['bannon_key'] for w in e.get('wired', [])]
    # --- ms_key ---
    ms_key = None; ms_how = None; ms_new = False
    if wired:
        ms_key = wired[0]; ms_how = 'wired'
        if len(wired) > 1:
            problems.append((cid, 'multi-wired', wired))
    elif dkey in ms_by_key:
        # same person? ms name should match the label (case-insensitive, loose)
        msname = ms_by_key[dkey]['name']
        if slug(msname) == dslug or msname.lower() == lab.lower():
            ms_key = dkey; ms_how = 'derived-match'
        else:
            ms_key = f'{dkey}_{cid}'; ms_how = 'derived-collision-suffixed'; ms_new = True
            problems.append((cid, 'KEY COLLISION diff person', lab, 'ms has', msname, '->', ms_key))
    else:
        # canon mapping via book_chars / canon_481
        canon_name = None
        cov = e.get('coverage') or {}
        if cov.get('book_chars'):
            canon_name = cov['book_chars'][0]
        elif (e.get('canon_481') or {}).get('canon_name'):
            canon_name = e['canon_481']['canon_name']
        if canon_name and canon_name in ms_by_canon:
            ms_key = ms_by_canon[canon_name][0]; ms_how = 'canon_name->ms'
            if len(ms_by_canon[canon_name]) > 1:
                problems.append((cid, 'canon_name maps to multiple ms keys', canon_name, ms_by_canon[canon_name]))
        elif canon_name:
            problems.append((cid, 'canon name has NO ms char', canon_name, '| label', lab))
            ms_key = dkey; ms_how = 'canon-unmapped-new'; ms_new = True
        else:
            ms_key = dkey; ms_how = 'derived-new'; ms_new = True
    # --- roster_id ---
    rid = None; rid_how = None
    mc = ms_by_key.get(ms_key) if not ms_new else None
    cn = (mc or {}).get('canon_name')
    if cn and cn in roster_by_canon:
        rid = roster_by_canon[cn]; rid_how = 'canon_name-field'
    elif cn and slug(cn) in roster_by_id:
        rid = slug(cn); rid_how = 'canon-slug'
    elif cid in idx_charid:
        rid = idx_charid[cid][0]; rid_how = 'index-key'
    elif dslug in roster_by_id:
        # collision: is the existing roster entry the same person?
        ex = roster_by_id[dslug]
        if ex.get('name','').lower() == lab.lower():
            rid = dslug; rid_how = 'name-id-same'
        else:
            rid = f'{dslug}_{cid}'; rid_how = 'name-id-collision-suffixed'
            problems.append((cid, 'ROSTER ID COLLISION diff person', lab, 'roster has', ex.get('name'), '->', rid))
    else:
        rid = dslug; rid_how = 'derived-new'
    # --- index_key ---
    ikey = None; ikey_how = None
    if cid in idx_charid:
        ikey = idx_charid[cid][0]; ikey_how = 'has-charid'
    elif cn and slug(cn) in idx['characters']:
        ikey = slug(cn); ikey_how = 'canon-slug'
    elif rid in idx['characters']:
        ikey = rid; ikey_how = 'roster-id'
    else:
        ikey = rid; ikey_how = 'new=roster-id'
    res[cid] = {
        'char_id': cid, 'label': lab, 'proposed_use': e['proposed_use'],
        'number': e['proposed_bannon_number'], 'category': e['category'],
        'has_moveset': e['has_moveset'], 'moveset_file': e.get('moveset_file'),
        'slots': e.get('moveset_slots_assigned'), 'curated': e.get('moveset_curated_109_filled'),
        'ms_key': ms_key, 'ms_how': ms_how, 'ms_new': ms_new,
        'roster_id': rid, 'rid_how': rid_how, 'roster_exists': rid in roster_by_id,
        'index_key': ikey, 'ikey_how': ikey_how, 'index_exists': ikey in idx['characters'],
        'rm_key': ms_key, 'rm_exists': ms_key in rm_keys,
        'canon_name': cn,
    }

print()
print('ms resolution:', Counter(v['ms_how'] for v in res.values()))
print('new ms entries needed:', sum(1 for v in res.values() if v['ms_new']))
print('roster resolution:', Counter(v['rid_how'] for v in res.values()))
print('new roster entries needed:', sum(1 for v in res.values() if not v['roster_exists']))
print('index resolution:', Counter(v['ikey_how'] for v in res.values()))
print('new index entries needed:', sum(1 for v in res.values() if not v['index_exists'] and v['has_moveset']))
print('rm sets needed:', sum(1 for v in res.values() if not v['rm_exists']))
print()
print('PROBLEMS:')
for p in problems:
    print('  ', p)
# uniqueness checks
for field in ['ms_key', 'roster_id', 'index_key']:
    c = Counter(v[field] for v in res.values())
    dups = {k: n for k, n in c.items() if n > 1}
    print(f'duplicate {field}:', len(dups))
    for k, n in list(dups.items())[:15]:
        print('   ', k, [v['char_id'] for v in res.values() if v[field] == k])
json.dump(res, open(WD + 'resolution.json', 'w'), indent=1)
print('wrote resolution.json')
