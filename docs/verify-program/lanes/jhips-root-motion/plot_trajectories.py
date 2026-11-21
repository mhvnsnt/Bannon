#!/usr/bin/env python3
"""Plot decoded root trajectories: before (hips frozen) vs after.

Produces two PNGs in plots/:
  german_suplex.png -- 2x2: top-down + side view, before vs after.
  apron_450.png     -- 1x2: side view of the dive arc, before vs after.

Before = what K2 had: no root motion, hips frozen at the start
position. After = the decoded J_Hips Part B trajectory.
"""
import json
import os
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, "/home/hatch/workspace/bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe")
from yanm_root import load as load_root

LANE = os.path.dirname(os.path.abspath(__file__))
PAC = "/home/hatch/workspace/pac-toolchain/"
WORK = "/home/hatch/workspace/bannon-verify-and-complete/lanes/moves-k2/work/"
PLOTS = os.path.join(LANE, "plots")
os.makedirs(PLOTS, exist_ok=True)
HEIGHT_REF = 96.0


def load_pair(move_id):
    fk = json.load(open(WORK + "fk/%s.json" % move_id))
    out = {}
    for role in ("attacker", "receiver"):
        r = load_root(PAC + fk["performers"][role]["path"])
        out[role] = np.array(r.sample_all(r.frames))
    out["fk"] = fk
    return out


def style_ax(ax, xlabel, ylabel, title):
    ax.set_xlabel(xlabel)
    ax.set_ylabel(ylabel)
    ax.set_title(title, fontsize=11)
    ax.grid(True, alpha=0.3)
    ax.set_aspect("equal", adjustable="datalim")
    ax.legend(fontsize=8, loc="best")


def plot_frozen(ax, pa, pr, xlabel, ylabel, title, height=False, horiz="x"):
    """Before: hips frozen at the start point."""
    hi = 0 if horiz == "x" else 2

    def pt(p):
        return (p[0, hi], HEIGHT_REF - p[0, 1]) if height else (p[0, 0], p[0, 2])
    ax.plot(*pt(pa), "o", color="#d62728", ms=9, label="attacker (frozen)")
    ax.plot(*pt(pr), "s", color="#1f77b4", ms=9, label="receiver (frozen)")
    style_ax(ax, xlabel, ylabel, title)


def plot_traj(ax, pa, pr, xlabel, ylabel, title, height=False, horiz="x",
              marks=None):
    """After: real trajectories, with start/end + event markers."""
    hi = 0 if horiz == "x" else 2

    def xy(p):
        return (p[:, hi], HEIGHT_REF - p[:, 1]) if height else (p[:, 0], p[:, 2])
    xa, ya = xy(pa)
    xr, yr = xy(pr)
    ax.plot(xa, ya, "-", color="#d62728", lw=1.8, label="attacker")
    ax.plot(xr, yr, "-", color="#1f77b4", lw=1.8, label="receiver")
    ax.plot(xa[0], ya[0], "o", color="#d62728", ms=7)
    ax.plot(xa[-1], ya[-1], "o", color="#d62728", ms=7, mfc="white", mew=1.5)
    ax.plot(xr[0], yr[0], "s", color="#1f77b4", ms=7)
    ax.plot(xr[-1], yr[-1], "s", color="#1f77b4", ms=7, mfc="white", mew=1.5)
    ax.annotate("A start", (xa[0], ya[0]), fontsize=7,
                xytext=(4, 4), textcoords="offset points")
    ax.annotate("A end", (xa[-1], ya[-1]), fontsize=7,
                xytext=(4, 4), textcoords="offset points")
    ax.annotate("R start", (xr[0], yr[0]), fontsize=7,
                xytext=(4, -12), textcoords="offset points")
    ax.annotate("R end", (xr[-1], yr[-1]), fontsize=7,
                xytext=(4, -12), textcoords="offset points")
    if marks:
        for mark in marks:
            label, frame, who, color = mark[:4]
            off = mark[4] if len(mark) > 4 else (4, 6)
            p = pa if who == "a" else pr
            x, y = xy(p)
            f = min(frame, len(x) - 1)
            ax.plot(x[f], y[f], "*", color=color, ms=13, mec="black", mew=0.5)
            ax.annotate(label, (x[f], y[f]), fontsize=7,
                        xytext=off, textcoords="offset points")
    style_ax(ax, xlabel, ylabel, title)


