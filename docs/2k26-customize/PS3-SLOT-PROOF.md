# PS-3 Slot Proof — Limb Fit + Morph-Aware Fit (CUSTOMIZE v1.3.0)

Part-swap program, lane PS-3 (2026-11-23). PS-2 proved 22/24 mesh slots;
ELBOW_PADS + KNEE_PADS were unprovable because the body-centre fit buried
limb parts ~2cm back. PS-3 fixes the fit and proves them, and makes the
fit morph-aware (re-fit against the morphed surface, re-proven under
morphed + sculpted targets). **24/24 mesh slots are now proven.**

## Method

Headless Chromium (Playwright + SwiftShader), the real brick
(`BANNON_CUSTOMIZE` v1.3.0, re-extracted from the workdir HTML on every
run) + real GLBs. Per slot: `reset` → `setPart(slot, donorGlb)` → render
bind (full + close-up for the limb slots) → apply the proof pose (elbows
bent, knees bent) → render posed → unpose. The pose proves the swapped
part follows the target skeleton.

Targets (canonical skeletons, verified upright — J_Head y=1.776):
- **Locomotive Albert 1999** (rigged, 175 joints) — limb slots, sculpt.
- **Sting→Tensai blend** (PS-4b, 175 joints, `Body_Tensai` delta ±6.9cm)
  — morph slots. The blend GLB ships with `Body_Tensai` at 0.5; the
  loop test zeroes it first for a clean 0→1.0.
- **Albert + SCULPT preset** (shoulders 1.3, chest 1.25, arms 1.3,
  muscularity 0.7, via the real `BANNON_SCULPT` module) — sculpt slots.

Donors: the same verified donors as PS-2 (IShowSpeed WM42 elbow pads,
CM Punk WM42 capital-P elbow pad, CM Punk kneepads + chain, Cody Rhodes
tights/suit, Cena tee, Bron Breakker jacket, Big E outfit, Bret Hart
hair).

## The limb fit (three steps, each proven necessary by a render)

1. **Body-centre per-axis fit** — gets the pad's x right. (The elbow
   pad's centre sits ~3cm outboard of J_Elbow — it wraps the outer
   elbow — so a full joint anchor would bury it inboard.)
2. **Joint anchor (y/z only)** — the pad's y/z centre moves onto the
   joint it hangs from (the dominant skin-weight joint closest to the
   fitted mesh centre, resolved to the target skeleton by name; weight
   alone would pick hip helpers for knee pads). The first cut anchored
   z only; the smoke render showed the arm poking through the pad's
   lower edge — the pad was 11mm too HIGH (girth was fine), so the
   y-anchor was added. Donor joint positions are unusable (raw 2K26
   conversions carry a mirrored skeleton frame: J_Head y=0.40,
   J_Knee_R y=1.59), so the anchor is identified by name and positioned
   from the target skeleton (bind position from the inverse bind
   matrix).
3. **Per-station limb push-out** — even with the anchor right, the arm
   broke through the pad's inboard top edge by 23mm: the limb slopes
   ~13° in T-pose, tapers, and sits up to 14mm off the pad's centreline
   at the inboard end. Each station along the pad's long axis gets its
   own elliptical profile from the target body's verts there; pad verts
   inside the ellipse are pushed out to just past the surface (3% +
   12mm clearance — NOT the body push-out's 5mm: the ellipse
   undershoots a boxy limb cross-section by up to 8mm at the
   diagonal bins, plus ~3mm facet sag; push capped at 8cm).
   The station profiles are built from the DRESSED limb: each
   station's ellipse expands to the target's skin-tight UNDER
   garments (tights sit 11–30mm off the body at the knee), so the
   pad clears the garments, not just the nude body; outer layers
   like jackets are excluded (the pad belongs under them).
   Target verts further than 0.15m from the joint are excluded
   (0.20m for leg-axis limbs — the same leg's thigh at the top
   stations sits 0.15–0.16m from the knee joint, and cutting it
   off truncates the profile where the pad's top rim must clear
   the thigh; the same-side filter already excludes the other
   leg), and leg-axis limbs only take verts on the joint's side
   of the midline — the first cut's 0.25m cutoff let the other
   leg's inner thigh contaminate the profile and exploded both
   kneepads across the midline. Dangling chains (mesh name
   contains 'chain') skip the limb treatment entirely and keep
   the body fit.

## Per-slot verdicts (limb)

