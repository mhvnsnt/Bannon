# PROOF-RESULTS — Bannon wiring lane, beat (a) knocked-down → get-up + beat (b) corner lean

- Date: 2026-11-28 (runs ab18/ab19 09:21–10:10 UTC; ab20/ab21/ab22 10:41–12:04 UTC). Lane D2 (successor proof lane).
- Branch: wiring/role-map-load-451 @ b3ee994b (PR #631 OPEN, base lane2/convert-role-map-451).
- Vehicle: ANIMFIX harness + headless playable build (harness/wiring-proof.cjs, Node + playwright-core +
  cached Chromium 1255, SwiftShader), served locally on :8765 (serve-gh.cjs, REF=wiring/role-map-load-451).
  STING (2K) vs VIPER (Mixamo), --scenario wiring, 480x270. All numbers below come ONLY from
  samples.json / run.log / frames I inspected — never invented, never a lane PASS.

## HEADLINE — read this first

**Beat (a) ran cleanly and the wiring LOADS, but no get-up clip played in that run — because the K26
clip loads 404'd (475 of 477 failed). CORRECTION (verified 10:41 UTC, parent-verified): the clip files
are NOT missing — they EXIST on the wiring branch. The 404s were a QUOTA-WALL artifact: serve-gh 404s
a cache-miss file when it cannot write the cache with the wall closed. The same curls return 200 with
the wall open, and a pre-warm fetched all 126 beat-(b) clips (126/126). Beat (a) therefore deserves a
RE-RUN with the wall open — its get-up should now play on a real clip. See §3 (corrected).**

**Beat (b) (corner lean) was attempted TWICE (ab21, ab22) and could NOT complete — a DOCUMENTED
INABILITY, not a wiring failure.** ab21 was killed by D2 (too slow: the corner approach took 15+ min
under contention). ab22 aborted itself (exit 2: the page went unresponsive — 5 consecutive evaluate
timeouts). Root cause, measured: the box is SATURATED by other lanes (load average 16.5 on 1.5 shared
CPUs — a LIBRA lane's Chrome + Node test alone use ~65% CPU). The page's main thread cannot answer
CDP evaluates within 90s under that load. The next lane should run beat (b) when the box is QUIET.
See §6. The R26 driver (teleport, ready on /home) + the warm clip cache (128 decoded clips) are in
place for that run.

The state machine works (beat (a): down → getup → idle, hips rise 0.04 → 0.93 m), the role map is
live (451 clips), ANIMFIX v1.5.0 / PAIR / CORNER are all live in the page. **Beat (a) does NOT yet
prove the wired get-up** (no clip played in ab19 — wall artifact, re-run owed). **Beat (b) is NOT
proven** (two attempts, both blocked by contention — see §6).

## 1. Runs

### ab18 — FAILED (target crash at pump release; the run that produced R25)
- R24 driver, beats a, 480x270, OUT=/var/tmp/bannon-proof-ab18 (wall closed, /home launch failed at
  startup: ENOENT on mkdir — quota/overlay interaction under EDQUOT).
- R24 gate WORKED: 8-min wall-clock bound fired at poll 15/120, proceeded. Restore logged
  "RENDER RESTORED: null" (evaluate timed out — first trouble sign), BODY/CANVAS SHOWN, PUMP RELEASED,
  "731s bricks parsed".
- Then the Chromium target CRASHED immediately after pump release: first "EVALERR page.evaluate:
  Target crashed", LOAD null, and the driver spun 400+ EVALERRs (marks: idle-only; S rows 0, X rows 0,
  frames 0) because ev() never counted a crash as a timeout. Killed by D2 09:37 UTC.
  Likely cause: renderer OOM-killed at the resume spike while 4 wedged Blenders were alive (the
  disk-space-guardian has since SIGTERMed them; dmesg shows no OOM lines, so this is inference).
- Record: runs/wiring-20261128-ab18/ (run.log 472 lines, load-signals.json = null,
  samples.partial.json idle-only).

### ab19 — COMPLETED, exit 0 (the run beat (a) is based on)
- R24+R25 driver (from /var/tmp/bannon-proof-driver — R25 merged into /home 10:41 UTC), beats a,
  480x270, OUT=/var/tmp/bannon-proof-ab19. Tracked session proc_784308da380d. 33 min wall
  (09:39–10:12 UTC), inside the 51-min cap. **0 page errors.**
- Boot: menu 2s, startFight 22s, fight 40s, models bound 51s, samplers true/true.
- Gate: poll 12 logged, R24 bound fired at poll 13/120 (8 min), "GATE-WARN bricks not all present"
  — proceeded per design. Restore again logged "RENDER RESTORED: null" (45s evaluate timeout) but
  BODY/CANVAS SHOWN and PUMP RELEASED followed, "755s bricks parsed" — **the target survived the
  pump release this time** (box lighter: 4 wedged Blenders gone).
- LOAD timed out (EV-TIMEOUT #1, 90s) → load-signals.json = null. Two more spaced evaluate timeouts
  (#2, #3) in the beats — never 5 consecutive, so no abort. R25's crash detector never fired (no crash).
- Marks: idle@fr2, knockdown1@fr36, knockdown2@fr392. S rows 763, X rows 762, frames 378.
  "1905s done frames 763 imgs 378 errs 0".

### ab20 — KILLED by VM restart #21 (no beat data; superseded by ab21)
- R24+R25 driver, beats b, 480x270, OUT=/var/tmp/bannon-proof-ab20 (wall closed at launch).
  First launch failed at startup (exit 1): /usr/bin/google-chrome was wiped by a restart — fixed by
  CHROME=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome (the documented PROOF-PLAN
  path; do NOT edit the driver's executablePath). Relaunched 11:03:45 UTC (proc_b768773aa67e).
  Boot fast (menu 1s, fight 40s, models 43s, samplers true/true). Gate: poll 12/120, R24 fired at
  poll 16/120. Restore: RENDER RESTORED null, BODY/CANVAS SHOWN, PUMP RELEASED — then restart #21 hit
  ~11:14 UTC, killing the driver + server and wiping /var/tmp. /var/tmp/bannon-proof-ab20/ is GONE.
  Loss is small (no beat data existed yet — 0 frames, gate/restore only; the lines are in the
  checkpoint). Server restarted 11:15 UTC (proc_d81974f3d41d, curl 200, cache 128 clips intact).

### ab21 — KILLED by D2 (too slow; the run that produced R26)
- R24+R25 driver, beats b, 480x270, OUT=runs/wiring-20261128-ab21/ (on /home — wall open at launch).
  Launched 11:16:30 UTC (proc_186a0c161a7b). Boot: menu 24s, fight 47s, models 71s, samplers true/true.
  Gate: poll 12/120, R24 fired at poll 14/120. Restore: RENDER RESTORED null, BODY/CANVAS SHOWN,
  PUMP RELEASED, "738s bricks parsed" (target survived). LOAD null (EV-TIMEOUT #1). EV-TIMEOUTs #2/#3
  spaced. Marks: idle@fr0 (1179s), calib@fr58 (1366s) — then NOTHING for 15 min.
- Cause: the corner approach (approachAbs walk (2.2,1.4)→(3.16,2.16)) never finished. Each approachAbs
  step is an ev() taking 30-90s under contention (the render Blender relaunched after restart #21 and
  is ACTIVELY rendering 025_tight; ab19's Blender had been stuck/idle, so ab19 was ~4x faster). Frame
  only 58 after ~12 min of beats (~12s/frame vs ab19's 2.6s/frame). 62 frames lost to disk errors
  (wall closed again ~11:28). 0 samples saved (wall closed). Killed by D2 at ~27 min (SIGTERM) — at
  that pace the 600-900-frame corner beat needed 2-3 hours and could not finish in the 51-min cap.
- Record: runs/wiring-20261128-ab21/ (4 frames, run.log 600 B — the wall flickered open briefly at
  ~11:42). The full log lines are in D2's poll outputs / the checkpoint.

### ab22 — ABORTED by the driver (exit 2: page unresponsive)
- R24+R25+R26 driver, beats b, 480x270, OUT=/var/tmp/bannon-proof-ab22 (wall closed at launch).
  Launched 11:45 UTC (proc_f5dc5d111f23). Boot fast (menu 4s, fight 39s, models 57s, samplers true/true).
  Gate: poll 12/120, R24 fired at poll 15/120. Restore: RENDER RESTORED null, BODY/CANVAS SHOWN,
  PUMP RELEASED, "750s bricks parsed" (target survived). LOAD null (EV-TIMEOUT #1).
- Then EV-TIMEOUT #2, #3, #4, #5 — FIVE CONSECUTIVE evaluate timeouts (7.5 min of unresponsive page)
  — the driver ABORTED itself (exit 2, "EV-TIMEOUT-x5 — page unresponsive, aborting") at 20 min
  runtime (1205s). NO marks at all (not even the idle baseline). 0 frames, no samples. The R26
  teleport was never reached (the abort happened in the idle/calib marks, before corner_setup).
- Record: runs/wiring-20261128-ab22/ (run.log 759 B, load-signals.json null, frames/ empty) — copied
  from /var/tmp 12:04 UTC.

## 2. Beat (a) — knocked-down → get-up (TWO knockdowns, same result both times)

### State sequences (from samples.json S rows — the engine state machine)
- Knockdown 1: idle (fr 0) → falling (fr 39) → down (fr 62) → getup (fr 280) → idle (fr 368).
- Knockdown 2: down → getup → idle, settled idle at fr 734. (Same pattern; S rows confirm.)
- The state machine DOES run the full down → getup → idle chain, twice.

### Hips height (S rows, J_Hips world Y, knockdown-1 window fr 36–368)
- Min 0.037 m (lying flat) → max 0.934 m (standing). The rise magnitude matches the role-map
  get-up expectation (~0.13 → ~0.90 m) — **but it is the engine's built-in recovery, not a clip**
  (see below). At the settled-idle frame (fr 368) hips Y reads 0.171 m — the sample lands on the
  getup→idle transition frame; the max 0.934 m in the window is the standing height actually reached.

### Get-up clip: NONE in ab19 — this is the finding (but see the §3 correction: the clips exist)
- knockdown1 afx: `{"gf":null,"gh":null,"last":{"up":false,"pick":null}}`
- knockdown2 afx: identical — `{"gf":null,"gh":null,"last":{"up":false,"pick":null}}`
- afx/k26 hash: **null in ALL 763 S rows and ALL 762 X rows** — not one frame shows a clip hash.
- ANIMFIX stats (final info dump): `plays: 0, handoffs: 0, getups: 0, mode: [null, null],
  react.binds: {} (empty), mixReact.ready: false, lastGetup: {up:false, pick:null}`.
- K26 stats: `played: 0, frames: 0, tracksBound: 0, loads: 477, failed: 475, lastErr: "HTTP 404
  A55F81B6E80E4928" (the idle hash), lastHash: null`.
- COMBAT stats: positionsBound 10, mocap flags true (powerbomb/chokeslam/suplex), wired2K26 true —
  but `pinsFired: 0, reversalsPlayed: 0, reactionsPlayed: 0, playCalls: 0, poolSize: 150`.
- Verdict: **the get-up happened (state + hips prove it) but no role-map get-up clip was picked or
  played in ab19.** Beat (a) does NOT prove the wired get-up from ab19 alone. The PASS bar in
  PROOF-PLAN §6.2 ("the body visibly rises on a clip — NOT T-pose, NOT collapse, NOT ragdoll sliding")
  is NOT met as a clip proof from ab19: the body rises, but on no clip. **BUT the §3 correction
  changes why: the clips were never missing — the loads failed because the wall was closed. A re-run
  with the wall open should play the get-up clip. That re-run is owed (see §5).**

### What IS live (final info.wiring dump — the wiring loads correctly)
- Role map: `source "live: assets/moves/2k26/role-map.json", format bannon-role-map/1, roles 18,
  clips 451, live: true, fetched_at 2026-11-28T09:56:18Z, fetch_error: null`.
- afxRoleMap: `loaded: true, roles 18, clips 451, live: true`.
- getupN 38, kdN 21, rlN 18, giN 22, liN 14 — all role counts match the role map.
- PAIR: full API present (isLocked, pairOf, releasePhaseFor, sampleTrack, jOffsetToWorld,
  dockOffset, resolvePair, pairFromStaging, snapToDock, unlockPair, tick, selfTest, disable).
- CORNER: version 1.0.0, geometry correct (halfX 3.2, halfZ 2.2, corners ±3.05/±2.05),
  knocked_down 21, lying_idle 14, enters/releases/slumpToDown all 0 (beat (b) not yet proven — see §6).
- ANIMFIX v1.5.0 live: stats() works, f._afx attached (getupFace/getupHash explicitly null, not
  missing), depopClamped 1623, depopChainHits 2433, downRelabeled 2 (the two knockdowns), sinkLifted 7.
- Note on `excludedPresent: true`: the turnbuckle_climb raw list contains A55F84B6E80E4E41. That is
  EXPECTED — the driver's check reads BANNON_ROLEMAP.list (raw); the exclusion is applied
  ANIMFIX-side (ANIMFIX.js line 149, coordinator-verified). It is not a defect. An ANIMFIX-side
  runtime check of the filtered list is still owed (not yet done).

## 3. Root cause (CORRECTED 10:41 UTC) — the 404s were a QUOTA-WALL artifact, NOT missing files

**This section as originally written (§3 in the ab19 staging) was WRONG. The correction below
supersedes it (verified by D2 via the contents API + live curls, parent-verified ~04:51 CST).**

- The K26 loader requests decoded-bank files: `CLIP_DIR = 'assets/moves/2k26/clips-animit'`,
  URL `CLIP_DIR + '/' + hash + '.json'`, served from REF=wiring/role-map-load-451.
- **What ab19 saw (wall CLOSED, 10:12 UTC):** `assets/moves/2k26/clips-animit/A55F81B6E80E4928.json`
  (idle hash) → **404**; the retargeted path → **404**; K26 loads 477, failed 475. The server cache
  held exactly ONE decoded clip (`clips-animit/17926A6CD2694320.json`).
- **What the branch actually holds (verified 10:41 UTC, wall OPEN, via the contents API —
  authoritative, bypasses the server):** `assets/moves/2k26/clips-animit/A55F81B6E80E4928.json`
  EXISTS on wiring/role-map-load-451 (**809,332 B, sha c4440be6ed6716ce27af3543152ae9f032445c35**)
  AND identically on lane2/convert-role-map-451 (#628). The decoded dir holds ≥1000 files and the
  retargeted dir ≥1000 files (the API paginates at 1000). Main holds 0 decoded clips (post-#600 —
  #600 merged 06:13:06Z with 0 files vs base, so it added nothing).
- **The mechanism:** serve-gh.cjs 404s a cache-miss file when it cannot write the cache (R15: "a
  flicker now 404s that one file instead of crashing the server"). During ab19 the wall was CLOSED,
  so every cache-miss clip fetch 404'd — the game's 475/477 failures AND D2's live curl 404s were
  that artifact, not missing files. With the wall OPEN (10:41 UTC), the SAME curls return **200**
  for both the decoded AND the retargeted idle — and the server cache now holds A55F81B6E80E4928.json.
- **Pre-warm proof (11:13 UTC):** a wall-aware pre-warm fetched all 126 beat-(b) clip files from
  the wiring branch — **OK=126 FAIL=0, 0 still missing**. The server cache now holds 128 decoded
  clips (2 + 126). The clips were always on the branch (via lane2's branch, #628, which is the
  wiring branch's base).
- **Consequence chain (corrected):** clip files exist on the branch → but the wall was closed during
  ab19 → server 404'd every cache-miss fetch → K26 loads 475/477 failed → tracksBound 0 →
  react.binds {} → mixReact.ready false → plays 0 / getups 0 → no afx/k26 hash ever → the get-up
  ran on the engine's built-in recovery instead of a role-map clip. **The wiring is fine; the
  ab19 run happened during a closed wall. The fix is NOT staging clips or switching the loader —
  it is re-running the beats with the wall OPEN (and the cache pre-warmed).**
- The original §3 claim ("the decoded bank was never staged to Bannon") is WITHDRAWN. The two fix
  options in the original §5 (stage the decoded 451 / switch the loader to the retargeted bank) are
  MOOT — the decoded clips are already on the wiring branch. What is needed instead is a re-run
  under open-wall + quiet-box conditions (see §5/§6).

## 4. Own-eyes — frames (ab19, 480x270, overhead follow-cam)

Frames viewed: fr 62 (falling), fr 150 (down), fr 300 (getup), fr 368 (settled idle).
Mean luminance ~54 (not black — the scene renders: ring mat, ropes, red BANNON logo, crowd visible).
- fr 62: yellow/green figure horizontal near centre-left, Viper at the bottom edge.
- fr 150: same figure lying flat/horizontal on the mat (down).
- fr 300: figure rising/crouched near the BANNON logo (getup in progress).
- fr 368: figure upright near centre-right (idle).
Honest limit: at 480x270 from this high overhead angle the fighters are small and the images dark;
I can see a body go horizontal → upright, consistent with the samples data, but I CANNOT
independently judge the get-up pose quality from these frames — and no clip is visible because none
played. The mp4 (below) is the watchable record; the samples are the measurement record.
- Evidence video: `evidence/wiring-beat-a.mp4` — 480x270, 15 fps, 25.2 s, 378 frames, 1,818,486 B
  (ffprobe-verified; gamma 1.35 brightened for the dark arena).
- Contact sheets: `evidence/wiring-beat-a_sheet_00_idle.jpg` (fr 2–34),
  `wiring-beat-a_sheet_01_knockdown1.jpg` (fr 36–390, full knockdown + getup),
  `wiring-beat-a_sheet_02_knockdown2.jpg` (fr 392–450 only — the sheet script caps the last mark's
  window at +60 frames; the full knockdown2 getup is in the mp4, fr ~560–734).

## 5. What is NOT proven / not run — and what unblocks it

- **Beat (a) re-run: OWED.** ab19's "no clip played" was a wall artifact (§3). Re-run beat (a) with
  the wall OPEN (cache pre-warmed — 128 decoded clips already cached) and the get-up clip should
  load and play (getup hash in afx/k26, lastGetup.up true with a pick). That re-run is what would
  prove the wired get-up. Do it in the same quiet-box window as beat (b) (see §6).
- **Beat (b) corner lean: ATTEMPTED TWICE, documented inability (§6).** Not proven. The next lane
  runs it when the box is quiet, with the R26 driver (teleport) + the warm cache.
- Beat (c) tie-up/grapple connect, run 2 (c+r via SCEN='r4'), idle/walk auditions, r4 regression
  check: NOT RUN. They need the same decoded clip files — which now EXIST on the branch (and are
  cached) — so they are no longer blocked on a clip fix. They are blocked on the same contention
  that stopped beat (b) (§6). Run them in the quiet-box window, after beat (b).
- The walk-into-corner ENTRY path (approachAbs walk) was not tested in ab22 (R26 teleports instead).
  It is a follow-up: test it in a low-contention window, or accept the teleport as the proof method
  (the trap/lean/hold is position-based; the walk is setup, not the proof bar).

## 6. Beat (b) — corner lean (DOCUMENTED INABILITY, two attempts)

### What beat (b) was supposed to prove (PROOF-PLAN §6.2)
Corner lean locked: teleport P1 to the corner, enter cornerLean, hold ≥3s game time, measure the
back-to-pad distance every sampled frame (min/mean/max + frames) + the lean clip hash. PASS bar: the
lean clip plays with the back HELD against the pad. The driver records cornerLean state + the lean
clip hash (afx) + the back-to-pad distance (X samples, f._corner) + CORNER.status() enters/releases.

### Attempt 1 — ab21 (killed by D2, too slow)
- 27 min runtime, marks idle@fr0 + calib@fr58 only. The corner approach (approachAbs walk) took 15+
  min and never finished — each step is an ev() at 30-90s under contention. Frame only 58 after ~12
  min of beats (~12s/frame vs ab19's 2.6s/frame). 62 frames lost (wall closed). 0 samples saved.
  Killed at 27 min: at that pace the 600-900-frame beat needed 2-3 hours, not finishable in the cap.
- This attempt produced R26 (teleport instead of walk).

### Attempt 2 — ab22 (aborted by the driver, page unresponsive)
- 20 min runtime (1205s), exit 2. Boot fast, gate R24 fired (poll 15/120), restore completed
  ("750s bricks parsed", target survived), LOAD null (EV-TIMEOUT #1). Then EV-TIMEOUT #2, #3, #4, #5
  — five CONSECUTIVE evaluate timeouts (7.5 min of unresponsive page) — the driver aborted itself
  ("EV-TIMEOUT-x5 — page unresponsive, aborting"). NO marks at all (not even the idle baseline).
  0 frames, no samples. The R26 teleport was never reached.
- Record: runs/wiring-20261128-ab22/ (run.log 759 B, load-signals.json null, frames/ empty).

### Root cause — the box is saturated by other lanes (measured 12:04 UTC)
- Load average **16.50 / 11.76 / 9.06** (1.5 shared CPUs — ~11x overload). This is NOT the render
  lane alone and NOT memory (4.6Gi available, 1.7Gi free at 12:04).
- Top CPU at 12:04 UTC: LIBRA lane's Chrome GPU process **33.9%** + renderer **10.4%** + headless
  Chrome **1.7%** (~46% total), a LIBRA/ONBS Node test (node_logic_test16.mjs) **19.2%**, hatch
  daemon 22.4%, render Blender (025_tight) only **5.9%** (75/287 frames). The LIBRA/ONBS lane is the
  biggest hog, not the render lane.
- The page's main thread (SwiftShader + tail parsing + game tick) cannot answer CDP evaluates within
  90s when the box is this loaded, so ev() times out 5x consecutively and the driver aborts (R12's
  designed abort — the page is unresponsive, not the driver). ab19 completed because its Blender was
  stuck/idle AND the LIBRA lane was not running a Chrome+Node test at that moment.
- The wall was OPEN at 12:04 (probe OK) — the wall is NOT the cause of ab22's abort (ab22's OUT was
  on /var/tmp, writable; the abort was the page, not the disk).

### What unblocks beat (b) — the next lane's job
- Run beat (b) when the box is QUIET: the LIBRA/ONBS lane finished (its Chrome + Node test gone),
  the render lane finished or paused (025_tight done). Or the parent pauses competing lanes for a
  proof window. Do NOT run it while the load is >~5.
- Use the R26 driver (teleport, on /home — harness/wiring-proof.cjs, R24+R25+R26, node --check OK).
  The pre-warm cache holds 128 decoded clips (on /home, survives restarts) — no re-warm needed unless
  the cache is cleared. The server :8765 is UP (200, proc_d81974f3d41d) — reuse it, do not relaunch
  blindly (check curl 200 first; if it is down, relaunch it as a tracked session).
- If the quiet-box run ALSO fails, the next step is a driver change the parent must approve (e.g. a
  longer ev() timeout, or a lower viewport to cut SwiftShader load) — do not iterate blindly on the
  same failure a third time in one lane.

## 7. Driver hardening delivered in this lane (D2)

- **R24 — gate wall-clock bound (8 min) + warn+proceed.** The gate was a 120-poll loop (10–100 min
  depending on contention); ab9 (50s/poll) and ab12 (30s/poll) died in it, ab17 died at poll 96/120
  with no error. R24 bounds it at 8 min wall and proceeds; the beats record live state in the data.
  PROVEN in ab18 (poll 15/120), ab19 (poll 13/120), ab20 (poll 16/120), ab21 (poll 14/120), ab22
  (poll 15/120) — all five sessions were saved by it. Merged into harness/wiring-proof.cjs on /home.
- **R25 — crash detector (exit 6).** ab18's target crash left the driver spinning 400+ EVALERRs
  because ev() never counted a crash as a timeout. ev() now aborts with exit 6 after 3 consecutive
  'Target crashed'/'has been closed' errors. MERGED into harness/wiring-proof.cjs on /home 10:41 UTC
  (node --check OK; drivers identical).
- **R26 — teleport into/out of the corner instead of approachAbs walk (D2, 11:45 UTC).** ab21's
  approachAbs walk took 15+ min under contention (each step an ev() at 30-90s). corner_approach +
  corner_approach2 now teleport P1 to (3.18, 2.18) (just inside the trap, within approachAbs's ±0.08
  tolerance); corner_exit teleports P1 to (0,0). The trap/lean/hold proof is position-based, so
  teleport reaches the same state; the lean/slump/down/getup steps are unchanged. MERGED into
  harness/wiring-proof.cjs on /home 12:04 UTC (node --check OK; drivers identical). The walk-entry
  path is a follow-up, not tested here.
- **ab17's silent death, closed:** ab17 died at gate poll 96/120 with no error and no process. Its
  gate polls averaged ~10s, so it was on track to finish ~07:44 — the death was not the gate. A VM
  restart hit ~09:13 UTC (after ab17 was already dead) and killed the server + wiped /tmp. dmesg
  shows no OOM lines. The exact killer of ab17 is unknown from surviving evidence; ab18's crash
  (renderer OOM at pump release, same box, heavier load) is the closest known cause. Recorded, not
  chased further — ab18/ab19 supersede it.
- **make_evidence_wiring.sh bug found + FIXED:** the contact-sheet crop (400x300) is taller than a
  480x270 frame and fails (ffmpeg -22). The mp4 built fine; the sheets were rebuilt with a corrected
  400x225 crop. The script on /home now carries the 400x225 crop (fixed 10:41 UTC).
- **CHROME binary (ab20 lesson):** /usr/bin/google-chrome was wiped by a VM restart/replacement
  after ab19. Launch with CHROME=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
  (verified: "Google Chrome for Testing 159.0.8154.6"). Do NOT edit the driver's executablePath —
  the CHROME env override is the documented path (PROOF-PLAN.md lines 154/158).

## 8. Files (this lane)

On /home (staging/d-proof/):
- runs/wiring-20261128-ab18/ — run.log (472 lines), load-signals.json (null), samples.partial.json (idle-only).
- runs/wiring-20261128-ab19/ — run.log, load-signals.json (null), samples.json (763 S rows, 762 X rows,
  1,426,471 B), samples.partial.json, frames/ (378 JPEGs), evidence/wiring-beat-a.mp4 (1,818,486 B,
  480x270, 15 fps, 25.2 s), evidence/wiring-beat-a_sheet_00/01/02_*.jpg, final_page.png (240,064 B).
- runs/wiring-20261128-ab20/ — LOST (VM restart #21 wiped /var/tmp; no beat data existed yet).
- runs/wiring-20261128-ab21/ — 4 frames, run.log 600 B (killed — too slow; see §6).
- runs/wiring-20261128-ab22/ — run.log 759 B, load-signals.json (null), frames/ empty (aborted — page
  unresponsive; see §6).
- harness/wiring-proof.cjs — R24+R25+R26 driver (node --check OK).
- harness/make_evidence_wiring.sh — contact-sheet crop fixed (400x225).
- PROOF-RESULTS.md (this file) + REPORT.md (workdir) — updated with the beat (b) inability + §3 correction.
- bannon-proof-ab22-BRIDGE-NOTE.md — the ab21-kill / R26 / ab22-launch record (merged into CHECKPOINT.md).
- The server :8765 is UP (session proc_d81974f3d41d, PIDs 1772/1773, REF=wiring/role-map-load-451,
  cache 206M + 128 decoded clips). The render lane was untouched (pairs nurse alive, 025_tight 75/287).

## 9. Bottom line for the owner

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
