#!/usr/bin/env python3
"""v11 validation for the German: compose world poses (pose + root) and
measure every gate number, then render paired eye-check sheets.

Gates:
  G1 lock-up contact: P1 hands within 0.15 m of the P2 waist (pelvis) at
      the lock-up frame (min over f0-f24 reported).
  G2 bridge geometry: at end of phase 1 / through the hold, P2 pelvis
      behind P1 pelvis (x), P2 head at P1 head x (shoulders pinned by
      the attacker's head), both heads near the mat.
  G3 root sanity: smooth (max per-frame step), hold phases static,
      plausible distances.
  G4 seam continuity: max joint jump at the phase seams.
  G5 eye-check: paired skeleton sheets at lock-up / mid-flip / bridge /
      release -- the German must READ as a German from behind.

Usage: python3 v11_validate.py [--render-only]
Outputs: work/v11_validation_report.md + work/v11_sheets/*.png
"""
import json
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
V11 = os.path.join(ROOT, "koc2-clips-v11")
SHEETS = os.path.join(HERE, "v11_sheets")

JOINTS = ['pelvis', 'spineLow', 'spineMid', 'chest', 'neck', 'head',
          'shL', 'shR', 'elL', 'elR', 'haL', 'haR',
          'hipL', 'hipR', 'knL', 'knR', 'ftL', 'ftR', 'clavL', 'clavR']


def load(name):
    with open(os.path.join(V11, name)) as f:
        return json.load(f)


def world_pose(key):
    """Local pose + root -> world pose (dict of np arrays)."""
    rx, rz = key["root"]
    return {j: np.array(p, dtype=float) + np.array([rx, 0.0, rz])
            for j, p in key["pose"].items()}


def dist(a, b):
    return float(np.linalg.norm(a - b))


