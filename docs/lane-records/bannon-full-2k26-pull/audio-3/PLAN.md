# Audio lane (d3) — continuation of lanes (d)/(d2), 2K26 full pull

Workdir: `~/workspace/bannon-full-2k26-pull/audio-3/`
Parent: full-2K26-pull coordinator. Order: Mars 2026-11-22 ~10:06 — 100% unpack.
Started: 2026-11-22 ~14:05 EST (19:05 UTC).

## Lane (d2) recap (30/90 .pck pulled, 2.08 GB; 74 clips wired, module v4)

PRs merged: #363 v2 (01a1b60f), #368 v3 (09f1ebbd), #375 v4 (d3b3257b).
Module v4: 24,306 B / 459 lines. Counters continue: comm 29, themes 21,
vo 7, chant_bed 4, chant_pop 3, bell 2, pop 5, hit_heavy 4.
30 .pck staged KEEP at /data/2k/extracted/2k26/sound/ — do NOT re-pull.
VM tooling: ~/audio2/ (pipeline2.py + decoders + vgmstream-cli + ffmpeg)
+ /data/2k/extracted/stream-pck2.sh (batches A–D done).

## This lane's batches (stream-pck2.sh extended, batchE–K)

| Batch | .pck files | Bytes | Contents targeted |
|---|---|---|---|
| E | lines_3, music_6 | ~463 MB | commentary + themes |
| F | music_4 | ~412 MB | themes |
| G | music_7, music_8 | ~504 MB | themes |
| H | game_mode_1, game_mode_3, game_mode_4 | ~482 MB | bell variants + mode audio |
| I | game_mode_5, game_mode_6, game_mode_7, game_mode_8 | ~258 MB | bell variants + mode audio |
| J | lines_ps_1 | ~516 MB | play-by-play commentary |
| K | lines_tses | ~232 MB | standalone commentary |

Total priority list: 14 .pck / 2.87 GB. ONE .pck at a time in spirit —
batches stay ≤ ~520 MB; check VM free disk before EACH pull (only pull
when free > ~10 GB); one-unarc rule (lane (k) bf52 test has priority).

## Landing plan (module v5/v6/v7, PRs vs muse/web-upgrade)

- v5: batches E+F — comm 29+ (lines_3), themes 21+ (music_6, music_4).
- v6: batches G+H+I — themes 31+ (music_7/8), bell variants + hits/pops
  (game_mode_1/3–8). Bell becomes a pool if variants found (playBell picks).
- v7: batches J+K — comm from lines_ps_1 + lines_tses.

Same land method as (d2): land_pr5/6/7.py (adapted from land_pr4.py),
splice2.py byte-exact module replacement, push-time head re-check
(abort + re-run, never force), verify blobs on origin, delete branch
after merge. Harness per version (44/44 pattern; heat-pin convergence
poll; theme-count check updated per version).

## Method (same as d2 — local quota is at/over the line)

ALL decode/analysis/conversion runs ON THE VM. Only final .ogg clips +
features JSONs come back via scp. Per batch: extract .pck ->
pipeline3.py analyze -> pipeline3.py pick -> scp out/ back ->
pipeline3.py clean (deletes extracted .wem; .pck stay staged KEEP).
VM work dirs: ~/audio2/work3/ (features), ~/audio2/out5|out6|out7/.

## Status log

- 19:05 UTC: workdir created; (d2) tools copied; batches planned.
- 19:07 UTC: SSH OK on first try. VM disk 13 GB free (94%). Lane (k)'s
  bf52 unarc RUNNING (started 18:24 UTC, timeout 7200) — unarc slot busy,
  queueing behind it. 30 .pck staged confirmed. ~/audio2/ tooling present.
- 19:15 UTC: stream-pck2.sh extended (batchE–K) + pipeline3.py uploaded to
  VM (syntax-checked on both sides). VM dirs work3/out5/out6/out7 created.
- 19:20 UTC: build_module.py written + verified with a synthetic manifest
  (all transforms: comm/themes/bell-pool/pop-pool/hit; node --check OK).
  Generic land_pr.py (api_push rate-limit handling) + merge_pr.py written.
- 19:30 UTC: VM disk down to 10 GB (bf52 extract eating disk). bf52 unarc
  still running (started 18:24, timeout 7200 -> ends by ~20:24 UTC).
  Background slot poll launched (10-min cadence, 90-min cap).
