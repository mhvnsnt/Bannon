// Copyright BANNON.
#pragma once
#include "CoreMinimal.h"
#include "BannonCreationSaveProfile.h"
#include "BannonCreationManager.generated.h"

// Creation suite manager: profiles + WazaCraft move crafting.
//
// Move Craft (Fire Pro's "Move Craft" DLC idea, rebuilt for Bannon): a crafted
// move tweaks a stock move or is built from scratch out of parts. CraftMove
// validates the recipe before it is stored — a move whose category matches no
// moveset slot, whose damage budget is blown, or whose parts are empty is
// rejected with a reason, never silently stored broken. See
// docs/MDICKIE_UE_MAP.md §WazaCraft.
UCLASS()
class BANNONENGINE_API UBannonCreationManager : public UObject
{
    GENERATED_BODY()
public:
    UFUNCTION(BlueprintCallable, Category="Bannon|Creation")
    void LoadProfile(FName ProfileID);

    UFUNCTION(BlueprintCallable, Category="Bannon|Creation")
    void SaveProfile(const FCreationSaveProfile& Profile);

    // --- WazaCraft (move crafting) ---
    // Position groups a crafted move may belong to. A category outside this
    // list cannot be equipped, so CraftMove rejects it. Populated by
    // InitValidMoveCategories from the move library's seven PositionGroups.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
    TArray<FName> ValidMoveCategories;

    // Fill ValidMoveCategories with the move library's position groups
    // (Standing, Ground, TopRope, Running, Corner, Apron, Springboard).
    // Called by the WazaCraft screen on construct; safe to call again.
    UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
    void InitValidMoveCategories();

    // Max total damage points (stamina+spirit+breath+body parts) one crafted
    // move may carry. The edit-point cost of a move IS its damage total.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
    int32 MaxCraftDamageBudget = 100;

    // All crafted moves stored on this manager (shared library, not per-profile).
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Craft")
    TArray<FCraftedMove> CraftedMoveLibrary;

    // Validate a crafted move without storing it. Returns false + a plain-language
    // reason when the recipe cannot work.
    UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
    bool ValidateCraftedMove(const FCraftedMove& Move, UPARAM(ref) FString& OutError) const;

    // Validate + store a crafted move in the library. Returns false when invalid.
    UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
    bool CraftMove(const FCraftedMove& Move);

    // Look a crafted move up by id.
    UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
    bool GetCraftedMove(FName MoveID, UPARAM(ref) FCraftedMove& OutMove) const;

    // Equip a crafted move into a profile's moveset at a slot index.
    UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
    bool AssignCraftedMove(UPARAM(ref) FCreationSaveProfile& Profile, FName CraftedMoveID, int32 SlotIndex);
};
