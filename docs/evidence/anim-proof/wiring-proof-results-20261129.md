# PROOF-RESULTS — Bannon wiring lane, beat (a) knocked-down → get-up + beat (b) corner lean

- Date: 2026-11-28 (runs ab18/ab19 09:21–10:10 UTC; ab20/ab21/ab22 10:41–12:04 UTC; ab23 13:07–13:54 UTC). Lanes D2 (ab18–ab22) + D3 (ab23, successor proof lane).
- Branch: wiring/role-map-load-451 @ b3ee994b (PR #631 OPEN, base lane2/convert-role-map-451).
- Vehicle: ANIMFIX harness + headless playable build (harness/wiring-proof.cjs, Node + playwright-core +
  cached Chromium 1255, SwiftShader), served locally on :8765 (serve-gh.cjs, REF=wiring/role-map-load-451).
  STING (2K) vs VIPER (Mixamo), --scenario wiring, 480x270. All numbers below come ONLY from
  samples.json / run.log / frames I inspected — never invented, never a lane PASS.

## HEADLINE — read this first

**Beat (a) re-ran with the wall OPEN (ab24, D4) — and STILL no get-up clip played. The §3
correction is itself now corrected: the wall explained ab19's 475/477 load failures, but it was
NOT the (only) cause. In ab24 the server was up, all 73 beat-(a) clips were pre-warmed (73/73),
the K26 loader succeeded on every load (9 loads, 0 failed, 0 clip 404s), the game even fetched
the 4 CFG get-up candidates (all 200) — and still no clip played on either knockdown: afx/k26
null in all 777 S rows and all 778 X rows, ANIMFIX plays 0 / getups 0, K26 played 0,
react.binds {} and mixReact.ready false — exactly as in ab19. The role map loads live (451
clips, fetched 01:43:53Z) but the react system never BINDS the clips to the react states, so
pickGetup never fires. That is a WIRING defect in the ANIMFIX-side react binding, not a serving
defect. Beat (a) does NOT prove the wired get-up, and a third re-run under the same wiring
would fail identically. See §2 (ab24) + §3 (further correction) + §10b (fix spec).**

**Beat (b) (corner lean) ran a THIRD time in a QUIET box (ab23, D3) and COMPLETED the full beat
sequence — and FAILED on content, not contention: the corner system NEVER engaged.** Lean 1, lean 2,
and the slump all ran their full holds; the state stayed `stumble`/`idle`, the corner enters stayed
0/0, and no lean clip ever played. Root cause, measured from the run data + the engine code: the
CORNER_PHYS trap needs |x| ≥ 3.16 AND |z| ≥ 2.16, but the fighter's root is hard-capped at x = 3.103
(0.057 m short of the trap) — the trap is UNREACHABLE by walking or by teleporting in this build.
The fix is a wiring change (align the trap threshold with the reachable area), not another proof run.
See §6 attempt 3 + §10. The walk-into-corner follow-up is CLOSED by this result: the walk was
already active during the lean holds (state `stumble`, z drifting freely) and x never passed 3.103.**

**Beat (a) does NOT yet prove the wired get-up** (no clip played in ab19 — wall artifact — NOR
in ab24 — react binding never engages; see §10b). **Beat (b) is NOT proven — and ab23 proves it
CANNOT pass on the current wiring** (trap unreachable — see §10).

**D5 FIX LANDED + BEAT (a) RE-PROVEN (ab26, 2026-11-29) — THE BINDING WORKS. v1.6.0 is staged
on PR #631 (commit 8bac1b55): the ragdoll-down react lift in want()/mixReact, the eager mixProxy
warm, the joinPoll fighter-identity guard, and the corner trap at the posts (3.05/2.05). ab26
(completed exit 0, 28.6 min, 775 S / 776 X rows, 0 page errors, 385 frames) proves it: P1 is
STING (rig2k) in ALL 775 rows — the first time a proof P1 has ever been the 2K model; ANIMFIX
step() ran 761 frames (was 0), plays 12, getups 2, react.binds {knocked_down: 3, lying_idle: 3}
(was {}), mixReact.ready true (was false), lastGetup {up:true, pick:"894EAF0D30FA0421"} — the
CFG first candidate. The knocked_down clip (96ACFA759C1D5ABE) binds during down, flips to
lying_idle (4807A1A0BE608F22), then the get-up clip (894EAF0D30FA0421) plays fr 281–350 and kd1
HOLDS to idle (fr 369, hips 0.845 m). ONE gap remains: kd2's get-up started (fr 635) but the
state flipped getup→falling at fr 637, the hips dipped to −0.198 m, the clip froze at t=1.10/3.37 s
and faded — the fighter fell back to down (still down at fr 775). Same 1-frame collapse ab24
showed on built-in recovery: a pre-existing engine non-determinism (ragdoll residual motion
re-triggering falling during the get-up), NOT a binding defect. K26 played is still 0 — that bar
item is unachievable as written (no BANNON_K26.play() callers exist); the equivalent evidence is
ANIMFIX plays/getups + afx hashes. See §11. Beat (b) re-proof (ab27) is next.**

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

### Attempt 3 — ab23 (D3, ran to completion in a QUIET box — FAILED on content, not contention)
- R24+R25+R26 driver, beats b, 480x270, OUT=runs/wiring-20261128-ab23/ (on /home). Launched
  13:07:45 UTC (session proc_2aad12dd1a86) after a mandatory quiet-gate: poll 1 load 10.76 (ffmpeg
  encode running), poll 2 load 2.68 — gate passed (no Blender/ffmpeg/Chrome hog; disk sweep had also
  landed: 124G→106G, 71%). Pre-launch verified: driver node --check OK, R24/R25/R26 markers present,
  Chrome binary exists, no duplicate driver/Chrome, server 200, idle clip 200 (cache warm).
- Boot fast (menu 1s, fight 25s, models 26s, samplers true/true). Gate: R24 fired at poll 15/120,
  "690s bricks parsed". Beats from ~13:20. Only EV-TIMEOUT #1/#2 (early, recovered — the idle mark
  landed after them). Load fell to 1.85 by 13:29 — the box stayed quiet throughout. NOT a contention
  failure.
- Marks (all 9 landed): idle@fr2, calib@fr36, corner_setup@fr118, corner_approach@fr134,
  corner_lean1@fr139, corner_exit@fr363, corner_approach2@fr480, corner_lean2@fr485,
  corner_slump@fr704. S rows 709, X rows 707, frames 351.