def main():
    p1 = load("german_suplex__full__P1.json")
    p2 = load("german_suplex__full__P2.json")
    assert len(p1["keys"]) == len(p2["keys"]) == 161
    n = len(p1["keys"])
    W1 = [world_pose(k) for k in p1["keys"]]
    W2 = [world_pose(k) for k in p2["keys"]]
    rep = ["# KoC2 v1.1 German validation (work/v11_validate.py)",
           "",
           "Composed world poses = v1.1 local pose + root channel "
           "(scale 0.10 m/unit). All distances in meters.",
           ""]

    # ---- G1: lock-up contact (scan f0-f24) ----
    rep.append("## G1 lock-up contact (P1 hands -> P2 pelvis)")
    rows = []
    for i in range(0, 25):
        dL = dist(W1[i]["haL"], W2[i]["pelvis"])
        dR = dist(W1[i]["haR"], W2[i]["pelvis"])
        # waist surface: nearest point on the pelvis-centered 0.12 m
        # lateral segment (hands wrap the waist, not the spine)
        w = W2[i]["pelvis"]
        dLs = min(dist(W1[i]["haL"], w + np.array([0, 0, s]))
                  for s in (-0.12, 0, 0.12))
        dRs = min(dist(W1[i]["haR"], w + np.array([0, 0, s]))
                  for s in (-0.12, 0, 0.12))
        rows.append((i, dL, dR, dLs, dRs))
    rep.append("| f | haL->pelvis | haR->pelvis | haL->waist surf | "
               "haR->waist surf |")
    rep.append("|---|------|------|------|------|")
    for i, dL, dR, dLs, dRs in rows:
        rep.append(f"| {i} | {dL:.3f} | {dR:.3f} | {dLs:.3f} | {dRs:.3f} |")
    best = min(rows, key=lambda r: r[1] + r[2])
    best_s = min(rows, key=lambda r: r[3] + r[4])
    rep.append(f"- best (pelvis centre): f{best[0]} haL {best[1]:.3f} / "
               f"haR {best[2]:.3f}, mean {(best[1]+best[2])/2:.3f}")
    rep.append(f"- best (waist surface): f{best_s[0]} haL {best_s[3]:.3f} "
               f"/ haR {best_s[4]:.3f}, mean "
               f"{(best_s[3]+best_s[4])/2:.3f}")
    gate1 = (best[1] + best[2]) / 2 <= 0.15
    rep.append(f"- GATE G1 (mean hand->pelvis <= 0.15 m): "
               f"{'PASS' if gate1 else 'FAIL'}")
    rep.append("")

    # ---- G2: bridge geometry ----
    rep.append("## G2 bridge geometry")
    for i, tag in ((64, "end phase1 (f64)"), (90, "mid hold (f90)"),
                   (119, "end hold (f119)")):
        p1p, p2p = W1[i]["pelvis"], W2[i]["pelvis"]
        p1h, p2h = W1[i]["head"], W2[i]["head"]
        rep.append(f"- {tag}: P1 pelvis ({p1p[0]:+.2f},{p1p[1]:.2f},"
                   f"{p1p[2]:+.2f}) P2 pelvis ({p2p[0]:+.2f},{p2p[1]:.2f},"
                   f"{p2p[2]:+.2f})")
        rep.append(f"  P2 pelvis behind P1 pelvis by "
                   f"{p1p[0]-p2p[0]:+.2f} m in x "
                   f"({'OK' if p2p[0] < p1p[0] else 'WRONG SIDE'})")
        rep.append(f"  P1 head ({p1h[0]:+.2f},{p1h[1]:.2f},{p1h[2]:+.2f}) "
                   f"P2 head ({p2h[0]:+.2f},{p2h[1]:.2f},{p2h[2]:+.2f}); "
                   f"head dx {p2h[0]-p1h[0]:+.2f} dz {p2h[2]-p1h[2]:+.2f}")
        rep.append(f"  P2 head height {p2h[1]:.2f} (shoulders on mat ~0.1); "
                   f"P1 head height {p1h[1]:.2f} (bridging on head ~0.1)")
    # receiver pelvis height through the bridge (lift curve)
    pel2 = [W2[i]["pelvis"][1] for i in range(n)]
    rep.append(f"- P2 pelvis height: max {max(pel2):.2f} at "
               f"f{int(np.argmax(pel2))}, end phase1 {pel2[64]:.2f}, "
               f"end {pel2[-1]:.2f}")
    rep.append("")

    # ---- G3: root sanity ----
    rep.append("## G3 root trajectory sanity")
    for nm, clip in (("P1", p1), ("P2", p2)):
        r = np.array([k["root"] for k in clip["keys"]])
        steps = np.hypot(np.diff(r[:, 0]), np.diff(r[:, 1]))
        i_max = int(np.argmax(steps))
        total = float(np.sum(steps))
        net = float(np.hypot(*(r[-1] - r[0])))
        # hold-phase static: frames 65-119
        hold = r[65:120]
        dev = np.max(np.hypot(hold[:, 0] - hold[0, 0],
                              hold[:, 1] - hold[0, 1]))
        # phase-1 travel
        p1t = float(np.hypot(*(r[64] - r[0])))
        rep.append(f"- {nm}: total path {total:.2f} m, net {net:.2f} m, "
                   f"phase-1 travel {p1t:.2f} m")
        rep.append(f"  max per-frame step {steps[i_max]:.4f} m at "
                   f"f{i_max} (={steps[i_max]*60:.2f} m/s peak)")
        rep.append(f"  hold-phase (f65-119) max deviation {dev:.4f} m")
        rep.append(f"  root start {r[0].tolist()} end {r[-1].tolist()}")
    rep.append("")

    # ---- G4: seam continuity ----
    rep.append("## G4 phase-seam continuity (max joint jump, world)")
    for seam, tag in ((64, "phase1->hold"), (119, "hold->release")):
        jmax = 0.0
        jname = ""
        for j in JOINTS:
            for W in (W1, W2):
                d = dist(W[seam][j], W[seam + 1][j])
                if d > jmax:
                    jmax, jname = d, j
        rep.append(f"- {tag} (f{seam}->f{seam+1}): max joint jump "
                   f"{jmax:.4f} m ({jname})")
    rep.append("")

    # ---- key-frame world snapshot table ----
    rep.append("## World snapshot (pelvis / head, per key frame)")
    rep.append("| f | tag | P1 pelvis | P1 head | P2 pelvis | P2 head |")
    rep.append("|---|---|---|---|---|---|")
    tags = {0: "start", 10: "grab cue", 13: "lock-up (best contact)",
            16: "lift", 19: "flip apex",
            24: "inverted", 32: "pin impact", 64: "bridge", 90: "hold",
            120: "release", 140: "roll-away", 160: "end"}
    for i, tag in sorted(tags.items()):
        def fmt(w, j):
            v = w[j]
            return f"({v[0]:+.2f},{v[1]:.2f},{v[2]:+.2f})"
        rep.append(f"| {i} | {tag} | {fmt(W1[i],'pelvis')} | "
                   f"{fmt(W1[i],'head')} | {fmt(W2[i],'pelvis')} | "
                   f"{fmt(W2[i],'head')} |")
    rep.append("")

    print("\n".join(rep))
    with open(os.path.join(HERE, "v11_validation_report.md"), "w") as f:
        f.write("\n".join(rep) + "\n")
    return W1, W2


