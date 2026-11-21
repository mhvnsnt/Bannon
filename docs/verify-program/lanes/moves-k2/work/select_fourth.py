"""Fourth-pass selection: v5 rules (R0-R5 + R1b + category sanity) applied to the
engine-key / flavor-rename candidate sets, plus solo-taunt selection."""
import json, re
from collections import defaultdict

m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
present = {tuple(k.split('|')): set(tuple(x) for x in v) for k, v in m5['present'].items()}
inv = json.load(open('clip_inventory.json'))
takes = defaultdict(set)
pair_takes = {}
for r in inv:
    if r['take']:
        takes[(r['category'], r['hexid'])].add(r['take'])
        pair_takes[(r['category'], r['hexid'], int(r['variant']), int(r['role']))] = r['take']
pf4 = json.load(open('pair_frames_fourth.json'))
dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}
fc = json.load(open('fourth_candidates.json'))

CAT_PREF = {
    'Grapples Front': ['50', '54', '51', '33', '60'],
    'Grapples Rear': ['51', '50', '54', '60'],
    'Submissions': ['58'],
    'Top Rope': ['45', '33', '56'],
    'Running Strikes': ['42', '33', '60'],
    'Light Strikes': ['40', '50', '42'],
    'Heavy Strikes': ['40', '33', '42', '50'],
    'Face Up': ['55', '33', '40'],
    'Standing Corner': ['59', '56', '33'],
    'Standing Springboard': ['45', '59'],
    'Middle Rope': ['45', '56'],
    'Leverage Pin': ['50', '51'],
    'Dive to Outside': ['45', '33'],
}
SPOT_RES = [re.compile(r'\bOMG\b'), re.compile(r'\bHIAC\b'),
            re.compile(r'THRU_'), re.compile(r'\bMISS\b'),
            re.compile(r'\bCOMBO\b')]
def is_spot_take(t):
    return any(rx.search(t or '') for rx in SPOT_RES)
def cat_rank(moveclass, cat):
    pref = CAT_PREF.get(moveclass, [])
    return pref.index(cat) if cat in pref else 99
def pairs_of(key):
    cat, hx = key.split('/')
    s = present.get((cat, hx), set())
    byvar = defaultdict(set)
    for v, r in s:
        byvar[v].add(r)
    return sorted(v for v, rs in byvar.items() if 0 in rs and 1 in rs)
def real_pairs(key, prs):
    out = []
    for v in prs:
        fs = pf4.get(key, {}).get('pairs', {}).get(str(v))
        if fs and fs[0] and fs[1] and fs[0] > 1 and fs[1] > 1:
            out.append(v)
    return out
def is_numbered(name):
    return bool(re.search(r'\d+\s*$', name.strip()))
def has_non_ascii(s):
    return any(ord(c) > 127 for c in s)

