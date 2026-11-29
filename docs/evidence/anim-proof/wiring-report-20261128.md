# D2 REPORT — successor proof lane, Bannon wiring lane (PR #631)

- Lane: D2 (successor to D, agent 88b8548d). Session 4bd83a4e. Reports directly to the parent.
- Date: Sat 2026-11-28, 09:18–12:04 UTC (03:18–06:04 CST).
- Status: **COMPLETE — with a documented inability.** Beat (a) ran and is staged (commit 4970972).
  Beat (b) was attempted twice (ab21, ab22) and could NOT complete under the box's load — the
  inability is documented here with exact measurements, per the brief's two-attempt rule. The
  updated PROOF-RESULTS.md (with the §3 correction + the beat (b) inability) is staged to PR #631
  (see §6). This is the final report — not an interim status.

## What D2 delivered

1. **ab19 beat (a) — COMPLETED, exit 0, 0 page errors.** 33 min, 763 S rows, 762 X rows, 378 frames.
   State machine down → getup → idle TWICE (kd1 fr 0→39→62→280→368; kd2 settled idle fr 734).
   Hips rise 0.037 → 0.934 m. **But NO get-up clip ever played in ab19** (afx/k26 null in every row,
   lastGetup {up:false, pick:null} both times, ANIMFIX plays 0 / getups 0, K26 loads 477 failed 475).
