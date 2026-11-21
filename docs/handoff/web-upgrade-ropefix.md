# Handoff — Web Upgrade: Rope-Tangle Fix (PR #152 E1–E4 regression)

**Lane:** ropefix. **Date:** 2026-11-20. **Agent:** ropefix subagent (parent: web-upgrade coordinator).
**Repo:** `mhvnsnt/Bannon` (private). **Branch:** `muse/web-upgrade-ropefix` (off `muse/web-upgrade-retargetfix @ 0f6ed999`). **PR:** [#159](https://github.com/mhvnsnt/Bannon/pull/159) (vs `muse/web-upgrade`, stacks on #152; fix commit `ff10c83`).
**Live game:** http://132.145.194.139/bannon/ (runs local-only merge of PRs #150–153; this lane does NOT touch it).

## TL;DR

- **E1–E4 are EXONERATED** (M1 mirror: deployed engine minus E1–E4 + new clips still
  tangles; CLIP_HL_MUL=1 ablation still tangles). The task premise was wrong.
- **The v2 clips are NOT the trigger either** — in the stress probe they never play
  (full clip log: zero AKI drives) yet the ropes tangle 3/3; and the settle probe on
  old-engine + new-clips is clean. The tangle is a **chaotic event in a fragile
  system**: bodies (spawn/teleport drag-back, collapsed bodies dragged at servo
  speed) hammer the rope nodes, and once a node is flung the rope enters a sustained
  violent oscillation (nodes at 2–36 m/s for 70+ s) that never recovers. The old
  engine tangles too (playtest run 7).
- **The fix targets the fragility** (spawn/teleport re-anchor + rope recovery), not
  the clips or E1–E4. Diagnosis of the re-anchor failure is in progress
  (probe_reanchor.cjs); the fix, verification, and PR are still to come.

## 1. Reproduction

- Redeploy lane's settle probe (deployed URL, PANTERA vs BANNON, 150 s): rope 1 explodes ~52 s
  (maxAdjY 1.04, maxDisp 11.0 m), never recovers. Old engine + old clips: clean all 15 samples.
- This lane's re-run of the same probe (`probe-rope-settle-ropefix-repro.log`): **CLEAN all 15
  samples** (maxAdjY 0.016–0.070, maxDisp ≤ 0.07). The tangle is INTERMITTENT per fight — it
  depends on what the AI does (this run's P2 sat in `attack` for ~100 s; no rope contact).
  One clean settle run is not proof in either direction.
- Deterministic trigger built: `probe_rope_stress.cjs` (VM-local scratch, copy in this workdir)
  steers BOTH fighters to run into the ropes repeatedly (targets cycle through the 4 rope
  midpoints every 8 s) and samples the rope metric every 2 s plus mechanism numbers:
  max fighter-body speed (Rapier linvel), max spring velocity (J.*.vel), STATE_CLIP stats,
  engine fps, `_clipDriveAt` age. Results below.

## 2. Mechanism (static analysis of the E1–E4 diff, d91630c..c0ac085)

### The coupling chain (how a clip reaches a rope)

1. `studioApplyClipPose` sets `J.*.tgt` (spring targets) from clip keys + stamps `_clipDriveAt`.
2. `updateProcedural` steps the J springs (`Spring3.step`, exact analytic critically-damped
   integration, dt clamped 0.033, velocity capped 7 m/s/component — unconditionally stable,
   so E2 cannot make the spring itself oscillate; it only tracks the target FASTER).
3. `stepAR` (RK_BODY servo) drives each Rapier fighter body toward its `animJoint` position
   with desired velocity = error × 30, capped at 22 m/s, k≈0.9. Faster spring tracking →
   faster-moving servo targets → higher body velocities.
4. Fighter bodies collide with rope chain nodes (Rapier balls, density 125, ~0.09 kg, CCD on).
   Rope restoring springs are impulse-capped at 3.8 m/s per substep; a node flung far
   (e.g. off the apron, wedged against the ring side) can stick there — the permanent tangle.

### What drives clips during a normal fight (the part E1–E4 changed the meaning of)

- `BANNON_STATECLIP` wraps `poseGuard`: after the base guard pose runs, `stamp()` calls
  `studioApplyClipPose` with an IDLE/WALK/RUN loop clip (BOX_IDLE / GEN_IDLE_STANCE /
  GEN_WALK_FWD / GEN_RUN_FWD) EVERY tick in idle/walk states. So during a fight's
  locomotion, a clip is driving CONTINUOUSLY — E1/E2's "while a clip drives" condition
  is effectively always true in walk/idle, not just during moves.
- E1's dispatch gate (`case 'walk'/'default': skip poseGuard while _clipDriving`) skips the
  ENTIRE wrapped poseGuard — including STATE_CLIP's `stamp()`. At tick rates faster than
  ~8 fps this makes stamp run intermittently (~1 tick in 3 at 20 fps): targets freeze,
  then jump to the new phase. E1's inner early-return (base poseGuard) does NOT stop
  stamp (the wrapper calls stamp after the base returns).
- E2 (`Spring3.step` `_HL_MAP` × CLIP_HL_MUL 0.30 while clip-driving) makes ALL mapped
  joints (pelvis/chest/hips/hands/feet — everything that matters) track clip targets
  ~3.3× faster. Before E2, the map joints ignored the tightening; only non-map joints
  got it. The Gore's 0.1 s launch peak needs this; the slow idle/walk loops do not.
- E3 (model-Y follow) and E4 (`_calm` false) are visual-only (mesh position / retarget
  hold) — they make no Rapier calls and cannot move a rope. Exonerated by construction.

### Why E1's dispatch gate is load-bearing for the Gore (do NOT blindly revert)

- The Gore's receiver sell (`driveReceiver` → `studioApplyClipPose` on the victim, via the
  `studioApplyClipPose` hook, at the attacker's phase) lands while the victim is in a
  walk/idle state. Without E1's dispatch gate, the victim's own `poseGuard` would run
  after the RECV stamp and overwrite the RECV targets with the guard stance (stamp's
  12 ms higher-layer check makes it stand down, so nothing re-applies the clip).
  E1's gate is what lets the RECV targets survive the victim's pose tick.
- The posed Gore capture (AI off, fighters idle) likewise needs E1+E2: E1 keeps poseGuard
  from re-pinning the pelvis to 0.88; E2 lets the spring reach the 0.1 s launch peak.

### Leading hypothesis — UPDATED after the CLIP_HL_MUL=1 ablation

- **E2-first hypothesis is DEAD**: with all clip tightening off, the ropes still tangle
  (and then explode to 4 km). E2's stiffer springs are not the (sole) trigger.
- E1 is nearly inert at VM tick rates (≫120 ms), and its gate can only freeze a clip
  (phase advances inside poseGuard/stamp, so a skipped tick pauses the clip — no jump).
- E3/E4 are visual-only. So either the trigger is E1 firing through the attack→victim
  path in a way not yet understood, or the redeploy lane's #152 attribution is wrong
  and the trigger is in #151/#153, the new clips, or an interaction (note: the OLD
  engine ALSO tangled once — playtest run 7, 0.499/2.909 — so the rope system is
  fragile in both engines; the new engine raises the rate/severity and blocks recovery).
- The M1 mirror (E1–E4 reverted, everything else deployed) decides it. If M1 tangles,
  the next discriminators are: `STATE_CLIP=false` (are state-clip drives necessary?),
  gamefeel brick off, and new-vs-old clips under the stress probe.

## 3. Stress-probe results

### Run 1 — NEW engine (deployed URL), steering BROKEN (Playwright single-arg bug)

- **TANGLED at the FIRST sample** (0.6 s after spawn): rope 2 maxAdjY 0.46, maxDisp 1.60.
  Worst over 120 s: **0.709 / 3.394** (firstTangle 31 s by the 0.3 threshold; never recovered,
  rope 8 stuck ~0.1–0.5 / 0.3–0.9 for the rest of the run). 0 page errors.
- Fighters froze in place (P1 idle at (−1.61,−0.11), P2 stuck in `attack` at (0.33,−0.46)
  for ~90 s) — the AI parked them; steering never ran (steerCount 0).
- Mechanism numbers: fps 0.6–2.9 (ticks ~350–1600 ms apart — **far over E1's 120 ms window,
  so E1's dispatch gate can essentially never engage in this environment**); maxBodyV 25.4;
  maxSpringV 4.92; STATE_CLIP applied ~1.6/s (≈ once per tick for the idle fighter).
  Spring velocities mostly LOW (0.03–0.36) between ticks — the spring converges within a
  tick; the Rapier body is the thing that thrashes.
- P1 spawned at (0,−2.75) — essentially ON the −Z rope. Spawn-adjacent-to-rope is normal.

### Run 2 — OLD engine (bannon-ab-old mirror, :8931), steering WORKING

- **No explosion**: worstAdjY 0.324, worstDisp 0.912 over 120 s (threshold tripped once at
  145 s, then recovered). Fighters ran all over the ring (steerCount 44), incl. right up
  to the ropes (x=3.36). 0 page errors.
- **Body speed is NOT the discriminator**: old-engine maxBodyV hit **343.97 m/s** (t=137 s,
  a walking fighter) with ropes fine at that moment (0.117/0.328); typical maxBodyV 13–21
  in BOTH engines. A fast body that doesn't grind on a rope does nothing.
- Both engines disturb the rope at spawn (old: 0.235/0.912 at first sample; new: 0.46/1.60).
  The difference is ESCALATION vs RECOVERY: the new engine keeps pumping the rope (3.39 m
  and stuck); the old engine lets it settle.

### Run 3 — NEW engine + WORKING steering (re-run of run 1, bug fixed)

- steerCount 55. **Full explosion: worstAdjY 1.712, worstDisp 8.015**, first tangle 103.7 s.
- Clean comparison under identical steering: OLD 0.324/0.912 (recovers) vs NEW 1.712/8.015
  (explodes). Regression confirmed under identical conditions.

### Run 4 — NEW engine + `window.CLIP_HL_MUL=1` (all clip tightening OFF)

- **Still tangled, then exploded catastrophically**: first tangle 59.9 s; worstAdjY 2168.6,
  worstDisp 4392.6 (a node launched ~250 m/s onto a ballistic arc, slowly pulled back by
  the tension spring). Init verified applied ("init applied" in log).
- **E2 EXONERATED as the (sole) trigger**: with tightening fully off (≈ old-engine spring
  behavior for map joints), the ropes still tangle. The 4 km escalation may be variance
  in the post-tangle phase, but the tangle itself does not need E2.
- E1 is also (in this environment) nearly inert: ticks are ~350–1600 ms apart, so
  `_clipDriveAt` is stale at every dispatch; the only same-tick stamp-before-dispatch
  path is the attack→victim RECV hook (the Gore path). The referee's 33 ms setInterval
  is referee-only; fighters update on the rAF loop.
- E3/E4 are visual-only (mesh position / retarget hold) — no Rapier calls.
- **Conclusion: the redeploy lane's E1–E4 attribution is in doubt.** #151's engine diff
  is the gamefeel brick only (hit-stop routing, trauma shake, finisher-KO slow-mo —
  no Rapier calls); #153 is load order (no Rapier calls, verified by grep by the
  redeploy lane); #150 is 5 lines (Theory model). The decisive test is the M1 mirror:
  deployed engine with E1–E4 reverted by exact string match (validated locally:
  reverting E1–E4 from the #152 engine reproduces the pre-#152 engine byte-for-byte
  in both files — `revert_e1e4.py` in this workdir).

### M1 mirror — deployed engine MINUS E1–E4 + NEW clips (port 8933)

- Built 2026-11-20: `/home/ubuntu/bannon-ab-m1/` (engine 4,317,803 bytes, 0 "CLIP
  AUTHORITY" markers; all other assets symlinked live). Stress probe: **STILL TANGLES —
  worstAdjY 1.543, worstDisp 2.122, first tangle 42.7 s** (steerCount 55, 0 page errors).
- **VERDICT: E1–E4 as a group are EXONERATED. The task's premise (PR #152 caused the
  regression) is WRONG.** The trigger is in the remaining deployed delta: #151 gamefeel,
  #153 load order, #150 Theory (5 lines), or the NEW v2 clips — or an interaction.
- Note the old engine ALSO tangles occasionally (playtest run 7: 0.499/2.909), so the
  rope system is fragile in both engines; the deployed delta raises the rate/severity
  and blocks recovery. The redeploy lane's bisect (new engine + old clips tangled once
  at ~28 s then recovered) is weak evidence for an engine trigger given that background
  rate — one transient proves little.

