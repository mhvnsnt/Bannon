// Copyright BANNON.
#include "BannonCrowdCoupling.h"
#include "BannonCrowd.h"
#include "BannonFighter.h"
#include "Engine/World.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_crowd.h"
THIRD_PARTY_INCLUDES_END

UBannonCrowdCoupling::UBannonCrowdCoupling()
{
	PrimaryComponentTick.bCanEverTick = true;
}

void UBannonCrowdCoupling::BeginPlay()
{
	Super::BeginPlay();
	if (!Crowd)
	{
		// the crowd component lives on the arena/match actor — find it once
		for (TActorIterator<AActor> It(GetWorld()); It; ++It)
		{
			Crowd = It->FindComponentByClass<UBannonCrowd>();
			if (Crowd)
			{
				break;
			}
		}
	}
}

void UBannonCrowdCoupling::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	if (!Crowd)
	{
		return;
	}

	const bannon::CrowdMods Mods = bannon::crowdPerformanceMods(Crowd->Excitement, Crowd->Investment);
	StaminaRegenMult = Mods.staminaRegenMult;
	OutgoingDamageMult = Mods.damageMult;
	KickoutBonus = Mods.kickoutBonus;
	CrowdFavor = Mods.crowdFavor;

	// the one fully-wired consumer: the fighter's stamina regen rides the crowd
	if (ABannonFighter* Fighter = Cast<ABannonFighter>(GetOwner()))
	{
		Fighter->StaminaRegenMultiplier = StaminaRegenMult;
	}
}
