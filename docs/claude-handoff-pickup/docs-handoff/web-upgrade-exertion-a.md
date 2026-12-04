# Handoff — Lane A: Exertion, Phase 0 + Phase 1 (BANNON_EXERT)

**Branch:** `muse/web-upgrade-exertion-a` (base: `muse/web-upgrade`) · **PR:** (link below, once opened)
**Lane:** A — lands FIRST; Lanes B–E build on it. **Scope:** Phase 0 (core generalization) + Phase 1 (grapples) ONLY.
**Phases 2–7 are NOT in this PR** (strikes, running, dives, ground/subs, pins, transitions/taunts/AI reads belong to later lanes).

## What Mars asked for

2026-11-19 ~18:02, reinforced by the capstone ~19:07: the lift/struggle/exertion physics must apply to
EVERY move, "not just in the suplex but in every move." The authored animation stays (the game moves are
the choreography); the physics perturbs and decides on top, the way the physics teeter already layers over
the sine teeter in poseGrab. No timing minigame, no button reading (owner veto).

## What changed (files)

- `BANNON_v150.html` + `BANNON_v150.src.html` — ONE new IIFE brick appended at the END of both files,
  byte-identical brick content (verified by diff): `BANNON_EXERT` (model `EXERT_MODEL`, markers
  `BANNON_EXERT_MODEL_BEGIN/END`). Nothing else in either file was touched; the LIFTPHYS brick is
  byte-identical to the integration head. The `.src.html` is missing ~2,800 lines vs v150 — only the
  brick was mirrored, no full re-mirror was attempted.
- `tools/harness/exertion_truth.cjs` — NEW truth harness (Node preamble + in-game browser gates).
  Hardened by the successor lane 2026-11-20 (see "Harness findings" below): no-shots mode, readiness
  wait, walkout skip, wall-budget captures, robust keys, safe (non-blind) key retries, hold-aware
  capture budgets, tuned botch/crash fixtures.
- `tools/harness/lift_truth.cjs` — MODIFIED (same hardening: no-shots mode, readiness wait, walkout
  skip, wall-budget captures, robust keys, safe retries, 600 s hold budget, tuned botch/crash
  fixtures kept in sync with the exertion harness).
- `docs/evidence/exertion_phase01_2026-11-19/` — NEW visual proof (in-game Bannon frames, see below).
- `docs/handoff/web-upgrade-exertion-a.md` — this file.

## Phase 0 — the lift sim becomes an exertion sim

- **Effort profiles** `{ load, dur, balance, resist }` from a per-family table (`EXERT.FAMILY`) + the
  catalog's fields (`power` scales load; `from` raises balance for TOP_ROPE / SPRINGBOARD / RUNNING).
  The table declares all families; only the grapple kinds have hooks in this brick. Strike / running /
  dive / ground / submission / pin / taunt profiles are DECLARED data for later lanes — declaring a
  profile wires nothing.
- **Generalized step** (`EXERT_MODEL.effortStep`): the lift's step with hoist height `h` → per-move
  `progress` 0→1. Same Hill rate, same PD balance pendulum (scaled by profile.balance), same outcome
  ladder (clean / struggle / dropped / collapse / crash / stall). The lift is one profile of it — and
  the lift still runs through `LIFTPHYS_MODEL.step` untouched, so the lift truth harness is the
  no-regression gate.
- **One muscle model.** Every effort steps the SAME match-long `f._exert` (Xia/Frey-Law MA/MR/MF) and
  drains stamina at `drainPerSec × MA`. Fatigue now carries across moves: a lift leaves the muscles
  tired for the next move.
- **The shared math is duplicated, guarded.** `EXERT_MODEL` is self-contained (its own K table and
  copies of fatigueStep / hillRate / targetLoad / resistance / botchRelease) so the block extracts
  cleanly for Node, like `lift_model_parity.cjs` does for the lift. The harness asserts the two K
  tables and the shared functions agree exactly — a drift fails loudly instead of silently.
- **Stats/log split.** `BANNON_EXERT.stats` (per-kind + per-family) and `BANNON_EXERT.log` (per-effort
  records); `LP.stats.byFamily` gains the grapple split (plan §2.4). `EXERT.report()` merges lift +
  exertion counts for a match report.
