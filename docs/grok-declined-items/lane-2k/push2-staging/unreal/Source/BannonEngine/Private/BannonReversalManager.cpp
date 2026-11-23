// Copyright BANNON.
#include "BannonReversalManager.h"

void UBannonReversalManager::ExecuteReversal(FName ReversalType)
{
    if (ReversalType == "Breaker") { UE_LOG(LogTemp, Log, TEXT("Executing Breaker")); }
    else if (ReversalType == "Block") { UE_LOG(LogTemp, Log, TEXT("Executing Block")); }
    else if (ReversalType == "Dodge") { UE_LOG(LogTemp, Log, TEXT("Executing Dodge")); }
    else if (ReversalType == "MidMove") { UE_LOG(LogTemp, Log, TEXT("Executing MidMove")); }
}

EBannonReversalQuality UBannonReversalManager::TryReversal(AActor* Defender, EBannonAttackType AttackType,
	EBannonAttackType PressedType, float AttackPhase, float DistanceCm, float CounterWindowScale)
{
	const EBannonReversalQuality Quality = UBannonCombatTimingLibrary::EvaluateReversal(
		AttackType, PressedType, AttackPhase, DistanceCm, CounterWindowScale);
	if (Quality != EBannonReversalQuality::Missed)
	{
		// The visual follows the quality: a Perfect reversal is a Breaker
		// (the attacker is cut cold), a Good one is a Dodge (the defender
		// slips the attack and the attacker stumbles).
		ExecuteReversal(Quality == EBannonReversalQuality::Perfect ? TEXT("Breaker") : TEXT("Dodge"));
	}
	OnReversalResolved.Broadcast(Quality, AttackType, Defender);
	return Quality;
}
