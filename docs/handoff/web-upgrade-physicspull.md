# Handoff — Physics + Game-Feel Pull-In

**Branch:** `muse/web-upgrade-physicspull` (off `muse/web-upgrade`)
**PR:** https://github.com/mhvnsnt/Bannon/pull/151 (open, NOT merged — Mars reviews first)
**Lane:** physics + game-feel pull-in, Bannon web-game upgrade program
**Status:** DONE — brick injected, slope calibrated from live measurement,
smoke test 43/43, in-engine gate 8/8 green (run 6, exit 0).

## What this lane did

The engine audit found Bannon's physics architecture already solid
(Rapier, grapple coupling, ragdoll-at-incapacitation, cloth, ropes) —
the gaps were all in GAME-FEEL. This lane pulled in the
industry-standard game-feel systems as one brick, `BANNON_GAMEFEEL`,
wired into both engine files by an idempotent injector:

- **Hit-stop law** (mirrors native `hitStopFrames`): 2f + 0.025f/dmg +
  4f finisher + 3f KO, cap 12f. Slope set from LIVE measurement
  (below). 4 of 12 `triggerHitStop` sites per file route through the
  law (strike, KO, slam, juggle); 3 skip with the brick (dive,
  polish, weapon-weight); 5 one-off beats untouched.
- **Eiserloh trauma shake** (GDC "Juicing Your Cameras With Math"):
  trauma 0..1, decay 1.2/s, shake = trauma², smooth hash-value noise.
  Reads existing `camShake` as input — no call-site changes.
- **Impact router** (`routeImpact`/`triggerLaw`) mirroring the native
  formulas (trauma + crowd + hit-stop from one call).
- **Finisher-KO slow-mo** (0.08×, 0.2s) INSTEAD of a hard freeze —
  including clearing the strike-path freeze, which fires first because
  the KO isn't known yet (both calls run inside one `applyDamage`, so
  the freeze never plays).
- **DI-06 victim resistance**: `launchSlam` wrapper scaling the arc by
  victim stamina (fresh 0.70×, gassed 1.0×). Fenced stopgap — Lane A's
  delivery model may remove it (see coordination note below).

## Evidence (all in the repo or the verify workdir)

- Smoke test: `tools/physics/gamefeel_smoke.cjs` — **43/43 PASS**.
- Calibration: `tools/harness/gamefeel_calibrate.cjs` on the Oracle VM
  (32–49 fps; this VM runs the game at 0.05–0.3 fps and cannot host
  the harness). Ground-truth damage = hp delta across `applyDamage`:
  JAB 81 → 4.03f, STRAIGHT 114 → 4.85f, HEAVY 350 → 10.75f, SPIN 260
  → 8.5f. Report:
  `~/workspace/bannon-upgrade-physicspull-verify/gamefeel_calibrate_report.json`.
- Gate: `tools/harness/gamefeel_gate.cjs` on Oracle, real rendering —
  **run 6 ALL 8 CHECKS PASS (exit 0)**: G1 brick live (101 finishers),
  G2 law 0 mismatches in-game, G3 trauma 3.4× smoother mean camera
  jump, G4 factors 0.70/1.0 exact + caller spec unmutated, G4b
  velocity ratio 0.542, G5 finisher KO slow-mo with hitStopAfter 0,
  G5b slowMoT exactly 0, G6 4/4 strikes landed, 0 page errors.
  Report: `~/workspace/bannon-upgrade-physicspull-verify/gate_run6/`.
- Visual proof (frames viewed by the agent): 
  `~/workspace/bannon-upgrade-physicspull-verify/visuals/` —
  `heavy-strike-impact.png`, `di06-slam-flight.png`,
  `finisher-ko-slowmo.png`. Real Bannon, real bodies (procedural — no
  GLBs in this sparse checkout).
- Full numbers + the six gate runs + every bug found: 
  `docs/physics-pullin/verify-log.md`.

## Jolt overlap report (DUPLICATION FLAG — resolved, not duplicated)

The `bannon-verify-and-complete` program (`lanes/industry-pull`) owns
the Jolt Physics 5.7.0 C++ pull-in (native lane: `bannon_gamefeel.h`,
`bannon_ragdoll.h`, `bannon_jolt.h`, etc.). This lane did NOT pull Jolt
for the web — the web engine stays on pinned Rapier 0.14.0 (DI-04).
Instead this lane MIRRORS the native lane's LAWS into JS bricks for
the web engine (the LIFTPHYS JS+native mirror pattern): same
hit-stop/trauma/router formulas, same constants where the scale allows
(trauma decay 1.2/s, noise channels, slow-mo 0.08), slope recalibrated
to the web damage scale. If the native laws change, the brick's
mirrored constants should be re-checked against them.

