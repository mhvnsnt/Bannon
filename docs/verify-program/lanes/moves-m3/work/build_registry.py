#!/usr/bin/env python3
"""M3 lane step 4: registry + roster + assignments files for the repo.

Outputs (into ../staging/assets/moves/no-mercy/):
  no-mercy-move-assignments.json  universe (1,626 moves) w/ Bannon clip refs
  moveset_sources.no-mercy.json   registry in the sibling's schema
  no-mercy-roster.json            all 99 movesets + hidden-25 flags
  batch-manifest.json             {NM_clip_name: file_id} (reproducibility)
  batch-detail.json               per-clip provenance + G2 flags
  already-wired.json              the sibling's 46 (never re-converted)
  verified-map.json               the verified move->clip rows
  g2-validation.json              G2-style flags + source verdicts
  README.md                       (written separately)

Registry rules:
  - Bannon-character entries ONLY touch their existing named moves
    (one upgrade + one variant + alternates). No invented Bannon names.
  - Roster (nm_*) entries ONLY carry moves the verified map attributes
    to that wrestler. Ambiguous moves (Angle's Armbar special / RNC
    variant) are recorded with clip: null + clip_status, never guessed.
  - Hidden-25 entries carry empty moves + the parser blocker note.
  - slot values use ONLY the sibling brick's COARSE vocabulary, except
    "taunt" (M3 addition, inert until the brick maps it).
"""
import json, re, os, collections, shutil

WORK = os.path.dirname(os.path.abspath(__file__))
STAGE = os.path.join(WORK, '..', 'staging', 'assets', 'moves', 'no-mercy')
os.makedirs(STAGE, exist_ok=True)

def load(name):
    with open(os.path.join(WORK, name)) as f:
        return json.load(f)

universe = load('universe_assignments.json')
verified = load('verified_map.json')
batch = load('batch_manifest.json')
batch_detail = load('batch_detail.json')
already = load('already_wired.json')
sig = load('signature_manifest.json')
g2 = load('g2_validation.json')
movesets = load('wrestler-movesets-params.json')
manifest = load('nm_anim_manifest.json')

# fid -> Bannon clip name (sibling AKI_ first, then our NM_)
fid_to_clip = {}
for name, fid in sig.items():
    fid_to_clip[fid.upper()] = name
for name, fid in batch.items():
    fid_to_clip[fid.upper()] = name
fid_to_tier = {v['file_id'][2:].upper(): v['tier']
               for v in batch_detail.values()}

# Mars's move-naming rule (2026-11-19 ~18:23) + parent refinement (~18:25):
# pulled moves KEEP their original names; the "(No Mercy)" parenthetical
# goes ONLY where the same base name also exists in another source's move
# set (checked: M1 VPW2 PR #128, M2 2K PR #127, Tekken, XIX specials,
# Bannon library -- see check_collisions.py / collisions.json). Names
# unique to No Mercy stay bare. Base name and display name are separate
# fields, so the parenthetical is presentation, not a rename.
# Within No Mercy, a name in several categories is several moves, so those
# get the AKI category as well (no two moves may share a display name).
collisions = load('collisions.json')
_name_cats = collections.defaultdict(set)
for _k, _r in universe.items():
    _name_cats[_r['move']].add(_r['category'])

def _norm(s):
    return re.sub(r'\s+', ' ', str(s)).strip().casefold()

def display_name(move, category):
    cross = _norm(move) in collisions
    within = len(_name_cats.get(move, {category})) > 1
    if cross and within:
        return f'{move} (No Mercy: {category})'
    if cross:
        return f'{move} (No Mercy)'
    if within:
        return f'{move} ({category})'
    return move

def collision_sources(move):
    c = collisions.get(_norm(move))
    return c['sources'] if c else []

