#!/usr/bin/env python3
"""Reshape Pancrase per-wrestler movesets to moveset-library-2k SPEC.md §4.

Reads the v1 JSONs (funaki/suzuki/takahashi.json, built from side-by-side.json +
KoC Red FAQ + WK2 guide) and enriches them with M1 combat/animation data from
the VPW2 M1 files (keyed by ROM fake names; slots 85/86/87 = Funaki/Takahashi/
Suzuki, verified by height + special-grapple fingerprints).

Output: same filenames, SPEC §4.2 moveset-entry shape with §4.1 move entries
embedded in `moves`, plus a minimal §4.2 `moveset_2k26_shape.slots` array.
v1 files are backed up to v1/ first.
"""
import json, re, shutil, os
from collections import Counter, defaultdict

HERE = os.path.dirname(os.path.abspath(__file__))
M1DIR = '/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2'

WRESTLERS = {
    'funaki': dict(name='Masakatsu Funaki', slot=85, m1='toshikatsu_uraki.json',
                   file_id='02A4'),
    'suzuki': dict(name='Minoru Suzuki', slot=87, m1='hikaru_susaki.json',
                   file_id='031E'),
    'takahashi': dict(name='Yoshiki Takahashi', slot=86, m1='yoshinobu_takihashi.json',
                      file_id='0344'),
}

# SPEC §2.2 VPW2 category -> 2K26 mapping.
# slot_range: SPEC range where given; working ranges for the "~N" entries
# (flagged provisional in the file note, pending G2's official map).
# role: move | combo | reversal | taunt
VPW2_MAP = {
    'Weak Arm Striking':    ([0, 2],   'standing strike', 'weak',       'move'),
    'Weak Leg Striking':    ([0, 2],   'standing strike', 'weak',       'move'),
    'Strong Striking':      ([0, 7],   'standing strike', 'strong',     'move'),
    'Combo Strike':         ([0, 7],   'standing strike', 'combo',      'combo'),
    'Ducking Strike':       ([0, 7],   'standing strike', 'strong',     'move'),
    'Cut Strike':           ([0, 11],  'standing strike', 'strong',     'move'),
    'Weak Running Strike':  ([8, 11],  'running strike',  'weak',       'move'),
    'Strong Running Strike':([8, 11],  'running strike',  'strong',     'move'),
    'Running Cut Strike':   ([8, 11],  'running strike',  'strong',     'move'),
    'Front Weak Grapple B': ([12, 22], 'front grapple',   'weak',       'move'),
    'Front Strong Grapple': ([12, 22], 'front grapple',   'strong',     'move'),
    'Front Special Grapple':([12, 22], 'front grapple',   'special',    'move'),
    'Back Strong Grapple':  ([23, 32], 'back grapple',    'strong',     'move'),
    'Back Grapple Reversal':(None,     'reversal',        None,         'reversal'),
    'Counter Punch':        (None,     'reversal',        None,         'reversal'),
    'Counter Kick':         (None,     'reversal',        None,         'reversal'),
    'Counter Punch Special':(None,     'reversal',        None,         'reversal'),
    'Counter Kick Special': (None,     'reversal',        None,         'reversal'),
    'Corner Stop Reversal': (None,     'reversal',        None,         'reversal'),
    'Irish Whip Counter':   (None,     'reversal',        None,         'reversal'),
    'Corner Striking':      ([33, 34], 'corner strike',   'strong',     'move'),
    'Tree of Woe Striking': ([33, 34], 'corner strike',   'strong',     'move'),
    'Apron Strike to Ring': ([132, 141],'apron strike',   'strong',     'move'),
    'Downed Strike':        ([60, 69], 'downed strike',   'strong',     'move'),
    'Running Downed Strike':([60, 69], 'downed strike',   'strong',     'move'),
    'Sitting Strike':       ([60, 69], 'downed strike',   'strong',     'move'),
    'Downed Head Submission Face Down': ([80, 89], 'ground grapple', 'submission', 'move'),
    'Downed Head Submission Face Up':   ([80, 89], 'ground grapple', 'submission', 'move'),
    'Downed Legs Submission Face Down': ([80, 89], 'ground grapple', 'submission', 'move'),
    'Downed Legs Submission Face Up':   ([80, 89], 'ground grapple', 'submission', 'move'),
    'Sitting Head Submission Face Down':([80, 89], 'ground grapple', 'submission', 'move'),
    'Waiting Stance':       ([276, 285],'taunt',           None,         'taunt'),
    'Introduction Taunt':   ([276, 285],'taunt',           None,         'taunt'),
    'Standing Taunt':       ([276, 285],'taunt',           None,         'taunt'),
    'In Corner Taunt':      ([276, 285],'taunt',           None,         'taunt'),
    'On Post Taunt':        ([276, 285],'taunt',           None,         'taunt'),
    'Apron Taunt':          ([276, 285],'taunt',           None,         'taunt'),
}
# KoC Red FAQ categories (my labels) -> 2K26, via the KoC2 rows of §2.2.
KOCRED_MAP = {
    'Front Grapple':       ([12, 22], 'front grapple',   'special',    'move'),
    'Standing Strike':     ([0, 7],   'standing strike', 'strong',     'move'),
    'Grounded Submission': ([80, 89], 'ground grapple',  'submission', 'move'),
}
# Corrections to v1 KoC Red categories (v1 labels followed the FAQ's POSITION
# notation; a chokehold listed at "Standing" is a grapple, not a strike).
KOCRED_OVERRIDE = {
    # Takahashi's finisher: a standing front chokehold (FAQ: "Standing
    # []><(PB)"). v1 labeled it "Standing Strike" from the position word;
    # it is a submission grapple performed standing, front.
    'Front Neck Lock': 'Front Grapple',
}
# WK2 guide finishers: situation -> 2K26 (from the guide's position notes).
WK2_MAP = {
    'Front, Standing':  ([12, 22], 'front grapple', 'finisher', 'move'),
    'Front, Standing (strike)': ([0, 7], 'standing strike', 'finisher', 'move'),
    'Opponent Face-Down, Lying': ([80, 89], 'ground grapple', 'finisher', 'move'),
}
STRENGTH_ORDER = {'weak': 0, 'strong': 1, 'submission': 1, 'special': 2,
                  'finisher': 3, 'maximum': 3, 'combo': 1, None: 1}

