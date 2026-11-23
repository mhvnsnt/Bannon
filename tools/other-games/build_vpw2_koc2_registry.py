#!/usr/bin/env python3
"""Build a moveset_sources.json overlay for Virtual Pro Wrestling 2 / King of
Colosseum II wrestlers.

The overlay uses the SAME registry schema as the sibling 2k26 data-only rows
(see assets/moves/moveset_sources.json, e.g. chyna's 2k26 moveset: curated
signature/finisher rows with clip:null + a clip_status explaining the gap).
When clips convert, re-run this generator and merge the clip values in; the
registry, picker, pools and swap guard need no further change.

Modes
-----
curated (default): KoC2 finisher + signatures only (213 rows across 44
  wrestlers). VPW2 contributes NOTHING in curated mode: the VPW2 data has no
  finisher/signature signal (move_library.json: 0 VPW2 finisher/signature
  instances), so there is nothing to curate. VPW2's five AKI fallbacks live
  in assets/moves/move_clip_map.json instead (library layer, not registry).
full: every linked named VPW2 move (deduped per wrestler by move name) +
  every KoC2 move. Intended for the follow-up that merges rows AFTER clip
  conversion / MVS decoding -- do NOT merge full-mode output into the runtime
  registry today: ~11k null-clip rows would bloat the fetched registry with
  zero runtime effect (poolFor skips null-clip moves; vpw2_/koc2_ wrestler
  keys are dormant until a roster mapping lands, Mars's call).

Slot mapping
------------
VPW2 `bannon_slot` and KoC2 (bannon_2k_row, bannon_2k_kind) map onto the
registry's COARSE slot vocabulary (tools/aki/bricks/BANNON_MOVESET_SOURCES.js).
Slots with no COARSE equivalent (reversals, counters, tags, stances, ground
grapples, specials) get slot:null and the source slot is preserved on the row
(bannon_slot / bannon_2k_row + bannon_2k_kind) so a future COARSE extension
can map them. Never force a wrong mapping.

Clips
-----
clip is null for every row EXCEPT the five VPW2 moves with a verified AKI
fallback (full mode only; curated mode has no VPW2 rows):
  Ankle Lock -> AKI_ANKLE_LOCK_P1, Frog Splash -> AKI_FROG_SPLASH_P1,
  Piledriver -> AKI_PILEDRIVER_P1, Spear -> AKI_SPEAR_P1,
  Spinebuster -> AKI_SPINEBUSTER_P1
(same mapping as assets/moves/vpw2-koc2/move_clip_map_additions.json).
source_clip preserves the source reference (VPW2_ANIM_XXXX + clip_file);
KoC2 rows carry koc2_move_ids + koc2_slots instead (MVS motion undecodable --
see assets/moves/vpw2-koc2/gaps.md).

Usage:
  python3 tools/other-games/build_vpw2_koc2_registry.py [--mode curated|full]
      [--game vpw2|koc2|both] [--out FILE] [--repo-root PATH]
Defaults: --mode curated --game both --repo-root <repo root>.
Output is deterministic (wrestlers sorted by key, moves in source order).
"""

import argparse
import glob
import json
import os
import re
import sys
from datetime import date

# COARSE slot vocabulary (BANNON_MOVESET_SOURCES.js). Kept here as the
# allow-list: the generator only emits slots in this set.
COARSE = {
    "run_strike", "stand_heavy_neutral", "stand_light_neutral",
    "grapple_front_heavy", "grapple_front_light",
    "grapple_back_heavy", "grapple_back_light",
    "ground_up_strike", "dive_top_grounded", "hold_limb_leg",
    "hold_ground_sub_1", "corner_running", "corner_strike",
    "carry_slam", "taunt",
}

