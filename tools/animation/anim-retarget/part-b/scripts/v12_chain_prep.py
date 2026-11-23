#!/usr/bin/env python3
"""v1.2 chain + prep for the German: chain the v1.2 phase clips (carrying
the root channel) and apply the SAME vertical corrections as v11 (throw
lift + ground-attacker), with three v1.2 changes:

  1. RELATIVE throw-lift peak: the v11 peak was absolute 1.20 m (calibrated
     to the Bannon REST, base ~0.70). v1.2 uses peak = base + 0.50 m, so the
     lift adapts to each rig's grounded pelvis height.
  2. P2 ROOT-SHIFT FIT: the measured KoC2 grapple offset (0.319 m) is the
     game's proportions; re-proportioned arms need a small correction. A
     grid search over (dx, dz) in [-0.15, +0.15] x [-0.10, +0.10] m
     minimizes the P1 hand-to-P2-belly distance over the lock-up frames
     (chained f0-13), applied as a constant shift to all of P2's roots.
  3. PAIR LIFT: after prep, a shared per-frame lift (max(0, -lowest joint
     over BOTH clips)) keeps the pair off the floor without breaking the
     relative geometry (same rule as the VPW2 v1.3 pair lift).

Usage: python3 v12_chain_prep.py --src koc2-clips-v12/mixamo --out koc2-clips-v12/mixamo-full
"""
import argparse
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from koc2_prep_v12 import (apply_offset, ground_attacker, series,  # noqa: E402
                           smoothstep, throw_lift)

PHASES = ["phase1", "phase2_hold", "phase3_release"]

# P2 pre-flip grounding window (chained indices; phase 1 starts at 0):
# the receiver crouches with floating feet f0-13 (knees bent 40 deg at f0,
# straightening f11-13) and is airborne from f14 (knees straight, feet
# kicked forward, j1A 49 deg). Ground fully through GROUND_END, taper to 0
# over the liftoff frames so the throw lift takes over smoothly.
GROUND_END = 13
TAPER_END = 16
# Throw lift height above the grounded base (v11: peak 1.20 - base 0.70).
THROW_LIFT_M = 0.50
# Lock-up frames for the P2 root-shift fit (chained indices). The KoC2
# lock-up FORMS at f10-13 (hands reach the belly; f0-9 are the reach-in,
# hands still 0.3-0.4 m off) -- fitting the reach-in frames pulls P2 into
# the attacker's body. The lift starts at f14.
FIT_FRAMES = list(range(10, 14))
# Fit grid bounds: dx keeps the pelvis distance >= 0.25 m (measured
# offset 0.319 - 0.07 = 0.249); dz is a small lateral correction.
FIT_DX = (-0.07, 0.15)
FIT_DZ = (-0.05, 0.05)


