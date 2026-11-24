#!/usr/bin/env python3
"""Generalized KoC2 chain + prep for preview clips (pins lane).

Wraps the lane's PROVEN functions from export/ (never edited):
  * chain_v11, p2_prep, throw_lift_v12, fit_p2_root, apply_p2_shift,
    apply_pair_lift  (v12_chain_prep.py — German chain prep)
  * ground_attacker, apply_offset, series, smooth_offsets (koc2_prep_v12.py)
  * floor_safety, fix_span, max_step, report_steps, SPANS
    (fix_koc2_pops_v12.py)

Modes:
  german  — EXACT reproduction of the lane's German pipeline (for the
            validation gate): chain_v11 + P1 ground_attacker + P2 p2_prep
            (windowed grounding f0-13/taper 16 + relative throw lift,
            action_end = end of phase 1) + P2 root-shift fit (frames
            10-13) + pair lift + the exact mixamo popfix spans.
  generic — chained moves other than the German: chain phases per side
            (seam rebase if the game's phases don't share a continuous
            root — logged loudly), P1 ground_attacker (skipped for dive
            P1s), P2 upright-only grounding + throw_lift_v12
            (action_end = end of the phase named "action" if present,
            else end of the first phase), NO root-shift fit (the game's
            measured grapple offset is kept), pair lift, generic pop
            gate (auto-detect + smoothstep-fix pelvis steps > 0.20 m,
            same method as fix_span), floor_safety.
  single  — single-phase clips (no chaining): same prep as generic on
            the one clip per side; action_end = end of clip.

The chain is validated by --validate-german: chain the German phases
from converted/koc2-phases/koc2_german_suplex_hold/ and compare against
the lane's proven ~/workspace/anim-real-models/koc2-clips-v12/
mixamo-fixed/german_suplex__full__P{1,2}.json. Gate: max joint diff
<= 0.01 m (both sides, joints + root).

Usage:
  python3 chain_koc2.py --validate-german [--outdir pins/converted/koc2-full]
  python3 chain_koc2.py --jobs pins/koc2-jobs.json --outdir pins/converted/koc2-full
Jobs JSON: {"jobs": [{"clip": "koc2_...", "mode": "generic|single",
  "p1": ["<phase file>", ...], "p2": ["<phase file>", ...] | null,
  "dive": bool, "action_phase": 0-based index of the action phase}]}
Output per job: <outdir>/<clip>__full__P1.json (+ P2 if present).
"""
import argparse
import copy
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
WORK = os.path.dirname(HERE)
EXPORT = os.path.join(WORK, "export")
sys.path.insert(0, EXPORT)

import v12_chain_prep as chain_prep  # noqa: E402
import koc2_prep_v12 as prep  # noqa: E402
import fix_koc2_pops_v12 as popfix  # noqa: E402

LANE_FIXED = ("/home/hatch/workspace/anim-real-models/koc2-clips-v12/"
              "mixamo-fixed")
GERMAN_PHASE_DIR = os.path.join(
    WORK, "converted/koc2-phases/koc2_german_suplex_hold")
GERMAN_PHASES = ["phase1", "phase2_hold", "phase3_release"]
POP_GATE_M = 0.20
# The Mixamo REST pelvis height — the v1 heuristic PINS the pelvis here
# whenever the body reads as "upright", which is the signature of a pin
# plateau (vs a real dip, whose interior is far below it).
REST_PELVIS = json.load(
    open(os.path.join(EXPORT, "rest_mixamo.json")))["pelvis"][1]


def load_clip(path):
    with open(path) as f:
        return json.load(f)


