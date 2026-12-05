# Seam Fix Lane C-S2 — REPORT

**Batch:** `seam_held_b02.csv` (15 files, worst-first) — held-seam batch 2 of 3, Full Model Sweep
**Branch:** `muse/sweep-seam-h02` — **PR: https://github.com/mhvnsnt/Bannon/pull/583**
**Head commit:** `288548bdc76aa0c9e8758f2d3a9d7eeb64972653` (base main @ `61a17460d786fbf2c5d33ddfd4ab49a904613490`; brief base was `9ebfa7b3` — main moved, all 14 paths re-verified unchanged on the new head before pushing)
**Blobs verified on origin:** 14/14. **NOT merged** — parent merges after origin verification.
**Date:** 2026-11-24 → 2026-11-25 (EST). Workdir: `~/workspace/bannon-model-sweep/fix-combined/h02/`

## Result: 14 / 15 fixed + eye-check PASSed, 1 unfixable

| # | File | Status | Eye-check | Flips before → after | Gate before → after |
|---|---|---|---|---|---|
| 1 | `2k19/chris_jericho/chris_jericho_retro_22.glb` | MECHANICAL_OK | PASS | 1362 → 1443 | 0 → 0 |
| 2 | `2k19/chris_jericho/chris_jericho_retro_44.glb` | MECHANICAL_OK | PASS | 1207 → 1288 | 0 → 0 |
| 3 | `2k19/chris_jericho/chris_jericho_retro_52.glb` | MECHANICAL_OK | PASS | 1207 → 1288 | 0 → 0 |
| 4 | `2k19/chris_jericho/chris_jericho_retro_54.glb` | MECHANICAL_OK | PASS | 1207 → 1288 | 0 → 0 |
| 5 | `2k19/chris_jericho/chris_jericho_retro_62.glb` | MECHANICAL_OK | PASS | 1207 → 1288 | 0 → 0 |
| 6 | `2k19/chris_jericho/chris_jericho_retro_64.glb` | MECHANICAL_OK | PASS | 1207 → 1288 | 0 → 0 |
| 7 | `2k19/iron_tusk/iron_tusk_hawk_nwa.glb` | MECHANICAL_OK | PASS | 1324 → 1324 | 0 → 0 |
| 8 | `wk1/arashi/arashi_wk1.glb` | MECHANICAL_OK | PASS | 72 → 72 | 0 → 0 |
| 9 | `wk1/great_white_north/nakanishi_wk1.glb` | MECHANICAL_OK | PASS | 72 → 72 | 0 → 0 |
| 10 | `wk1/osamu_nishimura/nishimura_wk1.glb` | MECHANICAL_OK | PASS | 37 → 37 | 0 → 0 |
| 11 | `wk1/osamu_nishimura/nishimura_wk1_alt.glb` | GAP_STILL_OPEN, **ship: true** | PASS | 50 → 55 | 0 → 0 |
| 12 | `wk2/great_white_north/nakanishi_wk2_alt.glb` | GAP_STILL_OPEN, **ship: true** | PASS | 92 → 92 | 0 → 0 |
| 13 | `wk2/kazunari_murakami/murakami_wk2.glb` | MECHANICAL_OK | PASS | 63 → 63 | 0 → 0 |
| 14 | `wk2/kazunari_murakami/murakami_wk2_alt.glb` | MECHANICAL_OK | PASS | 93 → 93 | 0 → 0 |
| 15 | `wk2/minoru_tanaka/tanaka_wk2.glb` | **UNFIXABLE_WEIGHT_REPAIR** | — | 221 → 223 (attempt-3 run, not shipped) | 0 → 0 |

Threshold: pair fixed iff mean ≤ 2.0 mm AND max ≤ 5.0 mm (target 0.0 mm). All gates exit 0 (PASS) before and after. No C3 issues in this batch.

## Per-file before → after gaps (mean / max mm)

### YOBJ (F-S2 general tool, + indexed tool for retro_22)

