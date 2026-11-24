// Copyright BANNON.
#include "BannonCameraDirector.h"

#include "BannonCameraCraneController.h"
#include "BannonDirectorCamera.h"
#include "BannonDynamicCamera.h"
#include "Camera/CameraActor.h"
#include "Engine/World.h"
#include "Kismet/GameplayStatics.h"
#include "Kismet/KismetMathLibrary.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonCamera, Log, All);

namespace
{
	FEntranceCameraShot MakeShot(EBannonEntrancePhase Phase, const TCHAR* Name, const FVector& Offset, float FOV)
	{
		FEntranceCameraShot Shot;
		Shot.Phase = Phase;
		Shot.ShotName = FName(Name);
		Shot.CameraOffset = Offset;
		Shot.FOV = FOV;
		return Shot;
	}
}

UBannonCameraDirector::UBannonCameraDirector()
{
	PrimaryComponentTick.bCanEverTick = true;

	// The web broadcast's per-phase shot list (BANNON_BROADCAST.shotFor),
	// carried into UE: STAGE wide from the ring, RAMP tracking, APRON from
	// inside the ring, RING low hero. Offsets are in cm, relative to the
	// walking wrestler; -X faces back down the ramp toward the stage.
	EntranceShots.Add(MakeShot(EBannonEntrancePhase::Intro, TEXT("intro_close"), FVector(-500.0f, 150.0f, 180.0f), 50.0f));
	EntranceShots.Add(MakeShot(EBannonEntrancePhase::Stage, TEXT("stage_wide"), FVector(-1600.0f, 0.0f, 350.0f), 55.0f));
	EntranceShots.Add(MakeShot(EBannonEntrancePhase::Ramp, TEXT("ramp_tracking"), FVector(-700.0f, 350.0f, 220.0f), 55.0f));
	EntranceShots.Add(MakeShot(EBannonEntrancePhase::RingIn, TEXT("apron_inside"), FVector(250.0f, 0.0f, 200.0f), 50.0f));
	EntranceShots.Add(MakeShot(EBannonEntrancePhase::Ring, TEXT("ring_low_hero"), FVector(-450.0f, 0.0f, 90.0f), 45.0f));
}

void UBannonCameraDirector::BeginPlay()
{
	Super::BeginPlay();

	DirectorCamera = GetOwner() ? GetOwner()->FindComponentByClass<UBannonDirectorCamera>() : nullptr;
	DynamicCamera = NewObject<UBannonDynamicCamera>(this);
	if (!CraneController)
	{
		CraneController = Cast<ABannonCameraCraneController>(
			UGameplayStatics::GetActorOfClass(GetWorld(), ABannonCameraCraneController::StaticClass()));
	}
}

void UBannonCameraDirector::BindCameraActor(ACameraActor* CameraActor)
{
	BoundCamera = CameraActor;
	bHasSmoothed = false;
}

void UBannonCameraDirector::BindCraneController(ABannonCameraCraneController* Crane)
{
	CraneController = Crane;
}

void UBannonCameraDirector::SetCameraMode(EBannonCameraMode NewMode)
{
	if (NewMode == CurrentMode)
	{
		return;
	}
	// Leaving replay restores normal time.
	if (CurrentMode == EBannonCameraMode::Replay)
	{
		UGameplayStatics::SetGlobalTimeDilation(GetWorld(), 1.0f);
	}
	CurrentMode = NewMode;
	OnCameraModeChanged.Broadcast(NewMode);
}

void UBannonCameraDirector::SetEntranceSubject(AActor* Subject)
{
	EntranceSubject = Subject;
}

void UBannonCameraDirector::SetEntrancePhase(EBannonEntrancePhase Phase)
{
	CurrentEntrancePhase = Phase;
	if (Phase == EBannonEntrancePhase::RingIn)
	{
		FireCraneTransition();
	}
}

FEntranceCameraShot UBannonCameraDirector::GetEntranceShot(EBannonEntrancePhase Phase) const
{
	for (const FEntranceCameraShot& Shot : EntranceShots)
	{
		if (Shot.Phase == Phase)
		{
			return Shot;
		}
	}
	FEntranceCameraShot Fallback;
	Fallback.Phase = Phase;
	Fallback.ShotName = FName(TEXT("default"));
	return Fallback;
}

void UBannonCameraDirector::SetFramingTargets(const TArray<AActor*>& Targets)
{
	FramingTargets.Reset();
	for (AActor* Target : Targets)
	{
		if (Target)
		{
			FramingTargets.Add(Target);
		}
	}
}

