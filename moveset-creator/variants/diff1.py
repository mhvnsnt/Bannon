#!/usr/bin/env python3
"""Diff our 209 movesets vs real 2K26 movesets for the mapped wrestlers.

Sources:
  - Real 2K26: movesets_raw.json (673 charIds, from CharMoveSetDataTable.jsfb)
  - Ours: moveset-creator-v2/app/data/wrestlers/*.json (run #4, 55,410 slots)
  - Library: moveset-creator-v2/app/data/library.json (13,499 moves)
  - Names: bannon-2k26-movesets/out/library/2k26-moves.json (14,999 records)
Outputs: diff1.out (human) + diff1.json (machine, for the pinning step).
"""
import json, os

W = '/home/hatch/workspace/moveset-variants'
CREATOR = '/home/hatch/workspace/moveset-creator-v2/app/data'

MAPPING = {
    'shinsuke-nakamura': (630, 'confirmed'),
    'akira': (707, 'confirmed'),
    'vader': (337, 'confirmed'),
    'jamal': (1301, 'confirmed'),
    'd-lo-brown': (1328, 'confirmed'),
    'great-muta': (1117, 'confirmed'),
    'keiji-mutoh': (1117, 'confirmed'),
    'johnny-ace': (1281, 'probable'),
}

# WRESTLING + TAUNT slot ranges from fill_movesets SLOT_RANGES (kind field).
# System slots are modal fills by design — diffed separately, never pinned.
import sys
sys.path.insert(0, W)
from fill_movesets import SLOT_RANGES, SYSTEM_RANGES
WRESTLING_SLOTS = set()
for lo, hi, sit, ban, kind in SLOT_RANGES:
    if kind in ('wrestling', 'taunt'):
        WRESTLING_SLOTS.update(range(lo, hi + 1))

raw = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json'))
real = {e['char_id']: {s['s']: s['mid'] for s in e['slots']} for e in raw}

lib = json.load(open(CREATOR + '/library.json'))['moves']
k26_to_lib = {}
for lid, e in lib.items():
    if e.get('k26') is not None:
        k26_to_lib.setdefault(e['k26'], []).append(lid)
lib_k26 = set(k26_to_lib)

m26 = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json'))
name_of = {}
rec_of = {}
for rec in m26['moves']:
    mid = rec['source']['move_id']
    name_of.setdefault(mid, rec.get('display_name'))
    rec_of.setdefault(mid, rec)

out = {}
out_lines = []

# ---- Library level ----
all_mids = set()
for slots in real.values():
    all_mids.update(slots.values())
missing_lib = sorted(all_mids - lib_k26)
out_lines.append('== LIBRARY LEVEL ==')
out_lines.append(f'distinct mids in real 2K26 movesets: {len(all_mids)}')
out_lines.append(f'distinct k26 ids in our library: {len(lib_k26)}')
out_lines.append(f'mids NOT in our library: {len(missing_lib)}')
missing_lib_detail = []
for mid in missing_lib:
    users = [cid for cid, slots in real.items() if mid in slots.values()]
    # which of our mapped wrestlers use it?
    mapped_users = [s for s, (c, _) in MAPPING.items() if c in users]
    missing_lib_detail.append({'mid': mid, 'name': name_of.get(mid),
                               'users': len(users), 'mapped_users': mapped_users})
    out_lines.append(f'  {mid} {(name_of.get(mid) or "?"):42s} users={len(users):3d} mapped={mapped_users}')
out['missing_library_mids'] = missing_lib_detail

# ---- Johnny Ace verification: name overlap between char 1281 and our johnny-ace ----
ace_real_names = {name_of.get(mid) for mid in real[1281].values()}
ace_real_names = {n.lower() for n in ace_real_names if n}
our_ace = json.load(open(f'{CREATOR}/wrestlers/johnny-ace.json'))
our_ace_names = {lib[lid]['n'].lower() for lid in our_ace['slots'].values() if lid in lib}
GENERIC = {'punch', 'kick', 'chop', 'slam', 'suplex', 'dropkick', 'elbow drop',
           'body slam', 'neckbreaker', 'dDT', 'ddt'}
overlap = sorted((ace_real_names & our_ace_names) - {g.lower() for g in GENERIC})
out_lines.append('')
out_lines.append('== JOHNNY ACE verification (char 1281) ==')
out_lines.append(f'real 1281 named moves: {len(ace_real_names)}; our johnny-ace names: {len(our_ace_names)}')
out_lines.append(f'distinctive name overlap ({len(overlap)}): {overlap[:25]}')
out['johnny_ace_overlap'] = overlap

