// Copyright BANNON.
// UBannonArenaAsset — one arena: its meshes, its screens, and its light.
// The original fields (ArenaID, BarricadeMesh, RampMesh, TronMaterial)
// are untouched; the lighting rig below is what ABannonArenaLightingRig
// builds at BeginPlay.
//
// LIGHTING MODEL (see docs/UE_ARENA_LIGHTING_2K.md): a key spotlight over
// the ring, a cool ambient wash, one LED color per ring post, emissive
// tron materials per surface, and named pyro cue points. Lumen is the
// baseline on Win64; the mobile tier turns it off and leans on the baked
// wash + emissive trons instead (the rig's bMobileTier switch).
#pragma once
#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonArenaAsset.generated.h"

/** One light in the rig (built as a component by the lighting rig actor). */
USTRUCT(BlueprintType)
struct FArenaLight
{
	GENERATED_BODY()

	/** What the light is ("key_spot", "ramp_wash"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FName LightName;

	/** Position relative to the arena origin (cm). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FVector Location = FVector::ZeroVector;

	/** Where it points (degrees; only used for spotlights). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FRotator Rotation = FRotator::ZeroRotator;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FLinearColor Color = FLinearColor::White;

	/** Brightness in candela (UE's physical light units). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	float Intensity = 10000.0f;

	/** True = spotlight (cone), false = point light (all directions). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	bool bSpotlight = false;

	/** Cone angle in degrees (spotlights only). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	float ConeAngle = 45.0f;

	/** Whether this light casts shadows (the mobile tier turns all but
	 * the key light's shadows off). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	bool bCastShadows = false;
};

/** One pyro firing point (a marker the pyro system aims at). */
USTRUCT(BlueprintType)
struct FArenaPyroPoint
{
	GENERATED_BODY()

	/** What fires here ("stage_fountains", "turnbuckle_ne"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FName CueName;

	/** Position relative to the arena origin (cm). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	FVector Location = FVector::ZeroVector;

	/** True when the point is on a turnbuckle. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Arena")
	bool bTurnbuckle = false;
};

UCLASS(BlueprintType)
class BANNONENGINE_API UBannonArenaAsset : public UPrimaryDataAsset
{
    GENERATED_BODY()
public:
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName ArenaID;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<UStaticMesh> BarricadeMesh;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<UStaticMesh> RampMesh;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<UMaterialInterface> TronMaterial;

    /** Tron material per surface (falls back to TronMaterial when empty). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TSoftObjectPtr<UMaterialInterface> StageTronMaterial;

    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TSoftObjectPtr<UMaterialInterface> RampTronMaterial;

    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TSoftObjectPtr<UMaterialInterface> ApronTronMaterial;

    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TSoftObjectPtr<UMaterialInterface> BarricadeTronMaterial;

    /** One LED color per ring post (4 entries, in post order). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TArray<FLinearColor> RingPostLEDColors;

    /** The lights the rig builds (key spot + washes). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TArray<FArenaLight> Lights;

    /** Where pyro fires from. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    TArray<FArenaPyroPoint> PyroCuePoints;

    /** The crowd wash: how bright the house lights on the crowd are. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    float CrowdLightingIntensity = 500.0f;

    /** The ambient wash color (cool blue by default — the arena at night). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    FLinearColor AmbientLightColor = FLinearColor(0.35f, 0.45f, 0.65f);

    /** Whether Lumen global illumination is on for this arena (Win64
     * baseline; the mobile tier overrides it off). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Arena")
    bool bUseLumen = true;
};
