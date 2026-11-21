"""Primary-motion selection for the 55 matched DT moves.
Rules (documented in K2_2K_IK.md):
 R0 candidates: matched motions with >=1 complete (var, role0+role1) pair present.
 R1 take-name semantic match to the DT row's EngineKey/Description words.
 R2 (after R3) category matches DT context.
 R3 unnumbered name over numbered.
 R4 most complete-pair variants, then most clips present.
 R5 tie -> lowest (category, hexid); flag AMBIGUOUS.
Primary pair variant = lowest variant with a complete pair present.
"""
import json, re
from collections import defaultdict

m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']
present = {tuple(k.split('|')): set(tuple(x) for x in v) for k, v in m5['present'].items()}
inv = json.load(open('clip_inventory.json'))
takes = defaultdict(set)   # (cat,hx) -> takes
for r in inv:
    if r['take']:
        takes[(r['category'], r['hexid'])].add(r['take'])

dt = json.load(open('DT_BannonMoves_2K.json'))
POS = {'irish_whip','strong_irish_whip','collar_and_elbow_lockup','toss_from_ring','roll_into_ring','apron_drag_out'}
moves = {k: v for k, v in dt.items() if k not in POS}

# matched moves: direct fuzzy (48) + chain (2) + third-pass accepts (6)
fuzzy = m5['fuzzy']
matched = {}
for mid, v in fuzzy.items():
    matched[mid] = {'method': 'direct_name', 'keys': v['keys']}
third = json.load(open('third_pass.json'))
chain = third['chain']
for mid in ('core_stunner', 'gore'):
    matched[mid] = {'method': 'nm_chain', 'nm_name': chain[mid]['nm_name'],
                    'keys': chain[mid]['with_pair']}
matched['backslide_pin'] = {'method': 'session_label', 'keys': ['50/C733']}
matched['deadlift_german'] = {'method': 'abbreviation', 'keys': ['55/D9A1']}
matched['rebound_spinebuster'] = {'method': 'session_label', 'keys': ['51/C932']}
matched['small_package'] = {'method': 'hold_suffix_2k19', 'keys': ['50/C4C1']}
matched['camel_clutch_hold'] = {'method': 'hold_suffix_base_form',
    'keys': [k for k, m in motions.items() if re.sub(r'[^a-z0-9]+','',m['name'].lower()).startswith('camelclutch') and 'legtrapped' not in re.sub(r'[^a-z0-9]+','',m['name'].lower()) and 'stf' not in re.sub(r'[^a-z0-9]+','',m['name'].lower())]}
matched['dragon_sleeper_hold'] = {'method': 'hold_suffix_base_form',
    'keys': [k for k, m in motions.items() if re.sub(r'[^a-z0-9]+','',m['name'].lower()).startswith('dragonsleeper') and 'romero' not in m['name'].lower() and 'codebreaker' not in m['name'].lower() and 'slam' not in m['name'].lower()]}
print('matched moves:', len(matched))
print('camel candidates:', matched['camel_clutch_hold']['keys'])
print('dragon candidates:', matched['dragon_sleeper_hold']['keys'])

# category -> DT context preference (ordered)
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

def is_numbered(name):
    return bool(re.search(r'\d+\s*$', name.strip()))

results = {}
for mid, mm in sorted(matched.items()):
    row = moves[mid]
    cands = []
    for key in mm['keys']:
        cat, hx = key.split('/')
        prs = pairs_of(key)
        if not prs:
            continue
        m = motions[key]
        cands.append({'key': key, 'name': m['name'], 'cat': cat,
                      'pairs': prs, 'nclips': len(present.get((cat, hx), set())),
                      'takes': sorted(takes.get((cat, hx), set()))})
    if not cands:
        results[mid] = {'method': mm['method'], 'primary': None,
                        'reason': 'no complete pair present locally', 'candidates': []}
        print(f'{mid}: NO PAIR (method {mm["method"]})')
        continue
    # R1: take-name semantic match to DT EngineKey/Description
    eng = (row.get('EngineKey') or '').replace('_', ' ').lower()
    desc = (row.get('Description') or '').lower()
    dt_words = set(re.split(r'[^a-z0-9]+', eng + ' ' + desc)) - {'', 'the', 'a', 'an', 'is'}
    r1 = []
    for c in cands:
        for t in c['takes']:
            tw = set(re.split(r'[^a-z0-9]+', t.lower())) - {'', 'the', 'a', 'an', 'is'}
            # take phrase fully contained in DT words (multi-word take)
            if len(tw) >= 2 and tw <= dt_words:
                r1.append(c)
                break
    pool = r1 if r1 else cands
    r1_used = bool(r1)
    # R3: unnumbered first
    unnum = [c for c in pool if not is_numbered(c['name'])]
    pool3 = unnum if unnum else pool
    # R2: category rank
    best_rank = min(cat_rank(row['MoveClass'], c['cat']) for c in pool3)
    pool2 = [c for c in pool3 if cat_rank(row['MoveClass'], c['cat']) == best_rank]
    # R4: most pairs, then most clips
    pool2.sort(key=lambda c: (-len(c['pairs']), -c['nclips'], c['key']))
    best = pool2[0]
    top = [c for c in pool2 if len(c['pairs']) == len(best['pairs']) and c['nclips'] == best['nclips']]
    ambiguous = len(top) > 1
    primary_variant = min(best['pairs'])
    results[mid] = {'method': mm['method'], 'primary': best['key'],
                    'primary_name': best['name'], 'primary_variant': primary_variant,
                    'primary_pairs': best['pairs'], 'primary_takes': best['takes'],
                    'r1_take_match': r1_used, 'ambiguous': ambiguous,
                    'tied': [c['key'] for c in top] if ambiguous else [],
                    'candidates': [{'key': c['key'], 'name': c['name'], 'pairs': c['pairs'],
                                    'nclips': c['nclips']} for c in cands]}
    amb = ' AMBIGUOUS ' + str([c['key'] for c in top]) if ambiguous else ''
    print(f"{mid}: {best['key']} {best['name']!r} var={primary_variant} pairs={best['pairs']} r1={r1_used}{amb} (cands={len(cands)})")
json.dump(results, open('primaries.json', 'w'), indent=1)
print()
print('primaries selected:', sum(1 for v in results.values() if v['primary']))
print('ambiguous:', sum(1 for v in results.values() if v.get('ambiguous')))
print('no pair:', [k for k, v in results.items() if not v['primary']])
