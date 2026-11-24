# Bannon decrypt-all — LOCAL DECODES lane

- Date: 2026-11-23, run started ~08:20 EST (13:20 UTC).
- Scope: only decodes doable in this sandbox. No VM, no Windows, no Aurora, no repo writes, no pushes, no merges.
- Decoder: K26Decode binary sha256 `08ed1272c8b2b4e243b567be0ad5e4347f9f537be37969fc8a012b1eb947dda2` (verified by both decode scripts before running).
- Logs: `decode_banks_resume_2026-11-23.log`, `decode_indiv2_resume_2026-11-23.log`, `convert_portpacks_2026-11-23.log` (this dir).

## 0. Before-state — counted, not quoted

| Batch | Before (counted this run) |
|---|---|
| MotionArea banks | 78 banks, all `--clipbankcheck` ok, **25,454 entries** (`motionarea-mega/bank-checks.json`). 49 banks done, **4,411 entries processed → 4,305 decoded files → 3,360 new clips landed** (`motionarea-mega/decoded/`, file count == 3,360), 896 cross-bank dups skipped, 49 "failed" — all 49 are the spurious per-bank `manifest.json` artifact (hash `manifest`, reason `ok/finite`), zero real clip failures. Worst \|q\|−1 3.33e-16 (prior record). Remaining: **29 banks / 21,043 entries / 552,798,360 B input**. |
| Loose .clip files (Individual Install) | **1,232 files / 227 moves** counted by walk (841 GOO'S + 391 PORTS). Prior run left **79 moves in progress.json: 78 done + 1 started** ("Double GTS 2 - 64127", 18 files), 406/424 files in those moves, 380 landed new, 25 dup, 0 failed. Real pending at resume: **148 moves / 808 files** (+ the 18 interrupted files, re-run). The "974 pending" claim is wrong — 974 is the MotionArea stock-clips manifest row count, already decoded. |
| Fill-gaps raw clips | 24 `.clip` files in `bannon-fill-gaps/clips/` (4 moves), headers all parse. The 23 `.json` files beside them are AnimIT editor state (`states/groups/editor format/version`), NOT decoded clips. |
| Port packs | 30 banks, **1,221 entries, all checks ok** (`portpack-checks/*.json`, `portpack-banks-manifest.json`: 749,840 samples, all exact-bit). **1,207 clip JSONs** decoded (2.0 GB) + 30 `manifest.json` files. |
| Name join / AnimIT move DB | `move-clip-linkage.json` **EXISTS** in workspace (two identical copies, 3,500,441 B each: `_live-proof-scratch/move-clip-linkage.json`, `bannon-audit-live/probes/move-clip-linkage.json`). 8,167 move_ids; 6,792 with real names (83%), 1,375 all-TBD; 4,829 clip records; statuses: 7,224 file-known, 932 verified, 8 cae-only, 3 unlinked; 8,164 have a clip_file. **VERIFIED against the repo this lane (2026-11-23, GitHub connector):** `assets/moves/2k26/linkage-index.json` EXISTS on main (blob SHA `7e957dafa2d23141e66b640a11a936f73e23e8d6`), counts identical (14,999 CAM records, 8,167 move IDs, 932 verified, 7,224 file-known, 8 cae-only, 3 unlinked). The "root blocker" file was never missing — the linkage index is on main. The remaining gap is only the 1,375 TBD names (17%), which have no already-done source (pull lane §5(e)). `animit-coverage.json` does NOT exist on main (connector read fails) — it is a workspace-side name only; the repo's coverage record is `linkage-index.json`. |
| VPW2 IK retarget build | **DONE by a sibling lane, 2026-11-23 13:43–13:46 UTC — this lane's "owed, not started" label was WRONG.** `bannon-clips-all/vpw2-retarget/vpw2_ik_retarget.py` v1.0.0 + `retarget-manifest.json`: **23 clips retargeted, 0 refused**, 3 paired moves verified (Superplex 2C25/2C26, Powerbomb Pin 245A/245B, Cross Armbar 2CA0/2CA1), outputs in `bannon-clips-all/vpw2-retarget/retargeted/` (23 files). The BUILD (tool + proven chain) exists and works. Exact remaining scope: the full 6,291-clip run is not done — but it is NOT gated on a re-conversion: the batch on disk is already v3.2 (`bannon-vpw2-batch/vpw2-manifest.json`: converter v3.2, 6,291 clips, 6,291 passed, 0 failed; 40/40 sampled clips carry `_aki.converter` v3.2 — the v31 manifest is the superseded older record). The remaining step is only to run the retargeter over all 6,291 clips. |
| Sdb crack | **DECODED — this lane's "blocked, separate lane" label was WRONG.** Verified by this lane via the GitHub connector (2026-11-23): `assets/data/wwe2k26-sdb/_manifest.json` EXISTS on main (blob SHA `10b3a66bd1c3c19aa0e44e18be3bcd289995e525`, exactly the SHA in the tier0-sdb record). Decoded 2026-11-21, PR #227 (merged), decoder AuroraForge NT100 2.2.25 `sdb-container-2k26.js` + `sdb-2k26.js`, source WWE 2K26 v1.06 `bakedfile03.cak` `Sdb/`. 12 `.strings.json` files + manifest, 714,104 strings, on main; brick `BANNON_SDB2K26` appended and live-served (per `~/workspace/bannon-missing-tier0-sdb.md`, verified live 2026-11-22). Raw `.sdb` files: **0 in this workspace** (counted) — they live only on the Oracle VM at `/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/`. No re-decode is needed or wanted. Exact remaining Sdb-adjacent gap: numbered move names ("Spear 16", "F-5 1") are NOT in the SDB (verified absent from live ENG) — they are composed at runtime or live in another table; movesets lane owns that join. |

## 1. Sibling-activity check (before starting anything)

- No `decode_banks.py`, `decode_indiv2.py`, `decode_ma_all.py`, or K26Decode process was running at 13:20 UTC.
- No lock files found in the workspace (maxdepth 4); no mtime changes in the loose-clip dirs in the 60 min before launch.
- One unrelated sibling process running: `python3 rig/assemble_fixed2.py` (Cape Jones 2D rig, cwd `_cape-jones-parking-lot-2d`) — does not touch clip dirs.
- Conclusion: no competing decode run; both resumes launched.

## 2. MotionArea banks — resume (DONE, 78/78, ~14:22 UTC)

- Command: `cd ~/workspace && python3 bannon-2k26-extract-batch/decode_banks.py` (nohup, pid 22880, log in this dir; relaunched 14:10 UTC as pid 2211 after the SIGTERM kill — see below).
- Resumes from `motionarea-mega/decode-manifest.json` (skips 49 finished banks by sha, skips all 4,369 already-landed clip hashes).
- Leftover staging `_staging/6ea16a4ed0dc/` (bank in flight, MotionArea_42000_42100) cleared per bank by the script.
- Disk at launch: 93 GB free; decoded dir 4.4 GB for 3,360 clips (~1.3 MB/clip). At finish: 73 GB free, decoded dir 19 GB.
- Log ends: `DONE banks=78 landed_new=15179 dups=9087 failed=49 bytes_used=301489248`.

### Per-bank results (this run — all 29 banks; cumulative 78/78)

Source: `motionarea-mega/decode-manifest.json` (authoritative; every row below is copied from it, not from log tails). Duplicate bank names are distinct copies — disambiguated by bytes.

| Bank | Bytes | Entries | Decoded | New | Dups | Fail | Worst \|q\|−1 | rc |
|---|---|---|---|---|---|---|---|---|
| MotionArea_42000_42100.clips | 7,234,632 | 385 | 385 | 376 | 9 | 0 | 3.33e-16 | 0 |
| MotionArea_60050_60100.clips | 7,383,832 | 226 | 195 | 195 | 0 | 0 | 3.33e-16 | 0 |
| MotionArea_12500_13000.clips | 7,659,488 | 318 | 318 | 318 | 0 | 0 | 3.33e-16 | 0 |
| MotionArea_39900_40000.clips | 7,822,848 | 369 | 369 | 359 | 10 | 0 | 3.33e-16 | 0 |
| MotionArea_42550_42850.clips | 8,700,136 | 431 | 431 | 420 | 11 | 0 | 3.33e-16 | 0 |
| MotionArea_51500_52000.clips | 8,790,272 | 331 | 319 | 317 | 2 | 0 | 3.33e-16 | 0 |
| MotionArea_45100_45190.clips | 9,073,288 | 538 | 538 | 495 | 43 | 0 | 3.33e-16 | 0 |
| MotionArea_45100_45190.clips | 9,158,776 | 542 | 542 | 4 | 538 | 0 | 3.33e-16 | 0 |
| MotionArea_42550_42850.clips | 9,170,472 | 435 | 433 | 2 | 431 | 0 | 3.33e-16 | 0 |
| MotionArea_33901_34000.clips | 10,904,976 | 673 | 673 | 668 | 5 | 0 | 3.33e-16 | 0 |
| MotionArea_61000_62000.clips | 11,094,320 | 302 | 286 | 280 | 6 | 0 | 3.33e-16 | 0 |
| MotionArea_26000_26500.clips | 14,001,464 | 461 | 459 | 10 | 449 | 0 | 3.33e-16 | 0 |
| MotionArea_15037_15340.clips | 14,398,520 | 1,562 | 1,562 | 1,562 | 0 | 0 | 3.33e-16 | 0 |
| MotionArea_15037_15340.clips | 16,200,928 | 1,622 | 1,616 | 40 | 1,576 | 0 | 3.33e-16 | 0 |
| MotionArea_54600_55000.clips | 17,307,256 | 673 | 673 | 635 | 38 | 0 | 3.33e-16 | 0 |
| MotionArea_54600_55000.clips | 17,551,480 | 681 | 681 | 8 | 673 | 0 | 3.33e-16 | 0 |
| MotionArea_51000_51300.clips | 18,005,856 | 822 | 822 | 788 | 34 | 0 | 3.33e-16 | 0 |
| MotionArea_51000_51300.clips | 18,077,768 | 824 | 824 | 2 | 822 | 0 | 3.33e-16 | 0 |
| MotionArea_61000_62000.clips | 18,874,424 | 559 | 543 | 255 | 288 | 0 | 3.33e-16 | 0 |
| MotionArea_59800_60000.clips | 19,898,376 | 546 | 546 | 533 | 13 | 0 | 3.33e-16 | 0 |
| MotionArea_62300_63101.clips | 21,730,648 | 833 | 276 | 16 | 260 | 0 | 3.33e-16 | 0 |
| MotionArea_62300_63101.clips | 21,942,592 | 843 | 806 | 25 | 781 | 0 | 3.33e-16 | 0 |
| MotionArea_26000_26500.clips | 23,030,232 | 729 | 719 | 0 | 719 | 0 | 0.00e+00 | 0 |
| MotionArea_20000_20300.clips | 28,230,528 | 463 | 403 | 56 | 347 | 0 | 3.33e-16 | 0 |
| MotionArea_63101_64199.clips | 31,082,568 | 854 | 838 | 804 | 34 | 0 | 3.33e-16 | 0 |
| MotionArea_50000_50369.clips | 32,563,400 | 1,289 | 1,289 | 1,248 | 41 | 0 | 3.33e-16 | 0 |
| MotionArea_63101_64199.clips | 39,319,984 | 989 | 937 | 99 | 838 | 0 | 3.33e-16 | 0 |
| MotionArea_64199_65535.clips | 49,676,432 | 529 | 313 | 221 | 92 | 0 | 3.33e-16 | 0 |
| MotionArea_50375_50990.clips | 53,912,864 | 2,214 | 2,214 | 2,083 | 131 | 0 | 3.33e-16 | 0 |
| **This run (29 banks)** | — | **21,043** | **20,010** | **11,819** | **8,191** | **0** | — | — |
| **Cumulative (78 banks)** | — | **25,454** | **24,315** | **15,179** | **9,087** | **49, all the pre-existing spurious `manifest` artifact** | — | — |

- Decoded < entries on some banks is intra-bank duplication (e.g. 60050: 226 entries → 195 files; 62300: 833 entries → 276 files, 297 of them intra-bank dup entries). Not a decode failure — `fail=0` on every bank this run. (One manifest bookkeeping quirk, not a decode issue: the last bank's `intra_bank_dup_entries` reads −131 because the script's formula subtracts cross-bank dups as if they were extra entries; the row's own decoded/new/dup numbers reconcile exactly, 2,214 = 2,083 + 131.)
- WorstQ 0.00e+00 on MotionArea_26000_26500 (23,030,232 B) is not a missing verification — that bank decoded 719 files, all 719 already landed (0 new), so no file passed through the verify step; its clips were verified when first landed (raw-26000 set, `verify_motionarea_fast.py`).
- **Interruption 14:10 UTC:** the first resume was killed with no traceback, no error, no DONE line (log just stops after bank 69) — same SIGTERM pattern as the prior lane's run, and the same event killed this lane's 40-min status waiter. No data lost: the manifest is checkpointed per bank. **Relaunched 14:10 UTC** (pid 2211, log appended): already-landed hashes 12,399, banks done 69 → 70 within ~2 min. The run then completed banks 70–78 and printed `DONE banks=78 …` at ~14:22 UTC. Newest file mtime in `motionarea-mega/decoded/` is 14:22:30 UTC — the run finished then, not at 14:42 (the 14:42 waiter only reported it).
- **Disk count vs manifest count (resolved — see verification paragraph below):** `motionarea-mega/decoded/` holds **15,942** unique hash-named JSON files; the manifest credits **15,179** landed_new. Gap = **763 files**. The manifest's per-bank rows reconcile exactly (decoded = new + dup + fail on every row; sums: decoded 24,315 = 9,087 dup + 49 fail + 15,179 new), the manifest has 78 unique bank rows, and the gap was already present at 14:10 (11,390 files on disk vs 10,627 credited — run 1 landed 8,030 files but credited 7,267). Ruled out: a concurrent decode run (ps checks at 13:20/13:35/14:10/14:12 showed only this lane's processes), another writer script (every script referencing `motionarea-mega` writes only its own report/index dir — `bannon-stock-moves-lane1/*.py`, `build-proof.py`, `regenerate-join.py` — and no stock-lane files were written in the window), the 14:10 kill orphaning files (bank 70 in flight yields only 276 files, < 763), and foreign copies (mega ∩ raw-26000/raw-40900/mod-decoded = 0; all files hash-named, no non-clip files). Impact is bounded the safe way: the disk holds 763 MORE clips than credited, not fewer — nothing is missing. The post-hoc verifier settled it: all 15,942 files are valid clips (see verification paragraph below).
- Verification: decode-time per-clip verification inside `decode_banks.py` (ok/finite, hash == filename, frames/tracks vs manifest, bone count == tracks, t/q length == frames, all finite, every q unit-norm ≤1e-6). Every bank this run: fail=0, worstQ 3.33e-16. Post-hoc independent re-verification, **DONE**: `verify_mega.py` (this dir, numpy, same bars, no manifest join — the mega set has no per-hash manifest) over all 15,942 files in `motionarea-mega/decoded/` — **15,942 checked, 15,942 passed, 0 failed**, worst |q|−1 **4.44e-16** (clip 9A5FBA27899F70E0), total frames 4,897,491 = **1,360.41 min @60fps**. Report: `mega-verify-report.json` in this dir. The 763-file note above is therefore settled: **all 15,942 files on disk are valid clips** — the manifest's `landed_new` counter is simply 763 low; the disk is the truth, nothing is missing, no re-decode needed. `verify_motionarea_fast.py` (covers `motionarea/raw-26000` + `raw-40900`, the 960 stock clips) also **DONE**: **960 checked, 960 passed, 0 failed**, worst |q|−1 3.331e-16, total frames 382,477 = 106.24 min @60fps, 12 dup hashes. Report: `motionarea/verification-report-motionarea.json`.

## 3. Loose .clip files — resume (DONE, ~14:10 UTC)

- Command: `cd ~/workspace/bannon-decode-next-batch-scratch && python3 decode_indiv2.py` (nohup, pid 23819, log in this dir).
- Resumable: skips 78 done moves, re-runs the 1 started move, then the remaining 148 moves.
- Fill-gaps dedupe: all 24 `.clip` hashes already exist in the landed-hash universe (5,026 hashes across modded-move-packs/decoded, indiv2/landed, motionarea-mega/decoded, motionarea/raw-*, motionarea/decoded). Frames/tracks header match vs landed copy: **24/24 match**. Fill-gaps needs **0 new decodes** — verified this run, not assumed.

### Final results

- Log ends: `DONE indiv2: moves 227 passed 1232 failed 0 unique landed 1175`.
- Moves: **227/227 done, 0 not-done, 0 failed** (`indiv2/progress.json`: all statuses `done`, no move with `failed` > 0).
- Clips: **1,232 files passed, 0 failed; 1,175 unique files on disk** in `indiv2/landed/` (== `progress.json` `landed` dict keys, 1,175). Per-move `landed_new` sums to 1,169 and dups to 62 — the 6-file gap vs 1,175 is the interrupted "Double GTS 2 - 64127" move: 6 of its files were already in the landed dict from the partial pre-interruption run, so on redo they counted as dups, not new. No files missing, no double-counting of content.
- Re-done interrupted move "Double GTS 2 - 64127": 18 pass, 0 fail, 18 new.
- Sample of moves finished this run: Double Underhook Brainbuster 2 (FF), Double Underhook DDT 2 (2K19), Double V-Trigger, Electric Chair Driver 4 (FF), Emerald Flowsion Kai (KOC 2), Even Flow DDT (Front/Ground), GTS - Penalty Kick, GTS 5 - 64083, Future Shock 2 (2K19), Unified Field Theory, Unique Reversal series (AA, Black Heart, Facebuster, Flip Rana), springboard black arrow (28 pass, 27 new), springboard mexican destroyer, obLIVion 2 (Dynamic Sell), mid ropes shades of grey.
- Full per-move table is in `indiv2/progress.json` (227 moves, each with files/passed/failed/landed_new/landed_dup/worst_q_norm_dev) — not copied here line by line to avoid transcription drift.

## 4. Port packs → playable Bannon clips (DONE, ~09:00 EST)

- Converter: `convert_portpacks.js` (this dir), Node v24.22.1, requires the canonical anim-live fix `bannon-animations-live/_frag_BANNON_TOBANNONCLIP_FIX.js` (sha256 `9bb3bc31…`; the copy in `bannon-all-clips-100/BANNON_TOBANNONCLIP_FIX.js` differs ONLY in the export footer, function body identical). Log: `convert_portpacks_2026-11-23.log` (ends `DONE converted=996 refused=211`).
- Inputs: skeleton `bannon-models-fighting/skeleton_ref_26.json`; hash→joint map built the test's proven way (FNV-1a-64 of joint names).
- Independent re-verification per converted clip at write time (same bars as the fix's own node test): keys == frames, 18 Bannon joints in every key, all values finite, rootMotion length == frames, maxBoneDevM ≤ 0.002 m, matY finite. Refusals recorded with reasons, never faked.
- Output: `portpack-bannon-clips/<bank>/<hash>.json` (996 files, 544 MB) + `portpack-convert-manifest.json`.
- Post-run independent check (this lane): random sample of 12 converted outputs re-read and re-verified from disk — **12/12 pass** (keys == frames, 18 joints/key, all finite, maxBoneDevM 3.9e-16–6.4e-16).
- Cross-check vs sibling lane (`bannon-clips-all/portpack-converted`, `convert_portpacks_laneC.js`): **identical file set and identical byte sizes, 996/996** — two independent runs of the same fix agree exactly.
- Note: port packs include the two golden-modders MotionArea banks (26000/40900), which duplicate the MotionArea raw decodes — converted as part of the pack set, overlap noted.

### Per-bank results (final — 1,207 files: 996 converted, 211 refused, 0 other failures)

| Bank | Files | Converted | Refused | Refusal reason |
|---|---|---|---|---|
| EliasPorts__1031964 | 12 | 1 | 11 | no-mappable-joints |
| EliasPorts__1031965 | 12 | 1 | 11 | no-mappable-joints |
| EliasPorts__1131964 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1131965 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1231964 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1231965 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1331964 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1331965 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1431964 | 7 | 1 | 6 | no-mappable-joints |
| EliasPorts__1431965 | 9 | 1 | 8 | no-mappable-joints |
| EnzoAndCassPorts__1030962 | 9 | 2 | 7 | no-mappable-joints |
| EnzoAndCassPorts__1030963 | 8 | 1 | 7 | no-mappable-joints |
| EnzoAndCassPorts__1031962 | 10 | 2 | 8 | no-mappable-joints |
| EnzoAndCassPorts__1031963 | 6 | 1 | 5 | no-mappable-joints |
| EnzoAndCassPorts__1131962 | 10 | 2 | 8 | no-mappable-joints |
| EnzoAndCassPorts__1131963 | 6 | 1 | 5 | no-mappable-joints |
| EnzoAndCassPorts__1231962 | 10 | 2 | 8 | no-mappable-joints |
| EnzoAndCassPorts__1231963 | 6 | 1 | 5 | no-mappable-joints |
| EnzoAndCassPorts__1331962 | 16 | 2 | 14 | no-mappable-joints |
| EnzoAndCassPorts__1331963 | 12 | 1 | 11 | no-mappable-joints |
| EnzoAndCassPorts__1431962 | 13 | 2 | 11 | no-mappable-joints |
| EnzoAndCassPorts__1431963 | 6 | 1 | 5 | no-mappable-joints |
| FinnBalorEntrancePort__1031961 | 6 | 1 | 5 | no-mappable-joints |
| FinnBalorEntrancePort__1131961 | 6 | 1 | 5 | no-mappable-joints |
| FinnBalorEntrancePort__1231961 | 6 | 1 | 5 | no-mappable-joints |
| FinnBalorEntrancePort__1331961 | 12 | 1 | 11 | no-mappable-joints |
| FinnBalorEntrancePort__1431961 | 7 | 1 | 6 | no-mappable-joints |
| golden-modders-move-weapon-pack__MotionArea_26000_26500 | 755 | 755 | 0 | — |
| golden-modders-move-weapon-pack__MotionArea_40900_41000 | 205 | 205 | 0 | — |
| too-cool-victory__1001732 | 16 | 3 | 13 | no-mappable-joints |

- All 211 refusals are exactly `fix-refused: no-mappable-joints` (entrance-port camera/show tracks, motion 65535, 7 tracks, no body joints — verified on one refused clip: none of its 7 bone hashes resolves to any joint name). The fix failing closed on non-body tracks is correct behavior, not lost motion.
- Spot-check of a converted clip (EliasPorts__1031964/FB9EEF9736797E63): 418 frames, 73 tracks, 18 joints mapped, maxBoneDevM 4.97e-16, 0 non-finite, matY 0. Clean.

## 5. What each finished batch unlocks in the game (FINAL)

Honest scope: decodes are workspace-prepared, NOT live. Nothing here is merged, appended, or playable on the live build until it rides the merge route + append + phone check. What the finished portions unlock *once wired*:

- MotionArea banks (78/78 done): **15,942 unique decoded 2K26 motion clips on disk** (manifest credits 15,179 landed_new; see the 763-file note in §2 — disk holds more than credited, none missing), 19 GB, from 25,454 entries / 24,315 decoded files. The raw material for strikes, grapples, slams, locomotion. The name join exists on main (`assets/moves/2k26/linkage-index.json`, §0) to turn motion_ids into *moves* — 932 moves already verified against extracted clips, 7,224 file-known. Then the anim-live wire + merge + append.
- Loose clips (227/227 moves done): **1,175 unique named-move clips** (GTS variants, Future Shock, Emerald Flowsion, springboard black arrow, etc.) — these carry real move names, so they are the closest to choosable moveset entries once wired.
- Port packs (**996 playable Bannon clips** converted, 211 correctly refused as non-body): the converted clips are in Bannon clip shape (18 joints, rootMotion, matY) — playable by the engine's clip player as soon as they are landed + wired. The refused 211 are entrance camera/show tracks, not fighter motion; refusing them is correct.
- Fill-gaps (24/24 already decoded): nothing new — those 4 moves (Coup de Grâce 2, Rope-Walk CDG, Standing Shooting Star Kamigoye, Stinger Splash / Butterfly Suplex) were already in hand under different hashes.
- Already in the repo on main, confirmed this lane (not decoded here, but part of what is now playable once wired): **99 clips in `assets/moves/2k26/clips-animit/`** (71 MB, PR #231: 169 decoded, 97 landed — the count on main today is 99 files), and the spinebuster family (`assets/moves/ik/2k/fireman_s_spinebuster.json`, `deadlift_spinebuster.json` — take STND_F_GRAP_KNEELING_SPINEBUSTER_180111_T01, 290 frames — `rebound_spinebuster.json`, `package_spinebuster.json`; 196 code hits for "spinebuster" in the repo). The spinebuster was decoded and sitting there.

## 6. What is NOT done — exact file + location + unlock step for each (owner callout 09:43 EST: no vague labels)

No item below is labeled "missing" or "blocked" without the concrete blocker. Every "already done" correction from the re-verification is in §10.

| Item | Exact state | Exact file + location | Exact unlock step |
|---|---|---|---|
| Merge/append/deploy of everything decoded here | Decodes sit in the workspace only; live build is stale (5,614,597 B, 2026-11-22 16:49 GMT) | Live build: `http://132.145.194.139/bannon/BANNON_v150.html`. Merge: PR #424 (open, dirty, 25 conflicting files, merge button disabled). Anim-live kit: `BANNON_v150.animlive.html` on branch `muse/web-upgrade`, commit 73c7a8a | Merge route (PR #424 lane owns it): self-hosted runner `oracle-bannon` on the VM merges main in, rebuilds the engine, runs tests + integrity, pushes; owner clicks Merge once; deploy-vm auto-deploys on push to main. Then append + phone check. This lane cannot do it from the sandbox (no git auth here). |
| Tier 0 wiring | Decoded and on main; NOT wired, NOT live | Brick `tools/bricks-2k26/BANNON_2K26_TIER0.html` (main, SHA `b3912ad9…`); JSONs `assets/creation/wwe2k26-tier0-*.json`, `assets/modes/wwe2k26-universe-data.json`, `assets/modes/wwe2k26-mygm-stars.json`, `assets/matchtypes/wwe2k26-match-creator-tables.json` (all on main) | Add `BANNON_2K26_TIER0.html` to the append list in `tools/bricks-2k26/append_bricks.py` (it is in none of the three append scripts today), run the three append scripts, deploy, run `node tools/harness/phone_play.cjs --url http://132.145.194.139/bannon/BANNON_v150.html`, verify `BANNON_2K26_TIER0` present in served HTML. Needs the merge route + VM, not a decode. |
| VPW2 full retarget run (6,291 clips) | Build exists and is proven (23/23, 0 refused); the full run is not done. Inputs are ready: the batch on disk is v3.2 (`bannon-vpw2-batch/vpw2-manifest.json`: 6,291 clips, 6,291 passed, 0 failed; 40/40 sampled clips carry `_aki.converter` v3.2) | Tool: `bannon-clips-all/vpw2-retarget/vpw2_ik_retarget.py` v1.0.0 (workspace). Inputs: `bannon-vpw2-batch/clips/` — 6,292 JSON files (6,291 clips + 1 manifest) | Run `vpw2_ik_retarget.py` over all 6,291 clips in `bannon-vpw2-batch/clips/`. No re-conversion needed (the v3.1 manifest `vpw2-manifest-v31.json` is superseded). Pure workspace work — no VM needed. |
| Name join — 1,375 TBD move names | Join exists (83% named); 1,375/8,167 moves are all-TBD | Workspace copy: `~/workspace/_live-proof-scratch/move-clip-linkage.json` (3,500,441 B). Repo index: `assets/moves/2k26/linkage-index.json` on main | The names live in the SDB strings (714,104, on main) or in CAMMoveData/MotionParameter tables — the join is a name-resolution task (movesets lane owns it), not a decode. No already-done source exists for the TBD names (pull lane §5(e)). |
| Numbered move names ("Spear 16", "F-5 1", "GTS 4") | NOT in the SDB (verified absent from live ENG strings) | SDB on main: `assets/data/wwe2k26-sdb/ENG.strings.json` (8,548,195 B, 112,310 keys) | Composed at runtime or found in another table (CAMMoveData / MotionParameter). Movesets lane owns the join. |
| Obi entrance packs (Kane 2K15, Goldberg HCTP, Batista 2008, Brock Lesnar) | Raw `.clips` + `.adefs` pairs already extracted in hand; NOT decoded | `~/workspace/bannon-2k26-pulled/anim-packs/` (~30 `.clips` + `.adefs` pairs inside zips) | Decode from scratch with K26Decode when started (no decoded JSONs exist for them). Workspace work — no VM needed. |
| 763-file manifest undercount (§2) | **RESOLVED — all 15,942 files verified valid.** `verify_mega.py`: 15,942 checked, 15,942 passed, 0 failed, worst \|q\|−1 4.44e-16 | Manifest: `bannon-2k26-extract-batch/motionarea-mega/decode-manifest.json`. Dir: `bannon-2k26-extract-batch/motionarea-mega/decoded/` | No action needed beyond a one-line correction note: the manifest's `landed_new` counter is 763 low; the disk count (15,942 valid clips) is the truth. No re-decode. |
| TerraBox / TorBox contents | NOT checked from this sandbox | TerraBox: signed in as `fmmg.mars@gmail.com`, Premium+ (valid to 2026-12-18). TorBox: account exists (owner record). No CLI, mount, or API config for either exists in the workspace (searched) | A browser-capable agent must open TerraBox/TorBox and list what decoded/extracted files sit there. This lane cannot do that as a subagent (no live browser). Until that check runs, TerraBox/TorBox are an unchecked source, not a known gap. |

## 7. Failures (this run — FINAL)

- **Banks: 0 real clip failures in 29 banks / 20,010 decoded files.** The 49 in the cumulative manifest are the pre-existing spurious `manifest.json` artifact (hash `manifest`, reason `ok/finite`), zero real clip failures. Worst |q|−1 3.33e-16 on every bank with new files.
- **Loose clips: 0 failed in 227 moves / 1,232 files.**
- **Port packs: 0 crashes/exceptions; 211 refusals are all deliberate fail-closed `no-mappable-joints` on non-body tracks** (entrance camera/show tracks, motion 65535, 7 tracks).
- **Post-hoc mega verification: DONE — 15,942/15,942 passed, 0 failed** (worst |q|−1 4.44e-16, 4,897,491 frames = 1,360.41 min @60fps). This settles the 763-file note: all files on disk are valid clips; the manifest counter is 763 low, the disk is the truth.
- **Post-hoc stock verification: DONE — 960/960 passed, 0 failed** (worst |q|−1 3.331e-16, 382,477 frames = 106.24 min @60fps).
- Process notes: (1) one of my own foreground execs (fill-gaps full-scan + converter launch) was SIGTERMed by me after it stalled loading ~5 GB of JSONs under CPU contention; the converter was then launched directly and the fill-gaps check redone cheaply (24/24 match). No data lost. (2) The bank run was SIGTERMed once at 14:10 UTC with no traceback (same pattern as the prior lane) and relaunched; nothing lost, manifest checkpoints per bank. (3) `motionarea/decoded/` vs `motionarea/raw-*` 960-vs-959 "discrepancy" from the interim draft is **RESOLVED — not a discrepancy**: both dirs hold 959 real clip files; the 1-file-each-way difference was the two manifest files themselves (`motionarea/raw-*/manifest.json` stem `manifest` vs `motionarea/decoded/clips-manifest.json` stem `clips-manifest`, which says decoded_files 959). All consistent.

## 8. Run state — FINAL (all done, all verified)

| Run | State | Checkpoint |
|---|---|---|
| MotionArea banks | **DONE 78/78** (`DONE banks=78 landed_new=15179 dups=9087 failed=49`, ~14:22 UTC) | `motionarea-mega/decode-manifest.json` |
| Loose clips | **DONE** (227/227 moves, 1,232 files, 0 failed) | `indiv2/progress.json` |
| Port-pack convert | **DONE** (996 converted, 211 refused, 0 failures) | `portpack-convert-manifest.json` (30/30 banks, 1,207/1,207 files) |
| Mega post-hoc verifier | **DONE** (pid 18411, 14:48–15:56 UTC; **15,942/15,942 passed, 0 failed**, worst |q|−1 4.44e-16) | `verify_mega.py` + `verify_mega_2026-11-23.log` + `mega-verify-report.json` in this dir |
| verify_motionarea_fast.py (raw-26000/raw-40900, 960 stock clips) | **DONE** (**960/960 passed, 0 failed**, worst |q|−1 3.331e-16) | `motionarea/verification-report-motionarea.json` |
| Sibling converter (not mine) | DONE (996/996 identical to this lane) | `bannon-clips-all/portpack-convert-manifest.json` |

Nothing left to run in this lane. Every batch is done, verified, and checkpointed. Note: this lane survived TWO SIGTERM kills of background work (the prior lane's run, then this run at 14:10 plus its status waiter) — if a future run dies with no traceback, relaunch the same command; nothing is lost.

## 9. Route per item — owner redirect 2026-11-23 09:21 EST (14:21 UTC)

Rule applied: already-done first, free only, no paywalls, no piracy, no buying; decode from scratch only when no already-done source exists; started items finish, never stopped mid-run.

**Timing that decides the routes:** this lane's runs started 13:20 UTC, a full hour before the redirect arrived at 14:21 UTC. At redirect time the bank run was on its last bank (77/78 done), loose clips and port packs were already DONE. So every batch in this lane is a *started* item under the redirect's own rule — finished, not stopped. The already-done check below was still performed in full, for the record and for every future item.

### The already-done check (performed 14:22–14:24 UTC, after the redirect)

| Source checked | What was looked for | Result |
|---|---|---|
| `~/workspace/bannon-2k26-pulled/` (community pull lane's haul, 1.2 GB) + its `MANIFEST.md` | Already-decoded 2K26 clip JSONs / MotionArea JSONs | **None.** 0 `.clip`/`.clips` files extracted in the dir; 63 `.json` files are AuroraForge source fixtures/configs, not decoded clips. Anim packs are raw `.clips` + `.adefs` pairs inside zips (entrance work, still need decoding). UI mods are `.dds` art only. Pull lane's own verdict (§5/§6): no public ready-made fully-decrypted 2K26 dump exists anywhere; no community-decrypted Sdb; no AnimIT move DB as a file; PWM (447 uploads, keyword searches), GitHub (only AuroraForge releases), Nexus (tiny), SmackTalks (2K19-era only) all checked. |
| `~/workspace/bannon-mods/mega-batch-2026-11-22/` ("the mega batch") | Already-decoded clip JSONs | **None.** 0 `.json` files. Raw mod archives only (`.rar`/`.zip` holding raw `.clips` banks, CleanSuds.cak, `.mcd`/`.dds`). The MotionArea banks decoded in this lane came from these raw banks — the decode step itself had no already-done source. |
| Web search: "WWE 2K26 decoded MotionArea clips JSON download AnimIT" | Any public source of already-decoded MotionArea JSONs | **None.** Results are game stores, Facebook/Instagram reels, an unrelated Pastebin animation list. No download of decoded clips. |
| Web search: "github WWE 2K26 clips decoded AnimIT K26Decode clip JSON" | Any GitHub repo with decoded 2K26 clips | **None.** Generic reversing lists, unrelated tools/docs. No repo with extracted 2K26 game data. |
| Workspace-wide decoded sets (modded-move-packs/decoded, indiv2/landed, motionarea-mega/decoded, motionarea/raw-*, motionarea/decoded) | Overlap with remaining banks' clips | Already deduped against by `decode_banks.py` (`landed_hashes`, 12,399 hashes at relaunch) — any clip already decoded anywhere is skipped as a dup, never re-decoded. This is the in-hand already-done route, and it is what makes the late banks mostly dups (e.g. 62300_63101: 16 new of 276 decoded). |

**Conclusion of the check: no already-done source exists for any remaining item.** Nothing was pulled, because there is nothing to pull — the only already-decoded 2K26 clip JSONs in existence are the ones this and prior lanes produced by decoding from scratch.

### Route per batch

| Batch / item | Route | Why / source |
|---|---|---|
| MotionArea banks 1–77 (49 prior + 28 this lane) | **From scratch** (K26Decode `--decodebank`, verified per clip) | No already-decoded source exists (check above). Started 13:20 UTC, before the redirect. |
| MotionArea bank 78 — MotionArea_50375_50990.clips (2,214 entries, 53,912,864 B) | **From scratch, finished** | Started before the redirect arrived (run at 77/78 when it landed 14:21 UTC); redirect's started-items rule says finish, don't stop mid-run. No already-done source exists (check above). |
| Loose .clip files — 1,232 files / 227 moves | **From scratch** (K26Decode `--decodebank` per move + `--decodeclip` for hash collisions) | Raw `.clip` files already extracted in hand (GOO'S/PORTS packs); no already-decoded JSONs exist for them (check above). Started 13:20 UTC, DONE 14:10 UTC, before the redirect. |
| Fill-gaps — 24 `.clip` files | **Already done (dedupe, 0 new decodes)** | All 24 hashes already decoded by prior lanes; frames/tracks header-matched 24/24 against landed copies. Nothing decoded, nothing re-done. |
| Port packs — 1,207 clip JSONs → 996 Bannon clips | **From scratch** (decode pre-dates this lane; conversion via anim-live toBannonClip fix) | No already-converted Bannon clips existed anywhere. Completed before the redirect. Independent sibling run (laneC) produced byte-identical outputs — the conversion is corroborated, not duplicated work needing redo. |
| Name join / AnimIT move DB | **Already done (in hand)** | `move-clip-linkage.json` exists in workspace (8,167 moves, 83% named). Not re-built. 1,375 moves still TBD — that gap has no already-done source either (pull lane §5(e)). |
| VPW2 IK retarget build | **CORRECTED — already done (sibling lane), not owed.** Build + proven chain exist: `bannon-clips-all/vpw2-retarget/vpw2_ik_retarget.py` v1.0.0, 23 clips, 0 refused, 2026-11-23 13:43–13:46 UTC. Full 6,291-clip run still to do — inputs already v3.2, just run the retargeter (see §6). |
| Sdb crack | **CORRECTED — already done, not blocked.** Decoded 2026-11-21 (PR #227, merged), on main, wired + live. Verified this lane via connector (manifest SHA `10b3a66b…`). See §10. |
| FUTURE, not started — Obi entrance packs (Kane 2K15, Goldberg HCTP, Batista 2008, Brock Lesnar; ~30 `.clips` + `.adefs` pairs in `bannon-2k26-pulled/anim-packs/`) | **Already-extracted raw in hand; decode from scratch when started** | Raw `.clips` already pulled free from PWM (already-extracted route used). No decoded JSONs exist for them (check above), so the decode step itself will be from scratch — record it that way when the item starts. |

## 10. Owner callout 09:43 EST — every "missing / blocked" label re-verified (2026-11-23, this lane)

The owner is right: lanes kept saying "missing" for things already in hand. Every gap label this lane wrote or inherited was re-checked against the repo (main, via the GitHub connector), the workspace, and the community lane's haul before this final report. Corrections:

| Label as written / inherited | Re-verification (this lane, 2026-11-23) | Truth |
|---|---|---|
| "Spinebuster missing" (clips lane's list) | Repo search `spinebuster repo:mhvnsnt/Bannon` → **196 code hits**. Real files on main: `assets/moves/ik/2k/fireman_s_spinebuster.json`, `deadlift_spinebuster.json` (take STND_F_GRAP_KNEELING_SPINEBUSTER_180111_T01, 290 frames), `rebound_spinebuster.json`, `package_spinebuster.json`. Workspace: `One-Handed Spinebuster 3 (FF)` `.move` file + indiv2 landed clips `304AA20524654429.json`, `90B72E0BA39B809A.json`. | **Was never missing.** Spinebuster decoded, in hand, in repo. |
| "19 clips missing — PR #231" | PR #231 read via connector: "Playable 2K26 animation clips: 169 decoded with AnimIT, 97 landed". Dir listing on main: `assets/moves/2k26/clips-animit/` holds **99 files, 71 MB** today. | **Was never missing.** Clips in the repo since PR #231. |
| "AnimIT linkage / name join is the root blocker — file missing" | `assets/moves/2k26/linkage-index.json` EXISTS on main (blob SHA `7e957dafa2d23141e66b640a11a936f73e23e8d6`); counts identical to the workspace copy (14,999 CAM records, 8,167 move IDs, 932 verified). | **Was never missing.** The linkage index is on main. Only 1,375 TBD names remain, and that is a name-resolution task, not a missing file. |
| "Sdb crack — blocked, separate lane" | 0 `.sdb` files in the workspace — but the DECODED outputs are on main: `_manifest.json` read via connector (SHA `10b3a66b…`, matches the record), 12 `.strings.json`, 714,104 strings, PR #227 merged 2026-11-21, brick appended + live-served (`bannon-missing-tier0-sdb.md`, verified live 2026-11-22). | **Already decoded.** The "crack" is done; the raw `.sdb` files live only on the VM (`/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/`). No re-decode needed. |
| "VPW2 IK retarget build — owed, not started" | `bannon-clips-all/vpw2-retarget/` exists: `vpw2_ik_retarget.py` v1.0.0, `retarget-manifest.json` (23 clips, 0 refused), `retargeted/` (23 files), 3 paired moves verified, built 2026-11-23 13:43–13:46 UTC by a sibling lane. | **Already done (build + proof).** Only the full 6,291-clip run remains — inputs already v3.2, no re-conversion gate (§6). |
| "Tier 0 bf02 decodes — missing" (handoff §3/§4) | 8 Tier 0 JSONs + brick all on main, verified in `bannon-missing-tier0-sdb.md` (2026-11-22, SHAs re-counted from downloaded JSONs). | **Already decoded.** What is missing is WIRING only: the TIER0 brick is in none of the three append scripts (§6). |
| "MotionArea banks — 29 banks left, 21,043 entries undecoded" | All 78 banks decoded this run (§2). | **Done.** 78/78, 0 real failures. |
| "Loose clips — 974 pending" | Walk-counted: 1,232 files / 227 moves; 974 was the stock-clips manifest row count, already decoded. | **Done.** 227/227 moves, 0 failed. |
| "animit-coverage.json — repo copy" | Connector read on main: file does not exist. | The repo's coverage record is `linkage-index.json` (exists, §0). `animit-coverage.json` is a workspace-side name only — not a missing repo file. |
| "motionarea/decoded vs raw — 1 file each way missing" | Both dirs hold 959 real clip files; the difference was the two manifest files themselves. | **Not a discrepancy.** Resolved (§7). |

Sources checked for §10 (all this lane, 2026-11-23): GitHub connector reads on `mhvnsnt/Bannon` main (`linkage-index.json`, `assets/data/wwe2k26-sdb/_manifest.json`, `assets/moves/2k26/clips-animit/` listing, `search_code` spinebuster + vpw2_to_bannon, PR #231 via `pull_request_read`); workspace finds (`*.sdb` = 0, `bannon-clips-all/vpw2-retarget/`, `bannon-vpw2-batch/` counts, `bannon-missing-tier0-sdb.md` read in full); community haul re-check (§9). NOT checked from this sandbox (no live browser as a subagent): TerraBox contents (signed in as `fmmg.mars@gmail.com`, Premium+ to 2026-12-18) and TorBox contents — needs a browser-capable agent (§6).
