// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonWeMatchRules.h"
#include "bannon_we_match.h"
#include "bannon_we_promo.h"

namespace
{
	bannon::WeMatchRules ToNativeRules(const FBannonWeMatchRules& R)
	{
		bannon::WeMatchRules N;
		N.format = static_cast<int>(R.Format);
		N.fallType = static_cast<int>(R.FallType);
		// Stoppage: native Furniture is -1, the UE enum puts it last (4).
		N.stoppage = R.Stoppage == EBannonWeStoppage::Furniture ? -1 : static_cast<int>(R.Stoppage);
		// Outside: native ThrownOut is 3, Escape is 4; the UE enum is 0,1,2,3.
		N.outside = R.Outside == EBannonWeOutside::ThrownOut ? 3 : (R.Outside == EBannonWeOutside::Escape ? 4 : static_cast<int>(R.Outside));
		N.dqMode = static_cast<int>(R.DqMode);
		N.moveRestriction = static_cast<int>(R.MoveRestriction);
		// TeamMode: native MysteryGauntlet is -2, Gauntlet -1, Singles 0, Tag 2.
		switch (R.TeamMode)
		{
			case EBannonWeTeamMode::MysteryGauntlet: N.teamMode = -2; break;
			case EBannonWeTeamMode::Gauntlet: N.teamMode = -1; break;
			case EBannonWeTeamMode::Tag: N.teamMode = 2; break;
			default: N.teamMode = 0; break;
		}
		N.timeLimitMin = R.TimeLimitMin;
		N.titleIndex = R.TitleIndex;
		N.hasReferee = R.bHasReferee;
		N.hasStipulation = R.bHasStipulation;
		return N;
	}

	int32 ToNativeFinish(EBannonWeFinish F)
	{
		// Native Forfeit is -1; the UE enum starts at 0.
		return static_cast<int32>(F) - 1;
	}

	EBannonWeFinish FromNativeFinish(int32 F)
	{
		return static_cast<EBannonWeFinish>(F + 1);
	}

	bannon::WeRand SeededRand()
	{
		return bannon::WeRand((uint32)FMath::Rand());
	}

	FBannonWeInvasionOutcome ToUeOutcome(const bannon::WeInvasionOutcome& O)
	{
		FBannonWeInvasionOutcome U;
		U.bShowCancelled = O.showCancelled;
		U.FedRatingDelta = O.fedRatingDelta;
		U.BookerPopDelta = O.bookerPopDelta;
		U.BookerAttitudeDelta = O.bookerAttitudeDelta;
		U.bRivalryDeclared = O.rivalryDeclared;
		U.bWarMatchScheduled = O.warMatchScheduled;
		return U;
	}
}

void UBannonWeMatchRules::DescribeRules(FString& OutAim, FString& OutConditions) const
{
	const bannon::WeMatchRules N = ToNativeRules(Rules);
	char Aim[128]; char Cond[512];
	bannon::weMatchRulesDescribe(N, Aim, sizeof(Aim), Cond, sizeof(Cond));
	OutAim = FString(UTF8_TO_TCHAR(Aim));
	OutConditions = FString(UTF8_TO_TCHAR(Cond));
}

bool UBannonWeMatchRules::PinAllowed() const { return bannon::wePinAllowed(ToNativeRules(Rules)); }
bool UBannonWeMatchRules::SubAllowed() const { return bannon::weSubAllowed(ToNativeRules(Rules)); }
bool UBannonWeMatchRules::DqPossible() const { return bannon::weDqPossible(ToNativeRules(Rules)); }

FString UBannonWeMatchRules::FinishName(EBannonWeFinish Finish) const
{
	return FString(UTF8_TO_TCHAR(bannon::weFinishName(ToNativeFinish(Finish))));
}

bool UBannonWeMatchRules::FinishAllowed(EBannonWeFinish Finish) const
{
	return bannon::weFinishAllowed(ToNativeRules(Rules), ToNativeFinish(Finish));
}

FString UBannonWeMatchRules::ResultText(const FString& Winner, const FString& Loser, EBannonWeFinish Finish,
	int32 WinnerFalls, int32 LoserFalls, bool bIsSparring) const
{
	char Out[512];
	bannon::weResultText(TCHAR_TO_UTF8(*Winner), TCHAR_TO_UTF8(*Loser), ToNativeFinish(Finish),
		ToNativeRules(Rules), WinnerFalls, LoserFalls, bIsSparring, Out, sizeof(Out));
	return FString(UTF8_TO_TCHAR(Out));
}

