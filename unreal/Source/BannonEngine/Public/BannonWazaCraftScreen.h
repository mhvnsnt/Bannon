// Copyright BANNON.
// The WazaCraft creation screen: build a move from parts, validate it, save
// it, equip it, preview it.
//
// The screen is the FLOW, not the layout: a Blueprint widget (WBP_WazaCraft)
// provides the buttons and lists and binds them to these functions. The flow
// is: BeginNewMove (or LoadExampleMove) -> AddPartToMove x N -> SetMoveDamage
// -> ValidateCurrentMove -> SaveCurrentMove -> EquipCraftedMoveToProfile.
// PreviewCurrentMove plays the draft on a preview fighter through
// UBannonCraftedMovePlayer. Every step reaches the creation manager's real
// CraftMove/ValidateCraftedMove/AssignCraftedMove — nothing here is a stub.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once
#include "CoreMinimal.h"
#include "Blueprint/UserWidget.h"
#include "BannonCreationManager.h"
#include "BannonWazaCraftPartCatalog.h"
#include "BannonWazaCraftScreen.generated.h"

DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonOnCraftedMoveSaved, FName, MoveID);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonOnCraftValidationFailed, FString, Error);

UCLASS()
class BANNONENGINE_API UBannonWazaCraftScreen : public UUserWidget
{
	GENERATED_BODY()
public:
	// The creation manager (created when null; its ValidMoveCategories are
	// initialised here on construct).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
	UBannonCreationManager* CreationManager = nullptr;

	// The part catalog (created when null).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
	UBannonWazaCraftPartCatalog* PartCatalog = nullptr;

	// The move currently being built. Valid only when bHasDraft is true.
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Craft")
	FCraftedMove CurrentMove;

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Craft")
	bool bHasDraft = false;

	// The profile the saved move belongs to (its CraftedMoves + moveset).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
	FCreationSaveProfile EditingProfile;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Craft")
	FBannonOnCraftedMoveSaved OnMoveSaved;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Craft")
	FBannonOnCraftValidationFailed OnValidationFailed;

	virtual void NativeConstruct() override;

	// Start a fresh draft: id, display name, position-group category.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	void BeginNewMove(FName MoveID, const FString& DisplayName, FName Category);

	// Load one of the catalog's example moves as the draft (0-2).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool LoadExampleMove(int32 ExampleIndex);

	// Append a catalog part to the draft. False when the part id is unknown
	// or there is no draft.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool AddPartToMove(FName PartID);

	// Remove a part from the draft by index.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool RemovePartFromMove(int32 Index);

	// Move a part to a new position in the draft's order.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool MovePart(int32 Index, int32 NewIndex);

	// Set the draft's damage split (the edit-point cost is the total).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	void SetMoveDamage(int32 Stamina, int32 Spirit, int32 Breath, int32 Neck, int32 Arm, int32 Back, int32 Leg);

	// Finisher/signature flags + the stock move this tweaks (None = from scratch).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	void SetMoveFlags(bool bIsFinisher, bool bIsSignature, FName BaseMoveID);

	// Total seconds the draft takes to play (sum of part durations).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	float GetDraftDuration() const;

	// Validate the draft without saving it. False + a plain-language reason
	// when the recipe cannot work.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool ValidateCurrentMove(UPARAM(ref) FString& OutError) const;

	// Validate + store the draft in the manager's library and on the editing
	// profile. False when invalid (fires OnValidationFailed with the reason).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool SaveCurrentMove();

	// Equip a crafted move into the editing profile's moveset at a slot index.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool EquipCraftedMoveToProfile(FName CraftedMoveID, int32 SlotIndex);

	// Play the draft on a preview actor (a fighter in the creation room).
	// Adds a UBannonCraftedMovePlayer to the actor when it has none.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool PreviewCurrentMove(AActor* PreviewActor);
};
