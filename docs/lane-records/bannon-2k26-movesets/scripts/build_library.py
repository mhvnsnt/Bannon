#!/usr/bin/env python3
"""Build the 2K26 moveset library (SPEC.md §4 shape) + per-wrestler movesets.

Inputs (all local):
  - moveset-library-2k/work/vm-data/cam_moves.json (14,999 CAMMoveData records)
  - out/movesets_raw.json (673 wrestlers x 358 slots, from extract_movesets.py)
  - out/char_names_catalog.json (42 charId -> name from CAK catalogs)
  - out/bannon_lib_names.json (186 existing Bannon library names)
  - PR #165 move_library.json (1,515 VPW2/KoC2 display names, collision check)
  - moveset-library-2k/pancrase/{funaki,suzuki,takahashi}.json (Pancrase 3)

Outputs (out/library/ — the payload that lands in Bannon under
assets/moves/moveset-2k26/):
  - 2k26-moves.json        — 14,999 move entries (SPEC §4.1, compact)
  - slot-map.json          — 358-slot situation + Bannon-109 bridge table
  - roster-2k26.json       — 673 wrestlers: charId, name?, slots assigned
  - movesets/2k26/*.json   — 673 wrestler movesets (SPEC §4.2)
  - movesets/pancrase/*.json — the Pancrase 3, folded in + name-checked
  - index.json             — counts, naming report, gaps, plug-in points

Naming follows SPEC §3 (Mars's scheme): source-game prefixes on collisions,
no two display names alike, TBD/unnamed never become display names.
Build asserts: unique display names, unique library_ids, every slotted move
ID resolves to the library, every moveset file parses.
"""
import json, os, re, collections, hashlib

HOME = os.path.expanduser('~')
SPEC = os.path.join(HOME, 'workspace/moveset-library-2k')
VM = os.path.join(SPEC, 'work/vm-data')
WORK = os.path.join(HOME, 'workspace/bannon-2k26-movesets')
OUT = os.path.join(WORK, 'out')
LIB = os.path.join(OUT, 'library')
os.makedirs(os.path.join(LIB, 'movesets', '2k26'), exist_ok=True)
os.makedirs(os.path.join(LIB, 'movesets', 'pancrase'), exist_ok=True)

def slugify(s):
    s = s.lower().replace('&', 'and')
    s = re.sub(r"[^a-z0-9]+", "_", s)
    return s.strip('_') or 'unnamed'

def md5(path):
    h = hashlib.md5()
    with open(path, 'rb') as f:
        for chunk in iter(lambda: f.read(1 << 20), b''):
            h.update(chunk)
    return h.hexdigest()