FBannonWeSimResult UBannonWeMatchRules::SimulateMatch(const TArray<FBannonWeSimActor>& Actors, int32 ChampionIndex, int32 BaseMinutes) const
{
	FBannonWeSimResult Result;
	const int32 Count = Actors.Num();
	if (Count < 2) return Result;
	const bannon::WeMatchRules N = ToNativeRules(Rules);
	bannon::WeRand Rng = SeededRand();

	// Per-actor scores over the sim filter (wrestler, not eliminated, has
	// momentum); the favourite is the highest score.
	TArray<bannon::WeSimActor> Native;
	Native.SetNum(Count);
	float ScoreSum = 0.f;
	int32 ScoreCount = 0;
	int32 Favourite = 0;
	float BestScore = -1e30f;
	for (int32 i = 0; i < Count; i++)
	{
		Native[i].isWrestler = Actors[i].bIsWrestler;
		Native[i].eliminated = Actors[i].bEliminated;
		Native[i].hasMomentum = Actors[i].bHasMomentum;
		Native[i].team = Actors[i].Team;
		if (Actors[i].bIsWrestler && !Actors[i].bEliminated && Actors[i].bHasMomentum)
		{
			const float S = bannon::weSimActorScore(Actors[i].Popularity, Actors[i].Health);
			ScoreSum += S;
			ScoreCount++;
			if (S > BestScore) { BestScore = S; Favourite = i; }
		}
	}
	const float AvgScore = ScoreCount > 0 ? ScoreSum / ScoreCount : 0.f;
	Result.Score = bannon::weSimScore(AvgScore, N.hasReferee, N.hasStipulation, N.titleIndex > 0,
		Rng.range(1, 4), Rng.rangeF(0.f, 1.f));

	int32 Minutes = 0, Seconds = 0;
	bannon::weSimLength(BaseMinutes, N, Rng.range(0, 10), Rng.range(0, 59), Minutes, Seconds);
	Result.Minutes = Minutes;
	Result.Seconds = Seconds;

	const int32 Winner = bannon::weSimPickWinner(Native.GetData(), Count, Favourite, ChampionIndex, N.teamMode, Rng);
	if (Winner < 0) return Result;
	const int32 Loser = bannon::weSimPickLoser(Native.GetData(), Count, Winner, Rng);
	if (Loser < 0) return Result;
	int32 WinnerFalls = 0, LoserFalls = 0;
	bannon::weSimFalls(N.format, WinnerFalls, LoserFalls, Rng);
	const int32 Finish = bannon::weSimFinish(N, Rng, Rng.range(0, 9));
	if (Finish == bannon::WE_FINISH_NO_CONTEST)
	{
		Result.Finish = EBannonWeFinish::NoContest;
		Result.WinnerFalls = WinnerFalls;
		Result.LoserFalls = LoserFalls;
		return Result;
	}
	Result.WinnerIndex = Winner;
	Result.LoserIndex = Loser;
	Result.Finish = FromNativeFinish(Finish);
	Result.WinnerFalls = WinnerFalls;
	Result.LoserFalls = LoserFalls;
	return Result;
}

int32 UBannonWeMatchRules::PinTick(FBannonWePinState& PinState, int32 DtTicks, bool bCanReachRopes, bool bVictimDown) const
{
	bannon::WePinState N;
	N.count = PinState.Count;
	N.timer = PinState.Timer;
	N.ropeTimer = PinState.RopeTimer;
	N.ropeBreakUsed = PinState.bRopeBreakUsed;
	const int32 Event = bannon::wePinTick(N, ToNativeRules(Rules), DtTicks, bCanReachRopes, bVictimDown);
	PinState.Count = N.count;
	PinState.Timer = N.timer;
	PinState.RopeTimer = N.ropeTimer;
	PinState.bRopeBreakUsed = N.ropeBreakUsed;
	return Event;
}

int32 UBannonWeMatchRules::PinSide(float DistHead, float DistEast, float DistWest, float Scale, bool bFacingVictim) const
{
	return bannon::wePinSide(DistHead, DistEast, DistWest, Scale, bFacingVictim);
}

bool UBannonWeMatchRules::CountTick(FBannonWeCountState& CountState, int32 ThresholdTicks, int32 DtTicks) const
{
	bannon::WeCountState N;
	N.count = CountState.Count;
	N.timer = CountState.Timer;
	const bool bOver = bannon::weCountTick(N, ThresholdTicks, DtTicks);
	CountState.Count = N.count;
	CountState.Timer = N.timer;
	return bOver;
}

int32 UBannonWeMatchRules::CountOutThreshold() const
{
	return bannon::weCountOutThreshold(ToNativeRules(Rules));
}

bool UBannonWeMatchRules::RefWitnessesFoul(bool bRefPresent, bool bRefInRing, float RefDistance, bool bRefFacing, bool bRefLineOfSight) const
{
	return bannon::weRefWitnessesFoul(bRefPresent, bRefInRing, RefDistance, bRefFacing, bRefLineOfSight);
}

