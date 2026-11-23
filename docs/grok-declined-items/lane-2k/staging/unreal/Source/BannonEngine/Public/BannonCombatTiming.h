// Copyright BANNON.
// Combat timing: reversal windows, chain-grapple windows, the 2K26
// two-meter system (5 Signature + 5 Finisher slots), paybacks, and the
// stun/daze get-up gauges — as Unreal code.
//
// WHERE THE NUMBERS COME FROM (nothing here is guessed where Bannon already
// has a number):
//   * Reversal window, lockout, cooldown, range, momentum/poise, hitstop
//     and the stun mash — measured from the web build's v154 reversal
//     (BANNON_v150.html, window.__tryReversal / __stunMash): the window is
//     attack phase 0.06 -> 0.06 + 0.36 x counterWindow (persona scale,
//     neutral 1.0), range 1.9 m, mistimed = 1.1 s lockout, success cooldown
//     2.4 s, success = attacker stumbles, poise -28, defender momentum +16,
//     hitstop 0.07 s; each mash tap shaves 0.14 s off the 3 s get-up clock.
//   * The two-meter rules — Mars's own words in
//     docs/controls_and_mechanics_spec.md: 5 signature slots, 5 finisher
//     slots, a momentum/spirit meter that fills by performing moves and
//     reversing (taunts boost it), using a signature fills one finisher
//     stock, and the signature meter fills 50% faster than the finisher
//     meter. The 3-stock finisher spend (1 stock = finisher, all 3 = Super
//     Finisher) is 2K25's flow, kept under 2K26's 5+5 slots (see
//     BannonMoveData.h / moveset2k.ts).
//   * The stun/daze gauges — Mars's spec in the same doc: a yellow circle
//     gauge over a stunned fighter's head that drains as you tap buttons,
//     LB to get up once it is empty; a purple circle gauge for daze, which
//     lasts longer and leaves the fighter groggy longer. The daze duration
//     (2x stun) is a TUNABLE_DEFAULT — Mars said "longer", not how much.
//   * Chain-grapple and combo-link windows have no source number yet; they
//     are TUNABLE_DEFAULTs, marked as such, for the first playtest to set.
//   * The Perfect tier (first part of the reversal window pays bonus
//     momentum) is Bannon's extension on top of the web rule, flagged with
//     bUsePerfectTier so it can be switched off.
//
// GAS HOOKS (Lyra matrix: GAS is the DELIVERY mechanism, the native laws
// stay the authority): UBannonTwoMeterComponent broadcasts
// OnSignatureReady / OnFinisherReady / OnPaybackReady / OnMeterChanged.
// A GameplayAbility binds those delegates to activate (see
// docs/UE_INPUT_MAPPING_2K.md for the ability map). This module does not
// depend on GameplayAbilities itself — the abilities live in the feature
// that adds them, and these delegates are the seam.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "Kismet/BlueprintFunctionLibrary.h"
#include "BannonMoveData.h"
#include "BannonCombatTiming.generated.h"

/** Timing numbers. Phase windows are fractions of the attack (0 = windup
 * start, 1 = impact done), matching the web build's attackPhase. */