void UBannonCameraDirector::TriggerImpactPunchIn(float ImpactForce)
{
	if (DirectorCamera)
	{
		DirectorCamera->TriggerImpactPunchIn(ImpactForce);
	}
}

void UBannonCameraDirector::StartReplay(AActor* Target, float Duration, float TimeDilation)
{
	ReplayTarget = Target;
	ReplayTimeLeft = Duration;
	ReplayOrbitAngle = 0.0f;
	ReplayTimeDilation = TimeDilation;
	UGameplayStatics::SetGlobalTimeDilation(GetWorld(), TimeDilation);
	SetCameraMode(EBannonCameraMode::Replay);
}

void UBannonCameraDirector::EndReplay()
{
	UGameplayStatics::SetGlobalTimeDilation(GetWorld(), 1.0f);
	SetCameraMode(EBannonCameraMode::Broadcast);
}

void UBannonCameraDirector::TriggerCloseUp(AActor* Subject, float Duration)
{
	if (!Subject)
	{
		return;
	}
	CloseUpTarget = Subject;
	CloseUpTimeLeft = FMath::Max(0.0f, Duration);
}

void UBannonCameraDirector::BeginOffScreenSwap()
{
	bOffScreenSwapActive = true;
}

void UBannonCameraDirector::EndOffScreenSwap()
{
	bOffScreenSwapActive = false;
}

void UBannonCameraDirector::FireCraneTransition()
{
	if (CraneController)
	{
		// The crane's own bezier move from the stage to the ring.
		CraneController->TransitionCameraStageToRing(2.0f);
	}
}

void UBannonCameraDirector::TickComponent(float DeltaTime, ELevelTick TickType,
	FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	if (!BoundCamera)
	{
		return;
	}
	// S5: while an off-screen swap runs, the camera HOLDS — no framing update
	// that could reveal the spawn. The caller closes the window when the swap
	// is done (or the cut covers it).
	if (bOffScreenSwapActive)
	{
		return;
	}
	// S5: a close-up overrides the current mode while it runs (it does not change
	// the mode — when it expires the mode's own update resumes).
	if (CloseUpTimeLeft > 0.0f)
	{
		UpdateCloseUpCamera(DeltaTime);
		return;
	}
	switch (CurrentMode)
	{
	case EBannonCameraMode::Broadcast:
	case EBannonCameraMode::RampFacing:
		UpdateBroadcastCamera(DeltaTime);
		break;
	case EBannonCameraMode::Entrance:
		UpdateEntranceCamera(DeltaTime);
		break;
	case EBannonCameraMode::Replay:
		UpdateReplayCamera(DeltaTime);
		break;
	case EBannonCameraMode::ThirdPerson:
		UpdateThirdPersonCamera(DeltaTime);
		break;
	}
}

void UBannonCameraDirector::UpdateBroadcastCamera(float DeltaTime)
{
	TArray<FVector> Points;
	for (const TWeakObjectPtr<AActor>& Target : FramingTargets)
	{
		if (Target.IsValid())
		{
			Points.Add(Target->GetActorLocation());
		}
	}
	if (Points.Num() == 0)
	{
		return;
	}
	FVector Location = FVector::ZeroVector;
	float FOV = BroadcastFOV;
	if (DynamicCamera)
	{
		DynamicCamera->CalculateFramingParameters(Points, BroadcastFOV, Location, FOV);
	}
	else
	{
		// No framing helper: hard-cam on the side of the ring, looking at
		// the midpoint of the fighters.
		FVector Mid = FVector::ZeroVector;
		for (const FVector& P : Points)
		{
			Mid += P;
		}
		Mid /= Points.Num();
		Location = Mid + FVector(0.0f, -1400.0f, 450.0f);
	}
	if (CurrentMode == EBannonCameraMode::RampFacing)
	{
		// Same framing, shot from the entrance side instead.
		FVector Mid = FVector::ZeroVector;
		for (const FVector& P : Points)
		{
			Mid += P;
		}
		Mid /= Points.Num();
		Location = Mid + FVector(-1400.0f, 0.0f, 450.0f);
	}
	FVector Mid = FVector::ZeroVector;
	for (const FVector& P : Points)
	{
		Mid += P;
	}
	Mid /= Points.Num();
	const FRotator Rotation = UKismetMathLibrary::FindLookAtRotation(Location, Mid + FVector(0.0f, 0.0f, 100.0f));
	ApplyCameraTransform(Location, Rotation, FOV);
}

