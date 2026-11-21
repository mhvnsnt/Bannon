// Copyright BANNON.
#include "BannonPromotionManager.h"
#include "bannon_mdickie_world.h"

void ABannonPromotionManager::BookMatch(ABannonFighterCharacter* F1, ABannonFighterCharacter* F2, FName MatchType)
{
	// NOTE (Lane B fix): the old body read F1->StrikeMass, but StrikeMass lives on
	// ABannonFighter (BannonCore), not on ABannonFighterCharacter — it could not
	// compile. The booking rating now comes from the promotion's own drawing power:
	// the player's fed rating, lifted for title matches and PPVs.
	if (F1 && F2)
	{
		float Rating = 50.f;
		FBannonPromotion Promo;
		if (FindPromotion(PlayerPromotionID, Promo))
		{
			Rating = Promo.Rating;
		}
		if (MatchType == "TitleMatch") Rating *= 1.5f;
		if (MatchType == "PPV") Rating *= 1.25f;
		UE_LOG(LogTemp, Log, TEXT("Booked match: %s vs %s. MatchType: %s. Rating: %f"), *F1->GetName(), *F2->GetName(), *MatchType.ToString(), Rating);
	}
}

void ABannonPromotionManager::GenerateSeasonSchedule(int32 PromotionID)
{
	// A 48-week season for one promotion: weekly TV, a PPV every 4th week, a
	// tournament every 12th week. TV cards run 6 segments, PPVs 10. Attendance is
	// priced off the promotion's rating (native attendance curve). Rival feds'
	// calendars are simulated, not stored — this manager holds the player's fed.
	FBannonPromotion Promo;
	const bool bFound = FindPromotion(PromotionID, Promo);
	const float FedRating = bFound ? Promo.Rating : 40.f;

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
	bannon::missionText(Native, Text, sizeof(Text), nullptr);

	FBannonMission Mission;
	Mission.MissionType = MissionType;
	Mission.ClientID = ClientID;
	Mission.Target = Target;
	Mission.DeadlineDate = DeadlineDate;
	Mission.Description = FString(UTF8_TO_TCHAR(Text));
	Missions.Add(Mission);
	return Mission;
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
