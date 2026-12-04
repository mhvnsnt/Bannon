// Copyright BANNON.
// The living promotion: schedules, cards, storylines, rivalries, missions,
// and the 46-territory Atlas.
//
// This is the UE home of the MDickie world model (Wrestling Empire, Steam app
// 1620340 — see docs/MDICKIE_UE_MAP.md). The MATH lives in native/include/
// bannon_mdickie_world.h + bannon_atlas.h (engine-agnostic, ctest-verified);
// this actor holds the state (promotions, cards, rivalries, storylines,
// missions, territories) and exposes it to Blueprints / CommonUI / Lyra
// Experiences. The Lyra mapping is in docs/LYRA_EXPERIENCES_MDICKIE.md:
// Career, Booker/GM and Universe are Experiences that drive this manager; the
// Calendar/Card/Finances/Titles/News screens read it.
//
// Character ids are FName roster keys (BANNON, VAIN_ABEL, ...) — the same keys the
// web build and MDICKIE_MAP use. NEVER real-wrestler names (see
// docs/MDICKIE_ATTIRE_MAP.md).
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once
#include "CoreMinimal.h"
#include "BannonFighterCharacter.h"
#include "bannon_atlas.h"
#include "BannonPromotionManager.generated.h"

// Show types on the 48-date season calendar (native ShowType).
UENUM(BlueprintType)
enum class EBannonShowType : uint8
{
	None        UMETA(DisplayName="No Show"),
	TV          UMETA(DisplayName="TV Taping"),
	PPV         UMETA(DisplayName="Pay-Per-View"),
	Tournament  UMETA(DisplayName="Tournament"),
	InterPromo  UMETA(DisplayName="Inter-Promotional Contest"),
	Charity     UMETA(DisplayName="Charity Event"),
	Memorial    UMETA(DisplayName="Memorial")
};

// One championship belt: who holds it, since when, what it looks like.
USTRUCT(BlueprintType)
struct FBannonTitle
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName TitleID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString TitleName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName ChampionID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString DateWon;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FLinearColor BeltColor = FLinearColor::White;
};

// A promotion ("fed"): roster, titles, drawing power, money, home territory.
USTRUCT(BlueprintType)
struct FBannonPromotion
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 PromotionID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString Name;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString ShortName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") TArray<FName> RosterIDs;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") TArray<FBannonTitle> Titles;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") float Rating = 40.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Rank = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Bank = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 HomeTerritory = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName BookerID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName OwnerID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FLinearColor BrandColor = FLinearColor::White;
};

// One territory on the Atlas (1-46, Wrestling Empire's map). Like/Dislike codes
// are the source's shape: 0 = none, 1-32 = a topic, negative = a wrestler id,
// >200 = a fed id (code - 200). LikeName/DislikeName are the display strings.
USTRUCT(BlueprintType)
struct FBannonTerritory
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 TerritoryID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString TerritoryName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 OwnerPromotionID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 OldOwnerPromotionID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Fans = 0;
	// LEGACY (lane W3b): W3 kept a separate attendance record, seeded from
	// Fans. The v1.77 decompile shows the fans array IS the record — there is
	// no separate record array in the source. This field is kept so existing
	// Blueprints keep working; MirrorAtlas syncs it to Fans. New code reads
	// Fans.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 AttendanceRecord = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 LikeCode = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 DislikeCode = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString LikeName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString DislikeName;
};

// One segment of a show card: a match or a promo, its result, its rating.
USTRUCT(BlueprintType)
struct FBannonCardSegment
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 SegmentID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString MatchLabel;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName LeftCharID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName RightCharID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName WinnerID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Rating = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Violence = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 TimeMinutes = 0;
};

// One show on the calendar: a dated card of 6 (TV) or 10 (PPV) segments.
// TerritoryID is where the show is held (1-46; 0 = the fed's home territory).
// A show in a foreign territory is how territory gets seized (AdvanceWeek).
USTRUCT(BlueprintType)
struct FBannonShowCard
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 ShowDate = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") EBannonShowType ShowType = EBannonShowType::None;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 CardSize = 6;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 TerritoryID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") TArray<FBannonCardSegment> Segments;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Attendance = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") float Rating = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Profit = 0;
};

// A running storyline: participants, heat, and where it is in its arc.
USTRUCT(BlueprintType)
struct FBannonStoryline
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName StorylineID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") TArray<FName> ParticipantIDs;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") float Heat = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Stage = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 PromoID = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 PromoVariable = 0;
};

