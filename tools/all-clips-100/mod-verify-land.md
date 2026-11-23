# Bannon mod-pack clips — lane 1 record: VERIFY + LAND

**Lane:** 1 of 4 (verify + land the mod-pack decodes). **Date:** 2026-11-22/23 UTC.
**Work dir:** `~/workspace/bannon-modded-move-packs/`
**Decoder run (parallel decode lane, not this lane):** `decoded/raw/manifest.json` + `decoded/raw-staged/manifest.json`, both `ok:true`, 137 + 24 entries, 0 skipped. This lane did NOT re-run the decoder. It counted, independently verified every output, FK-checked one clip per move, built the landed set, and re-verified the landed files.

## 1. Counts (verified by this lane, script `/tmp/lane1_count_verify.py`)

| Set | Files on disk | Manifest entries | Manifest unique |
|---|---|---|---|
| `decoded/raw/` | 135 clip JSONs (+ `manifest.json`) | 137 | 135 |
| `decoded/raw-staged/` | 24 clip JSONs (+ `manifest.json`) | 24 | 24 |
| Unique hashes across both dirs | **135** | — | — |
| Registry (`tools/report-rows.json` + `MOD_MOVES_REGISTRY.json`) | 137 rows | 135 unique hashes | 27 moves with clips |

- **Missing hashes: none.** Every registry hash is on disk in `decoded/raw/`; no raw hash is outside the registry.
- **Duplicate hashes: only the 2 known shared ones** — `1145318C3C435AC2` and `5C87C5834969F791`, each used by Powerbomb H-Bomb 1 (motion 55251) and H-Bomb 2 (motion 55252). The two source `.clip` files differ in exactly one byte (the motion-id byte at offset 8; verified with `cmp`) and decode to identical `t`/`q`.
- **Staged is a strict subset of raw** (24/24 hashes present in raw).
- **Registry cross-check:** all 137 `report-rows.json` source paths match `MOD_MOVES_REGISTRY.json` clip paths exactly, both directions (0 missing either way). Registry: 137 clip files, 35 moves total, 27 with clips, 8 defs-only (no clips — not failures).
- **Hash provenance, all 137 explained:** 97 hashes = FNV-1a-64 of the 9-hex-digit filename bracket id; the other 40 are Golden Modders clips whose filename bracket is the decimal rendering of the hash itself (40/40 verified, e.g. bracket `10559500793084656627` = `0x928AE20651443BF3`). The `recov_supine_to_dbl_knees_180d` clip's hash is FNV-1a-64 of its name (verified).

## 2. Verification of every decoded output (this lane, independent script)

Report: `verification-report-lane1.json` (work dir). Checks per clip: `ok`, `finite`, frames / tracks / motion_id / used_bits / fps / duration vs `report-rows.json` §6, bone count == tracks, every bone `t`/`q` length == frames, every `t`/`q` finite, every `q` unit-norm (|q|−1 ≤ 1e-6).

- **Raw (`decoded/raw/`): 135 checked, 133 strict PASS, 2 nominal "fails".** Worst |q|−1 dev **3.331e-16**.
  - The 2 are the shared hashes `1145318C3C435AC2` / `5C87C5834969F791`: the decoded file's `motion_id` is 55252 (H-Bomb 2 — the bank entry decoded last overwrote H-Bomb 1's 55251). All other checks pass for both (frames/tracks/bits/q-norm/finite all exact). This is the expected shared-file behaviour, not a decode failure. A verifier that accepts either motion id for a shared hash passes 135/135 (the parallel lane's `tools/verify_decoded.py` does this and reports 135/135 in `verification-report.json`).
- **Raw-staged (`decoded/raw-staged/`): 24 checked, 24/24 PASS.** Worst |q|−1 dev 3.331e-16.
- **Failed count: 0 real failures.** No clip failed any sample/geometry check.

## 3. FK-check, one clip per move (27 moves)

Drivers: `tools/fk_verify.py` + `tools/skeleton_ref_26.json` (166 joints). PNGs under `fk/` (26 PNGs — H-Bomb 1/2 share one hash; all 27 moves covered). Parallel lane's run: `fk/fk-summary.json`, driver `tools/fk_check_all_moves.py`. This lane re-ran `fk_verify.py` on 3 representative clips (CX '02, Remigiri, Stinger Splash) and reproduced the sibling numbers exactly, and ran its own per-pair diagnosis (`fk/fk-diagnosis-lane1.json`, script `/tmp/lane1_fk_diag.py`).

### 3a. Headline result — read carefully

