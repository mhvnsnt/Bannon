#!/usr/bin/env python3
"""V1 visuals lane — Bannon verify-and-complete program.

Renders move-sequence diagrams from the REAL K1 IK data (Bannon PR #139,
branch muse/k1-aki-move-study, assets/moves/ik/aki/) plus program coverage
charts from coordinator-verified numbers.

FK reconstruction note (documented, not invented):
  The sibling converter's fk_frame() sets ONLY the pelvis point to the OM
  height; the rest of the chain stays rooted at Bannon REST pelvis height
  (0.90 m). So the stored FK poses mix frames: pelvis = OM height, all other
  joints = REST-rooted. To draw the body at its true height we translate the
  non-pelvis joints by (pelvis_m - 0.90) — the root translation the converter
  itself describes ("Root: pelvis height from the OM-y channel") but only
  applies to the pelvis point in v1. Relative limb geometry is untouched.
  The FK still cannot show a body lying flat (pelvis hinge is yaw-only), so
  down poses read as crouched — the pelvis-height numbers + trajectory strip
  carry the true up/down story, and the images say so.
"""
import json
import textwrap
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Circle, FancyBboxPatch
import matplotlib.font_manager as fm

DATA = "/home/hatch/workspace/bannon-verify-and-complete/visuals/_k1data/five_moves.json"
OUT = "/home/hatch/workspace/bannon-verify-and-complete/visuals"

BG      = "#0B1220"
PANEL   = "#131F33"
PANEL2  = "#0F1A2B"
TEXT    = "#E8EEF7"
MUTED   = "#94A3B8"
GRID    = "#24334D"
ATT     = "#38BDF8"   # attacker cyan
RECV    = "#FB923C"   # receiver orange
GREEN   = "#34D399"
AMBER   = "#FBBF24"
RED     = "#F87171"
GRAY    = "#64748B"

REST_PELVIS = 0.90
RECV_X0 = 1.25  # display-only horizontal gap between local frames

plt.rcParams.update({
    "figure.facecolor": BG, "axes.facecolor": PANEL,
    "axes.edgecolor": GRID, "axes.labelcolor": TEXT,
    "xtick.color": MUTED, "ytick.color": MUTED,
    "text.color": TEXT, "font.family": "DejaVu Sans",
    "savefig.facecolor": BG,
})

SEGMENTS = [("pelvis","chest"), ("chest","head"),
            ("chest","haL"), ("chest","haR"),
            ("pelvis","ftL"), ("pelvis","ftR")]

def shifted_pose(pose, pelvis_m):
    """Apply the OM root translation the converter omits in v1."""
    dy = pelvis_m - REST_PELVIS
    out = {}
    for j, p in pose.items():
        out[j] = [p[0], p[1] + (0.0 if j == "pelvis" else dy), p[2]]
    return out

def draw_figure(ax, pose, x0, mirror, color):
    def pt(j):
        x, y, _ = pose[j]
        return (x0 - x) if mirror else (x0 + x), y
    for a, b in SEGMENTS:
        xa, ya = pt(a); xb, yb = pt(b)
        ax.plot([xa, xb], [ya, yb], color=color, lw=5.5,
                solid_capstyle="round", solid_joinstyle="round", zorder=3)
    hx, hy = pt("head")
    ax.add_patch(Circle((hx, hy), 0.105, facecolor=color, edgecolor="none",
                        zorder=4))
    for j in ("pelvis", "chest", "haL", "haR", "ftL", "ftR"):
        x, y = pt(j)
        ax.plot([x], [y], "o", color=color, ms=7, zorder=4,
                markeredgecolor=BG, markeredgewidth=1.2)
    px, py = pt("pelvis")
    ax.plot([px], [py], "o", color="white", ms=9, zorder=5,
            markeredgecolor=color, markeredgewidth=2.5)

def keyframes_sorted(m):
    return sorted(m["positioning"]["keyframes"], key=lambda k: k["frame"])

