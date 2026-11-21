// Copyright BANNON.
// Turnbuckle Deformation Physics (gap-plan P3) — the corner as a weapon. The UE half of
// native/include/bannon_turnbuckle.h.
//
// HISTORY: the gap plan flagged that the doc-named functions (exposeTurnbuckle /
// trapInCorner / climbTurnbuckle) never existed in code. Verified 2026-11-19: this
// component was an empty stub (ctor + BeginPlay only) and so was the corner state machine.
// This is the real API, built on the tested native law: pads absorb (0.55x), exposed steel
// hits 2.2x — a 4x difference at the same speed — and deformation accumulates until the pad
// knocks loose and the corner counts as exposed on its own.
//
// Corner index 0..3 matches the arena's post order (ABannonArena::Posts / GetPostLocation).
// Attach this component to the arena actor; ExposePad hides that corner's 3 pad meshes.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonTurnbuckleDeformationPhysics.generated.h"

class ABannonArena;

/** One corner's turnbuckle state: padded or exposed, and how bent it is (0 = fresh, 1 = destroyed). */
USTRUCT(BlueprintType)
struct FBannonTurnbuckleState
{
	GENERATED_BODY()
	UPROPERTY(BlueprintReadOnly) bool bExposed = false;
	UPROPERTY(BlueprintReadOnly) float Deformation = 0.0f;
};

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonTurnbuckleDeformationPhysics : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonTurnbuckleDeformationPhysics();

	/** The arena this component's corners belong to (auto-found on BeginPlay if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Turnbuckle")
	ABannonArena* Arena = nullptr;

	/** Peel the pad off a corner (0..3). The next smash lands on steel. Hides the pad meshes. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Turnbuckle")
	void ExposePad(int32 CornerIndex);

	/** True if the pad was peeled off OR knocked loose by accumulated deformation. */
	UFUNCTION(BlueprintPure, Category="Bannon|Turnbuckle")
	bool IsPadExposed(int32 CornerIndex) const;

	/** Current deformation of a corner (0 = fresh, 1 = destroyed). */
	UFUNCTION(BlueprintPure, Category="Bannon|Turnbuckle")
	float GetDeformation(int32 CornerIndex) const;

	/** Smash a body into a corner. BodyVel is cm/s (UE units); MassKg is the victim's mass.
	 *  Returns damage (padded vs. exposed is a 4x difference at the same speed). Out params
	 *  report the corner's new deformation, whether the pad just knocked loose, and whether
	 *  the hit is a bleed risk (exposed steel at speed — the bleed-system hook). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Turnbuckle")
	float SmashInto(int32 CornerIndex, FVector BodyVelCmPerSec, float MassKg,
	                float& OutDeformation, bool& bOutPadKnockedLoose, bool& bOutBleedRisk);

	/** Re-pad one corner (fresh pad, no deformation). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Turnbuckle")
	void ResetCorner(int32 CornerIndex);

	/** Re-pad all four corners. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Turnbuckle")
	void ResetAll();

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Turnbuckle")
	TArray<FBannonTurnbuckleState> Corners;

protected:
	virtual void BeginPlay() override;

private:
	bool ValidCorner(int32 CornerIndex) const { return CornerIndex >= 0 && CornerIndex < Corners.Num(); }
	void SetPadVisibility(int32 CornerIndex, bool bVisible);
};
