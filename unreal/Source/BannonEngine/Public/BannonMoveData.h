// Copyright BANNON.
// Bannon move + moveset data schema — the Unreal side of the 2K moveset
// system and the AKI-family (No Mercy / VPW2 / King of Colosseum 2) move
// tables, in one row shape.
//
// WHERE THE DATA COMES FROM (nothing here is re-authored by hand):
//   * The 2K library — unreal/Content/Bannon/Data/DT_BannonMoves_2K.json,
//     generated from assets/moves/bannon_move_library.json (the web build's
//     175-move catalogue + 6 position entries = 181 rows) by
//     unreal/Tools/convert_moveset_to_ue.py. The converter replicates
//     src/data/moveLibrary.ts exactly, so the UE table and the web library
//     are the same data in two shapes.
//   * The slots, paybacks and default moveset — DT_BannonMovesetSlots_2K.json
//     (108 slots), DT_BannonPaybacks_2K.json (19 paybacks) and
//     DefaultMoveset_2K.json, parsed out of src/data/moveset2k.ts by the
//     same converter.
//   * AKI-family tables — DT_BannonMoves_AKI.json, same row shape, generated
//     from a moves-enriched.json (the No Mercy lane's move-table format:
//     moves.json + move-damage.json joined). VPW2 arrives in this shape
//     from Lane D; King of Colosseum 2 tables use the same columns.
//     A move's SourceGame says which game it came from, and SourceMoveId
//     keeps its original id (the AKI master_move_id), so a table can be
//     re-imported without losing its link to the source.
//
// HOW THE ROWS ARE USED: a move row is DATA, not a clip. Bannon's engine
// drives moves through physics (the native laws + resolveGrapPos-style
// routing via EngineKind/EngineKey), not canned montages — MoveMontage is
// a display/legacy field only, exactly as in the web schema. The AKI
// AnimId/AnimFileId fields are the link to the AKI animation bank for the
// retarget lane; they do not change how the move plays.
//
// The DataTable JSON files import in the editor with the DataTable
// "Import JSON" action, or load at runtime through
// UBannonMovesetDataLibrary (BannonCore).
#pragma once

#include "CoreMinimal.h"
#include "Engine/DataTable.h"
#include "BannonMoveData.generated.h"

class UAnimMontage;
class UTexture2D;

/** Which game a move row came from. The 2K library is Bannon's own
 * catalogue modelled on WWE 2K's moveset system; the AKI rows are the
 * No Mercy / VPW2 / King of Colosseum 2 move tables. */
UENUM(BlueprintType)
enum class EBannonMoveSource : uint8
{
	TwoKLibrary,
	AkiNoMercy,
	AkiVPW2,
	AkiKingOfColosseum2,
	BannonOriginal
};

/** Which engine system routes this move. Matches the web schema's
 * EngineKind ('pos' / 'dive' / 'sub' / 'pin' / 'strike' / 'position' /
 * 'taunt') — the value names are capitalised for Unreal. */
UENUM(BlueprintType)
enum class EBannonEngineKind : uint8
{
	Pos,
	Dive,
	Sub,
	Pin,
	Strike,
	Position,
	Taunt
};

/** What the opponent must be doing for the move to be available.
 * Any = no requirement (the web schema leaves the field undefined). */
UENUM(BlueprintType)
enum class EBannonOpponentState : uint8
{
	Any,
	Standing,
	GroundedFaceUp,
	GroundedFaceDown,
	Dazed,
	DazedInRopes,
	StunnedInCorner,
	TreeOfWoe,
	OnTopRope,
	OnApron,
	SeatedMidRope,
	SeatedTopRope,
	SeatedGround,
	OutsideFloor,
	AtGuardrail,
	AtTable
};

UENUM(BlueprintType)
enum class EBannonFacing : uint8
{
	Any,
	Front,
	Rear
};

UENUM(BlueprintType)
enum class EBannonLocation : uint8
{
	Any,
	CenterRing,
	NearRopes,
	Corner,
	Apron,
	Floor,
	TopRope
};

UENUM(BlueprintType)
enum class EBannonDirectionalVariant : uint8
{
	Any,
	Neutral,
	Up,
	Down,
	Left,
	Right
};

UENUM(BlueprintType)
enum class EBannonTauntKind : uint8
{
	None,
	Crowd,
	Opponent,
	Wakeup,
	Favorite
};

