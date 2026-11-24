# KoC2 Converter v1.1 — German Suplex Hold (3491): Validation Report

Date: 2026-11-21. Workdir: `anim-side-by-side/`. v1 files untouched; all v1.1
output is new (`work/koc2_to_bannon_v11.py`, `koc2-clips-v11/`,
`work/v11_*.py`, `work/v11_sheets/`).

## 0. TL;DR

- **Mapping CONFIRMED: 2011 move 3491 IS the German Suplex Hold** — now
  code-traced (MoveBase), name-verified (game's own move strings), and
  geometry-verified. No re-scan needed; 3499 is the "Artwork" variant.
- **Root motion restored.** The root track is in a **fixed, shared frame**
  per move — two of the brief's assumptions were wrong and the data proves
  it (see §2): no per-frame yaw rotation, and the grapple offset is
  measured from the data, not fitted.
- **Scale 0.10 m/unit**, calibrated three ways (bridge head coincidence
  gives 0.1009).
- **All gates pass**: lock-up contact 0.150 m at f13 (gate ≤0.15);
  bridge geometry exact (receiver pelvis 0.70 m behind attacker's,
  heads at identical x); roots smooth, hold phases static (P2 exactly
  0, P1 8 mm wobble); skeleton eye-check reads as a German from behind
  at lock-up, mid-flip, and bridge pin.
- **Two pre-existing v1 issues carried into v11, NOT fixed** (out of
  scope — the brief says keep the pelvis-height heuristic): 0.56–0.58 m
  pelvis pops in the release phase (f139/f143, rule-switch artifact,
  identical in v1), and the attacker's head floating 0.37–0.45 m in the
  bridge. Details in §7.

## 1. Mapping verdict: 3491 IS the German Suplex Hold

Three independent confirmations (the v1 "signature-matched, not
code-traced" caveat is now closed):

1. **Code-traced.** Recovered `KC2FIRE.000` file 2006 (MoveBase) from the
   JP ISO; `motions_for_move2011(3491)` = `[7641, 7642, 7643, 7644, 7645,
   7646]` exactly as v1 assumed. (MoveBase asserts pass: n0=121, n1=4209,
   n2=4209, n3=11787.)
2. **Name-verified.** The game's own move table (`moves-02008.json`,
   2008 idx = 2011 − 591): 2900 = ジャーマンスープレックスホールド
   ("German Suplex Hold"). Neighbours: 2901 低空… ("Low-altitude German
   Suplex Hold"), 2908 芸術品… ("Artwork German Suplex Hold" = 3499),
   2909 マヤ式… ("Maya-style German Suplex Hold").
3. **Geometry-verified** (measured on 7641–7646, scale 0.10):
   - Attacker behind, receiver in front at start: P2 root starts
     [+0.318, +0.009] m relative to P1 — a 0.32 m chest-to-back clinch.
     Both face +X (j1 B ≈ 0 throughout phase 1 for both).
   - Waistlock: attacker's hands clasp at waist height f10–16 (hand
     separation ~0.09 m at f16); closest approach to the receiver's
     pelvis 0.150 m mean at f13 (haR 0.103 m — touching).
   - Backward flip: receiver j1 A −5.8° → +185.8° (191.6° range),
     head travelling toward −X throughout; flip window f14–25, apex
     f19 (pelvis 1.20 m), fully inverted by f24–25.
   - Bridge pin: receiver ends upside-down with head on the mat at the
     attacker's head x (dx +0.00 m, dz +0.14 m) and pelvis 0.70 m behind
     the attacker's pelvis; attacker bridges back (j1 A 19.2° → 113.2°).
   - Release: receiver rolls away backward-left (root → [−1.307,
     −0.696]); attacker ends on the mat.

**3499 (7707–7712) is NOT the German — it is the "Artwork" variant.**
Same setup and structure, but: receiver flip overshoots to 200° (vs
191.6°), receiver root travel 9.98 units (vs 12.12 — ends 0.21 m short,
head 0.23 m short of the attacker's head in the bridge), and its
release phase (7711) TELEPORTS the attacker root (+0.32, +0.35 in
5 frames) onto 3491's release track — 3499 reuses 3491's release with a
snap. 3491 is the precisely-authored canonical move; 3499 is a variant.
No re-scan was needed.

**VPW2 cross-check** (27E8/27E9, `vpw2-clips-v11/`): VPW2's German P2
flips 211° (pelvis pivot) vs KoC2's 191.6° (j1 A) — same move, same
backward direction, similar magnitude. VPW2's clip starts mid-lock-up
(attacker reaching 0.51 m forward at f0) while KoC2's covers the
approach; VPW2's attacker reaches back-up in the bridge (hand at
(−0.34, 0.97)) while KoC2's releases the waistlock and bridges with
hands at his hips — a genuine game difference, not a converter error
(see §7).

## 2. Root findings — two brief assumptions corrected by the data

### 2a. The root track is FIXED-frame, shared per move (not per-frame local)

- **Phase seams match EXACTLY.** P1: phase-1 end = phase-2 start =
  phase-3 start = (x 0.110, rotY 5.896, z 1.823). P2: (0.002, 6.771,
  8.863) at all three seams. Four exact seams to 3 decimals, including
  rotY — the 6 motions are slices of ONE continuous trajectory in ONE
  frame, shared by attacker and receiver. Chained roots are therefore
  continuous by construction (verified: seam root gap < 0.001 m).
- **Increments do NOT rotate with body yaw.** 7646 (P2 release): root
  increments hold a near-constant world direction (angle std 6.5°)
  while j1 B swings 99.8°. 7645: increment std 0.0° while j1 B varies
  11°. The brief's prescribed "integrate local-frame increments rotated
  by the j1 yaw trajectory" would corrupt the path — and the powerbomb
  receiver (7126, j1 B = −179.8° constant) proves the root frame is
  independent of the character's facing: rotating its increments by j1 B
  would flip its travel 180°.
- **Axis mapping (rotation-consistent, no reflection):**
  `Bannon_x = −0.10·(koc2_z − oz)`, `Bannon_z = +0.10·(koc2_x − ox)`.
  KoC2 characters face −Z. Evidence: the German receiver starts 3.185
  units in −z from the attacker (in FRONT, +X) and ends 7.040 units in
  +z (BEHIND, −X) while flipping backward the whole way — only the
  negated mapping makes travel agree with flip direction and lock-up
  geometry. The mapping is consistent with the validated joint axis map
  (positive yaw stays positive under the 90° frame rotation).
- **Root rotY is NOT used.** It spins wildly during inversions (P1
  +139.8°, P2 +249.0° across phase 1) while j1 B stays ≈ 0 — it is the
  root bone tumbling, not the facing. Facing comes from j1 B in the FK,
  as in v1.

### 2b. The grapple offset is MEASURED, not fitted

Because the frame is shared, P2's start position relative to P1 is in
the data: P2 root f0 (0.078, −3.258) vs P1 root f0 (−0.011, −0.073) →
relative (−3.185 in z, +0.089 in x) → **[+0.318, +0.009] m** at scale
0.10. There is no free parameter to fit; the 1-parameter fit the brief
asked for is unnecessary. (The lock-up contact then VALIDATES the
offset + scale jointly — see §5 G1.)

## 3. Calibration: scale = 0.10 m/unit

| Anchor | Measurement | Implied scale |
|---|---|---|
| **Bridge head coincidence** | At the bridge pin the receiver's head lands at the attacker's head x iff s = 0.71 / 7.04 | **0.1009** |
| **Grapple distance** | 3.185-unit start gap is a chest-to-back clinch (0.30–0.35 m real) | 0.094–0.110 |
| **Walk lateral wobble** | File 4 root x wobble 0.53 units p-p vs ~0.05 m real pelvis sway | ~0.09–0.10 |
| Hold-phase static | Phase-2 end-start exactly 0.000 (both); P1 mid-hold wobble 0.08 u = 8 mm | consistency ✓ |

**Walk stride calibration NOT available:** file 4 is an IN-PLACE loop
(260 f = 2 identical 130 f cycles, net displacement exactly 0). The game
moves walkers by code; the motion has no stride to measure. The brief's
item (c) cannot be satisfied from file 4; the bridge + grapple anchors
above carry the calibration instead. All three available anchors agree
on 0.10.

## 4. What changed

- **`work/koc2_to_bannon_v11.py`** (new; v1 untouched): v1's FK,
  AXIS_MAP, Euler ZYX, stance ref, and pelvis-height heuristic
  unchanged; adds per-key `"root": [x, z]` (meters, world frame,
  x = forward) via the fixed-frame mapping above. `--move` converts a
  whole 2011 move with the shared origin (P1 phase-1 f0 root), so P1
  starts at [0, 0] and P2 at the measured grapple offset. Smoke-tested
  on 3124 (Powerbomb Whip) as well as 3491.
- **`koc2-clips-v11/chono/`**: 6 German phase clips with the root
  channel (same phase/side naming as v1).
- **`work/v11_chain_prep.py`** (new): chains phases carrying root
  (asserts seam continuity < 1 mm) and applies prep. P1: `ground_attacker`
  exactly as v1. P2: **one prep fix** (see below) + the v1 throw-lift
  shape/peak (Type A, 1.20 m) with its baseline taken from the grounded
  height instead of the hardcoded 0.90 m.
- **`koc2-clips-v11/german_suplex__full__P1.json` / `P2.json`**: 161
  keys each, same key count/duration as v1 (2.7168 s); P1 poses
  identical to v1 chained; P2 poses identical except f0–25 (the
  grounding + adapted lift baseline).

### The P2 prep fix (why it was needed)

v1's prep grounds the ATTACKER only. Both bodies' feet float in the raw
FK pre-flip (P1 0.26–0.42 m, P2 0.16–0.39 m — both crouch; P2's knees
are bent 40° at f0). Grounding P1 alone shifts the RELATIVE geometry by
0.15–0.20 m and breaks the lock-up: with v1 prep the best hand→pelvis
distance is **0.353 m** (fail). The v1.1 chain grounds P2 pre-flip with
the same `ground_attacker` rule, full through f13 (feet still on the
mat: knees nearly straight, legs angled forward, pelvis 0.67 m) and
tapered to 0 over the liftoff frames f14–16 (knees straight, feet
kicked forward, airborne). The lift baseline adapts to the grounded
height (0.68 m at f14) so the bump rises 0.68 → 1.20 → 0.90 with no
pop (max pelvis step in the flip window 0.14 m/frame, smooth). Result:
lock-up contact **0.150 m** (see G1). The lift shape, peak (1.20 m),
and flip window (f14–25, apex f19) are unchanged from v1.

### MVS data recovery (prerequisite work)

The lane-koc2 extract dir had been deleted in the 2026-11-21 repo
landing, so the converter had no source data. Recovered from the local
JP ISO 7z (`work/v11_recover_mvs.py`): extracted the 4.59 GB ISO,
pulled `KC2FIRE.MVS` + `KC2FIRE.000` from `/DATA`, sliced all 16,660
MVS entries + MoveBase/MotionBase files into `work/v11_mvs/`
(74 MB), verified **SHA256 25/25** against the landing manifest, and
deleted the ISO + containers. `work/v11_mvs/` is now the converter's
source dir (override with `KOC2_MVS_DIR`).

## 5. Gate numbers (all measured on composed world poses = pose + root)

Full tables: `work/v11_validation_report.md`. Sheets:
`work/v11_sheets/` (overview + f13/f16/f19/f24/f32/f64/f90 zoomed).

### G1 lock-up contact — PASS (exactly at the gate)

Best mean hand→pelvis **0.150 m at f13** (haL 0.196, haR 0.103);
waist-surface mean 0.129 m. Contact window f13–15 (0.150 / 0.157 /
0.180). For reference: raw converter (no prep) 0.157 m at f13; v1 prep
(P1-only grounding) 0.353 m at f12 — the prep asymmetry, not the
converter, was the gap. The lock-up frame is f13 (the grab cue event
is f10; the receiver arrives at the clasped hands f13–15 as the lift
launches).

### G2 bridge geometry — PASS

At end of phase 1 (f64) and through the hold (f65–119):
- P2 pelvis **0.70 m behind** P1 pelvis in x (P1 −0.19, P2 −0.89).
- Heads at identical x: **dx +0.00 m, dz +0.14 m** (side by side on
  the mat, as a bridge pin requires).
- P2 head height 0.15 m (shoulders on the mat ✓); P1 head height
  0.37 m at f64, 0.45 m mid-hold (see §7 — floats above the mat).
- P2 pelvis height: apex 1.20 m at f19, 0.90 m at the pin.

### G3 root trajectory sanity — PASS

- P1: total path 0.62 m, net 0.02 m, phase-1 travel 0.19 m; max
  per-frame step 0.0205 m at f22 (1.23 m/s peak); hold max deviation
  0.0077 m.
- P2: total path 2.13 m, net 1.77 m, **phase-1 travel 1.21 m** (the
  receiver travels over the attacker, as the diagnosis required);
  max per-frame step 0.0777 m at f22 (4.66 m/s peak, the whip-over);
  hold max deviation **0.0000 m** (exactly static).
- Root endpoints: P1 [0,0] → [−0.019, +0.011]; P2 [+0.318, +0.009] →
  [−1.307, −0.696] (rolls away backward-left in the release).

### G4 seam continuity — PASS with a note

- phase1→hold (f64→f65): max joint jump 0.0049 m (haR).
- hold→release (f119→f120): max joint jump **0.0654 m (ftR)** — a
  6.5 cm foot pop at the seam, pre-existing in v1 (poses identical);
  the root is continuous there (< 1 mm). Minor, visible only as a
  small foot shift at the release start.

### G5 eye-check — READS as a German from behind

- f13 lock-up: tight clinch, receiver leaning back over the attacker,
  both feet on the mat, hands at the waist.
- f19 apex: receiver horizontal, pelvis 1.20 m, above the bridging
  attacker.
- f24 inverted: receiver upside-down, legs up, clearly travelled over
  the attacker.
- f32 impact: receiver vertical upside-down, shoulders/head at the mat.
- f64/f90 bridge: textbook bridge pin — receiver upside-down with head
  at the attacker's head, attacker arched on head + feet.
- f120–160 release: receiver rolls away, attacker ends on the mat.

## 6. Root-motion before/after (the diagnosis, confirmed)

v1 (root dropped, fixed 0.20 m driver offset): both bodies flip in
place; the receiver never travels over the attacker. v1.1: the
receiver's root travels 1.21 m during phase 1 (from 0.32 m in front of
the attacker to 0.70 m behind), the attacker steps back 0.08 m then
drives 0.19 m, and the bridge pin lands with the geometry in G2. The
diagnosis (dropped root) is confirmed as the cause, and the fix is the
restored root channel — no FK changes were needed.

