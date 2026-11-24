// Copyright BANNON.
// Wrestling Empire match engine, as editable UE data.
//
// The rules object a match runs under: format, fall type, stoppage, outside,
// DQ, move restrictions, team mode, time limit, title. The MATH lives in
// native/include/bannon_we_match.h + bannon_we_promo.h (engine-agnostic,
// ctest-verified) and this class calls into it; the USTRUCTs here mirror the
// native structs field for field. ABannonMatchManager owns one of these per
// match; UBannonAIBrain consults it for pin / reversal / finisher decisions;
// ABannonPromotionManager uses the sim resolver + post-match economy for
// simulated cards.
//
// Teardown of Wrestling Empire v1.77 (Steam app 1620340), decompiled from
// Assembly-CSharp.dll on the Oracle VM (ilspycmd 8.2, lane W3b, 2026-11-19).
// See docs/WE_MATCH_ENGINE.md for the full teardown and the source anchors.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once

#include "CoreMinimal.h"
#include "UObject/NoExportTypes.h"
#include "BannonWeMatchRules.generated.h"

// Match format, in native bannon::WeMatchFormat order. Do not reorder.
UENUM(BlueprintType)
enum class EBannonWeMatchFormat : uint8
{
	NoAim       UMETA(DisplayName="No Aim"),
	FirstFall   UMETA(DisplayName="First Fall Wins"),
	FirstTo2    UMETA(DisplayName="First To 2 Falls"),
	IronMan     UMETA(DisplayName="Iron Man"),
	LastFall    UMETA(DisplayName="Last Fall Wins"),
	Elimination UMETA(DisplayName="Elimination")
};

// Fall type, in native bannon::WeFallType order. None means NO pin/sub falls
// in the sim resolver (a fight decided by stoppage/escape/DQ only).
UENUM(BlueprintType)
enum class EBannonWeFallType : uint8
{
	None      UMETA(DisplayName="No Pin/Sub Falls"),
	Pin       UMETA(DisplayName="Pinfall Only"),
	PinOrSub  UMETA(DisplayName="Pin Or Submission"),
	Sub       UMETA(DisplayName="Submission Only")
};

// Stoppage rule, in native bannon::WeStoppage order. Furniture is -1 in the
// native enum; here it is a separate enumerator mapped in the .cpp.
UENUM(BlueprintType)
enum class EBannonWeStoppage : uint8
{
	None       UMETA(DisplayName="No Stoppage Rule"),
	Health     UMETA(DisplayName="No Health Left Eliminates"),
	TenCount   UMETA(DisplayName="Down For A 10-Count"),
	Bleeding   UMETA(DisplayName="Excessive Bleeding Stops It"),
	Furniture  UMETA(DisplayName="Furniture Smash Decides It")
};

// Outside rule, in native bannon::WeOutside order.
UENUM(BlueprintType)
enum class EBannonWeOutside : uint8
{
	Anything  UMETA(DisplayName="Anything Goes Outside"),
	CountOut  UMETA(DisplayName="Count-Out Only"),
	ThrownOut UMETA(DisplayName="Thrown Out Eliminates"),
	Escape    UMETA(DisplayName="First To Escape Wins")
};

// DQ mode, in native bannon::WeDqMode order.
UENUM(BlueprintType)
enum class EBannonWeDqMode : uint8
{
	NoneAnywhere UMETA(DisplayName="Falls Anywhere, No DQ"),
	NoneInside   UMETA(DisplayName="No DQ, Falls Inside Only"),
	On           UMETA(DisplayName="DQ On, Weapons Illegal")
};

// Move restriction, in native bannon::WeMoveRestriction order.
UENUM(BlueprintType)
enum class EBannonWeMoveRestriction : uint8
{
	Any       UMETA(DisplayName="No Limit"),
	Strikes   UMETA(DisplayName="Strikes Only"),
	Grapples  UMETA(DisplayName="Grapples Only")
};

