#!/usr/bin/env python3
"""Build the 2K26 entrance+victory data files for Bannon (Stream 4).

Sources (all community-decoded or community-listed — nothing hand-decoded
from scratch where the community already cracked it):
  - AuroraForge toolchain (animation-toolchain-src 2.1.14): EntranceListData /
    VictoryListData schemas + --list readers (edit-2k25-entrance-entry.js,
    edit-2k25-victory-entry.js, append_2k26_victory_entry.js field map).
  - Bannon PR #169 (clip-link lane): adefs-catalog.json (155 .adefs decoded
    via Aurora adefs-payload parser) — motion states, clips, event COUNTS.
  - Bannon PR #174 (everything sweep): wwe2k26-entrance-registry.json,
    extract_lightshow.txt, extract_particle.txt, extract_caeadvanced.txt.
  - The SmackDown Hotel preset-entrance list (899 named motions by category).
  - Decoded game files (bf02-full, Stream 3 pull): EntranceListData.jsfb,
    VictoryListData.jsfb, SuperStarTronSetup.jsfb.

Honest limits (recorded in the status file, not hidden):
  - SDB text is NOT decoded (native ENG.sdb needs the CAK-helper unpack step;
    Stream 3 owns Tier 1 SDB). nameString IDs are recorded; names fill in
    when SDB lands. Only 6291 is named (from its clip name).
  - Event FRAME positions are not in the catalog (counts only); camera cuts
    and pyro cues are placed procedurally from the real counts and MARKED.
  - Camera keyframes live in .clips binaries (not extracted); chase
    color/timing values live in ChaseNNNN.jsfb (not extracted); music names
    need MusicList.jsfb (not extracted).
"""
import json, re, os

W = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(W, 'repo-files', 'assets', 'creation')
os.makedirs(OUT, exist_ok=True)

def load(p):
    with open(p) as f:
        return json.load(f)

# ---------------------------------------------------------------- registries
reg = load(os.path.join(W, 'pr174', 'wwe2k26-entrance-registry.json'))
states = load(os.path.join(W, 'decoded', 'adefs-states.json'))
entrance_rows = load(os.path.join(W, 'decoded', 'entrance-rows.json'))['rows']
victory_rows = load(os.path.join(W, 'decoded', 'victory-rows.json'))['rows']
tron = load(os.path.join(W, 'decoded', 'tron-setup.json'))['root']['0']
sdh = load(os.path.join(W, 'decoded', 'sdh-entrances.json'))

# ---------------------------------------------------------------- timelines
# Camera cuts: state _10 (camera track) + state _61 (second camera track)
# event counts are REAL (from the decoded .adefs); cut TIMES are procedural
# placement (even spacing) until .clips keyframes are extracted.
CAMERA_SHOTS = ['Wide Shot', 'Close-Up', 'Low Angle', 'Crane Sweep',
                'Ringside Cam', 'Hard Cam', 'Stage Cam', 'Crowd Cam']