def compute_lims(moves_kfs):
    xs, ys = [], []
    for k in moves_kfs:
        for side, x0, mir in (("attacker", 0.0, False), ("receiver", RECV_X0, True)):
            s = k.get(side)
            if not s:
                continue
            pose = shifted_pose(s["pose"], s["pelvis_m"])
            for j, p in pose.items():
                x = (x0 - p[0]) if mir else (x0 + p[0])
                xs.append(x); ys.append(p[1])
    xmin = min(xs) - 0.35 if xs else -0.9
    xmax = max(xs) + 0.35 if xs else 2.2
    ymax = max(ys) + 0.42 if ys else 2.2
    ymin = min(min(ys) - 0.12, -0.12) if ys else -0.2
    ymin = max(ymin, -0.95)
    return (xmin, xmax), (ymin, ymax)

def render_sequence(move, title, subtitle, srcfile, fname, extra_note=None, stats_note=None):
    kfs = keyframes_sorted(move)
    has_recv = any(k.get("receiver") for k in kfs)
    xlim, ylim = compute_lims(kfs)
    n_panels = len(kfs) + (0 if has_recv else 1)  # Spear gets an info panel
    fig = plt.figure(figsize=(20, 12.2), dpi=100)
    gs = fig.add_gridspec(2, n_panels, height_ratios=[3.4, 1.05],
                          hspace=0.55, wspace=0.10,
                          left=0.04, right=0.975, top=0.80, bottom=0.205)
    # ---- title block ----
    fig.text(0.04, 0.965, title, fontsize=30, fontweight="bold", color=TEXT, va="top")
    fig.text(0.04, 0.925, subtitle, fontsize=15.5, color=MUTED, va="top")
    fig.text(0.975, 0.965, "DATA RECONSTRUCTION", fontsize=15, fontweight="bold",
             color=AMBER, va="top", ha="right")
    fig.text(0.975, 0.925, "FK stick figures from real clip data — not in-game footage",
             fontsize=13.5, color=MUTED, va="top", ha="right")
    # legend
    fig.text(0.04, 0.885, "● Attacker", fontsize=15, color=ATT, va="top", fontweight="bold")
    if has_recv:
        fig.text(0.145, 0.885, "● Receiver", fontsize=15, color=RECV, va="top", fontweight="bold")
        lx = 0.255
    else:
        fig.text(0.145, 0.885, "● Receiver — NO DATA (see last panel)", fontsize=15,
                 color=AMBER, va="top", fontweight="bold")
        lx = 0.44
    fig.text(lx, 0.885, "○ white dot = pelvis (OM height, the measured signal)",
             fontsize=13.5, color=MUTED, va="top")
    # ---- panels ----
    for i, k in enumerate(kfs):
        ax = fig.add_subplot(gs[0, i])
        ax.set_facecolor(PANEL)
        for s in ("top", "right"):
            ax.spines[s].set_visible(False)
        ax.set_xlim(*xlim); ax.set_ylim(*ylim)
        ax.set_xticks([]); ax.set_yticks([])
        ax.set_aspect("equal")
        ax.set_anchor("S")  # keep panel bottoms (and titles) aligned when aspect shrinks the box
        # mat band + ground line
        ax.axhspan(ylim[0], 0, color="#1A2740", zorder=0)
        ax.axhline(0, color="#3B82F6", lw=2.0, zorder=1)
        ax.text(xlim[0] + 0.04, 0.06, "MAT", fontsize=11, color="#60A5FA",
                va="bottom", fontweight="bold")
        a = k["attacker"]
        draw_figure(ax, shifted_pose(a["pose"], a["pelvis_m"]), 0.0, False, ATT)
        r = k.get("receiver")
        if r:
            draw_figure(ax, shifted_pose(r["pose"], r["pelvis_m"]), RECV_X0, True, RECV)
        # height reference lines
        ax.plot([xlim[0] + 0.02, xlim[0] + 0.02], [0, a["pelvis_m"]],
                color=ATT, lw=1.4, ls=(0, (2, 2)), alpha=0.7, zorder=2)
        # panel title
        ax.set_title(f"{k['name'].replace('_', ' ').upper()}\n"
                     f"f{k['frame']}  ·  {k['t_s']:.2f}s",
                     fontsize=16, fontweight="bold", color=TEXT, pad=6)
        # labels (with backing so figures never hide them)
        lblbox = dict(facecolor=PANEL, alpha=0.78, edgecolor="none", pad=2.5)
        ytxt = ylim[0] + 0.06
        ax.text(xlim[0] + 0.05, ylim[1] - 0.10,
                f"Att pelvis {a['pelvis_m']:.2f} m", fontsize=13.5,
                color=ATT, va="top", fontweight="bold", bbox=lblbox)
        if r:
            ax.text(xlim[0] + 0.05, ylim[1] - 0.32,
                    f"Recv pelvis {r['pelvis_m']:.2f} m", fontsize=13.5,
                    color=RECV, va="top", fontweight="bold", bbox=lblbox)
            rel = k.get("rel_height_m")
            if rel is not None:
                ax.text(xlim[0] + 0.05, ylim[1] - 0.54,
                        f"rel height {rel:+.2f} m", fontsize=12.5,
                        color=MUTED, va="top", bbox=lblbox)
        # state tags (derived from real pelvis heights only) — bottom-left, stacked
        tag_y = ylim[0] + 0.16
        def tag(side, pelvis_m, x0):
            nonlocal tag_y
            if pelvis_m < 0.30:
                ax.text(xlim[0] + 0.05, tag_y, "▼ RECEIVER ON THE MAT" if side == "r" else "▼ ATTACKER ON THE MAT",
                        fontsize=12.5, color="#FCA5A5", fontweight="bold", ha="left", va="bottom")
                tag_y += 0.26
            elif pelvis_m > 1.30:
                ax.text(xlim[0] + 0.05, tag_y, "▲ RECEIVER AIRBORNE" if side == "r" else "▲ ATTACKER AIRBORNE",
                        fontsize=12.5, color="#FDE68A", fontweight="bold", ha="left", va="bottom")
                tag_y += 0.26
        tag("a", a["pelvis_m"], 0.0)
        if r:
            tag("r", r["pelvis_m"], RECV_X0)
    # ---- info panel for Spear (no receiver data) ----
    if not has_recv:
        ax = fig.add_subplot(gs[0, len(kfs)])
        ax.set_facecolor(PANEL2)
        for s in ax.spines.values():
            s.set_color(AMBER); s.set_linewidth(1.5)
        ax.set_xticks([]); ax.set_yticks([])
        ax.set_xlim(0, 1); ax.set_ylim(0, 1)
        ax.set_title("RECEIVER", fontsize=16.5, fontweight="bold", color=AMBER, pad=8)
        ax.text(0.5, 0.82, "NO DATA", fontsize=26, fontweight="bold",
                color=AMBER, ha="center", va="center")
        ax.text(0.5, 0.58,
                "No dedicated receiver clip\nfor Spear exists in the\n"
                "No Mercy bank. AKI plays a\ngeneric system-range\n"
                "reaction for running\nattacks like this.",
                fontsize=14.5, color=TEXT, ha="center", va="center", linespacing=1.5)
        ax.text(0.5, 0.20,
                "Nearest victim-side clip:\nthe (Reversal 1) phase P2\n"
                "(roles swapped) — recorded\nas a candidate in the K1\n"
                "file, never as the pair.",
                fontsize=13, color=MUTED, ha="center", va="center", linespacing=1.5)
    # ---- trajectory strip ----
    axT = fig.add_subplot(gs[1, :])
    axT.set_facecolor(PANEL2)
    for s in ("top", "right"):
        axT.spines[s].set_visible(False)
    ts = [k["t_s"] for k in kfs]
    ap = [k["attacker"]["pelvis_m"] for k in kfs]
    rp = [k["receiver"]["pelvis_m"] for k in kfs] if has_recv else None
    ymax = max(ap + (rp or [0])) * 1.30 + 0.18
    axT.set_ylim(-0.12, ymax)
    axT.plot(ts, ap, "-o", color=ATT, lw=3, ms=9, label="Attacker pelvis (OM)")
    for i, (t, v) in enumerate(zip(ts, ap)):
        off = (-34, 12) if (rp and abs(v - rp[i]) < 0.25) else (0, 12)
        axT.annotate(f"{v:.2f}", (t, v), textcoords="offset points",
                     xytext=off, fontsize=13, color=ATT, ha="center",
                     fontweight="bold")
    if has_recv:
        axT.plot(ts, rp, "-o", color=RECV, lw=3, ms=9, label="Receiver pelvis (OM)")
        for i, (t, v) in enumerate(zip(ts, rp)):
            off = (10, -24) if abs(v - ap[i]) < 0.25 else (0, -24)
            axT.annotate(f"{v:.2f}", (t, v), textcoords="offset points",
                         xytext=off, fontsize=13, color=RECV, ha="center",
                         fontweight="bold")
    axT.axhline(0, color="#3B82F6", lw=1.5)
    axT.set_ylabel("pelvis height (m)", fontsize=13.5)
    axT.set_xlabel("time (s) — keyframes only", fontsize=13.5)
    axT.set_title("Pelvis height — the measured up/down story (OM-derived, frame-independent)",
                  fontsize=15.5, fontweight="bold", color=TEXT, loc="left", pad=8)
    axT.tick_params(labelsize=12.5)
    axT.grid(axis="y", color=GRID, lw=0.8)
    axT.legend(loc="upper right", bbox_to_anchor=(1.0, 1.42), fontsize=12.5,
               frameon=False, ncol=2)
    axT.set_xlim(min(ts) - 0.06, max(ts) + 0.06)
    # ---- stats + caveat ----
    rx = move.get("reaction") or {}
    att, recv = move["attacker"], move.get("receiver")
    stats = (f"Attacker clip {att['file_id']} ({att['nframes']}f, {att['duration_s']:.2f}s)  ·  "
             f"Bannon clip {att.get('bannon_clip', '—')}")
    if recv:
        stats += (f"   |   Receiver clip {recv['file_id']} ({recv['nframes']}f, {recv['duration_s']:.2f}s)"
                  f"  ·  Bannon clip {recv.get('bannon_clip', '—')}")
    if rx.get("fall"):
        f = rx["fall"]; b = rx.get("bounce", {})
        stats += (f"\nDrop {f['drop_m']:.2f} m in {f['frames']}f  ·  "
                  f"max fall speed {f['max_down_speed_mps']:.1f} m/s  ·  "
                  f"bounce {b.get('count', 0)}  ·  "
                  f"receiver reacts from frame {rx.get('reaction_start_frame', '—')}")
    else:
        stats += "\nNo receiver trajectory — no drop / fall / bounce data exists for this move."
    if stats_note:
        stats += f"\n{stats_note}"
    n_stats = stats.count("\n") + 1
    fig.text(0.04, 0.132, stats, fontsize=13.5, color=TEXT, va="top", linespacing=1.45)
    caveat = ("CAVEAT — FK poses are per-performer local frames; horizontal spacing is display-only (the bank has no shared world frame). "
              "Receiver mirrored to face attacker. Root height = OM pelvis height (REST 0.90 m). FK is rotation-only, yaw-only pelvis — "
              "it cannot show a body lying flat: when a performer is down, trust the pelvis-height numbers, not the figure's posture. "
              "Handedness unverified.")
    caveat_wrapped = "\n".join(textwrap.wrap(caveat, width=195))
    caveat_y = 0.132 - 0.0235 * n_stats - 0.008
    fig.text(0.04, caveat_y, caveat_wrapped, fontsize=11.5, color=MUTED, va="top",
             linespacing=1.45, ha="left")
    fig.text(0.04, 0.005,
             f"Source: Bannon PR #139, branch muse/k1-aki-move-study — assets/moves/ik/aki/no-mercy/by-category/{srcfile}  ·  "
             f"K1 lane (K1_AKI_IK.md)  ·  rendered 2026-11-19",
             fontsize=11.5, color=MUTED, va="bottom")
    if extra_note:
        fig.text(0.975, 0.005, extra_note, fontsize=11.5, color=AMBER,
                 va="bottom", ha="right")
    fig.savefig(f"{OUT}/{fname}", dpi=100)
    plt.close(fig)
    print("wrote", fname)

