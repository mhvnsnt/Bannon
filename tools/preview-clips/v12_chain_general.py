#!/usr/bin/env python3
"""Generalized v1.2 chain + prep for KoC2 preview clips.

Generalizes export/v12_chain_prep.py (German-specific: 3 phases,
GROUND_END=13, TAPER_END=16, FIT_FRAMES=10-13) to N phases / N slots,
reusing the German code's own functions wherever possible:

  * throw_lift_v12, fit_p2_root, apply_p2_shift, apply_pair_lift
    (imported from v12_chain_prep)
  * ground_attacker, apply_offset, series, smoothstep,
    frog_splash_height (imported from koc2_prep_v12)

Generalizations (each validated against the lane's chained German,
which this script must reproduce to ~0.0000 m):

  1. PHASES: from the map's p1_mvs/p2_mvs lists, chained in list order.
  2. P2 pre-flip grounding window: GROUND_END = flip_start+2,
     TAPER_END = flip_start+5 (German flip_start=11 -> 13/16, exact).
  3. FIT_FRAMES = [flip_start-1, flip_start+2] (German: 10-13, exact).
     The root-shift fit runs ONLY when the throw-lift gate passes.
  4. THROW LIFT GATE (probe-validated 2026-11-21): the lift fires only
     when (a) a flip window exists, (b) base (P2 pelvis at flip_start)
     >= 0.70 m (receiver standing, not already down — DDT_2's base is
     0.14), (c) P1's pelvis at flip_end >= 0.50 m (attacker not fallen
     — Original DDT's attacker is at 0.37), and (d) the move NAME is a
     lift/carry throw (LIFT_KEYWORDS; fisherman wins over the ddt veto).
     Physical signals alone do NOT separate throws from DDTs/strikes
     (lowest-joint and hand-contact overlap; see REPORT), so the name
     gate follows the v1 lane's precedent (7 named throws). Default is
     NO lift (a missing lift understates the arc; a wrong lift floats
     the receiver — the worse error).
  5. SEAM HANDLING: 6-motion moves have exact seams (root + pose gap
     ~0) and chain like the German (de-dup, no blend). Other
     multi-phase moves have discontinuous seams (measured: root gaps
     up to 2.0 m, pose gaps up to 1.7 m — the game blends these
     transitions). For discontinuous seams this script applies
     CUMULATIVE ROOT OFFSETTING (each phase's roots shift by the
     previous phase's end root — the standard relative-root-motion
     model; the German's offsets are ~0 so it is unaffected) plus an
     OVERLAP-ADD POSE BLEND (H=8 frames, smoothstep cross-fade of
     poses + roots across the seam). EXCEPTION: frog-splash-style
     climb->dive seams are receiver-framed (the dive starts above P2),
     so the dive is NOT offset — the seam is blended only.
  6. ODD-COUNT MOVES (P1 has one more phase than P2: the solo lead):
     P2's motion is authored in P2's LOCAL frame (P2 starts at [0,0]
     in the move frame), so P2's roots are RE-BASED to the grapple
     spot (P1's action-start root + grapple offset: wide-range
     hands-to-belly fit for throws, 0.35 m default otherwise), and P2
     is FRONT-PADDED with copies of its first key for the lead
     phase's length so the pair is time-aligned for the exporter
     (which pairs clips by index).
  7. DEGENERATE P2 (even multi-phase moves where a standing P2 starts
     within 0.15 m of P1's start): re-based the same way. A PRONE P2
     (pelvis < 0.7 at f0, e.g. STF/Camel on a downed opponent) is NOT
     degenerate — the overlap in XZ is the game's data.
  8. Frog-splash-style moves (phase labels contain climb/dive): P1
     gets frog_splash_height instead of ground_attacker (v1 rule).
     The label path is kept EXACT for the frog splash (the only
     labeled move); unlabeled diving moves use rule 9.
  9. GENERALIZED DIVE HEIGHT (2026-11-21): the v1.2 converter's
     pelvis heuristic caps at REST height (1.08 m), so EVERY diving
     move is ground-locked — P1 dives from the floor. Only the frog
     splash has climb/dive phase labels; the other 93 diving moves
     (diving senton/headbutt/moonsault/...) have generic labels.
     For a move whose NAME matches DIVE_KEYWORDS, the dive is
     detected from P1's SPINE TILT (neck-pelvis vs vertical):
     upright phases tilt <20 deg, the dive tilts >40 deg sustained
     (frog ph2 57 deg, senton ph3 61 deg, d-headbutt ph2 70 deg;
     verified on all three). The dive phase is receiver-framed
     (its roots are authored above P2 — same as the frog's dive)
     and P1 gets the frog profile shape with a 30-frame climb
     window before the tilt-detected dive start: smoothstep rise
     0 -> +1.6 m over the climb, hold at +1.6 through the dive,
     smoothstep fall to 0 over the last 10 frames before the
     landing (the EARLIER of the mat landing — first grounded
     pelvis<0.4 frame after the dive start — and the feet landing
     — tilt back under 40 deg for 5 frames; an avalanche thrower
     lands on their feet right after the throw and only drops to
     the mat much later, so feet-first avoids 140+ frames of
     floating). The climb start is NOT detectable from
     the data (standing and climbing-in-place look identical in
     root/tilt/hands/pelvis), so the fixed 30-frame window is a
     deliberate approximation: P1 is always at +1.6 for the dive
     and at 0 for the landing, and at most rises slightly early.
     The name gate is ESSENTIAL (a suplex bridge also tilts >40
     deg — without it the German would get a dive profile).
  10. AVALANCHE P2 CARRY: avalanche moves (24) put BOTH performers
      on the turnbuckle, but the converter ground-locks both and
      the throw-lift gate blocks the lift (no flip_end — P2 never
      fully inverts by the hdiff measure). The climb anchors on
      the FLIP START (P2 starts inverting = P1 starts lifting P2
      onto the turnbuckle) — NOT on P1's tilt, which fires when P1
      bends for the long carry, 200 frames before the throw. P1
      rises over [flip_start, flip_start+30], holds +1.6 through
      the carry, and falls at P1's landing (mat landing from the
      climb end, or feet landing from the tilt-based throw start —
      P1 is upright during the carry and would false-trigger a
      feet landing if searched from the climb end). P2 gets a
      CARRY profile on the same climb window: rise with P1, hold
      at +1.6 through the carry, fall to 0 over the last 10 frames
      before P2's SUSTAINED slam (first pelvis<0.4 frame whose
      15-frame mean stays <0.7 — the largest single-frame drop is
      usually a heuristic pop that returns to REST within 10
      frames, e.g. blue thunder's f350 dip; falls back to P1's
      landing if P2 never stays down). Applied after
      p2_prep_general, before the pair lift.

Inputs: per-move phase dirs from koc2_to_bannon_v12w.py --move
(converted/koc2-phases/<move_id>/), maps/koc2-map.json.
Outputs: converted/koc2-chained/<move_id>__full__P1/P2.json
(pre-popfix; popfix_general.py is the next stage).

Usage:
  python3 v12_chain_general.py --map maps/koc2-map.json
      --phases-dir converted/koc2-phases --outdir converted/koc2-chained
      [--moves <move_id,...> | --all] [--skip-existing]
      [--summary logs/koc2-chain-summary.json]
"""
import argparse
import copy
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "export"))
from koc2_prep_v12 import (apply_offset, frog_splash_height,  # noqa: E402
                           ground_attacker, series, smoothstep)
