// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonPromotionManager.h"
#include "bannon_mdickie_world.h"
#include "bannon_we_promo.h"

namespace
{
	bannon::Mission ToNativeMission(const FBannonMission& M)
	{
		bannon::Mission Native;
		Native.type = M.MissionType;
		Native.client = 0;
		Native.target = M.Target;
		Native.deadlineDate = M.DeadlineDate;
		return Native;
	}
}

FBannonShowCard* ABannonPromotionManager::FindCard(int32 ShowDate)
{
	for (FBannonShowCard& Card : SeasonCards)
	{
		if (Card.ShowDate == ShowDate) return &Card;
	}
	return nullptr;
}

bool ABannonPromotionManager::BookMatchOnCard(ABannonFighterCharacter* F1, ABannonFighterCharacter* F2, FName MatchType,
	int32 ShowDate, int32 SlotIndex,
	bool bF1IsChampion, float F1Popularity, int32 F1Clause, bool bF1IsTrainee,
	bool bF2IsChampion, float F2Popularity, int32 F2Clause, bool bF2IsTrainee,
	float ChampPopularity)
{
	if (!F1 || !F2 || F1->CharacterID.IsNone() || F2->CharacterID.IsNone())
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: need two fighters with CharacterIDs"));
		return false;
	}
	FBannonShowCard* Card = FindCard(ShowDate);
	if (!Card)
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: no card on date %d"), ShowDate);
		return false;
	}
	if (!Card->Segments.IsValidIndex(SlotIndex))
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: slot %d out of range on date %d (card size %d)"),
			SlotIndex, ShowDate, Card->Segments.Num());
		return false;
	}
	FBannonCardSegment& Segment = Card->Segments[SlotIndex];
	if (!Segment.LeftCharID.IsNone() || !Segment.RightCharID.IsNone())
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: slot %d on date %d is already booked"), SlotIndex, ShowDate);
		return false;
	}
	// Card-position gates (native bannon_mdickie_world.h). Slots are 1-indexed
	// in the source: slot 1 is the main event, slots 1-3 are the top of the card.
	const int32 Slot1Based = SlotIndex + 1;
	if (Slot1Based <= 3)
	{
		if (!bannon::canOpenCard(Slot1Based, bF1IsTrainee) || !bannon::canOpenCard(Slot1Based, bF2IsTrainee))
		{
			UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: school trainees cannot work slots 1-3 (tried slot %d)"), Slot1Based);
			return false;
		}
	}
	if (Slot1Based == 1)
	{
		FBannonPromotion Promo;
		const float FedRating = FindPromotion(PlayerPromotionID, Promo) ? Promo.Rating : 40.f;
		const bool bF1Can = bannon::canMainEvent(bF1IsChampion, F1Popularity, FedRating, ChampPopularity, F1Clause);
		const bool bF2Can = bannon::canMainEvent(bF2IsChampion, F2Popularity, FedRating, ChampPopularity, F2Clause);
		if (!bF1Can && !bF2Can)
		{
			UE_LOG(LogTemp, Warning, TEXT("BookMatchOnCard: neither %s nor %s can main-event (fed rating %.1f, champ pop %.1f)"),
				*F1->CharacterID.ToString(), *F2->CharacterID.ToString(), FedRating, ChampPopularity);
			return false;
		}
	}
	Segment.LeftCharID = F1->CharacterID;
	Segment.RightCharID = F2->CharacterID;
	Segment.MatchLabel = MatchType.ToString();
	UE_LOG(LogTemp, Log, TEXT("Booked %s vs %s (%s) on date %d, slot %d"),
		*F1->CharacterID.ToString(), *F2->CharacterID.ToString(), *MatchType.ToString(), ShowDate, Slot1Based);
	return true;
}