# VPW2 bannon_slot -> COARSE. Unlisted slots map to null (see module doc).
VPW2_SLOT_MAP = {
    "grapple_front_weak": "grapple_front_light",
    "grapple_front_heavy": "grapple_front_heavy",
    "grapple_front_special": "grapple_front_heavy",
    "grapple_front_maximum": "grapple_front_heavy",
    "grapple_back_weak": "grapple_back_light",
    "grapple_back_heavy": "grapple_back_heavy",
    "grapple_back_special": "grapple_back_heavy",
    "run_strike": "run_strike",
    "run_ground_strike": "ground_up_strike",
    "stand_light_neutral": "stand_light_neutral",
    "stand_heavy_neutral": "stand_heavy_neutral",
    "corner_strike": "corner_strike",
    "tree_of_woe_strike": "corner_strike",
    "dive_top_grounded": "dive_top_grounded",
    "dive_top_standing": "dive_top_grounded",
    "ground_sub_legs_up": "hold_limb_leg",
    "ground_sub_legs_down": "hold_limb_leg",
    "ground_sub_head_up": "hold_ground_sub_1",
    "ground_sub_head_down": "hold_ground_sub_1",
    "ground_sitting_sub_head_up": "hold_ground_sub_1",
    "ground_sitting_sub_head_down": "hold_ground_sub_1",
    "ground_strike": "ground_up_strike",
    "ground_sitting_strike": "ground_up_strike",
    "whip_grapple": "grapple_front_light",
    "whip_grapple_special": "grapple_front_light",
    "run_grapple_front": "grapple_front_light",
    "run_grapple_back": "grapple_back_light",
    "corner_grapple_weak": "grapple_front_light",
    "corner_grapple_strong": "grapple_front_heavy",
    "corner_grapple_back": "grapple_back_light",
    "corner_grapple_special": "grapple_front_heavy",
    "apron_grapple_to": "grapple_front_light",
    "apron_grapple_from": "grapple_front_light",
    "apron_grapple_special": "grapple_front_light",
    "test_of_strength": "grapple_front_light",
    "combo_strike": "stand_light_neutral",
    "duck_strike": "stand_light_neutral",
    "cut_strike": "stand_light_neutral",
    "run_cut_strike": "run_strike",
    # dives (all onto the COARSE single dive slot; documented approximation)
    "springboard_standing": "dive_top_grounded",
    "springboard_grounded": "dive_top_grounded",
    "plancha": "dive_top_grounded",
    "rope_splash": "dive_top_grounded",
    "corner_splash": "dive_top_grounded",
    "apron_dive": "dive_top_grounded",
    "apron_run_dive": "dive_top_grounded",
    "run_dive": "dive_top_grounded",
    "run_tope_feint": "dive_top_grounded",
    "tag_springboard": "dive_top_grounded",
    "apron_strike_in": "stand_light_neutral",
    "apron_strike_out": "stand_light_neutral",
    "rope_rebound_strike": "run_strike",
    # taunts use the M3 'taunt' slot (inert until the brick maps it)
    "taunt_standing": "taunt",
    "taunt_intro": "taunt",
    "taunt_ducking": "taunt",
    "taunt_corner": "taunt",
    "taunt_post": "taunt",
    "apron_taunt": "taunt",
}
# Deliberately unmapped (slot null): counter_*, *_reversal, tag_* (except
# tag_springboard, a dive), stance_*, whip_counter, run_evasion,
# corner_reversal_stop, corner_grab_reversal_*.

# KoC2 (row, kind) -> COARSE, with slot-name refinement for standing grapples.
KOC2_SLOT_MAP = {
    ("STANDING", "grapple"): "grapple_front_light",  # refined by slot name
    ("STANDING", "strike"): "stand_light_neutral",
    ("CORNER", "grapple"): "grapple_front_light",
    ("DIVING", "dive"): "dive_top_grounded",
    ("APRON", "grapple"): "grapple_front_light",
}
# Deliberately unmapped (slot null): (GROUND, grapple) -- no COARSE ground
# grapple slot (pins are not subs); (OTHER, special); (DEFENCE, reversal /
# catch); (TAG, tag).
KOC2_REAR_SLOT_NAMES = {"Rear Grapple", "Back Mount", "German Rev."}

# VPW2 base name -> verified AKI fallback clip (full mode only).
VPW2_FALLBACKS = {
    "Ankle Lock": "AKI_ANKLE_LOCK_P1",
    "Frog Splash": "AKI_FROG_SPLASH_P1",
    "Piledriver": "AKI_PILEDRIVER_P1",
    "Spear": "AKI_SPEAR_P1",
    "Spinebuster": "AKI_SPINEBUSTER_P1",
}

