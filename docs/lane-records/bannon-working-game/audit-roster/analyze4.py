#!/usr/bin/env python3
"""Canon/existing mapping + index/priority shapes."""
import json, re
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
audit = json.load(open('/home/hatch/workspace/bannon-2k26-model-audit/deliverables/assets/data/2k26-model-audit-w1.json'))
entries = audit['entries']
ms = json.load(open(WD + 'current_model_sources.json'))
roster = json.load(open(WD + 'current_roster.json'))
idx = json.load(open(WD + 'current_moveset_2k26_index.json'))
pri = json.load(open(WD + 'current_moveset_priority.json'))
ms_by_key = {c['key']: c for c in ms['characters']}
roster_by_id = {r['id']: r for r in roster}
roster_by_canon = {r.get('canon_name'): r for r in roster if r.get('canon_name')}
print('roster ids:', sorted(roster_by_id.keys()))
print()
print('INDEX top-level:', {k: (v if not isinstance(v, dict) else f'dict({len(v)})') for k, v in idx.items() if k != 'characters'})
print('INDEX counts:', idx.get('counts'))
print('INDEX sample full entry (vain_abel):', json.dumps(idx['characters']['vain_abel'], indent=1))
print('INDEX sample (the_boulder):', json.dumps(idx['characters'].get('the_boulder'), indent=1))
print('INDEX canon_status values:', {k: v.get('canon_status') for k, v in idx['characters'].items()})
print()
print('PRIORITY top-level keys:', list(pri.keys()))
print('PRIORITY counts:', pri.get('counts'))
print('PRIORITY generated:', pri.get('generated'))
print('PRIORITY sample (vader):', json.dumps(pri['characters'].get('vader'), indent=1))
print('PRIORITY sample (stone_core):', json.dumps(pri['characters'].get('stone_core'), indent=1))
print()
def slug(s):
    s = s.lower()
    s = re.sub(r"['\u2019]", '', s)
    s = re.sub(r'[^a-z0-9]+', '_', s)
    return s.strip('_') or 'unknown'
people = [e for e in entries if e['proposed_use'] in ('CANON_CHARACTER', 'EXISTING_CHARACTER')]
print('=== CANON/EXISTING mapping ===')
for e in sorted(people, key=lambda x: x['char_id']):
    w = e['wired'][0] if e['wired'] else {}
    bk = w.get('bannon_key')
    mc = ms_by_key.get(bk) if bk else None
    cn = (mc or {}).get('canon_name')
    rid_canon = slug(cn) if cn else None
    rid_name = slug(re.sub(r'\s*\(short name only\)\s*$', '', e['proposed_working_label']))
    in_roster = []
    if rid_canon and rid_canon in roster_by_id:
        in_roster.append(('canon-id', rid_canon))
    if rid_name in roster_by_id:
        in_roster.append(('name-id', rid_name))
    if cn and cn in roster_by_canon:
        in_roster.append(('canon_name-field', roster_by_canon[cn]['id']))
    print(f"{e['char_id']:5} {e['proposed_use']:18} {e['name']!r:35} key={bk} canon={cn!r} roster={in_roster} idx={rid_canon in idx['characters'] if rid_canon else False}/{rid_name in idx['characters']}")
