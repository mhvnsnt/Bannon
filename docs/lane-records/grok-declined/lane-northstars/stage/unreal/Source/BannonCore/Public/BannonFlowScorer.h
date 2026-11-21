// Copyright BANNON.
// BANNON_FLOW — combo / rhythm scoring (gap-plan P2). The UE half of native/include/bannon_flow.h.
// A per-fighter component: strikes, grapples, taunts, weapon hits, dives and reversals fed within
// a timing window chain together for escalating score; a mistimed input (or silence past the
// window) breaks the chain. Taunts count as links and pay crowd heat. Design DNA from Ultra
// Violence Pro Wrestling's Tony Hawk-esque scoring layer, re-implemented from the described
// mechanic in BANNON's own engine (see docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md).
//
// FEEDING IT: the combat systems report every resolved input through ReportInput, with the hit's
// kinetic weight (ImpactMult — 1.0 = a plain hit, higher = harder landing). The chain decays on
// its own in TickComponent, so the HUD never shows a live chain the player already lost.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_flow.h"
THIRD_PARTY_INCLUDES_END

#include "BannonFlowScorer.generated.h"

UENUM(BlueprintType)
enum class EBannonFlowKind : uint8 { Strike, Grapple, Taunt, Weapon, Dive, Reversal };

DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FBannonChainLinkedDelegate, int32, Chain, float, Multiplier, float, ScoreGained);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonChainBrokenDelegate, int32, LostChain);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonTauntLinkedDelegate, float, HeatBonus);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonFlowScorer : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonFlowScorer();

	/** Report one resolved input. ImpactMult is the hit's kinetic weight (1.0 = plain hit). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Flow")
	void ReportInput(EBannonFlowKind Kind, float ImpactMult);

	/** Total flow score this match. */
	UFUNCTION(BlueprintPure, Category="Bannon|Flow")
	float GetScore() const;

	/** Current chain length (0 when no chain is live). */
	UFUNCTION(BlueprintPure, Category="Bannon|Flow")
	int32 GetChainLength() const;

	/** Current chain multiplier (1.0 when no chain is live). */
	UFUNCTION(BlueprintPure, Category="Bannon|Flow")
	float GetMultiplier() const;

	/** Clear the chain and the score. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Flow")
	void ResetForMatch();

	UPROPERTY(BlueprintAssignable, Category="Bannon|Flow") FBannonChainLinkedDelegate OnChainLinked;
	UPROPERTY(BlueprintAssignable, Category="Bannon|Flow") FBannonChainBrokenDelegate OnChainBroken;
	UPROPERTY(BlueprintAssignable, Category="Bannon|Flow") FBannonTauntLinkedDelegate OnTauntLinked;

protected:
	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	/** Match clock: seconds since BeginPlay (re-zeroed by ResetForMatch). */
	float MatchTime() const;
	float MatchStartTime = 0.0f;

	static bannon::FlowKind ToNativeKind(EBannonFlowKind Kind);

	/** The tested law — same pattern as ABannonArena's bannon::Arena member. */
	bannon::FlowChain Native;
};