bool ABannonPromotionManager::BookMatch(ABannonFighterCharacter* F1, ABannonFighterCharacter* F2, FName MatchType)
{
	const int32 Date = NextFreeDate(0); // 0 = any TV/PPV show
	if (Date == 0)
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatch: no free date left in the season"));
		return false;
	}
	FBannonShowCard* Card = FindCard(Date);
	if (!Card) return false;
	int32 FreeSlot = -1;
	for (int32 i = 0; i < Card->Segments.Num(); i++)
	{
		if (Card->Segments[i].LeftCharID.IsNone() && Card->Segments[i].RightCharID.IsNone())
		{
			FreeSlot = i;
			break;
		}
	}
	if (FreeSlot < 0)
	{
		UE_LOG(LogTemp, Warning, TEXT("BookMatch: no free slot on date %d"), Date);
		return false;
	}
	// Default drawing power: popularity 50, not a champion, no clause, not a
	// trainee, champ popularity 50. The main-event gate still applies to slot 1.
	return BookMatchOnCard(F1, F2, MatchType, Date, FreeSlot,
		false, 50.f, 0, false,
		false, 50.f, 0, false,
		50.f);
}

void ABannonPromotionManager::GenerateSeasonSchedule(int32 PromotionID)
{
	// A 48-week season for one promotion: weekly TV, a PPV every 4th week, a
	// tournament every 12th week. TV cards run 6 segments, PPVs 10. Attendance is
	// priced off the promotion's rating (native attendance curve). Rival feds'
	// calendars are simulated, not stored — this manager holds the player's fed.
	// Every show defaults to the fed's home territory; the booker moves shows
	// into foreign territory to seize it.
	FBannonPromotion Promo;
	const bool bFound = FindPromotion(PromotionID, Promo);
	const float FedRating = bFound ? Promo.Rating : 40.f;
	const int32 HomeTerritory = bFound ? Promo.HomeTerritory : 0;

	SeasonCards.Empty();
	for (int32 Date = 1; Date <= bannon::SEASON_DATES; Date++)
	{
		FBannonShowCard Card;
		Card.ShowDate = Date;
		if (Date % 12 == 0)
		{
			Card.ShowType = EBannonShowType::Tournament;
			Card.CardSize = bannon::CARD_BIG;
		}
		else if (Date % 4 == 0)
		{
			Card.ShowType = EBannonShowType::PPV;
			Card.CardSize = bannon::CARD_BIG;
		}
		else
		{
			Card.ShowType = EBannonShowType::TV;
			Card.CardSize = bannon::CARD_SMALL;
		}
		Card.TerritoryID = HomeTerritory;
		Card.Attendance = bannon::attendanceFromRating(FedRating, PromotionID);
		Card.Segments.SetNum(Card.CardSize);
		for (int32 i = 0; i < Card.CardSize; i++)
		{
			Card.Segments[i].SegmentID = i + 1;
		}
		SeasonCards.Add(Card);
	}
	CurrentDate = 1;
	UE_LOG(LogTemp, Log, TEXT("Generated %d-date season for promotion %d (rating %.1f)"), bannon::SEASON_DATES, PromotionID, FedRating);
}

int32 ABannonPromotionManager::NextFreeDate(int32 WantShowType) const
{
	// Native nextFreeDate wants 1-indexed show[]/opponent[] arrays. A date counts
	// as booked when its main-event segment already has a left-hand wrestler.
	int32 Show[bannon::SEASON_DATES + 1] = { 0 };
	int32 Opponent[bannon::SEASON_DATES + 1] = { 0 };
	for (const FBannonShowCard& Card : SeasonCards)
	{
		if (Card.ShowDate < 1 || Card.ShowDate > bannon::SEASON_DATES) continue;
		Show[Card.ShowDate] = static_cast<int32>(Card.ShowType);
		if (Card.Segments.Num() > 0 && !Card.Segments[0].LeftCharID.IsNone())
		{
			Opponent[Card.ShowDate] = 1;
		}
	}
	return bannon::nextFreeDate(Show, Opponent, CurrentDate, WantShowType);
}