UENUM(BlueprintType)
enum class EBannonUnlockState : uint8
{
	Locked,
	Unlocked,
	DLC
};

UENUM(BlueprintType)
enum class EBannonPaybackEffect : uint8
{
	Buff,
	Stun,
	Escape,
	StealMove,
	SummonAlly
};

/** One step of a combo chain: a light hit or a heavy hit. Chains always
 * start with a light attack (2K's rule). */
UENUM(BlueprintType)
enum class EBannonComboStep : uint8
{
	Light,
	Heavy
};

/** The seven combo-ender types (2K). The ender type decides what the last
 * hit of the chain does to the opponent. */
UENUM(BlueprintType)
enum class EBannonComboEnderType : uint8
{
	StunStrike,
	KnockdownStrike,
	KOStrike,
	TechnicalTakedown,
	LightGrapple,
	HeavyGrapple,
	Submission
};

/** 2K25's per-move AI settings: how the computer uses the move. */
UENUM(BlueprintType)
enum class EBannonAIPriority : uint8
{
	Preferred,
	Normal,
	Rare
};

UENUM(BlueprintType)
enum class EBannonAIRepetition : uint8
{
	Often,
	Normal,
	Rarely
};

UENUM(BlueprintType)
enum class EBannonAITiming : uint8
{
	Early,
	Anytime,
	Late
};

/** One move in the catalogue. A DataTable row (DT_BannonMoves_2K /
 * DT_BannonMoves_AKI); the row name is the MoveID. Field names match the
 * generated JSON exactly — do not rename without re-running the converter. */
USTRUCT(BlueprintType)
struct FBannonMoveRow : public FTableRowBase
{
	GENERATED_BODY()

