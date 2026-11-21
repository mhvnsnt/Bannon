// Copyright BANNON.
// Creation-suite save profile: what a created wrestler IS, as data.
//
// NOTE (Lane B): this header was MISSING — BannonCreationManager.h included it
// and BannonCreationManager.cpp used FCreationSaveProfile::ProfileID, but the
// file existed nowhere in the tree, so the module could not compile. This file
// restores it, and carries the WazaCraft move-craft data with it.
//
// The profile is a RECIPE, not a 3D file (docs/DNA_SCHEMA.md): a base body +
// a DNA payload + attire parts + a moveset. A crafted move is the Fire Pro
// "Move Craft" idea rebuilt for Bannon: tweak an existing move or build one
// from scratch out of parts, with the damage split the move deals (stamina /
// spirit / breath + per-body-part damage). See docs/MDICKIE_UE_MAP.md §WazaCraft.
#pragma once
#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "Animation/AnimMontage.h"
#include "BannonCreationSaveProfile.generated.h"

// How a move hurts: the three pools plus per-body-part damage.
// (Fire Pro Move Craft's documented damage split, Bannon's own fields.)
USTRUCT(BlueprintType)
struct FMoveCraftDamage
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Stamina = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Spirit = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Breath = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Neck = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Arm = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Back = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Leg = 0;

	// Total damage budget spent by this move (edit-point cost basis).
	int32 Total() const { return Stamina + Spirit + Breath + Neck + Arm + Back + Leg; }
};

// One building block of a crafted move: a lift, a throw, a strike, a hold, a
// transition. Parts chain in order; the move plays them back to back.
USTRUCT(BlueprintType)
struct FMoveCraftPart
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName PartID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName PartType;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") TSoftObjectPtr<UAnimMontage> PartMontage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") float DurationSec = 0.f;
};

// A player-crafted move. BaseMoveID names the stock move this was tweaked from;
// empty (None) means built from scratch. Category is the position group it
// belongs to (FrontGrapple_SML, BackGrapple, GroundFaceUp, ...) and must match a
// slot in the moveset library or the move cannot be equipped.
USTRUCT(BlueprintType)
struct FCraftedMove
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName MoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FString DisplayName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName BaseMoveID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName Category;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName AttackParam;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName DefenseParam;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FMoveCraftDamage Damage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") TArray<FMoveCraftPart> Parts;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") bool bIsFinisher = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") bool bIsSignature = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 EditPointCost = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FString Author;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") int32 Version = 1;
};

// The full save profile for one created wrestler.
USTRUCT(BlueprintType)
struct FCreationSaveProfile
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FName ProfileID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FString CharacterName;
	// Base body key: a MDickie base (MONSTER, POWERHOUSE, ...) or "PROCEDURAL".
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FName BaseBody = FName(TEXT("PROCEDURAL"));
	// DNA recipe JSON (docs/DNA_SCHEMA.md): morphs + boneScale + spec.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FString DnaJson;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") TArray<FName> AttirePartIDs;
	// Equipped moveset: move ids by slot (stock moves + crafted moves).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") TArray<FName> MovesetMoveIDs;
	// Moves this profile crafted (owned by the profile, shareable as a recipe).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") TArray<FCraftedMove> CraftedMoves;
	// CPU logic profile id (UBannonCpuLogic data asset) driving this wrestler.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FName CpuLogicProfileID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FName EntranceID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Creation") FName ArenaID;
};
