# UE grapple contract — Contextual Animation as the presentation (Lane A)

How a two-man grapple is SHOWN in the UE5.8 build, without ever letting
the show decide the outcome. Plain language throughout — Mars reads
these files.

## The decision (item 7): YES, enable ContextualAnimation

The migration decision called ContextualAnimation (Epic's synchronised
two-actor interaction system, 5.8-only in this project) the strongest
grapple foundation, and this lane agrees: it is the only Epic system
that plays two men's montages in sync, aligned in space and time, with
multiplayer support built in. It is now enabled in
`unreal/Bannon.uproject`, together with the two plugins it needs or
pairs with:

| Plugin | Why |
|---|---|
| ContextualAnimation | The two-actor scenes themselves. |
| MotionWarping | REQUIRED by ContextualAnimation — it is what aligns the two men (the warp that walks the attacker into place). Without it, scenes cannot start. |
| GameplayAbilities | Enabled so the GAS delivery layer can land later (the matrix classifies AbilitySystem as ADAPT). No code references GAS types yet — the delegates in `BannonCombatTiming.h` are the seam. No module dependency is added until the first ability is written. |

**AnimationWarping was NOT enabled** — nothing uses it, and enabling a
plugin with no consumer is how a project collects dead weight.

**The compile happens on a UE machine.** There is no UE toolchain in
the sandbox, so nothing here has been compiled. The first UE machine
run proves the plugins load and the wrapper's engine calls match the
5.8 headers (see "First-compile checklist" below).

## The contract: solver decides, CAS shows

Bannon's rule, from the start: moves are driven by physics — momentum,
weight, collision — not canned clips. ContextualAnimation does not
change that. It changes only what the player SEES during the beats the
solver has already committed to:

1. **The solver decides.** `bannon_grapple.h`'s GrappleSolver (grip
   tension, leverage, stamina differential) and LiftSim (hoist, balance,
   botch) decide whether a grapple holds, whether a lift succeeds, and
   whether it botches. No CAS scene is involved in that decision.
2. **The scene presents.** When the solver commits two wrestlers to a
   throw, `UBannonGrappleSceneComponent::StartGrapple` starts the
   move's CAS scene: the attacker's montage and the victim's montage
   play in sync, motion-warped into alignment. CAS covers the entry
   alignment + the committed throw beats — the part of the move where
   both men are locked together and the outcome is already known.
3. **The solver can still break it.** If the solver breaks the grapple
   mid-scene (a reversal lands, the lift botches), the caller calls
   `EarlyOut`: the scene bails (`EarlyOutContextualAnimScene`) and
   physics resumes from the current pose. The scene never overrides
   the solver.
4. **The end is reported, not guessed.** The move's owner (the montage
   end notify, or the GAS ability) calls `NotifySceneEnded` with
   whether the throw played out. The wrapper does not poll for the end.

## Roles, sync markers, contact anchors

**Roles.** Primary = Victim, Secondary = Attacker — the CAS
convention (the primary role is the actor being interacted with). The
component's `PrimaryRoleName` / `SecondaryRoleName` default to
"Victim" / "Attacker" and must match the Roles asset's names.

**Sync markers (per move phase).** Each CAS AnimSet holds one montage
per role. The montages carry their own sync points as Anim Notifies,
in three phases that mirror the solver:

| Phase | What happens | Solver state |
|---|---|---|
| Entry | The attacker warps into place (Motion Warping notify state, root motion on). The victim's montage is idle/braced. | Grapple locked, throw not yet committed. Reversal is still possible — a reversal here EarlyOuts before the throw. |
| Commit | Both montages play the throw. The victim's montage is the fall/impact. | Throw committed. The solver's damage/poise outcome is applied at the impact notify. |
| Settle | Both men come to rest (victim down, attacker recovering). | Physics resumes; the victim's get-up clock starts. |