# ---------------------------------------------------------------- charts
def stacked_hbar(ax, labels, segments, totals, notes=None, xmax=None, xlabel="moves"):
    """Stacked horizontal bars. In-bar labels only when the segment is wide
    enough for its text; otherwise the numbers go in the post-bar note."""
    notes = notes or [""] * len(labels)
    y = list(range(len(labels)))[::-1]
    for yi, segs, tot, note in zip(y, segments, totals, notes):
        left = 0
        for val, color, lab in segs:
            if val <= 0:
                continue
            ax.barh(yi, val, left=left, color=color, height=0.62,
                    edgecolor=BG, linewidth=1.5)
            # in-bar only if the segment fits its label (~6% of axis + per-char)
            need = 0.045 + 0.006 * len(lab)
            if xmax and (val / xmax) >= need:
                ax.text(left + val / 2, yi, lab, ha="center", va="center",
                        fontsize=15, fontweight="bold", color="#0B1220")
            left += val
        post = f"total {tot:,}"
        if note:
            post += f"  ·  {note}"
        ax.text(left + max(25, (xmax or left) * 0.015), yi, post,
                va="center", fontsize=15, color=TEXT, fontweight="bold")
    ax.set_yticks(y)
    ax.set_yticklabels(labels, fontsize=16)
    ax.set_xlabel(xlabel, fontsize=14)
    ax.tick_params(labelsize=13)
    ax.grid(axis="x", color=GRID, lw=0.8)
    for s in ("top", "right", "left"):
        ax.spines[s].set_visible(False)
    if xmax:
        ax.set_xlim(0, xmax)

