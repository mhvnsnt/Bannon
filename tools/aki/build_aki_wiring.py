#!/usr/bin/env python3
"""build_aki_wiring.py — wire the AKI (WWF No Mercy) retarget clips into Bannon's data.

Workstream 3 (PHYSICS MOVES), 2026-11-19. Idempotent: re-running produces the
same files (overrides replace, library additions check by name, catalog
additions check by clip name).

WHAT IT DOES (all under assets/moves/):
  1. combat_clip_map.json — 6 strike entries (GORE, SPEAR, LOU THESZ PRESS,
     SENTON SPLASH, ROLLING THUNDER, VAN DAMINATOR) -> AKI clips. These are
     consulted by BANNON_COMBAT_MOCAP.__combatClipFor when a strike fires.
  2. move_clip_map.json — 12 replacements of bad auto-maps (Core Stunner was
     WRESTLING_SUPLEX score 9, Gore/Spear were "Drop Kick" score 5, Ankle Lock
     was CrucifixPin score 5, Frog Splash was "Climbing A Rope" score 12) +
     5 new entries (Lou Thesz Press, Angle Slam, Van Daminator, Rolling
     Thunder, Senton Splash).
  3. bannon_move_library.json — 4 new moves (Lou Thesz Press, Angle Slam, Van
     Daminator, Rolling Thunder) + 5 updates (German Suplex Pin pos ->
     GERMAN_PIN, Multiple German Suplex pos -> ROLLING_GERMANS, Core Stunner /
     Piledriver descs updated to reflect the arrived retarget, Frog Splash
     desc updated). The new GRAPPLE_POSITIONS keys (STUNNER, PILEDRIVER,
     GERMAN_PIN, ANGLE_SLAM, ROLLING_GERMANS) are added by the
     BANNON_AKI_MOVES brick in BANNON_v150.html.
  4. fbx_move_map.json — 17 catalog entries appended at the END of the clips
     array (14 AKI P1 clips + 3 MADE Pantera clips), each with
     source: "aki"/"made". Appended at the end so the moveset editor's
     position defaults (first clip per position wins) are UNCHANGED. The
     `source` flag makes tools/mocap/auto_map_moves.cjs skip them in scoring
     (they are wired by the AKI_OVERRIDES table, not by token scoring), so a
     regen never re-maps other moves onto AKI clips.

SUBSTITUTES (labelled, never hidden): No Mercy has no Rolling Thunder and no
Van Daminator. Rolling Thunder -> Senton Splash 01 (0xD8C), Van Daminator ->
Back Spinning Heel Kick (0x835), per MOVE-ANIM-MAP.md. Both entries carry
"substitute": true + a note naming the substitution.

NOT in the catalog (deliberately): pin/sub phase clips (REPEAT/RELEASE/WIN/
BREAKUP — not equippable actions; they live in PAIRS for a future pin-phase
player), Frog Splash MISS_A/B/C (probable miss/landing variants, unwired
reference clips), AKI_STANCE (the control clip). __RECV clips are never
equippable actions.

COUNT SEMANTICS: move_clip_map.json's `count` (249) already disagrees with its
map size (235) before this script runs — a pre-existing +14 delta, cause
unknown (hand edit or a different library version at generation time). This
script preserves the delta: count += new entries only. Same for
combat_clip_map.json's `mapped` (112 vs map size 113, +1 delta preserved).

Usage:
  python3 tools/aki/build_aki_wiring.py [--check]
  --check prints what would change without writing.
"""
import json
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
MOVES = REPO / "assets" / "moves"

# ── combat_clip_map.json: strike path (BANNON_COMBAT_MOCAP) ──────────────────
# Keys are looked up after norm() (uppercase, non-alphanumeric -> _), so keys
# with spaces are fine — they are normalised on ingest.
COMBAT_OVERRIDES = {
    "GORE": {"clip": "AKI_SPEAR_P1", "limb": "SHOULDER", "traj": "RUNNING",
             "score": 99, "exact": True},
    "SPEAR": {"clip": "AKI_SPEAR_P1", "limb": "SHOULDER", "traj": "RUNNING",
              "score": 99, "exact": True},
    "LOU THESZ PRESS": {"clip": "AKI_LOU_THESZ_PRESS_P1", "limb": "BODY",
                        "traj": "RUNNING", "score": 99, "exact": True},
    "SENTON SPLASH": {"clip": "AKI_SENTON_SPLASH_P1", "limb": "BODY",
                      "traj": "FLYING", "score": 99, "exact": True},
    "ROLLING THUNDER": {"clip": "AKI_SENTON_SPLASH_P1", "limb": "BODY",
                        "traj": "FLYING", "score": 99, "exact": True,
                        "substitute": True,
                        "note": "No Mercy has no Rolling Thunder — Senton "
                                "Splash 01 (0xD8C) is the documented "
                                "substitute (MOVE-ANIM-MAP.md)."},
    "VAN DAMINATOR": {"clip": "AKI_SPINNING_HEEL_KICK", "limb": "RIGHT KICK",
                      "traj": "SPINNING", "score": 99, "exact": True,
                      "substitute": True,
                      "note": "No Mercy has no Van Daminator — Back Spinning "
                              "Heel Kick (0x835) is the documented substitute "
                              "(MOVE-ANIM-MAP.md)."},
}

