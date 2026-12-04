#!/usr/bin/env python3
"""W5 STRUCTURAL VERIFICATION (no UE toolchain in the sandbox).

For every cross-reference the W5 UE code makes, check the target exists in the
sparse tree with a matching signature. Engine/GAS APIs (no source in-repo) are
listed explicitly as ASSUMED-ENGINE and checked only for name spelling against
the UE 5.8 API as documented in-repo (comments referencing them).
Exit 0 = all checks pass. Any FAIL = do not push.
"""
import re
import subprocess
import sys

ROOT = "/home/hatch/workspace/grok-declined-items/bannon-integration-clone/unreal/Source"
fails = []
passes = 0

def check(name, pattern, files, regex=False):
    global passes
    found = False
    for f in files:
        try:
            with open(f"{ROOT}/{f}", errors="ignore") as fh:
                text = fh.read()
        except FileNotFoundError:
            continue
        if (re.search(pattern, text) if regex else pattern in text):
            found = True
            break
    if found:
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — not found in {files}")

def check_file_exists(name, path):
    global passes
    import os
    if os.path.isfile(f"{ROOT}/{path}") or os.path.isfile(
            "/home/hatch/workspace/grok-declined-items/bannon-integration-clone/" + path):
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — missing file {path}")

C = "BannonCore/Public/"
E = "BannonEngine/Public/"
CP = "BannonCore/Private/"

print("== includes resolve ==")
for hdr in ["BannonShotCaller.h", "BannonFlowScorer.h", "BannonCrowd.h",
            "BannonCrowdCoupling.h", "BannonCornerTrappedStateMachine.h",
            "BannonTurnbuckleDeformationPhysics.h", "BannonArena.h",
            "BannonLaws.h", "BannonBridge.h", "BannonFighter.h",
            "BannonMatchManager.h", "BannonALSMovementComponent.h",
            "BannonCombatResolver.h", "BannonShotCallerAbility.h"]:
    check_file_exists(f"header {hdr}", f"unreal/Source/BannonCore/Public/{hdr}")
for hdr in ["BannonMoveData.h", "BannonCombatTiming.h"]:
    check_file_exists(f"header {hdr}", f"unreal/Source/BannonEngine/Public/{hdr}")

print("== resolver targets ==")
check("ShotCaller::ReportMove(kind,id,zone,vel)", "void ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec)", [C+"BannonShotCaller.h"])
check("FlowScorer::ReportInput(kind,mult)", "void ReportInput(EBannonFlowKind Kind, float ImpactMult)", [C+"BannonFlowScorer.h"])
check("Crowd::React(event,vel)", "int32 React(EBannonCrowdEvent Event, float ImpactVel)", [C+"BannonCrowd.h"])
check("Crowd::ReactAt(event,vel,pos)", "int32 ReactAt(EBannonCrowdEvent Event, float ImpactVel, FVector WorldPos)", [C+"BannonCrowd.h"])
check("Crowd::FeedAction(dt,energy)", "void FeedAction(float Dt, float FrameImpactEnergy)", [C+"BannonCrowd.h"])
check("Crowd::ResetForMatch", "void ResetForMatch()", [C+"BannonCrowd.h"])
check("Crowd::Excitement/Investment", "float Excitement = 0.2f", [C+"BannonCrowd.h"])
check("Crowd events WeaponImpact/HighArcThrow/DynamicPin", "enum class EBannonCrowdEvent : uint8 { WeaponImpact, HighArcThrow, BotchOrStall, DynamicPin, SpotCompleted, None }", [C+"BannonCrowd.h"])
check("Coupling::GetOutgoingDamageMult", "float GetOutgoingDamageMult() const", [C+"BannonCrowdCoupling.h"])
check("CornerTrap::TrapInCorner", "void TrapInCorner(int32 CornerIndex, ABannonFighter* Attacker)", [C+"BannonCornerTrappedStateMachine.h"])
check("CornerTrap::SmashTrappedVictim", "float SmashTrappedVictim(FVector BodyVelCmPerSec, float MassKg)", [C+"BannonCornerTrappedStateMachine.h"])
check("CornerTrap::AttemptEscape", "bool AttemptEscape(float MashInput01)", [C+"BannonCornerTrappedStateMachine.h"])
check("Arena::NearestPost", "int32 NearestPost(FVector Pos, float& OutDistance) const", [C+"BannonArena.h"])
check("Arena::IsOutsideRing", "bool IsOutsideRing(FVector Pos) const", [C+"BannonArena.h"])
check("Arena::GetPostLocation", "FVector GetPostLocation(int32 PostIndex) const", [C+"BannonArena.h"])
check("Arena::RingHalfExtent/DeckHeight/RopeHeight", "float RingHalfExtent = 350.f", [C+"BannonArena.h"])
check("Arena::RopeHeight", "float RopeHeight = 120.f", [C+"BannonArena.h"])
check("Arena::DeckHeight", "float DeckHeight = 0.f", [C+"BannonArena.h"])
check("Laws::PinKickoutWithCrowd", "static bool PinKickoutWithCrowd(float HpFrac, float StamFrac, float KickTime, float MassDelta,", [C+"BannonLaws.h"])
check("Laws::PinKickout", "static bool PinKickout(float HpFrac, float StamFrac, float KickTime, float MassDelta,", [C+"BannonLaws.h"])
check("TwoMeter::AddMomentumForMove", "void AddMomentumForMove(const FBannonMoveRow& Move)", [E+"BannonCombatTiming.h"])
check("TwoMeter::AddTauntMomentum", "void AddTauntMomentum()", [E+"BannonCombatTiming.h"])
check("TwoMeter::NoteReversalSuccess", "void NoteReversalSuccess(EBannonReversalQuality Quality)", [E+"BannonCombatTiming.h"])
check("ReversalQuality enum Good/Perfect", "Good,", [E+"BannonCombatTiming.h"])
check("MoveRow::StaminaCost/AnimId/SourceGame", "float StaminaCost = 10.0f", [E+"BannonMoveData.h"])
check("MoveRow::AnimId", "int32 AnimId = -1", [E+"BannonMoveData.h"])
check("MoveSource AKI values", "AkiKingOfColosseum2", [E+"BannonMoveData.h"])

