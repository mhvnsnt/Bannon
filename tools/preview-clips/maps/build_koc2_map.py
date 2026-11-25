#!/usr/bin/env python3
"""Build the KoC2 move -> MVS-motion map for the moveset-creator preview clips.

Sources (all verified in-session 2026-11-21):
  * library: ~/workspace/moveset-creator-features/app/data/library.json
    ('moves' dict; 2,933 'koc2_*' entries, built by the moveset-fill
    pipeline from the KoC2 rosterdb 2008 move list via mars_naming()).
  * 2008 move list: ~/workspace/koc2-vpw2-moveside/work/koc2-rosterdb.json
    lists.moves (3,022 entries, id/jp/en). Library = this list minus the
    89 placeholders ('Do Nothing' x81, 'Get Up' x8, incl. mid 0).
  * MoveBase: .../anim-side-by-side/work/v11_mvs/kc2fire000/file02006.bin
    (MoveBase file 2006: 121 groups, 4,209 moves). 2011 index = 2008 id + 591
    (verified: 2008[2900] 'German Suplex Hold' == 2011[3491]; 2011 file
    names match 2008 JP names 2597/3022, rest string variants).
    Forward map (MoveBase table1/table3) == inverted motion_to_moves.json
    with ZERO mismatches over all 4,155 moves with motions.
  * motion_to_moves.json: MVS id -> [[move2011, slot], ...] (reverse map).
  * mvs_scan.json: [mvs_id, frames, j1_excursion, ?, ?] per MVS file.
  * Proof manifest: .../anim-side-by-side/koc2-clips/manifest.json
    (10 moves with verified phase structures).
  * Chained v12 German: ~/workspace/anim-real-models/koc2-clips-v12/
    mixamo-fixed/german_suplex__full__{P1,P2}.json (+ phase clips with
    _koc2.mvs_file) — proves the interleaved P1/P2 slot rule.

Slot rules (proven, not assumed):
  * Even slot count n: adjacent pairs (0,1),(2,3),... = (P1,P2) per phase.
    (Manifest rule: "Even motion index = P1, odd = P2"; German 7641-7646
    phase clips confirm interleaving: 7641=P1-ph1, 7642=P2-ph1, ...).
  * Odd slot count n>1: slot 0 is a P1-only lead phase (setup/run —
    Mountain Bomb 1026: slot 0 = shared run 3787, then pair 3848/3849);
    remaining slots pair up (1,2),(3,4),.... Frame-equality test over all
    odd moves: solo-first wins 79, solo-last wins 6 (ties 135); 160/220
    odd moves share slot 0 across moves (generic lead-in) vs 75 sharing
    the last slot. Move 980 (5 slots) is the clean proof: pairs
    (920,922)=173f/173f and (921,923)=232f/232f under solo-first.
  * Count 1: P1-only solo move (p2_mvs null).

Phase names: 6-slot -> ['phase1','hold','release'] (WORKLOG: phase 1 throw,
phase 2 static hold, phase 3 release/recovery); proof-set moves keep their
manifest phase names where they differ (frog splash, mountain bomb).
Other counts get generic labels (documented in the report).

Placeholder flag: a move whose phase-1 pair is the generic grapple
sequence (215,216) or (217,218) — the WORKLOG-documented placeholder
motions ("contain NO flip... DO NOT SHIP"). Only 2 of the 28 are FULLY
generic (all phases generic: 1199 Powerbomb, 1214 German); the other 26
open with the generic 9f/18f tie-up and continue with the entry's own
low-flip phases. 'generic_phases' lists, per move, the phase labels whose
motions are ALL generic (also catches 5 moves whose LAST phase reuses
the generic recovery 2298/2299 or 2836/2837 while the throw is real).

Outputs (this dir):
  * koc2-map.json        {library_id: {p1_mvs, p2_mvs, phases, name,
                          source, move2008, move2011, motion_count,
                          placeholder?, note?, unmapped_reason?}}
  * koc2-name-index.json {normalized-name: [library_ids]}
  * koc2-map-report.md   counts, unmapped list, unreferenced-MVS analysis
"""
import json
import os
import re
import struct
from collections import Counter, defaultdict

WS = os.path.expanduser('~/workspace')
OUT = os.path.dirname(os.path.abspath(__file__))

LIB = f'{WS}/moveset-creator-features/app/data/library.json'
ROSTERDB = f'{WS}/koc2-vpw2-moveside/work/koc2-rosterdb.json'
MOVEBASE = (f'{WS}/koc2-vpw2-moveside/anim-side-by-side/work/v11_mvs/'
            'kc2fire000/file02006.bin')