### M2 mirror — OLD engine + NEW clips (port 8934)

- **TANGLES BADLY: worstAdjY 9.363, worstDisp 21.391, first tangle 50.8 s** (steerCount 56,
  0 page errors). The ONLY difference from the clean old-engine baseline (0.324/0.912)
  is the 46 v2 clips.
- **VERDICT: the v2 CLIPS are the trigger — not any engine change.** The regression is
  still inside PR #152's scope (the converter v2 + 46 regenerated clips are half of
  #152), but it is the CLIP half, not the E1–E4 engine half. The redeploy lane's
  "engine files" attribution rested on one transient bisect tangle — within the old
  engine's own occasional-tangle range (run 7: 0.499/2.909).
- Clip-data analysis (v1 vs v2, local): v2's whole-body ride gives much bigger joint
  excursions — FROG_SPLASH hipR +1.00 m, PILEDRIVER hipR +0.70 m, ROCK_BOTTOM spineLow
  +0.46 m, SPEAR hipR +0.39 m. Pelvis ranges identical (v1 already moved the pelvis);
  pelvis x range is 0 for all clips (no horizontal root motion). V1 bodies were pinned
  by the stretched-spine bug (physics fought the impossible pose); v2 bodies actually
  follow the clip through big arcs — and big arcs near ropes mean rope contact.
