#!/usr/bin/env python3
"""build_easymoves_wiring.py — wire the EASY-MOVE retarget clips into Bannon's data.

Easy-move lane (2026-11-19), off workstream 3's AKI retarget. Idempotent:
re-running produces the same files (overrides replace, library additions
check by name, catalog additions check by clip name).

WHAT IT DOES (all under assets/moves/):
  1. combat_clip_map.json — 29 punch-family entries (the combat table's
     jab/cross/hook/uppercut moves, which fire when you press a button) ->
     the four AKI punch clips. These are consulted by
     BANNON_COMBAT_MOCAP.__combatClipFor when a strike fires. Every replaced
     entry was wrong by Mars's standard: jabs playing AlternatingForearms
     (forearms), crosses playing Combo Punch (a combo, not a single punch),
     hooks and uppercuts playing ILLEGAL_ELBOW_PUNCH (an elbow!).
  2. move_clip_map.json — 11 replacements of bad auto-maps (7 moves on
     "Climbing A Rope", Roaring Elbow on AlternatingForearms, Collar-and-
     Elbow + Comet Fallaway on WRESTLING_SUPLEX, Grounded Elbow Drop on
     "Drop Kick") + 10 new entries (the four missing moves, the punch
     styles, Clothesline from Hell, Collar-and-Elbow Lockup).
  3. bannon_move_library.json — 9 new moves (Clothesline, Clothesline from
     Hell, Lariat, Big Boot, Fallaway Slam, Jab, Straight Punch, Hook Punch
     01, Uppercut 01). Pulled moves keep their ORIGINAL No Mercy names
     (Mars, 2026-11-19): Straight Punch IS the cross, Hook Punch 01 the
     hook, Uppercut 01 the uppercut — the descs say so.
  4. fbx_move_map.json — 15 catalog entries appended at the END (the P1 /
     single clips), each with source: "aki". Appended at the end so the
     moveset editor's position defaults (first clip per position wins) are
     UNCHANGED. The `source` flag makes tools/mocap/auto_map_moves.cjs skip
     them in scoring (they are wired by the EASY_OVERRIDES table, not by
     token scoring), so a regen never re-maps other moves onto AKI clips.
  5. clips_available.json — regenerated from the clips dir (names = sorted
     on-disk basenames, keys = sorted uppercased names, count = len(names)).

SUBSTITUTES (labelled, never hidden): No Mercy has no Scorpio Lariat
(Flying Lariat is the running lariat), no Big Boot Toll / Running Big Boot
(the one Big Boot clip, delivered on the run), and no spinning elbow the v1
converter can retarget (Spinning Elbow 0x79d decodes but the rotation-only
FK reads its yaw as pitch and folds the body to the floor — verified by
stick render; Downward Elbow Strike is the closest pitch-dominant elbow
smash until a yaw-capable converter exists). Rebound Powerbomb is NOT an
AKI mapping: the powerbomb family already has 14 real clips, so it points
at PowerbombWhip (the same clip the Powerbomb entry uses) with no exact
flag — the fix is the wrong "Climbing A Rope" map, not a new retarget.

NOT in the catalog (deliberately): __RECV clips (never equippable actions),
AKI_STANCE-style control clips (none in this batch).

COUNT SEMANTICS (inherited from build_aki_wiring.py): move_clip_map.json's
`count` already disagrees with its map size before this script runs
(pre-existing delta, cause unknown). This script preserves the delta:
count += new entries only. Same for combat_clip_map.json's `mapped`.

Usage:
  python3 tools/aki/build_easymoves_wiring.py [--check]
  --check prints what would change without writing.
"""
import json
import os
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent.parent
MOVES = REPO / "assets" / "moves"

# ── combat_clip_map.json: strike path (BANNON_COMBAT_MOCAP) ──────────────────
# Keys are looked up after norm() (uppercase, non-alphanumeric -> _).
# limb/traj are preserved from each entry's current mapping (they come from
# the combat table); new entries use the combat table's limb/traj.
def _c(clip, limb, traj):
    return {"clip": clip, "limb": limb, "traj": traj, "score": 99, "exact": True}


