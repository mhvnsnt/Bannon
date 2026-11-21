#!/usr/bin/env python3
"""M3 lane: build No Mercy move->clip assignments + conversion batch.

v2: group by BASE MOVE (source label minus category, P1/P2 role, and
phase suffix). mat-kings' `name` field keeps the role+phase for phase
clips ("German Suplex Pin P1 (Repeat)"), so grouping by `name` splits
one move into many pseudo-moves. The true universe is the set of base
moves; phases attach to their base move.

Inputs (read-only, fetched from western-heart main / Bannon muse/web-upgrade):
  mat-kings-move-database.json, nm_anim_manifest.json,
  NoMercy-FileTableDB.txt, MOVE-ANIM-MAP.md, signature_manifest.json,
  moves-enriched.json (menu entries, corroboration only)

Rules (no guessing):
  - A base move is ASSIGNED iff it has >=1 base (non-phase) P1 clip or
    >=1 single-performer clip present in the corrected bank manifest AND
    the FileTableDB label for that clip names the same base move.
  - P2-only, phase-only, and no-clip base moves stay UNASSIGNED with a
    recorded reason.
  - Per-wrestler attribution comes ONLY from MOVE-ANIM-MAP.md.
"""
import json, re, os, collections

WORK = os.path.dirname(os.path.abspath(__file__))

def load(name):
    with open(os.path.join(WORK, name)) as f:
        return json.load(f)

matkings = load('mat-kings-move-database.json')
manifest = load('nm_anim_manifest.json')
sig = load('signature_manifest.json')
enriched = load('moves-enriched.json')

man_by_fid = {c['file_id'].lower(): c for c in manifest['clips']}
menu_anim_ids = {e['anim_id'] for e in enriched if e.get('anim_id', -1) >= 0}
menu_names = {e['name'] for e in enriched if e.get('name')}

ftdb = {}
with open(os.path.join(WORK, 'NoMercy-FileTableDB.txt')) as f:
    for line in f:
        line = line.strip()
        m = re.match(r'^([0-9A-Fa-f]+)=AkiAnimation;(.*)$', line)
        if m:
            ftdb[m.group(1).lower()] = m.group(2).strip()

PHASE_RE = re.compile(r'\((Repeat|Release|Win|Break Up|Breakup|Reversal( \d+)?( Repeat)?)\)')

def parse_label(label):
    """-> (base_move, role, phase)."""
    ph = PHASE_RE.search(label)
    phase = ph.group(1) if ph else None
    if phase == 'Breakup':
        phase = 'Break Up'
    s = PHASE_RE.sub(' ', label)
    role = 'single'
    if re.search(r'\bP1\b', s):
        role = 'P1'
    elif re.search(r'\bP2\b', s):
        role = 'P2'
    s = re.sub(r'\s+P[12]\s*$', '', s)
    s = re.sub(r'^\[[^\]]+\]\s*', '', s)
    s = re.sub(r'\s+', ' ', s).strip()
    return s, role, phase

by_base = collections.defaultdict(list)
for x in matkings['moves']:
    base, role, phase = parse_label(x['source_label'])
    # identity is (category, base name): the game's move menu lists moves
    # per category, and the same name in two categories is two menu
    # entries with different AnimIDs.
    by_base[(x['category'], base)].append((x, role, phase))