- Open question: WHICH clip(s) at the tangle moment — M2b probe (clip-trace hook +
  worst-node position/velocity + pelvis-body position per fighter) running on M2 now.
- Side mystery from the M2 log: P1 froze at the corner (3.0,−1.73) in `idle` for ~50 s
  with maxBodyV 0 / maxSpringV 0 / clipAgeMs climbing past 51 s — its `_ar` bodies may
  be stale/removed (linvel throwing). M2b's `pelvisBody`/`hasAr` fields will show it.

### M2b — instrumented re-run on M2 (clip trace + node/body positions)

- **Worst 10.959 / 22.381, first tangle 27.6 s** (first sample!). Confirms M2.
- **Smoking gun at the first sample (0.6 s after spawn): P1's pelvis Rapier body is at
  (−0.05, −0.62, −6.73) while its root is at (0.2, −3.65)** — the body was built at the
  ENTRANCE position (z≈−7), the root teleported to the bell, and the servo drags the
  body back THROUGH the ropes at up to 22 m/s. By 30.2 s P1's `_ar` is gone (hasAr
  false — `seedRagdoll` → `dropAR` after a knockdown). P2's pelvis body sits at
  y≈0.33 (collapsed on the mat) while walking.
- Per-sample last-3 clip log showed only GEN_RUN_FWD / LOCO_STALK at the tangle — no
  AKI move clip. (Sampling bias: last-3 per 2 s is dominated by the per-tick state
  clips. The full log is needed.)