# ------------------------------------------------- A. assignments file
assign_out = {'_meta': {
    'title': 'WWF No Mercy move -> clip assignments (M3 lane)',
    'source_game': 'WWF No Mercy (N64, 2000), NTSC-U Rev-A (1.1)',
    'bank': 'western-heart teardown/wwf-no-mercy/animations '
            '(W3c-corrected decode, 5,787 clips, PR #1755)',
    'method': 'Base moves are (AKI category, move name) pairs from the '
              'mat-kings move database (4,409 move clips). A move is '
              'ASSIGNED iff it has a base P1 or single-performer clip in '
              'the corrected bank whose FileTableDB label names the same '
              'move. Menu corroboration: moves-enriched.json AnimID.',
    'counts': {},
    'note_2875': 'The program brief quoted a "2,875-move universe". That '
                'figure is mat-kings distinct `name` strings (2,900) minus '
                'the 25 unmanifested clips. It counts phase variants '
                '("German Suplex Pin P1 (Repeat)") as separate moves. The '
                'true base-move universe is 1,626 (category, name) pairs; '
                'this file assigns all of them.',
    'naming_rule': 'Mars 2026-11-19 ~18:23 + refinement ~18:25: pulled moves '
                   'keep their original names; `display_name` carries the '
                   '"(No Mercy)" parenthetical ONLY where the same base name '
                   'also exists in another wired source\'s move set '
                   '(VPW2 PR #128, 2K PR #127, Tekken, XIX specials, Bannon '
                   'library -- 150 of 1,232 NM base names collide). Names '
                   'unique to No Mercy stay bare. Where one name is several '
                   'moves inside No Mercy (multiple AKI categories), the '
                   'category is added too. `name_collision_sources` lists '
                   'the colliding sources per move. Base name (`move`) and '
                   'display name are separate fields.',
    'generated': '2026-11-19',
    'generator': 'M3 lane build_universe.py + build_registry.py',
    'converter': 'tools/aki/aki_to_bannon.py v1 (sibling web-game lane, '
                 'muse/web-upgrade) -- reused unmodified; gates G1-G5 PASS',
}, 'moves': {}}

converted_moves = 0
for key, rec in sorted(universe.items()):
    def slim(entries):
        out = []
        for e in entries:
            fid = e['file_id'][2:].upper()
            out.append({'file_id': e['file_id'], 'anim_id': e['anim_id'],
                        'label': e['label'], 'nframes': e['nframes'],
                        'bannon_clip': fid_to_clip.get(fid),
                        'converted': fid in fid_to_clip,
                        'tier': ('sibling-46' if fid in
                                 {v.upper() for v in sig.values()}
                                 else fid_to_tier.get(fid))})
        return out
    clips = {role: slim(es) for role, es in rec['clips'].items()}
    phases = {ph: slim(es) for ph, es in rec['phases'].items()}
    nconv = sum(1 for es in list(clips.values()) + list(phases.values())
                for e in es if e['converted'])
    if nconv:
        converted_moves += 1
    assign_out['moves'][key] = {
        'move': rec['move'], 'category': rec['category'],
        'display_name': display_name(rec['move'], rec['category']),
        'name_collision_sources': collision_sources(rec['move']),
        'move_ids': rec['move_ids'], 'slots': rec['slots'],
        'power': rec['power'], 'status': rec['status'],
        'reason': rec['reason'], 'menu_match': rec['menu_match'],
        'unused': rec['unused'], 'variant_ambiguous': rec['variant_ambiguous'],
        'clips_converted': nconv,
        'clips': clips, 'phases': phases,
    }

counts = collections.Counter(r['status'] for r in universe.values())
assign_out['_meta']['counts'] = {
    'universe_base_moves': len(universe),
    'assigned': counts.get('assigned', 0),
    'assigned_unverified_label': counts.get('assigned_unverified_label', 0),
    'unassigned': counts.get('unassigned', 0),
    'moves_with_converted_clips': converted_moves,
    'clips_converted_this_lane': len(batch),
    'clips_already_wired_sibling': len(sig),
    'clips_converted_total': len(fid_to_clip),
}
json.dump(assign_out, open(os.path.join(STAGE, 'no-mercy-move-assignments.json'), 'w'), indent=1)
print('assignments:', assign_out['_meta']['counts'])

# ------------------------------------------------- B. registry
# COARSE slot vocabulary from the sibling brick (BANNON_MOVESET_SOURCES.js)
COARSE = {'run_strike', 'stand_heavy_neutral', 'stand_light_neutral',
          'grapple_front_heavy', 'grapple_front_light',
          'grapple_back_heavy', 'grapple_back_light', 'ground_up_strike',
          'dive_top_grounded', 'hold_limb_leg', 'hold_ground_sub_1',
          'corner_running', 'corner_strike', 'carry_slam'}

