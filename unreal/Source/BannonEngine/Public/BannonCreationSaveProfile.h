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
//
// The state names follow Fire Pro Move Craft's part states (WrestlerAnmData_Craft):
// StartState is where the wrestlers must be for the part to begin (NORMAL,
// GET_BACK, LOSSBACK, GO_ROUT, GET_MOUNT, GET_GABURI, GET_BACKMT, GO_APRON,
// GO_POST, USE_BREATH, CNG_GIVEUP, DOKUHIT, ...); EndState is where the part
// leaves them (PIYO, DOWN, DOWN_CHK, CN_RUN, AUTORUN, ...). The player
// (UBannonCraftedMovePlayer) does not enforce state chaining yet — the states
// are recorded so the chain can be validated when the combat executor lands.
// bIsImpact marks the part where the damage lands; HitTimeSec is when inside
// the part (0 = the part's start); DamageSharePct is this part's share of the
// move's damage (0-100, shares across a move should sum to ~100).
// SourceMoveID names the stock move (DT_BannonMoves_2K) this part's animation
// comes from — the base-move pool for parts is Bannon's own 175-move library.
USTRUCT(BlueprintType)
struct FMoveCraftPart
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName PartID;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName PartType;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") TSoftObjectPtr<UAnimMontage> PartMontage;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") float DurationSec = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName StartState;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName EndState;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") bool bIsImpact = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") float HitTimeSec = 0.f;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft", meta=(ClampMin="0", ClampMax="100")) int32 DamageSharePct = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Craft") FName SourceMoveID;
};

// A player-crafted move. BaseMoveID names the stock move this was tweaked from;
// empty (None) means built from scratch. Category is the position group it
// belongs to — one of the move library's seven PositionGroups (Standing,
// Ground, TopRope, Running, Corner, Apron, Springboard); see
// UBannonCreationManager::InitValidMoveCategories.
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
