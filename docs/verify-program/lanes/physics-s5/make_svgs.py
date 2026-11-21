#!/usr/bin/env python3
"""S5 physics diagrams — SVG versions. Content mirrors the matplotlib PNGs
(s5_physics_architecture.png, s5_physics_formulas.png) and S5_PHYSICS_DESIGN.md.
Every number is a pinned test value from native/tests/test_s5_physics.cpp.
"""
import math

OUT = "/home/hatch/workspace/bannon-verify-and-complete/lanes/physics-s5/bannon/docs/physics"
INK = "#16213e"
TEAL = "#0f3460"
ACCENT = "#e94560"
GOLD = "#f5a623"
BLUE2 = "#2e6da4"
BG = "#f7f7f7"

def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

def text(x, y, s, size=14, color="#222222", anchor="middle", weight="normal", family="sans-serif"):
    return (f'<text x="{x}" y="{y}" font-family="{family}" font-size="{size}" fill="{color}" '
            f'text-anchor="{anchor}" font-weight="{weight}">{esc(s)}</text>')

def vtext(x, y, s, size=12, color="#222222"):
    """Vertical (rotated -90°) axis label, centered on (x, y)."""
    return (f'<text x="{x}" y="{y}" font-family="sans-serif" font-size="{size}" fill="{color}" '
            f'text-anchor="middle" transform="rotate(-90 {x} {y})">{esc(s)}</text>')

def multilines(x, y0, lines, size=14, color="#222222", weight="normal", dy=21):
    out = []
    for i, line in enumerate(lines):
        out.append(text(x, y0 + i * dy, line, size=size, color=color, weight=weight))
    return "\n".join(out)

def rounded_rect(x, y, w, h, rx, fill, stroke, sw=2):
    return (f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="{fill}" '
            f'stroke="{stroke}" stroke-width="{sw}"/>')

# ══ 1. ARCHITECTURE ══
parts = []
parts.append('<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="840" viewBox="0 0 1200 840">')
parts.append(f'<rect width="1200" height="840" fill="{BG}"/>')
parts.append(text(600, 42, "S5 — ONE COHERENT PHYSICS MODEL", size=28, color=INK, weight="bold"))
parts.append(text(600, 70, "Three source games, one model: each architecture governs the layer where it belongs",
                  size=17, color="#444444"))

# Decision layer
parts.append(rounded_rect(100, 92, 1000, 108, 16, INK, INK))
parts.append(text(600, 128, "DECISION LAYER — BANNON_LIFTPHYS  (M5's seam)", size=18, color="#ffffff", weight="bold"))
parts.append(multilines(600, 168, [
    "Lift / Struggle / Exertion / Balance gates — decides WHETHER a move, grab or lift goes,",
    "HOW it goes, and WHAT it costs (stamina / strength).  Gates every layer below.",
], size=14.5, color="#f0f0f0"))

# Arrow + label
parts.append('<line x1="600" y1="200" x2="600" y2="228" stroke="#e94560" stroke-width="2.5"/>')
parts.append('<polygon points="600,236 594,224 606,224" fill="#e94560"/>')
parts.append('<rect x="495" y="202" width="210" height="26" rx="8" fill="#ffffff" stroke="#e94560" stroke-width="1.5"/>')
parts.append(text(600, 220, "gates every layer below", size=14, color=ACCENT, weight="bold"))

# Three layers
def layer_box(x, title, color, lines, footer):
    p = [rounded_rect(x, 240, 360, 250, 16, "#ffffff", color)]
    p.append(text(x + 180, 278, title, size=17, color=color, weight="bold"))
    p.append(multilines(x + 180, 322, lines, size=14))
    p.append(text(x + 180, 472, footer, size=14, color="#222222"))
    return "\n".join(p)

parts.append(layer_box(30, "MOVE EXECUTION", TEAL, [
    "CPW STATE SWITCH", "",
    "Animated while conscious",
    "Ragdoll when incapacitated",
    "Blend back on recovery", "",
    "NOT active ragdoll — the move",
    "choreography stays precise.",
], "bannon_stateswitch.h"))
parts.append(layer_box(420, "GRAB / CLIMB / LOOSE PLAY", ACCENT, [
    "HFF FORCE LAYER", "",
    "Weld grabs · lift-by-force",
    "throws · climbs", "",
    "HFF = force EXECUTION;",
    "BANNON_LIFTPHYS = the",
    "decision layer HFF never had.",
], "bannon_grab.h"))
parts.append(layer_box(810, "FLOPPINESS / STIFFNESS", GOLD, [
    "GB TORQUE-AUTHORITY DIAL", "",
    "PDJoint::blend IS the dial",
    "1.0 posed · 0.0 limp (KO/sell)",
    "ramping during recovery", "",
    "Zero joint motors —",
    "floppy vs stiff is torque",
    "authority, not stiffness.",
], "bannon_ragdoll.h"))

