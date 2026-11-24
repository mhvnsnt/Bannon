// Copyright BANNON.
// BANNON_GHOUL_FEED — the headlock feed mode (S5, from S1 §2.3).
//
// SOURCE: Ultra Violence Pro Wrestling's Ghoul system, as described in S1 §2.3 (the
// teardown). The feed is the meter's slow fill: in feed mode the attacker works the
// victim through a hold cycle — lockup -> rear hold -> headlock — and the meter
// ticks up while the feed runs. The feed also reads CONTEXT SPOTS from nearby
// environment features (a table, a guardrail, a turnbuckle pad): a hold near a
// feature becomes a spot on that feature.
//
// WHY ITS OWN COMPONENT (S1 §2.3): the feed is a MODE with its own lifecycle (start
// / cycle / interrupt / stop) and its own inputs (the victim, the nearby features).
// The meter is a NUMBER with gain events. Folding the mode into the meter would make
// the meter own the victim pointer and the stage machine — two jobs, one component.
// The feed drives the meter; the meter does not know the feed exists.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. The feature
// anchors are level data (set in Blueprint — the level places the tables and rails);
// the choreography for each feed stage is the caller's job. First real UE compile is
// the UE5/Lyra build program's job.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonGhoulFeed.generated.h"

class ABannonFighter;
class UBannonGhoulMeter;

/** The feed cycle: lockup -> rear hold -> headlock, then back to lockup. */
UENUM(BlueprintType)
enum class EBannonGhoulFeedStage : uint8 { Lockup, RearHold, Headlock };

/** One environment feature the feed can read a context spot from (level data — the
 * level places the tables, rails, and pads and names them here). */
USTRUCT(BlueprintType)
struct FBannonGhoulFeatureAnchor
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	FName FeatureId;

	/** Where the feature is (cm, world space — the level fills this in). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	FVector Location = FVector::ZeroVector;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonGhoulFeedStageDelegate, EBannonGhoulFeedStage, Stage, FName, ContextSpot);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonGhoulFeed : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonGhoulFeed();

	/** How long each feed stage lasts before the cycle advances (BANNON TUNING). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float StageDurationSec = 3.0f;

	/** How close a feature must be to become a context spot (cm). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float ContextSpotRangeCm = 300.0f;

	/** The environment features this match (level data, set in Blueprint). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	TArray<FBannonGhoulFeatureAnchor> FeatureAnchors;

	/** Start feeding on a victim (the attacker enters feed mode). False with no victim. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	bool StartFeed(ABannonFighter* Victim);

	/** Stop feeding (the victim escaped, or the attacker broke the hold). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void StopFeed();

	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	bool IsFeeding() const { return bFeeding; }

	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	EBannonGhoulFeedStage GetFeedStage() const { return CurrentStage; }

	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	ABannonFighter* GetFeedVictim() const { return FeedVictim; }

	/** The nearest environment feature within range of the feed (None when none is
	 * near). The choreography layer reads this when a stage changes — a headlock
	 * near a table becomes a table spot. */
	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	FName FindContextSpot() const;

	/** Stop the feed. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void ResetForMatch();

	/** Fired when the feed advances a stage (the choreography listens for it). */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Ghoul") FBannonGhoulFeedStageDelegate OnFeedStageChanged;

protected:
	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	/** The owner's ghoul meter (auto-found on BeginPlay). */
	UPROPERTY()
	UBannonGhoulMeter* GhoulMeter = nullptr;

	UPROPERTY()
	ABannonFighter* FeedVictim = nullptr;

	bool bFeeding = false;
	EBannonGhoulFeedStage CurrentStage = EBannonGhoulFeedStage::Lockup;
	float StageTimeSec = 0.0f;
};
