#!/usr/bin/env python3
"""Deep analysis: key derivation, collisions, existing coverage for the 591."""
import json, re
from collections import Counter, defaultdict
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
rm = json.load(open(WD + 'current_roster_movesets.json'))

def clean_label(e):
    lab = e['proposed_working_label']
    lab = re.sub(r'\s*\(short name only\)\s*$', '', lab)
    return lab.strip()

def slug(s):
    s = s.lower()
    s = re.sub(r"['\u2019]", '', s)
    s = re.sub(r'[^a-z0-9]+', '_', s)
    return s.strip('_') or 'unknown'

def key_of(e):
    return slug(clean_label(e)).upper()

people = [e for e in entries if e['proposed_use'] in ('NEW_CHARACTER','REFEREE','BACKGROUND_STAFF','CANON_CHARACTER','EXISTING_CHARACTER')]
by_id = {e['char_id']: e for e in entries}

# verified_moveset_bannon_key
vmb = [e for e in people if e.get('verified_moveset_bannon_key')]
print('verified_moveset_bannon_key non-null:', len(vmb))
for e in vmb[:10]:
    print('  ', e['char_id'], e['name'], '->', e['verified_moveset_bannon_key'])

# wired bannon keys from audit
wired_keys = {}
for e in people:
    for w in e.get('wired', []):
        wired_keys.setdefault(w['bannon_key'], []).append(e['char_id'])
print('distinct wired bannon keys among 591:', len(wired_keys))
ms_keys = {c['key'] for c in ms['characters']}
print('wired keys NOT in current model_sources:', sorted(set(wired_keys) - ms_keys)[:20])
print('wired keys in current model_sources:', len(set(wired_keys) & ms_keys))

# key collisions from derived keys
derived = defaultdict(list)
for e in people:
    derived[key_of(e)].append(e['char_id'])
coll = {k: v for k, v in derived.items() if len(v) > 1}
print('derived-key collisions:', len(coll))
for k, v in list(coll.items())[:20]:
    print('  ', k, v, [clean_label(by_id[c]) for c in v])
# derived key vs existing ms keys
new_keys = {key_of(e) for e in people}
print('derived keys colliding with EXISTING ms keys:', sorted(new_keys & ms_keys))
# roster ids
roster_ids = {r['id'] for r in roster}
print('roster ids colliding with derived slugs:', sorted({slug(clean_label(e)) for e in people} & roster_ids))
# index keys
print('index keys:', sorted(idx['characters'].keys()))
print('index counts:', idx.get('counts'))
# which of the 591 already have index entries (by derived slug)?
idx_hit = [e for e in people if slug(clean_label(e)) in idx['characters']]
print('591 already in moveset index (by slug):', len(idx_hit), [(e['char_id'], slug(clean_label(e))) for e in idx_hit][:40])
# which already have roster_movesets sets (by derived key)?
rm_hit = [e for e in people if key_of(e) in rm['sets']]
print('591 already in roster_movesets (by key):', len(rm_hit))
# which already have roster entries (by slug)?
ro_hit = [e for e in people if slug(clean_label(e)) in roster_ids]
print('591 already in roster.json (by slug):', len(ro_hit), [(e['char_id'], slug(clean_label(e))) for e in ro_hit])
# moveset-less people
noms = [e for e in people if not e['has_moveset']]
print('591 WITHOUT moveset:', len(noms), Counter(e['proposed_use'] for e in noms))
print('noms samples:', [(e['char_id'], clean_label(e), e['proposed_use']) for e in noms[:15]])
# persona members with movesets for leaders in the 591
tot_members = 0
for e in people:
    if e.get('is_persona_leader') and e.get('persona_group'):
        grp = audit['persona_groups'].get(e['persona_group'], {})
        for m in grp.get('members', []):
            me = by_id.get(m['char_id'])
            if me and me['has_moveset'] and me['char_id'] != e['char_id']:
                tot_members += 1
print('extra persona-member moveset charIds for leaders:', tot_members)
# categories/roles
print('categories:', Counter(e['category'] for e in people))
print('roles needed: wrestler->Wrestler, announcer->Announcer, referee->Referee, gm_staff->?')
for e in people:
    if e['category'] in ('gm_staff', 'staff_ring'):
        print('  ', e['char_id'], clean_label(e), e['category'], e['proposed_use'], e['proposed_bannon_number'])
# proposed_bannon_number coverage
nums = [e['proposed_bannon_number'] for e in people if e['proposed_bannon_number']]
print('numbers assigned:', len(nums), 'min', min(nums), 'max', max(nums), 'unique', len(set(nums)))
missing_num = [e for e in people if not e['proposed_bannon_number']]
print('no number:', len(missing_num), Counter(e['proposed_use'] for e in missing_num))
# check number contiguity 482-1010
s = set(nums)
print('gaps in 482-1010:', sorted(set(range(482, 1011)) - s)[:20], 'count', len(set(range(482, 1011)) - s))
# name chars that need escaping (quotes etc.)
weird = [e for e in people if re.search(r"[\"'\\]", clean_label(e))]
print('labels with quotes:', [(e['char_id'], clean_label(e)) for e in weird][:10])
# non-ascii labels
nonascii = [e for e in people if any(ord(ch) > 127 for ch in clean_label(e))]
print('non-ascii labels:', [(e['char_id'], clean_label(e)) for e in nonascii][:10])
# model_status for the 591
print('model_status:', Counter(e['model_status'] for e in people))
in_hand = [e for e in people if e['model_status'] != 'TIER-4']
print('non-Tier4:', [(e['char_id'], clean_label(e), e['model_status'], e['model_files_in_hand'], [w.get('bannon_key') for w in e['wired']]) for e in in_hand])