# Supporting laws
parts.append(rounded_rect(30, 512, 1140, 142, 16, "#eef1f6", INK))
parts.append(text(600, 546, "SUPPORTING LAWS — every roll reads the same body", size=17, color=INK, weight="bold"))
parts.append(multilines(600, 586, [
    "Body Description (15 parts · density × volume · 146 POIs · reach 0.77 m)      Condition (Health / Energy / Momentum → one coefficient)",
    "Counter formula (CPW exact: 2% floor, 75% ceiling)      Kickout mash (8 taps/s · 6–24 presses by Condition)      Botch gates (skill / rope-run / springboard)",
    "KO (impulse trigger + damage spike → ONE down state: 3 s, +1 s/KO, cap 6 s)      Velocity damage (5 m/s chest punch = 6.0)      Ropes (verlet, 10 segments)",
    "Safety governors — angular cap 7 rad/s · velocity-delta clamp 1000 m/s² · NaN / huge-force rejection",
], size=13.5))

# UE systems
parts.append(rounded_rect(30, 672, 1140, 142, 16, "#fdf2f4", ACCENT))
parts.append(text(600, 706, "UE SYSTEMS — wired into the resolver, the match manager, the fighter",
                  size=17, color=ACCENT, weight="bold"))
parts.append(multilines(600, 746, [
    "Combat Graph (intent + instigator state + target state → MoveID · resolver consults it FIRST, typed entries are the fallback)",
    "Pre-Match Shot Caller (3 set pieces · shared match-points pool · threshold unlock · 3-slot tracker · promoter bonus via GAS)",
    "Ghoul Meter + Headlock Feed (0–100 · weapon hits +8 · feed +2/s · 3 pose-gated finishers · lingering effect, never a match-ender)",
], size=13.5))
parts.append('</svg>')
open(f"{OUT}/s5_physics_architecture.svg", "w").write("\n".join(parts))
print("wrote s5_physics_architecture.svg")

# ══ 2. FORMULAS ══
parts = []
parts.append('<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="840" viewBox="0 0 1200 840">')
parts.append(f'<rect width="1200" height="840" fill="{BG}"/>')
parts.append(text(600, 42, "S5 — THE FORMULAS, WITH WORKED VALUES", size=28, color=INK, weight="bold"))
parts.append(text(600, 70, "Every value below is asserted by native/tests/test_s5_physics.cpp",
                  size=17, color="#444444"))

def panel(x, y, w, h):
    return f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#ffffff" stroke="#222222" stroke-width="1.5"/>'

# --- Panel 1: counter (top-left) ---
PX, PY, PW, PH = 20, 130, 570, 300
parts.append(text(PX + PW/2, PY - 48, "Counter — P = 2% + 73% × Timing × Mashing × Skill × Momentum × Dizzy × AI",
                  size=13.5, color=INK, weight="bold"))
parts.append(text(PX + PW/2, PY - 28, "Timing = e^(−32t²) · Mashing = (9/10)^(m−1) · Skill = ¾ + ¼S",
                  size=13.5, color=INK))
parts.append(text(PX + PW/2, PY - 8, "Momentum = ½ + ½·min(M_you/(M_opp+⅛), 1) · Dizzy = ¾ if dizzy",
                  size=13.5, color=INK))
parts.append(panel(PX, PY, PW, PH))
base_y = PY + PH - 52          # x-axis baseline
top_y = PY + 22                # plot top (value 0.92)
def cy(v):
    return base_y - (v / 0.92) * (base_y - top_y)
# gridlines + y labels
for v in (0.2, 0.4, 0.6, 0.8):
    parts.append(f'<line x1="{PX+48}" y1="{cy(v):.1f}" x2="{PX+PW-12}" y2="{cy(v):.1f}" stroke="#dddddd" stroke-width="1"/>')
    parts.append(text(PX + 40, cy(v) + 4, f"{v:.1f}", size=11, color="#555555", anchor="end"))
