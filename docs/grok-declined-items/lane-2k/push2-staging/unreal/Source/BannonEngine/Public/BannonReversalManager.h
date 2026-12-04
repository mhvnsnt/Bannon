// Copyright BANNON.
#pragma once
#include "CoreMinimal.h"
#include "BannonCombatTiming.h"
#include "BannonReversalManager.generated.h"

// UBannonReversalManager — reversal resolution.
//
// EXTENDED 2026-11-19 (Lane A): ExecuteReversal (the original entry point)
// is untouched. TryReversal adds the timing evaluation: 2K's rule is "press
// the button matching the attack type (light / heavy / grab) inside the
// window", and the window itself is the web build's measured rule (attack
// phase 0.06 -> 0.06 + 0.36 x counterWindow, 1.9 m range) — see
// BannonCombatTiming.h for the numbers and their sources.
//
// The manager is stateless: lockout/cooldown timers live on the fighter's
// UBannonTwoMeterComponent (NoteReversalMissed / NoteReversalSuccess), so
// the caller owns the sequence: CanAttemptReversal -> TryReversal ->
// ExecuteReversal on success.
DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FBannonReversalResolvedSignature,
	EBannonReversalQuality, Quality, EBannonAttackType, AttackType, AActor*, Defender);

UCLASS()
class BANNONENGINE_API UBannonReversalManager : public UObject
{
	GENERATED_BODY()
public:
	UFUNCTION(BlueprintCallable, Category="Bannon|Reversal")
	void ExecuteReversal(FName ReversalType); // Breaker, Block, Dodge, MidMove

	/** Evaluate a reversal attempt. AttackType is the incoming attack's type;
	 * PressedType is the button the defender pressed (they must match);
	 * AttackPhase is the attacker's phase (0..1); DistanceCm is the gap;
	 * CounterWindowScale is the defender's persona multiplier (neutral 1.0).
	 * Returns the quality; Missed covers every failure mode. Fires
	 * OnReversalResolved for the caller to drive stumble / hitstop / camera. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Reversal")
	EBannonReversalQuality TryReversal(AActor* Defender, EBannonAttackType AttackType,
		EBannonAttackType PressedType, float AttackPhase, float DistanceCm,
		float CounterWindowScale = 1.0f);

	/** Fired for every evaluated attempt, success or miss, so the caller can
	 * drive the stumble, the hitstop, the camera punch-in and the lockout. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Reversal")
	FBannonReversalResolvedSignature OnReversalResolved;
};