// A rivalry between two wrestlers: heat + history. Heat drives booking priority.
USTRUCT(BlueprintType)
struct FBannonRivalry
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName RivalAID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName RivalBID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") float Heat = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 MatchesFought = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName LastWinnerID;
};

// A career mission: a goal with a client, a target and a deadline (native Mission).
USTRUCT(BlueprintType)
struct FBannonMission
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 MissionType = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FName ClientID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 Target = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") int32 DeadlineDate = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion") FString Description;
};

UCLASS()
class BANNONENGINE_API ABannonPromotionManager : public AActor
{
	GENERATED_BODY()
public:
	// --- state (saved with the career) ---
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonPromotion> Promotions;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonShowCard> SeasonCards;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonRivalry> Rivalries;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonStoryline> Storylines;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonMission> Missions;

	// The 46 territories, mirrored from the native AtlasState (the native state
	// is the authority for seize/mission math; this array is the saved, visible
	// copy). Populated by InitializeAtlas.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	TArray<FBannonTerritory> Territories;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 CurrentDate = 1;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 CurrentYear = 2026;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 PlayerPromotionID = 1;

	// Atlas seed: 0 = the fixed default seed (same map every fresh career);
	// any other value replays a different map deterministically.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 AtlasSeed = 0;

	// Best / worst attendance the player's fed has drawn (Progress's
	// bestAttendance, news 244/245). Best starts at the most fans in any
	// territory the fed owns (native atlasBestAttendanceSeed); worst starts
	// at the largest int32 and the first show sets it. AdvanceWeek updates
	// both from each week's show.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 BestAttendance = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 WorstAttendance = 2147483647;

	// Date of the last court case booked (0 = none). A new case is refused
	// when another is already booked within +/-2 weeks (native
	// weCourtCaseTooSoon).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Promotion")
	int32 LastCourtCaseDate = 0;

