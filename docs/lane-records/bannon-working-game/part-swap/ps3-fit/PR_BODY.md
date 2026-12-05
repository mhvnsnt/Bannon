# PS-3: limb-aware fit + morph-aware fit (CUSTOMIZE v1.3.0)

Part-swap program, PS-3. PS-2 (#483, merged 2026-11-23) proved 22/24 mesh
slots; ELBOW_PADS + KNEE_PADS were unprovable because the body-centre fit
buried limb parts ~2cm back, and the fit was blind to GPU morph targets.
This PR fixes both and proves them.

## Limb fit (`fit:'limb'`)

ELBOW_PADS + KNEE_PADS now fit in three steps:

1. The body-centre per-axis fit, as before — it gets the pad's x right.
2. A joint anchor: the pad's y/z centre moves onto the joint it hangs from
   (the dominant skin-weight joint closest to the fitted mesh centre,
   resolved to the target skeleton by name — weight alone would pick hip
   helpers for knee pads).
3. A per-station push-out of the limb volume: the limb slopes ~13° in
   T-pose, tapers, and sits up to 14mm off the pad's centreline at the
   inboard end, so a single anchor cannot follow it (the arm's top broke
   through the pad's inboard edge by 23mm even with the anchor right).
   Each station along the pad's long axis gets its own elliptical profile
   from the target body's verts there.

Design facts (measured, not assumed):

- x stays body-fit: the elbow pad's centre sits ~3cm outboard of J_Elbow
  (it wraps the outer elbow), so a full joint anchor would bury it inboard.
- Donor joint positions are unusable (raw 2K26 conversions carry a mirrored
  skeleton frame: J_Head y=0.40, J_Knee_R y=1.59), so the anchor is
  identified by name and positioned from the target skeleton.
- Push capped at 8cm; target verts further than 0.15m from the joint
  excluded (0.20m for leg-axis limbs — the same leg's thigh at the top
  stations sits 0.15–0.16m from the knee joint, and cutting it off
  truncates the profile where the pad's top rim must clear the thigh;
  the same-side filter already excludes the other leg); leg-axis limbs
  only take verts on the joint's side of the midline — the first cut's
  0.25m cutoff let the other leg's inner thigh contaminate the profile
  and exploded both kneepads across the midline.
- Clearance is 3% + 12mm, not the body push-out's 5mm: a real limb
  cross-section is boxier than an ellipse, and the ellipse undershoots
  the surface by up to 8mm at the diagonal bins (measured per-bin on
  the Tensai knee), plus ~3mm of facet sag between the pad's verts.
- **Garment-aware profile:** the station profiles are built from the
  DRESSED limb — each station's ellipse expands to the target's
  skin-tight UNDER garments (tights sit 11–30mm off the body at the
  knee; a pad pushed out only to the nude body renders as fragments
  inside them). Outer layers like jackets are excluded (the pad belongs
  under them — a jacket sleeve hugs the arm just as tightly at the
  elbow, so distance alone cannot separate them; the layer comes from
  the slot map).
- Dangling chains (mesh name contains `chain`) skip the limb treatment
  entirely and keep the body fit — the anchor would lift a hanging chain
  onto the joint. No resolvable joint: the part keeps the body-centre fit,
  no crash.

## Morph-aware fit

- `_fitTo` and the push-out fit against the CPU-evaluated morphed surface
  (base + Σ influence × delta) when the target reference carries active
  morph targets — the GPU morphs move the rendered body but leave the
  positions attribute unchanged, so an unmorphed fit sinks the part under
  the morphed body.
- `_refBox`: three's `Box3.setFromObject` is **wrong** on meshes with morph
  targets — `computeBoundingBox` expands the box by the morph extremes at
  FULL weight regardless of the live influence (Tensai M_Body: Box3 x
  ±0.929, y −0.055..1.755 vs the true base ±0.86, 0.009..1.691, identical
  at influence 0.5 and 1.0). Morphed meshes get manual bounds from the
  current positions (morphed when active, base when not; donor always
  base); meshes without morphs keep Box3.
- Re-fit is automatic: the engine's `applyShapeMorphs` wrap re-runs the
  stored swaps after every morph application (no new hook — the existing
  `_reapply` path). Bone-scale morphs need no fit work (parts follow the
  same skeleton); SCULPT needs none either (CPU position edits — the fit
  already reads sculpted bounds, and SCULPT re-prepares each apply so
  donor meshes sculpt too).

## Proof

- **Limb:** ELBOW_PADS (both donors, incl. capital-P `M_R_ElbowPad`) +
  KNEE_PADS on Albert, bind + posed + close-ups, eye-checked PASS. Knee
  pads: two separate pads, x −0.259..−0.007 / 0.006..0.259 (no midline
  cross), y-centre 0.582 = J_Knee; chain intact on the left pad.
  **24/24 mesh slots now proven** — slots flipped to `proven`.
- **Morph loop** on the Sting→Tensai blend (Body_Tensai delta ±6.9cm):
  swap TIGHTS at weight 0, set the morph to 1.0, reapply — the re-swap
  re-fits against the morphed bounds (TIGHTS x ±0.233 → ±0.241,
  z −0.157..0.176 → −0.203..0.226).
- **Swap-onto-morphed:** 9 slots at weight 1.0 + 2 at 0.5, all eye-checked
  PASS. **SCULPT:** 6 slots under a SCULPT preset, PASS. **HAIR
  regression:** both paths, PASS. Hardest case: KNEE_PADS on the morphed
  Tensai (dressed leg) — two clean white pads, R x −0.252..0.006,
  z-max 0.153, no tights poke-through in bind or posed (each pad's
  x-range extends 6mm past the midline at the top rim where the dressed
  thighs meet; the pads stay ~12mm apart and render as two separate
  pads).
- Per-slot report: `docs/2k26-customize/PS3-SLOT-PROOF.md`;
  renders: `docs/2k26-customize/renders/ps3-*.png`.
- Harness: 160 passed / 9 failed — the 9 are exactly PS-2's baseline
  pre-existing catalog-data failures; all 28 PS-3 checks pass.

## Files

- `tools/bricks-2k26/BANNON_CUSTOMIZE.html` (v1.3.0) + the two engine
  copies (spliced, byte-identical brick)
- `assets/creation/wwe2k26-customize-slots.json` (ELBOW_PADS + KNEE_PADS
  `fit:'limb'`, `status:'proven'`)
- `src/data/customize-wiring.ts` (`fit?: 'head' | 'body' | 'limb'`)
- `tools/customize/harness.cjs` (+28 PS-3 checks)
- `docs/CUSTOMIZE-API.md`, `docs/2K26-CUSTOMIZE.md`,
  `docs/2k26-customize/PS3-SLOT-PROOF.md`, renders