def chain_general(paths):
    """Concatenate phase clips (seam de-dup). Like chain_v11, but if a
    phase boundary's root seam gap is >= 1e-3 m (the game teleports
    between phases), REBASE the later phase: shift all its roots by the
    seam delta so the motion continues without a teleport (pure
    translation, logged). Returns (clip, bounds, rebases)."""
    keys = []
    t_off = 0.0
    meta = None
    bounds = []
    rebases = []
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
            prev = keys[-1]
            first = ks[0]
            dr = (abs(first["root"][0] - prev["root"][0])
                  + abs(first["root"][1] - prev["root"][1]))
            if dr >= 1e-3:
                dx = prev["root"][0] - first["root"][0]
                dz = prev["root"][1] - first["root"][1]
                for k in ks:
                    k["root"][0] = round(k["root"][0] + dx, 4)
                    k["root"][1] = round(k["root"][1] + dz, 4)
                rebases.append({"phase": name, "seam_gap_m": round(dr, 4),
                                "shift": [round(dx, 4), round(dz, 4)]})
            ks = ks[1:]
        for k in ks:
            keys.append({"t": round(k["t"] + t_off, 4),
                         "pose": k["pose"], "root": k["root"]})
        t_off = keys[-1]["t"] + (1.0 / 60.0)
        bounds.append((name, start, len(keys) - 1))
    out = {"dur": round(keys[-1]["t"] + 1.0 / 60.0, 4), "keys": keys}
    out.update(meta)
    return out, bounds, rebases


def p2_ground(clip):
    """Windowed grounding for a P2 receiver: plant the feet during the
    INITIAL standing phase only (the German's windowed grounding,
    generalized). Skipped entirely if P2 is not standing on the mat at
    f0 (prone splash target, crouched on the rope, reversal setup).
    The window runs from f0 until the first frame where P2 leaves the
    standing phase — body leaves upright (hdiff < 0.3), both feet leave
    the mat (min foot > 0.4), or the feet rise 0.15 m above their f0
    height (P2 is being lifted — grounding would fight the lift) —
    with a 3-frame taper. A P2 who is upright but CARRIED (seated on
    shoulders, held up) is never dragged to the mat."""
    n = len(clip["keys"])
    p0 = clip["keys"][0]["pose"]
    if (p0["head"][1] - p0["pelvis"][1] < 0.3
            or min(p0["ftL"][1], p0["ftR"][1]) > 0.4):
        return [0.0] * n, ("p2-ground: SKIPPED (P2 not standing on the "
                           "mat at f0)")
    foot0 = min(p0["ftL"][1], p0["ftR"][1])
    end = n - 1
    for i, k in enumerate(clip["keys"]):
        p = k["pose"]
        hdiff = p["head"][1] - p["pelvis"][1]
        mf = min(p["ftL"][1], p["ftR"][1])
        if hdiff < 0.3 or mf > 0.4 or mf > foot0 + 0.15:
            end = i
            break
    offsets = []
    for k in clip["keys"]:
        p = k["pose"]
        hdiff = p["head"][1] - p["pelvis"][1]
        lowest = min(v[1] for j, v in p.items()
                     if j not in ("fiL", "fiR", "toL", "toR"))
        if hdiff > 0.3:
            mf = min(p["ftL"][1], p["ftR"][1])
            shift = max(-(mf - 0.05), -(lowest - 0.05))
        else:
            shift = 0.0
        offsets.append(min(shift, 0.0))
    offsets = prep.smooth_offsets(offsets)
    for i in range(n):
        if i <= end:
            pass
        elif i <= end + 3:
            offsets[i] *= 1.0 - (i - end) / 4.0
        else:
            offsets[i] = 0.0
    for i, k in enumerate(clip["keys"]):
        lowest = min(v[1] for j, v in k["pose"].items()
                     if j not in ("fiL", "fiR", "toL", "toR"))
        offsets[i] = max(offsets[i], -(lowest - 0.02))
    n_float = sum(1 for o in offsets if o < -0.05)
    return offsets, (f"p2-ground (windowed f0-{end}): {n_float}/{n} keys "
                     f"lowered, max {min(offsets):+.2f}")


