#!/usr/bin/env python3
"""Convert Nakamura's resolved KoC2 motions to Bannon clip JSONs.

Reuses the proven converter (koc2_to_bannon.py v1) from the
anim-side-by-side lane — copied into work/tools/, not modified.

Layout mirrors the proof set (koc2-clips/):
  clips/anims/mvs_XXXXX.json                  (raw per-motion clips)
  clips/nakamura/<move>__<phase>__<side>.json (per-move phase clips)
  clips/manifest.json                          (move -> phases -> clips)
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "tools"))
import koc2_to_bannon as k2b

ROOT = os.path.dirname(HERE)
ANIMS = os.path.join(ROOT, "clips", "anims")
NAK = os.path.join(ROOT, "clips", "nakamura")

# CORRECTED 2026-11-20 ~14:00: rosterdb numbers are 2008 indices;
# 2011 = 2008 + 591 (proven: STF 2008[860] -> 2011[1451]; German
# 2008[2900] -> 2011[3491]; Body Slam 2008[2001] -> 2011[2592]).
# Pass 1 used the 2008 numbers directly as 2011 and resolved WRONG moves
# (see WORKLOG correction + clips/anims_pass1_mislabeled/README.md).
# 7-motion moves (1736, 746) have table2 byte3=27: the loader SKIPS
# motion 0 (shared entry 1178/782); the move is positions 1-6 (3 phases).
MOVES = [
    ("shining_triangle", "Shining Triangle", "Nakamura", 1736,
     [("phase1", 1221, 1222), ("phase2_hold", 1223, 1224),
      ("phase3_release", 1225, 1226)]),
    ("masterpiece_german_hold", "Masterpiece German Hold", "Nakamura", 3499,
     [("phase1", 7707, 7708), ("phase2_hold", 7709, 7710),
      ("phase3_release", 7711, 7712)]),
    ("back_roll_necklock", "Back Roll Necklock", "Nakamura", 2958,
     [("phase1", 6563, 6564), ("phase2_hold", 6565, 6566),
      ("phase3_release", 6567, 6568)]),
    ("flying_shining_triangle", "Flying Shining Triangle", "Nakamura", 746,
     [("phase1", 813, 814), ("phase2_hold", 815, 816),
      ("phase3_release", 817, 818)]),
    ("cross_armbar", "Cross Armbar", "Nakamura", 1370,
     [("phase1", 4423, 4424), ("phase2_hold", 4425, 4426),
      ("phase3_release", 4427, 4428)]),
    ("middle_kick", "Middle Kick", "Nakamura", 654,
     [("base", 653, None)]),
    ("german_suplex_whip", "German Suplex Whip", "Nakamura", 3478,
     [("base", 7589, 7590)]),
    ("front_suplex_2", "Front Suplex", "Nakamura", 1648,
     [("phase1", 2116, 2117), ("phase2", 2118, 2119)]),
    ("body_slam_4", "Body Slam", "Nakamura", 2592,
     [("base", 5891, 5892)]),
    # Strike replacements (2026-11-20 ~15:10): Middle Kick (654) renders
    # as a forward bend + trailing leg — the foot never extends above the
    # knee (chamber, no snap). Testing alternatives from his moveset:
    ("kick", "Kick", "Nakamura", 604,
     [("base", 642, None)]),
    ("soccer_ball_kick", "Soccer Ball Kick", "Nakamura", 1671,
     [("base", 5061, 5062)]),
    # Middle Kick from clutch (2026-11-20 ~16:15, parent follow-up):
    # 2008[2148] slot 58 -> 2011[2739]. Check whether the kick is a clean
    # standalone middle kick or buried in a grapple sequence.
    ("middle_kick_clutch", "Middle Kick (Clutch)", "Nakamura", 2739,
     [("base", 6075, 6076)]),
    # Strike candidates round 2 (2026-11-20 ~16:30): Soccer Ball Kick
    # also doesn't read (receiver falls, kick invisible). Testing the
    # most visually distinct strikes in his moveset.
    ("dropkick", "Dropkick", "Nakamura", 1096,
     [("base", 3508, 3509)]),
    ("stomach_knee_lift", "Stomach Knee Lift", "Nakamura", 2713,
     [("base", 6027, 6028)]),
    ("elbow_smash", "Elbow Smash", "Nakamura", 634,
     [("base", 608, None)]),
]


def main():
    os.makedirs(ANIMS, exist_ok=True)
    os.makedirs(NAK, exist_ok=True)
    stance = k2b.StanceRef()
    manifest = {
        "source": "KoC2 KC2FIRE.MVS via koc2_to_bannon.py v1 (copied from "
                  "anim-side-by-side lane, unmodified)",
        "converter": "koc2_to_bannon.py v1 (rotation-only FK, stance MVS "
                     "file 21, root dropped)",
        "wrestler": "Shinsuke Nakamura (KoC2 rosterdb id 11, variant 0)",
        "moves": [],
    }
    for slug, disp, wrestler, idx2011, phases in MOVES:
        entry = {"wrestler": "nakamura", "move": slug,
                 "display": disp, "move2011": idx2011, "phases": []}
        for phase, m1, m2 in phases:
            ph = {"phase": phase, "clips": {}}
            for side, mid in (("P1", m1), ("P2", m2)):
                if mid is None:
                    continue
                anim_path = os.path.join(ANIMS, f"mvs_{mid:05d}.json")
                if os.path.exists(anim_path):
                    clip = json.load(open(anim_path))
                    nframes = clip["_koc2"]["frames"]
                else:
                    clip, m = k2b.convert_motion(mid, stance, "ZYX", 1)
                    nframes = m["total"]
                    json.dump(clip, open(anim_path, "w"), indent=1)
                    print(f"converted mvs {mid} -> {anim_path} "
                          f"({nframes}f, dur {clip['dur']}s)")
                fn = f"{slug}__{phase}__{side}.json"
                out = os.path.join(NAK, fn)
                # per-move copy with move metadata
                c2 = dict(clip)
                c2["_move"] = {"wrestler": "Shinsuke Nakamura",
                               "move": disp, "move2011": idx2011,
                               "phase": phase, "side": side,
                               "mvs": mid}
                json.dump(c2, open(out, "w"))
                ph["clips"][side] = {"file": f"nakamura/{fn}", "mvs": mid,
                                     "frames": nframes, "dur": clip["dur"]}
            entry["phases"].append(ph)
        manifest["moves"].append(entry)
    with open(os.path.join(ROOT, "clips", "manifest.json"), "w") as f:
        json.dump(manifest, f, indent=1)
    print("manifest written")


if __name__ == "__main__":
    main()