from v12_chain_prep import (apply_p2_shift, apply_pair_lift,  # noqa: E402
                            fit_p2_root, throw_lift_v12)

# --- throw-lift name gate (see module docstring rule 4) ---
LIFT_KEYWORDS = [
    "suplex", "powerbomb", "bodyslam", "body slam", "slam", "driver",
    "bomb", "brainbuster", "backdrop", "fisherman", "uranage",
    "northern lights", "spinebuster", "chokeslam", "piledriver",
    "tombstone", "emerald", "mountain", "snapmare", "gorilla",
    "backbreaker", "michinoku", "carry", "rack", "powerslam",
    "power slam", "fallaway", "death valley", "german",
]
# Vetoed even if a lift keyword matches (checked after fisherman).
NOLIFT_KEYWORDS = [
    "ddt", "stunner", "cutter", "facebuster", "face slam",
    "neckbreaker", "bulldog", "jawbreaker", "clothesline", "lariat",
    "dropkick", "dragon screw", "sleeper", "camel clutch", "stf",
]
THROW_LIFT_M = 0.50
BASE_MIN_M = 0.70      # P2 pelvis at flip_start must be standing height
P1_PELVIS_MIN_M = 0.50  # attacker must not have fallen by flip_end
BLEND_H = 8            # overlap-add blend half-window (frames)
SEAM_ROOT_EPS = 1e-3   # below this, a seam is continuous (German path)
SEAM_POSE_EPS = 0.01
DEFAULT_GRAPPLE_M = 0.35
DEGENERATE_DIST_M = 0.15
WIDE_FIT_DX = (0.15, 0.65)
WIDE_FIT_DZ = (-0.15, 0.15)

# --- generalized dive height (see module docstring rules 9-10) ---
DIVE_KEYWORDS = [
    "diving", "d. ", "moonsault", "splash", "senton", "springboard",
    "shooting star", "phoenix", "450", "630", "corkscrew", "swanton",
    "frog", "avalanche", "top rope", "2nd",
]
DIVE_TILT_DEG = 40.0    # spine tilt above this = airborne/horizontal
DIVE_TILT_MIN_F = 10    # tilt must stay above threshold this long
DIVE_CLIMB_F = 30       # climb window before the dive start (frames)
DIVE_PEAK_M = 1.6       # top-rope pelvis offset (lane's frog value)
DIVE_FALL_F = 10        # fall window before the landing (frames)
SLAM_MIN_DROP_M = 0.30  # min P2 pelvis drop to count as an avalanche slam


def spine_tilt_series(clip):
    """Per-frame spine tilt in degrees (neck-pelvis vs vertical).
    Upright ~0-20 deg; horizontal/diving ~60-90 deg."""
    out = []
    for k in clip["keys"]:
        p = k["pose"]
        v = np.array(p["neck"], dtype=float) - np.array(p["pelvis"],
                                                        dtype=float)
        n = float(np.linalg.norm(v))
        if n < 1e-6:
            out.append(0.0)
        else:
            out.append(float(np.degrees(np.arccos(
                np.clip(v[1] / n, -1.0, 1.0)))))
    return out


def phase_mean_tilt(phase_clip):
    """Mean spine tilt over one phase clip (dive-phase detection)."""
    t = spine_tilt_series(phase_clip)
    return float(np.mean(t)) if t else 0.0


def name_says_dive(name):
    low = name.lower()
    for kw in DIVE_KEYWORDS:
        if kw in low:
            return True, kw
    return False, None