MVS_SCAN = (f'{WS}/koc2-vpw2-moveside/anim-side-by-side/work/mvs_scan.json')
MANIFEST = (f'{WS}/koc2-vpw2-moveside/anim-side-by-side/koc2-clips/'
            'manifest.json')
M2M = (f'{WS}/koc2-vpw2-moveside/anim-side-by-side/work/motion_to_moves.json')

# --- mars_naming() replication (fill_movesets.py, verbatim logic) ---------
def slug(name):
    s = re.sub(r'[^a-z0-9]+', '_', name.lower()).strip('_')
    return re.sub(r'_+', '_', s)

def norm(name):
    return ' '.join(re.sub(r'[^a-z0-9 ]', ' ', name.lower()).split())

def base_name(name):
    return re.sub(r'\s+\d+$', '', name.strip())

def orig_number(name):
    m = re.search(r'\s+(\d+)$', name.strip())
    return int(m.group(1)) if m else None

GAME_PREFIXES = ['VPW2 ', 'KoC2 ', 'No Mercy ', '2K26 ', 'WK2 ', 'KoC Red ']

def strip_game_prefix(display_name):
    for p in GAME_PREFIXES:
        if display_name.startswith(p):
            return display_name[len(p):]
    return display_name

# --- load ------------------------------------------------------------------
lib = json.load(open(LIB))['moves']
koc_lib = {k: v for k, v in lib.items() if k.startswith('koc2_')}
rdb = json.load(open(ROSTERDB))
moves2008 = rdb['lists']['moves']
assert len(moves2008) == 3022
assert len(koc_lib) == 2933, len(koc_lib)

# MoveBase forward map: 2011 idx -> [motion ids in slot order]
d = open(MOVEBASE, 'rb').read()
n0, n1, n2, n3 = struct.unpack_from('<IIII', d, 0)
assert (n0, n1, n2, n3) == (121, 4209, 4209, 11787)
t0, t1 = 0x10, 0x10 + n0 * 4
t2, t3 = t1 + n1 * 8, t1 + n1 * 8 + n2 * 60
assert t3 + n3 * 2 == len(d)
GROUPS = [struct.unpack_from('<HH', d, t0 + g * 4) for g in range(n0)]  # (size, start)

def motions_for_2011(idx):
    _b0, cnt, _pad, _t2i, t3i = struct.unpack_from('<HbBHH', d, t1 + idx * 8)
    return [struct.unpack_from('<H', d, t3 + (t3i + k) * 2)[0]
            for k in range(max(0, cnt))]

FWD = {i: motions_for_2011(i) for i in range(n1) if motions_for_2011(i)}

# cross-check vs motion_to_moves.json (reverse map)
m2m = json.load(open(M2M))
inv = defaultdict(dict)
for k, v in m2m.items():
    for a, b in v:
        inv[a][b] = int(k)
inv2 = {a: [inv[a][s] for s in sorted(inv[a])] for a in inv}
assert inv2 == FWD, 'forward map != motion_to_moves inversion'
print(f'[ok] MoveBase forward map == motion_to_moves inversion '
      f'({len(FWD)} moves with motions)')

scan = json.load(open(MVS_SCAN))
FRAMES = {r[0]: r[1] for r in scan}
J1EXC = {r[0]: r[2] for r in scan}

manifest = json.load(open(MANIFEST))
PROOF_PHASES = {}   # 2011 idx -> [phase names]
PROOF_SLOTS = {}    # 2011 idx -> [(phase, p1_mvs, p2_mvs)]
for m in manifest['moves']:
    idx = m['move2011']
    PROOF_PHASES[idx] = [ph['phase'] for ph in m['phases']]
    PROOF_SLOTS[idx] = [(ph['phase'],
                         ph['clips'].get('P1', {}).get('mvs'),
                         ph['clips'].get('P2', {}).get('mvs'))
                        for ph in m['phases']]
    # verify proof slots against MoveBase (order + contents)
    flat = [x for _ph, p1, p2 in PROOF_SLOTS[idx] for x in (p1, p2)
            if x is not None]
    assert flat == FWD[idx], f'proof move {idx} slots != MoveBase'
print(f'[ok] all {len(PROOF_PHASES)} proof-set phase structures match MoveBase')

# --- replicate mars_naming for KoC2 ---------------------------------------
# pool entries: 2008 list minus placeholders (same exclusion as build_pool)
entries = []   # (mid, name_original)
for m in moves2008:
    mid, name = m['id'], m['en']
    if name in ('Do Nothing', 'Get Up') or mid == 0:
        continue
    entries.append((mid, name))
