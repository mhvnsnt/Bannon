#!/usr/bin/env python3
"""Build the corrected registry + build script for the Algorithm canon split.

Extraction logic copied VERBATIM from the wave-3b lane
(~/workspace/bannon-wave3b-characters/extract_moves.py): slots 38-39 =
signatures, 40-47 = finishers, plus dives + genuine submissions as key
moves, deduped by move_id with all source slots recorded.

Writes:
  moveset_sources.corrected.json  (indent=1 + trailing newline, the
                                   script's own serialization)
  build_moveset_sources.corrected.py  (CANON_SPLIT_ALGORITHM table added
                                   after the WAVE3B table, copied verbatim
                                   into build_registry like WAVE3B; the
                                   merge_roster guard #275 added already
                                   covers the new keys — its comment is
                                   widened to say so)

Round-trip: the script table must reproduce the registry entries exactly,
and the other 15 wrestlers must be byte-identical to the base registry.
"""
import json
import pprint
import re
from pathlib import Path

W = Path('/home/hatch/workspace/bannon-canon-splits/algorithm')
LIB = '/home/hatch/workspace/bannon-2k26-movesets/out/library'

DIVE_SITUATIONS = {"diving (top rope)", "springboard",
                   "springboard / diving", "outside dives"}
EXCLUDED_SITUATIONS = {"taunts / poses", "pins", "ring entry / exit (system)",
                       "rope climb (system)", "idle / pacing",
                       "evasion (drop down / leapfrog)",
                       "champion / challenger poses",
                       "tag-team / stereo / dual / reversals",
                       "tag-team / double-team / announce table",
                       "apron", "rope lean", "rope whip / rebound",
                       "corner", "corner / running corner"}
SUB_RE = re.compile(
    r"(armbar|clutch|crab|sharpshooter|crossface|octopus|kimura|fujiwara|"
    r"tequila sunrise|surfboard|abdominal stretch|boston crab|"
    r"full nelson|cobra clutch|gory special|romero special|"
    r"\b\w+ lock\b|\bsleeper\b(?! slam)|\bfigure ?4\b|\bcrank\b|"
    r"\bchoke\b)",
    re.IGNORECASE)

DIVE_KW = ["senton", "splash", "moonsault", "450", "630", "shooting star",
           "phoenix", "dragonrana", "swanton", "diving", "springboard",
           "plancha", "corkscrew", "top rope", "frog splash"]
POWER_KW = ["powerbomb", "slam", "driver", "bomb", "press", "chokeslam",
            "spinebuster", "piledriver", "suplex", "plex"]
STRIKE_KW = ["kick", "punch", "elbow", "lariat", "clothesline", "chop",
             "knee", "boot", "enzuigiri", "superkick", "forearm", "headbutt"]
CUTTER_KW = ["cutter", "ddt", "neckbreaker", "stunner", "facebuster",
             "flatliner", "twist", "destro", "rana"]


def has_kw(name, kws):
    n = name.lower()
    return any(k in n for k in kws)


def is_key_move(situation, name):
    sit = (situation or "").lower()
    if sit in DIVE_SITUATIONS:
        return True
    if sit in EXCLUDED_SITUATIONS:
        return False
    return bool(SUB_RE.search(name))


def slot_2k26(situation, name):
    sit = (situation or "").lower()
    if "corner" in sit and "running" in sit:
        return "corner_running"
    if "corner" in sit:
        return "corner_strike"
    if has_kw(name, DIVE_KW):
        return "dive_top_grounded"
    if "diving" in sit or "springboard" in sit or "outside dives" in sit:
        return "dive_top_grounded"
    if SUB_RE.search(name):
        return "hold_ground_sub_1" if "ground" in sit else "hold_stand_sub_1"
    if "powerbomb" in name.lower():
        return "carry_slam"
    if "ground" in sit:
        return "ground_up_strike" if has_kw(name, STRIKE_KW) else "hold_ground_sub_1"
    if "rear" in sit:
        return "grapple_back_heavy"
    if "running" in sit and has_kw(name, STRIKE_KW):
        return "run_strike"
    if has_kw(name, STRIKE_KW) and not has_kw(name, POWER_KW + CUTTER_KW):
        return "stand_heavy_neutral"
    return "grapple_front_heavy"