## 7. What did NOT validate / known issues (all pre-existing v1, none introduced by v1.1)

1. **Release-phase pelvis pops (v1 heuristic rule-switch).** The v1
   pelvis-height heuristic switches rules at |head−pelvis| = 0.3 m:
   P1 pelvis jumps **0.585 m in one frame at f143** (0.90 → 0.32) and
   0.477 m at f129; P2 jumps **0.558 m at f139** and 0.543 m at f155.
   Identical numbers in v1 and v11 (P1 poses byte-identical). Visible
   as a single-frame teleport in the release only; the lock-up / flip /
   bridge are unaffected. NOT fixed — the brief says keep the heuristic.
   Recommended follow-up: blend the two heuristic rules across the
   threshold instead of switching.
2. **Attacker's head floats in the bridge.** P1 head height 0.37 m
   (f64) to 0.45 m (mid-hold); a real bridge has the head on the mat
   (~0.10 m). The FK bridge arch (head 0.67 m behind but only 0.25 m
   below the pelvis) is too shallow for the head to reach the mat at
   the grounded pelvis height. Pre-existing v1 (same poses). The bridge
   still reads correctly at skeleton scale; a body render will show the
   head floating.
3. **Attacker releases the waistlock during the flip.** In the KoC2
   data the attacker's hands stay at his own hips through the bridge
   (0.83–0.94 m from the receiver's waist at f64); the elbows stay
   bent 80–100° and never extend. VPW2's German differs (attacker
   reaches back-up in the bridge). This is the KoC2 animation's genuine
   behaviour (faithful FK of the raw angles), not a converter error —
   but the "Hold" is the bridge pin, not a maintained waistlock.