namespace BannonTiming
{
	/** Reversal window opens this far into the attack (web: 0.06). */
	constexpr float ReversalWindowStart = 0.06f;
	/** Reversal window length, in attack phase (web: 0.36 x counterWindow). */
	constexpr float ReversalWindowLength = 0.36f;
	/** The Perfect tier: the first part of the window pays bonus momentum. */
	constexpr float ReversalPerfectLength = 0.12f;
	/** Max range for a reversal (web: 1.9 m). */
	constexpr float ReversalMaxRange = 190.0f; // cm (1.9 m)
	/** Mistimed reversal = this long unable to reverse again (web: 1.1 s). */
	constexpr float ReversalLockoutSeconds = 1.1f;
	/** Successful reversal = this long before the next one (web: 2.4 s). */
	constexpr float ReversalCooldownSeconds = 2.4f;
	/** Momentum gained on a successful reversal (web: +16). */
	constexpr float ReversalMomentumGain = 16.0f;
	/** Extra momentum for a Perfect reversal (Bannon extension). */
	constexpr float ReversalPerfectBonus = 8.0f;
	/** Poise lost by the attacker on a reversed attack (web: -28). */
	constexpr float ReversalPoiseDamage = 28.0f;
	/** Hitstop on a reversal (web: 0.07 s). */
	constexpr float ReversalHitstopSeconds = 0.07f;
	/** Get-up clock for a knocked-down fighter (web: 3.0 s). */
	constexpr float GetUpSeconds = 3.0f;
	/** Each mash tap shaves this much off the get-up clock (web: 0.14 s). */
	constexpr float MashShaveSeconds = 0.14f;
	/** Daze lasts this many times longer than stun (TUNABLE_DEFAULT). */
	constexpr float DazeDurationMultiplier = 2.0f;
	/** Chain-grapple transition window (TUNABLE_DEFAULT — no source yet). */
	constexpr float ChainTransitionWindowSeconds = 0.5f;
	/** Time to press the next hit of a combo chain (TUNABLE_DEFAULT). */
	constexpr float ComboLinkWindowSeconds = 0.35f;
	/** Signature meter gain multiplier vs the finisher meter (Mars: the
	 * signature meter fills 50% faster). */
	constexpr float SignatureGainMultiplier = 1.5f;
	/** Finisher meter gain multiplier (baseline 1.0). */
	constexpr float FinisherGainMultiplier = 1.0f;
	/** Momentum gained from a taunt (Mars: taunts boost momentum). */
	constexpr float TauntMomentumGain = 6.0f;
}

/** What kind of attack is incoming — 2K's reversal rule is "press the button
 * matching the attack type" (light / heavy / grab). */
UENUM(BlueprintType)
enum class EBannonAttackType : uint8
{
	Light,
	Heavy,
	Grab
};

/** How well a reversal was timed. */
UENUM(BlueprintType)
enum class EBannonReversalQuality : uint8
{
	/** Outside the window, wrong button, out of range, or on lockout/cooldown. */
	Missed,
	/** Inside the window. */
	Good,
	/** Inside the first part of the window (bonus momentum). */
	Perfect
};

/** The fighter's combat state, for payback trigger checks. Fill it from the
 * fighter each time a payback is attempted — the checks are pure functions
 * of this struct, so the AI and the player use the same rules. */
USTRUCT(BlueprintType)
struct FBannonFighterCombatState
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsDowned = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsStunned = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsDazed = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsPinned = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsSubmitted = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsBeingEliminated = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsInGrapple = false;
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bIsCloseToOpponent = false;
	/** The opponent has a finisher stored (for Move Thief). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bOpponentHasFinisherStored = false;
	/** An attack is incoming right now (for Dirty Breaker). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite) bool bAttackIncoming = false;
};

/** Pure timing evaluations — no state, so the player, the AI and tests all
 * use the same rules. */
UCLASS()
class BANNONENGINE_API UBannonCombatTimingLibrary : public UBlueprintFunctionLibrary
{
	GENERATED_BODY()

public:
	/** Evaluate a reversal attempt against the web build's rule.
	 * AttackPhase is the attacker's phase (0..1); PressedType must match the
	 * incoming attack's type (2K's rule); DistanceCm must be within range;
	 * CounterWindowScale is the persona multiplier (neutral 1.0).
	 * Returns the quality; Missed covers every failure mode. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Timing")
	static EBannonReversalQuality EvaluateReversal(EBannonAttackType AttackType,
		EBannonAttackType PressedType, float AttackPhase, float DistanceCm,
		float CounterWindowScale = 1.0f, bool bUsePerfectTier = true);

	/** Is the reversal prompt showing right now (the Y-button flash over the
	 * fighter's head)? Same window as EvaluateReversal, without the button
	 * check — the prompt is what tells the player WHEN to press. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Timing")
	static bool IsReversalPromptShowing(float AttackPhase, float DistanceCm,
		float CounterWindowScale = 1.0f);

	/** The AI's reversal roll (web rule: chance scales with stamina).
	 * Called once per evaluation tick while the window is open. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Timing")
	static bool RollAIReversal(float AttackPhase, float DistanceCm, float Stamina01);

	/** Can this payback fire right now, given the fighter's state?
	 * (Resiliency needs a pin/submission/elimination in progress, Iron Jaw
	 * needs stun, Adrenaline Rush needs downed, Dirty Breaker needs an
	 * incoming attack, Move Thief needs a stored opponent finisher, the
	 * close-range ones need the opponent close.) */
	UFUNCTION(BlueprintCallable, Category="Bannon|Timing")
	static bool CanFirePayback(FName PaybackId, const FBannonFighterCombatState& State);

