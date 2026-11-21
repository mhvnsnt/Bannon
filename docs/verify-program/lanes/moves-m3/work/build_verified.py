#!/usr/bin/env python3
"""M3 lane step 2: verified map + conversion batch + registry.

Parses MOVE-ANIM-MAP.md (master table + Rock sanity table), adds the
hand-encoded per-move-note extras (phase clips, Tombstone, Mac/Counter
Stunner, Rolling Hangover as universe-only), joins everything to the
universe assignments, and builds:
  - verified_map.json      the verified move->clip rows (ground truth)
  - batch_manifest.json    {NM_clip_name: file_id} for the converter
  - batch_detail.json      per-clip provenance (tier, move, role, confidence)
  - already_wired.json     the sibling's 46 (never re-converted)

Tiers:
  V  verified map: every fid in MOVE-ANIM-MAP.md (master + notes + sanity)
  F  finishers + specials: universe moves in Front/Back Special Grapple
     or with a *Finisher* slot (the roster's signature moves)
Batch = (V union F) minus the sibling's 46.
"""
import json, re, os, collections

WORK = os.path.dirname(os.path.abspath(__file__))

def load(name):
    with open(os.path.join(WORK, name)) as f:
        return json.load(f)

universe = load('universe_assignments.json')
manifest = load('nm_anim_manifest.json')
sig = load('signature_manifest.json')
map_md = open(os.path.join(WORK, 'MOVE-ANIM-MAP.md')).read()
matkings = load('mat-kings-move-database.json')

man_by_fid = {c['file_id'].lower(): c for c in manifest['clips']}
mk_by_fid = {x['file_id'].lower(): x for x in matkings['moves']}
sig_fids = set(v.upper() for v in sig.values())

# -------------------------------------------------- parse the map doc tables
def table_rows(section_title):
    sec = map_md.split('## ' + section_title, 1)[1].split('\n## ', 1)[0]
    rows = []
    for line in sec.splitlines():
        if line.startswith('|') and 'anim_' in line and '---' not in line \
                and 'Clip file' not in line:
            rows.append([c.strip() for c in line.strip('|').split('|')])
    return rows

master = table_rows('Master mapping table')
sanity = table_rows('Sanity check')
print(f'master rows: {len(master)}, sanity rows: {len(sanity)}')

def fids_in(text):
    f = set()
    for m in re.finditer(r'anim_([0-9A-Fa-f]{4})', text):
        f.add(m.group(1).upper())
    for m in re.finditer(r'anim_([0-9A-Fa-f]{4})[–-]([0-9A-Fa-f]{4})', text):
        for x in range(int(m.group(1), 16), int(m.group(2), 16) + 1):
            f.add(f'{x:04X}')
    return f

verified = {}   # fid -> record
def add_verified(fid, source, move=None, role=None, confidence=None,
                 character=None, notes=None):
    fid = fid.upper()
    r = verified.setdefault(fid, {'file_id': '0x' + fid,
                                  'sources': [], 'moves': [], 'roles': [],
                                  'confidence': [], 'characters': [],
                                  'notes': []})
    if source not in r['sources']:
        r['sources'].append(source)
    for k, v in (('moves', move), ('roles', role),
                 ('confidence', confidence), ('characters', character),
                 ('notes', notes)):
        if v and v not in r[k]:
            r[k].append(v)

for cells in master:
    # character | move | animid | clip file | frames | P1/P2 | notes
    char, move, animid, clipf, frames, role, notes = cells[:7]
    conf = 'HIGH' if 'HIGH' in notes else ('MEDIUM' if 'MEDIUM' in notes
                                           else ('LOW' if 'LOW' in notes else None))
    for fid in fids_in(clipf):
        add_verified(fid, 'master-table', move=move, role=role,
                     confidence=conf, character=char, notes=notes)
