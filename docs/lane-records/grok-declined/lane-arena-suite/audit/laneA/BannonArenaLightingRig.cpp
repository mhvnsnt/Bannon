// Copyright BANNON.
#include "BannonArenaLightingRig.h"

#include "Components/PointLightComponent.h"
#include "Components/SceneComponent.h"
#include "Components/SpotLightComponent.h"
#include "Components/StaticMeshComponent.h"
#include "Materials/MaterialInstanceDynamic.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonArena, Log, All);

ABannonArenaLightingRig::ABannonArenaLightingRig()
{
	PrimaryActorTick.bCanEverTick = false;
	RigRoot = CreateDefaultSubobject<USceneComponent>(TEXT("RigRoot"));
	SetRootComponent(RigRoot);
}

void ABannonArenaLightingRig::BeginPlay()
{
	Super::BeginPlay();
	if (ArenaAsset)
	{
		BuildRig();
	}
}

void ABannonArenaLightingRig::BuildRig()
{
	ClearRig();
	if (!ArenaAsset)
	{
		return;
	}
	for (const FArenaLight& Light : ArenaAsset->Lights)
	{
		ULightComponent* Comp = nullptr;
		if (Light.bSpotlight)
		{
			USpotLightComponent* Spot = NewObject<USpotLightComponent>(this, Light.LightName);
			Spot->OuterConeAngle = Light.ConeAngle;
			Spot->InnerConeAngle = Light.ConeAngle * 0.7f;
			Comp = Spot;
		}
		else
		{
			Comp = NewObject<UPointLightComponent>(this, Light.LightName);
		}
		Comp->SetRelativeLocation(Light.Location);
		Comp->SetRelativeRotation(Light.Rotation);
		Comp->SetLightColor(Light.Color);
		Comp->SetIntensity(Light.Intensity);
		Comp->SetCastShadows(Light.bCastShadows);
		Comp->AttachToComponent(RigRoot, FAttachmentTransformRules::KeepRelativeTransform);
		Comp->RegisterComponent();
		BuiltLights.Add(Comp);
	}
	for (const FArenaPyroPoint& Point : ArenaAsset->PyroCuePoints)
	{
		USceneComponent* Marker = NewObject<USceneComponent>(this, Point.CueName);
		Marker->SetRelativeLocation(Point.Location);
		Marker->AttachToComponent(RigRoot, FAttachmentTransformRules::KeepRelativeTransform);
		Marker->RegisterComponent();
		PyroMarkers.Add(Marker);
	}
	if (bMobileTier)
	{
		ApplyMobileTier();
	}
}

void ABannonArenaLightingRig::ApplyTronMaterials(UStaticMeshComponent* StageMesh,
	UStaticMeshComponent* RampMesh, UStaticMeshComponent* ApronMesh, UStaticMeshComponent* BarricadeMesh)
{
	if (!ArenaAsset)
	{
		return;
	}
	struct FTronSlot { UStaticMeshComponent* Mesh; TSoftObjectPtr<UMaterialInterface> Material; };
	const FTronSlot Slots[4] = {
		{ StageMesh, ArenaAsset->StageTronMaterial },
		{ RampMesh, ArenaAsset->RampTronMaterial },
		{ ApronMesh, ArenaAsset->ApronTronMaterial },
		{ BarricadeMesh, ArenaAsset->BarricadeTronMaterial },
	};
	for (const FTronSlot& Slot : Slots)
	{
		if (!Slot.Mesh)
		{
			continue;
		}
		TSoftObjectPtr<UMaterialInterface> Material = Slot.Material.IsNull()
			? ArenaAsset->TronMaterial : Slot.Material;
		if (UMaterialInterface* Loaded = Material.LoadSynchronous())
		{
			Slot.Mesh->SetMaterial(0, Loaded);
		}
	}
}

void ABannonArenaLightingRig::ApplyRingPostLEDs(const TArray<UMeshComponent*>& RingPostMeshes)
{
	if (!ArenaAsset)
	{
		return;
	}
	const int32 Count = FMath::Min(RingPostMeshes.Num(), ArenaAsset->RingPostLEDColors.Num());
	for (int32 i = 0; i < Count; ++i)
	{
		UMeshComponent* Post = RingPostMeshes[i];
		if (!Post)
		{
			continue;
		}
		UMaterialInstanceDynamic* Dyn = Post->CreateDynamicMaterialInstance(0);
		if (Dyn)
		{
			Dyn->SetVectorParameterValue(FName(TEXT("LEDColor")), ArenaAsset->RingPostLEDColors[i]);
		}
	}
}

USceneComponent* ABannonArenaLightingRig::GetPyroPoint(FName CueName) const
{
	for (USceneComponent* Marker : PyroMarkers)
	{
		if (Marker && Marker->GetFName() == CueName)
		{
			return Marker;
		}
	}
	return nullptr;
}

void ABannonArenaLightingRig::ClearRig()
{
	for (ULightComponent* Light : BuiltLights)
	{
		if (Light)
		{
			Light->DestroyComponent();
		}
	}
	BuiltLights.Reset();
	for (USceneComponent* Marker : PyroMarkers)
	{
		if (Marker)
		{
			Marker->DestroyComponent();
		}
	}
	PyroMarkers.Reset();
}

void ABannonArenaLightingRig::ApplyMobileTier()
{
	// Shadows off everywhere except the first (key) light, and the rig
	// caps at MaxMobileLights — the rest go dark.
	for (int32 i = 0; i < BuiltLights.Num(); ++i)
	{
		ULightComponent* Light = BuiltLights[i];
		if (!Light)
		{
			continue;
		}
		if (i >= MaxMobileLights)
		{
			Light->SetVisibility(false);
			continue;
		}
		if (i > 0)
		{
			Light->SetCastShadows(false);
		}
	}
}