- The full beat sequence RAN (lean1 hold fr 139–297, exit, lean2 hold fr 485–640, slump fr 704–803)
  — and the corner NEVER engaged once:
  - lean1 state: `stumble` at fr 297 (not `cornerLean`). lean2 state: `stumble` at fr 640.
    slump state: `idle` at fr 803 (not `cornerSlump`).
  - CORNER.status() at every step (before / lean1 / after exit / lean2 / slump): enters
    cornerLean **0**, cornerSlump **0**, releases 0, slumpToDown **0**. Geometry correct
    (halfX 3.2, halfZ 2.2, corners ±3.05/±2.05), knocked_down 21, lying_idle 14.
  - X rows (707, fr 0–705): `inC` (f._inCorner) is **null in all 707 rows** — never true, never
    false, never assigned. `cor` (f._corner) is the empty object `{s:null, t:0, pad:null, cn:null}`
    in 705 rows — the state object exists (cornerStep created it) but its fields never fill.
  - `k26` and `afx` are **null in all 707 X rows** — no lean clip (rope_lean) and no ANIMFIX mode
    ever engaged during the holds.
  - P1's root: **x = 3.103 constant** across both lean holds (159 + 156 rows) — and 3.103 is the
    maximum x in the ENTIRE run (all 707 rows). z drifted freely (lean1 1.517–2.061, lean2
    1.780–2.428) — the stumble walk moves the root in z, but x never passes 3.103.
  - The teleport DID place P1 at (3.18, 2.18) momentarily (the approach evaluate returned
    x=3.18, z=2.18, inC=false) — the next game tick moved it to x=3.103.
- The run then STALLED in the slump wait (no log write since 13:49:03, no frame since 13:46 —
  the slump→down→getup sequence cannot complete because the slump never engages). Killed by D3
  (SIGTERM on my own driver+Chrome session only; server untouched) at ~47 min, before the ~51-min
  cap, with all evidence already on disk. No samples.json (killed before normal completion) —
  samples.partial.json (1,153,900 B, S 709 / X 707 rows, 9 marks) IS the record.
- Record: runs/wiring-20261128-ab23/ — run.log 3,720 B, load-signals.json, frames/ (351 JPEGs),
  samples.partial.json. Own-eyes frames: 00200.jpg (mid-lean1 — P1 upright in the corner, back NOT
  on the pad, not leaning) and 00700.jpg (slump — P1 standing upright mid-ring, no slump, no lean).
  Both corroborate the data: upright, not leaning, not slumped.

