// Copyright BANNON.
#include "BannonFighterCharacter.h"

// NOTE (Lane B fix): the header declares a constructor and TriggerTaunt, but
// this file defined neither — the module could not link. Both are defined here
// now; the constructor builds the pose-authority component the header exposes,
// and TriggerTaunt routes through the taunt manager when one is assigned.
ABannonFighterCharacter::ABannonFighterCharacter()
{
	PoseAuthority = CreateDefaultSubobject<UBannonPoseAuthorityComponent>(TEXT("PoseAuthority"));
	HeadCutAlpha = 0.f;
	TorsoBruiseAlpha = 0.f;
}

void ABannonFighterCharacter::TriggerTaunt(FName TauntID)
{
	if (TauntManager)
	{
		TauntManager->ExecuteTaunt(this, TauntID);
	}
	else
	{
		UE_LOG(LogTemp, Log, TEXT("TriggerTaunt %s: no taunt manager assigned"), *TauntID.ToString());
	}
}

void ABannonFighterCharacter::RefreshDamageMaterials()
{
    UMeshComponent* MeshComp = GetMesh();
    if (MeshComp)
    {
        float ClampedHeadAlpha = FMath::Clamp(HeadCutAlpha, 0.0f, 1.0f);
        float ClampedTorsoAlpha = FMath::Clamp(TorsoBruiseAlpha, 0.0f, 1.0f);
        
        MeshComp->SetScalarParameterValueOnMaterials(FName("HeadCutAlpha"), ClampedHeadAlpha);
        MeshComp->SetScalarParameterValueOnMaterials(FName("TorsoBruiseAlpha"), ClampedTorsoAlpha);
    }
}
