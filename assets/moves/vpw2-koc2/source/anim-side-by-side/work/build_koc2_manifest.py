#!/usr/bin/env python3
"""Build the KoC2 proof-set per-wrestler layout + manifest from anims/.

Layout mirrors the VPW2 side:
  koc2-clips/<wrestler>/<move>__<phase>__<side>.json   (P1=attacker, P2=receiver)
  koc2-clips/manifest.json

Phase structure (verified from root chaining + the full MVS scan):
  6-motion moves: phase1 (throw) / phase2_hold (always 55f, static) /
    phase3_release. Even motion index = P1 (attacker), odd = P2.
  2-motion moves: base (single phase pair).
  Frog Splash (8): phase1_climb / phase2_dive / phase3_hold / phase4_recovery.
  Mountain Bomb (3): phase0_run (P1 only; MVS 3787 is the shared
    run-in-place used by all 32 Foe-Dashing moves) + throw (P1/P2).
"""
import json
import os
import shutil

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(BASE, "koc2-clips")
ANIMS = os.path.join(CLIPS, "anims")

# wrestler, move slug, 2011 idx, KoC2 name, [(phase, P1 mvs or None, P2 mvs or None)]
PROOF = [
    ("chono", "german_suplex", 3491, "ジャーマンスープレックスホールド",
     [("phase1", 7641, 7642), ("phase2_hold", 7643, 7644),
      ("phase3_release", 7645, 7646)]),
    ("chono", "powerbomb_pin", 3124, "パワーボムホイップ",
     [("base", 7101, 7102)]),
    ("chono", "bodyslam", 2592, "ボディスラム",
     [("base", 5891, 5892)]),
    ("chono", "camel_clutch", 1490, "キャメルクラッチ",
     [("phase1", 4643, 4644), ("phase2_hold", 4645, 4646),
      ("phase3_release", 4647, 4648)]),
    ("chono", "stf", 1451, "Ｓ・Ｔ・Ｆ",
     [("phase1", 4309, 4310), ("phase2_hold", 4311, 4312),
      ("phase3_release", 4313, 4314)]),
    ("misawa", "tiger_driver", 3098, "タイガードライバー",
     [("phase1", 6991, 6992), ("phase2_hold", 6993, 6994),
      ("phase3_release", 6995, 6996)]),
    ("misawa", "frog_splash", 1793, "フロッグスプラッシュ",
     [("phase1_climb", 5317, 5318), ("phase2_dive", 5319, 5320),
      ("phase3_hold", 5321, 5322), ("phase4_recovery", 5323, 5324)]),
    ("tenzan", "mountain_bomb", 1026, "マウンテンボム",
     [("phase0_run", 3787, None), ("throw", 3848, 3849)]),
    ("kobashi", "powerbomb", 3131, "パワーボム",
     [("phase1", 7125, 7126), ("phase2_hold", 7127, 7128),
      ("phase3_release", 7129, 7130)]),
    ("misawa", "emerald_flowsion", 2885, "エメラルド・フロウジョン→片エビ固め",
     [("phase1", 6325, 6326), ("phase2_hold", 6327, 6328),
      ("phase3_release", 6329, 6330)]),
]


def main():
    manifest = {"source": "KoC2 KC2FIRE.MVS via koc2_to_bannon.py v1",
                "converter": "work/koc2_to_bannon.py (rotation-only FK, "
                             "stance MVS file 21, root dropped)",
                "moves": []}
    n_files = 0
    for wrestler, slug, idx2011, jp_name, phases in PROOF:
        wdir = os.path.join(CLIPS, wrestler)
        os.makedirs(wdir, exist_ok=True)
        entry = {"wrestler": wrestler, "move": slug, "koc2_name": jp_name,
                 "move2011": idx2011, "phases": []}
        for phase, p1, p2 in phases:
            pentry = {"phase": phase, "clips": {}}
            for side, mid in (("P1", p1), ("P2", p2)):
                if mid is None:
                    continue
                src = os.path.join(ANIMS, f"mvs_{mid:05d}.json")
                if not os.path.exists(src):
                    raise SystemExit(f"MISSING anim: {src}")
                dst = os.path.join(wdir, f"{slug}__{phase}__{side}.json")
                shutil.copyfile(src, dst)
                n_files += 1
                clip = json.load(open(src))
                pentry["clips"][side] = {
                    "file": f"{wrestler}/{slug}__{phase}__{side}.json",
                    "mvs": mid, "frames": clip["_koc2"]["frames"],
                    "dur": clip["dur"]}
            entry["phases"].append(pentry)
        manifest["moves"].append(entry)
    # Signature-match note for the two resolved-by-signature moves.
    manifest["mapping_notes"] = {
        "german_suplex": "2011[3491] German Suplex Hold, signature-matched "
            "(placeholder 2011[1214] motions contain no flip; alt 3499).",
        "powerbomb": "2011[3131] Powerbomb, signature-matched (placeholder "
            "2011[1199] motions contain no flip; alts 3132/3134/3150).",
    }
    manifest["known_limits"] = [
        "v1 rotation-only FK; no vertical root (lift understated on throws)",
        "handedness UNVERIFIED (j3-6/j13-16 assumed LEFT)",
        "stance ref is a slight crouch (~20 deg extra knee bend)",
        "root dropped: clips are local-space; engine handles staging",
    ]
    with open(os.path.join(CLIPS, "manifest.json"), "w") as f:
        json.dump(manifest, f, indent=1, ensure_ascii=False)
    print(f"wrote {n_files} phase clips + manifest.json "
          f"({len(manifest['moves'])} moves)")


if __name__ == "__main__":
    main()
