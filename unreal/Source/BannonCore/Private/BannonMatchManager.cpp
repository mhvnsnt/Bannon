// Copyright BANNON.
#include "BannonMatchManager.h"
#include "BannonMatchStateLogic.h"
#include "BannonDirectorCamera.h"
#include "BannonTelemetryLogger.h"
#include "BannonCrowdInstancer.h"
#include "BannonVerletRopesComponent.h"
#include "BannonCrowd.h"
#include "BannonShotCaller.h"
#include "BannonCombatResolver.h"
#include "BannonMoveExecutionPhysics.h"
#include "BannonShotCallerAbility.h"
#include "AbilitySystemComponent.h"
#include "BannonWeMatchRules.h"

ABannonMatchManager::ABannonMatchManager() {
    // Natively binding all environmental and systemic managers to the core game mode loop.
    MatchStateLogic = CreateDefaultSubobject<UBannonMatchStateLogic>(TEXT("MatchStateLogic"));
    DirectorCamera = CreateDefaultSubobject<UBannonDirectorCamera>(TEXT("DirectorCamera"));
    TelemetryLogger = CreateDefaultSubobject<UBannonTelemetryLogger>(TEXT("TelemetryLogger"));
    CrowdInstancer = CreateDefaultSubobject<UBannonCrowdInstancer>(TEXT("CrowdInstancer"));
    RingRopes = CreateDefaultSubobject<UBannonVerletRopesComponent>(TEXT("RingRopes"));

    // W5: the match-level north-star systems. Order matters — the Shot Caller and the
    // resolver are wired to the crowd and the ASC right here, so no BeginPlay scan
    // has to find them (the scans in the components stay as the Blueprint fallback).
    Crowd = CreateDefaultSubobject<UBannonCrowd>(TEXT("Crowd"));
    ShotCaller = CreateDefaultSubobject<UBannonShotCaller>(TEXT("ShotCaller"));
    ShotCaller->CrowdComponent = Crowd;
    AbilitySystem = CreateDefaultSubobject<UAbilitySystemComponent>(TEXT("AbilitySystem"));
    // M5: the move-execution physics seam, wired into the resolver (created before the
    // resolver so the pointer is set in the same constructor).
    MoveExecutionPhysics = CreateDefaultSubobject<UBannonMoveExecutionPhysics>(TEXT("MoveExecutionPhysics"));
    CombatResolver = CreateDefaultSubobject<UBannonCombatResolver>(TEXT("CombatResolver"));
    CombatResolver->ShotCaller = ShotCaller;
    CombatResolver->Crowd = Crowd;
    CombatResolver->AbilitySystem = AbilitySystem;
    CombatResolver->MovePhysics = MoveExecutionPhysics;
    WeMatchRules = CreateDefaultSubobject<UBannonWeMatchRules>(TEXT("WeMatchRules"));
}

void ABannonMatchManager::BeginPlay()
{
    Super::BeginPlay();

    // Fresh match state: the spot log, the crowd's excitement/investment, the
    // resolver's near-fall count, and the seam's carried fatigue all start clean.
    // (ResetForMatch also clears any planned Shot Caller spots — the booking flow
    // plans the card's spots AFTER this, before the bell.)
    if (ShotCaller) ShotCaller->ResetForMatch();
    if (Crowd) Crowd->ResetForMatch();
    if (CombatResolver) CombatResolver->ResetForMatch();
    if (MoveExecutionPhysics) MoveExecutionPhysics->ResetForMatch();

    // GAS: grant the Shot Caller ability to this manager's ASC, and bind the Shot
    // Caller's completion delegate to its activation — a completed spot IS the
    // activation event. The ability holds the Bannon.ShotCaller.SpotBonus tag for
    // 10 s; the resolver reads it as its x1.10 damage window.
    if (AbilitySystem)
    {
        AbilitySystem->GiveAbility(FGameplayAbilitySpec(TSubclassOf<UGameplayAbility>(UBannonShotCallerAbility::StaticClass()), 1, 0));
    }
    if (ShotCaller)
    {
        ShotCaller->OnSpotCompleted.AddDynamic(this, &ABannonMatchManager::OnSpotCompletedForGAS);
    }
}

void ABannonMatchManager::OnSpotCompletedForGAS(float /*HeatGained*/, float /*Multiplier*/)
{
    if (AbilitySystem)
    {
        AbilitySystem->TryActivateAbilityByClass(TSubclassOf<UGameplayAbility>(UBannonShotCallerAbility::StaticClass()));
    }
}