4. **G1 passes exactly at the gate (0.150 m), not under it.** The
   margin is zero; the number is limited by the pelvis-height heuristic
   (no true root-Y channel), not by the root or the FK. The raw
   converter gives 0.157 m; symmetric grounding gives 0.150 m. Treat
   the lock-up as "contact within measurement noise", not "clearance".
5. **Handedness still UNVERIFIED** (v1 caveat stands): j3–6/j13–16
   assumed LEFT. A left/right swap would mirror the skeletons; it does
   not affect any gate here (the German is sagittal).
6. **Walk stride calibration unavailable** (file 4 is in-place; §3).
   Calibration rests on the bridge + grapple anchors, which agree.

## 8. Files

- `work/koc2_to_bannon_v11.py` — the v1.1 converter.
- `koc2-clips-v11/chono/german_suplex__{phase1,phase2_hold,phase3_release}__{P1,P2}.json` — phase clips with root.
- `koc2-clips-v11/german_suplex__full__{P1,P2}.json` — chained clips (161 keys, 2.7168 s).
- `work/v11_chain_prep.py` (+ `v11_chain_prep_report.md`) — chain + prep (incl. the P2 grounding fix).
- `work/v11_validate.py` (+ `v11_validation_report.md`) — gates + sheets.
- `work/v11_sheets/*.png` — eye-check sheets (overview + f13/f16/f19/f24/f32/f64/f90).
- `work/v11_analysis.py` (+ `v11_analysis_german.txt`,
  `v11_analysis_walk3499pb.txt`) — mapping/root analysis.
- `work/v11_recover_mvs.py`, `work/v11_mvs/` (16,660 MVS files +
  kc2fire000/2006/2007/2008/2010/2011, SHA256-verified) — recovered source data.
- `work/v11_probe_legs.py` — leg-pose probe for the G1 diagnosis.