# M1-only real names to add (taunts with genuine names). Numeric placeholders
# ('022' etc.) and generic menu labels ('Strong Attack B', 'Front Special
# Grapple' as a move name) are NOT real names -> vp2_unnamed_slots instead.
M1_EXTRA_NAMES = {'Beckon Audience', 'Clapping', 'Peace Guts Pose'}
GENERIC_LABELS = {'Strong Attack B', 'Strong Attack A+B', 'Strong Attack B+Dir',
                  'Front Special Grapple', 'VPW64 Special'}

GAME_FULL = {
    'VPW2': 'Virtual Pro Wrestling 2 (Nintendo 64, 2000)',
    'KoC Red': 'King of Colosseum Red (PlayStation 2, 2002)',
    'WK2': 'Wrestle Kingdom 2 (PlayStation 2, 2007)',
}
GAME_PREFIX = {'VPW2': 'vpw2', 'KoC Red': 'kocred', 'WK2': 'wk2'}


def slug(name):
    s = name.lower()
    s = re.sub(r'[^a-z0-9]+', '_', s).strip('_')
    return re.sub(r'_+', '_', s)


def norm(name):
    n = name.lower()
    for p in ('minoru suzuki ', 'masakatsu funaki ', 'yoshiki takahashi '):
        n = n.replace(p, '')
    return ' '.join(re.sub(r'[^a-z0-9 ]', ' ', n).split())