int32 ABannonPromotionManager::RiskRivalryMatch(FName RivalA, FName RivalB, int32 Date, int32 RiskDenominator, bool bInterPromo)
{
	const float Chance = bannon::rivalryMatchChance(RiskDenominator, bInterPromo);
	if (FMath::FRand() >= Chance)
	{
		UE_LOG(LogTemp, Log, TEXT("Rivalry match %s vs %s on date %d did not come together (chance %.2f)"),
			*RivalA.ToString(), *RivalB.ToString(), Date, Chance);
		return 0;
	}
	for (FBannonShowCard& Card : SeasonCards)
	{
		if (Card.ShowDate != Date) continue;
		for (FBannonCardSegment& Segment : Card.Segments)
		{
			if (Segment.LeftCharID.IsNone() && Segment.RightCharID.IsNone())
			{
				Segment.LeftCharID = RivalA;
				Segment.RightCharID = RivalB;
				Segment.MatchLabel = TEXT("Grudge Match");
				break;
			}
		}
		break;
	}
	FBannonRivalry Existing;
	if (!FindRivalry(RivalA, RivalB, Existing))
	{
		FBannonRivalry NewRivalry;
		NewRivalry.RivalAID = RivalA;
		NewRivalry.RivalBID = RivalB;
		Rivalries.Add(NewRivalry);
	}
	UE_LOG(LogTemp, Log, TEXT("Booked rivalry match %s vs %s on date %d"), *RivalA.ToString(), *RivalB.ToString(), Date);
	return Date;
}

void ABannonPromotionManager::RecordMatchResult(int32 ShowDate, int32 SegmentIndex, FName WinnerID, int32 Rating, int32 TimeMinutes)
{
	for (FBannonShowCard& Card : SeasonCards)
	{
		if (Card.ShowDate != ShowDate) continue;
		if (!Card.Segments.IsValidIndex(SegmentIndex)) return;
		FBannonCardSegment& Segment = Card.Segments[SegmentIndex];
		Segment.WinnerID = WinnerID;
		Segment.Rating = Rating;
		Segment.TimeMinutes = TimeMinutes;
		Card.Rating = ScoreShowCard(Card);

		// Step the rivalry between the two wrestlers in this segment.
		const bool bTitleOnLine = Segment.MatchLabel.Contains(TEXT("Title")) || Segment.MatchLabel.Contains(TEXT("Championship"));
		const bool bPPV = Card.ShowType == EBannonShowType::PPV;
		for (FBannonRivalry& Rivalry : Rivalries)
		{
			const bool bPair = (Rivalry.RivalAID == Segment.LeftCharID && Rivalry.RivalBID == Segment.RightCharID) ||
				(Rivalry.RivalAID == Segment.RightCharID && Rivalry.RivalBID == Segment.LeftCharID);
			if (!bPair) continue;
			Rivalry.Heat = bannon::rivalryHeatStep(Rivalry.Heat, true, bTitleOnLine, bPPV);
			Rivalry.MatchesFought++;
			Rivalry.LastWinnerID = WinnerID;
		}
		return;
	}
}