def slot_for(category, move_name=''):
    """AKI category -> sibling COARSE slot (documented mapping)."""
    c = category
    if c in ('Front Special Grapple', 'Front Strong Grapple Grapple',
             'Front Strong Grapple', 'Irish Whip Grapple',
             'Special Irish Whip Grapple',
             'Front Special Turnbuckle Grapple'):
        return 'grapple_front_heavy'
    if c in ('Front Running Grapple',):
        return 'run_strike'
    if c in ('Front Weak Grapple A', 'Front Weak Grapple B',
             'Front Weak Grapple'):
        return 'grapple_front_light'
    if c in ('Back Special Grapple', 'Back Strong Grapple'):
        return 'grapple_back_heavy'
    if c in ('Back Weak Grapple',):
        return 'grapple_back_light'
    if c in ('Running Attack', 'Running Ground Attack'):
        return 'run_strike'
    if c in ('Strong Flying Attack', 'Flying Attack',
             'Strong Flying Attack to Laying Opponent'):
        return 'dive_top_grounded'
    if c.startswith('Ground Leg Grapple'):
        return 'hold_limb_leg'
    if c.startswith('Ground ') and 'Grapple' in c:
        return 'hold_ground_sub_1'
    if c.startswith('Ground ') or c in ('Ground Attack',
                                        'Ground Attack Sitting Down',
                                        'Ground Attack Sitting Up'):
        return 'ground_up_strike'
    if 'Taunt' in c:
        return 'taunt'  # M3 addition: inert until the brick maps it
    if c in ('Weak Arm Striking', 'Weak Leg Striking'):
        return 'stand_light_neutral'
    if c in ('Strong Striking', 'Strong Arm Striking',
             'Strong Leg Striking'):
        return 'stand_heavy_neutral'
    return 'grapple_front_heavy'  # fallback; aki_category keeps the truth

def clip_pair(key):
    """(clip, recv) Bannon names for a universe move key, or (None, None)."""
    rec = universe.get(key)
    if not rec:
        return None, None, None
    p1s = rec['clips'].get('P1', []) or rec['clips'].get('single', [])
    p2s = rec['clips'].get('P2', [])
    clip = fid_to_clip.get(p1s[0]['file_id'][2:].upper()) if p1s else None
    recv = fid_to_clip.get(p2s[0]['file_id'][2:].upper()) if p2s else None
    if not recv:
        # sibling precedent: Reversal 1 P2 stands in where no plain P2 exists
        for ph in ('Reversal 1', 'Reversal 2', 'Reversal 3'):
            for e in rec['phases'].get(ph, []):
                if e['role'] == 'P2':
                    recv = fid_to_clip.get(e['file_id'][2:].upper())
                    if recv:
                        return clip, recv, f'Reversal {ph[-1]} P2 (no plain P2)'
    return clip, recv, None

def phases_map(key):
    """phase -> {clip, recv} with Bannon names (null where unconverted)."""
    rec = universe.get(key)
    out = {}
    if not rec:
        return out
    for ph, entries in sorted(rec['phases'].items()):
        p1 = next((e for e in entries if e['role'] == 'P1'), None)
        p2 = next((e for e in entries if e['role'] == 'P2'), None)
        singles = [e for e in entries if e['role'] == 'single']
        if p1 is None and len(singles) == 2:
            p1, p2 = singles[0], singles[1]  # pair order: attacker first
        elif p1 is None and len(singles) == 1:
            p1 = singles[0]
        out[ph] = {
            'clip': fid_to_clip.get(p1['file_id'][2:].upper()) if p1 else None,
            'recv': fid_to_clip.get(p2['file_id'][2:].upper()) if p2 else None,
        }
    return out