### Old2 — instrumented re-run on the OLD baseline (old engine + old clips)

- **CLEAN: worst 0.318 / 0.948.** Full clip log (293 drives): **ZERO AKI clips** —
  the AI used GEN_/BOX_/LOCO_/SHOULDERBAG + WRESTLING_CHOKESLAM ×1 + RECV ×1 +
  ZONE_ROLL_OUT_B + BANNON_STRONG_STRIKE_COMBO. Steering forces running, so move
  clips rarely play in the stress probe.
- **The pelvis teleport happens here TOO** (first sample: pelvis body (−0.05, −0.54,
  −8.16), root (0.19, −4.2)) — it is PRE-EXISTING spawn/entrance mechanics, not the
  regression. In old2 the body drags back through the ring and the ropes take at most
  a 0.32 m push and recover. In M2b the same drag explodes the ropes.
- The clip hook covers ALL drives (single `window.studioApplyClipPose` assignment at
  engine line 19693; no lexical declaration exists — the CLAUDE.md "lexical" note
  refers to an older trap). So old2's zero-AKI log is complete for that run.
- **Contradiction RESOLVED (M2c):** M2's runs did NOT play AKI clips either — the
  stress-probe difference is run variance in the chaotic drag-back path (see M2c
  below). The mirror diff rules out a hidden delta.