parts.append(vtext(PX + 14, PY + PH/2, "P(Success)"))
counter = [("Perfect", "(t=0, all right)", 0.75, TEAL, "75.0%"),
           ("Near-perfect", "(t=0.05 s)", 0.69387, BLUE2, "69.4%"),
           ("Mid", "(t=0.1 s, dizzy)", 0.30178, GOLD, "30.2%"),
           ("Worst", "(t=1.0 s, all wrong)", 0.02, ACCENT, "2.00%")]
bw = 84
for i, (lab1, lab2, v, col, vlab) in enumerate(counter):
    cx = PX + 132 + i * 127.5
    parts.append(f'<rect x="{cx - bw/2}" y="{cy(v):.1f}" width="{bw}" height="{base_y - cy(v):.1f}" fill="{col}" stroke="#222222" stroke-width="1"/>')
    parts.append(text(cx, cy(v) - 8, vlab, size=14, color="#222222", weight="bold"))
    parts.append(text(cx, base_y + 20, lab1, size=12, color="#222222"))
    parts.append(text(cx, base_y + 38, lab2, size=12, color="#222222"))
parts.append(f'<line x1="{PX+48}" y1="{cy(0.75):.1f}" x2="{PX+PW-12}" y2="{cy(0.75):.1f}" stroke="{TEAL}" stroke-width="1.5" stroke-dasharray="6,4"/>')
parts.append(text(PX + PW - 16, cy(0.75) - 6, "75% ceiling", size=11, color=TEAL, anchor="end"))
parts.append(f'<line x1="{PX+48}" y1="{cy(0.02):.1f}" x2="{PX+PW-12}" y2="{cy(0.02):.1f}" stroke="{ACCENT}" stroke-width="1.5" stroke-dasharray="6,4"/>')
parts.append(vtext(PX + 44, cy(0.02) - 30, "2% floor", size=11, color=ACCENT))

# --- Panel 2: kickout curve (top-right) ---
PX2 = 610
parts.append(text(PX2 + PW/2, PY - 38, "Kickout mash — presses = round(24 − 18 × Condition)",
                  size=13.5, color=INK, weight="bold"))
parts.append(text(PX2 + PW/2, PY - 16, "Max 8 taps/s · mash feeds the kinetic burst (+0.30 reserve)",
                  size=13.5, color=INK))
parts.append(panel(PX2, PY, PW, PH))
kx0, kx1 = PX2 + 48, PX2 + PW - 16
def kx(c):
    return kx0 + c * (kx1 - kx0)
def ky(p):
    return base_y - (p / 28.0) * (base_y - top_y)
for p in (5, 10, 15, 20, 25):
    parts.append(f'<line x1="{kx0}" y1="{ky(p):.1f}" x2="{kx1}" y2="{ky(p):.1f}" stroke="#dddddd" stroke-width="1"/>')
    parts.append(text(kx0 - 8, ky(p) + 4, str(p), size=11, color="#555555", anchor="end"))
for c in (0.0, 0.2, 0.4, 0.6, 0.8, 1.0):
    parts.append(text(kx(c), base_y + 20, f"{c:.1f}", size=11, color="#555555"))
parts.append(vtext(PX2 + 14, PY + PH/2, "Presses needed"))
parts.append(text(PX2 + PW/2, base_y + 40, "Condition  (0 = wrecked, 1 = fresh)", size=12, color="#222222"))
# stepped path: sample C, round(24-18C), step corners
pts = []
prev_p = None
for i in range(101):
    c = i / 100.0
    p = round(24 - 18 * c)
    if prev_p is None:
        pts.append((kx(c), ky(p)))
    elif p != prev_p:
        pts.append((kx(c), ky(prev_p)))
        pts.append((kx(c), ky(p)))
    prev_p = p
pts.append((kx(1.0), ky(round(24 - 18))))
path = "M " + " L ".join(f"{x:.1f},{y:.1f}" for x, y in pts)
parts.append(f'<path d="{path}" fill="none" stroke="{ACCENT}" stroke-width="2.5"/>')
for c, p, lab, dx, dy in [(0.0, 24, "wrecked\n24 presses", 12, -8),
                          (0.5, 15, "half\n15 presses", 12, -8),
                          (0.875, 8, "fresh-ish\n8 presses", -14, -24),
                          (1.0, 6, "fresh\n6 presses", -58, 26)]:
    parts.append(f'<circle cx="{kx(c):.1f}" cy="{ky(p):.1f}" r="6" fill="{INK}"/>')
    for j, line in enumerate(lab.split("\n")):
        parts.append(text(kx(c) + dx, ky(p) + dy + j * 16, line, size=12, color=INK, weight="bold", anchor="start"))