def move_entry(key, move_name, kind, slot=None, note=None, substitute=False,
               variant=None, library_move=None, clip_override=None,
               recv_override=None):
    rec = universe.get(key)
    clip, recv, recv_note = clip_pair(key)
    if clip_override is not None:
        clip = clip_override
    if recv_override is not None:
        recv = recv_override
    e = {'slot': slot or (slot_for(rec['category']) if rec else None),
         'move': move_name,
         'library_move': library_move if library_move is not None
                         else (rec['move'] if rec else None),
         'clip': clip, 'recv': recv, 'kind': kind}
    if variant:
        e['variant'] = variant
    if substitute:
        e['substitute'] = True
    notes = []
    if note:
        notes.append(note)
    if recv_note:
        notes.append(recv_note)
    if rec is None:
        e['clip_status'] = 'no universe record for this move key'
    elif clip is None:
        e['clip_status'] = ('assigned in the No Mercy move universe but '
                            'no clip converted yet (follow-up batch)')
    if notes:
        e['note'] = ' '.join(notes)
    # M3 extension fields (the sibling loader ignores unknown fields)
    if rec:
        e['aki_category'] = rec['category']
        e['display_name'] = display_name(rec['move'], rec['category'])
        cs = collision_sources(rec['move'])
        if cs:
            e['name_collision_sources'] = cs
        e['file_id'] = (rec['clips'].get('P1', [{}])[0].get('file_id')
                        if rec['clips'].get('P1') else
                        (rec['clips'].get('single', [{}])[0].get('file_id')
                         if rec['clips'].get('single') else None))
        e['anim_id'] = (rec['clips'].get('P1', [{}])[0].get('anim_id')
                        if rec['clips'].get('P1') else
                        (rec['clips'].get('single', [{}])[0].get('anim_id')
                         if rec['clips'].get('single') else None))
        ph = phases_map(key)
        if ph:
            e['phases'] = ph
        v = verified.get((e['file_id'] or '')[2:].upper(), {})
        if v:
            e['verified'] = True
            e['verified_confidence'] = (v.get('confidence') or [None])[0]
    return e

# ---- Bannon characters: ONLY existing named moves (append/replace merge)
wrestlers = {}
wrestlers['stone_core'] = {'name': 'Stone Core', 'movesets': {'no_mercy': {
    'source_game': 'WWF No Mercy (N64, 2000)',
    'source_ref': 'western-heart teardown/wwf-no-mercy/animations/ '
                  '(W3c-corrected decode, 5,787 clips); M3 lane additions',
    'merge': 'append to the sibling moveset_sources.json stone_core / '
             'no_mercy moves; same move name = same move (variant field '
             'distinguishes the Pin variant)',
    'moves': [
        move_entry('Irish Whip Grapple :: Lou Thesz Press Pin',
                   'The Rebellion Press', 'signature', variant='Pin',
                   note='Alternate variant. NOT Austin\'s: Prima + '
                        'Tetzcatlipoca both list the Knuckle variant for '
                        'Austin (MOVE-ANIM-MAP.md).'),
    ]}}}
wrestlers['perk_spangled'] = {'name': 'Perk Spangled', 'movesets': {'no_mercy': {
    'source_game': 'WWF No Mercy (N64, 2000)',
    'source_ref': 'western-heart teardown/wwf-no-mercy/animations/ '
                  '(W3c-corrected decode, 5,787 clips); M3 lane additions',
    'merge': 'The Spangled Suplex entry REPLACES the sibling entry\'s '
             'clip fields (its clip_status said "no AKI clip"); the AKI '
             'plain German now exists (German Suplex 01, HIGH).',
    'moves': [
        dict(move_entry('Back Strong Grapple :: German Suplex 01',
                        'The Spangled Suplex', 'signature',
                        note='M3 upgrade: the plain German Suplex now has '
                             'an AKI clip (German Suplex 01, Al Snow\'s '
                             'back-strong German, HIGH). Supersedes the '
                             'sibling clip_status "no AKI clip".'),
             clip_alternates=[
                 'NM_GERMAN_SUPLEX_02_P1', 'NM_GERMAN_SUPLEX_03_P1',
                 'NM_GERMAN_SUPLEX_04_P1'],
             clip_alternates_note='German 02/03/04 are MEDIUM (variant '
                                  'visuals unconfirmed; MOVE-ANIM-MAP.md '
                                  'open item 1).'),
    ]}}}