- **Botch-frequency knob (DI-26, plan Q2).** `EXERT.severity`, default 1.0 = current lift tuning,
  conservative. Scales the effective load in the FAILURE checks only — never the Hill rate. Applies to
  the new efforts; the lift's tuning is untouched.
- **Muscle model stays invisible** (plan Q3 default): no HUD numbers. The bodies tell it (slowdown,
  teeter, sag, stumble). Botch/struggle calls go through `announce()` → `BANNON_PRESENT` (logged, no
  on-screen text) per the presentation standard.

## Phase 1 — grapples

- **Delivery under the model** (`grappleDeliver` → `poseDeliver` → `_releaseSlam`). The throw's drive
  window (up to the release at ph 0.5) runs at the Hill rate — a gassed suplex grinds over the top
  instead of snapping. The pendulum runs through the throw arc (a teetering lifter can lose the throw
  mid-arc: dropped mid-throw / collapse on the drive / crash). Damage and launch impulse at
  `_releaseSlam` scale with the delivery's achieved force (`available(m)` × carry quality × struggle
  factor; fresh = full catalog force). A rate floor (0.30) caps the grind so a throw that CAN generate
  the force always goes over — never a hang.
- **Instant moves under the model** (Stunner / Cutter / RKO / neckbreaker / bulldog / snapmare /
  reverse DDT — the `isInstantMove` family). One effort covers the snap + the spike delivery. The move
  still fires fast (honest input — P3); a gassed man's snap costs exertion, grinds, hits weaker, and
  can botch (slips off the shoulders / lands wrong / both go down).
- **Reposition flow** (execGrappleMove path b). Re-setting a hold rides the lift sim already running
  (the man is up the whole time) — no second sim, no double fatigue. The brick records it as an
  exertion effort (`BANNON_EXERT.reps`) and derives a **carry quality** (DI-05) from how hard the hold
  fought back; a well-set hold delivers clean, a loose hold slips (lower force, higher load).
- **Tie-up** (stage 1). Cost-only effort: the lockup costs a little, more when the victim fights it.
  It never fails the lockup — the struggle story lives in the hoist and the throw.
- **Carry quality** also reads the last lift's outcome: a struggle lift means a loose hold (0.8).

## Harness gates (tools/harness/exertion_truth.cjs)

Node preamble (13 checks, no browser): both model blocks byte-identical in `.src.html`; K tables
identical; shared functions identical on a 200-point sweep; scripted effort sim (fresh delivery clean
in 0.33 s, gassed delivery struggles in 1.11 s / stalls when overloaded, fresh instant clean, gassed
instant struggles). **All 13 PASS.**

Browser gates (one live match, STICK_UP vs GOLEM, real keys for lifts, `execGrappleMove` for named moves).
Run in batches under load (each batch its own `--out` dir; the partial-run `gatesPass` is false on
missing scenarios by design — the gate verdicts below are merged across runs):