	/** Momentum gained from landing a move: scales with the move's power
	 * (a light jab feeds the meter slowly, a heavy slam feeds it fast). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Timing")
	static float MomentumForMove(const FBannonMoveRow& Move);
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonMeterChangedSignature, float, NewValue);
DECLARE_DYNAMIC_MULTICAST_DELEGATE(FBannonMeterReadySignature);

/** The 2K26 two-meter system, per fighter, plus the reversal cooldowns and
 * the stun/daze gauges that gate the same inputs.
 *
 * TWO METERS (2K26): the Signature meter (0-100) and the Finisher meter
 * (0-3 stocks) are independent, with different inputs. Landing moves and
 * reversing feeds both; the signature meter fills 50% faster (Mars's rule).
 * Landing a Signature fills one finisher stock (Mars's rule). Spend 1 stock
 * for a Finisher, all 3 for the Super Finisher (2K25's flow).
 *
 * PAYBACKS: two equipped, one primary (switchable mid-match). A payback
 * becomes ready when the Special meter passes Vitality (2K's rule, per the
 * manual: "if it's higher than your Vitality, you can spend it on a
 * Payback instead") — here the Special meter IS the signature meter, and
 * Vitality is the fighter's health fraction, both supplied by the fighter.
 *
 * Attach to the fighter. The GAS seam is the delegates: a GameplayAbility
 * binds OnSignatureReady / OnFinisherReady / OnPaybackReady to activate,
 * and calls UseSignature / UseFinisher / UseSuperFinisher / UsePayback to
 * spend. The component never references GAS types itself. */
UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONENGINE_API UBannonTwoMeterComponent : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonTwoMeterComponent();

	virtual void TickComponent(float DeltaTime, ELevelTick TickType,
		FActorComponentTickFunction* ThisTickFunction) override;

	/** Signature meter, 0-100. Full meter lets you hit a Signature. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Meters")
	float SignatureMeter = 0.0f;

	/** Finisher stocks, 0-3. 1 stock = a finisher, 3 stocks = the Super Finisher. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Meters")
	int32 FinisherStocks = 0;

	/** Momentum/spirit, 0-100 (the shared feed: moves, reversals, taunts). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Meters")
	float Momentum = 0.0f;

	/** The two equipped paybacks (PaybackIds, or None). Index 0/1. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Paybacks")
	TArray<FName> EquippedPaybacks;

	/** Which payback slot is primary (0 or 1) — switchable mid-match. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Paybacks")
	int32 PrimaryPayback = 0;

	/** True while the primary payback is ready to fire. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Paybacks")
	bool bPaybackReady = false;

	/** Fired when the signature meter fills. GAS hook: GA_Bannon_Signature. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Meters")
	FBannonMeterReadySignature OnSignatureReady;

	/** Fired when a finisher stock is gained. GAS hook: GA_Bannon_Finisher. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Meters")
	FBannonMeterReadySignature OnFinisherReady;

	/** Fired when the primary payback becomes ready. GAS hook: GA_Bannon_Payback. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Meters")
	FBannonMeterReadySignature OnPaybackReady;

	/** Fired whenever the signature meter changes (HUD updates). */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Meters")
	FBannonMeterChangedSignature OnSignatureMeterChanged;

	/** Feed the meters from a landed move (power-scaled, signature 1.5x). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	void AddMomentumForMove(const FBannonMoveRow& Move);

	/** Feed the meters by a flat amount (reversals, taunts). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	void AddMomentum(float Amount);

	/** Feed the meters from a taunt (Mars: taunts boost momentum). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	void AddTauntMomentum();

	/** True when the signature meter is full. */
	UFUNCTION(BlueprintPure, Category="Bannon|Meters")
	bool CanUseSignature() const { return SignatureMeter >= 100.0f; }

	/** True when at least one finisher stock is held. */
	UFUNCTION(BlueprintPure, Category="Bannon|Meters")
	bool CanUseFinisher() const { return FinisherStocks >= 1; }