results = {}
for mid, mm in sorted(fc['paired'].items()):
    row = moves[mid]
    cands = []
    for key in mm['keys']:
        cat, hx = key.split('/')
        prs = pairs_of(key)
        rprs = real_pairs(key, prs)
        if not rprs:
            continue
        m = motions[key]
        pv = min(rprs)
        pt = [pair_takes.get((cat, hx, pv, 0), ''), pair_takes.get((cat, hx, pv, 1), '')]
        cands.append({'key': key, 'name': m['name'], 'cat': cat,
                      'pairs': prs, 'real_pairs': rprs,
                      'nclips': len(present.get((cat, hx), set())),
                      'takes': sorted(takes.get((cat, hx), set())),
                      'pair_takes': pt, 'pair_variant': pv,
                      'spot_pair': any(is_spot_take(t) for t in pt)})
    if not cands:
        results[mid] = {'method': mm['method'], 'primary': None,
                        'reason': 'no complete REAL pair present locally', 'candidates': []}
        print(f'{mid}: NO REAL PAIR')
        continue
    plain = [c for c in cands if not c['spot_pair']]
    pool = plain if plain else cands
    eng = (row.get('EngineKey') or '').replace('_', ' ').lower()
    desc = (row.get('Description') or '').lower()
    dt_words = set(re.split(r'[^a-z0-9]+', eng + ' ' + desc)) - {'', 'the', 'a', 'an', 'is'}
    r1 = []
    for c in pool:
        name_words = set(re.split(r'[^a-z0-9]+', c['name'].lower())) - {'', 'the', 'a', 'an', 'is'}
        for t in c['takes']:
            tw = set(re.split(r'[^a-z0-9]+', t.lower())) - {'', 'the', 'a', 'an', 'is'}
            if len(tw) >= 2 and tw <= dt_words and (tw - name_words):
                r1.append(c)
                break
    pool = r1 if r1 else pool
    r1_used = bool(r1)
    clean = [c for c in pool if not has_non_ascii(c['name']) and '_' not in c['name']]
    pool = clean if clean else pool
    sane = [c for c in pool if cat_rank(row['MoveClass'], c['cat']) < 99]
    pool = sane if sane else pool
    unnum = [c for c in pool if not is_numbered(c['name'])]
    pool3 = unnum if unnum else pool
    best_rank = min(cat_rank(row['MoveClass'], c['cat']) for c in pool3)
    pool2 = [c for c in pool3 if cat_rank(row['MoveClass'], c['cat']) == best_rank]
    pool2.sort(key=lambda c: (-len(c['real_pairs']), -c['nclips'], c['key']))
    best = pool2[0]
    top = [c for c in pool2 if len(c['real_pairs']) == len(best['real_pairs']) and c['nclips'] == best['nclips']]
    ambiguous = len(top) > 1
    res = {'method': mm['method'], 'primary': best['key'],
           'primary_name': best['name'], 'primary_variant': best['pair_variant'],
           'primary_pairs': best['pairs'], 'primary_real_pairs': best['real_pairs'],
           'primary_takes': best['takes'],
           'primary_pair_takes': best['pair_takes'],
           'r1_take_match': r1_used, 'ambiguous': ambiguous,
           'tied': [c['key'] for c in top] if ambiguous else [],
           'flags': mm.get('flags', []),
           'note': mm.get('note', ''),
           'engine_key': mm.get('engine_key', ''),
           'candidates': [{'key': c['key'], 'name': c['name'], 'pairs': c['pairs'],
                           'real_pairs': c['real_pairs'], 'nclips': c['nclips'],
                           'pair_takes': c['pair_takes']} for c in cands]}
    results[mid] = res
    amb = ' AMBIGUOUS ' + str([c['key'] for c in top]) if ambiguous else ''
    print(f"{mid}: {best['key']} {best['name']!r} var={best['pair_variant']} r1={r1_used}{amb}")

# solo taunts: role-0 clip only; R5 lowest key among tied candidates
for mid, mm in sorted(fc['solo'].items()):
    cands = []
    for key in mm['keys']:
        cat, hx = key.split('/')
        r0 = [int(v) for v, f in pf4.get(key, {}).get('role0', {}).items()
              if f is not None and f > 1]
        if not r0:
            continue
        cands.append({'key': key, 'name': motions[key]['name'],
                      'role0': sorted(r0),
                      'nclips': len(present.get((cat, hx), set()))})
    cands.sort(key=lambda c: c['key'])
    best = cands[0]
    results[mid] = {'method': mm['method'], 'primary': best['key'],
                    'primary_name': best['name'], 'primary_variant': min(best['role0']),
                    'solo': True, 'r1_take_match': False,
                    'ambiguous': len(cands) > 1,
                    'tied': [c['key'] for c in cands] if len(cands) > 1 else [],
                    'flags': mm.get('flags', []), 'note': mm.get('note', ''),
                    'engine_key': mm.get('engine_key', ''),
                    'candidates': cands}
    print(f"{mid}: SOLO {best['key']} {best['name']!r} var={min(best['role0'])} AMBIGUOUS {len(cands)}-way")

json.dump(results, open('primaries_fourth.json', 'w'), indent=1)
print()
print('primaries:', sum(1 for v in results.values() if v['primary']),
      'ambiguous:', sum(1 for v in results.values() if v.get('ambiguous')),
      'no pair:', [k for k, v in results.items() if not v['primary']])
