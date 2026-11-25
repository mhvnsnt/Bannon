#!/usr/bin/env python3
"""Generalized KoC2 pop fix for preview clips.

fix_koc2_pops_v12.py is GERMAN-SPECIFIC (SPANS hardcoded to the
German filenames/frames). This script generalizes it: it AUTO-DETECTS
pelvis-height teleports (the v1 pelvis-height heuristic's rule-switch
pops) in ANY chained KoC2 clip and smooths them with the SAME method
(smoothstep interpolation between anchors, rigid Y-shift of all
joints), reusing the proven functions (fix_span, floor_safety,
max_step, report_steps) imported from fix_koc2_pops_v12.py.

Detection: a single-frame pelvis step > 0.20 m is non-physical
(12 m/s vertical; free fall from 1 m peaks at 0.073 m/frame, and the
lane's docstring confirms steps 0.08-0.20 m are real fast motion, so
only > 0.20 m steps are artifacts). For each teleport at frame i:
  * PLATEAU: pel[i] persists nearly constant (>= 2 frames within
    0.01 m) — extend the span to the plateau's end (where the next
    > 0.08 m step occurs, or 60 frames), interpolate from pel[i-1]
    to pel[plateau_end+1].
  * SPIKE: pel returns to within 0.05 m of pel[i-1] within 6 frames
    — interpolate across the spike.
  * LEVEL SHIFT: neither (pelvis jumps and stays) — interpolate
    across a 6-frame ramp (smooths the teleport into fast motion).
Legitimate static holds are never flagged (they are entered and
exited smoothly, with no > 0.20 m step bounding them).

Validation target: on the German chained clips, reproduce the lane's
mixamo-fixed clips closely (the lane's spans were hand-derived; the
auto-detected spans should match or be near-identical, and the max
pelvis step after fixing should be <= 0.20 m with the same remaining
real-motion steps).

Usage:
  python3 popfix_general.py --src converted/koc2-chained
      --out converted/koc2 [--moves <ids>|--all]
      [--skip-existing] [--summary logs/koc2-popfix-summary.json]
"""
import argparse
import copy
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "export"))
from fix_koc2_pops_v12 import (fix_span, floor_safety, max_step,  # noqa: E402
                               report_steps)

TELEPORT_M = 0.20
PLATEAU_TOL_M = 0.01
PLATEAU_MAX_F = 60
SPIKE_RETURN_M = 0.05
SPIKE_MAX_F = 6
RAMP_F = 6
# Widening: after detecting a span, expand it (into the FLATTER side
# first — a flat plateau is the heuristic holding a stale value, while
# moving frames are real motion) until the peak interpolated step is
# <= WIDEN_TARGET_M, or MAX_EXPAND_F frames per side are reached.
# The smoothstep peak step is 1.5x the average, so a 0.12 m target
# keeps every interpolated step comfortably under the 0.20 m teleport
# threshold. This reproduces the lane's German P2 shape (the descent
# starts during the flat bridge hold, BEFORE the teleport) instead of
# compressing the whole drop into the frames after it.
WIDEN_TARGET_M = 0.12
MAX_EXPAND_F = 12


def pelvis_series(keys):
    return [k["pose"]["pelvis"][1] for k in keys]


def smoothstep(u):
    return u * u * (3.0 - 2.0 * u)


def peak_interp_step(pel, lo, hi):
    """Peak per-frame step if keys[lo..hi] were interpolated between
    pel[lo-1] and pel[hi+1] with a smoothstep (the fix_span method),
    including the two anchor steps."""
    a0, a1 = pel[lo - 1], pel[hi + 1]
    n = hi - lo + 1
    vals = [a0] + [a0 + (a1 - a0) * smoothstep((i + 1) / (n + 1))
                   for i in range(n)] + [a1]
    return max(abs(vals[i + 1] - vals[i]) for i in range(len(vals) - 1))


def flatness(pel, lo, hi):
    """Max-min pelvis over [lo, hi] (clamped to valid indices)."""
    lo, hi = max(0, lo), min(len(pel) - 1, hi)
    if hi <= lo:
        return 0.0
    return max(pel[lo:hi + 1]) - min(pel[lo:hi + 1])


def widen_span(pel, lo, hi):
    """Expand [lo, hi] (2 frames at a time, into the flatter side)
    until the peak interpolated step is <= WIDEN_TARGET_M."""
    n = len(pel)
    back = fwd = 0
    while peak_interp_step(pel, lo, hi) > WIDEN_TARGET_M:
        can_back = lo - 2 >= 1 and back < MAX_EXPAND_F
        can_fwd = hi + 2 <= n - 2 and fwd < MAX_EXPAND_F
        if not can_back and not can_fwd:
            break
        # expand into the flatter side (flat = stale heuristic hold)
        flat_back = flatness(pel, lo - 2, lo - 1) if can_back else 1e9
        flat_fwd = flatness(pel, hi + 1, hi + 2) if can_fwd else 1e9
        if flat_back <= flat_fwd and can_back:
            lo -= 2
            back += 2
        elif can_fwd:
            hi += 2
            fwd += 2
        elif can_back:
            lo -= 2
            back += 2
        else:
            break
    return lo, hi


