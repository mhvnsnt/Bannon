#!/usr/bin/env python3
"""S5 physics diagrams — PNG renders (matplotlib). Content mirrors the hand-authored
SVGs (s5_physics_architecture.svg, s5_physics_formulas.svg) and docs/physics/S5_PHYSICS_DESIGN.md.
Every number on these charts is a pinned test value from native/tests/test_s5_physics.cpp.
"""
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch
import numpy as np

OUT = "/home/hatch/workspace/bannon-verify-and-complete/lanes/physics-s5/bannon/docs/physics"

DARK = "#1a1a2e"
INK = "#16213e"
ACCENT = "#e94560"
TEAL = "#0f3460"
GOLD = "#f5a623"
LIGHT = "#e8e8e8"
MID = "#a8b2c1"

def box(ax, x, y, w, h, title, body, face, edge, title_size=13, body_size=10.5,
        title_color=None, body_color="#222222", body_top=0.10):
    ax.add_patch(FancyBboxPatch((x, y), w, h, boxstyle="round,pad=0.012,rounding_size=0.02",
                                fc=face, ec=edge, lw=2))
    tc = title_color if title_color is not None else (edge if face == "#ffffff" else "#ffffff")
    ax.text(x + w/2, y + h - 0.035, title, ha="center", va="top", fontsize=title_size,
            fontweight="bold", color=tc)
    ax.text(x + w/2, y + h - body_top, body, ha="center", va="top", fontsize=body_size,
            color=body_color, linespacing=1.5)

# ── 1. ARCHITECTURE ──────────────────────────────────────────────────────────────
fig, ax = plt.subplots(figsize=(15, 10.5))
ax.set_xlim(0, 1); ax.set_ylim(0, 1); ax.axis("off")
ax.set_facecolor("#f7f7f7")
ax.text(0.5, 0.975, "S5 — ONE COHERENT PHYSICS MODEL", ha="center", va="top",
        fontsize=20, fontweight="bold", color=INK)
ax.text(0.5, 0.948, "Three source games, one model: each architecture governs the layer where it belongs",
        ha="center", va="top", fontsize=12.5, color="#444444")

# Decision layer (top, full width)
box(ax, 0.08, 0.79, 0.84, 0.125,
    "DECISION LAYER — BANNON_LIFTPHYS  (M5's seam)",
    "Lift / Struggle / Exertion / Balance gates — decides WHETHER a move, grab or lift goes,\n"
    "HOW it goes, and WHAT it costs (stamina / strength).  Gates every layer below.",
    INK, INK, body_color="#f0f0f0")
ax.add_patch(FancyArrowPatch((0.5, 0.79), (0.5, 0.76), arrowstyle="-|>", mutation_scale=22,
                             color=ACCENT, lw=2.5))
ax.text(0.5, 0.772, "gates every layer below", ha="center", va="center", fontsize=10.5,
        color=ACCENT, fontweight="bold",
        bbox=dict(boxstyle="round,pad=0.25", fc="#ffffff", ec=ACCENT, lw=1))

# Three layers
box(ax, 0.03, 0.445, 0.30, 0.31,
    "MOVE EXECUTION",
    "CPW STATE SWITCH\n\n"
    "Animated while conscious\n"
    "Ragdoll when incapacitated\n"
    "Blend back on recovery\n\n"
    "NOT active ragdoll — the move\n"
    "choreography stays precise.\n\n"
    "bannon_stateswitch.h",
    "#ffffff", TEAL, body_size=10)
box(ax, 0.35, 0.445, 0.30, 0.31,
    "GRAB / CLIMB / LOOSE PLAY",
    "HFF FORCE LAYER\n\n"
    "Weld grabs · lift-by-force\n"
    "throws · climbs\n\n"
    "HFF = force EXECUTION;\n"
    "BANNON_LIFTPHYS = the\n"
    "decision layer HFF\n"
    "never had.\n\n"
    "bannon_grab.h",
    "#ffffff", ACCENT, body_size=10)
box(ax, 0.67, 0.445, 0.30, 0.31,
    "FLOPPINESS / STIFFNESS",
    "GB TORQUE-AUTHORITY DIAL\n\n"
    "PDJoint::blend IS the dial\n"
    "1.0 posed · 0.0 limp (KO/sell)\n"
    "ramping during recovery\n\n"
    "Zero joint motors —\n"
    "floppy vs stiff is torque\n"
    "authority, not stiffness.\n\n"
    "bannon_ragdoll.h",
    "#ffffff", GOLD, body_size=10)

