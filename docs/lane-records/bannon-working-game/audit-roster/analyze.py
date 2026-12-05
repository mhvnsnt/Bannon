#!/usr/bin/env python3
import json
from collections import Counter
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
rm = json.load(open(WD + 'current_roster_movesets.json'))
print('model_sources chars:', len(ms['characters']))
print('roster entries:', len(roster))
print('moveset index chars:', len(idx['characters']))
print('roster_movesets sets:', len(rm['sets']), 'characters field:', rm['characters'])
ms_keys = {c['key'] for c in ms['characters']}
roster_ids = {r['id'] for r in roster}
idx_keys = set(idx['characters'].keys())
rm_keys = set(rm['sets'].keys())
nodb = [c for c in ms['characters'] if not c.get('default_model')]
print('model_sources chars with NO default_model:', len(nodb))
for c in nodb[:8]:
    print('  ', c['key'], c['status'], 'ms_len', len(c.get('model_sources', [])), 'attires', c.get('attires'), 'proc?', bool(c.get('proc')))
people = [e for e in entries if e['proposed_use'] in ('NEW_CHARACTER', 'REFEREE', 'BACKGROUND_STAFF', 'CANON_CHARACTER', 'EXISTING_CHARACTER')]
print('591 people:', len(people), Counter(e['proposed_use'] for e in people))
print('with moveset:', sum(1 for e in people if e['has_moveset']))
print('wired_in_bannon:', sum(1 for e in people if e['wired_in_bannon']))
print('identity:', Counter(e['identity_status'] for e in people))
for e in entries:
    if e.get('name') and 'cody' in e['name'].lower():
        print('CODY ENTRY:', e['char_id'], e['name'], e['proposed_use'], e['proposed_bannon_number'], e['proposed_working_label'], 'wired:', [w.get('bannon_key') for w in e['wired']])
print('CODY_CALLAHAN in ms:', 'CODY_CALLAHAN' in ms_keys, '| CODY_RHODES in ms:', 'CODY_RHODES' in ms_keys)
print('cody_callahan in roster:', 'cody_callahan' in roster_ids, '| cody_rhodes in roster:', 'cody_rhodes' in roster_ids)
for e in entries:
    if e['char_id'] == 1491:
        print('ANON GM:', json.dumps(e, indent=1)[:1500])
for e in people:
    if e['category'] == 'announcer':
        print('ANNOUNCER:', e['char_id'], e['name'], e['proposed_use'], e['proposed_bannon_number'], e['has_moveset'], [w.get('bannon_key') for w in e['wired']])
# working-label patterns for first-name-only + unnamed
fn = [e for e in people if e['identity_status'] == 'FIRST_NAME_ONLY']
un = [e for e in people if e['identity_status'] == 'UNNAMED']
print('FIRST_NAME_ONLY samples:', [(e['char_id'], e['name'], e['proposed_working_label'], e['proposed_bannon_number']) for e in fn[:10]])
print('UNNAMED samples:', [(e['char_id'], e['proposed_working_label'], e['proposed_bannon_number']) for e in un[:10]])
print('UNNAMED count in 591:', len(un), 'FIRST_NAME_ONLY count:', len(fn))
# persona leaders among the 591
pl = [e for e in people if e.get('is_persona_leader')]
print('persona leaders in 591:', len(pl))
for e in pl[:10]:
    grp = audit['persona_groups'].get(e['persona_group'] or '', {})
    print('  leader', e['char_id'], e['name'], 'group size:', len(grp.get('char_ids', [])) if isinstance(grp, dict) else grp)
print('persona_groups sample:', json.dumps(list(audit['persona_groups'].items())[:2], indent=1)[:800])