**retro_22** (indexed re-repair — see discovery 1). Qualifying pairs:
- `sub01<>sub03`: 6.44/20.48 → 0.0/0.0
- `sub01<>sub02`: 5.64/16.23 → 0.0/0.0
- `sub02<>sub04`: 3.06/10.87 → 0.52/4.68
- Gray supplement `sub03<>sub05`: 1.78/7.61 → 0.52/4.68
- Indexed neck pairs (verified on fixed GLB): `#0<>#1` 0.12/0.76, `#0<>#2` 0.05/0.60, `#0<>#3` 0.05/0.60.
- Eye-check: front+threeq clean, shoulder wedges gone, no tears/warps. Small black pec square pre-existing (in before too).

**retro_44 / 52 / 54 / 62 / 64** (identical body, 5 qualifying pairs each + 1 gray supplement; re-repaired with the neck pair added):
- `sub00<>sub03`: 13.86/28.37 → 0.40/4.29
- `sub00<>sub02`: 11.85/22.66 → 0.37/2.47
- `sub01<>sub03`: 6.44/20.48 → 0.13/3.76
- `sub01<>sub02`: 5.64/16.23 → 0.12/2.48
- `sub02<>sub04`: 3.06/10.87 → 0.52/4.68
- Gray supplement `sub03<>sub05`: 1.78/7.61 → 0.52/4.68
- Neck pair `sub00<>sub01`: 1.09/6.30 → 0.12/0.76 (closed by re-repair; first repair had worsened it to 1.51/7.75)
- Eye-check: retro_52 before had clear black wedges at both inner shoulders — GONE in after (shoulders crops are the decisive proof). 44/54/62/64 clean (jackets cover shoulders). Pre-existing small black pec square on 52/62/22.

**iron_tusk_hawk_nwa** (re-repaired with 3 newly-qualifying neck pairs added):
- `sub03<>sub26`: 11.33/29.83 → 0.52/2.61
- `sub01<>sub26`: 11.31/19.48 → 0.09/0.35
- `sub02<>sub26`: 10.46/12.80 → 0.52/2.62
- Eye-check: thin dark line across the neck base (opened by first repair) GONE after re-repair. Small black mark on left upper chest pre-existing.

### wk multi_other (multi-prim tool — see method notes)

**nishimura_wk1** — `mesh_11<>mesh_22`: 10.45/102.43 → 0.53/4.53. Neighbors `mesh_12<>mesh_22`, `mesh_11<>mesh_13`: 0.0/0.0. Eye-check: clean; long red coat hides the thigh zone; no tears/warps/spikes.

**nakanishi_wk1** — `mesh_11<>mesh_14`: 9.50/84.29 → 0.37/2.89. Gray supplement `mesh_22<>mesh_24` EXCLUDED (shirt pair; unchanged 1.84/17.45). Eye-check: shirt intact, identical to before; collar flesh patches pre-existing.

**nakanishi_wk2_alt** — `mesh_11<>mesh_15`: 9.50/84.29 → 0.37/2.89. **Still open (ship decision):** `mesh_21<>mesh_24` shirt-shirt 3.94/17.73 UNCHANGED (garment-guard skipped). Gray supplement `mesh_23<>mesh_25` EXCLUDED (unchanged 1.84/17.45). Eye-check: shirt intact, identical to before. See "Partial fixes".

**nishimura_wk1_alt** — `mesh_21<>mesh_22`: 9.42/107.85 → 0.48/4.09. **Still open (ship decision):** 3 necktie pairs `mesh_00/03/04<>mesh_25` (2.55/13.01, 2.97/9.93, 3.93/13.01) all UNCHANGED (garment-guard skipped). Eye-check: suit+tie intact, identical to before. See "Partial fixes".

