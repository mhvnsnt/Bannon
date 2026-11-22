#!/usr/bin/env python3
"""Rebuild assets/moves/moveset_priority.json from the repo's own data.

Rule (Mars 2026-11-21 ~17:20 + refinement ~17:27):
  (1) own game's moves if the character is NOT a WWE/2K person;
  (2) 2K26 moves if they ARE a WWE/2K person;
  (3) other games as switchable alternatives;
  (4) hand-tooled / procedural moves LAST (legacy).
Switching is allowed at select / pre-match / editor, NOT mid-match by
default. Slots are NEVER renumbered (109 curated on 358 underlying).

Inputs (all in-repo):
  roster.json                            — the 59-character roster
  assets/moves/moveset_sources.json      — the sourced-moveset registry
  assets/moves/moveset_2k26_index.json   — verified 2K26 charIds per char
  assets/moves/moveset_209_2k26.json     — 209 fill: own game + 2K26 status

The classification tables below (OWN_GAME_59, WWE_LEGACY_SOURCES) are
judgments with provenance in their comments — they are NOT derivable from
the files above, so they live here. When a character's classification
changes (a new 2K26 charId lands, the canon audit rules, a hunt finds
older-2K data), update the table + the index and re-run.

Usage: python3 tools/moves/build_moveset_priority.py
  Run from the repo root. Writes assets/moves/moveset_priority.json.
  Re-running against unchanged inputs reproduces the file byte-for-byte.

NOTE: the registry on muse/web-upgrade is the 6-wrestler base until PR
#275 (wave-3b characters) merges. Against the base, this script produces
the same file EXCEPT the wave-3b registry entries fall back to their
index/59-loop forms (order [2k26, fill, procedural] instead of the
registry-derived order). Once #275 merges, output is byte-identical to
the landed file.
"""
import json
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))


def load(rel):
    with open(os.path.join(ROOT, rel)) as f:
        return json.load(f)


# --- classification tables (judgments, with provenance) -----------------
# 59-roster members with a verified own game (model source / registry).
# id -> (class, order, notes)
OWN_GAME_59 = {
    "bannon": ("original", ["bannon", "procedural"], "Bannon original — Bannon's own moves first."),
    "viper": ("original", ["bannon", "procedural"], "Bannon original."),
    "brutus": ("original", ["bannon", "procedural"], "Bannon original."),
    "golem": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "zephyr": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "kage": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "mortus": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "ronin": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "atlas_vance": ("other_game", ["no_mercy", "procedural"], "No Mercy original — keeps No Mercy moveset."),
    "mdickie_legend": ("other_game", ["mdickie", "procedural"], "MDickie character — keeps MDickie moveset."),
    "titan": ("original", ["fill", "procedural"],
              "Book character (Crevice) — NO 2K26 moveset (Abyss/Khali split off as standalone characters ~17:25). Keeps the current fill; procedural last."),
    "king_tyrant": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "star": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "kronos": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "theory": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "awa_pop": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "kinpo": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "michiko": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "bruno": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "doc_frank": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "kevin": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "cornerstone": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "purple_rain": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "scimitar": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "silvertongue": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "skull": ("original", ["western_heart", "procedural"], "Western Heart character."),
    "zui": ("original", ["western_heart", "procedural"], "Western Heart character."),
}

# WWE persons with NO 2K26 moveset in hand: their registry sources, used
# when the registry does not (yet) carry them (pre-#275 base). Sources from
# PR #275's key-moves extraction (No Mercy / WM2000 — real game data).
WWE_LEGACY_SOURCES = {
    "mokk_gnarly": ["no_mercy", "wm2k"],
    "sam_kennedy": ["no_mercy", "wm2k"],
}

GAME_KEY = {"KoC2": "koc2", "VPW2": "vpw2", "VPW2+KoC2": "vpw2_koc2"}