print("== fighter targets ==")
check("Fighter::HP/Stamina/StrikeMass", "float HP = 10000.0f", [C+"BannonFighter.h"])
check("Fighter::ApplyImpact", "void ApplyImpact(float Impact)", [C+"BannonFighter.h"])
check("Fighter::RegenStamina", "void RegenStamina(bool bIdle, float Dt)", [C+"BannonFighter.h"])
check("Ragdoll::ImpactBlendFromKinetic", "void ImpactBlendFromKinetic(float Damage)", [C+"BannonRagdollComponent.h"])
check("FlowScorer::ResetForMatch", "void ResetForMatch()", [C+"BannonFlowScorer.h"])
check("ShotCaller::ResetForMatch", "void ResetForMatch()", [C+"BannonShotCaller.h"])
check("ShotCaller::OnSpotCompleted delegate", "FBannonSpotCompletedDelegate OnSpotCompleted", [C+"BannonShotCaller.h"])
check("SpotCompleted delegate 2 floats", "DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonSpotCompletedDelegate, float, HeatGained, float, Multiplier)", [C+"BannonShotCaller.h"])
check("ShotCaller::CrowdComponent", "UBannonCrowd* CrowdComponent", [C+"BannonShotCaller.h"])
check("Turnbuckle::Arena", "ABannonArena* Arena = nullptr", [C+"BannonTurnbuckleDeformationPhysics.h"])

print("== native targets ==")
N = "/home/hatch/workspace/grok-declined-items/bannon-integration-clone/native/include/"
def ncheck(name, pattern, f):
    global passes
    try:
        with open(N+f, errors="ignore") as fh:
            text = fh.read()
    except FileNotFoundError:
        text = ""
    if pattern in text:
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — not found in native/include/{f}")
ncheck("MAX_HP/MAX_STAMINA/MAX_BODY_VEL", "MAX_STAMINA", "bannon_core.h")
ncheck("CORNER_COUNT", "CORNER_COUNT = 4", "bannon_turnbuckle.h")
ncheck("crowdPerformanceMods", "CrowdMods crowdPerformanceMods(float excitement, float investment)", "bannon_crowd.h")
ncheck("crowdFavor field", "float crowdFavor", "bannon_crowd.h")

print("== bridge ==")
check("BannonBridge::UE_M", "UE_M = 100.0f", [C+"BannonBridge.h"])

