// Copyright BANNON.
#include "BannonPlayerController.h"

#include "EnhancedInputComponent.h"
#include "EnhancedInputSubsystems.h"
#include "Engine/LocalPlayer.h"
#include "GameFramework/Pawn.h"
#include "InputAction.h"
#include "InputMappingContext.h"
#include "InputModifiers.h"
#include "InputTriggers.h"
#include "InputCoreTypes.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonInput, Log, All);

namespace
{
	UInputAction* MakeAction(UObject* Outer, const TCHAR* Name, EInputActionValueType Type)
	{
		UInputAction* Action = NewObject<UInputAction>(Outer, FName(Name), RF_Transient);
		Action->ValueType = Type;
		return Action;
	}

	// A chord trigger: the mapped action only fires while ModifierAction is held.
	UInputTriggerChordedAction* MakeChord(UObject* Outer, const UInputAction* ModifierAction)
	{
		UInputTriggerChordedAction* Chord = NewObject<UInputTriggerChordedAction>(Outer);
		Chord->Action = ModifierAction;
		return Chord;
	}

	// WASD -> Axis2D, the standard Enhanced Input template setup (Swizzle for Y, Negate for -X/-Y).
	void MapWASD(UObject* Outer, UInputMappingContext* Ctx, const UInputAction* Move)
	{
		Ctx->MapKey(Move, EKeys::D);
		Ctx->MapKey(Move, EKeys::A).Modifiers.Add(NewObject<UInputModifierNegate>(Outer));
		Ctx->MapKey(Move, EKeys::W).Modifiers.Add(NewObject<UInputModifierSwizzleAxis>(Outer));
		FEnhancedActionKeyMapping& Back = Ctx->MapKey(Move, EKeys::S);
		Back.Modifiers.Add(NewObject<UInputModifierSwizzleAxis>(Outer));
		Back.Modifiers.Add(NewObject<UInputModifierNegate>(Outer));
	}
}

ABannonPlayerController::ABannonPlayerController()
{
}

