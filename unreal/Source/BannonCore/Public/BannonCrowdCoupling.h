// Copyright BANNON.
// Crowd-momentum coupling (gap-plan P8) — the crowd feeds the wrestlers, not just the speakers.
// A per-fighter component: every tick it reads the crowd's Excitement/Investment (UBannonCrowd)
// and turns them into small, bounded performance modifiers via the tested native law in
// bannon_crowd.h (crowdPerformanceMods). Design DNA from Neckbreaker's Crowd Momentum — "the
// unique system influences your performance" (see docs/northstars/NECKBREAKER_DEEP_DIVE.md).
//
// WHAT IS WIRED, HONESTLY (updated W5, 2026-11-19):
//   - Stamina regen: FULLY WIRED, AND CALLED. The coupling writes the owning fighter's
//     StaminaRegenMultiplier every tick (0.80x in a dead room, 1.40x with the arena standing),
//     ABannonFighter::RegenStamina applies it, and ABannonFighter::Tick CALLS RegenStamina
//     every tick (W5 — before that, nothing in C++ called it and the path was dead).
//   - Kickouts: WIRED AT THE LAW, AND CALLED. UBannonLaws::PinKickoutWithCrowd takes the crowd's
//     Excitement/Investment and adds the kickout bonus to the pin reserve — a wrestler who
//     stays down in a dead room kicks out when the arena is standing. UBannonCombatResolver::
//     ResolvePin routes pin resolution through it (W5). KickoutBonus here exposes the same
//     number for HUD/AI.
//   - Damage: WIRED, CONSUMER LIVE. OutgoingDamageMult (0.95x..1.10x) is read by
//     UBannonCombatResolver::ScaleDamageByCrowd on every resolved hit (W5) — the
//     strike-resolution read this comment used to name as a follow-up.
//   - CrowdFavor (0..1) is the KoC2-style "please the crowd" value: the same number a
//     career/booker layer spends on advancement. Readers: UBannonCombatResolver::
//     GetCrowdFavor, and the KoC2 crowd spec (docs/koc2/KOC2-CROWD-WIRING-SPEC.md §3.1,
//     W5). One crowd, two directions.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonCrowdCoupling.generated.h"

class UBannonCrowd;
class ABannonFighter;

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonCrowdCoupling : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonCrowdCoupling();

	/** The crowd this fighter plays to (auto-found on BeginPlay if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Crowd")
	UBannonCrowd* Crowd = nullptr;

	/** Stamina-regen multiplier from the crowd right now (0.80x .. 1.40x). Written onto the fighter every tick. */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	float GetStaminaRegenMult() const { return StaminaRegenMult; }

	/** Outgoing-damage multiplier from the crowd right now (0.95x .. 1.10x). See header comment for the consumer. */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	float GetOutgoingDamageMult() const { return OutgoingDamageMult; }

	/** Pin-kickout reserve bonus from the crowd right now (0 .. 0.15). */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	float GetKickoutBonus() const { return KickoutBonus; }

	/** Crowd favor 0..1 — the KoC2-style "please the crowd" value, for career/booker layers. */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	float GetCrowdFavor() const { return CrowdFavor; }

protected:
	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	float StaminaRegenMult = 1.0f;
	float OutgoingDamageMult = 1.0f;
	float KickoutBonus = 0.0f;
	float CrowdFavor = 0.0f;
};
