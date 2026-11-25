#!/usr/bin/env python3
"""Bannon moveset fill pipeline — phases 1 + 2 (209 wrestlers).

Mars ordered 2026-11-20 ~10:09: FILL IN ALL the movesets. The Pancrase
movesets (38/358 slotted) were ~10% of a real WWE 2K26 moveset (358 slots,
65.1% average fill ~ 233 moves/wrestler).

What this does:
  1. Builds the pooled library from VPW2 (M1 decoded movesets, all 98
     wrestlers), KoC2 (rosterdb, all 155 wrestlers, variant 0 + all-variant
     category evidence), No Mercy (K1 by-category files), 2K26 (CAMMoveData
     named records), and KoC Red / WK2 guide moves (Pancrase 3 only).
  2. Applies Mars's naming (SPEC §3) globally: bare name if unique,
     source-game prefix on collisions, numbered within a game.
  3. For each wrestler: own game's moves in their real slots first
     (SPEC §2.2 + §2.3), then fills remaining fillable slots from the
     pooled library matched to the wrestler's style/weight and the slot's
     situation. Only REAL moves, every move cited to source game + record.
     Slot-correctness fix (2026-11-20): a kind-vs-situation gate (pins to
     pin/ground-grapple slots, dives to dive slots, distance strikes out
     of grapple slots) plus leave-empty rules calibrated on the real 2K26
     movesets (flyer/top-rope/avalanche ranges + taunt cap 48) — slots
     stay empty when the wrestler has no evidence for that kind of move,
     the way real 2K26 movesets do. See WORKLOG.md.
  4. System fill (Mars's directive 2026-11-20): the 50 system slots in
     SYSTEM_RANGES take their modal 2K26 move from system_moves.json
     (decoded from all 673 real movesets; clip-linked via Bannon PR #169),
     with two matched variants (heavyweights get Powerhouse Comeback at
     195, athletic divers get Kip Up at 196). The other 73 system slots
     stay empty: real 2K26 never fills them, fills them for <50% of
     wrestlers, or fills them with wrestler-specific moves (announce
     table, entrance themes, team finishers) that have no clear modal.
  4. Writes movesets/<slug>.json (SPEC §4 format, funaki.json template),
     pooled_library.json, fill_report.json and FILL-REPORT.md.

Scope:
  Phase 1 (47): the side-by-side shared roster — 44 in both VPW2 + KoC2,
    plus the Pancrase 3 (VPW2-only, no KoC2 moveset).
  Phase 2 (162): the rest — 51 VPW2-only (M1 slots not in phase 1) +
    111 KoC2-only (rosterdb ids not in phase 1), variant 0 only.
  Total 209. Default run builds all 209 (deterministic; phase-1 files
  regenerate byte-identically). --phase 1 / 2 builds one phase;
  --wrestlers "Name,Name" builds a subset.

No repo pushes. No ROMs/ISOs. Read-only on other lanes' workdirs.
"""
import argparse, glob, json, os, re, sys
from collections import Counter, defaultdict

WS = os.path.expanduser('~/workspace')
OUT = os.path.join(WS, 'moveset-fill')
MOVES = os.path.join(OUT, 'movesets')

M1DIR = os.path.join(WS, 'bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2')
K1NM = os.path.join(WS, 'bannon-verify-and-complete/lanes/moves-k1/build/out/assets/moves/ik/aki/no-mercy/by-category')
SIDEBYSIDE = os.path.join(WS, 'koc2-vpw2-moveside/side-by-side.json')
ROSTERDB = os.path.join(WS, 'koc2-vpw2-moveside/work/koc2-rosterdb.json')
SPEC_DIR = os.path.join(WS, 'moveset-library-2k')
CAM_NAMES = os.path.join(SPEC_DIR, 'work/cam_move_names.json')
CAM_MOVES = os.path.join(SPEC_DIR, 'work/vm-data/cam_moves.json')
SLOT_TOP = os.path.join(SPEC_DIR, 'work/vm-data/slot_topmoves.json')
SYSMOVES = os.path.join(OUT, 'system_moves.json')
PANCR = os.path.join(SPEC_DIR, 'pancrase')
KOC2_NO_MOVESET = os.path.join(OUT, 'koc2-no-moveset.json')

# ---------------------------------------------------------------- slot map
# Derived from SPEC §1.4 + work/vm-data/slot_topmoves.json (top assigned
# moves per slot index across all 673 2K26 wrestlers). Situation labels are
# INFERRED from the moves assigned (SPEC §5 gap G2: the official map lives
# in the un-pulled Create-A-Moveset UI files). kind: wrestling = fillable
# with combat moves; taunt = fillable with taunts only.
SLOT_RANGES = [
    (0, 2, 'standing strike', 'stand_light_neutral', 'wrestling'),
    (3, 5, 'standing strike', 'stand_heavy_neutral', 'wrestling'),
    (6, 7, 'running strike', 'run_strike', 'wrestling'),
    (8, 11, 'running grapple', 'run_grapple', 'wrestling'),
    (12, 22, 'front grapple', 'grapple_front_light', 'wrestling'),
    (23, 32, 'rear grapple', 'grapple_back_light', 'wrestling'),
    (33, 34, 'corner grapple', 'corner_grapple_light', 'wrestling'),
    (35, 37, 'top-rope grapple', 'corner_grapple_heavy', 'wrestling'),
    (38, 41, 'front grapple (power)', 'grapple_front_heavy', 'wrestling'),
    (42, 44, 'avalanche grapple', 'dive_top_standing', 'wrestling'),
    (45, 47, 'front grapple (power)', 'grapple_front_heavy', 'wrestling'),
    (48, 49, 'kneeling strike', 'ground_seated_strike', 'wrestling'),
    (50, 55, 'kneeling grapple', 'ground_seated_grapple', 'wrestling'),
    (57, 61, 'ground strike (seated)', 'ground_up_strike', 'wrestling'),
    (62, 68, 'ground strike', 'ground_down_strike', 'wrestling'),
    (69, 73, 'ground limb attack', 'ground_limb_attack', 'wrestling'),
    (74, 81, 'ground grapple', 'ground_up_grapple', 'wrestling'),
    (83, 86, 'ground grapple', 'ground_down_grapple', 'wrestling'),
    (87, 89, 'rebound grapple', 'rope_rebound_grapple', 'wrestling'),
    (92, 93, 'whip counter grapple', 'whip_normal', 'wrestling'),
    (94, 97, 'carry grapple', 'grapple_front_heavy', 'wrestling'),
    (98, 99, 'corner strike', 'corner_strike', 'wrestling'),
    (100, 107, 'corner grapple', 'corner_grapple_heavy', 'wrestling'),
    (108, 108, 'corner running attack', 'corner_running', 'wrestling'),
    (109, 111, 'ring post grapple', 'corner_grapple_heavy', 'wrestling'),
    (112, 113, 'corner choke', 'corner_grapple_heavy', 'wrestling'),
    (114, 114, 'corner running attack', 'corner_running', 'wrestling'),
    (116, 119, 'top-rope grapple (superplex)', 'dive_top_standing', 'wrestling'),
    (120, 120, 'rope choke', 'rope_choke', 'wrestling'),
    (121, 121, 'tree of woe strike', 'corner_tree_of_woe', 'wrestling'),
    (122, 123, 'rope-assisted strike', 'rope_rebound_strike', 'wrestling'),
    (124, 124, 'running rope attack', 'rope_rebound_strike', 'wrestling'),
    (125, 127, 'rope-hung grapple', 'rope_rebound_grapple', 'wrestling'),
    (128, 128, 'rope choke/grapple', 'rope_choke', 'wrestling'),
    (130, 136, 'apron grapple/strike', 'apron_grapple_in', 'wrestling'),
    (138, 143, 'middle-rope dive', 'dive_middle_rope', 'wrestling'),
    (144, 149, 'top-rope dive', 'dive_top_standing', 'wrestling'),
    (150, 153, 'springboard dive', 'spring_standing', 'wrestling'),
    (156, 160, 'slingshot/springboard', 'spring_running', 'wrestling'),
    (163, 168, 'outside dive', 'dive_outside', 'wrestling'),
    (171, 176, 'submission hold', 'hold_ground_sub', 'wrestling'),
    (177, 178, 'pin', 'pin_cradle', 'wrestling'),
    (184, 192, 'carry/power grapple', 'grapple_front_heavy', 'wrestling'),
    (220, 220, 'submission hold', 'hold_limb_leg', 'wrestling'),
    (225, 227, 'power grapple', 'grapple_front_heavy', 'wrestling'),
    (229, 230, 'power grapple', 'grapple_front_heavy', 'wrestling'),
    (238, 240, 'top-rope dive', 'dive_top_grounded', 'wrestling'),
    (241, 251, 'taunt', 'taunt_crowd', 'taunt'),
    (255, 279, 'taunt', 'taunt_crowd', 'taunt'),
    (283, 294, 'taunt', 'taunt_crowd', 'taunt'),
    (296, 298, 'taunt', 'taunt_crowd', 'taunt'),
]
# Taunt candidate ranges in allocation order (template precedent: own taunts
# claim 276-285 first; 280-282 are filled system taunt slots and are skipped
# by the own-taunt allocator because they are not in FILLABLE).
TAUNT_RANGES = [(276, 285), (255, 275), (241, 251), (286, 294), (296, 298)]

FILLABLE = {}   # slot -> (situation, bannon_slot, kind)
for _lo, _hi, _sit, _ban, _kind in SLOT_RANGES:
    for _s in range(_lo, _hi + 1):
        FILLABLE[_s] = (_sit, _ban, _kind)
FILLABLE_WRESTLING = sorted(s for s, v in FILLABLE.items() if v[2] == 'wrestling')
FILLABLE_TAUNT = sorted(s for s, v in FILLABLE.items() if v[2] == 'taunt')
assert len(FILLABLE_WRESTLING) == 184, len(FILLABLE_WRESTLING)
assert len(FILLABLE_TAUNT) == 51, len(FILLABLE_TAUNT)

# System slots FILLED from 2K26's own data (Mars's directive 2026-11-20:
# pull in ALL the 2K system slots). Decoded by analyze_system_slots.py from
# all 673 real movesets: these 50 slots are filled for >=50% of wrestlers
# with a clear modal move (42 at >=90%, 8 near-system at 50-90%). Each slot
# takes its modal 2K26 move (system_moves.json), clip-linked via Bannon PR
# #169. They are NOT pooled-fill slots: the pooled-fill loop iterates
# FILLABLE only, and a dedicated system-fill step assigns these directly.
# Situations are the slot's role in 2K26 (from the moves that fill it);
# bannon_slot names are new 'sys_*' names (the game wires them later),
# except 237 which reuses the top-rope-dive slot (it IS a dive slot:
# Diving Double Axe Handle 4 x363, 99% filled).
SYSTEM_RANGES = [
    (82, 82, 'reversal (ground stomp)', 'sys_reversal', 'wrestling'),
    (90, 91, 'evasion (running)', 'sys_evasion', 'wrestling'),
    (137, 137, 'apron dive', 'sys_apron_dive', 'wrestling'),
    (170, 170, 'barricade grapple', 'sys_environment', 'wrestling'),
    (193, 193, 'dual (tag) move', 'sys_tag_dual', 'wrestling'),
    (195, 195, 'comeback', 'sys_comeback', 'wrestling'),
    (196, 196, 'get-up', 'sys_getup', 'wrestling'),
    (198, 202, 'ring in/out', 'sys_ring_movement', 'wrestling'),
    (203, 204, 'rope climb', 'sys_rope_climb', 'wrestling'),
    (205, 212, 'tag (stereo/aided)', 'sys_tag', 'wrestling'),
    (213, 216, 'dual (tag) move', 'sys_tag_dual', 'wrestling'),
    (217, 218, 'leg-caught counter', 'sys_counter', 'wrestling'),
    (221, 221, 'reversal', 'sys_reversal', 'wrestling'),
    (222, 223, 'environment strike', 'sys_environment', 'wrestling'),
    (224, 224, 'ladder attack', 'sys_environment', 'wrestling'),
    (228, 228, 'buckle attack', 'sys_environment', 'wrestling'),
    (232, 232, 'table attack', 'sys_environment', 'wrestling'),
    (234, 234, 'barricade attack', 'sys_environment', 'wrestling'),
    (237, 237, 'top-rope dive', 'dive_top_grounded', 'wrestling'),
    (252, 254, 'taunt (system)', 'taunt_crowd', 'taunt'),
    (280, 282, 'taunt (system)', 'taunt_crowd', 'taunt'),
    (295, 295, 'taunt (system)', 'taunt_crowd', 'taunt'),
    (308, 310, 'idle stance', 'sys_idle', 'taunt'),
    (311, 313, 'entrance/victory pose', 'sys_entrance', 'taunt'),
]
SYSTEM_FILLABLE = {}   # slot -> (situation, bannon_slot, kind)
for _lo, _hi, _sit, _ban, _kind in SYSTEM_RANGES:
    for _s in range(_lo, _hi + 1):
        SYSTEM_FILLABLE[_s] = (_sit, _ban, _kind)
assert len(SYSTEM_FILLABLE) == 50, len(SYSTEM_FILLABLE)
assert len([s for s, v in SYSTEM_FILLABLE.items() if v[2] == 'wrestling']) == 37
assert len([s for s, v in SYSTEM_FILLABLE.items() if v[2] == 'taunt']) == 13

# System slots that STAY EMPTY and why (for the report). The old labels
# calling 137/222/223/228/237 'TBD-only' were wrong — the direct .jsfb
# decode resolves them (Apron Splash 2, Head Punch 2, Powerful Punch,
# Buckle Bomb 2, Diving Double Axe Handle 4) — and those slots are filled
# now (SYSTEM_RANGES above). What stays empty: slots real 2K26 never fills,
# fills for <50% of wrestlers, or fills with wrestler-specific moves that
# have no clear modal (announce-table, entrance themes, team finishers).
SYSTEM_SLOTS = {}
def _sys(lo, hi, why):
    for s in range(lo, hi + 1):
        SYSTEM_SLOTS[s] = why
# NOTE: slots 37 and 53 are nearly empty in 2K26 (n=4 / n=1) but sit inside
# fillable ranges (35-37 top-rope grapple, 50-55 kneeling grapple), so they
# stay fillable — low 2K26 fill means few wrestlers have moves there, not
# that the situation is unknown.
_sys(56, 56, 'no 2K26 assignments — no situation evidence')
_sys(115, 115, 'reversal slot, 7% filled (n=46, 18 distinct) — no clear move')
_sys(129, 129, 'no 2K26 assignments — no situation evidence')
_sys(154, 155, 'no 2K26 assignments — no situation evidence')
_sys(161, 162, 'no 2K26 assignments — no situation evidence')
_sys(169, 169, 'dive slot, 17% filled (n=116, no clear modal) — left empty')
_sys(179, 180, 'tag finisher slots (Midnight Hour / 1-D — team-specific) — left empty')
_sys(181, 181, 'announce-table moves, 74% filled but 112 distinct (modal Powerbomb 2 only 17%) — wrestler-specific, left empty')
_sys(182, 182, 'double-team finisher (Double Attitude Adjustment / Double Chokeslam — wrestler-specific) — left empty')
_sys(183, 183, 'mixed/unknown situation (n=189, 17 distinct, no clear pattern) — left empty')
_sys(194, 194, 'dual (tag) move slot, 11% filled — left empty')
_sys(197, 197, 'intro/entrance animation, 72% filled but 38 distinct (modal King Harley 4 only 19%) — wrestler-specific, left empty')
_sys(219, 219, 'nearly empty in 2K26 (n=6) — no situation evidence')
_sys(231, 231, 'no 2K26 assignments — no situation evidence')
_sys(233, 233, 'no 2K26 assignments — no situation evidence')
_sys(235, 236, 'no 2K26 assignments — no situation evidence')
_sys(299, 307, 'entrance/victory themes (wrestler-specific names, 25-50% filled) — left empty')
_sys(314, 324, 'no 2K26 assignments — no situation evidence')
_sys(325, 349, 'unused/reserved in 2K26 v1.06 (0% fill)')
_sys(350, 357, 'nearly empty in 2K26 (n<=10) — no situation evidence')
assert len(FILLABLE) + len(SYSTEM_FILLABLE) + len(SYSTEM_SLOTS) == 358, (
    len(FILLABLE), len(SYSTEM_FILLABLE), len(SYSTEM_SLOTS))
assert not (set(FILLABLE) & set(SYSTEM_FILLABLE))
assert not (set(FILLABLE) & set(SYSTEM_SLOTS))
assert not (set(SYSTEM_FILLABLE) & set(SYSTEM_SLOTS))

STRENGTH_ORDER = {'weak': 0, 'strong': 1, 'submission': 1, 'special': 2,
                  'finisher': 3, 'maximum': 3, 'combo': 1, 'system': 1, None: 1}

GAME_FULL = {
    'VPW2': 'Virtual Pro Wrestling 2 (Nintendo 64, 2000)',
    'KoC2': 'King of Colosseum II (PlayStation 2, 2004)',
    'No Mercy': 'WWF No Mercy (Nintendo 64, 2000)',
    '2K26': 'WWE 2K26 v1.06 (FitGirl)',
    'KoC Red': 'King of Colosseum Red (PlayStation 2, 2002)',
    'WK2': 'Wrestle Kingdom 2 (PlayStation 2, 2007)',
}
GAME_PREFIX = {'VPW2': 'vpw2', 'KoC2': 'koc2', 'No Mercy': 'nm',
               '2K26': '2k26', 'KoC Red': 'kocred', 'WK2': 'wk2'}

# VPW2 generic menu labels / numeric placeholders: real animations, not real
# move names (SPEC §3 rule 6; reshape_spec.py GENERIC_LABELS).
GENERIC_LABELS = {'Strong Attack B', 'Strong Attack A+B', 'Strong Attack B+Dir',
                  'Front Special Grapple', 'VPW64 Special'}


def slug(name):
    s = re.sub(r'[^a-z0-9]+', '_', name.lower()).strip('_')
    return re.sub(r'_+', '_', s)


def norm(name):
    return ' '.join(re.sub(r'[^a-z0-9 ]', ' ', name.lower()).split())


def base_name(name):
    """2K-style base name: strip a trailing numeric variant suffix."""
    return re.sub(r'\s+\d+$', '', name.strip())


# ------------------------------------------------------- name classification
SUB_WORDS = ['armbar', 'leglock', 'leg lock', 'sleeper', 'crab', 'sharpshooter',
             'stretch', 'choke', 'ankle lock', 'toe hold', 'fujiwara',
             'bow & arrow', 'bow and arrow', 'camel clutch', 'abdominal stretch',
             'bear hug', 'chin lock', 'headscissor', 'figure 4', 'figure four',
             'heel hook', 'achilles', 'kneebar', 'knee bar', 'crossface',
             'rings of saturn', 'octopus', 'gogoplata', 'triangle', 'kimura',
             'omoplata', 'indian deathlock', 'scorpion', 'deathlock',
             'surfboard', 'mutilation', 'spladle', 'cobra clutch', 'cobra twist',
             'arm lock', 'wrist lock', 'hammerlock', 'hammer lock', 'keylock',
             'key lock', 'leg grapevine', 'romero special', 'la magistral',
             'inverted facelock', 'facelock', 'face lock', 'nerve hold',
             'sleeper hold', 'neck crank', 'spinning toe hold', 'stump puller',
             'leg splitter', 'scorpion deathlock', 'texas cloverleaf',
             'cloverleaf', 'single leg crab', 'half crab', 'boston crab',
             'liontamer', 'walls of jericho', 'calf crusher', 'calf killer',
             'anklelock', 'ankle lock', 'leg lock', 'arm breaker', 'armbreaker']
PIN_WORDS = ['small package', 'school boy', 'schoolboy', 'roll-up', 'rollup',
             'victory roll', "o'connor roll", 'sunset flip', 'crucifix pin',
             'jackknife pin', '> pin', '> cover', 'la magistral',
             'backslide', 'inside cradle', 'cradle pin',
             # 'spladle' is a pinning combination, not a submission. Bare
             # 'crucifix' deliberately NOT here: 'Crucifix Bomb'/'Crucifix
             # Powerbomb' are bombs, not pins. Bare 'pin' is NOT in this
             # list: classify_name checks it with a \bpin\b regex instead —
             # a leading-space substring match would false-positive on
             # 'Pinpoint Stomping' (a stomp, 75 slots). Note '> pin' /
             # '> cover' carry no leading space in the list: classify_name
             # prepends one, and the old ' > pin' entries never matched
             # (double space) — so '> Cover' combo pins classified as
             # strikes/dives by their first element.
             'spladle']
STRIKE_WORDS = ['punch', 'kick', 'chop', 'elbow', 'forearm', 'slap', 'headbutt',
                'knee', 'stomp', 'uppercut', 'hook', 'backfist', 'hammer blow',
                'dropkick', 'lariat', 'clothesline', 'big boot', 'enzuigiri',
                'enziguri', 'superkick', 'roundhouse', 'discus', 'palm strike',
                'knife edge', 'european uppercut', 'gut punch', 'body punch',
                'jab', 'thrust kick', 'bicycle kick', 'savate', 'soccerball',
                'punt', 'low blow', 'spinning heel', 'shotei', 'open hand',
                'karate chop', 'brain chop', 'mongolian chop', 'vader hammer',
                'double axe handle', 'axe handle', 'knee lift', 'knee smash',
                'elbow smash', 'elbow drop', 'knee drop', 'fist drop',
                'leg drop', 'head drop', 'face wash', 'foot stomp', 'boot']
DIVE_WORDS = ['diving', 'springboard', 'moonsault', 'senton', 'plancha', 'tope',
              'suicida', 'swanton', 'phoenix', 'shooting star', 'corkscrew',
              'slingshot', 'vaulting', 'frog splash', 'missile dropkick',
              '450', 'spanish fly', 'imploding', 'poison rana', 'tornillo',
              'asai moonsault', 'quebrada', 'lionsault', 'SSP', 'shooting star press']
