#!/usr/bin/env python3
"""build_moveset_sources.py — build the per-source-game moveset registry.

Workstream 3 (PHYSICS MOVES), 2026-11-19. Mars's rule: per wrestler, MULTIPLE
movesets, one per source game, mix-and-match with any model. This script is
the registry's generator; the registry is the source of truth, and the roster
defaults in roster_movesets.json are a derived view (re-merge with this script
after any regen of gen_roster_movesets.cjs).

OUTPUTS:
  1. assets/moves/moveset_sources.json — the registry. Wrestler -> source game
     -> moveset. Each moveset holds the moves that game contributes, with the
     Bannon clip each move resolves to (or clip: null + clip_status when the
     source game has no clip for that move — recorded, never silently dropped).
  2. assets/moves/roster_movesets.json — MERGED (not regenerated): the six
     characters' DEFAULT sets are added as PARTIAL sets (signature/finisher/
     key slots only; every other slot falls through to procedural). The merge
     is idempotent and touches only the six keys + the header counts.

INPUTS (western-heart, fetched with `git cat-file` from the public repo —
see tools/tekken/README.md for the fetch commands):
  --wh DIR  containing:
    pantera.json, yukihyo.json      game/assets/movesets/{pantera,yukihyo}.json
    t7_king_moves.pack.json         game/assets/anim/t7/king/moves.pack.json
    dw_pantera_moves.pack.json      game/assets/anim/dw/moves.pantera.pack.json
    leoman-hitframes.json           game/assets/anim/t3/king_on_pantera_leoman/hit_frames.json
    t7-king-frame.json              game/data/t7-frame-data/t7-king-lp-rp-lk-rk.json
  The four's roster entries are read from src/data/numbered_roster.ts and
  VERIFIED against the hardcoded table below (the build fails if they drift).

  Canon split (2026-11-21): the_algorithm + austin_theory live in the
  CANON_SPLIT_ALGORITHM table below (final-shape entries, copied verbatim
  into the registry by build_registry) and are SKIPPED by merge_roster —
  they resolve from the registry at runtime, like the wave-3b entries.

SLOT RULES (Tekken -> 2K slots, documented per move in `slot_rule`):
  throw=true          -> grapple_front_heavy (damage>=20) / grapple_front_light
                         (the packs do not mark front/back throws; front is
                         assumed and the assumption is recorded here)
  input f+/ff/wr      -> run_strike (advancing / running)
  damage>=15 or heavy -> stand_heavy_neutral, else stand_light_neutral
  T7/DW moves carry no limb/damage in their packs -> slot by input prefix only
  (rule recorded as "input-prefix (no limb/damage in pack)")

T8: western-heart holds only T8 clip-MAPS (no T8 clip data packs), so T8
slots are recorded as data-only references (clip: null, clip_status:
"t8-data-only") — the registry does not pretend T8 clips exist.

MADE: the three Pantera MADE clips are ADAPTATIONS, not decoded motion. Every
MADE entry carries made: true + the adaptation note, and the registry's
western_heart moveset carries the same label.

Usage:
  python3 tools/moves/build_moveset_sources.py --wh /tmp/wh-king --packs /tmp/wh-proto [--check]
"""
import argparse
import json
import re
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
MOVES = REPO / "assets" / "moves"

# ── the four's No Mercy movesets ──────────────────────────────────────────────
# Roster names + slotIds from src/data/numbered_roster.ts (verified at build
# time — the build fails if the TS drifts from this table). Clip mapping from
# MOVE-ANIM-MAP.md + the AKI batch (tools/aki/signature_manifest.json).
# clip: null means the source game has no clip for that roster move — the move
# is still recorded, with the reason in clip_status.
FOUR = {
    "stone_core": {
        "name": "Stone Core",
        "style": "BRAWLER", "archetype": "brawler",
        "moves": [
            {"slot": "run_strike", "move": "The Rebellion Press",
             "library_move": "Lou Thesz Press", "clip": "AKI_LOU_THESZ_PRESS_P1",
             "recv": "AKI_LOU_THESZ_PRESS_P1__RECV", "kind": "signature"},
            {"slot": "corner_strike", "move": "The Mudhole Stomp",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — corner stomping, procedural",
             "kind": "signature"},
            {"slot": "ground_up_strike", "move": "The Defiant Elbow",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — grounded elbow drop, procedural",
             "kind": "signature"},
            {"slot": "grapple_front_heavy", "move": "The Core Stunner",
             "library_move": "Core Stunner", "clip": "AKI_STUNNER_P1",
             "recv": "AKI_STUNNER_P1__RECV", "kind": "finisher"},
            {"slot": "hold_stand_sub_1", "move": "The Shutdown",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — cobra clutch sleeper, procedural",
             "kind": "finisher"},
        ],
    },
    "perk_spangled": {
        "name": "Perk Spangled",
        "style": "TECHNICIAN", "archetype": "technician",
        "moves": [
            {"slot": "grapple_back_heavy", "move": "The Trilogy",
             "library_move": "Multiple German Suplex",
             "clip": "AKI_ROLLING_GERMANS_REPEAT",
             "recv": "AKI_ROLLING_GERMANS_REPEAT__RECV", "kind": "signature"},
            {"slot": "dive_top_grounded", "move": "The Gold Medal Moonsault",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — moonsault, procedural dive",
             "kind": "signature"},
            {"slot": "grapple_front_heavy", "move": "The Spangled Suplex",
             "library_move": "German Suplex", "clip": None,
             "clip_status": "no AKI clip — the plain German Suplex keeps its "
                           "FBX clip (WRESTLING_GERMAN_SUPLEX); the AKI German "
                           "clips are the pin + rolling variants",
             "kind": "signature"},
            {"slot": "grapple_front_heavy", "move": "The Star-Spangled Slam",
             "library_move": "Angle Slam", "clip": "AKI_ANGLE_SLAM_P1",
             "recv": "AKI_ANGLE_SLAM_P1__RECV", "kind": "finisher"},
            {"slot": "hold_limb_leg", "move": "The Liberty Lock",
             "library_move": "Ankle Lock", "clip": "AKI_ANKLE_LOCK_P1",
             "recv": "AKI_ANKLE_LOCK_P1__RECV", "kind": "finisher"},
        ],
    },
    "o_godd_damme": {
        "name": "O. Godd Damme",
        "style": "HIGH_FLYER", "archetype": "highFlyer",
        "moves": [
            {"slot": "run_strike", "move": "The Rolling Thunder",
             "library_move": "Rolling Thunder", "clip": "AKI_SENTON_SPLASH_P1",
             "recv": None, "kind": "signature", "substitute": True,
             "note": "No Mercy has no Rolling Thunder — Senton Splash 01 "
                     "(0xD8C) is the documented substitute (MOVE-ANIM-MAP.md)."},
            {"slot": "stand_heavy_neutral", "move": "The Damme Kick",
             "library_move": None, "clip": "AKI_SPINNING_HEEL_KICK",
             "recv": None, "kind": "signature",
             "note": "The Damme Kick IS a spinning heel kick; the Van "
                     "Daminator library move carries the same clip as its "
                     "substitute."},
            {"slot": "dive_top_grounded", "move": "The Split-Leg Moonsault",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — moonsault, procedural dive",
             "kind": "signature"},
            {"slot": "dive_top_grounded", "move": "The Five-Star Damme",
             "library_move": "Frog Splash", "clip": "AKI_FROG_SPLASH_P1",
             "recv": "AKI_FROG_SPLASH_P1__RECV", "kind": "finisher"},
            {"slot": "run_strike", "move": "The Damme-nator",
             "library_move": "Van Daminator", "clip": None,
             "clip_status": "weapon move (chair-assisted dropkick) — the AKI "
                           "spinning heel kick is the clip for the standing "
                           "Damme Kick, not the chair variant",
             "kind": "finisher"},
        ],
    },
    "wildebeest": {
        "name": "Wildebeest",
        "style": "POWERHOUSE", "archetype": "powerhouse",
        "moves": [
            {"slot": "corner_running", "move": "The Trample",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — corner avalanche splash, "
                           "procedural",
             "kind": "signature"},
            {"slot": "run_strike", "move": "The Horn Charge",
             "library_move": None, "clip": None,
             "clip_status": "no distinct clip — a running shoulder tackle; "
                           "the spear clip is reserved for the Stampede "
                           "finisher so the two do not read identically",
             "kind": "signature"},
            {"slot": "grapple_front_heavy", "move": "The Spinebuster",
             "library_move": "Spinebuster", "clip": "AKI_SPINEBUSTER_P1",
             "recv": "AKI_SPINEBUSTER_P1__RECV", "kind": "signature"},
            {"slot": "run_strike", "move": "The Stampede",
             "library_move": "Gore", "clip": "AKI_SPEAR_P1",
             "recv": "AKI_SPEAR_P1__RECV", "kind": "finisher"},
            {"slot": "carry_slam", "move": "The Tusk Driver",
             "library_move": None, "clip": None,
             "clip_status": "no No Mercy clip — sit-out powerbomb, procedural",
             "kind": "finisher"},
        ],
    },
}