void UBannonCameraDirector::UpdateEntranceCamera(float DeltaTime)
{
	if (!EntranceSubject)
	{
		return;
	}
	const FEntranceCameraShot Shot = GetEntranceShot(CurrentEntrancePhase);
	const FVector SubjectLoc = EntranceSubject->GetActorLocation();
	const FVector Location = SubjectLoc + Shot.CameraOffset;
	const FRotator Rotation = UKismetMathLibrary::FindLookAtRotation(Location, SubjectLoc + Shot.LookAtOffset);
	ApplyCameraTransform(Location, Rotation, Shot.FOV);
}

void UBannonCameraDirector::UpdateReplayCamera(float DeltaTime)
{
	ReplayTimeLeft -= DeltaTime;
	if (ReplayTimeLeft <= 0.0f || !ReplayTarget.IsValid())
	{
		EndReplay();
		return;
	}
	// Slow orbit around the target (one full circle per ~6 seconds).
	ReplayOrbitAngle += DeltaTime * 60.0f;
	const float Rad = FMath::DegreesToRadians(ReplayOrbitAngle);
	const FVector Center = ReplayTarget->GetActorLocation() + FVector(0.0f, 0.0f, 120.0f);
	const FVector Location = Center + FVector(FMath::Cos(Rad) * 600.0f, FMath::Sin(Rad) * 600.0f, 250.0f);
	const FRotator Rotation = UKismetMathLibrary::FindLookAtRotation(Location, Center);
	ApplyCameraTransform(Location, Rotation, 45.0f);
}

void UBannonCameraDirector::UpdateThirdPersonCamera(float DeltaTime)
{
	// 2K25's player-controlled third-person camera: over the shoulder of
	// the first framing target (the local player). The player rotates it
	// with the right stick — that input lives on the player controller;
	// the director just holds the over-shoulder position.
	if (FramingTargets.Num() == 0 || !FramingTargets[0].IsValid())
	{
		return;
	}
	const AActor* Subject = FramingTargets[0].Get();
	const FVector SubjectLoc = Subject->GetActorLocation();
	const FRotator Yaw(0.0f, Subject->GetActorRotation().Yaw, 0.0f);
	const FVector Location = SubjectLoc - Yaw.Vector() * 350.0f + FVector(0.0f, 0.0f, 220.0f);
	const FRotator Rotation = UKismetMathLibrary::FindLookAtRotation(Location, SubjectLoc + FVector(0.0f, 0.0f, 140.0f));
	ApplyCameraTransform(Location, Rotation, 60.0f);
}

void UBannonCameraDirector::UpdateCloseUpCamera(float DeltaTime)
{
	CloseUpTimeLeft -= DeltaTime;
	if (CloseUpTimeLeft <= 0.0f || !CloseUpTarget.IsValid())
	{
		CloseUpTimeLeft = 0.0f;
		CloseUpTarget.Reset();
		return;
	}
	// Tight on the subject's upper body (a ghoul finisher's body-horror close-up):
	// close, low, narrow FOV — the victim fills the frame.
	const FVector Center = CloseUpTarget->GetActorLocation() + FVector(0.0f, 0.0f, 120.0f);
	const FRotator Yaw(0.0f, CloseUpTarget->GetActorRotation().Yaw, 0.0f);
	const FVector Location = Center - Yaw.Vector() * 180.0f + FVector(0.0f, 0.0f, 40.0f);
	const FRotator Rotation = UKismetMathLibrary::FindLookAtRotation(Location, Center);
	ApplyCameraTransform(Location, Rotation, 35.0f);
}

void UBannonCameraDirector::ApplyCameraTransform(const FVector& Location, const FRotator& Rotation, float FOV)
{
	if (!bHasSmoothed)
	{
		SmoothedLocation = Location;
		SmoothedRotation = Rotation;
		SmoothedFOV = FOV;
		bHasSmoothed = true;
	}
	else
	{
		// Frame-rate-independent ease toward the target shot.
		const float Alpha = 1.0f - FMath::Exp(-ShotBlendSpeed * GetWorld()->GetDeltaSeconds());
		SmoothedLocation = FMath::Lerp(SmoothedLocation, Location, Alpha);
		SmoothedRotation = FMath::Lerp(SmoothedRotation, Rotation, Alpha);
		SmoothedFOV = FMath::Lerp(SmoothedFOV, FOV, Alpha);
	}
	// AUTHORITY-OK: BoundCamera is an ACameraActor — no movement component exists to route through; the director owns the shot transform (Lyra target: a ULyraCameraMode on the camera stack, see docs/MUSE_HANDOFF_COMMERCIAL_GRADE.md)
	BoundCamera->SetActorLocation(SmoothedLocation);
	BoundCamera->SetActorRotation(SmoothedRotation);
	if (UCameraComponent* Cam = BoundCamera->GetCameraComponent())
	{
		Cam->FieldOfView = SmoothedFOV;
	}
}