FLYER_WORDS = ['moonsault', '450', 'phoenix', 'shooting star', 'corkscrew',
               'spanish fly', 'imploding', 'poison rana', 'frankensteiner',
               'hurricanrana', 'dragonrana', 'tornillo', 'lionsault',
               'asai moonsault', 'quebrada', 'SSP']


def classify_name(name):
    """Classify a move name. Returns dict(kind, flyer, power, submission)."""
    n = ' ' + name.lower() + ' '
    flyer = any(w in n for w in [' ' + w for w in FLYER_WORDS])
    power = any(w in n for w in ['powerbomb', 'gorilla press', 'military press',
                                 'press slam', 'press powerslam', 'jackhammer'])
    # bare 'pin' as a whole word only (\bpin\b): catches real AKI pins the
    # old list missed — 'Forward Rolling Pin', 'Leg Hook Pin', 'Ground
    # Abdominal Stretch Pin', 'Rolling Pin' (2K26 slot 177) — without
    # matching 'Pinpoint Stomping' or 'Spinning Toe Hold'.
    if (any(w in n for w in [' ' + w for w in PIN_WORDS])
            or re.search(r'\bpin\b', name.lower())):
        kind = 'pin'
    elif any(w in n for w in [' ' + w for w in SUB_WORDS]):
        kind = 'submission'
    elif any(w in n for w in [' ' + w for w in DIVE_WORDS]):
        kind = 'dive'
    elif any(w in n for w in [' ' + w for w in STRIKE_WORDS]):
        kind = 'strike'
    else:
        kind = 'grapple'
    return {'kind': kind, 'flyer': flyer, 'power': power,
            'submission': kind == 'submission'}


# ------------------------------------------------------- kind-vs-situation gate
# Slot-correctness fix (2026-11-20, Mars's question): a move's KIND (from its
# name) constrains which 2K26 ranges it may take, whatever its source
# category says. Grounded in the real 2K26 files (slot_topmoves.json, all
# 673 wrestlers; CharMoveSetDataTable.jsfb decoded by verify_vs_2k26.py):
# - Pins appear ONLY at 177-178 in real 2K26 (0 pin assignments in ground
#   grapple 74-86 across 4,827 assignments; slots 122-124 hold strikes —
#   Head Punch 1 x367, Elbow to Back x145). Our wrestlers carry more pins
#   than 2K's ~2 per wrestler (AKI gives everyone pin attempts), so overflow
#   pins go to ground grapple (74-81, 83-86) as the least-wrong home — a pin
#   is done to a downed opponent. Documented judgment call, not 2K evidence.
# - Dives belong in dive ranges. Sentons ALSO belong in ground-strike slots
#   (a senton is executed onto a downed opponent — VPW2 'Running Downed
#   Strike' sentons are ground attacks, not rope dives).
# - Distance strikes (kicks/stomps/dropkicks) do not belong in core grapple
#   slots 12-47: you cannot middle-kick someone you are locked up with.
#   Close-range strikes (elbow/knee/forearm/headbutt/punch/chop/hammer/
#   lariat-from-clutch) DO belong there — real 2K26 puts 13-19% strikes in
#   core grapple slots, all grapple-position strikes (Rear Forearm Smash
#   x366, Headlock Punch, Argentine Knee Strike, Rear Headbutt...).
#   'Break & X' moves are clutch-break strikes: always exempt.
# - Taunts are exempt: 'Fake Diving Attack' is a taunt, not a dive.
DIVE_RANGES = [(137, 137), (138, 143), (144, 149), (150, 153), (156, 160),
               (163, 168), (237, 237), (238, 240)]
# 137 (apron dive, 99% filled: Apron Splash 2 / Elbow Drop 2 / Senton) and
# 237 (top-rope dive, 99%: Diving Double Axe Handle 4 / Crossbody 5) are
# real 2K26 dive slots, decoded from the .jsfb (analyze_system_slots.py);
# they sit in SYSTEM_RANGES, not SLOT_RANGES, but a dive IS their kind.
PIN_RANGES = [(177, 178), (74, 81), (83, 86)]
GROUND_STRIKE_RANGES = [(57, 61), (62, 68)]
# Ranges a distance strike may never take: core grapple 12-47 plus the
# carry/power-grapple overflow ranges KoC2 clutch categories spill into.
# Rebound (87-89) and apron (130-136) are deliberately NOT here: real 2K26
# puts rebound strikes (Rolling Wheel Kick) and apron strikes there.
DISTANCE_STRIKE_BARRED = [(94, 97), (184, 192), (225, 227), (229, 230)]
DISTANCE_STRIKE_WORDS = ['kick', 'kicks', 'stomp', 'dropkick', 'superkick',
                         'enzuigiri', 'enziguri', 'roundhouse',
                         'spinning heel', 'thrust kick', 'bicycle kick',
                         'savate', 'soccerball', 'punt', 'big boot',
                         'face wash', 'foot stomp']


def situation_of_range(rng):
    for (lo, hi, sit, _ban, _kind) in SLOT_RANGES:
        if (lo, hi) == rng:
            return sit
    return None


def is_break_move(name):
    return bool(name) and name.lower().startswith('break')


def is_distance_strike(name):
    if not name or is_break_move(name):
        return False
    n = ' ' + name.lower() + ' '
    return any(' ' + w in n for w in DISTANCE_STRIKE_WORDS)


def kind_ranges(kind, name, ranges, role):
    """Effective 2K26 ranges for a move after the kind-vs-situation gate.

    Returns (ranges, changed). `ranges` is the category-derived list (or
    None). Taunts and unclassifiable moves pass through unchanged.
    """
    if not ranges or role == 'taunt' or kind in ('other', None):
        return ranges, False
    if kind == 'pin':
        return list(PIN_RANGES), True
    if kind == 'dive':
        keep = [r for r in ranges if r in DIVE_RANGES]
        if 'senton' in (name or '').lower():
            keep += [r for r in ranges if r in GROUND_STRIKE_RANGES
                     and r not in keep]
        if keep:
            return keep, keep != list(ranges)
        # No dive range in the category mapping (e.g. a rebound moonsault
        # from VPW2 'Rope Rebound Attack'): fall back to generic top-rope
        # dive ranges — a dive's least-wrong home.
        if 'senton' in (name or '').lower():
            return [(62, 68), (57, 61), (144, 149)], True
        return [(144, 149), (238, 240), (138, 143)], True
    if kind == 'strike' and is_distance_strike(name):
        def barred(r):
            lo, hi = r
            if lo <= 47 and hi >= 12:
                return True
            return r in DISTANCE_STRIKE_BARRED
        keep = [r for r in ranges if not barred(r)]
        return keep, keep != list(ranges)
    return ranges, False

