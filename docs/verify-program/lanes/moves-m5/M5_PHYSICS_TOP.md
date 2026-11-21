# M5 — Move-Execution Seam: wired moves play with Bannon physics

**Lane:** moves-m5 (UE side) · **Date:** 2026-11-19 · **Status: DONE, PR open, no merge**

- **Branch:** `muse/m5-physics-seam`
- **PR:** [#130 — M5: move-execution seam — wired moves play with Bannon physics](https://github.com/mhvnsnt/Bannon/pull/130) (open, mergeable, 3 commits, 14 files, +1780/−7)
- **Stacked on:** PR #117 (`muse/w5-northstars-wiring`) — the resolver this wires into exists only there. **Retarget to `main` after #117 merges.** This deviates from the task's "work off Bannon main" wording; main has no resolver to wire into.
- **Commits:** `d3a19952` (native) · `a4a3f19e` (UE seam) · `0a3ab68a` (docs)

## Mars's rule (2026-11-19 ~18:02)

> "Let's start getting the actual moves from the actual games wired up and then adding our physics on top of them."

The clips are **choreography** — position targets the animation plays toward. The physics decides whether the move completes, how much it costs, and what it does. That sentence is in the code comments and the design doc. The physics applies to **every** move type (his ~18:02 extension), not just lifts.

## The seam design

A wired DataTable move, referenced by MoveID, flows into the combat resolver through `ExecuteWiredMove`. The resolver hands the row to the new seam component, which runs four gates **before/during** the choreography, then routes damage through the resolver's existing typed paths. The seam **computes** (gates, costs, damage); the resolver **spends/applies** through existing paths. The row cost is never charged twice.

| Gate | What runs | Notes |
|---|---|---|
| **1. Lift** | Hoists run the native `liftStep` sim (18-key hoist family) with live stamina drain at 16/s × active motor units. Outcomes: Clean / Struggle / Dropped / Collapse / Crash / Stall. | No dice — the model decides. `bLiftCheckWouldRefuse` records the old verdict for comparison only; the lift is always attempted. |
| **2. Struggle** | Resistance from the victim's poise/stamina/mash through `liftResistance`; submissions lock on through the `submissionStep` net (crank ≥ resist × 0.8). | Pins record NotApplicable — the kickout law decides at count time, and the resolver fills the verdict in. |
| **3. Exertion** | Row cost + hoist drain + botch cost (14/22/26), spent through the existing `SpendStamina` path. | A refused hold still costs the attempt. Fatigue (MF) persists between moves — the second heavy lift is visibly harder. |
| **4. Balance** | Attacker: teeter bands (0.35 struggle, 1 crash) + botch knockdown. Victim: crumple prediction through the UE 2× poise rule, corrected from live state after damage (only ever made worse). | A stall does NOT put the victim down — he never left his feet. |

**Damage:** Power/10 (Power −1 → 0; the reference hit, damage 6, is Power 60 = Strong on the AKI taxonomy). Botched lifts take **fall** damage from `botchRelease`, not the move's damage — HP-scale ÷ 8 before `ApplyImpact`. Botch damage is unscaled by the crowd but feeds frame energy + the `BotchOrStall` reaction.

**V1 is synchronous:** `ExecuteMove` runs the whole hoist sim to completion in FIXED_DT steps (12 s ceiling) and returns the outcome; the animation layer consumes HoistRate / MaxTeeter / outcome. Live mid-hoist mash is v2 (async seam).

## What was coded + where

| File | What |
|---|---|
| `unreal/Source/BannonCore/Public/BannonMoveExecutionPhysics.h` + `Private/BannonMoveExecutionPhysics.cpp` | **New seam component** `UBannonMoveExecutionPhysics` on the match manager, sibling of the resolver. `FBannonMoveExecution`, `FBannonMoveRequest`, the four gates, the hoist sim loop, botch path, fatigue persistence/lazy recovery, the 18-key hoist table. |
| `unreal/Source/BannonCore/Public|Private/BannonCombatResolver.h/.cpp` | `ExecuteWiredMove(FBannonMoveRequest)`, `MoveTable` + cache, `MovePhysics` pointer, `ApplyBotchDamage`, pin verdict fill-in, stamina remainder, stability correction. |
| `unreal/Source/BannonCore/Public|Private/BannonMatchManager.h/.cpp` | Seam attached + wired + `ResetForMatch`. |
| `unreal/Source/BannonCore/Public|Private/BannonShotCaller.h/.cpp` | **Shot Caller, both forms** (Mars ~18:06): pre-match planned spots (`PlanSpot` / `StartNextPlannedSpot` / readers, `FBannonSpot.bPlanned`) + live impromptu calls. Auto-advance on planned completion; no auto-advance on break; `ResetForMatch` clears the plan. |
| `native/include/bannon_shotcaller.h` | Planned-spot queue (`MAX_PLANNED_SPOTS` = 8, `Spot.planned`, `planSpot`, `startPlannedSpot`). |
| `native/include/bannon_solvers.h` | `LIFT_STAMINA_DRAIN_PER_SEC` = 16.0 (lift doc §6, was web-only) and `liftStrengthRatio` (the lift doc's formula, was a comment + test helper + web-only liftCheck). Homed from docs, not invented. |
| `native/tests/test_m5_physics_seam.cpp` + `native/CMakeLists.txt` | 8 checks (planned spots ×4 incl. window/limits/reset, strength ratio, drain rate, botch units, sub lock-on, canLift). Makes 20 native tests on this branch. |
| `docs/MOVE_EXECUTION_PHYSICS.md` | Full design doc: flow, gates, per-kind table, proof set, both Shot Caller forms, numbers provenance, regression note, blocked/follow-ups. |
| `docs/northstars/NORTHSTAR_SYSTEM_MAP.md` | M5 update paragraph, P1 row note, verification-state note. |

**Nothing is hardcoded to the proof set.** The seam reads the DataTable row, so it scales to all 181 rows once M2's linkage lands — new variant rows (Chokeslam 1–13 etc.) flow through with no code change.

## The 10-move proof set

Verified against `DT_BannonMoves_2K.json` (exactly 10 rows have a real AnimId — this is the whole set):

| Move | Kind / Key | Power | Stamina | What it proves |
|---|---|---|---|---|
| core_stunner | Pos / STUNNER | 86 | 29 | Drop, not a hoist — no lift gate |
| piledriver | Pos / PILEDRIVER | 78 | 26 | Full hoist sim + botch path |
| multiple_german_suplex | Pos / REAR_SUPLEX | 80 | 27 | Hoist, heaviest proof lift |
| german_suplex_pin | Pos / REAR_SUPLEX | 76 | 25 | Hoist + pin follow-through |
| german_suplex | Pos / REAR_SUPLEX | 74 | 25 | Hoist baseline |
| frog_splash | Dive / FROG_SPLASH | 78 | 26 | Dive — exertion + balance, no hoist |
| ankle_lock | Sub / ANKLE_LOCK | −1 | 15 | Submission lock-on verdict |
| gore | Strike / — | 88 | 29 | Strike — highest Power in the set |
| spear | Strike / — | 72 | 24 | Strike (shares AnimId 2200 with gore) |
| senton_splash | Strike / GROUND_STRIKE | 48 | 16 | Strike, lowest Power in the set |

Coverage: hoists (4), a drop (1), a dive (1), a submission (1), strikes (3). Pins are covered by the pin path in the resolver, not by a proof move (no pin row has an AnimId yet).

## Verification

- **Structural (UE):** 88 grep checks in `verify_m5_structural.py` — every new cross-reference verified against the header it calls (native law functions/fields, fighter/row members, resolver/shot-caller/match-manager APIs, all 18 hoist keys as real DT EngineKeys, all 10 proof-move numbers against the DT JSON, the review fixes pinned). **88/88 pass.**
- **Native test:** written, **NOT run in this session** — an execution-risk check on an early `git fetch` barred further git commands/builds in this sandbox. The parent must route the ctest run elsewhere (Oracle VM or a build-capable sandbox). Expected 20/20 on this branch once it runs.
- **UE compile:** not run — no toolchain in the sandbox (structural only, per the lane's hard boundary). The UE5/Lyra build program (started 2026-11-19) is the path to the first real compile.

## Still blocked

1. **UE compile** — no toolchain here; waits on the UE5/Lyra build program.
2. **Native ctest run** — blocked in this session by the execution-risk check; needs a build-capable sandbox (Oracle VM).
3. **M2 linkage** — 171 of 181 rows still have no AnimId; the seam is ready for them when they land.
4. **Montage authoring** — the seam returns HoistRate/MaxTeeter/outcome for the animation layer to consume; no montages exist yet.
5. **Physics regression dependency** — the seam builds to the *working* BANNON_LIFTPHYS behavior (the sine-wave struggle lift etc.). The sibling web-game upgrade team is investigating what broke it via git history; when their fix lands, it should land in both places. The seam depends on the lift sim's teeter/struggle behavior being the working one.
6. **V2 items** — live mid-hoist mash (async seam), per-EngineKey lift profiles (0.7 s authored duration for all hoists in v1), TOP_ROPE key split (avalanche dives + top-rope brainbusters under one key), dive-landing knee gating (needs a "load after absorption" input), attacker strength attribute on `ABannonFighter` (the seam takes `AttackerStrength01`, default 0.6, as a parameter today).

## Divergences respected, not fixed

- UE poise rule is 2× impact; native is 1×. The seam predicts with the UE rule (it feeds `ApplyImpact`).
- UE active regen is 12/s; native is 18/s.
- Legacy `UBannonMoveDegradation` (stamina/100 + random 50% collapse) and `UBannonMovePhysicsIntegration` (hardcoded Powerbomb/Lariat strings) are **not** used by the seam and contradict it — documented in the design doc as superseded. The empty `UBannonWeightDetectionLiftingLogic` shell was left for Blueprint compat.
