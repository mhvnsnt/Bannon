# F-S1 RESUME — Seam Fix Batch b01 (17 files) — DONE 2026-11-24

**Lane:** F-S1-RESUME (full model sweep, seam fix). Resumed after the
~14:18 EST restart drain killed the original F-S1 lane at 3/17.
**PR:** https://github.com/mhvnsnt/Bannon/pull/570 — branch
`muse/sweep-seam-f01`, head `5ef59aa30bdc0a0c9f8b607ad16c5fae15c52d36`,
4 commits, 17 files, mergeable=true. NOT merged (per task).
**Base:** main @ 9ebfa7b3 (unchanged at push time — verified before each chunk).

## Result: 17/17 DONE, 0 unfixable

The 3 pre-kill files (gideon_tallman, ever_field, kiko_tanaka_nwo) were
verified in staging/ + results.jsonl and included WITHOUT redo. The 14
remaining were processed in 3 chunks (5/5/4, ~26/26/19 min each) with the
original lane's resume-safe `work/process_file.py`. Every file: blob
SHA-verified vs main before touching, BEFORE scan + gate + renders,
v4 + v5-Part-A repair on ALL qualifying pairs together, AFTER scan + gate,
AFTER renders + crops, eye-checked front + three-quarter.

| File | Pairs | Worst max before -> after (mm) | Gates | Eye-check |
|---|---|---|---|---|
| gideon_tallman_default | 6 | 37.17 -> 2.39 | PASS -> PASS | PASS |
| ever_field_default | 6 | 35.74 -> 2.39 | PASS -> PASS | PASS |
| kiko_tanaka_nwo | 5 | 50.40 -> 3.72 | PASS -> PASS | PASS |
| suicide_default | 5 | 45.06 -> 4.92 | PASS -> PASS | PASS |
| suicide_x | 5 | 45.06 -> 4.92 | PASS -> PASS | PASS |
| ebb_lowki_2k19 | 6 | 41.96 -> 2.35 | PASS -> PASS | PASS |
| kindle_default | 6 | 42.20 -> 2.45 | PASS -> PASS | PASS |
| flank_default | 6 | 36.98 -> 2.39 | PASS -> PASS | PASS |
| jack_hyde_default | 6 | 36.98 -> 2.39 | PASS -> PASS | PASS |
| shaolin_shadow_default | 6 | 36.98 -> 2.39 | PASS -> PASS | PASS |
| wisteria_vale_default | 6 | 36.98 -> 2.39 | PASS -> PASS | PASS |
| golden_grain_default | 6 | 36.41 -> 4.97 | PASS -> PASS | PASS |
| gold_root_default | 6 | 36.45 -> 2.39 | PASS -> PASS | PASS |
| portal_default | 6 | 36.43 -> 2.39 | PASS -> PASS | PASS |
| trey_grove_default | 6 | 36.43 -> 2.39 | PASS -> PASS | PASS |
| center_field_default | 6 | 36.42 -> 2.39 | PASS -> PASS | PASS |
| gold_circle_default | 6 | 42.84 -> 4.98 | PASS -> PASS | PASS |

All qualifying pairs end at mean <= 2.0mm AND max <= 5.0mm (most at 0.0mm).
C1/C2/C3 PASS before and after on all 17; corrected-C3 PASS on all 17.
No file tore, warped, or regressed; no poke-through fixes needed (none
visible on any after-render).

## Findings (recorded, not fixed — out of lane scope)

- Residual below-threshold openings, invisible at idle: hip pairs
  sub02<>sub04 / sub03<>sub05 at max ~4.9mm (mean <=1.5mm) on suicide x2
  and gold_circle; waist pair sub01<>sub06 at max 4.97mm (mean 2.68mm)
  on golden_grain. None qualifies; left alone per the render-validated
  threshold.
- Total flipped triangles rise slightly after repair on every file
  (e.g. 1186 -> 1231) — the known round-2 delt-flip limitation,
  invisible in renders; pipeline-level fix belongs to the converter lane.
- Small black navel square on some bodies (gideon, ebb, others) is
  pre-existing (in before-renders too), not from this fix.
- No visible poke-through, flat clothing, crush, or floating parts on
  any of the 17 after-renders.

## Push

4 chunk commits via `work/push_chunk.py` (per-blob `gh api` uploads,
proven for 10 MB GLBs — the ~3 MB limit applies to the snapshot-push
transport, not this path). Each chunk verified on origin via the compare
API (5/5, 5/5, 5/5, 2/2 blob SHAs); final compare main...head confirms
all 17 files. Staged GLBs deleted after each verified chunk (disk);
staging/ is empty, no GLBs left in work/.

## Outputs

- `work/results.jsonl` — 17 DONE rows (scans, gates, C3, crops, staging)
- `renders/` — 65 MB: before/after front + three-quarter (768x1024) +
  shoulder/arm crops per file (17 files x 10 renders)
- `work/pr_body.md` — PR body as posted
- `work/run_resume_c{1,2,3}.log`, `work/push_chunk{1,2,3,4}.log`