# ------------------------------------------------------- category maps
# Each entry: (candidate 2K26 ranges in priority order [None = no slot],
#              situation, strength, role, bannon_slot).
# SPEC §2.2 is the base; ranges here use the derived slot map above, with
# overflow ranges so a wrestler's real moves don't spill to `unslotted`
# while a fitting range still has free slots.
VPW2_MAP = {
    'Weak Arm Striking':    ([(0, 2)], 'standing strike', 'weak', 'move', 'stand_light_neutral'),
    'Weak Leg Striking':    ([(0, 2)], 'standing strike', 'weak', 'move', 'stand_light_neutral'),
    'Strong Striking':      ([(3, 5), (0, 2)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral'),
    'Combo Strike':         (None, 'standing strike', 'combo', 'combo', 'stand_light_neutral'),
    'Combo Stance':         (None, 'stance', 'combo', 'combo', 'stand_light_neutral'),
    'Ducking Strike':       ([(3, 5), (0, 2)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral'),
    'Cut Strike':           ([(6, 7), (3, 5)], 'running strike', 'strong', 'move', 'run_strike'),
    'Weak Running Strike':  ([(6, 7)], 'running strike', 'weak', 'move', 'run_strike'),
    'Strong Running Strike':([(6, 7), (8, 11)], 'running strike', 'strong', 'move', 'run_strike'),
    'Running Cut Strike':   ([(6, 7), (8, 11)], 'running strike', 'strong', 'move', 'run_strike'),
    'Front Weak Grapple A': ([(12, 22)], 'front grapple', 'weak', 'move', 'grapple_front_light'),
    'Front Weak Grapple B': ([(12, 22)], 'front grapple', 'weak', 'move', 'grapple_front_light'),
    'Front Strong Grapple': ([(12, 22), (38, 41), (45, 47)], 'front grapple', 'strong', 'move', 'grapple_front_heavy'),
    'Front Special Grapple':([(12, 22), (38, 41), (45, 47)], 'front grapple', 'special', 'move', 'grapple_front_heavy'),
    'Front Maximum Grapple':([(38, 41), (45, 47), (12, 22)], 'front grapple', 'maximum', 'move', 'grapple_front_heavy'),
    'Back Weak Grapple':    ([(23, 32)], 'rear grapple', 'weak', 'move', 'grapple_back_light'),
    'Back Strong Grapple':  ([(23, 32), (184, 192)], 'rear grapple', 'strong', 'move', 'grapple_back_heavy'),
    'Back Special Grapple': ([(23, 32), (184, 192)], 'rear grapple', 'special', 'move', 'grapple_back_heavy'),
    'Front Running Grapple':([(8, 11)], 'running grapple', 'strong', 'move', 'run_grapple'),
    'Back Running Grapple': ([(8, 11)], 'running grapple', 'strong', 'move', 'run_grapple'),
    'Irish Whip Grapple':   ([(92, 93), (87, 89)], 'whip grapple', 'strong', 'move', 'whip_normal'),
    'Special Irish Whip Grapple': ([(92, 93), (87, 89)], 'whip grapple', 'special', 'move', 'whip_strong'),
    'Weak Corner Grapple':  ([(33, 34), (100, 107)], 'corner grapple', 'weak', 'move', 'corner_grapple_light'),
    'Strong Corner Grapple':([(33, 34), (100, 107)], 'corner grapple', 'strong', 'move', 'corner_grapple_heavy'),
    'Special Corner Grapple':([(33, 34), (100, 107)], 'corner grapple', 'special', 'move', 'corner_grapple_heavy'),
    'Back Corner Grapple':  ([(33, 34), (100, 107)], 'corner grapple', 'strong', 'move', 'corner_grapple_heavy'),
    'Corner Striking':      ([(98, 99), (33, 34)], 'corner strike', 'strong', 'move', 'corner_strike'),
    'Tree of Woe Striking': ([(121, 121), (98, 99)], 'tree of woe strike', 'strong', 'move', 'corner_tree_of_woe'),
    'Turnbuckle Grab Reversal (Front)': (None, 'reversal', None, 'reversal', None),
    'Turnbuckle Grab Reversal (Back)':  (None, 'reversal', None, 'reversal', None),
    'Corner Stop Reversal': (None, 'reversal', None, 'reversal', None),
    'Irish Whip Counter':   (None, 'reversal', None, 'reversal', None),
    'Run Evasion':          (None, 'system', None, 'system', None),
    'Back Grapple Reversal':(None, 'reversal', None, 'reversal', None),
    'Counter Punch':        (None, 'reversal', None, 'reversal', None),
    'Counter Kick':         (None, 'reversal', None, 'reversal', None),
    'Counter Punch Special':(None, 'reversal', None, 'reversal', None),
    'Counter Kick Special': (None, 'reversal', None, 'reversal', None),
    'Apron Grapple Reversal':(None, 'reversal', None, 'reversal', None),
    'Double Team Reversal': (None, 'reversal', None, 'reversal', None),
    'Grapple to Apron':     ([(130, 136)], 'apron grapple', 'strong', 'move', 'apron_grapple_in'),
    'Grapple from Apron':   ([(130, 136)], 'apron grapple', 'strong', 'move', 'apron_suplex_out'),
    'Special Grapple from Apron': ([(130, 136)], 'apron grapple', 'special', 'move', 'apron_suplex_out'),
    'Apron Strike to Ring': ([(130, 136)], 'apron strike', 'strong', 'move', 'apron_strike_in'),
    'Apron Strike to Outside': ([(130, 136)], 'apron strike', 'strong', 'move', 'apron_strike_out'),
    'Test of Strength':     ([(12, 22)], 'front grapple', 'weak', 'move', 'grapple_front_light'),
    'Double Team Front Grapple': (None, 'double team', 'strong', 'double_team', None),
    'Double Team Back Grapple':  (None, 'double team', 'strong', 'double_team', None),
    'Double Team Sandwich Grapple': (None, 'double team', 'strong', 'double_team', None),
    'Double Team Post Attack':   (None, 'double team', 'strong', 'double_team', None),
    'Double Team Springboard Attack': (None, 'double team', 'strong', 'double_team', None),
    'Downed Strike':        ([(62, 68), (57, 61)], 'ground strike', 'strong', 'move', 'ground_down_strike'),
    'Running Downed Strike':([(62, 68), (57, 61)], 'ground strike', 'strong', 'move', 'ground_down_strike'),
    'Sitting Strike':       ([(57, 61), (62, 68)], 'ground strike', 'strong', 'move', 'ground_seated_strike'),
    'Downed Head Submission Face Up':   ([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move', 'ground_sub_head_up'),
    'Downed Head Submission Face Down': ([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move', 'ground_sub_head_down'),
    'Downed Legs Submission Face Up':   ([(74, 81), (83, 86), (171, 176), (220, 220)], 'ground grapple', 'submission', 'move', 'ground_sub_leg_up'),
    'Downed Legs Submission Face Down': ([(74, 81), (83, 86), (171, 176), (220, 220)], 'ground grapple', 'submission', 'move', 'ground_sub_leg_down'),
    'Sitting Head Submission Face Up':  ([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move', 'ground_sub_head_up'),
    'Sitting Head Submission Face Down':([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move', 'ground_sub_head_down'),
    'Diving Attack to Standing': ([(144, 149), (238, 240)], 'top-rope dive', 'strong', 'move', 'dive_top_standing'),
    'Diving Attack to Ground':   ([(144, 149), (238, 240), (156, 160)], 'top-rope dive', 'strong', 'move', 'dive_top_grounded'),
    'Running Dive':         ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Plancha':              ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Rope Splash Attack':   ([(156, 160), (144, 149)], 'slingshot/springboard', 'strong', 'move', 'spring_running'),
    'Corner Splash Attack': ([(144, 149)], 'top-rope dive', 'strong', 'move', 'dive_top_standing'),
    'Apron Dive':           ([(163, 168), (144, 149)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Running Apron Dive':   ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Running Tope Feint':   ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Springboard Standing': ([(150, 153), (156, 160)], 'springboard dive', 'strong', 'move', 'spring_standing'),
    'Springboard Grounded': ([(156, 160), (150, 153)], 'springboard dive', 'strong', 'move', 'spring_running'),
    'Rope Rebound Attack':  ([(87, 89), (124, 124)], 'rebound grapple', 'strong', 'move', 'rope_rebound_grapple'),
    'Waiting Stance':       (TAUNT_RANGES, 'taunt', None, 'taunt', 'stance_waiting'),
    'Introduction Taunt':   (TAUNT_RANGES, 'taunt', None, 'taunt', 'pre_taunt'),
    'Standing Taunt':       (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_crowd'),
    'Ducking Taunt':        (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_crowd'),
    'In Corner Taunt':      (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_corner'),
    'On Post Taunt':        (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_post'),
    'Apron Taunt':          (TAUNT_RANGES, 'taunt', None, 'taunt', 'apron_taunt'),
}

# KoC2 (25 categories). Name-dependent categories are resolved by
# koc2_mapping() below using classify_name().
KOC2_FIXED = {
    'Counter Moves': (None, 'reversal', None, 'reversal', None),
    'Clutch Settings': (None, 'setup', None, 'setup', None),
    'German Clutch Reversal': (None, 'reversal', None, 'reversal', None),
    'Ground Clutch Reversal': (None, 'reversal', None, 'reversal', None),
    'Catch': (None, 'catch', None, 'catch', None),
    'Double Team': (None, 'double team', 'strong', 'double_team', None),
    'Hidden Moves': (None, 'hidden', None, 'hidden', None),
    'Taunt': (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_crowd'),
    'Intros': (None, 'intro', None, 'intro', None),
    'Post-Match Taunt': (None, 'intro', None, 'intro', None),
    'Clutch Pick-up': ([(74, 81), (83, 86), (94, 97)], 'ground grapple', 'strong', 'move', 'ground_deadlift'),
    'Top Rope Dives': ([(144, 149), (238, 240)], 'top-rope dive', 'strong', 'move', 'dive_top_standing'),
    'Outside Dives': ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Apron Dives': ([(163, 168), (144, 149)], 'outside dive', 'strong', 'move', 'dive_outside'),
    'Over-Rope Grapples': ([(130, 136), (125, 127)], 'apron grapple', 'strong', 'move', 'apron_suplex_out'),
    'All-Fours Moves': ([(74, 81), (83, 86), (50, 55)], 'ground grapple', 'strong', 'move', 'ground_up_grapple'),
}


def koc2_mapping(category, name):
    """KoC2 category + move name -> (ranges, situation, strength, role, bannon)."""
    if category in KOC2_FIXED:
        return KOC2_FIXED[category]
    c = classify_name(name)
    if category == 'Strikes':
        heavy = any(w in name.lower() for w in
                    ['lariat', 'uppercut', 'roundhouse', 'spinning', 'hook',
                     'hammer', 'discus', 'overhead', 'heavy'])
        if heavy:
            return ([(3, 5), (0, 2)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral')
        return ([(0, 2), (3, 5)], 'standing strike', 'weak', 'move', 'stand_light_neutral')
    if category == 'Dash Moves':
        if c['kind'] == 'strike':
            return ([(6, 7), (8, 11)], 'running strike', 'strong', 'move', 'run_strike')
        return ([(8, 11), (6, 7)], 'running grapple', 'strong', 'move', 'run_grapple')
    if category == 'Corner Moves':
        if c['kind'] == 'strike':
            return ([(98, 99), (33, 34)], 'corner strike', 'strong', 'move', 'corner_strike')
        return ([(100, 107), (33, 34)], 'corner grapple', 'strong', 'move', 'corner_grapple_heavy')
    if category == 'Front Clutch Moves':
        if c['submission']:
            return ([(12, 22), (171, 176), (38, 41), (45, 47)], 'front grapple', 'submission', 'move', 'grapple_front_heavy')
        return ([(12, 22), (38, 41), (45, 47), (94, 97), (184, 192)], 'front grapple', 'strong', 'move', 'grapple_front_heavy')
    if category == 'Rear Clutch Moves':
        if c['submission']:
            return ([(23, 32), (171, 176), (184, 192)], 'rear grapple', 'submission', 'move', 'grapple_back_heavy')
        return ([(23, 32), (184, 192), (225, 227), (229, 230)], 'rear grapple', 'strong', 'move', 'grapple_back_heavy')
    if category in ('Face-up', 'Face-down'):
        down = 'down' in category
        if c['kind'] == 'strike':
            return ([(62, 68), (57, 61)], 'ground strike', 'strong', 'move',
                    'ground_down_strike' if down else 'ground_up_strike')
        if c['submission']:
            return ([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move',
                    'ground_sub_head_down' if down else 'ground_sub_head_up')
        return ([(74, 81), (83, 86)], 'ground grapple', 'strong', 'move',
                'ground_down_grapple' if down else 'ground_up_grapple')
    if category == 'Sitting Moves':
        if c['kind'] == 'strike':
            return ([(57, 61), (62, 68)], 'ground strike', 'strong', 'move', 'ground_seated_strike')
        return ([(74, 81), (50, 55), (83, 86)], 'ground grapple', 'strong', 'move', 'ground_seated_grapple')
    if category == 'Kneeling Moves':
        if c['kind'] == 'strike':
            return ([(48, 49), (57, 61)], 'kneeling strike', 'strong', 'move', 'ground_seated_strike')
        return ([(50, 55), (74, 81)], 'kneeling grapple', 'strong', 'move', 'ground_seated_grapple')
    raise KeyError(f'unmapped KoC2 category {category!r}')


# No Mercy categories: same AKI family as VPW2 (SPEC §2.2 — apply the VPW2
# table). K1's category labels differ, so map by ordered keyword rules.
NM_EXCLUDE = {'(system)', '??', '???', 'Tied Up Position (Unused)',
              'Unused Master Move', 'COMBO STUFF UNUSED',
              '??? (Drag Opponent out of the Ring)', 'Dragged Outside from Apron'}


def nm_mapping(category, name):
    """No Mercy category + move name -> mapping tuple, or None to exclude."""
    if category in NM_EXCLUDE:
        return None
    c = category.lower()
    if 'taunt' in c:
        return (TAUNT_RANGES, 'taunt', None, 'taunt', 'taunt_crowd')
    if 'counter' in c or 'evasion' in c or 'reversal' in c:
        return (None, 'reversal', None, 'reversal', None)
    if 'double team' in c:
        return (None, 'double team', 'strong', 'double_team', None)
    if 'combination' in c or 'combo' in c:
        return (None, 'standing strike', 'combo', 'combo', 'stand_light_neutral')
    if 'test of strength' in c:
        return ([(12, 22)], 'front grapple', 'weak', 'move', 'grapple_front_light')
    if 'super heavyweight' in c:
        return ([(184, 192), (94, 97)], 'carry/power grapple', 'strong', 'move', 'grapple_front_heavy')
    if 'tree of woe' in c:
        return ([(121, 121), (98, 99)], 'tree of woe strike', 'strong', 'move', 'corner_tree_of_woe')
    if 'turnbuckle' in c:
        if 'running' in c:
            return ([(108, 108), (114, 114)], 'corner running attack', 'strong', 'move', 'corner_running')
        if 'grapple' in c:
            return ([(33, 34), (100, 107)], 'corner grapple', 'strong', 'move', 'corner_grapple_heavy')
        return ([(98, 99), (33, 34)], 'corner strike', 'strong', 'move', 'corner_strike')
    if 'irish whip' in c:
        if 'attack' in c:
            return ([(8, 11)], 'running grapple', 'strong', 'move', 'run_grapple')
        return ([(92, 93), (87, 89)], 'whip grapple', 'strong', 'move', 'whip_normal')
    if 'apron' in c:
        if 'flying' in c or 'diving' in c:
            return ([(163, 168), (144, 149)], 'outside dive', 'strong', 'move', 'dive_outside')
        if 'running' in c:
            return ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside')
        return ([(130, 136)], 'apron grapple/strike', 'strong', 'move', 'apron_grapple_in')
    if 'grapple from apron' in c or 'grapple to apron' in c:
        return ([(130, 136)], 'apron grapple', 'strong', 'move', 'apron_grapple_in')
    if 'flying' in c or 'diving' in c:
        if 'outside' in c or 'running' in c:
            return ([(163, 168)], 'outside dive', 'strong', 'move', 'dive_outside')
        if 'rebound' in c:
            return ([(87, 89)], 'rebound grapple', 'strong', 'move', 'rope_rebound_grapple')
        if 'laying' in c:
            return ([(144, 149), (238, 240), (156, 160)], 'top-rope dive', 'strong', 'move', 'dive_top_grounded')
        return ([(144, 149), (238, 240)], 'top-rope dive', 'strong', 'move', 'dive_top_standing')
    if 'ground' in c:
        if 'grapple' in c:
            if 'leg' in c:
                return ([(74, 81), (83, 86), (171, 176), (220, 220)], 'ground grapple', 'submission', 'move', 'ground_sub_leg_down')
            return ([(74, 81), (83, 86), (171, 176)], 'ground grapple', 'submission', 'move', 'ground_sub_head_down')
        return ([(62, 68), (57, 61)], 'ground strike', 'strong', 'move', 'ground_down_strike')
    if 'recovering attack' in c:
        return ([(62, 68)], 'ground strike', 'strong', 'move', 'ground_down_strike')
    if 'breakup' in c:
        return ([(6, 7), (8, 11)], 'running strike', 'strong', 'move', 'run_strike')
    if 'rope inside attack' in c:
        return ([(122, 123)], 'rope-assisted strike', 'strong', 'move', 'rope_rebound_strike')
    if 'running' in c:
        if classify_name(name)['kind'] == 'strike':
            return ([(6, 7), (8, 11)], 'running strike', 'strong', 'move', 'run_strike')
        return ([(8, 11)], 'running grapple', 'strong', 'move', 'run_grapple')
    if 'enziguiri' in c:
        return ([(6, 7), (3, 5)], 'running strike', 'strong', 'move', 'run_strike')
    if 'front weak' in c:
        return ([(12, 22)], 'front grapple', 'weak', 'move', 'grapple_front_light')
    if 'front strong' in c:
        return ([(12, 22), (38, 41), (45, 47)], 'front grapple', 'strong', 'move', 'grapple_front_heavy')
    if 'front special' in c:
        return ([(12, 22), (38, 41), (45, 47)], 'front grapple', 'special', 'move', 'grapple_front_heavy')
    if 'back weak' in c:
        return ([(23, 32)], 'rear grapple', 'weak', 'move', 'grapple_back_light')
    if 'back strong' in c:
        return ([(23, 32), (184, 192)], 'rear grapple', 'strong', 'move', 'grapple_back_heavy')
    if 'back special' in c:
        return ([(23, 32), (184, 192)], 'rear grapple', 'special', 'move', 'grapple_back_heavy')
    if 'front running' in c or 'back running' in c:
        return ([(8, 11)], 'running grapple', 'strong', 'move', 'run_grapple')
    if 'weak arm striking' in c or 'weak leg striking' in c:
        return ([(0, 2)], 'standing strike', 'weak', 'move', 'stand_light_neutral')
    if 'strong striking' in c:
        return ([(3, 5), (0, 2)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral')
    if 'frnt mount' in c:
        return (None, 'double team', 'strong', 'double_team', None)
    raise KeyError(f'unmapped No Mercy category {category!r}')


# KoC Red / WK2 (Pancrase 3 only) — from reshape_spec.py.
KOCRED_MAP = {
    'Front Grapple': ([(12, 22)], 'front grapple', 'special', 'move', 'grapple_front_special'),
    'Standing Strike': ([(0, 7)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral'),
    'Grounded Submission': ([(80, 89)], 'ground grapple', 'submission', 'move', 'ground_sub_head_down'),
}
WK2_MAP = {
    'Front, Standing': ([(12, 22)], 'front grapple', 'finisher', 'move', 'grapple_front_special'),
    'Front, Standing (strike)': ([(0, 7)], 'standing strike', 'finisher', 'move', 'stand_heavy_neutral'),
    'Opponent Face-Down, Lying': ([(80, 89)], 'ground grapple', 'finisher', 'move', 'ground_sub_head_down'),
}

# ------------------------------------------------------- 2K26 fill filters
# 2K26 moves are legitimate fill (in 2K every wrestler's moveset is built
# from the shared CAMMoveData pool) — but only NAMED records, only generic
# wrestling moves: no system/reversal/match-type/weapon moves, no
# wrestler-specific finishers or taunts, no TBD/unnamed.
_2K26_SYS_SUBSTR = [
    'ambulance', 'casket', 'inferno', 'trench', 'wargames', 'war games',
    'announce table', 'barricade', 'shopping cart', 'ladder', 'steel chair',
    'kendo', 'basketball', 'megaphone', 'sword', 'stop sign', 'safety cone',
    'urn -', 'chain wrestling', 'trading blows', 'payback', 'comeback',
    'giant override', 'dual ', 'stereo ', 'tag team', 'midnight hour',
    'wake up', 'champion', 'challenger', 'ring in', 'ring out', 'apron out',
    'rope climb', 'kip up', 'female ', 'iyo sky', 'finger point',
    'arms raised', 'arms spread', 'muscle flex', 'crowd approval',
    'smack talk', 'bring it on', 'cool, calm', 'head shake', 'lean & shake',
    'aggressive finger', 'scream at crowd', 'arm raise', 'arm pumping',
    'gesture toward', 'fired up', 'hold up', 'fighting stance', 'boxer',
    'powerful', 'raise arm', 'chest beating', 'fighting spirit',
    "world's strongest", 'undefeated', 'seductive hip', 'confidence',
    'get these hands', 'wrestling king', 'pacing', 'crouching',
    'shoulder tap', 'come get some', 'shoulder roll', 'expert squabbles',
    'free bird', 'knock out artist', 'jackrabbit', 'scorpion 3', 'lfg',
    'undisputed strength', 'memphis king', 'king harley', 'millionaire',
    'british strong style', 'drop down', 'leapfrog', 'pull-back',
    'leg caught', 'shove back', 'mat return', 'head slam', 'rammed into',
    'whipped into', 'snake eyes', 'table ', ' - table', 'reversal',
    'normal ring', 'normal apron', 'slingshot ring', 'over the rope out',
    'rolling ring', ' - miss', ' - sync', ' - escape', ' - drive',
    ' - drag', ' - reach', ' - loop', 'tbd',
]
_2K26_PERSON = [
    # wrestler-specific finishers / trademark moves / names in move names
    'rock bottom', 'attitude adjustment', 'pedigree', 'rko', 'stunner',
    'tombstone', 'sister abigail', 'sweet chin music', 'twist of fate',
    'five knuckle', "people's elbow", 'cenation', 'brogue', 'claymore',
    'black mass', 'glasgow', 'w.m.d.', 'lie detector', 'project ciampa',
    'nattie', 'buzzkiller', 'last ride', 'jackhammer', 'end of days',
    'deep six', 'mandible claw', 'razor ramon', "razor's edge",
    'orton', 'cena', 'reigns', 'rollins', 'owens', 'rhodes', 'punk',
    'mysterio', 'lesnar', 'undertaker', 'triple h', 'michaels', 'hart',
    'flair', 'hogan', 'austin', 'batista', 'guerrero', 'jericho', 'hardy',
    'dudley', 'big show', 'bryan', 'kingston', 'woods', 'uso', 'knight',
    'lashley', 'belair', 'lynch', 'bayley', 'banks', 'charlotte', 'becky',
    'ripley', 'morgan', 'iyo', 'asuka', 'cargill', 'naomi', 'stratton',
    'vaquer', 'giulia', 'bliss', 'liv morgan', 'nia', 'jax', 'mcintyre',
    'styles', 'zayn', 'theory', 'waller', 'breakker', 'hayes', 'solo',
    'sikoa', 'jey', 'jimmy', 'wyatt', 'fiend', 'strowman', 'braun',
    'omos', 'veer', 'tozawa', 'lumis', 'gargano', 'ciampa', 'tommaso',
    'johnny', 'gable', 'otis', 'chad', 'maxxine', 'dupri', 'sheamus',
    'drew', 'seth', 'roman', 'cody', 'kevin', 'sami', 'finn', 'balor',
    # NOTE: 'io', 'sol', 'sane', 'cross', 'indi' deliberately NOT in this
    # list — as substrings they would block real generic moves (Scorpion
    # Deathlock, Sole Butt, Insane Elbow, Crossface/Crossbody, Indian
    # Deathlock). 'lash' is scoped to 'lash legend' for the same reason.
    'damian', 'priest', 'domink', 'dominik', 'rhea', 'tiffany', 'jade',
    'bianca', 'sasha', 'bayley', 'dakota', 'kai', 'kairi',
    'candice', 'lerae', 'hartwell', 'alba', 'fyre', 'isla', 'dawn',
    'fallon', 'henley', 'jacy', 'jayne', 'gigi', 'dolin', 'kiana', 'james',
    'thea', 'hail', 'tatum', 'paxley', 'lola', 'vice', 'karmen', 'petrovic',
    'ruca', 'kelani', 'jordan', 'izzi', 'dame', 'wren', 'sinclair',
    'kendal', 'grey', 'lainey', 'reid', 'kali', 'armstrong', 'zaria',
    'stephanie', 'roxanne', 'perez', 'cora', 'katana', 'chance', 'kayden',
    'carter', 'nikita', 'lyons', 'nikki', 'shotzi', 'zelina',
    'vega', 'electra', 'lopez', 'lola', 'vice', 'blair', 'davenport',
    'jakara', 'jackson', 'lash legend', 'meta-four', 'noam', 'dar',
    'mensah', 'oro', 'tavion', 'heights', 'tyriek', 'rage', 'briggs',
    'jensen', 'tank', 'ledger', 'hank', 'walker', 'andre', 'chase',
    'duke', 'hudson', 'riley', 'osborne', 'thea', 'hail', 'jayne',
]
_2K26_GENERIC_WORDS = [
    'suplex', 'slam', 'ddt', 'neckbreaker', 'backbreaker', 'dropkick',
    'clothesline', 'elbow', 'kick', 'punch', 'chop', 'forearm', 'knee',
    'stomp', 'splash', 'senton', 'moonsault', 'powerbomb', 'driver', 'plex',
    'bomb', 'cutter', 'rana', 'bulldog', 'facebuster', 'jawbreaker',
    'spinebuster', 'piledriver', 'brainbuster', 'fisherman', 'gutwrench',
    'snapmare', 'hip toss', 'hiptoss', 'arm drag', 'atomic drop', 'lariat',
    'enzuigiri', 'shiranui', 'armbar', 'leglock', 'leg lock', 'sleeper',
    'crab', 'stretch', 'choke', 'lock', 'hold', 'clutch', 'sharpshooter',
    'headbutt', 'uppercut', 'hook', 'backfist', 'hammer', 'thrust', 'smash',
    'toss', 'throw', 'whip', 'press', 'fallaway', 'sidewalk', 'michinoku',
    'tiger', 'dragon', 'german', 'northern lights', 'bridging', 'rolling',
    'spinning', 'swinging', 'jumping', 'diving', 'springboard', 'suicide',
    'plancha', 'tope', 'crossbody', 'leg drop', 'elbow drop', 'knee drop',
    'fist drop', 'head drop', 'legdrop', 'swanton', 'shooting star', '450',
    'phoenix', 'corkscrew', 'avalanche', 'superplex', 'spear', 'chokeslam',
    'small package', 'school boy', 'crucifix', "o'connor roll", 'cradle',
    'roll-up', 'sunset flip', 'backslide', 'octopus', 'gogoplata',
    'triangle', 'kimura', 'omoplata', 'facelock', 'deathlock', 'surfboard',
    'camel clutch', 'bear hug', 'chin lock', 'headscissor', 'figure 4',
    'heel hook', 'achilles', 'kneebar', 'crossface', 'stf', 'ankle lock',
    'toe hold', 'scorpion', 'texas cloverleaf', 'cloverleaf', 'half crab',
    'boston crab', 'liontamer', 'calf crusher', 'arm breaker', 'armbreaker',
    'leg breaker', 'legbreaker', 'powerslam', 'powerslam', 'vertical suplex',
    'belly-to-belly', 'belly to belly', 'overhead', 'release', 'inverted',
    'sit-out', 'sitout', 'torture rack', 'electric chair', 'fireman',
    'gorilla', 'military press', 'alabama slam', 'canadian destroyer',
    'canadian backbreaker', 'pendulum', 'scoop', 'back suplex', 'backdrop',
    'russian leg sweep', 'leg sweep', 'full nelson', 'half nelson',
    'nelson', 'arm wrench', 'wrist clutch', 'double underhook',
    'double arm', 'tiger driver', 'tiger suplex', 'dragon suplex',
    'dragon screw', 'exploder', 'emerald', 'burning hammer', 'rainmaker',
    'blue thunder', 'orange crush', 'dangerous backdrop', 'dangerous',
    'backdrop suplex', 'backdrop driver', 'buster', 'bomb', 'driver',
]
TAUNT_GENERIC = [
    'finger point', 'arms raised', 'arms spread', 'muscle flex',
    'crowd approval', 'wake up', 'smack talk', 'bring it on', 'cool, calm',
    'head shake', 'lean & shake', 'aggressive finger', 'scream at crowd',
    'arm raise', 'arm pumping', 'gesture toward', 'fired up', 'hold up',
    'fighting stance', 'boxer', 'powerful', 'raise arm', 'chest beating',
    'fighting spirit', "world's strongest", 'undefeated', 'seductive hip',
    'confidence', 'get these hands', 'wrestling king', 'crowd salute',
    'arm raise', 'fist pump', 'taunt',
]


def is_2k26_wrestling_fill(name):
    """True if a 2K26 named record is usable as generic wrestling fill."""
    n = name.lower()
    if n == 'tbd' or not n.strip() or n.startswith('id:'):
        return False
    if any(p in n for p in _2K26_SYS_SUBSTR):
        return False
    if any(p in n for p in _2K26_PERSON):
        return False
    if not any(w in n for w in _2K26_GENERIC_WORDS):
        return False
    return True


def is_2k26_taunt_fill(name):
    n = name.lower()
    if any(p in n for p in _2K26_PERSON):
        return False
    return any(w in n for w in TAUNT_GENERIC)


# Taunt fill must be GENERIC poses/calls, never another wrestler's signature
# taunt. VPW2 / No Mercy / KoC2 name many taunts after the wrestler whose pose
# it is ("Kobashi", "Austin", "Corino Ichiban") — giving Funaki Kobashi's
# taunt would be wrong. This gate applies to POOLED fill only; a wrestler's
# OWN taunts are exempt (their own taunt is theirs even if named after them).
# Both sets were verified 2026-11-20 against the complete VPW2 (183 names),
# No Mercy (310 names) and KoC2 (121 names) taunt lists — every person-named
# taunt in the pool is caught, and no generic taunt is. Deliberately curated,
# NOT roster-derived: roster tokens false-positive ("Axe Bomber Call" matches
# a roster token "bomber").
TAUNT_PERSON_NAMES = {
    'naoya ogawa', 'atsushi onita', 'bas rutten', 'bruiser brody',
    'great muta', 'great sasuke', 'rick steiner', 'terry funk',
    'edge & christian', 'low ki threat', 'corino ichiban', 'duggan up',
    'road dogg', 'triple h', 'mr. ass', "d'lo", 'd-von', 'buh buh',
    'scotty worm', 'too cool',
}
TAUNT_PERSON_TOKENS = {
    # VPW2 (Japanese legends whose taunts circulate in the pool)
    'baba', 'hansen', 'kawada', 'kobashi', 'misawa', 'taue', 'vader',
    'liger', 'hayabusa', 'onita', 'rutten', 'brody', 'sasuke', 'muta',
    'ogawa', 'steiner', 'funk', 'terry', 'rick', 'naoya', 'atsushi',
    'bas', 'bruiser',
    # WWF / No Mercy (2000 roster)
    'austin', 'angle', 'benoit', 'brisco', 'buchanan', 'cactus',
    'christian', 'chyna', 'crash', 'debra', 'dude', 'dudleyz',
    'gangrel', 'godfather', 'guerrero', 'hbk', 'hardyz', 'hebner',
    'jeff', 'jericho', 'lita', 'malenko', 'mankind', 'kane', 'rikishi',
    'undertaker', 'x-pac', 'patterson', 'radicalz', 'rios', 'rock',
    'saturn', 'scotty', 'sexay', 'shamrock', 'shane', 'taka', 'tazz',
    'terri', 'venis', 'vince', 'dx', 'al', 'hardcore',
    # KoC2
    'corino', 'duggan', 'superfly', 'starness', 'everest',
}


def taunt_base_name(display):
    """Strip game prefix + trailing variant number for taunt checks."""
    n = display.strip().lower()
    for pfx in ('vpw2 ', 'koc2 ', 'no mercy ', '2k26 ', 'wk2 ', 'koc red '):
        if n.startswith(pfx):
            n = n[len(pfx):]
            break
    n = re.sub(r'\s+\d+$', '', n)
    return n.strip()


def is_generic_taunt(display_name):
    """True if a taunt's display name is a generic pose/call: not another
    wrestler's signature taunt, not a placeholder ('Taunt 042', 'NONE'),
    not a wrong-gender label ('Women'). Unnamed taunts return False — named
    generic taunts are plentiful enough that fill never needs them."""
    if not display_name:
        return False
    b = taunt_base_name(display_name)
    if b in TAUNT_PERSON_NAMES or b in ('none', 'women'):
        return False
    if re.fullmatch(r'taunt \d+', b):
        return False
    words = set(re.split(r"[^a-z0-9'\-]+", b))
    if words & TAUNT_PERSON_TOKENS:
        return False
    return True


# ------------------------------------------------------- loaders
def load_json(path):
    with open(path) as f:
        return json.load(f)


def load_slot_evidence():
    """name -> {slot: count} from slot_topmoves.json (2K26 assignments)."""
    st = load_json(SLOT_TOP)
    ev = defaultdict(dict)
    for s, d in st.items():
        for name, cnt in d.items():
            if name == 'TBD' or name.startswith('id:'):
                continue
            ev[name][int(s)] = cnt
    return ev


def load_m1():
    """slot -> (filename, M1 data) for all 98 VPW2 wrestlers."""
    out = {}
    for path in sorted(glob.glob(os.path.join(M1DIR, '*.json'))):
        d = load_json(path)
        if 'slot' not in d:
            continue
        out[d['slot']] = (os.path.basename(path), d)
    assert len(out) == 98, len(out)
    return out


def load_rosterdb():
    d = load_json(ROSTERDB)
    moves = {m['id']: m for m in d['lists']['moves']}
    slot2cat = {s['slot']: s['category_label'] for s in d['lists']['move_slots']}
    return d, moves, slot2cat


def load_no_mercy():
    """move_id -> entry (deduped by move_id across category files)."""
    out = {}
    for path in sorted(glob.glob(os.path.join(K1NM, '*.json'))):
        d = load_json(path)
        for m in d['moves']:
            out.setdefault(m['move_id'], m)
    return out


def load_pancrase_guides():
    """KoC Red + WK2 guide moves from the 3 existing Pancrase JSONs.

    Returns {wrestler: [entry, ...]} with the full SPEC §4.1 entries as
    built by the Pancrase lane (reused verbatim, re-slotted by the fill).
    """
    out = {}
    for slug in ('funaki', 'suzuki', 'takahashi'):
        d = load_json(os.path.join(PANCR, slug + '.json'))
        guides = [m for m in d['moves'] if m['source']['game'] in ('KoC Red', 'WK2')]
        out[d['wrestler']] = guides
    return out

# ------------------------------------------- phase-2 roster derivations
# Replicated verbatim from koc2-vpw2-moveside/work/build_side_by_side.py
# (load_vpw2 / load_koc2) so phase-2 wrestlers are enumerated exactly the
# way phase 1's were. Verified: both derivations reproduce side-by-side.json
# for all 47 phase-1 wrestlers (specials 47/47, KoC2 info 0 mismatches
# across 44 x 9 fields) — see WORKLOG.md.
VPW2_DROP_RE = re.compile(
    r'\+|\bGrapple\b|\bReversal to\b|\b(Strong|Weak) (Strike|Attack)\b',
    re.IGNORECASE)
KOC2_SYSTEM = {'donothing', 'cover', 'getup', 'guard', 'tieup',
               'stalemate', 'breakclutch'}
KOC2_NON_MOVE_SLOTS = {'Taunt', 'Post-Match Taunt', 'Intros'}
KOC2_MOVE_ALIASES = {'stepovertoeholdfacelock': 'stf',
                     'stepovertoehold': 'stf',
                     'german': 'germansuplex'}


def norm_compact(s):
    """Lowercase alphanumeric only (side-by-side's norm)."""
    return re.sub(r'[^a-z0-9]+', '', (s or '').lower())


def canon_move(n):
    return KOC2_MOVE_ALIASES.get(norm_compact(n), norm_compact(n))


def clean_vpw2_name(n):
    """Return the cleaned VPW2 move name, or None if junk/system."""
    if not n:
        return None
    if re.fullmatch(r'\d+', n):
        return None
    if n.endswith(' attempt'):
        n = n[:-len(' attempt')]
    if VPW2_DROP_RE.search(n):
        return None
    return n


def vpw2_specials(m1d):
    """Distinct cleaned names of moves in a 'Special' VPW2 category."""
    return sorted({clean_vpw2_name(m['move_name'])
                   for m in m1d['moves']
                   if m.get('move_name') and m.get('category')
                   and 'Special' in m['category']
                   and clean_vpw2_name(m['move_name'])})


def koc2_side_info(w, koc2_moves, slot2cat):
    """Per-wrestler KoC2 summary, as in side-by-side.json's koc2 block."""
    v0 = w['variants'][0]
    resolved = set()
    taunts = system = 0
    for i, mid in enumerate(v0['moveset']):
        m = koc2_moves.get(mid)
        mname = m['en'] if m else None
        if not mname:
            continue
        if slot2cat.get(i) in KOC2_NON_MOVE_SLOTS:
            taunts += 1
            continue
        if norm_compact(mname) in KOC2_SYSTEM:
            system += 1
            continue
        resolved.add(canon_move(mname))
    specials = {s['kind']: s.get('move_en') for s in v0.get('specials', [])}
    base = v0['moveset']
    return {
        'id': w['id'],
        'promotion': (w.get('promotion') or {}).get('en'),
        'variant_count': w.get('variant_count'),
        'variants_with_different_moveset': sum(
            1 for v in w['variants'][1:] if v['moveset'] != base),
        'moves_slots': len(v0['moveset']),
        'moves_distinct': len(resolved),
        'taunt_intro_slots': taunts,
        'system_slots': system,
        'finisher': specials.get('finisher'),
        'signatures': [specials.get(f'signature{i}') for i in (1, 2, 3, 4)],
    }


# KoC2 fight_style (rosterdb variant 0) -> VPW2-style fill vocabulary.
# The doc 'style' field + fill matching use the VPW2 vocabulary everywhere
# (wrestling / shoot / combo); the raw KoC2 fight style is preserved in the
# doc for KoC2-only wrestlers (koc2_fight_style + identity_note). No KoC2
# fight style maps to VPW2 'combo' (combo-chain strikes are a VPW2 concept).
KOC2_STYLE_MAP = {'Strong Shooter': 'shoot', 'Shooter': 'shoot'}


def enumerate_wrestlers(sb, m1, rdb, koc2_moves, slot2cat):
    """Full 209-wrestler roster: phase 1 (side-by-side, as-is) + phase 2.

    Phase 2 VPW2-only: M1 slots not among the 47 phase-1 VPW2 slots (51).
    Phase 2 KoC2-only: rosterdb ids not among the 44 phase-1 KoC2 ids (111).
    Returns sb_w-style dicts with 'phase' + 'scope' attached.
    """
    out = []
    done_slots = set()
    done_koc2 = set()
    for w in sb['wrestlers']:
        w = dict(w)
        w['phase'] = 1
        w['scope'] = 'shared' if w.get('koc2') else 'pancrase'
        out.append(w)
        done_slots.add(w['vpw2']['slot'])
        if w.get('koc2'):
            done_koc2.add(w['koc2']['id'])
    for slot in sorted(m1):
        if slot in done_slots:
            continue
        _fname, d = m1[slot]
        out.append({
            'name': d['name'],
            'vpw2': {'slot': slot, 'style': d.get('style'),
                     'special_grapple_moves': vpw2_specials(d)},
            'koc2': None, 'phase': 2, 'scope': 'vpw2-only',
        })
    rdb_by_id = {w['id']: w for w in rdb['wrestlers']}
    for wid in sorted(rdb_by_id):
        if wid in done_koc2:
            continue
        w = rdb_by_id[wid]
        out.append({
            'name': w['name']['en_western'],
            'vpw2': None,
            'koc2': koc2_side_info(w, koc2_moves, slot2cat),
            'phase': 2, 'scope': 'koc2-only',
        })
    return out

# ------------------------------------------------------- pooled library
def combat_from_m1(mv):
    return {
        'damage': mv.get('damage'), 'spirit_gain': mv.get('spirit_gain'),
        'spirit_drain': mv.get('spirit_drain'),
        'attack_param': mv.get('attack_param'),
        'defense_param': mv.get('defense_param'),
        'head_damage': mv.get('head_damage'),
        'body_damage': mv.get('body_damage'),
        'arm_damage': mv.get('arm_damage'),
        'leg_damage': mv.get('leg_damage'),
        'speed_damage': mv.get('speed_damage'),
        'damage_index': mv.get('damage_index'),
        'source': 'VPW2 M1 decoded moveset',
    }


def animation_from_m1(mv):
    if not mv.get('linked'):
        return {'clip_ref': None, 'clip_file': None, 'anim_id': None,
                'file_id': None, 'clip_frames': None, 'receiver_clip': None,
                'receiver_anim_id': None, 'receiver_file_id': None,
                'timing': mv.get('toki1'),
                'note': 'M1 entry unlinked: no clip in the VPW2 anim map'}
    return {
        'clip_ref': mv.get('clip'), 'clip_file': mv.get('clip_file'),
        'anim_id': mv.get('anim_id'), 'file_id': mv.get('file_id'),
        'clip_frames': mv.get('clip_frames'),
        'receiver_clip': mv.get('recv'),
        'receiver_anim_id': mv.get('recv_anim_id'),
        'receiver_file_id': mv.get('recv_file_id'),
        'timing': mv.get('toki1'),
    }


def build_pool():
    """Build the deduped pooled library from all sources.

    Returns (pool, stats) where pool is a list of pooled-entry dicts.
    Pool keys: VPW2 (name, anim, category); KoC2 move ID; No Mercy move_id;
    2K26 (move ID, name); KoC Red/WK2 name.
    """
    pool = {}   # pool_key -> entry
    stats = Counter()

    def new_entry(pool_key, game, name_original, category, mapping,
                  source_file, clip_linked):
        ranges, situation, strength, role, bannon = mapping
        c = classify_name(name_original) if name_original else {'kind': 'other', 'flyer': False}
        raw_ranges = [tuple(r) for r in ranges] if ranges else None
        # Kind-vs-situation gate (slot-correctness fix): a pin/dive/distance
        # strike never takes a category range its kind forbids, whatever the
        # source category says. Raw ranges kept for the finisher fallback
        # in make_entry (underscore key: not serialized to pooled_library).
        if ranges:
            ranges, _chg = kind_ranges(c['kind'], name_original,
                                       [tuple(r) for r in ranges], role)
            if ranges:
                sit = situation_of_range(ranges[0])
                if sit is not None:
                    situation = sit
        e = {
            'pool_key': pool_key, 'game': game,
            'name_original': name_original,
            'display_name': None, 'library_id': None,
            'category': category, 'categories': set([category]) if category else set(),
            'ranges': [tuple(r) for r in ranges] if ranges else None,
            '_ranges_raw': raw_ranges,
            'situation': situation, 'strength': strength, 'role': role,
            'bannon_slot': bannon, 'kind': c['kind'], 'flyer': c['flyer'],
            'clip_linked': clip_linked, 'donors': [],
            'slot_evidence': {}, 'record': None,
            'source_file': source_file, 'note': '',
        }
        pool[pool_key] = e
        return e

    # ---- VPW2 (all 98 M1 files) ----
    m1 = load_m1()
    for slot in sorted(m1):
        fname, d = m1[slot]
        src_file = f'moves-m1/build/assets/moves/vpw2/{fname}'
        for mv in d['moves']:
            if mv.get('name_status') == 'unset':
                stats['vpw2_empty'] += 1
                continue
            name = mv.get('move_name')
            if name and (name in GENERIC_LABELS or name.isdigit()):
                stats['vpw2_generic_label'] += 1
                continue
            if not mv.get('linked'):
                stats['vpw2_unlinked_named'] += 1
                continue
            cat = mv.get('category')
            if name:
                key = ('VPW2', name, mv.get('anim_id'), cat)
                if key not in pool:
                    if cat not in VPW2_MAP:
                        raise KeyError(f'unmapped VPW2 category {cat!r}')
                    new_entry(key, 'VPW2', name, cat, VPW2_MAP[cat], src_file, True)
                e = pool[key]
                e['categories'].add(cat)
            else:
                # unnamed-but-real: clip linked, no name in any label source
                key = ('VPW2-UNNAMED', mv.get('menu_item'), mv.get('anim_id'))
                if key not in pool:
                    mapping = ([(0, 2), (3, 5)], 'standing strike', 'strong',
                               'move', 'stand_heavy_neutral')
                    new_entry(key, 'VPW2', None, None, mapping, src_file, True)
                    pool[key]['note'] = (
                        'Unnamed VPW2 move: real animation, no name in the '
                        'VPW2 anim map or W2 labels (menu item %s). Situation '
                        'inferred from menu position (strike slots between '
                        'Counter Kick Special / Strong Striking and Sitting '
                        'Strike / Ducking Strike).' % mv.get('menu_item'))
                e = pool[key]
                stats['vpw2_unnamed_real_instances'] += 1
            e['donors'].append({
                'wrestler': d['name'], 'wrestler_slot': slot,
                'wrestler_style': d.get('style'),
                'move_id': mv.get('move_id'), 'menu_item': mv.get('menu_item'),
                'category': cat, 'combat': combat_from_m1(mv),
                'animation': animation_from_m1(mv), 'source_file': src_file,
            })
            stats['vpw2_donor_instances'] += 1
    stats['vpw2_pool_entries'] = sum(1 for e in pool.values() if e['game'] == 'VPW2')

    # ---- KoC2 (rosterdb: all 3,022 moves; category from all variants) ----
    rdb, koc2_moves, slot2cat = load_rosterdb()
    move_cats = defaultdict(Counter)   # move id -> Counter(category)
    move_users = defaultdict(list)     # move id -> [(wrestler id, variant, slot)]
    for w in rdb['wrestlers']:
        for vi, v in enumerate(w['variants']):
            for i, mid in enumerate(v['moveset']):
                move_cats[mid][slot2cat[i]] += 1
                if vi == 0:
                    move_users[mid].append((w['id'], i))
    wname = {w['id']: w['name']['en_western'] for w in rdb['wrestlers']}
    wstyle = {}
    for w in rdb['wrestlers']:
        v0 = w['variants'][0]
        wstyle[w['id']] = (v0.get('fight_style', {}).get('en'),
                           v0.get('weight_kg'), v0.get('height_cm'))
    for mid in sorted(koc2_moves):
        m = koc2_moves[mid]
        name = m['en']
        if name in ('Do Nothing', 'Get Up') or mid == 0:
            stats['koc2_excluded_placeholder'] += 1
            continue
        cats = move_cats.get(mid)
        if cats:
            cat = cats.most_common(1)[0][0]
            mapping = koc2_mapping(cat, name)
        else:
            # in no variant's moveset: situation from the name only
            cat = None
            c = classify_name(name)
            if c['kind'] == 'strike':
                mapping = ([(0, 2), (3, 5)], 'standing strike', 'strong', 'move', 'stand_heavy_neutral')
            elif c['kind'] == 'dive':
                mapping = ([(144, 149), (238, 240)], 'top-rope dive', 'strong', 'move', 'dive_top_standing')
            elif c['kind'] == 'submission':
                mapping = ([(171, 176), (74, 81)], 'submission hold', 'submission', 'move', 'hold_ground_sub')
            elif c['kind'] == 'pin':
                mapping = ([(177, 178)], 'pin', 'strong', 'move', 'pin_cradle')
            else:
                mapping = ([(12, 22)], 'front grapple', 'strong', 'move', 'grapple_front_heavy')
            stats['koc2_no_category'] += 1
        key = ('KoC2', mid)
        e = new_entry(key, 'KoC2', name, cat, mapping,
                      'koc2-vpw2-moveside/work/koc2-rosterdb.json', False)
        if cats:
            e['categories'] = set(cats)
        e['note'] = ('KoC2 motion data + damage table undecoded (SPEC §2.1); '
                     'combat/animation null with reason (PR #165 gap-marked).')
        for wid, slot_idx in move_users.get(mid, []):
            e['donors'].append({
                'wrestler': wname[wid], 'wrestler_slot': None,
                'wrestler_koc2_id': wid,
                'wrestler_style': wstyle[wid][0],
                'move_id': mid, 'menu_item': None,
                'category': slot2cat[slot_idx],
                'koc2_slot': slot_idx, 'combat': None, 'animation': None,
                'source_file': 'koc2-vpw2-moveside/work/koc2-rosterdb.json',
            })
        stats['koc2_pool_entries'] += 1

    # ---- No Mercy (K1 by-category files) ----
    nm = load_no_mercy()
    for mid in sorted(nm):
        m = nm[mid]
        name = m['name']
        cat = m['category']
        if (name.startswith('((') or 'UNUSED' in name
                or name.strip().isdigit()
                or re.fullmatch(r'Taunt \d+', name.strip())
                or name.strip().upper() == 'NONE'):
            stats['nm_excluded_placeholder'] += 1
            continue
        mapping = nm_mapping(cat, name)
        if mapping is None:
            stats['nm_excluded_system'] += 1
            continue
        key = ('No Mercy', mid)
        e = new_entry(key, 'No Mercy', name, cat, mapping,
                      f'moves-k1/build/out/assets/moves/ik/aki/no-mercy/by-category/{slug(cat)}.json',
                      bool(m.get('attacker')))
        atk = m.get('attacker') or {}
        rcv = m.get('receiver') or {}
        anim = {
            'clip_ref': ('NM_ANIM_%s' % atk.get('file_id')) if atk.get('file_id') else None,
            'clip_file': atk.get('clip_file'),
            'anim_id': atk.get('anim_id'), 'file_id': atk.get('file_id'),
            'clip_frames': atk.get('nframes'),
            'receiver_clip': ('NM_ANIM_%s' % rcv.get('file_id')) if rcv.get('file_id') else None,
            'receiver_anim_id': rcv.get('anim_id'),
            'receiver_file_id': rcv.get('file_id'),
        }
        e['donors'].append({
            'wrestler': None, 'wrestler_slot': None, 'wrestler_style': None,
            'move_id': mid, 'menu_item': None, 'category': cat,
            'combat': None, 'animation': anim,
            'source_file': e['source_file'],
        })
        stats['nm_pool_entries'] += 1

    # ---- 2K26 (CAMMoveData named records) ----
    cam_names = load_json(CAM_NAMES)['ids']
    cam_recs = load_json(CAM_MOVES)
    rec_by_idx = {i: r for i, r in enumerate(cam_recs)}
    ev = load_slot_evidence()
    for mid in sorted(cam_names, key=lambda x: int(x)):
        recs = cam_names[mid]
        seen_names = {}
        for r in recs:
            n = (r.get('name') or '').strip()
            if not n or n == 'TBD':
                continue
            seen_names.setdefault(n, r)
        for n, r in sorted(seen_names.items()):
            key = ('2K26', int(mid), n)
            rec = rec_by_idx.get(r['rec'], {})
            ranges = None
            situation = None
            slots = sorted(ev.get(n, {}))
            if slots:
                # ranges from the evidenced slots' situations
                rs = []
                for s in slots:
                    if s in FILLABLE:
                        sit = FILLABLE[s][0]
                        for (lo, hi, st, _b, _k) in SLOT_RANGES:
                            if st == sit and (lo, hi) not in rs:
                                rs.append((lo, hi))
                if rs:
                    ranges = rs
                    situation = FILLABLE[slots[0]][0] if slots[0] in FILLABLE else None
            if ranges is None:
                c = classify_name(n)
                if c['kind'] == 'strike':
                    ranges, situation = [(0, 2), (3, 5)], 'standing strike'
                elif c['kind'] == 'dive':
                    ranges, situation = [(144, 149), (238, 240)], 'top-rope dive'
                elif c['kind'] == 'submission':
                    ranges, situation = [(171, 176), (74, 81)], 'submission hold'
                elif c['kind'] == 'pin':
                    ranges, situation = [(177, 178)], 'pin'
                else:
                    ranges, situation = [(12, 22)], 'front grapple'
                if is_2k26_taunt_fill(n):
                    ranges, situation = TAUNT_RANGES, 'taunt'
            role = 'taunt' if is_2k26_taunt_fill(n) and not any(
                w in n.lower() for w in _2K26_GENERIC_WORDS) else 'move'
            # taunt-named records that are also generic moves stay 'move'
            mapping = (ranges, situation or 'front grapple', 'strong', role,
                       'taunt_crowd' if role == 'taunt' else 'grapple_front_heavy')
            e = new_entry(key, '2K26', n, 'CAMMoveData', mapping,
                          'bakedfile02/MoveData/CAMMoveData.jsfb', False)
            e['slot_evidence'] = ev.get(n, {})
            e['record'] = {'move_id': int(mid), 'rec': r['rec'],
                           'record_hash_u64': rec.get('f3'),
                           'family_hash_u64': rec.get('f5')}
            e['note'] = ('2K26 damage/stamina live in AttackData.jsfb — NOT '
                         'pulled yet (SPEC §5 G1); clip linkage open (G4). '
                         'Combat/animation null with reason; do not invent.')
            e['wrestling_fill_ok'] = is_2k26_wrestling_fill(n)
            e['taunt_fill_ok'] = is_2k26_taunt_fill(n)
            e['donors'].append({
                'wrestler': None, 'wrestler_slot': None,
                'wrestler_style': None, 'move_id': int(mid),
                'menu_item': None, 'category': 'CAMMoveData',
                'combat': None, 'animation': None,
                'source_file': 'bakedfile02/MoveData/CAMMoveData.jsfb',
            })
            stats['2k26_pool_entries'] += 1
            if e['wrestling_fill_ok']:
                stats['2k26_wrestling_fill_ok'] += 1
            if e['taunt_fill_ok']:
                stats['2k26_taunt_fill_ok'] += 1

    # ---- KoC Red / WK2 guide moves (Pancrase 3 only) ----
    guides = load_pancrase_guides()
    for wrestler in sorted(guides):
        for m in guides[wrestler]:
            game = m['source']['game']
            name = m['display_name']
            key = (game, name)
            if key not in pool:
                cat = m['source']['category']
                mp = m['mapping_2k26']
                rng = mp.get('slot_range')
                mapping = ([tuple(rng)] if rng else None,
                           mp.get('slot_situation'), mp.get('slot_strength'),
                           mp.get('role'), mp.get('bannon_slot'))
                e = new_entry(key, game, name, cat, mapping,
                              m['source']['source_file'], False)
                e['guide_entry'] = m
            pool[key]['donors'].append({
                'wrestler': wrestler, 'wrestler_slot': None,
                'wrestler_style': 'shoot', 'move_id': None,
                'menu_item': None, 'category': m['source']['category'],
                'combat': None, 'animation': None,
                'source_file': m['source']['source_file'],
            })
            stats['guide_pool_entries'] += 1
    stats['guide_pool_entries'] = sum(
        1 for e in pool.values() if e['game'] in ('KoC Red', 'WK2'))
    stats['pool_total'] = len(pool)
    return list(pool.values()), stats


def mars_naming(pool):
    """SPEC §3: bare name if unique, source-game prefix on collisions,
    numbered within a game. Grouping is by BASE name (trailing variant
    number stripped) — so a generated "Elbow 2" never collides with an
    original "Elbow 2". Entries whose original name already carries a
    number keep it; unnumbered entries take the smallest free number.
    Assigns display_name + library_id; asserts global uniqueness."""
    by_base = defaultdict(list)
    for e in pool:
        if e['name_original']:
            by_base[norm(base_name(e['name_original']))].append(e)

    def order_key(e):
        game = e['game']
        if game == 'VPW2':
            d0 = e['donors'][0] if e['donors'] else {}
            return (d0.get('wrestler_slot') or 999,
                    d0.get('menu_item') or 999,
                    e['name_original'] or '')
        if game == 'KoC2':
            return (e['pool_key'][1],)
        if game == 'No Mercy':
            return (e['pool_key'][1],)
        if game == '2K26':
            return (e['pool_key'][1], e['pool_key'][2])
        return (e['name_original'] or '',)

    def orig_number(name):
        m = re.search(r'\s+(\d+)$', name.strip())
        return int(m.group(1)) if m else None

    for base_norm, entries in by_base.items():
        games = {e['game'] for e in entries}
        prefix = len(games) > 1
        by_game = defaultdict(list)
        for e in entries:
            by_game[e['game']].append(e)
        for game, es in by_game.items():
            pfx = f'{game} ' if prefix else ''
            # numbered originals first (they keep their numbers), then
            # unnumbered in source order
            numbered = sorted([e for e in es if orig_number(e['name_original']) is not None],
                              key=order_key)
            unnumbered = sorted([e for e in es if orig_number(e['name_original']) is None],
                                key=order_key)
            taken = set()  # display names taken in this (base, game) group
            for e in numbered:
                cand = pfx + e['name_original']
                if cand in taken:
                    # same full name twice in one game: next free number
                    n = (orig_number(e['name_original']) or 1) + 1
                    while f"{pfx}{base_name(e['name_original'])} {n}" in taken:
                        n += 1
                    cand = f"{pfx}{base_name(e['name_original'])} {n}"
                taken.add(cand)
                e['display_name'] = cand
            for e in unnumbered:
                cand = pfx + e['name_original']
                if cand not in taken:
                    taken.add(cand)
                    e['display_name'] = cand
                    continue
                # same bare name already taken: smallest free number >= 2
                n = 2
                while f"{pfx}{e['name_original']} {n}" in taken:
                    n += 1
                cand = f"{pfx}{e['name_original']} {n}"
                taken.add(cand)
                e['display_name'] = cand
            for e in es:
                e['naming'] = {
                    'collision': prefix or len(es) > 1,
                    'aka': [e['name_original']] if e['display_name'] != e['name_original'] else [],
                }
    # unnamed entries: descriptive library_id, display_name null (SPEC §3.6)
    for e in pool:
        if e['name_original'] is None:
            _g, menu_item, anim_id = e['pool_key']
            e['display_name'] = None
            e['library_id'] = f'vpw2_unnamed_{anim_id}_{menu_item}'
            e['naming'] = {'collision': False, 'aka': []}
        else:
            e['library_id'] = f"{GAME_PREFIX[e['game']]}_{slug(e['display_name'])}"
    names = [e['display_name'] for e in pool if e['display_name']]
    dup = [n for n, c in Counter(names).items() if c > 1]
    assert not dup, f'duplicate display names in pool: {dup[:10]}'
    # library_ids can still collide: slug() erases punctuation/case, so two
    # distinct display names ("Tope Con Hilo" vs "Tope con Hilo",
    # "Roundhouse-Kick 12" vs "Roundhouse Kick 12") slug alike. Disambiguate
    # deterministically with a numeric suffix.
    seen_lib = {}
    for e in sorted(pool, key=lambda x: (str(x['pool_key']))):
        lib = e['library_id']
        if lib in seen_lib:
            n = 2
            while f'{lib}_{n}' in seen_lib:
                n += 1
            e['library_id'] = f'{lib}_{n}'
        seen_lib[e['library_id']] = e
    libs = [e['library_id'] for e in pool]
    assert len(libs) == len(set(libs)), 'duplicate library_ids in pool'
    return pool

# ------------------------------------------------------- per-wrestler build
NULL_COMBAT = {
    'KoC2': {'note': 'KoC2 damage table undecoded (SPEC §2.1); do not invent values'},
    'No Mercy': {'note': 'No Mercy damage values not extracted in K1; do not invent values'},
    '2K26': {'note': 'Damage/stamina numbers live in MoveData/AttackData.jsfb — NOT pulled yet (SPEC §5 G1). Do not invent values.'},
    'KoC Red': {'note': 'FAQ/guide-only source: no extracted combat data; do not invent values (SPEC §4.1)'},
    'WK2': {'note': 'FAQ/guide-only source: no extracted combat data; do not invent values (SPEC §4.1)'},
}
NULL_ANIM = {
    'KoC2': {'note': 'KoC2 MVS motion data undecodable yet (SPEC §2.1 / PR #165 gap-marked); no clip linked'},
    'No Mercy': {'note': 'No Mercy clip linked where K1 found a receiver pair; single-performer clips have no dedicated receiver (see system-reactions/no-mercy.json)'},
    '2K26': {'clip_ref': None, 'note': '2K26 clip linkage (CAMMoveData f10/f32 sub-tables -> Animation/*.clips) is still open (SPEC §5 G4).'},
    'KoC Red': {'note': 'FAQ/guide-only source: no extracted clip data'},
    'WK2': {'note': 'FAQ/guide-only source: no extracted clip data'},
}


def make_entry(pool_e, donor, wrestler_source, flags, notes, origins,
               mapping_override=None, vpw2_extra=None):
    """Build a SPEC §4.1 move entry from a pooled entry + a donor instance."""
    game = pool_e['game']
    if mapping_override:
        ranges, situation, strength, role, bannon = mapping_override
        raw_ranges = ranges
    else:
        ranges, situation = pool_e['ranges'], pool_e['situation']
        strength, role, bannon = pool_e['strength'], pool_e['role'], pool_e['bannon_slot']
        raw_ranges = pool_e.get('_ranges_raw', ranges)
    # Kind-vs-situation gate on the FINAL ranges (the override path bypasses
    # the pool entry's already-filtered ranges, so filter here too —
    # idempotent for pool ranges). A finisher/signature/special-grapple
    # (assigned_moves_36 member) whose kind leaves no valid range falls
    # back to its raw ranges: it MUST slot (verify_doc requires
    # assigned_moves_36 entries slotted), so the closest available slot
    # beats no slot. Anything else gated out keeps a reason for the
    # unslotted list — real move, no correct 2K26 slot.
    # NOTE: new_entry runs the same gate at pool build, so a fully-gated
    # entry can arrive here with ranges ALREADY empty — the fallback and
    # the gated reason must run from raw_ranges in that case too (the
    # first version only handled non-empty ranges, which left Fujinami's
    # 'K. Yamazaki Kick Combo' and Masakado's 'KO High Kick' unslotted
    # and failed verification on the full re-run).
    kind = pool_e.get('kind')
    if kind is None and pool_e.get('name_original'):
        kind = classify_name(pool_e['name_original'])['kind']
    is_assigned36 = any(f in flags for f in ('finisher', 'signature',
                                             'vpw2_special_grapple'))
    gated_reason = None
    if ranges:
        ranges, _chg = kind_ranges(kind, pool_e.get('name_original'),
                                   [tuple(r) for r in ranges], role)
    if not ranges and raw_ranges:
        # Gated out — either here or already at pool build. Assigned36
        # members fall back to their real source slot (e.g. Fujinami's
        # 'K. Yamazaki Kick Combo', Masakado's 'KO High Kick', both VPW2
        # Front Special Grapple): the only distance-strike-in-grapple
        # placements the fixed pipeline keeps, and they are the
        # wrestler's own special moves in their real slots.
        if is_assigned36:
            ranges = [tuple(r) for r in raw_ranges]
        else:
            gated_reason = (
                f"Kind-vs-situation gate: {kind} '{pool_e.get('display_name') or pool_e.get('name_original')}' "
                f"has no correct 2K26 slot — its source ranges are all "
                f"{'grapple situations' if kind == 'strike' else 'situations its kind cannot take'} "
                f"(a distance strike cannot be done from a lockup; real "
                f"2K26 puts only grapple-position strikes in core grapple "
                f"slots). Real move, library entry, no 2K26 slot assigned.")
    if ranges:
        sit = situation_of_range(ranges[0])
        if sit is not None:
            situation = sit
    src = {
        'game': game, 'game_full': GAME_FULL[game],
        'move_name_original': pool_e['name_original'],
        'move_id': donor.get('move_id'),
        'category': donor.get('category'),
        'menu_item': donor.get('menu_item'),
        'wrestler_source': wrestler_source,
        'source_file': donor.get('source_file') or pool_e['source_file'],
        'origins': origins,
    }
    if vpw2_extra:
        src.update(vpw2_extra)
    if game == 'KoC2' and donor.get('koc2_slot') is not None:
        src['koc2_slot'] = donor['koc2_slot']
    if game == '2K26' and pool_e.get('record'):
        src['record_index'] = pool_e['record']['rec']
        src['record_hash_u64'] = pool_e['record']['record_hash_u64']
        src['family_hash_u64'] = pool_e['record']['family_hash_u64']
    combat = donor.get('combat')
    if combat is None:
        combat = dict(NULL_COMBAT.get(game, {'note': 'no combat data'}))
    anim = donor.get('animation')
    if anim is None:
        anim = dict(NULL_ANIM.get(game, {'note': 'no animation data'}))
    if game == '2K26':
        twok = {'move_id': pool_e['record']['move_id'] if pool_e.get('record') else None,
                'note': 'native 2K26 move (CAMMoveData record)'}
    else:
        twok = {'move_id': None, 'note': 'not yet matched to a 2K26 move'}
    return {
        'library_id': pool_e['library_id'],
        'display_name': pool_e['display_name'],
        'source': src,
        'naming': dict(pool_e.get('naming', {'collision': False, 'aka': []})),
        'mapping_2k26': {
            'slot_range': list(ranges[0]) if ranges else None,
            'slot_situation': situation,
            'slot_strength': strength,
            'slot': None,
            'bannon_slot': bannon,
            'role': role,
        },
        'combat': combat,
        'animation': anim,
        'twok26_equivalent': twok,
        'flags': sorted(set(flags)),
        'notes': notes,
        '_ranges': [tuple(r) for r in ranges] if ranges else None,
        '_pool_key': pool_e['pool_key'],
        '_clip': bool(pool_e['clip_linked']),
        '_kind_gated_reason': gated_reason,
    }


def make_system_entry(move_rec, slot_rec, slot, display_name, matched_note=''):
    """Build a SPEC §4.1 move entry for a FILLED SYSTEM slot.

    move_rec: the chosen 2K26 move (modal, or a matched alternate) from
    system_moves.json. slot_rec: the slot's modal record (for the
    modal_n / fill_rate in the note). display_name is already deduped
    within the doc by the caller. System entries are born slotted:
    each system slot takes exactly one entry, directly assigned.
    """
    sit, ban, kind = SYSTEM_FILLABLE[slot]
    base = move_rec['name']
    mid = move_rec['move_id']
    verified = move_rec['status'] == 'verified'
    is_matched = bool(matched_note)
    if is_matched:
        # A matched alternate is NOT the modal move: say so, and cite the
        # modal for context (the first version printed the modal's n=283
        # next to 'Powerhouse Comeback', which is wrong — 283 is Fighting
        # Spirit's count).
        src_note = (f'2K26 system slot {slot} ({sit}) — matched variant for '
                    f'this wrestler (modal: {slot_rec["name"]}, '
                    f'n={slot_rec["modal_n"]}/673)')
        origin = (f'2K26: CharMoveSetDataTable.jsfb slot {slot} matched '
                  f'variant (modal {slot_rec["name"]} n={slot_rec["modal_n"]}/673)')
        note_core = (f'System fill for 2K26 slot {slot} ({sit}): {base} is '
                     f'the matched variant for this wrestler (the modal move '
                     f'in this slot across all 673 real 2K26 movesets is '
                     f'{slot_rec["name"]}, n={slot_rec["modal_n"]}, '
                     f'{slot_rec["fill_rate"]:.0%} filled). Real 2K26 move, '
                     f'clip-linked via Bannon PR #169 '
                     f'({move_rec["status"]}).{matched_note}')
    else:
        src_note = (f'2K26 system slot {slot} ({sit}) — modal move across '
                    f'all 673 real 2K26 movesets')
        origin = (f'2K26: CharMoveSetDataTable.jsfb slot {slot} modal '
                  f'(n={slot_rec["modal_n"]}/673)')
        note_core = (f'System fill for 2K26 slot {slot} ({sit}): {base} is '
                     f'the modal move in this slot across all 673 real 2K26 '
                     f'movesets (n={slot_rec["modal_n"]}, '
                     f'{slot_rec["fill_rate"]:.0%} filled). Real 2K26 move, '
                     f'clip-linked via Bannon PR #169 '
                     f'({move_rec["status"]}).')
    anim = {
        'clip_ref': f"{move_rec['clip_file']}#motion={mid}",
        'clip_file': move_rec['clip_file'],
        'motion_id': mid,
        'linkage_status': move_rec['status'],
        'linkage_pr': 'mhvnsnt/Bannon#169',
        'note': ('Clip-linked via Bannon PR #169 (2K26 move->clip linkage: '
                 'CAMMoveData f1 == motion ID -> MotionArea .clips file). '
                 'verified = clip records parsed from an extracted file; '
                 'file-known = file named by the MotionArea range rule and '
                 'present in the bakedfile01/03 CAK catalogs, clip records '
                 'not yet extracted.'),
    }
    if verified:
        anim['clips'] = move_rec.get('clips', [])
        anim['clip_variants'] = len(move_rec.get('clips', []))
    return {
        'library_id': f'2k26_sys_{mid}_{slot}',
        'display_name': display_name,
        'source': {
            'game': '2K26', 'game_full': GAME_FULL['2K26'],
            'move_name_original': base,
            'move_id': mid,
            'category': 'CAMMoveData',
            'menu_item': None,
            'wrestler_source': src_note,
            'source_file': 'bakedfile02/MoveData/CAMMoveData.jsfb',
            'origins': [origin],
            'record_index': move_rec['record_index'],
            'record_hash_u64': move_rec['record_hash_u64'],
            'family_hash_u64': move_rec['family_hash_u64'],
        },
        'naming': {'collision': display_name != base,
                   'aka': [base] if display_name != base else []},
        'mapping_2k26': {
            'slot_range': [slot, slot],
            'slot_situation': sit,
            'slot_strength': 'system',
            'slot': slot,
            'bannon_slot': ban,
            'role': 'taunt' if kind == 'taunt' else 'move',
        },
        'combat': dict(NULL_COMBAT['2K26']),
        'animation': anim,
        'twok26_equivalent': {
            'move_id': mid,
            'note': 'native 2K26 move (CAMMoveData record) — system slot fill'},
        'flags': ['system_fill'],
        'notes': note_core,
        '_ranges': [(slot, slot)],
        '_pool_key': ('2K26-SYS', mid, slot),
        '_clip': True,
        '_kind_gated_reason': None,
    }


def strip_private(entry):
    return {k: v for k, v in entry.items() if not k.startswith('_')}


class FillIndexes:
    """Precomputed candidate indexes for the fill."""

    def __init__(self, pool):
        self.range_candidates = defaultdict(list)  # SLOT_RANGE -> [entries]
        self.taunt_candidates = []
        self.taunt_excluded = 0  # person-named / placeholder taunts, fill-barred
        self.by_slot_2k26 = defaultdict(list)  # slot -> [(entry, count)]
        # precomputed per-entry sets (fill_slot runs millions of evals)
        for e in pool:
            anims = set()
            styles = set()
            for d in e['donors']:
                a = (d.get('animation') or {}).get('anim_id')
                if a is not None:
                    anims.add((e['game'], a))
                if d.get('wrestler_style'):
                    styles.add(d['wrestler_style'])
            e['_anims'] = anims
            e['_donor_styles'] = styles
        for e in pool:
            if e['role'] == 'taunt':
                # generic taunts only: another wrestler's signature taunt
                # ("Kobashi", "Austin") never fills someone else's slots
                if is_generic_taunt(e['display_name']):
                    self.taunt_candidates.append(e)
                else:
                    self.taunt_excluded += 1
                continue
            if e['role'] != 'move' or not e['ranges']:
                continue
            if e['game'] == '2K26' and not e.get('wrestling_fill_ok'):
                continue
            for (lo, hi) in e['ranges']:
                for (slo, shi, _sit, _ban, kind) in SLOT_RANGES:
                    if kind != 'wrestling':
                        continue
                    if lo <= shi and slo <= hi:
                        self.range_candidates[(slo, shi)].append(e)
                        break
        for e in pool:
            if e['game'] != '2K26':
                continue
            for s, cnt in (e.get('slot_evidence') or {}).items():
                if s in FILLABLE:
                    self.by_slot_2k26[s].append((e, cnt))
        # static score: clip-linked first, then game order VPW2 > NM > KoC2 > 2K26
        def static(e):
            s = 30 if e['clip_linked'] else 0
            s += {'VPW2': 10, 'No Mercy': 8, 'KoC2': 5, '2K26': 0,
                  'KoC Red': 5, 'WK2': 5}.get(e['game'], 0)
            return s
        self.static = static
        for k in self.range_candidates:
            self.range_candidates[k].sort(key=lambda e: (-static(e), e['library_id']))
        self.taunt_candidates.sort(key=lambda e: (-static(e), e['library_id']))

    def range_for_slot(self, slot):
        for (lo, hi, sit, ban, kind) in SLOT_RANGES:
            if lo <= slot <= hi:
                return (lo, hi)
        return None


def allocate(entries, used):
    """Assign slots to own moves (SPEC §2.2 ranges + §2.3 strength order).

    entries: move/taunt entries with _ranges. used: set of taken slots.
    Returns (slotted, unslotted) where unslotted entries get a reason.
    """
    slottable = [e for e in entries if e['mapping_2k26']['role'] in ('move', 'taunt')
                 and e.get('_ranges')]
    slottable.sort(key=lambda e: (
        0 if ('finisher' in e['flags'] or 'signature' in e['flags']
              or 'vpw2_special_grapple' in e['flags']) else 1,
        STRENGTH_ORDER[e['mapping_2k26']['slot_strength']],
        (e['_ranges'][0][1] - e['_ranges'][0][0]),
        e['display_name'] or ''))
    unslotted = []
    for e in slottable:
        slot = None
        for (lo, hi) in e['_ranges']:
            for s in range(lo, hi + 1):
                if s in FILLABLE and s not in used:
                    slot = s
                    break
            if slot is not None:
                break
        if slot is None:
            lo, hi = e['_ranges'][0]
            unslotted.append((e, f"2K26 range {lo}-{hi} full at build; "
                                 f"library entry with Bannon slot "
                                 f"{e['mapping_2k26']['bannon_slot']}, "
                                 f"no 2K26 slot assigned"))
        else:
            used.add(slot)
            e['mapping_2k26']['slot'] = slot
    return unslotted


def fill_slot(slot, wrestler, idx, used_keys, used_anims, used_base_names):
    """Pick the best pooled fill move for one empty slot.

    Returns (entry, score, reason) or (None, 0, reason)."""
    sit, _ban, kind = FILLABLE[slot]
    rng = idx.range_for_slot(slot)
    if kind == 'taunt':
        cands = idx.taunt_candidates
    else:
        cands = idx.range_candidates.get(rng, [])
    style = wrestler['style']
    weight = wrestler.get('weight_kg') or 100
    best = None
    best_score = -1
    gated_style = 0
    gated_anim = 0
    for e in cands:
        if e['pool_key'] in used_keys:
            continue
        if e['game'] == '2K26':
            if kind == 'taunt' and not e.get('taunt_fill_ok'):
                continue
            if kind == 'wrestling' and not e.get('wrestling_fill_ok'):
                continue
        # same-animation guard: one animation per moveset
        if e['_anims'] & used_anims:
            gated_anim += 1
            continue
        # style / weight gates
        if e['flyer'] and weight > 115:
            gated_style += 1
            continue
        if style == 'shoot' and e['kind'] == 'dive' and e['flyer']:
            gated_style += 1
            continue
        score = idx.static(e)
        # pins prefer pin slots: a pin filling a ground-grapple slot is
        # allowed (least-wrong home) but loses to a real grapple there
        if e['kind'] == 'pin' and slot not in (177, 178):
            score -= 15
        # donor style match (VPW2/KoC2 donors carry their wrestler's style)
        if style in e['_donor_styles']:
            score += 10
        elif e['_donor_styles'] & {'combo', 'wrestling'} and style in ('combo', 'wrestling'):
            score += 3
        # base-name novelty: don't clutter a moveset with 5 DDT variants
        if e['name_original'] and base_name(e['name_original']).lower() not in used_base_names:
            score += 5
        # 2K26 slot evidence: this move is actually used at this slot in 2K26
        ev = (e.get('slot_evidence') or {}).get(slot)
        if ev:
            score += 20 + min(ev, 50) / 10.0
        elif e['game'] == '2K26':
            # evidence at another slot in the same range still helps
            for s2, c2 in (e.get('slot_evidence') or {}).items():
                if rng and rng[0] <= s2 <= rng[1]:
                    score += 10
                    break
        # KoC2 moves with no category evidence (name-only situation): deprioritize
        if e['game'] == 'KoC2' and not e['category']:
            score -= 10
        if score > best_score or (score == best_score and best is not None
                                  and e['library_id'] < best['library_id']):
            best, best_score = e, score
    if best is None:
        if gated_style:
            return None, 0, (f'no fitting move in pool for this style/weight '
                             f'({gated_style} candidates gated by style/weight)')
        if gated_anim:
            return None, 0, 'no fitting move in pool (candidates share animations already used)'
        return None, 0, 'no fitting move in pool for this situation'
    return best, best_score, ''

# ------------------------------------------------------- wrestler build
# Leave-empty evidence categories (slot-correctness fix, 2026-11-20).
# A wrestler's OWN moveset is the evidence for what he does: springboard
# categories prove springboards, outside-dive categories prove outside
# dives. 'Running Tope Feint' is NOT outside-dive evidence — a feint is a
# no-contact dive (SPEC §2.2). Style 'combo' is NOT flyer evidence either:
# it marks combo strikers (Vader, Giant Baba, Hashimoto), not high-flyers.
SPRING_CATS = {'Springboard Standing', 'Springboard Grounded',
               'Rope Splash Attack'}
OUTSIDE_CATS = {'Running Dive', 'Plancha', 'Apron Dive', 'Running Apron Dive',
                'Outside Dives', 'Apron Dives'}
DIVE_CATS = (SPRING_CATS | OUTSIDE_CATS |
             {'Diving Attack to Standing', 'Diving Attack to Ground',
              'Corner Splash Attack', 'Top Rope Dives', 'Running Tope Feint'})
# Taunt cap: real 2K26 fills 47.9/51 taunt slots on average (min 36,
# Nakamura; max 51). Pooled taunt fill stops at 48 total — but the three
# wake-up taunts (296-298) are EXEMPT: real 2K26 fills them for 99% of
# wrestlers (mean 2.96/3), so the cap applies to the other 48 taunt slots
# at 45 (45 + 3 wake-ups = 48).
TAUNT_CAP = 48
TAUNT_CAP_NONWAKE = 45
WAKEUP_SLOTS = (296, 297, 298)

PANCR3 = {'Masakatsu Funaki': 'funaki', 'Minoru Suzuki': 'suzuki',
          'Yoshiki Takahashi': 'takahashi'}


def build_wrestler(sb_w, ctx):
    """Build one wrestler's filled moveset doc + stats.

    ctx carries: pool indexes, m1, rosterdb, guides, before counts.
    sb_w['vpw2'] is None for KoC2-only wrestlers (phase 2): the VPW2
    sections are skipped, profile/style come from the KoC2 rosterdb
    variant 0, and the doc records that there is no VPW2 moveset.
    """
    name = sb_w['name']
    v = sb_w.get('vpw2')
    k = sb_w.get('koc2')
    pool = ctx['pool']
    idx = ctx['idx']
    m1 = ctx['m1']
    rdb = ctx['rdb']
    slot2cat = ctx['slot2cat']
    koc2_moves = ctx['koc2_moves']
    rdb_by_id = ctx['rdb_by_id']
    guides = ctx['guides']

    if v is not None:
        fname, m1d = m1[v['slot']]
        m1_file = f'moves-m1/build/assets/moves/vpw2/{fname}'
        weight = m1d.get('weight_kg')
        height = m1d.get('height_cm')
        style = v.get('style') or m1d.get('style')
        koc2_fight_style = None
    else:
        # KoC2-only: no VPW2 moveset; profile + style from rosterdb v0.
        fname, m1d, m1_file = None, None, None
        v0 = rdb_by_id[k['id']]['variants'][0]
        weight = v0.get('weight_kg')
        height = v0.get('height_cm')
        koc2_fight_style = (v0.get('fight_style') or {}).get('en')
        style = KOC2_STYLE_MAP.get(koc2_fight_style, 'wrestling')

    entries = []
    seen_keys = set()
    used_anims_own = {}   # (game, anim) -> library_id (collision log)
    anim_collisions = []
    stats = Counter()
    stats['wrestler'] = name
    stats['phase'] = sb_w.get('phase', 1)
    stats['scope'] = sb_w.get('scope', 'shared')

    def add_entry(e):
        key = e['_pool_key']
        if key in seen_keys:
            stats['dup_pool_key_skipped'] += 1
            return None
        seen_keys.add(key)
        # own-move animation collision log (same anim, different entry)
        anim = (e.get('animation') or {}).get('anim_id')
        game = e['source']['game']
        if anim is not None:
            ak = (game, anim)
            if ak in used_anims_own:
                anim_collisions.append((used_anims_own[ak], e['library_id'], ak))
            else:
                used_anims_own[ak] = e['library_id']
        entries.append(e)
        return e

    # ---- VPW2 reconciliation (skipped for KoC2-only wrestlers) ----
    if m1d is not None:
        m1_moves = m1d['moves']
        named = [m for m in m1_moves if m.get('move_name')]
        unnamed_real = [m for m in m1_moves if m.get('linked') and not m.get('move_name')]
        empty = [m for m in m1_moves if m.get('name_status') == 'unset']
        generic = [m for m in named
                   if m['move_name'] in GENERIC_LABELS or m['move_name'].isdigit()]
        real_named = [m for m in named if m not in generic]
        assert len(named) + len(unnamed_real) + len(empty) == len(m1_moves), name
        assert len(named) == len(real_named) + len(generic)
        recon = {
            'count_total': len(m1_moves),
            'count_named_entries': len(named),
            'count_named_real_entries': len(real_named),
            'count_named_distinct_names': len({m['move_name'] for m in real_named}),
            'count_distinct_pairs': len({(m['move_name'], m.get('anim_id'), m.get('category'))
                                         for m in real_named}),
            'count_clip_linked_name_unknown': len(unnamed_real),
            'count_unset': len(empty),
            'count_empty': len(empty),
            'count_generic_label': len(generic),
        }
    else:
        m1_moves = []
        named = unnamed_real = empty = generic = real_named = []
        recon = {
            'count_total': 0,
            'count_named_entries': 0,
            'count_named_real_entries': 0,
            'count_named_distinct_names': 0,
            'count_distinct_pairs': 0,
            'count_clip_linked_name_unknown': 0,
            'count_unset': 0,
            'count_empty': 0,
            'count_generic_label': 0,
        }

    # ---- own VPW2 moves (distinct by (name, anim, category)) ----
    by_key = defaultdict(list)
    for m in real_named:
        by_key[(m['move_name'], m.get('anim_id'), m.get('category'))].append(m)
    for (mname, anim, cat), ms in sorted(by_key.items(), key=lambda kv: str(kv[0])):
        pool_e = ctx['vpw2_pool'].get((mname, anim, cat))
        assert pool_e is not None, (name, mname, anim, cat)
        best = ms[0]
        flags = []
        notes = ''
        if mname in (v.get('special_grapple_moves') or []):
            flags.append('vpw2_special_grapple')
        if cat == 'Front Maximum Grapple':
            flags.append('signature')
            notes = 'VPW2 Front Maximum Grapple — finisher-tier in VPW2; flagged signature.'
        if cat == 'Running Tope Feint':
            notes = 'Feint = no-contact dive (SPEC §2.2).'
        donor = {
            'move_id': best.get('move_id'), 'menu_item': best.get('menu_item'),
            'category': cat, 'combat': combat_from_m1(best),
            'animation': animation_from_m1(best), 'source_file': m1_file,
        }
        e = make_entry(
            pool_e, donor, f'VPW2 slot {v["slot"]} ({name})', flags, notes,
            [f'VPW2: VPW2 slot {v["slot"]}'],
            vpw2_extra={'vpw2_entries': len(ms),
                        'vpw2_move_ids': [m.get('move_id') for m in ms]})
        add_entry(e)
    stats['own_vpw2'] = sum(1 for e in entries if e['source']['game'] == 'VPW2')

    # ---- own VPW2 unnamed-but-real moves ----
    for m in sorted(unnamed_real, key=lambda m: (m.get('menu_item'), m.get('anim_id'))):
        pool_e = ctx['vpw2_unnamed'].get((m.get('menu_item'), m.get('anim_id')))
        assert pool_e is not None, (name, m.get('menu_item'), m.get('anim_id'))
        donor = {
            'move_id': m.get('move_id'), 'menu_item': m.get('menu_item'),
            'category': None, 'combat': combat_from_m1(m),
            'animation': animation_from_m1(m), 'source_file': m1_file,
        }
        e = make_entry(pool_e, donor, f'VPW2 slot {v["slot"]} ({name})', [],
                       pool_e['note'], [f'VPW2: VPW2 slot {v["slot"]} (menu item {m.get("menu_item")})'])
        add_entry(e)
    stats['own_vpw2_unnamed'] = len(unnamed_real)

    # ---- own KoC2 moves (rosterdb variant 0) ----
    koc2_info = None
    profile_extra = {}
    if k:
        w = rdb_by_id[k['id']]
        v0 = w['variants'][0]
        specials = {}
        for s in v0.get('specials', []):
            kind = s['kind']
            if kind == 'finisher' or s['move'] not in specials:
                specials[s['move']] = kind
        by_mid = defaultdict(list)
        for i, mid in enumerate(v0['moveset']):
            by_mid[mid].append(i)
        for mid in sorted(by_mid):
            pool_e = ctx['koc2_pool'].get(mid)
            if pool_e is None:
                continue  # excluded placeholder (Do Nothing / Get Up)
            slots = by_mid[mid]
            cat = slot2cat[slots[0]]
            mapping = koc2_mapping(cat, pool_e['name_original'])
            flags = []
            sp = specials.get(mid)
            if sp == 'finisher':
                flags.append('finisher')
            elif sp and sp.startswith('signature'):
                flags.append('signature')
            donor = {
                'move_id': mid, 'menu_item': None, 'category': cat,
                'koc2_slot': slots[0], 'combat': None, 'animation': None,
                'source_file': 'koc2-vpw2-moveside/work/koc2-rosterdb.json',
            }
            e = make_entry(pool_e, donor,
                           f"KoC2 rosterdb id {k['id']} ({name}), variant 0",
                           flags, '', [f"KoC2: rosterdb id {k['id']}, variant 0, slots {slots}"],
                           mapping_override=mapping)
            add_entry(e)
        b = v0.get('birthday') or {}
        profile_extra = {
            'birthday': (f"{b.get('year')}-{b.get('month'):02d}-{b.get('day'):02d}"
                         if b.get('year') else None),
            'nationality': (v0.get('nationality') or {}).get('en'),
            'fight_style': (v0.get('fight_style') or {}).get('en'),
            'weight_class': (w.get('weight_class') or {}).get('en'),
        }
        koc2_info = {
            'id': k['id'],
            'promotion': (w.get('promotion') or {}).get('en'),
            'variant': 0, 'variant_count': w.get('variant_count'),
            'variants_with_different_moveset': k.get('variants_with_different_moveset'),
            'moves_slots': 285,
            'moves_distinct': k.get('moves_distinct'),
            'taunt_intro_slots': k.get('taunt_intro_slots'),
            'system_slots': k.get('system_slots'),
            'finisher': k.get('finisher'),
            'signatures': k.get('signatures'),
            'special_move_text': (v0.get('special_move_text') or {}).get('en'),
        }
    stats['own_koc2'] = sum(1 for e in entries if e['source']['game'] == 'KoC2')
    if koc2_info:
        stats['koc2_id'] = koc2_info['id']
        stats['koc2_moves_distinct'] = koc2_info['moves_distinct']
        stats['koc2_taunt_intro'] = koc2_info['taunt_intro_slots']
        stats['koc2_system'] = koc2_info['system_slots']
        stats['koc2_variants_differ'] = koc2_info['variants_with_different_moveset']
        stats['koc2_variant_count'] = koc2_info['variant_count']

    # ---- Pancrase 3: KoC Red / WK2 guide moves (reuse existing entries) ----
    if name in guides:
        for g in guides[name]:
            game = g['source']['game']
            pool_e = ctx['guide_pool'].get((game, g['display_name']))
            assert pool_e is not None, (name, game, g['display_name'])
            donor = {
                'move_id': None, 'menu_item': None,
                'category': g['source']['category'],
                'combat': None, 'animation': None,
                'source_file': g['source']['source_file'],
            }
            e = make_entry(pool_e, donor, g['source']['wrestler_source'],
                           g.get('flags', []), g.get('notes', ''),
                           list(g['source'].get('origins', [])))
            add_entry(e)
    stats['own_guides'] = sum(1 for e in entries
                              if e['source']['game'] in ('KoC Red', 'WK2'))
    stats['own_total'] = len(entries)

    # ---- slot own moves ----
    used = set()
    unslotted = []  # (entry, reason)
    unslotted += [(e, r) for e, r in allocate(entries, used)]
    _already_unslotted = {id(e) for e, _r in unslotted}
    for e in entries:
        if e['mapping_2k26']['slot'] is not None:
            continue
        if id(e) in _already_unslotted:
            continue
        role = e['mapping_2k26']['role']
        if role == 'reversal':
            unslotted.append((e, 'SPEC §2.2: reversal/counter categories take no 2K26 slot (library-only)'))
        elif role == 'combo':
            unslotted.append((e, 'SPEC §2.2: combo strikes feed the combo-linker system, not 2K26 slots'))
        elif role == 'double_team':
            unslotted.append((e, 'Tag-team move; 2K26 tag slots (~180) left empty per fill rules (library-only)'))
        elif role == 'hidden':
            unslotted.append((e, 'KoC2 Hidden Move (unlockable); library-only per SPEC §2.2 (finisher-tier hidden moves are in assigned_moves_36)'))
        elif role == 'setup':
            unslotted.append((e, 'KoC2 Clutch Setting (grapple-setup parameter, not a move); library-only per SPEC §2.2'))
        elif role == 'catch':
            unslotted.append((e, 'KoC2 Catch move; 2K26 has no catch slot (library-only)'))
        elif role == 'intro':
            unslotted.append((e, 'Entrance/intro animation; 2K26 entrance slots 299-307 left empty per fill rules'))
        elif role == 'system':
            unslotted.append((e, 'System/evasion move; no 2K26 moveset slot (library-only)'))
        elif role == 'move':
            # Kind-gated out of every range (e.g. a distance strike whose
            # only ranges are grapple situations): real move, no correct
            # 2K26 slot — library entry, not a wrong slot.
            unslotted.append((e, e.get('_kind_gated_reason') or
                              'No 2K26 slot after the kind-vs-situation gate (library-only)'))
    stats['own_slotted'] = sum(1 for e in entries if e['mapping_2k26']['slot'] is not None)

    # ---- leave-empty evidence (slot-correctness fix, 2026-11-20) ----
    # Real 2K26 leaves slots empty when the wrestler doesn't do that kind of
    # move (verified across all 663 real movesets — see WORKLOG):
    # flyer ranges 150-168 mean 4.4/15 filled, 34% of wrestlers at zero;
    # top-rope grapple 35-37 + avalanche 42-44 empty for ~80%; taunts mean
    # 47.9/51. These rules gate POOLED fill only — a wrestler's OWN moves
    # always slot (they are real moves from his own games).
    own_spring = sum(1 for e in entries
                     if (e['source'].get('category') or '') in SPRING_CATS)
    own_outside = sum(1 for e in entries
                      if (e['source'].get('category') or '') in OUTSIDE_CATS)
    own_dive = sum(1 for e in entries
                   if (e['source'].get('category') or '') in DIVE_CATS)
    own_taunts = sum(1 for e in entries
                     if e['mapping_2k26']['role'] == 'taunt'
                     and e['mapping_2k26']['slot'] is not None
                     and e['mapping_2k26']['slot'] not in WAKEUP_SLOTS)

    # ---- pooled fill ----
    wrestler = {'style': style, 'weight_kg': weight}
    used_keys = {e['_pool_key'] for e in entries}
    used_anims = set()
    for e in entries:
        a = (e.get('animation') or {}).get('anim_id')
        if a is not None:
            used_anims.add((e['source']['game'], a))
    used_base = {base_name(e['display_name']).lower()
                 for e in entries if e['display_name']}
    built_moves = []
    unfilled = []
    taunts_filled = own_taunts
    for slot in sorted(FILLABLE):
        if slot in used:
            continue
        # Leave-empty rules (evidence above): skip the slot by design when
        # the wrestler has no evidence for that kind of move.
        skip = None
        if 35 <= slot <= 37:
            skip = ('top-rope grapple range: no pooled fill — real 2K26 '
                    'leaves it empty for 80% of wrestlers (own moves only)')
        elif 42 <= slot <= 44:
            skip = ('avalanche range: no pooled fill — real 2K26 leaves it '
                    'empty for 81% of wrestlers (own moves only)')
        elif 150 <= slot <= 160 and own_spring == 0:
            skip = ('no springboard evidence in own moveset (real 2K26: '
                    '59% of wrestlers have no springboard moves)')
        elif 163 <= slot <= 168:
            if own_outside == 0:
                skip = 'no outside-dive evidence in own moveset'
            elif (weight or 100) > 115:
                skip = (f'heavyweight ({weight} kg): no pooled outside dives')
            elif style == 'shoot':
                skip = 'shoot style: no pooled outside dives'
        elif 138 <= slot <= 149 and own_dive == 0:
            skip = ('no dive evidence in own moveset (real 2K26: 15% of '
                    'wrestlers have no dives)')
        elif (FILLABLE[slot][2] == 'taunt' and slot not in WAKEUP_SLOTS
                and taunts_filled >= TAUNT_CAP_NONWAKE):
            skip = (f'taunt cap {TAUNT_CAP_NONWAKE} non-wake-up '
                    f'(+ 3 wake-ups = {TAUNT_CAP} total; real 2K26 mean 47.9/51)')
        if skip is not None:
            unfilled.append({'slot': slot, 'situation': FILLABLE[slot][0],
                             'reason': skip})
            continue
        pool_e, score, reason = fill_slot(slot, wrestler, idx, used_keys,
                                          used_anims, used_base)
        if pool_e is None:
            sit = FILLABLE[slot][0]
            unfilled.append({'slot': slot, 'situation': sit, 'reason': reason})
            continue
        # best donor: same VPW2 style first, then first donor
        donor = None
        for d in pool_e['donors']:
            if d.get('wrestler_style') == style:
                donor = d
                break
        if donor is None:
            donor = pool_e['donors'][0]
        if donor.get('wrestler'):
            wsrc = (f"{pool_e['game']} ({donor['wrestler']}) — pooled fill")
        else:
            wsrc = f"{pool_e['game']} move list — pooled fill"
        sit = FILLABLE[slot][0]
        e = make_entry(pool_e, donor, wsrc, ['pooled_fill'],
                       f'Pooled fill for 2K26 slot {slot} ({sit}): matched '
                       f'to the slot situation and the wrestler style '
                       f'({style}) from the pooled library; real move from '
                       f'{pool_e["game"]}, not invented.',
                       [f"{pool_e['game']}: pooled fill (donor: "
                        f"{donor.get('wrestler') or pool_e['game'] + ' move list'})"])
        e['mapping_2k26']['slot'] = slot
        used.add(slot)
        used_keys.add(pool_e['pool_key'])
        used_anims |= pool_e['_anims']
        if e['display_name']:
            used_base.add(base_name(e['display_name']).lower())
        entries.append(e)
        if FILLABLE[slot][2] == 'taunt' and slot not in WAKEUP_SLOTS:
            taunts_filled += 1
        built_moves.append({
            'library_id': e['library_id'],
            'display_name': e['display_name'],
            'source_game': pool_e['game'],
            'slot': slot,
            'situation': sit,
            'donor': donor.get('wrestler') or pool_e['game'],
            'clip_linked': bool(pool_e['clip_linked']),
        })
    stats['fill_moves'] = len(built_moves)
    stats['fill_clip_linked'] = sum(1 for b in built_moves if b['clip_linked'])
    stats['unfilled_fillable'] = len(unfilled)

    # ---- system fill (Mars's directive 2026-11-20) ----
    # The 50 SYSTEM_RANGES slots take their modal 2K26 move each
    # (system_moves.json). Two matched variants: heavyweights get the
    # Powerhouse Comeback at 195, athletic divers get Kip Up at 196.
    # Display names are deduped within the doc (the same 2K26 move fills
    # several slots: ID 17600 in 7 taunt slots, 29000 in 3 idle slots,
    # 29300 in 2 entrance slots) by the usual numbering rule.
    sys_moves = ctx['system_moves']
    sys_used_names = {e['display_name'] for e in entries if e['display_name']}
    sys_n = 0
    sys_verified = 0
    for slot in sorted(SYSTEM_FILLABLE):
        slot_rec = sys_moves['slots'][str(slot)]
        move_rec = slot_rec
        matched = ''
        if slot == 195 and (weight or 100) > 115:
            move_rec = sys_moves['alternates']['195_heavy']
            matched = (' Matched variant: heavyweight (>115 kg) gets the '
                       'Powerhouse Comeback instead of the modal Fighting '
                       'Spirit Comeback.')
        elif slot == 196 and own_dive > 0 and (weight or 100) <= 100:
            move_rec = sys_moves['alternates']['196_athletic']
            matched = (' Matched variant: athletic diver (own dive moves, '
                       '<=100 kg) gets Kip Up instead of the modal Normal '
                       'get-up.')
        base = move_rec['name']
        disp = base
        n = 2
        while disp in sys_used_names:
            disp = f'{base} {n}'
            n += 1
        sys_used_names.add(disp)
        entries.append(make_system_entry(move_rec, slot_rec, slot, disp,
                                         matched))
        sys_n += 1
        if move_rec['status'] == 'verified':
            sys_verified += 1
    stats['system_moves'] = sys_n
    stats['system_clip_verified'] = sys_verified

    # ---- shape assembly ----
    slots = [{'slot': e['mapping_2k26']['slot'], 'move_id': e['library_id'],
              'source_category': e['source']['category'],
              'bannon_slot': e['mapping_2k26']['bannon_slot']}
             for e in entries if e['mapping_2k26']['slot'] is not None]
    slots.sort(key=lambda s: s['slot'])
    clip_linked = sum(1 for e in entries
                      if e['mapping_2k26']['slot'] is not None
                      and e.get('animation') and e['animation'].get('clip_ref'))
    by_flag = defaultdict(list)
    for e in entries:
        if 'finisher' in e['flags']:
            by_flag['finisher'].append(e)
        elif 'signature' in e['flags']:
            by_flag['signature'].append(e)
        elif 'vpw2_special_grapple' in e['flags']:
            by_flag['special'].append(e)
    assigned36 = []
    for kind in ('finisher', 'signature', 'special'):
        for e in sorted(by_flag[kind], key=lambda x: x['display_name'] or ''):
            if len(assigned36) >= 36:
                break
            assigned36.append({
                'move_id': e['library_id'], 'display_name': e['display_name'],
                'kind': kind,
                'note': 'f2 vector index assigned at library build'})
    combo_linkers = [{'move_id': e['library_id'],
                      'display_name': e['display_name'],
                      'source_category': e['source']['category'],
                      'note': 'VPW2 combo-chain strike; feeds Bannon combo chains (SPEC §2.2)'}
                     for e in entries if e['mapping_2k26']['role'] == 'combo']
    unslotted_list = [{'move_id': e['library_id'],
                       'display_name': e['display_name'],
                       'role': e['mapping_2k26']['role'], 'reason': r}
                      for e, r in unslotted]
    counts = Counter(e['source']['game'] for e in entries)
    slotted_counts = Counter(e['source']['game'] for e in entries
                             if e['mapping_2k26']['slot'] is not None)
    # variation capacity: clip-linked variants available to this wrestler
    own_clip = sum(1 for e in entries
                   if e['source']['game'] in ('VPW2', 'No Mercy')
                   and e.get('animation') and e['animation'].get('clip_ref')
                   and 'pooled_fill' not in e['flags'])
    pooled_clip_avail = 0
    for e in pool:
        if not e['clip_linked'] or e['role'] != 'move':
            continue
        if e['flyer'] and (weight or 100) > 115:
            continue
        if style == 'shoot' and e['kind'] == 'dive' and e['flyer']:
            continue
        pooled_clip_avail += 1
    stats['own_clip_variants'] = own_clip
    stats['pooled_clip_variants_available'] = pooled_clip_avail
    stats['anim_collisions_own'] = len(anim_collisions)

    # ---- profile / doc ----
    if name in PANCR3:
        before = ctx['before'][name]
        profile = before['profile']
        promotion = 'Pancrase'
        identity_note = before.get('identity_note', '')
        koc2_status = before.get('koc2_status', '')
    else:
        profile = {'height_cm': height, 'weight_kg': weight}
        if profile_extra.get('birthday'):
            profile['birthday'] = profile_extra['birthday']
        if profile_extra.get('nationality'):
            profile['from'] = profile_extra['nationality']
        promotion = (koc2_info or {}).get('promotion') or 'VPW2 roster'
        if v is None:
            identity_note = (
                f'KoC2-only wrestler (no VPW2 moveset); KoC2 fight style '
                f'{koc2_fight_style} mapped to Bannon fill style {style}.')
        else:
            identity_note = ''
        koc2_status = (f"KoC2 moveset present (rosterdb id {koc2_info['id']}, "
                       f"variant 0, {koc2_info['moves_distinct']} distinct moves)."
                       if koc2_info else
                       'No KoC2 moveset in the KoC2 rosterdb moveset set '
                       '(155 wrestlers).')
    # ---- sources list (VPW2 lines only for wrestlers with a VPW2 moveset) ----
    sources_list = []
    if v is not None:
        if sb_w.get('phase', 1) == 1:
            # phase-1 VPW2 blocks come from side-by-side.json; phase-2
            # VPW2 blocks are derived from the M1 file directly (next line)
            sources_list.append(
                'koc2-vpw2-moveside/side-by-side.json (VPW2 names + categories)')
        sources_list.append(
            f'bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/{fname} '
            '(VPW2 combat + animation data, W2 ROM-verified crack)')
    sources_list.append(
        'koc2-vpw2-moveside/work/koc2-rosterdb.json (KoC2 movesets, variant 0)'
        if koc2_info else
        'koc2-vpw2-moveside/work/koc2-rosterdb.json (no KoC2 moveset for this wrestler)')
    sources_list += [
        'moveset-library-2k/SPEC.md §2.2/§3/§4 (slot ranges, naming, entry format)',
        'moveset-library-2k/work/vm-data/slot_topmoves.json (per-slot situation evidence)',
        'moveset-fill/fill_movesets.py (fill pipeline) + pooled_library.json',
    ]
    if name in PANCR3:
        sources_list += [
            'KoC Red FAQ v5.0 (Jerrold Ng, Neoseeker) — specials + finishers',
            'Wrestle Kingdom 2 character guide (American Balloon, SuperCheats) — finishers',
            'moveset-library-2k/pancrase/pancrase-SOURCES.md (full citations for every appearance)',
        ]

    doc = {
        'format': 'moveset-library-2k wrestler moveset entry (SPEC.md §4.2) v2',
        'format_note': ('Move entries follow SPEC §4.1 (library_id, '
                        'display_name, source, naming, mapping_2k26, combat, '
                        'animation, twok26_equivalent). Display names use '
                        'Mars naming globally (SPEC §3): bare if unique '
                        'across all sources, source-game prefix on '
                        'collisions, numbered within a game. Own-game moves '
                        'in their real slots first; remaining fillable slots '
                        'filled from the pooled library (flagged '
                        'pooled_fill) — real moves only, every move cited to '
                        'its source game + record. Unnamed VPW2 moves have '
                        'display_name null per SPEC §3 rule 6. Slot '
                        'correctness (2026-11-20 fix): a move\'s KIND gates '
                        'its slots (pins to pin/ground-grapple slots, dives '
                        'to dive slots, distance strikes out of grapple '
                        'slots), and slots stay empty by design when the '
                        'wrestler has no evidence for that kind of move '
                        '(flyer ranges, top-rope grapple, avalanche; taunts '
                        'capped at 48) — the way real 2K26 movesets leave '
                        'slots empty. System slots (2026-11-20): the 50 '
                        'system slots take their modal 2K26 move each '
                        '(flagged system_fill), clip-linked via Bannon PR '
                        '#169.'),
        'wrestler': name,
        'char_id_2k26': None,
        'promotion': promotion,
        'style': style,
        'profile': profile,
        'identity_note': identity_note,
        'koc2_status': koc2_status,
        'source_moveset': {
            'game': ('VPW2+KoC2' if (v is not None and koc2_info)
                     else ('VPW2' if v is not None else 'KoC2')),
            'game_full': ('Virtual Pro Wrestling 2 (Nintendo 64, 2000) + '
                          'King of Colosseum II (PlayStation 2, 2004)'
                          if (v is not None and koc2_info)
                          else (GAME_FULL['VPW2'] if v is not None else GAME_FULL['KoC2'])),
            'slot': v['slot'] if v is not None else None,
            'style': style,
            'moves_total': m1d['counts']['moves_total'] if m1d is not None else None,
            'moves_linked': m1d['counts']['moves_linked'] if m1d is not None else None,
            'moves_unlinked': m1d['counts']['moves_unlinked'] if m1d is not None else None,
            'moves_named_distinct': recon['count_named_distinct_names'],
            'moves_named_distinct_pairs': recon['count_distinct_pairs'],
            'moveset_file_id': m1d.get('moveset_file_id') if m1d is not None else None,
            'm1_file': f'{m1_file} (VPW2 slot {v["slot"]})' if v is not None else None,
            'vpw2_special_grapples': (v.get('special_grapple_moves') or []
                                      if v is not None else []),
            'koc2': koc2_info,
            'other_sources': {
                'koc_red_edits': (['Normal Edit', 'Extra Edit'] if name == 'Masakatsu Funaki'
                                  else (['(single edit)'] if name == 'Minoru Suzuki'
                                        else (['Normal Edit', 'Extra Edit'] if name == 'Yoshiki Takahashi' else None))),
                'wk2': ('finishers from the WK2 character guide'
                        if name in ('Masakatsu Funaki', 'Minoru Suzuki') else None),
            },
            'counts': {
                'total_distinct_moves': len(entries),
                'own_moves': stats['own_total'],
                'pooled_fill_moves': stats['fill_moves'],
                'from_vpw2': counts.get('VPW2', 0),
                'from_koc2': counts.get('KoC2', 0),
                'from_no_mercy': counts.get('No Mercy', 0),
                'from_2k26': counts.get('2K26', 0),
                'from_koc_red_faq': counts.get('KoC Red', 0),
                'from_wk2_guide': counts.get('WK2', 0),
                'slotted_from_vpw2': slotted_counts.get('VPW2', 0),
                'slotted_from_koc2': slotted_counts.get('KoC2', 0),
                'slotted_from_no_mercy': slotted_counts.get('No Mercy', 0),
                'slotted_from_2k26': slotted_counts.get('2K26', 0),
                'slotted_from_koc_red': slotted_counts.get('KoC Red', 0),
                'slotted_from_wk2': slotted_counts.get('WK2', 0),
            },
        },
        'moves': [strip_private(e) for e in
                  sorted(entries, key=lambda x: (x['display_name'] or '~~~').lower())],
        'moveset_2k26_shape': {
            'slots_total': 358,
            'slots_assigned': len(slots),
            'slots_clip_linked': clip_linked,
            'slots': slots,
            'assigned_moves_36': assigned36,
            'combo_linkers': combo_linkers,
            'paybacks': [],
            'unslotted': unslotted_list,
            'unfilled_slots': unfilled,
            'slot_assignment_rule': ('SPEC §2.2 category ranges + §2.3 '
                'strength order (weak < strong < special < finisher), '
                'finishers/signatures first, overflow ranges per category. '
                'Slot→situation map derived from SPEC §1.4 + '
                'slot_topmoves.json (see fill_movesets.py SLOT_RANGES). '
                'Own-game moves slotted first; remaining fillable slots '
                'filled from the pooled library matched to slot situation + '
                'wrestler style/weight. Kind-vs-situation gate: pins take '
                'pin/ground-grapple slots only, dives take dive slots only '
                '(sentons also ground-strike slots), distance strikes never '
                'take grapple slots (Break-pattern clutch moves exempt). '
                'Leave-empty rules: top-rope grapple (35-37) + avalanche '
                '(42-44) take no pooled fill; flyer ranges (150-168) + '
                'dives (138-149) take pooled fill only with evidence in the '
                'wrestler\'s own moveset (shooters/heavyweights get no '
                'pooled outside dives); taunts capped at 48 (45 + 3 '
                'wake-ups). System fill: the 50 SYSTEM_RANGES slots take '
                'their modal 2K26 move each (system_moves.json, clip-linked '
                'via Bannon PR #169; heavyweights get Powerhouse Comeback '
                'at 195, athletic divers Kip Up at 196). The other 73 '
                'system/unused/unknown slots stay empty by design (never '
                'filled in real 2K26, <50% filled, or wrestler-specific '
                'with no clear modal).'),
            'note': ('Reversals take no slot (SPEC §2.2). Combo strikes go '
                     'to combo_linkers. Finishers/signatures are also listed '
                     'in assigned_moves_36 (f2 vector). Pooled-fill moves '
                     'carry the pooled_fill flag. Paybacks are empty: no '
                     'source data (2K26 paybacks are system moves).'),
        },
        'vpw2_unnamed_slots': {
            'count_total': recon['count_total'],
            'count_named_entries': recon['count_named_entries'],
            'count_named_real_entries': recon['count_named_real_entries'],
            'count_named_distinct_names': recon['count_named_distinct_names'],
            'count_distinct_pairs': recon['count_distinct_pairs'],
            'count_unset': recon['count_unset'],
            'count_empty': recon['count_empty'],
            'count_clip_linked_name_unknown': recon['count_clip_linked_name_unknown'],
            'count_generic_label': recon['count_generic_label'],
            'generic_label_entries': [
                {'label': mv.get('move_name'), 'category': mv.get('category'),
                 'menu_item': mv.get('menu_item'), 'anim_id': mv.get('anim_id'),
                 'clip_frames': mv.get('clip_frames'), 'linked': mv.get('linked')}
                for mv in generic],
            'note': ('VPW2 reconciliation: total = named entries + '
                     'clip-linked-name-unknown + unset/empty. Generic-label '
                     'entries (numeric labels, menu text) hold real '
                     'animations but no proper move name — not library '
                     'entries until named from clip inspection. The '
                     'clip-linked-name-unknown moves ARE library entries '
                     'with display_name null (SPEC §3 rule 6).'
                     if v is not None else
                     'No VPW2 moveset: this wrestler is KoC2-only (not in '
                     'VPW2), so there is no VPW2 reconciliation.'),
        },
        'built_moves': built_moves,
        'built_moves_note': ('Pooled-fill moves: real moves from the pooled '
                             'library (VPW2/KoC2/No Mercy/2K26), matched to '
                             'the slot situation and the wrestler style. '
                             'Nothing invented; every fill move is cited to '
                             'its source game + donor record.'),
        'sources': sources_list,
    }
    if v is None:
        # KoC2-only wrestlers: keep the raw KoC2 fight style on the doc
        # (the 'style' field carries the mapped VPW2-vocabulary value).
        doc['koc2_fight_style'] = koc2_fight_style
    stats['moves_total'] = len(entries)
    stats['slots_assigned'] = len(slots)
    stats['slots_clip_linked'] = clip_linked
    stats['assigned36'] = len(assigned36)
    stats['unslotted'] = len(unslotted_list)
    for g, c in counts.items():
        stats[f'moves_{slug(g)}'] = c
    for g, c in slotted_counts.items():
        stats[f'slotted_{slug(g)}'] = c
    return doc, stats, anim_collisions

# ------------------------------------------------------- verification
def verify_doc(doc):
    """Assert a built moveset doc is internally consistent. Returns errors."""
    errors = []
    name = doc['wrestler']
    moves = doc['moves']
    names = [m['display_name'] for m in moves if m['display_name']]
    if len(names) != len(set(names)):
        dup = [n for n, c in Counter(names).items() if c > 1]
        errors.append(f'duplicate display names: {dup[:5]}')
    libs = [m['library_id'] for m in moves]
    if len(libs) != len(set(libs)):
        errors.append('duplicate library_ids')
    for m in moves:
        if m['display_name'] == 'TBD':
            errors.append(f"TBD display name: {m['library_id']}")
        if not m['source'].get('game') or not m['source'].get('source_file'):
            errors.append(f"missing source: {m['library_id']}")
        if m['display_name'] is None and m['source']['game'] != 'VPW2':
            errors.append(f"null display name on non-VPW2 move: {m['library_id']}")
    shape = doc['moveset_2k26_shape']
    slots = shape['slots']
    by_lib = {m['library_id']: m for m in moves}
    seen = set()
    for s in slots:
        if s['slot'] in seen:
            errors.append(f"duplicate slot {s['slot']}")
        seen.add(s['slot'])
        if s['slot'] not in FILLABLE and s['slot'] not in SYSTEM_FILLABLE:
            errors.append(f"slot {s['slot']} is not a fillable slot")
        if s['move_id'] not in by_lib:
            errors.append(f"slot {s['slot']} move {s['move_id']} missing from moves[]")
        elif by_lib[s['move_id']]['mapping_2k26']['slot'] != s['slot']:
            errors.append(f"slot mismatch for {s['move_id']}")
    if shape['slots_assigned'] != len(slots):
        errors.append('slots_assigned != len(slots)')
    cl = sum(1 for m in moves
             if m['mapping_2k26']['slot'] is not None
             and (m.get('animation') or {}).get('clip_ref'))
    if cl != shape['slots_clip_linked']:
        errors.append(f"slots_clip_linked {shape['slots_clip_linked']} != recomputed {cl}")
    for a in shape['assigned_moves_36']:
        if a['move_id'] not in by_lib:
            errors.append(f"assigned_moves_36 {a['move_id']} missing")
    unslotted_ids = set()
    for u in shape['unslotted']:
        if u['move_id'] not in by_lib:
            errors.append(f"unslotted {u['move_id']} missing")
        elif by_lib[u['move_id']]['mapping_2k26']['slot'] is not None:
            errors.append(f"slotted move listed unslotted: {u['move_id']}")
        unslotted_ids.add(u['move_id'])
    slotted_ids = {s['move_id'] for s in slots}
    for a in shape['assigned_moves_36']:
        if a['move_id'] in by_lib and a['move_id'] not in slotted_ids:
            # legitimately unslotted only if the move's role takes no 2K26
            # slot (reversal/system/combo/double_team/intro) — e.g. Gedo's
            # signature Complete Shot is a KoC2 reversal-category move
            role = by_lib[a['move_id']]['mapping_2k26']['role']
            if role in ('move', 'taunt'):
                errors.append(f"assigned_moves_36 {a['move_id']} unslotted "
                              f"but role is {role}")
    for m in moves:
        if (m['library_id'] not in slotted_ids
                and m['library_id'] not in unslotted_ids):
            errors.append(f"move neither slotted nor unslotted: {m['library_id']}")
    if len(shape['assigned_moves_36']) > 36:
        errors.append('assigned_moves_36 over 36')
    return errors


# ------------------------------------------------------- report
def pool_to_json(pool):
    """Serialize the pooled library (donors capped at 12 per entry)."""
    out = []
    for e in sorted(pool, key=lambda x: (x['game'], x['display_name'] or '~~~')):
        d = {k: v for k, v in e.items() if not k.startswith('_')}
        d['pool_key'] = list(e['pool_key'])
        d['categories'] = sorted(e['categories'])
        d['ranges'] = [list(r) for r in e['ranges']] if e['ranges'] else None
        d['slot_evidence'] = {str(k): v for k, v in
                              sorted((e.get('slot_evidence') or {}).items())}
        d['donor_count'] = len(e['donors'])
        d['donors'] = e['donors'][:12]
        out.append(d)
    return out


def write_report(stats_list, pool_stats, pool, verify_errors,
                 koc2_no_moveset, out_path):
    n = len(stats_list)
    tot_moves = sum(s['moves_total'] for s in stats_list)
    tot_slots = sum(s['slots_assigned'] for s in stats_list)
    tot_clip = sum(s['slots_clip_linked'] for s in stats_list)
    tot_fill = sum(s['fill_moves'] for s in stats_list)
    tot_unfilled = sum(s['unfilled_fillable'] for s in stats_list)
    tot_sys = sum(s.get('system_moves', 0) for s in stats_list)
    tot_sys_ver = sum(s.get('system_clip_verified', 0) for s in stats_list)
    # naming stats
    changed = prefixed = numbered = 0
    for e in pool:
        if not e['name_original']:
            continue
        base = (f"{e['game']} {e['name_original']}"
                if e['display_name'].startswith(e['game'] + ' ')
                else e['name_original'])
        if e['display_name'] != e['name_original']:
            changed += 1
        if e['display_name'].startswith(e['game'] + ' '):
            prefixed += 1
        if e['display_name'] != base:
            numbered += 1
    p1 = [s for s in stats_list if s.get('phase') == 1]
    p2v = [s for s in stats_list if s.get('scope') == 'vpw2-only']
    p2k = [s for s in stats_list if s.get('scope') == 'koc2-only']
    vpw2_scopes = [s for s in stats_list
                   if s.get('scope') in ('shared', 'pancrase', 'vpw2-only')]
    koc2_scopes = [s for s in stats_list if s.get('koc2_id') is not None]
    L = []
    A = L.append
    A('# Moveset Fill — FILL-REPORT (phases 1 + 2)\n')
    A('Mars ordered 2026-11-20 ~10:09: FILL IN ALL the movesets. The Pancrase '
      'movesets (38/358 slotted) were ~10% of a real WWE 2K26 moveset.\n')
    A('## Scope\n')
    A(f'- **{n} wrestlers** built in this run: **{len(p1)} phase 1** (the 47 '
      'keys of `side-by-side.json["wrestlers"]` — 44 compared + the Pancrase '
      '3, who are already counted in the 47) + **'
      f'{len(p2v) + len(p2k)} phase 2** (**{len(p2v)} VPW2-only** + '
      f'**{len(p2k)} KoC2-only**).\n')
    A('- Phase-1 scope correction (established in phase 1): the task brief '
      'said "50" (47 + Pancrase 3), but Funaki / Suzuki / Takahashi are the '
      '3 without KoC2 movesets inside the 47, so the unique phase-1 scope is '
      '**47**, not 50. No wrestler was skipped; the 3 are built from their '
      'existing JSONs and expanded, per the brief.\n')
    A('- Phase-2 enumeration (exact, from the games\' own data): VPW2-only '
      '= the 98 M1 decoded movesets minus the 47 phase-1 VPW2 slots = **51**; '
      'KoC2-only = the 155 rosterdb wrestlers (all with movesets) minus the '
      '44 phase-1 KoC2 ids = **111**. Variant 0 only, same as phase 1. '
      'VPW2 special grapples and KoC2 summary fields for phase-2 wrestlers '
      'are derived by replicating '
      '`koc2-vpw2-moveside/work/build_side_by_side.py` verbatim — verified '
      'to reproduce side-by-side.json exactly for all 47 phase-1 wrestlers '
      '(see WORKLOG.md).\n')
    A(f'- KoC2 entries with no moveset data: **{len(koc2_no_moveset)}** of '
      'the 363 names in the romanized KoC2 roster '
      '(`koc2-english/data/koc2-roster-romanized.json`) match no rosterdb '
      'wrestler by Japanese name — listed below; no movesets invented for '
      'them. (8 rosterdb wrestlers are absent from that romanized list, so '
      '363 − 155 = 208 is NOT the right count: 147 of the 363 match rosterdb '
      'by JP name, 216 do not.)\n')
    A('- Target: ~the 2K26 average (~233 slots, ~65% of 358) with REAL moves '
      'only. No invented moves, no invented combat/animation values.\n')
    A('\n## The slot map (derived, not guessed)\n')
    A('- Fillable: **285 slots = 184 wrestling + 51 taunt + 50 system**. '
      'Wrestling ranges derived from SPEC §1.4 + `slot_topmoves.json` (top '
      'assigned moves per slot across all 673 2K26 wrestlers); see '
      '`SLOT_RANGES` in `fill_movesets.py`. System ranges (`SYSTEM_RANGES`) '
      'are the 50 slots real 2K26 fills for >=50% of wrestlers with a clear '
      'modal move — reversals, evasion (Drop Down / Leapfrog), tag-team '
      '(stereo/aided/dual), ring in/out, rope climb, comeback, get-up, '
      'apron dive, barricade/ladder/table environment, idle + entrance '
      'poses — each filled with its modal 2K26 move, clip-linked via '
      'Bannon PR #169 (see `system_moves.json`).\n')
    A('- Unfillable by design: **73 slots** — slots real 2K26 never fills '
      '(incl. 325–349, 0% fill in v1.06; 314–338 all empty), fills for <50% '
      'of wrestlers, or fills with wrestler-specific moves that have no '
      'clear modal (announce-table moves, entrance themes, team finishers '
      'like Midnight Hour / 1-D). Full per-slot reasons in `SYSTEM_SLOTS` '
      'in the pipeline.\n')
    A('- A fully-filled moveset would be **285/358 = 79.6%** — but real 2K26 '
      'movesets leave slots empty when the wrestler does not do that kind of '
      'move (flyer ranges 150–168 mean 4.4/15 filled, 34% of wrestlers at '
      'zero; top-rope grapple 35–37 + avalanche 42–44 empty for ~80%; '
      'taunts mean 47.9/51 — verified across all 673 real movesets), so '
      'this fill leaves slots empty by the same logic: no pooled fill in '
      '35–37/42–44, flyer/dive fill only with evidence in the wrestler\'s '
      'own moveset, taunts capped at 48 (45 + 3 wake-ups, which real 2K26 '
      'fills for 99% of wrestlers). Empty slots and their reasons are '
      'reported per wrestler (`unfilled_slots`). Our totals now land ABOVE '
      'the real 2K26 average (~233) because we fill more in-map slots than '
      'real wrestlers do AND all 50 system slots — the per-range comparison '
      'in `verify_vs_2k26.py` is the honest check, not the headline total.\n')
    A('\n## Headline results\n')
    A(f'- Movesets built: **{n}**\n')
    A(f'- Total moves across all files: **{tot_moves}** '
      f'(avg {tot_moves / n:.1f} per wrestler)\n')
    A(f'- Total slots assigned: **{tot_slots}** (avg {tot_slots / n:.1f} = '
      f'{100.0 * tot_slots / n / 358:.1f}% of 358)\n')
    A(f'- Clip-linked slotted moves: **{tot_clip}** '
      f'({100.0 * tot_clip / max(tot_slots, 1):.1f}% of assigned slots)\n')
    A(f'- Pooled-fill moves used: **{tot_fill}**\n')
    A(f'- System-fill moves used: **{tot_sys}** (50 per wrestler; '
      f'{tot_sys_ver} with clip records parsed from an extracted file '
      f'(verified), the rest file-known via PR #169)\n')
    A(f'- Fillable slots left empty (by design — leave-empty rules — or no fitting real move): **{tot_unfilled}**\n')
    A('\n| Phase | Wrestlers | Total moves | Slots assigned | Clip-linked slotted | Pooled fill | Unfilled fillable |')
    A('|---|---|---|---|---|---|---|')
    for label, grp in (('Phase 1 (shared + Pancrase)', p1),
                       ('Phase 2 VPW2-only', p2v),
                       ('Phase 2 KoC2-only', p2k)):
        if not grp:
            continue
        A(f"| {label} | {len(grp)} | {sum(s['moves_total'] for s in grp)} | "
          f"{sum(s['slots_assigned'] for s in grp)} | "
          f"{sum(s['slots_clip_linked'] for s in grp)} | "
          f"{sum(s['fill_moves'] for s in grp)} | "
          f"{sum(s['unfilled_fillable'] for s in grp)} |")

    def per_wrestler_table(title, grp):
        A(f'\n## {title}\n')
        A('| Wrestler | Before (moves / slotted) | After (moves / slotted / % of 358) | Clip-linked slotted | Pooled fill | Unfilled fillable |')
        A('|---|---|---|---|---|---|')
        for s in sorted(grp, key=lambda x: x['wrestler']):
            b = s.get('before_moves'), s.get('before_slotted')
            before = (f'{b[0]} / {b[1]}' if b[0] is not None else 'no prior file (0 slotted)')
            A(f"| {s['wrestler']} | {before} | {s['moves_total']} / {s['slots_assigned']} / "
              f"{100.0 * s['slots_assigned'] / 358:.1f}% | {s['slots_clip_linked']} | "
              f"{s['fill_moves']} | {s['unfilled_fillable']} |")

    per_wrestler_table('Per-wrestler before / after — phase 1', p1)
    per_wrestler_table('Per-wrestler before / after — phase 2, VPW2-only', p2v)
    per_wrestler_table('Per-wrestler before / after — phase 2, KoC2-only', p2k)
    A(f'\n## Sources per move (totals across all {n} files)\n')
    A('| Source game | Moves | Slotted |')
    A('|---|---|---|')
    for g in ('VPW2', 'KoC2', 'No Mercy', '2K26', 'KoC Red', 'WK2'):
        mv = sum(s.get(f"moves_{slug(g)}", 0) for s in stats_list)
        sl = sum(s.get(f"slotted_{slug(g)}", 0) for s in stats_list)
        A(f'| {g} | {mv} | {sl} |')
    A('\n## What could not be filled, and why\n')
    A('### System / unfillable-by-design slots (same for every wrestler, 123 slots)\n')
    A('| Slot range | Reason |')
    A('|---|---|')
    # compress SYSTEM_SLOTS into ranges with identical reasons
    items = sorted(SYSTEM_SLOTS.items())
    runs = []
    start, prev, why = items[0][0], items[0][0], items[0][1]
    for s, w in items[1:]:
        if w == why and s == prev + 1:
            prev = s
        else:
            runs.append((start, prev, why))
            start, prev, why = s, s, w
    runs.append((start, prev, why))
    for lo, hi, w in runs:
        rng = f'{lo}' if lo == hi else f'{lo}–{hi}'
        A(f'| {rng} | {w} |')
    A('\n### Fillable slots left empty per wrestler (leave-empty rules or no fitting real move)\n')
    if not any(s.get('unfilled_detail') for s in stats_list):
        A('None — every fillable slot was filled for every wrestler.\n')
    else:
        A('| Wrestler | Unfilled fillable slots | Reasons |')
        A('|---|---|---|')
        for s in sorted(stats_list, key=lambda x: x['wrestler']):
            if not s.get('unfilled_detail'):
                continue
            reasons = Counter(d['reason'].split(' (')[0] for d in s['unfilled_detail'])
            rs = '; '.join(f'{c}x {r}' for r, c in reasons.most_common())
            slots_s = ', '.join(str(d['slot']) for d in s['unfilled_detail'])
            A(f"| {s['wrestler']} | {slots_s} | {rs} |")
    A('\n## VPW2 reconciliation (all entries accounted for)\n')
    A('Every VPW2 moveset entry is accounted for: total = named entries + '
      'clip-linked-name-unknown (real moves, no name) + unset/empty slots. '
      'Most M1 files carry 152–154 entries; the Pancrase 4 (Funaki, Suzuki, '
      'Takahashi, Tamura) carry 107 — the "107 entries" figure from the brief '
      'was the Pancrase count, not the roster-wide one. '
      'Named entries split into real named moves and generic-label entries '
      '(numeric labels like "022", menu text like "Strong Attack B") — real '
      'animations, not real names, so reconciliation-only (SPEC §3 rule 6). '
      'KoC2-only wrestlers have no VPW2 moveset and are not in this table.\n')
    tot = Counter()
    for s in vpw2_scopes:
        for k in ('recon_total', 'recon_named', 'recon_named_real',
                  'recon_pairs', 'recon_unnamed', 'recon_empty', 'recon_generic'):
            tot[k] += s.get(k, 0)
    A(f"- Across the {len(vpw2_scopes)} VPW2 wrestlers: **{tot['recon_total']}** entries = "
      f"**{tot['recon_named']}** named + **{tot['recon_unnamed']}** "
      f"clip-linked-name-unknown + **{tot['recon_empty']}** empty. "
      f"Named = **{tot['recon_named_real']}** real + **{tot['recon_generic']}** "
      f"generic-label. Distinct (name, animation, category) pairs: "
      f"**{tot['recon_pairs']}** (variants split per Mars's rule — every "
      f"variation is a distinct move).\n")
    A(f"- Unnamed-but-real moves (193 across all 98 VPW2 wrestlers, 14 "
      f"distinct anims): **{tot['recon_unnamed']}** in this scope, "
      f"all entered as library entries with display_name null + "
      f"descriptive library_id (`vpw2_unnamed_<anim>_<menu>`).\n")
    A('\n| Wrestler | Total | Named | Real named | Pairs | Unnamed-real | Empty | Generic-label |')
    A('|---|---|---|---|---|---|---|---|')
    for s in sorted(vpw2_scopes, key=lambda x: x['wrestler']):
        A(f"| {s['wrestler']} | {s.get('recon_total')} | {s.get('recon_named')} | "
          f"{s.get('recon_named_real')} | {s.get('recon_pairs')} | "
          f"{s.get('recon_unnamed')} | {s.get('recon_empty')} | {s.get('recon_generic')} |")
    A('\n## KoC2 reconciliation (variant 0, all 155 rosterdb wrestlers)\n')
    A('Moves distinct = distinct move IDs in the variant-0 moveset, after '
      'excluding taunt/intro slots and system actions (Do Nothing / Cover / '
      'Get Up / Guard / Tie Up / Stalemate / Break Clutch), with move-name '
      'aliases canonicalized (same method as side-by-side.json). Variants '
      'differ = alternate costumes whose 285-slot moveset differs from '
      'variant 0 (those alternate movesets are not built — variant 0 only).\n')
    ktot_distinct = sum(s.get('koc2_moves_distinct', 0) for s in koc2_scopes)
    ktot_variants = sum(s.get('koc2_variants_differ', 0) for s in koc2_scopes)
    ktot_taunt = sum(s.get('koc2_taunt_intro', 0) for s in koc2_scopes)
    ktot_system = sum(s.get('koc2_system', 0) for s in koc2_scopes)
    A(f'- Across the {len(koc2_scopes)} KoC2 wrestlers: **{ktot_distinct}** '
      f'distinct variant-0 moves (per-wrestler counts; the same move used by '
      f'many wrestlers is counted many times), **{ktot_taunt}** taunt/intro '
      f'slots, **{ktot_system}** system slots, **{ktot_variants}** alternate '
      f'variants with a different moveset.\n')
    A('\n| Wrestler | Rosterdb id | Variants | Variants w/ different moveset | Moves distinct (v0) | Taunt/intro slots | System slots |')
    A('|---|---|---|---|---|---|---|')
    for s in sorted(koc2_scopes, key=lambda x: x.get('koc2_id', 0)):
        A(f"| {s['wrestler']} | {s.get('koc2_id')} | {s.get('koc2_variant_count')} | "
          f"{s.get('koc2_variants_differ')} | {s.get('koc2_moves_distinct')} | "
          f"{s.get('koc2_taunt_intro')} | {s.get('koc2_system')} |")
    A('\n## KoC2 roster entries with no moveset data (not built)\n')
    A(f'The romanized KoC2 roster (`koc2-english/data/koc2-roster-romanized.json`, '
      f'363 names) has **{len(koc2_no_moveset)}** entries that match no '
      'rosterdb wrestler by Japanese name — no moveset data exists for them '
      'in the decoded rosterdb, so no moveset was built and none was '
      'invented. Some are costume variants of wrestlers who do have movesets '
      '(e.g. "Shinya Hashimoto w/ Headband 1"), staff/referee entries, or '
      'machine-romanized names that may be the same person under a different '
      'spelling. Machine-romanized names need review before any use as '
      'display names. Full list also in `koc2-no-moveset.json`.\n')
    A('\n| Name (romanized) | Japanese | Source |')
    A('|---|---|---|')
    for e in koc2_no_moveset:
        A(f"| {e.get('name_romaji')} | {e.get('name_ja')} | {e.get('source')} |")
    A('\n## Variation capacity (clip-linked variants per wrestler)\n')
    A('Own clip-linked variants = the wrestler\'s own VPW2/No Mercy moves '
      'with real clips. Pooled available = clip-linked pooled moves that pass '
      'this wrestler\'s style/weight gates. Used = clip-linked moves taken '
      'from the pool into this moveset.\n')
    A('\n| Wrestler | Own clip variants | Pooled clip variants available | Clip-linked fill used |')
    A('|---|---|---|---|')
    for s in sorted(stats_list, key=lambda x: x['wrestler']):
        A(f"| {s['wrestler']} | {s['own_clip_variants']} | "
          f"{s['pooled_clip_variants_available']} | {s['fill_clip_linked']} |")
    A('\n## Pooled library\n')
    A(f"- Total pooled entries: **{pool_stats['pool_total']}**\n")
    A(f"- VPW2: **{pool_stats['vpw2_pool_entries']}** entries "
      f"({pool_stats['vpw2_donor_instances']} donor instances across 98 wrestlers)\n")
    A(f"- KoC2: **{pool_stats['koc2_pool_entries']}** entries "
      f"(of 3,022 in rosterdb; {pool_stats['koc2_excluded_placeholder']} "
      f"placeholders excluded: Do Nothing / Get Up; "
      f"{pool_stats['koc2_no_category']} in no variant's moveset — "
      f"situation from the name only)\n")
    A(f"- No Mercy: **{pool_stats['nm_pool_entries']}** entries "
      f"({pool_stats['nm_excluded_system']} system + "
      f"{pool_stats['nm_excluded_placeholder']} placeholder excluded)\n")
    A(f"- 2K26: **{pool_stats['2k26_pool_entries']}** named (ID, name) pairs "
      f"({pool_stats['2k26_wrestling_fill_ok']} usable as generic wrestling "
      f"fill, {pool_stats['2k26_taunt_fill_ok']} as generic taunt fill; the "
      f"rest are system/person-specific/match-type entries, library-only)\n")
    A(f"- KoC Red / WK2 guides: **{pool_stats['guide_pool_entries']}** entries\n")
    A(f"- Taunt fill: **{pool_stats['taunt_fill_candidates']}** generic taunt "
      f"entries usable as fill; **{pool_stats['taunt_fill_excluded']}** "
      f"person-named / placeholder taunts (\"Kobashi\", \"Austin\", \"Taunt "
      f"042\") barred from fill — another wrestler's signature taunt never "
      f"fills someone else's slots\n")
    A(f"- Mars naming: **{changed}** display names changed from the original "
      f"(**{prefixed}** source-game prefixed on cross-game collisions, "
      f"**{numbered}** numbered within a game — the two overlap: a name can "
      f"be both prefixed and numbered, e.g. \"VPW2 Elbow 2\"). Global uniqueness asserted: "
      f"no two display names alike, no two library_ids alike.\n")
    A('- PR #165 cross-check: PR #165 landed 1,515 distinct moves (560 VPW2 '
      '+ 955 KoC2) from the side-by-side scope. This pool covers the same '
      'scope plus the full 98-wrestler VPW2 set, all 155 KoC2 wrestlers, No '
      'Mercy, and 2K26 — so its VPW2/KoC2 counts are larger by design '
      '(variants split by animation/category, all wrestlers included). The '
      'PR #165 subset is contained in this pool\'s sources (same M1 + '
      'rosterdb data); no separate PR #165 file was needed as a source.\n')
    A('\n## Verification\n')
    if verify_errors:
        A(f'- **{len(verify_errors)} verification errors:**\n')
        for w, errs in verify_errors:
            for e in errs:
                A(f'  - {w}: {e}')
    else:
        A(f'- All checks passed for all {n} files: JSON valid; display names '
          'unique within each file; library_ids unique; slots unique, in '
          '0–357, and in the fillable set; every slotted move_id resolves; '
          'slots_assigned and slots_clip_linked recompute correctly; '
          'assigned_moves_36 resolves (≤36); every move is either slotted '
          'or listed in unslotted with a reason; no TBD display names; '
          'every move cites source game + source file.\n')
    A('\n## Open issues\n')
    A('- 2K26 combat values (AttackData.jsfb) are still open — 2K26 fill '
      'moves carry null-with-reason combat, per SPEC §5 G1.\n')
    A('- 2K26 clip linkage (SPEC §5 G4): see the linkage note in the '
      'phase-2 section of WORKLOG.md.\n')
    A('- KoC2 alternate variants (variants with different movesets, counted '
      'in the KoC2 reconciliation table above) are not built yet — variant 0 '
      'only. The pool already carries all-variant category evidence, so '
      'variant movesets can be built from the same pool.\n')
    A('- Fire Pro contributes data only and has no local extraction yet '
      '(SPEC §5 G8) — not in this pool.\n')
    A('- No Mercy moves in this pool come from the K1 by-category move list '
      '(no per-wrestler No Mercy movesets were in scope); they are pooled '
      'fill only, never "own" moves.\n')
    A('- KoC2 intros / post-match taunts are library entries (role intro) '
      'with no 2K26 slot: entrance slots 299–307 are left empty per the '
      'fill rules.\n')
    A('- The slot→situation map is data-inferred (SPEC §5 G2). If the '
      'Create-A-Moveset UI files land, re-derive SLOT_RANGES and re-run — '
      'the pipeline is deterministic, so a re-run rebuilds everything.\n')
    with open(out_path, 'w') as f:
        f.write('\n'.join(L) + '\n')
    return '\n'.join(L)


# ------------------------------------------------------- main
def main():
    ap = argparse.ArgumentParser(description='Bannon moveset fill pipeline (phases 1+2)')
    ap.add_argument('--wrestlers', default='',
                    help='comma-separated wrestler names (default: all 209)')
    ap.add_argument('--phase', default='all', choices=['all', '1', '2'],
                    help='build one phase only (default: all)')
    ap.add_argument('--out', default=OUT, help='output dir (default: ~/workspace/moveset-fill)')
    args = ap.parse_args()
    out_dir = args.out
    moves_dir = os.path.join(out_dir, 'movesets')
    os.makedirs(moves_dir, exist_ok=True)

    sb = load_json(SIDEBYSIDE)
    m1 = load_m1()
    rdb, koc2_moves, slot2cat = load_rosterdb()
    all_wrestlers = enumerate_wrestlers(sb, m1, rdb, koc2_moves, slot2cat)
    print(f"enumerated: {len(all_wrestlers)} wrestlers "
          f"({sum(1 for w in all_wrestlers if w['phase'] == 1)} phase 1, "
          f"{sum(1 for w in all_wrestlers if w['phase'] == 2)} phase 2)")
    wanted = None
    if args.wrestlers:
        wanted = {w.strip() for w in args.wrestlers.split(',') if w.strip()}
    wrestlers = [w for w in all_wrestlers
                 if (args.phase == 'all' or w['phase'] == int(args.phase))
                 and (wanted is None or w['name'] in wanted)]
    if wanted:
        missing = wanted - {w['name'] for w in wrestlers}
        assert not missing, f'wrestlers not in the 209 roster: {missing}'
    print(f'wrestlers: {len(wrestlers)}')

    before = {}
    for name, sl in PANCR3.items():
        d = load_json(os.path.join(PANCR, sl + '.json'))
        before[name] = {
            'profile': d['profile'],
            'identity_note': d.get('identity_note', ''),
            'koc2_status': d.get('koc2_status', ''),
            'moves': len(d['moves']),
            'slotted': d['moveset_2k26_shape']['slots_assigned'],
        }

    print('building pooled library...')
    pool, pool_stats = build_pool()
    print(f"pool entries: {len(pool)}")
    pool = mars_naming(pool)
    print('naming done; uniqueness asserted')

    idx = FillIndexes(pool)
    pool_stats['taunt_fill_candidates'] = len(idx.taunt_candidates)
    pool_stats['taunt_fill_excluded'] = idx.taunt_excluded
    # vpw2_pool keys are (name, anim, category) — pool_key is ('VPW2', name, anim, cat)
    vpw2_pool = {e['pool_key'][1:]: e for e in pool
                 if e['pool_key'][0] == 'VPW2' and e['name_original'] is not None}
    vpw2_unnamed = {e['pool_key'][1:]: e for e in pool
                    if e['pool_key'][0] == 'VPW2-UNNAMED'}
    koc2_pool = {e['pool_key'][1]: e for e in pool if e['game'] == 'KoC2'}
    guide_pool = {(e['game'], e['name_original']): e for e in pool
                  if e['game'] in ('KoC Red', 'WK2')}

    # m1 / rdb / koc2_moves / slot2cat already loaded for enumeration
    rdb_by_id = {w['id']: w for w in rdb['wrestlers']}
    guides = load_pancrase_guides()

    # KoC2 multi-category check (across all variants)
    multi = sum(1 for e in pool if e['game'] == 'KoC2' and len(e['categories']) > 1)
    print(f'KoC2 moves in >1 category across all variants: {multi}')

    system_moves = load_json(SYSMOVES)
    assert {int(k) for k in system_moves['slots']} == set(SYSTEM_FILLABLE), (
        'system_moves.json slots != SYSTEM_FILLABLE')
    ctx = {'pool': pool, 'idx': idx, 'm1': m1, 'rdb': rdb,
           'slot2cat': slot2cat, 'koc2_moves': koc2_moves,
           'rdb_by_id': rdb_by_id, 'guides': guides, 'before': before,
           'vpw2_pool': vpw2_pool, 'vpw2_unnamed': vpw2_unnamed,
           'koc2_pool': koc2_pool, 'guide_pool': guide_pool,
           'system_moves': system_moves}

    # pooled_library.json (donors capped; full donor data stays in sources)
    with open(os.path.join(out_dir, 'pooled_library.json'), 'w') as f:
        json.dump({'meta': {
            'built': '2026-11-20',
            'builder': 'moveset-fill/fill_movesets.py (phase 1)',
            'sources': ['VPW2 M1 decoded movesets (98 wrestlers)',
                        'KoC2 rosterdb (155 wrestlers, 3,022 moves)',
                        'No Mercy K1 by-category files (1,626 moves)',
                        '2K26 CAMMoveData (14,999 records, named pairs only)',
                        'KoC Red FAQ v5.0 + WK2 guide (Pancrase 3)'],
            'naming': 'SPEC §3 (Mars): bare if unique, source-game prefix on '
                      'collisions, numbered within a game; TBD/unnamed never '
                      'become display names',
            'counts': dict(pool_stats),
            'note': 'Donors capped at 12 per entry in this file; full donor '
                    'data lives in the source files. Rebuild with '
                    'fill_movesets.py for the full pool.'},
            'moves': pool_to_json(pool)}, f, indent=1, ensure_ascii=False)
    print('pooled_library.json written')

    stats_list = []
    verify_errors = []
    all_collisions = []
    for w in wrestlers:
        name = w['name']
        doc, stats, collisions = build_wrestler(w, ctx)
        if name in before:
            stats['before_moves'] = before[name]['moves']
            stats['before_slotted'] = before[name]['slotted']
        # reconciliation stats for the report
        vu = doc['vpw2_unnamed_slots']
        stats['recon_total'] = vu['count_total']
        stats['recon_named'] = vu['count_named_entries']
        stats['recon_named_real'] = vu['count_named_real_entries']
        stats['recon_pairs'] = vu['count_distinct_pairs']
        stats['recon_unnamed'] = vu['count_clip_linked_name_unknown']
        stats['recon_empty'] = vu['count_empty']
        stats['recon_generic'] = vu['count_generic_label']
        stats['unfilled_detail'] = doc['moveset_2k26_shape']['unfilled_slots']
        errs = verify_doc(doc)
        if errs:
            verify_errors.append((name, errs))
        all_collisions += [(name, a, b, k) for a, b, k in collisions]
        slug_name = slug(name)
        with open(os.path.join(moves_dir, slug_name + '.json'), 'w') as f:
            json.dump(doc, f, indent=1, ensure_ascii=False)
        stats_list.append(stats)
        print(f"{name}: moves={stats['moves_total']} slotted={stats['slots_assigned']} "
              f"({100.0 * stats['slots_assigned'] / 358:.1f}%) clip={stats['slots_clip_linked']} "
              f"fill={stats['fill_moves']} unfilled={stats['unfilled_fillable']}"
              + (f" ERRORS={len(errs)}" if errs else ''))
    print(f'own-move animation collisions (same anim, different entry): {len(all_collisions)}')
    for c in all_collisions[:10]:
        print('  ', c)

    # KoC2 romanized-roster entries with no moveset data (for the report)
    no_moveset = []
    if os.path.exists(KOC2_NO_MOVESET):
        no_moveset = load_json(KOC2_NO_MOVESET)
    with open(os.path.join(out_dir, 'fill_report.json'), 'w') as f:
        json.dump({'meta': {'built': '2026-11-20',
                            'builder': 'moveset-fill/fill_movesets.py (phases 1+2)',
                            'wrestlers': len(stats_list),
                            'phases': {str(p): sum(1 for s in stats_list if s.get('phase') == p)
                                       for p in (1, 2)},
                            'scopes': {sc: sum(1 for s in stats_list if s.get('scope') == sc)
                                       for sc in ('shared', 'pancrase', 'vpw2-only', 'koc2-only')}},
                   'pool_stats': dict(pool_stats),
                   'wrestlers': [{k: v for k, v in s.items()
                                  if k != 'unfilled_detail'} for s in stats_list],
                   'koc2_no_moveset': no_moveset,
                   'verify_errors': verify_errors,
                   'anim_collisions': [list(map(str, c)) for c in all_collisions]},
                  f, indent=1, ensure_ascii=False)
    write_report(stats_list, pool_stats, pool, verify_errors, no_moveset,
                 os.path.join(out_dir, 'FILL-REPORT.md'))
    print('FILL-REPORT.md + fill_report.json written')
    if verify_errors:
        print(f'VERIFICATION FAILED: {len(verify_errors)} wrestlers with errors')
        sys.exit(1)
    print('ALL VERIFICATION PASSED')


if __name__ == '__main__':
    main()