def detect_dive_start(clip):
    """First frame where the spine tilt exceeds DIVE_TILT_DEG and
    stays above it for DIVE_TILT_MIN_F frames (a sustained dive,
    not a transient bend). None if no sustained tilt."""
    tilt = spine_tilt_series(clip)
    n = len(tilt)
    for i in range(10, n - DIVE_TILT_MIN_F):
        if all(t > DIVE_TILT_DEG for t in tilt[i:i + DIVE_TILT_MIN_F]):
            return i
    return None


def detect_landing(clip, dive_start, feet_start=None, want_feet=True):
    """P1's landing frame after dive_start: the EARLIER of (a) the
    first frame with pelvis < 0.4 m and grounded (lowest joint <=
    0.05) — P1 hits the mat, and (b) the first frame where the tilt
    returns below 40 deg for 5 sustained frames (landed on feet —
    the pelvis never drops). Taking the earlier is correct for both
    shapes: a dive onto a prone P2 hits the mat long before P1 gets
    up again (mat wins), while an avalanche thrower lands on their
    feet right after the throw and only drops to the mat much later
    for the cover (feet wins — without this, P1 would float at +1.6
    for 140+ frames after P2 already slammed). feet_start: the
    frame the feet search starts from (default: dive_start — for
    avalanches, pass the tilt-based throw start, since P1 is
    upright during the long carry and would false-trigger a feet
    landing if searched from the climb end). want_feet=False skips
    the feet search (no throw detected). Fallback: dive_start + 60
    (a 1 s dive, capped). Returns (frame, method)."""
    s = series(clip)
    tilt = spine_tilt_series(clip)
    n = len(s)
    mat = next((i for i in range(dive_start, n)
                if s[i][0] < 0.4 and s[i][2] <= 0.05), None)
    feet = None
    if want_feet:
        f0 = (dive_start if feet_start is None else feet_start)
        f0 += DIVE_TILT_MIN_F
        for i in range(f0, n - 5):
            if all(t < DIVE_TILT_DEG for t in tilt[i:i + 5]):
                feet = i
                break
    cands = [(f, m) for f, m in ((mat, "mat"), (feet, "feet"))
             if f is not None]
    if cands:
        return min(cands)
    return min(dive_start + 60, n - 1), "cap"


def dive_height_profile(n, climb_start, dive_start, landing,
                        peak=DIVE_PEAK_M):
    """Frog-profile shape with explicit frame windows: smoothstep
    rise 0 -> peak over [climb_start, dive_start], hold at peak
    until DIVE_FALL_F frames before the landing, smoothstep fall
    to 0 at the landing, 0 after."""
    offs = [0.0] * n
    spread_end = max(dive_start, landing - DIVE_FALL_F)
    for i in range(n):
        if i < climb_start:
            offs[i] = 0.0
        elif i <= dive_start:
            if dive_start > climb_start:
                offs[i] = peak * smoothstep(climb_start, dive_start, i)
            else:
                offs[i] = peak
        elif i <= spread_end:
            offs[i] = peak
        elif i <= landing:
            if landing > spread_end:
                offs[i] = peak * (1.0 - smoothstep(spread_end, landing, i))
            else:
                offs[i] = 0.0
        else:
            offs[i] = 0.0
    return offs


def detect_slam(clip, throw_start):
    """P2's slam frame: the largest single-frame pelvis drop at/after
    throw_start. Returns (frame, drop_m) or (None, 0.0). NOTE: the
    largest drop is often a HEURISTIC POP (a spike that returns to
    REST within 10 frames), not the real slam — prefer
    detect_slam_sustained for the avalanche carry."""
    pel = [k["pose"]["pelvis"][1] for k in clip["keys"]]
    best_i, best_d = None, 0.0
    for i in range(max(1, throw_start), len(pel)):
        d = pel[i - 1] - pel[i]
        if d > best_d:
            best_d, best_i = d, i
    return best_i, best_d


def detect_slam_sustained(clip, start, low=0.4, mean_max=0.7, win=15,
                          pop_max=0.8):
    """P2's REAL slam: the first frame at/after start where the pelvis
    drops below `low` AND stays down — the mean pelvis over the next
    `win` frames is below `mean_max` AND the max never pops back above
    `pop_max`. The max condition is what rejects heuristic pops: an
    oscillating pop (blue thunder's f350 dip, cross-armbar's f87 dip)
    has a low MEAN but pops back to REST (1.08) inside the window, so
    it fails; a real slam stays down. Returns (frame, drop_m) or
    (None, 0.0)."""
    pel = [k["pose"]["pelvis"][1] for k in clip["keys"]]
    n = len(pel)
    for i in range(max(1, start), n - win):
        if pel[i] < low:
            window = pel[i:i + win]
            if (sum(window) / len(window) < mean_max
                    and max(window) < pop_max):
                return i, pel[i - 1] - pel[i]
    return None, 0.0
MIN_PELVIS_DIST_M = 0.25


def detect_flip(clip):
    """(flip_start, flip_end) via the hdiff thresholds (same as
    throw_lift_v12), or (None, None)."""
    s = series(clip)
    n = len(s)
    fs = next((i for i in range(n) if s[i][1] < 0.55), None)
    fe = None
    if fs is not None:
        fe = next((i for i in range(fs, n) if s[i][1] < -0.55), None)
    return fs, fe


def name_says_throw(name):
    low = name.lower()
    if "fisherman" in low:
        return True, "fisherman carry (wins over ddt veto)"
    for kw in NOLIFT_KEYWORDS:
        if kw in low:
            return False, f"veto keyword '{kw}'"
    for kw in LIFT_KEYWORDS:
        if kw in low:
            return True, f"lift keyword '{kw}'"
    return False, "no lift keyword (conservative default)"


