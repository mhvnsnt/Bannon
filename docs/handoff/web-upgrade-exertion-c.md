# Handoff — Lane C: Exertion, Phase 4 — Dives (BANNON_EXERT)

**Branch:** `muse/web-upgrade-exertion-c` (base: `muse/web-upgrade-exertion-a` @ 050d073a, PR #160) · **PR:** (link below, once opened)
**Lane:** C — stacks on Lane A (#160). **Scope:** Phase 4 (dives) ONLY.
**Phases 2–3, 5–7 are NOT in this PR** (strikes, running, ground/subs, pins, transitions/taunts/AI reads belong to other lanes).

## What Mars asked for

2026-11-19 ~18:02: the lift/struggle/exertion physics must apply to EVERY move, "not just in the
suplex but in every move." The authored animation stays (the game moves are the choreography); the
physics perturbs and decides on top. No timing minigame, no button reading (owner veto). Phase 4
(plan §3, docs/LIFTPHYS-EVERY-MOVE-PLAN.md): the climb + perch cost, launch + rotation as Hill
efforts, landing impact scaling with achieved force.

## What changed (files)

- `BANNON_v150.html` + `BANNON_v150.src.html` — the BANNON_EXERT brick extended IN PLACE (same
  brick, byte-identical between the two files, verified by diff). The EXERT_MODEL block is
  UNTOUCHED (no model change — all Phase 4 logic lives in the brick IIFE below the model markers).
  Nothing else in either file was touched; the LIFTPHYS brick is byte-identical to the base.
- `tools/harness/exertion_truth.cjs` — extended: 6 new Node preamble sims (climb/perch/flight) +
  8 new browser scenarios (dive × 3, perch × 2, springboard × 3) + 8 new gates.
- `tools/harness/lift_truth.cjs` — UNTOUCHED (the no-regression gate).
- `docs/evidence/exertion_phase04_2026-11-20/` — NEW visual proof (in-game Bannon frames, see below).
- `docs/handoff/web-upgrade-exertion-c.md` — this file.
- `evidence/` (workdir) — full gate JSON + frame sets.

## Phase 4 — dives

- **Climb** (`dive_climb`, load 0.90, balance 0.70, rope drive 0.55). The ascent is a Hill effort:
  progress IS the climb (climbT / ropeClimbT, same overwrite pattern as the delivery's stateTime),
  so a gassed man hauls himself up slowly (fresh 0.59 s, gassed 1.24 s in the model sim) and can
  slip (crash), collapse, or stall on the way up (stall = can't get up, slides back down, no fall;
  anything else = off the ropes, self-damage from the model's botchRelease). Covers BOTH climb
  systems: the corner climb (startClimb → climbT) and the rope climb (startRopeClimb → ropeClimbT).
- **Perch** (`dive_perch`, load 0.70, balance 1.00, rope drive 0.80). A hold, not a traversal: the
  PD pendulum runs ON THE TOP ROPE. A fresh man contains the wobble (maxTeeter ~0.33 in the sim);
  a gassed man's control authority shrinks (spare → 0.35) and the teeter grows until he slips
  (crash at t ≈ 2.9 s in the sim, self-damage + fall) or loses his nerve (stall → climbs down via
  exitAerial, no fall). The teeter layers over the perch sway (same pattern as poseGrab's physics
  teeter) with an arm seesaw (hands windmill with the lateral lean). Covers perch / midrope /
  ropeperch. Voluntary climb-down records 'climbdown' with its earned clean/struggle verdict;
  the auto-exit records 'perch-timeout'.
- **Leap + flight** (`dive`, load 0.75, balance 1.00). The leap costs up front (explosive effort
  at takeoff, 30 substeps at TL×1.15) and sets the flight from the muscle state at takeoff:
  launch impulse → reachF = 0.45 + 0.55×launchF (a gassed dive falls SHORT — the flight lerp is
  shortened, the opponent homing preserved exactly by re-applying it to the restored target);
  rotation → rotF = 0.55 + 0.45×launchF (a gassed flip under-rotates — rotF < 0.8 — and the
  auto-level ease is defeated so the body lands mid-flip, on its back/head); the arc flattens a
  little too (0.7 + 0.3×launchF). The flight's progress TRACKS airT (ballistics, not muscle);
  the effort steps fatigue + the small in-air pendulum and decides the landing verdict. The
  springboard vault is the cost-only wind-up (like the instant's snap): one effort covers the
  vault plant + the flight.
- **Landing.** diveImpact scales damage/impulse by the achieved force at impact (forceF, same
  floor/shape as the delivery's: clamp(avail, 0.35, 1.0), ×0.9 on struggle, floor 0.30) by
  temporarily scaling the shared DIVE_TYPES entry's pow (restored immediately after — the table
  is shared with the Dive Lab). An under-rotated dive that still connects lands wrong (collapse
  outcome, self-damage + knockdown, announce). diveCrash: a dive that lands short of the target
  by > 0.5 m because of the reach shortfall is a model-decided CRASH (self-damage from
  botchRelease); a full-reach miss is a dodge ('missed', effort verdict stands).
- **Stats/log split.** EX.stats.byFamily gains `dive` (climb/perch/dive kinds); LP.stats.byFamily
  gains a `dive` key the same way (plan §2.4). Records carry reachF / rotF / launchF / landing /
  shortfall (null for grapples). EX.state(f).effort exposes the same fields.

## Tuning (grounded in the model sims, not guessed)

Model sims (Node, EXERT_MODEL directly — /tmp/tune_dive.cjs, /tmp/tune_perch.cjs):
- Climb: fresh clean t 0.59 maxL 0.57 maxT 0.11; gassed (mf 0.15/stam 0.55) struggle t 1.24
  maxL 0.80 (2.1× slower); mf 0.30/stam 0.40 dropped at 2.92 s; mf 0.35+ stalls at 1.01 s.
- Perch (drive 0.80): fresh holds maxT 0.33; mf 0.25/stam 0.45 crashes at 3.40 s; mf 0.30/stam
  0.40 crashes at 2.94 s maxT 1.02; mf 0.40/stam 0.35 stalls (L > 1 — the climb-down path, not
  a teeter crash). The crash window is L0 ≈ 0.75–0.80: too fresh and the wobble is contained,
  too gassed and the perch stalls before the teeter can grow (progress sinks → legs → 0 →
  no drive). Fixtures sit in the window: perch_gassed mf 0.25/stam 0.45 (climb adds ~0.05 MF,
  so the perch starts at mf ≈ 0.30).
- Flight: fresh clean maxL 0.48; gassed (mf 0.40/stam 0.30) maxL 1.01 (struggle at landing).
- The climb is the bottleneck for a flight crash: a fighter gassed enough to botch the dive
  (MF ≈ 0.45 at launch) cannot complete the climb (stalls at 1.01 s). So the flight-crash
  fixtures gas AFTER the climb (dive_crash: gasAtPerch) or bypass the climb entirely
  (springboard_crash). This is physically honest — a man that gassed can't climb the ropes —
  and the fixtures test the dive botch in isolation.

## Harness gates (tools/harness/exertion_truth.cjs)

Node preamble (19 checks: 13 inherited + 6 dive sims). **19/19 PASS (2026-11-20, `timeout 60 node tools/harness/exertion_truth.cjs`, preamble only — browser launch killed after the preamble printed).** Dive sims: fresh climb clean t 0.59 maxL 0.57 maxT 0.11; gassed climb struggle t 1.23 (2.1× fresh) maxL 0.79; fresh perch holds (non-botch) maxT 0.33; gassed perch CRASH at 2.94 s maxT 1.02; fresh dive maxL 0.48; gassed dive maxL 1.01. EXERT block byte-identical (7031 chars), LIFTPHYS block byte-identical (5752 chars), K tables + shared fns identical.

Browser gates (one live match, STICK_UP vs GOLEM; dive fixtures climb RING_CORNERS[0] and dive
at an opponent placed far away, (-2.5, -1.5), so a short dive clearly misses):

| Gate | Result | Numbers |
|---|---|---|
| (e) climb slower + costs (fresh vs gassed) | PENDING | |
| (e) perch teeter grows under fatigue | PENDING | |
| (e) gassed perch slips (crash/stall/high teeter) | PENDING | |
| (e) gassed dive weaker (forceF + hpDelta) | PENDING | |
| (e) gassed dive short (reachF + landing distance) | PENDING | |
| (e) dive crash (any dive-family botch in dive_crash) | PENDING | |
| (e) springboard costs + weaker when gassed | PENDING | |
| (e) springboard crash (gassed springboard botch) | PENDING | |

Also run: `tools/harness/lift_truth.cjs` (the canonical lift gate) — **(RESULT PENDING)**.

## Visual proof (BANNON ITSELF — no console/emulator frames)

**(PENDING — fill in after the visual run.)**

## Verified moves / retarget flags

This lane's moves are the procedural dive paths (climb/perch/dive are procedural, not retargeted
clips). No retarget problem was observed in this lane's paths. KNOWN GAP (not fixed here, per the
task): the dive-clip gap — poseDive is fully procedural; no dive mocap clips exist (the Frog
Splash AKI clip is data-only). The exertion layer sits ON TOP of whatever dive animation exists;
when clips land, the clip phase rate goes under Hill control the same way (plan §3 Phase 4).

## Design inputs used (docs/physics-references/synthesis.md)

DI-01 (one condition read: `available(m)` — the launch factor), DI-02 (pendulum rest attractor =
the brace — the perch wobble is contained by control authority, not noise), DI-03 (botch impulses
capped at MAX_BODY_VEL — dive falls reuse botchRelease), DI-04 (engine-agnostic model; native
mirror deferred, see below), DI-06 (victim resistance does NOT couple into the leap — the dive is
a solo effort; resist 0), DI-07 (aim stays live — the homing is preserved exactly under the
shortening), DI-26 (botch-frequency knob — EX.severity default 1.0, unchanged), DI-27
(model-decided outcomes, never dice — the short/under-rotated verdicts come from the muscle
state, not a roll). P1 (never tune the struggle out — a gassed man must LOOK gassed on the
ropes), P3 (honest input, physical outcome — the dive still launches when the player asks; the
muscles decide how it flies), P7 (the expectation test — a fresh moonsault snaps over and
devastates; a gassed one comes up short).

## Explicit deferrals / known limits (for later lanes)

- **Native twin: DEFERRED** (plan-sanctioned, same as Lane A). The dive efforts have no native
  mirror yet; the JS model is the reference.
- **Dive-clip gap: NOT fixed** (see above). Clip-phase Hill control lands when the clips land.
- **The perch auto-exit (3.4 s corner / 4.0 s rope) is base-game.** A perch crash needs ~2.9 s
  of teeter growth — inside the window, but a slower box or a milder fixture can time out first
  (the gate accepts a high teeter as well as a crash for this reason).
- **Victim's own exertion:** unchanged from Lane A (resistance reads stamina/poise, not _exert).
- **The reachF/rotF floors (0.45/0.55 base) and the 0.5 m shortfall threshold** are tuning
  constants in engageDiveLaunch / the diveCrash wrapper. If gassed dives still read as too
  strong (or too weak to ever connect), tune there.

## For the coordinator / later lanes

- The dive paths are now under the model: any lane that touches `Fighter.prototype.update`,
  `updateAerial`, `startClimb`, `startRopeClimb`, `startDive`, `diveImpact`, or `diveCrash`
  must re-run `lift_truth.cjs` + `exertion_truth.cjs` and keep the gates green.
- Hook order: `BANNON_EXERT` wraps the FINAL `Fighter.prototype.update` / `updateAerial` /
  `grappleDeliver` / `_releaseSlam` / `startClimb` / `startRopeClimb` / `startDive` /
  `diveImpact` / `diveCrash` / `window.execGrappleMove` at load (it is the last brick in both
  files). A later brick that re-wraps those methods wraps the exertion wrappers — composition
  holds as long as each wrapper calls through.
- `EXERT.severity` is the botch-frequency knob (default 1.0). Do not change the default without
  Mars's call (plan Q2).
- The dive effort kinds are `climb` / `perch` / `dive` (family `dive`); the profiles are
  `FAMILY.dive_climb` / `FAMILY.dive_perch` / `FAMILY.dive`.