def german_suplex():
    d = load_pair("german_suplex")
    pa, pr, fk = d["attacker"], d["receiver"], d["fk"]
    fall = fk["performers"]["receiver"]["reaction"]["fall_onset_frame"]
    maxi = fk["performers"]["receiver"]["reaction"]["max_inclination_frame"]
    fig, axes = plt.subplots(2, 2, figsize=(11, 9))
    fig.suptitle("German suplex — decoded root motion (J_Hips Part B)\n"
                 "before: hips frozen at start  |  after: real trajectories (cm)",
                 fontsize=13)
    plot_frozen(axes[0, 0], pa, pr, "x (lateral, cm)", "z (forward, cm)",
                "BEFORE — top-down (x-z): no root motion")
    plot_traj(axes[0, 1], pa, pr, "x (lateral, cm)", "z (forward, cm)",
              "AFTER — top-down (x-z): attacker steps in,\nreceiver thrown over and lands behind",
              marks=[("fall onset f=%d" % fall, fall, "r", "#ff7f0e",
                      (-95, -18))])
    plot_frozen(axes[1, 0], pa, pr, "z (forward, cm)",
                "hips height above mat (cm)",
                "BEFORE — side view: both frozen standing", height=True,
                horiz="z")
    plot_traj(axes[1, 1], pa, pr, "z (forward, cm)",
              "hips height above mat (cm)",
              "AFTER — side view: receiver arcs up to %.0f cm\nthen lands on the mat"
              % (HEIGHT_REF - pr[:, 1].min()),
              height=True, horiz="z",
              marks=[("fall onset f=%d" % fall, fall, "r", "#ff7f0e"),
                     ("max incl f=%d" % maxi, maxi, "r", "#2ca02c")])
    fig.tight_layout(rect=[0, 0, 1, 0.93])
    path = os.path.join(PLOTS, "german_suplex.png")
    fig.savefig(path, dpi=140)
    plt.close(fig)
    print("wrote", path)
    print("  attacker path %.0f cm, receiver path %.0f cm, receiver apex %.0f cm"
          % (np.linalg.norm(np.diff(pa, axis=0), axis=1).sum(),
             np.linalg.norm(np.diff(pr, axis=0), axis=1).sum(),
             HEIGHT_REF - pr[:, 1].min()))


def apron_450():
    d = load_pair("apron_450")
    pa, pr, fk = d["attacker"], d["receiver"], d["fk"]
    # The dive travels along X (turnbuckle is in the corner, 161 cm to
    # the side); the clip starts with the attacker already crouched on
    # the top rope at 251 cm and he lands at f=42 (19 cm).
    land = int(np.argmin(96 - pa[:, 1]))
    fig, axes = plt.subplots(1, 2, figsize=(11, 4.6))
    fig.suptitle("Apron 450 splash — decoded root motion (J_Hips Part B)\n"
                 "before: attacker frozen on the turnbuckle  |  after: the dive (cm)",
                 fontsize=13)
    plot_frozen(axes[0], pa, pr, "x (lateral, cm)",
                "hips height above mat (cm)",
                "BEFORE — side view (x-height): frozen", height=True,
                horiz="x")
    axes[1].clear()
    for p, color, lab, mk in ((pa, "#d62728", "attacker", "o"),
                              (pr, "#1f77b4", "receiver", "s")):
        x, h = p[:, 0], HEIGHT_REF - p[:, 1]
        axes[1].plot(x, h, "-", color=color, lw=1.8, label=lab)
        axes[1].plot(x[0], h[0], mk, color=color, ms=7)
        axes[1].plot(x[-1], h[-1], mk, color=color, ms=7, mfc="white", mew=1.5)
    axes[1].plot(pa[land, 0], HEIGHT_REF - pa[land, 1], "*", color="#ff7f0e",
                 ms=14, mec="black", mew=0.5)
    axes[1].annotate("lands f=%d (%.0f cm)" % (land, HEIGHT_REF - pa[land, 1]),
                     (pa[land, 0], HEIGHT_REF - pa[land, 1]), fontsize=8,
                     xytext=(4, 6), textcoords="offset points")
    axes[1].annotate("A start (top rope, 251 cm)",
                     (pa[0, 0], HEIGHT_REF - pa[0, 1]),
                     fontsize=8, xytext=(4, 4), textcoords="offset points")
    axes[1].annotate("A end (bent over, 93 cm)",
                     (pa[-1, 0], HEIGHT_REF - pa[-1, 1]),
                     fontsize=8, xytext=(4, 4), textcoords="offset points")
    axes[1].annotate("R lying at origin", (pr[0, 0], HEIGHT_REF - pr[0, 1]),
                     fontsize=8, xytext=(4, 8), textcoords="offset points")
    style_ax(axes[1], "x (lateral, cm)", "hips height above mat (cm)",
             "AFTER — side view (x-height): attacker dives\nfrom the top rope onto the receiver")
    fig.tight_layout(rect=[0, 0, 1, 0.88])
    path = os.path.join(PLOTS, "apron_450.png")
    fig.savefig(path, dpi=140)
    plt.close(fig)
    print("wrote", path)
    print("  attacker start height %.0f cm, lands f=%d at %.0f cm, end %.0f cm, "
          "lateral travel %.0f cm"
          % (HEIGHT_REF - pa[0, 1], land, HEIGHT_REF - pa[land, 1],
             HEIGHT_REF - pa[-1, 1], pa[land, 0] - pa[0, 0]))


if __name__ == "__main__":
    german_suplex()
    apron_450()