def throw_lift_generic(clip, lift, move, action_end=None):
    """v12 relative throw lift with a CORRECTED flip-window detector.

    The lane's detector takes the first hdiff < 0.55 crossing as the
    flip start — which misfires when P2 does not start upright: a
    prone splash target (hdiff ~0 throughout) gets a "flip" spanning
    the whole clip and is floated a metre; a crouch-start rana gets a
    window covering the standing phase and is dragged down to the lift
    curve. The flip must start FROM an upright pose: anchor on the
    inversion (first hdiff < -0.55), walk back to the last upright
    frame (hdiff > 0.55); if no upright frame precedes the inversion,
    that inversion is not a flippable throw (pickup from the mat,
    prone target) — try the next inversion. No inversion with an
    upright start => no lift.

    Also: the Type B fall blends toward the LANDING height
    (s[slam][0]), not the per-frame clip height — the raw clip's
    pelvis falls off a cliff at the slam frame (heuristic rule
    switch), so blending toward s[i][0] keeps the target high until
    the last frame and preserves a ~0.8 m teleport. Blending toward
    the landing height creates the 6-frame fall the lane intended.

    For the German (upright start, Type A) this is identical to
    throw_lift_v12 — the validation gate is unaffected."""
    s = prep.series(clip)
    n = len(s)
    if action_end is None:
        action_end = n - 1
    flip_start = flip_end = None
    i = 0
    while i < n:
        if s[i][1] < -0.55:
            # inversion at i: walk back to the last upright frame
            up = None
            for j in range(i - 1, -1, -1):
                if s[j][1] > 0.55:
                    up = j
                    break
                if s[j][1] < -0.55:
                    break  # previous inversion: no upright between
            if up is not None:
                flip_start = up + 1
                flip_end = i
                break
            i += 1
        else:
            i += 1
    if flip_start is None or flip_end is None:
        return [0.0] * n, f"{move}: no flip window found, no lift applied"
    # AIRBORNE GUARD: a real flip leaves the mat — the lowest joint must
    # rise above 0.15 m somewhere in the window. A deep double-over
    # (kitchen sink: head below pelvis, feet planted) inverts hdiff
    # without leaving the ground and must NOT be lifted.
    airborne = max(s[i][2] for i in range(flip_start, flip_end + 1))
    if airborne <= 0.15:
        return [0.0] * n, (f"{move}: flip window {flip_start}-{flip_end} "
                           f"rejected — feet stay planted (lowest joint "
                           f"max {airborne:.2f} m; a bend, not a flip)")
    # DRAG GUARD: the lift exists because the heuristic DRAGS the body
    # to the mat at the horizontal moment. If the clip's pelvis is
    # already held at the REST height through the window (median ~pin
    # value — the pin artifact firing on a bent-double body, whose
    # |hdiff| > 0.3 trips the "upright" rule), there is no drag to fix
    # and lifting would float the body. True flips have a LOW median
    # pelvis in the window (German apex 0.09, scoop 0.23, gorilla 0.22).
    import statistics
    med_pel = statistics.median(s[i][0]
                                for i in range(flip_start, flip_end + 1))
    if med_pel > 0.9:
        return [0.0] * n, (f"{move}: flip window {flip_start}-{flip_end} "
                           f"rejected — pelvis already held high "
                           f"(median {med_pel:.2f} m; pin artifact, "
                           f"no drag to fix)")
    apex = min(range(flip_start, flip_end + 1),
               key=lambda i: abs(s[i][1]))
    slam = next((i for i in range(flip_end, action_end + 1)
                 if s[i][0] < 0.65 and s[i][2] <= 0.05), None)
    base = s[flip_start][0]
    end_h = s[flip_end][0]
    peak = base + lift
    offsets = [0.0] * n
    if slam is None:
        for i in range(flip_start, flip_end + 1):
            if i <= apex:
                tgt = base + (peak - base) * prep.smoothstep(
                    flip_start, apex, i)
            else:
                tgt = peak - (peak - end_h) * prep.smoothstep(
                    apex, flip_end, i)
            offsets[i] = tgt - s[i][0]
        kind = "A flip-to-pin"
    else:
        land_h = s[slam][0]
        for i in range(flip_start, slam + 1):
            if i <= flip_end:
                tgt = base + (peak - base) * prep.smoothstep(
                    flip_start, flip_end, i)
            elif i < slam:
                tgt = peak
            else:
                tgt = land_h
            if slam - 6 <= i < slam:
                w = prep.smoothstep(slam - 6, slam, i)
                tgt = peak * (1 - w) + land_h * w
            offsets[i] = tgt - s[i][0]
        kind = "B carry-and-slam"
    log = (f"{move}: {kind} (generic base={base:.2f} lift={lift:.2f} "
           f"peak={peak:.2f}) flip {flip_start}-{flip_end} apex f{apex} "
           f"(clip pel {s[apex][0]:.2f} -> {peak:.2f}) slam f{slam} "
           f"max_offset {max(offsets):+.2f}")
    return offsets, log