timelines = []
for m in reg['cae_motions']:
    mid = m['motion_id']
    st = states.get(str(mid), [])
    by_suffix = {}
    for s in st:
        # state name like 6185_10_0_0_0 -> track 10
        parts = s['name'].split('_')
        track = parts[1] if len(parts) > 1 else '?'
        by_suffix.setdefault(track, []).append(s)
    body_ev = sum(s['events'] for s in by_suffix.get('0', []) if '_1_P_' not in s['name'])
    cam_ev = sum(s['events'] for s in by_suffix.get('10', [])) + \
        sum(s['events'] for s in by_suffix.get('61', []))
    r_tracks = {}
    for t in ['13', '14', '15', '16', '17', '18', '19', '20', '21', '22']:
        for s in by_suffix.get(t, []):
            r_tracks[s['clips'][0]] = s['events']
    total = m['seconds']
    # beats: Bannon staging split (marked) — real duration, staged beats
    beats = [
        {'name': 'walkout', 'start': 0.0, 'end': round(total * 0.60, 1)},
        {'name': 'ringin', 'start': round(total * 0.60, 1), 'end': round(total * 0.85, 1)},
        {'name': 'pose', 'start': round(total * 0.85, 1), 'end': total},
    ]
    # camera cuts: real count, procedural times (even spacing, first cut at 0)
    cuts = []
    n_cuts = max(cam_ev, 1)
    for i in range(n_cuts):
        t = round(total * i / n_cuts, 1) if n_cuts > 1 else 0.0
        cuts.append({'t': t, 'shot': CAMERA_SHOTS[i % len(CAMERA_SHOTS)],
                     'placement': 'procedural'})
    # pyro cues: one per r-track event, spread across the timeline
    r_total = sum(r_tracks.values())
    pyro = []
    if r_total:
        for i in range(r_total):
            t = round(total * (i + 0.5) / r_total, 1)
            pyro.append({'t': t, 'effect': 'superstar_fx',
                         'placement': 'procedural'})
    timelines.append({
        'motion_id': mid,
        'named': m.get('named'),
        'name_sdb': None,  # slot: SDB text join (Stream 3 Tier 1)
        'seconds': total,
        'end_frame': m['end_frame'],
        'body_clip': m['body_clip'],
        'facial_clip': m['facial_clip'],
        'camera_clip': m['camera_clip'],
        'object_clip': m['object_clip'],
        'r_clips': m['r_clips'],
        'sfx': m['sfx'],
        'body_events': body_ev,
        'camera_cuts': cam_ev,
        'r_events': r_tracks,
        'beats': beats,
        'camera_program': cuts,
        'pyro_program': pyro,
        'lighting': {'chase': None, 'note': 'chase assignment is a user/generative pick; per-motion chase mapping needs CAE_LightShow.jsfb decoded'},
    })

json.dump({'source_game': reg['source_game'], 'generated': '2026-11-20',
           'lane': 'bannon-2k26-boltin/stream4-entrance-victory',
           'note': 'Durations, clips, event counts are real 2K26 data (PR #169 adefs catalog). Beat splits, camera-cut times and pyro-cue times are procedural placement from the real counts (marked per cue) until .clips keyframes + event frames are extracted.',
           'motions': timelines},
          open(os.path.join(OUT, 'wwe2k26-entrance-timelines.json'), 'w'), indent=1)

# ---------------------------------------------------------------- assignments
# Section 8 = entrance assignments (Aurora 2K25 schema, verified on 2K26 file):
# id, nameString (SDB id), type, motion, titleMotion, mitbMotion,
# doubleTitleMotion, music, gfx (titantron-banner movie), field10.
def compact_entrance(rows):
    out = []
    for r in rows:
        out.append([r['id'], r['nameString'], r['type'], r['field4'], r['field5'],
                    r['field6'], r['field7'], r['field8'], r['field9'], r['field10']])
    return out

sections = {}
for s in sorted(set(r['section'] for r in entrance_rows)):
    sections[str(s)] = compact_entrance([r for r in entrance_rows if r['section'] == s])
json.dump({'source': 'Entrances/EntranceListData.jsfb (bf02-full, 375,016 B, ident Entr)',
           'schema': 'AuroraForge edit-2k25-entrance-entry.js (9 sections; row = [id, nameString, type, motion, titleMotion, mitbMotion, doubleTitleMotion, music, gfx, field10])',
           'generated': '2026-11-20',
           'section_counts': {k: len(v) for k, v in sections.items()},
           'section_notes': {
               '0': 'empty in 2K26',
               '1': '2080 rows — flag/bitmask rows (field4=-1, field5 packed); semantics unproven, preserved as-is',
               '2': '2080 rows — same shape as section 1',
               '3': '2080 rows — same shape as section 1',
               '4': '76 rows — named entries (nameString present), field7 looks like charId',
               '5': '9 rows — small flag rows',
               '6': '88 rows — named entries (nameString present), field7 looks like charId',
               '7': '304 rows — team/stable entrances (id 2100-16180), nameString=24 shared',
               '8': '631 rows — THE entrance assignments: wrestler entrance + title + MITB + double-title motions, music, gfx',
           },
           'sections': sections},
          open(os.path.join(OUT, 'wwe2k26-entrance-assignments.json'), 'w'))

