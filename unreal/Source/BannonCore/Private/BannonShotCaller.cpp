// Copyright BANNON.
#include "BannonShotCaller.h"
#include "BannonCrowd.h"
#include "Engine/World.h"

UBannonShotCaller::UBannonShotCaller()
{
	PrimaryComponentTick.bCanEverTick = true;   // chaos decay + match clock
}

void UBannonShotCaller::BeginPlay()
{
	Super::BeginPlay();
	MatchStartTime = GetWorld() ? GetWorld()->GetTimeSeconds() : 0.0f;
}

float UBannonShotCaller::MatchTime() const
{
	if (!GetWorld())
	{
		return 0.0f;
	}
	return FMath::Max(0.0f, GetWorld()->GetTimeSeconds() - MatchStartTime);
}

void UBannonShotCaller::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	// chaos decays slowly on a clean match — a broken spot is not a life sentence
	Native.decayChaos(DeltaTime);
}

bannon::SpotStepKind UBannonShotCaller::ToNativeKind(EBannonSpotStepKind Kind)
{
	switch (Kind)
	{
		case EBannonSpotStepKind::Whip:       return bannon::STEP_WHIP;
		case EBannonSpotStepKind::Corner:     return bannon::STEP_CORNER;
		case EBannonSpotStepKind::Turnbuckle: return bannon::STEP_TURNBUCKLE;
		case EBannonSpotStepKind::Dive:       return bannon::STEP_DIVE;
		case EBannonSpotStepKind::Strike:     return bannon::STEP_STRIKE;
		case EBannonSpotStepKind::Grapple:    return bannon::STEP_GRAPPLE;
		case EBannonSpotStepKind::Taunt:      return bannon::STEP_TAUNT;
		case EBannonSpotStepKind::Pin:        return bannon::STEP_PIN;
		case EBannonSpotStepKind::Weapon:     return bannon::STEP_WEAPON;
		case EBannonSpotStepKind::RopeRun:    return bannon::STEP_ROPE_RUN;
		case EBannonSpotStepKind::Submission: return bannon::STEP_SUBMISSION;
		default:                              return bannon::STEP_ANY;
	}
}

bannon::SpotZone UBannonShotCaller::ToNativeZone(EBannonSpotZone Zone)
{
	switch (Zone)
	{
		case EBannonSpotZone::Corner:   return bannon::ZONE_CORNER;
		case EBannonSpotZone::Ropes:    return bannon::ZONE_ROPES;
		case EBannonSpotZone::Apron:    return bannon::ZONE_APRON;
		case EBannonSpotZone::TopRope:  return bannon::ZONE_TOP_ROPE;
		case EBannonSpotZone::Outside:  return bannon::ZONE_OUTSIDE;
		case EBannonSpotZone::Center:   return bannon::ZONE_CENTER;
		default:                        return bannon::ZONE_ANY;
	}
}

bannon::Spot UBannonShotCaller::ToNativeSpot(const FBannonSpot& Spot)
{
	bannon::Spot NativeSpot{};
	NativeSpot.stepCount = FMath::Clamp(Spot.Steps.Num(), 0, bannon::MAX_SPOT_STEPS);
	NativeSpot.caller = Spot.Caller;
	NativeSpot.windowSec = Spot.WindowSec;
	NativeSpot.planned = Spot.bPlanned;
	for (int32 i = 0; i < NativeSpot.stepCount; ++i)
	{
		NativeSpot.steps[i].kind = ToNativeKind(Spot.Steps[i].Kind);
		NativeSpot.steps[i].zone = ToNativeZone(Spot.Steps[i].Zone);
		NativeSpot.steps[i].moveId = Spot.Steps[i].MoveId;
	}
	return NativeSpot;
}

FBannonSpot UBannonShotCaller::FromNativeSpot(const bannon::Spot& Spot)
{
	FBannonSpot Out;
	Out.Caller = Spot.caller;
	Out.WindowSec = Spot.windowSec;
	Out.bPlanned = Spot.planned;
	for (int32 i = 0; i < Spot.stepCount; ++i)
	{
		FBannonSpotStep Step;
		Step.Kind = static_cast<EBannonSpotStepKind>(Spot.steps[i].kind);
		Step.Zone = static_cast<EBannonSpotZone>(Spot.steps[i].zone);
		Step.MoveId = Spot.steps[i].moveId;
		Out.Steps.Add(Step);
	}
	return Out;
}

bool UBannonShotCaller::CallSpot(const FBannonSpot& Spot)
{
	if (!Native.callSpot(ToNativeSpot(Spot), MatchTime()))
	{
		return false;
	}
	OnSpotCalled.Broadcast(Spot);
	return true;
}