def detect_spans(pel):
    """Find (lo, hi) spans to interpolate. Returns a list of spans
    plus the list of teleport frame indices found."""
    n = len(pel)
    teleports = [i for i in range(1, n)
                 if abs(pel[i] - pel[i - 1]) > TELEPORT_M]
    spans = []
    used = set()
    for i in teleports:
        if i in used:
            continue
        # PLATEAU: pel[i] persists nearly constant?
        j = i
        while (j + 1 < n and abs(pel[j + 1] - pel[i]) <= PLATEAU_TOL_M
               and j + 1 - i < PLATEAU_MAX_F):
            j += 1
        if j > i:
            # plateau [i..j]; interpolate to the frame after it
            if j + 1 < n:
                spans.append((i, j))
                for t in range(i, j + 2):
                    used.add(t)
                continue
            # Plateau runs to the end: interpolate from the frame
            # BEFORE the teleport (pel[i-1], the old level) across
            # the whole plateau to the final frame (pel[n-1], the
            # new level). The span MUST start at i: starting it at
            # n-1-RAMP_F (the old code) puts both anchors AFTER the
            # teleport whenever the plateau is longer than RAMP_F,
            # so the interpolation is flat and the teleport survives
            # untouched (75 clips in the full run, worst 0.946 m).
            # For a short plateau the widening step expands the span
            # backward to smooth it.
            spans.append((i, n - 2))
            used.add(i)
            continue
        # SPIKE: returns near pel[i-1] within SPIKE_MAX_F frames?
        spike_end = None
        for k in range(i + 1, min(n, i + 1 + SPIKE_MAX_F)):
            if abs(pel[k] - pel[i - 1]) <= SPIKE_RETURN_M:
                spike_end = k
                break
        if spike_end is not None:
            spans.append((i, spike_end - 1))
            for t in range(i, spike_end + 1):
                used.add(t)
            continue
        # END RAMP: teleport at (or within RAMP_F of) the last frame —
        # there is no post-anchor, so ramp the last RAMP_F frames down
        # (or up) INTO the final frame's own value. The final pose is
        # preserved; the frames before it descend smoothly instead of
        # ending on a cliff.
        if i >= n - RAMP_F:
            lo = max(1, n - 1 - RAMP_F)
            spans.append((lo, n - 2))
            used.add(i)
            continue
        # LEVEL SHIFT: 6-frame ramp from pel[i-1] toward the new level
        hi = min(i + RAMP_F - 1, n - 2)
        if hi >= i:
            spans.append((i, hi))
            used.add(i)
    # merge overlapping spans
    spans.sort()
    merged = []
    for lo, hi in spans:
        if merged and lo <= merged[-1][1] + 1:
            merged[-1] = (merged[-1][0], max(merged[-1][1], hi))
        else:
            merged.append((lo, hi))
    return merged, teleports


