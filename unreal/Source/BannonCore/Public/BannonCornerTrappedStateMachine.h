// Copyright BANNON.
// Corner Trapped State Machine (gap-plan P3) — the corner as a grapple position. A per-fighter
// component: when a wrestler is whipped into a corner and held there, they are TRAPPED until
// they mash out (stamina decides how fast — the overexertion idea applied to a corner instead
// of a lift) or the attacker smashes them into the turnbuckle. The escape struggle runs on the
// tested native law in bannon_turnbuckle.h (cornerEscapeStep); the smash runs through
// UBannonTurnbuckleDeformationPhysics, so padded vs. exposed steel is a real 4x difference.
//
// HISTORY: like the turnbuckle component, this was an empty stub (ctor + BeginPlay only) until
// the north-star lane built it. The doc-named trapInCorner is TrapInCorner here.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonCornerTrappedStateMachine.generated.h"

class ABannonFighter;
class UBannonTurnbuckleDeformationPhysics;

UENUM(BlueprintType)
enum class EBannonCornerState : uint8 { Free, Trapped, Escaped, Smashed };

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonCornerTrappedStateMachine : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonCornerTrappedStateMachine();

	/** The arena's turnbuckle component (auto-found on BeginPlay if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Corner")
	UBannonTurnbuckleDeformationPhysics* Turnbuckle = nullptr;

	/** Hold this fighter in a corner (0..3, arena post order). Attacker may be null (AI/ref). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Corner")
	void TrapInCorner(int32 CornerIndex, ABannonFighter* Attacker);

	/** Escape input, 0..1 (mash strength this frame). Call every tick while trapped; returns
	 *  true the tick the escape completes. A gassed wrestler barely moves the needle. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Corner")
	bool AttemptEscape(float MashInput01);

	/** Let the fighter out of the corner without a smash (attacker walks off, ref breaks it up). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Corner")
	void ReleaseFromCorner();

	/** Drive the trapped victim into the turnbuckle. BodyVel is cm/s (UE units); MassKg is the
	 *  victim's mass. Returns the damage from the smash (0 if not trapped). The victim leaves
	 *  the corner on the rebound. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Corner")
	float SmashTrappedVictim(FVector BodyVelCmPerSec, float MassKg);

	UFUNCTION(BlueprintPure, Category="Bannon|Corner")
	EBannonCornerState GetState() const { return State; }

	/** Corner the fighter is trapped in (-1 when free). */
	UFUNCTION(BlueprintPure, Category="Bannon|Corner")
	int32 GetCornerIndex() const { return CornerIndex; }

	/** Escape progress 0..1 while trapped. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Corner")
	float EscapeProgress = 0.0f;

protected:
	virtual void BeginPlay() override;

private:
	EBannonCornerState State = EBannonCornerState::Free;
	int32 CornerIndex = -1;
	ABannonFighter* AttackerRef = nullptr;
};
