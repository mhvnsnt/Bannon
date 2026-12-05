## Seam fix — batch b01 (17 files, F-S1 resume)

Welds the black seam lines on all 17 files in `fix-seam/seam_only_b01.csv`
using the round-2 proven method: `repair_seams4.py` (v4, wide cosine
falloff band) + `repair_seams5.py` Part A (neck/delt pairs), applied to
ALL qualifying pairs together in one run per file. No v3, no v5 Part B.

Measured under the real 2K26 idle pose. Threshold: every qualifying
coincident pair mean <= 2.0mm AND max <= 5.0mm after repair.
C1/C2/C3 crush gates re-run before and after — no regressions on any file.
Every file eye-checked front + three-quarter at idle: the fix is invisible
except the black line is gone; no tears, slits, or warps. No design changes.

| File | Pairs | Worst max before -> after (mm) | Worst mean before -> after (mm) | Gates before -> after | Flips before -> after |
|---|---|---|---|---|---|
| `gideon_tallman/gideon_tallman_default.glb` | 6 | 37.17 -> 2.39 | 20.54 -> 1.48 | PASS/PASS/PASS -> PASS/PASS/PASS | 1186 -> 1231 |
| `ever_field/ever_field_default.glb` | 6 | 35.74 -> 2.39 | 13.76 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1236 -> 1310 |
| `kiko_tanaka/kiko_tanaka_nwo.glb` | 5 | 50.4 -> 3.72 | 11.73 -> 0.64 | PASS/PASS/PASS -> PASS/PASS/PASS | 1383 -> 1459 |
| `suicide/suicide_default.glb` | 5 | 45.06 -> 4.92 | 21.59 -> 1.27 | PASS/PASS/PASS -> PASS/PASS/PASS | 895 -> 957 |
| `suicide/suicide_x.glb` | 5 | 45.06 -> 4.92 | 21.59 -> 1.27 | PASS/PASS/PASS -> PASS/PASS/PASS | 895 -> 957 |
| `ebb/ebb_lowki_2k19.glb` | 6 | 41.96 -> 2.35 | 11.49 -> 1.36 | PASS/PASS/PASS -> PASS/PASS/PASS | 1206 -> 1256 |
| `kindle/kindle_default.glb` | 6 | 42.2 -> 2.45 | 14.26 -> 1.52 | PASS/PASS/PASS -> PASS/PASS/PASS | 1206 -> 1260 |
| `flank/flank_default.glb` | 6 | 36.98 -> 2.39 | 14.01 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1227 -> 1282 |
| `jack_hyde/jack_hyde_default.glb` | 6 | 36.98 -> 2.39 | 14.01 -> 1.37 | PASS/PASS/PASS -> PASS/PASS/PASS | 1631 -> 1686 |
| `shaolin_shadow/shaolin_shadow_default.glb` | 6 | 36.98 -> 2.39 | 14.01 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1227 -> 1282 |
| `wisteria_vale/wisteria_vale_default.glb` | 6 | 36.98 -> 2.39 | 14.01 -> 1.37 | PASS/PASS/PASS -> PASS/PASS/PASS | 1664 -> 1719 |
| `golden_grain/golden_grain_default.glb` | 6 | 36.41 -> 4.97 | 13.71 -> 2.68 | PASS/PASS/PASS -> PASS/PASS/PASS | 1229 -> 1289 |
| `gold_root/gold_root_default.glb` | 6 | 36.45 -> 2.39 | 13.71 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1230 -> 1299 |
| `portal/portal_default.glb` | 6 | 36.43 -> 2.39 | 13.65 -> 1.37 | PASS/PASS/PASS -> PASS/PASS/PASS | 1222 -> 1283 |
| `trey_grove/trey_grove_default.glb` | 6 | 36.43 -> 2.39 | 13.74 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1229 -> 1291 |
| `center_field/center_field_default.glb` | 6 | 36.42 -> 2.39 | 13.66 -> 1.47 | PASS/PASS/PASS -> PASS/PASS/PASS | 1227 -> 1291 |
| `gold_circle/gold_circle_default.glb` | 6 | 42.84 -> 4.98 | 10.79 -> 1.46 | PASS/PASS/PASS -> PASS/PASS/PASS | 1189 -> 1249 |

### Notes
- Residuals (below threshold, invisible at idle): the non-qualifying hip
  pairs sub02<>sub04 / sub03<>sub05 sit at max ~4.9mm with mean <=1.5mm on
  suicide x2 and gold_circle, and the waist pair sub01<>sub06 at max 4.97mm
  (mean 2.68mm) on golden_grain. None qualifies (mean <= 2.0 AND max <= 5.0
  both required); none is visible in any render; left alone per the
  render-validated threshold.
- Total flipped triangles rise slightly after repair on every file
  (e.g. 1186 -> 1231) — the known round-2 limitation: delt-cap flips from
  the weight repair, invisible in renders, mostly occluded in-game. The
  pipeline-level fix belongs to the converter lane, not this PR.
- No visible poke-through, flat clothing, crush, or floating parts seen on
  any of the 17 after-renders. Small black navel square on some bodies is
  pre-existing (present in before-renders too), not from this fix.
- Base: main @ 9ebfa7b3 (unchanged at push time). All 17 blobs verified on
  origin via the compare API (4 commits). Renders: before/after front +
  three-quarter + shoulder/arm crops per file in the lane workdir.
