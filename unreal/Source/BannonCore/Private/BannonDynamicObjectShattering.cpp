// Copyright BANNON.
#include "BannonDynamicObjectShattering.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_weapon.h"
THIRD_PARTY_INCLUDES_END

UBannonDynamicObjectShattering::UBannonDynamicObjectShattering()
{
	PrimaryComponentTick.bCanEverTick = false;
}

void UBannonDynamicObjectShattering::BeginPlay()
{
	Super::BeginPlay();
}

FBannonShatterResult UBannonDynamicObjectShattering::ShatterLightTube(float ImpactVelCmPerSec, float MassKg, FVector Location)
{
	return EvaluateShatter(FName(TEXT("LightTube")), LightTubeThresholdN, ImpactVelCmPerSec, MassKg, Location);
}

FBannonShatterResult UBannonDynamicObjectShattering::EvaluateShatter(FName ObjectType, float ThresholdN, float ImpactVelCmPerSec, float MassKg, FVector Location)
{
	const float VelMs = ImpactVelCmPerSec / 100.0f;   // UE cm/s -> native m/s
	const bannon::LightTubeImpact Hit = bannon::lightTubeImpact(VelMs, MassKg, ThresholdN);
	FBannonShatterResult Result;
	Result.bShattered = Hit.shattered;
	Result.CutDamage = Hit.cutDamage;
	Result.BleedRisk = Hit.bleedRisk;
	if (Hit.shattered)
	{
		OnObjectShattered.Broadcast(ObjectType, Location, Hit.cutDamage);
	}
	return Result;
}