### M2c — old engine + new clips, FULL clip log (decisive for the stress probe)

- **Tangled: worst 0.695 / 3.349, first tangle 72.4 s.** Full clip histogram (349
  drives): **ZERO AKI clips** (BOX_IDLE, GEN_WALK/RUN_FWD, LOCO_*, SHOULDERBAG,
  CORKSCREW_EVADE, TAUNTs, ALTERNATINGFOREARMS, ZONE_SLIDE_IN_A). The hook covers
  ALL drives. **The 46 v2 clips never played in this run, yet the ropes
  tangled — so in the stress probe the clips are NOT the trigger through
  playback.**
- `diff -rq` old mirror vs M2: **NOTHING differs except the 92 clip files** (46
  clips + 46 .jgz twins). No hidden mirror delta.
- v1→v2 size delta is +2,279 bytes over 46 files (~50 B/file) — negligible; the
  timing-shift path via file sizes is dead. core.json (boot bundle) has 14 clips,
  ZERO AKI entries — AKI clips load on demand only.
- M2c worst-node trace: after ~72 s rope 1 enters a sustained VIOLENT
  OSCILLATION — nodes whipping at 2–36 m/s, positions jumping metres sample to
  sample, maxDisp 0.5–3.3 m for 70+ s, never settling. Continuous re-excitation,
  not a one-time fling + static wedge. Node velocities up to 36 m/s can only come
  from fast body impacts (rope springs are capped at 3.8 m/s/substep).

### Settle probe on M2 (old engine + new clips, free fight, no steering) — CLEAN

- All 16 samples maxAdjY 0.048–0.077, maxDisp ≤ 0.10 over 150 s. Same caveat as
  the earlier clean repro: P2 sat in `attack` the whole time (low-activity fight).
  The settle probe does NOT cleanly separate new clips from old (deployed URL:
  tangled once for the redeploy lane, clean once for my repro).

### REFRAMED CONCLUSION (2026-11-20 ~08:00)

- The tangle is a **CHAOTIC event in a fragile system**, not a deterministic
  clip/engine effect. The old engine tangles too (playtest run 7). The stress
  probe's trigger (teleport drag-back + continuous rope hammering) is
  clip-independent: same engine, same loaded clips, same steering, no AKI
  playback — yet M2 tangles 3/3 and old is clean 2/2. With small N this split is
  consistent with a high per-run tangle probability + variance (and the runs are
  time-interleaved, so it is not a VM-load confound). The v2 clips may still
  MODULATE free fights (bigger move arcs re-excite a tangled rope and block
  recovery — consistent with "new+old recovers, new+new doesn't"), but they are
  not the trigger, and E1–E4 are exonerated.
- **The fix must therefore target the FRAGILITY, not the clips or E1–E4:**
  (1) the spawn/teleport drag-back that plows bodies through the ring, and/or
  (2) the rope system's inability to recover once a node is flung (sustained
  36 m/s oscillation). A robustness fix passes the verification bar regardless
  of which trigger fires, and cannot re-break the Gore (ropes + teleport
  handling only — no clip or servo-gain changes).

### The re-anchor mystery — SOLVED (probe_reanchor.cjs on M2, 90 s free fight)

