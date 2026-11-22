#!/usr/bin/env python3
"""Correction pass for the Toxin (Sting) moveset build.

V1 (build_toxin_moveset.py) shipped with pick-quality bugs found on review:
  - sorter pooled categories and ignored pick order: heavy strike became
    "Leg Push Takedown Counter", a submission hold became "Punch 01", a limb
    hold became "Kick Reversal", corner heavy became "Grapple Reverse/Switch".
  - "(Unused?)" moves were pickable (Small Package (Unused?) as a pin).
  - alias keys were not normalized, so most aliases never fired (e.g. '02'
    vs '2', '/' and '&' in keys) - 2K26 equivalents were under-matched.
  - taunts all collapsed onto one Taunt 076 entry; whip slots duplicated.
This pass regenerates the same four output files with explicit per-slot
picks (by Revenge slot index - reviewable, deterministic), normalized
aliases split into spelling vs family tiers, and unused-name exclusion.
Same sources, same shapes, same ordering rules as v1. See SOURCES.md.
"""
import json, re, unicodedata
from pathlib import Path
from collections import defaultdict

OUT = Path('/home/hatch/workspace/bannon-toxin-perfected/moveset')
LIB26 = Path('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json')
SLOTMAP = Path('/home/hatch/workspace/bannon-2k26-movesets/out/library/slot-map.json')

SLOTS_109 = ['stand_light_neutral', 'stand_light_up', 'stand_light_down',
 'stand_light_left', 'stand_light_right', 'stand_heavy_neutral', 'stand_heavy_up',
 'stand_heavy_down', 'stand_heavy_left', 'stand_heavy_right', 'run_strike',
 'run_grapple', 'grapple_front_light', 'grapple_front_heavy', 'grapple_back_light',
 'grapple_back_heavy', 'rear_strike', 'carry_powerbomb', 'carry_cradle',
 'carry_firemans', 'carry_shoulder', 'carry_throw', 'carry_slam', 'foot_catch',
 'leverage_pin_1', 'leverage_pin_2', 'leverage_pin_3', 'ground_up_strike',
 'ground_up_grapple_light', 'ground_up_grapple_heavy', 'ground_up_deadlift',
 'ground_up_submission', 'ground_down_strike', 'ground_down_grapple_light',
 'ground_down_grapple_heavy', 'ground_down_deadlift', 'ground_down_submission',
 'ground_seated_strike', 'ground_seated_grapple', 'corner_grapple_light',
 'corner_grapple_heavy', 'corner_strike', 'corner_running', 'corner_choke',
 'corner_avalanche_front', 'corner_avalanche_rear', 'corner_tree_of_woe',
 'rope_lean_strike', 'rope_lean_grapple', 'rope_rebound_strike',
 'rope_rebound_grapple', 'rope_slingshot', 'whip_normal', 'whip_strong',
 'whip_corner', 'whip_rebound_attack', 'apron_strike_in', 'apron_grapple_in',
 'apron_strike_out', 'apron_suplex_out', 'apron_drag', 'sig_1', 'sig_2', 'sig_3',
 'sig_4', 'sig_5', 'fin_1', 'fin_2', 'fin_3', 'fin_4', 'fin_5', 'super_finisher',
 'dive_top_standing', 'dive_top_grounded', 'dive_middle_rope', 'dive_outside',
 'dive_barricade', 'spring_standing', 'spring_running', 'spring_corner',
 'spring_outside', 'hold_stand_sub_1', 'hold_stand_sub_2', 'hold_ground_sub_1',
 'hold_ground_sub_2', 'hold_working_1', 'hold_working_2', 'hold_limb_arm',
 'hold_limb_leg', 'match_ladder', 'match_cage', 'match_table', 'match_weapons',
 'match_rumble', 'other_run_strike', 'other_run_grapple', 'other_comeback',
 'other_show_1', 'other_show_2', 'other_dirty_1', 'other_dirty_2',
 'other_drag_attack', 'pre_taunt', 'pre_attack', 'pre_pose', 'taunt_crowd',
 'taunt_opponent', 'taunt_wakeup', 'taunt_favorite']
assert len(SLOTS_109) == 109