**Contact anchors.** The warp targets come from `bannon_grapple.h`'s
contact model: the attacker's warp target is the victim's chest
anchor at grapple distance (the solver's grip point), and the victim
stays the primary (unwarped) actor — the scene aligns TO the victim,
which is why the victim is Primary. The CAS asset's Warp Point
Definitions name the warp target the attacker's montage notify uses
(the warp target name in the montage and the warp point in the CAS
asset must be the same string — that is the most common setup mistake).

**Selection criteria.** A CAS asset can hold several AnimSets (the
same throw from different angles, or a weak/strong variant). The
plugin's built-in criteria (cone, distance, trigger area) pick the
AnimSet that fits; Bannon adds one rule of its own: the solver's
outcome picks the AnimSet family (a botched lift never plays the clean
throw's AnimSet — it EarlyOuts instead).

## Fighter setup (the Blueprint, not the character class)

Do NOT modify `ABannonFighterCharacter`. On the fighter Blueprint:

1. Add `UBannonGrappleSceneComponent`.
2. Add a `ContextualAnimSceneActorComponent` (every actor in a scene
   needs one).
3. Add a `MotionWarpingComponent` (the attacker/initiator needs one;
   the victim does not).

The move row's `GrappleScenePath` (a plain string, so the schema
module stays free of the ContextualAnimation dependency) names the CAS
asset; the component resolves it at `StartGrapple` time. Moves with
no scene authored play through physics alone — that is not an error,
it is the default until a scene exists.

## Multiplayer note

CAS scenes start on the server / autonomous proxy only (no
prediction). The wrapper checks `HasAuthority()` and refuses on a
client. In single-player the local player has authority, so this
passes. The plugin handles replication of the scene itself.

## 5.8 note: Mover is NOT in use

A UE forum thread (Nov 2026) reports that ContextualAnimation's warp
targets assume `ACharacter` and need manual bridging for the Mover
component (`UMotionWarpingMoverAdapter`). Bannon's fighter IS an
`ACharacter` on the standard CharacterMovementComponent path, so the
standard setup works and no bridging is needed. If the fighter ever
moves to Mover, the bridging work is: adapter on the Motion Warping
component, manual warp-target registration from the scene's alignment
transforms, and montage playback through Mover layered moves.

Sources (SEARCH-VERIFIED 2026-11-19):
- https://vorixo.github.io/devtricks/contextual-anim/ (setup, roles,
  warp points, early-out, multiplayer rule)
- https://forums.unrealengine.com/t/how-to-get-contextual-animation-motion-warping-working-with-mover-ue-5-8/2852332
  (the Mover note)

## First-compile checklist

1. Confirm the manager call names in
   `Engine/Plugins/Animation/ContextualAnimation/Source/ContextualAnimation/Public/`
   — the fenced section at the top of
   `BannonGrappleSceneComponent.cpp` names the two calls
   (`UContextualAnimManager::Get` + `TryStartContextualAnimScene`,
   `UContextualAnimSceneActorComponent::EarlyOutContextualAnimScene`).
   If they differ, fix only that section.
2. Confirm `FContextualAnimSceneBindings` / `FContextualAnimSceneBinding`
   (Role + Actor) match the 5.8 headers.
3. Open the project: the three plugins must load with no missing-module
   errors (GameplayAbilities has no module dependency yet — it loads
   as a plugin only).
4. Author one Roles asset (Victim / Attacker) and one CAS asset for a
   suplex; confirm the scene starts, warps, and EarlyOuts.
5. Optional later pass: bind the scene actor component's own
   started/ended delegates (their 5.8 signatures were not confirmed
   this run, so the wrapper uses `NotifySceneEnded` instead).

## Verification state

`STRUCTURALLY_VERIFIED`. The setup (plugins, components, roles,
warp points, early-out) is SEARCH-VERIFIED against the sources above;
the wrapper isolates the two engine calls in one fenced section with
an explicit first-compile checklist. Nothing has been compiled and no
scene has been played.
