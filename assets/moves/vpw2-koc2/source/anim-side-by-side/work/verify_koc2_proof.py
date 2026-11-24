#!/usr/bin/env python3
"""Numeric verification for the KoC2 proof-set clips (mirrors the VPW2
side's verify_proof_set.py gates, adapted to KoC2 v1).

Checks per clip:
  G1 shape: 20 joints, keys == frames+1, no NaN, min y >= -0.01 (no
    floor penetration), max |x|/|z| sane (< 3 m from pelvis).
  G2 inversion (throw receivers, phase1/base): min(head_y - pelvis_y)
    < -0.2 at some point (receiver goes upside-down / horizontal).
  G3 phase continuity (6-motion throws): the receiver's head-pelvis at
    the end of phase1 matches the phase2_hold value within 0.1 (the
    pin continues the throw; 6-motion phase1 ends in the pin position
    -- inverted for jackknife pins -- NOT prone, so an end-prone gate
    would be wrong. 2-motion moves end prone: |head-pelvis| < 0.35.)
  G4 hold static: phase2_hold clips move < 0.15 m (max joint travel).
  G5 attacker upright: attacker head stays above pelvis for > 80% of
    phase1, EXCEPT the German Suplex attacker (bridges by design --
    verified by render: classic bridge arch) and the Mountain Bomb
    attacker (goes to the mat with the slam -- flagged for a paired
    render check, not a gate failure).

Usage: python3 verify_koc2_proof.py  (reads koc2-clips/manifest.json)
"""
import json
import math
import os
import sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(BASE, "koc2-clips")

THROW_RECV = {  # (wrestler, move): receiver must invert in phase1/base
    ("chono", "german_suplex"), ("chono", "powerbomb_pin"),
    ("chono", "bodyslam"), ("misawa", "tiger_driver"),
    ("tenzan", "mountain_bomb"), ("kobashi", "powerbomb"),
    ("misawa", "emerald_flowsion"),
}
THROW_PHASE = {"german_suplex": "phase1", "powerbomb_pin": "base",
               "bodyslam": "base", "tiger_driver": "phase1",
               "mountain_bomb": "throw", "powerbomb": "phase1",
               "emerald_flowsion": "phase1"}


def load(rel):
    with open(os.path.join(CLIPS, rel)) as f:
        return json.load(f)


def check_clip(rel, expect_frames):
    """G1 shape checks. Returns list of failure strings (empty = pass)."""
    fails = []
    c = load(rel)
    keys = c["keys"]
    if len(keys) != expect_frames + 1:
        fails.append(f"keys {len(keys)} != frames+1 {expect_frames + 1}")
    for i, k in enumerate(keys):
        pose = k["pose"]
        if len(pose) != 20:
            fails.append(f"key {i}: {len(pose)} joints != 20")
            break
        for j, p in pose.items():
            if any((not math.isfinite(v)) for v in p):
                fails.append(f"key {i} {j}: non-finite")
                break
            if p[1] < -0.01:
                fails.append(f"key {i} {j}: y={p[1]:.3f} below floor")
                break
            if abs(p[0]) > 3.0 or abs(p[2]) > 3.0:
                fails.append(f"key {i} {j}: off-stage {p}")
                break
        if fails:
            break
    return fails, c


def head_minus_pelvis(c):
    return [k["pose"]["head"][1] - k["pose"]["pelvis"][1]
            for k in c["keys"]]


def max_joint_travel(c):
    """Max distance any joint moves between first and last key."""
    p0 = c["keys"][0]["pose"]
    pN = c["keys"][-1]["pose"]
    return max(math.dist(p0[j], pN[j]) for j in p0)


def main():
    manifest = json.load(open(os.path.join(CLIPS, "manifest.json")))
    results = {}
    all_ok = True
    for mv in manifest["moves"]:
        w, slug = mv["wrestler"], mv["move"]
        print(f"== {w} {slug} (2011[{mv['move2011']}])")
        for ph in mv["phases"]:
            for side, info in sorted(ph["clips"].items()):
                rel = info["file"]
                fails, c = check_clip(rel, info["frames"])
                tag = "G1 PASS" if not fails else "G1 FAIL: " + "; ".join(fails)
                if fails:
                    all_ok = False
                extra = ""
                # G2: throw receivers invert in the throw phase
                if (w, slug) in THROW_RECV and side == "P2" \
                        and ph["phase"] == THROW_PHASE[slug]:
                    hmp = head_minus_pelvis(c)
                    inv = min(hmp) < -0.2
                    extra = (f" | G2 inv {'PASS' if inv else 'FAIL'}"
                             f" (min head-pelvis {min(hmp):+.2f})")
                    if not inv:
                        all_ok = False
                    # G3: 2-motion moves end prone; 6-motion moves end
                    # in the pin position (checked for continuity below)
                    if slug in ("powerbomb_pin", "bodyslam"):
                        end = abs(hmp[-1]) < 0.35
                        extra += (f" | G3 end-prone {'PASS' if end else 'FAIL'}"
                                  f" (last {hmp[-1]:+.2f})")
                        if not end:
                            all_ok = False
                # G4: hold phases are static
                if ph["phase"] in ("phase2_hold", "phase3_hold"):
                    tr = max_joint_travel(c)
                    ok = tr < 0.15
                    extra += f" | G4 static {'PASS' if ok else 'FAIL'} (travel {tr:.3f} m)"
                    if not ok:
                        all_ok = False
                # G5: attackers stay upright in the throw phase, except
                # German (bridges) and Mountain Bomb (goes to the mat)
                if side == "P1" and ph["phase"] == THROW_PHASE.get(slug):
                    if slug == "german_suplex":
                        extra += " | G5 n/a (bridges by design, render-verified)"
                    elif slug == "mountain_bomb":
                        extra += " | G5 FLAG (attacker ends on mat; paired-render check)"
                    else:
                        hmp = head_minus_pelvis(c)
                        up = sum(1 for v in hmp if v > 0.2) / len(hmp)
                        ok = up > 0.8
                        extra += f" | G5 upright {'PASS' if ok else 'FAIL'} ({up:.0%} keys)"
                        if not ok:
                            all_ok = False
                print(f"  {ph['phase']:>16} {side}: {tag}{extra}")
                results[rel] = {"g1": not fails, "extra": extra}
    # G3 continuity: 6-motion throw receivers -- phase1 end head-pelvis
    # must match the phase2_hold value (the pin continues the throw).
    print("== G3 phase continuity (receiver head-pelvis: phase1 end vs hold)")
    for mv in manifest["moves"]:
        w, slug = mv["wrestler"], mv["move"]
        if (w, slug) not in THROW_RECV or slug in ("powerbomb_pin", "bodyslam"):
            continue
        by_phase = {ph["phase"]: ph["clips"] for ph in mv["phases"]}
        if "phase2_hold" not in by_phase:
            print(f"  {w} {slug}: no hold phase (n/a)")
            continue
        p1 = load(by_phase[THROW_PHASE[slug]]["P2"]["file"])
        hold = load(by_phase["phase2_hold"]["P2"]["file"])
        e1 = head_minus_pelvis(p1)[-1]
        eh = head_minus_pelvis(hold)[0]
        ok = abs(e1 - eh) < 0.1
        print(f"  {w} {slug}: phase1 end {e1:+.2f} vs hold {eh:+.2f} -> "
              f"{'PASS' if ok else 'FAIL'}")
        if not ok:
            all_ok = False
    print()
    print("OVERALL:", "ALL PASS" if all_ok else "FAILURES PRESENT (see above)")
    return 0 if all_ok else 1


if __name__ == "__main__":
    sys.exit(main())
