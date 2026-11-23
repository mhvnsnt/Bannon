// Copyright BANNON.
// UBannonEntranceSystem — runs the entrances, in 2K's order.
//
// THE ORDER (2K, from docs/evidence/entrance_sequence_2026-11-19/):
//   * One wrestler at a time. The challenger comes out first.
//   * The man who has already come out WAITS IN THE RING, visible, on his
//     side, while the next man walks out.
//   * The next man waits BEHIND THE CURTAIN (zone FLOOR) until his turn.
//   * ONE bell rings after the last man is in the ring.
//   * Skipping is per entrance (skip this man, the next one still walks);
//     entrances can also be switched off entirely.
//   * 2K26: the D-pad breaks out of the entrance into face/heel taunts,
//     stage pyro or turnbuckle fireworks, and after the Ring beat picks
//     the first action of the match.
//
// WHAT THIS SYSTEM OWNS: the queue, the phase clock (Intro -> Stage ->
// Ramp -> Ring-In -> Ring, timed from the entrance asset), the skip rules,
// the breakout/first-action picks, and the delegates that tell everyone
// else what happened. WHAT IT DOES NOT OWN: the fighter's feet (the
// fighter BP walks the ramp), the pyro (a pyro system listens for
// OnPyroCue), the music and movies (the audio/media systems listen for
// OnEntranceStarted and read them off the asset), the bell sound (the
// audio system listens for OnBellRung), the cameras (UBannonCameraDirector
// listens for OnEntrancePhaseChanged). The original three functions
// (TriggerEntrance / InterruptEntrance / PlayTTSBragLine) are untouched
// in signature; TriggerEntrance now runs a real single entrance when an
// asset is registered, and logs a warning when none is (the old version
// only ever logged).
#pragma once
#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonEntranceAsset.h"
#include "BannonEntranceSystem.generated.h"

/** Where the entrance runner is. */
UENUM(BlueprintType)
enum class EBannonEntranceState : uint8
{
	Idle,
	Playing,
	Interrupted,
	Done
};

/** One man in the entrance queue. The caller orders the queue challenger
 * first — the runner plays it in order and does not re-sort. */
USTRUCT(BlueprintType)
struct FEntranceQueueEntry
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FString CharacterId;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	TObjectPtr<UBannonEntranceAsset> EntranceAsset;

	/** Which side of the ring he waits on ("Red" / "Blue"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
	FString Side;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonEntranceStarted, const FString&, CharacterId, UBannonEntranceAsset*, EntranceAsset);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonEntrancePhaseChanged, const FString&, CharacterId, EBannonEntrancePhase, Phase);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonEntranceCharacterEvent, const FString&, CharacterId);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FBannonPyroCueFired, const FString&, CharacterId, FName, CueName, bool, bTurnbuckle);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonEntranceBreakoutEvent, const FString&, CharacterId, EBannonEntranceBreakout, Breakout);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonFirstActionEvent, const FString&, CharacterId, EBannonFirstAction, FirstAction);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonEntranceInterruptedEvent, const FString&, AttackerId, const FString&, VictimId);
DECLARE_DYNAMIC_MULTICAST_DELEGATE(FBannonEntranceSimpleEvent);

UCLASS(ClassGroup=(BannonCAW), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonEntranceSystem : public UActorComponent {
    GENERATED_BODY()
public:
    UBannonEntranceSystem();
    virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

    UFUNCTION(BlueprintCallable, Category = "Entrance")
    void TriggerEntrance(const FString& CharacterId);

    UFUNCTION(BlueprintCallable, Category = "Entrance")
    void InterruptEntrance(const FString& AttackerId, bool bIsAIAutonomous);

    UFUNCTION(BlueprintCallable, Category = "Entrance Audio")
    void PlayTTSBragLine(const FString& DialogueId);

    /** Register a wrestler's entrance asset (so TriggerEntrance can run
     * it). RunEntrances takes the assets in the queue instead. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void RegisterEntranceAsset(const FString& CharacterId, UBannonEntranceAsset* EntranceAsset);

    /** Run a full entrance order (challenger first). Fires
     * OnAllEntrancesFinished + OnBellRung when the last man is in. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void RunEntrances(const TArray<FEntranceQueueEntry>& Entries);

    /** Skip the man currently walking (2K's per-entrance skip). He goes
     * straight to waiting in the ring; the next man still walks out. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void SkipCurrentEntrance();

    /** Skip every entrance still to come (2K's "Entrance Off"). Everyone
     * goes straight to waiting in the ring, then the bell rings. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void SkipAllEntrances();

    /** The D-pad breakout (2K26): a face/heel taunt, stage pyro or
     * turnbuckle fireworks. Only while an entrance is playing and the
     * asset allows it. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void TriggerBreakout(EBannonEntranceBreakout Breakout);

    /** Pick the first action of the match (2K26), during the Ring beat. */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    void PickFirstAction(EBannonFirstAction FirstAction);

    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    EBannonEntranceState GetEntranceState() const { return CurrentState; }

    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    FString GetCurrentEntrant() const;

    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    EBannonEntrancePhase GetCurrentPhase() const { return CurrentPhase; }

    /** The first action a wrestler picked (None when he picked nothing). */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    EBannonFirstAction GetPickedFirstAction(const FString& CharacterId) const;

    /** Who is already in the ring waiting (in entrance order). */
    UFUNCTION(BlueprintCallable, Category="Bannon|Entrance")
    TArray<FString> GetWaitingInRing() const { return WaitingInRing; }

    /** Fallback beat length when an entrance has no five-beat phases
     * (legacy SequenceNodes data). */
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Entrance")
    float DefaultPhaseDuration = 5.0f;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceStarted OnEntranceStarted;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntrancePhaseChanged OnEntrancePhaseChanged;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceCharacterEvent OnEntranceFinished;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceCharacterEvent OnEntranceSkipped;

    /** The finished man is now standing in the ring on his side. */
    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceCharacterEvent OnEntrantWaitingInRing;

    /** The next man is behind the curtain (zone FLOOR) until his turn. */
    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceCharacterEvent OnEntrantBehindCurtain;

    /** The nameplate appears (the UI listens for it). */
    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceCharacterEvent OnNameplateShown;

    /** A pyro cue fired (the pyro system listens for it). */
    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonPyroCueFired OnPyroCue;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceBreakoutEvent OnBreakoutTriggered;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonFirstActionEvent OnFirstActionPicked;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceSimpleEvent OnAllEntrancesFinished;

    /** One bell, after the last man is in the ring. */
    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceSimpleEvent OnBellRung;

    UPROPERTY(BlueprintAssignable, Category="Bannon|Entrance")
    FBannonEntranceInterruptedEvent OnEntranceInterrupted;

protected:
    void StartNextEntrance();
    void AdvancePhase();
    void FinishCurrentEntrance(bool bSkipped);
    void FinishAllEntrances();
    void RingBell();
    float GetPhaseDuration(EBannonEntrancePhase Phase) const;
    const FEntrancePhase* GetCurrentPhaseStruct() const;

private:
    EBannonEntranceState CurrentState = EBannonEntranceState::Idle;
    TArray<FEntranceQueueEntry> Queue;
    int32 QueueIndex = 0;
    EBannonEntrancePhase CurrentPhase = EBannonEntrancePhase::Intro;
    float PhaseTime = 0.0f;
    bool bNameplateShown = false;
    TArray<int32> FiredPyroCues;
    TArray<FString> WaitingInRing;
    TMap<FString, TObjectPtr<UBannonEntranceAsset>> RegisteredAssets;
    TMap<FString, EBannonFirstAction> PickedFirstActions;
};