assert len(entries) == 2933, len(entries)

# cross-game prefix decision, computed from the library itself: a base name
# gets the 'KoC2 ' prefix iff the same base name exists in another game.
base_games = defaultdict(set)
for _lid, v in lib.items():
    base_games[norm(base_name(strip_game_prefix(v['n'])))].add(v['g'])
assert all(len(v) >= 1 for v in base_games.values())

by_base = defaultdict(list)
for mid, name in entries:
    by_base[norm(base_name(name))].append((mid, name))

display = {}   # mid -> display_name
for base_norm, es in by_base.items():
    prefix = len(base_games[base_norm]) > 1
    pfx = 'KoC2 ' if prefix else ''
    numbered = sorted([e for e in es if orig_number(e[1]) is not None],
                      key=lambda e: e[0])
    unnumbered = sorted([e for e in es if orig_number(e[1]) is None],
                        key=lambda e: e[0])
    taken = set()
    for mid, name in numbered:
        cand = pfx + name
        if cand in taken:
            n = (orig_number(name) or 1) + 1
            while f'{pfx}{base_name(name)} {n}' in taken:
                n += 1
            cand = f'{pfx}{base_name(name)} {n}'
        taken.add(cand)
        display[mid] = cand
    for mid, name in unnumbered:
        cand = pfx + name
        if cand not in taken:
            taken.add(cand)
            display[mid] = cand
            continue
        n = 2
        while f'{pfx}{name} {n}' in taken:
            n += 1
        cand = f'{pfx}{name} {n}'
        taken.add(cand)
        display[mid] = cand

# library_id = 'koc2_' + slug(display_name), then the global slug-collision
# pass (collisions are within-game only: game prefixes differ). The global
# sort is by str(pool_key) == "('KoC2', <mid>)" — lexicographic on mid.
libid = {}
for mid in display:
    libid[mid] = 'koc2_' + slug(display[mid])
seen = {}
for mid in sorted(display, key=lambda m: str(('KoC2', m))):
    l = libid[mid]
    if l in seen:
        n = 2
        while f'{l}_{n}' in seen:
            n += 1
        libid[mid] = f'{l}_{n}'
    seen[libid[mid]] = mid

# --- VERIFY the replication against the real library -----------------------
pred_ids = set(libid.values())
assert pred_ids == set(koc_lib), (
    f'library_id set mismatch: predicted-only={sorted(pred_ids - set(koc_lib))[:10]} '
    f'library-only={sorted(set(koc_lib) - pred_ids)[:10]}')
mism = [(libid[m], display[m], koc_lib[libid[m]]['n'])
        for m in display if koc_lib[libid[m]]['n'] != display[m]]
assert not mism, f'display-name mismatches: {mism[:10]}'
print('[ok] mars_naming replication reproduces all 2,933 library ids + '
      'display names exactly')

MID_OF_LIBID = {libid[m]: m for m in display}

# --- build the map ----------------------------------------------------------
PLACEHOLDER_PAIRS = {(215, 216), (217, 218)}   # generic grapple sequences
GEN_MOTIONS = {215, 216, 217, 218, 2294, 2295, 2298, 2299,
               2832, 2833, 2836, 2837}  # all documented generic motions