float UBannonWeMatchRules::MovePain(float BasePain, float Jitter, int32 MoveId, int32 SetupId, float AttackerStrength, float BonusMult, bool bCleanHit, bool bFinisherMeter) const
{
	return bannon::weMovePain(BasePain, Jitter, MoveId, SetupId, AttackerStrength, BonusMult, bCleanHit, bFinisherMeter);
}

float UBannonWeMatchRules::PainPoints(float Pain, float AttackerStrength, bool bVictimBleeding, bool bHardSurface) const
{
	return bannon::wePainPoints(Pain, AttackerStrength, bVictimBleeding, bHardSurface);
}

float UBannonWeMatchRules::DownTime(float Pain, float RemainingTolerance, float RollF) const
{
	return bannon::weDownTime(Pain, RemainingTolerance, RollF);
}

float UBannonWeMatchRules::KoChance(float HealthPct, float Stamina) const
{
	return bannon::weKoChance(HealthPct, Stamina);
}

bool UBannonWeMatchRules::FinisherMeterFull(float Spirit) const
{
	return bannon::weFinisherMeterFull(Spirit);
}

float UBannonWeMatchRules::HoldStrength(float AttackerStat, float VictimSkill, float SizeFactor,
	bool bAttackerBleeding, bool bAttackerOnFire, bool bVictimOnFire, bool bVictimCuffed, bool bSameMoveAsLast) const
{
	bannon::WeBreakMods Mods;
	Mods.attackerBleeding = bAttackerBleeding;
	Mods.attackerOnFire = bAttackerOnFire;
	Mods.victimOnFire = bVictimOnFire;
	Mods.victimCuffed = bVictimCuffed;
	Mods.sameMoveAsLast = bSameMoveAsLast;
	return bannon::weHoldStrength(AttackerStat, VictimSkill, SizeFactor, Mods);
}

float UBannonWeMatchRules::BreakChance(float HoldStrengthValue, float Threshold) const
{
	return bannon::weBreakChance(HoldStrengthValue, Threshold);
}

bool UBannonWeMatchRules::PinAttemptGates(bool bCleanHit, bool bAttackerLegal, bool bVictimLegal, bool bSameTeam) const
{
	return bannon::wePinAttemptGates(bCleanHit, ToNativeRules(Rules), bAttackerLegal, bVictimLegal, bSameTeam);
}

bool UBannonWeMatchRules::CpuGoesForPin(int32 K, float VictimTolerance) const
{
	bannon::WeRand Rng = SeededRand();
	return bannon::weCpuGoesForPinAuto(K, VictimTolerance, Rng);
}

int32 UBannonWeMatchRules::SelectStrike(int32 Level, bool bLeftSide, float Distance, float Scale, int32 FightStyle,
	float Agility, int32 SigPunch, int32 SigKick, bool bBothArmsInjured, bool bFootHeightOk, bool& bOutSignature) const
{
	bannon::WeRand Rng = SeededRand();
	const bannon::WeStrikePick Pick = bannon::weSelectStrike(Level, bLeftSide, Distance, Scale, FightStyle,
		Agility, SigPunch, SigKick, bBothArmsInjured, bFootHeightOk, Rng);
	bOutSignature = Pick.signature;
	return Pick.moveId;
}

int32 UBannonWeMatchRules::FightStyleFromMoveset(int32 SignatureKick) const
{
	return bannon::weFightStyleFromMoveset(SignatureKick);
}

float UBannonWeMatchRules::MoveRange(int32 MoveId) const
{
	return bannon::weMoveRange(MoveId);
}

FString UBannonWeMatchRules::StanceName(int32 Stance) const
{
	return FString(UTF8_TO_TCHAR(bannon::weStanceName(Stance)));
}

float UBannonWeMatchRules::HealthAfterMatch(float Health, float Stamina, bool bEliminated, float MaxHealth) const
{
	return bannon::weHealthAfterMatch(Health, Stamina, bEliminated, MaxHealth);
}

float UBannonWeMatchRules::SpiritAfterMatch(float Momentum) const
{
	return bannon::weSpiritAfterMatch(Momentum);
}

float UBannonWeMatchRules::PopularityGainWinner(float WinnerPop, float LoserPop, const FBannonWePopGainFlags& Flags) const
{
	bannon::WePopGainFlags N;
	N.beatenUp = Flags.bBeatenUp;
	N.titleWin = Flags.bTitleWin;
	N.upsetWin = Flags.bUpsetWin;
	N.titleShotWin = Flags.bTitleShotWin;
	N.bigShow = Flags.bBigShow;
	N.interPromoWin = Flags.bInterPromoWin;
	N.multiManScale = Flags.MultiManScale;
	return bannon::wePopularityGainWinner(WinnerPop, LoserPop, N);
}

