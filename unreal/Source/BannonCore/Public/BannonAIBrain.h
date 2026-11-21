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
    float Cowardice; // 0.0 to 1.0

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
    float Aggression; // 0.0 to 1.0

    // CPU Logic tables (Fire Pro-style situation AI) driving this brain's move
    // choices. When null, DecideNextAction returns None and the brain falls back
    // to its older behaviour (desperation / weapon scan).
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
    UBannonCpuLogic* CpuLogic = nullptr;

    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    void EvaluateDesperation(float CurrentHP, float Stamina);

    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    bool ScanForWeapons(float DistanceToNearestWeapon);

    // The main move decision: which move to do now, from the CPU Logic tables
    // (situation + opponent condition + priority chains). Returns None when no
    // CpuLogic is assigned or no row matches.
    UFUNCTION(BlueprintCallable, Category="Bannon|AI")
    FName DecideNextAction(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID) const;
};