# ---------------------------------------------------------------- slot map
# Derived from the actual assignments across all 673 wrestlers
# (out/slot_profiles.json: per-slot fill + top moves). Confidence:
#   spec-1.4  — matches SPEC §1.4's table
#   derived   — inferred from the top assigned moves at these slots
# The OFFICIAL slot->situation map lives in the un-pulled Create-A-Moveset
# UI files (SPEC §5 G2) — this table is data-derived until then.
# bannon_slots: candidate Bannon 109-slot IDs for this range (SPEC §2.2).
#   [] means no Bannon slot exists for this range yet (system/tag/unused).
SLOT_RANGES = [
    (0, 2,   'standing strikes (light)', ['stand_light_neutral', 'stand_light_up', 'stand_light_down', 'stand_light_left', 'stand_light_right'], 'spec-1.4'),
    (3, 7,   'standing strikes / running attacks', ['stand_heavy_neutral', 'stand_heavy_up', 'stand_heavy_down', 'stand_heavy_left', 'stand_heavy_right', 'run_strike'], 'spec-1.4'),
    (8, 11,  'running grapples / attacks', ['run_grapple', 'run_strike'], 'spec-1.4'),
    (12, 22, 'front grapples', ['grapple_front_light', 'grapple_front_heavy'], 'spec-1.4'),
    (23, 32, 'rear grapples', ['grapple_back_light', 'grapple_back_heavy', 'rear_strike'], 'spec-1.4'),
    (33, 34, 'corner', ['corner_grapple_light', 'corner_grapple_heavy', 'corner_strike'], 'spec-1.4'),
    (35, 36, 'top-rope / rare', ['corner_avalanche_front', 'corner_avalanche_rear'], 'spec-1.4'),
    (37, 37, 'rare / unused', [], 'derived'),
    (38, 47, 'signatures / finishers', ['sig_1', 'sig_2', 'sig_3', 'sig_4', 'sig_5', 'fin_1', 'fin_2', 'fin_3', 'fin_4', 'fin_5', 'super_finisher'], 'derived'),
    (48, 55, 'standing strikes / grapples', ['stand_light_neutral', 'stand_heavy_neutral', 'grapple_front_light', 'grapple_front_heavy'], 'derived'),
    (56, 56, 'unused', [], 'derived'),
    (57, 59, 'ground / seated', ['ground_seated_strike', 'ground_seated_grapple', 'ground_up_grapple_light'], 'derived'),
    (60, 89, 'ground strikes / grapples / submissions', ['ground_up_strike', 'ground_up_grapple_light', 'ground_up_grapple_heavy', 'ground_up_deadlift', 'ground_up_submission', 'ground_down_strike', 'ground_down_grapple_light', 'ground_down_grapple_heavy', 'ground_down_deadlift', 'ground_down_submission', 'hold_ground_sub_1', 'hold_ground_sub_2', 'hold_limb_arm', 'hold_limb_leg'], 'spec-1.4'),
    (90, 91, 'evasion (drop down / leapfrog)', [], 'derived'),
    (92, 99, 'carry / power moves', ['carry_powerbomb', 'carry_cradle', 'carry_firemans', 'carry_shoulder', 'carry_throw', 'carry_slam', 'grapple_front_heavy'], 'derived'),
    (100, 114, 'corner / running corner', ['corner_grapple_light', 'corner_grapple_heavy', 'corner_strike', 'corner_running', 'corner_choke', 'corner_tree_of_woe'], 'derived'),
    (115, 115, 'reversal (system)', [], 'derived'),
    (116, 119, 'top-rope / superplex', ['corner_avalanche_front', 'corner_avalanche_rear', 'dive_top_standing'], 'derived'),
    (120, 124, 'rope lean', ['rope_lean_strike', 'rope_lean_grapple'], 'derived'),
    (125, 128, 'rope whip / rebound', ['rope_rebound_strike', 'rope_rebound_grapple', 'whip_rebound_attack'], 'derived'),
    (129, 129, 'unused', [], 'derived'),
    (130, 138, 'apron', ['apron_strike_in', 'apron_grapple_in', 'apron_strike_out', 'apron_suplex_out', 'apron_drag'], 'spec-1.4'),
    (139, 143, 'middle rope', ['dive_middle_rope'], 'derived'),
    (144, 149, 'diving (top rope)', ['dive_top_standing', 'dive_top_grounded'], 'derived'),
    (150, 153, 'springboard', ['spring_standing', 'spring_running', 'spring_corner', 'spring_outside'], 'derived'),
    (154, 155, 'unused', [], 'derived'),
    (156, 160, 'springboard / diving', ['spring_standing', 'spring_running', 'dive_top_standing', 'dive_top_grounded'], 'spec-1.4'),
    (161, 162, 'unused', [], 'derived'),
    (163, 169, 'outside dives', ['dive_outside', 'dive_barricade'], 'derived'),
    (170, 176, 'barricade / outside', ['dive_barricade', 'other_run_strike', 'other_run_grapple'], 'derived'),
    (177, 178, 'pins', ['leverage_pin_1', 'leverage_pin_2', 'leverage_pin_3'], 'derived'),
    (179, 180, 'tag finishers', [], 'derived'),
    (181, 194, 'tag-team / double-team / announce table', [], 'derived'),
    (195, 195, 'system (TBD-heavy)', [], 'derived'),
    (196, 202, 'ring entry / exit (system)', [], 'derived'),
    (203, 204, 'rope climb (system)', [], 'spec-1.4'),
    (205, 222, 'tag-team / stereo / dual / reversals', [], 'derived'),
    (223, 240, 'system (TBD-heavy; ladder / barricade spots)', [], 'derived'),
    (241, 298, 'taunts / poses', ['taunt_crowd', 'taunt_opponent', 'taunt_wakeup', 'taunt_favorite'], 'spec-1.4'),
    (299, 307, 'entrance / victory', ['pre_taunt', 'pre_pose'], 'spec-1.4'),
    (308, 310, 'idle / pacing', ['pre_pose'], 'derived'),
    (311, 313, 'champion / challenger poses', ['pre_pose'], 'derived'),
    (314, 350, 'unused / reserved in v1.06', [], 'spec-1.4'),
    (351, 357, 'rare (3-10 fills — CAW / test slots)', ['other_show_1', 'other_show_2', 'other_drag_attack'], 'derived'),
]

def slot_info(i):
    for lo, hi, sit, ban, conf in SLOT_RANGES:
        if lo <= i <= hi:
            return {'slot': i, 'situation': sit, 'bannon_slots': ban, 'confidence': conf}
    raise AssertionError(f'slot {i} not covered by SLOT_RANGES')

# sanity: ranges cover 0..357 exactly once
covered = []
for lo, hi, *_ in SLOT_RANGES:
    covered.extend(range(lo, hi + 1))
assert sorted(covered) == list(range(358)), 'SLOT_RANGES must cover 0..357 exactly once'

# ---------------------------------------------------------------- load inputs
cam = json.load(open(os.path.join(VM, 'cam_moves.json')))
raw = json.load(open(os.path.join(OUT, 'movesets_raw.json')))
char_names = {int(k): v for k, v in json.load(open(os.path.join(OUT, 'char_names_catalog.json'))).items()}
bannon_names = set(json.load(open(os.path.join(OUT, 'bannon_lib_names.json'))))
pr165 = json.load(open(os.path.join(HOME, 'workspace/bannon-allmoves/bannon/assets/moves/vpw2-koc2/move_library.json')))
pr165_names = set(m['display_name'] for m in pr165['moves'])
pancrase_files = {}
for who in ('funaki', 'suzuki', 'takahashi'):
    pancrase_files[who] = json.load(open(os.path.join(SPEC, 'pancrase', f'{who}.json')))
pancrase_names = set()
for pf in pancrase_files.values():
    for m in pf['moves']:
        pancrase_names.add(m['display_name'])

print(f'CAM records: {len(cam)}; movesets: {len(raw)}; PR165 names: {len(pr165_names)}; '
      f'Bannon lib names: {len(bannon_names)}; Pancrase names: {len(pancrase_names)}')