def lift_gate(move_id, name, p1_clip, p2_clip, fs, fe):
    """Decide whether the relative throw lift applies. Returns
    (apply, reason)."""
    if fs is None or fe is None:
        return False, "no flip window"
    s2 = series(p2_clip)
    base = s2[fs][0]
    if base < BASE_MIN_M:
        return False, f"base pelvis {base:.2f} < {BASE_MIN_M} (receiver down)"
    s1 = series(p1_clip)
    p1_pel = s1[min(fe, len(s1) - 1)][0]
    if p1_pel < P1_PELVIS_MIN_M:
        return False, (f"P1 pelvis at flip_end {p1_pel:.2f} < "
                       f"{P1_PELVIS_MIN_M} (attacker fallen)")
    ok, why = name_says_throw(name)
    if not ok:
        return False, f"name gate: {why}"
    return True, f"name gate: {why}; base {base:.2f}, P1 pel {p1_pel:.2f}"


def seam_gaps(prev_key, next_key):
    """(root gap, max pose-joint gap) between two seam keys."""
    rg = (abs(prev_key["root"][0] - next_key["root"][0])
          + abs(prev_key["root"][1] - next_key["root"][1]))
    pg = max(float(np.max(np.abs(np.array(prev_key["pose"][j])
                                 - np.array(next_key["pose"][j]))))
             for j in prev_key["pose"])
    return rg, pg


def chain_side(phase_clips, phase_labels, move_id, side,
               receiver_framed_seams=frozenset()):
    """Chain one side's phase clips in list order.

    Continuous seams (root gap < 1e-3 and pose gap < 0.01): the
    German path — drop the next phase's first key (seam de-dup).
    Discontinuous seams: cumulative root offsetting (the next phase's
    roots shift by the seam gap so the chain is root-continuous) +
    overlap-add pose/root blend over BLEND_H frames. Seams in
    receiver_framed_seams (by phase index of the FOLLOWING phase) are
    blended WITHOUT offsetting (frog-splash dive).
    Returns (clip, bounds, seam_log)."""
    keys = []
    meta = None
    bounds = []  # (label, start, end) inclusive; a blended seam's window
    # belongs to BOTH adjacent phases (bounds overlap by h there).
    seam_log = []
    # Timing replicates chain_v11 EXACTLY (t_off accumulation, so a
    # de-dup seam leaves the dropped key's 1/60 s slot empty — the
    # lane's German dur is 2.7168, not 161/60). Blend seams keep A's
    # time slots for the blended window; B's tail continues from
    # there (the blend is a cross-fade in time, not added time).
    t_off = 0.0
    for pi, (d, label) in enumerate(zip(phase_clips, phase_labels)):
        if meta is None:
            meta = {k: v for k, v in d.items() if k not in ("keys", "dur")}
            meta["_chained_from"] = []
        meta["_chained_from"].append(label)
        ks = [copy.deepcopy(k) for k in d["keys"]]
        if not keys:
            for k in ks:
                k["t"] = round(k["t"] + t_off, 4)
            keys.extend(ks)
            bounds.append((label, 0, len(keys) - 1))
            t_off = keys[-1]["t"] + (1.0 / 60.0)
            continue
        prev = keys[-1]
        rg, pg = seam_gaps(prev, ks[0])
        if rg < SEAM_ROOT_EPS and pg < SEAM_POSE_EPS:
            start = len(keys)
            for k in ks[1:]:
                k["t"] = round(k["t"] + t_off, 4)
            keys.extend(ks[1:])  # German path: seam de-dup
            bounds.append((label, start, len(keys) - 1))
            t_off = keys[-1]["t"] + (1.0 / 60.0)
            seam_log.append({"phase": label, "root_gap": round(rg, 4),
                             "pose_gap": round(pg, 4), "action": "dedup"})
            continue
        offset = None
        if pi not in receiver_framed_seams:
            # cumulative root offsetting
            offset = [prev["root"][0] - ks[0]["root"][0],
                      prev["root"][1] - ks[0]["root"][1]]
            for k in ks:
                k["root"][0] = round(k["root"][0] + offset[0], 4)
                k["root"][1] = round(k["root"][1] + offset[1], 4)
        # overlap-add blend over h frames straddling the seam
        h = min(BLEND_H, len(keys), len(ks))
        start = len(keys) - h  # blended window start
        blended = []
        for j in range(h):
            w = smoothstep(0, h - 1, j) if h > 1 else 1.0
            ka = keys[len(keys) - h + j]
            kb = ks[j]
            pose = {jj: [round((1 - w) * a + w * b, 4)
                         for a, b in zip(ka["pose"][jj], kb["pose"][jj])]
                    for jj in ka["pose"]}
            root = [round((1 - w) * ka["root"][0] + w * kb["root"][0], 4),
                    round((1 - w) * ka["root"][1] + w * kb["root"][1], 4)]
            blended.append({"t": ka["t"], "pose": pose, "root": root})
        keys = keys[:len(keys) - h] + blended
        # B's tail continues from the last blended key's slot
        t_off_b = keys[-1]["t"] + (1.0 / 60.0) - ks[h]["t"]
        for k in ks[h:]:
            k["t"] = round(k["t"] + t_off_b, 4)
        keys.extend(ks[h:])
        t_off = keys[-1]["t"] + (1.0 / 60.0)
        # the previous phase's end extends through the blend window
        plabel, pstart, _ = bounds[-1]
        bounds[-1] = (plabel, pstart, start + h - 1)
        bounds.append((label, start, len(keys) - 1))
        seam_log.append({"phase": label, "root_gap": round(rg, 4),
                         "pose_gap": round(pg, 4),
                         "action": ("blend-only (receiver-framed)"
                                    if offset is None else
                                    "offset+blend"),
                         "root_offset": ([round(o, 3) for o in offset]
                                         if offset else None),
                         "blend_h": h})
    out = {"dur": round(keys[-1]["t"] + (1.0 / 60.0), 4), "keys": keys}
    out.update(meta)
    return out, bounds, seam_log


