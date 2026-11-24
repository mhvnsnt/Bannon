#pragma once

#include "CoreMinimal.h"
#include "UObject/NoExportTypes.h"
#include "BannonCpuLogic.h"
#include "BannonAIBrain.generated.h"

UCLASS()
class BANNONCORE_API UBannonAIBrain : public UObject
{
    GENERATED_BODY()

public:
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
    float Cowardice = 0.0f; // 0.0 to 1.0

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
    float Aggression = 0.5f; // 0.0 to 1.0

    // CPU Logic tables (Fire Pro-style situation AI) driving this brain's move
    // choices. When null, DecideNextAction returns None and the brain falls back
    // to its older behaviour (desperation / weapon scan).
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
    UBannonCpuLogic* CpuLogic = nullptr;

    // Desperation state, set by EvaluateDesperation and read by the AI
    // controller. bWantsToFlee = leave the ring and eat the countout (cowards
    // protecting a title); bWantsDesperationMove = go for the big swing or the
    // foul (aggressive wrestlers); bDesperationIsFoul = the desperation move
    // is a rule-break (low blow / weapon shot) per the CPU Logic personality.
    UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
    bool bIsDesperate = false;

    UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
    bool bWantsToFlee = false;

    UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
    bool bWantsDesperationMove = false;

    UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
    bool bDesperationIsFoul = false;

    // Create the CpuLogic tables (if missing) and fill them from an archetype
    // default. One call wires a brain up; the controller calls it at spawn.
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    void InitCpuLogic(EBannonCpuArchetype Archetype);

    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    void EvaluateDesperation(float CurrentHP, float Stamina);

    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    bool ScanForWeapons(float DistanceToNearestWeapon);

    // The main move decision: which move to do now, from the CPU Logic tables
    // (situation + opponent condition + priority chains). Returns None when no
    // CpuLogic is assigned or no row matches. bLastMoveHit gates the priority
    // chains: a chain only fires when the last move connected.
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    FName DecideNextAction(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID, bool bLastMoveHit) const;

    // --- Wrestling Empire match-engine decisions (lane W3b) ---
    // Pin attempts, the finisher meter, and reversal chance, from native
    // bannon_we_match.h. The brain consults these alongside the CPU Logic
    // tables; the AI controller acts on the answers. bPinsAllowed comes from
    // the match's UBannonWeMatchRules (PinAllowed); the controller owns the
    // rules object, the brain only answers the decision.
    // Should the CPU go for the pin? Gates (clean hit, pins allowed, both
    // legal, not the same team) plus the 1-in-(K+1) roll, or the victim's
    // remaining tolerance is low (a roll in [0, tolerance] under 200).
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    bool ShouldAttemptPin(bool bCleanHit, bool bPinsAllowed, bool bAttackerLegal, bool bVictimLegal, bool bSameTeam, int32 PinDenominatorK, float VictimTolerance) const;

    // Is the finisher meter full? Spirit over 100 forces the next hit to
    // maximum pain.
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    bool FinisherMeterReady(float Spirit) const;

    // Chance this hold breaks at the given threshold (usually 2): hold
    // strength ((attacker stat - 40) + (110 - victim skill)) x 20 x size
    // factor, with the bleeding / on-fire / cuffed / repeat modifiers.
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    float ReversalChance(float AttackerStat, float VictimSkill, float SizeFactor,
        bool bAttackerBleeding, bool bAttackerOnFire, bool bVictimOnFire, bool bVictimCuffed, bool bSameMoveAsLast, float Threshold) const;
};