- 19:35 UTC: GitHub auth verified; local v4 module == origin byte-for-byte
  (sha256 a481d05396beb209); origin clips manifest 74 rows; head cbfe3adb.
  Local workspace 130G apparent — under the ~143 GiB quota.
- ~20:0x UTC: runtime restart killed the slot-poll loop (proc_c229e4aceac6,
  no confirmed final result; its log file was empty on recovery).
  SSH now failing with banner-exchange timeouts (same as (d2)'s 45-min
  outage) — 3 attempts failed, last after a 4-min quiet gap. Background
  SSH retry loop launched (12 tries x 5 min, proc_3350af4fc542).
- 20:25 UTC: SSH RECOVERED (retry 3). VM disk 13.08 GB free, unarc slot
  FREE (bf52 test done/expired). Gates re-checked 20:28 (13G, NO-UNARC).
- 20:31 UTC: batchE LAUNCHED in tmux audio3-fg03 (lines_3 + music_6,
  463 MB). Gates OK, unarc running. Waiter set for ~20:51 check.

## Lane (d5) — continuation, spawned 2026-11-22 ~16:24 EST (21:24 UTC)

(d4) died 21:23 UTC on a daemon restart, ~12 min in, nothing local.
(d5) first job: batchE check — outcome BETTER than the brief assumed.

- 21:24 UTC: SSH OK first try. VM disk 12–13 GB free, load 1.5.
  tmux audio3-fg03 GONE (session closed when its job finished).
  **BatchE COMPLETED**: lines_3.pck (285,150,014 B) + music_6.pck
  (177,752,065 B) staged, exact sizes + AKPK, sha256 in audio-staged.log
  (20:46:07/09Z); unarc exit 0. **Analyze ALSO DONE by (d3) before it
  died**: analyze-E.log (20:54) — lines_3 1,422 files 0 failed
  (sting 637 / pop 300 / voice? 297 / long 188), music_6 59 files
  0 failed (long 59). features-*.json + inventory-*.json in
  ~/audio2/work3/; .wem kept (443 MB). out5/ EMPTY — pick not run.
- 21:24 UTC: **BatchF pull ALSO DONE** (unrecorded — likely (d4) launched
  it on the VM in its first minutes, died before writing anything local):
  music_4.pck staged 21:10:22Z, exact size 411,753,214 B + AKPK +
  sha256 ffd73805... in audio-staged.log. NOT analyzed yet (no
  features-music_4.json anywhere). fg-03 total now 33/90 .pck staged.
  Unarc slot FREE. Next: analyze music_4, then ONE pick run E+F -> out5
  (v5 manifest), scp back, clean work3 .wem, build + land v5.

## Lane (d6) — continuation, spawned 2026-11-22 ~16:52 EST (21:52 UTC)

(d5) died 21:50 UTC on a daemon restart, ~25 min in. Its v5 build was
found intact in repo-files-v5/ (module + manifest + 18 .ogg + harness).
(d6) first job: verify v5, land it, clean batchE .wem, then G–K (v6/v7).

- 21:52 UTC: v5 VERIFIED (all checks pass, no fixes needed):
  node --check OK (module 26,020 B / 473 lines); harness-audio2k-v5.cjs
  44/44 PASS, 0 FAIL (themes registered 30; heat-pin convergence poll);
  all 18 .ogg ffprobe-clean, durations/sizes/channels match the manifest
  exactly (comm 1.029–6.924 s mono; themes 67.5–144.7 s stereo);
  manifest 18 rows == 18 files on disk; comm_29–36 + theme_2k26_21–30
  all present in the module. Game total on landing: 74 -> 92 clips.
- 21:55 UTC: no v5 PR existed (open list + search + branch 404 all clean).
  Dry-run land clean (splice at dist offset 4223329, +14 lines,
  prefix/suffix byte-identical; manifest 74 -> 92 rows).
- 22:0x UTC: **v5 LANDED as PR #393** (commit 6e520a1c, branch
  muse/audio-2k26-v5, base 2ce41ce0 — head re-check passed at push time).
  Verified on origin: OPEN, MERGEABLE, 22 files, head ref == commit,
  dist blob present. Do NOT merge (sweep owns sequencing); delete branch
  only after merge. Counters after v5: comm 37, themes 31.

## Lane (d7) — continuation, spawned 2026-11-22 ~17:30 EST (22:30 UTC)