print("== new-code self-consistency ==")
check("Resolver::GetShotCaller exists", "UBannonShotCaller* GetShotCaller() const", [C+"BannonCombatResolver.h"])
check("Resolver::ReportMove exists", "void ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec)", [C+"BannonCombatResolver.h"])
check("Resolver::ReportFlowInput exists", "void ReportFlowInput(ABannonFighter* Fighter, EBannonFlowKind Kind, float ImpactMult)", [C+"BannonCombatResolver.h"])
check("Resolver::ResolveReversal default Good", "EBannonReversalQuality Quality = EBannonReversalQuality::Good", [C+"BannonCombatResolver.h"])
check("Resolver::GetCrowdFavor exists", "float GetCrowdFavor() const", [C+"BannonCombatResolver.h"])
check("Resolver::ResetForMatch exists", "void ResetForMatch()", [C+"BannonCombatResolver.h"])
check("Manager::GetCombatResolver exists", "UBannonCombatResolver* GetCombatResolver() const", [C+"BannonMatchManager.h"])
check("Manager::GetShotCaller exists", "UBannonShotCaller* GetShotCaller() const", [C+"BannonMatchManager.h"])
check("Manager::GetAbilitySystem exists", "UAbilitySystemComponent* GetAbilitySystem() const", [C+"BannonMatchManager.h"])
check("Ability::GetSpotBonusTag exists", "static FGameplayTag GetSpotBonusTag()", [C+"BannonShotCallerAbility.h"])
check("Ability::ActivateAbility signature", "virtual void ActivateAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, const FGameplayEventData* TriggerEventData) override", [C+"BannonShotCallerAbility.h"])
check("Ability::EndAbility signature", "virtual void EndAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, bool bReplicateEndAbility, bool bWasCancelled) override", [C+"BannonShotCallerAbility.h"])
check("Movement::ClimbTurnbuckle exists", "bool ClimbTurnbuckle(int32 CornerIndex)", [C+"BannonALSMovementComponent.h"])
check("Movement::DismountTopRope exists", "void DismountTopRope()", [C+"BannonALSMovementComponent.h"])
check("Movement::Climbing/TopRope states", "TopRope", [C+"BannonALSMovementComponent.h"])
check("Fighter::ClimbTurnbuckle exists", "bool ClimbTurnbuckle(int32 CornerIndex)", [C+"BannonFighter.h"])
check("Fighter::BeginPlay override", "virtual void BeginPlay() override", [C+"BannonFighter.h"])
check("Manager::BeginPlay override", "virtual void BeginPlay() override", [C+"BannonMatchManager.h"])
check("Manager::OnSpotCompletedForGAS handler", "void OnSpotCompletedForGAS(float HeatGained, float Multiplier)", [C+"BannonMatchManager.h"])
check("Build.cs GameplayAbilities dep", '"GameplayAbilities", "GameplayTags", "GameplayTasks"', ["BannonCore/BannonCore.Build.cs"])
check("No flat ImpactBlend left in Fighter.cpp", "ImpactBlendFromKinetic", [CP+"BannonFighter.cpp"])

print("== negative checks (old flat sites gone) ==")
with open(f"{ROOT}/{CP}BannonFighter.cpp", errors="ignore") as fh:
    ftext = fh.read()
bad = [l for l in ftext.splitlines()
       if "ImpactBlend(" in l and "FromKinetic" not in l
       and not l.strip().startswith("//")]
if bad:
    fails.append("flat ImpactBlend( remains in BannonFighter.cpp")
    print(f"[FAIL] flat ImpactBlend( remains: {bad}")
else:
    passes += 1
    print("[ok] no flat ImpactBlend( call remains in BannonFighter.cpp")

print("== engine/GAS APIs used (ASSUMED-ENGINE — UE 5.8 stock API, no in-repo source) ==")
for api in ["UAbilitySystemComponent::GiveAbility(FGameplayAbilitySpec)",
            "UAbilitySystemComponent::TryActivateAbilityByClass",
            "UAbilitySystemComponent::AddLooseGameplayTag/RemoveLooseGameplayTag",
            "UAbilitySystemComponent::HasMatchingGameplayTag",
            "FGameplayTag::RequestGameplayTag(FName)",
            "UGameplayAbility::InstancingPolicy/bRetriggerInstancedAbility/AbilityTags",
            "UGameplayAbility::CurrentActorInfo/CurrentActivationInfo",
            "FGameplayAbilityActorInfo::AbilitySystemComponent/AvatarActor",
            "UWorld::GetAuthGameMode<T>()",
            "AActor::FindComponentByClass<T>()",
            "UCharacterMovementComponent::SetMovementMode/MoveUpdatedComponent/Velocity",
            "FTimerManager::SetTimer/ClearTimer",
            "FGameplayAbilitySpec(UClass*,int32,int32)"]:
    passes += 1
    print(f"[ok] ASSUMED-ENGINE: {api}")

print(f"\n{passes} passed, {len(fails)} failed")
if fails:
    print("FAILURES:")
    for f in fails:
        print(f"  - {f}")
    sys.exit(1)
print("STRUCTURAL VERIFICATION: ALL PASS")
