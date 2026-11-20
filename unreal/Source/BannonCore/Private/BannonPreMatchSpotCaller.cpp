// Copyright BANNON.
#include "BannonPreMatchSpotCaller.h"

UBannonPreMatchSpotCaller::UBannonPreMatchSpotCaller()
{
	PrimaryComponentTick.bCanEverTick = false;   // the pool only moves when fed
}

void UBannonPreMatchSpotCaller::BeginPlay()
{
	Super::BeginPlay();
	// The match manager sets ShotCaller directly in its constructor; the auto-find
	// below is the fallback for a caller placed by Blueprint.
	if (!ShotCaller && GetOwner())
	{
		ShotCaller = GetOwner()->FindComponentByClass<UBannonShotCaller>();
	}
	if (ShotCaller)
	{
		ShotCaller->OnSpotCalled.AddDynamic(this, &UBannonPreMatchSpotCaller::OnSpotCalledHandler);
		ShotCaller->OnSpotCompleted.AddDynamic(this, &UBannonPreMatchSpotCaller::OnSpotCompletedHandler);
		ShotCaller->OnSpotBroken.AddDynamic(this, &UBannonPreMatchSpotCaller::OnSpotBrokenHandler);
	}
}

void UBannonPreMatchSpotCaller::BeginCallOut()
{
	Picks[0].Empty();
	Picks[1].Empty();
	Slots.Empty();
	MatchPoints = 0.0f;
	ActiveSlotIndex = -1;
	bCallOutOpen = true;
	bPicksConfirmed = false;
	OnCallOutBegun.Broadcast();
}

bool UBannonPreMatchSpotCaller::PickSetPiece(int32 PlayerIndex, FName SetPieceId)
{
	if (!bCallOutOpen || bPicksConfirmed || PlayerIndex < 0 || PlayerIndex > 1)
	{
		return false;
	}
	if (Picks[PlayerIndex].Num() >= SlotCount || Picks[PlayerIndex].Contains(SetPieceId))
	{
		return false;   // a side picks 3, no duplicates within a side
	}
	if (!FindSetPieceRow(SetPieceId))
	{
		return false;   // not in the catalog
	}
	Picks[PlayerIndex].Add(SetPieceId);
	return true;
}

TArray<FName> UBannonPreMatchSpotCaller::GetPicks(int32 PlayerIndex) const
{
	if (PlayerIndex < 0 || PlayerIndex > 1)
	{
		return TArray<FName>();
	}
	return Picks[PlayerIndex];
}

bool UBannonPreMatchSpotCaller::ConfirmPicks(const TArray<FName>& AgreedSetPieces)
{
	if (!bCallOutOpen || bPicksConfirmed || AgreedSetPieces.Num() != SlotCount)
	{
		return false;
	}
	// 3 distinct catalog pieces, or the call-out does not lock.
	TArray<FName> Seen;
	for (FName SetPieceId : AgreedSetPieces)
	{
		if (SetPieceId.IsNone() || Seen.Contains(SetPieceId) || !FindSetPieceRow(SetPieceId))
		{
			return false;
		}
		Seen.Add(SetPieceId);
	}
	Slots.Empty();
	for (FName SetPieceId : AgreedSetPieces)
	{
		const FBannonSetPieceRow* Row = FindSetPieceRow(SetPieceId);
		FBannonPreMatchSlot Slot;
		Slot.SetPieceId = SetPieceId;
		Slot.State = EBannonPreMatchSlotState::Pending;
		Slot.Threshold = Row->Cost;
		Slot.Placement = Row->Placement;
		Slots.Add(Slot);
	}
	bPicksConfirmed = true;
	bCallOutOpen = false;
	return true;
}

FBannonPreMatchSlot UBannonPreMatchSpotCaller::GetSlot(int32 Index) const
{
	if (!Slots.IsValidIndex(Index))
	{
		return FBannonPreMatchSlot();
	}
	return Slots[Index];
}

float UBannonPreMatchSpotCaller::GetThresholdForSlot(int32 Index) const
{
	if (!Slots.IsValidIndex(Index))
	{
		return 0.0f;
	}
	return Slots[Index].Threshold;
}

void UBannonPreMatchSpotCaller::ReportFlowEvent(float ImpactMult)
{
	AddMatchPoints(PointsPerFlowInput * FMath::Max(0.0f, ImpactMult));
}

void UBannonPreMatchSpotCaller::ReportWeaponHit()
{
	AddMatchPoints(PointsPerWeaponHit);
}

void UBannonPreMatchSpotCaller::ReportBigBump(float ImpactMult)
{
	AddMatchPoints(PointsPerBigBump * FMath::Max(0.0f, ImpactMult));
}

void UBannonPreMatchSpotCaller::AddMatchPoints(float Points)
{
	if (Points <= 0.0f)
	{
		return;
	}
	MatchPoints += Points;
	CheckUnlocks();
}

