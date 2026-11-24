#!/usr/bin/env python3
"""offset_probe.py — INTERNAL-ONLY stick-figure probe (NOT move proof).

Checks whether the default receiver offset (0.65 m forward) places the KoC2
receiver plausibly relative to the attacker at the key moments of each move
(setup / action peak / end). Both clip sets are local-space (pelvis X/Z = 0),
so the offset is a pure rendering choice; the 0.65 m default is the lane's
established convention (eye-validated on the VPW2 + AKI Germans).

Plots X (forward) vs Y (up) — the profile view the camera sees.
Usage: python3 work/offset_probe.py [--offset 0.65]
Outputs: work/probe/<move>.png (one row per key moment, P1 blue, P2 red)
"""
import argparse
import json
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
CHAINED = os.path.join(BASE, "work", "chained_koc2")
OUT = os.path.join(HERE, "probe")

BONES = [("pelvis", "spineLow"), ("spineLow", "spineMid"),
         ("spineMid", "chest"), ("chest", "neck"), ("neck", "head"),
         ("chest", "shL"), ("shL", "elL"), ("elL", "haL"),
         ("chest", "shR"), ("shR", "elR"), ("elR", "haR"),
         ("pelvis", "hipL"), ("hipL", "knL"), ("knL", "ftL"),
         ("pelvis", "hipR"), ("hipR", "knR"), ("knR", "ftR")]

MOVES = ["german_suplex", "powerbomb_pin", "bodyslam", "camel_clutch",
         "stf", "tiger_driver", "frog_splash", "mountain_bomb",
         "powerbomb", "emerald_flowsion"]


def draw(ax, pose, dx, color, label):
    for a, b in BONES:
        if a in pose and b in pose:
            xs = [pose[a][0] + dx, pose[b][0] + dx]
            ys = [pose[a][1], pose[b][1]]
            ax.plot(xs, ys, "-", color=color, lw=2, solid_capstyle="round")
    ax.plot(pose["pelvis"][0] + dx, pose["pelvis"][1], "o",
            color=color, ms=4)


def impact_frame(keys):
    best, bestv = 0, 0.0
    for i in range(1, len(keys)):
        v = keys[i]["pose"]["pelvis"][1] - keys[i - 1]["pose"]["pelvis"][1]
        if v < bestv:
            bestv, best = v, i
    return best


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--offset", type=float, default=0.65)
    args = p.parse_args()
    os.makedirs(OUT, exist_ok=True)
    for mv in MOVES:
        p1 = json.load(open(os.path.join(CHAINED, f"{mv}__full__P1.json")))
        p2 = json.load(open(os.path.join(CHAINED, f"{mv}__full__P2.json")))
        k1, k2 = p1["keys"], p2["keys"]
        n = max(len(k1), len(k2))
        peak = impact_frame(k2)
        moments = [("setup", 5), ("action peak", peak),
                   ("end", n - 1)]
        fig, axes = plt.subplots(1, 3, figsize=(15, 5))
        for ax, (lbl, f) in zip(axes, moments):
            i1 = min(f, len(k1) - 1)
            i2 = min(f, len(k2) - 1)
            draw(ax, k1[i1]["pose"], 0.0, "tab:blue", "P1")
            draw(ax, k2[i2]["pose"], args.offset, "tab:red", "P2")
            ax.axhline(0, color="k", lw=1)
            ax.set_title(f"{lbl} f{f}")
            ax.set_xlim(-1.5, 2.5)
            ax.set_ylim(-0.3, 3.0)
            ax.set_aspect("equal")
            ax.grid(True, alpha=0.3)
        fig.suptitle(f"{mv} — P1 blue, P2 red (offset +{args.offset} m)")
        fig.tight_layout()
        fig.savefig(os.path.join(OUT, f"{mv}.png"), dpi=90)
        plt.close(fig)
        print(f"wrote {mv}.png")
    print(f"probe PNGs in {OUT}")


if __name__ == "__main__":
    main()