universe = {}
for (cat, base), items in sorted(by_base.items()):
    # sort by anim_id so first-in-role is deterministic (lowest AnimID)
    items.sort(key=lambda t: t[0]['anim_id'])
    clips, phases = collections.defaultdict(list), collections.defaultdict(list)
    cats, move_ids, slots, power = set(), [], set(), None
    for x, role, phase in items:
        fid = x['file_id'].lower()
        man = man_by_fid.get(fid)
        entry = {'file_id': x['file_id'], 'anim_id': x['anim_id'],
                 'label': x['source_label'], 'role': role,
                 'nframes': man['nframes'] if man else None,
                 'in_bank': man is not None,
                 'ftdb_label': ftdb.get(fid[2:] if fid.startswith('0x') else fid)}
        cats.add(x['category'])
        move_ids.append(x['move_id'])
        for s in x.get('slot_eligibility') or []:
            slots.add(s)
        if power is None and x.get('power'):
            power = x.get('power')
        if phase:
            phases[phase].append(entry)
        else:
            clips[role].append(entry)
    clips = dict(clips)
    phases = dict(phases)
    unused = 'unused' in base.lower()
    variant_ambiguous = any(len(v) > 1 for v in clips.values())
    rec = {'move': base, 'category': cat, 'categories': sorted(cats),
           'move_ids': sorted(set(move_ids)),
           'slots': sorted(slots), 'power': power,
           'clips': clips, 'phases': phases,
           'unused': unused, 'variant_ambiguous': variant_ambiguous,
           'status': None, 'reason': None}
    p1s = clips.get('P1') or []
    singles = clips.get('single') or []
    playable = (p1s + singles)[0] if (p1s or singles) else None
    # menu corroboration (moves-enriched.json): exact P1 anim_id hit?
    pa = playable.get('anim_id') if playable else None
    if pa is not None and pa in menu_anim_ids:
        rec['menu_match'] = 'exact'
    elif pa is not None and pa + 1 in menu_anim_ids:
        rec['menu_match'] = 'plus1'
    elif pa is not None and pa - 1 in menu_anim_ids:
        rec['menu_match'] = 'minus1'
    else:
        rec['menu_match'] = 'none'
    if playable and playable['in_bank']:
        raw = playable['ftdb_label'] or ''
        raw_base, _, _ = parse_label(raw) if raw else ('', None, None)
        if raw and raw_base.lower() == base.lower():
            rec['status'] = 'assigned'
        else:
            rec['status'] = 'assigned_unverified_label'
            rec['reason'] = (f"FileTableDB label {raw!r} does not parse to "
                             f"base move {base!r}; mat-kings join only")
    elif clips.get('P2') and not playable:
        rec['status'] = 'unassigned'
        rec['reason'] = 'victim-side (P2) clips only; no attacker clip under this name'
    elif phases and not playable:
        rec['status'] = 'unassigned'
        rec['reason'] = 'phase clips only (Repeat/Release/Win/Break Up/Reversal); no base attacker clip'
    else:
        rec['status'] = 'unassigned'
        rec['reason'] = 'no clip in the corrected bank under this name'
    universe[f'{cat} :: {base}'] = rec

assigned = [r for r in universe.values() if r['status'] == 'assigned']
assigned_uv = [r for r in universe.values() if r['status'] == 'assigned_unverified_label']
unassigned = [r for r in universe.values() if r['status'] == 'unassigned']
print(f"universe base moves: {len(universe)}")
print(f"  assigned (label-verified): {len(assigned)}")
print(f"  assigned (label mismatch): {len(assigned_uv)}")
print(f"  unassigned:                {len(unassigned)}")
for reason, n in collections.Counter(r['reason'] for r in unassigned).most_common():
    print(f"    {n:5d}  {reason}")
for r in assigned_uv:
    print(f"  MISMATCH {r['move']!r}: {r['reason']}")
print(f"  assigned menu match: {collections.Counter(r['menu_match'] for r in assigned)}")
# clip counts for assigned moves
nclip = sum(sum(len(v) for v in r['clips'].values()) +
            sum(len(v) for v in r['phases'].values()) for r in assigned)
print(f"  clips behind assigned moves (P1/P2/single + phases): {nclip}")
print(f"  assigned moves flagged variant_ambiguous: "
      f"{sum(1 for r in assigned if r['variant_ambiguous'])}")
print(f"  assigned moves flagged unused: "
      f"{sum(1 for r in assigned if r['unused'])}")

json.dump(universe, open(os.path.join(WORK, 'universe_assignments.json'), 'w'), indent=1)
print("wrote universe_assignments.json")
