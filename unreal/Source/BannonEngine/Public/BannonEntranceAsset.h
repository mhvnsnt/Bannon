// Copyright BANNON.
// UBannonEntranceAsset — one saved entrance per wrestler, in 2K's five-beat
// shape (Intro -> Stage -> Ramp -> Ring-In -> Ring). The same five beats play
// every time, in the editor preview and in the match — the asset IS the
// entrance, not a roll of the dice.
//
// 2K REFERENCES (the present-references rule — every field below traces to
// one of these; the full audit is in
// docs/evidence/entrance_sequence_2026-11-19/RESEARCH_2K_ENTRANCE_FLOW.md):
//   * Five independently editable phases, each with its own motion preset,
//     up to two pyro cues, a light-show pattern, a screen effect, show/hide
//     movie and nameplate timing.
//     https://gamerant.com/wwe-2k24-how-to-create-entrance/
//     https://www.sportskeeda.com/esports/how-create-entrance-wwe-2k24
//   * Up to five light-show patterns across the whole entrance; the
//     titantron, banner, stage/ramp, apron/ringpost and barricade movies
//     and the entrance music are set for the whole entrance (same sources).
//   * Ring-In types: steps + through the ropes, steps + apron + between
//     the ropes, slide under, flip/vault in, stall at the steps.
//     https://caws.ws/svr2006/caentrance_guide.php
//   * 2K26 interactive entrances: the D-pad breaks out into face/heel
//     taunts, fires stage pyro or turnbuckle fireworks, and after the Ring
//     phase picks the first action of the match (rush, pose, handshake,
//     punch-off, chain wrestling).
//     https://www.gamesradar.com/games/wwe-2k/wwe-2k26-preview/
//   * Skipping is per entrance; entrances can be switched off entirely.
//     https://www.gamepur.com/guides/how-to-skip-cutscenes-in-wwe-2k22
//
// The original FSequenceNode / SequenceNodes fields are untouched (older
// data keeps working); the five-beat Phases array is the 2K shape, and the
// runner (UBannonEntranceSystem) reads Phases first and falls back to
// SequenceNodes when Phases is empty.
//
// Movies are FString soft paths, not typed media pointers, so this schema
// module stays free of the MediaAssets module dependency — the media player
// in BannonCore resolves them. Same pattern as FBannonMoveRow's
// GrappleScenePath.
#pragma once

#include "CoreMinimal.h"
#include "Engine/DataAsset.h"
#include "BannonEntranceAsset.generated.h"

class USoundBase;

USTRUCT(BlueprintType)
struct FSequenceNode
{
    GENERATED_BODY()
    UPROPERTY(EditAnywhere, BlueprintReadWrite) float StartTime;
    UPROPERTY(EditAnywhere, BlueprintReadWrite) TSoftObjectPtr<UAnimMontage> NodeMontage;
};

/** 2K's five entrance beats, in order. */
UENUM(BlueprintType)
enum class EBannonEntrancePhase : uint8
{
	Intro,
	Stage,
	Ramp,
	RingIn,
	Ring
};

/** How the wrestler gets into the ring (the Ring-In beat's choice). */
UENUM(BlueprintType)
enum class EBannonRingInType : uint8
{
	/** Up the steps and through the ropes, beside the turnbuckle. */
	StepsThroughRopes,
	/** Up the steps, along the apron, between the top and middle ropes. */
	StepsApronBetweenRopes,
	/** Slide under the bottom rope. */
	SlideUnder,
	/** Flip or vault over the top rope. */
	FlipVault,
	/** Stall at the steps, then climb in. */
	StallAtSteps
};

/** What the D-pad can break out into during the entrance (2K26). */
UENUM(BlueprintType)
enum class EBannonEntranceBreakout : uint8
{
	None,
	FaceTaunt,
	HeelTaunt,
	StagePyro,
	TurnbuckleFireworks
};

/** The first action of the match, picked with the D-pad after the Ring
 * beat (2K26). None = the wrestler has not picked one yet. */
UENUM(BlueprintType)
enum class EBannonFirstAction : uint8
{
	None,
	Rush,
	Pose,
	Handshake,
	PunchOff,
	ChainWrestling
};