# ── move_clip_map.json: library-move path (BANNON_MOVE_LIBRARY) ──────────────
# engine values match the fbx_move_map.json engine for the same clip.
MOVE_OVERRIDES = {
    "Core Stunner": {"clip": "AKI_STUNNER_P1", "engine": "STUNNER",
                     "score": 99, "exact": True},
    "Gore": {"clip": "AKI_SPEAR_P1", "engine": "STRIKE_RUN",
             "score": 99, "exact": True},
    "Spear": {"clip": "AKI_SPEAR_P1", "engine": "STRIKE_RUN",
              "score": 99, "exact": True},
    "Piledriver": {"clip": "AKI_PILEDRIVER_P1", "engine": "PILEDRIVER",
                   "score": 99, "exact": True},
    "German Suplex Pin": {"clip": "AKI_GERMAN_SUPLEX_PIN_P1",
                          "engine": "GERMAN_PIN", "score": 99, "exact": True},
    "Multiple German Suplex": {"clip": "AKI_ROLLING_GERMANS_REPEAT",
                               "engine": "ROLLING_GERMANS", "score": 99,
                               "exact": True},
    "Ankle Lock": {"clip": "AKI_ANKLE_LOCK_P1", "engine": "SUBMISSION",
                   "score": 99, "exact": True},
    "Frog Splash": {"clip": "AKI_FROG_SPLASH_P1", "engine": "SWANTON",
                    "score": 99, "exact": True},
    "Lou Thesz Press": {"clip": "AKI_LOU_THESZ_PRESS_P1",
                        "engine": "STRIKE_RUN", "score": 99, "exact": True},
    "Angle Slam": {"clip": "AKI_ANGLE_SLAM_P1", "engine": "ANGLE_SLAM",
                   "score": 99, "exact": True},
    "Van Daminator": {"clip": "AKI_SPINNING_HEEL_KICK", "engine": "STRIKE_KICK",
                      "score": 99, "exact": True, "substitute": True,
                      "note": "No Mercy has no Van Daminator — Back Spinning "
                              "Heel Kick (0x835) is the documented substitute "
                              "(MOVE-ANIM-MAP.md)."},
    "Rolling Thunder": {"clip": "AKI_SENTON_SPLASH_P1", "engine": "STRIKE_RUN",
                        "score": 99, "exact": True, "substitute": True,
                        "note": "No Mercy has no Rolling Thunder — Senton "
                                "Splash 01 (0xD8C) is the documented "
                                "substitute (MOVE-ANIM-MAP.md)."},
    "Senton Splash": {"clip": "AKI_SENTON_SPLASH_P1", "engine": "STRIKE_RUN",
                      "score": 99, "exact": True},
    "Deadlift Spinebuster": {"clip": "AKI_SPINEBUSTER_P1",
                             "engine": "SPINEBUSTER", "score": 99, "exact": True},
    "Spinebuster": {"clip": "AKI_SPINEBUSTER_P1",
                    "engine": "SPINEBUSTER", "score": 99, "exact": True},    "Rebound Spinebuster": {"clip": "AKI_SPINEBUSTER_P1",
                            "engine": "SPINEBUSTER", "score": 99, "exact": True},
    "Fireman's Spinebuster": {"clip": "AKI_SPINEBUSTER_P1",
                              "engine": "SPINEBUSTER", "score": 99, "exact": True},
    "Package Spinebuster": {"clip": "AKI_SPINEBUSTER_P1",
                            "engine": "SPINEBUSTER", "score": 99, "exact": True},
}

