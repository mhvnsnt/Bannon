// Copyright BANNON.
#include "BannonEntranceSystem.h"
#include "BannonMatchStateMachine.h"
#include "Engine/World.h"
#include "Kismet/GameplayStatics.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonEntrance, Log, All);

UBannonEntranceSystem::UBannonEntranceSystem() {
    // The runner owns the phase clock, so it ticks (the old log-only
    // version did not need to).
    PrimaryComponentTick.bCanEverTick = true;
}

void UBannonEntranceSystem::TriggerEntrance(const FString& CharacterId) {
    // A single entrance, from the registered asset. The old version only
    // logged; now it runs for real when the data exists.
    TObjectPtr<UBannonEntranceAsset>* Found = RegisteredAssets.Find(CharacterId);
    if (!Found || !*Found)
    {
        UE_LOG(LogBannonEntrance, Warning, TEXT("TriggerEntrance: no entrance asset registered for %s — nothing to play. Register one with RegisterEntranceAsset, or use RunEntrances."), *CharacterId);
        return;
    }
    FEntranceQueueEntry Entry;
    Entry.CharacterId = CharacterId;
    Entry.EntranceAsset = *Found;
    RunEntrances({ Entry });
}

void UBannonEntranceSystem::InterruptEntrance(const FString& AttackerId, bool bIsAIAutonomous) {
    UE_LOG(LogTemp, Warning, TEXT("Entrance Interrupted by %s! AI Autonomous: %d"), *AttackerId, bIsAIAutonomous);

    const FString Victim = GetCurrentEntrant();
    CurrentState = EBannonEntranceState::Interrupted;
    OnEntranceInterrupted.Broadcast(AttackerId, Victim);

    // Find FSM and switch state to ENTRANCE_BRAWL
    AActor* FSM = UGameplayStatics::GetActorOfClass(GetWorld(), ABannonMatchStateMachine::StaticClass());
    if (FSM) {
        Cast<ABannonMatchStateMachine>(FSM)->TransitionToState(EMatchState::EntranceBrawl);
    }
}

void UBannonEntranceSystem::PlayTTSBragLine(const FString& DialogueId) {
    // Triggers local Piper / Coqui TTS via VoiceMapper
    UE_LOG(LogTemp, Log, TEXT("Streaming TTS Brag Line: %s"), *DialogueId);
}

void UBannonEntranceSystem::RegisterEntranceAsset(const FString& CharacterId, UBannonEntranceAsset* EntranceAsset)
{
    RegisteredAssets.Add(CharacterId, EntranceAsset);
}

void UBannonEntranceSystem::RunEntrances(const TArray<FEntranceQueueEntry>& Entries)
{
    if (Entries.Num() == 0)
    {
        UE_LOG(LogBannonEntrance, Warning, TEXT("RunEntrances called with an empty queue."));
        return;
    }
    Queue = Entries;
    QueueIndex = 0;
    WaitingInRing.Reset();
    PickedFirstActions.Reset();
    CurrentState = EBannonEntranceState::Playing;
    StartNextEntrance();
}

void UBannonEntranceSystem::SkipCurrentEntrance()
{
    if (CurrentState != EBannonEntranceState::Playing)
    {
        return;
    }
    FinishCurrentEntrance(true);
}

void UBannonEntranceSystem::SkipAllEntrances()
{
    if (CurrentState != EBannonEntranceState::Playing)
    {
        return;
    }
    // Everyone still to come goes straight to waiting in the ring.
    while (QueueIndex < Queue.Num())
    {
        FinishCurrentEntrance(true);
    }
}

void UBannonEntranceSystem::TriggerBreakout(EBannonEntranceBreakout Breakout)
{
    if (CurrentState != EBannonEntranceState::Playing || Breakout == EBannonEntranceBreakout::None)
    {
        return;
    }
    const FEntranceQueueEntry& Current = Queue[QueueIndex];
    if (Current.EntranceAsset && !Current.EntranceAsset->bAllowInteractiveBreakout)
    {
        return;
    }
    OnBreakoutTriggered.Broadcast(Current.CharacterId, Breakout);
    // Pyro breakouts also fire the cue (the pyro system listens for it).
    if (Breakout == EBannonEntranceBreakout::StagePyro)
    {
        OnPyroCue.Broadcast(Current.CharacterId, FName(TEXT("stage_pyro")), false);
    }
    else if (Breakout == EBannonEntranceBreakout::TurnbuckleFireworks)
    {
        OnPyroCue.Broadcast(Current.CharacterId, FName(TEXT("turnbuckle_fireworks")), true);
    }
}

void UBannonEntranceSystem::PickFirstAction(EBannonFirstAction FirstAction)
{
    if (CurrentState != EBannonEntranceState::Playing || CurrentPhase != EBannonEntrancePhase::Ring)
    {
        return;
    }
    const FString& CharacterId = Queue[QueueIndex].CharacterId;
    PickedFirstActions.Add(CharacterId, FirstAction);
    OnFirstActionPicked.Broadcast(CharacterId, FirstAction);
}

