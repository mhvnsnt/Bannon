# SEAM FIX lane C-S3 — REPORT

**Batch:** `seam_held_b03.csv` (15 files, held-seam batch 3 of 3)
**PR:** https://github.com/mhvnsnt/Bannon/pull/585 — branch `muse/sweep-seam-h03`, head `43713ae0d2646af8d0604623165677961e2b1258`, base main @ `61a17460`
**DO NOT MERGE** — parent merges after origin verification. 14/14 blobs verified on origin via compare API.
**Result: 14 fixed, 1 unfixable (misawa_wk1, reverted to pristine).**

## Per-file results (mean/max mm, before → after)

| file | pairs | before → after (worst) | gates | flips | status |
|---|---|---|---|---|---|
| mars_bronson_reed | M_Body<>M_Head | 4.68/18.94 → 0.0/0.0 | 0→0 | 1277→1277 | MECHANICAL_OK |
| yorkshire_grit_cactus | M_Body<>M_Head | 4.46/17.76 → 0.0/0.0 | 0→0 | 1245→1245 | MECHANICAL_OK |
| mil_muertes_default | 2 wrist | 4.27/12.17 → 0.51/4.74 | 0→0 | 1205→1205 | MECHANICAL_OK |
| mil_muertes_masked | 2 wrist | 4.27/12.17 → 0.51/4.74 | 0→0 | 1241→1241 | MECHANICAL_OK |
| chris_jericho_1999 | 4 qual + 2 gray-zone | 3.06/10.87 → 0.52/4.68 | 0→0 | 1220→1291 | MECHANICAL_OK |
| chris_jericho_1999_alt | same | same | 0→0 | 1220→1291 | MECHANICAL_OK |
| chris_jericho_1999_entrance | same | same | 0→0 | 1220→1291 | MECHANICAL_OK |
| the_animal_nwa | near-miss sub00<>sub02 | 3.26/5.86 → 1.05/4.20 (= bind) | 0→0 | 1225→1225 | ACCEPTED_WITH_RESIDUALS |
| the_animal_nwa_entrance | same | same | 0→0 | 1225→1225 | ACCEPTED_WITH_RESIDUALS |
| nishimura_wk2 | mesh_13<>mesh_21, mesh_13<>mesh_18 | 4.07/25.33 → 0.28/2.53 | 0→0 | 103→103 | MECHANICAL_OK |
| tanaka_wk2_alt | mesh_09<>mesh_10 | 3.89/97.88 → 0.47/4.68 | 0→0 | 265→240 | MECHANICAL_OK |
| yamamoto_wk2_alt | mesh_12<>mesh_14 | 2.46/36.15 → 0.08/1.06 | 0→0 | 101→101 | MECHANICAL_OK |
| tenryu_wk2_alt | mesh_15<>mesh_17 + 3 supplement | 2.62/68.76 → 0.17/3.88 | 0→0 | 66→99 | MECHANICAL_OK |
| inoue_wk2 | 4 qual | 3.66/40.21 → 0.49/4.43 | 0→0 | 143→196 | ACCEPTED_WITH_RESIDUALS |
| misawa_wk1 | 2 qual + 1 gray-zone | targets closed, mesh_26<>mesh_29 ripped 0→74.04/135.85 | 1→1 | 59→97 | **UNFIXABLE (reverted)** |

All fixed files eye-checked (front + threeq + crops): fix invisible except the black line is gone; no new tears/slits/warps. Renders in `h03/renders/` (front+threeq before/after per fixed file).

## Ship overrides (documented judgment calls)