void ABannonPromotionManager::AdvanceWeek()
{
	// 1. This week's show: a show in foreign territory can seize it by
	// beating the territory's FANS (the fans array is the record — lane
	// W3b); a show anywhere raises the fans it beats (an owner's own shows
	// defend the territory this way). Track best/worst attendance too.
	FBannonShowCard* Card = FindCard(CurrentDate);
	if (Card && Card->TerritoryID >= 1 && Card->TerritoryID <= bannon::ATLAS_TERRITORIES)
	{
		const int32 Owner = GetTerritoryOwner(Card->TerritoryID);
		if (Owner != PlayerPromotionID && Owner > 0)
		{
			if (!TrySeizeTerritoryByShow(PlayerPromotionID, Card->TerritoryID, Card->Attendance))
			{
				NoteShowAttendance(Card->TerritoryID, Card->Attendance);
			}
		}
		else if (Owner == PlayerPromotionID)
		{
			NoteShowAttendance(Card->TerritoryID, Card->Attendance);
		}
		if (Card->Attendance > BestAttendance)
		{
			BestAttendance = Card->Attendance;
			UE_LOG(LogTemp, Log, TEXT("Best attendance yet: %d"), BestAttendance);
		}
		if (Card->Attendance < WorstAttendance)
		{
			WorstAttendance = Card->Attendance;
			UE_LOG(LogTemp, Log, TEXT("Worst attendance yet: %d"), WorstAttendance);
		}
	}
	// 2. Move the calendar on.
	CurrentDate++;
	// 3. Rivalries nobody fought this week cool off.
	for (FBannonRivalry& Rivalry : Rivalries)
	{
		Rivalry.Heat = bannon::rivalryHeatStep(Rivalry.Heat, false, false, false);
	}
	// 4. Missions: log completions, drop the expired.
	for (int32 i = Missions.Num() - 1; i >= 0; i--)
	{
		if (IsMissionComplete(Missions[i]))
		{
			UE_LOG(LogTemp, Log, TEXT("Mission complete: %s"), *Missions[i].Description);
		}
		if (IsMissionExpired(Missions[i]))
		{
			UE_LOG(LogTemp, Log, TEXT("Mission expired: %s"), *Missions[i].Description);
			Missions.RemoveAt(i);
		}
	}
	// 5. AI feds try their weekly expansion (lane W3b).
	AiExpandTerritories();
}

// --- Atlas ---

void ABannonPromotionManager::InitializeAtlas(bool bFreshStart)
{
	// Native atlasInitState wants 1-indexed arrays keyed by fed id (1..10).
	int Home[bannon::MAX_FEDS + 1] = { 0 };
	float Rating[bannon::MAX_FEDS + 1] = { 0.f };
	float ChampPop[bannon::MAX_FEDS + 1] = { 0.f };
	bool ChampAvailable[bannon::MAX_FEDS + 1] = { false };
	int32 FedCount = 0;
	int32 CharCount = 0;
	for (const FBannonPromotion& Promo : Promotions)
	{
		if (Promo.PromotionID < 1 || Promo.PromotionID > bannon::MAX_FEDS) continue;
		Home[Promo.PromotionID] = Promo.HomeTerritory;
		Rating[Promo.PromotionID] = Promo.Rating;
		// No champion-popularity data yet (the registry carries no stats) —
		// the fan formula falls back to the rating-only path.
		FedCount = FMath::Max(FedCount, Promo.PromotionID);
		CharCount += Promo.RosterIDs.Num();
	}
	bannon::atlasInitState(AtlasState, Home, FedCount, Rating, ChampPop, ChampAvailable,
		CharCount, (uint32_t)AtlasSeed, bFreshStart);
	BestAttendance = bannon::atlasBestAttendanceSeed(AtlasState, PlayerPromotionID);
	WorstAttendance = 2147483647;
	MirrorAtlas();
	UE_LOG(LogTemp, Log, TEXT("Atlas initialised: %d territories, %d feds"), bannon::ATLAS_TERRITORIES, FedCount);
}

void ABannonPromotionManager::MirrorAtlas()
{
	Territories.Reset();
	Territories.Reserve(bannon::ATLAS_TERRITORIES);
	for (int32 i = 1; i <= bannon::ATLAS_TERRITORIES; i++)
	{
		const bannon::AtlasTerritory& T = AtlasState.t[i];
		FBannonTerritory Terr;
		Terr.TerritoryID = i;
		Terr.TerritoryName = FString(UTF8_TO_TCHAR(bannon::atlasTerritoryName(i)));
		Terr.OwnerPromotionID = T.owner;
		Terr.OldOwnerPromotionID = T.oldOwner;
		Terr.Fans = T.fans;
		// LEGACY (lane W3b): the fans array IS the record, so the legacy
		// AttendanceRecord field mirrors Fans.
		Terr.AttendanceRecord = T.fans;
		Terr.LikeCode = T.like;
		Terr.DislikeCode = T.dislike;
		Terr.LikeName = LikeCodeName(T.like, true);
		Terr.DislikeName = LikeCodeName(T.dislike, false);
		Territories.Add(Terr);
	}
}

