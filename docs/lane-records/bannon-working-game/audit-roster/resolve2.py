#!/usr/bin/env python3
"""Final resolver v2 for the 591 audit people.

Rules (grounded in repo data, see analysis in workdir):
- ms_key: wired bannon_key > derived key if same person > canon_name->ms >
  derived-new (charId suffix on true collision).
- Overrides (documented, sourced):
  * 118/343 Eddie Guerrero/Brock Lesnar -> FOLD to FINXSSE (canon blend,
    under_audit; no separate entries — Mars's blend ruling is open).
  * 419 Khali -> GREAT_KHALI (Titan split: standalone, NOT Titan).
  * 1455 Booker T Announcer -> same fighter as 108 BOOKER_T.
  * 453 Jay -> KRAY_Z (audit canon '2. Kray-Z' == ms 'Kray-Z').
  * 317 Billy Gunn -> ASS_MAN_BILLY (audit 'Ass-Man" Billy' == ms 'Ass-Man Billy').
  * 119 Andre -> new ANDRE_THE_GIANT, canon 'Behemoth' (canon_481 #98).
  * 1328 Dlo -> new DLO_BROWN, canon 'Low Rider' (canon_481 #205).
  * 1453 Fenix -> new REY_FENIX, canon 'The Phoenix' (coverage.book_chars).
  * 247 Dude Love -> new DUDE_LOVE, canon 'Guy Hate' (index, approved).
  * 145 Shawn Michaels -> new SHAWN_MICHAELS, canon null (unmapped).
- roster_id: existing entry > slug(canon_name) for canon people > derived slug.
- index_key: existing entry containing the charId > roster_id.
- fighter_key (rm_key): canon key if ms_key is an alias target AND the canon
  key is a static fighter key in the engine; else ms_key.
Writes resolution2.json + prints the build counts.
"""
import json, re
from collections import Counter
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
by_id = {e['char_id']: e for e in entries}
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
rm = json.load(open(WD + 'current_roster_movesets.json'))
fk = json.load(open(WD + 'fighter_keys.json'))
alias_src = open(WD + 'current_canon_model_alias.js').read()
ALIAS = dict(re.findall(r"^    ([A-Z0-9_]+): '([A-Z0-9_]+)',?$", alias_src, re.M))
MODEL_TO_CANON = {}
for canon, model in ALIAS.items():
    MODEL_TO_CANON.setdefault(model, []).append(canon)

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

def norm_canon(s):
    # '2. Kray-Z' -> 'Kray-Z'; 'Ass-Man" Billy' -> 'Ass-Man Billy'
    s = re.sub(r'^\d+\.\s*', '', s)
    return s.replace('"', '').strip()

# charId -> (ms_key, canon_name_for_new_ms, roster_id, index_key) overrides
OVERRIDES = {
    119: dict(ms_key='ANDRE_THE_GIANT', canon_name='Behemoth', roster_id='behemoth', index_key='behemoth'),
    1328: dict(ms_key='DLO_BROWN', canon_name='Low Rider', roster_id='low_rider', index_key='d-lo-brown'),
    1453: dict(ms_key='REY_FENIX', canon_name='The Phoenix', roster_id='the_phoenix', index_key='the_phoenix'),
    247: dict(ms_key='DUDE_LOVE', canon_name='Guy Hate', roster_id='guy_hate', index_key='guy_hate'),
    419: dict(ms_key='GREAT_KHALI', canon_name=None, roster_id='great_khali', index_key='great_khali'),
    # True key collisions with existing people (Western Heart KEVIN, Bannon
    # BRUTUS): suffix roster/index keys to match the suffixed ms keys, so the
    # new entries never merge into the existing people's priority/index rows.
    # The ms override is needed too: the derived-match rule would otherwise
    # ride the audit people onto the existing ms entries (same first name,
    # different person — the ms KEVIN bio is 'Master Soul', BRUTUS is
    # Bannon's original 'Heavy iron hands' character).
    335: dict(ms_key='KEVIN_335', roster_id='kevin_335', index_key='kevin_335'),
    1028: dict(ms_key='BRUTUS_1028', roster_id='brutus_1028', index_key='brutus_1028'),
    # 630 'Shinsuke' IS Shinsuke Nakamura: the existing index entry
    # 'shinsuke-nakamura' lists charId 630, and the repo's SHINSUKE_NAKAMURA
    # ms entry (canon 'Hamlet True', #297) is that person. A derived-new
    # 'SHINSUKE' fighter would duplicate him. Roster id follows the canon
    # rule (Vader -> mammoth): 'hamlet_true'; index key stays real-name.
    630: dict(ms_key='SHINSUKE_NAKAMURA', canon_name='Hamlet True',
              roster_id='hamlet_true', index_key='shinsuke-nakamura'),
}
FOLD = {118: 'FINXSSE', 343: 'FINXSSE'}   # -> fighter key; no new entries
SAME_AS = {1455: 108}                      # -> leader charId; no separate entries

