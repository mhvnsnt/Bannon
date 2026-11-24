#!/usr/bin/env python3
"""fix_koc2_pops.py — smooth the KoC2 v1.1 German clip's pelvis-height pops.

The v1 pelvis-height heuristic switches rules at |head-pelvis| = 0.3 m and
pins the pelvis at exactly 0.90 m in the "upright" rule. In the chained
German clips that produces single-frame teleports in the release phase:

  P1: f130 +0.477 (into a 14-frame 0.90 plateau), f144 -0.585
  P2: f140 -0.558 (end of the 115-frame 0.90 run), f156 +0.543 spike

The P2 0.90 run f25-139 is CORRECT during the static bridge hold (folded
pin: head on the mat at 0.15, torso vertical, so the pelvis genuinely sits
at ~0.90) — only its tail f128-139 (release starts, body unfolds, head
rises to 0.58 while the pelvis stays pinned) is wrong.

Fix: replace each wrong span with a smoothstep interpolation between the
correct anchor heights on either side, applied as a RIGID vertical shift
to every joint at each corrected frame (the pops are pure placement jumps;
the FK pose itself is continuous, so this is exactly what a blended
heuristic would produce). The permanent fix is blending the heuristic
rules in the converter; this is the proof-time equivalent.

  P1: interpolate pelvis f129 (0.423) -> f144 (0.315) across f130-143
  P2: interpolate pelvis f127 (0.900) -> f140 (0.342) across f128-139
  P2: interpolate pelvis f154 (0.175) -> f158 (0.685) across f155-157
      (the f156 +0.543 spike plus the f155 +0.182 / f157 -0.272 snap-back:
      one heuristic flicker during the legs-up roll; the feet genuinely
      rise 0.66 -> 1.28 m in the same window, so the rise itself is real
      game motion, just spread over 4 frames instead of teleporting)

Floor safety: after correction, any frame whose lowest joint is below
-0.02 m is shifted up so the lowest joint sits at 0.00 (smooth — checked).

Gate: no pelvis-Y step > 0.20 m remains. Steps 0.08-0.20 m are real fast
game motion, verified by hand: P1 f17 (-0.093, throw dip, head drops
0.16 in the same frame), P2 f16-18 (lift ramp 0.13-0.15, intentional
throw-lift curve), P2 f155-158 (legs-up roll, feet rise 0.6 m too).
"""
import copy
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
SRC = os.path.join(BASE, "koc2-clips-v11")
DST = os.path.join(BASE, "koc2-clips-v11b")


def smoothstep(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3.0 - 2.0 * t)


def fix_span(keys, lo, hi, anchor_lo, anchor_hi):
    """Interpolate pelvis Y across keys[lo..hi] between the anchor values
    at lo-1 and hi+1 (smoothstep), shifting all joints rigidly."""
    y0 = keys[lo - 1]["pose"]["pelvis"][1]
    y1 = keys[hi + 1]["pose"]["pelvis"][1]
    assert abs(y0 - anchor_lo) < 0.005, (y0, anchor_lo)
    assert abs(y1 - anchor_hi) < 0.005, (y1, anchor_hi)
    n = hi - lo + 1
    for i in range(lo, hi + 1):
        t = (i - lo + 1) / (n + 1)
        target = y0 + (y1 - y0) * smoothstep(t)
        old = keys[i]["pose"]["pelvis"][1]
        dy = target - old
        for j in keys[i]["pose"]:
            keys[i]["pose"][j][1] += dy


def floor_safety(keys):
    """Lift any frame whose lowest joint is below -0.02 so it sits at 0."""
    lifted = []
    for i, k in enumerate(keys):
        lo = min(v[1] for v in k["pose"].values())
        if lo < -0.02:
            dy = -lo
            for j in k["pose"]:
                k["pose"][j][1] += dy
            lifted.append((i, round(dy, 3)))
    return lifted


def max_step(keys):
    py = [k["pose"]["pelvis"][1] for k in keys]
    return max((abs(py[i] - py[i - 1]), i) for i in range(1, len(py)))


def report_steps(keys, thresh=0.08):
    py = [k["pose"]["pelvis"][1] for k in keys]
    return [(i, round(py[i] - py[i - 1], 3)) for i in range(1, len(py))
            if abs(py[i] - py[i - 1]) > thresh]


def process(name, spans):
    src = os.path.join(SRC, name)
    with open(src) as f:
        d = json.load(f)
    keys = d["keys"]
    before = max_step(keys)
    for (lo, hi, a0, a1) in spans:
        fix_span(keys, lo, hi, a0, a1)
    lifted = floor_safety(keys)
    after = max_step(keys)
    d["_popfix"] = {
        "source": f"koc2-clips-v11/{name}",
        "fix": "pelvis-height pop smoothing (see work/fix_koc2_pops.py)",
        "spans": spans,
        "floor_lifts": lifted,
        "max_pelvis_step_before": round(before[0], 3),
        "max_pelvis_step_after": round(after[0], 3),
        "steps_over_0.08_after": report_steps(keys),
    }
    os.makedirs(DST, exist_ok=True)
    dst = os.path.join(DST, name)
    with open(dst, "w") as f:
        json.dump(d, f)
    print(f"{name}: max pelvis step {before[0]:.3f} (f{before[1]}) -> "
          f"{after[0]:.3f} (f{after[1]}); floor lifts: {lifted}")
    print(f"  steps >0.08 remaining: {report_steps(keys)}")
    return after[0]


def main():
    worst = 0.0
    worst = max(worst, process("german_suplex__full__P1.json",
                               [(130, 143, 0.423, 0.315)]))
    worst = max(worst, process("german_suplex__full__P2.json",
                               [(128, 139, 0.900, 0.342),
                                (155, 157, 0.175, 0.685)]))
    print(f"worst remaining pelvis step: {worst:.3f} m")
    if worst > 0.20:
        print("WARNING: step above 0.20 m remains — inspect before rendering")
        sys.exit(1)
    print("OK — all pops smoothed")


if __name__ == "__main__":
    main()
