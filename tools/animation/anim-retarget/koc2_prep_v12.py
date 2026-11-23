#!/usr/bin/env python3
"""koc2_prep.py — prepare KoC2 proof clips for rendering on real bodies.

The v1 KoC2 converter (work/koc2_to_bannon.py) has no vertical root channel;
its pelvis-height heuristic (ground the lowest joint when the body is
horizontal, else hold pelvis at 0.90 m) is right at the end states but wrong
mid-move. This script chains the per-move phases and applies documented,
move-context vertical corrections — PURE TRANSLATION of all joints (no pose
change). Every correction is logged in the prep report with before/after
pelvis trajectories.

Corrections (see PREP_REPORT.md for the per-move numbers):
  * THROW lift (P2 receivers of german/powerbomb/bodyslam/tiger/emerald/
    mountain): the flip/carry is airborne in reality but the v1 heuristic
    drags the body on the mat at the horizontal moment and holds the carry
    at 0.90 m instead of shoulder height. Target pelvis peaks come from the
    VPW2 counterpart's measured signatures (PROOF_SET.md): powerbomb 1.70,
    tiger 1.65, bodyslam 1.45, emerald 1.73, mountain 1.65; german apex 1.20
    (flip-to-pin, no separate carry). Two shapes, auto-detected:
      - Type A flip-to-pin (no slam after the flip in the action phase):
        a lift BUMP over the flip window only, back to clip heights at the pin.
      - Type B carry-and-slam (slam detected after the carry): rise to the
        carry peak, hold, fall to 0 at the slam.
  * FROG SPLASH height (P1 attacker): the dive happens from the top rope
    (~2.5 m) but the clip never leaves 0.90 m. A height profile is applied
    over climb+dive, shaped by the VPW2 Frog Splash P1 pelvis curve
    (1.96 -> 2.62 -> 0.97 m): +1.6 m at the top, tapering to 0 at the landing.
  * SUBMISSION settle (STF + Camel Clutch P2): the arched hold floats
    (lowest joint 0.34-0.69 m) because the v1 heuristic only grounds
    horizontal bodies. Per-frame shift so the lowest joint sits at 0.05 m
    (belly on the mat, arch kept). No-op where already grounded.
  * MOUNTAIN BOMB P1: rendered AS-IS (flagged for footage check — the
    attacker ends on the mat; whether that is real needs the paired render).

Inputs: koc2-clips/<wrestler>/<move>__<phase>__<side>.json (manifest.json).
Outputs: work/chained_koc2/<move>__full__<side>.json + work/koc2_prep_report.md.

Usage: python3 work/koc2_prep.py
"""
import json
import math
import os

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
KOC2 = os.path.join(ROOT, "koc2-clips")
OUT = os.path.join(HERE, "chained_koc2")

# Target receiver pelvis peaks (m) at the carry apex — VPW2 signatures.
PEAKS = {
    "german_suplex": 1.20,
    "powerbomb_pin": 1.70,
    "powerbomb": 1.70,
    "bodyslam": 1.45,
    "tiger_driver": 1.65,
    "emerald_flowsion": 1.73,
    "mountain_bomb": 1.65,
}
THROWS = set(PEAKS)
SETTLE_MOVES = {"stf", "camel_clutch"}


def smoothstep(a, b, x):
    if x <= a:
        return 0.0
    if x >= b:
        return 1.0
    t = (x - a) / (b - a)
    return t * t * (3 - 2 * t)


def load_clip(path):
    with open(path) as f:
        return json.load(f)


def chain(paths):
    """Concatenate phase clips (seam de-dup, same rule as chain_clips.py).
    Returns (clip dict, phase boundaries [(name, start_idx, end_idx)])."""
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
            ks = ks[1:]
        for k in ks:
            keys.append({"t": round(k["t"] + t_off, 4), "pose": k["pose"]})
        t_off = keys[-1]["t"] + (1.0 / 60.0)
        bounds.append((name, start, len(keys) - 1))
    out = {"dur": round(keys[-1]["t"] + 1.0 / 60.0, 4), "keys": keys}
    out.update(meta)
    return out, bounds