# --- Panel 3: Condition (bottom-left) ---
PY3 = 500
parts.append(text(PX + PW/2, PY3 - 38, "Condition — counter weights 0.25 Health / 0.50 Energy / 0.25 Momentum",
                  size=13.5, color=INK, weight="bold"))
parts.append(text(PX + PW/2, PY3 - 16, "Same body, hot vs cold: high momentum alleviates low health and tiredness",
                  size=13.5, color=INK))
parts.append(panel(PX, PY3, PW, PH))
base3 = PY3 + PH - 52
top3 = PY3 + 22
def cy3(v):
    return base3 - (v / 1.05) * (base3 - top3)
for v in (0.2, 0.4, 0.6, 0.8, 1.0):
    parts.append(f'<line x1="{PX+48}" y1="{cy3(v):.1f}" x2="{PX+PW-12}" y2="{cy3(v):.1f}" stroke="#dddddd" stroke-width="1"/>')
    parts.append(text(PX + 40, cy3(v) + 4, f"{v:.1f}", size=11, color="#555555", anchor="end"))
parts.append(vtext(PX + 14, PY3 + PH/2, "Condition"))
cond = [("Fresh", "(H 1.0, E 1.0, M 0.5)", 0.875, TEAL, "0.875"),
        ("Wrecked-hot", "(H 0.2, E 0.1, M 0.9)", 0.325, GOLD, "0.325"),
        ("Wrecked-cold", "(H 0.2, E 0.1, M 0.1)", 0.125, ACCENT, "0.125")]
for i, (lab1, lab2, v, col, vlab) in enumerate(cond):
    cx = PX + 105 + i * 180
    parts.append(f'<rect x="{cx - bw/2}" y="{cy3(v):.1f}" width="{bw}" height="{base3 - cy3(v):.1f}" fill="{col}" stroke="#222222" stroke-width="1"/>')
    parts.append(text(cx, cy3(v) - 8, vlab, size=14, color="#222222", weight="bold"))
    parts.append(text(cx, base3 + 20, lab1, size=12, color="#222222"))
    parts.append(text(cx, base3 + 38, lab2, size=12, color="#222222"))

# --- Panel 4: KO down time (bottom-right) ---
parts.append(text(PX2 + PW/2, PY3 - 38, "KO down time — 3 s + 1 s per recent KO (cap 6 s) · decay 0.1/s while awake",
                  size=13.5, color=INK, weight="bold"))
parts.append(text(PX2 + PW/2, PY3 - 16, "Velocity damage: 5 m/s chest punch = 6.0 · 8 m/s diving headbutt to head = 26.25",
                  size=13.5, color=INK))
parts.append(panel(PX2, PY3, PW, PH))
def cy4(v):
    return base3 - (v / 7.6) * (base3 - top3)
for v in (1, 2, 3, 4, 5, 6, 7):
    parts.append(f'<line x1="{PX2+48}" y1="{cy4(v):.1f}" x2="{PX2+PW-12}" y2="{cy4(v):.1f}" stroke="#dddddd" stroke-width="1"/>')
    parts.append(text(PX2 + 40, cy4(v) + 4, str(v), size=11, color="#555555", anchor="end"))
parts.append(vtext(PX2 + 14, PY3 + PH/2, "Down time (seconds)"))
ko = [("1st KO", 3, TEAL, "3 s"), ("2nd KO", 4, BLUE2, "4 s"),
      ("3rd KO", 5, GOLD, "5 s"), ("4th+ KO", 6, ACCENT, "6 s")]
for i, (lab, v, col, vlab) in enumerate(ko):
    cx = PX2 + 132 + i * 127.5
    parts.append(f'<rect x="{cx - bw/2}" y="{cy4(v):.1f}" width="{bw}" height="{base3 - cy4(v):.1f}" fill="{col}" stroke="#222222" stroke-width="1"/>')
    parts.append(text(cx, cy4(v) - 8, vlab, size=14, color="#222222", weight="bold"))
    parts.append(text(cx, base3 + 20, lab, size=12, color="#222222"))

parts.append('</svg>')
open(f"{OUT}/s5_physics_formulas.svg", "w").write("\n".join(parts))
print("wrote s5_physics_formulas.svg")