def extract(cid, label):
    d = json.load(open(f"{LIB}/movesets/2k26/{cid}_unknown.json"))
    shape = d["moveset_2k26_shape"]
    assert shape["slots_total"] == 358
    picked = {}
    for s in shape["slots"]:
        name = s.get("display_name")
        if not name:
            continue
        sit = s.get("situation") or ""
        slot_no = s["slot"]
        mid = s.get("move_id")
        kind = None
        if sit == "signatures / finishers":
            kind = "signature" if slot_no in (38, 39) else "finisher"
        elif is_key_move(sit, name):
            kind = "key"
        else:
            continue
        if mid in picked:
            rank = {"key": 0, "signature": 1, "finisher": 2}
            if rank[kind] > rank[picked[mid]["kind"]]:
                picked[mid]["kind"] = kind
            picked[mid]["source_slots"].append(slot_no)
            continue
        picked[mid] = {
            "slot": slot_2k26(sit, name),
            "move": name,
            "move_id": mid,
            "source_slots": [slot_no],
            "source_situation": sit,
            "library_move": None,
            "clip": None,
            "clip_status": (f"2k26-data-only — no Bannon clip yet "
                            f"(WWE 2K26 CharMoveSetDataTable.jsfb, charId {cid})"),
            "kind": kind,
        }
    moves = sorted(picked.values(),
                   key=lambda m: ({"finisher": 0, "signature": 1, "key": 2}[m["kind"]],
                                  m["source_slots"][0]))
    return {
        "source_game": "WWE 2K26 v1.06 (FitGirl)",
        "source_ref": (f"bakedfile02/Roster/CharMoveSetDataTable.jsfb, "
                       f"charId {cid} ({label}); "
                       f"{shape['slots_assigned']} of 358 slots assigned"),
        "coverage": {"slots_total": 358,
                     "slots_assigned": shape["slots_assigned"],
                     "moves_in_registry": len(moves),
                     "note": ("Finishers + signatures (slots 38-47) + top-rope / "
                              "springboard / outside dives + genuine submission "
                              "holds. The full 358-slot set stays in the "
                              "2K26 moveset library; the registry holds the "
                              "defining moves.")},
        "moves": moves,
    }, shape["slots_assigned"]