# ── bannon_move_library.json ──────────────────────────────────────────────────
NEW_MOVES = {
    "strikes": [
        {"name": "Van Daminator", "from": "RUNNING", "style": ["highFlyer"],
         "power": 82, "kind": "strike",
         "desc": "O. Godd Damme signature — the chair-assisted dropkick in "
                 "canon. No Mercy has no Van Daminator, so the Back Spinning "
                 "Heel Kick is the documented substitute clip "
                 "(MOVE-ANIM-MAP.md)."},
    ],
    "ground": [
        {"name": "Lou Thesz Press", "pos": "GROUND_STRIKE",
         "from": "GROUNDED_SIDE", "style": ["brawler"], "power": 62,
         "kind": "strike",
         "desc": "Stone Core signature (The Rebellion Press) — running press "
                 "onto a grounded opponent, raining down punches from the "
                 "mount. AKI clip from No Mercy."},
        {"name": "Rolling Thunder", "pos": "GROUND_STRIKE",
         "from": "GROUNDED_SIDE", "style": ["highFlyer"], "power": 68,
         "kind": "strike",
         "desc": "O. Godd Damme signature — somersault senton onto a grounded "
                 "opponent. No Mercy has no Rolling Thunder, so Senton Splash "
                 "01 is the documented substitute clip (MOVE-ANIM-MAP.md)."},
    ],
    "grapples": [
        {"name": "Angle Slam", "pos": "ANGLE_SLAM", "mode": "front",
         "from": "STANDING_FRONT", "style": ["technical", "powerhouse"],
         "deliver": "slam", "power": 88,
         "desc": "Perk Spangled finisher (The Star-Spangled Slam) — Olympic "
                 "slam, full lift. AKI clip from No Mercy."},
        {"name": "Spinebuster", "pos": "SPINEBUSTER", "mode": "front",
         "from": "STANDING_FRONT", "style": ["powerhouse"],
         "deliver": "slam", "power": 82,
         "desc": "Wildebeest signature (The Spinebuster) — AKI clip from "
                 "No Mercy. The four named variants (Deadlift, Rebound, "
                 "Fireman's, Package) share the same delivery clip."},
    ],
}
LIBRARY_UPDATES = {
    # (section, name) -> {field: new value}
    ("grapples", "German Suplex Pin"): {
        "pos": "GERMAN_PIN",
        "desc": "WMXIX generic — bridging German suplex pin. AKI clip wired "
                "(No Mercy German Suplex Pin + pin phases)."},
    ("grapples", "Multiple German Suplex"): {
        "pos": "ROLLING_GERMANS",
        "desc": "WMXIX generic — rolling Germans. AKI clip wired (No Mercy "
                "Rolling Germans loop)."},
    ("grapples", "Core Stunner"): {
        "desc": "Stone Core finisher — the Stunner (AKI clip wired, "
                "No Mercy)."},
    ("grapples", "Piledriver"): {
        "desc": "classic piledriver (AKI clip wired, No Mercy)."},
    ("dives", "Frog Splash"): {
        "desc": "WMXIX generic — AKI clip wired (No Mercy Frog Splash)."},
}