CAT2SLOT = {
 'stand_light_neutral': ['(standing) Strikes???', 'Strong Striking'],
 'stand_heavy_neutral': ['Strong Striking', 'Counter Kick'],
 'run_strike': ['Running Attack (opp Standing)', 'Running Attack'],
 'grapple_front_light': ['Front Weak Grapple A', 'Weak Grapple (b)',
                         'Front Weak Grapple B'],
 'grapple_front_heavy': ['Front Strong Grapple'],
 'grapple_back_light': ['Back Weak Grapple'],
 'grapple_back_heavy': ['Back Strong Grapple'],
 'rear_strike': ['Back Grapple Counter Weak'],
 'leverage_pin_1': ['Back Weak Grapple'],
 'leverage_pin_2': ['Front Strong Grapple Grapple'],
 'ground_up_strike': ['Standing Ground Attack'],
 'ground_up_grapple_light': ['Ground Head Grapple (facing Up)'],
 'ground_up_submission': ['Special Ground Leg Grapple (facing Up)'],
 'ground_down_strike': ['Sitting Ground Attack', '(kick, Stomp?)'],
 'ground_down_grapple_light': ['Lower Body Facing Down Ground Grapple',
                               'Ground Leg Grapple (facing Down)'],
 'ground_down_grapple_heavy': ['Ground Head Grapple (facing Down)'],
 'ground_down_submission': ['Ground Leg Grapple (facing Down)'],
 'ground_seated_strike': ['Sitting Ground Attack'],
 'corner_grapple_light': ['Front Turnbuckle Grapple Weak',
                          'Front Weak Turnbuckle Grapple'],
 'corner_grapple_heavy': ['Front Strong Turnbuckle Grapple'],
 'corner_strike': ['Front Turnbuckle Grapple Weak',
                   'Front Weak Turnbuckle Grapple'],
 'corner_running': ['Running Attack (opp In Corner)'],
 'corner_tree_of_woe': ['Running Tree Of Woe Attack'],
 'whip_normal': ['Irish Whip Grapple'],
 'whip_strong': ['Irish Whip Grapple'],
 'whip_corner': ['Irish Whip Grapple'],
 'whip_rebound_attack': ['Irish Whip Grapple'],
 'apron_strike_in': ['(apron) Apron Attack To Inside'],
 'apron_grapple_in': ['(apron) Strong Grapple From Apron'],
 'apron_strike_out': ['(apron) Apron Attack To Outside'],
 'apron_suplex_out': ['Grapple From Apron'],
 'dive_top_standing': ['Flying Attack Standing Opponent'],
 'dive_top_grounded': ['Flying Attack Strong Laying Opponent',
                       'Flying Attack To Laying Opponent'],
 'dive_middle_rope': ['Running Diving Attack'],
 'dive_outside': ['Flying Attack To Outside'],
 'hold_ground_sub_1': ['Special Ground Leg Grapple (facing Up)'],
 'hold_ground_sub_2': ['Ground Head Grapple (facing Down)'],
 'hold_limb_leg': ['Ground Leg Grapple (facing Down)'],
 'other_run_strike': ['Running Attack (opp Standing)'],
 'pre_taunt': ['Waiting Stance'],
 'pre_pose': ['Waiting Stance'],
 'taunt_crowd': ['Waiting Stance'],
 'taunt_opponent': ['Waiting Stance'],
 'taunt_wakeup': ['Waiting Stance'],
 'taunt_favorite': ['Waiting Stance'],
}

EMPTY_REASONS = {
 'stand_light_up': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_light_down': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_light_left': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_light_right': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_heavy_up': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_heavy_down': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_heavy_left': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'stand_heavy_right': 'Revenge has no directional strike variants (AKI strikes are single entries)',
 'run_grapple': 'no running grapple in Revenge data (Running Attack entries are strikes)',
 'carry_powerbomb': 'AKI Revenge has no carry-position moves',
 'carry_cradle': 'AKI Revenge has no carry-position moves',
 'carry_firemans': 'AKI Revenge has no carry-position moves (Fireman Carry is filed as a front grapple)',
 'carry_shoulder': 'AKI Revenge has no carry-position moves',
 'carry_throw': 'AKI Revenge has no carry-position moves',
 'carry_slam': 'AKI Revenge has no carry-position moves',
 'foot_catch': 'no foot-catch move in Revenge data',
 'leverage_pin_3': 'Back Special Grapple entries (Spinning Hurracanrana Pin) are receiver (P2) anims only - no attacker entry in the decode',
 'ground_up_grapple_heavy': 'no distinct ground-up heavy grapple in Revenge data (only Sleeper Hold phases)',
 'ground_up_deadlift': 'no deadlift move in Revenge data',
 'ground_down_deadlift': 'no deadlift move in Revenge data',
 'ground_seated_grapple': 'Ground Head Grapple (sitting Up) entries (Sleeper Hold phases) are receiver (P2) anims only',
 'corner_choke': 'no corner choke in Revenge data',
 'corner_avalanche_front': 'no avalanche in Revenge data (Front Special Turnbuckle entries are Dragonsteiner reversal anims)',
 'corner_avalanche_rear': 'no avalanche in Revenge data (Front Special Turnbuckle entries are Dragonsteiner reversal anims)',
 'rope_lean_strike': 'no rope-lean data in Revenge',
 'rope_lean_grapple': 'no rope-lean data in Revenge',
 'rope_rebound_strike': 'no rope-rebound data in Revenge',
 'rope_rebound_grapple': 'no rope-rebound data in Revenge',
 'rope_slingshot': 'no slingshot data in Revenge',
 'apron_drag': 'drag-out entries are unnamed (labels P1/P2 only) - not usable as named moves',
 'fin_2': 'Scorpion Death Drop is NOT in the Revenge decode by any name (no reverse/inverted DDT; DDT 01/02 are front strong grapples) - filled by the 2K26-library equivalent instead',
 'fin_3': 'no third finisher in Revenge data',
 'fin_4': 'no fourth finisher in Revenge data',
 'fin_5': 'no fifth finisher in Revenge data',
 'super_finisher': 'no super finisher in Revenge data',
 'dive_barricade': 'no barricade dive in Revenge data (AKI N64 has no barricade spots)',
 'spring_standing': 'no springboard in Revenge data (AKI N64 has no springboards)',
 'spring_running': 'no springboard in Revenge data (AKI N64 has no springboards)',
 'spring_corner': 'no springboard in Revenge data (AKI N64 has no springboards)',
 'spring_outside': 'no springboard in Revenge data (AKI N64 has no springboards)',
 'hold_stand_sub_2': 'no second standing submission in Revenge data',
 'hold_working_1': 'no distinct working hold in Revenge data',
 'hold_working_2': 'no distinct working hold in Revenge data',
 'match_ladder': 'match-type slots have no Revenge data',
 'match_cage': 'match-type slots have no Revenge data',
 'match_table': 'match-type slots have no Revenge data',
 'match_weapons': 'match-type slots have no Revenge data',
 'match_rumble': 'match-type slots have no Revenge data',
 'other_run_grapple': 'no running grapple in Revenge data',
 'other_comeback': 'no comeback sequence in Revenge data',
 'other_show_1': 'no show-off move in Revenge data (taunts cover this)',
 'other_show_2': 'no show-off move in Revenge data (taunts cover this)',
 'other_dirty_1': 'no dirty move in Revenge data',
 'other_dirty_2': 'no dirty move in Revenge data',
 'other_drag_attack': 'drag-out entries are unnamed (labels P1/P2 only)',
 'pre_attack': 'no pre-attack data in Revenge',
}