def chart_base(title, subtitle, figsize=(16, 9)):
    fig, ax = plt.subplots(figsize=figsize, dpi=100)
    fig.patch.set_facecolor(BG)
    ax.set_facecolor(BG)
    fig.suptitle(title, fontsize=26, fontweight="bold", color=TEXT, x=0.03, ha="left")
    fig.text(0.03, 0.90, subtitle, fontsize=15, color=MUTED, va="top")
    fig.subplots_adjust(left=0.30, right=0.94, top=0.82, bottom=0.13)
    return fig, ax

def chart_k1_coverage():
    fig, ax = chart_base("K1 coverage — AKI move study (real clip data)",
                         "Full = attacker + receiver clips both in the bank  ·  Partial = one side only  ·  Gap = no clip data at all")
    labels = ["No Mercy base moves", "VPW2 unique moves",
              "2K DataTable (main)", "2K DataTable (+ PR #127)"]
    segs = [
        [(605, GREEN, "605 full"), (1021, AMBER, "1,021 partial")],
        [(1512, GREEN, "1,512 full"), (1031, AMBER, "1,031 partial")],
        [(7, GREEN, "7 full"), (3, AMBER, "3 partial"), (165, RED, "165 gap")],
        [(24, GREEN, "24 full"), (7, AMBER, "7 partial"), (144, RED, "144 gap")],
    ]
    stacked_hbar(ax, labels, segs, [1626, 2543, 175, 175],
                 notes=["", "", "7 full · 3 partial · 165 gap",
                        "24 full · 7 partial · 144 gap"],
                 xmax=2900)
    fig.text(0.03, 0.045, "No Mercy: 605 full (37%) · 1,021 partial (63%) · 0 gap   |   VPW2: 1,512 full (59%) · 1,031 partial (41%) · 0 gap",
             fontsize=13.5, color=MUTED)
    fig.text(0.03, 0.015, "Source: K1 lane index.json — Bannon PR #139, branch muse/k1-aki-move-study · verified 2026-11-19",
             fontsize=12, color=MUTED)
    fig.savefig(f"{OUT}/chart_k1-coverage.png", dpi=100)
    plt.close(fig); print("wrote chart_k1-coverage.png")

