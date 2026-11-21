# Def Jam: Fight for NY — systems (via the Western Heart teardown)

Evidence standard: FFNY's systems were extracted and verified by the
Western Heart teardown lane (Oct 2026) from the game's own disc files;
this doc **summarizes and cross-links** those findings (sources named per
section) and keys them to the CD steal list. Nothing here was re-derived
in the wire-up lane; the one open verification (GRE payload ISO ≡ WH
disc) is logged in INVENTORY.md. Per the FREE-GAME RULE, only the craft
is keyed to CD — no EA/AKI assets, names, or likenesses transfer.

## One grappling core, five fighting styles → A1

(WH ANIMATION-FINDINGS.md §1–2, from `FIGHTER.XML` + `AKI_CFG.XML` +
`MOTION/WRES_ALL.VIV` on the disc.) The AKI wrestling core survived into
EA Chicago's street fighter intact (the disc still ships `AKI_CFG.XML`
with its animation toggles and a `pause_use_aki` flag). 142 fighters
across five styles (STF/MAR/WRE/SUB/KIC) share **one grapple system**:
strikes are style-specific; grapples run the same state machine for
everyone, with the style selecting which `wresNNN` animation set and
which WAZA moves fire. The move database `MAIN_ALL.DAT` (magic `WAZA`)
holds **676 named moves** in plaintext. Controls stay minimal: two strike
buttons + one grapple button + run, weak/strong on analog tap-vs-hold;
front/back grapples and environmental grapples (crowd holds, car hoods,
walls). **CD keying (A1):** build one grapple state machine
(grab → struggle → throw/hold) and skin per-fighter move tables on top —
the architecture that lets a small roster still feel deep.

## Momentum → BLAZIN' → finisher: the two-gate economy → A1/A4

(WH ANIMATION-FINDINGS.md §3.) Landing strikes/grapples/taunts fills the
**momentum meter**; full meter switches **BLAZIN' mode** on; in BLAZIN',
grapple + stick direction fires the fighter's authored **Blazin' move**
— a dedicated finisher bank (`BLAZIN.VIV`, separate from `WRES_ALL.VIV`;
finishers are authored content, not scaled normals). KO attacks only
work when the victim is in the health bar's red **danger zone** — so a
finisher needs **both** a full resource **and** a victim state.
**CD keying:** CD's MEGA SUPER already gates on the energy bar; FFNY adds
the second gate (victim state) and the taunt-as-income rule (taunts feed
the meter — showing off is a combat verb). This is also the write-up
Part B pillar for Concrete Dragon 2 (Def Jam named as a CD2 source).

## Motion data architecture → A1

(WH ANIMATION-FINDINGS.md §4.) Per-move triplets in `WRES_ALL.VIV` (423
files, sets `wres001`–`wres141`): `.mnl` (move header/script bytecode,
`10 fb` records), `.ord` (payload with embedded EAGL object), `.orl`.
Camera work is data too (`CAMERA.XML`, 143 KB). The full format work —
BIGF quirks, the `10 fb` record wrapper, the EAGL spec — lives in WH
TEARDOWN.md + EAGL-FORMAT-SPEC.md and is the reference if CD ever needs
move-bank tooling of its own.

## What this game does NOT feed

FFNY has no mission board, no run economy, no unlock grid — S5–S15 draw
nothing from it. Its gift to CD is the fight itself: the grapple core,
the momentum economy, and the two-gate finisher (A1/A4).
