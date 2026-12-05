# Stage 1 — GRAPPLES A batch report

- **Batch:** GRAPPLES A — 1,248 clips
- **Date:** 2026-11-26
- **Clip list:** `stages/stage1/batches/grapples_a.txt` (1,248 hashes)
- **Flip list:** `stages/stage1/batches/grapples_a_flip.txt` (6 hashes)
- **Source clips:** `arcade-fight-move-2k26/lane-conversion/out/assets/moves/2k26/clips-animit/<HASH>.json`
- **Retargeter:** `arcade-fight-move-2k26/lane-retargeter/code/retarget_animit.py` (read-only use; not modified)
- **Symlink farm:** `stages/stage1/out/grapples_a_src/` — 1,248 symlinks, 0 missing sources, no copies

## 1. Clips retargeted

| Variant | Outdir | Clips | Status |
|---|---|---|---|
| Universal | `stages/stage1/out/grapples_a/` | **1,248 / 1,248** | complete, exit 0 |
| Mixamo | `stages/stage1/out/grapples_a-mixamo/` | **1,248 / 1,248** | complete, exit 0 |

- Universal run: first pass reached 948/1,248 before a runtime restart killed the
  background process (no EDQUOT, no error — the process simply died with the
  restart). Resumed with `--resume`, which added the remaining 300. A final
  1-clip re-run fixed the 6th flip clip (see §4). No errors in either retarget log.
- Mixamo run: single pass, 1,248 clips, exit 0. Same `--flip-root-y` list as universal.
- Both outdirs also contain the retargeter's `_retarget-log.json` sidecar.
  Note: the universal `_retarget-log.json` only holds the final 1-clip fix run —
  the retargeter rewrites that file per run. The authoritative per-clip record
  for the universal variant is the stdout log `grapples_a_retarget.log`
  (all 1,248 clip lines + all 6 step-aware flip lines). The mixamo
  `_retarget-log.json` holds all 1,248 entries with `mixamo_variant: true`
  and the 6 flips flagged.

## 2. Verify — UNIVERSAL variant only (`verify_retarget.py`)

Run: `verify_retarget.py --all --redir <grapples_a> --srcdir <clips-animit> --out <grapples_a>/verify.json`
Result: **664 / 1,248 PASS, 584 FAIL.** Full per-clip results in `grapples_a/verify.json`;
stdout log `grapples_a_verify.log`.

Gate bars (from `verify_retarget.py`): V1 coverage (no missing joints); V2a mean < 0.5°,
max < 2.0°; V2b mean < 10°, max < 30°; V2c < 2.0 mm; V3 format.

| Gate | Pass | Fail |
|---|---|---|
| V1 coverage | 1,248 | 0 |
| V2a joint-angle preservation | 1,248 | 0 |
| V2b displacement direction | 820 | 428 |
| V2c Hips-p consistency | 1,002 | 246 |
| V3 format | 1,248 | 0 |
| **Overall** | **664** | **584** |

Ranges: V2a max 0.40–0.54° (mean-of-means 0.065°); V2b mean 0.88–68.36°,
max 4.13–179.46°; V2c max 0.007–5.787 mm. V2 (displacement distance) is
informational only, not gated: mean 20.7–2,573.8 mm, max 106.9–2,964.8 mm —
the five worst are all flip clips (see §4), expected since verify compares
against the unflipped source frame.

### Failure classification (584 FAILs)

Known classes — 540 clips:

- **V2b-max-only: 379** — V2b mean < 10° but max ≥ 30°, all other gates pass,
  V2c either passing or ≤ 3.1 mm.
- **V2c-only ≤ 3.1 mm: 155** — V2b fully passes, V2c in (2.0, 3.1] mm.
- **Flip-by-design V2b fail: 6** — the six `--flip-root-y` clips (§4). The flip
  changes the root-Y convention, so FK direction vs the unflipped source is
  expected to fail catastrophically (V2b mean 14.9–68.4°). V1/V2a/V3 pass on all six.

**NOT a known class — 44 clips.** These need a call from the lane/parent:

1. **42 non-flip clips failing V2b on the mean (≥ 10°)** — genuine direction
   failures beyond the max-only class. Most sit just over the bar
   (10.0–12.4°), five are large:

   | Clip | V2b mean/max (°) | V2c (mm) |
   |---|---|---|
   | 5B3277758E8CEC98 | 29.65 / 155.31 | 5.678 |
   | 33905A639486ED17 | 17.68 / 179.46 | 1.547 |
   | 2856881F5A10A4D6 | 15.51 / 152.75 | 1.909 |
   | 753C3931B490AA24 | 15.25 / 134.21 | 2.153 |
   | 41221FDBD80C3F47 | 13.65 / 74.80 | 1.715 |
   | 1A571609EC84C2CE | 12.39 / 23.38 | 1.660 |
   | 2DEB73AEA4636E8C | 12.32 / 66.17 | 1.868 |
   | 2EB7098FBF23700B | 12.26 / 174.75 | 1.804 |
   | 5FD620D3F737EC60 | 12.11 / 107.62 | 2.032 |
   | 481DB433BB85E2F4 | 11.98 / 54.65 | 1.889 |
   | 63BBEBEE74399D35 | 11.53 / 23.67 | 1.310 |
   | 7346BE9BCDB5AABD | 11.49 / 61.54 | 2.380 |
   | 1A571509EC84C11B | 11.48 / 34.85 | 1.780 |
   | 8478291E22980982 | 11.44 / 30.12 | 1.692 |
   | 1A571409EC84BF68 | 11.35 / 55.83 | 1.865 |
   | 2861105D5F534E81 | 11.32 / 26.19 | 1.254 |
   | 17CFE6FF10914EE4 | 11.26 / 70.76 | 1.552 |
   | 4176364AA59BA444 | 11.11 / 36.24 | 1.922 |
   | 47C2DB81A56EEC6A | 11.02 / 130.40 | 1.922 |
   | 2468457582828F98 | 11.00 / 115.78 | 1.670 |
   | 3AE7722C57650F1C | 10.93 / 33.02 | 1.552 |
   | 85F767D3F97985A1 | 10.89 / 42.42 | 1.535 |
   | 5298561CE1CB9511 | 10.87 / 156.18 | 1.496 |
   | 6C64F102A43F1061 | 10.85 / 82.69 | 1.970 |
   | 016BDCAF989B62E0 | 10.81 / 100.28 | 1.491 |
   | 7E84ECDB063EEA87 | 10.81 / 47.55 | 1.301 |
   | 5D22A7671D8EA5B7 | 10.80 / 71.40 | 2.258 |
   | 1EB65C6EBBC095C7 | 10.69 / 35.05 | 1.830 |
   | 25CF23FE3C614786 | 10.60 / 67.28 | 1.611 |
   | 580C5AF6713E9170 | 10.59 / 27.07 | 1.863 |
   | 6CA11D6521AD044A | 10.46 / 67.04 | 0.949 |
   | 3A47C73A349153D6 | 10.43 / 109.81 | 1.668 |
   | 7A6603730CBFE1E8 | 10.29 / 61.94 | 1.577 |
   | 854897AE09DEE10F | 10.26 / 29.36 | 2.012 |
   | 6BF06B3DA1BB5EBB | 10.24 / 45.26 | 1.480 |
   | 7DABEBDCF829FDEE | 10.17 / 39.68 | 2.058 |
   | 024028FE9771C183 | 10.16 / 44.12 | 1.510 |
   | 61704AA8F1DEE19F | 10.14 / 61.52 | 1.526 |
   | 2DD409AEA44FDB8D | 10.12 / 34.10 | 2.026 |
   | 29EA90C13C6CDFD3 | 10.06 / 39.44 | 1.906 |
   | 770D5479AA1FB4F9 | 10.05 / 46.73 | 1.849 |
   | 69DC918AAA134E89 | 10.01 / 29.94 | 1.428 |

   (Three of the 1A5714/1A5715/1A5716 family and the 5B3277 clip also carry
   V2c > 2.0 mm; 5B3277758E8CEC98 is the worst of the batch on both V2b mean
   and V2c. Note 1A571609EC84C2CE and 63BBEBEE74399D35 fail on mean while
   their V2b max passes — pure mean failures.)