// Team/gauntlet mode, in native bannon::WeTeamMode order. MysteryGauntlet is
// -2 and Gauntlet is -1 in the native enum; mapped in the .cpp.
UENUM(BlueprintType)
enum class EBannonWeTeamMode : uint8
{
	MysteryGauntlet UMETA(DisplayName="Mystery Gauntlet"),
	Gauntlet        UMETA(DisplayName="Gauntlet"),
	Singles         UMETA(DisplayName="Singles"),
	Tag             UMETA(DisplayName="Tag Team")
};

// Finish codes, in native bannon::WeFinish order. Forfeit is -1 natively;
// Reserved (4) is dead in v1.77 and never assigned.
UENUM(BlueprintType)
enum class EBannonWeFinish : uint8
{
	Forfeit    UMETA(DisplayName="Forfeit"),
	NoContest  UMETA(DisplayName="No Contest"),
	Pin        UMETA(DisplayName="Pinfall"),
	Submission UMETA(DisplayName="Submission"),
	Knockout   UMETA(DisplayName="Knockout"),
	Reserved   UMETA(DisplayName="Reserved"),
	Escape     UMETA(DisplayName="Over The Top / Escape"),
	DQ         UMETA(DisplayName="Disqualification"),
	Furniture  UMETA(DisplayName="Furniture Smash")
};

// The rules one match runs under (native bannon::WeMatchRules).
USTRUCT(BlueprintType)
struct FBannonWeMatchRules
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeMatchFormat Format = EBannonWeMatchFormat::FirstFall;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeFallType FallType = EBannonWeFallType::PinOrSub;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeStoppage Stoppage = EBannonWeStoppage::Health;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeOutside Outside = EBannonWeOutside::CountOut;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeDqMode DqMode = EBannonWeDqMode::On;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeMoveRestriction MoveRestriction = EBannonWeMoveRestriction::Any;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") EBannonWeTeamMode TeamMode = EBannonWeTeamMode::Singles;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 TimeLimitMin = 15;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 TitleIndex = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bHasReferee = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bHasStipulation = false;
};

// Pin state (native bannon::WePinState). RopeTimer is advanced by the live
// loop (the victim's time near the ropes); the pin tick reads it.
USTRUCT(BlueprintType)
struct FBannonWePinState
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 Count = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 Timer = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 RopeTimer = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bRopeBreakUsed = false;
};

// Count-out / 10-count state (native bannon::WeCountState).
USTRUCT(BlueprintType)
struct FBannonWeCountState
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 Count = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 Timer = 0;
};

// One actor in a simulated match (native bannon::WeSimActor + the
// popularity/health the sim score needs).
USTRUCT(BlueprintType)
struct FBannonWeSimActor
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bIsWrestler = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bEliminated = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bHasMomentum = true;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") int32 Team = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") float Popularity = 50.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") float Health = 100.f;
};

// A simulated match's result. WinnerIndex/LoserIndex are indices into the
// Actors array passed to SimulateMatch, or -1 on a no-contest.
USTRUCT(BlueprintType)
struct FBannonWeSimResult
{
	GENERATED_BODY()
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 WinnerIndex = -1;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 LoserIndex = -1;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") EBannonWeFinish Finish = EBannonWeFinish::NoContest;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 WinnerFalls = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 LoserFalls = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") float Score = 0.f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 Minutes = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 Seconds = 0;
};

// Popularity-gain flags (native bannon::WePopGainFlags).
USTRUCT(BlueprintType)
struct FBannonWePopGainFlags
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bBeatenUp = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bTitleWin = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bUpsetWin = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bTitleShotWin = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bBigShow = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") bool bInterPromoWin = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch") float MultiManScale = 0.f;
};

// What an invasion meeting costs (native bannon::WeInvasionOutcome).
USTRUCT(BlueprintType)
struct FBannonWeInvasionOutcome
{
	GENERATED_BODY()
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") bool bShowCancelled = false;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 FedRatingDelta = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 BookerPopDelta = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") int32 BookerAttitudeDelta = 0;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") bool bRivalryDeclared = false;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|WeMatch") bool bWarMatchScheduled = false;
};