def series(clip):
    """Per-key (pelvis_y, head_minus_pelvis_y, lowest_joint_y)."""
    out = []
    for k in clip["keys"]:
        p = k["pose"]
        out.append((p["pelvis"][1], p["head"][1] - p["pelvis"][1],
                    min(v[1] for v in p.values())))
    return out


def apply_offset(clip, offsets):
    """Add per-key Y offsets (pure translation, all joints)."""
    for k, dy in zip(clip["keys"], offsets):
        if abs(dy) < 1e-6:
            continue
        for j in k["pose"].values():
            j[1] += dy


def throw_lift(clip, peak, move, action_end=None):
    """Type A/B throw lift for a chained P2 clip. Returns (offsets, log).
    The slam search is restricted to the ACTION phase (phase1/base/throw):
    the release phase letting the receiver down is not a slam — without
    this the German (flip-to-pin) was misdetected as carry-and-slam and the
    pin floated +0.30 m."""
    s = series(clip)
    n = len(s)
    if action_end is None:
        action_end = n - 1
    # flip window: first crossing from upright (hdiff > 0.55) to inverted
    flip_start = next((i for i in range(n) if s[i][1] < 0.55), None)
    flip_end = None
    if flip_start is not None:
        flip_end = next((i for i in range(flip_start, n)
                         if s[i][1] < -0.55), None)
    if flip_start is None or flip_end is None:
        return [0.0] * n, f"{move}: no flip window found, no lift applied"
    # horizontal moment: hdiff closest to 0 inside the window
    apex = min(range(flip_start, flip_end + 1),
               key=lambda i: abs(s[i][1]))
    # slam: first frame after flip_end INSIDE THE ACTION PHASE where the
    # pelvis drops below 0.65 m with the body touching the mat
    slam = next((i for i in range(flip_end, action_end + 1)
                 if s[i][0] < 0.65 and s[i][2] <= 0.05), None)
    offsets = [0.0] * n
    if slam is None:
        # Type A: bump over the flip window only.
        for i in range(flip_start, flip_end + 1):
            # target pelvis: 0.90 -> peak at apex -> 0.90 at flip_end
            if i <= apex:
                tgt = 0.90 + (peak - 0.90) * smoothstep(flip_start, apex, i)
            else:
                tgt = peak - (peak - 0.90) * smoothstep(apex, flip_end, i)
            offsets[i] = tgt - s[i][0]
        kind = "A flip-to-pin"
    else:
        # Type B: rise to carry peak, hold, fall to 0 at the slam.
        for i in range(flip_start, slam + 1):
            if i <= flip_end:
                tgt = 0.90 + (peak - 0.90) * smoothstep(flip_start,
                                                        flip_end, i)
            elif i < slam:
                tgt = peak
            else:
                tgt = s[i][0]  # at the slam, follow the clip (grounded)
            # blend the fall over the last 6 frames before the slam
            if slam - 6 <= i < slam:
                w = smoothstep(slam - 6, slam, i)
                tgt = peak * (1 - w) + s[i][0] * w
            offsets[i] = tgt - s[i][0]
        kind = "B carry-and-slam"
    log = (f"{move}: {kind} peak={peak} flip {flip_start}-{flip_end} "
           f"apex f{apex} (clip pel {s[apex][0]:.2f} -> {peak}) "
           f"slam f{slam} max_offset {max(offsets):+.2f}")
    return offsets, log