wrestlers['o_godd_damme'] = {'name': 'O. Godd Damme', 'movesets': {'no_mercy': {
    'source_game': 'WWF No Mercy (N64, 2000)',
    'source_ref': 'western-heart teardown/wwf-no-mercy/animations/ '
                  '(W3c-corrected decode, 5,787 clips); M3 lane additions',
    'merge': 'append: clip_alternates extend the sibling entries of the '
             'same move name; no clip fields change.',
    'moves': [
        dict(move_entry('Running Ground Attack :: Senton Splash 01',
                        'The Rolling Thunder', 'signature', substitute=True,
                        note='Same move + substitute clip as the sibling '
                             'entry; this entry only adds the alternates.'),
             clip_alternates=['NM_SENTON_SPLASH_02_P1',
                              'NM_SENTON_SPLASH_03_P1'],
             clip_alternates_note='Senton Splash 02/03 (MEDIUM alternates, '
                                  'MOVE-ANIM-MAP.md).'),
        dict(move_entry('Strong Striking :: Spinning Wheel Kick 01',
                        'The Damme Kick', 'signature',
                        note='Alternate kick for the Damme Kick / Van '
                             'Daminator kick half (MEDIUM, MOVE-ANIM-MAP.md). '
                             'The sibling entry keeps Back Spinning Heel Kick.'),
             clip_alternates=['NM_SPINNING_WHEEL_KICK_03_P1'],
             clip_alternates_note='Spinning Wheel Kick 03 is the running '
                                  'variant, closer to how RVD throws it.'),
    ]}}}
wrestlers['wildebeest'] = {'name': 'Wildebeest', 'movesets': {'no_mercy': {
    'source_game': 'WWF No Mercy (N64, 2000)',
    'source_ref': 'western-heart teardown/wwf-no-mercy/animations/ '
                  '(W3c-corrected decode, 5,787 clips); M3 lane additions',
    'merge': 'no new moves: the Piledriver 02/03/04 clips are generic pool '
             'moves (roster attributions below), not Wildebeest named moves.',
    'moves': []}}}