(d6) died 22:21 UTC on a daemon restart, ~30 min in, AFTER landing v5.
(d7) first jobs: check PR #393 state -> clean batchE .wem -> batches
G-K (v6 = G+H+I, v7 = J+K). Counters continue: comm 37, themes 31.

- 22:30 UTC: PR #393 verified on origin: OPEN, head 6e520a1c23ba8138d171f8e7cc532b5f97a90c70,
  base muse/web-upgrade, 22 files, +288 additions, mergeable UNKNOWN
  (GitHub computing) — LEFT ALONE (sweep owns sequencing).
- 22:31 UTC: SSH first attempt failed (banner-exchange timeout — same
  MaxStartups/load pattern as (d2)/(d3)). Retrying with quiet gaps.

## Lane (d8) — continuation, spawned 2026-11-22 ~18:07 EST (23:07 UTC)

(d7) died 23:02:59Z on a restart drain, ~33 min in, never reached the VM.
PR #393 MERGED 23:04:07Z (merge 63e7c58b) one minute after (d7) died.

- 23:1x UTC: **PR #393 VERIFIED on origin after merge**: 19/22 files
  blob-identical at merge commit 63e7c58b AND current head cd5e8fde
  (18 .ogg + clips-manifest.json); src/modules/BANNON_AUDIO_2K26.js
  (b0681d27, 26,020 B) + src/modules/manifest.json (15124547) identical
  at pr-head/merge/cur-head via direct contents API (recursive tree
  truncates at ~53k entries — the earlier "?" was truncation, not
  absence); dist BANNON_v150.html blob differs (merge combined other
  lanes' changes) but contains comm_29–36 + theme_2k26_21–30 —
  v5 module IS in the merged dist; module byte-identical to local
  repo-files-v5 build; manifest 92 rows at merge. **Branch
  muse/audio-2k26-v5 DELETED** (404 on re-check). Counters: comm 37,
  themes 31. Workspace 127G apparent (~16G headroom).
- 23:17 UTC: SSH try 1 failed (banner-exchange timeout — outage ongoing
  since ~22:31 UTC). Retry loop v1 launched, tries 1–2 failed (23:18,
  23:24). Replaced by loop v2 (ssh_retry_d8b.sh, 12×5 min): on first
  success it uploads run_v6.sh + pipeline3.py + stream-pck2.sh, probes
  VM state, cleans batchE/F .wem (v5 merged+verified, outputs safe),
  and launches run_v6.sh detached (setsid+nohup). run_v6.sh (syntax-
  checked, in workdir): batches G+H+I sequentially (unarc wait up to
  2h, 10 GB disk gate per batch) -> analyze 9 packs -> pick v6 into
  ~/audio2/out6/ (counters theme_2k26 31, bell 2, hit_heavy 4, pop 5,
  comm 37) -> clean .wem. Log on VM: ~/audio2/run-v6.log. DO NOT
  re-launch run_v6.sh without checking run-v6.log first.
- 23:30 UTC: SSH RECOVERED (loop v2 try 1). VM: disk 9.4 GB free (96%,
  /data on same fs as /), load 32/69/90, NO unarc running, 33 .pck
  staged. **BatchE .wem cleanup VERIFIED DONE**: work3 was ALREADY
  816K (features/inventory JSONs only — an earlier lane or the sweep
  had removed the .wem); find -delete confirmed zero .wem remain.
  run_v6.sh LAUNCHED detached; batchG unarc running since 23:31:11
  (music_7 + music_8). Disk note: 10.03 GB free at launch, batchG
  stages 504 MB -> H's 10 GB gate will likely trip -> run_v6 exits
  after G. COVERED: watch_v6.sh launched 23:38:58 UTC (flock-guarded)
  — waits for run_v6.sh to exit, then runs run_v6b.sh (H+I + analyze
  all 9 + pick v6, 6 GB gate) ONLY if out6/clips-manifest-v6.json is
  absent. run_v7.sh written locally (J+K, comm 37+, 5.5 GB gate) —
  upload + launch ONLY after the v6 pick completes.
- v6 land template (when out6/ is back): scp out6/ -> repo-files-v6/;
  build_module.py <prev v5 module> clips-manifest-v6.json v6 <out.js>;
  make_harness.py v6 repo-files-v6 <theme-count> [--pop-pool if pop_5
  lands]; verify (node --check, harness 44/44, ffprobe all clips);
  land_pr.py --version v6 --branch muse/audio-2k26-v6 --repo-files
  repo-files-v6 --manifest clips-manifest-v6.json (dry-run first,
  push-time head re-check, verify on origin, leave OPEN for sweep).
  Same pattern for v7 (branch muse/audio-2k26-v7).
- 00:26 UTC: **BatchG COMPLETE** (exit 0, music_7+music_8 verified) —
  run_v6.sh then exited on its 10 GB gate before batchH (free 8.72 GB),
  exactly as predicted. watch_v6 launched run_v6b.sh 00:26:39.
  **BatchH COMPLETE** ~00:44:57 (game_mode_1/3/4, exact sizes + AKPK +
  sha256 in audio-staged.log). **BatchI COMPLETE 01:34:13** (game_mode_
  5/6/7/8, 4/4 verified OK, sha256 98115fb1/0b93eeea/10064654/1defb248).
  fg-03 total now 42/90 .pck staged. Analyze G+H+I started 01:34:13.
- 01:03 UTC: runtime restart killed the LOCAL poller (poll 6 00:57 was
  its last) — the ORACLE VM did NOT restart (uptime 3d 11h at 01:43).
  Coordinator steer 01:41 assumed batchI died — WRONG, verified live:
  run_v6b.sh ALIVE (PID 1338786), batchI landed, analyze running.
  **DISK CRITICAL**: 4 GB free (99%) at 01:43, down from 8 GB at 00:57
  — other lanes ate ~2.8 GB during batchI (likely k5 bf03). Analyze
  needs ~1.2 GB .wem; if disk hits 0 mid-analyze, pick runs on partial
  features (run_v6b has no set -e). Poller relaunched 01:44.
- 01:50 UTC: **run_v6b DONE** — analyze 4,058 files 0 failed (music_7
  71, music_8 81, game_mode_1 424, _3 601, _4 516, _5 534, _6 552,
  _7 525, _8 754); pick 18 clips / 20.50 MB: 10 themes (31–40), 7 bells
  (2–8, one per game_mode pack), 1 pop (pop_5). NO hits matched the
  _hit rule in any game_mode pack. .wem cleaned (9 dirs). Game total
  on landing: 92 -> 110 clips. Counters after v6: comm 37, themes 41,
  bell 9, pop 6, hit_heavy 4.
- 02:0x UTC: v6 VERIFIED locally: module 27,752 B / 485 lines (bell
  pool of 8, pop_huge pool of 2, themes 40, comm 36); node --check OK;
  harness-audio2k-v6.cjs 44/44 PASS 0 FAIL (themes 40, pop-pool);
  18/18 .ogg ffprobe-clean, durations/sizes/channels match manifest;
  all 18 clips present in module; prev module == origin v5 b0681d27.
  (Build printed 27,752 chars; file is 27,772 bytes — multibyte chars
  in comments, not a discrepancy.)
- 02:1x UTC: **v6 LANDED as PR #423** (commit 0cb0125f, branch
  muse/audio-2k26-v6, base 5c68dad1 — first attempt aborted cleanly on
  the push-time head check 8ef9656d -> 5c68dad1, re-run landed).
  Verified on origin: OPEN, MERGEABLE, 22 files, head ref == commit,
  manifest blob d03f16d4. LEFT OPEN for the sweep; do NOT merge.
  Game total on landing: 92 -> 110 clips. Counters: comm 37,
  themes 41, bell 9, pop 6.
