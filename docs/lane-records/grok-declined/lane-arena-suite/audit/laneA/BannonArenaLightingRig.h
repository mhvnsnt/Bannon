// Copyright BANNON.
// ABannonArenaLightingRig — builds an arena's light from its asset.
//
// WHAT IT DOES AT BeginPlay: creates the asset's lights as real light
// components (spotlights + point lights), and drops a scene-component
// marker at every pyro cue point (the pyro system aims at the markers).
// WHAT THE LEVEL BP DOES: passes its meshes to ApplyTronMaterials (the
// rig does not own the stage/ramp/apron/barricade meshes, the level does)
// and its ring-post meshes to ApplyRingPostLEDs.
//
// MOBILE TIER: set bMobileTier (the GameMode sets it from the device
// profile) and the rig turns off every shadow except the key light's and
// caps the rig at MaxMobileLights. Lumen is a project setting, not a
// per-actor one — the asset's bUseLumen is the intent, and the ini
// snippet in docs/UE_ARENA_LIGHTING_2K.md is where it actually flips.
#pragma once

#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "BannonArenaAsset.h"
#include "BannonArenaLightingRig.generated.h"

class UMeshComponent;
class UStaticMeshComponent;
class ULightComponent;

UCLASS()
class BANNONCORE_API ABannonArenaLightingRig : public AActor
{
	GENERATED_BODY()

public:
	ABannonArenaLightingRig();

	virtual void BeginPlay() override;

	/** The arena this rig lights. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	TObjectPtr<UBannonArenaAsset> ArenaAsset;

	/** True on phones/tablets: shadows off except the key light, and the
	 * rig caps at MaxMobileLights. The GameMode sets this. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	bool bMobileTier = false;

	/** How many lights the mobile tier keeps (the rest go dark). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	int32 MaxMobileLights = 4;

	/** Build the rig from the asset (called by BeginPlay; safe to call
	 * again after swapping the asset — old components are destroyed). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	void BuildRig();

	/** Put the asset's tron materials on the level's meshes. Empty slots
	 * fall back to the asset's TronMaterial. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	void ApplyTronMaterials(UStaticMeshComponent* StageMesh, UStaticMeshComponent* RampMesh,
		UStaticMeshComponent* ApronMesh, UStaticMeshComponent* BarricadeMesh);

	/** Put the asset's LED colors on the four ring-post meshes (one
	 * dynamic material per post, "LEDColor" vector parameter). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	void ApplyRingPostLEDs(const TArray<UMeshComponent*>& RingPostMeshes);

	/** The pyro marker for a cue name (nullptr when the rig has none). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	USceneComponent* GetPyroPoint(FName CueName) const;

	/** The lights this rig built (in asset order). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena")
	TArray<ULightComponent*> GetBuiltLights() const { return BuiltLights; }

protected:
	void ClearRig();
	void ApplyMobileTier();

private:
	UPROPERTY()
	TArray<TObjectPtr<ULightComponent>> BuiltLights;

	UPROPERTY()
	TArray<TObjectPtr<USceneComponent>> PyroMarkers;

	UPROPERTY()
	TObjectPtr<USceneComponent> RigRoot;
};