## Lane A coordination (LIFTPHYS exertion plan)

- This lane did NOT implement the exertion plan (Lane A's job, Phases
  0+1). The brick's `routeImpact` takes already-scaled damage and does
  not couple to exertion internals — Phase 2's "gassed punches get
  less camShake/hitstop" will drive the brick's systems, not fight them.
- The DI-06 wrapper is fenced as a stopgap (`window.GAMEFEEL_DI06=false`
  disables it; `__gamefeel` flag on the wrapper). Lane A's Phase-1
  delivery model supersedes it and may remove it.
- The injector edits `launchSlam`'s CALLER area only via the wrapper
  (no internal edit), so there is no merge collision with Lane A's
  delivery work in that region.

## What was NOT pulled in (and why)

See `docs/physics-pullin/README.md` for the full evaluation table
(licences FETCH-VERIFIED). Short version: Jolt (native lane owns it);
MuJoCo/Bullet/Box2D/PhysX/fullik (no second engine serves the moves
standard; PhysX articulations have no Rapier equivalent); three-mesh-bvh
(DEFERRED — mobile perf risk); Havok/PhysX teardowns (the transferable
architecture is what Bannon already has — see
`docs/physics-pullin/teardown-physx-havok.md`).

## Known issues / flags for the coordinator

1. **Pre-existing Rapier WASM error**: "recursive use of an object
   detected which would lead to unsafe aliasing in rust" fires ~3/s
   during a match (167 in one calibration run). It never stopped the
   game. Not caused by this lane (no brick was injected yet when first
   seen). Worth a look by the physics lane.
2. **52 gitleaks `generic-api-key` hits** in the engine files are ALL
   pre-existing (verbatim in HEAD, none in added lines). All new
   content is clean. Flagged, not introduced here.
3. **Move-name resolution is non-deterministic**: the move object is
   mutated between `startAttack` and `applyDamage` (CAL JAB arrived as
   "SHOVEL HOOK"; powers are post-multiplier values). The gate's G5
   retries until a finisher resolves. Any future harness that depends
   on a move name at `applyDamage` time must handle this.
4. **Fighter.stamina is a rate-gated accessor** (Brick 128): a plain
   `v.stamina = 0` only drains 55% of the gap. Harnesses that need
   exact stamina must write `_staminaRaw` directly.
5. **Scripted strikes must wait for the bell**: after `selectAndFight`
   the fighters are in their entrance (`BANNON_PHASE.combatActive()`
   false for ~10s) and the game's own systems cancel/freeze scripted
   strikes fired during it. The gate waits for combat (45s failsafe).
   Future harnesses: do the same.
6. **Oracle VM state**: `/home/ubuntu/gamefeel/` holds the game files
   + Playwright 1.65.1 + Chromium 1255 + Rapier 0.14.0; Node was
   upgraded 18→22.23.5 via nodesource (133 distro node-* packages
   removed — other lanes use npx/local installs, low risk).
7. **Roll is a documented follow-up**: the trauma shake is
   translation-only in v1; roll needs the `lookAt`-line edit in 2
   functions × 2 files. The brick's structure supports it.

## Files

- `tools/physics/bricks/BANNON_GAMEFEEL.js` — the brick.
- `tools/physics/inject_gamefeel.py` — idempotent injector (verified).
- `tools/physics/gamefeel_smoke.cjs` — 43-check smoke test.
- `tools/harness/gamefeel_calibrate.cjs` — damage/hit-stop calibration.
- `tools/harness/gamefeel_gate.cjs` — the 8-check in-engine gate.
- `tools/harness/gamefeel_probe.cjs`, `gamefeel_diag.cjs`,
  `gamefeel_diag2.cjs`, `gamefeel_diag3.cjs` — probes/diagnostics.
- `docs/physics-pullin/README.md` — evaluation table + verdicts.
- `docs/physics-pullin/teardown-physx-havok.md` — PhysX/Havok teardown.
- `docs/physics-pullin/verify-log.md` — evidence log (licences,
  calibration, gate runs, smoke test).
- `BANNON_v150.html`, `BANNON_v150.src.html` — injected (+18,899 bytes
  each at first injection; +598 more for the hitStop-clear fix).