COMBAT_OVERRIDES = {
    # JAB -> AKI_JAB (No Mercy Jab, AnimID 0xB)
    "FIRE JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    "BODY JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    "FLICKER JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    "GINGA JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    "DOUBLE JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    "PISTON JAB": _c("AKI_JAB", "LEFT JAB", "STRAIGHT"),
    # CROSS -> AKI_STRAIGHT_PUNCH (No Mercy Straight Punch, AnimID 0xD)
    "LEO CROSS": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "BODY CROSS": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "CROSS COUNTER": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "GINGA CROSS": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "STRAIGHT RIGHT": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "PALM STRIKE": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    "KNIFE HAND": _c("AKI_STRAIGHT_PUNCH", "RIGHT CROSS", "STRAIGHT"),
    # HOOK -> AKI_HOOK_PUNCH (No Mercy Hook Punch 01, AnimID 0x4)
    "SCORPIO HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "LEFT HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "GAZELLE HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "BODY HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "CHECK HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "SHOVEL HOOK": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "UPPERCUT"),
    "LIVER SHOT": _c("AKI_HOOK_PUNCH", "LEFT HOOK", "HOOK"),
    "RIGHT HOOK": _c("AKI_HOOK_PUNCH", "RIGHT CROSS", "HOOK"),
    "RIGHT BODY HOOK": _c("AKI_HOOK_PUNCH", "RIGHT CROSS", "HOOK"),
    "LEAD HOOK": _c("AKI_HOOK_PUNCH", "RIGHT CROSS", "HOOK"),
    "HAYMAKER": _c("AKI_HOOK_PUNCH", "RIGHT CROSS", "HOOK"),
    # UPPERCUT -> AKI_UPPERCUT (No Mercy Uppercut 01, AnimID 0x83B)
    "RIGHT RIP": _c("AKI_UPPERCUT", "RIGHT UPPERCUT", "UPPERCUT"),
    "LEAD UPPERCUT": _c("AKI_UPPERCUT", "LEFT UPPERCUT", "UPPERCUT"),
    "BODY UPPERCUT": _c("AKI_UPPERCUT", "RIGHT UPPERCUT", "UPPERCUT"),
    "GAZELLE UPPERCUT": _c("AKI_UPPERCUT", "LEFT UPPERCUT", "UPPERCUT"),
    "HELLHOOK UPPERCUT": _c("AKI_UPPERCUT", "RIGHT UPPERCUT", "HOOK"),
}

