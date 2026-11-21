"""For each unmatched DT move, find the nearest 2K19 motion name by
fuzzy similarity (same normalizer as the matcher + difflib ratio).
This grounds each gap reason with the nearest miss -- explicitly NOT
a match, just the closest name so a later lane can judge."""
import json, re, difflib

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
prim = json.load(open('primaries.json'))
matched = set(prim.keys())

def norm(s):
    return re.sub(r'[^a-z0-9]+', '', (s or '').lower())
def norm_words(s):
    return set(re.split(r'[^a-z0-9]+', (s or '').lower())) - {'', 'the', 'a', 'an'}

names = [(k, m['name']) for k, m in motions.items()]
normed = [(k, n, norm(n)) for k, n in names]
out = {}
for mid, row in sorted(moves.items()):
    if mid in matched:
        continue
    disp = row.get('DisplayName') or mid
    dn = norm(disp)
    dw = norm_words(disp)
    scored = []
    for k, n, nn in normed:
        # ratio on the squashed forms + word overlap bonus
        r = difflib.SequenceMatcher(None, dn, nn).ratio()
        nw = norm_words(n)
        overlap = len(dw & nw) / max(1, len(dw | nw))
        scored.append((0.7 * r + 0.3 * overlap, r, k, n))
    scored.sort(reverse=True)
    top = scored[:3]
    out[mid] = {'display_name': disp, 'move_class': row.get('MoveClass'),
                'nearest': [{'motion': k, 'name': n, 'score': round(s, 2),
                             'ratio': round(r, 2)} for s, r, k, n in top]}
    t = top[0]
    print(f"{mid:28s} [{row.get('MoveClass')}] nearest: {t[3]!r} ({t[2]}) score={t[0]:.2f}")
json.dump(out, open('gap_nearest.json', 'w'), indent=1)
print()
print('unmatched moves:', len(out))