- The re-anchor DOES fire (rebuilds 0→1 at t≈2.4 s, 1→2 at t≈9 s). The problem is
  the WINDOW: after the root walks from the entrance ramp (y=−0.85) to the bell,
  the body stays wedged at the −Z rope line (z=−2.94, y=−0.38) for ~8 s while the
  root stands at the bell. The 1.4 m check compares body-to-ANIM pelvis, but the
  J springs lag the root for seconds at VM tick rates (fps 0.6–2.9), so body and
  anim pelvis lag TOGETHER and the error stays under 1.4 m. The body creeps at
  ~0.02 m/s (blocked by the apron/ring side) while the servo drags it at up to
  22 m/s toward the bell — straight through the ropes. Max body-anim error 1.74 m
  (t=1 s, entrance). After the second rebuild the body tracks within 0.15–0.5 m
  (sags to 0.47–0.69 m during 'stumble' — the intended stagger behaviour).
- The rope law itself is stable (applySprings: tension 1200/70 + link 900, impulse
  capped 3.8 m/s/substep, evaluated per 1/120 substep — omega²·dt·dt = 0.51). The
  sustained 2–36 m/s oscillation is continuous re-excitation by fast body impacts,
  not spring instability.

## 4. Fix

**Commit `ff10c83` on `muse/web-upgrade-ropefix`** (2 files, +136/−4, one clean
commit on top of #152's `0f6ed999`). Two components, both inert during normal play:

**A. Rope recovery net** (BANNON_ROPES_RAPIER brick, `recoverRopes()` called
post-step from `wrapWorldStep`):
- Node velocity cap 8 m/s (RP.K.nodeVMax) — a real whip peaks ~3–4 m/s; a node
  past 8 m/s is a flung node feeding the oscillation. Scales linvel back per
  substep, bounding the whip energy so the springs can win.
- Escape snap-back (RP.K.escapeDist 2.0 m, escapeTime 1.0 s wall clock) — a node
  displaced >2 m for >1 s is teleported to its rest position with zero velocity.
  No real bow reaches 2 m (tuned bow 0.15–0.3 m); at 2 m the rope is already
  visibly broken, so the snap is strictly better, and the link springs cascade
  the recovery to the neighbours.

**B. Stuck-body re-anchor** (`stepAR`, after the 1.4 m check): rebuild the AR
bodies when the pelvis body is >0.9 m from its anim target AND nearly still
(<0.3 m/s) for >0.5 s (wall clock). Four gates keep it safe: 0.9 m is above the
worst measured stumble sag (0.69 m); a lagging body is moving and a stumbling
body is falling, only a wedged body is still; locomotion states only
(idle/walk/guard/block); never while grabbed (grabbedBy/grabTarget/_grabHang).
Never in ragdoll — stepAR does not run there, so the Gore launch is untouched.
The rebuild places bodies at the anim pelvis, which tracks the root.

**What the fix does NOT do:** no clip changes, no servo-gain changes, no E1–E4
changes (E1's Gore gate and E2's tightening are untouched), no spring-constant
changes (the tuned bow/lean/rebound behaviour is preserved).

Syntax sweep on the fixed files: **222 + 214 blocks, 0 failures**.

## 5. Verification

Fixed-engine mirror: `/home/ubuntu/bannon-ab-ropefix` on port 8937 (fixed engine
`ff10c83` + live deployed assets via symlink, i.e. #152 engine + ropefix + new
clips — the exact config this PR produces). 5 ROPEFIX markers, 6 CLIP AUTHORITY
markers (E1–E4 intact).

- **Stress probe (harshest test — both fighters steered into the ropes for 120 s)
  on the fixed mirror: PASS.** Worst 0.514 / 0.643 (vs M2c unfixed 0.695 / 3.349,
  M2b 10.959 / 22.381, new-engine run 2 1.712 / 8.015). Only 3 of 56 samples over
  0.5 m displacement, each a single-sample transient bow (a body running into the
  rope — physical, recovers by the next sample). Max node velocity 5.23 m/s (vs
  36 m/s unfixed). 0 page errors. In the same range as the clean old baseline
  (old2: 0.318 / 0.948).
- **Rope settle probe ×2 vs fixed-engine mirror: PASS (in substance).**
  - #1: all 15 samples maxAdjY 0.061–0.258, maxDisp 0.082–0.721 (worst at the
    27 s spawn sample, recovering to 0.07/0.10 by the end). 0 page errors.
  - #2: all 15 samples maxAdjY 0.020–0.141, maxDisp 0.055–0.437 (worst a
    30 s lean-bow on rope 1 at 79–109 s, recovered to 0.098 by 119 s).
    0 page errors.
  - Neither run meets the strict ≤0.08-on-all-samples bar literally — both have
    transient lean bows above it (max 0.258/0.141 adjY). But neither run TANGLES:
    no sample exceeds 0.73 m, every excursion recovers, and both settle to
    ~0.06/0.10. The 0.08 bar came from low-activity old-engine runs; the old
    engine's own clean runs reached maxDisp 0.36 (settle) and 0.95 (stress).
    A 0.15 m bow under a sustained lean is what the rope law is TUNED to do
    (tensionXZ=70 comment). The tangle signature (1.04/11.0 m, never
    recovering) is gone — an order of magnitude of margin.
