// Copyright BANNON.
// ABannonPlayerController: Lyra-style Enhanced Input player controller for Phase 1 of the UE5.8 port.
//
// Layout (matches docs/controls_and_mechanics_spec.md and the web build's release matrix):
//   Neutral context (IMC_Bannon_Default, priority 0)
//     Move ............ Left stick / WASD
//     Run ............. Left trigger / Left Shift (and drag-to-sprint: stick past RunStickThreshold)
//     Strike (light) .. X (face left)  / J
//     Strike (heavy) .. A (face bottom)/ K
//     Grapple ......... B (face right) / L
//     Dodge/Reversal .. Y (face top)   / I or Space   (reversal lives on dodge, per owner)
//   Carry / lift context (IMC_Bannon_Carry, priority 1, pushed while holding an opponent)
//     A = Slam, B = Drop, X = Throw, Y = Toss    (keyboard K / L / J / I)
//   The carry context consumes the face buttons, so while it is active the same buttons release the
//   carried opponent instead of striking/grappling - the standard Enhanced Input priority pattern.
//
// EXTENDED 2026-11-19 (Lane A, 2K26 actions — Mars's controls spec):
//   Modifier .......... Right trigger / Left Control (the RT modifier; on mobile this is the
//                       glowing Modifier toggle button above Heavy Strike)
//     Modifier + X .... Signature   (RT + light strike)
//     Modifier + A .... Finisher    (RT + heavy strike)
//     Modifier + B .... Submission  (RT + grapple — locks in a hold instead of a pin/throw)
//     Modifier + Y .... Payback     (RT + reversal — fires the primary payback)
//     The four modifier actions are CHORDED Enhanced Input actions (they only fire while
//     Modifier is held). NOTE: pressing X with RT held fires BOTH StrikeLight and Signature,
//     because both mappings match the key — handlers MUST check IsModifierHeld() and ignore
//     the plain action while the modifier is held. That check is the contract; there is no
//     engine-side suppression of the unchorded action.
//   Taunts (D-pad, mirroring the mobile swipe directions: up = wake-up, left/right = crowd,
//   down = opponent). Each kind cycles its 4 taunts; Modifier + any D-pad direction plays
//   the 5th (Favorite) taunt for the kind.
//     Crowd taunt ...... D-pad Left/Right / Arrow Left/Right
//     Opponent taunt ... D-pad Down / Arrow Down
//     Wake-up taunt .... D-pad Up / Arrow Up
//     Favorite taunt ... Modifier + any D-pad direction / any arrow key
//   Interact / Climb .. Left shoulder (LB) / E  (contextual: weapon, ropes, turnbuckle)
//   Target cycle ...... Right stick click (R3) / T  (multi-man matches)
//   Pause ............. Start / Escape
//
// Actions and contexts are built in C++ at runtime so the project works before any .uasset exists.
// Authored assets can replace them later through the Config/EditDefaultsOnly soft references below.
#pragma once

#include "CoreMinimal.h"
#include "GameFramework/PlayerController.h"
#include "InputActionValue.h"
#include "BannonPlayerController.generated.h"

class UInputAction;
class UInputMappingContext;

UENUM(BlueprintType)
enum class EBannonInputAction : uint8
{
	Move,
	Run,
	StrikeLight,
	StrikeHeavy,
	Grapple,
	DodgeReversal,
	ReleaseSlam,   // A while carrying
	ReleaseDrop,   // B while carrying
	ReleaseThrow,  // X while carrying
	ReleaseToss,   // Y while carrying
	Modifier,      // RT — held while pressing a face button for sig/fin/sub/payback
	Signature,     // Modifier + X
	Finisher,      // Modifier + A
	Submission,    // Modifier + B
	Payback,       // Modifier + Y
	TauntCrowd,    // D-pad Left/Right
	TauntOpponent, // D-pad Down
	TauntWakeup,   // D-pad Up
	TauntFavorite, // Modifier + any D-pad direction
	Interact,      // LB — contextual: weapon / ropes / turnbuckle
	TargetCycle,   // R3 — cycle focus in multi-man matches
	Pause          // Start — pause menu (A selects, B resumes, per the spec)
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonInputActionSignature, EBannonInputAction, Action, bool, bPressed);

