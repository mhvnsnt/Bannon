// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonGameMode.h"
#include "BannonPlayerController.h"
#include "BannonPromotionManager.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_universe.h"
THIRD_PARTY_INCLUDES_END

ABannonGameMode::ABannonGameMode()
{
	// Phase 1: Enhanced Input controller (move/strike/grapple/dodge-reversal/run + carry release matrix).
	PlayerControllerClass = ABannonPlayerController::StaticClass();
	PromotionManagerClass = ABannonPromotionManager::StaticClass();
}

void ABannonGameMode::BeginPlay()
{
	Super::BeginPlay();
	if (!bAutoStartSeason) return;

	// Prefer a manager already placed in the level; spawn one only when the
	// level has none. Either way the GameMode owns the season from here on.
	if (!PromotionManager)
	{
		for (TActorIterator<ABannonPromotionManager> It(GetWorld()); It; ++It)
		{
			PromotionManager = *It;
			break;
		}
	}
	if (!PromotionManager && PromotionManagerClass)
	{
		FActorSpawnParameters SpawnParams;
		SpawnParams.SpawnCollisionHandlingOverride = ESpawnActorCollisionHandlingMethod::AlwaysSpawn;
		PromotionManager = GetWorld()->SpawnActor<ABannonPromotionManager>(PromotionManagerClass, SpawnParams);
	}
	if (!PromotionManager)
	{
		UE_LOG(LogTemp, Error, TEXT("ABannonGameMode: no promotion manager available — season not started"));
		return;
	}
	PromotionManager->PlayerPromotionID = SeasonPromotionID;
	PromotionManager->InitializeAtlas(bFreshStartAtlas);
	PromotionManager->GenerateSeasonSchedule(SeasonPromotionID);
	UE_LOG(LogTemp, Log, TEXT("ABannonGameMode: season started for promotion %d (Atlas + 48-date schedule)"), SeasonPromotionID);
}

void ABannonGameMode::AdvanceSeasonWeek()
{
	if (!PromotionManager)
	{
		UE_LOG(LogTemp, Warning, TEXT("AdvanceSeasonWeek: no promotion manager — call BeginPlay first"));
		return;
	}
	PromotionManager->AdvanceWeek();
}

FBannonShowResult ABannonGameMode::ScoreShow(bool bExtremeStips, float MaxImpactVel, bool bCriticalInjury, int32 FrictionSpikes) const
{
	bannon::ShowResult r = bannon::scoreShow(bExtremeStips, MaxImpactVel, bCriticalInjury, FrictionSpikes);
	FBannonShowResult Out;
	Out.Rating = r.rating; Out.Revenue = r.revenue; Out.MoraleDelta = r.moraleDelta;
	return Out;
}

void ABannonGameMode::MatchConsequence(bool bConstraintBroken, float OverTorque01, int32& OutInjuryMonths, bool& bOutStripTitles, bool& bOutRevengeSeed) const
{
	bannon::Consequence c = bannon::matchConsequence(bConstraintBroken, OverTorque01);
	OutInjuryMonths = c.injuryMonths; bOutStripTitles = c.stripTitles; bOutRevengeSeed = c.revengeSeed;
}