| Slot | Verdict | Donor → target | Evidence |
|---|---|---|---|
| ELBOW_PADS | **proven** | IShowSpeed (WM42) L+R + CM Punk WM42 (capital-P M_R_ElbowPad) → Albert | ps3-elbow-pads-*.png — pads cover the elbows fully, no skin breaking through, follow the pose. Fitted R pad y 1.385–1.587, x −0.618..−0.405 (the anchor centres the pad on J_Elbow_R y 1.479 before the push-out; the push-out then expands it asymmetrically to follow the limb). Capital-P pad identical placement |
| KNEE_PADS | **proven** | CM Punk (aj_lee_husband) → Albert | ps3-knee-pads-*.png — two separate pads hugging the knees, no midline cross (R x −0.259..−0.007, L x 0.006..0.259), y-centre 0.582 = J_Knee_R. The M_L_Kneepad_Chain drapes on the left pad (body fit, intact). Posed: pads follow the bent knees |

## The morph-aware fit

When the target reference mesh carries active morph targets, `_fitTo`
and both push-outs fit against the CPU-evaluated morphed surface (base
+ Σ influence × delta), not the unmorphed base — the GPU morphs move
the rendered body but leave the positions attribute unchanged, so an
unmorphed fit sinks the part under the morphed body. Parts are re-fitted
automatically whenever morphs change (the engine's `applyShapeMorphs`
wrap re-runs the stored swaps after every morph application — the
existing `_reapply` path, no new hook). Bone-scale morphs need no fit
work (parts follow the same skeleton); SCULPT needs none either (CPU
position edits — the fit already reads sculpted bounds, and SCULPT
re-prepares each apply so donor meshes sculpt too).

Two findings from the proof runs, both fixed in this PR:

- **three's `Box3.setFromObject` is wrong on morphed meshes.**
  `computeBoundingBox` expands the box by the morph extremes at FULL
  weight regardless of the live influence (Tensai M_Body: Box3 x
  ±0.929, y −0.055..1.755 vs the true base ±0.86, 0.009..1.691 —
  identical at influence 0.5 and 1.0). At influence 0 the old code
  would have fitted against a box 7cm too big. `_refBox` gives
  morphed meshes manual bounds from the current positions (morphed
  when active, base when not; donor always base); meshes without
  morphs keep Box3.
- **The limb fit profiles the DRESSED limb.** The kneepads on the
  morphed Tensai target first rendered as white fragments inside the
  leg for TWO stacked reasons: the limb push-out was reading base
  positions instead of morphed ones (fixed — `_pushOutOfLimb` now
  takes the morphed positions), and the pad cleared the morphed body
  but not the morphed TIGHTS over it (Sting's tights sit 11–30mm
  outside the body at the knee — fixed by the garment-aware profile,
  which expands each station's ellipse to the skin-tight under
  garments; outer layers like jackets stay excluded, so the elbow
  pads correctly remain under the jacket sleeves). The push cap went
  5cm → 8cm: the fitted pad's front face sits deep inside a bigger
  dressed leg and legitimately needs up to ~7.6cm at the knee front
  (measured per-station from pre-push positions).

## Morph loop (the decisive test)

Swap TIGHTS at weight 0 → set `Body_Tensai` to 1.0 → reapply (the exact
code the engine wrap calls). The re-swap must re-fit against the
morphed bounds. It does — the fitted tights grow with the body:

| Weight | M_Body (morphed) | Fitted TIGHTS |
|---|---|---|
| 0 | x ±0.860, z −0.157..0.216 (base) | x ±0.233, z −0.157..0.176 |
| 0.5 | x ±0.875, z −0.168..0.218 | x ±0.237, z −0.178..0.201 |
| 1.0 | x ±0.890, z −0.193..0.219 | x ±0.241, z −0.203..0.226 |

The fit interpolates monotonically with the morph weight (dose-response,
not just endpoints). Renders: ps3-tights-tensai-w1-*.png (bind + posed)
— the tights fit the morphed body, no poke-through, follow the pose.
(Cody's M_Tights is trunks-style: white hips + side stripes, skin legs
— the same donor reads the same way on Albert in PS-2's
ps2-tights-*.png.)

## Swap-onto-morphed (weight 1.0)