def main():
    os.makedirs(os.path.join(HERE, 'v1'), exist_ok=True)
    report = []
    for key, w in WRESTLERS.items():
        v1path = os.path.join(HERE, f'{key}.json')
        v1 = json.load(open(v1path))
        shutil.copy2(v1path, os.path.join(HERE, 'v1', f'{key}.json'))

        # ---- M1 data -------------------------------------------------
        m1 = json.load(open(os.path.join(M1DIR, w['m1'])))
        assert m1['slot'] == w['slot'], (key, m1['slot'])
        m1_by_norm = defaultdict(list)
        for mv in m1['moves']:
            if mv.get('move_name'):
                m1_by_norm[norm(mv['move_name'])].append(mv)
        generic = [mv for mv in m1['moves']
                   if mv.get('move_name') in GENERIC_LABELS
                   or (mv.get('move_name') or '').isdigit()]

        # ---- collect moves -------------------------------------------
        entries = []  # full §4.1 entries (slot assigned later)
        seen_lib = set()

        def add_entry(display_name, game_short, category, origins, flags,
                      notes, m1_entries=None, wk2_situation=None):
            lib = f"{GAME_PREFIX[game_short]}_{slug(display_name)}"
            assert lib not in seen_lib, f'dup library_id {lib} in {key}'
            seen_lib.add(lib)
            if game_short == 'VPW2':
                rng, sit, strength, role = VPW2_MAP[category]
            elif game_short == 'KoC Red':
                rng, sit, strength, role = KOCRED_MAP[category]
            else:
                rng, sit, strength, role = WK2_MAP[wk2_situation]
            entry = {
                'library_id': lib,
                'display_name': display_name,
                'source': {
                    'game': game_short,
                    'game_full': GAME_FULL[game_short],
                    'move_name_original': display_name,
                    'move_id': None,
                    'category': category,
                    'menu_item': None,
                    'wrestler_source': f"{game_short} slot {w['slot']} ({w['name']})"
                        if game_short == 'VPW2' else
                        f"{game_short} roster ({w['name']})",
                    'source_file': None,
                    'origins': origins,
                },
                'naming': {'collision': False, 'aka': []},
                'mapping_2k26': {
                    'slot_range': list(rng) if rng else None,
                    'slot_situation': sit,
                    'slot_strength': strength,
                    'slot': None,  # assigned below
                    'bannon_slot': None,
                    'role': role,
                },
                'combat': None,
                'animation': None,
                'twok26_equivalent': {'move_id': None,
                                      'note': 'not yet matched to a 2K26 move'},
                'flags': sorted(set(flags)),
                'notes': notes,
            }
            if m1_entries:
                # prefer a linked entry; record all move_ids
                linked = [e for e in m1_entries if e.get('linked')]
                best = linked[0] if linked else m1_entries[0]
                entry['source']['move_id'] = best.get('move_id')
                entry['source']['menu_item'] = best.get('menu_item')
                entry['source']['source_file'] = (
                    f"moves-m1/build/assets/moves/vpw2/{w['m1']} "
                    f"(VPW2 slot {w['slot']}, moveset file {w['file_id']}); "
                    f"koc2-vpw2-moveside/side-by-side.json")
                entry['source']['vpw2_entries'] = len(m1_entries)
                entry['source']['vpw2_move_ids'] = [e.get('move_id')
                                                    for e in m1_entries]
                if best.get('move_name') != display_name:
                    entry['naming']['aka'].append(best['move_name'])
                entry['mapping_2k26']['bannon_slot'] = best.get('bannon_slot')
                entry['combat'] = {
                    'damage': best.get('damage'),
                    'spirit_gain': best.get('spirit_gain'),
                    'spirit_drain': best.get('spirit_drain'),
                    'attack_param': best.get('attack_param'),
                    'defense_param': best.get('defense_param'),
                    'head_damage': best.get('head_damage'),
                    'body_damage': best.get('body_damage'),
                    'arm_damage': best.get('arm_damage'),
                    'leg_damage': best.get('leg_damage'),
                    'speed_damage': best.get('speed_damage'),
                    'damage_index': best.get('damage_index'),
                    'source': 'VPW2 M1 decoded moveset',
                }
                if best.get('linked'):
                    entry['animation'] = {
                        'clip_ref': best.get('clip'),
                        'clip_file': best.get('clip_file'),
                        'anim_id': best.get('anim_id'),
                        'file_id': best.get('file_id'),
                        'clip_frames': best.get('clip_frames'),
                        'receiver_clip': best.get('recv'),
                        'receiver_anim_id': best.get('recv_anim_id'),
                        'receiver_file_id': best.get('recv_file_id'),
                        'timing': best.get('toki1'),
                    }
                else:
                    entry['animation'] = {
                        'clip_ref': None, 'clip_file': None, 'anim_id': None,
                        'file_id': None, 'clip_frames': None,
                        'receiver_clip': None, 'receiver_anim_id': None,
                        'receiver_file_id': None, 'timing': best.get('toki1'),
                        'note': 'M1 entry unlinked: no clip in the VPW2 anim map',
                    }
            elif game_short == 'VPW2':
                entry['source']['source_file'] = (
                    'koc2-vpw2-moveside/side-by-side.json '
                    f"(VPW2 slot {w['slot']})")
                entry['combat'] = {'note': 'no M1 combat data joined'}
                entry['animation'] = {'note': 'no M1 clip joined'}
            else:
                entry['source']['source_file'] = (
                    'KoC Red FAQ v5.0 (Jerrold Ng, Neoseeker)' if game_short == 'KoC Red'
                    else 'Wrestle Kingdom 2 character guide (American Balloon, SuperCheats)')
                entry['combat'] = {
                    'note': 'FAQ/guide-only source: no extracted combat data; '
                            'do not invent values (SPEC §4.1)'}
                entry['animation'] = {
                    'note': 'FAQ/guide-only source: no extracted clip data'}
                # derive a bannon_slot from the category
                entry['mapping_2k26']['bannon_slot'] = {
                    'Front Grapple': 'grapple_front_special',
                    'Standing Strike': 'stand_heavy_neutral',
                    'Grounded Submission': 'ground_sub_head_down',
                    'Front, Standing': 'grapple_front_special',
                    'Front, Standing (strike)': 'stand_heavy_neutral',
                    'Opponent Face-Down, Lying': 'ground_sub_head_down',
                }.get(wk2_situation or category)
            entries.append(entry)
            return entry

        # v1 moves: group by primary game (VPW2 wins for combat data)
        vpw2_names = set()
        for mv in v1['moves']:
            games = [s['game_short'] for s in mv['sources']]
            cats = [c for s in mv['sources'] for c in s.get('categories', [])]
            origins = [f"{s['game_short']}: {s['origin']}" for s in mv['sources']]
            notes = mv.get('notes', '')
            flags = mv.get('flags', [])
            if 'VPW2' in games:
                cat = [c for s in mv['sources'] if s['game_short'] == 'VPW2'
                       for c in s.get('categories', [])][0]
                m1e = m1_by_norm.get(norm(mv['name']))
                assert m1e, f"{key}: no M1 join for VPW2 move {mv['name']!r}"
                add_entry(mv['name'], 'VPW2', cat, origins, flags, notes,
                          m1_entries=m1e)
                vpw2_names.add(norm(mv['name']))
            elif 'KoC Red' in games:
                cat = cats[0]
                if mv['name'] in KOCRED_OVERRIDE:
                    cat = KOCRED_OVERRIDE[mv['name']]
                    notes = (notes + ' Category corrected in v2: v1 said '
                             '"Standing Strike" (FAQ position word); this is a '
                             'standing front chokehold, mapped as Front Grapple.').strip()
                add_entry(mv['name'], 'KoC Red', cat, origins, flags, notes)
            elif 'WK2' in games:
                # situation from the v1 notes/origin text
                sit = ('Opponent Face-Down, Lying' if 'Face-Down' in ' '.join(origins)
                       else ('Front, Standing (strike)'
                             if mv['name'] == 'Palm-strikes'
                             else 'Front, Standing'))
                add_entry(mv['name'], 'WK2', 'Finisher', origins, flags, notes,
                          wk2_situation=sit)
            else:
                raise AssertionError(f'{key}: unknown game in {mv["name"]}: {games}')

        # M1-only real taunts (not in side-by-side)
        for mv in m1['moves']:
            if mv.get('move_name') in M1_EXTRA_NAMES:
                if norm(mv['move_name']) in vpw2_names:
                    continue
                vpw2_names.add(norm(mv['move_name']))
                add_entry(mv['move_name'], 'VPW2', mv['category'],
                          [f"VPW2: M1 decoded moveset, menu item {mv['menu_item']}"],
                          [], 'VPW2 taunt from the M1 decoded moveset '
                             '(not in side-by-side.json named list).',
                          m1_entries=[mv])

        # ---- §3 collision check (within this file's scope) -----------
        by_name = defaultdict(set)
        for e in entries:
            by_name[norm(e['display_name'])].add(e['source']['game'])
        collisions = {n: g for n, g in by_name.items() if len(g) > 1}
        assert not collisions, f'{key}: cross-game name collisions: {collisions}'

        # ---- slot assignment (SPEC §2.2 ranges + §2.3 strength order) -
        used = set()
        unslotted = []
        # allocate narrowest ranges first so [0,2] claims its slots before [0,7]
        slottable = [e for e in entries
                     if e['mapping_2k26']['role'] in ('move', 'taunt')]
        slottable.sort(key=lambda e: (
            (e['mapping_2k26']['slot_range'][1]
             - e['mapping_2k26']['slot_range'][0]),
            # finishers/signatures claim their range first: a generic strike
            # overflowing is fine, a finisher overflowing is wrong
            0 if ('finisher' in e['flags'] or 'signature' in e['flags']) else 1,
            STRENGTH_ORDER[e['mapping_2k26']['slot_strength']],
            e['display_name']))
        for e in slottable:
            lo, hi = e['mapping_2k26']['slot_range']
            slot = next((s for s in range(lo, hi + 1) if s not in used), None)
            if slot is None:
                unslotted.append({'move_id': e['library_id'],
                                  'display_name': e['display_name'],
                                  'role': e['mapping_2k26']['role'],
                                  'reason': f"2K26 range {lo}-{hi} full at build; "
                                            f"library entry with Bannon slot "
                                            f"{e['mapping_2k26']['bannon_slot']}, "
                                            f"no 2K26 slot assigned"})
            else:
                used.add(slot)
                e['mapping_2k26']['slot'] = slot
        for e in entries:
            if e['mapping_2k26']['role'] == 'reversal':
                unslotted.append({'move_id': e['library_id'],
                                  'display_name': e['display_name'],
                                  'role': 'reversal',
                                  'reason': 'SPEC §2.2: reversal/counter categories '
                                            'take no 2K26 slot (library-only)'})
            elif e['mapping_2k26']['role'] == 'combo':
                unslotted.append({'move_id': e['library_id'],
                                  'display_name': e['display_name'],
                                  'role': 'combo',
                                  'reason': 'SPEC §2.2: combo strikes feed the '
                                            'combo-linker system, not 2K26 slots'})

        slots = [{'slot': e['mapping_2k26']['slot'],
                  'move_id': e['library_id'],
                  'source_category': e['source']['category'],
                  'bannon_slot': e['mapping_2k26']['bannon_slot']}
                 for e in entries if e['mapping_2k26']['slot'] is not None]
        slots.sort(key=lambda s: s['slot'])
        assert len({s['slot'] for s in slots}) == len(slots)
        clip_linked = sum(1 for e in entries
                          if e['mapping_2k26']['slot'] is not None
                          and e.get('animation')
                          and e['animation'].get('clip_ref'))
        assigned36 = [{'move_id': e['library_id'],
                       'display_name': e['display_name'],
                       'kind': ('finisher' if 'finisher' in e['flags']
                                else 'signature'),
                       'note': 'f2 vector index assigned at library build'}
                      for e in entries if 'finisher' in e['flags']
                      or 'signature' in e['flags']]
        combo_linkers = [{'move_id': e['library_id'],
                          'display_name': e['display_name'],
                          'source_category': e['source']['category'],
                          'note': 'VPW2 combo-chain strike; feeds Bannon combo '
                                  'chains (SPEC §2.2)'}
                         for e in entries
                         if e['mapping_2k26']['role'] == 'combo']

        counts = Counter(e['source']['game'] for e in entries)
        out = {
            'format': 'moveset-library-2k wrestler moveset entry '
                      '(SPEC.md §4.2) v2',
            'format_note': 'Move entries follow SPEC §4.1 (library_id, '
                           'display_name, source, naming, mapping_2k26, '
                           'combat, animation, twok26_equivalent). Display '
                           'names are bare per SPEC §3: no cross-game '
                           'collisions exist within this file\'s scope; the '
                           'library build re-checks globally and applies '
                           'source-game prefixes if a collision appears '
                           'against KoC2/2K26 names.',
            'wrestler': w['name'],
            'char_id_2k26': None,
            'promotion': 'Pancrase',
            'style': 'shoot',
            'profile': v1['profile'],
            'identity_note': v1['identity_note'],
            'koc2_status': v1['koc2_status'],
            'source_moveset': {
                'game': 'VPW2',
                'game_full': GAME_FULL['VPW2'],
                'slot': w['slot'],
                'style': 'shoot',
                'moves_total': m1['counts']['moves_total'],
                'moves_linked': m1['counts']['moves_linked'],
                'moves_unlinked': m1['counts']['moves_unlinked'],
                'moves_named_distinct': len(vpw2_names),
                'moveset_file_id': w['file_id'],
                'm1_file': f"moves-m1/build/assets/moves/vpw2/{w['m1']} "
                           f"(ROM fake name; slot {w['slot']} verified as "
                           f"{w['name']} by height + special-grapple fingerprint)",
                'vpw2_special_grapples': v1['sources_summary']['vpw2_special_grapples'],
                'other_sources': {
                    'koc_red_edits': v1['sources_summary'].get('koc_red_edits'),
                    'wk2': 'finishers from the WK2 character guide'
                           if counts.get('WK2') else None,
                },
                'counts': {
                    'total_distinct_moves': len(entries),
                    'from_vpw2': counts.get('VPW2', 0),
                    'from_koc_red_faq': counts.get('KoC Red', 0),
                    'from_wk2_guide': counts.get('WK2', 0),
                },
            },
            'moves': entries,
            'moveset_2k26_shape': {
                'slots_total': 358,
                'slots_assigned': len(slots),
                'slots_clip_linked': clip_linked,
                'slots': slots,
                'assigned_moves_36': assigned36,
                'combo_linkers': combo_linkers,
                'paybacks': [],
                'unslotted': unslotted,
                'slot_assignment_rule': 'SPEC §2.2 category ranges + §2.3 '
                    'strength order (weak < strong < special < finisher), '
                    'narrowest range first, alphabetical tiebreak. Working '
                    'ranges for SPEC §1.4 "~N" entries: downed strikes '
                    '[60,69], ground grapples [80,89], apron [132,141], '
                    'taunts [276,285] — provisional pending G2\'s official '
                    'slot map. Moves that overflow a range keep their Bannon '
                    'slot and are listed in unslotted with the reason.',
                'note': 'Reversals take no slot (SPEC §2.2). Combo strikes '
                        'go to combo_linkers. Finishers/signatures are also '
                        'listed in assigned_moves_36 (f2 vector).',
            },
            'vpw2_unnamed_slots': {
                'count_unset': len([m for m in m1['moves']
                                    if m.get('name_status') == 'unset']),
                'count_clip_linked_name_unknown': len(
                    [m for m in m1['moves']
                     if m.get('name_status', '').startswith('unnamed in the VPW2')]),
                'generic_label_entries': [
                    {'label': mv.get('move_name'),
                     'category': mv.get('category'),
                     'menu_item': mv.get('menu_item'),
                     'anim_id': mv.get('anim_id'),
                     'clip_frames': mv.get('clip_frames'),
                     'linked': mv.get('linked')}
                    for mv in generic],
                'note': 'These VPW2 moveset slots hold real animations but no '
                        'proper move name in the decoded data (numeric labels '
                        'are menu/clip numbers; generic labels are menu text). '
                        'Not library entries until named from clip inspection.',
            },
            'built_moves': [],
            'built_moves_note': v1['built_moves_note'],
            'sources': [
                'koc2-vpw2-moveside/side-by-side.json (VPW2 names + categories)',
                f"bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/{w['m1']} "
                '(VPW2 combat + animation data, W2 ROM-verified crack)',
                'KoC Red FAQ v5.0 (Jerrold Ng, Neoseeker) — specials + finishers',
                'Wrestle Kingdom 2 character guide (American Balloon, SuperCheats) — finishers',
                'moveset-library-2k/SPEC.md §2.2/§3/§4 (slot ranges, naming, entry format)',
                'pancrase-SOURCES.md (full citations for every appearance)',
            ],
        }
        with open(v1path, 'w') as f:
            json.dump(out, f, indent=1, ensure_ascii=False)
        report.append(
            f"{key}: total={len(entries)} (VPW2 {counts.get('VPW2',0)} / "
            f"KoC Red {counts.get('KoC Red',0)} / WK2 {counts.get('WK2',0)}), "
            f"slotted={len(slots)}, clip-linked slotted={clip_linked}, "
            f"unslotted={len(unslotted)} "
            f"({sum(1 for u in unslotted if u['role']=='reversal')} reversal, "
            f"{sum(1 for u in unslotted if u['role']=='combo')} combo, "
            f"{sum(1 for u in unslotted if u['role'] in ('move','taunt'))} overflow), "
            f"assigned36={len(assigned36)}, unnamed VPW2 slots="
            f"{out['vpw2_unnamed_slots']['count_unset']}+"
            f"{out['vpw2_unnamed_slots']['count_clip_linked_name_unknown']} "
            f"generic={len(generic)}")
    print('\n'.join(report))


if __name__ == '__main__':
    main()
