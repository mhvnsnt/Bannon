// Copyright BANNON.
// UCreationPartAsset — one CAW part as a data asset. The original fields
// (ItemID, PartMesh, bAllowsLayering, MaxLayerCount, DefaultLayerOverrides)
// are untouched; the 2K fields below mirror FBannonCreationPartRow
// (BannonCreationData.h) so an asset can be filled from a DataTable row
// without losing anything.
//
// 2K26 layer limits (BannonCreation::HeadBodyMaxLayers 40,
// AttireMaxLayers 60): a head/body part's MaxLayerCount defaults to 40,
// an attire part's to 60 — the editor clamps to those.
#pragma once
#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonCreationData.h"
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

    /** Display name for the editor. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FString DisplayName;

    /** Which slot the part fills (Elbow, Face, Hair, UpperBody, ...). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FName Category;

    /** Which game the part came from (WrestleManiaXIX, WWE2K19). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FName SourceGame;

    /** The part's id in its source game ("me0_000"). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FString SourcePartId;

    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    EBannonCreationGender Gender = EBannonCreationGender::Any;

    /** The part's path in the source extraction. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FString SourcePath;

    /** The source format ("YOBJ v00030001", "BIN"). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    FString Format;

    /** Material variants the part ships with. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    TArray<FName> MaterialVariants;

    /** Free tags for the editor's filters. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    TArray<FName> SlotTags;

    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Creation")
    EBannonDecodeStatus DecodeStatus = EBannonDecodeStatus::Cataloged;

    /** Fill this asset from a DataTable row (mirrors every field). */
    UFUNCTION(BlueprintCallable, Category="Bannon|Creation")
    void FillFromRow(const FBannonCreationPartRow& Row);
};
