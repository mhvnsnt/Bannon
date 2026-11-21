# Bannon Physics API — Active Ragdoll (v1.0.0)

The physics replacement brick (`src/modules/BANNON_ACTIVERAGDOLL.js`) replaces
the broken velocity-servo physics (`BPHYS.stepAR`) with a twin-body active
ragdoll: the ghost is the existing kinematic animated pose (`f.animJoint()`),
driven through Rapier 0.14 by ForceBased PD motors (torque couples on all
spherical joints, native position motors on the 2 knee revolute joints) plus
a SIMBICON balance FSM (Layer B) and Euphoria Balance behaviour architecture.

Base: `muse/web-upgrade` @ `2bf2c80e`. Companion brick:
`BANNON_MOVEMENT.js` v1.0.9 (rebase, stiffness revival, governor, gait —
impulse layers removed, delegated here).

## Entry points (window.BANNON_ACTIVERAGDOLL)

| Member | What it is |
|---|---|
| `version` | `'1.0.0'` |
| `cfg` | Live config (see below). Mutate at runtime to tune. |
| `stats` / `statsSummary()` | Counters: frames/liveFrames, motorsAttached, kneesMotored, steps, falls, recoveries, docks, errors, balanceAmount, comToSupport, trackingErr. |
| `selfTest()` | Node-safe math + data checks; in-browser also checks the wraps (stepAR/buildAR/grabs) and gravity. Returns `{pass, fail, total, results}`. |
| `enable()` / `disable()` | Install / restore the original physics (original stepAR + buildAR + startGrab/startGroundLift + gravity −30; knee motors parked). |
| `isLive()` | Combat-live gate (`window.__combatLive` or the movement brick's `isMatchLive()` or `gameState.inMatch`). The new drive runs ONLY while live; during entrances/menu the ORIGINAL stepAR runs. |

## Motor control

- **Per-joint PD torque couples** — `driveJoints()` (internal): for each of the
  10 ragdoll joints, torque `τ = I_eff · (kp·angle − kd·ω) · strength`,
  applied as a pair (child +τ, parent −τ). `I_eff` is computed per body from
  live `body.mass()` + SEG half-extents (segment masses are ~0.01–0.04 kg at
  density 1 — never assume human masses). Orientation deadzone 0.06 rad.
- **Gravity compensation** — per limb, `τ_gc = r × (m·g)` (Euphoria
  `GravityCompensation` pattern, scale `cfg.gravComp`, default 1.0 =
  Euphoria `opposeGravityLegs/Ankles = 1.0`).
- **Knee motors (native)** — the 2 knee revolute joints get Rapier
  `configureMotorPosition(target, stiffness, damping)` with
  `MotorModel.ForceBased`. Target = ghost knee bend minus the build-time
  bend (motor angle 0 = build pose), clamped to `[-2.6, 0.15]` rad.
  Spherical joints have NO motor API in Rapier 0.14 — hence PD torques
  there. Elbows are spherical in `buildAR` (hinge-axis bug), so they get
  PD torques too, not native motors.
- **Root (pelvis) PD force** — `F = m·(kp·posErr − kd·velErr) + m·g`,
  clamped to `cfg.maxRootForce` (2.0 N), plus a yaw torque toward the
  ghost root yaw. Velocity target comes from the root-motion drive.
- **Joint attach** — `attachMotors(f)`: enumerates `world.impulseJoints`,
  matches by body pair, disables connected-body contacts (trr pattern),
  configures knee motors (parked at stiffness 0 until live drive),
  records build-time knee bends. Called automatically from the `buildAR`
  wrap; re-run manually after a manual `buildAR`.

## Strength dial (LIFTPHYS → motor strength)

`strengthDial(f)` — read-only on LIFTPHYS:

```
s = LIFTPHYS.available(f._exert)          // 1.0 fresh → 0 gassed
  × (0.4 + 0.6 × stamina01)               // stamina sag
  × f._mvAF (movement-brick AF schedule, if present)
  × state factor: KO/down/ragdoll → min 0.05; rocked/stagger → min 0.5;
    airborne → min 0.7; grabbed × _grabHang
clamped to [0.05, 1.0]
```

Fresh = 1.0, gassed ≈ 0.4, KO/sell ≈ 0.05. Multiplies motor stiffness
and torque. Fallen (balance FSM) forces 0.05 (Euphoria `FallType
RampDownStiffness`).

## Balance (Layer B)

`balanceStep(f, ds, ghost, dt, now)` — SIMBICON + Euphoria Balance:

- CoM proxy (pelvis→chest lerp) vs the support segment (ghost feet).
  `balanceAmount` 0–1 (1 deep inside support, 0 at the abort threshold
  0.6 m). `HasFallen` / `HasRecoveredBalance` events (logged; counts in
  stats). Fall = pelvis < 0.40 m or torso lean > 60°.
- Recovery step: CoM-to-support > 0.15 m triggers a step to the capture
  point (CoM + v × 0.2 s prediction), clamped to MaxStepLength 2.0 m,
  with SIMBICON COM-feedback refinement. The swing leg's bone targets are
  overridden by two-bone IK (`ikLeg()`) and the knee motor gets the IK
  bend. Step duration 0.35 s.
- Torso-upright assist scales torso stiffness when lean > 15°.
- Stance-leg pelvis support adds upward root force when the pelvis sags
  below the ghost target.

Tuning data lives in `EUPHORIA.Balance` (ported from Morpheme Runtime 5.2
`Balance.behaviour` + GTA V `ConfigureBalance` defaults) and `SIMBICON`
(ported walk preset, SimbiconJS MIT).

## Root-motion drive

`rootCurveFor(f)` / `rootCurveSample(curve, frame)` — 2K26 J_Root curves.
Seed table: motion 24 (Ground Attack Reversal – Head, 111 frames @60fps)
in `ROOT_CURVES`, keyed by clip-name substring. The clip-name plumbing is
owned by the 2K-clip wiring lane; until it lands, the **kinematic
fallback** is live: smoothed ghost-root velocity, teleport-guarded at
10 m/s (the validated positions-only channel). Locomotion (walk/run)
curves await the MotionArea extraction (disk-blocked, not this lane).

## Grapple docking

`dockReceiver(attacker, receiver)` — snaps the receiver's root to the
attacker's J_Opponent anchor (attacker pos + facing × `cfg.dockDist`
0.62 m, receiver facing = attacker facing + π, receiver horizontal
velocity zeroed, ragdoll dropped so it rebuilds at the docked pose, stale
movement state reset). Wired via wraps on `Fighter.prototype.startGrab`
and `startGroundLift`, so `linkGrab` couples an already-aligned pair.
Per-move dock offsets: set `window.BANNON_DOCK_OFFSETS = {GRAPPLE_POS:
{dist, angle}}` — `dockOffsetFor()` is the seam.

