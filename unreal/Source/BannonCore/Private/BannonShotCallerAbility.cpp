// Copyright BANNON.
#include "BannonShotCallerAbility.h"
#include "AbilitySystemComponent.h"
#include "Engine/World.h"
#include "TimerManager.h"

UBannonShotCallerAbility::UBannonShotCallerAbility()
{
	// One instance per actor (the match manager): a second completed spot inside the
	// window retriggers this same instance instead of stacking a second bonus.
	InstancingPolicy = EGameplayAbilityInstancingPolicy::InstancedPerActor;
	bRetriggerInstancedAbility = true;
	// The tag for the moment this ability answers — the same name
	// UBannonShotCaller::GetGameplayTagForEvent returns for SpotCompleted.
	AbilityTags.AddTag(FGameplayTag::RequestGameplayTag(FName(TEXT("Bannon.ShotCaller.SpotCompleted"))));
}

FGameplayTag UBannonShotCallerAbility::GetSpotBonusTag()
{
	return FGameplayTag::RequestGameplayTag(FName(TEXT("Bannon.ShotCaller.SpotBonus")));
}

void UBannonShotCallerAbility::ActivateAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, const FGameplayEventData* TriggerEventData)
{
	ActiveHandle = Handle;
	UAbilitySystemComponent* ASC = ActorInfo ? ActorInfo->AbilitySystemComponent.Get() : nullptr;
	if (!ASC)
	{
		EndAbility(Handle, ActorInfo, ActivationInfo, true, true);
		return;
	}
	// The bonus is a loose tag (no attribute set exists yet for a GameplayEffect
	// modifier to target — see the header). Adding it twice is a no-op, so a
	// retrigger inside the window just restarts the timer below.
	ASC->AddLooseGameplayTag(GetSpotBonusTag());
	bBonusActive = true;

	UWorld* World = GetWorld();
	if (!World && ActorInfo && ActorInfo->AvatarActor.IsValid())
	{
		World = ActorInfo->AvatarActor->GetWorld();
	}
	if (World)
	{
		World->GetTimerManager().SetTimer(BonusTimerHandle, this, &UBannonShotCallerAbility::OnBonusExpired, BonusDurationSeconds, false);
	}
	else
	{
		// No world to time the window in — end at once rather than hold the tag forever.
		OnBonusExpired();
	}
}

void UBannonShotCallerAbility::OnBonusExpired()
{
	if (CurrentActorInfo)
	{
		if (UAbilitySystemComponent* ASC = CurrentActorInfo->AbilitySystemComponent.Get())
		{
			ASC->RemoveLooseGameplayTag(GetSpotBonusTag());
		}
	}
	bBonusActive = false;
	EndAbility(ActiveHandle, CurrentActorInfo, CurrentActivationInfo, true, false);
}

void UBannonShotCallerAbility::EndAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, bool bReplicateEndAbility, bool bWasCancelled)
{
	// Whatever ends the ability — the timer, a cancel, a retrigger — the tag comes off
	// here, so the bonus can never outlive the ability that grants it.
	if (UWorld* World = GetWorld())
	{
		World->GetTimerManager().ClearTimer(BonusTimerHandle);
	}
	if (bBonusActive)
	{
		if (UAbilitySystemComponent* ASC = ActorInfo ? ActorInfo->AbilitySystemComponent.Get() : nullptr)
		{
			ASC->RemoveLooseGameplayTag(GetSpotBonusTag());
		}
		bBonusActive = false;
	}
	Super::EndAbility(Handle, ActorInfo, ActivationInfo, bReplicateEndAbility, bWasCancelled);
}