# ── move_clip_map.json: library-move path (BANNON_MOVE_LIBRARY) ──────────────
# engine values match the fbx_move_map.json engine for the same clip.
MOVE_OVERRIDES = {
    # --- wrong-map fixes (replacements) ---
    # NOT an AKI mapping: the powerbomb family already has 14 real clips.
    # Same clip + engine + score as the Powerbomb entry; no exact flag.
    "Rebound Powerbomb": {"clip": "PowerbombWhip", "engine": "POWERBOMB",
                          "score": 17},
    "Lariat Takedown": {"clip": "AKI_LARIAT_P1", "engine": "LARIAT",
                        "score": 99, "exact": True},
    "Scorpio Lariat": {"clip": "AKI_FLYING_LARIAT_P1", "engine": "STRIKE_RUN",
                       "score": 99, "exact": True, "substitute": True,
                       "note": "No Mercy has no Scorpio Lariat — Flying "
                               "Lariat (0x89C) is the game's running "
                               "lariat, the closest match for 2 Cold "
                               "Scorpio's running lariat."},
    "Big Boot Toll": {"clip": "AKI_BIG_BOOT", "engine": "STRIKE_KICK",
                      "score": 99, "exact": True, "substitute": True,
                      "note": "No Mercy has no 'Big Boot Toll' — Big Boot "
                              "(0x7A3) is the game's only big boot."},
    "Running Big Boot": {"clip": "AKI_BIG_BOOT", "engine": "STRIKE_KICK",
                         "score": 99, "exact": True, "substitute": True,
                         "note": "No Mercy has no separate running big "
                                 "boot — the Big Boot clip (0x7A3) is "
                                 "delivered on the run in Bannon."},
    "Running Knee Strike": {"clip": "AKI_RUNNING_KNEE_STRIKE_P1",
                            "engine": "STRIKE_RUN", "score": 99,
                            "exact": True},
    "Diving Elbow Drop": {"clip": "AKI_DIVING_ELBOW_P1",
                          "engine": "DIVING_ELBOW", "score": 99,
                          "exact": True},
    "Roaring Elbow": {"clip": "AKI_DOWNWARD_ELBOW", "engine": "STRIKE_PUNCH",
                      "score": 99, "exact": True, "substitute": True,
                      "note": "No Mercy's Spinning Elbow (0x79D) exists "
                              "but the v1 rotation-only converter cannot "
                              "retarget spins (yaw reads as pitch — the "
                              "body folds to the floor, verified by stick "
                              "render). Downward Elbow Strike (0x827) is "
                              "the closest pitch-dominant elbow smash "
                              "until a yaw-capable converter exists."},
    "Collar-and-Elbow": {"clip": "AKI_TIE_UP_P1", "engine": "STANDARD",
                         "score": 99, "exact": True,
                         "note": "No Mercy has no collar-and-elbow clip "
                                 "as such — the Tie Up Knee Strikes "
                                 "entry (0x295, 6f) IS the tie-up grab; "
                                 "the knees are the Repeat phase, not "
                                 "converted."},
    "Collar-and-Elbow Lockup": {"clip": "AKI_TIE_UP_P1", "engine": "STANDARD",
                                "score": 99, "exact": True,
                                "note": "Same tie-up entry clip as "
                                        "Collar-and-Elbow (the library's "
                                        "lockup entry; the auto-mapper "
                                        "never maps the positions "
                                        "section, so this entry is "
                                        "hand-wired)."},
    "Grounded Elbow Drop": {"clip": "AKI_ELBOW_DROP_P1",
                            "engine": "STRIKE_PUNCH", "score": 99,
                            "exact": True},
    "Comet Fallaway": {"clip": "AKI_FALLAWAY_SLAM_P1",
                       "engine": "FALLAWAY_SLAM", "score": 99, "exact": True},
    # --- new moves ---
    "Clothesline": {"clip": "AKI_CLOTHESLINE_P1", "engine": "STRIKE_PUNCH",
                    "score": 99, "exact": True},
    "Clothesline from Hell": {"clip": "AKI_CLOTHESLINE_FROM_HELL_P1",
                              "engine": "STRIKE_RUN", "score": 99,
                              "exact": True},
    "Lariat": {"clip": "AKI_LARIAT_P1", "engine": "LARIAT",
               "score": 99, "exact": True},
    "Big Boot": {"clip": "AKI_BIG_BOOT", "engine": "STRIKE_KICK",
                 "score": 99, "exact": True},
    "Fallaway Slam": {"clip": "AKI_FALLAWAY_SLAM_P1",
                      "engine": "FALLAWAY_SLAM", "score": 99, "exact": True},
    "Jab": {"clip": "AKI_JAB", "engine": "STRIKE_PUNCH",
            "score": 99, "exact": True},
    "Straight Punch": {"clip": "AKI_STRAIGHT_PUNCH",
                       "engine": "STRIKE_PUNCH", "score": 99, "exact": True},
    "Hook Punch 01": {"clip": "AKI_HOOK_PUNCH", "engine": "STRIKE_PUNCH",
                      "score": 99, "exact": True},
    "Uppercut 01": {"clip": "AKI_UPPERCUT", "engine": "STRIKE_PUNCH",
                    "score": 99, "exact": True},
}

# ── bannon_move_library.json: existing-move position fix ──────────────────────
# Lariat Takedown moves from SIDE_SLAM to the new LARIAT position (bound in
# tools/aki/bricks/BANNON_AKI_MOVES.js, borrowing SIDE_SLAM's setup). SIDE_SLAM
# also hosts Lateral Collapse, Tilt-a-Whirl Slam and Running Powerslam —
# binding the lariat clip to SIDE_SLAM itself would make a tilt-a-whirl play
# a lariat. The LARIAT position exists so only lariats play the lariat clip.
LIBRARY_POS_FIXES = {"Lariat Takedown": "LARIAT", "Lariat": "LARIAT"}