def _lowest_non_tip(key):
    return min(v[1] for j, v in key["pose"].items()
               if j not in ("fiL", "fiR", "toL", "toR"))


def ground_attacker_gated(clip):
    """REMOVED in v4: the airborne gate (skip grounding where the
    lowest joint is above 0.3 m) does not work for P1 — the v1 pelvis
    pin lifts a SQUATTING attacker's feet to 0.5-0.94 m (last_ride P1:
    167-frame run, max 0.94), which is indistinguishable from airtime
    in the raw clip. The gate skipped grounding for 175/214 frames of
    the Last Ride P1, leaving the squat floating. The lane's ungated
    ground_attacker is correct for all grounded P1s; genuinely
    airborne P1s (dives, the huracanrana rope-ride) skip grounding
    entirely via the job's dive flag instead. This function is kept
    as a plain alias so prep_generic needs no change."""
    return prep.ground_attacker(clip)


def detect_pop_spans(keys, thresh=POP_GATE_M):
    """Auto-detect pelvis-height pop spans by PROXIMITY pairing: the
    closest pair of opposite-sign steps > thresh forms a span first
    (a pin blip's two edges are adjacent; greedy forward pairing
    mis-groups them with distant steps — e.g. pearl harbor's f382
    belongs with f385, not f355). Returns ([(lo, hi)] spans,
    [(index, step)] unpaired steps). Every step is either a span
    boundary or unpaired — none is silently dropped (the v2 pairing
    bug left hurricanrana P2's 0.93 m step unflagged)."""
    py = [k["pose"]["pelvis"][1] for k in keys]
    steps = []  # (index, signed step)
    for i in range(1, len(py)):
        d = py[i] - py[i - 1]
        if abs(d) > thresh:
            steps.append((i, d))
    remaining = list(steps)
    spans = []
    while True:
        best = None
        for a in range(len(remaining)):
            for b in range(a + 1, len(remaining)):
                i1, d1 = remaining[a]
                i2, d2 = remaining[b]
                if (d1 > 0) == (d2 > 0):
                    continue
                dist = i2 - i1
                if best is None or dist < best[0]:
                    best = (dist, a, b)
        if best is None:
            break
        _, a, b = best
        i1, _ = remaining[a]
        i2, _ = remaining[b]
        spans.append((i1, i2 - 1))
        del remaining[b]
        del remaining[a]
    spans.sort()
    return spans, [(i, round(d, 3)) for i, d in remaining]


def _is_pin_plateau(keys, lo, hi):
    """Is the span interior a heuristic PIN plateau (pelvis stuck at
    the REST height while the pose says otherwise — the German's
    release-phase plateau)? A real dip (P1 on the mat, pelvis ~0.2)
    or real airtime is NOT a pin plateau and must not be flattened.
    Test: the interior median pelvis is within 0.05 m of REST_PELVIS."""
    import statistics
    pel = [keys[i]["pose"]["pelvis"][1] for i in range(lo, hi + 1)]
    if not pel:
        return False
    return abs(statistics.median(pel) - REST_PELVIS) <= 0.05


