// Copyright BANNON.
#include "BannonFlowScorer.h"
#include "Engine/World.h"

UBannonFlowScorer::UBannonFlowScorer()
{
	PrimaryComponentTick.bCanEverTick = true;   // chain decay
}

void UBannonFlowScorer::BeginPlay()
{
	Super::BeginPlay();
	MatchStartTime = GetWorld() ? GetWorld()->GetTimeSeconds() : 0.0f;
}

float UBannonFlowScorer::MatchTime() const
{
	if (!GetWorld())
	{
		return 0.0f;
	}
	return FMath::Max(0.0f, GetWorld()->GetTimeSeconds() - MatchStartTime);
}

void UBannonFlowScorer::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	// a chain left hanging past its window breaks on its own
	const int32 LostChain = Native.chain;
	if (Native.decay(MatchTime()))
	{
		OnChainBroken.Broadcast(LostChain);
	}
}

bannon::FlowKind UBannonFlowScorer::ToNativeKind(EBannonFlowKind Kind)
{
	switch (Kind)
	{
		case EBannonFlowKind::Strike:   return bannon::FLOW_STRIKE;
		case EBannonFlowKind::Grapple:  return bannon::FLOW_GRAPPLE;
		case EBannonFlowKind::Taunt:    return bannon::FLOW_TAUNT;
		case EBannonFlowKind::Weapon:   return bannon::FLOW_WEAPON;
		case EBannonFlowKind::Dive:     return bannon::FLOW_DIVE;
		case EBannonFlowKind::Reversal: return bannon::FLOW_REVERSAL;
		default:                        return bannon::FLOW_STRIKE;
	}
}

void UBannonFlowScorer::ReportInput(EBannonFlowKind Kind, float ImpactMult)
{
	const int32 LostChain = Native.chain;
	bannon::FlowResult R = Native.registerInput(ToNativeKind(Kind), MatchTime(), ImpactMult);
	if (R.broke)
	{
		OnChainBroken.Broadcast(LostChain);
	}
	if (R.linked)
	{
		OnChainLinked.Broadcast(R.chain, R.multiplier, R.scoreGained);
		if (R.heatBonus > 0.0f)
		{
			OnTauntLinked.Broadcast(R.heatBonus);
		}
	}
}

float UBannonFlowScorer::GetScore() const
{
	return Native.score;
}

int32 UBannonFlowScorer::GetChainLength() const
{
	return Native.active ? Native.chain : 0;
}

float UBannonFlowScorer::GetMultiplier() const
{
	return Native.active ? Native.multiplier : 1.0f;
}

void UBannonFlowScorer::ResetForMatch()
{
	Native = bannon::FlowChain{};
	MatchStartTime = GetWorld() ? GetWorld()->GetTimeSeconds() : 0.0f;
}