2. **CORRECTION (verified 10:41 UTC, parent-verified): the clip files are NOT missing.** The 475/477
   404s were a QUOTA-WALL artifact — serve-gh 404s a cache-miss file when it cannot write the cache
   with the wall closed. The decoded idle clip A55F81B6E80E4928.json EXISTS on wiring/role-map-load-451
   (809,332 B, sha c4440be6...) AND identically on lane2/convert-role-map-451 (#628). Decoded dir
   ≥1000 files, retargeted dir ≥1000 files. The same curls return 200 with the wall open. A pre-warm
   fetched all 126 beat-(b) clips (126/126, 0 fail). **Beat (a) deserves a RE-RUN with the wall open**
   — its get-up should now play on a real clip. The original "stage the decoded 451 / switch the
   loader" fix options are MOOT (the clips are already on the branch). Full detail: PROOF-RESULTS.md §3.
3. **The wiring LOADS** (final info.wiring dump): role map live 451 clips / 18 roles (fetched
   09:56:18Z), afxRoleMap loaded 451, getupN 38 / kdN 21 / rlN 18 / giN 22 / liN 14, PAIR full API,
   CORNER v1.0.0 geometry correct, ANIMFIX v1.5.0 live (stats() works, depopClamped 1623,
   downRelabeled 2). The wiring is in the game; the ab19 clip loads failed only because the wall
   was closed.
4. **Own-eyes check done** (4 frames viewed, fr 62/150/300/368): scene renders (mean luminance ~54,
   ring/crowd/BANNON logo visible), body goes horizontal → upright, consistent with the data. Too
   low-res/dark at 480x270 overhead to judge the get-up pose — and no clip is visible because none
   played. Honest limit recorded in PROOF-RESULTS.md.
5. **Evidence mp4 built + ffprobe-verified**: wiring-beat-a.mp4, 480x270, 15 fps, 25.2 s, 378 frames,
   1,818,486 B + 3 contact sheets (corrected 400x225 crop — the script's 400x300 crop fails on
   480x270 frames; FIXED in harness/make_evidence_wiring.sh 10:41 UTC).
6. **PROOF-RESULTS.md written + updated** (26,153 B): beat (a) results, the §3 correction, the
   beat (b) documented inability (§6), driver notes (R24/R25/R26). Staged to PR #631 (see §6).
7. **STAGED to PR #631 — beat (a): commit 49709729900e03f19123e1a85a8b185f9383c719** (6 files, all
   blobs verified by size+sha from the branch; staged PROOF-RESULTS.md byte-identical to local;
   staged mp4 read back from GitHub and ffprobe'd: 480x270, 15 fps, 25.2 s, 378 frames — matches).
   PR #631 was then: OPEN, head 49709729, base lane2/convert-role-map-451, 5 commits, 26 files.
   NOT merged (owner's call). The beat (b) update is staged as a second commit (see §6).

## Beat (b) — corner lean: DOCUMENTED INABILITY (two attempts, both blocked by contention)

### ab20 — killed by VM restart #21 (no beat data)
- R24+R25, beats b, 480x270. First launch failed (exit 1): /usr/bin/google-chrome was wiped by a
  restart — fixed by CHROME=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome (the
  documented PROOF-PLAN path). Relaunched 11:03:45 UTC. Boot fast, gate R24 fired (poll 16/120),
  restore completed — then restart #21 hit ~11:14 UTC, killing the driver + server and wiping
  /var/tmp. /var/tmp/bannon-proof-ab20/ is GONE (no beat data existed yet — 0 frames). Server
  restarted 11:15 UTC (proc_d81974f3d41d, curl 200, cache 128 clips intact).

### ab21 — killed by D2 (too slow; produced R26)
- R24+R25, beats b, 480x270, OUT=runs/wiring-20261128-ab21/ (on /home). Launched 11:16:30 UTC.
  Boot: menu 24s, fight 47s, models 71s. Gate R24 fired (poll 14/120). Restore completed
  ("738s bricks parsed"). Marks: idle@fr0 (1179s), calib@fr58 (1366s) — then NOTHING for 15 min.
  Cause: the corner approach (approachAbs walk) took 15+ min and never finished — each step is an
  ev() at 30-90s under contention (the render Blender relaunched after restart #21 and is ACTIVELY
  rendering 025_tight; ab19's Blender had been stuck/idle, so ab19 was ~4x faster). Frame only 58
  after ~12 min of beats (~12s/frame vs ab19's 2.6s/frame). 62 frames lost (wall closed). 0 samples
  saved. Killed at ~27 min (SIGTERM): at that pace the 600-900-frame beat needed 2-3 hours.
  Record: runs/wiring-20261128-ab21/ (4 frames, run.log 600 B).

### ab22 — aborted by the driver (exit 2: page unresponsive)
- R24+R25+R26, beats b, 480x270, OUT=/var/tmp/bannon-proof-ab22. Launched 11:45 UTC. Boot fast
  (menu 4s, fight 39s, models 57s). Gate R24 fired (poll 15/120). Restore completed ("750s bricks
  parsed", target survived). LOAD null (EV-TIMEOUT #1). Then EV-TIMEOUT #2, #3, #4, #5 — FIVE
  CONSECUTIVE evaluate timeouts (7.5 min of unresponsive page) — the driver aborted itself
  ("EV-TIMEOUT-x5 — page unresponsive, aborting") at 20 min runtime (1205s). NO marks at all.
  0 frames, no samples. The R26 teleport was never reached.
  Record: runs/wiring-20261128-ab22/ (run.log 759 B, load-signals.json null, frames/ empty).

### Root cause — the box is saturated by other lanes (measured 12:04 UTC)
- Load average **16.50 / 11.76 / 9.06** (1.5 shared CPUs — ~11x overload). Memory is FINE
  (4.6Gi available) — this is CPU contention, not memory.
- Top CPU: LIBRA lane's Chrome GPU process **33.9%** + renderer **10.4%** + headless Chrome **1.7%**
  (~46% total), a LIBRA/ONBS Node test (node_logic_test16.mjs) **19.2%**, hatch daemon 22.4%,
  render Blender (025_tight) only **5.9%** (75/287 frames). The LIBRA/ONBS lane is the biggest hog,
  not the render lane. The page's main thread cannot answer CDP evaluates within 90s under that
  load, so ev() times out 5x consecutively and the driver aborts. ab19 completed because its Blender
  was stuck/idle AND the LIBRA lane was not running a Chrome+Node test at that moment.
- The wall was OPEN at 12:04 — the wall is NOT the cause of ab22's abort (ab22's OUT was on /var/tmp).

### What unblocks beat (b)
- Run it when the box is QUIET: the LIBRA/ONBS lane finished (its Chrome + Node test gone), the
  render lane finished or paused (025_tight done). Or the parent pauses competing lanes for a proof
  window. Do NOT run it while the load is >~5. Use the R26 driver (teleport, on /home) + the warm
  cache (128 decoded clips). The server :8765 is UP (200, proc_d81974f3d41d) — reuse it.
- The walk-into-corner ENTRY path (approachAbs) was not tested (R26 teleports instead). Follow-up:
  test it in a low-contention window, or accept the teleport as the proof method.

## Driver hardening delivered (D2)

- **R24 — gate wall-clock bound (8 min) + warn+proceed.** PROVEN in ab18 (poll 15/120), ab19
  (poll 13/120), ab20 (poll 16/120), ab21 (poll 14/120), ab22 (poll 15/120) — all five sessions
  were saved by it. Merged into harness/wiring-proof.cjs on /home.
- **R25 — crash detector (exit 6 after 3 consecutive target-crash errors).** Added after ab18's
  target crash left the driver spinning 400+ EVALERRs. MERGED into /home 10:41 UTC (node --check OK).
- **R26 — teleport into/out of the corner instead of approachAbs walk (D2, 11:45 UTC).** ab21's
  approachAbs walk took 15+ min under contention. corner_approach + corner_approach2 now teleport P1
  to (3.18, 2.18) (just inside the trap, within approachAbs's ±0.08 tolerance); corner_exit teleports
  P1 to (0,0). The trap/lean/hold proof is position-based; the lean/slump/down/getup steps are
  unchanged. MERGED into /home 12:04 UTC (node --check OK; drivers identical).
- **ab17's silent death, closed:** died at gate poll 96/120, no error, polls averaging ~10s (on track
  to finish ~07:44). The 09:13 UTC restart is NOT the killer (log stopped 07:40). Exact killer unknown
  from surviving evidence; ab18's crash is the closest known cause. Recorded, not chased — ab18/ab19
  supersede it.
- **CHROME binary (ab20 lesson):** /usr/bin/google-chrome was wiped by a VM restart/replacement.
  Launch with CHROME=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome. Do NOT edit
  the driver's executablePath — the CHROME env override is the documented path.

## What was NOT run

- Beat (c) tie-up/grapple, run 2 (c+r via SCEN='r4'), idle/walk auditions, r4 regression: NOT RUN.
  They need the same decoded clip files — which now EXIST on the branch and are cached (128 clips)
  — so they are no longer blocked on a clip fix. They are blocked on the same contention that
  stopped beat (b) (§6). Run them in the quiet-box window, after beat (b) (and after beat (a)'s
  re-run, which should now play the get-up clip).
- Beat (a) re-run: OWED (ab19's "no clip played" was a wall artifact). Re-run with the wall open
  + the warm cache; expect the get-up clip to load (getup hash in afx/k26, lastGetup.up true).

## Files

Staged to PR #631 (branch wiring/role-map-load-451):
- Beat (a), commit 49709729: docs/evidence/anim-proof/wiring-proof-results-20261128.md
  (blob 80a782b0, 15,041 B — SUPERSEDED by the updated version below),
  wiring-beat-a-20261128.mp4 (blob 0d23bc8a, 1,818,486 B), wiring-ab19-samples.json
  (blob e361600b, 1,426,471 B), wiring-beat-a_sheet_00_idle.jpg (blob ced1f067, 93,152 B),
  wiring-beat-a_sheet_01_knockdown1.jpg (blob d2e04391, 80,785 B),
  wiring-beat-a_sheet_02_knockdown2.jpg (blob 43f44423, 76,799 B).
- Beat (b) update, commit b33e6af23442ccecc0c2bead82c761f5e83ce16a (4 files, all blobs verified by
  size+sha from the branch): docs/evidence/anim-proof/wiring-proof-results-20261128.md
  (blob cee8affd, 26,153 B — updated PROOF-RESULTS.md, supersedes blob 80a782b0 from 4970972),
  wiring-report-20261128.md (this file — re-staged in the follow-up commit below with the
  filled-in staging details), wiring-ab21-run.log (blob ede764a2, 600 B — partial, wall-closed
  writes lost; full lines quoted in PROOF-RESULTS.md §6), wiring-ab22-run.log (blob 6c56ae61,
  759 B — complete, the abort record).
- Follow-up commit (this REPORT.md, filled-in version): staged after b33e6af2 — see the PR head
  (the commit that stages this file supersedes blob 596fba4d).

On /home (staging/d-proof/):
- harness/wiring-proof.cjs — R24+R25+R26 driver (node --check OK).
- harness/make_evidence_wiring.sh — contact-sheet crop fixed (400x225).
- CHECKPOINT.md — current through ab22 (ab21 kill + R26 + ab22 abort + load measurements).
- PROOF-RESULTS.md (26,153 B) — updated with the beat (b) inability + §3 correction.
- runs/wiring-20261128-ab18/ (run.log 472 lines), -ab19/ (378 frames, samples.json 1,426,471 B,
  evidence mp4 + 3 sheets), -ab20/ (LOST — restart #21 wiped /var/tmp), -ab21/ (4 frames, run.log
  600 B), -ab22/ (run.log 759 B, load-signals.json null, frames/ empty).
- bannon-proof-ab22-BRIDGE-NOTE.md — the ab21-kill / R26 / ab22-launch record.

## State at hand-off (12:04 UTC)

- Server :8765 UP (session proc_d81974f3d41d, PIDs 1772/1773, REF=wiring/role-map-load-451,
  cache 206M + 128 decoded clips). Do NOT kill it — the next proof run needs it and the cache is warm.
- No wiring-proof driver running (ab22 aborted exit 2; ab21 killed). No duplicate driver.
- Render lane UNTOUCHED (pairs nurse alive, 025_tight 75/287; D2 never touched it). The LIBRA/ONBS
  lane (Chrome + Node test, ~65% CPU) is the main contention source — D2 never touched it either.
- Wall OPEN (probe OK 12:04 UTC). df: 124G/150G, 26G free, 84%. Load 16.5/11.8/9.1.
- PR #631: OPEN, head b33e6af2 (beat (b) update) + the follow-up commit staging this REPORT.md
  (filled-in version). 6 commits, 29 files, mergeable. Merge is Real's call — and it should NOT
  merge before beat (a)'s re-run + beat (b) prove the wired clips (the PR body already says
  do-not-merge-before-proof).

## Bottom line for the owner

The wiring is IN the game and LOADS — role map 451, ANIMFIX 1.5.0, PAIR, CORNER, all live. The clip
FILES are also there (on the wiring branch, via #628) — the ab19 "no clip played" was a closed-wall
artifact, not missing files, and beat (a) deserves a re-run with the wall open to prove the wired
get-up on a real clip.

Beat (b) (corner lean) could not be proven today — not because the wiring is wrong, but because the
box is too loaded to run the proof (a LIBRA lane's Chrome + Node test are using most of the CPU, and
the page stops answering). Two attempts (ab21 too slow, ab22 page unresponsive), both documented
with exact numbers. The next run needs a QUIET box — when the other lanes finish, or when you pause
them for a proof window. The driver (R26 teleport) and the clip cache (128 clips) are ready for that
run, and the server is still up. Once beat (b) lands in a quiet window, beat (a)'s re-run, beat (c),
run 2, the auditions, and the r4 regression follow in the same window.