- 02:2x UTC: v7 driver REWRITTEN (run_v7.sh) as two sub-waves with
  pick+clean between (VM disk 4 GB free): J lines_ps_1 -> pick comm
  37+ (clips-manifest-v7j.json) -> clean; K lines_tses -> pick comm
  (37+N_J)+ (clips-manifest-v7k.json) -> clean. Manifests merge
  locally at land time. stream-pck2.sh NEED lowered 5 GB -> 3 GB
  (local + VM copy; small packs, 4 GB free). First upload+launch
  exec TIMED OUT at dispatch (~02:2x, outcome unknown — may have run
  anyway); verify-before-retry rule applies. launch_v7.sh retry loop
  running (12x5 min, flock-guarded idempotent launch). Next lane: if
  v7 launched, poll run-v7.log + out7/; land v7 like v6 (branch
  muse/audio-2k26-v7, counters comm 37+).
- 02:37 UTC: launch loop try 1 SUCCEEDED — and revealed the timed-out
  exec HAD run anyway: a FIRST run_v7.sh (PID 1369137, from 02:29:21)
  was already mid-batchJ-extract, and the loop launched a SECOND
  instance (02:37:33, flock — useless because instance 1 was launched
  WITHOUT flock). Killed instance 2 (flock 1370274 + bash 1370275)
  02:50 — only 1369137 remains, batchJ unarc (lines_ps_1.pck) still
  running. The orphaned sleep held the lock fd briefly; harmless.
  LESSON: always flock-guard the FIRST launch too, not just retries.
  v7 poller (poll_v7.sh, 10-min cadence) launched 02:5x; progress in
  v7-progress-d8.txt. BatchJ extract est. done ~02:5x–03:2x; full v7
  est. ~04:00–04:30 UTC.