people = [e for e in entries if e['proposed_use'] in ('NEW_CHARACTER', 'REFEREE', 'BACKGROUND_STAFF', 'CANON_CHARACTER', 'EXISTING_CHARACTER')]
res = {}
for e in people:
    cid = e['char_id']
    lab = clean_label(e)
    dkey = slug(lab).upper()
    dslug = slug(lab)
    r = {'char_id': cid, 'label': lab, 'proposed_use': e['proposed_use'],
         'number': e['proposed_bannon_number'], 'category': e['category'],
         'identity': e['identity_status'], 'has_moveset': e['has_moveset'],
         'moveset_file': e.get('moveset_file'), 'slots': e.get('moveset_slots_assigned'),
         'curated': e.get('moveset_curated_109_filled'),
         'persona_group': e.get('persona_group'), 'is_leader': bool(e.get('is_persona_leader'))}
    if cid in FOLD:
        r.update({'fold_to': FOLD[cid], 'ms_key': None, 'ms_new': False,
                  'roster_id': FOLD[cid].lower(), 'roster_exists': True,
                  'index_key': FOLD[cid].lower(), 'index_exists': True,
                  'fighter_key': FOLD[cid], 'rm_exists': True, 'canon_name': None})
        res[cid] = r
        continue
    if cid in SAME_AS:
        leader = res[SAME_AS[cid]]
        r.update({'same_as': SAME_AS[cid], 'ms_key': leader['ms_key'], 'ms_new': False,
                  'roster_id': leader['roster_id'], 'roster_exists': leader['roster_exists'],
                  'index_key': leader['index_key'], 'index_exists': leader['index_exists'],
                  'fighter_key': leader['fighter_key'], 'rm_exists': leader['rm_exists'],
                  'canon_name': leader.get('canon_name')})
        res[cid] = r
        continue
    ov = OVERRIDES.get(cid, {})
    # --- ms_key ---
    wired = [w['bannon_key'] for w in e.get('wired', [])]
    canon_name = None
    if 'ms_key' in ov:
        ms_key = ov['ms_key']; ms_how = 'override'
        canon_name = ov.get('canon_name')
        ms_new = ms_key not in ms_by_key
    elif wired:
        ms_key = wired[0]; ms_how = 'wired'; ms_new = False
        canon_name = ms_by_key[ms_key].get('canon_name')
    elif dkey in ms_by_key and slug(ms_by_key[dkey]['name']) == dslug:
        ms_key = dkey; ms_how = 'derived-match'; ms_new = False
        canon_name = ms_by_key[ms_key].get('canon_name')
    elif dkey in ms_by_key:
        ms_key = f'{dkey}_{cid}'; ms_how = 'derived-collision-suffixed'; ms_new = True
    else:
        cn = None
        cov = e.get('coverage') or {}
        if cov.get('book_chars'):
            cn = norm_canon(cov['book_chars'][0])
        elif (e.get('canon_481') or {}).get('canon_name'):
            cn = norm_canon(e['canon_481']['canon_name'])
        if cn and cn in ms_by_canon:
            ms_key = ms_by_canon[cn][0]; ms_how = 'canon_name->ms'; ms_new = False
            canon_name = cn
        elif cn and e['proposed_use'] == 'CANON_CHARACTER':
            # canon-mapped but no ms char yet: new ms entry under the derived
            # key, carrying the Mars-approved canon name.
            ms_key = dkey; ms_how = 'canon-unmapped-new'; ms_new = True
            canon_name = cn
        else:
            ms_key = dkey; ms_how = 'derived-new'; ms_new = True
    # --- roster_id ---
    if 'roster_id' in ov:
        rid = ov['roster_id']; rid_how = 'override'
    elif canon_name and canon_name in roster_by_canon:
        rid = roster_by_canon[canon_name]; rid_how = 'canon_name-field'
    elif canon_name and slug(canon_name) in roster_by_id:
        rid = slug(canon_name); rid_how = 'canon-slug-exists'
    elif canon_name and e['proposed_use'] in ('CANON_CHARACTER', 'EXISTING_CHARACTER'):
        rid = slug(canon_name); rid_how = 'canon-slug-new'
    elif cid in idx_charid:
        rid = idx_charid[cid][0]; rid_how = 'index-key'
    elif dslug in roster_by_id and roster_by_id[dslug].get('name', '').lower() == lab.lower():
        rid = dslug; rid_how = 'name-id-same'
    elif dslug in roster_by_id:
        rid = f'{dslug}_{cid}'; rid_how = 'name-id-collision-suffixed'
    else:
        rid = dslug; rid_how = 'derived-new'
    # --- index_key ---
    if 'index_key' in ov:
        ikey = ov['index_key']; ikey_how = 'override'
    elif cid in idx_charid:
        ikey = idx_charid[cid][0]; ikey_how = 'has-charid'
    else:
        ikey = rid; ikey_how = 'new=roster-id'
    # --- fighter_key ---
    fighter = ms_key
    fhow = 'ms_key'
    for canon in MODEL_TO_CANON.get(ms_key, []):
        if canon in fk:
            fighter = canon; fhow = 'alias-static-canon'
            break
    r.update({'ms_key': ms_key, 'ms_how': ms_how, 'ms_new': ms_new,
              'canon_name': canon_name,
              'roster_id': rid, 'rid_how': rid_how, 'roster_exists': rid in roster_by_id,
              'index_key': ikey, 'ikey_how': ikey_how, 'index_exists': ikey in idx['characters'],
              'fighter_key': fighter, 'fighter_how': fhow, 'rm_exists': fighter in rm_keys})
    res[cid] = r

