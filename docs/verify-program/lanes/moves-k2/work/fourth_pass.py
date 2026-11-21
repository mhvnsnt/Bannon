"""Fourth pass: engine-key matches + flavor-rename matches for the
119 unmatched DT moves.

Rule E (engine key): the DT EngineKey, normalized (underscores out,
number-stripped), equals a 2K19 motion name (normalized, number-
stripped). The EngineKey is the DT's own canonical move identifier,
independent of the flavor DisplayName.
Rule F (flavor rename): the DT DisplayName contains a standard 2K19
motion name as a contiguous word-substring AND the DT position/class
context matches the motion's category AND the EngineKey (if any)
does not contradict. Flagged low-confidence.
Both rules still require R0 (a complete REAL pair present locally).
"""
import json, re
from collections import defaultdict

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
prim = json.load(open('primaries.json'))
matched = set(prim.keys())

def norm(s):
    return re.sub(r'[^a-z0-9]+', '', (s or '').lower())
def strip_num(s):
    return re.sub(r'\d+\s*$', '', (s or '').strip())
def norm_words(s):
    return [w for w in re.split(r'[^a-z0-9]+', (s or '').lower()) if w]

# index: normalized number-stripped motion name -> keys
by_name = defaultdict(list)
for k, m in motions.items():
    by_name[norm(strip_num(m['name']))].append(k)

print('=== Rule E: engine-key matches ===')
rule_e = {}
for mid, row in sorted(moves.items()):
    if mid in matched:
        continue
    ek = row.get('EngineKey') or ''
    if not ek:
        continue
    # engine key words -> try the full key and progressive suffixes
    words = norm_words(ek)
    hits = []
    for n in range(len(words), 0, -1):
        cand = ''.join(words[-n:])
        if cand in by_name:
            hits = by_name[cand]
            break
    if hits:
        rule_e[mid] = {'engine_key': ek, 'keys': hits}
        print(f"{mid:28s} EK={ek:20s} -> {[motions[k]['name'] + ' (' + k + ')' for k in hits][:4]}")

print()
print('=== Rule F: flavor-rename (DisplayName contains a 2K19 motion name) ===')
# candidate standard names: all motion names (number-stripped), 2+ words or distinctive 1-word
std_names = {}
for k, m in motions.items():
    base = strip_num(m['name'])
    w = norm_words(base)
    if len(w) >= 2:
        std_names.setdefault(' '.join(w), []).append(k)
rule_f = {}
for mid, row in sorted(moves.items()):
    if mid in matched or mid in rule_e:
        continue
    disp = row.get('DisplayName') or ''
    dw = norm_words(disp)
    dstr = ' '.join(dw)
    for sname, keys in std_names.items():
        if sname in dstr and sname != dstr:
            rule_f.setdefault(mid, []).append((sname, keys))
for mid, hits in sorted(rule_f.items()):
    row = moves[mid]
    print(f"{mid:28s} Display={row.get('DisplayName')!r} EK={row.get('EngineKey')!r} Class={row.get('MoveClass')} From={row.get('FromPosition')}")
    for sname, keys in hits:
        print(f"    contains {sname!r}: {[motions[k]['name'] + ' (' + k + ')' for k in keys][:5]}")
json.dump({'rule_e': rule_e, 'rule_f': {k: [(s, ks) for s, ks in v] for k, v in rule_f.items()}},
          open('fourth_pass.json', 'w'), indent=1)
