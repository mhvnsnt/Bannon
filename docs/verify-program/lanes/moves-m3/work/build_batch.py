#!/usr/bin/env python3
"""M3 lane step 3: conversion batch (V union F minus sibling 46).

Tier V: verified-map fids not already wired (67).
Tier F: universe moves in Front/Back Special Grapple or with a
        *Finisher* slot, minus unused-labeled moves; ALL their clips
        (base P1/P2/single + every phase clip, every unlabeled variant).
Batch = V union F, minus the sibling's 46 fids.

Naming: NM_<MOVE_SLUG>[_V<n>][_<PHASE>][_P1 | __RECV]
  - base P1 -> _P1 ; base P2 -> __RECV (sibling convention)
  - single-performer -> no role suffix
  - phase P1 -> _<PHASE>_P1 ; phase P2 -> _<PHASE>__RECV
  - phase pair without P1/P2 labels: lower AnimID = attacker (per
    MOVE-ANIM-MAP.md pair ordering), flagged role_inferred_from_pair_order
  - unlabeled variants of one role -> _V1, _V2 ... in AnimID order
  - slug collision across moves -> append category slug, then AnimID
"""
import json, re, os, collections

WORK = os.path.dirname(os.path.abspath(__file__))

def load(name):
    with open(os.path.join(WORK, name)) as f:
        return json.load(f)

universe = load('universe_assignments.json')
verified = load('verified_map.json')
manifest = load('nm_anim_manifest.json')
sig = load('signature_manifest.json')
matkings = load('mat-kings-move-database.json')

man_by_fid = {c['file_id'].lower(): c for c in manifest['clips']}
mk_by_fid = {x['file_id'].lower(): x for x in matkings['moves']}
sig_fids = set(v.upper() for v in sig.values())

# move lookup by fid (from the universe records)
fid_to_move = {}
for key, rec in universe.items():
    for role, entries in rec['clips'].items():
        for e in entries:
            fid_to_move[e['file_id'][2:].upper()] = (key, rec, 'base', role, None)
    for phase, entries in rec['phases'].items():
        for e in entries:
            fid_to_move[e['file_id'][2:].upper()] = (key, rec, 'phase', e['role'], phase)

# ---- Tier V ----
v_fids = set(verified) - sig_fids
print(f'Tier V fids: {len(v_fids)}')
v_missing_universe = [f for f in v_fids if f not in fid_to_move]
print(f'Tier V fids missing from universe: {v_missing_universe}')
# Tier V extension: complete each verified move's P1/P2 pair -- if the
# universe has a base P2 for a Tier V move, include it (same move's
# victim side; the map doc lists P1-only for some rows).
v_ext = set()
for key, rec in universe.items():
    p1s = rec['clips'].get('P1', [])
    p2s = rec['clips'].get('P2', [])
    if not p1s or not p2s:
        continue
    if p1s[0]['file_id'][2:].upper() in v_fids:
        for p2 in p2s:
            f2 = p2['file_id'][2:].upper()
            if f2 not in v_fids and f2 not in sig_fids:
                v_ext.add(f2)
print(f'Tier V extension (base P2 completions): {len(v_ext)} {sorted(v_ext)}')
v_fids |= v_ext

# ---- Tier F ----
SPECIAL_CATS = ('Front Special Grapple', 'Back Special Grapple')
f_moves = {}
for key, rec in universe.items():
    if rec['status'] != 'assigned' or rec['unused']:
        continue
    if rec['category'] in SPECIAL_CATS or \
            any('Finisher' in s for s in rec['slots']):
        f_moves[key] = rec
f_fids = set()
for rec in f_moves.values():
    for entries in rec['clips'].values():
        f_fids.update(e['file_id'][2:].upper() for e in entries)
    for entries in rec['phases'].values():
        f_fids.update(e['file_id'][2:].upper() for e in entries)
print(f'Tier F moves: {len(f_moves)}, Tier F fids: {len(f_fids)}')
print(f'Tier F fids already in V: {len(f_fids & v_fids)}; '
      f'already wired by sibling: {len(f_fids & sig_fids)}')

batch_fids = (v_fids | f_fids) - sig_fids
print(f'BATCH fids (V union F minus sibling): {len(batch_fids)}')

# ---- naming ----
def slugify(s):
    s = re.sub(r'[^A-Za-z0-9]+', '_', s).strip('_').upper()
    s = re.sub(r'_+', '_', s)
    return s or 'MOVE'

PHASE_TAG = {'Repeat': 'REPEAT', 'Release': 'RELEASE', 'Win': 'WIN',
             'Break Up': 'BREAKUP'}
def phase_tag(phase):
    if phase in PHASE_TAG:
        return PHASE_TAG[phase]
    m = re.match(r'Reversal(?: (\d+))?( Repeat)?$', phase)
    if m:
        return 'REV' + (m.group(1) or '') + ('REPEAT' if m.group(2) else '')
    return slugify(phase)

# group batch fids by move for variant/phase-pair handling
by_move = collections.defaultdict(list)
for fid in batch_fids:
    key, rec, kind, role, phase = fid_to_move[fid]
    by_move[key].append((fid, rec, kind, role, phase))

