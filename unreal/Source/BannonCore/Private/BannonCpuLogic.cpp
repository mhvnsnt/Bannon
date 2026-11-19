// Copyright BANNON.
#include "BannonCpuLogic.h"
#include "bannon_cpu_logic.h"

namespace
{
	bannon::CpuPersonality ToNative(const FBannonCpuPersonality& P)
	{
		bannon::CpuPersonality N;
		N.ukemi = P.Ukemi;
		N.showmanship = P.Showmanship;
		N.discretion = P.Discretion;
		N.flexibility = P.Flexibility;
		N.cooperation = P.Cooperation;
		N.outsideReturn = P.OutsideReturn;
		N.touchwork = P.Touchwork;
		N.weapons = P.Weapons;
		N.secondInterference = P.SecondInterference;
		return N;
	}
}

const FBannonCpuLogicRow* UBannonCpuLogic::FindRow(EBannonCpuSituation Situation, EBannonCpuDamageTier Tier) const
{
	for (const FBannonCpuLogicRow& Row : Rows)
	{
		if (Row.Situation == Situation && Row.DamageTier == Tier)
		{
			return &Row;
		}
	}
	return nullptr;
}

FName UBannonCpuLogic::DecideMove(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID) const
{
	// 1. Priority chain: a sequenced follow-up beats the table.
	if (!LastMoveID.IsNone())
	{
		for (const FBannonCpuPriorityLink& Link : PriorityLinks)
		{
			if (Link.TriggerMoveID == LastMoveID)
			{
				if (FMath::FRand() * 100.f < (float)Link.ChancePct)
				{
					return Link.FollowMoveID;
				}
				break; // trigger matched but the roll failed: fall through to the table
			}
		}
	}
	// 2. Weighted pick from the matching row (same algorithm as native
	// pickFromRow, over FName move ids instead of ints).
	const EBannonCpuDamageTier Tier = GetDamageTier(OpponentHpFrac, bOpponentTookCritical);
	const FBannonCpuLogicRow* Row = FindRow(Situation, Tier);
	if (!Row) return NAME_None;
	int32 Total = 0;
	for (const FBannonCpuLogicSlot& Slot : Row->Slots)
	{
		if (Slot.Weight > 0) Total += Slot.Weight;
	}
	if (Total <= 0) return NAME_None;
	const float Roll = FMath::FRand();
	float Acc = 0.f;
	for (const FBannonCpuLogicSlot& Slot : Row->Slots)
	{
		if (Slot.Weight <= 0) continue;
		Acc += (float)Slot.Weight / (float)Total;
		if (Roll < Acc) return Slot.MoveID;
	}
	for (int32 i = Row->Slots.Num() - 1; i >= 0; i--)
	{
		if (Row->Slots[i].Weight > 0) return Row->Slots[i].MoveID;
	}
	return NAME_None;
}

EBannonCpuDamageTier UBannonCpuLogic::GetDamageTier(float OpponentHpFrac, bool bOpponentTookCritical) const
{
	return static_cast<EBannonCpuDamageTier>(bannon::damageTierFromHpFrac(OpponentHpFrac, bOpponentTookCritical));
}

bool UBannonCpuLogic::MoveSizeFitsTier(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const
{
	return bannon::moveSizeFitsTier(static_cast<bannon::CpuMoveSize>(Size), static_cast<bannon::CpuDamageTier>(Tier));
}

float UBannonCpuLogic::CounterRiskForSize(EBannonCpuMoveSize Size, EBannonCpuDamageTier Tier) const
{
	return bannon::counterRiskForSize(static_cast<bannon::CpuMoveSize>(Size), static_cast<bannon::CpuDamageTier>(Tier));
}

float UBannonCpuLogic::FinisherDamageScale(int32 TimesUsedThisMatch) const
{
	return bannon::finisherDamageScale(TimesUsedThisMatch);
}

bool UBannonCpuLogic::UkemiDeclineReversal() const
{
	return bannon::ukemiDeclineReversal(ToNative(Personality), FMath::FRand());
}

bool UBannonCpuLogic::DiveAllowedNow(EBannonCpuDamageTier Tier) const
{
	return bannon::diveAllowedNow(ToNative(Personality), static_cast<bannon::CpuDamageTier>(Tier), FMath::FRand());
}

bool UBannonCpuLogic::TakeBreather() const
{
	return bannon::takeBreather(ToNative(Personality), FMath::FRand());
}

int32 UBannonCpuLogic::OutsideReturnCount() const
{
	return bannon::outsideReturnCount(ToNative(Personality), FMath::FRand());
}

bool UBannonCpuLogic::ShouldTagOut() const
{
	return bannon::shouldTagOut(ToNative(Personality), FMath::FRand());
}

bool UBannonCpuLogic::GrabWeapon() const
{
	return bannon::grabWeapon(ToNative(Personality), FMath::FRand());
}

bool UBannonCpuLogic::InterfereAsSecond() const
{
	return bannon::interfereAsSecond(ToNative(Personality), FMath::FRand());
}