# ── bannon_move_library.json ──────────────────────────────────────────────────
NEW_MOVES = {
    "strikes": [
        {"name": "Clothesline", "from": "STANDING_FRONT",
         "style": ["brawler", "powerhouse"], "power": 58, "kind": "strike",
         "desc": "standing clothesline — arm across the throat, opponent "
                 "goes down on his back. AKI clip from No Mercy "
                 "(Standing Clothesline 0x123 + victim)."},
        {"name": "Clothesline from Hell", "from": "ROPE_REBOUND",
         "style": ["brawler", "powerhouse"], "power": 72, "kind": "strike",
         "desc": "running clothesline, full speed off the ropes. AKI clip "
                 "from No Mercy (Clothesline from Hell 0x847, P1-only — "
                 "running attacks have no dedicated victim clip in the "
                 "game; the receiver plays the generic reaction)."},
        {"name": "Big Boot", "from": "STANDING_FRONT",
         "style": ["powerhouse", "brawler"], "power": 64, "kind": "strike",
         "desc": "big boot to the face. AKI clip from No Mercy (Big Boot "
                 "0x7A3, single clip — no victim clip in the game)."},
        {"name": "Jab", "from": "STANDING_FRONT",
         "style": ["striker", "brawler"], "power": 28, "kind": "strike",
         "desc": "quick lead jab. AKI clip from No Mercy (Jab 0xB)."},
        {"name": "Straight Punch", "from": "STANDING_FRONT",
         "style": ["striker", "brawler"], "power": 42, "kind": "strike",
         "desc": "the cross — straight rear-hand punch. AKI clip from No "
                 "Mercy (Straight Punch 0xD)."},
        {"name": "Hook Punch 01", "from": "STANDING_FRONT",
         "style": ["striker", "brawler"], "power": 48, "kind": "strike",
         "desc": "the hook — looping punch around the guard. AKI clip "
                 "from No Mercy (Hook Punch 01 0x4)."},
        {"name": "Uppercut 01", "from": "STANDING_FRONT",
         "style": ["striker", "brawler"], "power": 52, "kind": "strike",
         "desc": "the uppercut — rising punch under the chin. AKI clip "
                 "from No Mercy (Uppercut 01 0x83B)."},
    ],
    "grapples": [
        {"name": "Lariat", "pos": "LARIAT", "mode": "front",
         "from": "STANDING_FRONT", "style": ["brawler", "powerhouse"],
         "deliver": "slam", "power": 70,
         "desc": "lariat takedown — the arm clothesline as a front "
                 "grapple. AKI clip from No Mercy (Strong Lariat 0x45F + "
                 "victim)."},
        {"name": "Fallaway Slam", "pos": "FALLAWAY_SLAM", "mode": "front",
         "from": "STANDING_FRONT", "style": ["powerhouse"],
         "deliver": "toss", "power": 70,
         "desc": "fallaway slam — lift, fall backward, throw the opponent "
                 "overhead. AKI clip from No Mercy (Fallaway Slam 0xCF + "
                 "victim)."},
    ],
}

