# Stage 1 Batch Report — GRAPPLES B (1,249 clips)

- **Batch list:** `stages/stage1/batches/grapples_b.txt` (1,249 hashes)
- **Flip list:** `stages/stage1/batches/grapples_b_flip.txt` (12 hashes)
- **Source:** `arcade-fight-move-2k26/lane-conversion/out/assets/moves/2k26/clips-animit/<HASH>.json`
- **Retargeter:** `arcade-fight-move-2k26/lane-retargeter/code/retarget_animit.py` (read-only; not modified, nothing pushed)
- **Date:** 2026-11-26

## 1. Clips retargeted

| Variant | Out dir | Clips | Size |
|---|---|---|---|
| Universal | `stages/stage1/out/grapples_b/` | **1,249 / 1,249** | 187 MB apparent (190 MB on disk) |
| Mixamo | `stages/stage1/out/grapples_b-mixamo/` | **1,249 / 1,249** | 187 MB apparent (190 MB on disk) |

- Symlink farm `stages/stage1/out/grapples_b_src/`: 1,249 symlinks, 0 missing source clips (symlinks only; source dir not copied).
- Both out dirs contain one extra retargeter artifact each (`_retarget-log.json`); universal additionally holds `verify.json`. File counts above are clips only; every batch hash is present in both variants, no extras.
- Both runs used `--resume --flip-root-y <12 hashes>`; mixamo re-retargeted from source with the same flip list.
- Run notes: the universal run was interrupted by a runtime restart at 993/1,249 clips. The killed run left one 0-byte partial file (`E3C3EEB4C7973FB0.json`), which was deleted; `--resume` then completed the remaining 257 clips (exit 0). Mixamo ran clean in one pass (exit 0, "retargeted 1249 clips").

## 2. Universal verify (verify_retarget.py — universal variant only)

`stages/stage1/out/grapples_b/verify.json` — **689 / 1,249 PASS (55.2%)**, 560 fail.
Gate bars: V2a mean < 0.5° / max < 2.0°; V2b mean < 10° / max < 30°; V2c < 2.0 mm.

| Gate | Pass | Fail |
|---|---|---|
| V1 (joint coverage) | 1,249 | 0 |
| V2a (joint-angle preservation) | 1,249 | 0 |
| V2b (FK direction) | 846 | 403 |
| V2c (root/Hips drift) | 1,005 | 244 |
| V3 (format) | 1,249 | 0 |
| **Overall** | **689** | **560** |

Failure signatures (which gates failed): V2b-only **316**, V2c-only **157**, V2b+V2c **87**.
No clip fails V1, V2a, or V3. V2a max overall 0.5393°. V2c median 1.742 mm, p95 2.270 mm, max 12.867 mm.

### Known-class accounting

557 of the 560 failures fall in the known classes (V2b-only fail; V2c ≤ 3.1 mm; flip-by-design V2b fail):

- V2b-only: 316 — all fail only the V2b gate.
- V2c-only with V2c ≤ 3.1 mm: 156 of 157.
- V2b+V2c with V2c ≤ 3.1 mm: 85 of 87.
- Flip clips: 11 of 12 fail by design on V2b (see §3); the 3 flip clips that also fail V2c (90CB204EF8FD4B60 2.311 mm, 9B50646935CC94C3 2.060 mm, AEE36EE581495569 2.049 mm) are all ≤ 3.1 mm.
- Tail note (within the known V2b-only class, not a new class): 18 non-flip clips have V2b max > 90° (single-frame direction reversals with low mean, e.g. C303349DAA3F0F3D max 160.03° / mean 6.44°).

## 3. Failures NOT in the known classes — 3 clips (all V2c > 3.1 mm)

| Clip | V2c | V2b mean/max | V2 mean / p95 / max | Frames | Note |
|---|---|---|---|---|---|
| `CE4611AE7378F03B` | **12.867 mm** | 6.13° / 26.25° | 171.3 / 343.5 / 461.4 mm | 212 | **Real outlier** — V2c ~6× the bar and ~4× the 3.1 mm known-class bound; also the largest V2 (FK distance) in the batch. Needs a look. |
| `EC7AED52F9D7D88D` | 3.635 mm | 13.36° / 94.93° | 315.1 / 912.2 / 1038.1 mm | 174 | Over the bound; largest V2 distance in the batch (p95 912 mm, max 1038 mm). |
| `C350D5B7A9F1E4D4` | 3.115 mm | 3.64° / 50.66° | 49.6 / 201.9 / 326.2 mm | 380 | Marginal — 0.015 mm over the 3.1 mm bound. |

No other failure falls outside the known classes.

## 4. Flip clips — step-aware flip (12/12 confirmed)

All 12 flip hashes got the step-aware flip in **both** variants (12 `step-aware flip:` lines in each retarget log; `flip_root_y: true` in exactly 12 files per variant; `_retarget.step_aware_flip` records identical between variants; no other clip carries one).

Note: in the merged retarget logs the stderr flip lines interleave with buffered stdout clip lines, so log-line adjacency misattributes them — snap frames below are taken from each clip's `_retarget.step_aware_flip` record, not from log position.

