// Copyright BANNON.
// BANNON_SHOTCALLER — the live spot-calling layer (gap-plan P1, the signature mechanic).
// The UE half of native/include/bannon_shotcaller.h: a match-level component (attach it to the
// match manager). A SPOT is a called sequence of moves — "whip -> corner -> turnbuckle smash" —
// executed in order for crowd heat + a score multiplier; going off-script forfeits the bonus
// and raises chaos. Design DNA from Ultra Violence Pro Wrestling's SHOT CALLER, re-implemented
// from the described mechanic in BANNON's own engine (see docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md).
//
// FEEDING IT: the combat systems report every resolved move through ReportMove. A step matches
// by KIND (whip, dive, taunt...) and, when a specific move is wanted, by MOVE-LIBRARY ROW ID —
// the row ids are owned by the AKI / 2K / VPW2 / King of Colosseum 2 move data, so real move
// data slots straight into called spots. MoveId -1 means "any move of this kind".
//
// GAS ABILITY HOOKS: BannonCore now depends on the GameplayAbilities module (see
// BannonCore.Build.cs — W5 added the dep), and UBannonShotCallerAbility is the real
// UGameplayAbility on the other side of this seam: it carries AbilityTag
// Bannon.ShotCaller.SpotCompleted, and the match manager binds OnSpotCompleted to its
// activation (see ABannonMatchManager::BeginPlay). The tag names below are still the
// 1:1 map (a Blueprint ability can bind the delegates or match the tags the same way).
// Tags are registered in unreal/Config/DefaultGameplayTags.ini.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_shotcaller.h"
THIRD_PARTY_INCLUDES_END

#include "BannonShotCaller.generated.h"

class UBannonCrowd;

// NOTE: the enum orders below MUST match bannon_shotcaller.h exactly (Any first, then Whip,
// Corner, Turnbuckle, Dive, Strike, Grapple, Taunt, Pin, Weapon, RopeRun, Submission; zones
// Any, Corner, Ropes, Apron, TopRope, Outside, Center; log Called, Step, Completed,
// BrokenOffScript, BrokenTimeout) — FromNativeSpot/GetLogEntry cast between them by value.
UENUM(BlueprintType)
enum class EBannonSpotStepKind : uint8 { Any, Whip, Corner, Turnbuckle, Dive, Strike, Grapple, Taunt, Pin, Weapon, RopeRun, Submission };

UENUM(BlueprintType)
enum class EBannonSpotZone : uint8 { Any, Corner, Ropes, Apron, TopRope, Outside, Center };

UENUM(BlueprintType)
enum class EBannonShotCallerEvent : uint8 { SpotCalled, SpotStepHit, SpotCompleted, SpotBroken };

UENUM(BlueprintType)
enum class EBannonSpotLogType : uint8 { Called, Step, Completed, BrokenOffScript, BrokenTimeout };

/** One step of a called spot. MoveId is a move-library row id, or -1 for "any move of this kind". */
USTRUCT(BlueprintType)
struct FBannonSpotStep
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonSpotStepKind Kind = EBannonSpotStepKind::Any;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) EBannonSpotZone Zone = EBannonSpotZone::Any;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 MoveId = -1;
};

/** A called spot: an ordered sequence of up to 6 steps, to be executed inside WindowSec. */
USTRUCT(BlueprintType)
struct FBannonSpot
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite) TArray<FBannonSpotStep> Steps;
	/** 0 = player called it, 1 = the AI booker called it. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite) int32 Caller = 0;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) float WindowSec = 20.0f;
};

/** One entry of the match record (called / step / completed / broken, with heat). */
USTRUCT(BlueprintType)
struct FBannonSpotLogEntry
{
	GENERATED_BODY()
	UPROPERTY(BlueprintReadOnly) EBannonSpotLogType Type = EBannonSpotLogType::Called;
	UPROPERTY(BlueprintReadOnly) float Time = 0.0f;
	UPROPERTY(BlueprintReadOnly) int32 StepsDone = 0;
	UPROPERTY(BlueprintReadOnly) float Heat = 0.0f;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonSpotCalledDelegate, const FBannonSpot&, Spot);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonSpotStepHitDelegate, int32, StepsDone, float, HeatGained);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonSpotCompletedDelegate, float, HeatGained, float, Multiplier);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonSpotBrokenDelegate, float, Chaos);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonShotCaller : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonShotCaller();

	/** The crowd this match plays to. When set, a completed spot fires a SpotCompleted pop. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|ShotCaller")
	UBannonCrowd* CrowdComponent = nullptr;

	/** Call a spot. False if the spot is empty, over 6 steps, or one is already running. */
	UFUNCTION(BlueprintCallable, Category="Bannon|ShotCaller")
	bool CallSpot(const FBannonSpot& Spot);

	/** Report a move that actually resolved in the ring. ImpactVel is cm/s (UE units). */
	UFUNCTION(BlueprintCallable, Category="Bannon|ShotCaller")
	void ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec);

	/** Ask the AI booker for a spot for the current match state (cold crowd -> showboat, gassed -> short). */
	UFUNCTION(BlueprintCallable, Category="Bannon|ShotCaller")
	FBannonSpot SuggestSpotForAI(float CrowdHeat01, float Stam01, int32 Seed) const;

	/** Steps hit so far in the active spot (0 when none is running). */
	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	int32 GetStepsDone() const;

	/** Steps in the active spot (0 when none is running). */
	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	int32 GetStepsTotal() const;

	/** Current chaos 0..1 — off-script behaviour makes the match less predictable. */
	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	float GetChaos() const;

	/** Match-record entries logged so far (first 16 of the match). */
	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	int32 GetLogCount() const;

	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	FBannonSpotLogEntry GetLogEntry(int32 Index) const;

	/** Gameplay-tag name for a Shot Caller moment — the GAS ability hook (see header comment). */
	UFUNCTION(BlueprintPure, Category="Bannon|ShotCaller")
	static FName GetGameplayTagForEvent(EBannonShotCallerEvent Event);

	/** Clear the active spot, the log, and the match clock. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|ShotCaller")
	void ResetForMatch();

	UPROPERTY(BlueprintAssignable, Category="Bannon|ShotCaller") FBannonSpotCalledDelegate OnSpotCalled;
	UPROPERTY(BlueprintAssignable, Category="Bannon|ShotCaller") FBannonSpotStepHitDelegate OnSpotStepHit;
	UPROPERTY(BlueprintAssignable, Category="Bannon|ShotCaller") FBannonSpotCompletedDelegate OnSpotCompleted;
	UPROPERTY(BlueprintAssignable, Category="Bannon|ShotCaller") FBannonSpotBrokenDelegate OnSpotBroken;

protected:
	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	/** Match clock: seconds since BeginPlay (re-zeroed by ResetForMatch). */
	float MatchTime() const;
	float MatchStartTime = 0.0f;

	static bannon::SpotStepKind ToNativeKind(EBannonSpotStepKind Kind);
	static bannon::SpotZone ToNativeZone(EBannonSpotZone Zone);
	static bannon::Spot ToNativeSpot(const FBannonSpot& Spot);
	static FBannonSpot FromNativeSpot(const bannon::Spot& Spot);

	/** The tested law. Lives here (not in the .cpp) so the header stays the single home of the
	 *  component's state — the same pattern ABannonArena uses for bannon::Arena. */
	bannon::ShotCaller Native;
};