OVERRIDES = {
 'fin_1': ('Scorpion Deathlock', 367, 'finisher',
           'Revenge names the anim Sharpshooter (Sting special ground leg grapple); '
           'the Scorpion Deathlock IS a sharpshooter, and VPW2 (same AKI engine family) '
           'names this exact move "Scorpion Deathlock" (anim 3742, fid 2EF4, clip VPW2_ANIM_2EF4).'),
 'sig_1': ('Stinger Splash', 322, 'signature',
           'Revenge anim is Jumping Body Splash, category Running Attack (opp In Corner) - '
           'the corner splash position; Sting\'s signature corner splash is the Stinger Splash. '
           'Same anim as corner_running (2K reuses the move in both slots).'),
 'sig_2': ('DDT 02', 171, 'signature',
           'Second Revenge entry of DDT 02 (slot 66 fills grapple_front_heavy).'),
 'sig_3': ('Sidewalk Slam /Submission', 116, 'signature',
           'Sting\'s Front Special Grapple in Revenge.'),
 'sig_4': ('2nd  Rope Counter Head Chop & Tornado DDT', 192, 'signature',
           'Second Revenge entry (slot 182 fills corner_grapple_heavy; same anim 1970).'),
 'sig_5': ('Frog Splash', 399, 'signature',
           'Strong Flying Attack To Laying Opponent (slot 398 is the P2 receiver entry).'),
}

# Explicit per-slot picks (109 slot -> Revenge slot index). Verified by hand
# against the decode; these override the general picker.
PICK_BY_SLOT = {
 'stand_heavy_neutral': (308, 'Standing Clothesline 01 - clean base entry (Counter Kick); v1 picked a counter anim.'),
 'grapple_front_heavy': (66, 'DDT 02 - Sting\'s DDT as his heavy front grapple (slot 171 is the sig_2 entry, distinct anim).'),
 'leverage_pin_2': (499, 'Hurracanrana Pin (Repeat) - v1 picked Small Package (Unused?), an unused move.'),
 'dive_top_grounded': (397, 'Body Splash - v1 picked Rolling Hangover.'),
 'dive_middle_rope': (415, 'Diving Body Press - v1 picked Baseball Slide (a slide, not a dive).'),
 'corner_grapple_heavy': (182, 'Tornado DDT - same anim 1970 as sig_4 (slot 192); 2K reuses the move in both slots. v1 picked Grapple Reverse/Switch.'),
 'hold_stand_sub_1': (563, 'Armbar (Repeat) - v1 picked Punch 01 (a strike, not a hold).'),
 'hold_limb_arm': (443, 'Reverse Armbar (Repeat) - v1 picked Kick Reversal.'),
 'whip_normal': (140, 'Monkey Toss - v1 duplicated Monkey Toss across whip_normal/whip_strong.'),
 'whip_strong': (147, 'Samoan Drop 01.'),
 'whip_corner': (154, 'Body Press Slam - v1 duplicated Samoan Drop 01 across whip_corner/whip_rebound_attack.'),
 'whip_rebound_attack': (274, 'Double face crusher.'),
 'pre_taunt': (357, 'Taunt 001 - v1 collapsed every taunt slot onto Taunt 076.'),
 'pre_pose': (354, 'DX 02 stance/pose.'),
 'taunt_crowd': (143, 'Taunt 076.'),
 'taunt_opponent': (351, 'Taunt 002.'),
 'taunt_wakeup': (350, 'Taunt 009.'),
 'taunt_favorite': (352, 'Taunt 170.'),
 'corner_running': (322, 'Same anim as sig_1 (Stinger Splash) - 2K reuses the move in both slots.'),
}