def _is_teleport(py, i, thresh=POP_GATE_M):
    """A step at i is a TELEPORT (heuristic rule-switch jump) if it is
    large and the pelvis is flat on both sides — a jump between two
    plateaus. A sustained multi-frame fall/rise (consecutive moving
    steps) is real fast motion, not a pop."""
    if abs(py[i] - py[i - 1]) <= thresh:
        return False
    before = abs(py[i - 1] - py[i - 2]) if i >= 2 else 0.0
    after = abs(py[i + 1] - py[i]) if i + 1 < len(py) else 0.0
    return before < 0.10 and after < 0.10


def _spread_cliff(keys, i, direction):
    """Spread a single-frame cliff over neighbouring frames (smoothstep
    fall/rise): a DOWNWARD cliff at i (pelvis teleports down) is spread
    over the 6 preceding frames (the fall); an UPWARD cliff is spread
    over the 12 following frames (a lift/climb is slower than a fall).
    Pure vertical translation, same method family as fix_span."""
    py = [k["pose"]["pelvis"][1] for k in keys]
    n = len(keys)
    if direction < 0:
        lo = max(0, i - 6)
        y0 = py[lo - 1] if lo > 0 else py[lo]
        y1 = py[i]
        span = list(range(lo, i))
    else:
        hi = min(n - 1, i + 12)
        y0 = py[i - 1]
        y1 = py[hi + 1] if hi + 1 < n else py[hi]
        span = list(range(i, hi + 1))
    if not span:
        return None
    m = len(span)
    for k_i, f in enumerate(span):
        t = (k_i + 1) / (m + 1)
        target = y0 + (y1 - y0) * popfix.smoothstep(t)
        dy = target - keys[f]["pose"]["pelvis"][1]
        for j in keys[f]["pose"]:
            keys[f]["pose"][j][1] += dy
    return {"cliff_at": i, "spread": [span[0], span[-1]],
            "anchor_lo": round(y0, 3), "anchor_hi": round(y1, 3)}