manifest_out = {}
detail = {}
used_names = {}
collisions = []
for key, items in sorted(by_move.items()):
    rec = items[0][1]
    slug = slugify(rec['move'])
    cat_slug = slugify(rec['category'])
    # variant numbering per (kind, role, phase) group with >1 clip
    groups = collections.defaultdict(list)
    for fid, _r, kind, role, phase in items:
        groups[(kind, role, phase)].append(fid)
    variant_idx = {}
    for g, fids in groups.items():
        fids.sort(key=lambda f: int(f, 16))
        if len(fids) > 1:
            for i, f in enumerate(fids, 1):
                variant_idx[f] = i
    # phase single-pairs: two 'single' clips in one phase -> lower anim = P1
    pair_role = {}
    phase_singles = collections.defaultdict(list)
    for fid, _r, kind, role, phase in items:
        if kind == 'phase' and role == 'single':
            phase_singles[phase].append(fid)
    for phase, fids in phase_singles.items():
        fids.sort(key=lambda f: int(f, 16))
        if len(fids) == 2:
            pair_role[fids[0]] = 'P1'
            pair_role[fids[1]] = 'P2'
    for fid, _r, kind, role, phase in items:
        name = 'NM_' + slug
        if fid in variant_idx:
            name += f"_V{variant_idx[fid]}"
        tier = 'V' if fid in v_fids else 'F'
        if fid in v_fids and fid in f_fids:
            tier = 'V+F'
        flags = []
        if kind == 'phase':
            name += '_' + phase_tag(phase)
            eff_role = pair_role.get(fid, role)
            if eff_role == 'P1':
                name += '_P1'
            elif eff_role == 'P2':
                name += '__RECV'
            if fid in pair_role:
                flags.append('role_inferred_from_pair_order')
            elif role == 'single':
                flags.append('role_unknown_single_phase_clip')
        else:
            if role == 'P1':
                name += '_P1'
            elif role == 'P2':
                name += '__RECV'
        if rec.get('variant_ambiguous'):
            flags.append('variant_ambiguous')
        # collision handling
        base_name = name
        if name in used_names and used_names[name] != fid:
            collisions.append((name, used_names[name], fid))
            name = 'NM_' + slug + '_' + cat_slug
            if fid in variant_idx:
                name += f"_V{variant_idx[fid]}"
            if kind == 'phase':
                name += '_' + phase_tag(phase)
                eff_role = pair_role.get(fid, role)
                if eff_role == 'P1':
                    name += '_P1'
                elif eff_role == 'P2':
                    name += '__RECV'
            else:
                if role == 'P1':
                    name += '_P1'
                elif role == 'P2':
                    name += '__RECV'
        if name in used_names and used_names[name] != fid:
            name += '_' + fid
        used_names[name] = fid
        manifest_out[name] = fid
        man = man_by_fid['0x' + fid.lower()]
        mk = mk_by_fid.get('0x' + fid.lower(), {})
        v = verified.get(fid, {})
        detail[name] = {
            'file_id': '0x' + fid,
            'anim_id': man.get('anim_id'),
            'nframes': man['nframes'],
            'tier': tier,
            'move': rec['move'],
            'category': rec['category'],
            'kind': kind,
            'role': pair_role.get(fid, role),
            'phase': phase,
            'label': mk.get('source_label'),
            'verified': bool(v),
            'verified_confidence': (v.get('confidence') or [None])[0] if v else None,
            'verified_sources': v.get('sources', []) if v else [],
            'flags': flags,
        }

print(f'batch clip names: {len(manifest_out)} (unique: {len(set(manifest_out))})')
print(f'slug collisions resolved: {len(collisions)}')
for c in collisions[:10]:
    print('  ', c)
print('tiers:', collections.Counter(d['tier'] for d in detail.values()))
print('kinds:', collections.Counter(d['kind'] for d in detail.values()))
print('1-frame clips:', sum(1 for d in detail.values() if d['nframes'] == 1))

json.dump(manifest_out, open(os.path.join(WORK, 'batch_manifest.json'), 'w'),
          indent=1, sort_keys=True)
json.dump(detail, open(os.path.join(WORK, 'batch_detail.json'), 'w'), indent=1)
# already-wired (sibling 46) with move attribution where known
already = {}
for name, fid in sorted(sig.items()):
    v = verified.get(fid.upper(), {})
    mk = mk_by_fid.get('0x' + fid.lower(), {})
    already[name] = {'file_id': '0x' + fid.upper(),
                     'anim_id': man_by_fid['0x' + fid.lower()].get('anim_id'),
                     'nframes': man_by_fid['0x' + fid.lower()]['nframes'],
                     'label': mk.get('source_label'),
                     'verified_moves': v.get('moves', []) if v else [],
                     'wired_by': 'sibling web-game lane (muse/web-upgrade, '
                                 'tools/aki/signature_manifest.json)'}
json.dump(already, open(os.path.join(WORK, 'already_wired.json'), 'w'), indent=1)
print(f'already-wired entries: {len(already)}')
print('wrote batch_manifest.json, batch_detail.json, already_wired.json')