void ABannonPlayerController::BuildDefaultInputAssets()
{
	if (DefaultContext && CarryContext)
	{
		return;
	}

	using A = EBannonInputAction;
	Actions.Add(A::Move,          MakeAction(this, TEXT("IA_Bannon_Move"),          EInputActionValueType::Axis2D));
	Actions.Add(A::Run,           MakeAction(this, TEXT("IA_Bannon_Run"),           EInputActionValueType::Boolean));
	Actions.Add(A::StrikeLight,   MakeAction(this, TEXT("IA_Bannon_StrikeLight"),   EInputActionValueType::Boolean));
	Actions.Add(A::StrikeHeavy,   MakeAction(this, TEXT("IA_Bannon_StrikeHeavy"),   EInputActionValueType::Boolean));
	Actions.Add(A::Grapple,       MakeAction(this, TEXT("IA_Bannon_Grapple"),       EInputActionValueType::Boolean));
	Actions.Add(A::DodgeReversal, MakeAction(this, TEXT("IA_Bannon_DodgeReversal"), EInputActionValueType::Boolean));
	Actions.Add(A::ReleaseSlam,   MakeAction(this, TEXT("IA_Bannon_ReleaseSlam"),   EInputActionValueType::Boolean));
	Actions.Add(A::ReleaseDrop,   MakeAction(this, TEXT("IA_Bannon_ReleaseDrop"),   EInputActionValueType::Boolean));
	Actions.Add(A::ReleaseThrow,  MakeAction(this, TEXT("IA_Bannon_ReleaseThrow"),  EInputActionValueType::Boolean));
	Actions.Add(A::ReleaseToss,   MakeAction(this, TEXT("IA_Bannon_ReleaseToss"),   EInputActionValueType::Boolean));
	// 2K26 actions (Lane A).
	Actions.Add(A::Modifier,      MakeAction(this, TEXT("IA_Bannon_Modifier"),      EInputActionValueType::Boolean));
	Actions.Add(A::Signature,     MakeAction(this, TEXT("IA_Bannon_Signature"),     EInputActionValueType::Boolean));
	Actions.Add(A::Finisher,      MakeAction(this, TEXT("IA_Bannon_Finisher"),      EInputActionValueType::Boolean));
	Actions.Add(A::Submission,    MakeAction(this, TEXT("IA_Bannon_Submission"),    EInputActionValueType::Boolean));
	Actions.Add(A::Payback,       MakeAction(this, TEXT("IA_Bannon_Payback"),       EInputActionValueType::Boolean));
	Actions.Add(A::TauntCrowd,    MakeAction(this, TEXT("IA_Bannon_TauntCrowd"),    EInputActionValueType::Boolean));
	Actions.Add(A::TauntOpponent, MakeAction(this, TEXT("IA_Bannon_TauntOpponent"), EInputActionValueType::Boolean));
	Actions.Add(A::TauntWakeup,   MakeAction(this, TEXT("IA_Bannon_TauntWakeup"),   EInputActionValueType::Boolean));
	Actions.Add(A::TauntFavorite, MakeAction(this, TEXT("IA_Bannon_TauntFavorite"), EInputActionValueType::Boolean));
	Actions.Add(A::Interact,      MakeAction(this, TEXT("IA_Bannon_Interact"),      EInputActionValueType::Boolean));
	Actions.Add(A::TargetCycle,   MakeAction(this, TEXT("IA_Bannon_TargetCycle"),   EInputActionValueType::Boolean));
	Actions.Add(A::Pause,         MakeAction(this, TEXT("IA_Bannon_Pause"),         EInputActionValueType::Boolean));

	// Neutral combat context.
	DefaultContext = NewObject<UInputMappingContext>(this, TEXT("IMC_Bannon_Default"), RF_Transient);
	DefaultContext->MapKey(Actions[A::Move], EKeys::Gamepad_Left2D);
	MapWASD(this, DefaultContext, Actions[A::Move]);

	DefaultContext->MapKey(Actions[A::Run], EKeys::Gamepad_LeftTrigger);
	DefaultContext->MapKey(Actions[A::Run], EKeys::LeftShift);

	DefaultContext->MapKey(Actions[A::StrikeLight], EKeys::Gamepad_FaceButton_Left);   // X
	DefaultContext->MapKey(Actions[A::StrikeLight], EKeys::J);
	DefaultContext->MapKey(Actions[A::StrikeHeavy], EKeys::Gamepad_FaceButton_Bottom); // A
	DefaultContext->MapKey(Actions[A::StrikeHeavy], EKeys::K);
	DefaultContext->MapKey(Actions[A::Grapple],     EKeys::Gamepad_FaceButton_Right);  // B
	DefaultContext->MapKey(Actions[A::Grapple],     EKeys::L);
	DefaultContext->MapKey(Actions[A::DodgeReversal], EKeys::Gamepad_FaceButton_Top);  // Y
	DefaultContext->MapKey(Actions[A::DodgeReversal], EKeys::I);
	DefaultContext->MapKey(Actions[A::DodgeReversal], EKeys::SpaceBar);

	// 2K26 modifier + chorded actions (RT + face button). See the header for
	// the IsModifierHeld() contract: the plain action also fires, so handlers
	// must ignore it while the modifier is held.
	DefaultContext->MapKey(Actions[A::Modifier], EKeys::Gamepad_RightTrigger);
	DefaultContext->MapKey(Actions[A::Modifier], EKeys::LeftControl);
	const UInputAction* ModifierAction = Actions[A::Modifier];

	DefaultContext->MapKey(Actions[A::Signature], EKeys::Gamepad_FaceButton_Left).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Signature], EKeys::J).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Finisher], EKeys::Gamepad_FaceButton_Bottom).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Finisher], EKeys::K).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Submission], EKeys::Gamepad_FaceButton_Right).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Submission], EKeys::L).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Payback], EKeys::Gamepad_FaceButton_Top).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::Payback], EKeys::I).Triggers.Add(MakeChord(this, ModifierAction));

	// Taunts: D-pad (up = wake-up, left/right = crowd, down = opponent),
	// mirroring the mobile swipe directions. Modifier + any D-pad direction
	// plays the Favorite (5th) taunt.
	DefaultContext->MapKey(Actions[A::TauntCrowd], EKeys::Gamepad_DPad_Left);
	DefaultContext->MapKey(Actions[A::TauntCrowd], EKeys::Gamepad_DPad_Right);
	DefaultContext->MapKey(Actions[A::TauntCrowd], EKeys::Left);
	DefaultContext->MapKey(Actions[A::TauntCrowd], EKeys::Right);
	DefaultContext->MapKey(Actions[A::TauntOpponent], EKeys::Gamepad_DPad_Down);
	DefaultContext->MapKey(Actions[A::TauntOpponent], EKeys::Down);
	DefaultContext->MapKey(Actions[A::TauntWakeup], EKeys::Gamepad_DPad_Up);
	DefaultContext->MapKey(Actions[A::TauntWakeup], EKeys::Up);
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Gamepad_DPad_Up).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Gamepad_DPad_Down).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Gamepad_DPad_Left).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Gamepad_DPad_Right).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Up).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Down).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Left).Triggers.Add(MakeChord(this, ModifierAction));
	DefaultContext->MapKey(Actions[A::TauntFavorite], EKeys::Right).Triggers.Add(MakeChord(this, ModifierAction));

	// Interact / climb (LB), target cycle (R3), pause (Start).
	DefaultContext->MapKey(Actions[A::Interact], EKeys::Gamepad_LeftShoulder);
	DefaultContext->MapKey(Actions[A::Interact], EKeys::E);
	DefaultContext->MapKey(Actions[A::TargetCycle], EKeys::Gamepad_RightStickButton);
	DefaultContext->MapKey(Actions[A::TargetCycle], EKeys::T);
	DefaultContext->MapKey(Actions[A::Pause], EKeys::Gamepad_Special_Right);
	DefaultContext->MapKey(Actions[A::Pause], EKeys::Escape);

	// Carry / lift release matrix. Higher priority + bConsumeInput (default true on UInputAction) means
	// these face-button mappings block the neutral ones while the context is active.
	CarryContext = NewObject<UInputMappingContext>(this, TEXT("IMC_Bannon_Carry"), RF_Transient);
	CarryContext->MapKey(Actions[A::ReleaseSlam],  EKeys::Gamepad_FaceButton_Bottom); // A = Slam
	CarryContext->MapKey(Actions[A::ReleaseSlam],  EKeys::K);
	CarryContext->MapKey(Actions[A::ReleaseDrop],  EKeys::Gamepad_FaceButton_Right);  // B = Drop
	CarryContext->MapKey(Actions[A::ReleaseDrop],  EKeys::L);
	CarryContext->MapKey(Actions[A::ReleaseThrow], EKeys::Gamepad_FaceButton_Left);   // X = Throw
	CarryContext->MapKey(Actions[A::ReleaseThrow], EKeys::J);
	CarryContext->MapKey(Actions[A::ReleaseToss],  EKeys::Gamepad_FaceButton_Top);    // Y = Toss
	CarryContext->MapKey(Actions[A::ReleaseToss],  EKeys::I);
}