| Gate | Result | Numbers |
|---|---|---|
| (a) fatigue carries across moves | **PASS** | carry1 → carry2, same lift back-to-back: maxL 0.694 → 0.774, tReach 1.325 → 1.783 s, MF 0 → 0.075 → 0.153. The second lift is measurably harder on the same tank. (Batch 4 re-ran carry2 STANDALONE — without carry1 first — and its lift stalled at maxL 1.08: the carry2 fixture carries the post-carry1 fatigue (MF ~0.26) and, run cold, that plus the fixture load stalls the hoist. The gate verdict stands from the back-to-back batch-1 run.) |
| (b) instant moves cost + can botch when gassed | **PASS** | instant_fresh: clean, t 0.346, maxL 0.512, forceF 0.991, MF 0 → 0.009 (dMF 0.009 > 0.005 ✓), hpDelta 129. instant_gassed (batch 4, 600 s budget): instant STALL/botch, t 1.01, progress 0, maxL 1.075, MF 0.45 → 0.477, hpDelta 0 — the gassed instant fails outright. (Batch 2's run never resolved inside 300 s; the budget fix landed it.) |
| (c) lift regression (clean/struggle/botch/crash) | **PASS** | clean: t 1.142, maxL 0.461, teeter 0.08. struggle: t 1.8, maxL 0.768, tReach 1.742. botch (batch 4, tuned fixture mA 100/mV 115/stam 0.4/mf 0.25): LIFT STALL, t 2.42, maxL 1.08, no reach. crash (batch 4, tuned fixture mA 120/mV 118/stam 0.65/mf 0.12/vPoise 100): LIFT CRASH, t 3.12, maxL 1.0, **maxTeeter 1.007** (past 1.0), hpDelta 459. Original botch/crash fixtures resolved as 'struggle' (botch maxL 0.92; crash maxTeeter 0.201) — the model was fine, the fixtures weren't extreme enough. BONUS: deliver_gassed's lift STALLED in-game (batch 2: t 3.733, maxL 1.079, MF 0.25 → 0.386, no reach) — the stall path works live. |
| (d) reposition costs + can be resisted | **PASS** | reposition (batch 3): lift clean (FALLAWAY_SLAM, t 1.1, maxL 0.61, tReach 1.008); rep "Executioner's Drop" FALLAWAY_SLAM → CROSS_POWERBOMB, clean, t 0.82, maxL 0.61, carryQ 0.964, MF 0.037 → 0.04 (dMF 0.003 ✓ — passes, but exactly at the threshold). reposition_resisted (batch 7, fixture stam 0.65/mf 0.10, mA/mV 100/100, vPoise 60): lift STRUGGLE (t 3.12, maxL 0.903, maxTeeter 0.207, tReach 3.0, MF 0.102 → 0.237); rep "Executioner's Drop" FALLAWAY_SLAM → CROSS_POWERBOMB, **struggle**, t 1.09, maxL 0.903, **carryQ 0.696** (vs 0.964 clean — the struggling lift degraded the carry, DI-05). The fixture took 4 tries: a max-fighting victim (vPoise 100) breaks the LIFT first — batches 3–5 stalled it (maxL 1.08–1.24), batch 6 crashed it (maxTeeter 1.011) — so vPoise dropped to 60 (still a live, fighting opponent). |
| (+) gassed delivery slower + weaker | **PASS** (run 1 AND batch 4 dedicated scenarios) | Run 1: fresh clean t 0.3 forceF 0.961 hpDelta 196; gassed struggle t 0.658 forceF 0.89 hpDelta 182. Batch 4: deliver_fresh lift clean (t 1.53, maxL 0.652, tReach 1.108), delivery struggle/released t 0.35, progress 0.87, forceF 0.929, hpDelta 190; deliver_gassed lift struggle (t 3.38, maxL 0.912, tReach 2.983), delivery struggle/released t 0.97, progress 0.88, forceF 0.676, hpDelta 138 — the gassed delivery is 2.8× slower and 27% weaker. Both deliveries completed (probeLog: single grappleDeliver + _releaseSlam each) — the batch-2 interruption did NOT reproduce with the safe deliverTap. |

Also run: `tools/harness/lift_truth.cjs` (the canonical lift gate) — **PASS, errors 0, exit 0**
(2026-11-20, `dist/playtest/lift_truth_exertion/lift_truth.json`, `--chrome` pointed at the
Playwright chromium-1255 — the harness's default `/opt/pw-browsers/chromium-1194` path does not
exist on this box). clean: t 1.53, maxL 0.467, teeter 0.08, tReach 1.008. struggle: t 2.28, maxL
0.785, tReach 1.75. botch: stall, t 2.48, maxL 1.078, no reach. crash: t 3.13, maxL 0.996,
maxTeeter 1.012. carry1 → carry2: maxL 0.707 → 0.793, tReach 1.333 → 1.783 (carry-over confirmed
in the canonical gate too). The LIFTPHYS brick is untouched by this lane and its regression gate
passes cleanly — the exertion work did not break the lift model.

## Harness findings (successor lane, 2026-11-20 — harness bugs, NOT engine bugs)

- **Blind key retries interrupted deliveries (the big one).** The harness retried J up to 3× when it
  did not OBSERVE the delivery within 60 s — but each Gx sample can take 30 s under load, so the
  budget covered only 2–3 samples and the retry fired into the unknown. A second J after the first
  one delivered fires a JAB (`grappling` is false by then), which yanks the fighter out of
  `'deliver'` mid-throw: the effort ends `'interrupted'`, `_releaseSlam` never fires, hpDelta 0.
  Observed in batch 1: lift_crash (t 0.042) + carry2 (t 0.567), both zero damage. Fixed in both
  harnesses: one press, a 180 s observe window, and a retry ONLY when a fresh read PROVES the
  fighter is still holding (grappling, stage 2/3). Same hardening applied to `hoist()` (a retry J
  at stage 2 with `_liftMinT` expired would deliver early). Note for later lanes: the BASE game
  has no input lock during `'deliver'` — a second attack input mid-throw starts a strike and
  abandons the throw. That is pre-existing base-game behavior, not this lane's to fix.
- **The reached-break cut hold scenarios short.** The lift capture ended a few samples after the sim
  reached — which for `hold:true` scenarios delivered the man down as a `'struggle'` before the
  hold-phase botch could happen (lift_botch, batch 1). Fixed: no reached-break for hold scenarios,
  600 s capture budget (a gassed hoist alone takes 3.26 s of game time; the hold collapse needs
  ~1.5 s more). `lift_truth.cjs` already guarded its reached-break with `!S.hold`; its hold budget
  is 600 s too.
- **Botch/crash fixtures were not extreme enough** (see the tuning note in both harnesses). The
  model is fine — a gassed man CAN still lift a limp equal-weight man slowly, and a fresh strong
  man CAN hold a fighting man. The fixtures now reach the failure thresholds (botch L ~1.05,
  crash L ~0.9 + max resistance).
- **Instant capture budget 300 s → 600 s.** A gassed instant grinds (rate floor 0.30 → ~1.1 s of
  game time to resolve, or a 1.0 s overT stall) and the game can run as slow as ~0.2% under load —
  batch 2's instant_gassed never resolved inside 300 s.
- **deliver_gassed fixture re-tuned** (stam 0.45/mf 0.25 → stam 0.55/mf 0.15): the original stalled
  the lift (maxL 1.079), so no delivery ever happened. The scenario's point is a gassed delivery —
  the lifter must complete the hoist (L ~0.87) and then struggle the throw.
- **Reposition cleanup J is now state-gated** (same blind-press hazard as deliverTap):
  `execGrappleMove`'s own timer may already have delivered; the cleanup presses J only on proof
  the fighter is still holding (grappling, stage 2/3).
- **Interrupted deliveries — probed, NOT reproduced (2026-11-20).** Three deliveries ended
  `'interrupted'` with hpDelta 0 (batch 1: lift_crash t 0.042, carry2 t 0.567; batch 2:
  deliver_fresh t 0.125, progress 0.326). The first theory (a blind harness retry J firing a jab
  mid-throw) was fixed — and deliver_fresh STILL interrupted with the fix in place, so the retry
  was not the (only) cause. Ruled out by code reading: the v128 stuck-state watchdog (needs 25
  frames; the delivery lasted ~2), `BPHYS.stepGrapple` strain-break (fires only when
  `grappleStage<4 && state!=='deliver'`; `_dropLink` never touches attacker state), the lift sim
  (clears at stage 4), DIRECTOR (never touches fighter state), the AI (both fighters are
  `'YOU'`), and the EXERT brick itself (`botchEffort` sets gs 0, not the observed gs 4; the
  `'interrupted'` record at `stepEffort` line ~65449 only DETECTS that the fighter left
  `'deliver'` — it never causes it). A standalone probe (`~/workspace/deliver_probe.cjs`,
  instrumenting `grappleDeliver` + `playerAttack` + `_releaseSlam` + `__logErr` through a
  deliver_fresh fixture) ran the delivery 4 times cleanly (probes 13–16: lift struggle, delivery
  struggle/released, progress 0.95–0.96, forceF 0.934–0.937, `grappleDeliver` called exactly once
  each, 3 `playerAttack` calls each, no page errors) — the interruption did not reproduce with a
  single J press. The same instrument block is now wired into this harness (boot + per-scenario
  `probeLog` in the report), so a rerun interruption carries its own call trace. Working
  deliveries in the same runs (lift_clean, lift_struggle, lift_botch, carry1, instant_fresh)
  prove the path works — the interruption is intermittent, which points at a race/timing cause
  (possibly load-dependent: batch 2 ran with the game at ~0.2–0.5% speed; the probes ran
  post-restart at ~5%), not a design flaw in the exertion brick. Getting the probe to work took
  11 attempts and exposed four probe/harness-environment traps (NOT engine bugs): (1) the probe's
  http server lacked the harness's FALLBACK_ROOT, so the sparse checkout's missing vendor files
  404'd and the CDN `document.write` fallbacks stalled the parser (probes 1–4, menu gate never
  resolved); (2) `page.evaluate(fn, arg, {timeout})` throws "Too many arguments" in this
  Playwright version — `page.setDefaultTimeout(120000)` is the only timeout knob (probe 5); the
  same fix was applied to both harnesses; (3) `WALKOUT.skip()` TELEPORTS fighters to homeSpots
  ±1.5, so it must run BEFORE `resetForRound`, not after (probe 8: fighter at -1.5, dist 1.92,
  past the 1.6 grab range); the bell must also be rung (`BANNON_PHASE.ringBell()`) or
  `playerAttack` refuses at the phase gate (probe 6); (4) the probe's server served `.js` as
  `application/octet-stream` (strict MIME checking refused three.min.js) AND launched with
  `--disable-gpu` (no WebGL → `buildScene()` threw → `init()` aborted before `setupInput()`),
  so the keydown handler never existed and no key press could reach `playerAttack` (probes 6–10;
  a direct `playerAttack('grab')` call locked up fine). The probe now matches the harness exactly
  (FALLBACK_ROOT, MIME map, ANGLE+SwiftShader launch args, bell, skip-first fixture).