def generic_popfix(clip, name):
    """Generic pop gate: fix auto-detected spans + cliffs, floor safety,
    report. Per span: a PIN plateau (interior median pelvis at the REST
    height) gets the lane's fix_span interpolation; anything else (a
    real dip, real airtime) keeps its interior and gets its two
    boundary steps cliff-spread instead. A span fix is REVERTED if it
    would sink the body (any frame in the span ends up with a joint
    more than 0.30 m under the mat — the anchors were wrong, not the
    plateau), and its boundaries fall back to the cliff fix.
    Unpaired steps: cliffs (teleports with flat sides) get spread;
    sustained fast motion is left alone and flagged. Returns
    (log lines, fixed_spans, flagged_steps, max_step_after)."""
    keys = clip["keys"]
    before = popfix.max_step(keys)
    spans, unpaired = detect_pop_spans(keys)
    fixed = []
    reverted = []

    def cliff_fix_step(i):
        py = [k["pose"]["pelvis"][1] for k in keys]
        if i < 1 or i >= len(py):
            return False
        d = py[i] - py[i - 1]
        if abs(d) <= POP_GATE_M:
            return False
        res = _spread_cliff(keys, i, -1 if d < 0 else 1)
        if res:
            fixed.append({"cliff": res})
            return True
        return False

    for (lo, hi) in spans:
        if not _is_pin_plateau(keys, lo, hi):
            # Real interior (dip / airtime): spread the boundary steps.
            cliff_fix_step(lo)
            cliff_fix_step(hi + 1)
            fixed.append({"span_as_cliffs": [lo, hi]})
            continue
        saved = copy.deepcopy(keys[lo - 1:hi + 2])
        y0 = keys[lo - 1]["pose"]["pelvis"][1]
        y1 = keys[hi + 1]["pose"]["pelvis"][1]
        popfix.fix_span(keys, lo, hi, y0, y1)
        worst_pen = min(_lowest_non_tip(k) for k in keys[lo:hi + 1])
        if worst_pen < -0.30:
            keys[lo - 1:hi + 2] = saved
            reverted.append({"span": [lo, hi],
                             "reason": f"fix would sink body "
                                       f"{worst_pen:.2f} m under mat"})
            cliff_fix_step(lo)
            cliff_fix_step(hi + 1)
        else:
            fixed.append({"span": [lo, hi], "anchor_lo": round(y0, 3),
                          "anchor_hi": round(y1, 3),
                          "long_span": (hi - lo + 1) > 30})
    py = [k["pose"]["pelvis"][1] for k in keys]
    flagged = []
    for (i, d) in unpaired:
        if _is_teleport(py, i):
            res = _spread_cliff(keys, i, -1 if d < 0 else 1)
            if res:
                fixed.append({"cliff": res})
                py = [k["pose"]["pelvis"][1] for k in keys]
            else:
                flagged.append((i, d))
        else:
            flagged.append((i, d))
    lifted = popfix.floor_safety(keys)
    after = popfix.max_step(keys)
    logs = [f"{name}: max pelvis step {before[0]:.3f} (f{before[1]}) -> "
            f"{after[0]:.3f} (f{after[1]}); fixed spans {fixed}; "
            f"reverted {reverted}; flagged {flagged}; "
            f"floor lifts max "
            f"{max([v for _, v in lifted], default=0.0):.3f}"]
    return logs, fixed, flagged, after[0]


def prep_generic(clip, side, name, dive, action_end):
    """Generic prep for one side of a chained/single clip. Returns logs."""
    logs = []
    if side == "P1":
        if dive:
            logs.append(f"{name} P1: dive — ground_attacker SKIPPED "
                        f"(aerial; must not flatten the jump arc)")
        else:
            offs, log = ground_attacker_gated(clip)
            prep.apply_offset(clip, offs)
            logs.append(f"{name} P1: {log}")
    else:
        offs, log = p2_ground(clip)
        prep.apply_offset(clip, offs)
        logs.append(f"{name} P2: {log}")
        loffs, llog = throw_lift_generic(
            clip, chain_prep.THROW_LIFT_M, name, action_end)
        prep.apply_offset(clip, loffs)
        logs.append(f"{name} P2: {llog}")
    return logs


