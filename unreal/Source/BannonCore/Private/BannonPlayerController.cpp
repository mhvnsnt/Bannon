// Copyright BANNON.
#include "BannonPlayerController.h"

#include "EnhancedInputComponent.h"
#include "EnhancedInputSubsystems.h"
#include "Engine/LocalPlayer.h"
#include "GameFramework/Pawn.h"
#include "InputAction.h"
#include "InputMappingContext.h"
#include "InputModifiers.h"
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
		A::ReleaseSlam, A::ReleaseDrop, A::ReleaseThrow, A::ReleaseToss };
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
	OnBannonInputAction.Broadcast(Action, true);
}

void ABannonPlayerController::HandleActionCompleted(EBannonInputAction Action)
{
	if (Action == EBannonInputAction::Run)
	{
		bRunHeld = false;
	}
	OnBannonInputAction.Broadcast(Action, false);
}