for cells in sanity:
    move, animid, clipf, frames = cells[:4]
    for fid in fids_in(clipf):
        add_verified(fid, 'sanity-table-rock', move=move, role='P1',
                     confidence='HIGH', character='The Rock',
                     notes='known-good Rock clip, confirmed in move table')

# ---- hand-encoded per-move-note extras (AnimIDs from the doc text) ----
# (animid_hex, move, role, confidence, character, notes)
NOTE_CLIPS = [
    # Lou Thesz Press Knuckle phases (notes: Reversal 1 P1/P2, Release, Win, Break Up)
    ('765', 'Lou Thesz Press Knuckle', 'P1 (Rev 1)', 'MEDIUM', 'Stone Core (Austin)',
     'Reversal 1 P1; P2 0x766 already wired as __RECV'),
    ('769', 'Lou Thesz Press Knuckle', 'P1 (Release)', 'MEDIUM', 'Stone Core (Austin)',
     'Release pair has no P1/P2 suffix; first is attacker by pair ordering'),
    ('76A', 'Lou Thesz Press Knuckle', 'P2 (Release)', 'MEDIUM', 'Stone Core (Austin)',
     'Release pair second clip = victim by pair ordering'),
    ('76B', 'Lou Thesz Press Knuckle', 'P1 (Win)', 'MEDIUM', 'Stone Core (Austin)',
     'Win pair, 1f poses'),
    ('76C', 'Lou Thesz Press Knuckle', 'P2 (Win)', 'MEDIUM', 'Stone Core (Austin)',
     'Win pair, 1f poses'),
    ('76D', 'Lou Thesz Press Knuckle', 'P1 (Break Up)', 'MEDIUM', 'Stone Core (Austin)',
     'Break Up pair'),
    ('76E', 'Lou Thesz Press Knuckle', 'P2 (Break Up)', 'MEDIUM', 'Stone Core (Austin)',
     'Break Up pair'),
    # Lou Thesz Press Pin phases
    ('69A', 'Lou Thesz Press Pin', 'P1 (Rev 1)', 'MEDIUM', 'Stone Core (Austin)',
     'Pin variant phases; not Austin\'s variant'),
    ('69B', 'Lou Thesz Press Pin', 'P2 (Rev 1)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('69C', 'Lou Thesz Press Pin', 'P1 (Rev 1 Repeat)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('69D', 'Lou Thesz Press Pin', 'P2 (Rev 1 Repeat)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('69E', 'Lou Thesz Press Pin', 'P1 (Release)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('69F', 'Lou Thesz Press Pin', 'P2 (Release)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('6A0', 'Lou Thesz Press Pin', 'P1 (Win)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('6A1', 'Lou Thesz Press Pin', 'P2 (Win)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('6A2', 'Lou Thesz Press Pin', 'P1 (Break Up)', 'MEDIUM', 'Stone Core (Austin)', ''),
    ('6A3', 'Lou Thesz Press Pin', 'P2 (Break Up)', 'MEDIUM', 'Stone Core (Austin)', ''),
    # Ankle Lock (Ground, face up) phases
    ('C8C', 'Ankle Lock (Ground, face up)', 'P1 (Repeat)', 'HIGH', 'Perk Spangled (Angle)',
     'Standard non-special ground ankle lock phases'),
    ('C8D', 'Ankle Lock (Ground, face up)', 'P2 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C8E', 'Ankle Lock (Ground, face up)', 'P1 (Release)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C8F', 'Ankle Lock (Ground, face up)', 'P2 (Release)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C90', 'Ankle Lock (Ground, face up)', 'P1 (Win)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C91', 'Ankle Lock (Ground, face up)', 'P2 (Win)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C92', 'Ankle Lock (Ground, face up)', 'P1 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', ''),
    ('C93', 'Ankle Lock (Ground, face up)', 'P2 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', ''),
    # Tombstone Piledriver (Undertaker/Kane finisher, power S, KO, bleed)
    ('4F6', 'Tombstone Piledriver', 'P1', 'HIGH', 'Undertaker / Kane',
     'Undertaker+Kane finisher; listed in the map so it is not confused with Piledriver 01-04'),
    ('4F7', 'Tombstone Piledriver', 'P2', 'HIGH', 'Undertaker / Kane', ''),
    # Mac Stunner + Counter Stunner (other stunners in the bank, for reference)
    ('4EC', 'Mac Stunner', 'P1', 'MEDIUM', None, 'Other stunner in the bank (reference)'),
    ('4ED', 'Mac Stunner', 'P2', 'MEDIUM', None, ''),
    ('938', 'Counter Stunner', 'P1', 'MEDIUM', None, 'Counter-kick stunner (reference)'),
    ('939', 'Counter Stunner', 'P2', 'MEDIUM', None, ''),
    # Rolling Hangover (NOT Rolling Thunder; top-rope move, named in the doc)
    ('E06', 'Rolling Hangover', 'P1', 'MEDIUM', None,
     'Flying Attack top-rope move; named in the doc to exclude it from Rolling Thunder'),
    ('E07', 'Rolling Hangover', 'P2', 'MEDIUM', None, ''),
    # German Suplex Pin + Ankle Lock Special + Rolling Germans phases are
    # already wired by the sibling; they are in the verified set via the
    # notes AnimIDs below so the map stays complete.
    ('58A', 'German Suplex Pin', 'P1 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('58B', 'German Suplex Pin', 'P2 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('58C', 'German Suplex Pin', 'P1 (Release)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('58D', 'German Suplex Pin', 'P2 (Release)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('58E', 'German Suplex Pin', 'P1 (Win)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('58F', 'German Suplex Pin', 'P2 (Win)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('590', 'German Suplex Pin', 'P1 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('591', 'German Suplex Pin', 'P2 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('673', 'Multiple German Suplex', 'P1 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('674', 'Multiple German Suplex', 'P2 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D58', 'Ankle Lock (Special, face down)', 'P1 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D59', 'Ankle Lock (Special, face down)', 'P2 (Repeat)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5A', 'Ankle Lock (Special, face down)', 'P1 (Release)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5B', 'Ankle Lock (Special, face down)', 'P2 (Release)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5C', 'Ankle Lock (Special, face down)', 'P1 (Win)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5D', 'Ankle Lock (Special, face down)', 'P2 (Win)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5E', 'Ankle Lock (Special, face down)', 'P1 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
    ('D5F', 'Ankle Lock (Special, face down)', 'P2 (Break Up)', 'HIGH', 'Perk Spangled (Angle)', 'already wired by sibling'),
]
for anim_hex, move, role, conf, char, notes in NOTE_CLIPS:
    fid = f'{int(anim_hex, 16) + 0x3322:04X}'
    add_verified(fid, 'per-move-notes', move=move, role=role,
                 confidence=conf, character=char, notes=notes)

# verify every verified fid exists in the bank + matches the manifest
missing = [f for f in verified if '0x' + f.lower() not in man_by_fid]
print(f'verified fids: {len(verified)}; missing from bank manifest: {missing}')
# verify frame counts against the manifest for master-table rows
bad_frames = []
for cells in master:
    clipf, frames = cells[3], cells[4]
    if '/' in frames:
        continue  # frog extras row has "16/12/19"
    for fid in fids_in(clipf):
        want = int(frames)
        got = man_by_fid['0x' + fid.lower()]['nframes']
        if want != got:
            bad_frames.append((fid, want, got))
print(f'master-table frame mismatches vs new manifest: {bad_frames}')

v_fids = set(verified)
print(f'verified already wired by sibling: {len(v_fids & sig_fids)}')
print(f'verified NOT wired (tier V): {len(v_fids - sig_fids)}')
json.dump(verified, open(os.path.join(WORK, 'verified_map.json'), 'w'), indent=1)
print('wrote verified_map.json')
