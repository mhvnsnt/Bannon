// Copyright BANNON.
#pragma once
#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonCreationPartAsset.generated.h"

USTRUCT(BlueprintType)
struct FPartLayerParams
{
    GENERATED_BODY()
    UPROPERTY(EditAnywhere, BlueprintReadWrite) FVector Offset;
    UPROPERTY(EditAnywhere, BlueprintReadWrite) FRotator Rotation;
    UPROPERTY(EditAnywhere, BlueprintReadWrite) float Scale;
};

// MDickie base bodies (docs/MDICKIE_BASES.md): the shared low-poly base bodies
// the whole roster can wear as an attire layer. A part whose BaseBody is set is
// a BASE BODY part, not a costume piece — it replaces the fighter's body mesh.
// The meshes come from the Wrestling Empire Steam extraction (app 1620340) and
// are GATED: until they land, PartMesh stays empty and the loader falls back to
// the procedural body (see UBannonMDickieBaseLibrary). REFEREE is a 10th entry
// because the web build's MDICKIE_MAP has it.
UENUM(BlueprintType)
enum class EMBannonBaseBody : uint8
{
	None            UMETA(DisplayName="Not A Base Body"),
	Monster         UMETA(DisplayName="Monster"),
	Powerhouse      UMETA(DisplayName="Powerhouse"),
	Technician      UMETA(DisplayName="Technician"),
	Brawler         UMETA(DisplayName="Brawler"),
	Cruiser         UMETA(DisplayName="Cruiser"),
	Luchador        UMETA(DisplayName="Luchador"),
	Suit            UMETA(DisplayName="Suit"),
	Female          UMETA(DisplayName="Female"),
	FemaleAthletic  UMETA(DisplayName="Female Athletic"),
	Referee         UMETA(DisplayName="Referee")
};

UCLASS(BlueprintType)
class BANNONENGINE_API UCreationPartAsset : public UPrimaryDataAsset
{
    GENERATED_BODY()
public:
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName ItemID;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<USkeletalMesh> PartMesh;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) bool bAllowsLayering;
    UPROPERTY(EditAnywhere, BlueprintReadOnly, meta=(EditCondition="bAllowsLayering")) int32 MaxLayerCount;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TArray<FPartLayerParams> DefaultLayerOverrides;

    // MDickie base-body layer (Lane B). None = an ordinary costume part.
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|MDickieBase") EMBannonBaseBody BaseBody = EMBannonBaseBody::None;
    // True when this part IS one of the MDickie base bodies (vs a costume piece).
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|MDickieBase") bool bIsMDickieBase = false;
    // Where the mesh comes from once extracted, e.g.
    // "assets/models/mdickie_bases/MONSTER.glb". Empty until the Steam pull lands.
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|MDickieBase") FString SourceMeshPath;
};