def chart_moves_wired():
    fig, ax = chart_base("Moves wired — how much of each game's move set is linked to clips",
                         "Linked = move has a clip wired in Bannon  ·  Unlinked = no clip wired yet")
    labels = ["VPW2 movesets\n(98 wrestlers)", "No Mercy universe",
              "WrestleMania XIX clips", "2K DataTable"]
    segs = [
        [(10765, GREEN, "10,765 linked"), (3353, GRAY, "3,353 unlinked*")],
        [(545, GREEN, "545 wired"), (1081, GRAY, "1,081 not wired")],
        [(1905, GRAY, "1,905 registered, 0 named")],
        [(31, GREEN, "31 linked"), (144, GRAY, "144 not linked")],
    ]
    stacked_hbar(ax, labels, segs, [14118, 1626, 1905, 175],
                 notes=["", "545 wired · 1,081 not wired",
                        "0 named", "31 linked · 144 not linked"],
                 xmax=16200)
    fig.text(0.03, 0.045, "* VPW2's 3,353 unlinked entries are ALL unnamed moveset slots (empty/unused) — zero named VPW2 moves lack clips (K1).",
             fontsize=13.5, color=MUTED)
    fig.text(0.03, 0.015, "Source: coordinator-verified program numbers, 2026-11-19 · VPW2 unlinked count cross-checked against K1 index.json (3,353)",
             fontsize=12, color=MUTED)
    fig.savefig(f"{OUT}/chart_moves-wired.png", dpi=100)
    plt.close(fig); print("wrote chart_moves-wired.png")