UInputMappingContext* ABannonPlayerController::ResolveContext(const TSoftObjectPtr<UInputMappingContext>& Asset, UInputMappingContext* Fallback) const
{
	if (!Asset.IsNull())
	{
		if (UInputMappingContext* Loaded = Asset.LoadSynchronous())
		{
			return Loaded;
		}
		UE_LOG(LogBannonInput, Warning, TEXT("Configured mapping context %s failed to load; using C++ default."), *Asset.ToString());
	}
	return Fallback;
}

UInputAction* ABannonPlayerController::GetInputAction(EBannonInputAction Action) const
{
	const TObjectPtr<UInputAction>* Found = Actions.Find(Action);
	return Found ? Found->Get() : nullptr;
}

void ABannonPlayerController::SetupInputComponent()
{
	Super::SetupInputComponent();
	BuildDefaultInputAssets();

	UEnhancedInputComponent* EIC = Cast<UEnhancedInputComponent>(InputComponent);
	if (!EIC)
	{
		UE_LOG(LogBannonInput, Error, TEXT("InputComponent is not a UEnhancedInputComponent. Check Config/DefaultInput.ini (DefaultInputComponentClass)."));
		return;
	}

	using A = EBannonInputAction;
	EIC->BindAction(Actions[A::Move], ETriggerEvent::Triggered, this, &ABannonPlayerController::HandleMove);
	EIC->BindAction(Actions[A::Move], ETriggerEvent::Completed, this, &ABannonPlayerController::HandleMoveCompleted);

	const A Buttons[] = { A::Run, A::StrikeLight, A::StrikeHeavy, A::Grapple, A::DodgeReversal,
		A::ReleaseSlam, A::ReleaseDrop, A::ReleaseThrow, A::ReleaseToss,
		A::Modifier, A::Signature, A::Finisher, A::Submission, A::Payback,
		A::TauntCrowd, A::TauntOpponent, A::TauntWakeup, A::TauntFavorite,
		A::Interact, A::TargetCycle, A::Pause };
	for (const A Button : Buttons)
	{
		EIC->BindAction(Actions[Button], ETriggerEvent::Started,   this, &ABannonPlayerController::HandleActionStarted, Button);
		EIC->BindAction(Actions[Button], ETriggerEvent::Completed, this, &ABannonPlayerController::HandleActionCompleted, Button);
	}
}