def process_clip(src_path, dst_path):
    with open(src_path) as f:
        d = json.load(f)
    keys = d["keys"]
    before = max_step(keys)
    # Iterate: floor_safety lifts individual frames by different
    # amounts and can itself push a near-threshold step over 0.20 m
    # (seen on spinebuster P2: a -0.197 step became -0.212 after a
    # +0.015 lift on one frame). So detect -> fix -> floor, and
    # repeat until no teleport remains (max 3 passes). Two guards:
    # (1) floor_safety runs ONLY when a span was actually fixed in
    # that pass (a floor pass with no fix just creeps steps upward
    # pass after pass — seen on avalanche P2, where the lifts
    # shrank 0.46 -> 0.064 -> 0.032 but still pushed a step over
    # the threshold on the last pass); (2) after the loop, a FINAL
    # detect+fix pass WITHOUT a following floor pass catches any
    # teleport the last floor pass created. The final fix's
    # interpolation is bounded by its (above-floor) anchors, so at
    # most a joint dips a few cm below the floor for a few frames.
    all_spans = []
    all_lifts = []
    all_teleports = []
    for it in range(3):
        pel = pelvis_series(keys)
        spans, teleports = detect_spans(pel)
        if not teleports:
            break
        all_teleports.extend(teleports)
        prev_hi = -10
        n_fixed_this_pass = 0
        for (lo, hi) in spans:
            if lo == 0 or hi >= len(keys) - 1:
                all_spans.append({"span": [lo, hi], "iter": it,
                                  "skipped": "edge, no anchor"})
                continue
            lo0, hi0 = lo, hi
            lo, hi = widen_span(pel, lo, hi)
            # never overlap the previous (widened) span: keep at
            # least one unmodified frame between spans (it is this
            # span's pre-anchor)
            lo = max(lo, prev_hi + 2)
            if lo > hi:
                all_spans.append({"span": [lo0, hi0], "iter": it,
                                  "skipped": "absorbed by previous "
                                             "widening"})
                continue
            a0 = keys[lo - 1]["pose"]["pelvis"][1]
            a1 = keys[hi + 1]["pose"]["pelvis"][1]
            fix_span(keys, lo, hi, a0, a1)
            prev_hi = hi
            n_fixed_this_pass += 1
            entry = {"span": [lo, hi], "iter": it,
                     "anchors": [round(a0, 3), round(a1, 3)]}
            if (lo, hi) != (lo0, hi0):
                entry["detected_span"] = [lo0, hi0]
            all_spans.append(entry)
        if n_fixed_this_pass == 0:
            # nothing fixable this pass (all spans skipped) — more
            # floor passes only creep steps, so stop here
            break
        lifted = floor_safety(keys)
        all_lifts.extend(lifted)
    # Final pass: catch any teleport the last floor pass created.
    # No floor_safety after this fix (see above).
    pel = pelvis_series(keys)
    spans, teleports = detect_spans(pel)
    if teleports:
        all_teleports.extend(teleports)
        prev_hi = -10
        for (lo, hi) in spans:
            if lo == 0 or hi >= len(keys) - 1:
                all_spans.append({"span": [lo, hi], "iter": "final",
                                  "skipped": "edge, no anchor"})
                continue
            lo0, hi0 = lo, hi
            lo, hi = widen_span(pel, lo, hi)
            lo = max(lo, prev_hi + 2)
            if lo > hi:
                all_spans.append({"span": [lo0, hi0], "iter": "final",
                                  "skipped": "absorbed by previous "
                                             "widening"})
                continue
            a0 = keys[lo - 1]["pose"]["pelvis"][1]
            a1 = keys[hi + 1]["pose"]["pelvis"][1]
            fix_span(keys, lo, hi, a0, a1)
            prev_hi = hi
            entry = {"span": [lo, hi], "iter": "final",
                     "anchors": [round(a0, 3), round(a1, 3)]}
            if (lo, hi) != (lo0, hi0):
                entry["detected_span"] = [lo0, hi0]
            all_spans.append(entry)
    after = max_step(keys)
    d["_popfix"] = {
        "source": src_path,
        "fix": "generalized pelvis-height pop smoothing "
               "(popfix_general.py; spans auto-detected, widened to "
               "a 0.12 m peak step, fix_span/floor_safety from "
               "fix_koc2_pops_v12.py; up to 3 detect-fix-floor passes "
               "plus a final detect-fix pass without floor)",
        "teleports_over_0.20": sorted(set(all_teleports)),
        "spans": all_spans,
        "floor_lifts": all_lifts,
        "max_pelvis_step_before": round(before[0], 3),
        "max_pelvis_step_after": round(after[0], 3),
        "steps_over_0.08_after": report_steps(keys),
    }
    os.makedirs(os.path.dirname(dst_path), exist_ok=True)
    with open(dst_path, "w") as f:
        json.dump(d, f)
    n_fixed = len([s for s in all_spans if "skipped" not in s])
    n_skip = len([s for s in all_spans if "skipped" in s])
    return {"file": os.path.basename(src_path),
            "teleports": len(set(all_teleports)),
            "spans_fixed": n_fixed,
            "spans_skipped": n_skip,
            "before": round(before[0], 3),
            "after": round(after[0], 3),
            "steps_over_0.08_after": len(report_steps(keys))}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--src", required=True)
    ap.add_argument("--out", required=True)
    ap.add_argument("--moves", default=None,
                    help="comma-separated move ids (default: --all)")
    ap.add_argument("--all", action="store_true")
    ap.add_argument("--skip-existing", action="store_true")
    ap.add_argument("--summary", default=None)
    args = ap.parse_args()
    if args.all:
        files = sorted(f for f in os.listdir(args.src)
                       if f.endswith(".json"))
    else:
        wanted = set(m.strip() for m in (args.moves or "").split(",")
                     if m.strip())
        files = sorted(f for f in os.listdir(args.src)
                       if f.endswith(".json")
                       and any(f.startswith(w + "__full__")
                               for w in wanted))
    done, skipped, failed = [], [], []
    reports = []
    worst_after = 0.0
    for fn in files:
        src = os.path.join(args.src, fn)
        dst = os.path.join(args.out, fn)
        if args.skip_existing and os.path.exists(dst):
            skipped.append(fn)
            continue
        try:
            rep = process_clip(src, dst)
        except Exception as e:
            import traceback
            traceback.print_exc()
            print(f"FAIL {fn}: {e}", flush=True)
            failed.append({"file": fn, "error": str(e)})
            continue
        reports.append(rep)
        done.append(fn)
        worst_after = max(worst_after, rep["after"])
        print(f"{fn}: teleports {rep['teleports']} spans "
              f"{rep['spans_fixed']} (+{rep['spans_skipped']} skipped) "
              f"max step {rep['before']:.3f} -> {rep['after']:.3f}",
              flush=True)
    print(f"POPFIX DONE: {len(done)} fixed, {len(skipped)} skipped, "
          f"{len(failed)} failed; worst remaining step {worst_after:.3f} m")
    if worst_after > 0.20:
        print("WARNING: step above 0.20 m remains — inspect before export")
    if args.summary:
        json.dump({"done": done, "skipped": skipped, "failed": failed,
                   "reports": reports,
                   "worst_after": worst_after},
                  open(args.summary, "w"), indent=1)


if __name__ == "__main__":
    main()