	/** Stable id: the slug of the display name ("deadlift_german"). AKI rows
	 * are source-prefixed ("nm_arm_drag") so they can never collide with the
	 * 2K library when the tables merge. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName MoveID;

	/** The move's real name ("Deadlift German"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FString DisplayName;

	/** Which game this row came from. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonMoveSource SourceGame = EBannonMoveSource::TwoKLibrary;

	/** The move's id in its source game (the AKI master_move_id). Empty for
	 * 2K-library rows, which are identified by MoveID alone. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FString SourceMoveId;

	/** Standing / Ground / Corner / Top Rope / Springboard / Apron / Running. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName PositionGroup;

	/** Grapples Front / Grapples Rear / Light Strikes / Heavy Strikes /
	 * Submissions / Leverage Pin / Top Rope / ... (the web MoveClass). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName MoveClass;

	/** Which engine system routes this move. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonEngineKind EngineKind = EBannonEngineKind::Strike;

	/** The real engine key this move routes through (a grapple position,
	 * dive, submission, pin or position key, e.g. BACK_SUPLEX). Empty for
	 * AKI rows until the AKI->engine key map lands. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName EngineKey;

	/** The raw catalogue `from` position (STANDING_FRONT, CORNER, TOP_ROPE...). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName FromPosition;

	/** How hard the move hits (0-100). -1 = not a damage move. AKI rows use
	 * the documented Weak/Strong/Special power mapping (see the converter);
	 * the raw AKI damage number stays in the AKI fields below. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	int32 Power = -1;

	/** Stamina the move costs (web rule: power/3, clamped 2..45). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	float StaminaCost = 10.0f;

	/** Which fighting styles favour this move. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	TArray<FName> Styles;

	/** State gating: what the opponent must be doing / where they must be. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonOpponentState RequiredOpponentState = EBannonOpponentState::Any;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonFacing RequiredFacing = EBannonFacing::Any;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonLocation RequiredLocation = EBannonLocation::Any;

	/** Directional variant (2K: pushing the stick changes which strike
	 * comes out). Any = no variant. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonDirectionalVariant DirectionalVariant = EBannonDirectionalVariant::Any;

	/** A rule-breaking move (low blow, eye rake) — the referee may catch you. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	bool bDirty = false;

	/** A flashy, crowd-pleasing move. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	bool bShowmanship = false;

	/** For taunts: who the taunt is aimed at. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonTauntKind TauntKind = EBannonTauntKind::None;

	/** For submissions: which body part the hold attacks. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName Limb;

	/** Plain-language note from the catalogue, when it has one. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FString Description;

	/** Display/legacy field only — the engine drives moves through physics,
	 * not canned montages. Empty until a montage is authored for the move. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	TSoftObjectPtr<UAnimMontage> MoveMontage;

	/** The web build's montage reference name ("anim_deadlift_german"),
	 * kept so the two sides can be cross-checked. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FString AnimRefName;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	TSoftObjectPtr<UTexture2D> PreviewThumbnail;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	EBannonUnlockState UnlockState = EBannonUnlockState::Unlocked;

	/** 2K26 upgrade fields (mirrored from UMovesetLibraryAsset so a row can
	 * fill an asset without losing anything). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	float StunContribution = 0.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	bool bIsChainWrestlingTrigger = false;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FName DamageType;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	int32 RequiredTechnicalSkill = 0;

	// --- AKI fields (No Mercy / VPW2 / KoC2 rows only; -1 / 0 / empty elsewhere) ---
	/** The AKI animation id for this move (the link into the AKI animation
	 * bank for the retarget lane). -1 = none. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 AnimId = -1;

	/** The AKI animation file id (e.g. 0x33a9). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	FString AnimFileId;

	/** Row index into the AKI damage table. -1 = no damage row. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 DamageIndex = -1;

	/** Spirit (momentum) gained by the attacker / drained from the defender. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 SpiritGain = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 SpiritDrain = 0;

	/** AKI blood / KO chances (0-100 scale as stored in the damage table). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 BloodChance = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 KOChance = 0;

	/** Damage split across body parts (AKI damage table). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 HeadDamage = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 BodyDamage = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 ArmDamage = 0;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 LegDamage = 0;

	/** AKI move_type from the damage table (semantics still being decoded
	 * by the No Mercy lane; kept for the round-trip, not used for logic). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	int32 MoveType = -1;

	/** The AKI menu label(s) this move appeared under
	 * ("[Move Names] Front Grapple Weak (A)"). Several labels are joined
	 * with "; " when the same move sits in several menus. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AKI")
	FString AkiMenuLabel;

	/** Soft path to the Contextual Animation scene asset for this move's
	 * two-actor grapple presentation (see docs/UE_GRAPPLE_CONTEXTUAL_ANIMATION.md).
	 * A string, not a typed pointer, so this schema module stays free of the
	 * ContextualAnimation module dependency — the grapple component in
	 * BannonCore resolves it. Empty = no scene authored yet. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Move")
	FString GrappleScenePath;
};

/** One moveset slot: one situation a wrestler can fill with a move.
 * A DataTable row (DT_BannonMovesetSlots_2K); the row name is the SlotId.
 * The filter says which catalogue moves are allowed in the slot, so the
 * editor only ever offers moves that make sense there. Mirrors the web
 * MovesetSlotDef in src/data/moveset2k.ts. */
USTRUCT(BlueprintType)
struct FBannonMovesetSlotDef : public FTableRowBase
{
	GENERATED_BODY()

	/** Stable id (e.g. "stand_light_neutral", "sig_1", "fin_3"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FName SlotId;

	/** The 2K category (STANDING / GROUND / CORNER / ... / SIGNATURES /
	 * FINISHER / COMBOS / PAYBACKS / TAUNTS). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FName Category;

	/** Which second-panel group this slot sits under (FRONT / REAR / CARRY
	 * / FACE UP / SLOTS / ...). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FString Subpanel;

	/** Short label shown in the slot list. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FString Label;

	/** One plain line: when does this move come out? */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FString Plain;

	/** Catalogue `from` values allowed (STANDING_FRONT, CORNER, TOP_ROPE...).
	 * Empty = any. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	TArray<FName> AllowedFrom;

	/** Engine routing kinds allowed. Empty = any. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	TArray<EBannonEngineKind> AllowedKinds;

	/** Only moves this strong or weaker (light moves). -1 = no cap. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	int32 MaxPower = -1;

	/** Only moves at least this strong (heavy moves). -1 = no floor. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	int32 MinPower = -1;

	/** Only dirty moves (low blows, eye rakes — rule-breaker stuff). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	bool bDirtyOnly = false;

	/** Only show-off moves (flashy, crowd-pleasing). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	bool bShowmanshipOnly = false;

	/** Only taunts of this kind. None = any taunt (or not a taunt slot). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	EBannonTauntKind TauntKind = EBannonTauntKind::None;

	/** Only holds that attack this body part. Empty = any. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Slot")
	FName Limb;
};

/** One payback: a comeback ability. A DataTable row
 * (DT_BannonPaybacks_2K); the row name is the PaybackId. The full 19 from
 * 2K's manual. Mirrors the web PaybackDef in src/data/moveset2k.ts. */
USTRUCT(BlueprintType)
struct FBannonPaybackRow : public FTableRowBase
{
	GENERATED_BODY()

