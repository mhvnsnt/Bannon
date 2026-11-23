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


---

## Reconciliation addendum — movement v1.2.0 + AR v1.0.17 (2026-11-22)

PR #273 merged PARTIALLY: its weapons + ladder finishers landed, but its
physics modules were HELD because they share the `BANNON_MOVEMENT`
namespace/guard with the proven v1.0.11 tail brick and would silently kill
it (v1.0.9 loads first) or double-drive (AR replaces stepAR under v1.0.11
impulses). The physics reconciliation lane folded the two futures into ONE
physics, replacing the v1.0.11 brick span in both `BANNON_v150.html` and
`BANNON_v150.src.html` (the #303 splice pattern — no dist rebuild).

### Movement v1.2.0 (from v1.0.11, NOT from #273's v1.0.9)

#273's v1.0.9 was a fork of v1.0.8 that removed the impulse layers but did
NOT contain v1.0.10 (support-validation guard) or v1.0.11 (reorder
rootFF-before-impulseBalance — the fix for the order-fight that kept
fighters ragdolled 13 s past the bell). v1.2.0 is v1.0.11 minus
`impulseBalance` / `rootFeedforward` / `footPin` / `installStepARWrap`
(delegated to AR), so the v1.0.10 guard and v1.0.11 reorder are SUBSUMED —
no impulse layers remain to guard or order, and the order-fight is
eliminated by construction (exactly one driver per body). Kept: rebase +
sweeper + clips proxy + load hook, stiffness revival + target-space
balance, governor, ragdoll clamp, rope clamp, recoil, gait/stride fix, the
AF schedule (read by AR's strength dial), solver iterations 8. The
gate-transition reset is kept minus the settle window (it served
impulseBalance's velocity prediction only). CFG keys `rootFF` / `footPin`
/ `balanceImpulse` / `straighten` / `lift` / `settleMs` / `supMaxDist`
are documented no-ops. Public API gains `isMatchLive` (AR's `isLive()`
reads it — #273's movement brick never exposed it). selfTest asserts AR
ownership of `BPHYS.stepAR`.

### AR v1.0.1 (integration fixes over v1.0.0)

1. **ROPEFIX port** — the live engine stepAR's stuck-body re-anchor (body
   > 0.9 m from anim target, < 0.3 m/s, locomotion state, sustained 0.5 s
   → rebuild) was NOT in #273's base (`2bf2c80e`); a verbatim AR install
   would have lost it. Ported into `stepARNew`.
2. **Rebuild re-attach** — v1.0.0's `stepARNew` called `_origBuildAR`
   directly, bypassing `buildARWrap`, so after any rebuild the recorded
   joint handles were stale (knee motors pointed at removed joints →
   per-frame `noteErr` + dead knees). v1.0.1 sets `ds.attached = false`
   after any `_origBuildAR` call so `attachMotors` re-runs.
3. **Gravity binding** — gravity also sets the engine's bare `GRAVITY`
   binding (save-once, restored by `restoreGravity`), so a world created
   after install is born at −9.81.

The startGrab / startGroundLift docking wraps (the `opponent()` fix) are
byte-identical to v1.0.0.

### AR v1.0.2 (live-verification fixes, run1 2026-11-22)

Run1 (phone conditions, 4× CPU throttle) exposed a stuck fall latch:
Viper lay prone for the whole match while his state machine attacked
(falls 3, recoveries 0, trackingErr 0.68 m, 2702 govClamps).

1. **Fall detection reads the BODY, not the ghost** — v1.0.0 read the
   ghost pelvis (the animated pose); a deep attack lunge crouches it
   below 0.40 m and false-tripped `fallen`. Now the Rapier body pelvis +
   body torso lean are the signals (ghost pelvis stays the target, never
   the fall signal). Falls back to the ghost pelvis if the body is
   unavailable (first frames).
2. **Recovery clears on the BODY standing up** — v1.0.0 needed ghost
   pelvis > 0.55 m AND lean < 36°, which a crouching ghost never
   satisfies, so the latch stuck and the motors stayed limp (0.05)
   forever — a deadlock, because limp motors can never lift the body.
   Now: body pelvis > 0.55 m (hysteresis vs the 0.40 m fall line), no
   lean requirement.
3. **Stand-up backstop** — a fallen fighter who is NOT ragdolled and NOT
   in a down/ko/pinned/getup state gets 0.5 s of limp (sell the fall),
   then the motors ramp back to full strength over 1 s (`cfg.fallLimpS`
   / `cfg.fallRecoverS`) and stand the body back up to the ghost. The
   engine's getup choreography only runs via ragdoll/down states, which
   AR's `fallen` never triggers, so without this there is no rescue for
   a non-ragdolled fall. Ragdolled/down fighters stay limp (the engine
   owns their recovery).
4. **PD torque cap** — the per-joint PD torque magnitude is clamped to
   `I_eff × cfg.torqueCapAccel` (120 rad/s²). At large orientation
   errors the uncapped law spun limbs to the governor's 10 rad/s cap
   every frame. Small-error tracking is identical; only the large-error
   spin is limited. Gravity compensation is NOT capped.

### AR v1.0.3 (live-verification fixes, run2/diag2 2026-11-22)

Run2 showed both fighters stuck in a deep forward lunge for the whole
match (pelvis 0.45–0.6 m, `fallen` true in 257/303 recorder rows) at
full strength (dial 1.0) with straight knees. Two bugs:

1. **Lean inversion (a v1.0.0 design bug)** — the BT bone-direction
   convention is first-minus-second (`readGhost`: dir = pos[first] −
   pos[second]; `buildAR` rotates body +Y to the same `_boneDir`), so
   the torso dir (pelvis-minus-chest) and the torso body's +Y both point
   DOWN when standing. A standing torso has lean = acos(dir.y) = π, so
   the v1.0.0 fall clause `lean > 1.05` was true for every upright
   fighter and the recovery clause could never fire — the fall latch
   was permanently tripped from v1.0.0 on. Lean is now measured from
   DOWN: acos(−dir.y) — standing = 0, folded 40° = 0.7, upside-down =
   π. (The diag2 "torso lean 140°" was really a 40° forward lean under
   this correction.) `torsoAssist` also used the inverted lean, so it
   was always maxed at 1; it now behaves as designed.
2. **Chain-aware PD + gravity comp** — the PD torque used the single-body
   inertia and the gravity comp only the single body's weight, but each
   joint must move its whole downstream chain (hip: thigh+shin, ~9× the
   thigh's I; waist: torso+head+arms, ~6.5×; shoulder: ~8×). At full
   strength the body collapsed forward and could not stand back up.
   `driveJoints` now uses the composite chain inertia (parallel axis
   over descendants, `chainInertiaAndGc`) + the total chain gravity
   torque about the joint anchor (`readJointL` positions). The knee
   motors are untouched (native motors already have solver authority).

### AR v1.0.4 (live-verification fix, run3 2026-11-22)

Run3 showed both fighters oscillating stand → fall → stand (falls 100 /
recoveries 98 over 2,536 live frames, pelvis Y swinging 0.2–0.9 m,
jitterIdx 0.23/0.17): the fall detector tripped `fallen` on a single
frame of the fall condition, and each transient lean/pelvis dip during
stand-up or walking dropped the motors to 5% for 0.5 s of limp,
collapsing the body into a limit cycle. `fallen` now trips only after
the fall condition holds for `cfg.fallDebounceFrames` (10) consecutive
`balanceStep` calls (~0.17 s sim, frame-counted so it is
fps-independent). Real falls persist; transients don't. Recovery is
unchanged (instant on body-up).

### AR v1.0.5 (live-verification fixes, run4 2026-11-22)

Run4 video showed Viper horizontal in mid-air, log-rolling, for 100+ s,
pelvis spinning at the 10 rad/s governor cap; bodies bouncing ±0.3 m;
govClamps 24,040:

1. **Fallen lift cap** — the root force pulled the pelvis to the ghost
   height even while the body was fallen/spinning, holding it airborne
   so the spin never dissipated (no floor contact). While fallen, the
   root force's upward component is now capped at `cfg.fallenLiftG`
   (1.2)× the pelvis weight: it can hold the body up but cannot lift
   it, so a spinning/fallen body settles to the mat, dissipates spin,
   and stands back up on its legs (knee motors + hip PD pushing against
   the floor) with the 1.2g assist. Full root force resumes the instant
   the fall clears.
2. **Twist damping** — the PD damping term only brakes angular velocity
   along the error axis; it is blind to spin about the bone's long (Y)
   axis, so a log-roll persists indefinitely at the governor cap.
   `driveJoints` adds a pure damping torque opposing the angular
   velocity component along the child's Y axis (`cfg.kdTwist` 20),
   applied as a single-body torque like Rapier's own angular damping.
   It brakes rolls without affecting PD tracking (the twist axis is
   orthogonal to the error axis).
3. **Knee softening** — `kneeStiffness` 1200 → 600, `kneeDamping` 120 →
   100. The native knee motors are the stiffest actuators and the prime
   whip suspects (run4's max-speed bodies are legs, pinned at the
   governor caps). 600 is still very stiff for a 5 g shin.

### AR v1.0.6 (hang fix, run5 2026-11-22)

Run5 hung the renderer at the bell (the first live frames of v1.0.5):
renderer pegged at 102% CPU, video stopped growing, every evaluate
timing out. Root cause: the v1.0.5 twist damping computed its torque
from the CHAIN inertia but applied it to the SINGLE body, so the
effective damping ratio was (I_chain/I_body) × kdTwist × dt = 6.25 ×
20/60 = **2.08 — past the explicit-integration stability limit of 2**.
The damping overshot every step, the spin grew exponentially, the body
state went NaN/inf, and the Rapier solver spun forever. (The chain PD
torque has the same shape but its damping ratio is 11/60 × 6.25 = 1.15
< 2 — stable, which is why v1.0.3/v1.0.4 never hung.) Twist damping
now uses the SINGLE-body inertia (ratio 20/60 = 0.33, stable with
margin) and is capped at the PD accel cap (`I_body × torqueCapAccel`).
Node self-test gains a stability-ratio check (`kdTwist × dt < 1.0`).

### AR v1.0.7 (get-up fix, run6 2026-11-22)

Run6: both fighters spent ~92% of the match on the floor (f0 up
22/284 post-bell rows, f1 20/284; fallen 252/284 and 273/284). Root
cause: the v1.0.5 fallen lift cap applied whenever `fallen` was true —
a prone body (pelvis ~0.2 m) can only lift at 1.2g, which cannot raise
it, and the legs have no leverage from prone, so fallen → capped lift
→ stays fallen, forever. The bodies started the match UP, fell within
~10–25 rows (the staging teleport at bell+5s yanked them — one
170 rad/s transient row at uc=410), and never recovered. The cap now
applies ONLY while the body is AIRBORNE — fallen AND pelvis height
above `cfg.fallenLiftHeight` (0.4 m): a prone body gets FULL root
force to stand up; an airborne spinning body (the run4 failure) still
gets capped and settles. A crouched fallen body (0.45 m) is capped
but its legs have leverage from a crouch, and 1.2g still holds it
while the knees extend. Twist damping brakes spin during the rise.

### AR v1.0.8 (tumble + sprawl fix, run7 2026-11-22)

Run7 video showed Viper horizontal in mid-air while its ghost stood
(ghost pelvis 0.96–1.11 m the whole match — the body was NOT tracking
it), and Bannon sprawled flat, pelvis 0.24 m, unmoving for 100+ rows:

1. **Bang-bang PD** — v1.0.3 sized the PD torque by the CHAIN inertia,
   so the effective stiffness was 9× the design value at the hip
   (kp 40 → 360), but the torque cap (I_chain × 120 rad/s²) saturates
   at any error over 120/360 = 0.33 rad (19°). During a tumble the
   error is ~1–3 rad, so the PD was saturated almost all the time:
   full torque one way, full torque the other — a relay oscillator,
   not a PD. The PD term (and its cap) now use the SINGLE-body
   inertia (linear to 3 rad, ζ = 0.87 as designed); gravity comp
   keeps the CHAIN inertia (it holds the downstream chain — the
   genuine v1.0.3 need). Limbs track slower but settle.
2. **Debounce too long for a tumble** — the fall latch needed 10
   consecutive frames, but a body tumbling at ~3 Hz flips the fall
   condition every ~0.08–0.15 s, so the latch never tripped (run7:
   fallen=False with pelvis at 0.23 m) and the limp + recovery never
   engaged. Debounce 10 → 5 frames (~0.08 s sim): still filters
   single-frame transients (the run3 cause) but latches mid-tumble.
3. **Recovery lift boost** — the root force is sized by the PELVIS
   mass only (max ~0.45 N) but a sprawled ragdoll weighs ~1.05 N,
   so the force cannot lift the body off the mat. When fallen AND
   prone (pelvis below `fallenLiftHeight` 0.4 m), the root force is
   boosted ×4 (`cfg.recoverBoost`, fading 0.20 → 0.40 m), applied
   after strength scaling and bounded by the existing `maxRootForce`
   2.0 N cap. Above 0.40 m the v1.0.7 airborne cap owns the force.

### AR v1.0.9–v1.0.10 (diagnostics only, run8/probe 2026-11-22)

Run8 showed 2,280 AR errors (`ST.errors`, was 0 in every prior run)
with no visible message. v1.0.9 exports `ST.lastError` in
statsSummary; the probe identified the message as Rapier's
"recursive use of an object detected which would lead to unsafe
aliasing in rust", once per live stepARNew call. v1.0.10 also
captures + exports the stack (`ST.lastErrorStack`). No physics, cfg,
or drive change in either build. NOTE (cross-lane, 2026-11-22
~10:03): the deform-fix lane's quarantine finding shows this error
is a latent intermittent ENGINE defect — their baseline gate made
ZERO worldJoint calls and still quarantined — so it is NOT caused
by the AR brick's joint calls, and it fires in some runs (run8,
probe1) and not others (probe2, run9: 0 errors) independent of the
AR version. Lane (f) owns the investigation; the lastError exports
stay as permanent diagnostics.

### AR v1.0.11 (stand-up fix, run9 2026-11-22)

Run9: bodies upright (lean mean 0.54–0.69) but frozen at pelvis
~0.40 m, up+upright only 19/658 and 16/658 rows. Root cause:
v1.0.8's single-body PD is too WEAK for loaded leg extension (the
hips must accelerate a 9× chain with a 1× torque) — the legs cannot
extend under load, so the body kneels forever. But the v1.0.3
full-chain PD was too STRONG (saturated into a bang-bang tumble,
run7). The PD term (and its cap) now use a BLEND: `I_pd = I_body +
pdChainBlend × (I_chain − I_body)` with `cfg.pdChainBlend` 0.5 —
hip authority 5× single-body (effective kp 200, saturation only
past 0.6 rad / 34°, discrete damping ratio 5×11/60 = 0.92 < 2
stable, ζ ~1.95 overdamped = settles without oscillation). Gravity
comp keeps the FULL chain inertia; twist damping keeps single-body
I (v1.0.6 stability).

### AR v1.0.12 (dead-zone kneel fix, run10 2026-11-22)

Run10: v1.0.11 stands bodies from prone (f0 stood fully by bell+40
uc; f1 stood at bell+76 uc) but after a collapse both sit at pelvis
0.38–0.68 m for 60+ uc with af = 1.0 and the ghost STANDING at
1.02 — neither fallen nor up. Root cause: the fall latch trips only
at pelvis < 0.40 m (`fallPelvisY`) or lean > `fallLean`, and
recovery clears at > 0.55 m — so a body at pelvis 0.40–0.55 m with
lean < `fallLean` is in a DEAD ZONE: no `recoverBoost` (requires
fallen), and the blended PD alone cannot extend the legs from a
kneel. (K1) **Kneel assist**: when NOT fallen AND body pelvis <
`kneelAssistHeight` (0.60 m) AND the GHOST is standing (ghost
pelvis > `kneelGhostMin` 0.75 m), the pelvis is lifted with the same
×4 boost, fading 0.40 → 0.60 m, WITHOUT tripping the fallen latch
(no limp, no strength cut). Feet on the floor turn pelvis lift into
leg extension, and unloading the knees lets the PD extend them. The
ghost-standing gate keeps the assist from fighting legitimate
crouches (attack lunges crouch the ghost below 0.40 m). Bounded by
the `maxRootForce` 2.0 N clamp. (K2) Blend 0.5 → 0.6: hip authority
5.8× single-body, saturation past 0.5 rad (28°), discrete damping
ratio 5.8×11/60 = 1.06 < 2 (stable), ζ ~2.1 (overdamped).

### AR v1.0.13 (lift-path fix, run11 2026-11-22)

Run11: both fighters get up (f0 bell+248 uc, f1 bell+312 uc) but
spend the match at pelvis 0.46–0.68 m (mean 0.53–0.55, UP only
37–45% of steady rows) with 25 falls / 1540 live frames, and both
bodies sit stuck at pelvis ~0.46, fallen, for the last 230+ uc.
Two linked lift-path bugs: (L1) **fallen 0.40–0.60 trap** — a fallen
body there gets NEITHER boost (`recoverBoost` needs pelvis < 0.40,
kneel assist needed NOT fallen) AND the v1.0.7 airborne cap (fallen
+ pelvis > 0.40) caps its lift at 1.2× pelvis weight. Fix: kneel
assist fires in the 0.40–0.60 band REGARDLESS of fallen (prone
fallen bodies still get `recoverBoost` only — no stacking), and the
airborne cap moves to `fallenCapHeight` 0.75 m (a body at 0.46 is ON
the mat, not airborne; the run4 spinner the cap was built for sat
at ghost height ~0.95). (L2) **Horizontal overshoot** — both boosts
used `vscale` (×4 on the WHOLE force vector, including horizontal),
so a body slightly off-target got 4× the horizontal correction and
toppled (an IDLE fighter fell repeatedly). Fix: both boosts scale
`F.y` ONLY (lift is vertical; the horizontal PD at normal strength
handles tracking). Blend stays 0.6 (run12 isolates the lift-path
fix).

### AR v1.0.14 (weight comp, run12 2026-11-22)

Run12: 5 of 6 verdicts pass (V1 true for the first time — get-up
bell+292/bell+224 uc, max down-streak 132/24 uc) but V3 fails on
f1's jitter (0.149 vs the 0.10 still-ghost bar). Both bodies sit at
pelvis 0.48/0.57 m while their ghosts stand at 0.80–0.81 m — f0
SMOOTHLY stuck (jitter 0.023, max pelvis 0.59 in the whole steady
window), f1 bouncing around it. Root cause, computed from the run12
numbers: the root force only compensates the PELVIS weight (+m×9.81
= 0.166 N) but must carry the WHOLE body (1.051 N). At pelvis 0.48
/ ghost 0.81 (err 0.33): F.y = 0.0169×(25×0.33) + 0.166 = 0.305 N;
kneel-assist ×2.8 → 0.85 N < 1.051 N weight. The body rises until
lift = weight and stops — 0.48 m IS the equilibrium, not a stuck
state. (W1) **Root weight comp**: F.y also carries the non-pelvis
body weight, `(bodyMass − pelvisMass) × 9.81 × rootWeightComp`
(1.0). `bodyMass` is the live Rapier sum over the 11 bodies (cached
in `ds`; SEG_L fallback 0.1072 kg). At err 0 the force is exactly
weight (holds); the PD term only corrects errors. Added BEFORE the
airborne cap / strength scale / boosts, so a fallen airborne body
still settles (cap), a down body still stays down (strength 0.05 →
0.335× comp), and the `maxRootForce` 2.0 N clamp still bounds the
total.

### AR v1.0.15 (additive boosts, run13 2026-11-22)

Run13: 5 of 6 verdicts pass (V1/V2/V3/V4/V6 — get-up bell+36/bell+8
uc, zero stuck-down rows, tracking error 0.104, f1 jitter 0.029) but
f0's pelvis oscillates 0.49–1.50 m (mean 1.06, ghost 0.81) in a slow
limit cycle all match, and V5 fails on spacing (fighters drift to
1.9 m apart, all strikes whiff — an AI/harness matter, not physics).
Root cause of the bounce: the v1.0.8/v1.0.12 boosts are
MULTIPLICATIVE (F.y ×= up to ×4), sized when the base lift was
~0.3 N (×4 → 1.2 N, just above the 1.051 N weight). With v1.0.14's
weight comp the base lift is already ~1.05 N, so the boost gives up
to 2.8 N (clamped 2.0): rocket up from the kneel band, coast to
1.4+, fall back, fire again. (A1) **Additive boosts**: F.y +=
`liftBoostN` (0.5 N) × fade. Prone: PD 0.30 + comp 1.05 + 0.5 =
1.85 N (fast rise); pelvis 0.55: 1.29 N (gentle rise); 0.60+: no
boost, equilibrium at err 0. No overshoot mechanism. The
`recoverBoost` CFG key is removed, replaced by `liftBoostN`.

### AR v1.0.16 (core root force, run14 2026-11-22)

Run14: 4 of 6 verdicts pass (V2/V4/V5/V6 — but V5 was a FALSE
POSITIVE: the only damage was pre-bell fall damage, and hpEnd >
hpAtBell was regen; the fighters stood 2.27 m apart all match
because the together-stage was skipped when f1 was ragdolled at
bell+5s, with no retry). f0's pelvis rides at mean 0.92 / max
1.42 m while its ghost stands at 0.81, and f1's body slides 1.4 m
from a stationary ghost (uc 430–454) and is rescued by a ROPEFIX
rebuild (uc 458) — the slide costs V1 (getup bell+348, misses the
300 bar by 48) and V3 (1.375 m snap). Root cause: the root PD
force is sized by the PELVIS mass (0.0169 kg) but must move the
WHOLE body (0.1072 kg) — effective spring k = 0.42 N/m, damping
ratio ζ = 0.32 (underdamped): any comp bias floats the body
~0.3 m above the ghost, and walk-follow chases overshoot and
grow. (C1) **Core root force**: the PD term is sized by bodyMass
(the live Rapier 11-body sum, as v1.0.14's weight comp): k =
2.7 N/m, ζ = 0.80. The force is SPLIT over the pelvis+torso core
by supported mass (pelvis carries pelvis+legs 0.0415 kg, torso
carries torso+head+arms 0.0657 kg), so each body still accelerates
at kp×err — no waist whip, no new topple mode. Caps (airborne,
maxRootForce), strength scale, and boosts still apply to the TOTAL
force before the split. `CFG.rootCoreSplit=false` restores
pelvis-only (v1.0.15 behaviour). Harness fixes in the same pass:
stage retry at bell+30s wall when the initial stage was skipped;
V5 now requires a post-bell hp DROP (>10 below bell-hp — regen
can't fake it); V3 excludes snap pairs where the ghost also
jumped >1 m (engine animation glitch, run14 uc 446) and pairs
spanning a stage uc.

### AR v1.0.17 (softer core, run16 2026-11-22)

Run16: 4 of 6 verdicts pass (V1/V2/V4/V6 — get-up bell+184 /
before the bell, 0 errors, 0 NaN) and the v1.0.16 float fix holds
(pelvis mean 0.78/0.75 vs ghosts 0.81/0.78), but the drive is
over-aggressive: falls 33 (was 13), govClamps 14041 (was 8127),
f1 jitter 0.1822 vs the 0.10 still-ghost bar (V3 false), and V5
false (fighters drifted to 1.97 m mean, no strikes landed despite
a good initial stage). The attacking body tips and collapses in
a limit cycle (pelvis 0.31–1.19 m vs a ghost pinned at 0.78): the
6.3× root force yanks the pelvis back so hard on every tip that
the recovery overshoots into the next tip, and the torso share of
a horizontal chase force applies 0.3 m above the pelvis — a
tipping moment. (C2) **`CFG.rootMassFactor` (0.5)**: the PD term
uses mRoot = bodyMass × 0.5 (k = 1.35 N/m, ζ = 0.57 — still 3.2×
v1.0.15's spring, half v1.0.16's yank). The weight comp stays FULL
bodyMass (it must cancel gravity exactly) and the pelvis/torso
split is unchanged. Harness: mid-match re-stage at bell+750 uc
if the ghosts are >1.3 m apart (the AI drifts apart and attacks
air — runs 13/14/16 all showed it; same justification as the
initial together-stage).

### AR v1.0.18 (EUPHORIA seam, 2026-11-22)

Two additive seams for `BANNON_EUPHORIA` (lane j3d), zero behaviour
change on their own — neither fires when the Euphoria brick is absent,
and the reconciled physics is untouched:

- **Ghost hook.** `readGhost` calls
  `window.BANNON_AR_GHOST_HOOK(f, g)` after the ghost positions are read
  and before the dirs are derived from them, so the Euphoria layer may
  override ghost joint targets (brace / writhe / flinch) and the motors,
  knee bend and balance all read the modified ghost coherently. The call
  is `typeof`-guarded and wrapped in `try/catch`, so it can never throw
  into `readGhost`. Wrapping `animJoint` instead was rejected: render,
  hit-detection and grapples also read it, so moving the ghost that way
  would move the render and the hit tests too.
- **`f._euphStiff` strength seam.** `strengthDial` applies
  `f._euphStiff` (clamped [0, 10]) as a multiplier before the final
  clamp, so the Euphoria layer can stiffen a downed fighter's struggle
  (0.05 × 4 = 0.2) without touching the state-stiffness table.

Self-test: 51/51 node (48/48 v1.0.17 + 3 seam checks: 4× on `down` =
0.2; 99 clamps at 1.0; 0 → min 0.05). EUPHORIA catalogue status:
CatchFall / ArmsBrace / Writhe / Stagger / HeadDodge are now LIVE via
`BANNON_EUPHORIA` (they live in that brick, not here); Tackle /
FreeFall / Protect / Shield / ReachForBody / ReachForWorld remain
catalogue-only. Full design: `docs/EUPHORIA.md`.

### Single gravity / timestep

One gravity: **−9.81**, owned by AR (world + bare `GRAVITY` binding).
Timestep untouched (Rapier 1/60 vs BPHYS counting 1/120 — known quirk,
out of scope for this lane). One movement module, one ragdoll path, one
driver per body (`BPHYS.stepAR.__activeragdoll === 1`, no `__movement`
wrap).

### Get-up behaviour (v1.0.11 outcome, preserved)

During getup the v1.0.11 impulse layers were already off (they skip
recovery states), so getup was always ghost choreography + the drive
tracking it. In the reconciled physics the AR motors track it, with the
strength dial at 0.05 while ragdolled/down. The v1.0.11 datum (VM-verified
4/4 CLEAN, unthrottled): fighters get up 5.4 s BEFORE the bell vs 13 s
AFTER on v1.0.9.

### Verification

Run17 (2026-11-22, movement v1.2.0 + AR v1.0.17, Playwright mobile
412×915, CPU 4×, net 8/4 Mbps 100 ms RTT): CLEAN — all six verdicts
true. Get-up: f0 bell−12 uc, f1 bell−225 uc (BOTH BEFORE THE BELL —
the v1.0.11 outcome preserved); max down-streak 4 uc each. One
driver: `BPHYS.stepAR.__activeragdoll=1`, no `__movement` wrap, 0 AR
errors. No jitter: f0 jitterIdx 0.0673 (ghost-ratio 1.36), f1 0.0885
(still-ghost bar 0.10); max snaps 0.454/0.576 m. No NaN/freeze: 0 NaN
bodies, 0 page errors, 0 Rapier step errors, uc advanced throughout.
Combat sane: 1 post-bell strike landed (f0 10000→9942 at uc 309,
flinch state); fighters in range 399/423 post-bell rows (ghost
distance mean 1.02 m). Self-tests: movement 27/27, AR 54/54
in-browser (48/48 node). Gravity −9.81 (world and bare binding).
falls 20, recoveries 18, rebuilds 7, trackingErr 0.240, govClamps
11091, teleports 0. 472 recorder rows, 345 steady-state. Video:
run17 video (462 s) on the verification VM.

### Config additions (v1.0.2)

| Key | Default | Notes |
|---|---|---|
| `fallLimpS` | 0.5 | Limp time after a fall before the stand-up ramp (s, wall) |
| `fallRecoverS` | 1.0 | Stand-up ramp duration, limp → full strength (s, wall) |
| `torqueCapAccel` | 120 | PD torque cap, rad/s² (`I_eff × this`); gravity comp uncapped |
| `fallDebounceFrames` | 5 | Fall condition must hold this many consecutive frames before `fallen` trips (v1.0.4: 10; v1.0.8: 5 — a 3 Hz tumble flips the condition faster than a 10-frame window) |
| `recoverBoost` | — | REMOVED in v1.0.15 (was: ×4 root-force multiplier when fallen AND prone) — replaced by additive `liftBoostN` (0.5 N) |
| `pdChainBlend` | 0.6 | PD inertia blend: I_pd = I_body + this×(I_chain − I_body) (0 = single-body, too weak to stand; 1 = full chain, saturates into a tumble; v1.0.11: 0.5, v1.0.12: 0.6) |
| `kneelAssistHeight` | 0.60 | Kneel assist fires while not-fallen AND body pelvis below this (the 0.40–0.55 dead zone, plus margin) |
| `kneelGhostMin` | 0.75 | Kneel assist requires the GHOST pelvis above this (ghost standing) — never fight a legitimate crouch |
| `fallenCapHeight` | 0.75 | The v1.0.7 airborne lift cap applies only above this pelvis height (a fallen body at 0.40–0.60 is ON the mat, not airborne) |
| `rootWeightComp` | 1.0 | Fraction of the NON-pelvis body weight the root force compensates (1.0 = full — the root carries the whole body; without it the lift equilibrates at pelvis ~0.48 m) |
| `rootMassFactor` | 0.5 | v1.0.17: the PD term uses bodyMass × this (0.5 = half the v1.0.16 yank — run16's full-bodyMass PD tipped the attacking body into a fall/recover limit cycle: falls 33, govClamps 14041, f1 jitter 0.1822). k = 1.35 N/m, ζ = 0.57. The weight comp stays FULL bodyMass |
| `rootCoreSplit` | true | v1.0.16: split the root force over the pelvis+torso core by supported mass — the PD term is sized by bodyMass, so the split keeps each body's acceleration at kp×err (no waist whip). False = pelvis-only (v1.0.15 behaviour) |
| `liftBoostN` | 0.5 | ADDITIVE lift (newtons) added to F.y by the recovery + kneel assists, faded by height (v1.0.15 — replaces the multiplicative `recoverBoost` ×4, which launched the body into a limit cycle once weight comp made the base lift ~1.05 N) |
| `kdTwist` | 20 | Twist (long-axis spin) damping in `driveJoints` — single-body inertia, accel-capped (v1.0.6) |
| `fallenLiftG` | 1.2 | While fallen AND airborne, root-force lift capped at this × pelvis weight |
| `fallenLiftHeight` | 0.4 | Lift cap applies only above this pelvis height (prone ~0.2 m, standing ~0.95 m) |
| `kneeStiffness` / `kneeDamping` | 600 / 100 | Native knee motors (softened from 1200 / 120 in v1.0.5) |
