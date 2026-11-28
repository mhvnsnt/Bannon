# PROOF-RESULTS — Bannon wiring lane, beat (a) knocked-down → get-up

- Date: 2026-11-28 (runs ab18/ab19, 09:21–10:10 UTC). Lane D2 (successor proof lane).
- Branch: wiring/role-map-load-451 @ b3ee994b (PR #631 OPEN, base lane2/convert-role-map-451).
- Vehicle: ANIMFIX harness + headless playable build (harness/wiring-proof.cjs, Node + playwright-core +
  cached Chromium 1255, SwiftShader), served locally on :8765 (serve-gh.cjs, REF=wiring/role-map-load-451).
  STING (2K) vs VIPER (Mixamo), --scenario wiring, 480x270. All numbers below come ONLY from
  samples.json / run.log / frames I inspected — never invented, never a lane PASS.

## HEADLINE — read this first

**Beat (a) ran cleanly and the wiring LOADS — but no get-up clip ever played, because the K26 clip
files 404 on the wiring branch (475 of 477 loads failed).** The state machine works (down → getup →
idle, hips rise 0.04 → 0.93 m), the role map is live (451 clips), ANIMFIX v1.5.0 / PAIR / CORNER are
all live in the page — but the role-map clips themselves cannot load, so the get-up is the engine's
built-in recovery, NOT a role-map get-up clip. **Beat (a) does NOT prove the wired get-up.**
Beats (b)/(c), run 2, auditions and the r4 regression were NOT run — they are blocked on the same
clip-404 root cause and would need re-running after the fix. The fix is a parent/coordinator decision
(see §5). This is a measured blocker, not a driver failure.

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
- Record: /var/tmp/bannon-proof-ab18/ (run.log 472 lines, load-signals.json = null,
  samples.partial.json idle-only). Copy to runs/wiring-20261128-ab18/ when the wall drops.

### ab19 — COMPLETED, exit 0 (the run this report is based on)
- R24+R25 driver (from /var/tmp/bannon-proof-driver — R25 is NOT yet merged into /home; the /home
  edit failed EDQUOT), beats a, 480x270, OUT=/var/tmp/bannon-proof-ab19. Tracked session
  proc_784308da380d. 33 min wall (09:39–10:12 UTC), inside the 51-min cap. **0 page errors.**
- Boot: menu 2s, startFight 22s, fight 40s, models bound 51s, samplers true/true.
- Gate: poll 12 logged, R24 bound fired at poll 13/120 (8 min), "GATE-WARN bricks not all present"
  — proceeded per design. Restore again logged "RENDER RESTORED: null" (45s evaluate timeout) but
  BODY/CANVAS SHOWN and PUMP RELEASED followed, "755s bricks parsed" — **the target survived the
  pump release this time** (box lighter: 4 wedged Blenders gone).
- LOAD timed out (EV-TIMEOUT #1, 90s) → load-signals.json = null. Two more spaced evaluate timeouts
  (#2, #3) in the beats — never 5 consecutive, so no abort. R25's crash detector never fired (no crash).
- Marks: idle@fr2, knockdown1@fr36, knockdown2@fr392. S rows 763, X rows 762, frames 378.
  "1905s done frames 763 imgs 378 errs 0".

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

### Get-up clip: NONE — this is the finding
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
  played.** Beat (a) does NOT prove the wired get-up. The PASS bar in PROOF-PLAN §6.2 ("the body
  visibly rises on a clip — NOT T-pose, NOT collapse, NOT ragdoll sliding") is NOT met as a clip
  proof: the body rises, but on no clip.

### What IS live (final info.wiring dump — the wiring loads correctly)
- Role map: `source "live: assets/moves/2k26/role-map.json", format bannon-role-map/1, roles 18,
  clips 451, live: true, fetched_at 2026-11-28T09:56:18Z, fetch_error: null`.
- afxRoleMap: `loaded: true, roles 18, clips 451, live: true`.
- getupN 38, kdN 21, rlN 18, giN 22, liN 14 — all role counts match the role map.
- PAIR: full API present (isLocked, pairOf, releasePhaseFor, sampleTrack, jOffsetToWorld,
  dockOffset, resolvePair, pairFromStaging, snapToDock, unlockPair, tick, selfTest, disable).
- CORNER: version 1.0.0, geometry correct (halfX 3.2, halfZ 2.2, corners ±3.05/±2.05),
  knocked_down 21, lying_idle 14, enters/releases/slumpToDown all 0 (beat (b) not run).
- ANIMFIX v1.5.0 live: stats() works, f._afx attached (getupFace/getupHash explicitly null, not
  missing), depopClamped 1623, depopChainHits 2433, downRelabeled 2 (the two knockdowns), sinkLifted 7.
- Note on `excludedPresent: true`: the turnbuckle_climb raw list contains A55F84B6E80E4E41. That is
  EXPECTED — the driver's check reads BANNON_ROLEMAP.list (raw); the exclusion is applied
  ANIMFIX-side (ANIMFIX.js line 149, coordinator-verified). It is not a defect. An ANIMFIX-side
  runtime check of the filtered list is still owed (not yet done).

## 3. Root cause — the K26 clip files 404 on the wiring branch (measured, live)

- The K26 loader requests decoded-bank files: `CLIP_DIR = 'assets/moves/2k26/clips-animit'`,
  URL `CLIP_DIR + '/' + hash + '.json'`, served from REF=wiring/role-map-load-451.
- **Live curl (10:12 UTC, server :8765 up):**
  - `assets/moves/2k26/clips-animit/A55F81B6E80E4928.json` (idle hash) → **404**
  - `assets/moves/2k26/clips-animit-retargeted/A55F81B6E80E4928.json` → **404**
- The server cache holds exactly ONE decoded clip (`clips-animit/17926A6CD2694320.json`) — that
  accounts for the 2 successful loads out of 477. The decoded bank was never staged to Bannon: the
  audit found it "not on main", and lane 2 converted FROM the decoded data without staging the
  decoded clip JSONs themselves. The retargeted bank (clips-animit-retargeted/, 902 files on the
  branch via lane 2) is NOT what the loader requests — child A's carried limitation: "BANNON_K26.load()
  only fetches the decoded bank; retargeted-bank switch = named follow-up".
- Consequence chain: clip files 404 → K26 loads 475/477 fail → tracksBound 0 → react.binds {} →
  mixReact.ready false → plays 0 / getups 0 → no afx/k26 hash ever → the get-up runs on the engine's
  built-in recovery instead of a role-map clip.
- The server's requests.log is frozen at 09:23 (wall closed — log writes fail EDQUOT, R15 keeps the
  server alive), so the per-request 404s are not in the log; the game's own stats + the live curls
  above are the evidence. (serve-gh.log is likewise stale at 05:30.)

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

- Beat (b) corner lean locked, beat (c) tie-up/grapple connect, run 2 (c+r via SCEN='r4'), idle/walk
  auditions (A55F81B6E80E4928 idle — itself a 404; CBEF2D6D73B16E4E walk), r4 regression check:
  NOT RUN. All need the same decoded clip files (rope_lean 18, grapple clips, idle/walk clips) and
  would 404 identically. Running them now would produce the same failure and need re-running after
  the fix, so they were not run. This is a deliberate stop, not a gap left hoping to be missed.
- **The fix is a parent/coordinator decision — two options:**
  1. **Stage the decoded 451 to the wiring branch.** The decoded files live on the Stage 1b branch
     (moveset-stage1b/conversion-coverage, PR #600 — 22,348 decoded clips) / lane workdirs. Stage
     the 451 role-map clips' decoded JSONs to `assets/moves/2k26/clips-animit/` on
     wiring/role-map-load-451 (same git-data-API pattern lane 2 used for 902 files). Then re-run
     beats (a), (b), (c+r), auditions, r4 regression.
  2. **Switch the loader to the retargeted bank** (child A's named follow-up): point
     BANNON_K26.load() / the ANIMFIX clip paths at `assets/moves/2k26/clips-animit-retargeted/`,
     which IS on the wiring branch via lane 2 (902 files). This is a wiring code change + rebuild
     of the HTMLs + a new PR commit. Then re-run all beats.
- After the fix, beat (a) MUST be re-run: its current result (engine recovery, no clip) is not
  proof of the wired get-up, and the re-run is what would prove it (getup hash in afx/k26,
  lastGetup.up true with a pick).

## 6. Driver hardening delivered in this lane (D2)

- **R24 — gate wall-clock bound (8 min) + warn+proceed.** The gate was a 120-poll loop (10–100 min
  depending on contention); ab9 (50s/poll) and ab12 (30s/poll) died in it, ab17 died at poll 96/120
  with no error. R24 bounds it at 8 min wall and proceeds; the beats record live state in the data.
  PROVEN in ab18 (fired at poll 15/120) and ab19 (fired at poll 13/120) — both sessions were saved.
  R24 is merged into harness/wiring-proof.cjs on /home (node --check OK).
- **R25 — crash detector (exit 6).** ab18's target crash left the driver spinning 400+ EVALERRs
  because ev() never counted a crash as a timeout. ev() now aborts with exit 6 after 3 consecutive
  'Target crashed'/'has been closed' errors. R25 lives ONLY in /var/tmp/bannon-proof-driver/
  wiring-proof.cjs — the /home edit failed EDQUOT. MERGE IT into harness/wiring-proof.cjs when the
  wall drops (diff the two copies; only R25 differs — R24 is already in /home).
- **ab17's silent death, closed:** ab17 died at gate poll 96/120 with no error and no process. Its
  gate polls averaged ~10s, so it was on track to finish ~07:44 — the death was not the gate. A VM
  restart hit ~09:13 UTC (after ab17 was already dead) and killed the server + wiped /tmp. dmesg
  shows no OOM lines. The exact killer of ab17 is unknown from surviving evidence; ab18's crash
  (renderer OOM at pump release, same box, heavier load) is the closest known cause. Recorded, not
  chased further — ab18/ab19 supersede it.
- **make_evidence_wiring.sh bug found:** the contact-sheet crop (400x300) is taller than a 480x270
  frame and fails (ffmpeg -22). The mp4 built fine; the sheets were rebuilt with a corrected
  400x225 crop. The script on /home still carries the 400x300 crop — fix it when the wall drops
  (or run 960x540 next time).

## 7. Files (this run)

On /var/tmp (bridge — wall closed since 09:20 UTC; COPY to the workdir the moment it drops):
- /var/tmp/bannon-proof-ab18/ — run.log (472 lines), load-signals.json (null), samples.partial.json
  (idle-only), frames/ (empty).
- /var/tmp/bannon-proof-ab19/ — run.log, load-signals.json (null — LOAD timed out), samples.json
  (763 S rows, 762 X rows, 1,426,471 B), samples.partial.json, frames/ (378 JPEGs),
  evidence/wiring-beat-a.mp4 (1,818,486 B, 480x270, 15 fps, 25.2 s),
  evidence/wiring-beat-a_sheet_00/01/02_*.jpg, final_page.png (240,064 B).
- /var/tmp/bannon-proof-driver/wiring-proof.cjs — R24+R25 driver (merge R25 into /home).
- /var/tmp/bannon-proof-ab18-BRIDGE-NOTE.md — launch/merge-back record.
- The server :8765 is still up (session proc_0845c8b2cdd3, cache 206M). The render lane was untouched
  (pairs nurse alive, 2,543/2,830 frames, only 55257_025_tight left).

## 8. Bottom line for the owner

The wiring is IN the game and LOADS — role map 451, ANIMFIX 1.5.0, PAIR, CORNER, all live. What is
NOT in the game yet is the clip FILES the wiring needs to play. Until those files land on the
wiring branch (decoded 451) or the loader is pointed at the retargeted bank (which is already
there), no proof beat can show a role-map clip playing — the game will keep getting up on its own
instead of on a 2K26 clip. Pick the fix (stage the decoded 451, or switch to the retargeted bank),
and the beats re-run clean after it.
