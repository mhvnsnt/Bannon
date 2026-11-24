// Copyright BANNON.
// BANNON_GHOUL_METER — the Ghoul meter + finishers (S5, from S1 §2).
//
// SOURCE: Ultra Violence Pro Wrestling's Ghoul system, as described in S1 §2 (the
// teardown). The meter (0–100) fills from weapon/deathmatch spots; at full it
// unlocks wrestler-specific ghoul finishers — cinematic body-horror finishers that
// are NOT match-enders. A ghoul finisher is pose-gated (the victim must be in the
// right state — the move row's RequiredOpponentState already carries the vocabulary),
// plays a cinematic close camera on the VICTIM, and leaves a lingering status effect
// (damage over time + weakened). The meter resets to 0 after a finisher.
//
// THE NUMBERS ARE BANNON TUNING: S1 gives the system but no gain numbers. Weapon hit
// +8, weapon spot +20, feed tick +2/s (the feed component drives the tick) — a
// wrestler who works weapons all match fills the meter in roughly a match; a
// wrestler who never touches a weapon never sees a ghoul finisher. Tune live.
//
// PRESENTATION (Mars's no-flashing-score rule): the meter is diegetic/subtle — the
// crowd's bloodlust, the commentary, the wrestler's body language — never a giant
// arcade bar. The delegates below carry the state; the UI decides how quiet to be.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. The finisher
// choreography (the move itself, the close-up trigger) is the caller's job: the
// resolver/choreography plays the move, the level Blueprint binds OnGhoulFinisher to
// the camera director's TriggerCloseUp (on the victim). First real UE compile is the
// UE5/Lyra build program's job.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonMoveData.h"
#include "BannonGhoulMeter.generated.h"

class ABannonFighter;

/** Why the meter filled (the UI / commentary reads the reason). */
UENUM(BlueprintType)
enum class EBannonGhoulGainReason : uint8 { WeaponHit, WeaponSpot, FeedTick, Other };

/** One ghoul finisher slot (3 per wrestler). Each finisher is its own named move
 * (Mars's variation rule: every new animation is a new move with a new name). The
 * pose gate reuses the move row's RequiredOpponentState vocabulary. */
USTRUCT(BlueprintType)
struct FBannonGhoulFinisher
{
	GENERATED_BODY()

	/** The move to execute (a MoveID from the move table — e.g. "weed_whacker"). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	FName MoveId;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	FString DisplayName;

	/** The pose the victim must be in (Any = any pose). The gate reads the victim's
	 * state at execution time — a finisher that needs the victim prone cannot fire
	 * on a standing victim. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	EBannonOpponentState RequiredOpponentState = EBannonOpponentState::Any;

	/** Meter cost (100 = the full meter). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float MeterCost = 100.0f;

	/** The lingering status effect: how long it lasts, the HP/s bleed, and the
	 * damage-taken multiplier while weakened (1.15 = the victim takes 15% more
	 * damage — the resolver reads GetWeakenedMultiplier when it lands; Phase 2
	 * hook, the multiplier is live here now). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float LingeringDurationSec = 20.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float LingeringDotPerSec = 25.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float LingeringWeakenedMult = 1.15f;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonGhoulMeterChangedDelegate, float, Meter, EBannonGhoulGainReason, Reason);
DECLARE_DYNAMIC_MULTICAST_DELEGATE(FBannonGhoulMeterFullDelegate);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonGhoulFinisherDelegate, FName, MoveId, ABannonFighter*, Victim);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonGhoulMeter : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonGhoulMeter();

	/** Meter gain on a weapon hit (BANNON TUNING — S1 gives no numbers). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float WeaponHitGain = 8.0f;

	/** Meter gain on a weapon spot (a full weapon sequence, not one hit). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float WeaponSpotGain = 20.0f;

	/** Meter gain per second while the headlock feed runs (driven by UBannonGhoulFeed). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	float FeedGainPerSec = 2.0f;

	/** The wrestler's 3 ghoul finishers (per-wrestler assignment is follow-up — the
	 * template entries live in assets/data/ghoul/ghoul_finishers.json). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Ghoul")
	TArray<FBannonGhoulFinisher> Finishers;

	/** The meter, 0–100. No decay — it only falls when a finisher spends it. */
	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	float GetMeter() const { return Meter; }

	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	bool IsFull() const { return Meter >= MaxMeter; }

	/** Add meter (clamped to the max; fires OnMeterChanged, and OnMeterFull when the
	 * meter fills). The resolver calls ReportWeaponHit / ReportWeaponSpot; the feed
	 * component calls AddMeter directly with FeedTick. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void AddMeter(float Amount, EBannonGhoulGainReason Reason);

	/** A weapon hit landed (the resolver's call): +WeaponHitGain. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void ReportWeaponHit();

	/** A weapon spot completed: +WeaponSpotGain. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void ReportWeaponSpot();

	/** Can this finisher fire on this victim right now — meter enough AND the victim
	 * in the required pose? */
	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	bool CanExecuteFinisher(int32 SlotIndex, EBannonOpponentState VictimState) const;

	/** Fire a ghoul finisher: spends the meter (reset to 0), applies the lingering
	 * effect to the victim, and fires OnGhoulFinisher (the caller plays the move;
	 * the level Blueprint triggers the close-up on the victim). False when the
	 * meter is short, the pose gate fails, or the slot is invalid. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	bool ExecuteFinisher(int32 SlotIndex, ABannonFighter* Victim, EBannonOpponentState VictimState);

	/** Apply a lingering status effect to THIS fighter (called on the victim's meter
	 * by the attacker's ExecuteFinisher). The bleed ticks in TickComponent. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void ApplyLingeringEffect(float DurationSec, float DotPerSec, float WeakenedMult);

	/** Damage-taken multiplier while the lingering effect runs (1.0 normally). The
	 * resolver reads this when scaling damage onto this fighter (Phase 2 hook). */
	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	float GetWeakenedMultiplier() const;

	UFUNCTION(BlueprintPure, Category="Bannon|Ghoul")
	bool IsWeakened() const { return LingeringTimeLeftSec > 0.0f; }

	/** Clear the meter and any lingering effect. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Ghoul")
	void ResetForMatch();

	UPROPERTY(BlueprintAssignable, Category="Bannon|Ghoul") FBannonGhoulMeterChangedDelegate OnMeterChanged;
	UPROPERTY(BlueprintAssignable, Category="Bannon|Ghoul") FBannonGhoulMeterFullDelegate OnMeterFull;
	UPROPERTY(BlueprintAssignable, Category="Bannon|Ghoul") FBannonGhoulFinisherDelegate OnGhoulFinisher;

protected:
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	static constexpr float MaxMeter = 100.0f;

	UPROPERTY()
	float Meter = 0.0f;

	/** The lingering effect running on this fighter (0 = none). */
	float LingeringTimeLeftSec = 0.0f;
	float LingeringDotPerSec = 0.0f;
	float LingeringWeakenedMult = 1.0f;
};