def pad_front(clip, n):
    """Prepend n copies of the first key (P2 waits during P1's lead).
    Pad keys take t = 0..(n-1)/60; the original keys shift by n/60
    (their internal seam gaps are preserved)."""
    if n <= 0:
        return clip
    first = copy.deepcopy(clip["keys"][0])
    pad = []
    for i in range(n):
        k = copy.deepcopy(first)
        k["t"] = round(i / 60.0, 4)
        pad.append(k)
    shift = n / 60.0
    for k in clip["keys"]:
        k["t"] = round(k["t"] + shift, 4)
    clip["keys"] = pad + clip["keys"]
    clip["dur"] = round(clip["keys"][-1]["t"] + (1.0 / 60.0), 4)
    return clip


def fit_p2_root_wide(clip1, clip2, frames):
    """Wide-range hands-to-belly fit for a degenerate P2 start:
    search dx in [0.15, 0.65], dz in [-0.15, 0.15], rejecting shifts
    that put the pelvises closer than 0.25 m. Returns (shift, info)."""
    w1 = []
    for k in clip1["keys"]:
        r = np.array([k["root"][0], 0.0, k["root"][1]])
        w1.append({j: np.array(p) + r for j, p in k["pose"].items()})
    p2 = [k["pose"] for k in clip2["keys"]]
    r2 = [np.array([k["root"][0], 0.0, k["root"][1]])
          for k in clip2["keys"]]

    def cost(dx, dz):
        shift = np.array([dx, 0.0, dz])
        tot = 0.0
        for f in frames:
            f = min(f, len(w1) - 1, len(p2) - 1)
            waist = ((np.array(p2[f]["pelvis"]) + r2[f] + shift)
                     + (np.array(p2[f]["spineLow"]) + r2[f] + shift)) / 2
            belly = waist + np.array([0.12, 0.0, 0.0])
            # pelvis-distance guard
            pel_dist = float(np.linalg.norm(
                (np.array(p2[f]["pelvis"]) + r2[f] + shift)
                - w1[f]["pelvis"]))
            if pel_dist < MIN_PELVIS_DIST_M:
                return float("inf")
            for h in ("haL", "haR"):
                tot += float(np.sum((w1[f][h] - belly) ** 2))
        return tot

    best, best_c = (DEFAULT_GRAPPLE_M, 0.0), cost(DEFAULT_GRAPPLE_M, 0.0)
    for dx in np.arange(WIDE_FIT_DX[0], WIDE_FIT_DX[1] + 0.001, 0.01):
        for dz in np.arange(WIDE_FIT_DZ[0], WIDE_FIT_DZ[1] + 0.001, 0.01):
            c = cost(dx, dz)
            if c < best_c:
                best_c, best = c, (round(float(dx), 3), round(float(dz), 3))
    return best, {"shift_m": list(best), "cost_at_fit": float(best_c),
                  "cost_at_default": float(cost(DEFAULT_GRAPPLE_M, 0.0))}


def p2_prep_general(clip, move, action_end, fs, fe, do_lift):
    """P2 prep: pre-flip grounding (tapered) + optional relative throw
    lift. Grounding window from flip_start (German: fs=11 -> 13/16).
    Without a flip window (or without the lift gate), the whole clip
    gets ground_attacker. Returns (offsets, logs)."""
    logs = []
    if fs is None:
        offsets, log = ground_attacker(clip)
        apply_offset(clip, offsets)
        logs.append(f"P2 ground-attacker (no flip window): {log}")
        return offsets, logs
    ground_end = fs + 2
    taper_end = fs + 5
    goffs, glog = ground_attacker(clip)
    logs.append(f"pre-flip grounding: {glog}")
    for i in range(len(goffs)):
        if i <= ground_end:
            pass
        elif i <= taper_end:
            w = 1.0 - (i - ground_end) / (taper_end - ground_end + 1)
            goffs[i] *= w
        else:
            goffs[i] = 0.0
    apply_offset(clip, goffs)
    loffs = [0.0] * len(goffs)
    if do_lift:
        loffs, llog = throw_lift_v12(clip, THROW_LIFT_M, move, action_end)
        logs.append(llog)
        apply_offset(clip, loffs)
    else:
        logs.append("throw lift skipped (gate closed)")
    total = [g + l for g, l in zip(goffs, loffs)]
    return total, logs


def load_phase_clips(phases_dir, move_id, mvs_list):
    """Load a move's phase clips by MVS id (via each file's
    _koc2.mvs_file — robust to the 6-motion phase filenames)."""
    d = os.path.join(phases_dir, move_id)
    by_mvs = {}
    for fn in sorted(os.listdir(d)):
        if not fn.endswith(".json"):
            continue
        with open(os.path.join(d, fn)) as f:
            c = json.load(f)
        by_mvs[c["_koc2"]["mvs_file"]] = c
    out = []
    for mid in mvs_list:
        if mid not in by_mvs:
            raise FileNotFoundError(f"{move_id}: MVS {mid} not in {d}")
        out.append(by_mvs[mid])
    return out


