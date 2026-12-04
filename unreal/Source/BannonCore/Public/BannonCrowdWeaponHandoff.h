#pragma once

#include "CoreMinimal.h"
#include "UObject/NoExportTypes.h"
#include "BannonCrowdWeaponHandoff.generated.h"

class AActor;

// Phase 6 #59: Crowd Weapon Hand-offs — throw event + spawn wiring (W5, P5).
// EvaluateFanHandoff decides WHETHER the crowd offers a weapon; ThrowWeapon is
// the other half — it spawns the weapon actor and arcs it over the barricade.
// No weapon actor classes exist in C++ yet, so the class map is Blueprint-
// populated (WeaponClasses): the map key is the class NAME EvaluateFanHandoff
// returns ("FoldingChair", "EmptyBottle"). A name with no mapped class logs a
// warning and returns null — the crowd offered, but the prop doesn't exist.
// The resolver owns one of these and calls it from ResolveCrowdWeaponHandoff.

DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FOnWeaponThrown, FString, WeaponClassName, AActor*, ThrownWeapon, FVector, TargetLocation);

UCLASS()
class BANNONCORE_API UBannonCrowdWeaponHandoff : public UObject
{
	GENERATED_BODY()

public:
	UFUNCTION(BlueprintCallable, Category="Bannon|Sandbox")
	void EvaluateFanHandoff(float CrowdHeatMatrix, float DistanceToBarricade, UPARAM(ref) bool& bWillOfferWeapon, UPARAM(ref) FString& OutWeaponClass);

	/** Weapon class NAME -> actor class. Populated in Blueprint: no weapon
	 * actor classes exist in C++ yet. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Sandbox")
	TMap<FString, TSubclassOf<AActor>> WeaponClasses;

	/** Fired when a weapon leaves a fan's hands — Blueprint drives the throw
	 * animation / crowd reaction off this. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Sandbox")
	FOnWeaponThrown OnWeaponThrown;

	/** Spawn the offered weapon at SpawnLocation and arc it toward
	 * TargetLocation. Returns the spawned actor, or null when no class is
	 * mapped for the name. WorldContextObject supplies the world (this is a
	 * plain UObject — it has no world of its own). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Sandbox", meta=(WorldContext="WorldContextObject"))
	AActor* ThrowWeapon(const UObject* WorldContextObject, FString WeaponClassName, FVector SpawnLocation, FVector TargetLocation);
};