def main():
    logan, logan_slots = extract(960, "Logan Paul")
    theory, theory_slots = extract(917, "Austin Theory")
    assert logan_slots == 270, logan_slots
    assert theory_slots == 258, theory_slots

    logan["note"] = (
        "Logan Paul IS The Algorithm (Mars, 2026-11-21): Austin Theory "
        "split out as his own character — his moveset is under "
        "austin_theory. This is Logan Paul's WWE 2K26 moveset "
        "(charId 960).")
    theory["note"] = (
        "Austin Theory's own moveset. Split from The Algorithm "
        "2026-11-21 per Mars's ruling — Logan Paul IS The Algorithm; "
        "Theory is his own character. Do NOT merge with the roster "
        "'theory' entry (identity unconfirmed).")
    # note goes right after source_ref, like the wave-3b entries
    for ms in (logan, theory):
        ms = {"source_game": ms["source_game"],
              "source_ref": ms["source_ref"],
              "note": ms["note"],
              "coverage": ms["coverage"],
              "moves": ms["moves"]}
        if ms["source_ref"].endswith("(Logan Paul); 270 of 358 slots assigned"):
            logan = ms
        else:
            theory = ms

    additions = {
        "the_algorithm": {"name": "The Algorithm",
                          "movesets": {"2k26": logan}},
        "austin_theory": {"name": "Austin Theory",
                          "movesets": {"2k26": theory}},
    }
    for key, w in additions.items():
        ms = w["movesets"]["2k26"]
        n_fin = sum(1 for m in ms["moves"] if m["kind"] == "finisher")
        n_sig = sum(1 for m in ms["moves"] if m["kind"] == "signature")
        n_key = sum(1 for m in ms["moves"] if m["kind"] == "key")
        print(f"{key:14s} {len(ms['moves'])} moves "
              f"({n_fin} fin / {n_sig} sig / {n_key} key) from "
              f"{ms['coverage']['slots_assigned']} slots")
        print("  finishers:", [m["move"] for m in ms["moves"]
                               if m["kind"] == "finisher"])
        print("  signatures:", [m["move"] for m in ms["moves"]
                                if m["kind"] == "signature"])

    # ---- registry JSON ----
    reg = json.loads((W / 'base/moveset_sources.json').read_text(encoding='utf-8'))
    assert list(reg["wrestlers"].keys()) == [
        "stone_core", "perk_spangled", "o_godd_damme",
        "wildebeest", "pantera", "yukihyo",
        "chyna", "the_matador", "sombra_negra", "abyss", "great_khali",
        "kiko_tanaka", "the_aerialist", "mokk_gnarly", "sam_kennedy"], \
        list(reg["wrestlers"].keys())
    reg["wrestlers"].update(additions)
    reg["generated"] = "2026-11-21"
    out = json.dumps(reg, indent=1) + "\n"
    (W / 'moveset_sources.corrected.json').write_text(out, encoding='utf-8')
    print('WROTE moveset_sources.corrected.json:', len(out.encode('utf-8')),
          'bytes,', len(reg["wrestlers"]), 'wrestlers')

    # Other 15 wrestlers byte-identical to base (same serialization).
    base_reg = json.loads((W / 'base/moveset_sources.json').read_text(encoding='utf-8'))
    for k in base_reg["wrestlers"]:
        assert json.dumps(reg["wrestlers"][k], indent=1) == \
            json.dumps(base_reg["wrestlers"][k], indent=1), k
    print('other 15 wrestlers byte-identical to base')

    # ---- build script ----
    script = (W / 'base/build_moveset_sources.py').read_text(encoding='utf-8')
    lines = script.splitlines()

    # 1. Insert the CANON_SPLIT_ALGORITHM table after the FOUR table
    # (which ends just before the COARSE comment block).
    coarse_idx = next(i for i, l in enumerate(lines)
                      if l.startswith('# 2K slot -> HTML coarse slot'))
    table_src = pprint.pformat(additions, width=100, sort_dicts=False)
    table_block = (
        "\n# ── the Algorithm canon split (2026-11-21) ─────────────────────────────\n"
        "# Mars ruled 2026-11-21 ~19:00: Logan Paul IS The Algorithm; Austin\n"
        "# Theory is his own character (canon name TBD — Mars's call). The two\n"
        "# entries below are final-shape (name + movesets with\n"
        "# source_game/source_ref/note/coverage/moves) — build_registry copies\n"
        "# them in verbatim, like WAVE3B above. All moves are\n"
        "# data-only (clip: null + clip_status): 2K26 clips don't exist as\n"
        "# Bannon clips yet. The full 358-slot sets stay in the 2K26 moveset\n"
        "# library; the registry holds the defining moves.\n"
        "CANON_SPLIT_ALGORITHM = " + table_src + "\n"
    )
    new_lines = lines[:coarse_idx] + table_block.splitlines() + lines[coarse_idx:]
    script = '\n'.join(new_lines) + '\n'

    # 2. Copy the table in verbatim at the end of build_registry (before the
    # return dict), like WAVE3B.
    anchor = """    return {
        "_note": "Per-wrestler movesets keyed by SOURCE GAME (Mars's rule: "
"""
    assert anchor in script
    script = script.replace(anchor, """    # Canon split — entries are final-shape; copy them in verbatim
    # (see CANON_SPLIT_ALGORITHM).
    for key, w in CANON_SPLIT_ALGORITHM.items():
        wrestlers[key] = w

""" + anchor, 1)

    # 3. merge_roster guard: the #275 merge already added it (skip keys not
    # in meta) — just widen its comment to cover the canon-split keys too.
    old_guard = """        if key not in meta:
            # Wave-3b wrestlers resolve from the registry at runtime; their
            # roster sets are the generic style sets / pending, and must not
            # be overwritten with empty partials.
            continue"""
    assert old_guard in script
    script = script.replace(old_guard, """        if key not in meta:
            # Wave-3b / canon-split wrestlers resolve from the registry at
            # runtime; their roster sets are the generic style sets /
            # pending, and must not be overwritten with empty partials.
            continue""", 1)

    # 4. Docstring: record the new entries + the guard.
    old_doc = """  The four's roster entries are read from src/data/numbered_roster.ts and
  VERIFIED against the hardcoded table below (the build fails if they drift).
"""
    assert old_doc in script
    script = script.replace(old_doc, old_doc + """
  Canon split (2026-11-21): the_algorithm + austin_theory live in the
  CANON_SPLIT_ALGORITHM table below (final-shape entries, copied verbatim
  into the registry by build_registry) and are SKIPPED by merge_roster —
  they resolve from the registry at runtime, like the wave-3b entries.
""", 1)

    (W / 'build_moveset_sources.corrected.py').write_text(script, encoding='utf-8')
    print('WROTE build_moveset_sources.corrected.py:',
          len(script.encode('utf-8')), 'bytes,',
          len(script.splitlines()), 'lines (was', len(lines), ')')

    # ---- round-trip: the script table reproduces the registry entries ----
    import importlib.util
    spec = importlib.util.spec_from_file_location(
        'bms_corr', W / 'build_moveset_sources.corrected.py')
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    assert mod.CANON_SPLIT_ALGORITHM == additions
    assert reg["wrestlers"]["the_algorithm"] == additions["the_algorithm"]
    assert reg["wrestlers"]["austin_theory"] == additions["austin_theory"]
    print('ROUND-TRIP OK: script table reproduces the registry entries exactly')


if __name__ == '__main__':
    main()
