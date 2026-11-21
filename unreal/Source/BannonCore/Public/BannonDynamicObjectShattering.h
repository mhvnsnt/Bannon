#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonDynamicObjectShattering.generated.h"

// Phase 2 #13: Dynamic Object Shattering — built out (W5, P5).
// Light tubes are glass: they shatter when impact force beats the threshold,
// and a shatter is CUT damage (local, bleeds) rather than blunt HP. The law
// lives in native bannon_weapon.h (lightTubeImpact, pinned by test_w5_p5p9);
// this component is the UE surface: it evaluates the shatter, returns the
// numbers, and broadcasts so Blueprint can drive particles/sound/debris.
// Lives on the arena (the environment owns breakables); the resolver calls it
// from ResolveLightTubeHit.

/** The verdict of a shatter evaluation. */
USTRUCT(BlueprintType)
struct FBannonShatterResult
{
	GENERATED_BODY()

	/** True when the impact force beat the threshold. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Shatter") bool bShattered = false;

	/** Cut damage from the glass (0 when it didn't shatter). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Shatter") float CutDamage = 0.0f;

	/** Bleed chance 0..1 from the glass (0 when it didn't shatter). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Shatter") float BleedRisk = 0.0f;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FOnObjectShattered, FName, ObjectType, FVector, Location, float, CutDamage);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonDynamicObjectShattering : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonDynamicObjectShattering();

	/** Force (N) that shatters a light tube. 60 N = a firm swing, not a tap. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Shatter")
	float LightTubeThresholdN = 60.0f;

	/** Fired when anything shatters — Blueprint drives particles/sound/debris. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Shatter")
	FOnObjectShattered OnObjectShattered;

	/** Evaluate a light-tube hit. ImpactVel is cm/s (UE units); MassKg is the
	 * striking body's mass. Returns the shatter verdict; broadcasts on shatter. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Shatter")
	FBannonShatterResult ShatterLightTube(float ImpactVelCmPerSec, float MassKg, FVector Location);

	/** Generic breakable evaluation for anything with a shatter threshold
	 * (glass panes, bottles). Same law, caller-supplied threshold + type name. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Shatter")
	FBannonShatterResult EvaluateShatter(FName ObjectType, float ThresholdN, float ImpactVelCmPerSec, float MassKg, FVector Location);

protected:
	virtual void BeginPlay() override;
};