LIB26_OVERRIDES = {
 'fin_1': ('Scorpion Deathlock', '2k26_sharpshooter_1', 'finisher',
           '2K26-library equivalent: Sharpshooter 1 (move_id 58223) sits in the '
           'finisher block (2K26 slot 40) for 12 wrestlers. The Scorpion Deathlock '
           'is a sharpshooter. Exact 2K25 move-ID match unverified (no 2K25 decode in hand).'),
 'fin_2': ('Scorpion Death Drop', '2k26_inverted_ddt_1', 'finisher',
           '2K26-library equivalent by move family: the Scorpion Death Drop IS an '
           'inverted DDT; 2K26 has no move named "Scorpion Death Drop". Inverted DDT 1 '
           '(move_id 51108) is the most-assigned inverted DDT (54 wrestlers). '
           'Exact 2K25 move-ID match unverified (no 2K25 decode in hand).'),
 'sig_1': ('Stinger Splash', '2k26_jumping_body_splash_1', 'signature',
           '2K26-library equivalent: Jumping Body Splash 1 (move_id 42854) sits in the '
           'corner/running-corner range (2K26 slots 100-102) - same name and same '
           'situation as the Revenge move. Corner Splash (move_id 42248) is the alternate.'),
 'taunt_crowd': ('King of Sting 5', '2k26_king_of_sting_5', None,
                 'Sting-named taunt in the 2K26 library (2K26 slot 243, 31 wrestlers).'),
 'taunt_opponent': ('King of Sting 4', '2k26_king_of_sting_4', None,
                    'Sting-named taunt in the 2K26 library (2K26 slot 245, 31 wrestlers).'),
 'taunt_wakeup': ('King of Sting 1', '2k26_king_of_sting_1', None,
                  'Sting-named taunt in the 2K26 library (in the move database, assigned to 0 wrestlers).'),
 'taunt_favorite': ('King of Sting 2', '2k26_king_of_sting_2', None,
                    'Sting-named taunt in the 2K26 library (in the move database, assigned to 0 wrestlers).'),
}

# Spelling-only aliases: same move, different spelling/plural/apostrophe/number.
ALIASES_SPELLING = {
 'fireman carry': 'firemans carry',
 'shoulder thrusts': 'shoulder thrust',
 'hurracanrana pin': 'hurricanrana pin',
 'hurracanrana': 'hurricanrana',
 'spinning hurracanrana pin': 'spinning hurricanrana pin',
 'belly to back flip suplex': 'belly to back suplex',
 'canadian back breaker': 'canadian backbreaker',
}
# Family aliases: same move under a different name (2K name vs AKI name), or
# AKI's verbose name containing the 2K move name. Tier 'family', always noted.
ALIASES_FAMILY = {
 'single crab': ('half crab', 'a single-leg crab IS a half crab (Boston crab uses both legs)'),
 'monkey toss': ('monkey flip', 'same move - 2K calls it Monkey Flip'),
 'sidewalk slam submission': ('sidewalk slam', 'AKI name is Sidewalk Slam + submission; 2K equivalent is the slam (no /Submission variant in 2K26)'),
 '2nd rope counter head chop tornado ddt': ('tornado ddt', 'AKI verbose name contains the move: Tornado DDT'),
 'clothesline r 2': ('running clothesline', 'AKI "Clothesline R" = running clothesline'),
 'corner sling body splash': ('corner slingshot splash', 'same move - 2K name'),
 'military press': ('military press slam', 'same move - 2K name'),
 'sumo palm strike 2': ('sumo palm strike', 'same move'),
 'yakuza kick 1': ('yakuza kick', 'same move'),
 'front kick 1': ('front kick', 'no plain Front Kick in 2K26 - Left/Right Front Kick only; kept as alias, will not match'),
 'front kick 5': ('front kick', 'no plain Front Kick in 2K26 - Left/Right Front Kick only; kept as alias, will not match'),
 'punch 1': ('punch', 'same move'),
 'elbow drop 1': ('elbow drop', 'same move'),
 'standing clothesline 1': ('standing clothesline', 'no Standing Clothesline in 2K26; kept as alias, will not match'),
 'samoan drop 1': ('samoan drop', 'same move'),
 'high spinning wheel kick': ('spinning wheel kick', 'same move'),
 'pump handle suplex pin': ('pump handle suplex', 'no Pump Handle Suplex in 2K26 at all; kept as alias, will not match'),
 'body press slam': ('body press slam', 'same move'),
 'body press drop': ('body press drop', 'same move'),
 'manhattan drop': ('manhattan drop', 'same move'),
 'fallaway slam': ('fallaway slam', 'same move'),
 'headlock takedown': ('headlock takedown', 'same move'),
 'jawbreaker': ('jawbreaker', 'same move'),
 'school boy': ('school boy', 'same move'),
 'sleeper hold': ('sleeper hold', 'same move'),
 'camel clutch': ('camel clutch', 'same move'),
 'middle kick': ('middle kick', 'same move'),
 'jumping punch': ('jumping punch', 'same move'),
 'body punch': ('body punch', 'same move'),
 'strong kick': ('strong kick', 'same move'),
 'arm breaker': ('arm breaker', 'no plain Arm Breaker in 2K26 (Arm Wrench/Arm Breaker combos only); kept as alias, will not match'),
 'sunset flip over ropes': ('sunset flip', 'same move'),
 'suplex to outside': ('suplex to outside', 'no Suplex to Outside in 2K26; kept as alias, will not match'),
 'missile dropkick': ('missile dropkick', 'same move'),
 'flying clothesline': ('flying clothesline', 'no Flying Clothesline in 2K26; kept as alias, will not match'),
 'body splash': ('body splash', 'same move'),
 'knee drop': ('knee drop', 'same move'),
 'rolling hangover': ('rolling hangover', 'same move'),
 'frog splash': ('frog splash', 'same move'),
 'diving body press': ('diving body press', 'same move'),
 'baseball slide': ('baseball slide', 'same move'),
 'vaulting body press': ('vaulting body press', 'same move'),
 'armbar': ('armbar', 'same move'),
 'reverse armbar': ('reverse armbar', 'same move'),
 'high flipping dropkick': ('flipping dropkick', 'same move'),
 'sliding attack': ('sliding attack', 'same move'),
 'dropping elbow': ('diving elbow drop', 'same move'),
 'running flip': ('running flip', 'same move'),
 'super back drop': ('super backdrop', 'same move'),
 'counter elbow strike': ('counter elbow strike', 'no Counter Elbow Strike in 2K26; kept as alias, will not match'),
 'double face crusher': ('double facebuster', 'same move - 2K name'),
}