def chart_bios():
    fig, ax = chart_base("Bios landed — 416 / 416",
                         "Every wrestler bio landed: Section A + Section B + Section C",
                         figsize=(16, 6.5))
    stacked_hbar(ax, ["Bios landed"],
                 [[(111, "#60A5FA", "Section A · 111"),
                   (137, "#A78BFA", "Section B · 137"),
                   (168, GREEN, "Section C · 168")]],
                 [416], xmax=520, xlabel="bios")
    fig.text(0.03, 0.015, "Source: coordinator-verified program numbers, 2026-11-19 (111 + 137 + 168 = 416)",
             fontsize=12, color=MUTED)
    fig.savefig(f"{OUT}/chart_bios.png", dpi=100)
    plt.close(fig); print("wrote chart_bios.png")

def chart_book_matches():
    fig, ax = chart_base("Book matches — 65 of 481 placed",
                         "Matches from Mars's Off the Top Rope books, matched to Bannon canon",
                         figsize=(16, 6.5))
    stacked_hbar(ax, ["Book matches"],
                 [[(53, GREEN, "53 approved"),
                   (12, AMBER, "12 proposed (round 2)"),
                   (416, GRAY, "416 remaining")]],
                 [481], xmax=620, xlabel="")
    fig.text(0.03, 0.045, "53 approved  ·  12 proposed (round 2)  ·  416 remaining  ·  65 of 481 placed (13.5%)",
             fontsize=14, color=TEXT, fontweight="bold")
    fig.text(0.03, 0.015, "Source: coordinator-verified program numbers, 2026-11-19 (53 approved + 12 proposed round 2, of 481)",
             fontsize=12, color=MUTED)
    fig.savefig(f"{OUT}/chart_book-matches.png", dpi=100)
    plt.close(fig); print("wrote chart_book-matches.png")

# ---------------------------------------------------------------- main
def main():
    moves = json.load(open(DATA))
    render_sequence(
        moves["Rock Bottom"],
        "ROCK BOTTOM — No Mercy",
        "Sequence reconstructed from No Mercy clip data (K1)  ·  Front Special Grapple  ·  70f attacker / 68f receiver  ·  1.17s",
        "front-special-grapple.json", "seq_rock-bottom.png")
    render_sequence(
        moves["Stone Cold Stunner"],
        "CORE STUNNER — No Mercy",
        "Sequence reconstructed from No Mercy clip data (K1)  ·  Stone Cold Stunner (1228/1229)  ·  36f / 39f  ·  0.65s",
        "front-special-grapple.json", "seq_core-stunner.png",
        stats_note="Note: “Core Stunner” is the Bannon DataTable name; the AKI source move is Stone Cold Stunner.")
    render_sequence(
        moves["Spear"],
        "SPEAR — No Mercy",
        "Sequence reconstructed from No Mercy clip data (K1)  ·  Running Attack  ·  attacker only — 26f  ·  0.43s",
        "running-attack.json", "seq_spear.png",
        extra_note="Coverage: PARTIAL — no receiver clip in the bank")
    render_sequence(
        moves["German Suplex Pin"],
        "GERMAN SUPLEX PIN — No Mercy",
        "Sequence reconstructed from No Mercy clip data (K1)  ·  Back Strong Grapple  ·  22f / 22f  ·  0.37s",
        "back-strong-grapple.json", "seq_german-suplex-pin.png",
        stats_note="Note: the pin is in the data — the receiver ends held at 0.59 m pelvis height, not flat on the mat (0.18 m).")
    render_sequence(
        moves["Frog Splash"],
        "FROG SPLASH — No Mercy",
        "Sequence reconstructed from No Mercy clip data (K1)  ·  Strong Flying Attack to Laying Opponent  ·  15f / 7f  ·  0.25s",
        "strong-flying-attack-to-laying-opponent.json", "seq_frog-splash.png",
        stats_note="Note: no lift-peak keyframe — the receiver starts on the mat, so peak = frame 0; the receiver clip is only 7 frames.")
    chart_k1_coverage()
    chart_moves_wired()
    chart_bios()
    chart_book_matches()

if __name__ == "__main__":
    main()