- **`fk_verify.py` as written: 0/27 pass its printed criterion** (bone-length spread ≤ 0.5 cm). The sole cause in every clip is the `J_Root→J_Hips` pair — the only pair the tool flags (one WARN line per clip, always that pair).
- **That pair is not a rigid bone.** `J_Hips` local translation is animated by design (pelvis bob / crouch / lift / carry), so |rest + offset| legitimately varies. The tool includes the pair only because `J_Hips`' parent is `J_Root`.
- **Every true rigid bone: spread exactly 0.000 cm on all 27 moves — rigid-bone PASS 27/27.** (Spine, limbs, head; per-pair data in `fk/fk-diagnosis-lane1.json`.)
- **Recommendation:** amend the §8 step-4 criterion to exclude `J_Root→J_Hips` (or treat it as the animated translation segment it is). As written, no real 2K26 clip with animated hips can pass.

### 3b. Root path

- 18/27 moves: max single-frame root step ≤ ~10 cm (smooth).
- **9/27 moves have one isolated root step of 58–114 cm** (Kyle Fletcher Scoop Slam 109.27, Rainmaker 2 108.30, Raintrigger 108.30, Remigiri 114.31, Resident Evil 104.29, Rope Walking Coup De Grace 90.60, Snap Snatch Northern Lights Bomb 90.68, Standing Shooting Star Press Kamigoye 58.15, Stinger Splash + Butterfly Suplex 111.99).
- **All 9 are root/hips re-basing authored in the source clip, not decode errors:** at the jump frame the root translation jumps one way and the hips offset jumps the opposite way, and the world-space pose stays continuous — world joint steps at the jump are 1.4–9.9 cm (hips/feet/head/chest), except Standing SSP's foot at 21.1 cm on a fast flip frame. Verified per move by this lane. The decode is faithful (rigid bones 0.000 cm, q-norms exact); the engine must handle root re-basing rather than treating root steps as continuous motion.
- Caveat on heights: absolute world-Y hips/feet heights go negative in the re-based clips (e.g. Stinger Splash feet −142..−11 cm, Rope Walking hips −116..143 cm) because the root Y shift moves the whole world frame. Heights are only meaningful relative to the (re-based) root frame. The sibling lane's report line "hips 0–134 cm" does not match absolute world-Y measurement — see this caveat, not the absolute numbers, when wiring the engine.

### 3c. Per-move FK table (first clip per move)

| Move | Rigid-bone worst spread | Root→Hips spread | Max root step | Hips height range (abs. world-Y) |
|---|---|---|---|---|
| CX '02 | 0.000 | 9.875 | 2.91 | 89.7..120.0 |
| Chaos Theory Backbreaker | 0.000 | 88.016 | 6.26 | 11.2..102.3 |
| Chaotic Dragon Suplex | 0.000 | 13.930 | 7.15 | 91.9..109.6 |
| Coup De Grace 2 | 0.000 | 87.656 | 4.73 | 10.8..99.5 |
| Gourdbuster + Knee Strike 2 | 0.000 | 59.492 | 2.51 | 59.6..122.7 |
| Helluva Kick/Blue Thunder Bomb Combo | 0.000 | 4.719 | 0.28 | 12.1..17.1 |
| Kyle Fletcher Scoop Slam | 0.000 | 96.195 | 109.27 | 13.6..111.4 |
| Naomi's Extended Letter | 0.000 | 89.086 | 6.30 | 16.8..113.8 |
| Overwatch | 0.000 | 90.625 | 3.78 | 12.0..106.7 |
| Powerbomb H-Bomb 1 | 0.000 | 28.648 | 2.95 | 76.1..112.5 |
| Powerbomb H-Bomb 2 | 0.000 | 28.648 | 2.95 | 76.1..112.5 |
| Psychosurgery | 0.000 | 32.594 | 2.79 | 50.7..105.6 |
| Rainmaker | 0.000 | 44.187 | 4.32 | 88.5..134.0 |
| Rainmaker 2 | 0.000 | 101.695 | 108.30 | 71.7..151.5 |
| Rainmaker 3 | 0.000 | 86.961 | 4.63 | 11.8..99.3 |
| Rainmaker 4 | 0.000 | 88.016 | 6.26 | 11.2..102.3 |
| Rainmaker 5 | 0.000 | 24.437 | 5.52 | 88.6..115.0 |
| Raintrigger | 0.000 | 101.695 | 108.30 | 71.7..151.5 |
| Raintrigger 2 | 0.000 | 24.437 | 5.52 | 88.6..115.0 |
| Remigiri | 0.000 | 101.727 | 114.31 | 14.3..179.3 |
| Resident Evil | 0.000 | 87.656 | 104.29 | 11.8..109.7 |
| Rope Walking Coup De Grace | 0.000 | 101.977 | 90.60 | −116.1..143.0 |
| Snap Snatch Northern Lights Bomb | 0.000 | 104.578 | 90.68 | 9.0..170.5 |
| Standing Shooting Star Press Kamigoye | 0.000 | 45.523 | 58.15 | −112.6..−0.0 |
| Stinger Splash + Butterfly Suplex | 0.000 | 110.101 | 111.99 | −52.5..1.3 |
| Threetrigger | 0.000 | 92.914 | 9.66 | 11.8..106.7 |
| Total Karnage | 0.000 | 82.766 | 4.42 | 13.1..104.8 |