## Props / weapons (the weapons lane's seam)

Breakable props and weapons are plain Rapier rigid bodies in the shared
world (`window.__bpw`). The weapons lane creates them; this API is the
plug-in surface:

- `world()` — the shared Rapier world (`window.__bpw`).
- `registerProp(body, {name, breakable})` — register a prop body so the
  ragdoll layer knows it is a prop, not a fighter segment. Returns the
  registry entry; `props.bodies` / `props.byHandle` hold the registry.
- `applyPropImpulse(body, impulse, point?)` — impulse (N·s) at an optional
  world point. Use for weapon hits / prop throws so the force flows
  through the solver — never `setLinvel` (that was the old launch bug).
- `propImpulseToFighter(f, impulse, segName?)` — shove one fighter
  segment (default `'torso'`), e.g. a chair shot.

Mass note: ragdoll bodies are density-1 cuboids (~0.01–0.04 kg). A prop
that should shove a fighter needs a comparable mass or an explicit
impulse — a 0.01 kg chair will not move a 0.04 kg torso by contact alone.

## Config (cfg defaults)

| Key | Default | Notes |
|---|---|---|
| `earthGravity` | true | World gravity −9.81 at install (restore −30 on disable) |
| `solverIterations` | 8 | Rapier solver iterations (movement brick's proven value) |
| `kpJoint` / `kdJoint` | 40 / 11 | PD torque law, per-joint |
| `kpTorso` / `kdTorso` | 55 / 13 | Torso upright is stiffer |
| `kpPelvisYaw` / `kdPelvisYaw` | 20 / 6 | Root yaw |
| `gravComp` | 1.0 | Gravity-compensation scale |
| `kpRoot` / `kdRoot` / `maxRootForce` | 25 / 8 / 2.0 | Pelvis PD force |
| `kneeStiffness` / `kneeDamping` | 1200 / 120 | Native knee motors (Rapier units) |
| `kneeLimits` | [-2.6, 0.15] | Engine buildAR limits (rad, motor coords) |
| `strengthMin` / `strengthMax` | 0.05 / 1.0 | Strength dial clamps |
| `balanceEnabled` | true | Layer B on/off |
| `stepTrigger` | 0.15 | CoM-to-support (m) triggering a recovery step |
| `fallPelvisY` / `fallLean` | 0.40 / 1.05 | Fall detection thresholds |
| `rootMotion` | true | 2K root-curve drive (else kinematic fallback) |
| `dockDist` | 0.62 | Grapple dock distance (m) |
| `debug` | false | Console logging |

## Kill switches

- `window.BANNON_ACTIVERAGDOLL_OFF = true` (or `BANNON_AR_OFF`) — the
  watchdog disables the brick on the next tick (original physics restored).
- `BANNON_ACTIVERAGDOLL.disable()` / `.enable()` — programmatic.

## What this brick does NOT do (flagged, not claimed)

- The real Euphoria RUNTIME (C++ DMS core) does not run in a browser —
  the behaviour layer is ported, the execution layer is Rapier + SIMBICON.
  See `EUPHORIA_EVIDENCE.md`.
- `launchSlam` / `_dropLink` release pop still use `setLinvel` (inside the
  BPHYS closure, not wrappable from here) — candidates for an
  impulse-based conversion in a follow-up lane.
- FK bake from PR #217's solved rotation frame is PARKED pending the
  arcade side's converter diagnosis — root-motion drive uses the validated
  positions-only channel until then.
- Tackle / CatchFall / Writhe / ArmsBrace etc. are NAMED in the behaviour
  catalogue (`EUPHORIA.Catalogue`) but NOT implemented — follow-up lanes.