# persona member charIds with movesets (for index extension)
for e in people:
    cid = e['char_id']
    extra = []
    if e.get('is_persona_leader') and e.get('persona_group'):
        grp = audit['persona_groups'].get(e['persona_group'], {})
        for m in grp.get('members', []):
            me = by_id.get(m['char_id'])
            if me and me['char_id'] != cid and me['has_moveset']:
                extra.append(me['char_id'])
    res[cid]['persona_moveset_charids'] = sorted(extra)

json.dump(res, open(WD + 'resolution2.json', 'w'), indent=1)
print('ms:', Counter(v.get('ms_how', 'fold/same_as') for v in res.values()))
print('new ms entries:', sum(1 for v in res.values() if v.get('ms_new')))
print('roster:', Counter(v.get('rid_how', 'fold/same_as') for v in res.values()))
print('new roster entries:', len({v['roster_id'] for v in res.values() if not v['roster_exists']}))
print('index:', Counter(v.get('ikey_how', 'fold/same_as') for v in res.values()))
print('new index entries (with moveset):', len({v['index_key'] for v in res.values() if not v['index_exists'] and v['has_moveset']}))
print('fighter:', Counter(v.get('fighter_how', 'fold/same_as') for v in res.values()))
print('new rm sets:', len({v['fighter_key'] for v in res.values() if not v['rm_exists']}))
print('folds:', [k for k, v in res.items() if 'fold_to' in v])
print('same_as:', [k for k, v in res.items() if 'same_as' in v])
print('distinct fighters:', len({v['fighter_key'] for v in res.values()}))
# uniqueness
for f in ['ms_key', 'roster_id', 'index_key', 'fighter_key']:
    c = Counter(v[f] for v in res.values() if v.get(f))
    print(f'dup {f}:', {k: n for k, n in c.items() if n > 1})
# everyone with a moveset has an index path?
print('with moveset but no index entry planned:',
      [v['char_id'] for v in res.values() if v['has_moveset'] and not v['index_exists'] and v['ikey_how'] == 'new=roster-id'][:5], '...')
# sanity: fighter keys that are alias-static-canon must already have sets
bad = [v for v in res.values() if v.get('fighter_how') == 'alias-static-canon' and not v['rm_exists']]
print('alias-static-canon fighters WITHOUT sets (need canon-key sets):', [(v['char_id'], v['fighter_key']) for v in bad])
# new ms entries whose key collides with existing ms keys (should be none)
newkeys = [v['ms_key'] for v in res.values() if v.get('ms_new')]
print('new ms keys colliding with existing:', [k for k in newkeys if k in ms_by_key])
# new roster ids colliding with existing
newrids = [v['roster_id'] for v in res.values() if not v['roster_exists']]
print('new roster ids colliding with existing:', [k for k in newrids if k in roster_by_id])
# new index keys colliding
newik = [v['index_key'] for v in res.values() if not v['index_exists'] and v['has_moveset']]
print('new index keys colliding with existing:', [k for k in newik if k in idx['characters']])