void ABannonPlayerController::BeginPlay()
{
	Super::BeginPlay();
	ApplyMappingContexts();
}

void ABannonPlayerController::ApplyMappingContexts()
{
	if (!IsLocalController())
	{
		return;
	}
	BuildDefaultInputAssets();
	ULocalPlayer* LP = GetLocalPlayer();
	UEnhancedInputLocalPlayerSubsystem* Subsystem = LP ? LP->GetSubsystem<UEnhancedInputLocalPlayerSubsystem>() : nullptr;
	if (!Subsystem)
	{
		return;
	}
	Subsystem->AddMappingContext(ResolveContext(DefaultMappingContextAsset, DefaultContext), DefaultContextPriority);
	if (bCarryContextActive)
	{
		Subsystem->AddMappingContext(ResolveContext(CarryMappingContextAsset, CarryContext), CarryContextPriority);
	}
}

void ABannonPlayerController::SetCarryContextActive(bool bActive)
{
	if (bCarryContextActive == bActive)
	{
		return;
	}
	bCarryContextActive = bActive;

	ULocalPlayer* LP = GetLocalPlayer();
	UEnhancedInputLocalPlayerSubsystem* Subsystem = LP ? LP->GetSubsystem<UEnhancedInputLocalPlayerSubsystem>() : nullptr;
	if (!Subsystem)
	{
		return;
	}
	BuildDefaultInputAssets();
	UInputMappingContext* Carry = ResolveContext(CarryMappingContextAsset, CarryContext);
	if (bActive)
	{
		Subsystem->AddMappingContext(Carry, CarryContextPriority);
	}
	else
	{
		Subsystem->RemoveMappingContext(Carry);
	}
}

void ABannonPlayerController::HandleMove(const FInputActionValue& Value)
{
	LastMoveInput = Value.Get<FVector2D>();
	bStickSprint = LastMoveInput.Size() >= RunStickThreshold;

	APawn* ControlledPawn = GetPawn();
	if (!ControlledPawn)
	{
		return;
	}
	// Camera-relative movement on the ground plane (yaw only), as in Lyra's hero component.
	const FRotator YawRotation(0.0, GetControlRotation().Yaw, 0.0);
	const FVector Forward = FRotationMatrix(YawRotation).GetUnitAxis(EAxis::X);
	const FVector Right   = FRotationMatrix(YawRotation).GetUnitAxis(EAxis::Y);
	ControlledPawn->AddMovementInput(Forward, LastMoveInput.Y);
	ControlledPawn->AddMovementInput(Right,   LastMoveInput.X);
}

void ABannonPlayerController::HandleMoveCompleted(const FInputActionValue& /*Value*/)
{
	LastMoveInput = FVector2D::ZeroVector;
	bStickSprint = false;
}

void ABannonPlayerController::HandleActionStarted(EBannonInputAction Action)
{
	if (Action == EBannonInputAction::Run)
	{
		bRunHeld = true;
	}
	if (Action == EBannonInputAction::Modifier)
	{
		bModifierHeld = true;
	}
	OnBannonInputAction.Broadcast(Action, true);
}

void ABannonPlayerController::HandleActionCompleted(EBannonInputAction Action)
{
	if (Action == EBannonInputAction::Run)
	{
		bRunHeld = false;
	}
	if (Action == EBannonInputAction::Modifier)
	{
		bModifierHeld = false;
	}
	OnBannonInputAction.Broadcast(Action, false);
}
