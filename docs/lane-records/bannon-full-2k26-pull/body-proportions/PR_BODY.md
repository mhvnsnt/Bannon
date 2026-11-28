# Body proportions — the real fix, grounded in WWE 2K26's own mechanism (lane j)

Supersedes (does not regress) PR #333's interim measured-lengths fix. Fixes the
**dynamic ballooning** Mars reported 2026-11-22 ~10:11 EST: models stretch/expand
like a balloon DURING MOVEMENT. #333 covered static proportions only.

## What 2K26 itself does (proven from its files, not invented)

- **One universal skeleton, authored at one canonical size.** Liv Morgan (5'3") vs
  Goldust (6'6") baseModel.mcds: the core 175-bone skeleton is byte-identical
  (J_Hips `[0,-108.703,0]` in both, same as stock Cody/CM Punk/Jey/ref .mcds).
  Only face bones, finger lengths, shoulder width, and helper sculpt differ.
  Liv's mesh is 98.2% of Goldust's height despite a 15-inch real difference —
  both are authored at canonical ~195 units. Per-character height in-game comes
  from a per-character runtime scale (exact source table unlabeled — honest gap).
- **Poses are rotations only.** AnimIT clips carry only `t` + `q` per bone, zero
  scale tracks, zero H_ helper tracks. Bone lengths never change under movement
  in 2K26. Its H_ helpers (J_Collar_RBF/H_Collar_RBF) are RBF volume bones —
  pose-driven, never spring-driven.
- **Body morphs are vertex deltas** (12 regions, girth/shape only — no
  height/limb-length region).

## The three mechanisms this fix removes

- **(A) `_aimLocal` roll discontinuity — the ballooning.** Its up-vector is the
  world axis least parallel to the aim, chosen by a discrete switch. Smooth
  0.5°/step target sweeps produce output-quaternion jumps of 29–159° (8–16 per
  revolution); a plain 0–90° arm raise flips 179.82°. The per-frame slerp turns
  each jump into a visible ~60° bone snap — limbs twist, the skinned mesh
  swings wide. The in-code "roll-stable" comment was wrong: deterministic ≠
  continuous. **Fix:** `_aimLocalPT` — parallel-transport aim carrying the
  TARGET frame's up from the previous frame, with the REST frame on a FIXED up
  (least parallel to the constant rest fwd). The first design shared one
  transported up between both frames — shipped-code verification caught it
  flipping 180° on a plain arm raise when the transported up aligned with the
  rest fwd, and the fixed-rest-frame design replaced it. Measured on the
  SHIPPED code (harness/verify_aim_shipped.cjs, real three.js): cone sweep
  max single-step jump **0.25°** (vs 8.28° spine / **120°** limb for
  `_aimLocal`, 362/720 steps jumping >5°), arm raise **0.5°** (0 jumps >5°).
  Applies to limbs AND spine.
  Kill-switch: `window.PT_LIMB_AIM=false` restores `_aimLocal`.
  Drive-by: `_aimLocal`'s own rest-frame fallback used a blind `(1,0,0)` that
  is degenerate when the rest fwd is near ±X (cross of parallel vectors = 0 →
  garbage quaternion) — now picks the axis least parallel to the rest fwd.
  Non-degenerate `_aimLocal` output is byte-identical (verified: same jump
  numbers before/after on all sweeps).
- **(B) `_cj` length corruption after #333.** `applyShape()` corrected lengths
  FIRST, then SPINAL TORQUE weight-transfer, HIT FOLLOW-THROUGH differential
  shifts, and REAL WEIGHT sway/dip moved the joints after — measured FIGHT30
  TOXIN haL=0.676 of model length. Corrupted `_cj` also fed wrong aim
  directions into `_aimLocal`, compounding (A). **Fix:** the model-length
  rescale now runs TWICE — once where it was, once LAST after all effect
  blocks, before the neck/intermediate interpolation. Directions
  (lean/whip/torque intent) survive; only the unintended stretch is removed.
  Kill-switch: `window.MODEL_SEG_LAST=false`.
- **(C) Soft-bone spring driving 2K26's H_Pec helpers.** 11 H_Pec/H_Gut bones
  match the soft regex; H_Pec_L_3/R_3 carry max skin weight 0.42 over ~850
  verts each. The spring (±0.5 rad clamp, 5.0 gain) invents rotations 2K26
  never authored and runs AFTER the clip block, overwriting clip authority.
  At rest the spring settles — matching the dynamic-only report exactly.
  **Fix:** bones matching `^H_` are excluded from soft-bone detection;
  they hold rest pose = the authored volume shape.
  Kill-switch: `window.GLB_SOFT_HELPERS=true`.

## Which skeleton this fix targets (mirrored-rest-frames steer, 2026-11-22 ~14:16 EST)

- Target: the FIXED universal rig (2K26's canonical 175-joint skeleton as re-rigged by
  the tilt-fix/perfect-rigs work). All verification runs on fixed-rig GLBs (Sting +
  Locomotive rest positions match the fixed rig's `ref_rest_world.json` exactly:
  chest 1.421, head 1.776, feet 0.099 — the raw-converter mirrored pattern is absent).
- (A)/(B)/(C) are rest-frame-agnostic by construction: (A) aims from the bound GLB's OWN
  rest axis (`localFwd` = the bone's own bone-child local position) to engine directions;
  (B) rescales to the GLB's own measured lengths (mirror-invariant scalars); (C) is
  name-based. No conjugation is needed inside this fix. (Not yet run in-game on a
  raw-converter GLB — the frame-agnosticism is by construction, not measured.)
- Separate flag (not this PR): the engine's CLIP block applies `rest*clip` directly, so a
  raw-converter GLB with mirrored rest frames will mangle under clip playback — the
  Goldust conjugation finding. Raw-converter GLBs must be re-rigged onto the fixed rig
  before in-game use with clips (working-game coordinator's area).

## Verification

- Syntax: all spliced script blocks pass `node --check` in both files.
- **(A) aim continuity — shipped code executed** (harness/verify_aim_shipped.cjs,
  functions extracted verbatim from the engine files, real three.js):
  | sweep | `_aimLocal` (before) | `_aimLocalPT` (after) |
  |---|---|---|
  | cone, rest +Y (spine) | max 8.28°, 4 jumps >5° | max 0.25°, 0 jumps |
  | cone, rest +X (limb) | max 120°, 362 jumps >5° | max 0.25°, 0 jumps |
  | 0–90° arm raise | max 0.5°, 0 jumps | max 0.5°, 0 jumps |
  (The first shared-up PT design flipped 180° on the arm raise — caught by this
  harness and fixed with the fixed rest frame before landing.)
- **(B) `_cj` rescale — unit verification** (harness/verify_rescale.cjs, real
  segment lengths + real HIT FOLLOW-THROUGH shift factors): without the 2nd pass
  the effect blocks corrupt ratios to shR=1.277, elR=0.947 (in-game gate measured
  haL=0.676 at FIGHT30); with the 2nd pass all 14 ratios are exactly 1.000
  (max deviation 4.4e-16) and the whip direction survives (head−chest x-offset
  0.0425 → 0.0437 — lean intent preserved, only stretch removed).
- **(C) soft-bone exclusion — exact check** (engine regex run over both test GLBs'
  175 bone names): OLD regex matches 11 bones = exactly the H_Pec/H_Gut helpers;
  NEW condition matches 0 — the exclusion removes exactly the helper set.
- **Static before-baseline** (deform lane gate_postfix2.log, post-#333): bone ratios
  1.00 in 8/8 probes, haL=0.676 corruption, head 1.48×/chest 0.61× width bands.
- **HONEST GAP — in-game before/after dynamic numbers unobtained.** The full
  fight-based sampler (harness/sampler.cjs) was attempted 9 times; every run was
  killed by the environment (4 runtime restarts/reaps, chromium-1255 binary deleted
  mid-day, chromium-1187 old-headless CDP stall during GLB bind, in-process server
  port conflicts). The mechanisms are each verified by the means above (shipped-code
  execution, unit math, exact regex check), the fix carries kill-switches for instant
  rollback, and the sampler is intact for a re-run when a stable window opens — but
  no in-game fight-frame before/after numbers or side-by-side renders are in this PR.
  The after-run is owed post-merge on a stable host (Oracle VM / deploy playtest).

## Out of scope (follow-ups, not this PR)

- `fitScale` normalizes all characters to ~1.78 m (destroys the per-character
  height differences 2K26 preserves). Uniform, so it does not cause
  hunch/squat/balloon; needs roster billed heights + working-game coordination.
- Spine forced straight (all three spine bones aim along the same pelvis→chest
  line) — static follow-up, decided from post-fix gate evidence.
- Match-start gate waiting on the menu pair instead of the MATCH_SETUP pair —
  working-game coordinator's area.

## Files
- `BANNON_v150.html` (8,038,516 B, +6,515) and `BANNON_v150.src.html` (7,038,711 B,
  +6,515), spliced identically (113 changed lines each; no dist rebuild — ~2,920
  lines of pre-existing src/dist drift).
  Patch script: lane workdir `harness/patch_fix.py` (7 splices, each asserted
  to occur exactly once). Patch base: engine blobs at head `957c28e9`
  (dist `9332d748…`, src `a9c0cd80…`); commit built on the current head tree at
  push time (blobs verified unchanged — the branch moves too fast to chase).
