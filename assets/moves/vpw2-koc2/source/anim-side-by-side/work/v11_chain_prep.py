#!/usr/bin/env python3
"""v11 chain + prep for the German: chain the v1.1 phase clips (carrying the
root channel -- koc2_prep.chain() drops non-pose keys) and apply the SAME
vertical corrections as koc2_prep.py (throw lift Type A peak 1.20 for the
P2 receiver, ground-attacker for the P1 attacker). Root (x, z) is
untouched by prep (Y-only translations).

Phase roots are continuous by construction (shared move frame), so the
seam de-dup (drop the first key of each following phase) is exact for
root as well as pose.

Outputs: koc2-clips-v11/german_suplex__full__P1.json / P2.json
Usage: python3 v11_chain_prep.py
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
sys.path.insert(0, HERE)
from koc2_prep import (apply_offset, ground_attacker, series,  # noqa: E402
                       smoothstep, throw_lift)

SRC = os.path.join(ROOT, "koc2-clips-v11", "chono")
OUT = os.path.join(ROOT, "koc2-clips-v11")

PHASES = ["phase1", "phase2_hold", "phase3_release"]

# P2 pre-flip grounding window (chained indices; phase 1 starts at 0):
# the receiver crouches with floating feet f0-13 (knees bent 40 deg at f0,
# straightening f11-13) and is airborne from f14 (knees straight, feet
# kicked forward, j1A 49 deg). Ground fully through GROUND_END, taper to 0
# over the liftoff frames so the throw lift takes over smoothly.
GROUND_END = 13
TAPER_END = 16


def throw_lift_v11(clip, peak, move, action_end=None):
    """Type A/B throw lift with the bump BASE taken from the clip's pelvis
    height at the flip start (instead of koc2_prep's hardcoded 0.90).

    koc2_prep.throw_lift assumes the pre-flip pelvis sits at 0.90 m, which
    is only true when P2 is never grounded. v1.1 grounds P2 pre-flip (the
    receiver crouches: feet float 0.16-0.39 m in the raw FK), so the bump
    must rise from the grounded height (~0.70 m at f14) to the peak and
    fall back to the CLIP height at flip_end (the pin height, 0.90 m) --
    otherwise the bump starts/ends with a 0.20 m pop. Shape, peak and
    window detection are unchanged from koc2_prep.throw_lift.
    """
    s = series(clip)
    n = len(s)
    if action_end is None:
        action_end = n - 1
    flip_start = next((i for i in range(n) if s[i][1] < 0.55), None)
    flip_end = None
    if flip_start is not None:
        flip_end = next((i for i in range(flip_start, n)
                         if s[i][1] < -0.55), None)
    if flip_start is None or flip_end is None:
        return [0.0] * n, f"{move}: no flip window found, no lift applied"
    apex = min(range(flip_start, flip_end + 1),
               key=lambda i: abs(s[i][1]))
    slam = next((i for i in range(flip_end, action_end + 1)
                 if s[i][0] < 0.65 and s[i][2] <= 0.05), None)
    base = s[flip_start][0]  # grounded pelvis height at the flip start
    end_h = s[flip_end][0]   # clip pelvis height at the pin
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
    log = (f"{move}: {kind} (v11 base={base:.2f}) peak={peak} "
           f"flip {flip_start}-{flip_end} apex f{apex} "
           f"(clip pel {s[apex][0]:.2f} -> {peak}) slam f{slam} "
           f"max_offset {max(offsets):+.2f}")
    return offsets, log


def p2_prep(clip, action_end):
    """P2 prep: pre-flip grounding (tapered through liftoff) + adapted
    throw lift. Returns (total_offsets, log_lines)."""
    logs = []
    # 1. ground the pre-flip crouch (same rule as the attacker). The v1
    #    prep grounds P1 only, which shifts the RELATIVE geometry by
    #    0.15-0.20 m and breaks the lock-up contact (measured: 0.353 m
    #    hands-to-waist with P1-only grounding vs 0.150 m symmetric).
    goffs, glog = ground_attacker(clip)
    logs.append(f"pre-flip grounding: {glog}")
    for i in range(len(goffs)):
        if i <= GROUND_END:
            pass  # full grounding
        elif i <= TAPER_END:
            # linear taper to 0 over the liftoff frames
            w = 1.0 - (i - GROUND_END) / (TAPER_END - GROUND_END + 1)
            goffs[i] *= w
        else:
            goffs[i] = 0.0
    apply_offset(clip, goffs)
    # 2. throw lift from the grounded baseline
    loffs, llog = throw_lift_v11(clip, 1.20, "german_suplex", action_end)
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
            # seam check: the dropped key must equal the previous key's root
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


def main():
    os.makedirs(OUT, exist_ok=True)
    report = []
    for side in ("P1", "P2"):
        paths = [os.path.join(SRC, f"german_suplex__{ph}__{side}.json")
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
                         "prep_source": "koc2_prep.py rules + v11 P2 "
                                        "pre-flip grounding (see "
                                        "v11_chain_prep.py); root "
                                        "channel carried"}
        out_name = f"german_suplex__full__{side}.json"
        with open(os.path.join(OUT, out_name), "w") as f:
            json.dump(clip, f)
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
        # pelvis-height smoothness (pop check): max per-frame pelvis step
        psteps = [abs(pel[i + 1] - pel[i]) for i in range(len(pel) - 1)]
        imax = psteps.index(max(psteps))
        report.append(f"  max per-frame pelvis step: {max(psteps):.4f} m "
                      f"at f{imax} (={max(psteps)*60:.2f} m/s)")
        report.append(f"  root: start {clip['keys'][0]['root']} "
                      f"end {clip['keys'][-1]['root']}")
        # root continuity check across the whole chain
        max_step = 0.0
        for a, b in zip(clip["keys"], clip["keys"][1:]):
            step = abs(b["root"][0] - a["root"][0]) + abs(
                b["root"][1] - a["root"][1])
            max_step = max(max_step, step)
        report.append(f"  max per-frame root step: {max_step:.4f} m")
    print("\n".join(report))
    with open(os.path.join(HERE, "v11_chain_prep_report.md"), "w") as f:
        f.write("# KoC2 v1.1 chain+prep report (German)\n\n")
        f.write("\n".join(report) + "\n")


if __name__ == "__main__":
    main()
