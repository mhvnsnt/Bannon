// Copyright BANNON.
// The match manager: the GameMode that owns the match-level systems. W5 attaches the
// four north-star match systems here in C++ (they were BlueprintSpawnableComponent-only
// with no C++ attachment, and no C++ ever created a UBannonCrowd at all):
//   - UBannonCrowd — the crowd the whole match plays to (the coupling, the resolver,
//     and the Shot Caller all read it; the old UBannonCrowdInstancer is a different
//     component — the visual crowd — and stays as it is).
//   - UBannonShotCaller — the live spot-calling layer, fed by the resolver.
//   - UBannonCombatResolver — the resolution hub: every resolved move runs through it.
//   - UAbilitySystemComponent — the GAS home: the Shot Caller ability is granted here
//     and activated by the Shot Caller's OnSpotCompleted delegate.
//   - UBannonMoveExecutionPhysics (M5) — the move-execution seam: every wired move runs
//     through its lift / struggle / exertion / balance gates before the resolver routes
//     it. The resolver holds the pointer; the manager owns the component.
#pragma once
#include "CoreMinimal.h"
#include "GameFramework/GameModeBase.h"
#include "BannonMatchManager.generated.h"

class UBannonShotCaller;
class UBannonCrowd;
class UBannonCombatResolver;
class UBannonMoveExecutionPhysics;
class UAbilitySystemComponent;

UCLASS()
class BANNONCORE_API ABannonMatchManager : public AGameModeBase {
    GENERATED_BODY()
public:
    ABannonMatchManager();

    UBannonShotCaller* GetShotCaller() const { return ShotCaller; }
    UBannonCrowd* GetCrowd() const { return Crowd; }
    UBannonCombatResolver* GetCombatResolver() const { return CombatResolver; }
    UBannonMoveExecutionPhysics* GetMoveExecutionPhysics() const { return MoveExecutionPhysics; }
    UAbilitySystemComponent* GetAbilitySystem() const { return AbilitySystem; }

protected:
    virtual void BeginPlay() override;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonMatchStateLogic* MatchStateLogic;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonDirectorCamera* DirectorCamera;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonTelemetryLogger* TelemetryLogger;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonCrowdInstancer* CrowdInstancer;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonVerletRopesComponent* RingRopes;

    // W5: the match-level north-star systems, created in C++.
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonCrowd* Crowd;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonShotCaller* ShotCaller;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonCombatResolver* CombatResolver;

    // M5: the move-execution physics seam (created in C++, wired into the resolver).
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonMoveExecutionPhysics* MoveExecutionPhysics;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UAbilitySystemComponent* AbilitySystem;


    // The Wrestling Empire match-engine rules this match runs under (lane
    // W3b): format, fall type, stoppage, outside, DQ, sim resolver, pin/count
    // machines, damage, post-match economy. The live loop consults it; the
    // AI brain asks it about pins, reversals and the finisher meter.
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonWeMatchRules* WeMatchRules;
private:
    // GAS binding: a completed spot activates the Shot Caller ability (the 10 s
    // spot-bonus window). Signature matches FBannonSpotCompletedDelegate.
    UFUNCTION()
    void OnSpotCompletedForGAS(float HeatGained, float Multiplier);
};