def throw_lift_v12(clip, lift, move, action_end=None):
    """Type A/B throw lift with the peak RELATIVE to the grounded base
    (v12): peak = base + lift, where base is the clip's pelvis height at
    the flip start. The v11 absolute peak (1.20) was calibrated to the
    Bannon REST; per-rig RESTs ground at different heights, so the lift
    must be relative. Shape and window detection are unchanged from
    koc2_prep.throw_lift (via v11's throw_lift_v11)."""
    s = series(clip)
    n = len(s)
    if action_end is None:
        action_end = n - 1
    # PART B: the flip thresholds are RELATIVE to the rig's torso
    # (0.70 x the lock-up head-pelvis height). The v11/v12 absolute
    # +/-0.55 m was calibrated to the Bannon REST torso (0.785 m:
    # 0.70 x 0.785 = 0.55) and FAILS for short-torso rigs: the VPW2
    # native torso is 0.50 m, so its lock-up hdiff (0.50) is already
    # below +0.55 (flip_start misfires at f0) and its fully-inverted
    # hdiff (-0.49) never reaches -0.55 (flip_end never found) — the
    # throw lift silently never applied and the whole flip phase
    # pinned at the REST pelvis height. The relative threshold
    # reproduces the original behaviour exactly for the Bannon REST.
    torso = max(s[i][1] for i in range(min(14, n)))
    th = 0.70 * torso
    flip_start = next((i for i in range(n) if s[i][1] < th), None)
    flip_end = None
    if flip_start is not None:
        flip_end = next((i for i in range(flip_start, n)
                         if s[i][1] < -th), None)
    if flip_start is None or flip_end is None:
        return [0.0] * n, f"{move}: no flip window found, no lift applied"
    apex = min(range(flip_start, flip_end + 1),
               key=lambda i: abs(s[i][1]))
    slam = next((i for i in range(flip_end, action_end + 1)
                 if s[i][0] < 0.65 and s[i][2] <= 0.05), None)
    base = s[flip_start][0]  # grounded pelvis height at the flip start
    end_h = s[flip_end][0]   # clip pelvis height at the pin
    peak = base + lift
    offsets = [0.0] * n
    if slam is None:
        for i in range(flip_start, flip_end + 1):
            if i <= apex:
                tgt = base + (peak - base) * smoothstep(flip_start, apex, i)
            else:
                tgt = peak - (peak - end_h) * smoothstep(apex, flip_end, i)
            offsets[i] = tgt - s[i][0]
        kind = "A flip-to-pin"
    else:
        for i in range(flip_start, slam + 1):
            if i <= flip_end:
                tgt = base + (peak - base) * smoothstep(flip_start,
                                                        flip_end, i)
            elif i < slam:
                tgt = peak
            else:
                tgt = s[i][0]
            if slam - 6 <= i < slam:
                w = smoothstep(slam - 6, slam, i)
                tgt = peak * (1 - w) + s[i][0] * w
            offsets[i] = tgt - s[i][0]
        kind = "B carry-and-slam"
    log = (f"{move}: {kind} (v12 base={base:.2f} lift={lift:.2f} "
           f"peak={peak:.2f}) flip {flip_start}-{flip_end} apex f{apex} "
           f"(clip pel {s[apex][0]:.2f} -> {peak:.2f}) slam f{slam} "
           f"max_offset {max(offsets):+.2f}")
    return offsets, log


def p2_prep(clip, action_end):
    """P2 prep: pre-flip grounding (tapered through liftoff) + adapted
    throw lift. Returns (total_offsets, log_lines)."""
    logs = []
    goffs, glog = ground_attacker(clip)
    logs.append(f"pre-flip grounding: {glog}")
    for i in range(len(goffs)):
        if i <= GROUND_END:
            pass  # full grounding
        elif i <= TAPER_END:
            w = 1.0 - (i - GROUND_END) / (TAPER_END - GROUND_END + 1)
            goffs[i] *= w
        else:
            goffs[i] = 0.0
    apply_offset(clip, goffs)
    loffs, llog = throw_lift_v12(clip, THROW_LIFT_M, "german_suplex",
                                 action_end)
    logs.append(llog)
    apply_offset(clip, loffs)
    total = [g + l for g, l in zip(goffs, loffs)]
    return total, logs


def load_clip(path):
    with open(path) as f:
        return json.load(f)


def chain_v11(paths):
    """Concatenate phase clips (seam de-dup), carrying the root channel."""
    keys = []
    t_off = 0.0
    meta = None
    bounds = []
    for path in paths:
        d = load_clip(path)
        if meta is None:
            meta = {k: v for k, v in d.items() if k not in ("keys", "dur")}
            meta["_chained_from"] = []
        name = os.path.basename(path)
        meta["_chained_from"].append(name)
        ks = d["keys"]
        start = len(keys)
        if keys:
            dropped = ks[0]
            prev = keys[-1]
            dr = (abs(dropped["root"][0] - prev["root"][0])
                  + abs(dropped["root"][1] - prev["root"][1]))
            assert dr < 1e-3, f"root seam gap {dr} at {name}"
            ks = ks[1:]
        for k in ks:
            keys.append({"t": round(k["t"] + t_off, 4),
                         "pose": k["pose"], "root": k["root"]})
        t_off = keys[-1]["t"] + (1.0 / 60.0)
        bounds.append((name, start, len(keys) - 1))
    out = {"dur": round(keys[-1]["t"] + 1.0 / 60.0, 4), "keys": keys}
    out.update(meta)
    return out, bounds


