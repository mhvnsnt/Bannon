// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonCpuLogic.h"
#include "bannon_cpu_logic.h"
#include "bannon_cpu_logic_tables.h"

namespace
{
	bannon::CpuPersonality ToNative(const FBannonCpuPersonality& P)
	{
		bannon::CpuPersonality N;
		N.ukemiLow = P.UkemiLow;
		N.ukemiMed = P.UkemiMed;
		N.ukemiHigh = P.UkemiHigh;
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

	FBannonCpuPersonality FromNative(const bannon::CpuPersonality& N)
	{
		FBannonCpuPersonality P;
		P.UkemiLow = N.ukemiLow;
		P.UkemiMed = N.ukemiMed;
		P.UkemiHigh = N.ukemiHigh;
		P.Showmanship = N.showmanship;
		P.Discretion = N.discretion;
		P.Flexibility = N.flexibility;
		P.Cooperation = N.cooperation;
		P.OutsideReturn = N.outsideReturn;
		P.Touchwork = N.touchwork;
		P.Weapons = N.weapons;
		P.SecondInterference = N.secondInterference;
		return P;
	}
}

void UBannonCpuLogic::LoadArchetypeDefaults(EBannonCpuArchetype Archetype)
{
	const bannon::CpuArchetypeProfile Profile = bannon::cpuArchetypeProfile(static_cast<int>(Archetype));
	Personality = FromNative(Profile.personality);

	Rows.Reset();
	Rows.Reserve(bannon::CPU_ARCHETYPE_ROWS);
	for (int i = 0; i < bannon::CPU_ARCHETYPE_ROWS; i++)
	{
		const bannon::CpuTableRow& NativeRow = Profile.rows[i];
		FBannonCpuLogicRow Row;
		Row.Situation = static_cast<EBannonCpuSituation>(NativeRow.situation);
		Row.DamageTier = static_cast<EBannonCpuDamageTier>(NativeRow.tier);
		// Resolve each option to its decision name and MERGE weights for
		// options that map to the same decision (e.g. Grapple Atk_L/L_U/L_LR/
		// L_D all resolve to grapple_front_light — the row keeps one slot
		// with the summed weight).
		for (int j = 0; j < NativeRow.row.count; j++)
		{
			const int Weight = NativeRow.row.weight[j];
			if (Weight <= 0) continue;
			const int Decision = bannon::cpuResolveOption(NativeRow.situation, NativeRow.row.moveId[j] - 1);
			if (Decision == bannon::CPU_DEC_NONE) continue;
			const FName DecisionName(ANSI_TO_TCHAR(bannon::cpuDecisionName(Decision)));
			FBannonCpuLogicSlot* Existing = Row.Slots.FindByPredicate(
				[&DecisionName](const FBannonCpuLogicSlot& S) { return S.MoveID == DecisionName; });
			if (Existing)
			{
				Existing->Weight += Weight;
			}
			else
			{
				FBannonCpuLogicSlot Slot;
				Slot.MoveID = DecisionName;
				Slot.Weight = Weight;
				Row.Slots.Add(Slot);
			}
		}
		Rows.Add(Row);
	}

	PriorityLinks.Reset();
	PriorityLinks.Reserve(Profile.linkCount);
	for (int i = 0; i < Profile.linkCount; i++)
	{
		FBannonCpuPriorityLink Link;
		Link.TriggerMoveID = FName(ANSI_TO_TCHAR(bannon::cpuDecisionName(Profile.links[i].triggerMoveId)));
		Link.FollowMoveID = FName(ANSI_TO_TCHAR(bannon::cpuDecisionName(Profile.links[i].followMoveId)));
		Link.ChancePct = Profile.links[i].chancePct;
		Link.ChancePctHigh = Profile.links[i].chancePctHigh;
		PriorityLinks.Add(Link);
	}
}

const FBannonCpuLogicRow* UBannonCpuLogic::FindRow(EBannonCpuSituation Situation, EBannonCpuDamageTier Tier) const
{
	// Standing shares Far's table; the row tier comes from the native fallback
	// (2-row situations share rows across tiers, untiered rows key Sml).
	int NativeSituation = static_cast<int>(Situation);
	if (NativeSituation == bannon::CPU_STANDING) NativeSituation = bannon::CPU_FAR;
	const bannon::CpuDamageTier RowTier = bannon::cpuTableRowTier(
		NativeSituation, static_cast<bannon::CpuDamageTier>(Tier));
	const EBannonCpuSituation LookupSituation = static_cast<EBannonCpuSituation>(NativeSituation);
	const EBannonCpuDamageTier LookupTier = static_cast<EBannonCpuDamageTier>(RowTier);
	for (const FBannonCpuLogicRow& Row : Rows)
	{
		if (Row.Situation == LookupSituation && Row.DamageTier == LookupTier)
		{
			return &Row;
		}
	}
	return nullptr;
}

FName UBannonCpuLogic::DecideMove(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID, bool bLastMoveHit) const
{
	const EBannonCpuDamageTier Tier = GetDamageTier(Situation, OpponentHpFrac, bOpponentTookCritical);
	const bool bHighTier = (Tier == EBannonCpuDamageTier::Lrg || Tier == EBannonCpuDamageTier::Critical || Tier == EBannonCpuDamageTier::Fatal);

	// 1. Priority chain: scan ALL links in order; a link fires only when its
	// trigger was the last move AND the last move HIT, then its per-tier chance
	// roll passes. A failed roll continues to the next link (Fire Pro's
	// CheckPriAct semantics) — it does not stop the scan.
	if (!LastMoveID.IsNone() && bLastMoveHit)
	{
		for (const FBannonCpuPriorityLink& Link : PriorityLinks)
		{
			if (Link.TriggerMoveID != LastMoveID) continue;
			const int32 Chance = bHighTier ? Link.ChancePctHigh : Link.ChancePct;
			if (FMath::RandRange(0, 99) < Chance)
			{
				return Link.FollowMoveID;
			}
		}
	}
	// 2. Weighted pick from the matching row: Fire Pro's LotOption lottery —
	// roll an int 0-99, walk the cumulative weights, first slot whose running
	// total exceeds the roll wins; a roll at or past the total takes the LAST
	// weighted slot (so an all-zero row still returns its last slot).
	const FBannonCpuLogicRow* Row = FindRow(Situation, Tier);
	if (!Row) return NAME_None;
	int32 Total = 0;
	for (const FBannonCpuLogicSlot& Slot : Row->Slots)
	{
		if (Slot.Weight > 0) Total += Slot.Weight;
	}
	if (Total <= 0) return NAME_None;
	const int32 Roll = FMath::RandRange(0, 99);
	int32 Acc = 0;
	FName LastWeighted = NAME_None;
	for (const FBannonCpuLogicSlot& Slot : Row->Slots)
	{
		if (Slot.Weight <= 0) continue;
		LastWeighted = Slot.MoveID;
		Acc += Slot.Weight;
		if (Roll < Acc) return Slot.MoveID;
	}
	return LastWeighted;
}

EBannonCpuDamageTier UBannonCpuLogic::GetDamageTier(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical) const
{
	return static_cast<EBannonCpuDamageTier>(bannon::damageTierForSituation(
		static_cast<int>(Situation), OpponentHpFrac, bOpponentTookCritical));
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

bool UBannonCpuLogic::UkemiTakeFall(EBannonCpuDamageTier Tier) const
{
	return bannon::ukemiTakeFall(ToNative(Personality), static_cast<bannon::CpuDamageTier>(Tier), FMath::FRand());
}

bool UBannonCpuLogic::RuleBreakAttempt(float OpponentHpFrac) const
{
	return bannon::ruleBreakAttempt(ToNative(Personality), OpponentHpFrac, FMath::FRand());
}

bool UBannonCpuLogic::SeeksBreath(int32 BreathPoints) const
{
	return bannon::seeksBreath(ToNative(Personality), BreathPoints);
}

int32 UBannonCpuLogic::OutsideReturnCount() const
{
	return bannon::outsideReturnCount(ToNative(Personality));
}

float UBannonCpuLogic::TagOutTimeSeconds() const
{
	return bannon::tagOutTimeSeconds(ToNative(Personality).touchwork, FMath::FRand());
}

bool UBannonCpuLogic::ShouldTagOutByHpSp(float OwnHpSp, float PartnerHpSp) const
{
	return bannon::shouldTagOutByHpSp(ToNative(Personality).touchwork, OwnHpSp, PartnerHpSp);
}

bool UBannonCpuLogic::GrabWeapon(int32 DownFrames) const
{
	return bannon::grabWeapon(ToNative(Personality), FMath::FRand(), DownFrames);
}

bool UBannonCpuLogic::InterfereAsSecond(bool bIsHeel) const
{
	return bannon::interfereAsSecond(ToNative(Personality), bIsHeel, FMath::FRand());
}

bool UBannonCpuLogic::ShouldCutOffTag() const
{
	return bannon::shouldCutOffTag(ToNative(Personality), FMath::FRand());
}

bool UBannonCpuLogic::ShouldDoubleTeam() const
{
	return bannon::shouldDoubleTeam(ToNative(Personality), FMath::FRand(), FMath::FRand());
}

int32 UBannonCpuLogic::FlexibilityLevel() const
{
	return bannon::flexibilityLevel(ToNative(Personality));
}

bool UBannonCpuLogic::AdaptToShootStyle(bool bShootStyleOpponent) const
{
	return bannon::adaptToShootStyle(ToNative(Personality), FMath::FRand(), bShootStyleOpponent);
}