# ---- No Mercy roster (verified-map attribution only) ----
# (slug, display name, moveset file_id, [(universe key, kind, note), ...])
ROSTER = [
    ('nm_the_rock', 'The Rock', '0x1fa', [
        ('Front Special Grapple :: Rock Bottom', 'finisher',
         'Front finisher slot, power S (Prima + Tetzcatlipoca).'),
        ('Special Ground Head Grapple (Facing Up) :: People\'s Elbow',
         'signature', 'Grounded People\'s Elbow (112f).'),
        ('Running Ground Attack :: People\'s Elbow', 'signature',
         'Running People\'s Elbow (39f).'),
        ('Special Irish Whip Grapple :: Rock Spinebuster', 'signature',
         'Rock\'s own spinebuster variant (known-good).'),
        ('Ground Attack Sitting Up :: Rock Stomp', 'signature',
         'Rock Stomp (known-good).'),
        ('Front Running Grapple :: Rock Spinning DDT', 'signature',
         'Rock Spinning DDT (known-good).'),
    ]),
    ('nm_stone_cold', 'Stone Cold Steve Austin', '0x1fc', [
        ('Front Special Grapple :: Stone Cold Stunner', 'finisher',
         'Front finisher slot, power S, KO.'),
        ('Irish Whip Grapple :: Lou Thesz Press Knuckle', 'signature',
         'Austin\'s actual variant (Prima + Tetzcatlipoca: Knuckle, not Pin).'),
        ('Front Weak Grapple B :: Piledriver 02', None,
         'Austin\'s weak-slot piledriver (power E).'),
    ]),
    ('nm_undertaker', 'The Undertaker', '0x1fe', [
        ('Front Special Grapple :: Tombstone Piledriver', 'finisher',
         'Undertaker/Kane finisher, power S, KO, bleed.'),
    ]),
    ('nm_kane', 'Kane', '0x200', [
        ('Front Special Grapple :: Tombstone Piledriver', 'finisher',
         'Undertaker/Kane finisher, power S, KO, bleed.'),
    ]),
    ('nm_mankind', 'Mankind', '0x204', [
        ('Front Weak Grapple B :: Piledriver 01', None,
         'Mankind\'s STRONG-slot piledriver -- the only one of the four '
         'used in a strong grapple.'),
        ('Front Weak Grapple B :: Piledriver 02', None,
         'Mankind\'s weak-slot piledriver.'),
    ]),
    ('nm_chris_benoit', 'Chris Benoit', '0x212', [
        ('Back Special Grapple :: Multiple German Suplex', 'signature',
         'Benoit\'s back-grapple special in-game; the Repeat pair is the '
         'looped suplex cycle.'),
    ]),
    ('nm_eddie_guerrero', 'Eddie Guerrero', '0x218', [
        ('Strong Flying Attack to Laying Opponent :: Frog Splash', 'finisher',
         'Eddie\'s finisher in-game (top rope).'),
    ]),
    ('nm_kurt_angle', 'Kurt Angle', '0x21c', [
        ('Front Special Grapple :: Olympic Slam', 'finisher',
         'Angle\'s front-grapple special, power A, KO. Called Olympic Slam '
         'in 2000 (renamed Angle Slam 2001-02).'),
        ('Back Strong Grapple :: German Suplex Pin', 'signature',
         'Angle\'s actual in-game German (Prima + Tetzcatlipoca).'),
    ]),
    ('nm_ken_shamrock', 'Ken Shamrock', '0x228', [
        ('Special Ground Leg Grapple (Facing Down) :: Ankle Lock', 'finisher',
         'Shamrock\'s signature finisher version in-game (Prima, '
         'hidden-characters chapter).'),
    ]),
    ('nm_edge', 'Edge', '0x230', [
        ('Running Attack :: Spear', 'signature',
         'The game\'s only Spear; Edge\'s trademark running attack.'),
    ]),
    ('nm_faarooq', 'Faarooq', '0x238', [
        ('Irish Whip Grapple :: Faarooq Spinebuster', 'signature',
         'Farooq\'s trademark variant (Tetzcatlipoca).'),
    ]),
    ('nm_bradshaw', 'Bradshaw', '0x23a', [
        ('Irish Whip Grapple :: Spinebuster', 'signature',
         'Bradshaw\'s Irish-whip strong move.'),
    ]),
    ('nm_buh_buh_ray', 'Buh Buh Ray Dudley', '0x23e', [
        ('Front Weak Grapple B :: Piledriver 03', None,
         'Buh Buh Ray\'s weak-slot piledriver (power D).'),
    ]),
    ('nm_albert', 'Albert', '0x246', [
        ('Front Weak Grapple B :: Piledriver 02', None,
         'Albert\'s weak-slot piledriver (power E).'),
    ]),
    ('nm_al_snow', 'Al Snow', '0x248', [
        ('Back Strong Grapple :: German Suplex 01', 'signature',
         'The standard plain German (Al Snow\'s back-strong German).'),
        ('Front Weak Grapple B :: Piledriver 02', None,
         'Al Snow\'s weak-slot piledriver (power E).'),
    ]),
    ('nm_british_bulldog', 'British Bulldog', '0x24c', [
        ('Front Weak Grapple B :: Piledriver 03', None,
         'British Bulldog\'s weak-slot piledriver (power D).'),
    ]),
    ('nm_andre', 'Andre the Giant', '0x252', [
        ('Front Weak Grapple B :: Piledriver 01', None,
         'Andre\'s weak-slot piledriver (power D).'),
    ]),
    ('nm_linda_mcmahon', 'Linda McMahon', '0x282', [
        ('Running Attack :: Spear', None,
         'Also in Linda McMahon\'s running attacks (MOVE-ANIM-MAP.md).'),
    ]),
]
# Angle's ambiguous submissions: recorded, NOT guessed.
ANGLE_AMBIGUOUS = [
    {'slot': 'grapple_front_heavy', 'move': 'Armbar (special)',
     'library_move': 'Armbar', 'clip': None,
     'clip_status': 'MOVE-ANIM-MAP.md names "the Armbar special" as one of '
                    'Angle\'s in-game submissions but not the variant: '
                    'Flipping / Rushing / Ultimate Armbar are all Front '
                    'Special Grapple. Needs the moveset parser or a FAQ '
                    'check to pick -- not guessed.',
     'kind': 'signature', 'recv': None,
     'note': 'Ambiguous variant; recorded, not assigned.'},
    {'slot': 'grapple_back_heavy', 'move': 'Rear Naked Choke',
     'library_move': 'Rear Naked Choke', 'clip': None,
     'clip_status': 'MOVE-ANIM-MAP.md names the Rear Naked Choke as one of '
                    'Angle\'s in-game submissions; three RNC entries exist '
                    'in the pool (Back Strong Grapple, Ground Head Facing '
                    'Down, Ground Head Sitting Down). Needs the moveset '
                    'parser or a FAQ check to pick -- not guessed.',
     'kind': 'signature', 'recv': None,
     'note': 'Ambiguous variant; recorded, not assigned.'},
]

