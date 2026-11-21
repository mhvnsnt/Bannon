import json, re
from collections import defaultdict

m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
present = {tuple(k.split('|')): set(tuple(x) for x in v) for k, v in m5['present'].items()}
def has_pair(cat, hx):
    s = present.get((cat, hx), set())
    return any((v, 0) in s and (v, 1) in s for v, _ in s)
def has_clip(cat, hx):
    return bool(present.get((cat, hx), set()))
def norm_full(s):
    return re.sub(r'[^a-z0-9]+', '', s.lower())
def norm_fuzzy(s):
    s = s.lower()
    s = re.sub(r'\s+\d+$', '', s)
    return re.sub(r'[^a-z0-9]+', '', s)
name2keys_fuzzy = defaultdict(list)
name2keys_full = defaultdict(list)
for key, m in motions.items():
    if m['name']:
        name2keys_fuzzy[norm_fuzzy(m['name'])].append(key)
        name2keys_full[norm_full(m['name'])].append(key)

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
fuzzy = m5['fuzzy']

# (a) NM chain with fixed parser
links = json.load(open('link_report.json'))
chain = {}
for l in links:
    mid = l['slug']; nm_name = l['nm_name']
    hits = sorted(set(name2keys_full.get(norm_full(nm_name), []) + name2keys_fuzzy.get(norm_fuzzy(nm_name), [])))
    withpair = [k for k in hits if has_pair(*k.split('/'))]
    chain[mid] = {'nm_name': nm_name, 'confidence': l['confidence'], 'anim_id': l['anim_id'],
                  'hits': hits, 'with_pair': withpair}
print('=== NM CHAIN (31 M2 links) ===')
for mid, c in chain.items():
    direct = 'DIRECT' if mid in fuzzy else '      '
    print(f"  {direct} {mid}: NM {c['nm_name']!r} ({c['confidence']}) -> pair: {c['with_pair']}")

# (b) targeted checks for unmatched DT moves: whole-word substring of display name in motion names
print()
print('=== TARGETED SUBSTRING (unmatched moves only) ===')
unmatched = [mid for mid in moves if mid not in fuzzy and mid not in chain or (mid in chain and not chain[mid]['with_pair'] and mid not in fuzzy)]
# simpler: all moves not in fuzzy
unmatched = [mid for mid in moves if mid not in fuzzy]
print('unmatched count:', len(unmatched))
for mid in sorted(unmatched):
    dn = moves[mid]['DisplayName']
    # whole-word match: all words of the DT display name appear in the motion name?
    words = [w for w in re.split(r'[^a-z0-9]+', dn.lower()) if w]
    cands = []
    for key, m in motions.items():
        mn = m['name'].lower()
        mwords = set(re.split(r'[^a-z0-9]+', mn))
        if words and all(w in mwords for w in words):
            cands.append((key, m['name'], has_pair(*key.split('/'))))
    # also: motion name is a substring phrase of DT name or vice versa (whole words)
    if cands:
        print(f"  {mid} ({dn!r}): {cands[:6]}")
json.dump({'chain': chain}, open('third_pass.json', 'w'), indent=1)