def world_pose(key):
    """A key's pose in world space (pose + root [x, z])."""
    r = np.array([key["root"][0], 0.0, key["root"][1]])
    return {j: np.array(p) + r for j, p in key["pose"].items()}


def fit_p2_root(clip1, clip2, frames=FIT_FRAMES, verbose=True):
    """Grid-search a constant (dx, dz) shift for P2's roots minimizing the
    P1 hand-to-P2-belly distance over the lock-up frames. The belly is the
    waist centre + 0.12 m forward (+X). Returns (shift, info)."""
    w1 = [world_pose(k) for k in clip1["keys"]]
    p2 = [k["pose"] for k in clip2["keys"]]
    r2 = [np.array([k["root"][0], 0.0, k["root"][1]])
          for k in clip2["keys"]]

    def cost(dx, dz):
        shift = np.array([dx, 0.0, dz])
        tot = 0.0
        for f in frames:
            waist = ((np.array(p2[f]["pelvis"]) + r2[f] + shift)
                     + (np.array(p2[f]["spineLow"]) + r2[f] + shift)) / 2
            belly = waist + np.array([0.12, 0.0, 0.0])
            for h in ("haL", "haR"):
                tot += float(np.sum((w1[f][h] - belly) ** 2))
        return tot

    best, best_c = (0.0, 0.0), cost(0.0, 0.0)
    for dx in np.arange(FIT_DX[0], FIT_DX[1] + 0.001, 0.01):
        for dz in np.arange(FIT_DZ[0], FIT_DZ[1] + 0.001, 0.01):
            c = cost(dx, dz)
            if c < best_c:
                best_c, best = c, (round(float(dx), 3), round(float(dz), 3))
    # Report distances at the fitted shift.
    shift = np.array([best[0], 0.0, best[1]])
    dists = []
    for f in frames:
        waist = ((np.array(p2[f]["pelvis"]) + r2[f] + shift)
                 + (np.array(p2[f]["spineLow"]) + r2[f] + shift)) / 2
        belly = waist + np.array([0.12, 0.0, 0.0])
        for h in ("haL", "haR"):
            dists.append(float(np.linalg.norm(w1[f][h] - belly)))
    info = {"shift_m": list(best),
            "hand_to_belly_m": {"mean": float(np.mean(dists)),
                                "min": float(np.min(dists)),
                                "max": float(np.max(dists))},
            "cost_at_0": float(cost(0.0, 0.0)),
            "cost_at_fit": float(best_c)}
    if verbose:
        print(f"  P2 root-shift fit: dx={best[0]:+.3f} dz={best[1]:+.3f}; "
              f"hand-to-belly mean {np.mean(dists):.3f} m "
              f"(min {np.min(dists):.3f}, max {np.max(dists):.3f}); "
              f"cost {cost(0.0, 0.0):.3f} -> {best_c:.3f}")
    return best, info


def apply_p2_shift(clip2, shift):
    """Add a constant (dx, dz) to all of P2's root keys."""
    dx, dz = shift
    for k in clip2["keys"]:
        k["root"][0] = round(k["root"][0] + dx, 4)
        k["root"][1] = round(k["root"][1] + dz, 4)