# ---------------------------------------------------------------- victory
# Aurora 2K26 field map (append_2k26_victory_entry.js): wrestlerId, nameString,
# type, hideId, someId, victoryFace, victoryHeel, titleFace, titleHeel, doubleTitle.
vrows = []
for r in victory_rows:
    vrows.append([r['wrestlerId'], r['nameString'], r['type'], r['someId'],
                  r['victoryFace'], r['victoryHeel'], r['titleFace'],
                  r['titleHeel'], r['doubleTitleFace']])
json.dump({'source': 'Entrances/VictoryListData.jsfb (bf02-full, 30,736 B, ident Vict)',
           'schema': 'AuroraForge append_2k26_victory_entry.js / edit-2k25-victory-entry.js (row = [wrestlerId, nameString, type, someId, victoryFace, victoryHeel, titleFace, titleHeel, doubleTitle])',
           'generated': '2026-11-20',
           'row_count': len(vrows),
           'note_f9': 'f9 (doubleTitle) values 17-2535 overlap the entrance music-ID domain 454/455 — semantics unconfirmed; recorded as doubleTitle per the Aurora field map, flagged for SDB/MusicList verification.',
           'rows': vrows},
          open(os.path.join(OUT, 'wwe2k26-victory-registry.json'), 'w'))

# ---------------------------------------------------------------- tron setup
# Record: [seq, charId, baseId, movieKey, surf0..surf6] where movieKey is
# ent_<charId>_0_0 (singles) or tag_<teamId>_0_0 (tag/stable). The 7 surface
# values default to keyId*100 (use the char/team movie on every surface).
# NOTE: 41 records had their seq field misread by the generic probe (a u32
# that looks like a vector count) — seq is None for those; charId is derived
# from the movieKey when field 1 is absent (131 records, mostly tag entries).
def _unwrap(v):
    # the generic probe annotated some u32s as {'u32':..,'f32':..}; take the u32
    if isinstance(v, dict) and 'u32' in v:
        return v['u32']
    return v

trows = []
for r in tron:
    key = r.get('5')
    cid = r.get('1') if isinstance(r.get('1'), int) else None
    kind = 'char'
    if cid is None and isinstance(key, str):
        m = re.match(r'(ent|tag|cre)_(\d+)_', key)
        if m:
            kind = {'ent': 'char', 'tag': 'tag', 'cre': 'cre'}[m.group(1)]
            cid = int(m.group(2))
    seq = r.get('0') if isinstance(r.get('0'), int) else None
    trows.append([seq, cid, _unwrap(r.get('4')), key,
                  _unwrap(r.get('6')), _unwrap(r.get('7')), _unwrap(r.get('8')),
                  _unwrap(r.get('9')), _unwrap(r.get('10')), _unwrap(r.get('11')),
                  _unwrap(r.get('12')), kind])
json.dump({'source': 'Entrances/SuperStarTronSetup.jsfb (bf02-full, 19,092 B, ident Supe)',
           'schema': 'row = [seq, charIdOrTeamId, baseId, movieKey, surf0..surf6, kind]; movieKey is ent_<id>_0_0 or tag_<id>_0_0; the 7 surface values default to keyId*100 (use the movie on every surface)',
           'generated': '2026-11-20',
           'row_count': len(trows),
           'rows': trows},
          open(os.path.join(OUT, 'wwe2k26-tron-setup.json'), 'w'))

# ---------------------------------------------------------------- names (SDH)
cats = {
    'WWE 2K26 Preset Entrances: Single Motions': 'singles',
    'Alternative Entrance Motions for\u00a0In-Game Superstars': 'singles_alt',
    'WWE 2K26 Preset Entrances: Tag Team Motions': 'tag',
    'WWE 2K26 Preset Entrances: Trio Motions': 'trio',
    'WWE 2K26 Preset Entrances: Quad (4-Person)': 'quad',
    'WWE 2K26 Preset Entrances: Quint (5-Person)': 'quint',
    'WWE 2K26 Title Motions (Champion Preset Entrances)': 'title',
    'WWE 2K26 Double Title Motions (Champion Preset Entrances)': 'double_title',
    'WWE 2K26 Money In The Bank Preset Entrance Motions': 'mitb',
}
names = {}
for k, v in sdh.items():
    key = cats.get(k, k)
    if key == 'WWE 2K26 Preset Entrances Index':
        continue
    names[key] = v
