// Copyright BANNON.
#include "BannonCombatTiming.h"

EBannonReversalQuality UBannonCombatTimingLibrary::EvaluateReversal(EBannonAttackType AttackType,
	EBannonAttackType PressedType, float AttackPhase, float DistanceCm,
	float CounterWindowScale, bool bUsePerfectTier)
{
	// 2K's rule: the button must match the attack type (light / heavy / grab).
	if (AttackType != PressedType)
	{
		return EBannonReversalQuality::Missed;
	}
	if (DistanceCm > BannonTiming::ReversalMaxRange)
	{
		return EBannonReversalQuality::Missed;
	}
	// Web rule: phase 0.06 -> 0.06 + 0.36 x counterWindow.
	const float WindowEnd = BannonTiming::ReversalWindowStart
		+ BannonTiming::ReversalWindowLength * FMath::Max(0.0f, CounterWindowScale);
	if (AttackPhase < BannonTiming::ReversalWindowStart || AttackPhase > WindowEnd)
	{
		return EBannonReversalQuality::Missed;
	}
	if (bUsePerfectTier && AttackPhase <= BannonTiming::ReversalWindowStart + BannonTiming::ReversalPerfectLength)
	{
		return EBannonReversalQuality::Perfect;
	}
	return EBannonReversalQuality::Good;
}

bool UBannonCombatTimingLibrary::IsReversalPromptShowing(float AttackPhase, float DistanceCm,
	float CounterWindowScale)
{
	if (DistanceCm > BannonTiming::ReversalMaxRange)
	{
		return false;
	}
	const float WindowEnd = BannonTiming::ReversalWindowStart
		+ BannonTiming::ReversalWindowLength * FMath::Max(0.0f, CounterWindowScale);
	return AttackPhase >= BannonTiming::ReversalWindowStart && AttackPhase <= WindowEnd;
}

bool UBannonCombatTimingLibrary::RollAIReversal(float AttackPhase, float DistanceCm, float Stamina01)
{
	// Web rule: the AI reads a slightly tighter window (0.10-0.40) and rolls
	// 0.05 + 0.06 x stamina fraction per evaluation tick.
	if (AttackPhase < 0.10f || AttackPhase > 0.40f || DistanceCm > BannonTiming::ReversalMaxRange)
	{
		return false;
	}
	const float Chance = 0.05f + 0.06f * FMath::Clamp(Stamina01, 0.0f, 1.0f);
	return FMath::FRand() < Chance;
}

bool UBannonCombatTimingLibrary::CanFirePayback(FName PaybackId, const FBannonFighterCombatState& State)
{
	// Trigger conditions from the payback table (moveset2k.ts PAYBACKS_2K).
	if (PaybackId == TEXT("resiliency"))
	{
		return State.bIsPinned || State.bIsSubmitted || State.bIsBeingEliminated;
	}
	if (PaybackId == TEXT("iron_jaw"))
	{
		return State.bIsStunned;
	}
	if (PaybackId == TEXT("adrenaline_rush"))
	{
		return State.bIsDowned;
	}
	if (PaybackId == TEXT("dirty_breaker"))
	{
		return State.bAttackIncoming;
	}
	if (PaybackId == TEXT("move_thief"))
	{
		return State.bOpponentHasFinisherStored;
	}
	if (PaybackId == TEXT("low_blow") || PaybackId == TEXT("poison_mist")
		|| PaybackId == TEXT("power_of_the_punch") || PaybackId == TEXT("fireball")
		|| PaybackId == TEXT("soul_siphon") || PaybackId == TEXT("powder"))
	{
		return State.bIsCloseToOpponent;
	}
	// blackout, comeback, run_in, rage, paparazzi, freeze, bully, ref_bump:
	// any time, when the payback is ready.
	return true;
}

float UBannonCombatTimingLibrary::MomentumForMove(const FBannonMoveRow& Move)
{
	// Light moves feed the meter slowly, heavy moves feed it fast.
	// Power -1 (not a damage move) feeds the minimum.
	if (Move.Power < 0)
	{
		return 2.0f;
	}
	return 2.0f + (Move.Power / 100.0f) * 10.0f; // 2..12
}