def apply_pair_lift(clip1, clip2):
    """Shared per-frame lift: max(0, -lowest joint over BOTH clips),
    applied as a rigid Y-shift to both. Returns (lifts, max_lift).
    v1.2: the lowest joint excludes the distal tips (fingertips/toe
    tips) -- a dangling toe must not lift the pair onto tiptoe (the
    driver clamps the tips to the floor instead)."""
    TIPS = ("fiL", "fiR", "toL", "toR")
    lifts = []
    for k1, k2 in zip(clip1["keys"], clip2["keys"]):
        lo = min([v[1] for j, v in k1["pose"].items() if j not in TIPS]
                 + [v[1] for j, v in k2["pose"].items() if j not in TIPS])
        lifts.append(max(0.0, -lo))
    for k, dy in zip(clip1["keys"], lifts):
        if dy > 1e-9:
            for j in k["pose"].values():
                j[1] += dy
    for k, dy in zip(clip2["keys"], lifts):
        if dy > 1e-9:
            for j in k["pose"].values():
                j[1] += dy
    return lifts, max(lifts) if lifts else 0.0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", required=True,
                    help="dir with german_suplex__<phase>__<side>.json")
    ap.add_argument("--out", required=True, help="output dir")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)
    report = []
    clips = {}
    for side in ("P1", "P2"):
        paths = [os.path.join(args.src, f"german_suplex__{ph}__{side}.json")
                 for ph in PHASES]
        clip, bounds = chain_v11(paths)
        action_end = bounds[0][2]
        if side == "P2":
            offsets, logs = p2_prep(clip, action_end)
        else:
            offsets, log = ground_attacker(clip)
            logs = [f"german_suplex P1: {log}"]
            apply_offset(clip, offsets)
        clip["_prep"] = {"move": "german_suplex", "side": side,
                         "phases": PHASES,
                         "offsets_max": round(max(offsets), 3),
                         "offsets_min": round(min(offsets), 3),
                         "prep_source": "koc2_prep_v12.py rules + v12 P2 "
                                        "pre-flip grounding + relative "
                                        "throw lift (see "
                                        "v12_chain_prep.py); root "
                                        "channel carried"}
        clips[side] = clip
        s = series(clip)
        pel = [p for p, _, _ in s]
        report.append(f"german_suplex {side}: {len(clip['keys'])} keys, "
                      f"{clip['dur']:.2f}s")
        report.append(f"  chained: {' + '.join(PHASES)} "
                      f"(bounds {bounds})")
        for lg in logs:
            report.append(f"  {lg}")
        report.append(f"  pelvis Y after prep: min {min(pel):.2f} "
                      f"max {max(pel):.2f} start {pel[0]:.2f} "
                      f"end {pel[-1]:.2f}")
        psteps = [abs(pel[i + 1] - pel[i]) for i in range(len(pel) - 1)]
        imax = psteps.index(max(psteps))
        report.append(f"  max per-frame pelvis step: {max(psteps):.4f} m "
                      f"at f{imax} (={max(psteps)*60:.2f} m/s)")
        report.append(f"  root: start {clip['keys'][0]['root']} "
                      f"end {clip['keys'][-1]['root']}")
        max_step = 0.0
        for a, b in zip(clip["keys"], clip["keys"][1:]):
            step = abs(b["root"][0] - a["root"][0]) + abs(
                b["root"][1] - a["root"][1])
            max_step = max(max_step, step)
        report.append(f"  max per-frame root step: {max_step:.4f} m")
    # P2 root-shift fit (on the prepped clips) + pair lift (shared).
    shift, info = fit_p2_root(clips["P1"], clips["P2"])
    report.append(f"  P2 root-shift fit: {info}")
    apply_p2_shift(clips["P2"], shift)
    clips["P2"]["_prep"]["root_shift_fit"] = info
    lifts, max_lift = apply_pair_lift(clips["P1"], clips["P2"])
    report.append(f"  pair lift: max {max_lift:.3f} m, "
                  f"mean {sum(lifts)/len(lifts):.4f} m")
    for side, clip in clips.items():
        out_name = f"german_suplex__full__{side}.json"
        with open(os.path.join(args.out, out_name), "w") as f:
            json.dump(clip, f)
    print("\n".join(report))


if __name__ == "__main__":
    main()