**arashi_wk1** — `mesh_11<>mesh_16`: 8.55/106.69 → 0.61/4.82; `mesh_11<>mesh_17`: 7.36/92.06 → 0.61/4.82. Near-miss supplement `mesh_16<>mesh_17`: 17.21/106.69 → 1.04/4.82 (verified by direct scan of the fixed GLB). Eye-check: shirt+tights intact; left-shoulder flesh patch pre-existing.

**murakami_wk2** — `mesh_16<>mesh_18`: 6.76/87.83 → 0.28/3.62; `mesh_16<>mesh_19`: 2.24/60.36 → 0.13/3.62. Eye-check: clean; armpit hole finding (see discovery 8). Right neck-base dark patch pre-existing.

**murakami_wk2_alt** — `mesh_11<>mesh_13`: 6.76/87.83 → 0.28/3.62; `mesh_11<>mesh_14`: 2.24/60.36 → 0.13/3.62. Near-miss supplements `mesh_23<>mesh_25` (3.49/43.87), `mesh_24<>mesh_25` (3.37/8.36) garment-skipped, unchanged. Eye-check: shirt intact; no visible defect.

**tanaka_wk2 — UNFIXABLE_WEIGHT_REPAIR (not shipped).** Target `mesh_11<>mesh_12` is closable (9.57/97.88 → 0.69/4.67) but every repair opens neighbors ring by ring: attempt 1 opened 2, attempt 2 opened 3 more, attempt 3 opened 4 more (final: `mesh_04<>mesh_08` 6.29/44.45, `mesh_04<>mesh_09` 2.91/74.22, `mesh_07<>mesh_09` 4.60/74.22, `mesh_08<>mesh_09` 8.11/51.74, all from 0.0/0.0). The overlap closure for the target pair spans **35 pairs** (meshes 00–12, 15, 23 — torso+thighs), so one unified target would weld torso and thighs to a single averaged weight set; the pooled target also mixes leg + torso bones, corrupting the leg target. No visible defect ships: the tear is hidden by white tights in the idle render. Fixed GLB deleted; attempt-3 after-renders remain (identical to before — tear hidden).

## Partial fixes (ship decisions)

Two files ship as GAP_STILL_OPEN with `ship: true` in `results.jsonl` — their only still-open pairs are **garment pairs skipped by the garment guard, UNCHANGED from pristine**, not visible as defects; all body pairs closed, 0 worsened, gate PASS, eye-check PASS:

- **nakanishi_wk2_alt**: `mesh_21<>mesh_24` (shirt-shirt, 3.94/17.73). Weight repair warps the shirt — proven by the warped attempt-2 renders (see discovery 6).
- **nishimura_wk1_alt**: 3 necktie pairs `mesh_00/03/04<>mesh_25` (2.55/13.01, 2.97/9.93, 3.93/13.01). Same reason.

## Method notes