UCLASS()
class BANNONCORE_API UBannonWeMatchRules : public UObject
{
	GENERATED_BODY()

public:
	// The rules this match runs under. Edit in the match setup; the live
	// loop and the sim resolver both read this one object.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|WeMatch")
	FBannonWeMatchRules Rules;

	// --- description ---
	// The match description: an AIM line (what wins it) and a CONDITIONS
	// line (what else applies), in the shape of the source's description
	// builder. Bannon's own wording; the rule combinations are the source's.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	void DescribeRules(FString& OutAim, FString& OutConditions) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool PinAllowed() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool SubAllowed() const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool DqPossible() const;

	// --- finishes ---
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FString FinishName(EBannonWeFinish Finish) const;

	// Would the sim resolver accept this finish under these rules?
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool FinishAllowed(EBannonWeFinish Finish) const;

	// Result text: "A pinned B", "A made B submit", "B was disqualified",
	// "A beat B 2-1" (multi-fall formats), "A tied with B", "A sparred
	// with B". Falls only matter for multi-fall formats and ties.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FString ResultText(const FString& Winner, const FString& Loser, EBannonWeFinish Finish,
		int32 WinnerFalls, int32 LoserFalls, bool bIsSparring) const;

	// --- simulated matches ---
	// Settle a match without playing it: score, length, winner/loser, finish,
	// falls. The favourite is the highest per-actor score, computed inside;
	// ChampionIndex is the title holder's index into Actors, or -1 when no
	// title is on the line (champion-retention bias applies in title
	// matches). BaseMinutes is the booked length before the random extra.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FBannonWeSimResult SimulateMatch(const TArray<FBannonWeSimActor>& Actors, int32 ChampionIndex, int32 BaseMinutes) const;

	// --- pin / count state machines (the live loop calls these per tick) ---
	// Tick the pin: 0 = still counting, 1 = count advanced, 2 = rope break
	// (pin broken), 3 = fall (count 3 reached). DtTicks is frames elapsed.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 PinTick(UPARAM(ref) FBannonWePinState& PinState, int32 DtTicks, bool bCanReachRopes, bool bVictimDown) const;

	// Which side to pin from: 1 = head, 2 = east, 4 = west, 0 = out of reach.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 PinSide(float DistHead, float DistEast, float DistWest, float Scale, bool bFacingVictim) const;

	// Tick the count-out / 10-count. Returns true when the count hits 10
	// (match over). ThresholdTicks is 60 x outside rule (count-out) or 40
	// (downed wrestler, stoppage rule 2).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool CountTick(UPARAM(ref) FBannonWeCountState& CountState, int32 ThresholdTicks, int32 DtTicks) const;

	// Ticks per count-out count under these rules (60 x outside rule).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 CountOutThreshold() const;

	// Did the referee witness the foul? In the ring, within 90 units, facing,
	// line of sight — or no referee present at all (instant DQ).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool RefWitnessesFoul(bool bRefPresent, bool bRefInRing, float RefDistance, bool bRefFacing, bool bRefLineOfSight) const;

	// --- damage / reversal / pin decisions (the AI brain consults these) ---
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float MovePain(float BasePain, float Jitter, int32 MoveId, int32 SetupId, float AttackerStrength, float BonusMult, bool bCleanHit, bool bFinisherMeter) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float PainPoints(float Pain, float AttackerStrength, bool bVictimBleeding, bool bHardSurface) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float DownTime(float Pain, float RemainingTolerance, float RollF) const;

	// KO chance from health + stamina (the analytic probability).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float KoChance(float HealthPct, float Stamina) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool FinisherMeterFull(float Spirit) const;

	// Hold strength for a reversal attempt, with the source's modifiers.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float HoldStrength(float AttackerStat, float VictimSkill, float SizeFactor,
		bool bAttackerBleeding, bool bAttackerOnFire, bool bVictimOnFire, bool bVictimCuffed, bool bSameMoveAsLast) const;

	// Chance the hold breaks at the given threshold (usually 2).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float BreakChance(float HoldStrengthValue, float Threshold) const;

	// Do the pin-attempt gates pass? Clean hit, pins allowed, both legal,
	// not the same team.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool PinAttemptGates(bool bCleanHit, bool bAttackerLegal, bool bVictimLegal, bool bSameTeam) const;

	// Does the CPU go for the pin? 1-in-(K+1), or the victim's remaining
	// tolerance is low (a roll in [0, tolerance] under 200).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool CpuGoesForPin(int32 K, float VictimTolerance) const;

	// --- strike AI ---
	// Pick a strike (move id) for this AI level/side/distance. Returns 0
	// when no strike survived 30 rejection tries. bOutSignature is true
	// when the pick is the wrestler's signature strike.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 SelectStrike(int32 Level, bool bLeftSide, float Distance, float Scale, int32 FightStyle,
		float Agility, int32 SigPunch, int32 SigKick, bool bBothArmsInjured, bool bFootHeightOk, bool& bOutSignature) const;

	// FightStyle is DERIVED from the moveset: -1 basic signature kick,
	// +1 high signature kick, else 0.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 FightStyleFromMoveset(int32 SignatureKick) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float MoveRange(int32 MoveId) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FString StanceName(int32 Stance) const;

	// --- post-match economy ---
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float HealthAfterMatch(float Health, float Stamina, bool bEliminated, float MaxHealth) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float SpiritAfterMatch(float Momentum) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float PopularityGainWinner(float WinnerPop, float LoserPop, const FBannonWePopGainFlags& Flags) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float PopularityLossLoser(float LoserPop, float WinnerPop, const FBannonWePopGainFlags& Flags) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float InjuryChance(float Stamina) const;

	// The injury roll (0-10): 0 recovery, 1-6 injury, 7-8 double time,
	// 9 tenfold time, 10 death.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 InjuryOutcome(int32 Roll) const;

	// --- score / attendance ---
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float ScoreFromHeat(float Heat, float Normalizer) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float ScoreNormalizer(int32 WrestlerCount, int32 ExtraEntrants) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float AttendanceDraw(float FedRating, float ChampPop, bool bChampAvailable,
		bool bBookerCareerOwnFedDatedShow, float RandFactor, bool bHasShow, int32 FedGimmick, bool bSchoolType1Show) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 AttendanceGain(float Score, float AvgPop, float FedRating, float SegmentWeight) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float AveragePopularity(float MeanPop, float StipulationMult, bool bTitleOnLine) const;

	// --- fall declaration / titles ---
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	float WinnerHeatGain(float WinnerPopularity, bool bTitleMatch, bool bSquash) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool IsSquash(int32 MatchMinutes, EBannonWeFinish Finish) const;

	// The title changes hands only when the winner's fed runs the show AND
	// the finish is not a DQ — except Iron Man / last-fall, where a DQ
	// finish still changes the title.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool TitleChangesHands(EBannonWeFinish Finish, bool bWinnerFedIsShowFed) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool TitleIsTag(int32 TitleIndex) const;

	// --- promo engine (native bannon_we_promo.h) ---
	// The handler + theme a promo id routes to ("none" when no handler
	// covers it — the 700-800 gap and 1800+).
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FString PromoRangeName(int32 PromoId) const;

	// The invasion promo for a show, or 0. InvasionRoll is 0-3 (0 fires the
	// confrontation), WhichRoll picks 1446 (0) or 1447 (1), MeetingRoll is
	// 0-12. Fed sizes are roster counts; both must be 10+ for the
	// confrontation.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 InvasionPromo(int32 TerritoryId, int32 ShowType, int32 PrevShowType, bool bForeignTerritory,
		int32 InvasionRoll, int32 MyFedSize, int32 OwnerFedSize, int32 WhichRoll, int32 MeetingRoll) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FBannonWeInvasionOutcome Invasion1446Response(bool bAccept) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	FBannonWeInvasionOutcome Invasion1447Response(bool bApologize) const;

	// Court-case chance denominator after a seize: (old owner's remaining
	// territory count + 1) x 2.
	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	int32 CourtCaseSeizeDenominator(int32 OldOwnerTerritoryCount) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|WeMatch")
	bool CourtCaseTooSoon(int32 LastCaseDate, int32 CurrentDate) const;
};