for slug, name, msfid, moves in ROSTER:
    entries = []
    for key, kind, note in moves:
        rec = universe.get(key)
        if rec is None:
            entries.append({'slot': None, 'move': key.split(' :: ')[-1],
                            'library_move': key.split(' :: ')[-1],
                            'clip': None, 'recv': None, 'kind': kind,
                            'clip_status': f'UNIVERSE KEY NOT FOUND: {key} '
                                           '-- M3 data bug, do not ship '
                                           'silently',
                            'note': note})
            continue
        entries.append(move_entry(key, rec['move'], kind, note=note))
    if slug == 'nm_kurt_angle':
        entries.extend(ANGLE_AMBIGUOUS)
    wrestlers[slug] = {'name': name, 'movesets': {'no_mercy': {
        'source_game': 'WWF No Mercy (N64, 2000)',
        'source_ref': 'western-heart teardown/wwf-no-mercy/animations/ '
                      '(W3c-corrected decode, 5,787 clips); attribution: '
                      'western-heart teardown/wwf-no-mercy/animations/'
                      'MOVE-ANIM-MAP.md (Prima guide + GameFAQs movesets)',
        'moveset_file': msfid,
        'moves': entries}}}

# ---- Hidden 25: empty moves + blocker note ----
hidden25 = load('hidden25.json')
for h in hidden25:
    slug = 'nm_hidden_' + h['slug']
    wrestlers[slug] = {
        'name': h['real_name'] + ' (?)',
        'name_note': 'Tentative identification from the No Mercy lane; '
                     'confirmed for 23/25 by the VPW2 mapping (Raven + '
                     'Big Show have no VPW2 counterpart).',
        'hidden': True,
        'movesets': {'no_mercy': {
            'source_game': 'WWF No Mercy (N64, 2000)',
            'source_ref': 'western-heart teardown/wwf-no-mercy/misc/'
                          'wrestler-movesets-params.json',
            'moveset_file': h['moveset_file'],
            'moveset_label': h['moveset_label'],
            'params_file': h['params_file'],
            'moveset_note': 'Moveset NOT decoded: the 184-byte moveset is '
                            'bit-packed and no parser exists (VPWStudio has '
                            'no parser; open RE item -- see '
                            'no-mercy-roster.json). No moves are guessed. '
                            'Once the parser exists, this wrestler\'s moves '
                            'resolve through no-mercy-move-assignments.json.',
            'moves': []}}}

registry = {
    '_note': 'Per-wrestler No Mercy movesets (M3 lane). Same schema as '
             'assets/moves/moveset_sources.json on muse/web-upgrade: '
             'wrestlers -> movesets -> no_mercy -> moves[{slot, move, '
             'library_move, clip, recv, kind}]. Merge rule at integration: '
             'append moves into the same wrestler/moveset; a move entry '
             'whose `move` name matches a sibling entry REPLACES that '
             'entry\'s clip fields (see each moveset\'s `merge` note). '
             'M3 extension fields (aki_category, file_id, anim_id, phases, '
             'verified, clip_alternates) are ignored by the sibling loader. '
             'Moves with clip: null carry clip_status -- never silently '
             'dropped. Clips live in assets/moves/no-mercy/clips/ (NM_*); '
             'the loader needs the new path at integration (or the clips '
             'move to assets/moves/clips/).',
    'version': 1,
    'generated': '2026-11-19',
    'generator': 'M3 lane build_registry.py (Bannon verify-and-complete)',
    'wrestlers': wrestlers,
}
json.dump(registry, open(os.path.join(STAGE, 'moveset_sources.no-mercy.json'), 'w'), indent=1)
n_moves = sum(len(w['movesets']['no_mercy']['moves'])
              for w in wrestlers.values())