# ── fbx_move_map.json catalog entries (appended at the END) ───────────────────
# (clip, cat, pos, engine, style, source). pos/engine follow the existing
# vocabulary where one exists; new engine keys (STUNNER, GERMAN_PIN,
# ANGLE_SLAM, ROLLING_GERMANS, SPINEBUSTER, SIDE_SLAM) are the Bannon grapple
# positions the clips drive, matching the GRAPPLE_POSITIONS keys the
# BANNON_AKI_MOVES brick adds.
CATALOG = [
    ("AKI_STUNNER_P1", "grapple", "STANDING_FRONT", "STUNNER", ["brawler"], "aki"),
    ("AKI_PILEDRIVER_P1", "grapple", "STANDING_FRONT", "PILEDRIVER",
     ["powerhouse", "technical"], "aki"),
    ("AKI_ANGLE_SLAM_P1", "grapple", "STANDING_FRONT", "ANGLE_SLAM",
     ["technical", "powerhouse"], "aki"),
    ("AKI_GERMAN_SUPLEX_PIN_P1", "grapple", "STANDING_REAR", "GERMAN_PIN",
     ["technical"], "aki"),
    ("AKI_ROLLING_GERMANS_P1", "grapple", "STANDING_REAR", "ROLLING_GERMANS",
     ["technical", "powerhouse"], "aki"),
    ("AKI_ROLLING_GERMANS_REPEAT", "grapple", "STANDING_REAR",
     "ROLLING_GERMANS", ["technical", "powerhouse"], "aki"),
    ("AKI_SPINEBUSTER_P1", "grapple", "STANDING_FRONT", "SPINEBUSTER",
     ["powerhouse"], "aki"),
    ("AKI_ROCK_BOTTOM_P1", "grapple", "STANDING_FRONT", "SIDE_SLAM",
     ["powerhouse"], "aki"),
    ("AKI_LOU_THESZ_PRESS_P1", "strike", "RUNNING", "STRIKE_RUN", ["brawler"], "aki"),
    ("AKI_SPEAR_P1", "strike", "RUNNING", "STRIKE_RUN", ["powerhouse"], "aki"),
    ("AKI_SPINNING_HEEL_KICK", "strike", "STANDING_FRONT", "STRIKE_KICK",
     ["highFlyer", "striker"], "aki"),
    ("AKI_SENTON_SPLASH_P1", "strike", "STANDING_FRONT", "STRIKE_RUN",
     ["highFlyer", "brawler"], "aki"),
    ("AKI_FROG_SPLASH_P1", "dive", "TURNBUCKLE_TOP", "SWANTON", ["highFlyer"], "aki"),
    ("AKI_ANKLE_LOCK_P1", "submission", "GROUNDED_LEG", "SUBMISSION",
     ["technical"], "aki"),
    # MADE clips are ADAPTATIONS, not decoded motion — the label carries over
    # everywhere (clip metadata, registry, catalog source field). Filenames
    # keep the converter's lowercase suffixes (exact file names, case matters).
    ("MADE_PANTERA_battle_itself", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker"], "made"),
    ("MADE_PANTERA_honest_hold", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker"], "made"),
    ("MADE_PANTERA_tail_tip_lunge", "strike", "RUNNING", "STRIKE_RUN",
     ["striker"], "made"),
]


def load(name):
    return json.loads((MOVES / name).read_text())


def save(name, obj):
    # Match each file's ORIGINAL style (else the diff is reformat noise):
    # the library is indent=2 + literal UTF-8; move_clip_map is indent=1 +
    # literal UTF-8 (its .cjs generator writes literal UTF-8); the combat
    # map and fbx catalog are indent=1 + \u escapes (their originals carry
    # escapes). All four end with a trailing newline.
    if name == "bannon_move_library.json":
        (MOVES / name).write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")
    elif name == "move_clip_map.json":
        (MOVES / name).write_text(json.dumps(obj, indent=1, ensure_ascii=False) + "\n")
    else:
        (MOVES / name).write_text(json.dumps(obj, indent=1) + "\n")


def main(check=False):
    log = []

    # 1. combat_clip_map.json
    cc = load("combat_clip_map.json")
    new = [k for k in COMBAT_OVERRIDES if k not in cc["map"]]
    for k, v in COMBAT_OVERRIDES.items():
        cc["map"][k] = v
    cc["mapped"] = cc.get("mapped", 0) + len(new)
    cc["generated"] = "2026-11-19"
    log.append(f"combat_clip_map.json: +{len(new)} entries "
               f"(map {len(cc['map'])}, mapped {cc['mapped']})")
    if not check:
        save("combat_clip_map.json", cc)

    # 2. move_clip_map.json
    mc = load("move_clip_map.json")
    new = [k for k in MOVE_OVERRIDES if k not in mc["map"]]
    replaced = [k for k in MOVE_OVERRIDES if k in mc["map"]]
    for k, v in MOVE_OVERRIDES.items():
        mc["map"][k] = v
    mc["count"] = mc.get("count", 0) + len(new)
    mc["generated"] = "2026-11-19"
    log.append(f"move_clip_map.json: {len(replaced)} replaced, +{len(new)} new "
               f"(map {len(mc['map'])}, count {mc['count']})")
    if not check:
        save("move_clip_map.json", mc)

    # 3. bannon_move_library.json
    lib = load("bannon_move_library.json")
    added = 0
    for section, moves in NEW_MOVES.items():
        names = {m["name"] for m in lib[section]}
        for mv in moves:
            if mv["name"] not in names:
                lib[section].append(mv)
                added += 1
    updated = 0
    for (section, name), fields in LIBRARY_UPDATES.items():
        for mv in lib[section]:
            if mv["name"] == name:
                mv.update(fields)
                updated += 1
                break
        else:
            raise SystemExit(f"library move not found: {section}/{name}")
    log.append(f"bannon_move_library.json: +{added} moves, {updated} updated")
    if not check:
        save("bannon_move_library.json", lib)

    # 4. fbx_move_map.json
    fbx = load("fbx_move_map.json")
    have = {c["clip"] for c in fbx["clips"]}
    appended = 0
    for clip, cat, pos, engine, style, source in CATALOG:
        if clip in have:
            continue
        fbx["clips"].append({"clip": clip, "cat": cat, "pos": pos,
                             "engine": engine, "style": style,
                             "source": source})
        appended += 1
    counts = {}
    for c in fbx["clips"]:
        counts[c.get("cat", "misc")] = counts.get(c.get("cat", "misc"), 0) + 1
    counts["total"] = len(fbx["clips"])
    fbx["counts"] = counts
    note = fbx.get("_note", "")
    if "AKI (No Mercy)" not in note:
        fbx["_note"] = note + (" 2026-11-19: AKI (No Mercy) + MADE clips "
                               "appended (tools/aki/build_aki_wiring.py) — "
                               "JSON clips in assets/moves/clips/, not FBX; "
                               "source field marks them. Appended at the end "
                               "so position defaults are unchanged.")
    log.append(f"fbx_move_map.json: +{appended} catalog entries "
               f"(total {len(fbx['clips'])})")
    if not check:
        save("fbx_move_map.json", fbx)

    for line in log:
        print(("WOULD " if check else "") + line)


if __name__ == "__main__":
    main(check="--check" in sys.argv)