2. **0978326FB9F8BFCD** — V2b max-only (5.57° / 51.08°) but **V2c = 5.787 mm**,
   above the 3.1 mm known-class ceiling. Worst V2c in the batch.
3. **500562190DAD763C** — V2b fully passes (1.99° / 16.13°) but
   **V2c = 3.642 mm**, above the 3.1 mm ceiling. Only other V2c > 3.1 mm
   besides the two clips above (V2c > 3.1 mm total: 3 clips).

No V1, V2a, or V3 failures anywhere in the batch. No verifier errors.

## 3. Mixamo variant — structural check (NOT `verify_retarget.py`)

Per parent correction: `verify_retarget.py` is not run on mixamo variants — it
fails V2a on the Hips joint by design (the mixamo Hips q is deliberately
`q_mixamo = W_rel @ R_u`, pelvis world orientation in the Mixamo frame).
Instead the check below was run (`stages/stage1/out/check_mixamo.py`,
curve + formula logs alongside it).

| Check | Result |
|---|---|
| (a) File counts | Universal 1,248 clips, mixamo 1,248 clips — exact match, no missing, no extra. (Universal dir holds one extra file, `verify.json`, the verifier's own output — not a clip.) |
| (b) Frames per clip (all 1,248) | fps and duration identical on all clips; `_root` / `_hipsLocal` key counts identical on all clips; track key-sets identical on all clips. Only the Hips track key count differs, in 933 clips (315 identical) — the mixamo Hips track is re-reduced after the q transform, so key counts move but no frames are lost. |
| (c) Field-by-field, 25-clip sample (all 6 flips + 19 random) | `_root` and `_hipsLocal` byte-identical; every non-Hips track byte-identical; top-level `move`/`fps`/`duration`/`loop` identical. Only `mixamorig:Hips` differs. |
| (c) Hips p curve (sample, 21 uniform samples/clip) | Same curve: max \|p_mixamo − p_universal\| = **0.0000 mm** where key counts match, **≤ 1.74 mm** worst where the track was re-reduced (reduction drift only). |
| (c) Hips q = intended transform (sample) | Recomputed `q_mixamo = W_rel @ R_u` from the retargeter's own formula (`W_rel = W_rest_root @ q_root_rel @ R_u @ R_phi_Hips`, `q_root_rel(t) = q_root(0)⁻¹ @ q_root(t)`, rests from `universal_175_rest.json`) using each universal file's own Hips/`_root` tracks, and compared against the shipped mixamo Hips q at 21 uniform samples per clip. Max angle **0.0008–0.562°** per clip, worst **0.56°** over the sample — reduction/sampling noise, not a wrong transform. The two clips with identical key counts agree to 0.001°. |
| Flip flags (mixamo) | `_retarget-log.json`: `mixamo_variant: true` on all 1,248; `flip_root_y: true` on exactly the 6 flip clips. |

Sample used (seed 20261126): 023B02FA6ADE3D1F, 088F031CAA73C1C2,
0B56E334C87AE95A, 16FF6072B962B42D, 1DF3F673DF0AB59E, 220EE82C1192B205,
3788449AB34D527B, 3D4967914F6BD48A, 440E1661F956B95A, 457A6A6449AEB78E,
4B43CDF324562272, 501D1EC6F9B99F7E, 54AFD72BD4015259, 55F0E3DA379DB4B5,
59DC3EFD3223B031, 5CFFD36CFCA7FF93, 5D22A7671D8EA5B7, 63D6FAEE74507E6A,
64ADB38AD2A1B18F, 6843C134B02445DE, 6BA89AC601D346B1, 74DBD606E1A48A30,
76B085A1C8F790FF, 79ADBD9D0229A9F3, 7DADC055349AFB85.

One nuance found while checking: a raw key-list diff of the Hips track shows
q+p+t differences in 18/25 sample clips. That is an artifact of the
re-reduction (different key times), not a content difference — the
curve-sampled comparison above is the correct test, and it passes (p ≤ 1.74 mm,
q matches the formula to ≤ 0.56°).

## 4. Flip clips (`--flip-root-y`, step-aware flip)

All 6 present in both variants with identical snap frames. Step-aware flip
lines appear in both retarget logs; snap data also recorded in each file's
`_retarget.step_aware_flip`.

| Clip | Move | Motion | Frames | Snap | root dY | Hips step (cm) | Verify (universal) |
|---|---|---|---|---|---|---|---|
| 023B02FA6ADE3D1F | Boogeybomb | 50142 | 114 | f22 | 15.6 cm | [-0.0, -10.7, 0.0] | FAIL by design, V2b 68.36/175.63° |
| 0B56E334C87AE95A | Running Powerslam 2 | 50153 | 187 | f17 | 67.7 cm | [-0.0, -57.5, 0.0] | FAIL by design, V2b 22.39/55.80° |
| 54AFD72BD4015259 | Running Powerslam 2 | 50153 | 187 | f18 | 36.1 cm | [-0.0, -21.8, 0.0] | FAIL by design, V2b 65.83/124.64° |
| 63D6FAEE74507E6A | Go Home Driver | 50733 | 83 | f8 | 31.0 cm | [-0.0, -26.7, 0.0] | FAIL by design, V2b 27.47/68.37° |
| 6843C134B02445DE | Layout Gourdbuster | 50041 | 167 | f4 | 37.4 cm | [-0.0, -27.5, 0.0] | FAIL by design, V2b 14.92/90.37° |
| 74DBD606E1A48A30 | Last Shot 3 | 42612 | 183 | f28 | 16.7 cm | [-0.0, -13.8, 0.0] | FAIL by design, V2b 53.36/106.40° |

All six pass V1, V2a, V3; V2c 1.48–2.18 mm (two marginally over the 2.0 mm
bar, within the ≤ 3.1 mm known class). Their V2b failure is the expected
flip-by-design outcome, not a defect. V2info (distance, informational) is
largest on these six (mean up to 2,573.8 mm on 54AFD72BD4015259) for the same
reason — verify compares against the unflipped source frame.

**Brief typo caught and fixed:** the task brief listed the 6th flip hash as
`74DBD606E1A48A30A` (17 chars). The real hash in both `grapples_a.txt` and
`grapples_a_flip.txt` is `74DBD606E1A48A30` (16 chars). The first universal
pass used the brief's 17-char string, which the retargeter silently ignored
(no error, no flip — `flip_root_y: false`, no step-aware line), so that clip
shipped unflipped. Caught by auditing the flip lines, deleted the output, and
re-ran with `--resume` using the flip list read directly from
`grapples_a_flip.txt` — the clip now carries the flip (snap f28, dY 16.7 cm).
The mixamo run used the file's list from the start, so it was never affected.
Lesson for later batches: always take the flip list from the file, never
retype it; the retargeter does not warn on unknown flip hashes.

## 5. Output sizes

| Item | Bytes | MB |
|---|---|---|
| `out/grapples_a/` (universal, 1,248 clips + verify.json + _retarget-log.json) | 209,409,419 | 209.4 MB (199.7 MiB) |
| `out/grapples_a-mixamo/` (mixamo, 1,248 clips + _retarget-log.json) | 209,556,264 | 209.6 MB (199.8 MiB) |
| `out/grapples_a_src/` (symlink farm, 1,248 links — no copies) | 146,016 | 0.14 MB |
| **Total new output** | | **~419 MB** |

No disk/quota errors at any point.

## 6. Logs and artifacts

- `stages/stage1/out/grapples_a_retarget.log` — universal retarget stdout (all runs)
- `stages/stage1/out/grapples_a_mixamo.log` — mixamo retarget stdout
- `stages/stage1/out/grapples_a_verify.log` — universal verify stdout
- `stages/stage1/out/grapples_a/verify.json` — universal verify per-clip results
- `stages/stage1/out/grapples_a_mixamo_check.log` — mixamo structural check output
- `stages/stage1/out/grapples_a_mixamo_curve.log` — mixamo Hips p-curve sampled comparison
- `stages/stage1/out/grapples_a_mixamo_formula.log` — mixamo Hips q formula recomputation
- `stages/stage1/out/check_mixamo.py` — the mixamo structural-check script
- `stages/stage1/out/grapples_a/_retarget-log.json` — universal retargeter sidecar (final 1-clip run only, see §1)
- `stages/stage1/out/grapples_a-mixamo/_retarget-log.json` — mixamo retargeter sidecar (all 1,248)