SOURCE_KEYS = {
    "2k26": "WWE 2K26 (CharMoveSetDataTable.jsfb)",
    "no_mercy": "WWF No Mercy (N64, 2000)",
    "wm2k": "WWF WrestleMania 2000 (N64, 1999)",
    "koc2": "King of Colosseum II (PS2, 2004)",
    "vpw2": "Virtual Pro Wrestling 2 (N64, 2000)",
    "vpw2_koc2": "VPW2 + KoC2 combined (fill source)",
    "tekken3": "Tekken 3", "tekken5_dw": "Tekken 5: Devil Within",
    "tekken7": "Tekken 7", "tekken8": "Tekken 8",
    "western_heart": "Western Heart (owner originals)",
    "bannon": "Bannon (owner originals)",
    "mdickie": "Wrestling Empire / MDickie",
    "fill": "current default generator fill (mixed library — the status quo)",
    "procedural": "hand-tooled / procedural moves (legacy — ALWAYS last)",
}


def main():
    roster59 = load("roster.json")
    registry = load("assets/moves/moveset_sources.json")["wrestlers"]
    index = load("assets/moves/moveset_2k26_index.json")["characters"]
    table209 = load("assets/moves/moveset_209_2k26.json")["wrestlers"]

    priority = {}

    def add(key, display, cls, order, roster, notes="", extra=None):
        assert "procedural" in order or cls == "unclassified", f"{key}: procedural must be last"
        if "procedural" in order:
            assert order[-1] == "procedural", f"{key}: procedural must be LAST, got {order}"
        e = {"display": display, "class": cls, "order": order,
             "primary": order[0], "roster": roster}
        if notes:
            e["notes"] = notes
        if extra:
            e.update(extra)
        priority[key] = e

    # --- registry wrestlers: order from their real registry sources ---
    for key, w in registry.items():
        # the_titan is SKIPPED on purpose: the registry's Titan entry is
        # pre-split (Abyss default / Khali attire). The Titan split
        # (Mars ~17:25) makes Abyss + Khali standalone; the split lane
        # corrects the registry. The 'titan' entry below (59 loop) is the
        # correct one.
        if key == "the_titan":
            continue
        srcs = list(w.get("movesets", {}).keys())
        display = w.get("name", key)
        if key in index:
            others = [s for s in srcs if s != "2k26" and not s.startswith("2k26_")]
            add(key, display, "wwe_2k", ["2k26"] + others + ["procedural"], "registry",
                notes=index[key]["notes"] or "",
                extra={"char_ids_2k26": [c["char_id"] for c in index[key]["char_ids"]]})
        elif key in ("wildebeest",) or key in WWE_LEGACY_SOURCES:
            srcs = srcs or WWE_LEGACY_SOURCES.get(key, [])
            add(key, display, "wwe_2k_legacy", srcs + ["procedural"], "registry",
                notes="WWE person with no 2K26 moveset in hand — needs older-2K (2K25/2K24/2K23) moveset data; own-game moves stay first until it lands.",
                extra={"needs_2k_moveset": True})
        elif key in ("pantera", "yukihyo"):
            tekken = [s for s in srcs if s.startswith("tekken")]
            if key == "pantera" and "tekken5_dw" in tekken:
                tekken = ["tekken5_dw"] + [t for t in tekken if t != "tekken5_dw"]
            rest = [s for s in srcs if not s.startswith("tekken")]
            add(key, display, "other_game", tekken + rest + ["procedural"], "registry",
                notes="Tekken character — keeps Tekken movesets fully; 2K26 NOT forced (no 2K26 moveset).")

    # WWE-legacy wrestlers whose registry entry is not on this branch yet.
    for key, srcs in WWE_LEGACY_SOURCES.items():
        if key in priority:
            continue
        display = {"mokk_gnarly": "Mokk Gnarly", "sam_kennedy": "Sam Kennedy"}[key]
        add(key, display, "wwe_2k_legacy", srcs + ["procedural"], "registry",
            notes="WWE person with no 2K26 moveset in hand — needs older-2K (2K25/2K24/2K23) moveset data; own-game moves stay first until it lands.",
            extra={"needs_2k_moveset": True})

    # --- remaining 59-roster members ---
    for r in roster59:
        rid = r["id"]
        if rid in priority:
            continue
        if rid in index:
            add(rid, r["name"], "wwe_2k", ["2k26", "fill", "procedural"], "bannon_59",
                notes=index[rid]["notes"] or "",
                extra={"char_ids_2k26": [c["char_id"] for c in index[rid]["char_ids"]]})
        elif rid in OWN_GAME_59:
            cls, order, notes = OWN_GAME_59[rid]
            add(rid, r["name"], cls, order, "bannon_59", notes=notes)
        else:
            add(rid, r["name"], "unclassified", ["fill", "procedural"], "bannon_59",
                notes="No verified game mapping — keeps the current fill. Needs classification (own game vs WWE/2K person) before any reordering.",
                extra={"needs_classification": True})

    # --- wave / in-flight / standalone characters with 2K26 movesets ---
    for key, v in index.items():
        if key in priority:
            continue
        add(key, v["display"], "wwe_2k", ["2k26", "fill", "procedural"], v["roster"],
            notes=v["notes"] or "",
            extra={"char_ids_2k26": [c["char_id"] for c in v["char_ids"]]})

    # --- the 209 fill ---
    for slug, e in table209.items():
        own = GAME_KEY.get(e["own_game"], "fill")
        if e["status_2k26"] == "in_2k26":
            add(slug, e["wrestler"], "wwe_2k", ["2k26", own, "procedural"], "fill_209",
                notes=f"WWE person with a verified 2K26 moveset (charId {e['char_id_2k26']}). 2K26 first; {e['own_game']} stays as the switchable alternative.",
                extra={"char_ids_2k26": [e["char_id_2k26"]]})
        else:
            add(slug, e["wrestler"], "other_game", [own, "procedural"], "fill_209",
                notes=f"Keeps the {e['own_game']} moveset fully (2K26 status: {e['status_2k26']})." +
                      ("" if e["status_2k26"] == "unchecked" else " 2K26 verified absent."))

    out = {
        "_note": "Per-character moveset source priority (Mars 2026-11-21 ~17:20 + refinement ~17:27). Rule: (1) own game's moves if not a WWE/2K person; (2) 2K26 moves if they are; (3) other games as switchable alternatives; (4) hand-tooled/procedural LAST (legacy). 'order' lists source keys from first to last; 'primary' is order[0]. Switching is allowed at select / pre-match / editor, NOT mid-match by default. Slots are NEVER renumbered: the 109-slot curated view sits on the 358 underlying slots; the primary source fills each slot first, alternatives fill gaps or swap in whole.",
        "generated": "2026-11-21",
        "rule": {
            "ordered_by": "Mars 2026-11-21 ~17:20, refined ~17:27",
            "tiers": [
                "own game (characters from other games keep their movesets fully)",
                "2K26 (WWE/2K persons)",
                "other games (switchable alternatives)",
                "hand-tooled / procedural (legacy, last)"
            ],
            "switch_when": "select / pre-match / editor — NOT mid-match by default",
            "slots": "109 curated on 358 underlying; do NOT renumber",
        },
        "source_keys": SOURCE_KEYS,
        "counts": {
            "characters": len(priority),
            "wwe_2k_first": sum(1 for v in priority.values() if v["class"] == "wwe_2k"),
            "wwe_2k_legacy": sum(1 for v in priority.values() if v["class"] == "wwe_2k_legacy"),
            "other_game_first": sum(1 for v in priority.values() if v["class"] == "other_game"),
            "original_first": sum(1 for v in priority.values() if v["class"] == "original"),
            "unclassified": sum(1 for v in priority.values() if v["class"] == "unclassified"),
        },
        "characters": priority,
    }
    dest = os.path.join(ROOT, "assets/moves/moveset_priority.json")
    with open(dest, "w") as f:
        json.dump(out, f, indent=1)
        f.write("\n")
    print(f"wrote {dest}: {len(priority)} characters -> {out['counts']}")


if __name__ == "__main__":
    main()