- **Base method:** round-2 proven v4 + v5 Part A weight repair only. NEVER v3, NEVER v5 Part B / `repair_delt_flips.py`. All qualifying + supplement pairs repaired TOGETHER in one run per file; after every repair ALL pairs re-measured; worsened pairs re-repaired with that pair included directly (driver loop, up to 3 attempts).
- **YOBJ:** F-S2's patched `repair_seams_general.py` (near-miss rule + `--extra`). retro_22 needed `repair_seams_indexed.py` (see discovery 1).
- **wk multi_other:** `repair_seams_multiprim.py` — merges ALL prims per mesh exactly like `scan_seam.py`'s `posed_mesh()`, per-prim write-back; roles computed from SEAM VERTS per pair, not the whole mesh. Three additions over the base multi-prim tool:
  1. **Unified target per connected component of fallback pairs** — one junction = one target (pooled J_-only weights of the component's seam verts). Per-pair targets make shared seam verts fly ~100 mm (nishimura_wk1 diagnosis: 13/14 + 18/19 seam verts matched, 1 shared vert per side got the other pair's target).
  2. **Protected verts** — verts that are seam verts of ANY pair in the file keep their weights unless they are seam verts of THIS pair (a 6 cm band otherwise swallows the next pair's seam).
  3. **GARMENT GUARD** — pairs whose seam verts sit on loose-garment/hair materials are SKIPPED (`shirt_body, shirt_arm, si_tsyatu, si_tsyatusode, nekutai, hukua, hukub, rogo, rogob, kami, kamia, kamib, botan`); blocklisted verts also excluded from bands. Tight body-following materials (leg/asi/hiza/karada/body/arm/ude/pants/pantu/boots/kutu/face mats) repair normally.
- **C-S1 steer compliance (received 2026-11-25 ~02:35, after all wk repairs were done):** the steer required C-S1's multi-prim tool + unified-group method + no global-average target, and reading C-S1's notes (`h01/work/results.jsonl` + `gap_table.txt`). Verified before uploading:
  - h02's wk repairs already used a multi-prim tool (independently built, same merge-all-prims approach as C-S1's `h01/work/repair_seams_multiprim.py`).
  - h02's unified-component target is the same method as C-S1's unified-group (connected components over the 5 mm bind graph, one shared J_-only target per group). All wk repair pairs in this batch are fallback leg/leg pairs, so "component of fallback pairs" = "component of all repair pairs" here. No global-average target was used anywhere.
  - J_Shoulder* exclusion: h02's tool does not explicitly exclude it, but it is **moot for this batch** — dry-runs on the fixed GLBs print the actual unified targets: nishimura_wk1 `{J_Knee_R 0.36, J_Knee_L 0.27, J_Leg_L 0.20, J_Leg_R 0.17}`, murakami_wk2 `{J_Knee_R 0.32, J_Knee_L 0.28, J_Leg_R 0.21, J_Leg_L 0.19}`, nakanishi_wk1 `{J_Leg_L 0.83, J_Knee_L 0.10, J_Leg_R 0.04, J_Knee_R 0.03}` — knee/leg joints only, zero shoulder involvement (all repaired wk pairs are thigh pairs). The exclusion matters for shoulder-area seams; none exist in this batch's wk repairs. Adding the exclusion to the h02 tool is still recommended for future batches with shoulder-adjacent wk pairs.
  - C-S1's `results.jsonl` carries no per-file method-note fields; the method is documented in the h01 tool docstring + run logs + `gap_table.txt`, all read. C-S1's PR #581 (branch `muse/sweep-seam-h01`, head `3b471b5d`) is open vs the same main head.
- **Renders:** front+threeq, real 2K26 idle pose, PNG 768×1024, Blender under `xvfb-run -a` with `XDG_RUNTIME_DIR=/tmp/xdg-runtime`, `LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu`. 300 PNGs in `h02/renders/` (before/after + shoulders/thighs/wrist crops).
- **Disk:** workspace effectively full (logical quota). Local fixed GLBs deleted by the upload script after blob upload; only renders + logs + this report kept locally.

## Discoveries / flags for the parent

