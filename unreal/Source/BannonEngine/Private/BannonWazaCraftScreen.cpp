// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonWazaCraftScreen.h"
#include "BannonCraftedMovePlayer.h"

void UBannonWazaCraftScreen::NativeConstruct()
{
	Super::NativeConstruct();
	if (!CreationManager)
	{
		CreationManager = NewObject<UBannonCreationManager>(this);
	}
	CreationManager->InitValidMoveCategories();
	if (!PartCatalog)
	{
		PartCatalog = NewObject<UBannonWazaCraftPartCatalog>(this);
	}
}

void UBannonWazaCraftScreen::BeginNewMove(FName MoveID, const FString& DisplayName, FName Category)
{
	CurrentMove = FCraftedMove();
	CurrentMove.MoveID = MoveID;
	CurrentMove.DisplayName = DisplayName;
	CurrentMove.Category = Category;
	bHasDraft = true;
}

bool UBannonWazaCraftScreen::LoadExampleMove(int32 ExampleIndex)
{
	const TArray<FCraftedMove> Examples = UBannonWazaCraftPartCatalog::GetExampleMoves();
	if (!Examples.IsValidIndex(ExampleIndex)) return false;
	CurrentMove = Examples[ExampleIndex];
	bHasDraft = true;
	return true;
}

bool UBannonWazaCraftScreen::AddPartToMove(FName PartID)
{
	if (!bHasDraft || !PartCatalog) return false;
	FMoveCraftPart Part;
	if (!PartCatalog->FindPart(PartID, Part)) return false;
	CurrentMove.Parts.Add(Part);
	return true;
}

bool UBannonWazaCraftScreen::RemovePartFromMove(int32 Index)
{
	if (!bHasDraft || !CurrentMove.Parts.IsValidIndex(Index)) return false;
	CurrentMove.Parts.RemoveAt(Index);
	return true;
}

bool UBannonWazaCraftScreen::MovePart(int32 Index, int32 NewIndex)
{
	if (!bHasDraft) return false;
	if (!CurrentMove.Parts.IsValidIndex(Index) || !CurrentMove.Parts.IsValidIndex(NewIndex)) return false;
	if (Index == NewIndex) return true;
	FMoveCraftPart Part = CurrentMove.Parts[Index];
	CurrentMove.Parts.RemoveAt(Index);
	CurrentMove.Parts.Insert(Part, NewIndex);
	return true;
}

void UBannonWazaCraftScreen::SetMoveDamage(int32 Stamina, int32 Spirit, int32 Breath, int32 Neck, int32 Arm, int32 Back, int32 Leg)
{
	if (!bHasDraft) return;
	CurrentMove.Damage.Stamina = Stamina;
	CurrentMove.Damage.Spirit = Spirit;
	CurrentMove.Damage.Breath = Breath;
	CurrentMove.Damage.Neck = Neck;
	CurrentMove.Damage.Arm = Arm;
	CurrentMove.Damage.Back = Back;
	CurrentMove.Damage.Leg = Leg;
}

void UBannonWazaCraftScreen::SetMoveFlags(bool bIsFinisher, bool bIsSignature, FName BaseMoveID)
{
	if (!bHasDraft) return;
	CurrentMove.bIsFinisher = bIsFinisher;
	CurrentMove.bIsSignature = bIsSignature;
	CurrentMove.BaseMoveID = BaseMoveID;
}

float UBannonWazaCraftScreen::GetDraftDuration() const
{
	if (!bHasDraft) return 0.0f;
	float Total = 0.0f;
	for (const FMoveCraftPart& Part : CurrentMove.Parts) Total += Part.DurationSec;
	return Total;
}

bool UBannonWazaCraftScreen::ValidateCurrentMove(FString& OutError) const
{
	if (!bHasDraft)
	{
		OutError = TEXT("No move is being built.");
		return false;
	}
	if (!CreationManager)
	{
		OutError = TEXT("No creation manager.");
		return false;
	}
	return CreationManager->ValidateCraftedMove(CurrentMove, OutError);
}

bool UBannonWazaCraftScreen::SaveCurrentMove()
{
	FString Error;
	if (!ValidateCurrentMove(Error))
	{
		OnValidationFailed.Broadcast(Error);
		return false;
	}
	if (!CreationManager->CraftMove(CurrentMove))
	{
		OnValidationFailed.Broadcast(TEXT("The move could not be stored."));
		return false;
	}
	// The profile owns its crafted moves too (shareable as a recipe).
	bool bReplaced = false;
	for (FCraftedMove& Existing : EditingProfile.CraftedMoves)
	{
		if (Existing.MoveID == CurrentMove.MoveID)
		{
			Existing = CurrentMove;
			bReplaced = true;
			break;
		}
	}
	if (!bReplaced) EditingProfile.CraftedMoves.Add(CurrentMove);
	OnMoveSaved.Broadcast(CurrentMove.MoveID);
	return true;
}

bool UBannonWazaCraftScreen::EquipCraftedMoveToProfile(FName CraftedMoveID, int32 SlotIndex)
{
	if (!CreationManager) return false;
	return CreationManager->AssignCraftedMove(EditingProfile, CraftedMoveID, SlotIndex);
}

bool UBannonWazaCraftScreen::PreviewCurrentMove(AActor* PreviewActor)
{
	if (!bHasDraft || !PreviewActor) return false;
	UBannonCraftedMovePlayer* Player = PreviewActor->FindComponentByClass<UBannonCraftedMovePlayer>();
	if (!Player)
	{
		Player = NewObject<UBannonCraftedMovePlayer>(PreviewActor);
		Player->RegisterComponent();
	}
	return Player->PlayCraftedMove(CurrentMove);
}
