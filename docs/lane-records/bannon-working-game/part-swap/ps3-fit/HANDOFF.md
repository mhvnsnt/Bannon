# PS-3 HANDOFF — limb-aware fit + morph-aware fit

**Status: DONE. PR #511 open + mergeable, do NOT merge (sweep owns merges).**
Branch `muse/partswap-ps3-fit` @ `50a04d06a9f7`, base `muse/web-upgrade` @
`92c59826`, 71 files, +2412/−87. Full detail: `REPORT.md` in this workdir.

## For the parent / sweep

- **Merge order:** PS-3 touches ONLY the CUSTOMIZE brick + its engine splices +
  slots/harness/docs/wiring. No conflicts with the crush/poke-through lanes
  (they touch GLBs) or the menu lane (different files). It can merge whenever
  the sweep reaches it — but re-check the base before merging: the splice was
  verified against head `92c59826`. If web-upgrade moves, the PR still merges
  cleanly unless another lane touched the same files (the brick, the slots
  file, the harness, `docs/2K26-CUSTOMIZE.md`, `docs/CUSTOMIZE-API.md`,
  `src/data/customize-wiring.ts`); GitHub's mergeable flag is the arbiter.
- **24/24 mesh slots proven.** The part-swap program's slot-proof work is done
  for mesh slots. What remains is the program's later phases (PS-6, PS-8, PS-7
  per the program plan) — PS-3 unblocks them, it doesn't replace them.
- **Nothing owed to Mars from this lane directly** — this is infrastructure
  (the fit engine). The visible payoff lands when the creator UI lets him swap
  parts; the proof renders in the PR are the evidence it works.

## For the next part-swap lane (PS-6 / PS-8 / PS-7)

- **Reuse the proof harness**: `proof/shoot-ps3.cjs` + `ps3-proof.js` + the
  `assets/glb/` donors/targets. Batches: smoke, limb, morph, morph05, sculpt,
  hair, bron, all. The Tensai blend (`target_tensai_blend.glb`) is the morph
  target — **it ships with Body_Tensai at 0.5; zero it first for a clean
  baseline.** The Melissa blend (`target_melissa_blend.glb`, Body_Chyna
  ±1.7cm) is prepared but unused — the female-target morph pass.
- **Reuse the push scripts**: `fetch_base.py` → `splice.py` → `api_push.py` →
  `create_pr.py`. They guard against a moved base (abort, don't clobber) and
  verify every blob on origin. **Fix applied this lane:** `api_push.py`'s
  FILES entry for the proof doc pointed at `docs/PS3-SLOT-PROOF.md` (didn't
  exist); it now points at `docs/2k26-customize/PS3-SLOT-PROOF.md`.
- **The two known #306 gaps are yours now**: (1) per-height-band chest/thigh
  scaling — CM Punk JACKETS chest panels + BOTTOMS thigh panels sink into the
  morphed body (fit scales by arm span, not local width; push-out skips
  two-column leg bands). Bron's open-front jacket is the clean control.
  (2) swapHair hides only the same-named mesh (M_Hair2 stays visible).
- **Do NOT re-run the sculpt batch expecting identical renders**: the sculpt
  renders in the PR are from run 2 (5mm clearance); the final brick uses
  12mm limb clearance, so sculpt limb pads grow ~7mm. Mechanism identical.
- **Diag tools**: `proof/diag-knee.cjs` (per-station pad-vs-leg measurement,
  reads `window.__prePush` + `ps3KneeDiag`) and the hide-control runners
  (`diag-hide-tights.cjs`, `diag-hide-elbowpad.cjs`) — the pattern for
  "is this mark the part or the layer under it" is: hide the suspect layer,
  re-render, compare. **If you wrap `_pushOutOfLimb` in a diagnostic, forward
  ALL args** — a wrapper that dropped `profileMeshes` silently disabled the
  garment fix under test for one whole diag run.
- **Lessons worth reading before touching the fit code** (all in AGENTS.md
  now): three's Box3 lies on morphed meshes (morph-union box); donor joint
  positions are unusable (mirrored skeletons — anchor by name, position from
  target); limb fits must profile the DRESSED limb (tights sit 11–30mm off the
  body at the knee); distance cannot separate under- from outer-garments (use
  the slot layer); an ellipse undershoots a boxy limb cross-section by up to
  8mm at the diagonals (measure per-bin); the push cap bounds damage but also
  caps legitimate morph growth (measure pre-push radii before choosing a cap);
  the other leg's thigh contaminates knee profiles past 0.15m; chains skip
  limb treatment.

## Open questions (none blocking)

- The 6mm midline extension on the morphed Tensai kneepads (top rim, where
  the dressed thighs meet) is documented and invisible in renders. If a later
  lane wants zero midline crossing on fat morphed legs, the candidate is a
  midline clamp on the top rim — but clamping puts the pad edge ON the thigh
  surface (z-fighting risk), so it needs care, not just a clamp.
- The harness still carries PS-2's 9 pre-existing catalog-data failures.
  They are catalog data, not fit code. If a lane fixes the catalog, the
  harness should go 169/0.
