// Copyright BANNON.
// Match director. Show rating / revenue / morale and injury consequences come straight from the
// native universe laws (bannon_universe.h scoreShow + matchConsequence) so GM/Universe mode uses the
// same booking math the web build validates.
//
// The GameMode is also the season's OWNER: on BeginPlay it spawns (or finds) the
// ABannonPromotionManager, builds the Atlas and generates the 48-date season, so
// the promotion systems have a program driving them instead of sitting as
// libraries with no caller. AdvanceSeasonWeek steps the calendar.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once

#include "CoreMinimal.h"
#include "GameFramework/GameModeBase.h"
#include "BannonGameMode.generated.h"

class ABannonPromotionManager;

USTRUCT(BlueprintType)
struct FBannonShowResult
{
	GENERATED_BODY()
	UPROPERTY(BlueprintReadOnly, Category="Bannon") float Rating = 0.f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon") float Revenue = 0.f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon") float MoraleDelta = 0.f;
};

UCLASS()
class BANNONCORE_API ABannonGameMode : public AGameModeBase
{
	GENERATED_BODY()

public:
	ABannonGameMode();

	// --- season owner (promotion manager) ---
	// The promotion manager class to spawn when the level has none placed.
	// Defaults to ABannonPromotionManager; a Blueprint subclass goes here.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Season")
	TSubclassOf<ABannonPromotionManager> PromotionManagerClass;

	// The live promotion manager (spawned in BeginPlay, or the one placed in
	// the level). Null until BeginPlay runs.
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Season")
	ABannonPromotionManager* PromotionManager = nullptr;

	// When true (default), BeginPlay starts the season: Atlas + 48-date
	// schedule for SeasonPromotionID. Turn off when the level drives the
	// manager itself (e.g. a test map with a hand-built card).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Season")
	bool bAutoStartSeason = true;

	// Which promotion's season to generate (default 1, the player's fed).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Season")
	int32 SeasonPromotionID = 1;

	// Fresh-start Atlas (the source's hardcoded opening likes/dislikes).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Season")
	bool bFreshStartAtlas = true;

	virtual void BeginPlay() override;

	// Step the season one week: date advance, rivalry cooldown, mission
	// expiry, territory-seize check for this week's show.
	UFUNCTION(BlueprintCallable, Category="Bannon|Season")
	void AdvanceSeasonWeek();

	// booking math for a completed match (native scoreShow).
	UFUNCTION(BlueprintCallable, Category="Bannon|GM")
	FBannonShowResult ScoreShow(bool bExtremeStips, float MaxImpactVel, bool bCriticalInjury, int32 FrictionSpikes) const;

	// career consequence of a broken-limb finish (native matchConsequence): injury months + title strip.
	UFUNCTION(BlueprintCallable, Category="Bannon|GM")
	void MatchConsequence(bool bConstraintBroken, float OverTorque01, int32& OutInjuryMonths, bool& bOutStripTitles, bool& bOutRevengeSeed) const;
};
