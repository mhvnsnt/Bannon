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
	ReleaseToss    // Y while carrying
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
	bool bStickSprint = false;
	FVector2D LastMoveInput = FVector2D::ZeroVector;
};