json.dump({'source': 'The SmackDown Hotel — WWE 2K26 Preset Entrances Full List (Feb 27, 2026), https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-preset-entrances-full-list-single-teams-title',
           'generated': '2026-11-20',
           'note': 'Community-compiled display names in menu order. These names have NO motion-ID join yet — the join needs SDB text (nameString IDs in the assignments/victory tables). Do NOT guess which name goes with which motion ID.',
           'total': sum(len(v) for v in names.values()),
           'categories': names},
          open(os.path.join(OUT, 'wwe2k26-entrance-names.json'), 'w'), indent=1)

# ---------------------------------------------------------------- titantrons
# Compact copy of the 225-superstar titantron map (PR #174 registry) so this
# lane's bricks are self-contained and don't depend on PR #174 merging first.
json.dump({'source': 'Movies/SS titantron map (PR #174 wwe2k26-entrance-registry.json)',
           'generated': '2026-11-20',
           'note': 'Reconciles with PR #174 registry; charId -> name + years.',
           'count': len(reg['titantrons']),
           'titantrons': [[t['char_id'], t['name'], t['years']] for t in reg['titantrons']]},
          open(os.path.join(OUT, 'wwe2k26-titantrons.json'), 'w'))

# ---------------------------------------------------------------- lightshow chases
chases = []
with open(os.path.join(W, 'pr174', 'extract_lightshow.txt')) as f:
    for line in f:
        m = re.search(r'[Cc]hase(\d{4})\.jsfb', line)
        if m:
            chases.append(int(m.group(1)))
chases = sorted(set(chases))
json.dump({'source': 'LightShow/Chases/*.jsfb file catalog (PR #174 extract_lightshow.txt; 1,202 files)',
           'generated': '2026-11-20',
           'note': 'Real chase numbers that exist in 2K26 (gaps are real — not every number 0-9999 exists). Chase color/timing VALUES live inside the .jsfb files and are NOT extracted yet.',
           'count': len(chases),
           'chases': chases},
          open(os.path.join(OUT, 'wwe2k26-lightshow-chases.json'), 'w'))

# ---------------------------------------------------------------- pyro index
# Two real sources in the particle extract:
#  (a) Particle/Superstar/NNNN.jsfb — the FX GROUP definitions (375 groups;
#      NNNN = charId, e.g. 0102 = Triple H). This is the sweep's 375 figure.
#  (b) Particle/Popcorn/Game/Particles/Superstar/NNNN/*.jsfb — the per-group
#      particle effect files (77 groups have Popcorn particle files).
fx_groups = []
fx_particles = {}
fireworks = []
with open(os.path.join(W, 'pr174', 'extract_particle.txt')) as f:
    for line in f:
        m = re.search(r'Particle/Superstar/(\d{4})(?:_wg)?\.jsfb', line)
        if m:
            fx_groups.append(m.group(1))
        m2 = re.search(r'Particles/Superstar/(\d{4})/([^ ]+?\.jsfb)', line)
        if m2:
            fx_particles.setdefault(m2.group(1), []).append(m2.group(2))
        if re.search(r'firework', line, re.I):
            m3 = re.search(r'(Particle/\S+?\.jsfb)', line)
            if m3:
                fireworks.append(m3.group(1))
fx_groups = sorted(set(fx_groups))
fx_files = sorted(set(re.findall(r'Particle/Superstar/(\S+?\.jsfb)', open(os.path.join(W, 'pr174', 'extract_particle.txt')).read())))
json.dump({'source': 'Particle/Superstar + Particle/Popcorn file catalog (PR #174 extract_particle.txt)',
           'generated': '2026-11-20',
           'note': 'Superstar FX group NNNN = charId NNNN (e.g. 0102 = Triple H). 331 char groups; 375 FX files counting _wg/_wm39/_MITB/_TBD variants (the sweep PR #174 reported 375 files as "groups" — the group count is 331). 77 groups also have Popcorn particle effect files listed. Fireworks list is the generic + per-superstar firework particles.',
           'superstar_fx_groups': len(fx_groups),
           'superstar_fx_files': len(fx_files),
           'groups': fx_groups,
           'groups_with_particle_files': len(fx_particles),
           'particle_files': {k: sorted(v) for k, v in sorted(fx_particles.items())},
           'fireworks': sorted(set(fireworks))},
          open(os.path.join(OUT, 'wwe2k26-pyro-index.json'), 'w'))