FString UBannonEntranceSystem::GetCurrentEntrant() const
{
    if (CurrentState != EBannonEntranceState::Playing || !Queue.IsValidIndex(QueueIndex))
    {
        return FString();
    }
    return Queue[QueueIndex].CharacterId;
}

EBannonFirstAction UBannonEntranceSystem::GetPickedFirstAction(const FString& CharacterId) const
{
    const EBannonFirstAction* Found = PickedFirstActions.Find(CharacterId);
    return Found ? *Found : EBannonFirstAction::None;
}

void UBannonEntranceSystem::TickComponent(float DeltaTime, ELevelTick TickType,
    FActorComponentTickFunction* ThisTickFunction)
{
    Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
    if (CurrentState != EBannonEntranceState::Playing || !Queue.IsValidIndex(QueueIndex))
    {
        return;
    }
    PhaseTime += DeltaTime;
    const FEntrancePhase* Phase = GetCurrentPhaseStruct();
    if (Phase)
    {
        // Pyro cues whose time has come (each fires once).
        for (int32 i = 0; i < Phase->PyroCues.Num(); ++i)
        {
            if (!FiredPyroCues.Contains(i) && PhaseTime >= Phase->PyroCues[i].TimeOffset)
            {
                FiredPyroCues.Add(i);
                OnPyroCue.Broadcast(Queue[QueueIndex].CharacterId, Phase->PyroCues[i].CueName,
                    Phase->PyroCues[i].bTurnbuckle);
            }
        }
        // The nameplate, once, at its time.
        if (!bNameplateShown && Phase->NameplateTime >= 0.0f && PhaseTime >= Phase->NameplateTime)
        {
            bNameplateShown = true;
            OnNameplateShown.Broadcast(Queue[QueueIndex].CharacterId);
        }
    }
    if (PhaseTime >= GetPhaseDuration(CurrentPhase))
    {
        AdvancePhase();
    }
}

void UBannonEntranceSystem::StartNextEntrance()
{
    if (!Queue.IsValidIndex(QueueIndex))
    {
        FinishAllEntrances();
        return;
    }
    const FEntranceQueueEntry& Current = Queue[QueueIndex];
    CurrentPhase = EBannonEntrancePhase::Intro;
    PhaseTime = 0.0f;
    bNameplateShown = false;
    FiredPyroCues.Reset();
    OnEntranceStarted.Broadcast(Current.CharacterId, Current.EntranceAsset);
    OnEntrancePhaseChanged.Broadcast(Current.CharacterId, CurrentPhase);
    // The next man waits behind the curtain (zone FLOOR) until his turn.
    if (Queue.IsValidIndex(QueueIndex + 1))
    {
        OnEntrantBehindCurtain.Broadcast(Queue[QueueIndex + 1].CharacterId);
    }
}

void UBannonEntranceSystem::AdvancePhase()
{
    if (CurrentPhase == EBannonEntrancePhase::Ring)
    {
        FinishCurrentEntrance(false);
        return;
    }
    CurrentPhase = static_cast<EBannonEntrancePhase>(static_cast<int32>(CurrentPhase) + 1);
    PhaseTime = 0.0f;
    bNameplateShown = false;
    FiredPyroCues.Reset();
    OnEntrancePhaseChanged.Broadcast(Queue[QueueIndex].CharacterId, CurrentPhase);
}

void UBannonEntranceSystem::FinishCurrentEntrance(bool bSkipped)
{
    if (!Queue.IsValidIndex(QueueIndex))
    {
        return;
    }
    const FString CharacterId = Queue[QueueIndex].CharacterId;
    if (bSkipped)
    {
        OnEntranceSkipped.Broadcast(CharacterId);
    }
    else
    {
        OnEntranceFinished.Broadcast(CharacterId);
    }
    // The finished man waits in the ring, visible, on his side.
    WaitingInRing.Add(CharacterId);
    OnEntrantWaitingInRing.Broadcast(CharacterId);
    ++QueueIndex;
    StartNextEntrance();
}

void UBannonEntranceSystem::FinishAllEntrances()
{
    CurrentState = EBannonEntranceState::Done;
    OnAllEntrancesFinished.Broadcast();
    RingBell();
}

void UBannonEntranceSystem::RingBell()
{
    // One bell, after the last man is in the ring. The sound itself is
    // the audio system's job — it listens for this.
    OnBellRung.Broadcast();
}

float UBannonEntranceSystem::GetPhaseDuration(EBannonEntrancePhase Phase) const
{
    // Only ever called for the current phase; the struct lookup handles
    // both the five-beat asset and the legacy fallback.
    const FEntrancePhase* Found = GetCurrentPhaseStruct();
    if (Found && Found->Phase == Phase)
    {
        return Found->Duration;
    }
    return DefaultPhaseDuration;
}

const FEntrancePhase* UBannonEntranceSystem::GetCurrentPhaseStruct() const
{
    if (!Queue.IsValidIndex(QueueIndex))
    {
        return nullptr;
    }
    const UBannonEntranceAsset* Asset = Queue[QueueIndex].EntranceAsset;
    return Asset ? Asset->GetPhase(CurrentPhase) : nullptr;
}