# Supporting laws row
box(ax, 0.03, 0.235, 0.94, 0.185,
    "SUPPORTING LAWS — every roll reads the same body",
    "Body Description (15 parts · density × volume · 146 POIs · reach 0.77 m)      Condition (Health / Energy / Momentum → one coefficient)\n"
    "Counter formula (CPW exact: 2% floor, 75% ceiling)      Kickout mash (8 taps/s · 6–24 presses by Condition)      Botch gates (skill / rope-run / springboard)\n"
    "KO (impulse trigger + damage spike → ONE down state: 3 s, +1 s/KO, cap 6 s)      Velocity damage (5 m/s chest punch = 6.0)      Ropes (verlet, 10 segments)\n"
    "Safety governors — angular cap 7 rad/s · velocity-delta clamp 1000 m/s² · NaN / huge-force rejection",
    "#eef1f6", INK, title_size=12, body_size=9.5, title_color=INK)

# UE systems row
box(ax, 0.03, 0.025, 0.94, 0.185,
    "UE SYSTEMS — wired into the resolver, the match manager, the fighter",
    "Combat Graph (intent + instigator state + target state → MoveID · resolver consults it FIRST, typed entries are the fallback)\n"
    "Pre-Match Shot Caller (3 set pieces · shared match-points pool · threshold unlock · 3-slot tracker · promoter bonus via GAS)\n"
    "Ghoul Meter + Headlock Feed (0–100 · weapon hits +8 · feed +2/s · 3 pose-gated finishers · lingering effect, never a match-ender)",
    "#fdf2f4", ACCENT, title_size=12, body_size=9.5, title_color=ACCENT)

plt.tight_layout()
plt.savefig(f"{OUT}/s5_physics_architecture.png", dpi=150, facecolor="#f7f7f7")
plt.close()
print("wrote s5_physics_architecture.png")

# ── 2. FORMULAS ────────────────────────────────────────────────────────────────
fig = plt.figure(figsize=(15, 10.5))
fig.patch.set_facecolor("#f7f7f7")
fig.suptitle("S5 — THE FORMULAS, WITH WORKED VALUES", fontsize=20, fontweight="bold", color=INK, y=0.97)
fig.text(0.5, 0.935, "Every value below is asserted by native/tests/test_s5_physics.cpp",
         ha="center", fontsize=12.5, color="#444444")

# (1) Counter formula
ax1 = fig.add_subplot(2, 2, 1)
ax1.set_facecolor("#ffffff")
labels = ["Perfect\n(t=0, all right)", "Near-perfect\n(t=0.05 s)", "Mid\n(t=0.1 s, dizzy)", "Worst\n(t=1.0 s, all wrong)"]
vals = [0.75, 0.69387, 0.30178, 0.02]
bars = ax1.bar(labels, vals, color=[TEAL, "#2e6da4", GOLD, ACCENT], width=0.62, edgecolor="#222222", lw=0.8)
for b, v in zip(bars, vals):
    ax1.text(b.get_x() + b.get_width()/2, v + 0.03, f"{v:.2%}" if v < 0.1 else f"{v:.1%}",
             ha="center", fontsize=12, fontweight="bold", color="#222222")
ax1.set_ylim(0, 0.92)
ax1.set_ylabel("P(Success)", fontsize=11)
ax1.set_title("Counter — P = 2% + 73% × Timing × Mashing × Skill × Momentum × Dizzy × AI\n"
              "Timing = e^(−32t²) · Mashing = (9/10)^(m−1) · Skill = ¾ + ¼S\n"
              "Momentum = ½ + ½·min(M_you/(M_opp+⅛), 1) · Dizzy = ¾ if dizzy",
              fontsize=9.5, color=INK, pad=10)
ax1.axhline(0.75, color=TEAL, ls="--", lw=1)
ax1.text(3.45, 0.76, "75% ceiling", fontsize=9, color=TEAL, ha="right")
ax1.axhline(0.02, color=ACCENT, ls="--", lw=1)
ax1.text(-0.45, 0.045, "2% floor", fontsize=9, color=ACCENT, ha="left")
ax1.tick_params(labelsize=10)
ax1.grid(axis="y", alpha=0.25)

