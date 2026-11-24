// Copyright BANNON.
#include "BannonGhoulFeed.h"
#include "BannonGhoulMeter.h"
#include "BannonFighter.h"

UBannonGhoulFeed::UBannonGhoulFeed()
{
	PrimaryComponentTick.bCanEverTick = true;   // the stage cycle + the meter tick
}

void UBannonGhoulFeed::BeginPlay()
{
	Super::BeginPlay();
	// The meter is on the same fighter (created in the fighter's constructor).
	if (GetOwner())
	{
		GhoulMeter = GetOwner()->FindComponentByClass<UBannonGhoulMeter>();
	}
}

void UBannonGhoulFeed::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	if (!bFeeding || !FeedVictim)
	{
		return;
	}
	// The meter ticks up while the feed runs (the feed is the meter's slow fill).
	if (GhoulMeter)
	{
		GhoulMeter->AddMeter(GhoulMeter->FeedGainPerSec * DeltaTime, EBannonGhoulGainReason::FeedTick);
	}
	// The hold cycle: lockup -> rear hold -> headlock, then back to lockup.
	StageTimeSec += DeltaTime;
	if (StageTimeSec >= StageDurationSec)
	{
		StageTimeSec = 0.0f;
		switch (CurrentStage)
		{
		case EBannonGhoulFeedStage::Lockup:   CurrentStage = EBannonGhoulFeedStage::RearHold; break;
		case EBannonGhoulFeedStage::RearHold: CurrentStage = EBannonGhoulFeedStage::Headlock; break;
		case EBannonGhoulFeedStage::Headlock: CurrentStage = EBannonGhoulFeedStage::Lockup;   break;
		}
		OnFeedStageChanged.Broadcast(CurrentStage, FindContextSpot());
	}
}

bool UBannonGhoulFeed::StartFeed(ABannonFighter* Victim)
{
	if (!Victim)
	{
		return false;
	}
	FeedVictim = Victim;
	bFeeding = true;
	CurrentStage = EBannonGhoulFeedStage::Lockup;
	StageTimeSec = 0.0f;
	OnFeedStageChanged.Broadcast(CurrentStage, FindContextSpot());
	return true;
}

void UBannonGhoulFeed::StopFeed()
{
	bFeeding = false;
	FeedVictim = nullptr;
	StageTimeSec = 0.0f;
}

FName UBannonGhoulFeed::FindContextSpot() const
{
	if (!GetOwner())
	{
		return NAME_None;
	}
	const FVector Here = GetOwner()->GetActorLocation();
	FName Best = NAME_None;
	float BestDistSq = ContextSpotRangeCm * ContextSpotRangeCm;
	for (const FBannonGhoulFeatureAnchor& Anchor : FeatureAnchors)
	{
		const float DistSq = FVector::DistSquared(Here, Anchor.Location);
		if (DistSq <= BestDistSq)
		{
			BestDistSq = DistSq;
			Best = Anchor.FeatureId;
		}
	}
	return Best;
}

void UBannonGhoulFeed::ResetForMatch()
{
	StopFeed();
	CurrentStage = EBannonGhoulFeedStage::Lockup;
}