def phase_names_for(idx, nslots):
    """Phase labels for a chained move (nslots >= 3, or 2-phase odd)."""
    if idx in PROOF_PHASES and len(PROOF_PHASES[idx]) > 1:
        # manifest-exact labels for proof moves (frog splash, mountain bomb);
        # German keeps the task-schema labels (same 3-phase structure).
        if idx == 3491:
            return ['phase1', 'hold', 'release']
        return list(PROOF_PHASES[idx])
    if nslots == 6:
        return ['phase1', 'hold', 'release']
    if nslots == 3:
        return ['setup', 'action']
    if nslots == 5:
        return ['setup', 'phase1', 'phase2']
    if nslots == 7:
        return ['setup', 'phase1', 'phase2', 'phase3']
    if nslots % 2 == 0:
        return [f'phase{i + 1}' for i in range(nslots // 2)]
    return [f'phase{i + 1}' for i in range((nslots + 1) // 2)]

kmap = {}
stats = Counter()
unmapped = []
placeholder_moves = []
for lid in sorted(koc_lib):
    mid = MID_OF_LIBID[lid]
    idx2011 = mid + 591
    ms = FWD.get(idx2011, [])
    entry = {
        'p1_mvs': None, 'p2_mvs': None, 'phases': None,
        'name': koc_lib[lid]['n'], 'source': 'koc2',
        'move2008': mid, 'move2011': idx2011, 'motion_count': len(ms),
    }
    if not ms:
        entry['unmapped_reason'] = ('no motions in MoveBase (count 0) for '
                                    f'2011 index {idx2011}')
        unmapped.append((lid, entry['name'], idx2011, entry['unmapped_reason']))
        stats['unmapped_no_motions'] += 1
        kmap[lid] = entry
        continue
    n = len(ms)
    if n == 1:
        entry['p1_mvs'] = [ms[0]]
        stats['mapped_p1_only_1slot'] += 1
    elif n % 2 == 0:
        entry['p1_mvs'] = [ms[k] for k in range(0, n, 2)]
        entry['p2_mvs'] = [ms[k] for k in range(1, n, 2)]
        if n > 2:
            entry['phases'] = phase_names_for(idx2011, n)
            stats['mapped_chained_even'] += 1
        else:
            stats['mapped_pair_single'] += 1
    else:  # odd > 1: slot 0 = P1-only lead, rest pairs (1,2),(3,4),...
        entry['p1_mvs'] = [ms[0]] + [ms[k] for k in range(1, n, 2)]
        entry['p2_mvs'] = [ms[k] for k in range(2, n, 2)]
        entry['phases'] = phase_names_for(idx2011, n)
        stats['mapped_chained_odd'] += 1
    if len(ms) >= 2 and (ms[0], ms[1]) in PLACEHOLDER_PAIRS:
        entry['placeholder'] = True
        fully = all(x in GEN_MOTIONS for x in ms)
        if fully:
            entry['note'] = ('ALL phases are generic grapple sequences '
                             f'({ms[0]}/{ms[1]} etc., no flip; placeholder '
                             'motions per the MVS lane WORKLOG) — the '
                             'preview would show only a generic grapple, '
                             'not the named move')
        else:
            entry['note'] = ('phase 1 is the generic grapple sequence '
                             f'{ms[0]}/{ms[1]} (9f/18f tie-up, no flip); '
                             'later phases are this entry\u2019s own motions '
                             'but low-flip generic variants — the fully-real '
                             'version of this throw is a later library entry')
        placeholder_moves.append(lid)
        stats['placeholder'] += 1
    # per-phase generic status (all motions of the phase in GEN_MOTIONS)
    if entry['phases'] is not None or len(ms) == 2:
        labels = entry['phases'] if entry['phases'] is not None else ['base']
        if n == 1:
            phase_motions = [[ms[0]]]
        elif n % 2 == 0:
            phase_motions = [[entry['p1_mvs'][k], entry['p2_mvs'][k]]
                             for k in range(n // 2)]
        else:
            phase_motions = [[entry['p1_mvs'][0]]] + [
                [entry['p1_mvs'][k + 1], entry['p2_mvs'][k]]
                for k in range((n - 1) // 2)]
        gen_ph = [lab for lab, pm in zip(labels, phase_motions)
                  if all(x in GEN_MOTIONS for x in pm)]
        if gen_ph:
            entry['generic_phases'] = gen_ph
            if 'placeholder' not in entry:
                entry['note'] = ('phase(s) ' + ', '.join(gen_ph) +
                                 ' reuse the generic recovery sequence; '
                                 'the throw phase itself is real')
                stats['generic_phase_partial'] += 1
    # sanity: every referenced file exists on disk (0..16659 complete)
    assert all(0 <= x <= 16659 for x in (entry['p1_mvs'] or []) +
               (entry['p2_mvs'] or [])), lid
    kmap[lid] = entry

# --- German Suplex verification vs the existing v12 chained clip -----------
GERMAN_LIB = 'koc2_german_suplex_hold'
g = kmap[GERMAN_LIB]
assert g['p1_mvs'] == [7641, 7643, 7645], g
assert g['p2_mvs'] == [7642, 7644, 7646], g
assert g['phases'] == ['phase1', 'hold', 'release'], g
assert g['move2011'] == 3491 and g['move2008'] == 2900
v12 = json.load(open(f'{WS}/anim-real-models/koc2-clips-v12/mixamo-fixed/'
                     'german_suplex__full__P1.json'))
assert v12['_chained_from'] == ['german_suplex__phase1__P1.json',
                                'german_suplex__phase2_hold__P1.json',
                                'german_suplex__phase3_release__P1.json']
assert len(v12['keys']) == 161, len(v12['keys'])
print('[ok] German Suplex: P1=[7641,7643,7645] P2=[7642,7644,7646] '
      'phases=[phase1,hold,release]; matches v12 chained clip '
      '(_chained_from 3 phases, 161 keys)')

with open(f'{OUT}/koc2-map.json', 'w') as f:
    json.dump(kmap, f, indent=1, ensure_ascii=False, sort_keys=True)
print(f'[wrote] koc2-map.json ({len(kmap)} entries)')

# --- name index --------------------------------------------------------------
def norm_name(display_name):
    """lowercase, strip punctuation; keep numbered variants distinct."""
    s = re.sub(r'[^a-z0-9 ]', ' ', display_name.lower())
    s = ' '.join(s.split())
    if not s or s.isdigit():
        # e.g. '－' / '－ 2': normalization erases the name; keep raw
        s = display_name.lower().strip()
    return s

def base_of(normalized):
    return re.sub(r'\s+\d+$', '', normalized)

index = defaultdict(set)
for lid, v in koc_lib.items():
    full = norm_name(v['n'])
    keys = {full, base_of(full)}
    stripped = strip_game_prefix(v['n'])
    if stripped != v['n']:
        fs = norm_name(stripped)
        keys |= {fs, base_of(fs)}
    for k in keys:
        if k:
            index[k].add(lid)

index = {k: sorted(v) for k, v in sorted(index.items())}
with open(f'{OUT}/koc2-name-index.json', 'w') as f:
    json.dump(index, f, indent=1, ensure_ascii=False, sort_keys=True)
print(f'[wrote] koc2-name-index.json ({len(index)} keys)')

# --- stats + unreferenced-MVS analysis --------------------------------------
mapped = sum(1 for e in kmap.values() if e['p1_mvs'] is not None)
with_p2 = sum(1 for e in kmap.values() if e['p2_mvs'])
p1_only = mapped - with_p2
chained = sum(1 for e in kmap.values() if e['phases'] is not None)
print(f'mapped: {mapped}/2933 (with P2: {with_p2}, P1-only: {p1_only}, '
      f'unmapped: {len(unmapped)}); chained (multi-phase): {chained}; '
      f'single-MVS/clip: {mapped - chained}; placeholder: '
      f'{len(placeholder_moves)}')

referenced = set()
for e in kmap.values():
    referenced.update(e['p1_mvs'] or [])
    referenced.update(e['p2_mvs'] or [])
print(f'MVS files referenced by library moves: {len(referenced)} '
      f'(of 8,330 unique; 16,660 files on disk incl. the 8330+ mirror)')

# who references the rest? (MoveBase moves outside the library set)
lib_2011 = {MID_OF_LIBID[l] + 591 for l in koc_lib}
def group_of(idx):
    for g, (size, start) in enumerate(GROUPS):
        if start <= idx < start + size:
            return g
    return None

ref_by_move = defaultdict(set)   # mvs -> set of 2011 idx
for idx, ms in FWD.items():
    for m in ms:
        ref_by_move[m].add(idx)

unref = [m for m in range(8330) if m not in referenced]
cats = Counter()
unref_detail = defaultdict(list)
for m in unref:
    users = ref_by_move.get(m, set())
    if not users:
        cats['orphan_no_movebase_move'] += 1
        unref_detail['orphan'].append(m)
        continue
    gs = Counter(group_of(u) for u in users)
    if all(u < 591 for u in users):
        cats['group0_system_only'] += 1
        unref_detail['group0'].append(m)
    elif all(u > 3612 for u in users):
        cats['extra_range_only_3613_4208'] += 1
        unref_detail['extra'].append(m)
    elif all(591 <= u <= 3612 for u in users):
        cats['named_range_nonlibrary_only'] += 1
        unref_detail['named_nonlib'].append(m)
    else:
        cats['mixed_users'] += 1
        unref_detail['mixed'].append(m)
print('unreferenced (0-8329) by category:', dict(cats))
print('  8330-16659: all byte-identical duplicates of 0-8329 '
      '(ExtraMotion mirror; 8,330 files)')
print('  orphans:', sorted(unref_detail['orphan']))

# save analysis for the report
json.dump({
    'stats': dict(stats),
    'mapped': mapped, 'with_p2': with_p2, 'p1_only': p1_only,
    'chained': chained, 'unmapped': unmapped,
    'placeholder_moves': sorted(placeholder_moves),
    'referenced_count': len(referenced),
    'unref_cats': dict(cats),
    'unref_detail': {k: sorted(v) for k, v in unref_detail.items()},
}, open(f'{OUT}/koc2-map-analysis.json', 'w'), indent=1)
print('[wrote] koc2-map-analysis.json')
