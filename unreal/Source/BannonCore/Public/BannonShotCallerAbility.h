// Copyright BANNON.
// GA_BANNON_SPOTCOMPLETED — the real GameplayAbility for the Shot Caller (W5).
//
// THE BINDING (two halves, both real):
//   - TAGS: this ability carries AbilityTag Bannon.ShotCaller.SpotCompleted (the tag
//     UBannonShotCaller::GetGameplayTagForEvent returns for a completion), and holds
//     Bannon.ShotCaller.SpotBonus on the match manager's AbilitySystemComponent while
//     the bonus window is live. Both tags are registered in
//     unreal/Config/DefaultGameplayTags.ini, so RequestGameplayTag resolves them
//     instead of logging a warning.
//   - DELEGATES: the match manager binds UBannonShotCaller's OnSpotCompleted delegate
//     to AbilitySystem->TryActivateAbilityByClass on this class (see
//     ABannonMatchManager::BeginPlay). A completed spot IS the activation event —
//     the GAS seam the BannonCombatTiming.h comment described, now with an ability
//     on the other side of it.
//
// THE EFFECT: for BonusDurationSeconds after a completed spot, the resolver's damage
// path reads x1.10 (the hot-room crowd ceiling, same law). The bonus rides as a loose
// gameplay tag because Bannon has no attribute set yet — there is no attribute for a
// GameplayEffect modifier to target. When attributes land, this becomes a duration
// GameplayEffect with a damage modifier and the tag becomes its granted tag; the
// resolver's read (HasMatchingGameplayTag) stays the same either way.
//
// RETRIGGER: a second completed spot inside the window refreshes it
// (bRetriggerInstancedAbility — the ASC cancels the running instance, which drops
// the tag in EndAbility, then re-activates, which re-adds it and restarts the timer).
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. Needs the
// first real UE compile (GameplayAbilities module dep added to BannonCore.Build.cs).
#pragma once

#include "CoreMinimal.h"
#include "Abilities/GameplayAbility.h"
#include "GameplayTagContainer.h"
#include "TimerManager.h"
#include "BannonShotCallerAbility.generated.h"

UCLASS()
class BANNONCORE_API UBannonShotCallerAbility : public UGameplayAbility
{
	GENERATED_BODY()

public:
	UBannonShotCallerAbility();

	/** The tag this ability holds on the ASC while the spot bonus is live.
	 * UBannonCombatResolver reads it (HasMatchingGameplayTag) as its x1.10 window. */
	static FGameplayTag GetSpotBonusTag();

	/** How long the bonus window lasts after a completed spot (seconds). */
	UPROPERTY(EditDefaultsOnly, BlueprintReadOnly, Category="Bannon|ShotCaller")
	float BonusDurationSeconds = 10.0f;

	virtual void ActivateAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, const FGameplayEventData* TriggerEventData) override;
	virtual void EndAbility(const FGameplayAbilitySpecHandle Handle, const FGameplayAbilityActorInfo* ActorInfo, const FGameplayAbilityActivationInfo ActivationInfo, bool bReplicateEndAbility, bool bWasCancelled) override;

private:
	/** The window ran out: drop the tag, end the ability. */
	UFUNCTION()
	void OnBonusExpired();

	FTimerHandle BonusTimerHandle;
	FGameplayAbilitySpecHandle ActiveHandle;
	bool bBonusActive = false;
};
