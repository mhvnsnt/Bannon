// Copyright BANNON.
// WazaCraft part catalog: the building blocks a crafted move is made of.
//
// The catalog is DATA, generated from tools/wazacraft/gen_wazacraft_catalog.py
// (the generator validates every part — unique ids, SourceMoveID exists in
// DT_BannonMoves_2K.json, impact timing inside the part's duration — and emits
// both the .cpp below and the JSON mirror at assets/data/wazacraft/
// parts_catalog.json). Do not hand-edit the generated .cpp; change the spec
// and re-run the generator.
//
// Part taxonomy follows Fire Pro Move Craft's part states (WrestlerAnmData_Craft):
// each part has a start state, an end state, and an impact point. The parts
// themselves come from Bannon's own 175-move library — SourceMoveID names the
// stock move the part's animation comes from.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once
#include "CoreMinimal.h"
#include "BannonCreationSaveProfile.h"
#include "BannonWazaCraftPartCatalog.generated.h"

UCLASS()
class BANNONENGINE_API UBannonWazaCraftPartCatalog : public UObject
{
	GENERATED_BODY()
public:
	// The catalogued parts. Editable in the editor; the built-in entries are
	// the default when nothing is configured.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft")
	TArray<FMoveCraftPart> Parts;

	UBannonWazaCraftPartCatalog();

	// The built-in catalog (44 parts), independent of any configured instance.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	static TArray<FMoveCraftPart> GetDefaultParts();

	// Three example crafted moves built from the catalog (a finisher, a
	// signature, a top-rope move) — the screen's "try one" presets.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	static TArray<FCraftedMove> GetExampleMoves();

	// Look a part up by id.
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool FindPart(FName PartID, UPARAM(ref) FMoveCraftPart& OutPart) const;

	// All parts of one type (Setup, Strike, Throw, Hold, Aerial, Transition,
	// Impact).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	TArray<FMoveCraftPart> PartsOfType(FName PartType) const;
};
