// Copyright BANNON.
#include "BannonTurnbuckleDeformationPhysics.h"
#include "BannonArena.h"
#include "Engine/World.h"
#include "EngineUtils.h"
#include "Components/StaticMeshComponent.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_turnbuckle.h"
THIRD_PARTY_INCLUDES_END

UBannonTurnbuckleDeformationPhysics::UBannonTurnbuckleDeformationPhysics()
{
	PrimaryComponentTick.bCanEverTick = false;
	Corners.SetNum(bannon::CORNER_COUNT);
}

void UBannonTurnbuckleDeformationPhysics::BeginPlay()
{
	Super::BeginPlay();
	if (!Arena)
	{
		// the arena is the actor that owns the ring — find it once, then stop looking
		for (TActorIterator<ABannonArena> It(GetWorld()); It; ++It)
		{
			Arena = *It;
			break;
		}
	}
}

void UBannonTurnbuckleDeformationPhysics::SetPadVisibility(int32 CornerIndex, bool bVisible)
{
	if (!Arena || !ValidCorner(CornerIndex))
	{
		return;
	}
	// 12 pads, 3 per post, in post order (ABannonArena::Pads)
	const int32 First = CornerIndex * 3;
	for (int32 i = First; i < First + 3 && i < Arena->Pads.Num(); ++i)
	{
		if (Arena->Pads[i])
		{
			Arena->Pads[i]->SetVisibility(bVisible);
		}
	}
}

void UBannonTurnbuckleDeformationPhysics::ExposePad(int32 CornerIndex)
{
	if (!ValidCorner(CornerIndex))
	{
		return;
	}
	Corners[CornerIndex].bExposed = true;
	SetPadVisibility(CornerIndex, false);
}

bool UBannonTurnbuckleDeformationPhysics::IsPadExposed(int32 CornerIndex) const
{
	if (!ValidCorner(CornerIndex))
	{
		return false;
	}
	// exposed by hand, or knocked loose by accumulated deformation — steel either way
	return Corners[CornerIndex].bExposed || bannon::padKnockedLoose(Corners[CornerIndex].Deformation);
}

float UBannonTurnbuckleDeformationPhysics::GetDeformation(int32 CornerIndex) const
{
	return ValidCorner(CornerIndex) ? Corners[CornerIndex].Deformation : 0.0f;
}

float UBannonTurnbuckleDeformationPhysics::SmashInto(int32 CornerIndex, FVector BodyVelCmPerSec, float MassKg,
                                                     float& OutDeformation, bool& bOutPadKnockedLoose, bool& bOutBleedRisk)
{
	OutDeformation = 0.0f;
	bOutPadKnockedLoose = false;
	bOutBleedRisk = false;
	if (!ValidCorner(CornerIndex))
	{
		return 0.0f;
	}

	// UE is centimetres, the native laws are metres. One conversion, stated once.
	const float ImpactVelMs = BodyVelCmPerSec.Size() / 100.0f;
	const bool bExposed = IsPadExposed(CornerIndex);
	const float Damage = bannon::turnbuckleDamage(ImpactVelMs, MassKg, bExposed);

	const float Before = Corners[CornerIndex].Deformation;
	Corners[CornerIndex].Deformation = bannon::deformationAfterHit(Before, ImpactVelMs);
	OutDeformation = Corners[CornerIndex].Deformation;
	bOutPadKnockedLoose = !bannon::padKnockedLoose(Before) && bannon::padKnockedLoose(OutDeformation);
	bOutBleedRisk = bannon::turnbuckleBleedRisk(bExposed, ImpactVelMs);
	if (bOutPadKnockedLoose)
	{
		SetPadVisibility(CornerIndex, false);
	}
	return Damage;
}

void UBannonTurnbuckleDeformationPhysics::ResetCorner(int32 CornerIndex)
{
	if (!ValidCorner(CornerIndex))
	{
		return;
	}
	Corners[CornerIndex] = FBannonTurnbuckleState{};
	SetPadVisibility(CornerIndex, true);
}

void UBannonTurnbuckleDeformationPhysics::ResetAll()
{
	for (int32 i = 0; i < Corners.Num(); ++i)
	{
		ResetCorner(i);
	}
}
