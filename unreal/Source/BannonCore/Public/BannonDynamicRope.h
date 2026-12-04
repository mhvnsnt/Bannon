// Copyright BANNON.

#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonDynamicRope.generated.h"

class UCableComponent;

// Which side configuration a rope runs (Create-A-Ring, W5 P6). Mirrors native
// RingSideKind in bannon_arena.h. The arena owns one rope per side and sets
// each rope's kind from its RingSides config in BeginPlay.
UENUM(BlueprintType)
enum class EBannonRingSideKind : uint8 { Normal, Barbed, None, LightTube };

/** The verdict of a body running into a side's ropes. */
USTRUCT(BlueprintType)
struct FBannonRopeContactResult
{
	GENERATED_BODY()

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Physics") bool bRebounded = false;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Physics") float Damage = 0.0f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Physics") float BleedRisk = 0.0f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Physics") bool bFellOut = false;
};

USTRUCT(BlueprintType)
struct FBannonVerletPoint
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	FVector CurrentPosition = FVector::ZeroVector;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	FVector OldPosition = FVector::ZeroVector;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	bool bIsPinned = false;
};

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonDynamicRope : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonDynamicRope();

	// Calculate and apply tension force against a wrestler's body mass
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	void ApplyRopeTension(class ACharacter* InteractingCharacter, FVector HitLocation);

	// Multiplier for when a wrestler bounces off the ropes
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	FVector CalculateReboundVelocity(FVector IncomingVelocity, float RopeTensionScalar);

	// Simulate Verlet integration for the rope points
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	void SimulateVerletRope(float DeltaTime);

	// Solve rope segment constraints to maintain resting distance
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	void ResolveVerletConstraints();

	/** This rope's Create-A-Ring side config (set by the arena in BeginPlay). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	EBannonRingSideKind SideKind = EBannonRingSideKind::Normal;

	// Rope contact (W5, P6): what happens when a body runs into this side's
	// ropes. ApproachVel is cm/s (UE units). Normal ropes rebound clean; barbed
	// wire rebounds and cuts; no ropes means out you go; light tubes give way
	// and cut. Mirrors native ropeContact.
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	FBannonRopeContactResult RopeContact(float ApproachVelCmPerSec, float MassKg);

	// Tangle check (W5, P6): a slow or gassed body flops INTO the ropes instead
	// of rebounding (native ropeTangles). Stamina comes from the fighter when
	// the character is one; anyone else is treated as fresh.
	UFUNCTION(BlueprintCallable, Category="Bannon|Physics")
	bool EvaluateTangle(class ACharacter* InteractingCharacter);

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	TArray<FBannonVerletPoint> RopeNodes;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	float RopeElasticity;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	float SegmentLength;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	int32 ConstraintIterations;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Physics")
	FVector WindForce;

protected:
	virtual void BeginPlay() override;

private:
	// Reference to the cable component representing the rope
	UCableComponent* RopeCable;
};
