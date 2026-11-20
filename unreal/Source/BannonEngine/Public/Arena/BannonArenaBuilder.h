// Copyright BANNON.
// ABannonArenaBuilder — assembles a venue from a UBannonArenaDefinition (or an arena JSON file) at real
// scale. World layout (UE units = cm): ring centre at the origin, arena floor Z = 0, mat top at
// Z = Ring.MatHeightCm, entrance axis along -X (stage/titantron/ramp at negative X, hard cam at +Y).
//
// Every slot builds from its own mesh if one is assigned, otherwise from an engine basic-shape
// placeholder at the correct real-world size, so a definition is viewable the moment UE is installed
// and each placeholder is swapped for production art by filling the slot — no code change.
//
// The ring built here is visual + collision shell only. Rope physics stays with ABannonArena /
// bannon_arena.h (rope boundary + rebound law); call ApplyToArenaActor() to push the ring dimensions
// and colours into an existing ABannonArena so both read the same numbers.
#pragma once

#include "CoreMinimal.h"
#include "GameFramework/Actor.h"
#include "Arena/BannonArenaDefinition.h"
#include "BannonArenaBuilder.generated.h"

class USceneComponent;
class UStaticMeshComponent;
class UInstancedStaticMeshComponent;
class USpotLightComponent;
class UMaterialInstanceDynamic;

UCLASS(Blueprintable)
class BANNONENGINE_API ABannonArenaBuilder : public AActor
{
	GENERATED_BODY()
public:
	ABannonArenaBuilder();

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") TObjectPtr<UBannonArenaDefinition> Definition;

	// Alternative to Definition: a file name under Content/Data/Arenas (e.g. "buc.json").
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") FString ArenaJson;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") bool bBuildOnBeginPlay = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena") bool bBuildInEditor = true;   // OnConstruction preview

	// Build every slot. Safe to call repeatedly — the previous build is destroyed first.
	UFUNCTION(BlueprintCallable, CallInEditor, Category="Bannon|Arena") void Rebuild();
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") void ClearBuilt();
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") bool LoadFromJson(const FString& FileName);

	// Read-only results for cameras / AI / the entrance director.
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") FVector GetStageFrontCm() const;
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") FVector GetRampEndCm() const;
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") FBox GetRingBoundsCm() const;

	// Push ring size/colours into an ABannonArena (rope physics owner) found in the same world.
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") void ApplyToArenaActor(AActor* ArenaActor) const;

protected:
	virtual void BeginPlay() override;
	virtual void OnConstruction(const FTransform& Transform) override;

	UPROPERTY(VisibleAnywhere, Category="Bannon|Arena") TObjectPtr<USceneComponent> Root;
	UPROPERTY(Transient) TArray<TObjectPtr<UActorComponent>> Built;

private:
	const FBannonArenaSpec* ActiveSpec() const;

	void BuildVenue(const FBannonArenaSpec& S);
	void BuildRing(const FBannonArenaSpec& S);
	void BuildRingside(const FBannonArenaSpec& S);
	void BuildStage(const FBannonArenaSpec& S);
	void BuildRamp(const FBannonArenaSpec& S);
	void BuildLighting(const FBannonArenaSpec& S);
	void BuildSignage(const FBannonArenaSpec& S);
	void BuildProps(const FBannonArenaSpec& S);

	// a box/cylinder/plane at a real-world size, using the part's mesh+material if set
	UStaticMeshComponent* AddPiece(const FName Name, const FBannonArenaPart* Part, const TCHAR* FallbackShape,
		const FVector& CenterCm, const FVector& SizeCm, const FRotator& Rot, const FString& FallbackColor);
	UInstancedStaticMeshComponent* AddInstanced(const FName Name, const FBannonArenaPart* Part, const TCHAR* FallbackShape, const FString& FallbackColor);
	USpotLightComponent* AddSpot(const FName Name, const FBannonLightGroup& G, const FVector& PosCm, const FVector& TargetCm);
	UMaterialInstanceDynamic* MakeColorMID(UStaticMeshComponent* C, const FString& Hex, float Emissive);

	FBannonArenaSpec LoadedSpec;
	bool bHasLoadedSpec = false;
	FVector StageFront = FVector::ZeroVector;
	FVector RampEnd = FVector::ZeroVector;
	int32 DynamicLightsUsed = 0;
	int32 DynamicLightBudget = 4;
};