	/** Stable id (e.g. "resiliency", "move_thief"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	FName PaybackId;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	FString DisplayName;

	/** What it does, in plain language. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	FString Plain;

	/** True when using it can get you disqualified. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	bool bDQRisk = false;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	EBannonPaybackEffect Effect = EBannonPaybackEffect::Buff;

	/** When it can fire, in plain language. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Payback")
	FString Trigger;
};

/** One combo chain (2K: 30 per wrestler). A combo starts with a light
 * attack, then chains light and heavy attacks; the final hit is the
 * combo ender, and the ender type decides what the last hit does. */
USTRUCT(BlueprintType)
struct FBannonComboChain
{
	GENERATED_BODY()

	/** Stable id: combo_01 ... combo_30. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combo")
	FName Id;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combo")
	FString Name;

	/** The chain itself: 2-4 light/heavy hits, always starting with light.
	 * Empty = the chain is unset. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combo")
	TArray<EBannonComboStep> Steps;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combo")
	EBannonComboEnderType Ender = EBannonComboEnderType::KnockdownStrike;

	/** The actual move used as the ender (a MoveID, or None if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combo")
	FName EnderMoveId;
};

/** Per-slot AI settings (2K25): how the computer uses the move in this slot. */
USTRUCT(BlueprintType)
struct FBannonAISettings
{
	GENERATED_BODY()

	/** How likely the computer is to pick this move at all. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	EBannonAIPriority Priority = EBannonAIPriority::Normal;

	/** How soon the computer will use the same move again. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	EBannonAIRepetition Repetition = EBannonAIRepetition::Normal;

	/** Which part of the match this move belongs to. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	EBannonAITiming Timing = EBannonAITiming::Anytime;
};

/** The whole moveset for one wrestler: every slot, the 30 combos, the 5+5
 * signatures and finishers, the Super Finisher, the 2 paybacks, and the
 * per-slot AI settings. Mirrors the web MovesetState in src/data/moveset2k.ts
 * (and the DefaultMoveset_2K.json this ships with). */
USTRUCT(BlueprintType)
struct FBannonMovesetState
{
	GENERATED_BODY()

	/** SlotId -> MoveID. Absent = empty slot. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TMap<FName, FName> Slots;

	/** 30 combo chains. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TArray<FBannonComboChain> Combos;

	/** 5 signature slots (MoveIDs or None). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TArray<FName> Signatures;

	/** 5 finisher slots (MoveIDs or None). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TArray<FName> Finishers;

	/** The Super Finisher move (3-stock spend), or None. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	FName SuperFinisher;

	/** The two equipped paybacks (PaybackIds or None). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TArray<FName> Paybacks;

	/** Which payback slot is primary (0 or 1) — switchable mid-match. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	int32 PrimaryPayback = 0;

	/** Per-slot AI settings. Slots not listed here use the defaults. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Moveset")
	TMap<FName, FBannonAISettings> AISettings;
};

/** The 2K26 slot model, as constants (mirrors moveset2k.ts). */
namespace BannonMoveset
{
	/** Signatures per wrestler (2K26: 5 slots on their own meter). */
	constexpr int32 MaxSignatures = 5;
	/** Finishers per wrestler (2K26: 5 slots on their own meter). */
	constexpr int32 MaxFinishers = 5;
	/** Finisher meter stocks (2K25 flow kept under the 2K26 slots: spend 1
	 * stock for a finisher, all 3 at once for the Super Finisher). */
	constexpr int32 FinisherStocks = 3;
	/** Combo chains per wrestler (2K's number). */
	constexpr int32 ComboCount = 30;
	/** A chain holds 2-4 hits. */
	constexpr int32 ComboMaxSteps = 4;
	constexpr int32 ComboMinSteps = 2;
	/** Paybacks equipped per wrestler (switchable primary, mid-match). */
	constexpr int32 MaxPaybacks = 2;
}