FString ABannonPromotionManager::LikeCodeName(int32 Code, bool bIsLike) const
{
	if (Code == 0) return TEXT("nothing");
	if (Code >= 1 && Code <= bannon::ATLAS_LIKE_TOPICS)
	{
		const char* Name = bannon::atlasLikeTopicName(Code, bIsLike);
		return Name ? FString(UTF8_TO_TCHAR(Name)) : TEXT("nothing");
	}
	if (Code < 0) return FString::Printf(TEXT("wrestler #%d"), -Code);
	if (Code > bannon::ATLAS_FED_LIKE_BASE)
	{
		FBannonPromotion Promo;
		if (FindPromotion(Code - bannon::ATLAS_FED_LIKE_BASE, Promo)) return Promo.Name;
		return FString::Printf(TEXT("fed #%d"), Code - bannon::ATLAS_FED_LIKE_BASE);
	}
	return TEXT("nothing");
}

int32 ABannonPromotionManager::GetTerritoryOwner(int32 TerritoryID) const
{
	if (TerritoryID < 1 || TerritoryID > bannon::ATLAS_TERRITORIES) return 0;
	return AtlasState.t[TerritoryID].owner;
}

bool ABannonPromotionManager::FindTerritory(int32 TerritoryID, FBannonTerritory& OutTerritory) const
{
	for (const FBannonTerritory& Terr : Territories)
	{
		if (Terr.TerritoryID == TerritoryID)
		{
			OutTerritory = Terr;
			return true;
		}
	}
	return false;
}

FString ABannonPromotionManager::TerritoryName(int32 TerritoryID) const
{
	if (TerritoryID < 1 || TerritoryID > bannon::ATLAS_TERRITORIES) return TEXT("Parts Unknown");
	return FString(UTF8_TO_TCHAR(bannon::atlasTerritoryName(TerritoryID)));
}

int32 ABannonPromotionManager::TerritoryShare(int32 PromotionID, bool bPercent) const
{
	return bannon::atlasTerritoryShare(AtlasState, PromotionID, bPercent);
}

bool ABannonPromotionManager::CanSeizeTerritory(int32 PromotionID, int32 TerritoryID) const
{
	return bannon::atlasCanSeize(AtlasState, PromotionID, TerritoryID);
}

bool ABannonPromotionManager::TrySeizeTerritoryByShow(int32 PromotionID, int32 TerritoryID, int32 ShowAttendance)
{
	if (bannon::atlasSeizeByShow(AtlasState, PromotionID, TerritoryID, ShowAttendance))
	{
		MirrorAtlas();
		UE_LOG(LogTemp, Log, TEXT("Territory seized: %s is now owned by promotion %d (show drew %d, beating the territory's fans)"),
			*TerritoryName(TerritoryID), PromotionID, ShowAttendance);
		return true;
	}
	return false;
}

bool ABannonPromotionManager::SeizeTerritoryByWar(int32 PromotionID, int32 TerritoryID)
{
	if (bannon::atlasSeizeByWar(AtlasState, PromotionID, TerritoryID))
	{
		MirrorAtlas();
		UE_LOG(LogTemp, Log, TEXT("Territory seized by war: %s is now owned by promotion %d"),
			*TerritoryName(TerritoryID), PromotionID);
		return true;
	}
	return false;
}