def render_sheets(W1, W2):
    """Paired skeleton sheets (world space), side + front views."""
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt

    LINKS = [
        ('pelvis', 'spineLow'), ('spineLow', 'spineMid'),
        ('spineMid', 'chest'), ('chest', 'neck'), ('neck', 'head'),
        ('chest', 'clavL'), ('clavL', 'shL'), ('shL', 'elL'),
        ('elL', 'haL'),
        ('chest', 'clavR'), ('clavR', 'shR'), ('shR', 'elR'),
        ('elR', 'haR'),
        ('pelvis', 'hipL'), ('hipL', 'knL'), ('knL', 'ftL'),
        ('pelvis', 'hipR'), ('hipR', 'knR'), ('knR', 'ftR'),
    ]
    frames = [(0, "start"), (10, "grab cue f10"), (13, "lock-up f13"),
              (16, "lift f16"),
              (19, "flip apex f19"), (24, "inverted f24"),
              (32, "pin impact f32"), (64, "bridge f64"),
              (90, "hold f90"), (120, "release f120"),
              (140, "roll-away f140"), (160, "end f160")]
    os.makedirs(SHEETS, exist_ok=True)

    def draw(ax, W, view, color):
        def xy(p):
            return (p[0], p[1]) if view == "side" else (p[2], p[1])
        for a, b in LINKS:
            xa, ya = xy(W[a])
            xb, yb = xy(W[b])
            ax.plot([xa, xb], [ya, yb], color=color, lw=2)
        for j, p in W.items():
            x, y = xy(p)
            ax.plot([x], [y], "o", color=color, ms=3)
        # mat line
        ax.axhline(0, color="#888888", lw=1)
        ax.set_aspect("equal")
        if view == "side":
            ax.set_xlim(-2.2, 1.2)
        else:
            ax.set_xlim(-1.2, 1.2)
        ax.set_ylim(-0.15, 2.2)
        ax.set_xticks([])
        ax.set_yticks([])
        for s in ax.spines.values():
            s.set_visible(False)

    n = len(frames)
    fig, axes = plt.subplots(2, n, figsize=(3 * n, 6))
    for col, (i, tag) in enumerate(frames):
        draw(axes[0, col], W1[i], "side", "#2a7fff")
        draw(axes[0, col], W2[i], "side", "#d62728")
        axes[0, col].set_title(f"side {tag}", fontsize=9)
        draw(axes[1, col], W1[i], "front", "#2a7fff")
        draw(axes[1, col], W2[i], "front", "#d62728")
        axes[1, col].set_title(f"front {tag}", fontsize=9)
    fig.suptitle("KoC2 v1.1 German Suplex Hold (3491) -- world space, "
                 "P1 attacker blue, P2 receiver red", fontsize=12)
    fig.tight_layout()
    out = os.path.join(SHEETS, "german_v11_sheet.png")
    fig.savefig(out, dpi=100)
    print(f"wrote {out}")
    plt.close(fig)

    # zoomed key frames, one figure per frame (bigger, for eye-check)
    for i, tag in [(13, "lockup"), (16, "lift"), (19, "apex"),
                   (24, "inverted"), (32, "impact"), (64, "bridge"),
                   (90, "hold")]:
        fig, axes = plt.subplots(1, 2, figsize=(12, 5))
        draw(axes[0], W1[i], "side", "#2a7fff")
        draw(axes[0], W2[i], "side", "#d62728")
        axes[0].set_title(f"side f{i} ({tag})")
        draw(axes[1], W1[i], "front", "#2a7fff")
        draw(axes[1], W2[i], "front", "#d62728")
        axes[1].set_title(f"front f{i} ({tag})")
        fig.suptitle(f"KoC2 v1.1 German -- f{i} {tag} "
                     f"(P1 blue attacker, P2 red receiver)")
        fig.tight_layout()
        out = os.path.join(SHEETS, f"german_v11_f{i:03d}_{tag}.png")
        fig.savefig(out, dpi=110)
        plt.close(fig)
        print(f"wrote {out}")


if __name__ == "__main__":
    W1, W2 = main()
    if "--render-only" not in sys.argv:
        render_sheets(W1, W2)
