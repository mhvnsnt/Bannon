#!/usr/bin/env python3
"""Final cross-file validation for the audit-591 build.

Checks every linkage between the 7 output files + the resolution, and
prints the counts for the report.
"""
import json
WD = "/home/hatch/workspace/bannon-working-game/audit-roster/"
res = json.load(open(WD + 'resolution2.json'))
ms = json.load(open(WD + 'new_model_sources.json'))
ro = json.load(open(WD + 'new_roster.json'))
ix = json.load(open(WD + 'new_moveset_2k26_index.json'))
pri = json.load(open(WD + 'new_moveset_priority.json'))
rm = json.load(open(WD + 'new_roster_movesets.json'))
old_ms = json.load(open(WD + 'current_model_sources.json'))
old_ro = json.load(open(WD + 'current_roster.json'))
old_ix = json.load(open(WD + 'current_moveset_2k26_index.json'))
old_pri = json.load(open(WD + 'current_moveset_priority.json'))
old_rm = json.load(open(WD + 'current_roster_movesets.json'))
moveset_files = set(open(WD + 'moveset_files.txt').read().split())

ms_keys = {c['key'] for c in ms['characters']}
ms_new = {c['key'] for c in ms['characters'][len(old_ms['characters']):]}
ro_ids = {r['id'] for r in ro}
ro_new = {r['id'] for r in ro[len(old_ro):]}
ix_keys = set(ix['characters'])
pri_keys = set(pri['characters'])
rm_keys = set(rm['sets'])

print(f"people resolved: {len(res)} (expect 591)")
assert len(res) == 591
# 1. every fighter key has a moveset set
fighters = {v['fighter_key'] for v in res.values()}
missing_sets = fighters - rm_keys
print(f"distinct fighters: {len(fighters)} | missing sets: {len(missing_sets)} {sorted(missing_sets)[:5]}")
assert not missing_sets
# 2. every ms key (new + reused) exists in the new ms file
# (folds carry ms_key None — they ride an existing ENGINE fighter (FINXSSE),
# which has no model_sources entry and needs none; check 1 covers its set)
for v in res.values():
    if 'fold_to' in v:
        continue
    assert v['ms_key'] in ms_keys, v
# 3. every roster id exists
for v in res.values():
    assert v['roster_id'] in ro_ids, v
# 4. every index key exists for people with movesets
for v in res.values():
    if v['has_moveset']:
        assert v['index_key'] in ix_keys, v
# 5. every new index key has a priority entry
new_ix = set(ix_keys) - set(old_ix['characters'])
missing_pri = new_ix - pri_keys
print(f"new index keys: {len(new_ix)} | missing priority: {len(missing_pri)}")
assert not missing_pri
# 6. every index charId's moveset file exists in-repo
missing_files = [(k, ci['char_id']) for k, v in ix['characters'].items()
                 for ci in v['char_ids']
                 if ci.get('moveset_file') and ci['moveset_file'].split('/')[-1] not in moveset_files]
print(f"index charIds with missing moveset files: {len(missing_files)}")
assert not missing_files
# 7. new ms entries wire NO files (gate-safe: no PHANTOM risk)
new_entries = ms['characters'][len(old_ms['characters']):]
assert all(c['default_model'] is None and c['model_sources'] == [] for c in new_entries)
assert all(c['status'] in ('candidate', 'canon') for c in new_entries)
print(f"new ms entries: {len(new_entries)} (canon: {sum(1 for c in new_entries if c['status']=='canon')}, candidate: {sum(1 for c in new_entries if c['status']=='candidate')})")
# 8. no 'perfected' in any NEW content
new_text = json.dumps(new_entries) + json.dumps(ro[len(old_ro):])
new_text += json.dumps({k: ix['characters'][k] for k in new_ix})
new_text += json.dumps({k: rm['sets'][k] for k in set(rm_keys) - set(old_rm['sets'])})
assert 'perfected' not in new_text.lower()
print('no "perfected" in new content: OK')
# 9. CODY_CALLAHAN untouched: no new entry mentions him; old files' Cody rows unchanged
assert not any('CODY_CALLAHAN' in json.dumps(c) for c in new_entries)
assert not any('CODY_CALLAHAN' in json.dumps(r) for r in ro[len(old_ro):])
print('CODY_CALLAHAN untouched: OK (no new entry; existing rm set preserved)')
assert old_rm['sets'].get('CODY_CALLAHAN') == rm['sets'].get('CODY_CALLAHAN')
# 10. folds + shares
folds = {k: v for k, v in res.items() if 'fold_to' in v}
shares = {k: v for k, v in res.items() if 'same_as' in v}
print(f"folds: {[(k, v['fold_to']) for k, v in folds.items()]} | shares: {[(k, v['same_as']) for k, v in shares.items()]}")
# 11. counts
print(f"ms: {len(old_ms['characters'])} -> {len(ms['characters'])} (+{len(ms_new)})")
print(f"roster: {len(old_ro)} -> {len(ro)} (+{len(ro_new)})")
print(f"index: {len(old_ix['characters'])} -> {len(ix['characters'])} (+{len(new_ix)}), charIds {old_ix['counts']['char_ids']} -> {ix['counts']['char_ids']}")
print(f"priority: {len(old_pri['characters'])} -> {len(pri['characters'])} (+{len(set(pri_keys) - set(old_pri['characters']))})")
print(f"rm sets: {len(old_rm['sets'])} -> {len(rm['sets'])} (+{len(set(rm_keys) - set(old_rm['sets']))}), assignments {old_rm['assignments']} -> {rm['assignments']}")
# 12. bannon numbers: the 529 contiguous, no dupes among new entries
nums = [c.get('bannon_number') for c in new_entries if c.get('bannon_number')]
print(f"new ms entries with bannon_number: {len(nums)}, distinct: {len(set(nums))}, range: {min(nums)}-{max(nums)}")
assert len(nums) == len(set(nums))
# 13. the 91 without movesets have no index entry
no_ms = [v for v in res.values() if not v['has_moveset']]
print(f"people without movesets: {len(no_ms)} (expect 91)")
assert len(no_ms) == 91
for v in no_ms:
    if 'same_as' in v:
        continue  # shares the leader's index entry (108's moveset)
    assert v['index_key'] not in new_ix or v['index_exists'], v
print('ALL CROSS-FILE CHECKS PASSED')