bool ABannonPromotionManager::NoteShowAttendance(int32 TerritoryID, int32 ShowAttendance)
{
	if (bannon::atlasNoteShowAttendance(AtlasState, TerritoryID, ShowAttendance))
	{
		MirrorAtlas();
		return true;
	}
	return false;
}

int32 ABannonPromotionManager::InvasionPromoForShow(int32 TerritoryID, int32 ShowType, int32 PrevShowType)
{
	if (TerritoryID < 1 || TerritoryID > bannon::ATLAS_TERRITORIES) return 0;
	const int32 Owner = GetTerritoryOwner(TerritoryID);
	const bool bForeign = Owner > 0 && Owner != PlayerPromotionID;
	FBannonPromotion MyPromo, OwnerPromo;
	const int32 MySize = FindPromotion(PlayerPromotionID, MyPromo) ? MyPromo.RosterIDs.Num() : 0;
	const int32 OwnerSize = FindPromotion(Owner, OwnerPromo) ? OwnerPromo.RosterIDs.Num() : 0;
	const int32 PromoId = bannon::weInvasionPromo(TerritoryID, ShowType, PrevShowType, bForeign,
		FMath::RandRange(0, 3), MySize, OwnerSize, FMath::RandRange(0, 1), FMath::RandRange(0, 12));
	if (PromoId != 0)
	{
		UE_LOG(LogTemp, Log, TEXT("Invasion promo %d fires for the show in %s"), PromoId, *TerritoryName(TerritoryID));
	}
	return PromoId;
}

int32 ABannonPromotionManager::AiExpandTerritories()
{
	// Native atlasAiExpand wants 1-indexed fed ratings. The RNG is seeded
	// from the date so a week's expansion replays deterministically.
	float Ratings[bannon::MAX_FEDS + 1] = { 0.f };
	for (const FBannonPromotion& Promo : Promotions)
	{
		if (Promo.PromotionID >= 1 && Promo.PromotionID <= bannon::MAX_FEDS)
		{
			Ratings[Promo.PromotionID] = Promo.Rating;
		}
	}
	int32 Seized = 0;
	for (const FBannonPromotion& Promo : Promotions)
	{
		if (Promo.PromotionID == PlayerPromotionID) continue;
		if (Promo.PromotionID < 1 || Promo.PromotionID > bannon::MAX_FEDS) continue;
		bannon::AtlasRand Rng;
		Rng.s = (uint32)(CurrentDate * 131 + Promo.PromotionID * 17 + 1);
		// No champion-popularity data yet (the registry carries no stats) —
		// the draw falls back to the rating-only path, as in InitializeAtlas.
		const int32 Took = bannon::atlasAiExpand(AtlasState, Promo.PromotionID, Promo.Rating,
			0.f, false, Ratings, Rng);
		if (Took > 0)
		{
			Seized++;
			UE_LOG(LogTemp, Log, TEXT("AI expansion: promotion %d seized %s"), Promo.PromotionID, *TerritoryName(Took));
		}
	}
	if (Seized > 0) MirrorAtlas();
	return Seized;
}

int32 ABannonPromotionManager::CourtCaseDenominatorForSeize(int32 OldOwnerPromotionID) const
{
	return bannon::atlasSeizeCourtCaseDenominator(AtlasState, OldOwnerPromotionID);
}

int32 ABannonPromotionManager::BestAttendanceSeed(int32 PromotionID) const
{
	return bannon::atlasBestAttendanceSeed(AtlasState, PromotionID);
}

float ABannonPromotionManager::ScoreShowCard(const FBannonShowCard& Card) const
{
	// Native scoreCard wants 1-indexed rating/time arrays.
	int32 Ratings[bannon::CARD_BIG + 1] = { 0 };
	int32 Times[bannon::CARD_BIG + 1] = { 0 };
	const int32 Count = FMath::Min(Card.Segments.Num(), bannon::CARD_BIG);
	for (int32 i = 0; i < Count; i++)
	{
		Ratings[i + 1] = Card.Segments[i].Rating;
		Times[i + 1] = Card.Segments[i].TimeMinutes;
	}
	return bannon::scoreCard(Ratings, Times, Card.CardSize);
}