float UBannonWeMatchRules::PopularityLossLoser(float LoserPop, float WinnerPop, const FBannonWePopGainFlags& Flags) const
{
	bannon::WePopGainFlags N;
	N.beatenUp = Flags.bBeatenUp;
	N.titleWin = Flags.bTitleWin;
	N.upsetWin = Flags.bUpsetWin;
	N.titleShotWin = Flags.bTitleShotWin;
	N.bigShow = Flags.bBigShow;
	N.interPromoWin = Flags.bInterPromoWin;
	N.multiManScale = Flags.MultiManScale;
	return bannon::wePopularityLossLoser(LoserPop, WinnerPop, N);
}

float UBannonWeMatchRules::InjuryChance(float Stamina) const
{
	return bannon::weInjuryChance(Stamina);
}

int32 UBannonWeMatchRules::InjuryOutcome(int32 Roll) const
{
	return static_cast<int32>(bannon::weInjuryOutcome(Roll));
}

float UBannonWeMatchRules::ScoreFromHeat(float Heat, float Normalizer) const
{
	return bannon::weScoreFromHeat(Heat, Normalizer);
}

float UBannonWeMatchRules::ScoreNormalizer(int32 WrestlerCount, int32 ExtraEntrants) const
{
	return bannon::weScoreNormalizer(WrestlerCount, ToNativeRules(Rules), ExtraEntrants);
}

float UBannonWeMatchRules::AttendanceDraw(float FedRating, float ChampPop, bool bChampAvailable,
	bool bBookerCareerOwnFedDatedShow, float RandFactor, bool bHasShow, int32 FedGimmick, bool bSchoolType1Show) const
{
	return bannon::weAttendanceDraw(FedRating, ChampPop, bChampAvailable, bBookerCareerOwnFedDatedShow,
		RandFactor, bHasShow, FedGimmick, bSchoolType1Show);
}

int32 UBannonWeMatchRules::AttendanceGain(float Score, float AvgPop, float FedRating, float SegmentWeight) const
{
	return bannon::weAttendanceGain(Score, AvgPop, FedRating, SegmentWeight);
}

float UBannonWeMatchRules::AveragePopularity(float MeanPop, float StipulationMult, bool bTitleOnLine) const
{
	return bannon::weAveragePopularity(MeanPop, StipulationMult, bTitleOnLine);
}

float UBannonWeMatchRules::WinnerHeatGain(float WinnerPopularity, bool bTitleMatch, bool bSquash) const
{
	return bannon::weWinnerHeatGain(WinnerPopularity, bTitleMatch, bSquash);
}

bool UBannonWeMatchRules::IsSquash(int32 MatchMinutes, EBannonWeFinish Finish) const
{
	return bannon::weIsSquash(MatchMinutes, ToNativeFinish(Finish));
}

bool UBannonWeMatchRules::TitleChangesHands(EBannonWeFinish Finish, bool bWinnerFedIsShowFed) const
{
	return bannon::weTitleChangesHands(ToNativeFinish(Finish), static_cast<int>(Rules.Format), bWinnerFedIsShowFed);
}

bool UBannonWeMatchRules::TitleIsTag(int32 TitleIndex) const
{
	return bannon::weTitleIsTag(TitleIndex);
}

FString UBannonWeMatchRules::PromoRangeName(int32 PromoId) const
{
	const bannon::WePromoRange* R = bannon::wePromoRange(PromoId);
	if (!R) return TEXT("none");
	return FString::Printf(TEXT("%s (%s)"), UTF8_TO_TCHAR(R->handler), UTF8_TO_TCHAR(R->theme));
}

int32 UBannonWeMatchRules::InvasionPromo(int32 TerritoryId, int32 ShowType, int32 PrevShowType, bool bForeignTerritory,
	int32 InvasionRoll, int32 MyFedSize, int32 OwnerFedSize, int32 WhichRoll, int32 MeetingRoll) const
{
	return bannon::weInvasionPromo(TerritoryId, ShowType, PrevShowType, bForeignTerritory,
		InvasionRoll, MyFedSize, OwnerFedSize, WhichRoll, MeetingRoll);
}

FBannonWeInvasionOutcome UBannonWeMatchRules::Invasion1446Response(bool bAccept) const
{
	return ToUeOutcome(bannon::weInvasion1446Response(bAccept));
}

FBannonWeInvasionOutcome UBannonWeMatchRules::Invasion1447Response(bool bApologize) const
{
	return ToUeOutcome(bannon::weInvasion1447Response(bApologize));
}

int32 UBannonWeMatchRules::CourtCaseSeizeDenominator(int32 OldOwnerTerritoryCount) const
{
	return bannon::weCourtCaseSeizeDenominator(OldOwnerTerritoryCount);
}

bool UBannonWeMatchRules::CourtCaseTooSoon(int32 LastCaseDate, int32 CurrentDate) const
{
	return bannon::weCourtCaseTooSoon(LastCaseDate, CurrentDate);
}
