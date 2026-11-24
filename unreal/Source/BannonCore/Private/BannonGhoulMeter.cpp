// Copyright BANNON.
#include "BannonGhoulMeter.h"
#include "BannonFighter.h"

UBannonGhoulMeter::UBannonGhoulMeter()
{
	PrimaryComponentTick.bCanEverTick = true;   // the lingering bleed ticks
}

void UBannonGhoulMeter::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	if (LingeringTimeLeftSec <= 0.0f)
	{
		return;
	}
	LingeringTimeLeftSec -= DeltaTime;
	if (LingeringTimeLeftSec <= 0.0f)
	{
		LingeringTimeLeftSec = 0.0f;
		LingeringWeakenedMult = 1.0f;
		return;
	}
	// The bleed drains HP directly (not through ApplyImpact — a lingering bleed must
	// not re-trigger the ragdoll blend every tick). It NEVER ends the match: the
	// drain stops at 1 HP — ghoul finishers are not match-enders (S1 §2).
	if (ABannonFighter* Fighter = Cast<ABannonFighter>(GetOwner()))
	{
		Fighter->HP = FMath::Max(1.0f, Fighter->HP - LingeringDotPerSec * DeltaTime);
	}
}

void UBannonGhoulMeter::AddMeter(float Amount, EBannonGhoulGainReason Reason)
{
	if (Amount <= 0.0f)
	{
		return;
	}
	const bool bWasFull = IsFull();
	Meter = FMath::Min(MaxMeter, Meter + Amount);
	OnMeterChanged.Broadcast(Meter, Reason);
	if (!bWasFull && IsFull())
	{
		OnMeterFull.Broadcast();
	}
}

void UBannonGhoulMeter::ReportWeaponHit()
{
	AddMeter(WeaponHitGain, EBannonGhoulGainReason::WeaponHit);
}

void UBannonGhoulMeter::ReportWeaponSpot()
{
	AddMeter(WeaponSpotGain, EBannonGhoulGainReason::WeaponSpot);
}

bool UBannonGhoulMeter::CanExecuteFinisher(int32 SlotIndex, EBannonOpponentState VictimState) const
{
	if (!Finishers.IsValidIndex(SlotIndex))
	{
		return false;
	}
	const FBannonGhoulFinisher& Finisher = Finishers[SlotIndex];
	if (Meter < Finisher.MeterCost)
	{
		return false;
	}
	// The pose gate: the victim must be in the required state (Any = any pose).
	if (Finisher.RequiredOpponentState != EBannonOpponentState::Any &&
		Finisher.RequiredOpponentState != VictimState)
	{
		return false;
	}
	return true;
}

bool UBannonGhoulMeter::ExecuteFinisher(int32 SlotIndex, ABannonFighter* Victim, EBannonOpponentState VictimState)
{
	if (!Victim || !CanExecuteFinisher(SlotIndex, VictimState))
	{
		return false;
	}
	const FBannonGhoulFinisher& Finisher = Finishers[SlotIndex];
	// The meter resets to 0 after a finisher (S1 §2).
	Meter = 0.0f;
	OnMeterChanged.Broadcast(Meter, EBannonGhoulGainReason::Other);
	// The lingering effect lands on the VICTIM's meter (every fighter has one).
	if (UBannonGhoulMeter* VictimMeter = Victim->FindComponentByClass<UBannonGhoulMeter>())
	{
		VictimMeter->ApplyLingeringEffect(Finisher.LingeringDurationSec,
			Finisher.LingeringDotPerSec, Finisher.LingeringWeakenedMult);
	}
	OnGhoulFinisher.Broadcast(Finisher.MoveId, Victim);
	return true;
}

void UBannonGhoulMeter::ApplyLingeringEffect(float DurationSec, float DotPerSec, float WeakenedMult)
{
	LingeringTimeLeftSec = FMath::Max(0.0f, DurationSec);
	LingeringDotPerSec = FMath::Max(0.0f, DotPerSec);
	LingeringWeakenedMult = FMath::Max(1.0f, WeakenedMult);
}

float UBannonGhoulMeter::GetWeakenedMultiplier() const
{
	return IsWeakened() ? LingeringWeakenedMult : 1.0f;
}

void UBannonGhoulMeter::ResetForMatch()
{
	Meter = 0.0f;
	LingeringTimeLeftSec = 0.0f;
	LingeringDotPerSec = 0.0f;
	LingeringWeakenedMult = 1.0f;
}
