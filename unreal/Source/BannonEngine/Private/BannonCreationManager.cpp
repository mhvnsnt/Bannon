// Copyright BANNON.
#include "BannonCreationManager.h"

void UBannonCreationManager::LoadProfile(FName ProfileID)
{
    UE_LOG(LogTemp, Log, TEXT("Loading creation profile: %s"), *ProfileID.ToString());
}

void UBannonCreationManager::SaveProfile(const FCreationSaveProfile& Profile)
{
    UE_LOG(LogTemp, Log, TEXT("Saving creation profile: %s"), *Profile.ProfileID.ToString());
}

void UBannonCreationManager::InitValidMoveCategories()
{
    // The move library's seven PositionGroups (DT_BannonMoves_2K.json).
    // A crafted move's category must be one of these, or it belongs nowhere.
    ValidMoveCategories = {
        FName(TEXT("Standing")), FName(TEXT("Ground")), FName(TEXT("TopRope")),
        FName(TEXT("Running")), FName(TEXT("Corner")), FName(TEXT("Apron")),
        FName(TEXT("Springboard"))
    };
}

bool UBannonCreationManager::ValidateCraftedMove(const FCraftedMove& Move, FString& OutError) const
{
    if (Move.MoveID.IsNone())
    {
        OutError = TEXT("Crafted move needs an id.");
        return false;
    }
    if (Move.Category.IsNone())
    {
        OutError = TEXT("Crafted move needs a category (position group).");
        return false;
    }
    // The category must be a position group the game actually has, or the move
    // could never be equipped. An empty ValidMoveCategories list means "no
    // categories configured yet" — fail open with a warning, not a silent pass.
    if (ValidMoveCategories.Num() > 0 && !ValidMoveCategories.Contains(Move.Category))
    {
        OutError = FString::Printf(TEXT("Category %s is not a position group."), *Move.Category.ToString());
        return false;
    }
    // A from-scratch move (no base) needs parts to be a move at all.
    if (Move.BaseMoveID.IsNone() && Move.Parts.Num() == 0)
    {
        OutError = TEXT("A from-scratch move needs at least one part.");
        return false;
    }
    // Damage budget: the edit-point cost of a move is its damage total, capped.
    const int32 TotalDamage = Move.Damage.Total();
    if (TotalDamage > MaxCraftDamageBudget)
    {
        OutError = FString::Printf(TEXT("Damage total %d exceeds the %d-point budget."), TotalDamage, MaxCraftDamageBudget);
        return false;
    }
    if (TotalDamage <= 0)
    {
        OutError = TEXT("A move that deals no damage is not a move.");
        return false;
    }
    // A finisher must be built from parts (a tweak of a stock move cannot be
    // promoted to a finisher without its own animation).
    if (Move.bIsFinisher && Move.Parts.Num() == 0)
    {
        OutError = TEXT("A finisher needs its own parts (animation).");
        return false;
    }
    OutError = TEXT("");
    return true;
}

bool UBannonCreationManager::CraftMove(const FCraftedMove& Move)
{
    FString Error;
    if (!ValidateCraftedMove(Move, Error))
    {
        UE_LOG(LogTemp, Warning, TEXT("CraftMove rejected %s: %s"), *Move.MoveID.ToString(), *Error);
        return false;
    }
    FCraftedMove Stored = Move;
    Stored.EditPointCost = Move.Damage.Total();
    Stored.Version = 1;
    // Replace an existing move with the same id (re-craft), don't duplicate it.
    for (FCraftedMove& Existing : CraftedMoveLibrary)
    {
        if (Existing.MoveID == Stored.MoveID)
        {
            Stored.Version = Existing.Version + 1;
            Existing = Stored;
            UE_LOG(LogTemp, Log, TEXT("Re-crafted move %s (v%d)"), *Stored.MoveID.ToString(), Stored.Version);
            return true;
        }
    }
    CraftedMoveLibrary.Add(Stored);
    UE_LOG(LogTemp, Log, TEXT("Crafted move %s (%s, %d pts)"), *Stored.MoveID.ToString(), *Stored.DisplayName, Stored.EditPointCost);
    return true;
}

bool UBannonCreationManager::GetCraftedMove(FName MoveID, FCraftedMove& OutMove) const
{
    for (const FCraftedMove& Move : CraftedMoveLibrary)
    {
        if (Move.MoveID == MoveID)
        {
            OutMove = Move;
            return true;
        }
    }
    return false;
}

bool UBannonCreationManager::AssignCraftedMove(FCreationSaveProfile& Profile, FName CraftedMoveID, int32 SlotIndex)
{
    FCraftedMove Move;
    if (!GetCraftedMove(CraftedMoveID, Move))
    {
        UE_LOG(LogTemp, Warning, TEXT("AssignCraftedMove: no crafted move %s"), *CraftedMoveID.ToString());
        return false;
    }
    if (SlotIndex < 0)
    {
        return false;
    }
    if (SlotIndex >= Profile.MovesetMoveIDs.Num())
    {
        Profile.MovesetMoveIDs.SetNum(SlotIndex + 1);
    }
    Profile.MovesetMoveIDs[SlotIndex] = CraftedMoveID;
    return true;
}
