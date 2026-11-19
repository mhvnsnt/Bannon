// Copyright BANNON.
#pragma once
#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonMoveData.h"
#include "BannonMovesetLibraryAsset.generated.h"

// UMovesetLibraryAsset — one move as an Unreal data asset.
//
// EXTENDED 2026-11-19 (Lane A, owner-requested 2K integration): the original
// fields below are untouched. The new fields mirror FBannonMoveRow
// (BannonMoveData.h) and the web UMovesetLibraryAsset in src/data/schemas.ts,
// so a data-table row can fill an asset without losing anything —
// FillFromRow does exactly that. The asset is the editor-authored,
// per-move override shape; the DataTable is the bulk catalogue. Both shapes
// carry the same fields, so a move can live in either without a rewrite.
//
// The AKI fields (AnimId, SpiritGain, limb damage, ...) are the link to the
// No Mercy / VPW2 / King of Colosseum 2 move tables — see BannonMoveData.h.
UCLASS(BlueprintType)
class BANNONENGINE_API UMovesetLibraryAsset : public UPrimaryDataAsset
{
    GENERATED_BODY()
public:
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName MoveID;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName PositionGroup;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName MoveClass;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<UAnimMontage> MoveMontage;

    // 2K26 Upgrade Fields
    UPROPERTY(EditAnywhere, BlueprintReadOnly) float StunContribution;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) bool bIsChainWrestlingTrigger;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName DamageType; // e.g. Impact, Submission, Grapple
    UPROPERTY(EditAnywhere, BlueprintReadOnly) float StaminaCost;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 RequiredTechnicalSkill;

    // --- 2K catalogue fields (mirrors the web UMovesetLibraryAsset) ---
    /** The move's real name ("Deadlift German"). MoveID is the slug of this. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString DisplayName;
    /** How hard the move hits (0-100). -1 = not a damage move. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 Power = -1;
    /** Which fighting styles favour this move. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TArray<FName> Styles;
    /** The real engine key this move routes through (e.g. BACK_SUPLEX). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName EngineKey;
    /** Which engine system routes this move. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonEngineKind EngineKind = EBannonEngineKind::Strike;
    /** The raw catalogue `from` position (STANDING_FRONT, CORNER, TOP_ROPE...). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName FromPosition;
    /** Plain-language note from the catalogue, when it has one. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString Description;
    /** A rule-breaking move (low blow, eye rake) — the referee may catch you. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) bool bDirty = false;
    /** A flashy, crowd-pleasing move. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) bool bShowmanship = false;
    /** For taunts: who the taunt is aimed at. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonTauntKind TauntKind = EBannonTauntKind::None;
    /** For submissions: which body part the hold attacks. */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FName Limb;

    // --- State gating (mirrors the web schema) ---
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonOpponentState RequiredOpponentState = EBannonOpponentState::Any;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonFacing RequiredFacing = EBannonFacing::Any;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonLocation RequiredLocation = EBannonLocation::Any;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonDirectionalVariant DirectionalVariant = EBannonDirectionalVariant::Any;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonUnlockState UnlockState = EBannonUnlockState::Unlocked;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TSoftObjectPtr<UTexture2D> PreviewThumbnail;
    /** The web build's montage reference name ("anim_deadlift_german"). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString AnimRefName;

    // --- Source (which game this move came from) ---
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonMoveSource SourceGame = EBannonMoveSource::TwoKLibrary;
    /** The move's id in its source game (the AKI master_move_id). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString SourceMoveId;

    // --- AKI fields (No Mercy / VPW2 / KoC2 rows only) ---
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 AnimId = -1;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString AnimFileId;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) EBannonAnimConfidence AnimConfidence = EBannonAnimConfidence::None;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 DamageIndex = -1;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 SpiritGain = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 SpiritDrain = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 BloodChance = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 KOChance = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 HeadDamage = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 BodyDamage = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 ArmDamage = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 LegDamage = 0;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) int32 MoveType = -1;
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString AkiMenuLabel;

    /** Soft path to the Contextual Animation scene asset for this move's
     * two-actor grapple presentation (see docs/UE_GRAPPLE_CONTEXTUAL_ANIMATION.md). */
    UPROPERTY(EditAnywhere, BlueprintReadOnly) FString GrappleScenePath;

    /** Fill every field from a data-table row, so an asset and a row are
     * interchangeable. Call this in the editor (or from a data-build
     * Blueprint) when minting per-move assets out of the catalogue. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Moveset")
    void FillFromRow(const FBannonMoveRow& Row);
};
