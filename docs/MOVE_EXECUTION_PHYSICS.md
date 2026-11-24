# Move execution physics — the seam (M5)

**Lane:** M5 (moves lane, physics-on-top execution seam, UE side) · **Date:** 2026-11-19 ·
**Base:** `muse/w5-northstars-wiring` (PR #117 — stacked; retarget to `main` after #117 merges) ·
**Status:** DONE — PR open, no merge (Mars reviews first).

## Mars's design rule

> "Let's start getting the actual moves from the actual games wired up and then adding our
> physics on top of them." (2026-11-19 ~18:02)

**The clips are CHOREOGRAPHY — position targets the animation plays toward. The physics
decides whether the move completes, how much it costs, and what it does.** This document,
the seam code, and the resolver entry all say that, because it is the rule the whole lane
is built on. The seam never reads a clip; it reads the DataTable row + the two fighters,
runs the native laws, and hands back an execution result. The animation layer plays the
choreography at the physics' pace (hoist rate), with the physics' lean (teeter), on the
physics' branch (clean / struggle / botch).

**Physics extension (Mars, 2026-11-19): the lift/struggle/exertion physics (BANNON_LIFTPHYS)
applies to EVERY move, not just lifts/suplexes.** Every move type — strikes, grapples,
dives, submissions, pins, weapons, taunts — flows through all four gates below. A strike
still has exertion + balance; a submission still has struggle + exertion. A gate that does
not apply to a move kind records `NotApplicable` with the reason; it is never silently
skipped.

## The flow

```
Blueprint / AI                         UBannonCombatResolver              UBannonMoveExecutionPhysics
    │ ExecuteWiredMove(Request)               │                                    │
    │ ───────────────────────────────────────►│                                    │
    │                                         │ ① look up the row by MoveID        │
    │                                         │    (MoveTable, cached)             │
    │                                         │                                    │
    │                                         │ ExecuteMove(Row, Attacker, Victim, Strength01)
    │                                         │ ──────────────────────────────────►│
    │                                         │       ② FOUR GATES (below)         │
    │                                         │ ◄──────────────────────────────────│
    │                                         │ FBannonMoveExecution               │
    │                                         │                                    │
    │                                         │ ③ route by EngineKind + outcome:   │
    │                                         │    clean/struggle → typed path     │
    │                                         │    (ResolveStrike/Grapple/Dive/    │
    │                                         │     Taunt/Pin, Sub lock-on)        │
    │                                         │    botched/degraded → botch damage │
    │                                         │    directly (no typed path)        │
    │                                         │ ④ spend the stamina the typed      │
    │                                         │    entry did not (hoist drain +    │
    │                                         │    botch cost, or the full cost)   │
    │                                         │ ⑤ correct the stabilities from     │
    │                                         │    the fighters' real state        │
    │ ◄───────────────────────────────────────│                                    │
    │ FBannonMoveExecution (outcome, verdicts, damage, stamina, hoist rate/teeter) │
```

The resolver's typed entries (`ResolveStrike`, `ResolveGrapple`, …) are unchanged — they
stay as the direct entries for callers that already resolved physics elsewhere
(turnbuckle smashes, weapon swings, direct Blueprint calls). `ExecuteWiredMove` is the
new entry for wired moves: row in, physics first, typed path second.

## The four gates

### (1) LIFT — can the attacker lift this opponent?

Runs the native lift model (`bannon_grapple.h` `liftStep`: Xia/Frey-Law muscle fatigue +
Hill hoist + SIMBICON balance pendulum) for moves whose EngineKey hoists the victim.
The sim runs to completion in `FIXED_DT` steps (up to the 12 s safety ceiling from the
web), with the attacker's stamina draining live (16/s × active motor units) so the
target load rises as the tank empties — the web's live coupling.

| Lift outcome | What it means | What happens |
|---|---|---|
| Clean | Reaches the hold, no struggle thresholds crossed | The move lands as choreographed, at authored speed |
| Struggle | Reaches the hold, but maxL > 0.65 or teeter > 0.35 | Lands, slower (HoistRate < 1.0), heavier teeter, more drain |
| Dropped | Peak above 0.3, then back under 0.12 | **Degraded**: the victim falls from height (botchRelease fall damage), the attacker stays up |
| Collapse | Above half height, L ≥ 1.25 or 0.6 s of overload | **Botched**: both come down, the victim lands on the attacker |
| Crash | Teeter > 1 — the balance left the feet | **Botched**: both topple the way the lean was going |
| Stall | Never breaks him off the mat (1.5 s at overload) | **Botched**: no damage — the cost is the grind itself |

The old `BANNON_LIFT_CHECK` verdict (`canLift`) is still computed and recorded as a
diagnostic (`bLiftCheckWouldRefuse`) — the web rule is "the lift is attempted and
physics decides", so the check never refuses a lift.

**Which moves hoist?** The row's `EngineKey` selects its profile — 18 keys in
`HoistingEngineKeys` (the lift family: suplexes, slams, powerbombs, piledrivers,
chokeslams, presses, carries). A Pos grapple with a key NOT in the list is a drop, a
throw, or a control move. Deliberately absent: DDT / REVERSE_DDT / BUTTERFLY_DDT /
STUNNER (drops — gravity, not a hoist), CORNER_THROW (throws/flips), TOP_ROPE (mixed
family — avalanche dives + top-rope brainbusters under one key; the key needs
splitting before it gets a profile). New rows with known keys work with no code
change; the table is a `UPROPERTY` the team extends as new engine keys land.

### (2) STRUGGLE — the victim's resistance

`liftResistance` (poise + stamina + mash + conscious; a crumpled body is dead weight,
no resistance). The mash is sampled at execution time from the fighter's mash channel
(`CornerMashInput` — the same input the corner machine reads).

- **Hoist moves:** integrated in the sim (the struggle verdict mirrors the lift outcome).
- **Submissions:** the lock-on verdict — the attacker's crank (his remaining tank)
  against the resistance, through the `submissionStep` law's own net
  (`crank - resist*0.8`). Net ≥ 0 locks the hold; net < 0 and the victim fights it
  off before it locks (the attempt still costs stamina). The hold's progress past
  the lock (rotation, limb HP, the tap) is the per-tick law's job in
  `UpdateSubmission`, not this verdict's.
- **Pins:** resolve through the kickout law at count time — the seam records
  `NotApplicable` and the resolver fills the real verdict in after `ResolvePin`.
- **Strikes / dives / positions:** the resistance is recorded but does not gate the
  move — a punch lands whether or not the victim resists, and the victim's defence is
  the reversal/dodge system, which runs before the seam. The poise system carries the
  difference in how the victim takes it.

### (3) EXERTION — stamina

Total cost = the row's `StaminaCost` + the hoist drain (16/s × MA, integrated over the
simulated hoist) + the botch cost when a lift fails (14/22/26 from `botchRelease`).
The seam COMPUTES the cost; the resolver SPENDS it through the existing `SpendStamina`
path — the typed entry spends the row cost when it runs, `ExecuteWiredMove` spends
everything it did not, so the row cost is never charged twice. The verdict is
arithmetic, not a tuned threshold: `Degraded` when the cost empties the tank (the move
still executes — the sim already punished low stamina through the target load).