PHASE_SUFFIX = re.compile(r'\s*\((Reversal|Repeat|Release|Win|Break Up|Breakup)[^)]*\)\s*$', re.I)

def base_name(name):
    return PHASE_SUFFIX.sub('', name).strip()

def is_phase(name):
    return bool(PHASE_SUFFIX.search(name))

def norm(name):
    n = unicodedata.normalize('NFKD', name or '')
    n = ''.join(c for c in n if not unicodedata.combining(c))
    n = n.lower().strip()
    n = re.sub(r'[’\'`]', '', n)
    n = re.sub(r'[^a-z0-9 ]+', ' ', n)
    n = re.sub(r'\s+', ' ', n).strip()
    n = re.sub(r'\b0+(\d+)\b', r'\1', n)
    return n

def main():
    raw = json.loads((OUT / 'revenge_sting_raw.json').read_text())
    assert raw['wrestler'] == 'Sting' and raw['moveset_file_id'] == '0x1f9'
    moves = raw['moves']
    by_slot = {m['slot']: m for m in moves}

    def usable(m):
        if m['role'] not in ('P1', None):
            return False
        n = (m['name'] or '').strip()
        if not n or n in ('P1', 'P2') or n.startswith('@B'):
            return False
        if 'unused' in n.lower():
            return False
        return True
    att = [m for m in moves if usable(m)]

    p2 = [m for m in moves if m['role'] == 'P2']
    p2_by_anim = {m['anim_id']: m for m in p2}
    p2_by_name = defaultdict(list)
    for m in p2:
        p2_by_name[base_name(m['name'])].append(m)

    def recv_for(m):
        r = p2_by_anim.get(m['anim_id'] + 1)
        if r:
            return r
        cands = [x for x in p2_by_name.get(base_name(m['name']), [])
                 if abs(x['slot'] - m['slot']) <= 3]
        return cands[0] if cands else None

    used_anims = set()
    revenge_pick = {}
    revenge_note = {}

    def claim(slot109, m, note=None):
        revenge_pick[slot109] = m
        if note:
            revenge_note[slot109] = note
        used_anims.add(m['anim_id'])

    # 1. Finisher/signature overrides.
    for slot109, (disp, rslot, kind, note) in OVERRIDES.items():
        m = by_slot[rslot]
        assert usable(m), (slot109, rslot, m['name'])
        claim(slot109, m, note)
    # 2. Explicit per-slot picks.
    for slot109, (rslot, note) in PICK_BY_SLOT.items():
        m = by_slot[rslot]
        assert usable(m), (slot109, rslot, m['name'])
        # corner_grapple_heavy reuses sig_4's anim (same move, two slots).
        claim(slot109, m, note)
    # 3. General picker for the rest.
    def pick(slot109):
        cats = CAT2SLOT.get(slot109, [])
        cands = [m for m in att
                 if m['anim_id'] not in used_anims
                 and any(c in m['categories'] for c in cats)]
        if not cands:
            return None
        def key(m):
            n = m['name'].lower()
            return (1 if is_phase(m['name']) else 0,
                    1 if ('reversal' in n or 'reverse' in n or 'switch' in n
                          or 'counter' in n) else 0,
                    m['slot'])
        cands.sort(key=key)
        return cands[0]
    for slot109 in SLOTS_109:
        if slot109 in revenge_pick or slot109 in EMPTY_REASONS:
            continue
        m = pick(slot109)
        if m:
            claim(slot109, m)

    # --- 2K26 library name matching (aliases normalized at load) ---
    lib = json.loads(LIB26.read_text())['moves']
    by_norm = defaultdict(list)
    by_base = defaultdict(list)
    for rec in lib:
        dn = (rec.get('display_name') or '').strip()
        if dn:
            by_norm[norm(dn)].append(rec)
            by_base[re.sub(r'\s+\d+$', '', norm(dn))].append(rec)
    spell = {norm(k): norm(v) for k, v in ALIASES_SPELLING.items()}
    fam = {norm(k): (norm(v[0]), v[1]) for k, v in ALIASES_FAMILY.items()}

    def best(recs):
        return sorted(recs, key=lambda r: (-(r.get('mapping_2k26') or {}).get('assigned_wrestlers', 0),
                                          r['source']['move_id']))[0]

    def match_2k26(rev_name):
        b = norm(base_name(rev_name))
        if b in by_norm:
            return best(by_norm[b]), 'exact', ''
        if b in spell and spell[b] in by_norm:
            return best(by_norm[spell[b]]), 'exact', ''
        if b in fam:
            fk, why = fam[b]
            if fk == b:
                # identity alias (name unchanged) - fall through to the
                # numbered-variant rule below so the tier stays honest
                pass
            elif fk in by_norm:
                return best(by_norm[fk]), 'family', why
            else:
                fkb = re.sub(r'\s+\d+$', '', fk)
                if fkb in by_base:
                    return best(by_base[fkb]), 'family', why
        kb = re.sub(r'\s+\d+$', '', b)
        if kb in by_base:
            return best(by_base[kb]), 'numbered-variant', (
                'Revenge name %r has no exact 2K26 name; matched the base '
                'name %r (most-assigned variant).' % (rev_name, kb))
        if b in spell:
            skb = re.sub(r'\s+\d+$', '', spell[b])
            if skb in by_base:
                return best(by_base[skb]), 'numbered-variant', ''
        return None, None, None

    lib26_by_id = {r['library_id']: r for r in lib}
    lib26_pick = {}
    for slot109, m in revenge_pick.items():
        if slot109 in LIB26_OVERRIDES:
            continue
        rec, tier, note = match_2k26(m['name'])
        if rec:
            lib26_pick[slot109] = (rec, tier, note)
    for slot109, (disp, lid, kind, note) in LIB26_OVERRIDES.items():
        lib26_pick[slot109] = (lib26_by_id[lid], 'override', note)

    # --- Emit moveset_sources.json fragment ---
    def rev_move_entry(slot109, m, disp=None, kind=None):
        r = recv_for(m)
        src = {
            'game': 'WCW/nWo Revenge (N64, 1998)',
            'file': 'revenge-movesets-params.json file_id 0x1f9 "[Moveset] Sting"',
            'decode': 'per-wrestler-all.json revenge/Sting (plain-u16)',
            'revenge_slot': m['slot'],
            'anim_id': m['anim_id'],
            'anim_file_id': m['anim_file_id'],
            'frames': m['frames'],
            'bone_sha256': m['bone_sha256'],
            'name_source': m['name_source'],
            'categories': m['categories'],
        }
        if r:
            src['recv_anim_id'] = r['anim_id']
            src['recv_anim_file_id'] = r['anim_file_id']
            src['recv_name'] = r['name']
        if slot109 in revenge_note:
            src['note'] = revenge_note[slot109]
        entry = {
            'slot': slot109,
            'move': disp or m['name'],
            'library_move': m['name'],
            'clip': None,
            'clip_status': ('no Revenge clip extracted yet - per-wrestler decode '
                            'marks every Sting anim clip_status gap; the preview-clips '
                            'lane owns AKI Gen-1 clips'),
            'source': src,
        }
        if kind:
            entry['kind'] = kind
        return entry

    def lib26_move_entry(slot109, rec, tier, note, disp=None, kind=None):
        mp = rec.get('mapping_2k26') or {}
        src = {
            'game': 'WWE 2K26 v1.06 (FitGirl)',
            'file': 'bakedfile02/MoveData/CAMMoveData.jsfb',
            'move_id': rec['source']['move_id'],
            'library_id': rec['library_id'],
            'record_index': rec['source']['record_index'],
            'assigned_wrestlers_2k26': mp.get('assigned_wrestlers'),
            'slot_range_2k26': mp.get('slot_range'),
            'match_tier': tier,
            'equivalent_of': (revenge_pick[slot109]['name']
                              if slot109 in revenge_pick else None),
        }
        if note:
            src['note'] = note
        entry = {
            'slot': slot109,
            'move': disp or (rec['display_name'] or '').strip(),
            'library_move': rec['library_id'],
            'clip': None,
            'clip_status': ('no 2K26 clip wired yet - 0 playable 2K26 move clips '
                            'in the engine; AnimIT 166<->175 mapping owed (Toxin lane)'),
            'source': src,
        }
        if kind:
            entry['kind'] = kind
        return entry

    rev_moves = []
    for slot109 in SLOTS_109:
        if slot109 not in revenge_pick:
            continue
        m = revenge_pick[slot109]
        disp, kind = None, None
        if slot109 in OVERRIDES:
            disp, _rs, kind, _n = OVERRIDES[slot109]
        rev_moves.append(rev_move_entry(slot109, m, disp, kind))

    lib26_moves = []
    for slot109 in SLOTS_109:
        if slot109 not in lib26_pick:
            continue
        rec, tier, note = lib26_pick[slot109]
        disp, kind = None, None
        if slot109 in LIB26_OVERRIDES:
            disp, _lid, kind, _n = LIB26_OVERRIDES[slot109]
        elif slot109 in OVERRIDES:
            disp = OVERRIDES[slot109][0]
            kind = OVERRIDES[slot109][2]
        lib26_moves.append(lib26_move_entry(slot109, rec, tier, note, disp, kind))

    fragment = {
        '_note': ('FRAGMENT for assets/moves/moveset_sources.json - merge the '
                  'wrestlers.toxin entry in; do not replace the file. Toxin = Sting '
                  '(Steve Borden). Sting is NOT in WWE 2K26 stock (verified NOT-STOCK, '
                  'char_ids []), so there is no native 2K26 moveset: the default is his '
                  'real WCW/nWo Revenge moveset, and 2k26_library holds 2K26 pooled-library '
                  'equivalents (name-matched, match_tier on every move) as the switchable '
                  'alternative. Ordering per PR #278 contract (moveset_priority.json): '
                  'revenge first, 2k26 second, procedural last (none assigned). '
                  'Moves with clip: null carry the reason in clip_status - never silently dropped.'),
        'version': 1,
        'generated': '2026-11-21',
        'generator': 'bannon-toxin-perfected/moveset/fix_picks.py (correction pass over build_toxin_moveset.py v1)',
        'wrestlers': {
            'toxin': {
                'name': 'Toxin',
                'real': 'Sting (Steve Borden)',
                'movesets': {
                    'revenge': {
                        'source_game': 'WCW/nWo Revenge (N64, 1998)',
                        'source_ref': ('revenge-movesets-params.json file_id 0x1f9 '
                                       '"[Moveset] Sting" (1526 bytes, 486 nonzero u16 move IDs), '
                                       'decoded in per-wrestler-all.json revenge/Sting'),
                        'moves': rev_moves,
                    },
                    '2k26_library': {
                        'source_game': 'WWE 2K26 v1.06 (FitGirl) - pooled-library equivalents (NOT a native moveset)',
                        'source_ref': ('bakedfile02/MoveData/CAMMoveData.jsfb via '
                                       'bannon-2k26-movesets/out/library/2k26-moves.json '
                                       '(14,999 records); equivalents name-matched from the '
                                       'Revenge set - see match_tier per move'),
                        'moves': lib26_moves,
                    },
                },
            },
        },
    }
    (OUT / 'moveset_sources.json').write_text(json.dumps(fragment, indent=1) + '\n')

    cov = {'_note': ('Per-109-slot coverage for Toxin. revenge = default source '
                     '(real Revenge moveset); 2k26_library = switchable alternative '
                     '(name-matched equivalents). Empty slots carry the reason.'),
           'generated': '2026-11-21',
           'slots_total_109': 109,
           'revenge_filled': len(revenge_pick),
           'lib26_filled': len(lib26_pick),
           'both_filled': len(set(revenge_pick) & set(lib26_pick)),
           'either_filled': len(set(revenge_pick) | set(lib26_pick)),
           'slots': {}}
    for slot109 in SLOTS_109:
        e = {}
        if slot109 in revenge_pick:
            m = revenge_pick[slot109]
            e['revenge'] = {'move': m['name'],
                            'display': OVERRIDES[slot109][0] if slot109 in OVERRIDES else m['name'],
                            'anim_id': m['anim_id'],
                            'anim_file_id': m['anim_file_id'],
                            'revenge_slot': m['slot']}
        else:
            e['revenge'] = None
            e['revenge_empty_reason'] = EMPTY_REASONS.get(
                slot109, 'no Revenge move maps to this slot')
        if slot109 in lib26_pick:
            rec, tier, note = lib26_pick[slot109]
            e['lib26'] = {'move': (rec['display_name'] or '').strip(),
                          'display': (LIB26_OVERRIDES[slot109][0] if slot109 in LIB26_OVERRIDES
                                      else OVERRIDES[slot109][0] if slot109 in OVERRIDES
                                      else (rec['display_name'] or '').strip()),
                          'library_id': rec['library_id'],
                          'move_id': rec['source']['move_id'],
                          'match_tier': tier}
            if note:
                e['lib26']['note'] = note
        else:
            e['lib26'] = None
            if slot109 in revenge_pick:
                e['lib26_empty_reason'] = ('no 2K26-library name match for Revenge move %r'
                                           % revenge_pick[slot109]['name'])
            else:
                e['lib26_empty_reason'] = 'no Revenge move to match from (slot empty in default source)'
        cov['slots'][slot109] = e
    (OUT / 'moveset_109_coverage.json').write_text(json.dumps(cov, indent=1) + '\n')

    smap = json.loads(SLOTMAP.read_text())
    slot_info = {}
    for r in smap['ranges']:
        for i in range(r['slots'][0], r['slots'][1] + 1):
            slot_info[i] = {'situation': r['situation'],
                            'bannon_slots': r.get('bannon_slots') or []}
    bannon_to_2k26 = defaultdict(list)
    for i in range(358):
        for b in slot_info.get(i, {}).get('bannon_slots', []):
            bannon_to_2k26[b].append(i)
    used_2k26 = set()
    assigned = []
    pinned_bannon = {}
    for slot109 in SLOTS_109:
        if slot109 not in lib26_pick:
            continue
        rec, tier, note = lib26_pick[slot109]
        cands = [i for i in bannon_to_2k26.get(slot109, []) if i not in used_2k26]
        if not cands:
            continue
        i = cands[0]
        used_2k26.add(i)
        pinned_bannon[slot109] = i
        assigned.append({
            'slot': i,
            'move_id': rec['source']['move_id'],
            'display_name': (rec['display_name'] or '').strip(),
            'name_status': rec.get('name_status', 'named'),
            'variant_records': 1,
            'situation': slot_info[i]['situation'],
            'bannon_slots': [slot109],
            'source': {'library_id': rec['library_id'],
                       'match_tier': tier,
                       'equivalent_of_revenge': (revenge_pick[slot109]['name']
                                                 if slot109 in revenge_pick else None)},
        })
    assigned.sort(key=lambda s: s['slot'])
    by_slot2 = {s['slot']: s for s in assigned}
    used2, curated = set(), {}
    for slot109 in SLOTS_109:
        cands = [i for i in bannon_to_2k26.get(slot109, [])
                 if i in by_slot2 and i not in used2]
        if cands:
            used2.add(cands[0])
            curated[slot109] = cands[0]
    eq358 = {
        'format': 'moveset-library-2k wrestler moveset entry (SPEC.md 4.2) v1 - EQUIVALENT CONSTRUCTION, not a native 2K26 moveset',
        'wrestler': 'Toxin (Sting / Steve Borden)',
        'wrestler_name_source': 'Bannon canon - Sting is NOT in 2K26 stock; this file pins 2K26 pooled-library equivalents into 2K26 slots by the documented first-fit bridge rule. No char_id_2k26 exists for him.',
        'char_id_2k26': None,
        'source_moveset': {'game': '2K26-library equivalents',
                           'game_full': 'WWE 2K26 v1.06 (FitGirl) pooled library (CAMMoveData.jsfb)',
                           'source_file': 'bakedfile02/MoveData/CAMMoveData.jsfb'},
        'moveset_2k26_shape': {
            'slots_total': 358,
            'slots_assigned': len(assigned),
            'slots': assigned,
            'curated_109': curated,
            'curated_109_filled': len(curated),
            'curated_109_note': ('Re-derived by the documented first-fit rule '
                                 '(src-data-moveset2k26.ts deriveCuratedMoveset). '
                                 'Ceiling from 2K26 data is 91/109; 18 Bannon slots '
                                 'have no 2K26 range.'),
            'note': ('Equivalent construction: every move is a real 2K26 library move '
                     'name-matched from Sting\'s real Revenge moveset (or a Sting-specific '
                     'override - see source.match_tier). It is NOT Sting\'s 2K25/2K24/2K23 '
                     'moveset; that data is not in hand.'),
        },
    }
    (OUT / 'toxin_moveset_2k26_equivalents.json').write_text(json.dumps(eq358, indent=1) + '\n')

    pri = {
        '_note': ('FRAGMENT for moveset_priority.json (PR #278 contract) - merge the '
                  'characters.toxin entry in, and add the revenge source key. '
                  'order[0] = default; the rest (except procedural) = switchable '
                  'alternatives; procedural always last as marked Legacy. '
                  'Whole-moveset swaps only; 358 slots never renumbered.'),
        'generated': '2026-11-21',
        'source_keys_add': {
            'revenge': 'WCW/nWo Revenge (N64, 1998) - NEW KEY: no character used Revenge as a registry source before Toxin',
        },
        'characters': {
            'toxin': {
                'display': 'Toxin',
                'real': 'Sting (Steve Borden)',
                'class': 'wwe_2k_legacy',
                'order': ['revenge', '2k26', 'procedural'],
                'primary': 'revenge',
                'roster': 'toxin-perfected',
                'notes': ('WWE/2K person with NO 2K26 moveset (verified NOT in 2K26 stock, '
                          'char_ids []). Default is his real WCW/nWo Revenge moveset; '
                          '2k26 = pooled-library equivalents (name-matched, NOT a native '
                          'moveset); procedural last as Legacy. Needs older-2K (2K25/2K24/2K23) '
                          'moveset data for a true 2K legend set - not in hand.'),
                'needs_2k_moveset': True,
            },
        },
    }
    (OUT / 'moveset_priority.json').write_text(json.dumps(pri, indent=1) + '\n')

    print('revenge filled: %d/109' % len(revenge_pick))
    print('lib26 filled:   %d/109' % len(lib26_pick))
    print('both: %d  either: %d' % (len(set(revenge_pick) & set(lib26_pick)),
                                    len(set(revenge_pick) | set(lib26_pick))))
    print('358 pinned: %d/358  curated re-derived: %d/109' % (len(assigned), len(curated)))
    print('lib26 tiers:', dict(__import__('collections').Counter(
        t for _r, t, _n in lib26_pick.values())))
    print('revenge slots with NO 2k26 equivalent:')
    for s in SLOTS_109:
        if s in revenge_pick and s not in lib26_pick:
            print('  %-28s %s' % (s, revenge_pick[s]['name']))
    print('revenge EMPTY slots:')
    for s in SLOTS_109:
        if s not in revenge_pick:
            print('  %-28s %s' % (s, EMPTY_REASONS.get(s, '?')[:70]))

if __name__ == '__main__':
    main()