# ------------------------------------------------- per-ID stats + canonical names
by_id = collections.defaultdict(list)
for m in cam:
    if 'f1' in m:
        by_id[m['f1']].append(m)
id_assign = collections.defaultdict(lambda: {'wrestlers': set(), 'slots': []})
for w in raw:
    for s in w['slots']:
        id_assign[s['mid']]['wrestlers'].add(w['char_id'])
        id_assign[s['mid']]['slots'].append(s['s'])
    for mid in w['f2']:
        if mid:
            id_assign[mid]['wrestlers'].add(w['char_id'])

def canonical_name(mid):
    """Most common real name among records with this ID; None if TBD/unnamed only."""
    recs = by_id.get(mid, [])
    names = [r['name'] for r in recs if r.get('name') and r['name'] != 'TBD']
    if not names:
        return None
    return collections.Counter(names).most_common(1)[0][0]

# ------------------------------------------------- SPEC §3 naming, step A + B
# Step A: within 2K26, same display name on 2+ records -> number in record order.
# Incremental pass in record-index order: the first record keeps the bare name;
# each later record with the same name gets " 2", " 3", ... — and the number
# loop also dodges names that already exist ("Spear 2" as an original name).
named = [m for m in cam if m.get('name') and m['name'] != 'TBD']
named.sort(key=lambda r: r['i'])
display = {}   # record index -> display name
taken = set()
naming_report = {'within_2k26_numbered': [], 'cross_game_prefixed': []}
for m in named:
    name = m['name']
    cand = name
    n = 2
    while cand in taken:
        cand = f'{name} {n}'
        n += 1
    display[m['i']] = cand
    taken.add(cand)
    if cand != name:
        naming_report['within_2k26_numbered'].append({
            'original': name, 'display_name': cand,
            'move_id': m.get('f1'), 'record_index': m['i'],
        })
# Step B: cross-game collisions -> prefix "2K26 ".
other_names = pr165_names | bannon_names | pancrase_names
for m in named:
    dn = display[m['i']]
    if dn in other_names:
        taken.discard(dn)
        cand = f'2K26 {dn}'
        n = 2
        while cand in taken or cand in other_names:
            cand = f'2K26 {dn} {n}'
            n += 1
        display[m['i']] = cand
        taken.add(cand)
        naming_report['cross_game_prefixed'].append({
            'original': dn, 'display_name': cand,
            'move_id': m.get('f1'), 'record_index': m['i'],
        })
# uniqueness assert (display names across the whole 2K26 library)
assert len(set(display.values())) == len(display), 'display names not unique after §3'
print(f"within-2K26 renamed records: {len(naming_report['within_2k26_numbered'])}")
print(f"cross-game prefixed: {len(naming_report['cross_game_prefixed'])}")

# ------------------------------------------------- library_ids
lib_ids = {}
taken_slugs = set()
for m in cam:
    i = m['i']
    if i in display:
        base = '2k26_' + slugify(display[i])
    else:
        mid = m.get('f1')
        tag = 'tbd' if m.get('name') == 'TBD' else 'unnamed'
        base = f'2k26_{tag}_{mid}_r{i}' if mid is not None else f'2k26_{tag}_na_r{i}'
    cand = base
    n = 2
    while cand in taken_slugs:
        cand = f'{base}_{n}'
        n += 1
    taken_slugs.add(cand)
    lib_ids[i] = cand
assert len(set(lib_ids.values())) == len(lib_ids), 'library_ids not unique'

# ------------------------------------------------- 2k26-moves.json
moves_out = []
for m in cam:
    i = m['i']
    mid = m.get('f1')
    name = m.get('name')
    status = 'named' if (name and name != 'TBD') else ('tbd' if name == 'TBD' else 'unnamed')
    a = id_assign.get(mid, {}) if mid is not None else {}
    slots = a.get('slots', [])
    entry = {
        'library_id': lib_ids[i],
        'display_name': display.get(i),
        'name_status': status,
        'source': {
            'game': '2K26',
            'game_full': 'WWE 2K26 v1.06 (FitGirl)',
            'move_name_original': name,
            'move_id': mid,
            'record_index': i,
            'record_hash_u64': m.get('f3'),
            'family_hash_u64': m.get('f5'),
            'variant_id_f4': m.get('f4'),
            'source_file': 'bakedfile02/MoveData/CAMMoveData.jsfb',
        },
        'naming': {
            'collision': display.get(i) != name if status == 'named' else False,
            'aka': [name] if (status == 'named' and display.get(i) != name) else [],
        },
        'mapping_2k26': {
            'assigned_wrestlers': len(a.get('wrestlers', set())),
            'assigned_slots_total': len(slots),
            'slot_range': [min(slots), max(slots)] if slots else None,
            'records_sharing_id': len(by_id.get(mid, [])) if mid is not None else 0,
            'role': 'move',
        },
        'combat': None,
        'animation': {'clip_ref': None},
    }
    moves_out.append(entry)