	// --- booking ---
	// Book a match on a specific card segment. Returns false when the date has
	// no card, the slot is out of range or already taken, or a card-position
	// gate fails: slot 1 (the main event) needs canMainEvent on at least one
	// wrestler, and slots 1-3 refuse school trainees (canOpenCard). SlotIndex
	// is 0-based (0 = main event). Popularity/champion/clause come from the
	// caller — the character registry carries no popularity stats yet.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool BookMatchOnCard(ABannonFighterCharacter* F1, ABannonFighterCharacter* F2, FName MatchType,
		int32 ShowDate, int32 SlotIndex,
		bool bF1IsChampion, float F1Popularity, int32 F1Clause, bool bF1IsTrainee,
		bool bF2IsChampion, float F2Popularity, int32 F2Clause, bool bF2IsTrainee,
		float ChampPopularity);

	// Book a match on the next free date's first free slot, with default
	// drawing power (popularity 50, not a champion, no clause, not a trainee).
	// Returns false when no free date/slot exists or the gate fails.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool BookMatch(ABannonFighterCharacter* F1, ABannonFighterCharacter* F2, FName MatchType);

	// Build a 48-date season for a promotion: weekly TV, monthly PPV, quarterly
	// tournament. Replaces SeasonCards for that promotion's dates.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	void GenerateSeasonSchedule(int32 PromotionID);

	// Find the next free date (a show with no opponent booked yet) after CurrentDate.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 NextFreeDate(int32 WantShowType) const;

	// Book a grudge match between two rivals on a date. This is a ROLL, not a
	// command: inter-promotional matches are twice as hard to make (native
	// rivalryMatchChance). Returns the date booked, or 0 when the roll fails.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 RiskRivalryMatch(FName RivalA, FName RivalB, int32 Date, int32 RiskDenominator, bool bInterPromo);

	// Record a finished segment: sets winner/rating/time, steps rivalry heat.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	void RecordMatchResult(int32 ShowDate, int32 SegmentIndex, FName WinnerID, int32 Rating, int32 TimeMinutes);

	// --- season advance ---
	// Move to the next week: advance the date, cool idle rivalry heat, expire
	// overdue missions, check whether this week's show seized its territory
	// (a show in foreign territory that beats the territory's FANS flips it
	// — the fans array is the record, lane W3b), update best/worst
	// attendance, and let the AI feds try their weekly expansion.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	void AdvanceWeek();

	// --- Atlas ---
	// Build the 46-territory map from the promotions' home territories and
	// ratings (native atlasInitState). bFreshStart applies the source's
	// hardcoded opening likes/dislikes. Call once per career, before the
	// first show; re-calling it resets the map.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	void InitializeAtlas(bool bFreshStart);

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 GetTerritoryOwner(int32 TerritoryID) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool FindTerritory(int32 TerritoryID, UPARAM(ref) FBannonTerritory& OutTerritory) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	FString TerritoryName(int32 TerritoryID) const;

	// How much of the map a fed owns: count, or the rounded % of 46.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 TerritoryShare(int32 PromotionID, bool bPercent) const;

	// Can this fed reach this territory — i.e. does it border fed-owned land?
	// This is the TRAVEL test for booking a show there (lane W3b: the seize
	// check itself has no adjacency requirement — a big enough show seizes a
	// far territory too).
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool CanSeizeTerritory(int32 PromotionID, int32 TerritoryID) const;

	// Try to seize a territory with a show's attendance (the corrected seize
	// rule, lane W3b: the show must beat the territory's FANS — the fans
	// array is the record. On success the owner flips and fans become the
	// show's attendance). Returns true when the territory flipped.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool TrySeizeTerritoryByShow(int32 PromotionID, int32 TerritoryID, int32 ShowAttendance);

	// Seize a territory by winning an inter-promotional war: no attendance
	// check, border still required. Returns true when the territory flipped.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool SeizeTerritoryByWar(int32 PromotionID, int32 TerritoryID);

	// Record a show's attendance in a territory: a show that beats the fan
	// count RAISES the fan count to the attendance (the fans array is the
	// record), even when it doesn't seize. Returns true when the fans moved.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool NoteShowAttendance(int32 TerritoryID, int32 ShowAttendance);

	// The invasion promo a show in this territory triggers, or 0 (native
	// bannon_we_promo.h): a foreign territory, a TV/PPV show, both feds with
	// 10+ members, and a 1-in-4 roll bring the owner's booker out (promo
	// 1446 or 1447); otherwise a lesser meeting (1448/1449/1450) may fire.
	// PrevShowType is the previous show's type (4 = inter-promotional,
	// which suppresses the roll).
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 InvasionPromoForShow(int32 TerritoryID, int32 ShowType, int32 PrevShowType);

	// Weekly AI-fed expansion (native atlasAiExpand): every non-player fed
	// tries once to take an adjacent territory. Returns the number of
	// territories seized this week. Called by AdvanceWeek.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 AiExpandTerritories();

	// Court-case follow-up after a seize: the old owner's booker sues with a
	// 1-in-N chance, N = (their remaining territory count + 1) x 2. The case
	// itself is promo 818; its verdict can RETURN the territory.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 CourtCaseDenominatorForSeize(int32 OldOwnerPromotionID) const;

	// Best-attendance seed for a fed: the most fans in any territory it owns.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 BestAttendanceSeed(int32 PromotionID) const;

	// --- scoring (native bannon_mdickie_world.h) ---
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	float ScoreShowCard(const FBannonShowCard& Card) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	FString GetCardPositionLabel(int32 CardSize, int32 Slot, bool bTrainingFed) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool CanMainEvent(bool bIsChampion, float Popularity, float FedRating, float ChampPopularity, int32 Clause) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool CanOpenCard(int32 Slot, bool bIsSchoolTrainee) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 AttendanceForRating(float FedRating, int32 FedID) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 PayrollOwed(int32 Salary, int32 Worked) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	int32 HallOfFameScore(int32 Weeks, float WinPct, int32 Titles, float StatsAvg, int32 Wealth) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	FString GetShowTypeName(EBannonShowType ShowType) const;

	// --- missions ---
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	FBannonMission AssignMission(int32 MissionType, FName ClientID, int32 Target, int32 DeadlineDate);

	// Is this mission complete right now? Territory missions (38 seize, 39
	// expand) are checked against the Atlas; other mission types are not yet
	// modeled and always return false.
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool IsMissionComplete(const FBannonMission& Mission) const;

	// Is this mission past its deadline? (DeadlineDate 0 = no deadline.)
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool IsMissionExpired(const FBannonMission& Mission) const;

	// --- lookups ---
	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool FindPromotion(int32 PromotionID, UPARAM(ref) FBannonPromotion& OutPromotion) const;

	UFUNCTION(BlueprintCallable, Category="Bannon|Promotion")
	bool FindRivalry(FName RivalA, FName RivalB, UPARAM(ref) FBannonRivalry& OutRivalry) const;

private:
	// The native Atlas state — the authority for seize/mission math.
	// Territories[] is its saved, visible mirror (kept in sync by MirrorAtlas).
	bannon::AtlasState AtlasState;

	void MirrorAtlas();
	FString LikeCodeName(int32 Code, bool bIsLike) const;
	FBannonShowCard* FindCard(int32 ShowDate);
};