FName UBannonPreMatchSpotCaller::GetPreMatchTag()
{
	return FName(TEXT("Bannon.ShotCaller.PreMatchSpot"));
}

void UBannonPreMatchSpotCaller::ResetForMatch()
{
	Picks[0].Empty();
	Picks[1].Empty();
	Slots.Empty();
	MatchPoints = 0.0f;
	ActiveSlotIndex = -1;
	bCallOutOpen = false;
	bPicksConfirmed = false;
}

void UBannonPreMatchSpotCaller::CheckUnlocks()
{
	for (int32 i = 0; i < Slots.Num(); ++i)
	{
		FBannonPreMatchSlot& Slot = Slots[i];
		if (Slot.State != EBannonPreMatchSlotState::Pending || MatchPoints < Slot.Threshold)
		{
			continue;
		}
		const FBannonSetPieceRow* Row = FindSetPieceRow(Slot.SetPieceId);
		if (!Row)
		{
			continue;
		}
		// Unlock: spawn the props (Blueprint, during a camera cut), arm the slot,
		// and plan the set piece's steps into M5's planned-spot queue. The booking
		// flow starts the plan (StartNextPlannedSpot at the bell; planned completions
		// auto-advance) — this component plans, it does not start.
		Slot.State = EBannonPreMatchSlotState::Armed;
		SpawnSetPiece(Slot.SetPieceId, i, Slot.Placement);
		if (ShotCaller && Row->Steps.Num() > 0)
		{
			FBannonSpot Spot;
			Spot.Steps = Row->Steps;
			Spot.Caller = 0;
			Spot.WindowSec = 20.0f;
			ShotCaller->PlanSpot(Spot);
		}
		OnSlotUnlocked.Broadcast(i, Slot.SetPieceId);
	}
}

void UBannonPreMatchSpotCaller::OnSpotCalledHandler(const FBannonSpot& Spot)
{
	// A planned spot was called: when its steps match one of the armed set pieces'
	// steps, that slot's spot is the one running. (The Shot Caller runs one spot at
	// a time, so a completion or break after this belongs to the active slot.)
	if (!Spot.bPlanned)
	{
		return;
	}
	for (int32 i = 0; i < Slots.Num(); ++i)
	{
		if (Slots[i].State != EBannonPreMatchSlotState::Armed)
		{
			continue;
		}
		const FBannonSetPieceRow* Row = FindSetPieceRow(Slots[i].SetPieceId);
		if (Row && StepsMatch(Spot, *Row))
		{
			ActiveSlotIndex = i;
			return;
		}
	}
}

void UBannonPreMatchSpotCaller::OnSpotCompletedHandler(float HeatGained, float /*Multiplier*/)
{
	if (!Slots.IsValidIndex(ActiveSlotIndex) ||
		Slots[ActiveSlotIndex].State != EBannonPreMatchSlotState::Armed)
	{
		return;   // the completed spot was not a set piece's spot
	}
	const FBannonSetPieceRow* Row = FindSetPieceRow(Slots[ActiveSlotIndex].SetPieceId);
	const float Heat = HeatGained + (Row ? Row->HeatBonus : 0.0f);
	Slots[ActiveSlotIndex].State = EBannonPreMatchSlotState::Hit;
	OnSetPieceHit.Broadcast(ActiveSlotIndex, Slots[ActiveSlotIndex].SetPieceId, Heat);
	ActiveSlotIndex = -1;
}

void UBannonPreMatchSpotCaller::OnSpotBrokenHandler(float /*Chaos*/)
{
	if (!Slots.IsValidIndex(ActiveSlotIndex) ||
		Slots[ActiveSlotIndex].State != EBannonPreMatchSlotState::Armed)
	{
		return;   // the broken spot was not a set piece's spot
	}
	Slots[ActiveSlotIndex].State = EBannonPreMatchSlotState::Missed;
	OnSetPieceMissed.Broadcast(ActiveSlotIndex, Slots[ActiveSlotIndex].SetPieceId);
	ActiveSlotIndex = -1;
}

const FBannonSetPieceRow* UBannonPreMatchSpotCaller::FindSetPieceRow(FName SetPieceId) const
{
	if (!SetPieceTable || SetPieceId.IsNone())
	{
		return nullptr;
	}
	return SetPieceTable->FindRow<FBannonSetPieceRow>(SetPieceId, TEXT("FindSetPieceRow"));
}

bool UBannonPreMatchSpotCaller::StepsMatch(const FBannonSpot& Spot, const FBannonSetPieceRow& Row)
{
	if (Spot.Steps.Num() != Row.Steps.Num())
	{
		return false;
	}
	for (int32 i = 0; i < Spot.Steps.Num(); ++i)
	{
		if (Spot.Steps[i].Kind != Row.Steps[i].Kind ||
			Spot.Steps[i].Zone != Row.Steps[i].Zone ||
			Spot.Steps[i].MoveId != Row.Steps[i].MoveId)
		{
			return false;
		}
	}
	return true;
}