/** One pyro cue inside a phase (2K allows up to two per phase). */
USTRUCT(BlueprintType)
struct FEntrancePyroCue
{
	GENERATED_BODY()

	/** What fires ("stage_fountains", "turnbuckle_sparks"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FName CueName;

	/** Seconds into the phase when it fires. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	float TimeOffset = 0.0f;

	/** True when the cue is on a turnbuckle (2K26's D-pad fireworks). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	bool bTurnbuckle = false;
};

/** One of the five beats: its motion, its pyro, its light and screen. */
USTRUCT(BlueprintType)
struct FEntrancePhase
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	EBannonEntrancePhase Phase = EBannonEntrancePhase::Intro;

	/** The motion preset for this beat ("powerhouse_walk", "cocky_pose").
	 * The montage is what plays; the preset name is what the editor shows. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	TSoftObjectPtr<UAnimMontage> MotionMontage;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FString MotionPresetName;

	/** How long the beat runs (seconds). The runner advances when the
	 * clock runs out, or when the motion montage ends, whichever is first. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	float Duration = 5.0f;

	/** Up to two pyro cues (2K's per-phase limit). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	TArray<FEntrancePyroCue> PyroCues;

	/** The light-show pattern for this beat ("strobe_blue",
	 * "spotlight_chase"). Up to five patterns across the whole entrance. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FString LightShowPattern;

	/** The screen effect for this beat ("static", "fire_overlay", ""). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FString ScreenEffect;

	/** Whether the titantron movie shows during this beat. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	bool bShowMovie = true;

	/** Seconds into the beat when the nameplate appears (-1 = never). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	float NameplateTime = -1.0f;
};

UCLASS(BlueprintType)
class BANNONENGINE_API UBannonEntranceAsset : public UPrimaryDataAsset
{
    GENERATED_BODY()
public:
    UPROPERTY(EditAnywhere, BlueprintReadOnly) TArray<FSequenceNode> SequenceNodes;

	/** Display name for the entrance ("Stone Core — Texas Rattlesnake"). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString EntranceName;

	/** The wrestler this entrance belongs to (CharacterId). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString WrestlerId;

	/** The five beats, in order. Exactly 5 when authored in the 2K shape. */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	TArray<FEntrancePhase> Phases;

	/** How this wrestler gets into the ring. */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	EBannonRingInType RingInType = EBannonRingInType::StepsThroughRopes;

	/** The entrance music (whole entrance, not per beat). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	TSoftObjectPtr<USoundBase> Music;

	/** The movies for the whole entrance, as soft paths (see the header
	 * comment — resolved by the media player in BannonCore). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString TitantronMovie;

	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString BannerMovie;

	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString StageRampMovie;

	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString ApronRingpostMovie;

	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	FString BarricadeMovie;

	/** The light-show patterns used across the entrance (2K's limit is
	 * five; Validate warns past it). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	TArray<FString> LightShowPatterns;

	/** Whether the D-pad breakouts are live for this entrance (2K26). */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	bool bAllowInteractiveBreakout = true;

	/** The first actions the player can pick after the Ring beat
	 * (2K26). Empty = all five. */
	UPROPERTY(EditAnywhere, BlueprintReadOnly, Category="Bannon|Entrance")
	TArray<EBannonFirstAction> FirstActionOptions;

	/** The phase struct for one beat, or nullptr when the entrance was
	 * not authored in the five-beat shape. C++ only (Blueprint cannot
	 * return a struct pointer — use FindPhase from Blueprint). */
	const FEntrancePhase* GetPhase(EBannonEntrancePhase Phase) const;

	/** Blueprint version of GetPhase: false when the beat is not there. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
	bool FindPhase(EBannonEntrancePhase Phase, FEntrancePhase& OutPhase) const;

	/** Total running time of the five beats (0 when Phases is empty). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
	float GetTotalDuration() const;

	/** Plain-language problems: wrong phase count, a phase over two pyro
	 * cues, more than five light patterns. Empty = good. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
	TArray<FString> Validate() const;
};