UBannonTwoMeterComponent::UBannonTwoMeterComponent()
{
	PrimaryComponentTick.bCanEverTick = true;
	EquippedPaybacks.Init(NAME_None, BannonMoveset::MaxPaybacks);
}

void UBannonTwoMeterComponent::BeginPlay()
{
	Super::BeginPlay();
	if (EquippedPaybacks.Num() != BannonMoveset::MaxPaybacks)
	{
		EquippedPaybacks.SetNum(BannonMoveset::MaxPaybacks);
	}
}

void UBannonTwoMeterComponent::TickComponent(float DeltaTime, ELevelTick TickType,
	FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	ReversalLockoutRemaining = FMath::Max(0.0f, ReversalLockoutRemaining - DeltaTime);
	ReversalCooldownRemaining = FMath::Max(0.0f, ReversalCooldownRemaining - DeltaTime);
	if (StunSecondsLeft > 0.0f)
	{
		StunSecondsLeft = FMath::Max(0.0f, StunSecondsLeft - DeltaTime);
		StunGauge = StunSecondsLeft / BannonTiming::GetUpSeconds;
	}
	if (DazeSecondsLeft > 0.0f)
	{
		DazeSecondsLeft = FMath::Max(0.0f, DazeSecondsLeft - DeltaTime);
		DazeGauge = DazeSecondsLeft / (BannonTiming::GetUpSeconds * BannonTiming::DazeDurationMultiplier);
	}
}

void UBannonTwoMeterComponent::AddMeterGain(float Amount)
{
	// The signature meter fills 50% faster than the finisher meter (Mars).
	const float PrevSignature = SignatureMeter;
	SignatureMeter = FMath::Clamp(SignatureMeter + Amount * BannonTiming::SignatureGainMultiplier, 0.0f, 100.0f);
	if (!FMath::IsNearlyEqual(PrevSignature, SignatureMeter))
	{
		OnSignatureMeterChanged.Broadcast(SignatureMeter);
	}
	if (SignatureMeter >= 100.0f && !bSignatureReadyBroadcast)
	{
		bSignatureReadyBroadcast = true;
		OnSignatureReady.Broadcast();
	}
	// Finisher progress fills at the baseline rate; each full 100 earns a stock.
	FinisherProgress += Amount * BannonTiming::FinisherGainMultiplier;
	while (FinisherProgress >= 100.0f && FinisherStocks < BannonMoveset::FinisherStocks)
	{
		FinisherProgress -= 100.0f;
		++FinisherStocks;
		OnFinisherReady.Broadcast();
	}
	FinisherProgress = FMath::Clamp(FinisherProgress, 0.0f, 100.0f);
}

void UBannonTwoMeterComponent::AddMomentumForMove(const FBannonMoveRow& Move)
{
	const float Gain = UBannonCombatTimingLibrary::MomentumForMove(Move);
	Momentum = FMath::Clamp(Momentum + Gain, 0.0f, 100.0f);
	AddMeterGain(Gain);
}

void UBannonTwoMeterComponent::AddMomentum(float Amount)
{
	Momentum = FMath::Clamp(Momentum + Amount, 0.0f, 100.0f);
	AddMeterGain(Amount);
}

void UBannonTwoMeterComponent::AddTauntMomentum()
{
	AddMomentum(BannonTiming::TauntMomentumGain);
}

bool UBannonTwoMeterComponent::UseSignature()
{
	if (!CanUseSignature())
	{
		return false;
	}
	SignatureMeter = 0.0f;
	bSignatureReadyBroadcast = false;
	OnSignatureMeterChanged.Broadcast(SignatureMeter);
	// Landing a Signature fills one finisher stock (Mars's rule).
	if (FinisherStocks < BannonMoveset::FinisherStocks)
	{
		++FinisherStocks;
		OnFinisherReady.Broadcast();
	}
	return true;
}

bool UBannonTwoMeterComponent::UseFinisher()
{
	if (!CanUseFinisher())
	{
		return false;
	}
	--FinisherStocks;
	return true;
}