Fatigue (MF) persists on the fighter across moves in the seam component — a grinding
lift leaves exhaustion that carries into the next one — and recovers lazily between
moves at the published rate (`fatigueStep` with no load; R is ~10× slower than F).

### (4) BALANCE — post-move stability for both fighters

From momentum/weight/collision, not canned recovery.

- **Attacker:** the lift sim's teeter (hoists — 0.35 is the struggle threshold, 1 is a
  crash) and the botch knockdown (failed lifts). Strikes, taunts, and dives keep him
  on his feet in v1: a dive lands ON the victim (the fall's energy went into the
  victim — that is the damage). Dive landing knees are NOT gated on `kneeBuckles`:
  the raw fall velocity from the top rope (~5.4 m/s) would buckle every dive, because
  the victim absorbs the fall — the law needs a "load after absorption" input before
  it can gate landings.
- **Victim:** the predicted crumple, through the **UE poise rule** (`ApplyImpact` takes
  poise down by 2× impact — the UE rule, NOT the native 1×; the seam predicts with
  the UE rule). A botched lift drops the victim whatever the damage says.
- The resolver corrects both stabilities from the fighters' real state after damage —
  the correction only ever makes a stability WORSE (a teeter the sim saw is real even
  when the poise is fine).

The balance verdict is about the ATTACKER's balance: the victim going down is the move
working, not a failure. The move backfired only when the attacker goes down.

## Per-kind gate table