VPW2_SOURCE_GAME = "Virtual Pro Wrestling 2 (N64, 2000)"
KOC2_SOURCE_GAME = "King of Colosseum II (PS2, 2004)"
VPW2_SOURCE_REF = ("western-heart teardown/virtual-pro-wrestling-2/animations/ "
                   "(NPY clips); per-wrestler movesets in assets/moves/vpw2/")
KOC2_SOURCE_REF = ("western-heart teardown/king-of-colosseum-2/ (move tables); "
                   "per-wrestler slots in assets/moves/vpw2-koc2/koc2/")


def vpw2_row(m, full):
    """One VPW2 registry row from a per-wrestler move entry."""
    name = m.get("move_name")
    clip = None
    clip_status = None
    if full and name in VPW2_FALLBACKS:
        clip = VPW2_FALLBACKS[name]
        clip_status = "AKI fallback clip (verified same-named AKI clip)"
    else:
        clip_status = (
            "vpw2-data-only \u2014 NPY clip %s not yet converted to Bannon "
            "JSON (see assets/moves/vpw2-koc2/gaps.md)" % m.get("clip")
        )
    return {
        "slot": VPW2_SLOT_MAP.get(m.get("bannon_slot")),
        "move": name,
        "move_id": m.get("move_id"),
        "source_slots": [m["slot"]] if m.get("slot") is not None else [],
        "source_situation": m.get("category"),
        "library_move": None,
        "clip": clip,
        "clip_status": clip_status,
        "kind": None,
        "source_clip": m.get("clip"),
        "source_clip_file": m.get("clip_file"),
        "source_recv": m.get("recv"),
        "bannon_slot": m.get("bannon_slot"),
    }


def koc2_slot(m):
    """KoC2 (row, kind, slot names) -> COARSE slot or None."""
    slot = KOC2_SLOT_MAP.get((m.get("bannon_2k_row"), m.get("bannon_2k_kind")))
    if slot == "grapple_front_light" and m.get("bannon_2k_row") == "STANDING":
        names = set(m.get("koc2_slot_names") or [])
        if names & KOC2_REAR_SLOT_NAMES:
            slot = "grapple_back_light"
    return slot


def koc2_row(m, kind):
    """One KoC2 registry row from a per-wrestler move entry."""
    ids = m.get("koc2_move_ids") or []
    return {
        "slot": koc2_slot(m),
        "move": m.get("display_name"),
        "move_id": ids[0] if ids else None,
        "source_slots": m.get("koc2_slots") or [],
        "source_situation": ", ".join(m.get("categories") or []),
        "library_move": None,
        "clip": None,
        "clip_status": ("koc2-data-only \u2014 MVS motion undecodable "
                        "(see assets/moves/vpw2-koc2/gaps.md)"),
        "kind": kind,
        "koc2_move_ids": ids,
        "bannon_2k_row": m.get("bannon_2k_row"),
        "bannon_2k_kind": m.get("bannon_2k_kind"),
    }


def build_vpw2(root, mode, warnings):
    """VPW2 overlay wrestlers. Curated mode: none (no sig/fin signal)."""
    out = {}
    if mode == "curated":
        return out
    for path in sorted(glob.glob(os.path.join(
            root, "assets/moves/vpw2/*.json"))):
        with open(path, encoding="utf-8") as f:
            d = json.load(f)
        slug = d.get("slug") or os.path.splitext(os.path.basename(path))[0]
        # Dedupe linked named moves by name, preferring a COARSE-mappable slot.
        # Skip pure-number move_names ('006', '007', ...) -- numbered
        # placeholders for unnamed anims, not real moves (the library's
        # display_names_numbered: 0 confirms they are excluded upstream).
        best = {}
        for m in d.get("moves", []):
            if not m.get("linked") or m.get("name_status") != "named":
                continue
            name = m.get("move_name")
            if not name or re.fullmatch(r"\d+", name):
                continue
            cur = best.get(name)
            if cur is None or (
                    cur.get("bannon_slot") not in VPW2_SLOT_MAP
                    and m.get("bannon_slot") in VPW2_SLOT_MAP):
                best[name] = m
        moves = [vpw2_row(best[n], full=True)
                 for n in sorted(best, key=lambda n: best[n].get("slot", 0))]
        if not moves:
            continue
        out["vpw2_" + slug] = {
            "name": d.get("name") or slug,
            "movesets": {
                "vpw2": {
                    "source_game": VPW2_SOURCE_GAME,
                    "source_ref": VPW2_SOURCE_REF,
                    "moves": moves,
                }
            },
        }
    return out


