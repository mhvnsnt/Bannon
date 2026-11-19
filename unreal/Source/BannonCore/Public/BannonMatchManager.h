#pragma once
#include "CoreMinimal.h"
#include "GameFramework/GameModeBase.h"
#include "BannonMatchManager.generated.h"

UCLASS()
class BANNONCORE_API ABannonMatchManager : public AGameModeBase {
    GENERATED_BODY()
public:
    ABannonMatchManager();

protected:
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

    // The Wrestling Empire match-engine rules this match runs under (lane
    // W3b): format, fall type, stoppage, outside, DQ, sim resolver, pin/count
    // machines, damage, post-match economy. The live loop consults it; the
    // AI brain asks it about pins, reversals and the finisher meter.
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category = "Bannon|Components")
    class UBannonWeMatchRules* WeMatchRules;
};