| EngineKind | Lift | Struggle | Exertion | Balance |
|---|---|---|---|---|
| Pos, hoist key | Full sim | Sim-integrated | Row + drain + botch | Teeter + botch knockdown |
| Pos, drop/throw | N/A (no hoist) | Pass (recorded) | Row | Attacker stable |
| Strike | N/A (own limb) | Pass (recorded) | Row | Attacker stable |
| Dive | N/A (own body) | Pass (recorded) | Row | Attacker stable (lands on victim) |
| Sub | N/A (no hoist) | Lock-on (crank vs resist) | Row | Attacker stable |
| Pin | N/A (hold-down) | Kickout law (resolver) | Row | Both grounded |
| Taunt | N/A | N/A (no victim) | Row | Attacker stable |
| Position | N/A | Pass (recorded) | Row | Attacker stable |

Weapons have no `EngineKind` — weapons are equipment, not move rows, and resolve via
`ResolveWeaponHit`. The seam's gates are kind-agnostic; the routing case lands with
the first weapon row.

## Damage

- **Base damage = Power / 10** (Power −1 = not a damage move = 0). The reference hit
  (damage 6, the value the ragdoll curve and the resolver's Flow weight pin) is Power
  60 — a Strong move on the AKI taxonomy. This mapping is the seam's tuning choice,
  not a native law; the balance lane recalibrates it with real damage tuning.
- **Botch damage** comes from `botchRelease` in HP units and is converted to impact
  units (/ `DMG_SCALE`) before `ApplyImpact` — `ApplyImpact` multiplies by `DMG_SCALE`
  itself, so the seam must not double-scale. Botch damage is UNSCALED by the crowd
  (the crowd does not make physics hit harder) but still feeds the frame-energy
  accumulator, and the crowd reacts with `BotchOrStall` at the victim's position.
- **Submissions / pins** deal no upfront damage: the hold does its damage over time
  (`UpdateSubmission`), the pin's damage is the kickout struggle.

## The 10-move proof set

The seam reads the DataTable row — the 10 AnimId-linked moves are the proof set, not a
hardcoded list. Every row below flows through the seam with no move-specific code.

| Move | Kind / Key | Power → dmg | Stam | What the seam does |
|---|---|---|---|---|
| core_stunner | Pos / STUNNER | 86 → 8.6 | 29 | No hoist (a drop). Struggle recorded. Full damage through `ResolveGrapple`. |
| piledriver | Pos / PILEDRIVER | 78 → 7.8 | 26 | **Hoist.** Full lift sim; a weak lifter drops/crashes a heavy victim. |
| multiple_german_suplex | Pos / REAR_SUPLEX | 80 → 8.0 | 27 | **Hoist.** v1 runs ONE hoist for the set (see below). |
| german_suplex_pin | Pos / REAR_SUPLEX | 76 → 7.6 | 25 | **Hoist.** The suplex executes; the pin phase is a separate call (see below). |
| german_suplex | Pos / REAR_SUPLEX | 74 → 7.4 | 25 | **Hoist.** The reference suplex. |
| frog_splash | Dive / FROG_SPLASH | 78 → 7.8 | 26 | No hoist (own body). Dive routing + crowd pop for the fall. |
| ankle_lock | Sub / ANKLE_LOCK | −1 → 0 | 15 | Lock-on gate (crank vs resist). Hold starts on Pass. |
| gore | Strike / (empty) | 88 → 8.8 | 29 | Running strike. No hoist. Full damage through `ResolveStrike`. |
| spear | Strike / (empty) | 72 → 7.2 | 24 | Running strike. Same clip as gore (AnimId 2200) — the seam keys off MoveID, not AnimId. |
| senton_splash | Strike / GROUND_STRIKE | 48 → 4.8 | 16 | Ground strike on a downed victim. |

Scaling to all 175: the seam keys off `EngineKind` + `EngineKey` + `Power` +
`StaminaCost`, all of which every row already carries. No per-move code exists to
scale — the 165 unlinked rows work the moment M2 links their clips (the seam does not
read the clip, so it works before the clips land too; what M2 unlocks is the
choreography, not the physics).

## Shot Caller — both forms

Mars (2026-11-19): pre-match spot calling (UVPW's form) AND live impromptu spot
calling during the match (Bannon's current form). Both.

- **Live** (unchanged): `CallSpot` during the match — impromptu, one at a time.
- **Planned** (new): `PlanSpot` before the match queues the card's spots (up to 8);
  `StartNextPlannedSpot` activates the next one — at the bell, or automatically after
  a planned spot completes (the card plays out as called). A planned spot's window
  does not run until it activates. A planned spot that BREAKS does not auto-advance
  (the plan is dead — call a fresh live spot, or restart the plan by hand).
- The law underneath is the same — a planned spot is still activated through
  `callSpot`, it just waited its turn. The queue lives in the native `ShotCaller`
  (fixed arrays, same style as the log), so it is ctest-pinned.
- **Ordering contract:** `ResetForMatch` clears the plan (a new match must not inherit
  the last card's plan), so the booking flow plans the card AFTER match setup, before
  the bell. `FBannonSpot.bPlanned` tells the UI / GAS bindings a planned spot from a
  live call on the `OnSpotCalled` broadcast.

## Where the numbers come from

**Native laws (tested, do not retune here):** the lift model constants
(F = 0.00970, R = 0.00091, TC = 6, Hill k = 0.25, L_REF = 0.60, sink ×1.6, KP = 2.2,
KD = 1.4, foot 0.13 m / stance 0.17 m, struggle thresholds maxL > 0.65 / teeter >
0.35), `botchRelease`, the `submissionStep` net (resist × 0.8), `canLift`,
`MAX_STAMINA` 440, `DMG_SCALE` 8, `MAX_BODY_VEL` 3.8 m/s, poise 0..100.

**Homed in the native headers by this lane (not invented — moved from their docs):**
`LIFT_STAMINA_DRAIN_PER_SEC` = 16.0 (the lift doc §6, was web-only);
`liftStrengthRatio` (the lift doc's formula, was a comment + a test helper + the web's
`liftCheck` — now one home).

**Seam tuning (documented choices, not laws):** damage = Power/10; default strength
0.6 (derived from the native docs' own "average strength" arithmetic); mass =
StrikeMass × 100 kg (the W5 convention); authored hoist 0.7 s (the native default);
the 18-key hoist table; submission crank = attacker stamina fraction; the 12 s sim
ceiling (the web's guard).

**UE/native divergences the seam respects (not fixed here):** UE `ApplyImpact` takes
poise down by 2× impact, the native law by 1× — the seam predicts with the UE rule.
UE active stamina regen is 12/s, the native law is 18/s — the seam does not touch
regen rates. The legacy `UBannonMoveDegradation` (stamina/100 + a random 50%
collapse) contradicts both `MAX_STAMINA` 440 and the deterministic laws — the seam
does not use it. The legacy `UBannonMovePhysicsIntegration` (hardcoded Powerbomb /
Lariat string matching) is superseded by the seam for wired moves — row-driven and
law-based — and stays for legacy Blueprint callers until they migrate. The empty
`UBannonWeightDetectionLiftingLogic` shell stays for Blueprint compat; the seam IS
the weight-detection lifting logic, built on the native lift model.

## The physics regression (not investigated here)

Mars (2026-11-19): the physics was halfway built and working really well ~3–4 months
ago (July–August 2026), then got BROKEN — the sine wave struggle lift and other real
wrestling physics. The sibling web-game upgrade team is investigating what broke it
via git history; this lane did not duplicate that investigation.

What the seam depends on: the seam is built against the **native BANNON_LIFTPHYS
model** (`bannon_grapple.h` / `bannon_solvers.h`) — the working behavior, ctest-pinned
by `test_combat.cpp` and the parity harness. It does NOT depend on the web build's
sine teeter presentation (`poseGrab`), which is the part the regression broke. If the
upgrade team's investigation finds the regression reaches into the shared model
itself (not just the web presentation), the seam inherits the fix automatically —
same headers, no seam change. If it finds the native model diverged from the working
July–August behavior, the seam's gates stay the same shape and the law constants get
corrected in one place.

## What is still blocked / follow-ups

- **First real UE compile** — needs a machine with the UE 5.8 toolchain (parent-level
  decision; the Oracle VM is the candidate). Nothing in this lane could do it. The
  native tests are written but **not run in this session** (see Verification).
- **M2 linkage** — the seam works on all 181 rows today (it reads the row, not the
  clip), but only the 10 proof moves have a real `AnimId`; the other 165 need M2's
  linkage before their choreography exists. Montage authoring (`MoveMontage` is empty
  on every row) is the animation lane's work — the seam consumes the montage when it
  lands and never blocks on it.
- **Async v2** — live mid-hoist input (mash changing the outcome DURING the lift),
  regen suspension while a man is held up, and a dedicated lift-mash input channel
  (the seam samples `CornerMashInput` today). The gates and the law calls stay the
  same; only the timing moves.
- **Chained executions** — combined moves (`german_suplex_pin`: suplex INTO a pin)
  execute their first phase through the seam in v1; the pin phase is a separate
  `ResolvePin` call by the match flow. The resolver should chain a Pin execution
  after a Grapple execution when the row implies a pin finish.
- **Multi-moves** — `multiple_german_suplex` runs ONE hoist in v1 (the first lift
  decides — if you can't lift him once, you can't lift him three times). Per-rep
  simulation (fatigue accumulating across the reps) is a follow-up.
- **Per-move lift profiles** — the research doc's own "not modelled yet" item (a
  military press vs. a fireman's carry). Today every hoist uses the 0.7 s authored
  duration; the profiles land alongside `HoistingEngineKeys`.
- **TOP_ROPE key split** — avalanche dives + top-rope brainbusters under one key;
  the brainbusters hoist, the avalanches do not. The key needs splitting (or per-move
  profiles) before the family gets a hoist profile.
- **Strength attribute** — `ABannonFighter` has no strength stat; the seam takes
  `AttackerStrength01` as an input (default 0.6, the native docs' average). The stats
  lane replaces the parameter with a fighter attribute.
- **Limb HP pools** — the fighter has no per-limb HP, so the submission gate evaluates
  lock-on only; the full hold (rotation / limb HP / tap) plays out in
  `UpdateSubmission` once W5's P9 branch (#118) wires it to the same law.
- **Dive landing knees** — `kneeBuckles` cannot gate landings until the law takes a
  "load after absorption" input (the victim absorbs the fall today).
- **Weapon rows** — no `EngineKind` for weapons yet; the routing case lands with the
  first weapon row.
- **Blueprint duplication check** — if a Blueprint already calls `ExecuteWiredMove`
  AND a typed entry for the same move, stamina is spent twice (the typed entry spends
  the row cost both times). First UE-editor pass must check that each move goes
  through ONE entry.

## Files

| File | What |
|---|---|
| `unreal/Source/BannonCore/Public/BannonMoveExecutionPhysics.h` | NEW — the seam component, `FBannonMoveExecution`, `FBannonMoveRequest`, the hoist table |
| `unreal/Source/BannonCore/Private/BannonMoveExecutionPhysics.cpp` | NEW — the four gates, the hoist sim, the botch path, fatigue persistence |
| `unreal/Source/BannonCore/Public/BannonCombatResolver.h` | `ExecuteWiredMove` + `MoveTable` + `MovePhysics` |
| `unreal/Source/BannonCore/Private/BannonCombatResolver.cpp` | `ExecuteWiredMove` routing, botch damage, stamina remainder, stability correction |
| `unreal/Source/BannonCore/Public/BannonMatchManager.h` | Seam property + getter |
| `unreal/Source/BannonCore/Private/BannonMatchManager.cpp` | Attach + wire + `ResetForMatch` |
| `native/include/bannon_shotcaller.h` | Planned-spot queue (`Spot.planned`, `planSpot`, `startPlannedSpot`) |
| `unreal/Source/BannonCore/Public/BannonShotCaller.h` | `bPlanned`, `PlanSpot`, `StartNextPlannedSpot`, plan readers |
| `unreal/Source/BannonCore/Private/BannonShotCaller.cpp` | Planned-spot plumbing + auto-advance on planned completion |
| `native/include/bannon_solvers.h` | `LIFT_STAMINA_DRAIN_PER_SEC`, `liftStrengthRatio` |
| `native/tests/test_m5_physics_seam.cpp` | NEW — planned spots, botch units, sub lock-on, strength ratio, canLift |
| `native/CMakeLists.txt` | `test_m5_physics_seam` target |
| `docs/MOVE_EXECUTION_PHYSICS.md` | This file |
| `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` | M5 section + row updates |

## Verification (honest labels)

- **Native: TEST WRITTEN, NOT RUN IN THIS SESSION.** `test_m5_physics_seam.cpp` is
  written and registered in `native/CMakeLists.txt`, but the ctest run was blocked: a
  system execution-risk check on the git fetch in this session forbade building or
  testing the fetched content. The parent should route the ctest run to another
  session (expect 20/20 on this branch: 19 on the W5 branch + this test; 21/21 once
  #118's `test_w5_p5p9` lands alongside it). Do not call the native side "verified"
  until it runs.
- **UE: STRUCTURALLY_VERIFIED only.** No UE toolchain exists in the sandbox, so no UE
  code was compiled here. Every new cross-reference was hand-checked against the
  header it calls (see the M5 lane workdir's `verify_m5_structural.py`). Engine/GAS
  APIs are ASSUMED-ENGINE. **The first real UE compile is still ahead and may find
  something. Do not call the UE side "verified" until it compiles.**
