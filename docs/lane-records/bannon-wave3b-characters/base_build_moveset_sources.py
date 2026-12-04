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
        "generated": "2026-11-19",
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