# ---- Per-wrestler diff ----
out['wrestlers'] = {}
for slug, (cid, status) in sorted(MAPPING.items()):
    rslots = real[cid]
    ours = json.load(open(f'{CREATOR}/wrestlers/{slug}.json'))
    our_by_slot = {}
    our_mids = set()
    for s, lid in ours['slots'].items():
        e = lib.get(lid, {})
        k = e.get('k26')
        our_by_slot[int(s)] = (lid, k)
        if k is not None:
            our_mids.add(k)
    # missing: real mid not present anywhere in our moveset (wrestling/taunt slots only)
    missing = []  # (mid, name, real slots, in_library)
    for s, mid in sorted(rslots.items()):
        if s not in WRESTLING_SLOTS:
            continue
        if mid not in our_mids:
            missing.append((mid, s))
    # aggregate by mid
    by_mid = {}
    for mid, s in missing:
        by_mid.setdefault(mid, []).append(s)
    # real mids present in ours but at a different slot
    slot_mismatch = 0
    for s, mid in rslots.items():
        if s not in WRESTLING_SLOTS:
            continue
        if mid in our_mids and our_by_slot.get(s, (None, None))[1] != mid:
            slot_mismatch += 1
    # real slots where ours is EMPTY (fillable, real has a move)
    empty_where_real = [s for s in rslots if s in WRESTLING_SLOTS and s not in our_by_slot]
    n_missing = len(by_mid)
    n_in_lib = sum(1 for mid in by_mid if mid in lib_k26)
    n_not_in_lib = n_missing - n_in_lib
    out_lines.append('')
    out_lines.append(f'== {slug} -> char {cid} ({status}) ==')
    out_lines.append(f'  real filled (wrestling/taunt slots): {sum(1 for s in rslots if s in WRESTLING_SLOTS)}; ours filled: {len(our_by_slot)}')
    out_lines.append(f'  missing real mids: {n_missing} ({n_in_lib} already in library, {n_not_in_lib} NOT in library)')
    out_lines.append(f'  real mids in ours but at a different slot: {slot_mismatch}')
    out_lines.append(f'  our slots empty where real has a move: {len(empty_where_real)} {empty_where_real[:12]}')
    detail = []
    for mid, slots in sorted(by_mid.items()):
        nm = name_of.get(mid) or '?'
        in_lib = mid in lib_k26
        lib_ids = k26_to_lib.get(mid, [])
        detail.append({'mid': mid, 'name': nm, 'real_slots': slots,
                       'in_library': in_lib, 'library_ids': lib_ids})
        out_lines.append(f'    MISSING {mid} {nm:42s} real_slots={slots} in_lib={in_lib} {lib_ids[:2]}')
    out['wrestlers'][slug] = {'char_id': cid, 'status': status,
                              'real_filled_wt': sum(1 for s in rslots if s in WRESTLING_SLOTS),
                              'ours_filled': len(our_by_slot),
                              'n_missing': n_missing, 'n_in_library': n_in_lib,
                              'n_not_in_library': n_not_in_lib,
                              'slot_mismatch': slot_mismatch,
                              'empty_where_real': empty_where_real,
                              'missing': detail}

# ---- Totals ----
tot_missing = sum(w['n_missing'] for w in out['wrestlers'].values())
tot_not_lib = sum(w['n_not_in_library'] for w in out['wrestlers'].values())
# distinct missing mids across mapped wrestlers not in library
distinct_not_lib = sorted({m['mid'] for w in out['wrestlers'].values()
                           for m in w['missing'] if not m['in_library']})
out_lines.append('')
out_lines.append('== TOTALS ==')
out_lines.append(f'mapped wrestlers: {len(MAPPING)}')
out_lines.append(f'total missing real mids (per-wrestler, with dupes): {tot_missing}')
out_lines.append(f'of those NOT in library (per-wrestler, with dupes): {tot_not_lib}')
out_lines.append(f'distinct missing mids NOT in library: {len(distinct_not_lib)} {distinct_not_lib}')
out_lines.append(f'library-level missing mids (all 673 movesets): {len(missing_lib)}')
out['totals'] = {'tot_missing': tot_missing, 'tot_not_in_library': tot_not_lib,
                 'distinct_not_in_library': distinct_not_lib,
                 'library_level_missing': len(missing_lib)}

open(W + '/diff1.out', 'w').write('\n'.join(out_lines) + '\n')
json.dump(out, open(W + '/diff1.json', 'w'), indent=1)
print('\n'.join(out_lines))