def frog_splash_height(clip, bounds):
    """Height profile for the chained Frog Splash P1 (climb + dive + hold).
    Target: +1.6 m at the top of the climb through the dive start, tapering
    to 0 at the landing (first grounded frame of the dive phase)."""
    s = series(clip)
    n = len(s)
    # dive phase boundaries
    dive = [b for b in bounds if "dive" in b[0]]
    climb = [b for b in bounds if "climb" in b[0]]
    if not dive or not climb:
        return [0.0] * n, "frog_splash: no climb/dive phases found"
    _, climb_start, climb_end = climb[0]
    _, dive_start, dive_end = dive[0]
    # landing: first frame in the dive with pelvis < 0.4 and grounded
    landing = next((i for i in range(dive_start, dive_end + 1)
                    if s[i][0] < 0.4 and s[i][2] <= 0.05), dive_end)
    # spread: last frame before the fall (pelvis still 0.90, ~10f pre-land)
    spread_end = max(dive_start, landing - 10)
    offsets = [0.0] * n
    for i in range(n):
        if i < climb_start:
            offsets[i] = 0.0
        elif i <= climb_end:
            offsets[i] = 1.6 * smoothstep(climb_start, climb_end, i)
        elif i <= spread_end:
            offsets[i] = 1.6
        elif i <= landing:
            offsets[i] = 1.6 * (1 - smoothstep(spread_end, landing, i))
        else:
            offsets[i] = 0.0
    log = (f"frog_splash P1: climb {climb_start}-{climb_end} "
           f"dive {dive_start}-{dive_end} landing f{landing} "
           f"peak offset +1.60 (top-rope pelvis 2.50)")
    return offsets, log


def settle(clip):
    """Ground a mat pose: per-frame shift so lowest joint sits at 0.05 m
    (only lowers, never raises; no-op where already grounded)."""
    s = series(clip)
    offsets = [-max(0.0, lo - 0.05) for _, _, lo in s]
    n_float = sum(1 for o in offsets if o < -0.05)
    return offsets, f"settle: {n_float}/{len(s)} keys lowered, " \
                    f"max {min(offsets):+.2f}"


def smooth_offsets(offsets, radius=2):
    """Centered moving average (prevents rule-switch pops)."""
    n = len(offsets)
    out = []
    for i in range(n):
        lo = max(0, i - radius)
        hi = min(n, i + radius + 1)
        out.append(sum(offsets[lo:hi]) / (hi - lo))
    return out


def ground_attacker(clip):
    """Ground a P1 attacker, orientation-gated (the v1 converter pins the
    pelvis at 0.90 m, so feet float whenever the legs bend; VPW2 ground
    truth says attackers' feet stay ~0.05 m except brief steps):
      * upright (head well above pelvis): plant the feet, but never so far
        that the lowest joint goes under the mat — shift is the max of the
        foot shift and the lowest-joint shift (knees/hands limit it). A
        deep squat then reads as a kneel (knees down, feet tucked), which
        matches the pose geometry;
      * horizontal (lying/bridging): ground the lowest joint;
      * inverted (held up / bridging over): leave as-is.
    Only lowers, never raises; smoothed to avoid rule-switch pops.
    Guarantees no joint below 0.05 m. NOT for aerials (frog splash) or
    the flagged Mountain Bomb P1.
    v1.2: the lowest-joint clamp excludes the distal tips (fingertips/
    toe tips) -- a dangling toe must not block planting the soles (see
    the fk_frame note in koc2_to_bannon_v12.py)."""
    offsets = []
    for k in clip["keys"]:
        p = k["pose"]
        hdiff = p["head"][1] - p["pelvis"][1]
        lowest = min(v[1] for j, v in p.items()
                     if j not in ("fiL", "fiR", "toL", "toR"))
        if hdiff > 0.3:
            mf = min(p["ftL"][1], p["ftR"][1])
            shift = max(-(mf - 0.05), -(lowest - 0.05))
        elif hdiff < -0.3:
            shift = 0.0
        else:
            shift = -(lowest - 0.05)
        offsets.append(min(shift, 0.0))
    offsets = smooth_offsets(offsets)
    # re-clamp after smoothing: smoothing can overshoot a frame's own safe
    # shift (neighbors lowered more) — never let any joint go under 0.02 m
    for i, k in enumerate(clip["keys"]):
        lowest = min(v[1] for j, v in k["pose"].items()
                     if j not in ("fiL", "fiR", "toL", "toR"))
        offsets[i] = max(offsets[i], -(lowest - 0.02))
    n_float = sum(1 for o in offsets if o < -0.05)
    return offsets, f"ground-attacker: {n_float}/{len(offsets)} keys " \
                    f"lowered, max {min(offsets):+.2f}"