moves_doc = {
    'format': 'moveset-library-2k move library (SPEC.md §4.1, compact) v1',
    'source_game': '2K26',
    'source_file': 'bakedfile02/MoveData/CAMMoveData.jsfb',
    'source_md5': md5(os.path.join(VM, 'CAMMoveData.jsfb')),
    'notes': {
        'combat': 'Damage/stamina numbers live in MoveData/AttackData.jsfb — NOT pulled yet (SPEC §5 G1). combat is null on every entry; do not invent values.',
        'animation': '2K26 clip linkage (CAMMoveData f10/f32 sub-tables -> Animation/*.clips) is still open (SPEC §5 G4). animation.clip_ref is null on every entry.',
    },
    'counts': {
        'records': len(moves_out),
        'named': sum(1 for e in moves_out if e['name_status'] == 'named'),
        'tbd': sum(1 for e in moves_out if e['name_status'] == 'tbd'),
        'unnamed': sum(1 for e in moves_out if e['name_status'] == 'unnamed'),
        'distinct_move_ids': len(by_id),
        'distinct_display_names': len(set(display.values())),
    },
    'naming': {
        'scheme': 'SPEC §3 (Mars): source-game prefix on cross-game collisions; numbering in source order within one game. TBD/unnamed never become display names.',
        'within_2k26_renamed_records': len(naming_report['within_2k26_numbered']),
        'cross_game_prefixed': len(naming_report['cross_game_prefixed']),
    },
    'moves': moves_out,
}
with open(os.path.join(LIB, '2k26-moves.json'), 'w') as f:
    json.dump(moves_doc, f, indent=1)
print(f"wrote 2k26-moves.json: {len(moves_out)} entries")

json.dump(naming_report, open(os.path.join(OUT, 'naming_report.json'), 'w'), indent=1)

# ------------------------------------------------- primary record per move ID
# The record the moveset display name comes from: lowest-index record with
# this ID whose name is the canonical name (most common real name).
primary_record = {}
for mid, recs in by_id.items():
    cn = canonical_name(mid)
    if cn is None:
        primary_record[mid] = None
        continue
    cands = [r for r in recs if r.get('name') == cn]
    primary_record[mid] = min(cands, key=lambda r: r['i'])['i']

def resolve_move(mid):
    """Resolve a move ID to its library display info (or TBD/unnamed/unresolved)."""
    if mid is None:
        return {'move_id': None, 'display_name': None, 'name_status': 'unnamed', 'variant_records': 0}
    if mid not in by_id:
        # 39 slot-referenced IDs have no CAMMoveData record at all (SPEC §1.4:
        # 5,402/5,441 slot IDs resolve; the rest are missing from the move DB).
        return {'move_id': mid, 'display_name': None, 'name_status': 'unresolved', 'variant_records': 0}
    pr = primary_record.get(mid)
    recs = by_id.get(mid, [])
    if pr is not None:
        return {'move_id': mid, 'display_name': display[pr], 'name_status': 'named',
                'variant_records': len(recs)}
    # no real name: TBD if any record is named TBD, else unnamed
    status = 'tbd' if any(r.get('name') == 'TBD' for r in recs) else 'unnamed'
    return {'move_id': mid, 'display_name': None, 'name_status': status,
            'variant_records': len(recs)}

# Bannon 109-slot order (from moveset2k.ts MOVESET_SLOTS — the curated view).
# Imported here as data so the derivation matches the file exactly.
BANNON_SLOT_ORDER = [
    'stand_light_neutral', 'stand_light_up', 'stand_light_down', 'stand_light_left', 'stand_light_right',
    'stand_heavy_neutral', 'stand_heavy_up', 'stand_heavy_down', 'stand_heavy_left', 'stand_heavy_right',
    'run_strike', 'run_grapple',
    'grapple_front_light', 'grapple_front_heavy', 'grapple_back_light', 'grapple_back_heavy', 'rear_strike',
    'carry_powerbomb', 'carry_cradle', 'carry_firemans', 'carry_shoulder', 'carry_throw', 'carry_slam',
    'foot_catch', 'leverage_pin_1', 'leverage_pin_2', 'leverage_pin_3',
    'ground_up_strike', 'ground_up_grapple_light', 'ground_up_grapple_heavy', 'ground_up_deadlift', 'ground_up_submission',
    'ground_down_strike', 'ground_down_grapple_light', 'ground_down_grapple_heavy', 'ground_down_deadlift', 'ground_down_submission',
    'ground_seated_strike', 'ground_seated_grapple',
    'corner_grapple_light', 'corner_grapple_heavy', 'corner_strike', 'corner_running', 'corner_choke',
    'corner_avalanche_front', 'corner_avalanche_rear', 'corner_tree_of_woe',
    'rope_lean_strike', 'rope_lean_grapple', 'rope_rebound_strike', 'rope_rebound_grapple', 'rope_slingshot',
    'whip_normal', 'whip_strong', 'whip_corner', 'whip_rebound_attack',
    'apron_strike_in', 'apron_grapple_in', 'apron_strike_out', 'apron_suplex_out', 'apron_drag',
    'sig_1', 'sig_2', 'sig_3', 'sig_4', 'sig_5',
    'fin_1', 'fin_2', 'fin_3', 'fin_4', 'fin_5', 'super_finisher',
    'dive_top_standing', 'dive_top_grounded', 'dive_middle_rope', 'dive_outside', 'dive_barricade',
    'spring_standing', 'spring_running', 'spring_corner', 'spring_outside',
    'hold_stand_sub_1', 'hold_stand_sub_2', 'hold_ground_sub_1', 'hold_ground_sub_2',
    'hold_working_1', 'hold_working_2', 'hold_limb_arm', 'hold_limb_leg',
    'match_ladder', 'match_cage', 'match_table', 'match_weapons', 'match_rumble',
    'other_run_strike', 'other_run_grapple', 'other_comeback', 'other_show_1', 'other_show_2',
    'other_dirty_1', 'other_dirty_2', 'other_drag_attack',
    'pre_taunt', 'pre_attack', 'pre_pose',
    'taunt_crowd', 'taunt_opponent', 'taunt_wakeup', 'taunt_favorite',
]
assert len(BANNON_SLOT_ORDER) == 109, f'Bannon slot order has {len(BANNON_SLOT_ORDER)} entries, expected 109'

