# Bannon clips — MotionArea banks + loose clips (Lane B record)

Date: 2026-11-23. Lane B: stock 2K26 decode — MotionArea `.clips` banks
(`bannon-2k26-extract-batch/decode_banks.py`) + loose Individual Install
`.clip` files (`bannon-decode-next-batch-scratch/decode_indiv2.py`).
No repo writes, no pushes, no merges from this lane.

## Status — DONE (2026-11-23 14:31 UTC / 09:31 EST)

- **MotionArea banks: 78 / 78 DONE.** Final log line:
  `DONE banks=78 landed_new=15179 dups=9087 failed=49 bytes_used=301489248`.
  Entries 25,454 / 25,454. No decode process running; staging empty.
- **Loose clips (indiv2): DONE, 227 / 227 moves, 1,175 unique clips landed,
  0 failed. Verified clean (see below).**
- **Owner redirect 09:21 EST applied:** per-clip routes recorded below
  ("Clip routes" section). Nothing in this lane was "not in hand", so no
  already-done sourcing pulls from this lane; clips not covered here
  belong to sibling lane H.

## Loose clips — DONE (PID 23819, exited ~13:59 UTC)

- Source: 1,232 named `.clip` files under `mega-rars/.../Individual Install`
  (GOO'S + PORTS packs), grouped into 227 moves. (The brief's "974 loose
  .clip files pending" was stale — the real total is 1,232 files / 227 moves.)
- Script: `bannon-decode-next-batch-scratch/decode_indiv2.py` — one
  `.clips` bank per move, one K26Decode `--decodebank` per move, verify +
  land rounded JSONs (t 4dp / q 6dp, move_name / motion_id / source_file).
  Colliding hashes (same bracket id, different frames) decoded per-clip
  with `--decodeclip` and landed as `<hash>_m<motion_id>.json`.
- Run log: `bannon-decrypt-all/decode_indiv2_resume_2026-11-23.log`
  (final line: `DONE indiv2: moves 227 passed 1232 failed 0 unique landed 1175`).
  The older `bannon-decode-next-batch-scratch/indiv2.log` is from a prior
  partial run (39 OK lines) — not this run's log.
- Final numbers (`indiv2/progress.json`, all 227 moves `done`, none other):
  passed 1,232 files, failed 0, struct_failed 0, landed_new 1,169 files
  this run (+ 6 from the prior partial run = 1,175 unique), dup rows 62
  (incl. one identical-twin pair sharing one file: 1,232 rows -> 1,175 files).
- Output: `bannon-decode-next-batch-scratch/indiv2/landed/` — 1,175 `.json`
  files; `indiv2/indiv-manifest.json` total_unique 1,175, clips list 1,175.
  `indiv2/raw/` is empty (staging cleaned per move); `indiv2/banks/`
  holds the 227 built per-move `.clips` banks (intermediates, kept).
- Verification done by this lane (full sweep of all 1,175 landed files):
  every file parses as JSON, `ok == true`, `clip_hash` matches filename,
  `tracks == len(bones)`, `t`/`q` lengths == frames, all values finite,
  every quaternion unit-norm within 1e-6. **0 bad files.**
  Worst q-norm deviation across all landed files: 9.44e-07 (rounding
  noise from the 6dp rounding, inside tolerance).

## MotionArea banks — 78 / 78 DONE

- Script: `bannon-2k26-extract-batch/decode_banks.py` (K26Decode binary
  sha `08ed1272...` verified in-script). Per bank: `--decodebank` to
  scratch staging, verify every clip JSON (ok/finite/hash/frames/tracks/
  q-norm <= 1e-6), land only clip hashes not already landed
  (`motionarea/raw-26000`, `motionarea/raw-40900`, mod `decoded`,
  `motionarea-mega/decoded`), delete staging. Manifest
  `motionarea-mega/decode-manifest.json` checkpointed after every bank.
- Universe: 78 bank files in `motionarea-mega/bank-checks.json`
  (all ok, 25,454 entries total) = **61 unique bank names**; 17 names
  exist in BOTH packs (GOO'S PATCH and PORTS PACK) as different files
  with different sha256, so the script dedupes by sha, not by name.
  That is why the manifest shows repeat names (e.g. both copies of
  `MotionArea_62300_63101.clips`) — they are distinct banks.
- Progress (manifest, final 14:31 UTC): **78 banks done, landed_new 15,179,
  dups_skipped 9,087, failed_clips 49, entries processed 25,454 / 25,454.**
  Decoded dir `motionarea-mega/decoded/` holds 15,942 files (see the
  763-file surplus note in "Clip routes" — all valid clips, no impact).
  The resume run began with 4,369 already-landed hashes.
- The 49 `failed_clips` are ALL historical pseudo-failures with hash
  `manifest` (reason `ok/finite`) recorded by the 49 pre-resume manifest
  entries, which were written by an older script version (those entries
  lack the `intra_bank_dup_entries` key the current script writes).
  The current script excludes the decoder's `manifest.json` from the
  files it verifies, and **this run's banks all show fail=0**
  (20 banks in this run at last count, all rc=0, worstQ 3.33e-16).
  No real clip has failed in this run.
- Quirk (bookkeeping only, does not affect landing): the manifest's
  `intra_bank_dup_entries` field is computed as
  `entries - decoded_files - dups_skipped`, which double-counts dups and
  goes NEGATIVE on banks with many dups (e.g. -744, -709). Ignore it.
  True intra-bank dups = `entries - decoded_files` (e.g. GOO'S
  `MotionArea_62300_63101`: 833 entries -> 276 distinct files, i.e. that
  bank file repeats clips heavily; PORTS copy: 843 -> 806. Both rc=0,
  all landed files verified, so this is the bank files' nature, not an
  error.)
- Remaining banks: none. All 78 done, including the largest last
  (`MotionArea_50375_50990.clips` GOO'S, 2,214 entries, 53.9 MB:
  decoded 2,214, new 2,083, dup 131, fail 0, rc 0).

## Restart incident — original bank run killed ~14:09 UTC, then relaunched

- The original run (PID 22880, started 13:20 UTC) DIED at ~14:09–14:10 UTC
  after 69 banks. Evidence it was killed, not a code crash: the resume
  log (`bannon-decrypt-all/decode_banks_resume_2026-11-23.log`) ends
  cleanly after a completed-bank line with NO traceback and NO `DONE`
  line (stderr goes to the same log, so a Python exception would have
  printed there); staging still held a half-decoded bank
  (`_staging/d2010a562a4e`, GOO'S `MotionArea_62300_63101`, 37 files at
  14:10:05, decoder still writing). No OOM evidence available
  (dmesg unreadable in sandbox, no syslog; memory showed 1.6 GB
  available, swap mostly free). My own 10-minute watch command was
  SIGTERMed in the same minute (~14:10), which points at an external
  reap/kill rather than anything the decode did. Killer unidentified.
- At 14:10 a NEW run (PID 2211) started, logging to the SAME original
  resume log — i.e. relaunched by whoever owned the original run
  (parent/sibling launcher), not by this lane. It resumed cleanly from
  the manifest (69 done), finished both `62300_63101` copies, then
  `26000_26500` PORTS (0 new — all dups).
- This lane then ALSO launched a resume (setsid nohup, log
  `decode_banks_resume2_2026-11-23.log`) at ~14:10:50, unaware PID 2211
  already existed. It died immediately and harmlessly: PID 2211's
  decoder was writing into the same staging dir my copy tried to
  `shutil.rmtree`, so rmtree failed `OSError: [Errno 39] Directory not
  empty` and my process exited with a traceback. No state was harmed —
  the manifest is checkpointed per bank and landing dedupes by hash.
  Lesson recorded: before ANY relaunch, check `ps` AND check whether a
  run with the same log target already restarted (a fresh `ps` alone can
  miss a process that started seconds earlier — verify via the log's
  mtime / a second `ps` a minute later). This lane will NOT launch
  another decoder while PID 2211 lives.

## What remains / next steps

1. Nothing remains for Lane B's decode work — banks 78/78 and loose
   clips 227/227 are both DONE and verified (see "Final verification"
   below for what was checked).
2. Open item, no action needed from this lane: the 763-file surplus in
   `motionarea-mega/decoded/` (see "Clip routes" reconciliation note).
   All extra files are valid decoder-output clips; the next lane that
   consumes this dir should just use the 15,942 files as the decoded
   set. Combined corpus for this lane: 15,984 unique clip hashes
   (15,942 bank files + 1,167 indiv2 hashes, overlap 1,125 — only 42
   hashes are exclusive to the loose-clip run).
3. If any decode ever needs re-running: the manifest resume is the
   designed path (`cd ~/workspace && python3
   bannon-2k26-extract-batch/decode_banks.py`, no args, single instance
   only). NOTE: the parent/sibling side has its own relaunch wrapper
   (PID 2209 relaunched PID 2211 at 14:10) and a 30-min status monitor
   (PID 2503) — check `ps` + log mtime before touching any relaunch,
   per the incident above.

## Final verification (14:31–14:35 UTC, run complete, no decoder running)

- **Banks:** resume log ends `DONE banks=78 landed_new=15179 dups=9087
  failed=49 bytes_used=301489248`; manifest 78 entries, entries
  25,454/25,454; last bank `50375_50990` rc=0 fail=0; no decode
  processes alive; `_staging/` empty.
- **Bank output:** `motionarea-mega/decoded/` = 15,942 files, all
  `^[0-9A-F]{16}\.json` (0 non-matching). Random sample of 150: 0 bad
  (parses, clip_hash == filename, ok/finite true). Manifest internal
  check: new + dup + failed = decoded exactly (15,179 + 9,087 + 49 =
  24,315 files decoded across all banks).
- **Loose clips:** resume log ends `DONE indiv2: moves 227 passed 1232
  failed 0 unique landed 1175`; `indiv-manifest.json` total_unique
  1,175; landed dir 1,175 files; FULL sweep of all 1,175 (parse +
  hash + ok + tracks/bones + t/q lengths + finiteness + q-norm):
  0 bad; worst q-norm dev 9.44e-07.
- **Corpus overlap:** bank decoded 15,942 hashes, indiv2 1,167 hashes,
  overlap 1,125, combined unique 15,984; only 42 hashes exclusive to
  the loose-clip run.

## Open reconciliation question — SETTLED (see "Clip routes" reconciliation note at the end)

Surplus is 763 files, all valid decoder-output clips, confined to run 1's window; no writer identified, no impact on completeness. Decisive checks are recorded in the final reconciliation note.


## Clip routes (owner redirect 2026-11-23 09:21 EST) — FINAL

Route rule applied to this lane: if a clip is not in hand, first look for it already decoded/extracted (community sources, mods, repos, mega batch, pre-cracked pull-in) — free only, no paywalls, no piracy. Decode from scratch only when no already-done source exists, and record the route per clip.

**Scope result for Lane B: nothing in this lane is 'not in hand'.** All 78 MotionArea bank files are local (`mega-rars`, PORTS + GOO'S packs, all `ok` in `bank-checks.json`) and all 1,232 loose `.clip` files are local (`Individual Install`). Any clip NOT covered by these 78 banks + 1,232 loose files is out of Lane B scope — that is sibling lane H's already-done sourcing (priority missing clips). This lane made no sourcing pulls and duplicated none of lane H's.

**Raw-material route (all clips in this lane): already-extracted, community packs.** The `.clips` banks and loose `.clip` files were not extracted from the game by us — they come from the community mod packs in the mega batch (PORTS PACK PUBLIC 10-29 UPDATE, GOO'S PATCH). What this lane did from scratch is the DECODE step (`.clips` -> verified clip JSON via K26Decode), because no already-decoded JSON source existed for these clips in hand.

**Already-done vs from-scratch, per clip:** within the decode step, a clip counts as *already-done* when its decoded JSON already existed in the workspace before this run (landed in `motionarea/raw-26000`, `motionarea/raw-40900`, or `bannon-modded-move-packs/decoded` by prior decodes) — the script skips it as a dup and never re-decodes it. A clip counts as *decode-from-scratch* when the script decoded it in this run and landed it new. The tables below are the per-clip route accounting (`new` = from-scratch in this run, `dup` = already-done).

### MotionArea banks — per-bank route table (78 bank files, ALL DONE)

| bank | pack | sha | entries | decoded | new (from scratch) | dup (already-done) | failed | status |
|---|---|---|---|---|---|---|---|---|
| 1000120.clips | GOO'S | 68d2194f9e18 | 7 | 8 | 7 | 0 | 1 | done |
| MotionArea_10330_10900.clips | PORTS | a4de5e58fe88 | 22 | 13 | 12 | 0 | 1 | done |
| MotionArea_11400_11600.clips | GOO'S | 1cb27e87e3d7 | 2 | 3 | 2 | 0 | 1 | done |
| MotionArea_11800_12000.clips | PORTS | e9df86b55101 | 66 | 63 | 62 | 0 | 1 | done |
| MotionArea_12500_13000.clips | PORTS | 529d4e2e2740 | 318 | 318 | 318 | 0 | 0 | done |
| MotionArea_13100_13200.clips | PORTS | b41923c37da5 | 48 | 49 | 48 | 0 | 1 | done |
| MotionArea_13200_14000.clips | PORTS | c80280ae12d4 | 6 | 7 | 6 | 0 | 1 | done |
| MotionArea_14000_14700.clips | GOO'S | 5bc886c897de | 10 | 11 | 10 | 0 | 1 | done |
| MotionArea_15037_15340.clips | PORTS | 01255b98e6fd | 1622 | 1616 | 40 | 1576 | 0 | done |
| MotionArea_15037_15340.clips | GOO'S | db5152467751 | 1562 | 1562 | 1562 | 0 | 0 | done |
| MotionArea_16300_16500.clips | GOO'S | 2ccf1bd19e69 | 48 | 49 | 48 | 0 | 1 | done |
| MotionArea_16700_16900.clips | PORTS | c79bafa715da | 97 | 98 | 97 | 0 | 1 | done |
| MotionArea_17000_17300.clips | PORTS | 9a38afad87cf | 61 | 56 | 55 | 0 | 1 | done |
| MotionArea_20000_20300.clips | PORTS | 6a3dd5799092 | 463 | 403 | 56 | 347 | 0 | done |
| MotionArea_20000_20300.clips | GOO'S | 9c8099f24ec9 | 342 | 342 | 341 | 0 | 1 | done |
| MotionArea_26000_26500.clips | PORTS | 8d30ea0812b8 | 729 | 719 | 0 | 719 | 0 | done |
| MotionArea_26000_26500.clips | GOO'S | 961dd4602516 | 461 | 459 | 10 | 449 | 0 | done |
| MotionArea_30000_31000.clips | GOO'S | 66687aadf862 | 0 | 1 | 0 | 0 | 1 | done |
| MotionArea_31050_32000.clips | PORTS | ea3d669738a0 | 64 | 65 | 64 | 0 | 1 | done |
| MotionArea_33901_34000.clips | PORTS | 8a47f6404fbe | 673 | 673 | 668 | 5 | 0 | done |
| MotionArea_34400_34700.clips | PORTS | 691686220c02 | 52 | 53 | 52 | 0 | 1 | done |
| MotionArea_39900_40000.clips | GOO'S | aec95acab9f7 | 369 | 369 | 359 | 10 | 0 | done |
| MotionArea_40000_40124.clips | PORTS | 446064421a3c | 162 | 163 | 1 | 161 | 1 | done |
| MotionArea_40000_40124.clips | GOO'S | 8a2627c7d4ab | 161 | 162 | 161 | 0 | 1 | done |
| MotionArea_40500_40550.clips | GOO'S | 6cc84c4abbdc | 15 | 16 | 15 | 0 | 1 | done |
| MotionArea_40900_41000.clips | PORTS | e091d92b4ce0 | 156 | 157 | 0 | 156 | 1 | done |
| MotionArea_42000_42100.clips | GOO'S | 6ea16a4ed0dc | 385 | 385 | 376 | 9 | 0 | done |
| MotionArea_42300_42350.clips | GOO'S | 69e9bf06fb2a | 112 | 113 | 112 | 0 | 1 | done |
| MotionArea_42550_42850.clips | PORTS | 00c3e4549ad8 | 435 | 433 | 2 | 431 | 0 | done |
| MotionArea_42550_42850.clips | GOO'S | eb31f9449d22 | 431 | 431 | 420 | 11 | 0 | done |
| MotionArea_44300_45000.clips | GOO'S | f97e381fcf3e | 77 | 78 | 77 | 0 | 1 | done |
| MotionArea_45100_45190.clips | GOO'S | 3986a0b1de3b | 538 | 538 | 495 | 43 | 0 | done |
| MotionArea_45100_45190.clips | PORTS | 70b6e950f784 | 542 | 542 | 4 | 538 | 0 | done |
| MotionArea_45200_45230.clips | GOO'S | a2a26ad6d46e | 178 | 179 | 178 | 0 | 1 | done |
| MotionArea_45650_45690.clips | GOO'S | 50ed9b0d482b | 46 | 47 | 45 | 1 | 1 | done |
| MotionArea_45650_45690.clips | PORTS | a82e4ccca734 | 52 | 53 | 6 | 46 | 1 | done |
| MotionArea_45700_45800.clips | GOO'S | 6e3235538c9d | 135 | 136 | 135 | 0 | 1 | done |
| MotionArea_45950_50000.clips | GOO'S | 4ab2c611b007 | 7 | 8 | 7 | 0 | 1 | done |
| MotionArea_50000_50369.clips | GOO'S | e9f9d48ba1fe | 1289 | 1289 | 1248 | 41 | 0 | done |
| MotionArea_50369_50375.clips | GOO'S | f1cbf0287ca1 | 20 | 21 | 20 | 0 | 1 | done |
| MotionArea_50375_50990.clips | GOO'S | f0a388138fb5 | 2214 | 2214 | 2083 | 131 | 0 | done |
| MotionArea_51000_51300.clips | PORTS | 89d9f8d424f7 | 824 | 824 | 2 | 822 | 0 | done |
| MotionArea_51000_51300.clips | GOO'S | b54a1c103add | 822 | 822 | 788 | 34 | 0 | done |
| MotionArea_51500_52000.clips | GOO'S | 58d639a03839 | 331 | 319 | 317 | 2 | 0 | done |
| MotionArea_53000_53050.clips | GOO'S | d06471ecf95b | 56 | 57 | 52 | 4 | 1 | done |
| MotionArea_54600_55000.clips | GOO'S | 1f95056045c3 | 673 | 673 | 635 | 38 | 0 | done |
| MotionArea_54600_55000.clips | PORTS | 85f634c96f7b | 681 | 681 | 8 | 673 | 0 | done |
| MotionArea_55000_55100.clips | GOO'S | 9d23e81548ba | 199 | 200 | 193 | 6 | 1 | done |
| MotionArea_55200_55500.clips | PORTS | 14b2f270a74b | 257 | 216 | 196 | 19 | 1 | done |
| MotionArea_55500_55600.clips | GOO'S | e81c4736cfa3 | 90 | 91 | 90 | 0 | 1 | done |
| MotionArea_56400_56500.clips | GOO'S | 0c6ef0d2c47d | 92 | 93 | 92 | 0 | 1 | done |
| MotionArea_56500_56900.clips | PORTS | 94c288c6d5c3 | 148 | 143 | 138 | 4 | 1 | done |
| MotionArea_57000_58000.clips | GOO'S | e828d4943833 | 72 | 73 | 72 | 0 | 1 | done |
| MotionArea_58700_58750.clips | PORTS | 2a4c4e4d8827 | 6 | 7 | 6 | 0 | 1 | done |
| MotionArea_59000_59050.clips | PORTS | 73fe79cc8c1f | 69 | 70 | 66 | 3 | 1 | done |
| MotionArea_59050_59100.clips | PORTS | f42417f8c38f | 4 | 5 | 4 | 0 | 1 | done |
| MotionArea_59800_60000.clips | PORTS | f67539a949a2 | 546 | 546 | 533 | 13 | 0 | done |
| MotionArea_60000_60050.clips | GOO'S | 3414996cb329 | 251 | 249 | 247 | 1 | 1 | done |
| MotionArea_60000_60050.clips | PORTS | f8989a0a622d | 251 | 249 | 0 | 248 | 1 | done |
| MotionArea_60050_60100.clips | GOO'S | 37a97ccab136 | 226 | 195 | 195 | 0 | 0 | done |
| MotionArea_60100_60150.clips | PORTS | 8fbf570eb216 | 223 | 192 | 177 | 14 | 1 | done |
| MotionArea_60100_60150.clips | GOO'S | c797a8782cc9 | 223 | 192 | 0 | 191 | 1 | done |
| MotionArea_60150_60170.clips | GOO'S | 8b6631ae4178 | 101 | 100 | 92 | 7 | 1 | done |
| MotionArea_60170_60190.clips | GOO'S | 5a887c2acd3c | 22 | 21 | 20 | 0 | 1 | done |
| MotionArea_60170_60190.clips | PORTS | 76bb90484e5e | 76 | 75 | 48 | 26 | 1 | done |
| MotionArea_60190_60300.clips | PORTS | 40b19e3ca118 | 74 | 69 | 61 | 7 | 1 | done |
| MotionArea_60300_60350.clips | GOO'S | 7a17547db85b | 34 | 35 | 34 | 0 | 1 | done |
| MotionArea_60500_60550.clips | GOO'S | f33cdeb23a1c | 114 | 115 | 114 | 0 | 1 | done |
| MotionArea_61000_62000.clips | GOO'S | 5a68df03da76 | 302 | 286 | 280 | 6 | 0 | done |
| MotionArea_61000_62000.clips | PORTS | f69f9685f98f | 559 | 543 | 255 | 288 | 0 | done |
| MotionArea_62300_63101.clips | PORTS | 0ff9cff02388 | 843 | 806 | 25 | 781 | 0 | done |
| MotionArea_62300_63101.clips | GOO'S | d2010a562a4e | 833 | 276 | 16 | 260 | 0 | done |
| MotionArea_63101_64199.clips | PORTS | 0e63d54dd311 | 989 | 937 | 99 | 838 | 0 | done |
| MotionArea_63101_64199.clips | GOO'S | 32a9f8ec1d22 | 854 | 838 | 804 | 34 | 0 | done |
| MotionArea_64199_65535.clips | GOO'S | 274e7ea2f240 | 94 | 91 | 90 | 0 | 1 | done |
| MotionArea_64199_65535.clips | PORTS | 3394164e60af | 529 | 313 | 221 | 92 | 0 | done |
| MotionArea_65535_65560.clips | PORTS | 887436e9dfa1 | 7 | 8 | 5 | 2 | 1 | done |
| MotionArea_65535_65560.clips | GOO'S | aa8e7a0a384a | 2 | 3 | 2 | 0 | 1 | done |

**Banks totals:** entries 25454, decoded files 24315, from-scratch (new) 15179, already-done (dup) 9087, failed 49 (all 49 historical `manifest` pseudo-failures, zero in this run). Check: new + dup + failed = 24315 = decoded 24315 (reconciles exactly).

**Banks route split:** 15179 clips decoded from scratch in this run, 9087 clips already-done (skipped as dups — decoded JSON already in workspace).


### Loose clips (Individual Install) — per-move route table (227 moves, 1,232 files, DONE)

Same route meanings as banks. Raw files: already-extracted community packs (Individual Install, GOO'S + PORTS). No already-decoded JSON source was used for any move — every landed file was decoded here with K26Decode except the dup rows, whose JSON already existed.

| move | pack | files | passed | new (from scratch) | dup (already-done) | failed | status |
|---|---|---|---|---|---|---|---|---|
| 21 Plex 1, 2, and West Knee - 64077 | GOO'S | 19 | 19 | 19 | 0 | 0 | done |
| 21-Plex 4 (Deadlift) - 64080 | GOO'S | 11 | 11 | 11 | 0 | 0 | done |
| 619 2 (Superkick & Dropkick) - 64125 | GOO'S | 19 | 19 | 19 | 0 | 0 | done |
| 619 3 (Superkick) - 64126 | GOO'S | 15 | 15 | 15 | 0 | 0 | done |
| Acid Drop 1 (SVR) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Angle Slam 2 ((2K19)) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Apron Diving Thrust Kick | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Apron Inferno Exploder | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Apron Kneeling Scoop Slam | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Apron Springboard Transition - 64129 | GOO'S | 1 | 1 | 1 | 0 | 0 | done |
| Attitude Adjustment (Showcase) - 64098 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Avalanche Croyt's Wrath (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Avalanche Death Rider | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Avalanche Dragon Suplex 1 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Avalanche Dragon Suplex 2 | GOO'S | 4 | 4 | 0 | 4 | 0 | done |
| Avalanche OWA (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Avalanche Tombstone | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| BTE Trigger (FF) | PORTS | 7 | 7 | 7 | 0 | 0 | done |
| Babe With The Powerbomb | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Bear Hug and Diving Clothesline Combo | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Best Meltzer Driver Ever (FF) | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Big Pressure | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Bitchmaker - PK - 64073, 64074 | GOO'S | 9 | 9 | 9 | 0 | 0 | done |
| Black Arrow | PORTS | 20 | 20 | 10 | 10 | 0 | done |
| Black Mass 3 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Blackout 1 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Blade Runner (FF) | PORTS | 10 | 10 | 10 | 0 | 0 | done |
| Blade Runner 1 - 64137, 64138 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Blue Thunder Bomb 5 | GOO'S | 12 | 12 | 12 | 0 | 0 | done |
| Buckshot Lariat | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Buckshot Lariat 2 | GOO'S | 12 | 12 | 8 | 4 | 0 | done |
| Bulldog Choke 1 (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Busaiku Knee (KENTA) | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Chick Kick 3 (Matrish) | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Chokeslam From Hell (HCTP) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Claymore 3 - 64104, 64105 | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Claymore 4 - 64106, 64107, 64108 | GOO'S | 12 | 12 | 12 | 0 | 0 | done |
| Code Breaker (Dual Sell) - 64151 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Cody Spear - 51598 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Cool Shot (SVR) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Corner Mexican Destroyer - 64112, 64113, 64114 | GOO'S | 14 | 14 | 13 | 0 | 0 | done |
| Corner Rebound - 64128 | GOO'S | 1 | 1 | 1 | 0 | 0 | done |
| Corner Running High Kick - 64071,64072 | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Cradle Lift Samoan Drop 1 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Cross Rhodes 5 - 64093 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Cross Rhodes 6 (Kenny Sell) - 64134 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Cross Rhodes 7 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Cross Rhodes 8 | PORTS | 3 | 3 | 0 | 3 | 0 | done |
| Cross Rhodes 9 | PORTS | 2 | 2 | 0 | 2 | 0 | done |
| Cross Rhodes 9 (Ragdoll) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Cross Rhodes MyRise | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Croyt's Wrath-One Winged Angel | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Crucifix Powerbomb (Persephone) | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Dangerous Gamengiri | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Deadeye 2 (pin) (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Death Rowe | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Diamond Head (KOC 2) | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Dirty Deed 2 - 64132 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Dirty Deeds 1 -64131 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Discus Forearm Smash 2 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Diving Hurricanrana 2 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Dodge 1 - 64094, 64095 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Dodge 10 - 64160 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 11 - 64161 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 12 - 64162 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 13 - 64163 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 14 - 64164 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 15 - 64165 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 16 - 64166 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 17 - 64167 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 2 -Baseball Slide- 64130 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 3 (Matrix) - 64153 | GOO'S | 2 | 2 | 0 | 2 | 0 | done |
| Dodge 4 (Cody Powerslam) - 64154 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Dodge 5 - 64155 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 7 - 64157 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 8 - 64158 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Dodge 9 - 64159 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Double Cross (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Double GTS 2 - 64127 | GOO'S | 18 | 18 | 18 | 0 | 0 | done |
| Double Underhook Brainbuster 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Double Underhook DDT 2 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Double V-Trigger - 64122, 64123, 64124 | GOO'S | 9 | 9 | 9 | 0 | 0 | done |
| Electric Chair Driver 4 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Emerald Flowsion Kai (KOC 2) | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Even Flow DDT (Front) | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Even Flow DDT (Ground) | GOO'S | 4 | 4 | 2 | 2 | 0 | done |
| Exploder Suplex '98 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| F-5 7 (HCTP) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Fire Driver 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Fireman's Carry Uranage | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Force Choke | GOO'S | 1 | 1 | 1 | 0 | 0 | done |
| Free Kick (Shibata) | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| French TKO 2 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Front Flip Inverted DDT (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Future Shock 2 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| GTS - Penalty Kick - 64069, 64070 | GOO'S | 10 | 10 | 9 | 1 | 0 | done |
| GTS 5 - 64083 | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| GTS 6 (Showcase Rock) - 64099 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| GTS 7 (2K15) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| GUTWRENCH OMEGA DRIVER | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| GUTWRENCH TIGER DRIVER 91 | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| German Suplex-Poison Rana | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Glitter Blizzard 2 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Go Daddy Elbow Drop | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Grimstone | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Gutwrench Piledriver | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Hanging Rear Choke -64084, 64085 | GOO'S | 8 | 8 | 8 | 0 | 0 | done |
| Headlock Driver 4 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Hidden Blade 1 - 64086 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Hidden Blade 2 - 64087 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Hidden Blade 3 (23mph ver)- 64088, 64089 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Hidden Blade 4 (Corner) - 64100 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Hogan Leg Drop 3 - 64145, 64146 | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Home Invasion UPDATED | GOO'S | 8 | 8 | 8 | 0 | 0 | done |
| House Call - 64009 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| House Visit 3 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Hurricanrana 12 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Hurricanrana 13 | GOO'S | 2 | 2 | 0 | 2 | 0 | done |
| Inverted GTS 1 - 64008 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Inverted GTS 2 - 64012 | GOO'S | 8 | 8 | 8 | 0 | 0 | done |
| Inverted GTS 3 - 64013 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Inverted GTS 5 - 64015 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| JML Driver (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Jackhammer 3 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Jey Uso Spear 2 - 51597 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| KANE_CHOKESLAM | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Kawada Driver (KOC 2) | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Kenny Omega 3 (FF) | PORTS | 1 | 1 | 1 | 0 | 0 | done |
| King of Swing 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| La Mistica | GOO'S | 20 | 20 | 20 | 0 | 0 | done |
| Ladder Hurricanrana | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Last Call (FF) | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Last Call and Payoff Combo | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Last Shot 4 | GOO'S | 7 | 7 | 6 | 1 | 0 | done |
| Last Shot 5 | GOO'S | 6 | 6 | 0 | 6 | 0 | done |
| MISDIRECTION_DEEP_SIX | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Mad Dog Combo | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Matrish Thesz Press | GOO'S | 4 | 4 | 2 | 2 | 0 | done |
| Meat Hook Clothesline (2K19) | PORTS | 3 | 3 | 3 | 0 | 0 | done |
| Merge and Update | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Neutraliser 1 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Old School Moonsault (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| One-Handed Spinebuster 3 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Orange Crush 2 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Ore Ga Taue! (KOC 2) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Original Emerald Flowsion (KOC 2) | PORTS | 5 | 5 | 5 | 0 | 0 | done |
| Original Tiger Driver '91 (KOC 2) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Outside Spanish Fly | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Pedigree 5 | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Pom Likes  to Yell | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Pop Rocks 2 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Powerbomb H Nut Shot | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| Powerbomb V-Trigger 64120, 64121 | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Pullback Alpamare Waterslide | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Queen Slayer (Rear Naked Choke 11) FF | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| REBOUND BLADERUNNER | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| RKO 4 - 64136 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Razor's Edge 3 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Rear Discus Forearm Smash | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Ricola Bomb (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Robinson Special - 64102,64103 | GOO'S | 12 | 12 | 12 | 0 | 0 | done |
| Rock Bottom 4 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Running DDT 9 | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| Sit-Out Cradle Piledriver 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Sky Twister Press | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Sleeper Hold - Penlaty Kick - 64067, 64068 | GOO'S | 17 | 17 | 17 | 0 | 0 | done |
| Sol Snatcher 5 (Outside - Apron) | GOO'S | 9 | 9 | 9 | 0 | 0 | done |
| Sol Snatcher 6 (Outside - Barricade) | GOO'S | 9 | 9 | 0 | 9 | 0 | done |
| Sol Snatcher 7 (Diving) | GOO'S | 7 | 7 | 1 | 6 | 0 | done |
| Spear 19 (Goldberg) - 64140 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Spear 20 (Goldberg Corner) - 64141,64142 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Spike Fear Factor | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Spirit Gun - 64175, 64176 | GOO'S | 9 | 9 | 9 | 0 | 0 | done |
| Stalling Suplex 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Steenalizer (Corner) | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Steenalizer (Front) | GOO'S | 4 | 4 | 2 | 2 | 0 | done |
| Stereo Dragon Suplex (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Sternness Dust Alpha | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Sternness Dust Gamma | GOO'S | 2 | 2 | 2 | 0 | 0 | done |
| Steven Flow DDT | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Stone Cold Stunner 2 (1 Finger) -64147, 64148 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Stone Cold Stunner 3 - 64149, 64150 | GOO'S | 4 | 4 | 3 | 1 | 0 | done |
| Stone Cold Stunner 4 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Stone Cold Stunner 5 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Stone Cold Stunner 6 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Storm Driver '93 - 64082 | GOO'S | 5 | 5 | 1 | 4 | 0 | done |
| Storm Zero (FF) | PORTS | 10 | 10 | 10 | 0 | 0 | done |
| Stratusfaction 3 | GOO'S | 8 | 8 | 8 | 0 | 0 | done |
| Stundog Millionaire 2 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Suicide 630 Senton  - 64139 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| SuperKick & 21 Plex - 21-Plex 1 - 64076 | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Superkick German Suplex | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| Superman Punch 5 - 64118, 64119 | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Superman Punch 6 - 64116, 64117 | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Suplex City 2 (2K19) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Swanton 5 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Sweet Chin Music 3 (Corner) - 64063, 64064 | GOO'S | 7 | 7 | 7 | 0 | 0 | done |
| Sweet Chin Music 4 - 64065, 64066 | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| Swerve Stomp (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Tay-KO (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| The Last Ride (HCTP) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| The Leech (FF) | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| Thelka Spider-Walk Spear - 64109, 64110, 64111 | GOO'S | 10 | 10 | 10 | 0 | 0 | done |
| Thoracic Express (FF) | PORTS | 3 | 3 | 3 | 0 | 0 | done |
| Tiger Driver 91 (FF) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Tilt-a-Whirl Statement Maker | GOO'S | 14 | 14 | 14 | 0 | 0 | done |
| Tombstone Piledriver (HCTP) | PORTS | 2 | 2 | 2 | 0 | 0 | done |
| Twist of Slate - 64177 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Undertaker Flying Clothesline | PORTS | 3 | 3 | 3 | 0 | 0 | done |
| Unified Field Theory | GOO'S | 8 | 8 | 8 | 0 | 0 | done |
| Unique Reversal - AA - 64168 | GOO'S | 6 | 6 | 6 | 0 | 0 | done |
| Unique Reversal - Black Heart - 64169 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Unique Reversal - Facebuster - 64173 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Unique Reversal - Flip Rana - 64172 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Unique Reversal - Handstand Superkick - 64174 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Unique Reversal - Ivy Nile Face Lift - 64171 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| Unique Reversal - Tornado DDT - 64170 | GOO'S | 4 | 4 | 4 | 0 | 0 | done |
| V-Trigger (Ragdoll) | GOO'S | 3 | 3 | 3 | 0 | 0 | done |
| West Knee 1- 64075 | GOO'S | 14 | 14 | 14 | 0 | 0 | done |
| West Knee 2 - 64078 | GOO'S | 12 | 12 | 12 | 0 | 0 | done |
| bitter end 2 | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| bitter end 3 | PORTS | 4 | 4 | 4 | 0 | 0 | done |
| electric chair blue thunder bomb | PORTS | 12 | 12 | 12 | 0 | 0 | done |
| mid ropes shades of grey | PORTS | 6 | 6 | 6 | 0 | 0 | done |
| obLIVion 2 (Dynamic Sell) - 64152 | GOO'S | 5 | 5 | 5 | 0 | 0 | done |
| springboard black arrow | PORTS | 28 | 28 | 27 | 1 | 0 | done |
| springboard mexican destroyer | PORTS | 8 | 8 | 8 | 0 | 0 | done |

**Loose totals:** files 1232, passed 1232, from-scratch (new) 1169, already-done (dup rows) 62, failed 0, struct_failed 0. Unique landed files 1,175 (1,169 new this run + 6 from the prior partial run; 1,232 rows -> 1,175 files via 62 dup rows incl. one identical-twin pair sharing a file).


### Reconciliation note (763-file surplus in decoded/, resolved as far as it goes)

Final: `motionarea-mega/decoded/` holds 15,942 files; manifest landed_new is 15,179 — a 763 surplus. Checked: (1) pre-resume anchor exact — 3,360 files pre-date 13:20 UTC and pre-resume manifest landed_new sums to exactly 3,360; (2) run 2 (PID 2211, 9 banks) reconciles EXACTLY — 4,552 files with mtime in its window = 4,552 landed_new; (3) the whole surplus sits in run 1's window (13:20–14:10): 8,030 files vs 7,267 counted new; (4) all 15,942 filenames are 16-hex `.json`, no stray files; (5) random sample of 150 decoded/ files: 0 bad (parse + hash match + ok/finite); (6) 40 sampled run-1-window files all carry the native K26Decode key set (bones/clip_hash/duration_s/finite/fps/frames/motion_id/ok/reduced/tracks/used_bits) — genuine decoder output, not another lane's format; (7) zero overlap between decoded/ and the other three landed dirs (raw-26000: 756, raw-40900: 206, mod decoded: 136), so the surplus is not copies from those; (8) every other script referencing this dir only READS it (index/library builders) or copies FROM it — none writes into it, and none was running. No writer for the 763 was identified. Impact: none on completeness — every bank's clips were decoded and verified, and the extra files are extra VALID clips, not missing ones. Recorded here so the next lane doesn't re-discover it.

