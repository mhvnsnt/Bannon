#!/usr/bin/env python3
"""Frame-by-frame verification for the easymoves batch (2026-11-19).

Checks each new clip BOTH at the source (.npy rotation channels, W3c
corrected decode) and at the converted Bannon JSON:
  S1 source rotation deltas: per-joint deg/frame (raw unwrap, unsmoothed).
     Corrected decode is smooth (typical max 0.5-12.5 deg/frame on most
     joints; fast whips reach 20-50); the old shifted decode showed
     74 deg/frame garbage. FAIL on any unwrap jump >180 deg/frame.
  S2 converted JSON: no NaN, all 19 pose joints present every key, dur ==
     nframes/60, pelvis height within [0.05, 2.5] m (dives legitimately peak ~1.85 m).
  S3 G2-style spike check on the converted poses (same bar as the
     converter's gate_g2): no step >= 1.0 m, no out-and-back spike
     (two >0.25 m steps with cos < -0.5).
  S4 posture gate (added 2026-11-20, after the harness frame check proved
     S3 does NOT catch posture defects — a smooth torso fold is not a
     spike): per key, fold = head below chest - 0.05 m, fly2 = both feet
     >0.5 m while the pelvis is >0.85 m, hdlow = head <1.0 m while the
     pelvis is >0.8 m. Reported for EVERY clip; the verdict applies ONLY
     to standing-strike clips (STRIKE_CLIPS below), which must stay
     upright — a strike whose torso folds for >25% of its keys, or whose
     head drops low for >25% of its keys, FAILS. Throws, dives, falls
     and receivers fold/fly LEGITIMATELY (control: shipped AKI_STUNNER_P1
     folds 12/36 keys), so they are reported, never gated.
Also prints a per-clip motion summary (pelvis min/max, biggest mover)
so the handoff can say what each clip actually does.
Usage: python3 verify_easymoves.py <BANK_DIR> <MANIFEST.json> <CLIPS_DIR>
"""
import json
import math
import os
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import aki_to_bannon as aki  # noqa: E402  (read-only import; tool untouched)

# Standing strikes of this batch: the clip must keep the body upright.
# (Frame verdicts 655606d2: hook PASS, jab + uppercut BORDERLINE-ship,
# the other 7 FAIL and are unwired. The gate flags Uppercut — fold 7/16,
# hdlow 7/16 — a known borderline exception: the fold count is inflated
# by the crouch and the contact reads; recorded in the handoff. Jab
# escapes the gate — transient 2-key dip, below the 25% threshold.)
STRIKE_CLIPS = {
    "AKI_JAB", "AKI_STRAIGHT_PUNCH", "AKI_HOOK_PUNCH", "AKI_UPPERCUT",
    "AKI_CLOTHESLINE_P1", "AKI_CLOTHESLINE_FROM_HELL_P1", "AKI_LARIAT_P1",
    "AKI_BIG_BOOT", "AKI_RUNNING_KNEE_STRIKE_P1", "AKI_DOWNWARD_ELBOW",
}


def check_source(bank_dir, fid):
    """S1: raw rotation deltas per joint, deg/frame."""
    clip = aki.load_clip(bank_dir, fid)
    worst = (0.0, None, None)
    jumps = []
    for name in aki.PR_JOINTS:
        raw = clip[:, aki.J[name], 1]
        s = np.unwrap(raw, period=1024.0) * (360.0 / 1024.0)
        d = np.abs(np.diff(s))
        if d.size:
            m = int(np.argmax(d))
            if d[m] > worst[0]:
                worst = (float(d[m]), name, m)
            if d.max() > 180.0:
                jumps.append(f"{name} {d.max():.1f} deg/f")
    return worst, jumps


