#!/usr/bin/env python3
"""Merge the audit-591 partial movesets into roster_movesets.json.

Loads current_roster_movesets.json + audit_movesets_new.json, adds the 562
new sets, updates counts/styleDistribution/generated/_note, and writes
new_roster_movesets.json in the original compact format (JSON.stringify,
separators (',', ':'), ensure_ascii=False — verified byte-identical on a
no-op re-dump by format_probe.py). Asserts no key overlap and that every
pre-existing set is unchanged.
"""
import json
from collections import Counter
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
cur = json.load(open(WD + 'current_roster_movesets.json'))
new = json.load(open(WD + 'audit_movesets_new.json'))
overlap = set(cur['sets']) & set(new['sets'])
assert not overlap, f'overlapping set keys: {sorted(overlap)[:10]}'
assert len(new['sets']) == 562, f"expected 562 new sets, got {len(new['sets'])}"
assert new['slotsPerCharacter'] == cur['slotsPerCharacter'] == 439
# every new set is well-formed: has _style/_archetype, fills a sane slot count
for k, s in new['sets'].items():
    assert s.get('_style'), f'{k}: no _style'
    filled = len([x for x in s if not x.startswith('_')])
    assert 200 <= filled <= 439, f'{k}: {filled} filled slots'
out = json.loads(json.dumps(cur))
out['sets'].update(new['sets'])
out['characters'] = len(out['sets'])
out['assignments'] = cur['assignments'] + new['assignments']
tally = Counter(cur.get('styleDistribution') or {})
tally.update(new['styleDistribution'])
out['styleDistribution'] = dict(sorted(tally.items(), key=lambda kv: -kv[1]))
out['generated'] = '2026-11-22'
out['_note'] = (cur['_note'] + ' Audit-591 batch (2026-11-22): +562 generated default '
                'sets for the 2K26 model-audit wave-1 people (announcers, referees, '
                'GMs, staff, wrestlers); the verified 2K26 moves are indexed in '
                'moveset_2k26_index.json and are NOT pinned into these slots yet — '
                'pinning is owed work, same as for the existing 37 index characters.')
assert out['_manual_sets'] == cur['_manual_sets']
# pre-existing sets unchanged
for k, v in cur['sets'].items():
    assert out['sets'][k] == v, f'set {k} changed'
with open(WD + 'new_roster_movesets.json', 'w', encoding='utf-8') as f:
    f.write(json.dumps(out, separators=(',', ':'), ensure_ascii=False))
print(f"sets: {len(cur['sets'])} -> {len(out['sets'])}")
print(f"assignments: {cur['assignments']} -> {out['assignments']}")
print(f"characters field: {out['characters']}, slotsPerCharacter: {out['slotsPerCharacter']}")
print(f"distinct styles: {len(out['styleDistribution'])}")
print('new file bytes:', len(json.dumps(out, separators=(',', ':'), ensure_ascii=False)))
# spot checks
for k in ['ANONYMOUS_GM', 'MICHAEL_COLE', 'SHINSUKE_NAKAMURA', 'KEVIN_335', 'BRUTUS_1028', '2K26_106']:
    s = out['sets'][k]
    print(f"  {k}: style={s['_style']} via={s['_styleVia']} arch={s['_archetype']} filled={len([x for x in s if not x.startswith('_')])} ST_F_LIGHT={str(s.get('ST_F_LIGHT'))[:60]}")
assert 'perfected' not in json.dumps(new['sets']).lower(), 'perfected in new sets'
print('OK — no overlap, existing sets unchanged, no "perfected"')