def build_koc2(root, mode, warnings):
    """KoC2 overlay wrestlers. Curated: finisher + signatures only."""
    out = {}
    for path in sorted(glob.glob(os.path.join(
            root, "assets/moves/vpw2-koc2/koc2/*.json"))):
        with open(path, encoding="utf-8") as f:
            d = json.load(f)
        slug = os.path.splitext(os.path.basename(path))[0]
        by_name = {m.get("display_name"): m for m in d.get("moves", [])}
        fin = d.get("finisher")
        sigs = d.get("signatures") or []
        moves = []
        if mode == "curated":
            wanted = []
            seen = set()
            if fin:
                wanted.append((fin, "finisher"))
                seen.add(fin)
            # Dedupe by name: 5 wrestlers list their finisher in signatures
            # too, and 6 wrestlers list the same signature twice (the move
            # sits in two slots). Finisher wins; first occurrence wins.
            for s in sigs:
                if s not in seen:
                    wanted.append((s, "signature"))
                    seen.add(s)
            for name, kind in wanted:
                m = by_name.get(name)
                if m is None:
                    warnings.append(
                        "%s: %s %r not found in moves[]" % (slug, kind, name))
                    continue
                moves.append(koc2_row(m, kind))
        else:
            for m in d.get("moves", []):
                name = m.get("display_name")
                kind = ("finisher" if name == fin
                        else "signature" if name in sigs else None)
                moves.append(koc2_row(m, kind))
        if not moves:
            continue
        out["koc2_" + slug] = {
            "name": d.get("wrestler") or slug,
            "movesets": {
                "koc2": {
                    "source_game": KOC2_SOURCE_GAME,
                    "source_ref": KOC2_SOURCE_REF,
                    "moves": moves,
                }
            },
        }
    return out


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--mode", choices=["curated", "full"], default="curated")
    ap.add_argument("--game", choices=["vpw2", "koc2", "both"], default="both")
    ap.add_argument("--out", default=None,
                    help="output path (default: stdout)")
    ap.add_argument("--repo-root", default=None,
                    help="repo root (default: three levels up from this file)")
    args = ap.parse_args(argv)

    if args.repo_root:
        root = args.repo_root
    else:
        root = os.path.dirname(os.path.dirname(os.path.dirname(
            os.path.abspath(__file__))))

    warnings = []
    wrestlers = {}
    if args.game in ("vpw2", "both"):
        wrestlers.update(build_vpw2(root, args.mode, warnings))
    if args.game in ("koc2", "both"):
        wrestlers.update(build_koc2(root, args.mode, warnings))

    n_moves = sum(len(w["movesets"][g]["moves"])
                  for w in wrestlers.values() for g in w["movesets"])
    out = {
        "_note": (
            "VPW2/KoC2 moveset overlay for assets/moves/moveset_sources.json "
            "(mode: %s). Generated by tools/other-games/"
            "build_vpw2_koc2_registry.py -- do not hand-edit; re-run the "
            "generator. Wrestler keys are vpw2_<slug> / koc2_<slug> "
            "(dormant until a roster mapping lands, Mars's call). "
            "clip:null rows are data-first, same pattern as the sibling "
            "2k26 data-only rows." % args.mode),
        "generated": date.today().isoformat(),
        "mode": args.mode,
        "wrestlers": {k: wrestlers[k] for k in sorted(wrestlers)},
    }
    text = json.dumps(out, indent=1, ensure_ascii=True) + "\n"
    if args.out:
        with open(args.out, "w", encoding="utf-8") as f:
            f.write(text)
    else:
        sys.stdout.write(text)
    for w in warnings:
        print("WARN: " + w, file=sys.stderr)
    print("wrestlers: %d, moves: %d, warnings: %d"
          % (len(wrestlers), n_moves, len(warnings)), file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