| Clip | Snap frame | Root dY | Hips step (Y) | S (Y) | Universal verify |
|---|---|---|---|---|---|
| `8C1324D2E4ED91F1` | f15 | 26.7 cm | −23.2 cm | −23.2 cm | FAIL (V2b max 168.35°) |
| `90CB204EF8FD4B60` | f11 | 31.0 cm | −26.8 cm | −26.8 cm | FAIL (V2b max 112.94°) |
| `992517A041E84291` | f9 | 23.9 cm | −19.7 cm | −19.8 cm | FAIL (V2b max 175.72°) |
| `9B50646935CC94C3` | f11 | 21.1 cm | −15.3 cm | −15.5 cm | FAIL (V2b max 129.21°) |
| `A431874B1B3007B4` | f19 | 116.2 cm | −113.3 cm | −114.9 cm | **PASS** (V2b 3.92° / 17.37°) |
| `AEE36EE581495569` | f8 | 29.5 cm | −20.8 cm | −20.8 cm | FAIL (V2b max 162.20°) |
| `C7A5F52C5963F19D` | f4 | 34.1 cm | −25.7 cm | −27.0 cm | FAIL (V2b max 60.69°) |
| `CA745D5BF345B440` | f20 | 80.4 cm | −72.5 cm | −75.2 cm | FAIL (V2b max 58.89°) |
| `D0D3B4EF18A05EAD` | f7 | 28.0 cm | −25.0 cm | −25.0 cm | FAIL (V2b max 148.26°) |
| `EAB39C02A0218600` | f27 | 60.0 cm | −55.7 cm | −57.4 cm | FAIL (V2b mean 13.69° > 10° bar; max only 19.69°) |
| `F34DFA1655CFE720` | f13 | 26.8 cm | −22.5 cm | −23.7 cm | FAIL (V2b max 59.14°) |
| `F95B03A6C0EFDFB2` | f9 | 29.3 cm | −22.6 cm | −23.2 cm | FAIL (V2b max 173.37°) |

11/12 fail by design on V2b (the flipped root-Y inverts the FK direction the gate measures); `A431874B1B3007B4` passes despite the flip (largest root step in the batch, 116.2 cm). All 12 have V2c ≤ 2.311 mm and V2a max ≤ 0.503°.

## 5. Mixamo variant check (NOT verify_retarget.py — by design it fails mixamo V2a on Hips q)

Per parent correction: mixamo was checked structurally + by curve/formula, same method as the grapples_a lane. No mixamo verify pass rate is claimed.

**(a) File counts match exactly:** universal 1,249 clips, mixamo 1,249 clips, missing [], extra [].

**(b) Frames match per clip:** fps/duration identical on all clips; `_root`/`_hipsLocal` key counts identical on all clips; track-name sets identical on all clips. Keyframe-count mismatches (all clips): **910** — all confined to the `mixamorig:Hips` track key count (keyframe reduction re-samples the rewritten Hips track; grapples_a saw 933/1,249 the same way).

**(c) Only the Hips track differs — field-by-field over ALL 1,249 clips** (`grapples_b_mixamo_check.json`):
- 235 clips: strict Hips-q-only diff (identical key counts, only `q` differs).
- 1,014 clips: Hips-only anomalies (910 key-count diffs, 104 same-count t/p shifts from reduction).
- **Zero** non-Hips track diffs, zero `_root`/`_hipsLocal` diffs, zero top-level (`move`/`fps`/`duration`/`loop`) diffs, zero `_retarget` diffs beyond the two expected variant-metadata keys (`variant`, `quat_bind`), zero role/performer-count diffs.

**Deep-diff sample** (31 clips = all 12 flips + 19 deterministic pseudo-random, seed 20261126; `grapples_b_mixamo_check2.log`): 7/31 Hips-q-only, 24/31 q+p+t — all 24 are Hips resampling (key counts differ), no other track differs in any sample clip. Max |Hips q component| delta in sample: 1.4893.

**Curve-sampled Hips comparison** (same 31-clip sample; `grapples_b_mixamo_curve_formula.log`): worst max|p_m − p_u| = **1.5679 mm** (grapples_a: 1.7407 mm) — inside the retargeter's 2 mm position-reduction tolerance. D(t) = q_m·conj(q_u) spread up to 158.45° — informational only, expected: q_mixamo carries root yaw relative to t=0, so D varies with root yaw (grapples_a saw up to 179.49°).

**Formula check** (same 31-clip sample): predicted q_mixamo = R_root_rest @ q_root_rel @ R_u @ R_phi_Hips @ R_u (from the shipped universal `_root` + Hips tracks) vs shipped mixamo Hips q, sampled at 25 uniform times: worst **0.7949°** over 30/31 clips (retargeter keyframe-reduction tolerance is 0.5° per track; grapples_a worst was 0.5620°). One sample-time spike: `C7A5F52C5963F19D` 2.1578° at t=0.928 s only — diagnosed as a slerp-across-discontinuity sampling artifact, not a wrong transform: the source has a genuine ~173° root/Hips snap between t=0.9167 and t=0.9333 (present in both universal `_root` and Hips tracks), and the mixamo track drops the 0.9333 key in reduction, so the two slerps cross the discontinuity differently. Key-aligned (no interpolation) formula error for that clip: worst **0.3735°** over 46 common key times, **0.0000°** at the discontinuity-adjacent keys t=0.9167 and t=0.9500.

## 6. Artifacts

- Universal clips: `stages/stage1/out/grapples_b/` (+ `verify.json`, `_retarget-log.json`)
- Mixamo clips: `stages/stage1/out/grapples_b-mixamo/` (+ `_retarget-log.json`)
- Symlink farm: `stages/stage1/out/grapples_b_src/` (1,249 symlinks)
- Logs: `stages/stage1/out/grapples_b_retarget.log`, `grapples_b-mixamo_retarget.log`, `grapples_b_verify.log`
- Mixamo checks: `stages/stage1/out/grapples_b_mixamo_check.json` (strict all-clip diff), `grapples_b_mixamo_check2.log` (structural + deep-diff sample), `grapples_b_mixamo_curve_formula.log` (curve + formula sample)
- Check scripts: `stages/stage1/out/grapples_b_mixamo_check.py`, `grapples_b_check_mixamo.py`, `grapples_b_mixamo_curve_formula.py`