def process_job(job, outdir):
    """Run one chain/prep job. Returns a report dict."""
    clip_id = job["clip"]
    mode = job["mode"]
    dive = job.get("dive", False)
    report = {"clip": clip_id, "mode": mode, "logs": [], "rebases": {},
              "pop": {}, "max_pelvis_step": {}}
    clips = {}
    bounds = {}
    for side in ("P1", "P2"):
        paths = job.get(side.lower())
        if not paths:
            continue
        if mode == "german":
            # EXACT lane path: the lane's own chain_v11.
            c, b = chain_prep.chain_v11(paths)
            reb = []
        elif mode == "generic":
            c, b, reb = chain_general(paths)
        else:  # single: one clip per side, no chaining
            assert len(paths) == 1, f"single mode needs 1 {side} file"
            c = load_clip(paths[0])
            b = [(os.path.basename(paths[0]), 0, len(c["keys"]) - 1)]
            reb = []
        clips[side] = c
        bounds[side] = b
        report["rebases"][side] = reb
    # action_end: end of the action phase (P2 throw-lift slam window).
    if mode == "german":
        action_end = bounds["P2"][0][2]  # end of phase 1 (lane's rule)
    elif mode == "generic":
        # action_phase_p2 = the action phase's index within P2's OWN
        # phase list (P2 skips P1-only setup phases, so the full-list
        # index would overrun P2's bounds — the kitchen_sink crash).
        ap = min(job.get("action_phase_p2", 0), len(bounds["P2"]) - 1)
        action_end = bounds["P2"][ap][2]
    else:
        action_end = len(clips["P2"]["keys"]) - 1 if "P2" in clips else 0
    if mode == "german":
        # EXACT lane prep.
        for side, c in clips.items():
            if side == "P2":
                offsets, logs = chain_prep.p2_prep(c, action_end)
            else:
                offsets, log = prep.ground_attacker(c)
                logs = [f"german_suplex P1: {log}"]
                prep.apply_offset(c, offsets)
            report["logs"].extend(logs)
            c["_prep"] = {"move": "german_suplex", "side": side,
                          "phases": GERMAN_PHASES,
                          "offsets_max": round(max(offsets), 3),
                          "offsets_min": round(min(offsets), 3)}
        shift, info = chain_prep.fit_p2_root(clips["P1"], clips["P2"])
        report["logs"].append(f"P2 root-shift fit: {info}")
        chain_prep.apply_p2_shift(clips["P2"], shift)
        clips["P2"]["_prep"]["root_shift_fit"] = info
        lifts, max_lift = chain_prep.apply_pair_lift(clips["P1"],
                                                     clips["P2"])
        report["logs"].append(f"pair lift: max {max_lift:.3f} m")
        # EXACT lane popfix (mixamo spans).
        for side, c in clips.items():
            name = f"german_suplex__full__{side}.json"
            spans = popfix.SPANS["mixamo"][name]
            keys = c["keys"]
            before = popfix.max_step(keys)
            for (lo, hi, a0, a1) in spans:
                popfix.fix_span(keys, lo, hi, a0, a1)
            lifted = popfix.floor_safety(keys)
            after = popfix.max_step(keys)
            c["_popfix"] = {"spans": spans, "floor_lifts": lifted,
                            "max_step_before": round(before[0], 3),
                            "max_step_after": round(after[0], 3)}
            report["logs"].append(
                f"{name}: popfix max step {before[0]:.3f} -> "
                f"{after[0]:.3f}; floor lifts {lifted}")
            report["max_pelvis_step"][side] = round(after[0], 3)
    else:
        # Generic prep per side.
        for side, c in clips.items():
            logs = prep_generic(c, side, clip_id, dive, action_end)
            report["logs"].extend(logs)
        if "P1" in clips and "P2" in clips:
            lifts, max_lift = chain_prep.apply_pair_lift(clips["P1"],
                                                         clips["P2"])
            report["logs"].append(f"pair lift: max {max_lift:.3f} m")
        for side, c in clips.items():
            logs, fixed, flagged, after = generic_popfix(
                c, f"{clip_id} {side}")
            report["logs"].extend(logs)
            report["pop"][side] = {"fixed": fixed, "flagged": flagged}
            report["max_pelvis_step"][side] = round(after, 3)
            c["_prep"] = {"move": clip_id, "side": side, "mode": mode,
                          "dive": dive,
                          "prep": "pins/chain_koc2.py generic: P1 "
                                  "ground_attacker (unless dive), P2 "
                                  "upright-only grounding + relative "
                                  "throw lift, pair lift, generic popfix",
                          "rebases": report["rebases"][side]}
    os.makedirs(outdir, exist_ok=True)
    for side, c in clips.items():
        out_name = f"{clip_id}__full__{side}.json"
        with open(os.path.join(outdir, out_name), "w") as f:
            json.dump(c, f)
        report.setdefault("outputs", {})[side] = os.path.join(
            outdir, out_name)
        s = prep.series(c)
        pel = [p for p, _, _ in s]
        report["logs"].append(
            f"{clip_id} {side}: {len(c['keys'])} keys, {c['dur']:.2f}s, "
            f"pelvis Y min {min(pel):.2f} max {max(pel):.2f} "
            f"start {pel[0]:.2f} end {pel[-1]:.2f}, "
            f"root {c['keys'][0]['root']} -> {c['keys'][-1]['root']}")
    return report