(All spreads/steps in cm. Hips heights are absolute world-Y; see the re-basing caveat in §3b.)

## 4. Landing build (§8 step 6)

Builder: `tools/build_mod_landing.py` (rounds `t` 4dp / `q` 6dp, adds `move_name`, `pack`, `source_file`, `source_archive`, `rounded: 't:4dp q:6dp'`; shared hashes get `shared_with_moves` / `shared_with_motion_ids`).

- **Landed: 135 unique files in `decoded/<clip_hash>.json` + `decoded/clips-manifest.json` (137 rows), 146,488,116 bytes total.**
- **Post-landing verification (this lane, `verification-report-lane1-landed.json`): 135/135 PASS.** Every landed file re-checked: metadata fields exact, every `t` ≤ 4dp and every `q` ≤ 6dp, every landed value == `round(raw)` exactly, all finite, **worst |q|−1 after rounding 9.155e-07** (within the 1e-6 tolerance; the 6dp rounding itself contributes up to ~1e-6). Manifest verified: 137 entries, one per registry row (hash+move+motion_id set equality), every entry's `file`/`bytes` matches disk, no unexpected files in `decoded/`.
- **Shared-file caveat (by design, document for consumers):** the two shared landed files (`1145318C3C435AC2.json`, `5C87C5834969F791.json`) carry `move_name` = "Powerbomb H-Bomb 1" (first registry row) but `motion_id` = 55252 (H-Bomb 2 — the bank entry decoded last). Per-row `motion_id` is correct in `decoded/clips-manifest.json`; the file itself cannot carry both ids. Consumers should key off the manifest row, not the file's `motion_id`, for these two files.

## 5. DECODE_REPORT.md §6

A sibling lane updated the §6 `Decode` column while this lane worked, using this lane's verification numbers. **This lane audited that update: all 137 table rows present, all marked OK, frames/tracks/used-bits match the registry exactly, no registry row missing.** No further edit was needed. The sibling also recorded the FK diagnosis (§2 item 8) and the decode-run outcome (§1) consistently with this lane's findings.

## 6. Files produced / touched by this lane

- `~/workspace/bannon-modded-move-packs/verification-report-lane1.json` — counts + per-clip raw/raw-staged verification (135 + 24 clips).
- `~/workspace/bannon-modded-move-packs/verification-report-lane1-landed.json` — post-landing verification (135/135 PASS).
- `~/workspace/bannon-modded-move-packs/fk/fk-diagnosis-lane1.json` — per-pair FK diagnosis, 27 moves.
- `~/workspace/bannon-modded-move-packs/decoded/*.json` (135 files) + `decoded/clips-manifest.json` — landed set (built by this lane via `tools/build_mod_landing.py`).
- `~/workspace/bannon-all-clips-100/mod-verify-land.md` — this record.
- Scripts (ephemeral, `/tmp/`): `lane1_count_verify.py`, `lane1_fk_diag.py`, `lane1_verify_landed.py`.
- Not touched by this lane: the decoder was not re-run; `DECODE_REPORT.md` §6 was updated by a sibling lane (audited above); `fk/*.png` + `fk/fk-summary.json` were produced by the sibling lane's run (spot-reproduced by this lane).

## 7. Summary for the parent

- **Verified: 135 unique clips raw (133 strict PASS + 2 shared-hash motion-id notes, 0 real failures), 24/24 staged PASS. Worst |q|−1 dev 3.331e-16 raw.**
- **Failed: 0.**
- **Landed: 135 files + 137-row manifest, 146.5 MB; post-landing re-verification 135/135 PASS, worst |q|−1 after rounding 9.155e-07.**
- **Missing hashes: none. Duplicate hashes: only the 2 known Powerbomb H-Bomb 1/2 shared files.**
- **FK: `fk_verify.py` literal criterion 0/27 (sole cause: animated `J_Root→J_Hips` segment); true rigid bones 0.000 cm spread, 27/27 PASS; 9 moves have single-frame root steps of 58–114 cm that are source-authored root/hips re-basing with continuous world pose — not decode errors. PNGs saved under `fk/` (26 files, 27 moves).**
- **Open items for the parent/owner:** (a) amend the FK criterion to exclude `J_Root→J_Hips`; (b) the engine must handle root re-basing (root Y jumps, absolute heights not meaningful in those clips); (c) consumers of the 2 shared landed files must use the manifest row's `motion_id`, not the file's.