def check_json(path, nframes):
    """S2 + S3 on the converted clip JSON."""
    c = json.load(open(path))
    keys = c["keys"]
    problems = []
    if len(keys) != nframes:
        problems.append(f"keys {len(keys)} != nframes {nframes}")
    if abs(c["dur"] - nframes / 60.0) > 1e-3:  # converter rounds dur to 4dp
        problems.append(f"dur {c['dur']} != {nframes}/60")
    pelv = []
    for k in keys:
        pose = k["pose"]
        for j in aki.POSE_JOINTS:
            if j not in pose:
                problems.append(f"missing joint {j}")
                break
            v = pose[j]
            if len(v) != 3 or any((not math.isfinite(x)) for x in v):
                problems.append(f"bad value {j} {v}")
        pelv.append(pose["pelvis"][1])
    pelv = np.array(pelv)
    # pelvis range: dives legitimately peak high (top rope + jump ~1.9m);
    # only flag impossible values (<0.05 = under the floor, >2.5 = absurd)
    if pelv.size and (pelv.min() < 0.05 or pelv.max() > 2.5):
        problems.append(f"pelvis y out of range [{pelv.min():.2f}, {pelv.max():.2f}]")
    # S3: spike check on converted poses
    worst_step = 0.0
    worst_at = None
    for j in aki.POSE_JOINTS:
        P = np.array([k["pose"][j] for k in keys])
        steps = np.diff(P, axis=0)
        mags = np.linalg.norm(steps, axis=1)
        if len(mags):
            m = int(np.argmax(mags))
            if mags[m] > worst_step:
                worst_step, worst_at = float(mags[m]), f"{j} f{m+1}"
            if mags.max() >= 1.0:
                problems.append(f"{j} teleport step {mags.max():.3f} m")
            for f in range(len(steps) - 1):
                if mags[f] > 0.25 and mags[f + 1] > 0.25:
                    cos = float(np.dot(steps[f], steps[f + 1]) / (mags[f] * mags[f + 1]))
                    if cos < -0.5:
                        problems.append(f"{j} f{f+1} spike {mags[f]:.2f}m back {mags[f+1]:.2f}m")
    # motion summary: biggest total mover + pelvis range
    movers = {}
    for j in aki.POSE_JOINTS:
        P = np.array([k["pose"][j] for k in keys])
        movers[j] = float(np.linalg.norm(P[-1] - P[0]))
    big = max(movers, key=movers.get)
    return problems, worst_step, worst_at, (float(pelv.min()), float(pelv.max())), big, movers[big]


def check_posture(keys):
    """S4: fold/fly/hdlow counts over the clip's keys.

    fold: head below chest - 0.05 m (torso pitched forward past horizontal-ish).
    fly2: both feet >0.5 m while the pelvis is >0.85 m (airborne feet on a
          standing body — a standing strike must not fly).
    hdlow: head <1.0 m while the pelvis is >0.8 m (head near the floor on a
          standing body).
    Returns (fold, worst_fold, fly2, hdlow, nkeys).
    """
    fold = fly2 = hdlow = 0
    worst_fold = 0.0
    for k in keys:
        p = k["pose"]
        head_y, chest_y = p["head"][1], p["chest"][1]
        if head_y < chest_y - 0.05:
            fold += 1
            worst_fold = max(worst_fold, chest_y - head_y)
        pelv_y = p["pelvis"][1]
        if p["ftL"][1] > 0.5 and p["ftR"][1] > 0.5 and pelv_y > 0.85:
            fly2 += 1
        if head_y < 1.0 and pelv_y > 0.8:
            hdlow += 1
    return fold, worst_fold, fly2, hdlow, len(keys)


def main():
    bank_dir, manifest_path, clips_dir = sys.argv[1], sys.argv[2], sys.argv[3]
    manifest = json.load(open(manifest_path))
    bank_man = json.load(open(os.path.join(bank_dir, "manifest.json")))
    by_fid = {c["file_id"].lower().removeprefix("0x"): c for c in bank_man["clips"]}
    all_ok = True
    print(f"{'clip':34s} {'src max d/f':>11s} {'json max step':>13s} pelvis-range  verdict")
    for name, fid in sorted(manifest.items()):
        nframes = by_fid[fid.lower()]["nframes"]
        worst, jumps = check_source(bank_dir, fid)
        probs, wstep, wat, prange, big, bigd = check_json(
            os.path.join(clips_dir, name + ".json"), nframes)
        keys = json.load(open(os.path.join(clips_dir, name + ".json")))["keys"]
        fold, worst_fold, fly2, hdlow, nkeys = check_posture(keys)
        verdict = "PASS"
        if jumps or probs:
            verdict = "FAIL"
            all_ok = False
        # S4 gate: standing strikes only.
        if name in STRIKE_CLIPS:
            if fold / max(nkeys, 1) > 0.25 or hdlow / max(nkeys, 1) > 0.25:
                verdict = "FAIL"
                all_ok = False
                probs.append(f"POSTURE: fold {fold}/{nkeys} worst {worst_fold:.2f}m, "
                             f"hdlow {hdlow}/{nkeys} (standing strike must stay upright)")
        print(f"{name:34s} {worst[0]:8.1f}d {worst[1] or '':>12s} {wstep:10.3f}m "
              f"{prange[0]:.2f}-{prange[1]:.2f}  {verdict}  big:{big} {bigd:.2f}m "
              f"posture: fold {fold}/{nkeys} fly2 {fly2} hdlow {hdlow}")
        for j in jumps:
            print(f"    SRC JUMP: {j}")
        for p in probs:
            print(f"    JSON: {p}")
    print("ALL PASS" if all_ok else "FAILURES PRESENT")
    return 0 if all_ok else 1


if __name__ == "__main__":
    sys.exit(main())
