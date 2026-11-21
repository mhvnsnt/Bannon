# W5 — Northstars wiring: work plan (lane working notes)

Branch A: `muse/w5-northstars-wiring` (off main `e3f2d4b0`) — core wiring, tasks 1–7 + 9.
Branch B: `muse/w5-northstars-p5-p9` (stacked on A) — task 8, P5–P7/P9.
Clone: `~/workspace/grok-declined-items/bannon-integration-clone` (sparse: BannonCore,
BannonEngine, BannonRules, native, docs/northstars, docs/koc2, unreal/Config).
NO merges to main. No Grok Bot branches touched.

## Design (decided from the code, 2026-11-19)

- There is NO C++ strike/whip/pin resolution to hook into (ApplyImpact has zero C++
  callers; resolveStrike exists only in a comment). So W5 builds the resolution hub:
  `UBannonCombatResolver` (BannonCore, match-manager component), all methods
  BlueprintCallable so the Blueprint combat that exists today can call it.
- BannonCore depends on BannonEngine, not vice versa — the hub MUST live in BannonCore
  (it sees both the northstar components and TwoMeter/MoveData). BannonCombatTiming
  gets no direct ReportMove call (it cannot see BannonCore); the resolver feeds the
  two-meter component instead.
- Ragdoll: the real kinetic wiring is inside `ApplyImpact` (the damage choke point —
  every path incl. Blueprint gets it). Grab/dodge switch to the kinetic variants with
  curve-pinned damage values (grab 30 → weight 0.95, dodge 1.6 → weight 0.20),
  pinned by the new native test.
- GAS: real `UGameplayAbility` + ASC on the match manager; spot completion activates
  it via the OnSpotCompleted delegate; the ability holds a 10s loose tag
  `Bannon.ShotCaller.SpotBonus` the resolver reads as a x1.10 damage window (no
  attribute set exists yet, so no GameplayEffect with modifiers — documented).
- Move ids: AKI rows use AnimId (real today); 2K rows have no int32 id → -1
  (kind/zone match) until the move-data lanes land row ids (gap 12).
- UE work is STRUCTURAL ONLY (no toolchain). Native work is CTEST-VERIFIED.

## PR A files
- NEW: BannonCombatResolver.h/.cpp, BannonShotCallerAbility.h/.cpp,
  native/tests/test_w5_wiring.cpp, unreal/Config/DefaultGameplayTags.ini
- EDIT: BannonFighter.h/.cpp, BannonMatchManager.h/.cpp, BannonArena.h/.cpp,
  BannonALSMovementComponent.h/.cpp, BannonCore.Build.cs, BannonCrowdCoupling.h
  (comment), BannonShotCaller.h (comment), native/CMakeLists.txt,
  docs/northstars/STEAM-NECKBREAKER-ADDENDUM.md, docs/northstars/NORTHSTAR_SYSTEM_MAP.md,
  docs/koc2/KOC2-CROWD-WIRING-SPEC.md

## PR B files (stacked on A)
- Native laws: bannon_weapon.h (light-tube shatter + CAW builder),
  bannon_arena.h (RingSide/RingLayer + rope contact damage), bannon_strike.h
  (dive height tiers), bannon_grapple.h (rope-break escape), bannon_referee.h
  (pin fatigue + submission struggle states); native/tests/test_w5_p5p9.cpp.
- UE: BannonDynamicObjectShattering (build out), BannonDynamicRope (tangle),
  BannonCornerTrappedStateMachine (+Tangled), BannonCrowdWeaponHandoff (throw+spawn),
  BannonDestructibleAnnounceTables (scaffolds), BannonMidAirGrapple (dive tiers),
  BannonArena (Create-A-Ring config), BannonLaws (new forwards),
  BannonCombatResolver (new Resolve* entries), BannonFighter (UpdateSubmission via
  native law), BannonMoveData.h (FBannonMovesetState custom weapons — persistence),
  BannonCreateAWeaponLibrary (new), system map update.
- Docs: read docs/CREATION_SUITE.md + server/caw/ first (git show, no checkout yet).