FString ABannonPromotionManager::GetCardPositionLabel(int32 CardSize, int32 Slot, bool bTrainingFed) const
{
	return FString(UTF8_TO_TCHAR(bannon::cardPositionLabel(CardSize, Slot, bTrainingFed)));
}

bool ABannonPromotionManager::CanMainEvent(bool bIsChampion, float Popularity, float FedRating, float ChampPopularity, int32 Clause) const
{
	return bannon::canMainEvent(bIsChampion, Popularity, FedRating, ChampPopularity, Clause);
}

bool ABannonPromotionManager::CanOpenCard(int32 Slot, bool bIsSchoolTrainee) const
{
	return bannon::canOpenCard(Slot, bIsSchoolTrainee);
}

int32 ABannonPromotionManager::AttendanceForRating(float FedRating, int32 FedID) const
{
	return bannon::attendanceFromRating(FedRating, FedID);
}

int32 ABannonPromotionManager::PayrollOwed(int32 Salary, int32 Worked) const
{
	return bannon::payOwed(Salary, Worked);
}

int32 ABannonPromotionManager::HallOfFameScore(int32 Weeks, float WinPct, int32 Titles, float StatsAvg, int32 Wealth) const
{
	return bannon::hallOfFameScore(Weeks, WinPct, Titles, StatsAvg, Wealth);
}

FString ABannonPromotionManager::GetShowTypeName(EBannonShowType ShowType) const
{
	return FString(UTF8_TO_TCHAR(bannon::showTypeName(static_cast<int>(ShowType))));
}

FBannonMission ABannonPromotionManager::AssignMission(int32 MissionType, FName ClientID, int32 Target, int32 DeadlineDate)
{
	bannon::Mission Native;
	Native.type = MissionType;
	Native.client = 0;
	Native.target = Target;
	Native.deadlineDate = DeadlineDate;
	char Text[256];
	// atlasMissionText names the real territory for seize missions ("seize
	// Canada"); everything else delegates to the world mission text.
	bannon::atlasMissionText(Native, Text, sizeof(Text), nullptr);

	FBannonMission Mission;
	Mission.MissionType = MissionType;
	Mission.ClientID = ClientID;
	Mission.Target = Target;
	Mission.DeadlineDate = DeadlineDate;
	Mission.Description = FString(UTF8_TO_TCHAR(Text));
	Missions.Add(Mission);
	return Mission;
}

bool ABannonPromotionManager::IsMissionComplete(const FBannonMission& Mission) const
{
	return bannon::atlasMissionComplete(AtlasState, ToNativeMission(Mission), PlayerPromotionID);
}

bool ABannonPromotionManager::IsMissionExpired(const FBannonMission& Mission) const
{
	return Mission.DeadlineDate > 0 && CurrentDate > Mission.DeadlineDate;
}

bool ABannonPromotionManager::FindPromotion(int32 PromotionID, FBannonPromotion& OutPromotion) const
{
	for (const FBannonPromotion& Promo : Promotions)
	{
		if (Promo.PromotionID == PromotionID)
		{
			OutPromotion = Promo;
			return true;
		}
	}
	return false;
}

bool ABannonPromotionManager::FindRivalry(FName RivalA, FName RivalB, FBannonRivalry& OutRivalry) const
{
	for (const FBannonRivalry& Rivalry : Rivalries)
	{
		const bool bPair = (Rivalry.RivalAID == RivalA && Rivalry.RivalBID == RivalB) ||
			(Rivalry.RivalAID == RivalB && Rivalry.RivalBID == RivalA);
		if (bPair)
		{
			OutRivalry = Rivalry;
			return true;
		}
	}
	return false;
}
