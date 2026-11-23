#!/usr/bin/env python3
"""Verify Nakamura KoC2 clips numerically (proof-set gates, adapted).

G1: 20-joint poses, sane ranges, no NaN.
G2: throw receivers invert (head below pelvis mid-move).
G3: phase continuity (phase N end pose ~= phase N+1 start pose).
G4: hold phases static (German hold 55f).
Plus: pelvis trajectories, static-frame counts (driver copies static
frames instead of re-rendering — sizes the real render cost).
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
NAK = os.path.join(ROOT, "clips", "nakamura")


def load(fn):
    with open(os.path.join(NAK, fn)) as f:
        return json.load(f)


def pose_dist(a, b):
    return max(abs(a[j][k] - b[j][k])
               for j in a for k in range(3))


def check(fn):
    c = load(fn)
    keys = c["keys"]
    pel = [k["pose"]["pelvis"][1] for k in keys]
    hdiff = [k["pose"]["head"][1] - k["pose"]["pelvis"][1] for k in keys]
    lowest = [min(v[1] for v in k["pose"].values()) for k in keys]
    # static frames: pose identical (within 1e-9) to previous key
    n_static = 0
    for i in range(1, len(keys)):
        if pose_dist(keys[i]["pose"], keys[i - 1]["pose"]) < 1e-9:
            n_static += 1
    # joints sanity
    njoints = len(keys[0]["pose"])
    bad = sum(1 for k in keys for v in k["pose"].values()
              if any((not math.isfinite(x)) or abs(x) > 5 for x in v))
    return {"n": len(keys), "dur": c["dur"], "joints": njoints, "bad": bad,
            "pel_min": min(pel), "pel_max": max(pel),
            "pel_start": pel[0], "pel_end": pel[-1],
            "hdiff_min": min(hdiff), "hdiff_max": max(hdiff),
            "lowest_min": min(lowest), "n_static": n_static,
            "first_pose": keys[0]["pose"], "last_pose": keys[-1]["pose"]}


MOVES = [
    ("shining_triangle", ["phase1_setup", "phase2_hold"]),
    ("masterpiece_german_hold", ["phase1", "phase2_hold", "phase3_release"]),
    ("back_roll_necklock", ["base"]),
    ("flying_shining_triangle", ["base"]),
    ("cross_armbar", ["base"]),
    ("middle_kick", ["base"]),
    ("german_suplex_whip", ["base"]),
]

print(f"{'clip':48s} {'n':>4s} {'dur':>5s} {'pel':>11s} {'hdiff':>12s} "
      f"{'lowMin':>6s} {'static':>6s} {'bad':>3s}")
results = {}
for move, phases in MOVES:
    for phase in phases:
        for side in ("P1", "P2"):
            fn = f"{move}__{phase}__{side}.json"
            if not os.path.exists(os.path.join(NAK, fn)):
                continue
            r = check(fn)
            results[fn] = r
            print(f"{fn:48s} {r['n']:4d} {r['dur']:5.2f} "
                  f"{r['pel_min']:5.2f}-{r['pel_max']:5.2f} "
                  f"{r['hdiff_min']:+6.2f}/{r['hdiff_max']:+5.2f} "
                  f"{r['lowest_min']:6.2f} {r['n_static']:6d} {r['bad']:3d}")

print()
print("G3 phase continuity (max joint delta, end->start):")
for move, phases in MOVES:
    for i in range(len(phases) - 1):
        for side in ("P1", "P2"):
            a = f"{move}__{phases[i]}__{side}.json"
            b = f"{move}__{phases[i+1]}__{side}.json"
            if a in results and b in results:
                d = pose_dist(results[a]["last_pose"],
                              results[b]["first_pose"])
                print(f"  {move} {side} {phases[i]}->{phases[i+1]}: {d:.3f} m")

print()
print("G2 inversion check (throw receivers should go head-below-pelvis):")
for fn in ("masterpiece_german_hold__phase1__P2.json",
           "german_suplex_whip__base__P2.json",
           "back_roll_necklock__base__P2.json",
           "shining_triangle__phase2_hold__P2.json"):
    r = results[fn]
    print(f"  {fn}: min head-pelvis {r['hdiff_min']:+.2f} m "
          f"({'INVERTS' if r['hdiff_min'] < -0.3 else 'no inversion'})")

print()
print("G4 hold static check (German hold phases should be ~fully static):")
for fn in ("masterpiece_german_hold__phase2_hold__P1.json",
           "masterpiece_german_hold__phase2_hold__P2.json"):
    r = results[fn]
    print(f"  {fn}: {r['n_static']}/{r['n']-1} static frames")
print("Shining Triangle hold static share:")
for fn in ("shining_triangle__phase2_hold__P1.json",
           "shining_triangle__phase2_hold__P2.json"):
    r = results[fn]
    print(f"  {fn}: {r['n_static']}/{r['n']-1} static frames")
