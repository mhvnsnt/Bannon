# BRIEF — PS-3: limb-aware fit + morph-aware fit

## Context
Part-swap program (`~/workspace/bannon-working-game/part-swap/PLAN.md` §3,
PS-3; `LOG.md` for the PS-2 outcome). PS-2 MERGED as PR #483 (2026-11-23
14:14 EST): 22/24 mesh slots proven, CUSTOMIZE v1.2.0 + BODY_MORPHS v1.2.0,
Uint16 upgrade in both paths. PS-3 is unblocked — same file
(`BANNON_CUSTOMIZE.html`), runs after PS-2's merge.

Mars's order 2026-11-23 14:42: the universal swapper — any hair, beard, or
part from the creation parts onto ANY character. PS-3 is the next step;
PS-6 (hair-chain copy + graft guard) + PS-8 (54-category browser + placement
+ layers) + PS-7 (beard via head/face) follow after PS-3.

## Standing rules (Mars, AGENTS.md)
NEVER DO FROM SCRATCH WHAT'S ALREADY BEEN DONE — build from the existing
fit code + PS-2 proof below. NEVER HAND-TOOL WHAT'S ALREADY BEEN MADE.

## Existing work (read first, don't re-derive)
- `_fitTo` + `_pushOutOfBody` — repo `tools/bricks-2k26/BANNON_CUSTOMIZE.html`
  v1.2.0 (PR #483 merged: slot-map fit field + small-head-part push-out skip
  + Uint16 ordering bugfix). PS-2's proof: `docs/2k26-customize/PS2-SLOT-PROOF.md`
  + renders `docs/2k26-customize/renders/ps2-*.png` (96).
- SCULPT (bind-space deform) — repo `src/modules/sculpt.html`.
- Donor blends (`Body_Chyna` on 7 meshes) — `~/workspace/bannon-body-morphs/`.
- `applyShapeMorphs` wrap chain (already runs sculpt → body-morphs → morphs
  in order) — hook the re-fit into this chain.
- PS-1 decode output (morph inventory): `~/workspace/bannon-partfit-decode/REPORT.md`
  + `~/workspace/bannon-working-game/STEER-PARTFIT-DECODE.md` (FNV-1a-64 hash
  scheme cracked; 8,850-row CASBodyAdjustments grid portable to Bannon).
- PS-2's per-slot dispositions: ELBOW_PADS + KNEE_PADS unprovable-with-reason
  (body-centre fit buries limb parts ~2 cm back — THIS lane owns the fix).

## Scope
1. **Limb-aware fit:** fix the body-centre fit burying limb parts ~2 cm back.
   Prove ELBOW_PADS + KNEE_PADS the way PS-2 proved the rest (swap → render
   bind + posed → eye-check). Update the slots file status to `proven` per
   slot with the render evidence.
2. **Morph-aware fit:** change the order to morph → fit → push-out. When the
   target has an active `Body_*` blend or SCULPT deformation, re-run `_fitTo`
   + `_pushOutOfBody` AFTER the morph applies (hook into the
   `applyShapeMorphs` wrap chain). Re-prove the PS-2 slots under a morphed
   target (at least: a wide-body blend + a SCULPT preset) — the fit must hold
   on the morphed body, not just the bind body.

## Dependencies
PS-2 merged ✓. PS-1 partial — the morph inventory is in hand via SCULPT +
donor blends; PS-1's full per-region geometry is NOT a blocker.

## Done criteria
- ELBOW_PADS + KNEE_PADS `proven` in the slots file with render evidence.
- Swapped parts re-fit after morph application on at least the proven slots;
  renders (morphed target, bind + posed) eye-checked.
- No fit regression on un-morphed targets; no regression to HAIR.

## Push
Land as a PR against `muse/web-upgrade` per the repo's push rules: Git Data
API (blobs first, batch ≤ ~3 MB escaped), verify base file SHAs AT PUSH TIME
(the head moves every ~20 min while the sweep merges), verify via the compare
API (the tree API truncates on this repo). Check PR state before pushing.
Do NOT merge anything yourself. The sweep coordinator owns merges.

## Report back
Checkpoint in `~/workspace/bannon-working-game/part-swap/LOG.md` as you go.
Write `REPORT.md` + `HANDOFF.md` in this workdir
(`~/workspace/bannon-working-game/part-swap/ps3-fit/`). Report: the fit
changes, per-slot proof (renders), and the PR number.
