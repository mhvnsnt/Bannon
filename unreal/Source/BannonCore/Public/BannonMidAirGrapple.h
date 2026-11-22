#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonMidAirGrapple.generated.h"

// Phase 4 #24: Mid-Air Grapple Interceptions — dive tiers (W5, P6).
// A dive's damage comes from the FALL (native diveDamage, bannon_strike.h) —
// NOT capped at MAX_BODY_VEL, so a balcony dive hits harder than a top-rope
// splash. The tiers are the height bands the Dive Lab and the resolver read.
// The interception evaluation itself is still the MVP stub (returns true);
// the catching slam now APPLIES the fall's damage to the diver and links a
// Flow Reversal for the catcher through the resolver.

// Dive height tiers. Mirrors native DiveTier in bannon_strike.h.
UENUM(BlueprintType)
enum class EBannonDiveTier : uint8 { TopRope, Ladder, Balcony, Extreme };

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonMidAirGrapple : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonMidAirGrapple();

	// Detects if a diving opponent can be intercepted based on collision trajectories
	UFUNCTION(BlueprintCallable, Category="Bannon|Grappling")
	bool EvaluateMidAirInterception(AActor* Attacker, AActor* DivingOpponent);

	// Transitions from mid-air collision into a catching slam (e.g., Powerslam, RKO).
	// The catch redirects the fall: the diver eats the dive damage for the height
	// they fell from, and the catcher links a Flow Reversal through the resolver.
	UFUNCTION(BlueprintCallable, Category="Bannon|Grappling")
	void ExecuteCatchingSlam(AActor* Attacker, AActor* DivingOpponent, FName SlamType);

	/** The dive tier for a fall height (top rope ~150 cm, balcony 20 ft ~610 cm). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grappling")
	EBannonDiveTier GetDiveTier(float DiveHeightCm);

	/** The damage a dive from this height deals (fall-velocity based — the
	 * height bonus is NOT capped at MAX_BODY_VEL). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grappling")
	float GetDiveDamage(float DiveHeightCm, float MassKg);

protected:
	virtual void BeginPlay() override;
};