def compare_clips(mine_path, lane_path):
    """Max joint + root difference between two clips (same key count)."""
    a = load_clip(mine_path)
    b = load_clip(lane_path)
    if len(a["keys"]) != len(b["keys"]):
        return None, (f"key count differs: {len(a['keys'])} vs "
                      f"{len(b['keys'])}")
    mx = 0.0
    worst = None
    for i, (ka, kb) in enumerate(zip(a["keys"], b["keys"])):
        for j in ka["pose"]:
            d = math.dist(ka["pose"][j], kb["pose"][j])
            if d > mx:
                mx, worst = d, (i, j, "joint")
        dr = math.dist(ka["root"] + [0.0], kb["root"] + [0.0])
        if dr > mx:
            mx, worst = dr, (i, "root", "root")
    return mx, worst


def validate_german(outdir):
    """Chain the German phases (batch child's files) with german mode
    and compare against the lane's proven mixamo-fixed clips."""
    job = {"clip": "german_suplex", "mode": "german",
           "p1": [os.path.join(GERMAN_PHASE_DIR,
                               f"german_suplex__{ph}__P1.json")
                  for ph in GERMAN_PHASES],
           "p2": [os.path.join(GERMAN_PHASE_DIR,
                               f"german_suplex__{ph}__P2.json")
                  for ph in GERMAN_PHASES]}
    report = process_job(job, outdir)
    for lg in report["logs"]:
        print("  " + lg)
    results = {}
    for side in ("P1", "P2"):
        mine = os.path.join(outdir, f"german_suplex__full__{side}.json")
        lane = os.path.join(LANE_FIXED,
                            f"german_suplex__full__{side}.json")
        mx, worst = compare_clips(mine, lane)
        results[side] = {"max_diff_m": mx, "worst": worst}
        print(f"VALIDATE german {side}: max joint diff {mx} m "
              f"(worst {worst}) — gate <= 0.01 m: "
              f"{'PASS' if mx is not None and mx <= 0.01 else 'FAIL'}")
    ok = all(v["max_diff_m"] is not None and v["max_diff_m"] <= 0.01
             for v in results.values())
    return ok, report, results


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--validate-german", action="store_true")
    ap.add_argument("--jobs", default=None)
    ap.add_argument("--outdir", required=True)
    args = ap.parse_args()
    if args.validate_german:
        ok, report, results = validate_german(args.outdir)
        json.dump({"ok": ok, "results": {k: {"max_diff_m": v["max_diff_m"],
                                             "worst": str(v["worst"])}
                                         for k, v in results.items()},
                   "logs": report["logs"]},
                  open(os.path.join(WORK, "pins/logs/chain-validation.json"),
                       "w"), indent=1)
        print("CHAIN VALIDATION:", "PASS" if ok else "FAIL")
        sys.exit(0 if ok else 1)
    jobs = json.load(open(args.jobs))["jobs"]
    reports = []
    for job in jobs:
        print(f"--- {job['clip']} ({job['mode']})")
        try:
            rep = process_job(job, args.outdir)
        except Exception as e:
            import traceback
            traceback.print_exc()
            print(f"FAIL {job['clip']}: {e}")
            reports.append({"clip": job["clip"], "mode": job["mode"],
                            "error": str(e)})
            continue
        for lg in rep["logs"]:
            print("  " + lg)
        reports.append(rep)
    json.dump(reports, open(os.path.join(WORK, "pins/logs/chain-reports.json"),
                            "w"), indent=1)
    print(f"CHAIN DONE: {len([r for r in reports if 'error' not in r])} ok, "
          f"{len([r for r in reports if 'error' in r])} failed")


if __name__ == "__main__":
    main()