bool UBannonTwoMeterComponent::UseSuperFinisher()
{
	if (!CanUseSuperFinisher())
	{
		return false;
	}
	FinisherStocks = 0;
	FinisherProgress = 0.0f;
	return true;
}

void UBannonTwoMeterComponent::SwitchPrimaryPayback(int32 NewPrimary)
{
	if (NewPrimary < 0 || NewPrimary >= BannonMoveset::MaxPaybacks)
	{
		return;
	}
	PrimaryPayback = NewPrimary;
	// Readiness is re-evaluated by the next UpdatePaybackReadiness call.
	bPaybackReadyBroadcast = false;
}

FName UBannonTwoMeterComponent::GetPrimaryPaybackId() const
{
	if (PrimaryPayback < 0 || PrimaryPayback >= EquippedPaybacks.Num())
	{
		return NAME_None;
	}
	return EquippedPaybacks[PrimaryPayback];
}

bool UBannonTwoMeterComponent::UsePayback(const FBannonFighterCombatState& State)
{
	const FName PaybackId = GetPrimaryPaybackId();
	if (PaybackId.IsNone() || !bPaybackReady)
	{
		return false;
	}
	if (!UBannonCombatTimingLibrary::CanFirePayback(PaybackId, State))
	{
		return false;
	}
	bPaybackReady = false;
	bPaybackReadyBroadcast = false;
	return true;
}

void UBannonTwoMeterComponent::UpdatePaybackReadiness(float Vitality01)
{
	// 2K's rule (manual): the payback is ready when the Special meter is
	// higher than Vitality. The Special meter here is the signature meter.
	const bool bReady = !GetPrimaryPaybackId().IsNone()
		&& (SignatureMeter / 100.0f) > FMath::Clamp(Vitality01, 0.0f, 1.0f);
	if (bReady && !bPaybackReady)
	{
		bPaybackReady = true;
		if (!bPaybackReadyBroadcast)
		{
			bPaybackReadyBroadcast = true;
			OnPaybackReady.Broadcast();
		}
	}
	else if (!bReady)
	{
		bPaybackReady = false;
		bPaybackReadyBroadcast = false;
	}
}

void UBannonTwoMeterComponent::NoteReversalMissed()
{
	ReversalLockoutRemaining = BannonTiming::ReversalLockoutSeconds;
}

void UBannonTwoMeterComponent::NoteReversalSuccess(EBannonReversalQuality Quality)
{
	ReversalCooldownRemaining = BannonTiming::ReversalCooldownSeconds;
	float Gain = BannonTiming::ReversalMomentumGain;
	if (Quality == EBannonReversalQuality::Perfect)
	{
		Gain += BannonTiming::ReversalPerfectBonus;
	}
	AddMomentum(Gain);
}

void UBannonTwoMeterComponent::ApplyStun()
{
	StunSecondsLeft = BannonTiming::GetUpSeconds;
	StunGauge = 1.0f;
}

void UBannonTwoMeterComponent::ApplyDaze()
{
	DazeSecondsLeft = BannonTiming::GetUpSeconds * BannonTiming::DazeDurationMultiplier;
	DazeGauge = 1.0f;
}

void UBannonTwoMeterComponent::MashOut()
{
	// Each tap shaves MashShaveSeconds off whichever gauge is active
	// (stun first, then daze — the web rule is one gauge at a time).
	if (StunSecondsLeft > 0.0f)
	{
		StunSecondsLeft = FMath::Max(0.0f, StunSecondsLeft - BannonTiming::MashShaveSeconds);
		StunGauge = StunSecondsLeft / BannonTiming::GetUpSeconds;
	}
	else if (DazeSecondsLeft > 0.0f)
	{
		DazeSecondsLeft = FMath::Max(0.0f, DazeSecondsLeft - BannonTiming::MashShaveSeconds);
		DazeGauge = DazeSecondsLeft / (BannonTiming::GetUpSeconds * BannonTiming::DazeDurationMultiplier);
	}
}