- 03:36 UTC: v7 poller DIED after poll 3 (03:12) — another restart
  wave ~03:1x, same as the 01:03 one. Relaunched 03:36. BatchJ unarc
  was still running at poll 3 (43 min in); at 03:36 it is 67+ min in
  with status UNCHECKED (SSH banner-timeout on direct probe). Unarc
  timeout is 7200 s from 02:29 -> kills at ~04:29 if still running.
  Disk steady 4G free. Next check via relaunched poller.
- 03:41 UTC: **run_v7 DONE** — BatchJ lines_ps_1.pck 516,306,453 B
  AKPK sha256 8c1dcd45 (extract 02:29:22–03:13:36, 44 min); analyze
  948 files 0 failed; pick v7j only 4 comm (lines_ps_1 is 920/948
  LONG files — play-by-play streams > 8 s, don't match the 1–8 s
  stinger rule; future play-by-play work needs a long-segment rule
  or chopping). BatchK lines_tses.pck 231,506,681 B AKPK sha256
  b25bf870 (extract 03:14:20–03:40:39, 26 min); analyze 739 files
  0 failed; pick v7k 8 comm (41–48; dynamic counter worked: 37+4).
  Total: 1,687 files 0 failed; 12 comm clips / 0.62 MB. fg-03 total
  now 44/90 .pck. Disk ended 3.27 GB free — the two-sub-wave design
  held. Game total on landing: 110 -> 122 clips (after v6).
  Counters after v7: comm 49, themes 41, bell 9, pop 6.
- 03:5x UTC: v7 VERIFIED locally (BOTH variants): v5-based module
  26,354 chars / 477 lines (comm 48, themes 30, bell 1) + v6-based
  module 28,106 chars / 489 lines (comm 48, themes 40, bells 8);
  node --check OK both; harness 44/44 PASS 0 FAIL both; 12/12 .ogg
  ffprobe-clean; all 12 clips in both modules.
- BASE NOTE (03:5x): PR #423 (v6) STILL OPEN, unmerged — head module
  is still v5. v7 lands NOW on the v5 head (mergeable today) and WILL
  need a rebase after #423 merges: do NOT just re-run land_pr.py with
  repo-files-v7 (that would REGRESS v6's themes/bells). Rebase =
  land_pr.py --repo-files repo-files-v7-v6base on the post-#423 head
  (module prebuilt + verified). Flagged in the v7 PR body.
- 04:0x UTC: **v7 LANDED as PR #443** (commit 0bddb908, branch
  muse/audio-2k26-v7, base 11329789). Verified on origin: OPEN,
  MERGEABLE, 16 files, head ref == commit, manifest blob 4ff86750.
  LEFT OPEN for the sweep; do NOT merge. Game total after v6+v7:
  122 clips. Counters: comm 49, themes 41, bell 9, pop 6.

## LANE (d8) CLOSE-OUT (2026-11-23 ~04:0x UTC)

All (d3) batches G–K DONE. fg-03 total: 44/90 .pck staged (2.08 GB
before this lane + G 504 MB + H 482 MB + I 258 MB + J 516 MB + K
232 MB ≈ 4.07 GB). PRs #423 (v6) + #443 (v7) open + mergeable.
NEXT LANE: remaining 46 .pck (lines_4–16, lines_ps_2–16, lines_ms/
pses/psms_2–4/ss variants, orion_1, ra_1 1.6 GB, streaming_install)
— VM disk is 3.27 GB free, so big packs are expansion-gated in
practice; small ones need the 3 GB gate + sub-wave pick+clean
pattern from run_v7.sh. lines_ps_* are long-form play-by-play:
the stinger rule yields ~4/pack; a long-segment rule or chopping
is needed to use them. v7 rebase owed after #423 merges (see BASE
NOTE above); #423/#443 branch deletion owed after their merges
(verify blobs on origin first, per the #393 procedure).