1. **retro_22 duplicate-name collision — S1-scan-level finding, may affect other batches.** retro_22 has TWO `sub00_yCS_skin` meshes (idx 0 = real head, 3936 verts; idx 24 = tiny 2 cm face patch). `scan_seam.py` and the general repair tool key meshes by name, so idx 24 overwrote idx 0: the S1 scan never formed sub00 pairs, and the standard repair left neck/delt pairs open. Fixed with `repair_seams_indexed.py` (all 7 pairs in one run, `#N` index labels). Other batch YOBJ files checked for dup names: retro_52 none, iron_tusk none. **Other batches should be checked for duplicate mesh names — their sub00 pairs may have been missed by S1.**
2. **wk multi-prim limitation** — the general tool reads `primitives[0]` only; wk meshes have 1–4 prims spanning different body regions (nishimura_wk1 mesh_11: prim0 7-vert neck patch, prim1 hand, prim2 left thigh). Led to `repair_seams_multiprim.py`.
3. **Garment warp — nakanishi shirts.** nakanishi_wk1 attempt-2 after render: shirt ballooned/twisted; nakanishi_wk2_alt attempt-2: shirt bunched/twisted, hem riding up — both MECHANICAL_OK by the numbers but EYE-CHECK FAIL. Cause: gray-zone supplement pairs (shirt pairs) repaired with a unified target mixing body + garment weights. Both warped GLBs deleted; narrow repairs (qualifying pairs only) converged cleanly. **Lesson: MECHANICAL_OK does not mean shippable — the eye-check is the gate.** This is what the garment guard now prevents.
4. **tanaka_wk2 ripple / unfixable** — see per-file section above. 35-pair overlap closure; one unified target would weld torso+thighs.
5. **murakami_wk2 armpit wedge (pre-existing, not a seam).** A visible dark triangular hole at the left chest/armpit persists unchanged in the after render. The three candidate shoulder pairs are all FACE pairs (y 1.62–1.70), and ALL coincident pairs near the armpit measure 0.0/0.0. It is a single-mesh hole / pose artifact in the torso mesh, not fixable by weight repair. Recorded as a finding; left arm hangs oddly (idle-pose asymmetry, pre-existing). Right neck-base dark patch also pre-existing.
6. **Pre-existing small black squares** on the left pec (retro_52, retro_62, retro_22) and navel on some bodies — present in BEFORE renders, not caused by repair.
7. **Flips:** YOBJ retro repairs raise total_flips 1207→1288 (+81, consistent across all 5 retros; retro_22 1362→1443); iron_tusk unchanged (1324→1324); wk files unchanged or +5 (nishimura_wk1_alt 50→55). Gates PASS, renders clean — sub-visible seam-triangle inversions, noted not blocking.
8. **Driver-save clobber hazard:** do NOT edit `results.jsonl` while a driver/rerepair process is running — it loads records at startup and saves the whole file after each file, clobbering concurrent edits (proven 2026-11-25 ~01:40: nishimura_wk1's eyecheck field was clobbered by chunk 6's save; re-recorded later). `eyecheck_pass.txt` is safe to append anytime.

## Other-defect findings (recorded, not fixed — no proven fix attempted)

- murakami_wk2: armpit triangular hole (discovery 5) + odd left-arm hang + right neck-base dark patch (all pre-existing).
- nakanishi_wk1 / wk2_alt: two small flesh patches at shirt shoulder tops (collar gaps, pre-existing); wk2_alt has a small dark slit on the left chest of the shirt (possible `mesh_23<>mesh_24` 1.18/23.19 pair — below the gray-zone mean floor, not in supplement).
- arashi_wk1: small flesh patch at left shirt shoulder (persists after, pre-existing).
- tanaka_wk2: dark speckled vertical strip on inner left thigh (uncertain — texture/shadow or tear); lumpy flesh masses at shoulder tops (likely hair, pre-existing).
- retro_52/62/22: small black pec square (pre-existing); some bodies: small black navel square (pre-existing, F-S1 also noted this).

## Files / logs

- Report: `~/workspace/bannon-model-sweep/fix-combined/h02/REPORT.md` (this file)
- Results: `h02/work/results.jsonl` (15 records), `h02/work/eyecheck_pass.txt` (14 slugs)
- Renders: `h02/renders/` (300 PNGs, before/after + crops)
- Tools: `h02/work/repair_seams_multiprim.py`, `repair_seams_indexed.py`, `repair_seams_general.py`, `run_batch_h02.py`, `rerepair_h02.py`, `upload_blobs_h02.py`, `push_h02.py`
- Logs: `h02/work/run_chunk{1..8}.log`, `run_rerepair_yobj.log`, `retro22_repair.log`, `upload_blobs.log`, `push_h02.log`, `push_h02_dryrun.log`
- PR record: `h02/work/pr.json`
- Blob SHAs: `h02/work/push_blobs.jsonl` (14 blobs; tanaka_wk2 has none — not shipped)