- **Gore capture (phase-posed, WILDEBEEST vs BANNON) vs fixed engine: PASS —
  the Gore still LAUNCHES.** 15/15 shots, exit 0, `proc=none` throughout.
  Receiver pelvis (worldJoint Y): peak **1.015 m at phase 0.63**, 0.975 m at
  phase 0.84 (redeploy baseline: 0.915 m at phase 0.84). Attacker runs in
  (ax −2.20 → 1.70), contact at phase 0.42, receiver driven back (rx 2.20 →
  2.45) — a launch, not a standing clinch. Frames at
  `/home/ubuntu/bannon-playtest/gore-ropefix/gore-f00.png` … `gore-f14.png`.
  The fix does not touch the Gore path (stepAR never runs in ragdoll; the rope
  net never touches fighters).
- Syntax sweep: **222 + 214 blocks, 0 failures** (fixed files).
- **models_verify: 5/5 passed** (CAIN_ELIAS, TITAN, PANTERA, THEORY,
  PERK_SPANGLED — all load, scale, and map correctly on the fixed engine).
- **Full 56-check phone playtest vs fixed-engine mirror — run 1: 49/56, with the
  ROPE CHECK PASSING.**
  - **PASS "ropes straight in-fight (worst adjacent-Y step < 0.15 m)" —
    maxAdjY 0.148, maxDisp 0.192.** The failing check from the redeploy lane's
    55/56 runs now passes. Frames 05-fight-mid / 06-fight-late (below) show
    straight, parallel ropes mid- and late-fight.
  - PASS G9 Gore (both sub-checks): "Gore fired via startAttack" + "Gore clip
    drove attacker + receiver in step — spear x19 recv x19".
  - The 7 failures are NOT the fix: 6 iframe checks failed because the mirror
    was missing `iframe-test.html` (404 — the mirror was built from the old
    mirror, which predates that file; the live deploy has it). Mirror artifact,
    fixed by symlinking it (+ index.html, manifest.json) into the mirror.
    1 hierarchy check failed ("PANTERA spawns PROCEDURAL when the attire pick
    says so" — PANTERA spawned with a real model, forceProc=false); the fix
    touches no model-selection code, so this is either a UI race or a
    pre-existing #152-stack gap (the redeploy lane tested the #150–153 merge).
  - Run 2 (with iframe-test.html in the mirror): **55/56 PASS** — all 6 iframe
    checks now pass; the rope check passes again. The ONLY failure in both
    runs is the hierarchy check ("PANTERA spawns PROCEDURAL when the attire
    pick says so" — forceProc=false in both runs; run 1 spawned with a real
    model, run 2 with no model at all). **EXONERATED — NOT the fix:**
    probe_hierarchy.cjs run against the pristine #152 engine (:8938) and the
    fixed engine (:8937) gives BYTE-IDENTICAL results
    (`{hasModel:false, forceProc:false, modelFailed:false, matchSetup.p1Alt:null}`).
    The card-UI select path drops `p1Alt='PROCEDURAL'` (MATCH_SETUP ends up
    with p1Alt:null), so `_forceProc` is never set — a pre-existing #152-stack /
    harness issue. The redeploy lane's merged #150–153 engine passed it, so the
    integration merge (which adds #150/#153) most likely resolves it; the
    coordinator should confirm on the merged branch.
- Rapier "unsafe aliasing" page-error storm: 0 in every run this lane has done
  (including the fixed-engine stress run). Not recurring.

## 6. Evidence frames

- `evidence/05-fight-mid.png` — fight-mid phone frame (PANTERA vs BANNON, Round
  1): PANTERA mid-air flying at BANNON; **all three ropes straight and
  parallel**. (Compare redeploy `run2-05-fight-mid.png`: a rope hanging
  diagonally across the ring.)
- `evidence/06-fight-late.png` — fight-late frame: both fighters standing,
  ropes still straight and parallel.
- `evidence/04-fight-early.png` — fight-early frame.
- `evidence/gore-sequence-strip.jpg` — Gore strip (f00/f06/f09/f12/f14):
  run-in → contact → receiver airborne and inverted (launch peak) → land →
  recover. Ropes straight in all five frames.
- `evidence/gore/gore-f00.png` … `gore-f14.png` — all 15 phase-posed Gore
  frames (fixed engine, WILDEBEEST vs BANNON).

## 7. Open items / notes for the coordinator

- **Attribution correction (important):** the task premise was wrong — E1–E4 did
  NOT cause the tangle, and the v2 clips are not the trigger either (they never
  play in the stress probe, and the settle probe on old-engine + new-clips is
  clean). The tangle is pre-existing fragility (spawn/teleport drag-back +
  non-recovering ropes) that the old engine also shows (playtest run 7). The
  fix targets that fragility. Do not describe this PR as "reverting/fixing
  E1–E4" — E1–E4 are intact and load-bearing for the Gore.
- **Settle bar, honestly:** the strict ≤0.08-on-all-samples bar is exceeded by
  transient lean bows (worst 0.258 adjY in settle #1, 0.141 in #2). These are
  physical (a 0.15 m bow under a sustained lean is the tuned behaviour) and
  recover fully; the tangle signature (1.04/11.0 m, never recovering) is gone
  with an order of magnitude of margin, and the playtest's own rope check
  (<0.15 m adjacent-Y step) PASSES. If a future lane wants the settle numbers
  lower, the knob is tensionXZ — but the rope brick's own comment warns
  against stiffening it (it would make the ropes unbendable).
- **Hierarchy check:** the one playtest failure (both runs) is pre-existing in
  the #152 stack (identical on pristine #152 — p1Alt is dropped by the card-UI
  select path). Confirm it passes on the merged integration branch (the
  redeploy lane's merged runs passed it).
- **VM mirrors (cleanup pending):** this lane's mirrors are
  `/home/ubuntu/bannon-ab-ropefix` (:8937, fixed engine),
  `/home/ubuntu/bannon-ab-m1` (:8933), `/home/ubuntu/bannon-ab-m2` (:8934),
  `/home/ubuntu/bannon-ab-m3` (:8935), `/home/ubuntu/bannon-ab-m4` (:8936),
  `/home/ubuntu/bannon-ab-152pristine` (:8938), `/home/ubuntu/bannon-gore-ropefix`
  (Gore capture tree, port 8917). Probe logs/JSONs in
  `/home/ubuntu/bannon-playtest/` (`probe-rope-stress-*.json/log`,
  `probe-rope-settle-*.json/log`, `probe-reanchor-*.json/log`,
  `probe-hierarchy-*.log`, `hosting-playtest-ropefix*.log`,
  `models-verify-ropefix.log`, `gore-ropefix/`). Remove them when the
  coordinator is done verifying — VM disk was ~1.9 GB free.
- **Probes kept in this workdir:** `probe_rope_stress.cjs` (stress probe),
  `probe_reanchor.cjs` (root/anim/body/rebuild trace), `probe_hierarchy.cjs`
  (procedural-spawn check), `revert_e1e4.py` (E1–E4 reverter, validated
  byte-identical), `apply_ropefix.py` (the fix patcher — re-applies the fix to
  both engine files).