# (2) Kickout presses curve
ax2 = fig.add_subplot(2, 2, 2)
ax2.set_facecolor("#ffffff")
C = np.linspace(0, 1, 200)
presses = np.round(24 - 18 * C)
ax2.plot(C, presses, color=ACCENT, lw=2.5)
for c, p, lab, off in [(0.0, 24, "wrecked\n24 presses", (8, 10)),
                      (0.5, 15, "half\n15 presses", (8, 10)),
                      (0.875, 8, "fresh-ish\n8 presses", (-18, 14)),
                      (1.0, 6, "fresh\n6 presses", (-72, -26))]:
    ax2.plot([c], [p], "o", color=INK, ms=8)
    ax2.annotate(lab, (c, p), textcoords="offset points", xytext=off, fontsize=10,
                 fontweight="bold", color=INK)
ax2.set_xlabel("Condition  (0 = wrecked, 1 = fresh)", fontsize=11)
ax2.set_ylabel("Presses needed", fontsize=11)
ax2.set_title("Kickout mash — presses = round(24 − 18 × Condition)\n"
              "Max 8 taps/s · mash feeds the kinetic burst (+0.30 reserve)",
              fontsize=10.5, color=INK, pad=10)
ax2.set_xlim(-0.03, 1.05); ax2.set_ylim(0, 28)
ax2.tick_params(labelsize=10)
ax2.grid(alpha=0.25)

# (3) Condition bars
ax3 = fig.add_subplot(2, 2, 3)
ax3.set_facecolor("#ffffff")
clabels = ["Fresh\n(H 1.0, E 1.0, M 0.5)", "Wrecked-hot\n(H 0.2, E 0.1, M 0.9)", "Wrecked-cold\n(H 0.2, E 0.1, M 0.1)"]
cvals = [0.875, 0.325, 0.125]
bars3 = ax3.bar(clabels, cvals, color=[TEAL, GOLD, ACCENT], width=0.55, edgecolor="#222222", lw=0.8)
for b, v in zip(bars3, cvals):
    ax3.text(b.get_x() + b.get_width()/2, v + 0.03, f"{v:.3f}", ha="center", fontsize=12,
             fontweight="bold", color="#222222")
ax3.set_ylim(0, 1.05)
ax3.set_ylabel("Condition", fontsize=11)
ax3.set_title("Condition — counter weights 0.25 Health / 0.50 Energy / 0.25 Momentum\n"
              "Same body, hot vs cold: high momentum alleviates low health and tiredness",
              fontsize=10.5, color=INK, pad=10)
ax3.tick_params(labelsize=10)
ax3.grid(axis="y", alpha=0.25)

# (4) KO down-time + velocity damage
ax4 = fig.add_subplot(2, 2, 4)
ax4.set_facecolor("#ffffff")
klabels = ["1st KO", "2nd KO", "3rd KO", "4th+ KO"]
kvals = [3, 4, 5, 6]
bars4 = ax4.bar(klabels, kvals, color=[TEAL, "#2e6da4", GOLD, ACCENT], width=0.55, edgecolor="#222222", lw=0.8)
for b, v in zip(bars4, kvals):
    ax4.text(b.get_x() + b.get_width()/2, v + 0.15, f"{v} s", ha="center", fontsize=12,
             fontweight="bold", color="#222222")
ax4.set_ylim(0, 7.6)
ax4.set_ylabel("Down time (seconds)", fontsize=11)
ax4.set_title("KO down time — 3 s + 1 s per recent KO (cap 6 s) · decay 0.1/s while awake\n"
              "Velocity damage: 5 m/s chest punch = 6.0 · 8 m/s diving headbutt to head = 26.25",
              fontsize=10.5, color=INK, pad=10)
ax4.tick_params(labelsize=10)
ax4.grid(axis="y", alpha=0.25)

plt.tight_layout(rect=[0, 0, 1, 0.92])
plt.savefig(f"{OUT}/s5_physics_formulas.png", dpi=150, facecolor="#f7f7f7")
plt.close()
print("wrote s5_physics_formulas.png")