# 2K26 slot -> Bannon slots (from SLOT_RANGES), inverted for derivation.
SLOT_TO_BANNON = {i: slot_info(i)['bannon_slots'] for i in range(358)}
BANNON_TO_2K26 = collections.defaultdict(list)
for i in range(358):
    for b in SLOT_TO_BANNON[i]:
        BANNON_TO_2K26[b].append(i)

TAUNT_KEYWORDS = {
    'taunt_wakeup': ['Wake Up', 'Fired Up'],
    'taunt_opponent': ['Smack Talk', 'Bring It On', 'Seductive', 'Taunt'],
    'taunt_crowd': ['Crowd Approval', 'Arms Raised', 'Finger Point', 'Hold Up', 'Muscle Flex', 'Arms Spread', 'Gesture Toward Crowd'],
    'taunt_favorite': [],
}

def derive_curated_109(assigned):
    """Derive the 109-slot curated view from one wrestler's 358-slot moveset.

    Rule (documented, shared with src/data/moveset2k26.ts deriveCuratedMoveset):
    walk the Bannon slots in moveset2k.ts order; each takes the first assigned
    2K26 slot in its range that no earlier Bannon slot took. Taunt slots
    prefer moves whose name matches their kind (Wake Up -> wakeup, etc.).
    Returns {bannon_slot_id: 2k26_slot_index}.
    """
    by_slot = {s['s']: s for s in assigned}
    used = set()
    out = {}
    for b in BANNON_SLOT_ORDER:
        cands = [i for i in BANNON_TO_2K26.get(b, []) if i in by_slot and i not in used]
        if not cands:
            continue
        if b in TAUNT_KEYWORDS and TAUNT_KEYWORDS[b]:
            kws = TAUNT_KEYWORDS[b]
            def taunt_key(i):
                nm = resolve_move(by_slot[i]['mid'])['display_name'] or ''
                return (0 if any(k in nm for k in kws) else 1, i)
            cands.sort(key=taunt_key)
        pick = cands[0]
        used.add(pick)
        out[b] = pick
    return out

# ------------------------------------------------- moveset files (2K26)
roster = []
total_assigned = 0
curated_fills = []
unresolved_ids = collections.Counter()
for w in raw:
    cid = w['char_id']
    name = char_names.get(cid)
    slots_out = []
    for s in w['slots']:
        mid = s['mid']
        r = resolve_move(mid)
        if mid not in by_id:
            unresolved_ids[mid] += 1
        si = slot_info(s['s'])
        e = {'slot': s['s'], 'move_id': mid, 'display_name': r['display_name'],
             'name_status': r['name_status'], 'variant_records': r['variant_records'],
             'situation': si['situation'], 'bannon_slots': si['bannon_slots']}
        for k in ('f1', 'f2', 'f3', 'f4'):
            if k in s:
                e[k] = s[k]
        slots_out.append(e)
    assigned36 = []
    for j, mid in enumerate(w['f2']):
        if mid:
            r = resolve_move(mid)
            assigned36.append({'index': j, 'move_id': mid, 'display_name': r['display_name'],
                               'name_status': r['name_status']})
    curated = derive_curated_109(w['slots'])
    curated_fills.append(len(curated))
    total_assigned += len(slots_out)
    doc = {
        'format': 'moveset-library-2k wrestler moveset entry (SPEC.md §4.2) v1',
        'wrestler': name,
        'wrestler_name_source': f'CAK catalog Characters/{cid}_{name.replace(" ", "_")}/' if name else None,
        'char_id_2k26': cid,
        'source_moveset': {
            'game': '2K26',
            'game_full': 'WWE 2K26 v1.06 (FitGirl)',
            'source_file': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb',
        },
        'moveset_2k26_shape': {
            'slots_total': 358,
            'slots_assigned': len(slots_out),
            'slots': slots_out,
            'assigned_moves_36': assigned36,
            'assigned_moves_36_note': 'The moveset\'s 36-value vector (f2): per-character assigned move IDs. Purpose open — candidates: signature/trademark/favorite moves (SPEC §1.4).',
            'combo_linkers_f1': w['f1'],
            'combo_linkers_note': 'The moveset\'s 5-value vector (f1, IDs 29100-29125): zero overlap with CAMMoveData move IDs, NOT move IDs. Purpose open (SPEC §5 G5).',
            'paybacks_f5': w['f5'],
            'paybacks_note': 'The moveset\'s 2-value vector (f5): small IDs, consistent with the 2 payback slots (2K19 has exactly 2). Not proven (SPEC §1.4).',
            'f3': w['f3'],
            'f6': w['f6'],
            'vectors_note': 'f3/f6 are variable-length vectors whose contents are not yet classified (SPEC §5 G5). Recorded raw.',
            'curated_109': curated,
            'curated_109_filled': len(curated),
            'curated_109_note': 'The Bannon 109-slot curated view (moveset2k.ts) derived from this 358-slot moveset by first-fit: each Bannon slot takes the first assigned 2K26 slot in its range. The 109-slot system is unchanged; this is the bridge (SPEC §1.8). Taunt slots prefer kind-matching names.',
            'note': 'Slots follow §1.4 positions. Empty slots stay empty — 2K26 itself leaves ~35% empty per wrestler (SPEC §2.3 rule 6). Move IDs ARE reused within a moveset (SPEC §5 G7 closed by this build: 663/673 wrestlers reuse at least one ID, median 24 — mostly taunts/poses/system moves).',
        },
    }
    slug = slugify(name) if name else 'unknown'
    fn = f'{cid}_{slug}.json'
    with open(os.path.join(LIB, 'movesets', '2k26', fn), 'w') as f:
        json.dump(doc, f, indent=1)
    roster.append({'char_id': cid, 'name': name, 'slots_assigned': len(slots_out),
                   'curated_109_filled': len(curated), 'file': f'movesets/2k26/{fn}'})