# ── fbx_move_map.json catalog entries (appended at the END) ───────────────────
# (clip, cat, pos, engine, style, source). New engine keys (FALLAWAY_SLAM,
# DIVING_ELBOW, STANDARD) follow the physics lane's pattern of adding the
# key the clip drives; STANDARD is the grapple-entry position the tie-up
# clip drives.
CATALOG = [
    ("AKI_CLOTHESLINE_P1", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["brawler", "powerhouse"], "aki"),
    ("AKI_CLOTHESLINE_FROM_HELL_P1", "strike", "RUNNING", "STRIKE_RUN",
     ["brawler", "powerhouse"], "aki"),
    ("AKI_LARIAT_P1", "grapple", "STANDING_FRONT", "LARIAT",
     ["brawler", "powerhouse"], "aki"),
    ("AKI_FLYING_LARIAT_P1", "strike", "RUNNING", "STRIKE_RUN",
     ["brawler", "powerhouse"], "aki"),
    ("AKI_BIG_BOOT", "strike", "STANDING_FRONT", "STRIKE_KICK",
     ["powerhouse", "brawler"], "aki"),
    ("AKI_FALLAWAY_SLAM_P1", "grapple", "STANDING_FRONT", "FALLAWAY_SLAM",
     ["powerhouse"], "aki"),
    ("AKI_RUNNING_KNEE_STRIKE_P1", "strike", "RUNNING", "STRIKE_RUN",
     ["striker", "mma"], "aki"),
    ("AKI_DIVING_ELBOW_P1", "dive", "TURNBUCKLE_TOP", "DIVING_ELBOW",
     ["highFlyer"], "aki"),
    ("AKI_DOWNWARD_ELBOW", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker", "mma"], "aki"),
    ("AKI_ELBOW_DROP_P1", "strike", "GROUNDED_HEAD", "STRIKE_PUNCH",
     ["brawler", "oldSchool"], "aki"),
    ("AKI_JAB", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker", "brawler"], "aki"),
    ("AKI_STRAIGHT_PUNCH", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker", "brawler"], "aki"),
    ("AKI_HOOK_PUNCH", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker", "brawler"], "aki"),
    ("AKI_UPPERCUT", "strike", "STANDING_FRONT", "STRIKE_PUNCH",
     ["striker", "brawler"], "aki"),
    ("AKI_TIE_UP_P1", "grapple", "STANDING_FRONT", "STANDARD", [], "aki"),
]


def load(name):
    return json.loads((MOVES / name).read_text())


def save(name, obj):
    # Match each file's ORIGINAL style (see build_aki_wiring.py): the
    # library is indent=2 + literal UTF-8; move_clip_map is indent=1 +
    # literal UTF-8; the combat map and fbx catalog are indent=1 + \u
    # escapes; clips_available.json is COMPACT single-line, NO trailing
    # newline. All except clips_available end with a trailing newline.
    if name == "bannon_move_library.json":
        (MOVES / name).write_text(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")
    elif name == "move_clip_map.json":
        (MOVES / name).write_text(json.dumps(obj, indent=1, ensure_ascii=False) + "\n")
    elif name == "clips_available.json":
        (MOVES / name).write_text(json.dumps(obj, separators=(",", ":")))
    else:
        (MOVES / name).write_text(json.dumps(obj, indent=1) + "\n")


def main(check=False):
    log = []

    # 1. combat_clip_map.json
    cc = load("combat_clip_map.json")
    new = [k for k in COMBAT_OVERRIDES if k not in cc["map"]]
    replaced = [k for k in COMBAT_OVERRIDES if k in cc["map"]]
    for k, v in COMBAT_OVERRIDES.items():
        cc["map"][k] = v
    cc["mapped"] = cc.get("mapped", 0) + len(new)
    cc["generated"] = "2026-11-19"
    log.append(f"combat_clip_map.json: {len(replaced)} replaced, +{len(new)} new "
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
    fixed = 0
    for section in lib.values():
        if not isinstance(section, list):
            continue
        for mv in section:
            if isinstance(mv, dict) and mv.get("name") in LIBRARY_POS_FIXES:
                if mv.get("pos") != LIBRARY_POS_FIXES[mv["name"]]:
                    mv["pos"] = LIBRARY_POS_FIXES[mv["name"]]
                    fixed += 1
    log.append(f"bannon_move_library.json: +{added} moves, {fixed} pos fixed")
    if not check:
        save("bannon_move_library.json", lib)

    # 4. fbx_move_map.json
    fbx = load("fbx_move_map.json")
    have = {c["clip"]: c for c in fbx["clips"]}
    appended = 0
    updated = 0
    for clip, cat, pos, engine, style, source in CATALOG:
        if clip in have:
            # keep this script the source of truth for our own entries
            cur = have[clip]
            want = {"cat": cat, "pos": pos, "engine": engine,
                    "style": style, "source": source}
            if any(cur.get(k) != v for k, v in want.items()):
                cur.update(want)
                updated += 1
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
    if "Easy-move" not in note:
        fbx["_note"] = note + (" 2026-11-19: easy-move AKI clips appended "
                              "(tools/aki/build_easymoves_wiring.py) — "
                              "15 P1 clips, source-marked, appended at the "
                              "end so position defaults are unchanged.")
    log.append(f"fbx_move_map.json: +{appended} catalog entries, "
               f"{updated} updated (total {len(fbx['clips'])})")
    if not check:
        save("fbx_move_map.json", fbx)

    # 5. clips_available.json — regenerate from the clips dir.
    names = sorted(f[:-5] for f in os.listdir(MOVES / "clips")
                   if f.endswith(".json"))
    ca = load("clips_available.json")
    ca["names"] = names
    ca["keys"] = sorted(n.upper() for n in names)
    ca["count"] = len(names)
    ca["generated"] = "2026-11-19"
    log.append(f"clips_available.json: regenerated ({len(names)} clips)")
    if not check:
        save("clips_available.json", ca)

    for line in log:
        print(("WOULD " if check else "") + line)


if __name__ == "__main__":
    main(check="--check" in sys.argv)