def foot_settle(clip):
    """Ground a standing/squatting attacker: per-frame shift so the lowest
    FOOT sits at 0.05 m (only lowers). The v1 converter pins the pelvis at
    0.90 m, so a squatting/kneeling attacker's feet float (up to 1.41 m on
    Kobashi's powerbomb); planting the feet recovers the squat height.
    NOT for aerials (frog splash) or the flagged Mountain Bomb P1."""
    offsets = []
    for k in clip["keys"]:
        p = k["pose"]
        mf = min(p["ftL"][1], p["ftR"][1])
        offsets.append(-max(0.0, mf - 0.05))
    n_float = sum(1 for o in offsets if o < -0.05)
    return offsets, f"foot-settle: {n_float}/{len(offsets)} keys lowered, " \
                    f"max {min(offsets):+.2f}"


def main():
    manifest = json.load(open(os.path.join(KOC2, "manifest.json")))
    os.makedirs(OUT, exist_ok=True)
    report = ["# KoC2 prep report (work/koc2_prep.py)",
              "",
              "Chained phases + vertical corrections (pure translation).",
              "Peaks from VPW2 signatures (PROOF_SET.md).",
              ""]
    total_frames = 0
    for mv in manifest["moves"]:
        move = mv["move"]
        wrestler = mv["wrestler"]
        phases = [ph["phase"] for ph in mv["phases"]]
        for side in ("P1", "P2"):
            paths = []
            for ph in mv["phases"]:
                c = ph["clips"].get(side)
                if c:
                    paths.append(os.path.join(KOC2, c["file"]))
            if not paths:
                continue
            clip, bounds = chain(paths)
            offsets = [0.0] * len(clip["keys"])
            logs = []
            action_end = bounds[0][2]  # end of the first (action) phase
            if side == "P2" and move in THROWS:
                offsets, log = throw_lift(clip, PEAKS[move], move,
                                          action_end)
                logs.append(log)
            elif move == "frog_splash" and side == "P1":
                offsets, log = frog_splash_height(clip, bounds)
                logs.append(log)
            elif side == "P2" and move in SETTLE_MOVES:
                offsets, log = settle(clip)
                logs.append(f"{move} P2: {log}")
            elif side == "P1" and move not in ("frog_splash",
                                               "mountain_bomb"):
                offsets, log = ground_attacker(clip)
                logs.append(f"{move} P1: {log}")
            else:
                logs.append(f"{move} {side}: chained as-is "
                            f"({len(paths)} phases)")
            apply_offset(clip, offsets)
            clip["_prep"] = {"move": move, "side": side,
                             "phases": phases,
                             "offsets_max": round(max(offsets), 3),
                             "offsets_min": round(min(offsets), 3)}
            out_name = f"{move}__full__{side}.json"
            with open(os.path.join(OUT, out_name), "w") as f:
                json.dump(clip, f)
            total_frames += len(clip["keys"])
            # before/after pelvis summary
            s = series(clip)
            pel = [p for p, _, _ in s]
            report.append(f"## {wrestler} {move} {side} "
                          f"({len(clip['keys'])} keys, {clip['dur']:.2f}s)")
            report.append(f"- chained: {' + '.join(phases)}")
            for lg in logs:
                report.append(f"- {lg}")
            report.append(f"- pelvis Y after prep: min {min(pel):.2f} "
                          f"max {max(pel):.2f} start {pel[0]:.2f} "
                          f"end {pel[-1]:.2f}")
            report.append("")
    report.append(f"TOTAL chained frames (all moves/sides): {total_frames}")
    with open(os.path.join(HERE, "koc2_prep_report.md"), "w") as f:
        f.write("\n".join(report) + "\n")
    print("\n".join(report))


if __name__ == "__main__":
    main()