n_clip = sum(1 for w in wrestlers.values()
             for m in w['movesets']['no_mercy']['moves'] if m.get('clip'))
print(f'registry wrestlers: {len(wrestlers)}; moves: {n_moves}; '
      f'with clip: {n_clip}; without clip: {n_moves - n_clip}')

# ------------------------------------------------- C. roster file
hidden_by_ms = {h['moveset_file']: h for h in hidden25}
params_by_ms = {}
for p in movesets['params']:
    params_by_ms[p['file_id']] = p
roster = {'_meta': {
    'title': 'WWF No Mercy roster: all 99 moveset files',
    'source': 'western-heart teardown/wwf-no-mercy/misc/'
              'wrestler-movesets-params.json (99 movesets + 99 params)',
    'decoded': False,
    'decode_blocker': 'Movesets are 184-byte bit-packed u16 arrays. '
                      'VPWStudio has no parser; the bit-packed parser is an '
                      'open RE item (see bannon-verify-and-complete lanes '
                      'audit-arena pr111 GAPS.md). No per-wrestler move list '
                      'is decoded here -- only the verified-map attributions '
                      'in moveset_sources.no-mercy.json.',
    'generated': '2026-11-19',
}, 'wrestlers': []}
registry_ms = {w['movesets']['no_mercy'].get('moveset_file'): slug
               for slug, w in wrestlers.items()
               if w['movesets']['no_mercy'].get('moveset_file')}
for m in movesets['movesets']:
    fid = m['file_id']
    label = m['label']
    h = hidden_by_ms.get(fid)
    # params file: params are listed in the same order as movesets
    idx = movesets['movesets'].index(m)
    pfid = movesets['params'][idx]['file_id'] \
        if idx < len(movesets['params']) else None
    kind = 'hidden' if h else (
        'empty' if 'Empty?' in label else (
            'old' if label.startswith('Wrestler Moveset (old') else (
                'vpw2-leftover' if 'VPW2 leftover' in label else (
                    'caw-default' if 'Default CAW' in label else 'roster'))))
    name = None
    if h:
        name = h['real_name'] + ' (?)'
    else:
        mm = re.search(r'\(([^)]+)\)\s*$', label)
        if mm:
            name = mm.group(1)
    roster['wrestlers'].append({
        'moveset_file': fid, 'moveset_label': label,
        'name': name, 'kind': kind,
        'params_file': pfid,
        'hidden_slug': h['slug'] if h else None,
        'registry_key': registry_ms.get(fid),
        'moves_decoded': False,
    })
json.dump(roster, open(os.path.join(STAGE, 'no-mercy-roster.json'), 'w'), indent=1)
print('roster entries:', len(roster['wrestlers']),
      '| kinds:', collections.Counter(w['kind'] for w in roster['wrestlers']))

# ------------------------------------------------- D. supporting files
shutil.copy(os.path.join(WORK, 'batch_manifest.json'),
            os.path.join(STAGE, 'batch-manifest.json'))
# batch detail + G2 flags merged
detail2 = dict(batch_detail)
for name, g in g2.items():
    if name in detail2:
        detail2[name]['g2_flags'] = g['failures']
        detail2[name]['g2_verdict'] = g['verdict']
json.dump(detail2, open(os.path.join(STAGE, 'batch-detail.json'), 'w'), indent=1)
json.dump(already, open(os.path.join(STAGE, 'already-wired.json'), 'w'), indent=1)
json.dump(verified, open(os.path.join(STAGE, 'verified-map.json'), 'w'), indent=1)
json.dump(g2, open(os.path.join(STAGE, 'g2-validation.json'), 'w'), indent=1)
print('staging dir:', STAGE)
for f in sorted(os.listdir(STAGE)):
    p = os.path.join(STAGE, f)
    print(f'  {f}  {os.path.getsize(p) if os.path.isfile(p) else "dir"}')
