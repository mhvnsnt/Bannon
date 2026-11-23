// Copyright BANNON.
#include "BannonEntranceAsset.h"

const FEntrancePhase* UBannonEntranceAsset::GetPhase(EBannonEntrancePhase Phase) const
{
	for (const FEntrancePhase& P : Phases)
	{
		if (P.Phase == Phase)
		{
			return &P;
		}
	}
	return nullptr;
}

bool UBannonEntranceAsset::FindPhase(EBannonEntrancePhase Phase, FEntrancePhase& OutPhase) const
{
	const FEntrancePhase* Found = GetPhase(Phase);
	if (!Found)
	{
		return false;
	}
	OutPhase = *Found;
	return true;
}

float UBannonEntranceAsset::GetTotalDuration() const
{
	float Total = 0.0f;
	for (const FEntrancePhase& P : Phases)
	{
		Total += P.Duration;
	}
	return Total;
}

TArray<FString> UBannonEntranceAsset::Validate() const
{
	TArray<FString> Issues;
	if (Phases.Num() == 0)
	{
		// Not an error on its own: the runner falls back to SequenceNodes.
		if (SequenceNodes.Num() == 0)
		{
			Issues.Add(TEXT("Entrance has no phases and no sequence nodes."));
		}
		return Issues;
	}
	if (Phases.Num() != 5)
	{
		Issues.Add(FString::Printf(TEXT("Entrance has %d phases; 2K's shape is 5 (Intro/Stage/Ramp/Ring-In/Ring)."),
			Phases.Num()));
	}
	static const EBannonEntrancePhase Expected[5] = {
		EBannonEntrancePhase::Intro, EBannonEntrancePhase::Stage,
		EBannonEntrancePhase::Ramp, EBannonEntrancePhase::RingIn,
		EBannonEntrancePhase::Ring
	};
	for (int32 i = 0; i < FMath::Min(Phases.Num(), 5); ++i)
	{
		if (Phases[i].Phase != Expected[i])
		{
			Issues.Add(FString::Printf(TEXT("Phase %d is out of order — expected beat %d."),
				i, static_cast<int32>(Expected[i])));
		}
		if (Phases[i].PyroCues.Num() > 2)
		{
			Issues.Add(FString::Printf(TEXT("Phase %d has %d pyro cues; 2K allows 2 per phase."),
				i, Phases[i].PyroCues.Num()));
		}
	}
	if (LightShowPatterns.Num() > 5)
	{
		Issues.Add(FString::Printf(TEXT("Entrance uses %d light-show patterns; 2K allows 5."),
			LightShowPatterns.Num()));
	}
	return Issues;
}