# ---------------------------------------------------------------- status
cae_ids = set(m['motion_id'] for m in reg['cae_motions'])
vface = set(r['victoryFace'] for r in victory_rows if r.get('victoryFace') is not None)
vheel = set(r['victoryHeel'] for r in victory_rows if r.get('victoryHeel') is not None)
vtface = set(r['titleFace'] for r in victory_rows if r.get('titleFace') is not None)
status = {
    'generated': '2026-11-20',
    'lane': 'bannon-2k26-boltin/stream4-entrance-victory',
    'coverage': {
        'entrance_assignments_rows': len(sections['8']),
        'team_entrance_rows': len(sections['7']),
        'victory_rows': len(vrows),
        'tron_setup_records': len(trows),
        'titantrons': reg['titantron_count'],
        'motions_decoded_full': len(cae_ids),
        'motions_named': sum(1 for m in reg['cae_motions'] if m.get('named')),
        'motion_names_community_list': sum(len(v) for v in names.values()),
        'light_chases_indexed': len(chases),
        'pyro_fx_groups': len(fx_groups),
        'pyro_groups_with_particle_files': len(fx_particles),
        'victory_face_motion_space': len(vface),
        'victory_heel_motion_space': len(vheel),
        'victory_title_motion_space': len(vtface),
        'victory_face_covered_by_decoded_adefs': len(vface & cae_ids),
        'victory_heel_covered_by_decoded_adefs': len(vheel & cae_ids),
        'victory_title_covered_by_decoded_adefs': len(vtface & cae_ids),
    },
    'gaps': [
        'SDB text not decoded (native ENG.sdb needs CAK-helper unpack; Stream 3 Tier 1) — nameString IDs recorded, names pending; only motion 6291 (Bianca Belair) is named from its clip name.',
        'Event FRAME positions not in the adefs catalog (counts only) — camera-cut times + pyro-cue times are procedural placement from real counts, marked per cue.',
        'Camera keyframes live in .clips binaries (not extracted locally; need VM Oodle decode) — procedural camera shots fill in.',
        'Chase color/timing values live inside ChaseNNNN.jsfb (not extracted) — chase numbers are real, values are not.',
        'Music names need MusicList.jsfb extracted — music IDs are wired, names are not.',
        'Only 80 of ~400+ victory/entrance motions have decoded .adefs (155 files, 80 unique) — the rest need the remaining CAKs extracted.',
        'Victory f9 semantics unconfirmed (values match the music-ID domain 454/455).',
        'Entrance sections 1-3 + 5 semantics unproven (flag/bitmask rows preserved as-is).',
    ],
    'community_sources': [
        {'source': 'AuroraForge NT100 Animation Toolchain 2.1.14 (community 2K26 format tooling)', 'provided': 'EntranceListData/VictoryListData schemas + readers/editors, .adefs payload parser, .clips codec, SDB codec, jsfb reader'},
        {'source': 'The SmackDown Hotel — WWE 2K26 Preset Entrances Full List', 'provided': '899 named preset entrance motions by category (menu order; no ID join)'},
        {'source': 'Bannon PR #169 (clip-link lane, built on Aurora)', 'provided': 'adefs-catalog.json — 155 .adefs decoded, 80 unique motions with clips/durations/event counts'},
        {'source': 'Bannon PR #174 (everything sweep)', 'provided': 'wwe2k26-entrance-registry.json, lightshow/particle/caeadvanced extracts, 225 titantrons'},
        {'source': 'Pro Wrestling Mods / Gorilla Mod Manager / SmackTalks (surveyed)', 'provided': 'custom entrance packs + motion ports exist (Patreon/Discord-gated); no open decoded entrance-timeline package found — the Aurora toolchain + game files are the open decode path'},
    ],
}
json.dump(status, open(os.path.join(OUT, 'wwe2k26-entrance-victory-status.json'), 'w'), indent=1)

import glob
for p in sorted(glob.glob(os.path.join(OUT, '*.json'))):
    print(os.path.basename(p), os.path.getsize(p))