UCLASS(Config=Game)
class BANNONCORE_API ABannonPlayerController : public APlayerController
{
	GENERATED_BODY()

public:
	ABannonPlayerController();

	/** Push/pop the carry release context (A=Slam, B=Drop, X=Throw, Y=Toss). Call on lift start/end. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Input")
	void SetCarryContextActive(bool bActive);

	UFUNCTION(BlueprintPure, Category="Bannon|Input")
	bool IsCarryContextActive() const { return bCarryContextActive; }

	/** True while Run is held or the move stick is pushed past RunStickThreshold. */
	UFUNCTION(BlueprintPure, Category="Bannon|Input")
	bool IsRunning() const { return bRunHeld || bStickSprint; }

	/** True while the RT modifier is held. Face-button handlers MUST check this:
	 * X with RT held fires both StrikeLight and Signature — the plain action is
	 * ignored while the modifier is held. */
	UFUNCTION(BlueprintPure, Category="Bannon|Input")
	bool IsModifierHeld() const { return bModifierHeld; }

	UFUNCTION(BlueprintPure, Category="Bannon|Input")
	FVector2D GetMoveInput() const { return LastMoveInput; }

	UFUNCTION(BlueprintPure, Category="Bannon|Input")
	UInputAction* GetInputAction(EBannonInputAction Action) const;

	/** Fired on press (bPressed=true) and release (false) of every button action. Move is not broadcast. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Input")
	FBannonInputActionSignature OnBannonInputAction;

	/** Optional authored replacements. Leave empty to use the C++-built defaults. */
	UPROPERTY(Config, EditDefaultsOnly, Category="Bannon|Input")
	TSoftObjectPtr<UInputMappingContext> DefaultMappingContextAsset;

	UPROPERTY(Config, EditDefaultsOnly, Category="Bannon|Input")
	TSoftObjectPtr<UInputMappingContext> CarryMappingContextAsset;

	UPROPERTY(Config, EditDefaultsOnly, Category="Bannon|Input")
	int32 DefaultContextPriority = 0;

	UPROPERTY(Config, EditDefaultsOnly, Category="Bannon|Input")
	int32 CarryContextPriority = 1;

	/** Drag-to-sprint threshold on the move stick (controls spec: outer edge of the virtual ring). */
	UPROPERTY(Config, EditDefaultsOnly, Category="Bannon|Input", meta=(ClampMin="0.1", ClampMax="1.0"))
	float RunStickThreshold = 0.9f;

protected:
	virtual void BeginPlay() override;
	virtual void SetupInputComponent() override;

private:
	void BuildDefaultInputAssets();
	UInputMappingContext* ResolveContext(const TSoftObjectPtr<UInputMappingContext>& Asset, UInputMappingContext* Fallback) const;
	void ApplyMappingContexts();

	void HandleMove(const FInputActionValue& Value);
	void HandleMoveCompleted(const FInputActionValue& Value);
	void HandleActionStarted(EBannonInputAction Action);
	void HandleActionCompleted(EBannonInputAction Action);

	UPROPERTY(Transient)
	TMap<EBannonInputAction, TObjectPtr<UInputAction>> Actions;

	UPROPERTY(Transient)
	TObjectPtr<UInputMappingContext> DefaultContext;

	UPROPERTY(Transient)
	TObjectPtr<UInputMappingContext> CarryContext;

	bool bCarryContextActive = false;
	bool bRunHeld = false;
	bool bModifierHeld = false;
	bool bStickSprint = false;
	FVector2D LastMoveInput = FVector2D::ZeroVector;
};