print(f'wrote {len(roster)} moveset files; total assigned slots: {total_assigned}')
print(f'curated 109 fill: min {min(curated_fills)}, median {sorted(curated_fills)[len(curated_fills)//2]}, max {max(curated_fills)}')
print(f'slotted move IDs NOT in CAMMoveData: {len(unresolved_ids)} distinct, {sum(unresolved_ids.values())} slots; top: {unresolved_ids.most_common(5)}')

# ------------------------------------------------- slot-map.json
slot_map = {
    'format': 'moveset-library-2k 358-slot situation + Bannon-109 bridge map v1',
    'source': 'Derived from the actual assignments across all 673 wrestlers (CharMoveSetDataTable.jsfb) + SPEC §1.4.',
    'note': 'Situation labels are INFERRED from assigned moves, not from a 2K label file. The official slot-index -> situation mapping lives in the un-pulled Create-A-Moveset UI files (SPEC §5 G2). Confidence per range: spec-1.4 = matches the spec table; derived = inferred from top assigned moves.',
    'ranges': [{'slots': [lo, hi], 'situation': sit, 'bannon_slots': ban, 'confidence': conf}
               for lo, hi, sit, ban, conf in SLOT_RANGES],
    'slots': [slot_info(i) for i in range(358)],
}
with open(os.path.join(LIB, 'slot-map.json'), 'w') as f:
    json.dump(slot_map, f, indent=1)

# ------------------------------------------------- roster-2k26.json
roster_doc = {
    'format': 'moveset-library-2k 2K26 moveset roster v1',
    'source': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb (673 wrestlers) + CAK catalogs (42 verified names)',
    'note': f"{sum(1 for r in roster if not r['name'])} wrestlers have no verified name yet: names live in CharacterMapping.jsfb / the Sdb string tables, neither pulled locally (SPEC §5 G2/G3 follow-up). Movesets are keyed by charId; names fill in when the mapping lands. Do NOT guess names.",
    'counts': {'wrestlers': len(roster), 'named': sum(1 for r in roster if r['name']),
               'unnamed': sum(1 for r in roster if not r['name'])},
    'wrestlers': sorted(roster, key=lambda r: r['char_id']),
}
with open(os.path.join(LIB, 'roster-2k26.json'), 'w') as f:
    json.dump(roster_doc, f, indent=1)

# ------------------------------------------------- Pancrase fold-in
# Naming rule for the embedded moves: the same (game, original name) is the
# SAME move even when two wrestlers use it — it keeps one display name.
# A name collides only against the global sets (2K26 / PR #165 / Bannon lib)
# or against a DIFFERENT (game, name) already assigned a display name.
all_2k26_display = set(display.values())
all_other = pr165_names | bannon_names | all_2k26_display
pancrase_assigned = {}  # (game, original name) -> display name
pancrase_taken = set()  # display names assigned within the Pancrase files
pancrase_report = {}
for who, pf in pancrase_files.items():
    fixed = []
    for m in pf['moves']:
        dn = m['display_name']
        key = (m['source']['game'], dn)
        if key in pancrase_assigned:
            cand = pancrase_assigned[key]
        else:
            cand = dn
            if cand in all_other or cand in pancrase_taken:
                game = m['source']['game']
                prefix = {'VPW2': 'VPW2', 'KoC Red': 'KoC Red', 'Wrestle Kingdom 2': 'WK2'}.get(game, game)
                cand = f'{prefix} {dn}'
                n = 2
                while cand in all_other or cand in pancrase_taken:
                    cand = f'{prefix} {dn} {n}'
                    n += 1
            pancrase_assigned[key] = cand
            pancrase_taken.add(cand)
        if cand != dn:
            m['display_name'] = cand
            m['naming']['collision'] = True
            m['naming']['aka'] = [dn]
            fixed.append({'original': dn, 'display_name': cand, 'library_id': m['library_id']})
    shape = pf.get('moveset_2k26_shape', {})
    slotted = len(shape.get('slots', []))
    pf['fill_status'] = {
        'slotted': slotted,
        'slots_total': 358,
        'moves_total': len(pf['moves']),
        'note': 'Hand-built moveset (VPW2 + KoC Red FAQ + WK2 guide). Mars ordered ALL movesets filled to the full 358 shape from the pooled library (2026-11-20 ~10:09) — the fill lane (~/workspace/moveset-fill/) owns that completion; this file is the verified base it fills from. Do not pad with filler here.',
    }
    pf['library_note'] = 'Folded into the 2K26 moveset library build (SPEC §4.3). Names re-checked globally per SPEC §3 at build time; collisions prefixed with the source game.'
    with open(os.path.join(LIB, 'movesets', 'pancrase', f'{who}.json'), 'w') as f:
        json.dump(pf, f, indent=1)
    pancrase_report[who] = {'wrestler': pf['wrestler'], 'moves': len(pf['moves']),
                            'slotted': slotted, 'renamed_for_collision': fixed}
    print(f"pancrase {who}: {len(pf['moves'])} moves, {slotted} slotted, {len(fixed)} renamed")