	/** True when all three stocks are held (Super Finisher). */
	UFUNCTION(BlueprintPure, Category="Bannon|Meters")
	bool CanUseSuperFinisher() const { return FinisherStocks >= BannonMoveset::FinisherStocks; }

	/** Spend the signature meter. Landing a Signature fills one finisher
	 * stock (Mars's rule) — call this when the signature lands, not when
	 * it is attempted. Returns false when the meter is not full. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	bool UseSignature();

	/** Spend 1 finisher stock. Returns false with no stock held. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	bool UseFinisher();

	/** Spend all 3 finisher stocks. Returns false without all three. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Meters")
	bool UseSuperFinisher();

	/** Switch the primary payback mid-match (2K: you can switch which one
	 * is "primary" mid-match). Index must be 0 or 1. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Paybacks")
	void SwitchPrimaryPayback(int32 NewPrimary);

	/** The primary payback's id (or None). */
	UFUNCTION(BlueprintPure, Category="Bannon|Paybacks")
	FName GetPrimaryPaybackId() const;

	/** Spend the primary payback. Returns false when it is not ready or
	 * cannot fire in the fighter's current state. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Paybacks")
	bool UsePayback(const FBannonFighterCombatState& State);

	/** Update payback readiness from the fighter's vitality (2K's rule:
	 * the payback is ready when the Special meter passes Vitality). Call
	 * when either changes. Vitality01 is health as 0..1. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Paybacks")
	void UpdatePaybackReadiness(float Vitality01);

	// --- Reversal lockout / cooldown (owned here because they gate the same inputs) ---
	/** Seconds left on the mistimed-reversal lockout (0 = free to reverse). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Reversal")
	float ReversalLockoutRemaining = 0.0f;

	/** Seconds left on the post-success reversal cooldown (0 = free to reverse). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Reversal")
	float ReversalCooldownRemaining = 0.0f;

	/** True when a reversal can be attempted right now. */
	UFUNCTION(BlueprintPure, Category="Bannon|Reversal")
	bool CanAttemptReversal() const { return ReversalLockoutRemaining <= 0.0f && ReversalCooldownRemaining <= 0.0f; }

	/** Record a mistimed reversal (starts the lockout). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Reversal")
	void NoteReversalMissed();

	/** Record a successful reversal (starts the cooldown, feeds momentum). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Reversal")
	void NoteReversalSuccess(EBannonReversalQuality Quality);

	// --- Stun / daze gauges (Mars's spec: yellow ring for stun, purple for
	// daze; tap buttons to drain the gauge; LB to get up once it is empty) ---
	/** Stun gauge remaining, 0..1 (1 = fully stunned). 0 = not stunned. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Stun")
	float StunGauge = 0.0f;

	/** Daze gauge remaining, 0..1 (1 = fully dazed). 0 = not dazed. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Stun")
	float DazeGauge = 0.0f;

	/** True when the fighter is stunned or dazed (cannot act). */
	UFUNCTION(BlueprintPure, Category="Bannon|Stun")
	bool IsStunnedOrDazed() const { return StunGauge > 0.0f || DazeGauge > 0.0f; }

	/** Start a stun (fills the gauge; it drains over GetUpSeconds). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Stun")
	void ApplyStun();

	/** Start a daze (fills the gauge; it drains over 2x GetUpSeconds). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Stun")
	void ApplyDaze();

	/** One mash tap: shaves MashShaveSeconds off whichever gauge is active. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Stun")
	void MashOut();

	/** True when the fighter can get up (gauges empty). The LB press that
	 * gets the fighter off the ground checks this. */
	UFUNCTION(BlueprintPure, Category="Bannon|Stun")
	bool CanGetUp() const { return !IsStunnedOrDazed(); }

protected:
	virtual void BeginPlay() override;

private:
	/** Finisher meter progress toward the next stock, 0-100 (fills at the
	 * baseline rate; the signature meter fills 1.5x faster). */
	float FinisherProgress = 0.0f;
	/** Seconds of stun / daze left (gauges are these / their durations). */
	float StunSecondsLeft = 0.0f;
	float DazeSecondsLeft = 0.0f;
	bool bSignatureReadyBroadcast = false;
	bool bPaybackReadyBroadcast = false;

	void AddMeterGain(float Amount);
};