- **the_animal ×2** — 1-pair near-miss repair closes the target pair to its bind value (posed == bind: no pose opening remains). Two adjacent pairs worsened but stay below threshold (sub01<>sub02 1.31/10.07, sub00<>sub01 0.69/7.41) with no visible line. The 3-pair and 4-pair variants warped the R shoulder top (raised flap; evidence `renders/warp_evidence_animal_4pair/`) and were rejected. Residual: small shoulder-top hairlines (R: static 1.05mm bind offset, unclosable by weight repair; L: sub00<>sub03 contact, bind 2.62mm, outside the seam definition). sub26 is a J_Head-weighted face layer, not a body seam — not welded.
- **inoue_wk2** — run 3 (unified-group, 24 extras) closes all 4 targets (0.11–0.49mm), no newly-qualifying pairs. 4 pairs worsened, all below the qualifying threshold: mesh_17<>mesh_22 1.46/7.27, mesh_08<>mesh_17 2.36/2.91 (mean over 2.0 but max only 2.91 — shallow uniform gap, no visible line), mesh_09<>mesh_17 0.60/2.91, mesh_08<>mesh_16 0.26/2.58. Flips 143→196 (+53, same class as C-S1's inoue_alt +45).

## Unfixable: misawa_wk1 (reverted to pristine)

Unified-group method diverges on this file across 4 runs: run 1 closed all 3 targets (0.21/0.29/0.36) but ripped mesh_26<>mesh_29 open 0.00 → 74.04/135.85mm and mesh_24<>mesh_26 0.00 → 7.29/95.42; run 2 reopened target mesh_24<>mesh_29 with 5 new quals; run 3 reopened it again with 6 new quals + 10 worsened. Cause: 35 torso seam verts carry no J_ weights (left untargeted) in a densely connected mesh cluster — each run shifts the group targets and the cascade grows. No state has all pairs below threshold. Evidence renders: `renders/misawa_unfixable_evidence/` (the 74mm tear is under the t-shirt, not visible at idle — the measurement is the deciding evidence). Pre-existing C2 FAIL (0.6255, t-shirt-shoulder artifact per S2) unchanged in run 1.

## Method notes (what changed mid-lane)

1. **wk files need the multi-prim + unified-group method (parent steer 1).** F-S2's `repair_seams_general.py` reads only `primitives[0]` — it found NO seam verts on 5 of this batch's wk pairs (the coincident verts live on later prims). I built a multi-prim variant first (regression-tested identical on single-prim files), then switched to C-S1's `repair_seams_multiprim.py` per the steer (same merge, plus the unified-group plan). The per-pair averaged fallback target tore misawa/tenryu open (cascades to 123mm) and whack-a-moled nishimura/tanaka — the unified-group method (one shared target per connected component over the 5mm bind graph, J_Shoulder* excluded) converged for tanaka (run 3, 0 worsened) and tenryu (run 3, 0 worsened), and closed nishimura/yamamoto in run 1 with 0 worsened. Fallback-method wk results were superseded and their blobs replaced.
2. **Duplicate `sub00_yCS_gear` meshes (parent steer 2).** Verified by index with C-S2's `diag_indexed.py` (both gear meshes vs every other mesh, all 4 files): every adjacent pair is `contact_or_layered` with bind 3.44–4.10mm — layered gear floating ~4mm off the skin, NOT coincident seams (near-miss rule also excludes them, bind >1.5). **No missed seam pair in any of the 4 files; no repair needed.** The retro_22 failure mode does not apply (that duplicate was a coincident SKIN mesh; these are floating GEAR). Recorded per file in `results.jsonl` (`dup_gear_check`).
3. **Base moved twice during the lane** (9ebfa7b3 → 0ae60cbf → 61a17460). All 14 base SHAs re-verified unchanged at 61a17460 before pushing (contents API). The push script's recursive-tree guard 500s on this repo (129k+ files) — patched to per-path contents-API verification with identical abort semantics.
4. **Nishimura chest "tears" are NOT seams.** The visible chest damage is 103 flipped triangles in torso meshes mesh_08/10/11/14/15 under the idle pose (skin-collapse class); the seam meshes carry 0 flips. Unchanged by the repair (103→103). Out of scope for this seam lane — needs the skin-repair chain.
5. **Jericho findings (all 3 files):** black shoulder slits gone after repair; tiny gray wedge remains at left armpit (delt-flip class, known round-2 limitation, same as F-S1/F-S2 shipped files); small black square under left pec is pre-existing (in before renders too, not a seam).

## Files

- Results: `h03/work/results.jsonl` (per-file records incl. `ship_note`, `dup_gear_check`, `finding`, `unfixable_reason`)
- Blobs: `h03/work/push_blobs.jsonl` (14 uploaded, locals deleted)
- Tools: `h03/work/repair_seams_multiprim.py` (C-S1's unified-group tool, copied), `h03/work/repair_seams_general_multiprim.py` (my variant — superseded, kept for reference), `h03/work/run_batch_h03.py` (added `--repair-tool` override), `h03/work/upload_blobs.py` (accepts `ship == ACCEPTED_WITH_RESIDUALS`), `h03/work/push_h03.py` (per-path base guard)
- Logs: `h03/logs/` (chunkB-rerepair3-1pair, chunkC-wk-*, chunkD-wk-*, dup-gear-*)
- Renders: `h03/renders/` (+ `warp_evidence_animal_4pair/`, `misawa_unfixable_evidence/`)
- Targets: `h03/work/targets_h03.json` (supplements record the run-2/run-3 extra pairs per file)