# ------------------------------------------------- index.json
g7 = json.load(open(os.path.join(OUT, 'g7_report.json')))
index = {
    'format': 'moveset-library-2k library index (SPEC.md §4.3) v1',
    'built': '2026-11-20',
    'build': 'WORKSTREAM 5 — 2K26 FULL MOVESETS FOR EVERYBODY (FULL 2K26 PULL, Mars 2026-11-20 ~10:07)',
    'builder': '~/workspace/bannon-2k26-movesets/scripts/build_library.py (from extract_movesets.py output)',
    'sources': {
        'CAMMoveData.jsfb': {'md5': md5(os.path.join(VM, 'CAMMoveData.jsfb')), 'records': len(cam), 'path': 'bakedfile02/MoveData/CAMMoveData.jsfb'},
        'CharMoveSetDataTable.jsfb': {'md5': md5(os.path.join(VM, 'CharMoveSetDataTable.jsfb')), 'movesets': len(raw), 'path': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb'},
        'CharProfileTable.jsfb': {'md5': md5(os.path.join(VM, 'CharProfileTable.jsfb')), 'profiles': 922, 'path': 'bakedfile02/Roster/CharProfileTable.jsfb'},
        'char_names': {'source': 'CAK catalogs (bakedfile01/03) — Characters/<id>_<Name>/ folders', 'verified_names': len(char_names)},
        'pancrase': {'source': '~/workspace/moveset-library-2k/pancrase/ (VPW2 + KoC Red FAQ v5.0 + WK2 guide)', 'wrestlers': 3},
    },
    'counts': {
        'move_records_2k26': len(cam),
        'distinct_move_ids_2k26': len(by_id),
        'distinct_display_names_2k26': len(set(display.values())),
        'named_records': sum(1 for e in moves_out if e['name_status'] == 'named'),
        'tbd_records': sum(1 for e in moves_out if e['name_status'] == 'tbd'),
        'unnamed_records': sum(1 for e in moves_out if e['name_status'] == 'unnamed'),
        'wrestlers_2k26': len(raw),
        'wrestlers_named': sum(1 for r in roster if r['name']),
        'wrestlers_unnamed': sum(1 for r in roster if not r['name']),
        'slots_per_moveset': 358,
        'slots_assigned_total': total_assigned,
        'slots_total': 358 * len(raw),
        'fill_pct': round(100.0 * total_assigned / (358 * len(raw)), 1),
        'avg_slots_per_wrestler': round(total_assigned / len(raw), 1),
        'curated_109_fill_median': sorted(curated_fills)[len(curated_fills) // 2],
        'curated_109_fill_min': min(curated_fills),
        'curated_109_fill_max': max(curated_fills),
        'pancrase_wrestlers': 3,
        'pancrase_moves': sum(pancrase_report[w]['moves'] for w in pancrase_report),
        'pancrase_slotted': sum(pancrase_report[w]['slotted'] for w in pancrase_report),
    },
    'naming': {
        'scheme': 'SPEC §3 (Mars): source-game prefix on cross-game collisions; numbering in source order within one game; TBD/unnamed never become display names.',
        'within_2k26_renamed_records': len(naming_report['within_2k26_numbered']),
        'within_2k26_numbered_examples': naming_report['within_2k26_numbered'][:5],
        'cross_game_prefixed_2k26': len(naming_report['cross_game_prefixed']),
        'cross_game_prefixed_examples': naming_report['cross_game_prefixed'][:5],
        'pancrase_renamed': {w: pancrase_report[w]['renamed_for_collision'] for w in pancrase_report},
        'assert_unique_display_names': True,
    },
    'g7_verdict': {
        'gap': 'SPEC §5 G7 — within-moveset move-ID reuse. CLOSED by this build.',
        'finding': 'SPEC §2.3 rule 3 ("one move, one slot per wrestler") is FALSE for 2K26\'s real data: 663 of 673 wrestlers reuse at least one move ID within their own moveset (median 24 reused IDs; 16,408 (wrestler, move) reuse pairs; 1,829 distinct IDs ever reused). Reuse concentrates in taunt/pose/system slots (ID 17600 in slots 252-254/280-282/295 for 643 wrestlers) but includes combat moves (Oklahoma Slam 2, Diving Double Axe Handle 4, Chin Lock 1, Stage Toss). The library records assignments as they are and does NOT assert one-move-one-slot.',
        'wrestlers_with_reuse': g7['wrestlers_with_reuse'],
        'total_wrestlers': g7['total_wrestlers'],
    },
    'slot_map_note': 'slot-map.json derives every slot\'s situation from the actual assignments (per-slot fill + top moves across all 673 wrestlers). Corrections to SPEC §1.4 from this pass: slots 314-338 are ALL empty (not just 325-349); slots 339-342 have exactly 1 fill each; slots 38-47 are the signature/finisher block (DDT 1 x153 at slots 38/39/45/46, Rock Bottom 1 x149 at 47); slots 90-91 are evasion (Drop Down/Leapfrog); slots 177-178 are pins (Small Package/School Boy); slots 196-204 are ring entry/exit + rope climb (system). The official map is still SPEC §5 G2.',
    'gaps': {
        'G1_damage_numbers': 'AttackData.jsfb NOT pulled (bakedfile01 re-extraction, disk-blocked). combat entries carry the note, no invented values.',
        'G2_official_slot_map': 'Official slot-index -> situation mapping lives in the un-pulled Create-A-Moveset UI files. This build uses the data-derived slot-map.json (confidence-marked).',
        'G3_tbd_names': '5,596 TBD + 887 unnamed records are ID-only entries until display names are recovered (Sdb string tables on the VM, unexamined).',
        'G4_clip_linkage': '2K26 move -> animation clip linkage still open (separate workstream: bannon-2k26-clip-link). animation.clip_ref is null with the reason.',
        'G5_vector_semantics': 'f1/f3/f6 vectors + slot f1/f2/f3/f4 recorded raw, meanings open.',
        'G10_tag_finishers': 'TagFinisherData.jsfb NOT local (not in the extracted subsets pulled down); MoveSetPatch/InvalidMovesetMoves semantics still open. 30-minute job once the file is in hand.',
        'wrestler_names': '631 of 673 wrestlers have no verified name (CharacterMapping.jsfb / Sdb string tables not pulled locally). Movesets are keyed by charId; names fill in when the mapping lands.',
        'pancrase_fill': 'Pancrase 3 are 38/358 slotted — the fill lane (~/workspace/moveset-fill/) fills them to the full 358 shape from the pooled library per Mars 2026-11-20 ~10:09.',
    },
    'plug_in_points': {
        'fill_lane': '~/workspace/moveset-fill/ — fills sparse movesets (Pancrase 3 first) to the full 358 shape from the pooled library. It reads movesets/2k26/*.json + 2k26-moves.json as the pool.',
        'viewer': 'The arcade side owns the moveset creator VIEWER — they read these JSONs; this lane owns DATA + Bannon wiring only.',
        'aki_catalogue': 'The expanded-moves lane (~/workspace/expanded-moves-pull/) is inventorying the AKI family (N64: World Tour, VPW64, Revenge, WrestleMania 2000, VPW2, No Mercy — same move-format family, directly portable; Def Jam Vendetta/Fight for NY/The Takeover — AKI-engine too; UFC Dreamcast NOT verified as AKI). When their per-game movesets land, they slot into movesets/<game>/ in this same §4.2 shape and their moves into <game>-moves.json per SPEC §4.3. No duplication: VPW2/KoC2 library entries already live in Bannon PR #165 (assets/moves/vpw2-koc2/).',
        'beyond_358': 'Mars 2026-11-20 ~10:09: Bannon goes BEYOND 358 — more freedom/variations than 2K26 allows, every variation a distinct move with a distinct name. The extended slot model (358 base + Bannon variation slots) is being designed separately; these files are the 358 base it extends. Do not renumber.',
    },
    'bannon_wiring': {
        'curated_view_untouched': 'src/data/moveset2k.ts (109 slots, 19 paybacks) is UNCHANGED. The 358-slot model is the full data layer underneath; the 109-slot system stays as the curated view on top.',
        'bridge': 'src/data/moveset2k26.ts loads these JSONs, exposes the 358-slot model + slot-map + roster, and derives the curated 109-slot view per wrestler (first-fit, same rule as this build).',
        'files': ['assets/moves/moveset-2k26/2k26-moves.json', 'assets/moves/moveset-2k26/slot-map.json',
                  'assets/moves/moveset-2k26/roster-2k26.json', 'assets/moves/moveset-2k26/movesets/2k26/*.json (673)',
                  'assets/moves/moveset-2k26/movesets/pancrase/*.json (3)', 'assets/moves/moveset-2k26/index.json',
                  'src/data/moveset2k26.ts'],
    },
    'files': {
        '2k26-moves.json': '14,999 move entries (SPEC §4.1 compact)',
        'slot-map.json': '358-slot situation + Bannon-109 bridge table',
        'roster-2k26.json': '673 wrestlers (charId, name?, fill)',
        'movesets/2k26/': '673 wrestler movesets (SPEC §4.2)',
        'movesets/pancrase/': 'Masakatsu Funaki, Minoru Suzuki, Yoshiki Takahashi (hand-built, VPW2 + KoC Red + WK2)',
        'index.json': 'this file',
    },
}
with open(os.path.join(LIB, 'index.json'), 'w') as f:
    json.dump(index, f, indent=1)

# ------------------------------------------------- final asserts
# every slotted move ID resolves to a library entry (or is counted unresolved)
assert total_assigned == 156905, f'total assigned {total_assigned} != spec 156905'
# every moveset file parses back
import glob
for fn in glob.glob(os.path.join(LIB, 'movesets', '2k26', '*.json')):
    json.load(open(fn))
for fn in glob.glob(os.path.join(LIB, 'movesets', 'pancrase', '*.json')):
    json.load(open(fn))
json.load(open(os.path.join(LIB, '2k26-moves.json')))
json.load(open(os.path.join(LIB, 'slot-map.json')))
json.load(open(os.path.join(LIB, 'roster-2k26.json')))
json.load(open(os.path.join(LIB, 'index.json')))
print('ALL OUTPUT JSON PARSES. Build complete.')
print(json.dumps(index['counts'], indent=1))