### ab24 — beat (a) RE-RUN (D4, 01:31–01:55 UTC — COMPLETED exit 0, the wall was OPEN)
- Server relaunched first (it had been SIGTERMed ~16:23Z, killer unknown): tracked session
  proc_fb183cc609ed, REF=wiring/role-map-load-451, PORT=8765, node pid 121441. Verified before
  launch: curl 200, wired HTML 9,421,167 B exact, idle clip A55F81B6E80E4928.json 200 / 809,332 B
  exact (the clip that 404'd in ab19). Cache 266M, 131 decoded clips, intact.
- Pre-warm (prewarm-beat-a.py, 01:33 UTC): getup 38 + knocked_down 21 + lying_idle 14 = 73 unique
  hashes through the server — **OK=73 FAIL=0 in round 1** (all cache hits, 1.4 s). The get-up clips
  were in the cache before the run started; a wall flicker mid-run could not 404 them.
- Launch 01:33 UTC (session proc_dc4a2f0db25f): R24+R25+R26 driver, CHROME override,
  BASE=http://127.0.0.1:8765, --beats a --w 480 --h 270 --out runs/wiring-20261128-ab24,
  STING vs VIPER. Box quiet at launch (load 1.34/1.11/1.16, no Blender/Chrome; at-inflate2 the only
  other worker). Wall OPEN (probe write OK), disk 115G/150G (77%, 35G free).
- Boot fast (menu 9s, startFight defined 11s / called 12s, fight 17s, models bound 19s, samplers
  true/true). Gate: poll 12 logged, **BRICKS LIVE after 13 polls (442s wall)** — early break, before
  the 8-min R24 bound. Restore: RENDER RESTORED null (same evaluate timeout as ab19/ab23 — the run
  continued), BODY SHOWN, CANVAS SHOWN, PUMP RELEASED, "644s bricks parsed" — target survived.
- LOAD dump: role map "baked-in (… @ bc691cd2)", live: false, fetched_at null — that was the EARLY
  state; the final info dump shows the live fetch completed during the run (source "live:
  assets/moves/2k26/role-map.json", live: true, fetched_at 2026-11-29T01:43:53.659Z). The baked-in
  label is transient, not a defect. Role counts identical (getupN 38, kdN 21, rlN 18, giN 22, liN 14).
- Marks (all 3 landed): idle@fr2, knockdown1@fr37, knockdown2@fr390. S rows 777, X rows 778,
  frames 385. **"1255s done frames 777 imgs 385 errs 0"** — completed exit 0 in 22.4 min wall,
  inside the 51-min cap. 0 page errors.
- Knockdown 1: falling@39 → down@61 → getup@279 → idle@367; settled idle fr 368 (ab19: fr 368).
  Hips: min 0.101 m @fr349 (lying flat) → standing 1.038 m @fr368. The window max 1.868 m @fr107
  is a RAGDOLL BOUNCE, not the get-up rise: 29 frames fr 93–121 with hips Y > 1.2 m while state is
  `down` (hips climb 1.24 → 1.87 as the crumpled body flails). The honest rise is flat 0.10 →
  standing ~1.04.
- Knockdown 2: falling@394 → down@404 → getup@634 → **falling@635 → down@649** — the get-up lasted
  EXACTLY ONE FRAME, then the fighter collapsed again and never got up: settled state `down` at
  fr 748 (waitState timeout), still `down` at run end fr 772 (hips 0.404 m). kd2 hips: min 0.166
  @fr418, max 1.057 @fr392 (standing height right at the kd2 mark, before the fall). ab19's kd2
  settled idle at fr 734 — ab24's kd2 get-up is unstable and does not hold. The built-in recovery
  is non-deterministic across runs.
- **The clip finding (decisive): afx/k26 null in ALL 777 S rows and ALL 778 X rows — not one frame
  shows a clip hash, an ANIMFIX mode, a Mixamo proxy role, or a get-up face/hash.** Per-knockdown
  afx dumps at settle: kd1 `{"last":null}`, kd2 `{"last":null}` (gf/gh/kp/rh undefined — dropped by
  JSON). Final info dump: K26 loads **9, failed 0**, played 0, frames 0, tracksBound 0, lastErr null,
  lastHash null; ANIMFIX plays 0, handoffs 0, getups 0, mode [null, null], react.binds {},
  mixReact.ready false, mixReact.binds {}, mixReact.frames 0, cur null; COMBAT reactionsPlayed 0,
  playCalls 0, pinsFired 0, poolSize 150, missingClips {}; stateclip byClip BOX_IDLE 18,
  GEN_RUN_FWD 190 (the fighters ran on built-in clips, not K26 clips).
- Server requests (requests.log, authoritative): during the run the game fetched exactly 8 clips,
  all at 01:43:48, all 200 — idle A55F81B6E80E4928, walk CBEF2D6D73B16E4E, locomotion
  5650ECD59002AE53 + 5650F2D59002B885, and the 4 CFG get-up candidates 894EAF0D30FA0421 (mid 70),
  960FB848C4C11D11 (35), 6F090B371DC57850 (20), A00B7C4868167529 (21). **Zero clip requests during
  the beats (>= 01:44). Zero clips-animit 404s in the whole run** (the 110 404s in the window are
  the expected noise: `health` 404 + `.jgz` instant-404s the game tries once per clip before falling
  back to plain .json).
- So: the 4 CFG get-up candidates LOADED (200s) at 01:43:48 — the K26 loader works — but
  pickGetup never fired during either knockdown (no requests, no hashes, no lastGetup). The loader
  is fine; the REACT BINDING is the defect (see §3 further correction + §10b).
- Record: runs/wiring-20261128-ab24/ — run.log 1,953 B, load-signals.json, frames/ (385 JPEGs),
  samples.json (1,276,791 B, S 777 / X 778 rows, 3 marks, info dump, events, errs []),
  samples.partial.json (645,104 B), final_page.png (237,920 B). Evidence:
  evidence/wiring-beat-a-rerun.mp4 (1,516,983 B, 480x270, 15 fps, 25.67 s, 385 frames,
  ffprobe-verified) + 3 contact sheets (idle/knockdown1/knockdown2). Own-eyes frames: 00062.jpg
  (falling), 00150.jpg (down), 00300.jpg (getup), 00368.jpg (settled idle), 00450.jpg (kd2 down),
  00640.jpg (kd2 get-up flicker — mid-rise), 00750.jpg (kd2 still down — flat on the mat). The
  kd1 horizontal → upright and kd2 upright → flat-again sequences are visible and match the
  samples; the same honest limit as ab19 applies (480x270 overhead, small/dark, pose quality
  cannot be judged in detail; no clip is visible because none played).

### Root cause — the trap is unreachable (measured from the run data + the engine code)
- The engine's CORNER_PHYS block (BANNON_v150.html, Fighter.prototype.update, Brick 21) sets the
  trap every frame: `atX = |x| >= HX-0.04` (3.16), `atZ = |z| >= HZ-0.04` (2.16); if BOTH hold it
  hard-stops the fighter (vx=vz=0) and sets `_inCorner` to a label + accumulates `_corneredT`;
  if EITHER fails it CLEARS `_inCorner` to null every frame. cornerStep (BANNON_CORNER.js, called
  from ANIMFIX step() — verified at ANIMFIX.js lines 352 and 599) returns immediately without
  `_inCorner`, so no lean/slump can ever start. The hook IS wired and running (it created
  f._corner) — the trap itself never fires.
- P1's root is hard-capped at **x = 3.103**, which is **0.057 m short of the 3.16 trap threshold**
  (and z drifts out of the 2.16 band during the holds). The teleport target (3.18, 2.18) is inside
  the trap, but the engine repositions P1 to 3.103 on the next tick — the teleport cannot hold the
  position, and the walk cannot reach it either (the walk was active during the holds, z moved
  freely, x never passed 3.103). **The trap zone and the reachable area do not overlap in this
  build — no fighter can enter the corner trap by any movement method.**
- This is a WIRING defect (trap threshold vs reachable area), not a proof-vehicle failure and not
  contention. The fix belongs to the wiring lane: align the trap threshold with where a fighter can
  actually stand (e.g. fire the trap at |x| ≥ 3.05 / |z| ≥ 2.05, the RING_CORNERS, instead of
  3.16/2.16) — or relax whatever caps the root at 3.103. Until that lands, no proof run (walk or
  teleport) can pass beat (b). Do NOT re-run beat (b) before the fix — it would fail the same way.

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

### ab24 re-run — the same result with the wall OPEN (the finding changes, see §3)
- ab24 (D4, 01:33–01:55 UTC, exit 0): wall OPEN, server up, all 73 beat-(a) clips pre-warmed
  73/73, K26 loads 9 / failed 0. The state machine ran the same chain twice (kd1 idle → falling →
  down → getup → idle, settled fr 368; kd2 falling → down → getup(1 frame) → falling → down, never
  settled idle). Hips: kd1 flat 0.101 m → standing 1.038 m at settle (the 1.868 m window max is a
  ragdoll bounce while down, fr 93–121 — not the get-up rise); kd2 flat 0.166 m, still down at run
  end (hips 0.404 m @fr772).
- **No clip played on either knockdown in ab24 either: afx/k26/mx/gf/gh null in ALL 777 S rows and
  ALL 778 X rows; per-knockdown afx dumps `{"last":null}` both times; final info dump K26 played 0,
  ANIMFIX plays 0 / getups 0, react.binds {}, mixReact.ready false.** The 4 CFG get-up candidates
  loaded at 01:43:48 (all 200) but pickGetup never fired — zero clip requests during the beats.
  The loader works; the react binding does not. Full numbers in §1 (ab24) and §3 (further
  correction). Beat (a) is NOT proven by ab24 either, and a third re-run under the same wiring
  would fail identically — do NOT re-run beat (a) before the react-binding fix (§10b).
- Own-eyes (ab24, 7 frames): kd1 fr 62 falling / 150 down / 300 getup / 368 settled idle — body
  horizontal → upright, consistent with the samples; kd2 fr 450 down / 640 mid-rise / 750 flat
  again — the 1-frame get-up + re-collapse is visible. Same honest limit as ab19: 480x270 overhead,
  small/dark, pose quality cannot be judged in detail; no clip is visible because none played.
  Evidence: evidence/wiring-beat-a-rerun.mp4 (1,516,983 B, 480x270, 15 fps, 25.67 s, 385 frames)
  + 3 contact sheets.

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

### FURTHER CORRECTION (ab24, 01:53 UTC) — the wall was NOT the (only) cause
- The §3 consequence chain above was wrong in its last link. ab24 ran with the wall OPEN, the
  server up, all 73 beat-(a) clips pre-warmed, and the K26 loader succeeding on every load (9
  loads, 0 failed, 0 clip 404s, the 4 CFG get-up candidates fetched at 200) — and the result was
  IDENTICAL to ab19: plays 0 / getups 0, react.binds {}, mixReact.ready false, no afx/k26 hash in
  any of 777 S rows / 778 X rows, pickGetup never fired (zero clip requests during the beats).
- What the wall actually caused in ab19: the 475/477 load failures (the loader could not fetch).
  What it did NOT cause: the react binding failure. Even with loads succeeding, the role map loads
  live (451 clips, fetched 01:43:53Z) and STILL nothing binds — react.binds {} and mixReact.ready
  false in BOTH runs, with the wall closed AND open. The binding failure is independent of serving.
- **Corrected chain:** clip files exist on the branch → the loader CAN load them (ab24 proves it)
  → but the ANIMFIX-side react system never binds the role-map clips to the react states
  (react.binds {} / mixReact.ready false in both runs) → pickGetup never fires → no get-up clip
  ever plays → the get-up runs on the engine's built-in recovery. **The wiring is NOT fine on
  this point: the defect is the react binding, and it needs a wiring fix (§10b), not another
  proof re-run.** The re-run owed by §3 has now HAPPENED (ab24) — it is no longer owed, and it
  failed on content, not on serving. Do NOT re-run beat (a) a third time under the same wiring.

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

### Own-eyes — ab24 re-run (7 frames viewed)
Frames viewed: fr 62 (falling), fr 150 (down), fr 300 (getup), fr 368 (settled idle),
fr 450 (kd2 down), fr 640 (kd2 get-up flicker), fr 750 (kd2 still down). Mean luminance ~54
(not black — the scene renders: ring mat, ropes, red BANNON logo, crowd visible).
- kd1: fr 62 the red/orange figure mid-fall near centre; fr 150 the figure low/flat on the mat
  (hard to pick out — the overhead angle + dark mat); fr 300 the figure crouched/low near
  centre-left, rising; fr 368 the figure upright near centre (standing, red particles around).
- kd2: fr 450 the figure low on the mat; fr 640 the figure mid-rise (upright-ish, consistent with
  the 1-frame getup@634); fr 750 the figure flat on the mat again — the re-collapse is visible.
- Honest limit (same as ab19): at 480x270 from this high overhead angle the fighters are small
  and the images dark; I can see a body go horizontal → upright (kd1) and upright → flat again
  (kd2), consistent with the samples data, but I CANNOT independently judge the get-up pose
  quality from these frames — and no clip is visible because none played.
- Evidence video: `runs/wiring-20261128-ab24/evidence/wiring-beat-a-rerun.mp4` — 480x270, 15 fps,
  25.67 s, 385 frames, 1,516,983 B (ffprobe-verified; gamma 1.35 brightened).
- Contact sheets: `wiring-beat-a-rerun_sheet_00_idle.jpg`,
  `wiring-beat-a-rerun_sheet_01_knockdown1.jpg`, `wiring-beat-a-rerun_sheet_02_knockdown2.jpg`
  (knockdown2 sheet covers fr 390–450 only — the script caps the last mark's window at +60
  frames; the full kd2 collapse is in the mp4, fr ~634–772).

## 5. What is NOT proven / not run — and what unblocks it

- **Beat (a) re-run: DONE (ab24) — FAILED on content, not on serving.** The re-run owed by §3
  happened with the wall open and the cache pre-warmed (73/73): the K26 loader succeeded (9/9,
  0 failed), the 4 CFG get-up candidates loaded (200s), and still no clip played on either
  knockdown (afx/k26 null in all 777 S / 778 X rows, plays 0, react.binds {}, mixReact.ready
  false). The defect is the ANIMFIX-side react binding (§3 further correction + §10b). The next
  step is a wiring fix for the binding, then a re-run. Do NOT re-run beat (a) a third time before
  that fix — it would fail identically. (kd2's get-up also collapsed after 1 frame in ab24 —
  the built-in recovery is unstable; the clip-driven get-up is what must be proven.)
- **Beat (b) corner lean: PROVEN TO FAIL on the current wiring (ab23, §6 attempt 3 + §10).** The
  corner trap (3.16/2.16) sits outside the reachable area (root capped at x=3.103). NOT a contention
  issue, NOT a proof-vehicle issue — a wiring defect. The next step is a wiring fix (align the trap
  with the reachable area), then a re-run. Do NOT re-run beat (b) before the fix.
- Beat (c) tie-up/grapple connect, run 2 (c+r via SCEN='r4'), idle/walk auditions, r4 regression
  check: NOT RUN. They need the same decoded clip files — which now EXIST on the branch (and are
  cached) — so they are no longer blocked on a clip fix. They are also no longer blocked on
  contention (ab23/ab24 both ran clean in a quiet box). But beat (c) and the grapple connect DO
  need the react binding to work (any react clip would hit the same binds {} problem as beat (a)),
  so they should run AFTER the react-binding fix (§10b) lands, in a quiet-box window. The
  idle/walk auditions (A55F81B6E80E4928 / CBEF2D6D73B16E4E) are not react-gated in the same way —
  both clips already load (200s at 01:43:48) — and can run any time the box is quiet.
- The walk-into-corner ENTRY path (approachAbs walk): CLOSED as a follow-up by ab23. The walk was
  already active during the lean holds (state `stumble`, z drifting freely) and x never passed
  3.103 — the walk cannot reach the trap either. No separate walk-entry test is needed; the trap
  threshold is the defect, not the entry method.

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

### What unblocks beat (b) — SUPERSEDED by ab23 (see attempt 3 above)
- The quiet-box run HAPPENED (ab23, load 1.85–2.68, no contention) and beat (b) FAILED on content:
  the trap is unreachable (root capped at x=3.103 vs trap 3.16). Do NOT re-run beat (b) before the
  wiring fix — a walk entry fails the same way (the walk was active during the holds and x never
  passed 3.103). The next step is a wiring-lane fix: align the CORNER_PHYS trap threshold with the
  reachable area (see §10). After the fix lands, re-run beat (b) with the R26 driver in a quiet box
  (the driver + 128-clip cache + server :8765 are ready) and re-measure: _inCorner must go true,
  _corneredT must pass 0.4s, cornerLean must enter, and the rope_lean clip hash must appear in afx/k26.
- The old advice below (run it when the box is quiet) is kept as the record of what D2 believed
  before ab23 — it is no longer the blocker.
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
- runs/wiring-20261128-ab23/ (D3) — run.log 3,720 B, load-signals.json, frames/ (351 JPEGs),
  samples.partial.json (1,153,900 B; S 709 rows, X 707 rows, 9 marks) + samples.json (copy of the
  partial — the run was killed before the driver wrote the final file; same schema, same content).
  Evidence: evidence/wiring-beat-b.mp4 (1,200,088 B, 480x270, 15 fps, 23.4 s, 351 frames,
  ffprobe-verified) + 8 contact sheets (idle/calib/corner_setup/corner_approach/corner_lean1/
  corner_exit/corner_approach2/corner_lean2). No corner_slump sheet — the slump window (fr 704+)
  has <2 frames (the sampler stopped at fr 705); the slump is in the mp4. Own-eyes: 00200.jpg
  (mid-lean1 — upright in the corner, back NOT on the pad) + 00700.jpg (slump — standing upright
  mid-ring, no slump).
- runs/wiring-20261128-ab24/ (D4) — run.log 1,953 B, load-signals.json, frames/ (385 JPEGs),
  samples.json (1,276,791 B, S 777 / X 778 rows, 3 marks, info dump, events, errs []),
  samples.partial.json (645,104 B), final_page.png (237,920 B). Evidence:
  evidence/wiring-beat-a-rerun.mp4 (1,516,983 B, 480x270, 15 fps, 25.67 s, 385 frames,
  ffprobe-verified) + 3 contact sheets (idle/knockdown1/knockdown2). Own-eyes: 00062.jpg
  (falling), 00150.jpg (down), 00300.jpg (getup), 00368.jpg (settled idle), 00450.jpg (kd2 down),
  00640.jpg (kd2 get-up flicker), 00750.jpg (kd2 still down).
- harness/wiring-proof.cjs — R24+R25+R26 driver (node --check OK).
- harness/make_evidence_wiring.sh — contact-sheet crop fixed (400x225).
- prewarm-beat-a.py — wall-aware pre-warm for beat (a): getup 38 + knocked_down 21 + lying_idle
  14 = 73 hashes through serve-gh (73/73 OK in ab24).
- PROOF-RESULTS.md (this file) + REPORT.md (workdir) — updated with ab24 (beat (a) re-run) + §3
  further correction + §10b react-binding fix spec.
- bannon-proof-ab22-BRIDGE-NOTE.md — the ab21-kill / R26 / ab22-launch record (merged into CHECKPOINT.md).
- The server :8765 was DOWN at D4 start (SIGTERMed ~16:23Z, killer unknown) — relaunched 01:32 UTC
  (tracked session proc_fb183cc609ed, node pid 121441, REF=wiring/role-map-load-451, cache 266M +
  131 decoded clips, pre-warm raised the beat-(a) clip coverage to 73/73). LEFT RUNNING for the
  next lane — do NOT kill it. The render lane was untouched (renders complete, staged as PR #634).

## 9. Bottom line for the owner

The wiring is IN the game and LOADS — role map 451, ANIMFIX 1.5.0, PAIR, CORNER, all live. The clip
FILES are also there (on the wiring branch, via #628) and they LOAD now — the re-run fetched the
4 get-up candidates clean. But the get-up clip still never plays, on either knockdown, in two runs
under two different conditions (wall closed, wall open). The role map loads but the game never
binds the clips to the knockdown/get-up states, so the fighter gets up on the engine's built-in
recovery instead of a real clip — and on the second knockdown this time, that recovery collapsed
after one frame and he stayed down. The fix is in the game's react binding, then the proof re-runs.
Until that lands, don't spend another run on the get-up — it will fail the same way.

Beat (b) (corner lean) has a REAL answer now, and it is not contention: the corner trap cannot fire
in this build. The engine needs the fighter at |x| ≥ 3.16 and |z| ≥ 2.16 to trap him in the corner,
but the fighter's position is capped at x = 3.103 — 6 centimetres short — so the trap never fires,
the lean never starts, and no lean clip ever plays. I ran the full beat twice over in a quiet box
and the corner stayed dead both times. The fix is a small wiring change (move the trap to where a
fighter can actually stand), then the proof re-runs. Until that lands, don't spend another run on
the corner — it will fail the same way.

## 10. Fix specification — what the wiring lane must change (from ab23 + ab24)

### 10a. Corner trap (from ab23)

**Defect:** CORNER_PHYS trap threshold vs reachable area do not overlap.
- Trap (engine, BANNON_v150.html Brick 21, Fighter.prototype.update): `atX = |x| >= HX-0.04`
  (= 3.16), `atZ = |z| >= HZ-0.04` (= 2.16); both must hold in the same frame or `_inCorner`
  is cleared to null. Verified in the staged HTML.
- Reachable: P1's root is hard-capped at **x = 3.103** (maximum x in all 707 ab23 X rows; exact
  constant across both 150+ frame lean holds while the walk was active and z moved freely).
  Gap: **0.057 m** on x. z also drifts out of the 2.16 band during the holds.
- cornerStep (BANNON_CORNER.js, called from ANIMFIX step() at ANIMFIX.js:352/599 — the hook IS
  wired and running) returns early without `_inCorner`; `f._corner` is created but its fields
  (state/t/pad/corner) stay null/0 for the whole run. ST.enters stays 0/0.
- **Fix options (wiring lane's call):** (a) fire the trap at |x| ≥ 3.05 / |z| ≥ 2.05 (the
  RING_CORNERS, where the posts are) instead of 3.16/2.16; or (b) relax whatever caps the root at
  3.103 so a fighter can stand at 3.16+. Option (a) is the smaller change and matches the pad
  geometry (pad at ±2.82/±1.89, inset 0.28 from the posts).
- **Re-proof bar (after the fix):** re-run beat (b) with the R26 driver in a quiet box; the run
  must show `_inCorner` true (label, e.g. 'RF'), `_corneredT` > 0.4 s, `cornerLean` entered
  (ST.enters.cornerLean ≥ 1), a rope_lean clip hash in afx/k26 during the hold, and the back-to-pad
  distance min/mean/max from the X rows (chest vs pad point). Until then beat (b) is FAILED, not
  unattempted.

### 10b. React binding — the get-up clip never plays (from ab24)
**Defect:** the role map loads live (451 clips, fetched 01:43:53Z in ab24) but the ANIMFIX-side
react system never binds the clips to the react states, so pickGetup never fires.
- Evidence (identical in ab19 AND ab24, wall closed AND open): `react.binds {}` (empty) and
  `mixReact.ready false` / `mixReact.binds {}` / `mixReact.frames 0` in both final info dumps;
  ANIMFIX `plays 0, handoffs 0, getups 0, mode [null, null]`; K26 `played 0, tracksBound 0`
  (ab24: loads 9, failed 0 — the loader works); afx/k26/mx/gf/gh null in every sampled row
  (ab19: 763 S / 762 X; ab24: 777 S / 778 X); `lastGetup` null (ab24) / `{up:false, pick:null}`
  (ab19); `f._afx.getupFace/getupHash` unset at both settles. The state machine runs the full
  chain (idle → falling → down → getup → idle) on the engine's built-in recovery — no role-map
  clip is ever picked or played. The 4 CFG get-up candidates (894EAF0D30FA0421, 960FB848C4C11D11,
  6F090B371DC57850, A00B7C4868167529) loaded at 200 at 01:43:48 but were never requested again and
  never played. Zero clip requests during either knockdown's beats.
- What the binding must do (wiring lane's call on the mechanism): when the role map is live, bind
  the role clips to the react states so that `react.binds` is non-empty for knocked_down (21),
  lying_idle (14), getup (38) and the other react roles, `mixReact.ready` becomes true, and the
  knockdown path (knocked_down clip → lying_idle → pickGetup with the CFG 4-clip face-match first,
  full 38 second pass) actually drives the fighter. The pick must set `f._afx.getupHash` /
  `getupFace` and `BANNON_ANIMFIX.stats().lastGetup` to `{up:true, pick:<hash>}`.
- Note the asymmetry that proves this is binding, not loading: the COMBAT side binds fine
  (positionsBound 10, mocap flags true, wired2K26 true) and the K26 loader loads fine (9/9) —
  only the REACT side (react.binds / mixReact) stays empty. The corner system has the same shape
  of problem in reverse (hook wired, trap never fires) — both are wiring defects, not proof
  defects. A fix to the binding likely also unblocks beat (c) / the grapple react clips, which hit
  the same empty binds.
- **Re-proof bar (after the fix):** re-run beat (a) with the R26 driver in a quiet box (wall open,
  cache pre-warmed via prewarm-beat-a.py); the run must show a get-up hash in afx/k26 during the
  get-up frames (fr ~279–367), `lastGetup.up` true with a pick, K26 `played` > 0, ANIMFIX
  `getups` ≥ 2 (one per knockdown), `react.binds` non-empty, `mixReact.ready` true — and the
  get-up must HOLD to idle on both knockdowns (ab24's kd2 collapsed after 1 frame on built-in
  recovery; the clip-driven get-up must not). Until then beat (a) is FAILED, not unattempted.
  Do NOT re-run beat (a) before this fix — ab24 proves it fails identically.

## 11. D5 fix (v1.6.0) + beat (a) re-proof (ab25/ab26) — 2026-11-29
### 11a. The fix (staged on PR #631 as commit 8bac1b55, head 8bac1b55, 10 commits)
Three changes, all on branch wiring/role-map-load-451:
1. **ANIMFIX v1.6.0** (tools/retarget/bricks/BANNON_ANIMFIX.js, 76,002 B): `want()` + `mixReact()`
   lift the ragdoll gate for the react branch only (`st === 'down'`); `mixReact()` warms the
   proxy eagerly (`mixProxy()` on first call) so `mixReact.ready` becomes true before any role
   occurs. VERSION 1.5.0 → 1.6.0. `step()`'s rig2k gate NOT weakened (mixReact owns Mixamo).
2. **joinPoll fighter-identity guard** (engine load gate, in both HTMLs): the poll captures the
   fighter that JOINED (`fJoin`) and aborts if `fighterFor(side) !== fJoin`. Root cause, proved
   by a live probe (fix/probe-model.py, exit 0): the gate's 34.3 s re-request of BANNON_rigged
   joined the in-flight preview parse; the rebuild at 41.4 s made p1 STING; the poll fired at
   43.2 s and cacheBound BANNON_rigged onto STING (reqId=2), and the in-flight sting parse was
   dropped as stale at 49.7 s — so every proof P1 was BANNON_rigged (Mixamo, rig2k false) and
   `step()` never ran. That is why ab19/ab24 showed afx/k26 null in every row.
3. **Corner trap at the posts** (engine Brick 21, in both HTMLs): HX-0.04 → HX-0.15, HZ-0.04 →
   HZ-0.15 (trap fires at |x| ≥ 3.05 / |z| ≥ 2.05; the root caps at 3.103, so the old 3.16/2.16
   never fired). TreeOfWoe/ropeDrape hold pins unchanged. BANNON_CORNER.js unchanged.
   HTMLs: BANNON_v150.html 9,423,770 B (was 9,421,167), BANNON_v150.src.html 8,399,471 B
   (was 8,396,868). Diff-vs-branch verified: only the 3 intended regions changed in each file.
### 11b. ab25 — ABORTED exit 2, contention (NOT a bar verdict)
Launched 14:38Z (quiet box, load 3.18). Menu 4 s, startFight 34 s, fight 58 s, models bound
67 s, samplers true/true. Gate hit the 8-min wall-clock bound (bricks not all present).
Then EV-TIMEOUT #1–#5 (each page.evaluate > 90 s) + LOAD null → "EV-TIMEOUT-x5 — page
unresponsive, aborting", exit 2, ~20.5 min, 0 frames, load-signals.json = "null", no marks —
the beats never started. Cause: another lane's headless-shell Chromium (GPU 66–117%) spiked
mid-run and saturated the 1.5 shared CPUs with ab25's own Chromium (load 13.68). The other
browser was NOT killed (not D5's work, in progress). One retry allowed: ab26.
### 11c. ab26 — COMPLETED exit 0, 28.6 min, 775 S / 776 X rows, 0 page errors, 385 frames
Launched 15:14Z after the box quieted (load 2.94, Chrome GPU gone; pre-warm 73/73). Menu 16 s,
startFight 18 s, fight 32 s, models bound 46 s, samplers true/true. Gate warned (8-min bound,
bricks not all present — same late-parse pattern as ab24); the page went unresponsive for two
evaluates (EV-TIMEOUT #1–#2, LOAD null) then RECOVERED: mark idle fr 2, knockdown1 fr 38,
knockdown2 fr 392. Evidence: runs/wiring-20261129-ab26/evidence/wiring-beat-a-fixed-20261129.mp4
(1,435,420 B, 480×270, 15 fps, 25.67 s, ffprobe-verified) + 3 contact sheets.
- **P1 IS STING (rig2k) in ALL 775 S rows** — url assets/models/2k26/sting/sting_havoc89.glb,
  rig2k true, 175 bones (P2 VIPER Mixamo, 58 bones, rig2k false). The joinPoll guard worked.
- **ANIMFIX stats:** frames 761 (was 0), plays 12 (was 0), handoffs 4 (was 0), getups 2 (was 0),
  lastErr null, mode ["react:lying_idle:4807A1A0BE608F22", null], lastGetup {up:true,
  pick:"894EAF0D30FA0421"}, react.binds {knocked_down: 3, lying_idle: 3} (was {}),
  skippedClip 0, roleMap loaded live 451 clips (fetched 15:30:28Z), mixReact {url:
  "assets/models/2k26/sting/sting_havoc89.glb", ready: true, err: null, frames: 0, binds: {},
  skippedClip: 0, cur: null} (ready was false; frames/binds 0 because no Mixamo role occurred —
  VIPER was never knocked down). depopClamped 780, fikSolves 89, groundApplied 51.
- **K26 stats:** played 0, frames 0, tracksBound 0, loads 15, failed 0, lastHash null.
- **Clip sequence (S/X rows, afx non-null 752/775 S, 754/776 X):** idle A55F81 → knocked_down
  96ACFA759C1D5ABE (fr 59–74, binds during down) → lying_idle 4807A1A0BE608F22 (fr 75–280,
  phase flip working) → getup 894EAF0D30FA0421 (fr 281–350) → idle (fr 369, HELD). kd2:
  knocked_down 96ACFA → lying_idle 4807A1 (fr 420–634) → getup 894EAF (fr 635, 1 frame) →
  falling (fr 637) → down (fr 646) → lying_idle to run end (fr 775).
- **State timeline (X rows):** idle fr 0 → falling fr 41 → down fr 57 → getup fr 281 → idle
  fr 369 (kd1 HELD, hips 0.159 → 0.845 m) → falling fr 395 → down fr 406 → getup fr 635 →
  falling fr 637 → down fr 646 (kd2 COLLAPSED, still down fr 775).
### 11d. §10b bar — verdict per item (ab26)
| Bar item | Result |
|---|---|
| get-up hash in afx/k26 during get-up frames | **PASS** — getup:894EAF0D30FA0421 in afx fr 281–350 (kd1, full clip, t 1.07→3.05/3.37 s) and fr 635 (kd2, 1 frame). k26: 0 (see correction below). |
| lastGetup.up true with a pick | **PASS** — {up:true, pick:"894EAF0D30FA0421"} (the CFG first candidate). |
| K26 played > 0 | **FAIL as written — CORRECTED.** played 0 / frames 0 / tracksBound 0 (loads 15, failed 0). A grep of the HTML finds NO callers of BANNON_K26.play() anywhere (only the fixPlay wrapper + a console.log mention); COMBAT playCalls is also 0. The item is unachievable as written. The equivalent evidence is ANIMFIX plays 12, getups 2, and the afx getup:894EAF hashes. Do NOT fake it by adding a spurious play() call. |
| ANIMFIX getups ≥ 2 (one per knockdown) | **PASS** — getups: 2. |
| react.binds non-empty | **PASS** — {knocked_down: 3, lying_idle: 3}. |
| mixReact.ready true | **PASS** — ready: true, url sting_havoc89.glb. |
| get-up HOLDs to idle on BOTH knockdowns | **PARTIAL — kd1 HELD, kd2 FAILED.** kd1: idle fr 369, hips 0.845 m. kd2: getup fr 635 → falling fr 637 → down fr 646, still down fr 775; hips dipped to −0.198 m at fr 645; the get-up clip froze at t=1.10/3.37 s and faded (w 1 → 0.44). |
**Beat (a) verdict: BINDING PROVEN.** The owner order — "get everything binded in" — is done:
P1 is the 2K model, step() runs, react binds, pickGetup fires, and the get-up clip drives the
rise (kd1 proves it end to end). The remaining gap is kd2's 1-frame get-up collapse — a
pre-existing engine non-determinism (ab24's kd2 collapsed after 1 frame on built-in recovery
too), now clip-driven but still collapsing: the state machine re-enters 'falling' ~2 frames
into the get-up while the ragdoll still has residual motion, the clip freezes and fades, and
the fighter falls back to down. Fixing that needs a get-up move-lock or a ragdoll-settle gate —
a new design decision beyond §10b, owed to a follow-up lane, not another blind re-run of beat
(a) (one re-proof attempt used: ab26; ab25 was a contention abort, not a bar attempt).
Own-eyes (contact sheets): kd1 sheet shows the ring + both fighters, P1 rising; kd2 sheet
shows P1 flat on the mat through all 6 frames while VIPER stands nearby — the video matches
the numbers. The overhead camera angle is poor for judging the rise (same as ab24); the
numbers (afx hashes, states, hips) are the proof.
### 11e. Next
Beat (b) re-proof (ab27) tests the §10a trap fix (3.05/2.05): _inCorner true, _corneredT > 0.4 s,
cornerLean entered, a rope_lean hash in afx/k26 during the hold, back-to-pad distance from X
rows. Then REPORT.md + parent report.

## 12. Beat (b) re-proof (ab27) — §10a trap fix TESTED, bar FAILED (2026-11-29)

### 12a. Run
- **ab27 — PARTIAL, page crashed, OOM-killed.** Launched 16:42Z (quiet box: load 2.42, no hogs; beat-(b) clips pre-warmed 43/43). Server :8765 relaunched after restart #34 (boot ~16:35Z), serving v1.6.0 (9,423,770 B, "1.6.0" 7x, "HX-0.15" 1x). Boot: menu 1 s, startFight 16 s, fight 30 s, models 42 s, samplers true/true. Gate warned (8-min bound, poll 15/120); bricks parsed 774 s. EV-TIMEOUT #1–#2 + LOAD null early, then recovered (same as ab26).
- Marks reached: idle fr 1, calib fr 36, corner_setup fr 118, corner_approach fr 132, corner_lean1 fr 137, corner_exit fr 359. **The page (Chromium renderer) crashed at ~1809 s (fr ~360, right after corner_exit)** — run.log lines 36+ are a solid block of `EVALERR page.evaluate: Target crashed`. The driver looped on those errors for ~82 min (harness defect — R25's abort-on-3-consecutive-crashes did not trigger; the EVALERRs evidently don't count in that path) until the session was OOM-killed at ~18:34Z (oomKills:1) and restart #35 (boot ~18:34Z) SIGTERMed the server. **lean2, slump, slump→down, getup-settle never ran.** 178 frames (fr 2–356), S 364 / X 362 rows (fr 0–360), samples.partial.json 659,655 B. Run dir: runs/wiring-20261129-ab27/ (samples.json is a copy of samples.partial.json for the evidence script).
- P1 is STING (rig2k) in all rows (sting_havoc89.glb) — the joinPoll guard holds. P2 VIPER (idle 240 / attack 122). P1 hp 10000 → 9941 (VIPER hit it during the hold).

### 12b. What happened at the trap — the fix did NOT make it fire
- **Teleport (fr 134):** driver sets P1 to (3.18, 2.18), vx=vz=0; inC=false at the moment of the set (expected).
- **fr 135:** P1 appears at **(3.103, 2.067), state `falling`, ragdoll OFF** — the engine clamped x to 3.103 and z to 2.067. **Both new thresholds are satisfied (|x|=3.103 ≥ 3.05 AND |z|=2.067 ≥ 2.05) — yet `_inCorner` is null.**
- **fr 136:** (3.103, 2.025) — z already below 2.05. **fr 137:** state `stumble`, z=1.939. **fr 139:** z=1.422 (a −0.49 m jump in one frame — a state-transition snap, not a walk). **fr 143:** ragdoll ON (and it never turns off). P1 then slides along the edge to (3.103, −1.984) by fr 360, still stumbling, ragdoll on, zone APRON, hips y 0.283 (on the mat).
- **Zone occupancy:** 22 frames total satisfy BOTH |x| ≥ 3.05 AND |z| ≥ 2.05 — fr 135 (1 frame, +z corner) and fr 279+ (21 frames, −z corner, where P1 slid to the opposite corner). **_inCorner is null in ALL 362 X rows; _corneredT null in ALL rows; cor.s null, cor.t 0 in all rows.** CORNER.status() at all three checkpoints: enters cornerLean 0, cornerSlump 0, releases 0, slumpToDown 0. **No rope_lean hash ever appears in afx** (afx is idle:A55F81B6E80E4928 fr 4–141, then null from fr 142 on — the idle clip fades w 1 → 0.44 and dies when the ragdoll takes over).
- **Back-to-pad distance** (pad at 2.82/1.89; post at 3.05/2.05): pad min 0.284 m / mean 3.368 m / max 5.506 m (all rows); during the lean1 hold (fr 137–294) pad min 0.284 / mean 1.763 / max 4.246 m. Post min 0.056 m. P1 touches the post for one frame, then averages 1.76 m from the pad during the "hold" — it is sliding away, not leaning.
- **State timeline:** idle fr 0 → falling fr 135 → stumble fr 137 → (still stumble fr 360). Ragdoll OFF fr 0 → ON fr 143 → (never off).

### 12c. Why — the mechanism (read the trap code, fix/BANNON_v150.html byte ~2115874)
- The trap wrapper IS present with the right thresholds: `const atX=Math.abs(this.x)>=HX-0.15, atZ=Math.abs(this.z)>=HZ-0.15;` + `if (atX && atZ){ vx=0; vz=0; if(!_inCorner){ _inCorner=(x>0?'R':'L')+(z>0?'F':'B'); _corneredT=0; ... } _corneredT+=dt; } else { if(_inCorner && _cornerPose!=='ropeDrape'){ _inCorner=null; _corneredT=0; ... } /* rope rebounds */ }`. Gate: `window.CORNER_PHYS!==false && !this.ragdoll && typeof ARENA_HALF!=='undefined'`. **Nothing in the HTML ever sets CORNER_PHYS=false** (only a comment, the gate, and a MANIFESTO registration) — the gate is open. The sampler reads the real `f._inCorner` (harness line 99: `inC: f._inCorner||null`), so null is genuine, not a read artifact. A second `_inCorner` writer exists (GROUND_REACT wrapper, thresholds 3.14/2.14, sets a boolean) but it only writes when `onRope && spd>0.7` — onRope is false at fr 135 (3.103 < 3.14, 2.067 < 2.14), so it did not overwrite anything.
- **The trap had exactly ONE frame with the gate open and both thresholds met (fr 135).** After fr 143 the ragdoll is ON, and the trap's `!this.ragdoll` gate blocks it permanently — that is why the 21 frames at the −z corner (fr 279+) never fired. Even if the trap had fired at fr 135, the else-branch would have cleared `_inCorner` at fr 136 (z=2.025 < 2.05) and `_corneredT` could never reach the 0.4 s the lean needs.
- **The teleport itself defeats the lean.** It puts P1 at (3.18, 2.18) with vx=vz=0; the engine treats the jump as a fall (`falling` fr 135 → `stumble` fr 137 → ragdoll fr 143) and the physics slides P1 out of the zone in ~1 frame. The slide also blocks cornerStep's entry gates independently: it requires state idle/walk (P1 is stumble) and `!f.ragdoll` (ragdoll is on from fr 143). So the threshold fix addressed the wrong half of the problem: the zone is now reachable, but the fighter does not STAY in it, and the entry method puts the body in a state the lean cannot accept.
- **What the follow-up fix must do (pick one — a design decision for the follow-up lane, not this one):** (a) PIN the fighter in the trap when it fires — the treeOfWoe/ropeDrape holds in the SAME wrapper already do this every frame (`this.x=sign*(HX-0.03); this.z=sign*(HZ-0.03)`); the trap's if-branch only zeroes vx/vz and does not pin, so the physics walks the fighter out. Pin to a reachable point (the post, not HX-0.03=3.17, which the root cap would fight). (b) Use a WALK entry instead of the R26 teleport — a walking fighter stays idle/walk with no ragdoll, which is what cornerStep wants; ab21's walk was abandoned for slowness under contention, never actually tested against the trap. (c) Relax the trap's `!this.ragdoll` gate and/or cornerStep's ragdoll gate so a stumbled fighter can still be trapped. The smallest change is (a) the pin; (b) is the most faithful to how the game actually plays.
- **Driver harness defect (not a bar item):** after the page crashed at ~1809 s, the driver looped `EVALERR page.evaluate: Target crashed` for ~82 min instead of aborting (R25's abort did not trigger) — it burned the run window and memory until the OOM kill + restart #35 ended it. A crash-loop abort (exit on N consecutive target-crashes in ANY ev path) is owed to the harness before the next long beat (b) run. The long-run OOM risk is also real: box Mem 7934 MB total, 5745 used / 235 free at 18:35Z (post-restart); disk 124G/150G (84%), 26G free — the disk has filled back up from 77%.

### 12d. §10a bar — verdict per item (ab27)
| Bar item | Result |
|---|---|
| _inCorner true (e.g. 'RF') | **FAIL** — null in all 362 X rows, including the 22 frames where both thresholds held (fr 135 + fr 279+). |
| _corneredT > 0.4 s | **FAIL** — null in all rows; _corneredT never accumulates (the zone is occupied for 1 frame with the gate open). |
| cornerLean entered (ST.enters.cornerLean ≥ 1) | **FAIL** — 0 at all three CORNER.status() checkpoints (before / lean1 / after exit). cornerSlump also 0. |
| rope_lean clip hash in afx/k26 during the hold | **FAIL** — afx is idle:A55F81 only (fr 4–141), then null; no rope_lean hash, no groggy_idle hash. k26 null throughout. |
| back-to-pad distance min/mean/max from X rows | **Measured** — pad (2.82,1.89): min 0.284 / mean 3.368 / max 5.506 m (all rows); lean1 hold (fr 137–294): min 0.284 / mean 1.763 / max 4.246 m. Post (3.05,2.05): min 0.056 m. |
**Beat (b) verdict: TRAP STILL NOT FIRING.** The v1.6.0 threshold fix (3.05/2.05) made the zone reachable — P1 does occupy it (22 frames) — but the trap does not produce a durable `_inCorner`, `_corneredT` never accumulates, and no lean ever enters. This is a NEW failure mode, not ab23's (ab23: the zone was unreachable). One re-proof attempt used (ab27); no blind retry — the next step is a follow-up lane that fixes the dwell/entry (trap pin and/or walk entry and/or ragdoll gate) and then re-proves. The later beats (lean2, slump) never ran (page crash at fr ~360) but they depend on the same trap firing, so they would hit the same wall; a retry would reproduce this verdict, not change it.
Own-eyes (lean1 contact sheet): frame 1 P1 stands at the corner right after the teleport; frames 2–6 P1 is down on the mat (crumpled heap) while VIPER stands — no lean, P1 never gets up. The video matches the numbers. Overhead camera is poor (same as ab24/ab26); the numbers (inC/cT null, states, z trajectory) are the proof.
Evidence: wiring-beat-b-reproof-20261129.mp4 (623,466 B, 480×270, 15 fps, 11.87 s, 178 frames, ffprobe-verified) + 5 contact sheets (idle, calib, corner_setup, corner_approach, corner_lean1 — corner_exit sheet skipped: frames stop at fr 356, before the fr 359 mark). Staged to PR #631 (see §12e).
### 12e. Staged
Staged as commit e116bc9924b5b9283c13ee6c99013b81e1d9de47 (base head bfc97e8c matched; first attempt failed at the tree POST — GitHub timeout HTTP 422; retry succeeded). 9 files, all blobs readback-verified by size+sha: wiring-beat-b-reproof-20261129.mp4 75838cfe (623,466 B), 5 contact sheets, wiring-ab27-samples.json 8b38aa81 (659,655 B, partial — page crashed fr 360), wiring-ab27-run.log b97ab1ef (365,295 B), wiring-proof-results-20261129.md 7e8da280 (69,865 B). PR #631 now head e116bc99, 12 commits, 60 files, OPEN, MERGEABLE (verified by independent API readback).
### 12f. Next
- REPORT.md + parent report (per-beat verdicts: beat (a) BINDING PROVEN with the kd2 gap; beat (b) TRAP STILL NOT FIRING, follow-up lane owns the trap dwell/entry fix).
- Follow-up lane (not this one): trap pin and/or walk entry and/or ragdoll-gate relaxation, then beat (b) re-proof; harness crash-loop abort; beat (c), run 2 (c+r via SCEN='r4'), idle/walk auditions, r4 regression. The kd2 get-up collapse (move-lock or ragdoll-settle gate) is the parallel follow-up.
- Server :8765 relaunched after restart #35 (proc_4130d3781e52, log serve-gh-restart35.log, 200, v1.6.0) — left running, do NOT kill it. Restart #36 due ~20:30Z.