def prep_move(move_id, entry, phases_dir, outdir):
    """Chain + prep one move. Returns a report dict."""
    name = entry["name"]
    p1_mvs = entry["p1_mvs"] or []
    p2_mvs = entry["p2_mvs"] or []
    phases = entry.get("phases") or []
    rep = {"move": move_id, "name": name, "p1_mvs": p1_mvs,
           "p2_mvs": p2_mvs}
    # phase labels per side (map labels are per-PHASE; P1's lead phase
    # takes labels[0], shared phases take labels[1..] for odd moves)
    n_ph1 = len(p1_mvs)
    n_ph2 = len(p2_mvs)
    odd = n_ph1 == n_ph2 + 1 and n_ph2 > 0
    if phases:
        labels1 = phases[:n_ph1] if len(phases) >= n_ph1 else (
            phases + [f"phase{i+1}" for i in range(len(phases), n_ph1)])
        labels2 = (phases[len(phases) - n_ph2:] if odd else
                   phases[:n_ph2]) if len(phases) >= n_ph2 else (
            [f"phase{i+1}" for i in range(n_ph2)])
    else:
        labels1 = [f"phase{i+1}" for i in range(n_ph1)]
        labels2 = [f"phase{i+1}" for i in range(n_ph2)]
    # frog-splash detection: climb/dive labels on P1
    dive_idx = next((i for i, lb in enumerate(labels1) if "dive" in lb),
                    None)
    climb_idx = next((i for i, lb in enumerate(labels1) if "climb" in lb),
                     None)
    frog = dive_idx is not None and climb_idx is not None
    rep["frog_splash"] = frog
    rep["odd_lead"] = odd

    p1_clips = load_phase_clips(phases_dir, move_id, p1_mvs)
    p2_clips = load_phase_clips(phases_dir, move_id, p2_mvs) if p2_mvs else []
    # dive-phase detection (pre-chain, for receiver-framing): for a
    # diving move, the dive phase's roots are authored above P2 (same
    # as the frog's dive), so it must NOT be root-offset. The dive
    # phase is the first P1 phase whose mean spine tilt exceeds 40
    # deg (upright phases are <20 deg). Labeled frog keeps its
    # label-derived dive phase.
    dive_kw, dive_kw_hit = name_says_dive(name)
    dive_phase_idx = None
    if dive_kw and not frog:
        for i, d in enumerate(p1_clips):
            if phase_mean_tilt(d) > DIVE_TILT_DEG:
                dive_phase_idx = i
                break
    rep["dive_name_gate"] = {"match": dive_kw, "keyword": dive_kw_hit,
                             "dive_phase_idx": dive_phase_idx}
    recv = set()
    if frog and dive_idx is not None:
        recv.add(dive_idx)
    if dive_phase_idx is not None:
        recv.add(dive_phase_idx)
    recv_framed = frozenset(recv)
    clip1, bounds1, seams1 = chain_side(p1_clips, labels1, move_id, "P1",
                                        recv_framed)
    rep["seams_P1"] = seams1
    clip2 = bounds2 = seams2 = None
    if p2_clips:
        clip2, bounds2, seams2 = chain_side(p2_clips, labels2, move_id,
                                            "P2")
        rep["seams_P2"] = seams2

    # --- P2 placement + time alignment (odd moves) ---
    lead_len = 0
    if clip2 is not None and odd:
        lead_len = bounds1[0][2] - bounds1[0][1] + 1
        # P2 re-base: P2's motion is in P2's local frame; place P2 at
        # P1's action-start root + grapple offset.
        p1_action_root = clip1["keys"][lead_len]["root"]
        p2_start = clip2["keys"][0]["root"]
        # decide the grapple offset AFTER the lift gate (needs the flip
        # window, detected on the padded clip) — first pad, then place.
        clip2 = pad_front(clip2, lead_len)
        rep["p2_lead_pad"] = lead_len
        rep["p1_action_root"] = p1_action_root
        rep["p2_start_raw"] = p2_start
    elif clip2 is not None:
        # degenerate-P2 check for even moves: standing P2 starting on
        # top of P1.
        p2_pel0 = clip2["keys"][0]["pose"]["pelvis"][1]
        d0 = abs(clip2["keys"][0]["root"][0]
                 - clip1["keys"][0]["root"][0]) + abs(
                     clip2["keys"][0]["root"][1]
                     - clip1["keys"][0]["root"][1])
        rep["p2_degenerate"] = bool(p2_pel0 > 0.7 and d0 < DEGENERATE_DIST_M)

    # --- flip detection (on the aligned clips) + lift gate ---
    fs = fe = None
    do_lift = False
    lift_reason = "no P2"
    if clip2 is not None:
        fs, fe = detect_flip(clip2)
        do_lift, lift_reason = lift_gate(move_id, name, clip1, clip2,
                                         fs, fe)
    rep["flip"] = [fs, fe]
    rep["lift"] = {"apply": do_lift, "reason": lift_reason}

    # --- dive / avalanche parameters (before prep — the avalanche P1
    # landing and the P2 carry share the flip-anchored climb, so both
    # must be known before either profile is applied) ---
    # dive_start = P1's climb END (the profile's rise ends here).
    # For tilt-anchored dives it is also the dive start; for
    # avalanches it is the climb end (fs+30) and the throw is later.
    dive_start = None
    climb_start = None
    landing = None
    landing_how = None
    slam_f = slam_d = None
    slam_how = None
    throw_start = None
    is_avalanche = "avalanche" in name.lower()
    if dive_kw and not frog:
        if is_avalanche and clip2 is not None and fs is not None:
            # Avalanche: the tilt trigger fires when P1 bends for the
            # LONG carry (f336 in blue thunder), not at the throw —
            # so the climb anchors on the FLIP START (P2 starts
            # inverting = P1 starts lifting P2 onto the turnbuckle).
            # P1's landing is searched from the climb end (mat) and
            # from the tilt-based throw start (feet — P1 is upright
            # during the carry and would false-trigger otherwise).
            # P2's slam is the SUSTAINED drop (the largest single
            # drop is usually a heuristic pop — blue thunder's f350
            # dip returns to REST within 10 frames).
            climb_start = fs
            dive_start = fs + DIVE_CLIMB_F
            throw_start = detect_dive_start(clip1)
            landing, landing_how = detect_landing(
                clip1, dive_start,
                feet_start=throw_start,
                want_feet=throw_start is not None)
            slam_f, slam_d = detect_slam_sustained(clip2, dive_start)
            if slam_f is not None:
                slam_how = "sustained"
            else:
                # P2 never stays down: P2 falls when P1 lands.
                slam_f, slam_d = landing, 0.0
                slam_how = "fallback-p1-landing"
            rep["dive_anchor"] = "avalanche-flip"
        else:
            dive_start = detect_dive_start(clip1)
            if dive_start is not None:
                climb_start = max(0, dive_start - DIVE_CLIMB_F)
                landing, landing_how = detect_landing(clip1, dive_start)
            rep["dive_anchor"] = "tilt"
    rep["dive_params"] = {"dive_start": dive_start,
                          "climb_start": climb_start,
                          "landing": landing,
                          "landing_method": landing_how,
                          "throw_start": throw_start,
                          "slam_frame": slam_f,
                          "slam_drop": (round(slam_d, 3)
                                        if slam_d is not None else None),
                          "slam_method": slam_how}

    # --- P2 placement (odd moves: re-base + fit/default) ---
    if clip2 is not None and odd:
        p1_action_root = rep["p1_action_root"]
        # current P2 start (after padding, key lead_len == raw key 0)
        cur = clip2["keys"][lead_len]["root"]
        target_base = [p1_action_root[0] + DEFAULT_GRAPPLE_M,
                       p1_action_root[1]]
        shift0 = [target_base[0] - cur[0], target_base[1] - cur[1]]
        apply_p2_shift(clip2, shift0)
        rep["p2_rebase"] = {"shift": [round(s, 3) for s in shift0],
                            "default_grapple_m": DEFAULT_GRAPPLE_M}
        if do_lift and fs is not None:
            fit_frames = [min(max(fs - 1 + i, 0), len(clip2["keys"]) - 1)
                          for i in range(4)]
            shift, info = fit_p2_root_wide(clip1, clip2, fit_frames)
            # the wide fit returns the ABSOLUTE grapple dx/dz; convert
            # to an additional shift from the default placement.
            extra = [shift[0] - DEFAULT_GRAPPLE_M, shift[1]]
            apply_p2_shift(clip2, extra)
            rep["p2_wide_fit"] = {"frames": fit_frames, "shift": shift,
                                  "extra": [round(e, 3) for e in extra],
                                  "info": info}
    elif clip2 is not None and rep.get("p2_degenerate"):
        # even move, degenerate P2: shift P2 to the default grapple
        # spot (or the fitted spot for throws).
        cur = clip2["keys"][0]["root"]
        p1_0 = clip1["keys"][0]["root"]
        target = [p1_0[0] + DEFAULT_GRAPPLE_M, p1_0[1]]
        shift0 = [target[0] - cur[0], target[1] - cur[1]]
        apply_p2_shift(clip2, shift0)
        rep["p2_rebase"] = {"shift": [round(s, 3) for s in shift0],
                            "default_grapple_m": DEFAULT_GRAPPLE_M}
        if do_lift and fs is not None:
            fit_frames = [min(max(fs - 1 + i, 0), len(clip2["keys"]) - 1)
                          for i in range(4)]
            shift, info = fit_p2_root_wide(clip1, clip2, fit_frames)
            extra = [shift[0] - DEFAULT_GRAPPLE_M, shift[1]]
            apply_p2_shift(clip2, extra)
            rep["p2_wide_fit"] = {"frames": fit_frames, "shift": shift,
                                  "extra": [round(e, 3) for e in extra],
                                  "info": info}

    # --- prep ---
    logs = []
    # P1 height: labeled frog (exact lane path) > generalized dive
    # (precomputed dive_start/climb_start/landing above) >
    # ground_attacker.
    if frog:
        offs, log = frog_splash_height(clip1, bounds1)
        apply_offset(clip1, offs)
        logs.append(f"P1 frog-splash height: {log}")
        p1_offs = offs
    elif dive_start is not None:
        p1_offs = dive_height_profile(len(clip1["keys"]),
                                      climb_start, dive_start,
                                      landing)
        apply_offset(clip1, p1_offs)
        logs.append(f"P1 dive height: climb {climb_start}-"
                    f"{dive_start} dive {dive_start} landing "
                    f"f{landing} ({landing_how}) peak +{DIVE_PEAK_M}")
        rep["dive_profile"] = {"climb_start": climb_start,
                               "dive_start": dive_start,
                               "landing": landing,
                               "landing_method": landing_how,
                               "peak": DIVE_PEAK_M}
    elif dive_kw:
        p1_offs, log = ground_attacker(clip1)
        apply_offset(clip1, p1_offs)
        logs.append(f"P1 ground-attacker (dive name-gated but no "
                    f"sustained tilt found): {log}")
    else:
        p1_offs, log = ground_attacker(clip1)
        apply_offset(clip1, p1_offs)
        logs.append(f"P1 ground-attacker: {log}")
    clip1["_prep"] = {"move": move_id, "side": "P1",
                      "phases": labels1,
                      "offsets_max": round(max(p1_offs), 3),
                      "offsets_min": round(min(p1_offs), 3),
                      "prep_source": "v12_chain_general.py (generalized "
                                     "v12_chain_prep.py)"}
    if clip2 is not None:
        # action_end = end of P2's first phase in the ALIGNED clip
        if odd:
            action_end = lead_len + (bounds2[0][2] - bounds2[0][1])
        else:
            action_end = bounds2[0][2]
        p2_offs, plogs = p2_prep_general(clip2, move_id, action_end,
                                         fs, fe, do_lift)
        logs.extend(plogs)
        # Avalanche P2 carry (rule 10): P2 rides up with P1's climb
        # and falls at the sustained slam (precomputed above; falls
        # back to P1's landing if P2 never stays down).
        if is_avalanche and dive_start is not None and slam_f is not None:
            carry = dive_height_profile(len(clip2["keys"]),
                                        climb_start, dive_start,
                                        slam_f)
            apply_offset(clip2, carry)
            p2_offs = [a + b for a, b in zip(p2_offs, carry)]
            logs.append(f"P2 avalanche carry: climb "
                        f"{climb_start}-{dive_start} slam f{slam_f} "
                        f"({slam_how}, drop {slam_d:.2f} m) "
                        f"peak +{DIVE_PEAK_M}")
            rep["avalanche_carry"] = {"climb_start": climb_start,
                                      "dive_start": dive_start,
                                      "slam_frame": slam_f,
                                      "slam_drop": round(slam_d, 3),
                                      "slam_method": slam_how,
                                      "peak": DIVE_PEAK_M}
        elif is_avalanche:
            logs.append("P2 avalanche carry SKIPPED: no dive/slam "
                        "detected")
            rep["avalanche_carry"] = None
        clip2["_prep"] = {"move": move_id, "side": "P2",
                          "phases": labels2,
                          "offsets_max": round(max(p2_offs), 3),
                          "offsets_min": round(min(p2_offs), 3),
                          "prep_source": "v12_chain_general.py "
                                         "(generalized v12_chain_prep.py)"}
        # P2 root-shift fit (German rule, only for throws with a flip
        # window and a NON-degenerate start — degenerate starts were
        # already placed by the wide fit above).
        if do_lift and fs is not None and not odd \
                and not rep.get("p2_degenerate"):
            fit_frames = [min(max(fs - 1 + i, 0), len(clip2["keys"]) - 1)
                          for i in range(4)]
            shift, info = fit_p2_root(clip1, clip2, frames=fit_frames,
                                      verbose=False)
            apply_p2_shift(clip2, shift)
            clip2["_prep"]["root_shift_fit"] = info
            rep["p2_root_shift_fit"] = {"frames": fit_frames,
                                        "shift": list(shift),
                                        "info": info}
        # shared pair lift
        lifts, max_lift = apply_pair_lift(clip1, clip2)
        rep["pair_lift"] = {"max": round(max_lift, 4),
                            "mean": round(sum(lifts) / len(lifts), 4)}
        logs.append(f"pair lift: max {max_lift:.3f} m")
    rep["logs"] = logs
    rep["keys_P1"] = len(clip1["keys"])
    rep["keys_P2"] = len(clip2["keys"]) if clip2 else 0

    os.makedirs(outdir, exist_ok=True)
    with open(os.path.join(outdir, f"{move_id}__full__P1.json"),
              "w") as f:
        json.dump(clip1, f)
    if clip2 is not None:
        with open(os.path.join(outdir, f"{move_id}__full__P2.json"),
                  "w") as f:
            json.dump(clip2, f)
    return rep


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--map", required=True)
    ap.add_argument("--phases-dir", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--moves", default=None,
                    help="comma-separated move ids (default: --all)")
    ap.add_argument("--all", action="store_true")
    ap.add_argument("--skip-existing", action="store_true")
    ap.add_argument("--summary", default=None)
    args = ap.parse_args()
    kmap = json.load(open(args.map))
    if args.all:
        moves = sorted(kmap)
    else:
        moves = [m.strip() for m in (args.moves or "").split(",")
                 if m.strip()]
    done, skipped, failed = [], [], []
    reports = []
    for mid in moves:
        entry = kmap.get(mid)
        if entry is None or not entry.get("p1_mvs"):
            skipped.append({"move": mid, "reason": "unmapped/no motions"})
            continue
        out1 = os.path.join(args.outdir, f"{mid}__full__P1.json")
        out2 = os.path.join(args.outdir, f"{mid}__full__P2.json")
        has_p2 = bool(entry.get("p2_mvs"))
        if args.skip_existing and os.path.exists(out1) and (
                not has_p2 or os.path.exists(out2)):
            skipped.append({"move": mid, "reason": "exists"})
            continue
        try:
            rep = prep_move(mid, entry, args.phases_dir, args.outdir)
        except Exception as e:
            import traceback
            traceback.print_exc()
            print(f"FAIL {mid}: {e}", flush=True)
            failed.append({"move": mid, "error": str(e)})
            continue
        reports.append(rep)
        done.append(mid)
        print(f"{mid}: P1 {rep['keys_P1']} keys, P2 {rep['keys_P2']} keys, "
              f"flip {rep['flip']}, lift {rep['lift']['apply']} "
              f"({rep['lift']['reason']})", flush=True)
    print(f"CHAIN DONE: {len(done)} chained, {len(skipped)} skipped, "
          f"{len(failed)} failed")
    if args.summary:
        json.dump({"done": done, "skipped": skipped, "failed": failed,
                   "reports": reports}, open(args.summary, "w"), indent=1)


if __name__ == "__main__":
    main()
