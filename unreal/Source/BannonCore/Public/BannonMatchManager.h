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
//   - UBannonCombatGraph (S5) — the content-driven combat graph: intent tag +
//     instigator state + target state -> a move. The resolver consults it first.
//   - UBannonPreMatchSpotCaller (S5) — the pre-match Shot Caller: the set-piece
//     catalog, the call-out flow, the shared match-points pool, the three-slot
//     tracker, and the promoter bonus (via the existing GAS path, PreMatch-tagged).
#pragma once
#include "CoreMinimal.h"
#include "GameFramework/GameModeBase.h"
#include "BannonMatchManager.generated.h"

class UBannonShotCaller;
class UBannonCrowd;
class UBannonCombatResolver;
class UBannonMoveExecutionPhysics;
class UBannonCombatGraph;
class UBannonPreMatchSpotCaller;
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
    UBannonCombatGraph* GetCombatGraph() const { return CombatGraph; }
    UBannonPreMatchSpotCaller* GetPreMatchSpotCaller() const { return PreMatchSpotCaller; }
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

    // S5: the combat graph + the pre-match spot caller (created in C++, wired into
    // the resolver and the Shot Caller).
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonCombatGraph* CombatGraph;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    UBannonPreMatchSpotCaller* PreMatchSpotCaller;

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

    // GAS binding: a hit pre-match set piece activates the SAME ability (the promoter
    // bonus — the window benefits both fighters, whoever attacks while it is up).
    // Signature matches FBannonSetPieceHitDelegate.
    UFUNCTION()
    void OnSetPieceHitForGAS(int32 SlotIndex, FName SetPieceId, float HeatGained);
};