bool UBannonShotCaller::PlanSpot(const FBannonSpot& Spot)
{
	// Planning is pre-match setup, not a match event: no delegate fires here. The
	// spot's window does not run until StartNextPlannedSpot activates it.
	return Native.planSpot(ToNativeSpot(Spot));
}

bool UBannonShotCaller::StartNextPlannedSpot()
{
	if (!Native.startPlannedSpot(MatchTime()))
	{
		return false;
	}
	// Activation IS the call, live-side: the UI / GAS bindings hear it as a called spot.
	OnSpotCalled.Broadcast(FromNativeSpot(Native.active));
	return true;
}

int32 UBannonShotCaller::GetPlannedSpotCount() const
{
	return Native.plannedCount;
}

FBannonSpot UBannonShotCaller::GetPlannedSpot(int32 Index) const
{
	if (Index < 0 || Index >= Native.plannedCount)
	{
		return FBannonSpot{};
	}
	return FromNativeSpot(Native.planned[Index]);
}

void UBannonShotCaller::ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec)
{
	// UE is centimetres, the native laws are metres. One conversion, stated once.
	const float ImpactVelMs = ImpactVelCmPerSec / 100.0f;
	bannon::SpotReportResult R = Native.reportMove(ToNativeKind(Kind), MoveId, ToNativeZone(Zone), MatchTime(), ImpactVelMs);

	switch (R.report)
	{
		case bannon::SPOT_STEP_HIT:
			OnSpotStepHit.Broadcast(R.stepsDone, R.heatGained);
			break;
		case bannon::SPOT_COMPLETED:
			// a completed called spot is a moment — the crowd pops for it
			if (CrowdComponent)
			{
				CrowdComponent->React(EBannonCrowdEvent::SpotCompleted, ImpactVelMs);
			}
			OnSpotCompleted.Broadcast(R.heatGained, R.multiplier);
			// A planned spot that completes hands off to the next planned one — the
			// card plays out as called. (A broken spot does NOT auto-advance: the
			// plan is dead, the booker calls a fresh live spot.) Native.active still
			// holds the completed spot here (reportMove only clears hasSpot).
			if (Native.active.planned && Native.plannedCount > 0)
			{
				StartNextPlannedSpot();
			}
			break;
		case bannon::SPOT_BROKEN:
			OnSpotBroken.Broadcast(R.chaos);
			break;
		default:
			break;
	}
}

FBannonSpot UBannonShotCaller::SuggestSpotForAI(float CrowdHeat01, float Stam01, int32 Seed) const
{
	return FromNativeSpot(bannon::suggestSpot(CrowdHeat01, Stam01, Seed));
}

int32 UBannonShotCaller::GetStepsDone() const
{
	return Native.hasSpot ? Native.stepIndex : 0;
}

int32 UBannonShotCaller::GetStepsTotal() const
{
	return Native.hasSpot ? Native.active.stepCount : 0;
}

float UBannonShotCaller::GetChaos() const
{
	return Native.chaos;
}

int32 UBannonShotCaller::GetLogCount() const
{
	return Native.logCount;
}

FBannonSpotLogEntry UBannonShotCaller::GetLogEntry(int32 Index) const
{
	FBannonSpotLogEntry Out;
	if (Index < 0 || Index >= Native.logCount)
	{
		return Out;
	}
	const bannon::SpotLogEntry& E = Native.log[Index];
	Out.Type = static_cast<EBannonSpotLogType>(E.type);
	Out.Time = E.time;
	Out.StepsDone = E.stepsDone;
	Out.Heat = E.heat;
	return Out;
}

FName UBannonShotCaller::GetGameplayTagForEvent(EBannonShotCallerEvent Event)
{
	switch (Event)
	{
		case EBannonShotCallerEvent::SpotCalled:   return FName(TEXT("Bannon.ShotCaller.SpotCalled"));
		case EBannonShotCallerEvent::SpotStepHit:  return FName(TEXT("Bannon.ShotCaller.SpotStepHit"));
		case EBannonShotCallerEvent::SpotCompleted: return FName(TEXT("Bannon.ShotCaller.SpotCompleted"));
		case EBannonShotCallerEvent::SpotBroken:   return FName(TEXT("Bannon.ShotCaller.SpotBroken"));
		default:                                    return NAME_None;
	}
}

void UBannonShotCaller::ResetForMatch()
{
	Native = bannon::ShotCaller{};
	MatchStartTime = GetWorld() ? GetWorld()->GetTimeSeconds() : 0.0f;
}