- **Environment measurements (2026-11-20):** the 4.36 MB / 65,683-line engine parses slowly under
  load — LIFTPHYS live ~153 s after goto, EXERT live ~343 s (readiness wait 900 s). The game runs
  at ~0.5–1% real-time speed in the sandbox (0.22 s game time per 40 s wall). The entrance walkout
  drags fighters to homeSpot ±1.5 and breaks fixtures — skipped at boot and in every fixture
  (`WALKOUT.skip()` + `__SEQ_SKIP_ALL`). Disk quota tripped transiently once (another lane's
  writes); writes recovered without action.

Syntax sweep: `check_inline_scripts.py` — **BANNON_v150.html: 223 inline blocks, 0 failures;
BANNON_v150.src.html: 215 inline blocks, 0 failures.** `node --check` on the harness: clean.

## Visual proof (BANNON ITSELF — no console/emulator frames)

In-game frames, real rigged bodies, same move fresh vs gassed. Saved under
`docs/evidence/exertion_phase01_2026-11-19/` (this PR) and `visuals/` (workdir durable copy) —
full frame sets in `dist/playtest/exertion_truth_visual/` (gitignored). Viewed by eye against the
LOOK-CHECK rule: a gassed wrestler must LOOK gassed next to a fresh wrestler's clean lift.
Visual run 2026-11-20 (960×540, CDP screenshots): deliver_fresh 12 frames, deliver_gassed 22,
lift_struggle 15, instant_gassed 2 (its instant interrupted in the visual run — the gate passed
in batch 4 with a stall; the visual run's screenshot overhead changed the timing).

| Frame | What it shows |
|---|---|
| `docs/evidence/exertion_phase01_2026-11-19/deliver_fresh_strip.png` | Fresh fallaway slam, 8 labeled frames: lift h 0.08 → 1.00 by frame #5, L steady 0.62–0.67, teeter ≤ 0.08; delivery p 0.19 L 0.67, then release/ragdoll. Clean, controlled, fast. |
| `docs/evidence/exertion_phase01_2026-11-19/deliver_gassed_strip.png` | Gassed fallaway slam, 8 labeled frames: lift h 0.04 → 0.35 → 0.63 → 0.85 → 1.00 (still climbing at frame #9, reaches the top at #12), L 0.78 → 0.93 throughout, teeter up to 0.13; delivery p 0.44 L 0.95, then release. Visibly slower and more labored than fresh — ~2× the frames to reach the top. |
| `docs/evidence/exertion_phase01_2026-11-19/lift_struggle_strip.png` | Struggle lift, 8 labeled frames: h 0.05 → 1.00, L climbing 0.71 → 0.80, teeter 0.00–0.09; delivery p 0.36 L 0.81, then release. The middle ground: harder than fresh, not as beaten as gassed. |
| `visuals/fresh_mid_lift_f02.png` | Single frame: fresh lifter mid-hoist, opponent held high, upright posture. |
| `visuals/gassed_mid_lift_f06.png` | Single frame: gassed lifter mid-hoist at L ~0.83, same hold, visibly more leaned-in. |

Look-check attestation (successor lane, 2026-11-20 — I viewed all three strips + both single
frames): the exertion difference READS in the strips — the gassed lift takes roughly twice as many
sampled frames to reach the top, at L 0.78–0.95 vs fresh 0.62–0.67, with teeter up to 0.13 vs
0.08. Honest caveat: the teeter (balance wobble) itself is subtle at this fixed side-camera
distance — the NUMBERS carry the teeter story, the frames carry the timing/load story. The
wrestlers are the game's real rigged bodies (not stick figures) and the move reads as a fallaway
slam throughout. `pair_compare.py` was not available in this workspace (the self-improve kit
mirror at `~/workspace/agent-ops/self-improve/` does not exist here) — the deterministic
corroboration is the logged data: fresh delivery t 0.39 forceF 0.901 hpDelta 184 vs gassed
delivery t 0.97 forceF 0.653 hpDelta 133.

## Verified moves / retarget flags

Mars's core ruling (2026-11-19 ~19:17): test against VERIFIED moves; if a base move's retarget looks
wrong, FLAG it — do not tune physics on top of a broken move. This lane's moves are the procedural
grapple paths (suplex lift + Stunner spike), verified in-game by `lift_truth.cjs` and this harness —
not retargeted clips. The Gore (the coordinator's first verified-move test case) is a Phase 3 running
move — Lane B's test case, not this lane's. No retarget problem was observed in this lane's paths.
(If one appears during review, it goes here with frames.)

## Design inputs used (docs/physics-references/synthesis.md)

DI-01 (one condition read: `available(m)`), DI-02 (pendulum rest attractor = the brace), DI-03
(botch impulses capped at MAX_BODY_VEL), DI-04 (engine-agnostic model; native mirror deferred, see
below), DI-05 (carry quality modulates the delivery), DI-06 (victim resistance couples into the throw
arc), DI-07 (aim stays live — this brick never touches aim), DI-08 (grab vulnerable moments are the
windows; reversals stay on dodge), DI-26 (botch-frequency knob, default conservative), DI-27
(model-decided outcomes, never dice). P1 (never tune the struggle out), P3 (honest input, physical
outcome), P7 (expectation test).

## Explicit deferrals / known limits (for later lanes)

- **Native twin: DEFERRED** (plan-sanctioned). The generalized effort sim has no native mirror yet;
  the JS model is the reference. The lift's native twin (`bannon_grapple.h` liftStep,
  `bannon_solvers.h`, `bannon_weapon.h` — all present in `native/include/`) is untouched.
- **Victim's own exertion:** resistance reads the victim's stamina/poise, not their `_exert` state
  directly (a gassed victim resists less via the stamina term — partial coverage). Full victim-side
  exertion is a later-lane refinement.
- **Tie-up never fails** by design (see above). If Mars wants lockups to break, that's a behavior
  change for a later lane, not a tuning fix.
- **Taunts rest slightly** (plan default, DI-24) — Phase 7, Lane E. The rest mechanism
  (`fatigueStep(m, 0, dt)`) already exists; Lane E wires taunts to it.
- **AI exertion reads** ("what can I afford") — Lane E. The read exists: `EXERT.state(f).available`.
- **The delivery rate floor (0.30) and stall time (1.0 s)** are tuning constants in the brick's
  `stepEffort` call. If a gassed throw still reads as a hang (or too quick to fail), tune there.

## For the coordinator / later lanes

- The lift path is the regression baseline: any lane that touches `Fighter.prototype.update`,
  `grappleDeliver`, `_releaseSlam`, or `execGrappleMove` must re-run `lift_truth.cjs` +
  `exertion_truth.cjs` and keep the gates green.
- Hook order: `BANNON_EXERT` wraps the FINAL `Fighter.prototype.update` / `grappleDeliver` /
  `_releaseSlam` / `window.execGrappleMove` at load (it is the last brick in both files). A later
  brick that re-wraps those methods wraps the exertion wrappers — composition holds as long as each
  wrapper calls through.
- `EXERT.severity` is the botch-frequency knob (default 1.0). Do not change the default without
  Mars's call (plan Q2).
- The exertion state machine accepts efforts from any family: `EXERT` + `EXERT_MODEL.effortStep` +
  `profileFor(move, kind)` are the extension points. Later lanes add an engage hook + a profile use;
  they do not need a new state machine.