| Slot | Verdict | Evidence |
|---|---|---|
| TOPS | proven (layering note) | ps3-tops-tensai-*.png — Cena's tee fitted under the target's own jacket (bounds x ±0.223, y 1.034–1.711, z −0.207..0.226); its white hem shows below the jacket |
| JACKETS | proven via Bron; CM Punk partial (known #306) | ps3-jackets-tensai-*.png — the CM Punk donor's chest panels sink into the broader morphed chest (the fit scales by arm span, not chest width — the #306 per-height-band gap PS-2 already recorded on Albert, worse under morph). ps3-jackets-bron-tensai-*.png — Bron's full spiked leather jacket on the morphed target, bind + posed eye-checked PASS: spiked shoulders, fitted sleeves, open-front panels hanging cleanly on the torso sides with no sinking — the clean JACKETS visual under morph |
| OUTFITS | proven (layering note) | ps3-outfits-tensai-*.png — Big E's outfit fitted under the target's own jacket; waistband + hip stripes visible (bounds x ±0.257, y 0.889–1.724) |
| BOTTOMS | mechanism proven, visual partial (known #306 class) | ps3-bottoms-tensai-*.png — Cody's white suit pants fitted (bounds x −0.27..0.257, y 0.077–1.214) but the front thigh panels sink into the morphed thighs: the per-axis scale doesn't track local thigh growth, and the push-out skips two-column leg bands. On Albert (PS-2) only the kneepads poked through; the morph makes it worse |
| UNDERWEAR | proven (layering note) | ps3-underwear-tensai-*.png — white briefs fitted (bounds x ±0.227, y 0.932–1.212), visible below the jacket hem over the target's tights |
| BELT | proven | ps3-belt-tensai-*.png — white belt + buckle clean on the morphed waist (bounds x ±0.222, y 1.033–1.174) |
| ELBOW_PADS | proven (bounds; hidden by sleeves) | ps3-elbow-pads-tensai-*.png — pads fitted on the morphed elbows (bounds y 1.386–1.588, x 0.406–0.620 / −0.618..−0.405) but hidden under the target's own jacket sleeves — correct layering, and the garment-aware profile deliberately does NOT push them out over the sleeve (outer layers excluded); the limb fit itself is proven on bare-armed Albert + sculpted Albert. The black lump at the elbow in the close-up is Sting's own sleeve fold, NOT the pad — a hide-the-pads control render (ps3-elbow-pads-tensai-diag-off.png) shows it pixel-identical with the pads hidden |
| KNEE_PADS | proven | ps3-knee-pads-tensai-*.png — two separate clean white pads on the morphed knees (R x −0.252..0.006, y 0.436–0.732, z −0.157..0.153 — grown from the pre-fix 0.216 width to 0.258, wider than Albert's 0.252), chain intact, no tights poke-through in bind or posed. The morphed + garment-aware limb push-out is what makes this work — without it the pads rendered as fragments inside the leg. Note: each pad's x-range extends 6mm past the midline at the top rim (the dressed thighs meet there); the two pads stay ~12mm apart at their closest and render as two separate pads with a visible gap — no interpenetration |
| HAIR | proven | ps3-hair-tensai-*.png — Bret's long hair fitted on the morphed head (bounds y 1.382–1.973), frames the face |

## Partial morph (0.5)

TIGHTS + JACKETS at weight 0.5 (ps3-tights-tensai-w05-*.png,
ps3-jackets-tensai-w05-*.png): both OK. TIGHTS x ±0.237 (between the
w0 ±0.233 and w1 ±0.241); JACKETS x ±0.765 (between w1's ±0.778 and the
unmorphed fit).

## SCULPT (M2)

Albert + SCULPT preset (shoulders 1.3, chest 1.25, arms 1.3,
muscularity 0.7): M_Body z deepened −0.172..0.219 → −0.285..0.351. All
6 slots OK and tracking the sculpted body — TIGHTS x ±0.332, TOPS x
±0.34, elbow pads grown with the sculpted arms (x 0.358–0.665 vs
0.406–0.620 unsculpted), knee pads extended down the sculpted calves
(y 0.387–0.742 vs 0.435–0.728). Renders: ps3-*-sculpt-*.png. The
sculpted TOPS sits under Albert's singlet (hem + neckline visible);
the sculpted TIGHTS show skin at the inner-thigh seam (the two-column
push-out skip, pre-existing). No fit code was needed for SCULPT — the
fit reads sculpted positions directly.

## HAIR regression

Both paths on Albert, bind + posed (ps3-hair-*.png): `setPart('HAIR',
Bret '97)` and `BANNON_BODY_MORPHS.swapHair(Bret '97)` — PASS, no
regression from v1.2.0.

## Harness

`tools/customize/harness.cjs`: 160 passed / 9 failed — the 9 are
exactly PS-2's baseline pre-existing catalog-data failures. All 28
PS-3 checks pass (limb y/z-anchor, knee-over-hip-helper proximity,
mesh-name limb fallback, orphan no-op, limb push-out radial +
axial-untouched, knee two-leg hug + no midline cross, chain skip,
morphed limb push-out, garment profile — pad clears the tights
surface + other-leg tights excluded + jacket sleeve excluded +
`_meshSlotFor` units, `_morphedPositions` units, morphed vs base fit).