# ── wave 3b's movesets ─────────────────────────────────────────────────────────────────────────────────────────────────
# The ten wave-3b wrestlers' registry entries, exactly as merged into
# assets/moves/moveset_sources.json on 2026-11-21 (docs/characters/wave3b/).
# Unlike FOUR, these entries already hold their final registry shape (name +
# movesets with source_game/source_ref/coverage/moves) — build_registry
# copies them in verbatim. All 217 moves are data-only (clip: null +
# clip_status): 2K26/AKI clips don't exist as Bannon clips yet. The Animal
# has no moveset anywhere (no source data) and is NOT here.
# Splits (Mars, 2026-11-21): the_titan was replaced by abyss + great_khali
# (~17:25, Titan split); the_aerialist was split into ricochet (Ricochet's
# own 2K26 moveset, charId 822) + the_aerialist (Ospreay IS The Aerialist,
# moveset owed — 0 moves, nothing invented) (~19:00, Aerialist split).
WAVE3B = {'chyna': {'name': 'Chyna',
           'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                 'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                               'charId 839 (Chyna); 260 of 358 slots assigned',
                                 'note': "Chyna's own moveset. Chyna is her OWN character (Mars, "
                                         '2026-11-21); she is not a Melissa Kennedy attire. '
                                         'Melissa is Stephanie McMahon with a Chyna-type build via '
                                         '2K26 body morphing (Mars, 2026-11-21 ~19:01) — a '
                                         'separate character, not the old 0.5 blend.',
                                 'coverage': {'slots_total': 358,
                                              'slots_assigned': 260,
                                              'moves_in_registry': 13,
                                              'note': 'Finishers + signatures (slots 38-47) + '
                                                      'top-rope / springboard / outside dives + '
                                                      'genuine submission holds. The full 358-slot '
                                                      'set stays in the 2K26 moveset library; the '
                                                      'registry holds the defining moves.'},
                                 'moves': [{'slot': 'grapple_front_heavy',
                                            'move': 'Pedigree 4',
                                            'move_id': 50416,
                                            'source_slots': [40, 45, 47],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'finisher'},
                                           {'slot': 'grapple_front_heavy',
                                            'move': 'Avalanche Pedigree 1',
                                            'move_id': 56221,
                                            'source_slots': [41],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'finisher'},
                                           {'slot': 'carry_slam',
                                            'move': 'Powerbomb 3',
                                            'move_id': 50005,
                                            'source_slots': [38],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'signature'},
                                           {'slot': 'hold_ground_sub_1',
                                            'move': 'Neck Crank 1',
                                            'move_id': 18251,
                                            'source_slots': [63],
                                            'source_situation': 'ground strikes / grapples / '
                                                                'submissions',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Double Axe Handle 4',
                                            'move_id': 45038,
                                            'source_slots': [144],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Shoulder Block',
                                            'move_id': 45021,
                                            'source_slots': [145],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Elbow Drop 2',
                                            'move_id': 45012,
                                            'source_slots': [147],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Body Splash 7',
                                            'move_id': 45158,
                                            'source_slots': [148],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Abdominal Stretch 1',
                                            'move_id': 58045,
                                            'source_slots': [171],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Figure 4 Headscissor 1',
                                            'move_id': 58106,
                                            'source_slots': [172],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Single Leg Camel Clutch',
                                            'move_id': 58304,
                                            'source_slots': [173],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Surfboard Stretch 2',
                                            'move_id': 58404,
                                            'source_slots': [175],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Chin Lock 1',
                                            'move_id': 58400,
                                            'source_slots': [176],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 839)',
                                            'kind': 'key'}]},
                        '2k26_97': {'source_game': "WWE 2K26 v1.06 (FitGirl) — Chyna '97 variant",
                                    'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                  "charId 1399 (Chyna '97); 261 of 358 slots "
                                                  'assigned',
                                    'coverage': {'slots_total': 358,
                                                 'slots_assigned': 261,
                                                 'moves_in_registry': 13,
                                                 'note': 'Finishers + signatures (slots 38-47) + '
                                                         'top-rope / springboard / outside dives + '
                                                         'genuine submission holds. The full '
                                                         '358-slot set stays in the 2K26 moveset '
                                                         'library; the registry holds the defining '
                                                         'moves.'},
                                    'moves': [{'slot': 'grapple_front_heavy',
                                               'move': 'Pedigree 4',
                                               'move_id': 50416,
                                               'source_slots': [40, 45, 47],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'finisher'},
                                              {'slot': 'grapple_front_heavy',
                                               'move': 'Avalanche Pedigree 1',
                                               'move_id': 56221,
                                               'source_slots': [41],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'finisher'},
                                              {'slot': 'carry_slam',
                                               'move': 'Powerbomb 3',
                                               'move_id': 50005,
                                               'source_slots': [38],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'signature'},
                                              {'slot': 'hold_ground_sub_1',
                                               'move': 'Neck Crank 1',
                                               'move_id': 18251,
                                               'source_slots': [63],
                                               'source_situation': 'ground strikes / grapples / '
                                                                   'submissions',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Double Axe Handle 4',
                                               'move_id': 45038,
                                               'source_slots': [144],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Shoulder Block',
                                               'move_id': 45021,
                                               'source_slots': [145],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Elbow Drop 2',
                                               'move_id': 45012,
                                               'source_slots': [147],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Body Splash 7',
                                               'move_id': 45158,
                                               'source_slots': [148],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Abdominal Stretch 1',
                                               'move_id': 58045,
                                               'source_slots': [171],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Figure 4 Headscissor 1',
                                               'move_id': 58106,
                                               'source_slots': [172],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Single Leg Camel Clutch',
                                               'move_id': 58304,
                                               'source_slots': [173],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Surfboard Stretch 2',
                                               'move_id': 58404,
                                               'source_slots': [175],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Chin Lock 1',
                                               'move_id': 58400,
                                               'source_slots': [176],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '1399)',
                                               'kind': 'key'}]}}},
 'the_matador': {'name': 'The Matador',
                 'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                       'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                     'charId 1351 (Pentagon Jr.); 276 of 358 slots '
                                                     'assigned',
                                       'coverage': {'slots_total': 358,
                                                    'slots_assigned': 276,
                                                    'moves_in_registry': 28,
                                                    'note': 'Finishers + signatures (slots 38-47) '
                                                            '+ top-rope / springboard / outside '
                                                            'dives + genuine submission holds. The '
                                                            'full 358-slot set stays in the 2K26 '
                                                            'moveset library; the registry holds '
                                                            'the defining moves.'},
                                       'moves': [{'slot': 'grapple_front_heavy',
                                                  'move': 'Mexican Destroyer',
                                                  'move_id': 54084,
                                                  'source_slots': [40, 45],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Canadian Destroyer 1',
                                                  'move_id': 59848,
                                                  'source_slots': [41],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Package Piledriver',
                                                  'move_id': 50591,
                                                  'source_slots': [42, 46],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Dragon Twist Cutter',
                                                  'move_id': 54079,
                                                  'source_slots': [47],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Penta Driver 1',
                                                  'move_id': 50538,
                                                  'source_slots': [38],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'signature'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'The Sacrifice',
                                                  'move_id': 55647,
                                                  'source_slots': [39],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'signature'},
                                                 {'slot': 'hold_ground_sub_1',
                                                  'move': 'Surfboard Leg Breaker',
                                                  'move_id': 55709,
                                                  'source_slots': [84],
                                                  'source_situation': 'ground strikes / grapples / '
                                                                      'submissions',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Hurricanrana',
                                                  'move_id': 45007,
                                                  'source_slots': [144],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Crossbody 4',
                                                  'move_id': 45281,
                                                  'source_slots': [145],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Foot Stomp 3',
                                                  'move_id': 45163,
                                                  'source_slots': [147],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Swanton Bomb 3',
                                                  'move_id': 45165,
                                                  'source_slots': [148],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Tornado DDT 1',
                                                  'move_id': 45310,
                                                  'source_slots': [150],
                                                  'source_situation': 'springboard',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Crossbody 4',
                                                  'move_id': 45306,
                                                  'source_slots': [151],
                                                  'source_situation': 'springboard',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Double Spring Crossbody',
                                                  'move_id': 45712,
                                                  'source_slots': [152],
                                                  'source_situation': 'springboard',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Running Whisper in the Wind',
                                                  'move_id': 45708,
                                                  'source_slots': [153, 159, 160],
                                                  'source_situation': 'springboard',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Crossbody 6',
                                                  'move_id': 45806,
                                                  'source_slots': [156],
                                                  'source_situation': 'springboard / diving',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Leg Drop 2',
                                                  'move_id': 45303,
                                                  'source_slots': [157, 158],
                                                  'source_situation': 'springboard / diving',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Swanton Bomb',
                                                  'move_id': 45518,
                                                  'source_slots': [163],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Slingshot Plancha',
                                                  'move_id': 45362,
                                                  'source_slots': [164, 167],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Somersault Plancha 1',
                                                  'move_id': 45612,
                                                  'source_slots': [165],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Springboard Crossbody 5',
                                                  'move_id': 45558,
                                                  'source_slots': [166],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Slingshot Somersault Plancha',
                                                  'move_id': 45604,
                                                  'source_slots': [168],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Gory Special 2',
                                                  'move_id': 58520,
                                                  'source_slots': [171],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Fujiwara Armbar 3',
                                                  'move_id': 58112,
                                                  'source_slots': [172],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Tequila Sunrise 2',
                                                  'move_id': 58155,
                                                  'source_slots': [173],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Boston Crab 1',
                                                  'move_id': 58200,
                                                  'source_slots': [174],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Neck Crank 2',
                                                  'move_id': 58405,
                                                  'source_slots': [175],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Surfboard Stretch 2',
                                                  'move_id': 58404,
                                                  'source_slots': [176],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1351)',
                                                  'kind': 'key'}]}}},
 'sombra_negra': {'name': 'Sombra Negra',
                  'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                        'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                      'charId 922 (Damian Priest); 251 of 358 '
                                                      'slots assigned',
                                        'coverage': {'slots_total': 358,
                                                     'slots_assigned': 251,
                                                     'moves_in_registry': 19,
                                                     'note': 'Finishers + signatures (slots 38-47) '
                                                             '+ top-rope / springboard / outside '
                                                             'dives + genuine submission holds. '
                                                             'The full 358-slot set stays in the '
                                                             '2K26 moveset library; the registry '
                                                             'holds the defining moves.'},
                                        'moves': [{'slot': 'grapple_front_heavy',
                                                   'move': 'South of Heaven',
                                                   'move_id': 50085,
                                                   'source_slots': [40, 45, 47],
                                                   'source_situation': 'signatures / finishers',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'finisher'},
                                                  {'slot': 'grapple_front_heavy',
                                                   'move': "Razor's Edge 1",
                                                   'move_id': 50764,
                                                   'source_slots': [41, 46],
                                                   'source_situation': 'signatures / finishers',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'finisher'},
                                                  {'slot': 'grapple_front_heavy',
                                                   'move': 'Super South of Heaven',
                                                   'move_id': 56518,
                                                   'source_slots': [42],
                                                   'source_situation': 'signatures / finishers',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'finisher'},
                                                  {'slot': 'grapple_front_heavy',
                                                   'move': 'Elevated Flatliner',
                                                   'move_id': 54743,
                                                   'source_slots': [38],
                                                   'source_situation': 'signatures / finishers',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'signature'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Wrist Clutch Big Boot',
                                                   'move_id': 11779,
                                                   'source_slots': [51],
                                                   'source_situation': 'standing strikes / '
                                                                       'grapples',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_ground_sub_1',
                                                   'move': 'Armbar Stretch',
                                                   'move_id': 55193,
                                                   'source_slots': [67],
                                                   'source_situation': 'ground strikes / grapples '
                                                                       '/ submissions',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_ground_sub_1',
                                                   'move': 'Wrist Clutch Kicks',
                                                   'move_id': 55518,
                                                   'source_slots': [75],
                                                   'source_situation': 'ground strikes / grapples '
                                                                       '/ submissions',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Diving Crossbody 1',
                                                   'move_id': 45006,
                                                   'source_slots': [144],
                                                   'source_situation': 'diving (top rope)',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Diving Heel Kick',
                                                   'move_id': 45014,
                                                   'source_slots': [145],
                                                   'source_situation': 'diving (top rope)',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Diving Elbow Drop 1',
                                                   'move_id': 45100,
                                                   'source_slots': [147],
                                                   'source_situation': 'diving (top rope)',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Diving Body Splash 3',
                                                   'move_id': 45102,
                                                   'source_slots': [148],
                                                   'source_situation': 'diving (top rope)',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Running Whisper in the Wind',
                                                   'move_id': 45708,
                                                   'source_slots': [159],
                                                   'source_situation': 'springboard / diving',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'dive_top_grounded',
                                                   'move': 'Rope Step Tope Con Hilo',
                                                   'move_id': 45609,
                                                   'source_slots': [165],
                                                   'source_situation': 'outside dives',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Surfboard Stretch',
                                                   'move_id': 58525,
                                                   'source_slots': [171],
                                                   'source_situation': 'barricade / outside',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Cross Armbar 4',
                                                   'move_id': 58157,
                                                   'source_slots': [173],
                                                   'source_situation': 'barricade / outside',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Boston Crab 1',
                                                   'move_id': 58200,
                                                   'source_slots': [174],
                                                   'source_situation': 'barricade / outside',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Chin Lock 1',
                                                   'move_id': 58400,
                                                   'source_slots': [175],
                                                   'source_situation': 'barricade / outside',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Chin Lock 2',
                                                   'move_id': 58401,
                                                   'source_slots': [176],
                                                   'source_situation': 'barricade / outside',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'},
                                                  {'slot': 'hold_stand_sub_1',
                                                   'move': 'Choke Hold 2',
                                                   'move_id': 15575,
                                                   'source_slots': [224],
                                                   'source_situation': 'system (TBD-heavy; ladder '
                                                                       '/ barricade spots)',
                                                   'library_move': None,
                                                   'clip': None,
                                                   'clip_status': '2k26-data-only — no Bannon clip '
                                                                  'yet (WWE 2K26 '
                                                                  'CharMoveSetDataTable.jsfb, '
                                                                  'charId 922)',
                                                   'kind': 'key'}]}}},
 'abyss': {'name': 'Abyss',
           'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                 'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                               'charId 1347 (Abyss); 257 of 358 slots assigned',
                                 'note': "Abyss's 2K26 moveset. Standalone character — split from "
                                         "The Titan 2026-11-21 per Mars's order (Khali has his own "
                                         'entry under great_khali).',
                                 'coverage': {'slots_total': 358,
                                              'slots_assigned': 257,
                                              'moves_in_registry': 19,
                                              'note': 'Finishers + signatures (slots 38-47) + '
                                                      'top-rope / springboard / outside dives + '
                                                      'genuine submission holds. The full 358-slot '
                                                      'set stays in the 2K26 moveset library; the '
                                                      'registry holds the defining moves.'},
                                 'moves': [{'slot': 'grapple_front_heavy',
                                            'move': 'Black Hole Slam 2',
                                            'move_id': 51541,
                                            'source_slots': [40, 45],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'finisher'},
                                           {'slot': 'grapple_front_heavy',
                                            'move': 'Black Hole Slam 1',
                                            'move_id': 33024,
                                            'source_slots': [41, 46],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'finisher'},
                                           {'slot': 'grapple_front_heavy',
                                            'move': 'JKCB',
                                            'move_id': 50673,
                                            'source_slots': [47],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'finisher'},
                                           {'slot': 'grapple_front_heavy',
                                            'move': 'Shock Treatment 1',
                                            'move_id': 51124,
                                            'source_slots': [38],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'signature'},
                                           {'slot': 'grapple_front_heavy',
                                            'move': 'Shock Treatment 2',
                                            'move_id': 50479,
                                            'source_slots': [39],
                                            'source_situation': 'signatures / finishers',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'signature'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Full Nelson Slam 1',
                                            'move_id': 51075,
                                            'source_slots': [32],
                                            'source_situation': 'rear grapples',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_ground_sub_1',
                                            'move': 'Seated Choke Bomb',
                                            'move_id': 18202,
                                            'source_slots': [58],
                                            'source_situation': 'ground / seated',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_ground_sub_1',
                                            'move': 'Neck Crank 1',
                                            'move_id': 18251,
                                            'source_slots': [61],
                                            'source_situation': 'ground strikes / grapples / '
                                                                'submissions',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Clothesline 4',
                                            'move_id': 45010,
                                            'source_slots': [144],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Hammer Strike',
                                            'move_id': 45078,
                                            'source_slots': [145],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Shoulder Block',
                                            'move_id': 45021,
                                            'source_slots': [146],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Knee Drop 1',
                                            'move_id': 45150,
                                            'source_slots': [147],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Body Splash 8 ',
                                            'move_id': 45290,
                                            'source_slots': [148],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'dive_top_grounded',
                                            'move': 'Diving Elbow Drop 1',
                                            'move_id': 45100,
                                            'source_slots': [149],
                                            'source_situation': 'diving (top rope)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Camel Clutch 2',
                                            'move_id': 58300,
                                            'source_slots': [173],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Boston Crab 4',
                                            'move_id': 58205,
                                            'source_slots': [174],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Armbar 2',
                                            'move_id': 58408,
                                            'source_slots': [175],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Neck Crank 2',
                                            'move_id': 58405,
                                            'source_slots': [176],
                                            'source_situation': 'barricade / outside',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'},
                                           {'slot': 'hold_stand_sub_1',
                                            'move': 'Choke Hold 2',
                                            'move_id': 15575,
                                            'source_slots': [224],
                                            'source_situation': 'system (TBD-heavy; ladder / '
                                                                'barricade spots)',
                                            'library_move': None,
                                            'clip': None,
                                            'clip_status': '2k26-data-only — no Bannon clip yet '
                                                           '(WWE 2K26 CharMoveSetDataTable.jsfb, '
                                                           'charId 1347)',
                                            'kind': 'key'}]}}},
 'great_khali': {'name': 'The Great Khali',
                 'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl) — Great Khali '
                                                      'variant',
                                       'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                     'charId 419 (Great Khali); 252 of 358 slots '
                                                     'assigned',
                                       'coverage': {'slots_total': 358,
                                                    'slots_assigned': 252,
                                                    'moves_in_registry': 20,
                                                    'note': 'Finishers + signatures (slots 38-47) '
                                                            '+ top-rope / springboard / outside '
                                                            'dives + genuine submission holds. The '
                                                            'full 358-slot set stays in the 2K26 '
                                                            'moveset library; the registry holds '
                                                            'the defining moves.'},
                                       'moves': [{'slot': 'grapple_front_heavy',
                                                  'move': 'Vise Grip 2 2',
                                                  'move_id': 58600,
                                                  'source_slots': [40, 45],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Vise Grip 4',
                                                  'move_id': 51132,
                                                  'source_slots': [41, 46],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Vise Grip 3 ',
                                                  'move_id': 58140,
                                                  'source_slots': [42],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Vise Grip 5',
                                                  'move_id': 55717,
                                                  'source_slots': [43],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'JKCB',
                                                  'move_id': 50673,
                                                  'source_slots': [47],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Khali Bomb ',
                                                  'move_id': 50910,
                                                  'source_slots': [38],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'signature'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Full Nelson Slam 1',
                                                  'move_id': 51075,
                                                  'source_slots': [29],
                                                  'source_situation': 'rear grapples',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_ground_sub_1',
                                                  'move': 'Seated Choke Bomb',
                                                  'move_id': 18202,
                                                  'source_slots': [58],
                                                  'source_situation': 'ground / seated',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_ground_sub_1',
                                                  'move': 'Neck Crank 1',
                                                  'move_id': 18251,
                                                  'source_slots': [61],
                                                  'source_situation': 'ground strikes / grapples / '
                                                                      'submissions',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Hammer Strike',
                                                  'move_id': 45078,
                                                  'source_slots': [144],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Brain Chop 2',
                                                  'move_id': 45024,
                                                  'source_slots': [145],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Shoulder Block',
                                                  'move_id': 45021,
                                                  'source_slots': [146],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Elbow Drop 2',
                                                  'move_id': 45012,
                                                  'source_slots': [147],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Body Splash 8 ',
                                                  'move_id': 45290,
                                                  'source_slots': [148],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Elbow Drop 1',
                                                  'move_id': 45100,
                                                  'source_slots': [149],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Camel Clutch 2',
                                                  'move_id': 58300,
                                                  'source_slots': [173],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Boston Crab 1',
                                                  'move_id': 58200,
                                                  'source_slots': [174],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Armbar 2',
                                                  'move_id': 58408,
                                                  'source_slots': [175],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Neck Crank 2',
                                                  'move_id': 58405,
                                                  'source_slots': [176],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Choke Hold 2',
                                                  'move_id': 15575,
                                                  'source_slots': [224],
                                                  'source_situation': 'system (TBD-heavy; ladder / '
                                                                      'barricade spots)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 419)',
                                                  'kind': 'key'}]}}},
 'kiko_tanaka': {'name': 'Kiko Tanaka',
                 'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                       'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                     'charId 1117 (Great Muta); 257 of 358 slots '
                                                     'assigned',
                                       'coverage': {'slots_total': 358,
                                                    'slots_assigned': 257,
                                                    'moves_in_registry': 16,
                                                    'note': 'Finishers + signatures (slots 38-47) '
                                                            '+ top-rope / springboard / outside '
                                                            'dives + genuine submission holds. The '
                                                            'full 358-slot set stays in the 2K26 '
                                                            'moveset library; the registry holds '
                                                            'the defining moves.'},
                                       'moves': [{'slot': 'dive_top_grounded',
                                                  'move': 'Diving Moonsault 2 2',
                                                  'move_id': 45284,
                                                  'source_slots': [40],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Shining Wizard 2',
                                                  'move_id': 50398,
                                                  'source_slots': [41, 45],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'stand_heavy_neutral',
                                                  'move': 'Argentine Knee Strike 1',
                                                  'move_id': 50055,
                                                  'source_slots': [47],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'finisher'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Backbreaker 3',
                                                  'move_id': 50765,
                                                  'source_slots': [38],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'signature'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Muta Lock 1',
                                                  'move_id': 58363,
                                                  'source_slots': [39],
                                                  'source_situation': 'signatures / finishers',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'signature'},
                                                 {'slot': 'hold_ground_sub_1',
                                                  'move': 'Armbar Stretch',
                                                  'move_id': 55193,
                                                  'source_slots': [67],
                                                  'source_situation': 'ground strikes / grapples / '
                                                                      'submissions',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Missile Dropkick 3',
                                                  'move_id': 45090,
                                                  'source_slots': [144],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Brain Chop 2',
                                                  'move_id': 45024,
                                                  'source_slots': [145],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Body Splash 7',
                                                  'move_id': 45158,
                                                  'source_slots': [147],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Diving Elbow Drop 6',
                                                  'move_id': 45132,
                                                  'source_slots': [148],
                                                  'source_situation': 'diving (top rope)',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Body Splash 3',
                                                  'move_id': 45700,
                                                  'source_slots': [153],
                                                  'source_situation': 'springboard',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Reversal - Spingboard Overhead Chop',
                                                  'move_id': 45821,
                                                  'source_slots': [156],
                                                  'source_situation': 'springboard / diving',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'dive_top_grounded',
                                                  'move': 'Slingshot Plancha',
                                                  'move_id': 45362,
                                                  'source_slots': [164],
                                                  'source_situation': 'outside dives',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Figure 4 Leglock 3',
                                                  'move_id': 58225,
                                                  'source_slots': [174],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Neck Crank 2',
                                                  'move_id': 58405,
                                                  'source_slots': [175],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'},
                                                 {'slot': 'hold_stand_sub_1',
                                                  'move': 'Surfboard Stretch 2',
                                                  'move_id': 58404,
                                                  'source_slots': [176],
                                                  'source_situation': 'barricade / outside',
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': '2k26-data-only — no Bannon clip '
                                                                 'yet (WWE 2K26 '
                                                                 'CharMoveSetDataTable.jsfb, '
                                                                 'charId 1117)',
                                                  'kind': 'key'}]}}},
 'ricochet': {'name': 'Ricochet',
              'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                    'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                  'charId 822 (Ricochet); 221 of 358 slots '
                                                  'assigned',
                                    'note': "Ricochet's WWE 2K26 moveset (charId 822, proven by "
                                            'the moveset fingerprint: 630 Senton + Vertigo + Puma '
                                            'Comeback + One & Only Feint + Gun Stun). Ricochet is '
                                            'his OWN character (Mars, 2026-11-21 ~19:00) — split '
                                            'from The Aerialist; Will Ospreay IS The Aerialist now '
                                            '(see the_aerialist, moveset owed). Canon name TBD — '
                                            "Mars's call.",
                                    'coverage': {'slots_total': 358,
                                                 'slots_assigned': 221,
                                                 'moves_in_registry': 28,
                                                 'note': 'Finishers + signatures (slots 38-47) + '
                                                         'top-rope / springboard / outside dives + '
                                                         'genuine submission holds. The full '
                                                         '358-slot set stays in the 2K26 moveset '
                                                         'library; the registry holds the defining '
                                                         'moves.'},
                                    'moves': [{'slot': 'dive_top_grounded',
                                               'move': '630 Senton',
                                               'move_id': 45145,
                                               'source_slots': [40],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'finisher'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Middle Rope 630 Senton',
                                               'move_id': 45223,
                                               'source_slots': [41],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'finisher'},
                                              {'slot': 'grapple_front_heavy',
                                               'move': 'Pumphandle Half Nelson Driver',
                                               'move_id': 50779,
                                               'source_slots': [45, 47],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'finisher'},
                                              {'slot': 'grapple_front_heavy',
                                               'move': 'Gory Bomb 1',
                                               'move_id': 50339,
                                               'source_slots': [46],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'finisher'},
                                              {'slot': 'grapple_front_heavy',
                                               'move': 'Downward Spiral',
                                               'move_id': 50383,
                                               'source_slots': [38],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'signature'},
                                              {'slot': 'stand_heavy_neutral',
                                               'move': "Fireman's Carry Roundhouse Kick",
                                               'move_id': 50774,
                                               'source_slots': [39],
                                               'source_situation': 'signatures / finishers',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'signature'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Dragonrana',
                                               'move_id': 45002,
                                               'source_slots': [144],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Heel Kick',
                                               'move_id': 45014,
                                               'source_slots': [145],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Phoenix Splash',
                                               'move_id': 45261,
                                               'source_slots': [148],
                                               'source_situation': 'diving (top rope)',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Running Springboard Roundhouse 1',
                                               'move_id': 45314,
                                               'source_slots': [150],
                                               'source_situation': 'springboard',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard Cutter 2',
                                               'move_id': 45325,
                                               'source_slots': [151],
                                               'source_situation': 'springboard',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Running Tornado DDT 3',
                                               'move_id': 45711,
                                               'source_slots': [152],
                                               'source_situation': 'springboard',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard European Uppercut',
                                               'move_id': 45811,
                                               'source_slots': [156],
                                               'source_situation': 'springboard / diving',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard Moonsault 1',
                                               'move_id': 45300,
                                               'source_slots': [157],
                                               'source_situation': 'springboard / diving',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Running Springboard Phoenix Splash 1',
                                               'move_id': 45308,
                                               'source_slots': [158],
                                               'source_situation': 'springboard / diving',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard Moonsault 5',
                                               'move_id': 45715,
                                               'source_slots': [159],
                                               'source_situation': 'springboard / diving',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard 450 1',
                                               'move_id': 45543,
                                               'source_slots': [163],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Slingshot Corkscrew Plancha',
                                               'move_id': 45350,
                                               'source_slots': [164],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Rope Step Corkscrew Plancha',
                                               'move_id': 45617,
                                               'source_slots': [165],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Imploding Plancha',
                                               'move_id': 45552,
                                               'source_slots': [166],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Springboard Shooting Star 2',
                                               'move_id': 45354,
                                               'source_slots': [167],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'One & Only Feint',
                                               'move_id': 45619,
                                               'source_slots': [168],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'dive_top_grounded',
                                               'move': 'Diving Moonsault 2',
                                               'move_id': 45566,
                                               'source_slots': [169],
                                               'source_situation': 'outside dives',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Tequila Sunrise 1',
                                               'move_id': 58035,
                                               'source_slots': [171],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Fujiwara Armbar 3',
                                               'move_id': 58112,
                                               'source_slots': [172],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Elevated Boston Crab',
                                               'move_id': 58213,
                                               'source_slots': [174],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Chin Lock 1',
                                               'move_id': 58400,
                                               'source_slots': [175],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'},
                                              {'slot': 'hold_stand_sub_1',
                                               'move': 'Seated Abdominal Stretch',
                                               'move_id': 58406,
                                               'source_slots': [176],
                                               'source_situation': 'barricade / outside',
                                               'library_move': None,
                                               'clip': None,
                                               'clip_status': '2k26-data-only — no Bannon clip yet '
                                                              '(WWE 2K26 '
                                                              'CharMoveSetDataTable.jsfb, charId '
                                                              '822)',
                                               'kind': 'key'}]}}},
 'the_aerialist': {'name': 'The Aerialist',
                   'movesets': {'owed': {'source_game': 'None — no moveset in any held game',
                                         'source_ref': 'No source data held.',
                                         'note': 'Will Ospreay IS The Aerialist (Mars, 2026-11-21 '
                                                 '~19:00 — split from Ricochet, who has his own '
                                                 'entry under ricochet). Ospreay has NO moveset in '
                                                 'any held game: he is AEW, not WWE — not in 2K26 '
                                                 '(confirmed by the stock audit), in none of the '
                                                 'AKI N64 games (too young for them). His moveset '
                                                 'needs an AEW-game pull or a later 2K pull if he '
                                                 'ever appears in one. 0 moves recorded — nothing '
                                                 'invented.',
                                         'coverage': {'slots_total': 358,
                                                      'slots_assigned': 0,
                                                      'moves_in_registry': 0,
                                                      'note': 'No moveset data held — the 358-slot '
                                                              'set is owed, not empty by design.'},
                                         'moves': []}}},
 'mokk_gnarly': {'name': 'Mokk Gnarly',
                 'movesets': {'no_mercy': {'source_game': 'WWF No Mercy (N64, 2000)',
                                           'source_ref': 'WWF No Mercy (N64, 2000) ROM moveset '
                                                         'file 0x234 (Matt); 109 distinct moves / '
                                                         '129 slots',
                                           'coverage': {'moves_distinct': 109,
                                                        'moves_slots': 129,
                                                        'moves_in_registry': 24,
                                                        'note': 'Strong grapples + flying/diving '
                                                                'attacks + strong strikes. NO '
                                                                'finisher/signature claims: the '
                                                                'AKI Tier 0 batch does not map '
                                                                'finishers (gaps.md) and its '
                                                                'Special slots are misaligned '
                                                                '(Austin/Kane/HBK/Angle specials '
                                                                'all wrong), so Special moves are '
                                                                'excluded entirely. The full set '
                                                                'stays in the AKI Tier 0 library.'},
                                           'moves': [{'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Diving Elbow 4',
                                                      'aki_anim_file_id': '41B6',
                                                      'aki_anim_id': 3732,
                                                      'aki_categories': ['Running Flying Attack '
                                                                         'From Apron'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41B6 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'corner_strike',
                                                      'move': 'No Mercy Double Underhook Suplex 2',
                                                      'aki_anim_file_id': '3D0A',
                                                      'aki_anim_id': 2536,
                                                      'aki_categories': ['Front Turnbuckle Grapple '
                                                                         'Strong'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3D0A (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Dropkick 2',
                                                      'aki_anim_file_id': '41E8',
                                                      'aki_anim_id': 3782,
                                                      'aki_categories': ['Flying Attack To Ring '
                                                                         'From Apron (standing '
                                                                         'Opp)'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41E8 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Elbow Drop',
                                                      'aki_anim_file_id': '4120',
                                                      'aki_anim_id': 3582,
                                                      'aki_categories': ['Flying Attack Strong '
                                                                         'Laying Opponent'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 4120 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Elbow Strike 3',
                                                      'aki_anim_file_id': '40BF',
                                                      'aki_anim_id': 3485,
                                                      'aki_categories': ['Flying Attack Standing '
                                                                         'Opponent'],
                                                      'aki_damage': 18,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 40BF (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Guillotine',
                                                      'aki_anim_file_id': '41C7',
                                                      'aki_anim_id': 3749,
                                                      'aki_categories': ['(apron) Strong Grapple '
                                                                         'From Apron'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41C7 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Hopping Rolling Pin',
                                                      'aki_anim_file_id': '359F',
                                                      'aki_anim_id': 637,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 23,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 359F (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_back_heavy',
                                                      'move': 'No Mercy Jumping Armbar',
                                                      'aki_anim_file_id': '3938',
                                                      'aki_anim_id': 1558,
                                                      'aki_categories': ['Back Strong Grapple'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3938 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Kane Diving Lariat',
                                                      'aki_anim_file_id': '40C5',
                                                      'aki_anim_id': 3491,
                                                      'aki_categories': ['Flying Attack Standing '
                                                                         'Opponent'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 40C5 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Knee Smash',
                                                      'aki_anim_file_id': '366F',
                                                      'aki_anim_id': 845,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 366F (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Low Down',
                                                      'aki_anim_file_id': '40C6',
                                                      'aki_anim_id': 3492,
                                                      'aki_categories': ['Flying Attack Weak '
                                                                         'Laying Opponent'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 40C6 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Military Press',
                                                      'aki_anim_file_id': '3403',
                                                      'aki_anim_id': 225,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3403 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Mongolian Chop 2',
                                                      'aki_anim_file_id': '40B7',
                                                      'aki_anim_id': 3477,
                                                      'aki_categories': ['Flying Attack Standing '
                                                                         'Opponent'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 40B7 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Northern Lights Suplex 01',
                                                      'aki_anim_file_id': '3543',
                                                      'aki_anim_id': 545,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 22,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3543 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Powerbomb Pin 02',
                                                      'aki_anim_file_id': '3513',
                                                      'aki_anim_id': 497,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3513 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_back_heavy',
                                                      'move': 'No Mercy Reverse Suplex 2',
                                                      'aki_anim_file_id': '3860',
                                                      'aki_anim_id': 1342,
                                                      'aki_categories': ['Back Strong Grapple'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3860 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Rope Flip',
                                                      'aki_anim_file_id': '4190',
                                                      'aki_anim_id': 3694,
                                                      'aki_categories': ['Running Diving Attack'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 4190 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Sidewalk Slam',
                                                      'aki_anim_file_id': '3439',
                                                      'aki_anim_id': 279,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 18,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3439 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Slingshot Body Splash',
                                                      'aki_anim_file_id': '41ED',
                                                      'aki_anim_id': 3787,
                                                      'aki_categories': ['Flying Attack To Ring '
                                                                         'From Apron (laying Opp)'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41ED (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Somersault Kick',
                                                      'aki_anim_file_id': '34AD',
                                                      'aki_anim_id': 395,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 10,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 34AD (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Suicide Dive',
                                                      'aki_anim_file_id': '419E',
                                                      'aki_anim_id': 3708,
                                                      'aki_categories': ['Running Diving Attack'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 419E (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Sunset Flip Over Ropes',
                                                      'aki_anim_file_id': '41C3',
                                                      'aki_anim_id': 3745,
                                                      'aki_categories': ['(apron) Strong Grapple '
                                                                         'From Apron'],
                                                      'aki_damage': 23,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41C3 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'corner_strike',
                                                      'move': 'No Mercy Super RB',
                                                      'aki_anim_file_id': '3D0E',
                                                      'aki_anim_id': 2540,
                                                      'aki_categories': ['Front Turnbuckle Grapple '
                                                                         'Strong'],
                                                      'aki_damage': 22,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 3D0E (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Vaulting Body Press',
                                                      'aki_anim_file_id': '41A8',
                                                      'aki_anim_id': 3718,
                                                      'aki_categories': ['Flying Attack To '
                                                                         'Outside'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x234, anim 41A8 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'}]},
                              'wm2k': {'source_game': 'WWF WrestleMania 2000 (N64, 1999)',
                                       'source_ref': 'WWF WrestleMania 2000 (N64, 1999) ROM '
                                                     'moveset file 0x404 (Matt Hardy); 102 '
                                                     'distinct moves / 125 slots',
                                       'coverage': {'moves_distinct': 102,
                                                    'moves_slots': 125,
                                                    'moves_in_registry': 12,
                                                    'note': 'Strong grapples + flying/diving '
                                                            'attacks + strong strikes. NO '
                                                            'finisher/signature claims: the AKI '
                                                            'Tier 0 batch does not map finishers '
                                                            '(gaps.md) and its Special slots are '
                                                            'misaligned (Austin/Kane/HBK/Angle '
                                                            'specials all wrong), so Special moves '
                                                            'are excluded entirely. The full set '
                                                            'stays in the AKI Tier 0 library.'},
                                       'moves': [{'slot': 'grapple_front_heavy',
                                                  'move': 'Canadian crossface headlock',
                                                  'aki_anim_file_id': '2082',
                                                  'aki_anim_id': 1703,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 0,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 2082 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'Fake diving attack and diving attack',
                                                  'aki_anim_file_id': '2639',
                                                  'aki_anim_id': 3166,
                                                  'aki_categories': ['Running Turnbuckle Attack+'],
                                                  'aki_damage': 12,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 2639 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'Muay Thai roundhouse',
                                                  'aki_anim_file_id': '20E9',
                                                  'aki_anim_id': 1806,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 7,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 20E9 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Chyna low blow',
                                                  'aki_anim_file_id': '210B',
                                                  'aki_anim_id': 1840,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 5,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 210B (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Diving moon sault',
                                                  'aki_anim_file_id': '25CA',
                                                  'aki_anim_id': 3055,
                                                  'aki_categories': ['Strong Attack'],
                                                  'aki_damage': 15,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 25CA (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Double underhook suplex 2',
                                                  'aki_anim_file_id': '22B3',
                                                  'aki_anim_id': 2264,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 20,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 22B3 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Fast spinning wheel kick',
                                                  'aki_anim_file_id': '20CE',
                                                  'aki_anim_id': 1779,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 6,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 20CE (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Headbutt to groin',
                                                  'aki_anim_file_id': '253E',
                                                  'aki_anim_id': 2915,
                                                  'aki_categories': ['Turnbuckle Attack'],
                                                  'aki_damage': 8,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 253E (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Indian deathlock',
                                                  'aki_anim_file_id': '256C',
                                                  'aki_anim_id': 2961,
                                                  'aki_categories': ['Turnbuckle Attack'],
                                                  'aki_damage': 5,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 256C (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Knee strike 2',
                                                  'aki_anim_file_id': '25BF',
                                                  'aki_anim_id': 3044,
                                                  'aki_categories': ['Strong Attack'],
                                                  'aki_damage': 7,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 25BF (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Knee strikes',
                                                  'aki_anim_file_id': '2263',
                                                  'aki_anim_id': 2184,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 5,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 2263 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Super RB',
                                                  'aki_anim_file_id': '22B5',
                                                  'aki_anim_id': 2266,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 22,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x404, anim 22B5 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'}]}}},
 'sam_kennedy': {'name': 'Sam Kennedy',
                 'movesets': {'no_mercy': {'source_game': 'WWF No Mercy (N64, 2000)',
                                           'source_ref': 'WWF No Mercy (N64, 2000) ROM moveset '
                                                         'file 0x270 (Shane); 101 distinct moves / '
                                                         '121 slots',
                                           'coverage': {'moves_distinct': 101,
                                                        'moves_slots': 121,
                                                        'moves_in_registry': 16,
                                                        'note': 'Strong grapples + flying/diving '
                                                                'attacks + strong strikes. NO '
                                                                'finisher/signature claims: the '
                                                                'AKI Tier 0 batch does not map '
                                                                'finishers (gaps.md) and its '
                                                                'Special slots are misaligned '
                                                                '(Austin/Kane/HBK/Angle specials '
                                                                'all wrong), so Special moves are '
                                                                'excluded entirely. The full set '
                                                                'stays in the AKI Tier 0 library.'},
                                           'moves': [{'slot': 'dive_top_grounded',
                                                      'move': 'Back Flip Splash 02',
                                                      'aki_anim_file_id': '40CB',
                                                      'aki_anim_id': 3497,
                                                      'aki_categories': ['Flying Attack Weak '
                                                                         'Laying Opponent'],
                                                      'aki_damage': 40,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 40CB (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'Chokeslam from Hell',
                                                      'aki_anim_file_id': '34EB',
                                                      'aki_anim_id': 457,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 25,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 34EB (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Asai Moonsault',
                                                      'aki_anim_file_id': '41B2',
                                                      'aki_anim_id': 3728,
                                                      'aki_categories': ['Flying Attack From '
                                                                         'Apron'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 41B2 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_back_heavy',
                                                      'move': 'No Mercy Back Side Slam',
                                                      'aki_anim_file_id': '388C',
                                                      'aki_anim_id': 1386,
                                                      'aki_categories': ['Back Strong Grapple'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 388C (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Baseball Slide',
                                                      'aki_anim_file_id': '41A0',
                                                      'aki_anim_id': 3710,
                                                      'aki_categories': ['Running Diving Attack'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 41A0 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Bearhug',
                                                      'aki_anim_file_id': '36B1',
                                                      'aki_anim_id': 911,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 36B1 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Diving Body Press',
                                                      'aki_anim_file_id': '4198',
                                                      'aki_anim_id': 3702,
                                                      'aki_categories': ['Running Diving Attack'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 4198 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Diving Moonsault',
                                                      'aki_anim_file_id': '40C3',
                                                      'aki_anim_id': 3489,
                                                      'aki_categories': ['Flying Attack Standing '
                                                                         'Opponent'],
                                                      'aki_damage': 30,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 40C3 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Flying Body Press',
                                                      'aki_anim_file_id': '40BD',
                                                      'aki_anim_id': 3483,
                                                      'aki_categories': ['Flying Attack Standing '
                                                                         'Opponent'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 40BD (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Giant Headbutt',
                                                      'aki_anim_file_id': '3673',
                                                      'aki_anim_id': 849,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 22,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 3673 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Guillotine',
                                                      'aki_anim_file_id': '41C7',
                                                      'aki_anim_id': 3749,
                                                      'aki_categories': ['(apron) Strong Grapple '
                                                                         'From Apron'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 41C7 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Guillotine Choke',
                                                      'aki_anim_file_id': '3659',
                                                      'aki_anim_id': 823,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 10,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 3659 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Guillotine Drop',
                                                      'aki_anim_file_id': '41C5',
                                                      'aki_anim_id': 3747,
                                                      'aki_categories': ['(apron) Strong Grapple '
                                                                         'From Apron'],
                                                      'aki_damage': 15,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 41C5 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'grapple_front_heavy',
                                                      'move': 'No Mercy Hopping Sunset Flip Pin',
                                                      'aki_anim_file_id': '35A9',
                                                      'aki_anim_id': 647,
                                                      'aki_categories': ['Front Strong Grapple'],
                                                      'aki_damage': 23,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 35A9 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'corner_strike',
                                                      'move': 'No Mercy Super RB',
                                                      'aki_anim_file_id': '3D0E',
                                                      'aki_anim_id': 2540,
                                                      'aki_categories': ['Front Turnbuckle Grapple '
                                                                         'Strong'],
                                                      'aki_damage': 22,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 3D0E (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'},
                                                     {'slot': 'dive_top_grounded',
                                                      'move': 'No Mercy Vaulting Body Press',
                                                      'aki_anim_file_id': '41A8',
                                                      'aki_anim_id': 3718,
                                                      'aki_categories': ['Flying Attack To '
                                                                         'Outside'],
                                                      'aki_damage': 20,
                                                      'library_move': None,
                                                      'clip': None,
                                                      'clip_status': 'aki-data-only — WWF No Mercy '
                                                                     '(N64, 2000) ROM moveset file '
                                                                     '0x270, anim 41A8 (AKI '
                                                                     'library clip_status: '
                                                                     'linked); no Bannon clip '
                                                                     'linked yet',
                                                      'kind': 'key'}]},
                              'wm2k': {'source_game': 'WWF WrestleMania 2000 (N64, 1999)',
                                       'source_ref': 'WWF WrestleMania 2000 (N64, 1999) ROM '
                                                     'moveset file 0x41e (Shane McMahon); 77 '
                                                     'distinct moves / 119 slots',
                                       'coverage': {'moves_distinct': 77,
                                                    'moves_slots': 119,
                                                    'moves_in_registry': 9,
                                                    'note': 'Strong grapples + flying/diving '
                                                            'attacks + strong strikes. NO '
                                                            'finisher/signature claims: the AKI '
                                                            'Tier 0 batch does not map finishers '
                                                            '(gaps.md) and its Special slots are '
                                                            'misaligned (Austin/Kane/HBK/Angle '
                                                            'specials all wrong), so Special moves '
                                                            'are excluded entirely. The full set '
                                                            'stays in the AKI Tier 0 library.'},
                                       'moves': [{'slot': 'grapple_front_heavy',
                                                  'move': 'Canadian crossface headlock',
                                                  'aki_anim_file_id': '2082',
                                                  'aki_anim_id': 1703,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 0,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 2082 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'Diving spinning wheel kick',
                                                  'aki_anim_file_id': '25C7',
                                                  'aki_anim_id': 3052,
                                                  'aki_categories': ['Strong Attack'],
                                                  'aki_damage': 15,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 25C7 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'Muay Thai roundhouse',
                                                  'aki_anim_file_id': '20E9',
                                                  'aki_anim_id': 1806,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 7,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 20E9 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Big kick',
                                                  'aki_anim_file_id': '20AC',
                                                  'aki_anim_id': 1745,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 7,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 20AC (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Bronco buster',
                                                  'aki_anim_file_id': '22CB',
                                                  'aki_anim_id': 2288,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 26,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 22CB (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Fast spinning wheel kick',
                                                  'aki_anim_file_id': '20CE',
                                                  'aki_anim_id': 1779,
                                                  'aki_categories': ['Back Strong Turnbuckle '
                                                                     'Grapple'],
                                                  'aki_damage': 6,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 20CE (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Figure 4 pin',
                                                  'aki_anim_file_id': '2500',
                                                  'aki_anim_id': 2853,
                                                  'aki_categories': ['Turnbuckle Attack'],
                                                  'aki_damage': 23,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 2500 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'corner_strike',
                                                  'move': 'WM2000 Indian deathlock',
                                                  'aki_anim_file_id': '256C',
                                                  'aki_anim_id': 2961,
                                                  'aki_categories': ['Turnbuckle Attack'],
                                                  'aki_damage': 5,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 256C (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'},
                                                 {'slot': 'grapple_front_heavy',
                                                  'move': 'WM2000 Knee strikes',
                                                  'aki_anim_file_id': '2263',
                                                  'aki_anim_id': 2184,
                                                  'aki_categories': ['Front Strong Grapple'],
                                                  'aki_damage': 5,
                                                  'library_move': None,
                                                  'clip': None,
                                                  'clip_status': 'aki-data-only — WWF WrestleMania '
                                                                 '2000 (N64, 1999) ROM moveset '
                                                                 'file 0x41e, anim 2263 (AKI '
                                                                 'library clip_status: gap); no '
                                                                 'Bannon clip linked yet',
                                                  'kind': 'key'}]}}},
           # Locomotive appended 2026-11-22 (v3 camera-fix lane): the
           # full generator cannot run without western-heart inputs,
           # so this entry is hand-built from locomotive_SOURCES.md +
           # _nm_resolved.json and kept in sync with the JSON by
           # build_locomotive_registry.py (same dict, two forms).
           'locomotive': {'name': 'Locomotive',
            'movesets': {'no_mercy': {'source_game': 'WWF No Mercy (N64, 2000)',
                                      'source_ref': 'WWF No Mercy (N64, 2000) ROM moveset file 0x246 (Albert); 98 '
                                                    'distinct moves / 119 slots',
                                      'coverage': {'moves_distinct': 98,
                                                   'moves_slots': 119,
                                                   'moves_in_registry': 61,
                                                   'note': 'Curated-109 filled slots (65 total: 61 No Mercy + 4 2K26 '
                                                           'file-known gap-fillers). Finishers/signatures ARE mapped '
                                                           'here (hand-built from ROM 0x246, unlike the Tier 0 batch). '
                                                           'The full 98-move set stays in roster_movesets.json.'},
                                      'moves': [{'slot': 'apron_drag',
                                                 'move': 'No Mercy Club to Chest',
                                                 'aki_anim_file_id': '41BB',
                                                 'aki_anim_id': 3737,
                                                 'aki_categories': ['(ringside) Grapple To Apron Weak/strong/special'],
                                                 'aki_damage': 10,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41BB (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'apron_strike_out',
                                                 'move': 'No Mercy Middle Kick',
                                                 'aki_anim_file_id': '41DD',
                                                 'aki_anim_id': 3771,
                                                 'aki_categories': ['(apron) Apron Attack To Inside'],
                                                 'aki_damage': 3,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41DD (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'corner_grapple_heavy',
                                                 'move': 'No Mercy Mudhole Stomping',
                                                 'aki_anim_file_id': '3CC6',
                                                 'aki_anim_id': 2468,
                                                 'aki_categories': ['Front Turnbuckle Grapple Strong'],
                                                 'aki_damage': 12,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3CC6 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'corner_grapple_light',
                                                 'move': 'Multiple Chops',
                                                 'aki_anim_file_id': '3C8A',
                                                 'aki_anim_id': 2408,
                                                 'aki_categories': ['Front Turnbuckle Grapple Weak'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3C8A (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'corner_running',
                                                 'move': 'No Mercy Body Attack',
                                                 'aki_anim_file_id': '3BA5',
                                                 'aki_anim_id': 2179,
                                                 'aki_categories': ['Running Attack (opp Standing)'],
                                                 'aki_damage': 10,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3BA5 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'corner_strike',
                                                 'move': 'No Mercy Multiple Clothesline',
                                                 'aki_anim_file_id': '3C80',
                                                 'aki_anim_id': 2398,
                                                 'aki_categories': ['Front Turnbuckle Grapple Weak'],
                                                 'aki_damage': 3,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3C80 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'dive_outside',
                                                 'move': 'No Mercy Asai Moonsault',
                                                 'aki_anim_file_id': '41B2',
                                                 'aki_anim_id': 3728,
                                                 'aki_categories': ['Flying Attack From Apron'],
                                                 'aki_damage': 20,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41B2 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'dive_top_grounded',
                                                 'move': 'No Mercy Diving Elbow 3',
                                                 'aki_anim_file_id': '41B1',
                                                 'aki_anim_id': 3727,
                                                 'aki_categories': ['Turnbuckle Inside Attack'],
                                                 'aki_damage': 15,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41B1 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'dive_top_standing',
                                                 'move': 'No Mercy Diving Moonsault',
                                                 'aki_anim_file_id': '40C3',
                                                 'aki_anim_id': 3489,
                                                 'aki_categories': ['Flying Attack Standing Opponent'],
                                                 'aki_damage': 30,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 40C3 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'fin_2',
                                                 'move': "Tiger Suplex '85 Pin",
                                                 'aki_anim_file_id': '397E',
                                                 'aki_anim_id': 1628,
                                                 'aki_categories': ['Back Special Grapple'],
                                                 'aki_damage': 40,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 397E (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'finisher'},
                                                {'slot': 'fin_3',
                                                 'move': 'No Mercy Diving Moonsault',
                                                 'aki_anim_file_id': '40C3',
                                                 'aki_anim_id': 3489,
                                                 'aki_categories': ['Flying Attack Standing Opponent'],
                                                 'aki_damage': 30,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 40C3 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'finisher'},
                                                {'slot': 'grapple_back_heavy',
                                                 'move': 'No Mercy Sideslam',
                                                 'aki_anim_file_id': '3862',
                                                 'aki_anim_id': 1344,
                                                 'aki_categories': ['Back Weak Grapple'],
                                                 'aki_damage': 20,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3862 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'grapple_back_light',
                                                 'move': 'No Mercy Back Rake',
                                                 'aki_anim_file_id': '386E',
                                                 'aki_anim_id': 1356,
                                                 'aki_categories': ['Back Weak Grapple'],
                                                 'aki_damage': 15,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 386E (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'grapple_front_heavy',
                                                 'move': 'No Mercy Michinoku Driver',
                                                 'aki_anim_file_id': '3589',
                                                 'aki_anim_id': 615,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 25,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3589 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'grapple_front_light',
                                                 'move': 'No Mercy Scoop Slam',
                                                 'aki_anim_file_id': '339F',
                                                 'aki_anim_id': 125,
                                                 'aki_categories': ['Front Weak Grapple A'],
                                                 'aki_damage': 10,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 339F (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_down_grapple_light',
                                                 'move': 'No Mercy Rear Naked Choke /Delay',
                                                 'aki_anim_file_id': '3E7B',
                                                 'aki_anim_id': 2905,
                                                 'aki_categories': ['Upper Body Facing Down Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3E7B (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_down_strike',
                                                 'move': 'No Mercy Elbow Drop 06',
                                                 'aki_anim_file_id': '4088',
                                                 'aki_anim_id': 3430,
                                                 'aki_categories': ['Standing Ground Attack'],
                                                 'aki_damage': 4,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4088 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_down_submission',
                                                 'move': 'No Mercy Reverse Achilles Lock',
                                                 'aki_anim_file_id': '4038',
                                                 'aki_anim_id': 3350,
                                                 'aki_categories': ['Lower Body Facing Down Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4038 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_seated_grapple',
                                                 'move': 'No Mercy Camel Clutch 2',
                                                 'aki_anim_file_id': '3F0F',
                                                 'aki_anim_id': 3053,
                                                 'aki_categories': ['Upper Body Sitting Down Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3F0F (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_seated_strike',
                                                 'move': 'No Mercy Double Axe Handle 2',
                                                 'aki_anim_file_id': '3F56',
                                                 'aki_anim_id': 3124,
                                                 'aki_categories': ['Sitting Ground Attack'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3F56 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_up_grapple_light',
                                                 'move': 'No Mercy Choke Hold',
                                                 'aki_anim_file_id': '3DF3',
                                                 'aki_anim_id': 2769,
                                                 'aki_categories': ['Upper Body Facing Up Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3DF3 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_up_strike',
                                                 'move': 'Stomp 01 2',
                                                 'aki_anim_file_id': '408A',
                                                 'aki_anim_id': 3432,
                                                 'aki_categories': ['Standing Ground Attack'],
                                                 'aki_damage': 2,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 408A (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'ground_up_submission',
                                                 'move': 'No Mercy Figure 4 Leg Lock',
                                                 'aki_anim_file_id': '3FFC',
                                                 'aki_anim_id': 3290,
                                                 'aki_categories': ['Lower Body Facing Up Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3FFC (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_ground_sub_1',
                                                 'move': 'No Mercy Sleeper Hold 3',
                                                 'aki_anim_file_id': '3EB5',
                                                 'aki_anim_id': 2963,
                                                 'aki_categories': ['Upper Body Sitting Up Ground Grapple'],
                                                 'aki_damage': 8,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3EB5 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_ground_sub_2',
                                                 'move': 'No Mercy Rear Naked Choke /Delay',
                                                 'aki_anim_file_id': '3E7B',
                                                 'aki_anim_id': 2905,
                                                 'aki_categories': ['Upper Body Facing Down Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3E7B (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_limb_arm',
                                                 'move': 'No Mercy Arm Breaker',
                                                 'aki_anim_file_id': '41C9',
                                                 'aki_anim_id': 3751,
                                                 'aki_categories': ['(apron) Strong Grapple From Apron'],
                                                 'aki_damage': 10,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41C9 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_limb_leg',
                                                 'move': 'No Mercy Reverse Achilles Lock',
                                                 'aki_anim_file_id': '4038',
                                                 'aki_anim_id': 3350,
                                                 'aki_categories': ['Lower Body Facing Down Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4038 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_stand_sub_1',
                                                 'move': 'No Mercy Guillotine Choke',
                                                 'aki_anim_file_id': '3659',
                                                 'aki_anim_id': 823,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 10,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3659 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'hold_working_1',
                                                 'move': 'No Mercy Choke Hold',
                                                 'aki_anim_file_id': '3DF3',
                                                 'aki_anim_id': 2769,
                                                 'aki_categories': ['Upper Body Facing Up Ground Grapple'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3DF3 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_comeback',
                                                 'move': 'No Mercy Jumping Side Hook Kick',
                                                 'aki_anim_file_id': '3D76',
                                                 'aki_anim_id': 2644,
                                                 'aki_categories': ['Recovering Attack'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3D76 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_dirty_1',
                                                 'move': 'No Mercy Back Rake',
                                                 'aki_anim_file_id': '386E',
                                                 'aki_anim_id': 1356,
                                                 'aki_categories': ['Back Weak Grapple'],
                                                 'aki_damage': 15,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 386E (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_drag_attack',
                                                 'move': 'No Mercy Stomp 3',
                                                 'aki_anim_file_id': '41E4',
                                                 'aki_anim_id': 3778,
                                                 'aki_categories': ['(sliding Attack, Stomp?)'],
                                                 'aki_damage': 2,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41E4 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_run_grapple',
                                                 'move': 'No Mercy Bulldog 2',
                                                 'aki_anim_file_id': '4172',
                                                 'aki_anim_id': 3664,
                                                 'aki_categories': ['Running Back Grapple'],
                                                 'aki_damage': 15,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4172 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_run_strike',
                                                 'move': 'Front Round Dropkick',
                                                 'aki_anim_file_id': '3BD2',
                                                 'aki_anim_id': 2224,
                                                 'aki_categories': ['Running Attack (opp Standing)'],
                                                 'aki_damage': 11,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3BD2 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'other_show_1',
                                                 'move': 'Pimp Lariat',
                                                 'aki_anim_file_id': '3B5B',
                                                 'aki_anim_id': 2105,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 6,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3B5B (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'pre_pose',
                                                 'move': 'Taunt 091',
                                                 'aki_anim_file_id': '42CF',
                                                 'aki_anim_id': 4013,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 42CF (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'pre_taunt',
                                                 'move': 'No Mercy Taunt 001 3',
                                                 'aki_anim_file_id': '42FF',
                                                 'aki_anim_id': 4061,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 42FF (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'rope_rebound_grapple',
                                                 'move': 'Rock Spinebuster',
                                                 'aki_anim_file_id': '3A7F',
                                                 'aki_anim_id': 1885,
                                                 'aki_categories': ['Special Irish Whip Grapple'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3A7F (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'rope_rebound_strike',
                                                 'move': 'No Mercy Running Headbutt',
                                                 'aki_anim_file_id': '3BCE',
                                                 'aki_anim_id': 2220,
                                                 'aki_categories': ['Running Attack (opp Standing)'],
                                                 'aki_damage': 9,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3BCE (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'run_grapple',
                                                 'move': 'No Mercy Swinging Neck Breaker',
                                                 'aki_anim_file_id': '4154',
                                                 'aki_anim_id': 3634,
                                                 'aki_categories': ['Running Front Grapple'],
                                                 'aki_damage': 15,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4154 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'run_strike',
                                                 'move': 'No Mercy Clothesline L 02',
                                                 'aki_anim_file_id': '3B75',
                                                 'aki_anim_id': 2131,
                                                 'aki_categories': ['Running Attack (opp Standing)'],
                                                 'aki_damage': 11,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3B75 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'sig_1',
                                                 'move': 'No Mercy Michinoku Driver',
                                                 'aki_anim_file_id': '3589',
                                                 'aki_anim_id': 615,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 25,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3589 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'signature'},
                                                {'slot': 'sig_2',
                                                 'move': 'No Mercy Double Arm DDT',
                                                 'aki_anim_file_id': '34D7',
                                                 'aki_anim_id': 437,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 25,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 34D7 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'signature'},
                                                {'slot': 'sig_3',
                                                 'move': 'No Mercy Knee Smash',
                                                 'aki_anim_file_id': '366F',
                                                 'aki_anim_id': 845,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 25,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 366F (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'signature'},
                                                {'slot': 'sig_4',
                                                 'move': 'No Mercy Front Face Pancake',
                                                 'aki_anim_file_id': '3625',
                                                 'aki_anim_id': 771,
                                                 'aki_categories': ['Front Strong Grapple'],
                                                 'aki_damage': 22,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3625 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'signature'},
                                                {'slot': 'sig_5',
                                                 'move': 'Rock Spinebuster',
                                                 'aki_anim_file_id': '3A7F',
                                                 'aki_anim_id': 1885,
                                                 'aki_categories': ['Special Irish Whip Grapple'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3A7F (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'signature'},
                                                {'slot': 'stand_heavy_down',
                                                 'move': 'Spinning Wheel Kick 02',
                                                 'aki_anim_file_id': '3B3C',
                                                 'aki_anim_id': 2074,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 7,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3B3C (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_heavy_left',
                                                 'move': 'No Mercy Jumping Front Dropkick',
                                                 'aki_anim_file_id': '3AD3',
                                                 'aki_anim_id': 1969,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3AD3 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_heavy_neutral',
                                                 'move': 'Pimp Lariat',
                                                 'aki_anim_file_id': '3B5B',
                                                 'aki_anim_id': 2105,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 6,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3B5B (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_heavy_right',
                                                 'move': 'No Mercy Throat Thrust 01',
                                                 'aki_anim_file_id': '3AB9',
                                                 'aki_anim_id': 1943,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 5,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3AB9 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_heavy_up',
                                                 'move': 'Backhand Blow 02',
                                                 'aki_anim_file_id': '3B16',
                                                 'aki_anim_id': 2036,
                                                 'aki_categories': ['Strong Striking'],
                                                 'aki_damage': 6,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3B16 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_light_down',
                                                 'move': 'No Mercy Front Kick 01',
                                                 'aki_anim_file_id': '333C',
                                                 'aki_anim_id': 26,
                                                 'aki_categories': ['(standing) Weak Leg Striking'],
                                                 'aki_damage': 3,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 333C (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_light_left',
                                                 'move': 'No Mercy Front Kick 05',
                                                 'aki_anim_file_id': '3340',
                                                 'aki_anim_id': 30,
                                                 'aki_categories': ['(standing) Weak Leg Striking'],
                                                 'aki_damage': 3,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3340 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_light_neutral',
                                                 'move': 'Chop 03',
                                                 'aki_anim_file_id': '332A',
                                                 'aki_anim_id': 8,
                                                 'aki_categories': ['(standing) Weak Arm Striking'],
                                                 'aki_damage': 2,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 332A (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_light_right',
                                                 'move': 'No Mercy Stomp 2',
                                                 'aki_anim_file_id': '41E2',
                                                 'aki_anim_id': 3776,
                                                 'aki_categories': ['(kick, Stomp?)'],
                                                 'aki_damage': 2,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 41E2 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'stand_light_up',
                                                 'move': 'No Mercy Elbow Strike',
                                                 'aki_anim_file_id': '3325',
                                                 'aki_anim_id': 3,
                                                 'aki_categories': ['(standing) Weak Arm Striking'],
                                                 'aki_damage': 2,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3325 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'taunt_crowd',
                                                 'move': 'No Mercy Taunt 001 4',
                                                 'aki_anim_file_id': '4301',
                                                 'aki_anim_id': 4063,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 4301 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'taunt_favorite',
                                                 'move': 'No Mercy Taunt 019',
                                                 'aki_anim_file_id': '443D',
                                                 'aki_anim_id': 4379,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 443D (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'taunt_opponent',
                                                 'move': 'No Mercy Taunt 001 6',
                                                 'aki_anim_file_id': '43D6',
                                                 'aki_anim_id': 4276,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 43D6 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'taunt_wakeup',
                                                 'move': 'No Mercy Taunt 008',
                                                 'aki_anim_file_id': '42F4',
                                                 'aki_anim_id': 4050,
                                                 'aki_categories': ['Waiting Stance'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 42F4 (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'},
                                                {'slot': 'whip_rebound_attack',
                                                 'move': 'Powerslam 01',
                                                 'aki_anim_file_id': '3A2D',
                                                 'aki_anim_id': 1803,
                                                 'aki_categories': ['Irish Whip Grapple'],
                                                 'aki_damage': 0,
                                                 'library_move': None,
                                                 'clip': None,
                                                 'clip_status': 'aki-data-only — WWF No Mercy (N64, 2000) ROM moveset '
                                                                'file 0x246, anim 3A2D (AKI library clip_status: '
                                                                'linked); no Bannon clip linked yet',
                                                 'kind': 'key'}]},
                         '2k26_library': {'source_game': 'WWE 2K26 v1.06 (FitGirl) - pooled-library gap-fillers (NOT a '
                                                         'native moveset)',
                                          'source_ref': 'Move-clip linkage catalogs (move-clip-linkage.json); 4 '
                                                        'gap-filler moves (finisher + leverage pins). Matt Bloom has NO '
                                                        '2K26 charId — no native 2K26 moveset.',
                                          'coverage': {'moves_distinct': 4,
                                                       'moves_slots': 4,
                                                       'moves_in_registry': 4,
                                                       'note': 'Gap-fillers for curated slots No Mercy cannot fill '
                                                               '(fin_1 + leverage pins). File-known only: clip files '
                                                               'proven in the CAK catalogs, not extracted yet.'},
                                          'moves': [{'slot': 'fin_1',
                                                     'move': 'Sit-Out Powerbomb 1',
                                                     'library_move': '2k26_sit_out_powerbomb_1',
                                                     'clip': None,
                                                     'clip_status': '2k26 file-known — clip file proven in CAK catalogs '
                                                                    '(move-clip-linkage.json), not extracted yet',
                                                     'source': {'game': 'WWE 2K26 v1.06 (FitGirl)',
                                                                'move_id': 50488,
                                                                'library_id': '2k26_sit_out_powerbomb_1'},
                                                     'kind': 'finisher'},
                                                    {'slot': 'leverage_pin_1',
                                                     'move': 'School Boy 1',
                                                     'library_move': '2k26_school_boy_1',
                                                     'clip': None,
                                                     'clip_status': '2k26 file-known — clip file proven in CAK catalogs '
                                                                    '(move-clip-linkage.json), not extracted yet',
                                                     'source': {'game': 'WWE 2K26 v1.06 (FitGirl)',
                                                                'move_id': 50480,
                                                                'library_id': '2k26_school_boy_1'},
                                                     'kind': 'key'},
                                                    {'slot': 'leverage_pin_2',
                                                     'move': 'School Boy 3',
                                                     'library_move': '2k26_school_boy_3',
                                                     'clip': None,
                                                     'clip_status': '2k26 file-known — clip file proven in CAK catalogs '
                                                                    '(move-clip-linkage.json), not extracted yet',
                                                     'source': {'game': 'WWE 2K26 v1.06 (FitGirl)',
                                                                'move_id': 50994,
                                                                'library_id': '2k26_school_boy_3'},
                                                     'kind': 'key'},
                                                    {'slot': 'leverage_pin_3',
                                                     'move': '2K26 Small Package Hold',
                                                     'library_move': '2k26_2k26_small_package_hold',
                                                     'clip': None,
                                                     'clip_status': '2k26 file-known — clip file proven in CAK catalogs '
                                                                    '(move-clip-linkage.json), not extracted yet',
                                                     'source': {'game': 'WWE 2K26 v1.06 (FitGirl)',
                                                                'move_id': 50369,
                                                                'library_id': '2k26_2k26_small_package_hold'},
                                                     'kind': 'key'}]}}}}


# ── the Algorithm canon split (2026-11-21) ─────────────────────────────
# Mars ruled 2026-11-21 ~19:00: Logan Paul IS The Algorithm; Austin
# Theory is his own character (canon name TBD — Mars's call). The two
# entries below are final-shape (name + movesets with
# source_game/source_ref/note/coverage/moves) — build_registry copies
# them in verbatim, like WAVE3B above. All moves are
# data-only (clip: null + clip_status): 2K26 clips don't exist as
# Bannon clips yet. The full 358-slot sets stay in the 2K26 moveset
# library; the registry holds the defining moves.
CANON_SPLIT_ALGORITHM = {'the_algorithm': {'name': 'The Algorithm',
                   'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                         'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                       'charId 960 (Logan Paul); 270 of 358 slots '
                                                       'assigned',
                                         'note': 'Logan Paul IS The Algorithm (Mars, 2026-11-21): '
                                                 'Austin Theory split out as his own character — '
                                                 'his moveset is under austin_theory. This is '
                                                 "Logan Paul's WWE 2K26 moveset (charId 960).",
                                         'coverage': {'slots_total': 358,
                                                      'slots_assigned': 270,
                                                      'moves_in_registry': 22,
                                                      'note': 'Finishers + signatures (slots '
                                                              '38-47) + top-rope / springboard / '
                                                              'outside dives + genuine submission '
                                                              'holds. The full 358-slot set stays '
                                                              'in the 2K26 moveset library; the '
                                                              'registry holds the defining moves.'},
                                         'moves': [{'slot': 'grapple_front_heavy',
                                                    'move': 'Paul-Verizer',
                                                    'move_id': 50634,
                                                    'source_slots': [40, 45],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Frog Splash 9',
                                                    'move_id': 45135,
                                                    'source_slots': [41],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Frog Splash 10',
                                                    'move_id': 45142,
                                                    'source_slots': [42],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'grapple_front_heavy',
                                                    'move': 'Right Cross',
                                                    'move_id': 40046,
                                                    'source_slots': [47],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'stand_heavy_neutral',
                                                    'move': 'Titanium Punch',
                                                    'move_id': 59008,
                                                    'source_slots': [38],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'signature'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Full Nelson Facebuster',
                                                    'move_id': 51102,
                                                    'source_slots': [30],
                                                    'source_situation': 'rear grapples',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Diving Crossbody 1',
                                                    'move_id': 45006,
                                                    'source_slots': [144],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Blockbuster',
                                                    'move_id': 45008,
                                                    'source_slots': [145],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Diving Elbow Drop 1',
                                                    'move_id': 45100,
                                                    'source_slots': [147],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Swanton Bomb 3',
                                                    'move_id': 45165,
                                                    'source_slots': [148],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Springboard Crossbody 1',
                                                    'move_id': 45513,
                                                    'source_slots': [156],
                                                    'source_situation': 'springboard / diving',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Springboard Moonsault 1',
                                                    'move_id': 45300,
                                                    'source_slots': [157, 158],
                                                    'source_situation': 'springboard / diving',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Springboard Moonsault 5',
                                                    'move_id': 45715,
                                                    'source_slots': [159, 160],
                                                    'source_situation': 'springboard / diving',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Slingshot Lariat 3',
                                                    'move_id': 45351,
                                                    'source_slots': [164],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Vaulting Plancha 2',
                                                    'move_id': 45608,
                                                    'source_slots': [165],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Springboard Moonsault 6',
                                                    'move_id': 45550,
                                                    'source_slots': [166],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Octopus Stretch',
                                                    'move_id': 58013,
                                                    'source_slots': [171],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Colossal Clutch',
                                                    'move_id': 58250,
                                                    'source_slots': [172],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Single Leg Camel Clutch',
                                                    'move_id': 58304,
                                                    'source_slots': [173],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Figure 4 Leglock 3',
                                                    'move_id': 58225,
                                                    'source_slots': [174],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Neck Crank 2',
                                                    'move_id': 58405,
                                                    'source_slots': [175],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Surfboard Stretch 2',
                                                    'move_id': 58404,
                                                    'source_slots': [176],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 960)',
                                                    'kind': 'key'}]}}},
 'austin_theory': {'name': 'Austin Theory',
                   'movesets': {'2k26': {'source_game': 'WWE 2K26 v1.06 (FitGirl)',
                                         'source_ref': 'bakedfile02/Roster/CharMoveSetDataTable.jsfb, '
                                                       'charId 917 (Austin Theory); 258 of 358 '
                                                       'slots assigned',
                                         'note': "Austin Theory's own moveset. Split from The "
                                                 "Algorithm 2026-11-21 per Mars's ruling — Logan "
                                                 'Paul IS The Algorithm; Theory is his own '
                                                 "character. Do NOT merge with the roster 'theory' "
                                                 'entry (identity unconfirmed).',
                                         'coverage': {'slots_total': 358,
                                                      'slots_assigned': 258,
                                                      'moves_in_registry': 16,
                                                      'note': 'Finishers + signatures (slots '
                                                              '38-47) + top-rope / springboard / '
                                                              'outside dives + genuine submission '
                                                              'holds. The full 358-slot set stays '
                                                              'in the 2K26 moveset library; the '
                                                              'registry holds the defining moves.'},
                                         'moves': [{'slot': 'grapple_front_heavy',
                                                    'move': 'ATL',
                                                    'move_id': 50193,
                                                    'source_slots': [40, 45, 47],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'grapple_front_heavy',
                                                    'move': 'Ataxia',
                                                    'move_id': 50035,
                                                    'source_slots': [41, 46],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'finisher'},
                                                   {'slot': 'grapple_front_heavy',
                                                    'move': 'Cross-Legged Patella Brainbuster',
                                                    'move_id': 50195,
                                                    'source_slots': [38],
                                                    'source_situation': 'signatures / finishers',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'signature'},
                                                   {'slot': 'hold_ground_sub_1',
                                                    'move': 'Neck Crank 1',
                                                    'move_id': 18251,
                                                    'source_slots': [61],
                                                    'source_situation': 'ground strikes / grapples '
                                                                        '/ submissions',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Diving Double Axe Handle 4',
                                                    'move_id': 45038,
                                                    'source_slots': [144],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Missile Dropkick 3',
                                                    'move_id': 45090,
                                                    'source_slots': [145],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Diving Elbow Drop 1',
                                                    'move_id': 45100,
                                                    'source_slots': [147],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Diving Body Splash 7',
                                                    'move_id': 45158,
                                                    'source_slots': [148],
                                                    'source_situation': 'diving (top rope)',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Reversal - Slingshot Dropkick',
                                                    'move_id': 45858,
                                                    'source_slots': [156],
                                                    'source_situation': 'springboard / diving',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Slingshot Splash',
                                                    'move_id': 45803,
                                                    'source_slots': [163],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Slingshot Plancha',
                                                    'move_id': 45362,
                                                    'source_slots': [164],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Suicide Dive 1',
                                                    'move_id': 45600,
                                                    'source_slots': [165],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'dive_top_grounded',
                                                    'move': 'Springboard Moonsault 2',
                                                    'move_id': 45567,
                                                    'source_slots': [166],
                                                    'source_situation': 'outside dives',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Fujiwara Armbar 3',
                                                    'move_id': 58112,
                                                    'source_slots': [172],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Single Leg Camel Clutch',
                                                    'move_id': 58304,
                                                    'source_slots': [173],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'},
                                                   {'slot': 'hold_stand_sub_1',
                                                    'move': 'Ankle Lock 5',
                                                    'move_id': 58366,
                                                    'source_slots': [174],
                                                    'source_situation': 'barricade / outside',
                                                    'library_move': None,
                                                    'clip': None,
                                                    'clip_status': '2k26-data-only — no Bannon '
                                                                   'clip yet (WWE 2K26 '
                                                                   'CharMoveSetDataTable.jsfb, '
                                                                   'charId 917)',
                                                    'kind': 'key'}]}}}}
# 2K slot -> HTML coarse slot (for the roster_movesets.json merge). Only slots
# that carry clips are mapped; the merge assigns by the move's 2K slot.
COARSE = {
    "run_strike": "ST_F_RUN_H",
    "stand_heavy_neutral": "ST_F_HEAVY",
    "stand_light_neutral": "ST_F_LIGHT",
    "grapple_front_heavy": "ST_F_HGRAP",
    "grapple_front_light": "ST_F_LGRAP",
    "grapple_back_heavy": "ST_R_HGRAP",
    "grapple_back_light": "ST_R_LGRAP",
    "ground_up_strike": "GS_UP_ATK",
    "dive_top_grounded": "DV_TR_H",
    "hold_limb_leg": "SUB_T_LEG",
    "hold_ground_sub_1": "SUB_LOWER",
    "corner_running": "CN_F_RUN_H",
    "corner_strike": "CN_F_HEAVY",
    "carry_slam": "CARRY_PB_DROP",
}


def verify_four():
    """The hardcoded FOUR table must match numbered_roster.ts exactly."""
    src = (REPO / "src" / "data" / "numbered_roster.ts").read_text()
    problems = []
    for key, w in FOUR.items():
        m = re.search(r"id:\s*'%s'" % key, src)
        if not m:
            problems.append(f"{key}: not in numbered_roster.ts")
            continue
        end = src.find("\n  },\n  {", m.start())
        blk = src[m.start():end]
        ts_moves = {}
        for field in ("signatures", "finishers"):
            fm = re.search(field + r":\s*\[(.*?)\n    \]", blk, re.S)
            if fm:
                for name, slot in re.findall(
                        r"name:\s*'([^']*)'.*?slotId:\s*'([^']*)'",
                        fm.group(1), re.S):
                    ts_moves[name] = (slot, field[:-1])
        for mv in w["moves"]:
            got = ts_moves.get(mv["move"])
            if not got:
                problems.append(f"{key}: '{mv['move']}' not in TS roster")
            elif got[0] != mv["slot"] or got[1] != mv["kind"]:
                problems.append(
                    f"{key}: '{mv['move']}' TS says {got}, table says "
                    f"({mv['slot']}, {mv['kind']})")
    return problems


def slot_for_tekken(move):
    """Rule-based Tekken -> 2K slot. Returns (slot, rule)."""
    inp = str(move.get("input") or "")
    dmg = move.get("damage") or 0
    if move.get("throw"):
        return (("grapple_front_heavy" if dmg >= 20 else "grapple_front_light"),
                "throw (front assumed — packs do not mark front/back throws)")
    if inp.startswith(("f+", "ff", "f,f", "wr")) or inp.startswith("f,"):
        return ("run_strike", "forward-input")
    if move.get("heavy") or dmg >= 15:
        return ("stand_heavy_neutral", "damage/heavy")
    return ("stand_light_neutral", "damage/heavy")


def slot_for_pack_move(move):
    """T7/DW pack moves carry no limb/damage — slot by input prefix only."""
    inp = str(move.get("input") or "")
    if inp.startswith(("f+", "ff", "f,f", "wr")) or inp.startswith("f,"):
        return ("run_strike", "input-prefix (no limb/damage in pack)")
    return ("stand_light_neutral", "input-prefix (no limb/damage in pack)")


def build_tekken3(moveset, hit_frames):
    """Tekken 3 moveset from a western-heart moveset's moves dict + specials."""
    moves = moveset.get("moves", {})
    out = []
    seen = set()
    for name, m in moves.items():
        row = m.get("t3_row")
        if not row:
            continue
        key = (str(m.get("input") or ""), row)
        if key in seen:
            continue
        seen.add(key)
        slot, rule = slot_for_tekken(m)
        hf = hit_frames.get(str(row))
        entry = {
            "input": m.get("input"),
            "name": m.get("name") or name,
            "clip": f"T3_KING_R{row}",
            "t3_row": row,
            "slot": slot, "slot_rule": rule,
            "damage": m.get("damage"),
            "limb": m.get("limb"),
            "heavy": bool(m.get("heavy")),
            "throw": bool(m.get("throw")),
            "startup": m.get("startup"), "active": m.get("active"),
            "recovery": m.get("recovery"),
        }
        if hf:
            entry["active_frames"] = [hf[0], hf[1]]
            entry["stream_frames"] = hf[2]
        out.append(entry)
    # specials not already covered by the moves dict
    for sp in moveset.get("specials", []):
        row = sp.get("t3_row")
        if not row:
            continue
        key = (str(sp.get("input") or ""), row)
        if key in seen:
            continue
        seen.add(key)
        slot, rule = slot_for_tekken(sp)
        hf = hit_frames.get(str(row))
        entry = {
            "input": sp.get("input"),
            "name": sp.get("name") or f"Special {sp.get('input')}",
            "clip": f"T3_KING_R{row}",
            "t3_row": row,
            "slot": slot, "slot_rule": rule,
            "damage": sp.get("damage"),
            "throw": bool(sp.get("throw")),
            "special": True,
        }
        if hf:
            entry["active_frames"] = [hf[0], hf[1]]
            entry["stream_frames"] = hf[2]
        out.append(entry)
    return out


def build_t7(pack, frame_data):
    """Tekken 7 King moves from the T7 moves pack (+ damage joined by input)."""
    dmg_by_input = {}
    if frame_data:
        fd_moves = frame_data.get("moves", [])
        if isinstance(fd_moves, list):
            for fm in fd_moves:
                notation = fm.get("notation") or fm.get("input") or fm.get("command")
                if notation and fm.get("damage") is not None:
                    dmg_by_input[str(notation)] = fm.get("damage")
        elif isinstance(fd_moves, dict):
            for notation, fm in fd_moves.items():
                if isinstance(fm, dict) and fm.get("damage") is not None:
                    dmg_by_input[str(notation)] = fm.get("damage")
    out = []
    for key, m in pack.get("moves", {}).items():
        clip_src = m.get("clip")
        if not clip_src:
            continue
        slot, rule = slot_for_pack_move(m)
        out.append({
            "input": m.get("input"),
            "name": m.get("motbin_move") or key,
            "clip": f"T7_KING_{clip_src}",
            "t7_clip": clip_src,
            "t7_command": m.get("t7_command"),
            "motbin_id": m.get("motbin_id"),
            "slot": slot, "slot_rule": rule,
            "damage": dmg_by_input.get(str(m.get("input"))),
            "active_frames": m.get("active_frames"),
            "verified": m.get("verified"),
        })
    return out


def build_dw(pack):
    """Tekken 5 Devil Within moves (Pantera pack)."""
    out = []
    for key, m in pack.get("moves", {}).items():
        clip_src = m.get("clip")
        if not clip_src:
            continue
        slot, rule = slot_for_pack_move(m)
        out.append({
            "input": m.get("input"),
            "name": key,
            "clip": f"T5DW_PANTERA_{clip_src}",
            "dw_clip": clip_src,
            "dw_source": m.get("dw_source"),
            "slot": slot, "slot_rule": rule,
            "active_frames": m.get("active_frames"),
            "verified": bool(m.get("verified")),
        })
    return out


def build_registry(wh, packs):
    pantera = json.loads((wh / "pantera.json").read_text())
    yukihyo = json.loads((wh / "yukihyo.json").read_text())
    t7pack = json.loads((packs / "t7_king_moves.pack.json").read_text())
    dwpack = json.loads((packs / "dw_pantera_moves.pack.json").read_text())
    hit_frames = json.loads((wh / "leoman-hitframes.json").read_text()).get("rows", {})
    fd = None
    fd_path = wh / "t7-king-frame.json"
    if fd_path.exists():
        fd = json.loads(fd_path.read_text())

    in_repo_pantera = json.loads(
        (REPO / "assets" / "characters" / "pantera" / "moveset"
         / "pantera-moveset.json").read_text())
    claw = in_repo_pantera["grappling"]["front_strong_grapple"]["special"]
    hunt = in_repo_pantera["tekken_striking"]["rage"]["rage_art"]

    # T8 slots: data-only references (western-heart holds T8 clip-maps, no
    # T8 clip data packs). Counted from the moveset slots' t8 tags.
    def t8_refs(moveset):
        refs = []
        for inp, slot in (moveset.get("slots") or {}).items():
            if isinstance(slot, str) and "t8" in slot:
                refs.append({"input": inp, "slot_ref": slot, "clip": None,
                             "clip_status": "t8-data-only"})
        return refs

    t7_moves = build_t7(t7pack, fd)
    dw_moves = build_dw(dwpack)

    wrestlers = {}

    for key, w in FOUR.items():
        wrestlers[key] = {
            "name": w["name"],
            "movesets": {
                "no_mercy": {
                    "source_game": "WWF No Mercy (N64, 2000)",
                    "source_ref": "western-heart "
                                  "teardown/wwf-no-mercy/animations/ "
                                  "(W3c-corrected decode, 5,787 clips)",
                    "moves": w["moves"],
                },
            },
        }

    # Pantera — Tekken sets + western_heart originals alongside (never replaced)
    pantera_t3 = build_tekken3(pantera, hit_frames)
    wrestlers["pantera"] = {
        "name": "Pantera",
        "movesets": {
            "tekken3": {
                "source_game": "Tekken 3 (King)",
                "source_ref": "western-heart "
                              "game/assets/movesets/pantera.json + "
                              "game/assets/anim/t3/king_on_pantera_leoman/ "
                              "(leoman pack, 230 rows)",
                "coverage": {
                    "moves_in_source": len(pantera.get("moves", {})),
                    "moves_with_t3_row": sum(
                        1 for m in pantera.get("moves", {}).values()
                        if m.get("t3_row")),
                    "moves_in_registry": len(pantera_t3),
                    "note": "Moves without a t3_row (T7/T8-derived or "
                            "generated) have no T3 clip and are not in this "
                            "set; strings (81) and string_step_plans (208) "
                            "stay in the source moveset — the registry holds "
                            "single moves, not combos.",
                },
                "moves": pantera_t3,
            },
            "tekken7": {
                "source_game": "Tekken 7 (King)",
                "source_ref": "western-heart "
                              "game/assets/anim/t7/king/moves.pack.json",
                "coverage": {"moves_in_pack": len(t7pack.get("moves", {})),
                             "moves_in_registry": len(t7_moves)},
                "moves": t7_moves,
            },
            "tekken5_dw": {
                "source_game": "Tekken 5: Devil Within (Pantera)",
                "source_ref": "western-heart "
                              "game/assets/anim/dw/moves.pantera.pack.json",
                "coverage": {"moves_in_pack": len(dwpack.get("moves", {})),
                             "moves_in_registry": len(dw_moves)},
                "moves": dw_moves,
            },
            "western_heart": {
                "source_game": "Western Heart (owner originals)",
                "source_ref": "western-heart "
                              "game/assets/movesets/pantera.json canon_moves "
                              "+ game/assets/anim/made/pantera/ + Bannon "
                              "assets/characters/pantera/moveset/"
                              "pantera-moveset.json",
                "note": "The owner's originals, kept ALONGSIDE the King set — "
                        "never replaced by it. MADE clips are ADAPTATIONS of "
                        "decoded T3 King clips, NOT decoded motion.",
                "moves": [
                    {"input": "1+2", "move": "Battle Itself",
                     "clip": "MADE_PANTERA_battle_itself", "made": True,
                     "made_from": "T3 King row 220 (adapt)",
                     "damage": 19, "startup_frames": 21, "kind": "signature",
                     "slot": "stand_heavy_neutral"},
                    {"input": "1+4", "move": "Honest Hold",
                     "clip": "MADE_PANTERA_honest_hold", "made": True,
                     "made_from": "T3 King row 230 (adapt)",
                     "damage": 22, "startup_frames": 19, "kind": "signature",
                     "slot": "stand_heavy_neutral"},
                    {"input": "f+1", "move": "Tail-Tip Lunge",
                     "clip": "MADE_PANTERA_tail_tip_lunge", "made": True,
                     "made_from": "T3 King row 111 (adapt)",
                     "damage": 16, "startup_frames": 13, "kind": "signature",
                     "slot": "run_strike"},
                    {"move": "Pantera Claw Driver",
                     "move_id": claw.get("move_id"), "clip": None,
                     "clip_status": "western_heart_original, anim_ref null "
                                    "in the in-repo moveset — no clip yet",
                     "damage": claw.get("damage"),
                     "properties": claw.get("properties"),
                     "kind": "finisher"},
                    {"move": "Pantera's Hunt",
                     "move_id": hunt.get("move_id"), "clip": None,
                     "clip_status": "western_heart_original rage art — no "
                                    "clip yet",
                     "damage": hunt.get("damage"),
                     "properties": hunt.get("properties"),
                     "kind": "rage_art"},
                ],
            },
            "tekken8": {
                "source_game": "Tekken 8 (King)",
                "source_ref": "western-heart "
                              "game/assets/anim/t8/clip-maps/ (maps only)",
                "coverage": {"note": "Western-heart holds T8 clip-MAPS only — "
                             "no T8 clip data packs exist in the repo, so "
                             "these slots are data-only references."},
                "moves": t8_refs(pantera),
            },
        },
    }

    # Yukihyō — King T3 bank (t3_source king) + King T7 set; no DW pack, no
    # MADE files. Canon moves recorded without clips.
    yukihyo_t3 = build_tekken3(yukihyo, hit_frames)
    canon = yukihyo.get("canon_moves", [])
    wh_moves = []
    for cm in canon:
        wh_moves.append({
            "input": cm.get("input"), "move": cm.get("name"), "clip": None,
            "clip_status": ("community base FBX pending GPU retarget"
                            if cm.get("community_base") else
                            "western_heart_original — animation not authored"),
            "community_base": cm.get("community_base"),
            "damage": cm.get("damage"),
            "startup_frames": cm.get("startup_frames"),
            "kind": "signature",
        })
    wrestlers["yukihyo"] = {
        "name": "Yukihyō",
        "movesets": {
            "tekken3": {
                "source_game": "Tekken 3 (King bank)",
                "source_ref": "western-heart "
                              "game/assets/movesets/yukihyo.json (tekken_base "
                              "Armor King, t3_source king — uses the King T3 "
                              "bank) + game/assets/anim/t3/"
                              "king_on_pantera_leoman/",
                "coverage": {
                    "moves_in_source": len(yukihyo.get("moves", {})),
                    "moves_with_t3_row": sum(
                        1 for m in yukihyo.get("moves", {}).values()
                        if m.get("t3_row")),
                    "moves_in_registry": len(yukihyo_t3),
                    "note": "The Armor King T3 pack exists in western-heart "
                            "but neither moveset references it, so it is not "
                            "converted or registered.",
                },
                "moves": yukihyo_t3,
            },
            "tekken7": {
                "source_game": "Tekken 7 (King)",
                "source_ref": "western-heart "
                              "game/assets/anim/t7/king/moves.pack.json "
                              "(shared King set, as with the T3 bank)",
                "coverage": {"moves_in_pack": len(t7pack.get("moves", {})),
                             "moves_in_registry": len(t7_moves)},
                "moves": t7_moves,
            },
            "western_heart": {
                "source_game": "Western Heart (owner originals)",
                "source_ref": "western-heart "
                              "game/assets/movesets/yukihyo.json canon_moves",
                "note": "The owner's originals, kept ALONGSIDE the King set. "
                        "No yukihyo MADE files exist — both canon moves are "
                        "recorded without clips.",
                "moves": wh_moves,
            },
            "tekken8": {
                "source_game": "Tekken 8 (King)",
                "source_ref": "western-heart "
                              "game/assets/anim/t8/clip-maps/ (maps only)",
                "coverage": {"note": "T8 clip-maps only — no T8 clip data "
                             "packs exist in the repo."},
                "moves": t8_refs(yukihyo),
            },
        },
    }

    # Wave 3b — entries are final-shape; copy them in verbatim (see WAVE3B).
    for key, w in WAVE3B.items():
        wrestlers[key] = w

    # Canon split — entries are final-shape; copy them in verbatim
    # (see CANON_SPLIT_ALGORITHM).
    for key, w in CANON_SPLIT_ALGORITHM.items():
        wrestlers[key] = w

    return {
        "_note": "Per-wrestler movesets keyed by SOURCE GAME (Mars's rule: "
                 "multiple movesets per wrestler, one per source game; "
                 "mix-and-match with any model). The engine reads this via "
                 "the BANNON_MOVESET_SOURCES brick; the roster frontend "
                 "picks model and moveset separately. Generated by "
                 "tools/moves/build_moveset_sources.py — re-run to "
                 "regenerate, then re-merge the roster defaults (same "
                 "script). Moves with clip: null are recorded with the "
                 "reason in clip_status — never silently dropped.",
        "version": 1,
        "generated": "2026-11-21",
        "generator": "tools/moves/build_moveset_sources.py",
        "wrestlers": wrestlers,
    }


def _add_clip(entry, coarse, clip):
    """Add a clip to a coarse slot, growing a list when two share a slot."""
    cur = entry.get(coarse)
    if cur is None:
        entry[coarse] = clip
    elif isinstance(cur, list):
        if clip not in cur:
            cur.append(clip)
    elif cur != clip:
        entry[coarse] = [cur, clip]


def merge_roster(registry, check=False):
    """Merge the six characters' DEFAULT sets into roster_movesets.json.

    Wave-3b keys in the registry are SKIPPED (see the guard below): they
    resolve from the registry at runtime, and their roster sets must not be
    overwritten with empty partials.

    Partial sets: signature/finisher/key slots only. Every other slot falls
    through to procedural (slot() returns null). Player equips (localStorage)
    still win over these defaults.

    The four's no_mercy sets are SMALL (5 roster moves each), so their clipped
    moves seed the coarse slots directly. Pantera/Yukihyō's Tekken sets are
    LARGE (hundreds of moves) — seeding them all would duplicate the registry
    into this file, so their roster sets hold ONLY the owner's originals
    (Pantera's MADE signatures) + meta; the full Tekken sets resolve at
    runtime from the registry via the BANNON_MOVESET_SOURCES brick, which
    wraps BANNON_ROSTER_MOVESETS.slot().
    """
    path = MOVES / "roster_movesets.json"
    roster = json.loads(path.read_text())
    sets = roster.setdefault("sets", {})

    meta = {
        "stone_core": ("BRAWLER", "brawler"),
        "perk_spangled": ("TECHNICIAN", "technician"),
        "o_godd_damme": ("HIGH_FLYER", "highFlyer"),
        "wildebeest": ("POWERHOUSE", "powerhouse"),
        "pantera": ("GRAPPLER", "powerhouse"),
        "yukihyo": ("GRAPPLER", "powerhouse"),
    }

    for key, w in registry["wrestlers"].items():
        if key not in meta:
            # Wave-3b / canon-split wrestlers resolve from the registry at
            # runtime; their roster sets are the generic style sets /
            # pending, and must not be overwritten with empty partials.
            continue
        style, arch = meta[key]
        entry = {
            "_style": style,
            "_styleVia": "moveset_sources.json",
            "_archetype": arch,
            "_sources": list(w["movesets"].keys()),
        }
        sig, fin = [], []
        if key in FOUR:
            # small default set — seed its clipped moves into coarse slots
            default_key = list(w["movesets"].keys())[0]
            default = w["movesets"][default_key]
            for mv in default["moves"]:
                clip = mv.get("clip")
                if not clip:
                    continue
                coarse = COARSE.get(mv.get("slot"))
                if coarse:
                    _add_clip(entry, coarse, clip)
                if mv.get("kind") == "signature" and clip not in sig:
                    sig.append(clip)
                if mv.get("kind") == "finisher" and clip not in fin:
                    fin.append(clip)
            # a dive finisher also seeds the top-rope dive slot
            for mv in default["moves"]:
                if (mv.get("kind") == "finisher" and mv.get("clip")
                        and mv.get("slot") == "dive_top_grounded"):
                    entry["DV_TR_H"] = mv["clip"]
                    entry["FIN_TOP"] = mv["clip"]
        # the owner's originals (western_heart set) seed signature/finisher
        # slots for every wrestler that has clipped originals
        wh = w["movesets"].get("western_heart")
        if wh:
            for mv in wh["moves"]:
                clip = mv.get("clip")
                if not clip:
                    continue
                if mv.get("kind") == "signature" and clip not in sig:
                    sig.append(clip)
                if mv.get("kind") == "finisher" and clip not in fin:
                    fin.append(clip)
                coarse = COARSE.get(mv.get("slot"))
                if coarse:
                    _add_clip(entry, coarse, clip)
        if sig:
            entry["SIG_RING"] = sig
        if fin:
            entry["FIN_RING"] = fin
        sets[key.upper()] = entry

    # header counts are RECOMPUTED from the sets (idempotent by construction):
    # assignments = sum of clip refs (list lengths + 1 per string value),
    # matching gen_roster_movesets.cjs.
    def refs(s):
        n = 0
        for k, v in s.items():
            if k.startswith("_"):
                continue
            n += len(v) if isinstance(v, list) else 1
        return n
    roster["characters"] = len(roster["sets"])
    roster["assignments"] = sum(refs(s) for s in roster["sets"].values())
    dist = roster.setdefault("styleDistribution", {})
    dist.clear()
    for s in roster["sets"].values():
        st = s.get("_style")
        if st:
            dist[st] = dist.get(st, 0) + 1
    if "_manual_sets" not in roster:
        roster["_manual_sets"] = (
            "STONE_CORE, PERK_SPANGLED, O_GODD_DAMME, WILDEBEEST, PANTERA, "
            "YUKIHYO are hand-derived from assets/moves/moveset_sources.json "
            "(tools/moves/build_moveset_sources.py), NOT from "
            "gen_roster_movesets.cjs — the generator reads the HTML roster, "
            "and these six are not in it. A regen of gen_roster_movesets.cjs "
            "wipes them; re-run build_moveset_sources.py to re-merge. "
            "Partial sets (signature/finisher/key slots only) by design; "
            "Pantera/Yukihyō's full Tekken sets resolve from the registry "
            "via the BANNON_MOVESET_SOURCES brick.")
    if not check:
        # Match gen_roster_movesets.cjs's output style: compact single line,
        # literal UTF-8, NO trailing newline. (An indented dump turns the
        # diff into 117k lines of reformat noise.)
        path.write_text(json.dumps(roster, ensure_ascii=False, separators=(",", ":")))
    return roster


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--wh", required=True,
                    help="dir with pantera.json, yukihyo.json, "
                         "leoman-hitframes.json, t7-king-frame.json")
    ap.add_argument("--packs", required=True,
                    help="dir with t7_king_moves.pack.json, "
                         "dw_pantera_moves.pack.json")
    ap.add_argument("--check", action="store_true",
                    help="verify inputs + print counts without writing")
    args = ap.parse_args()

    problems = verify_four()
    if problems:
        print("numbered_roster.ts DRIFT — refusing to build:")
        for p in problems:
            print("  " + p)
        sys.exit(1)
    print("numbered_roster.ts matches the FOUR table (20 roster moves)")

    registry = build_registry(Path(args.wh), Path(args.packs))

    # every referenced clip must exist on disk
    clips = {f.name[:-5] for f in (MOVES / "clips").iterdir()
             if f.name.endswith(".json")}
    missing = []
    counts = {}
    for key, w in registry["wrestlers"].items():
        n = 0
        for ms_key, ms in w["movesets"].items():
            for mv in ms["moves"]:
                if mv.get("clip"):
                    n += 1
                    if mv["clip"] not in clips:
                        missing.append((key, ms_key, mv.get("move") or mv.get("input"), mv["clip"]))
        counts[key] = n
    if missing:
        print("MISSING CLIPS — refusing to write:")
        for m in missing[:20]:
            print("  ", m)
        sys.exit(1)
    print("clip refs verified against assets/moves/clips/:",
          {k: v for k, v in counts.items()}, "total",
          sum(counts.values()))

    if args.check:
        print("CHECK OK — nothing written")
        return

    (MOVES / "moveset_sources.json").write_text(
        json.dumps(registry, indent=1) + "\n")
    print("wrote assets/moves/moveset_sources.json")
    roster = merge_roster(registry)
    print(f"merged roster_movesets.json: {roster['characters']} characters, "
          f"{roster['assignments']} assignments")


if __name__ == "__main__":
    main()
