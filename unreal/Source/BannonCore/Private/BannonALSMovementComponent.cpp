// Copyright BANNON.

#include "BannonALSMovementComponent.h"
#include "BannonArena.h"
#include "Engine/World.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_turnbuckle.h"
THIRD_PARTY_INCLUDES_END

UBannonALSMovementComponent::UBannonALSMovementComponent()
{
    HeavyImpactThreshold = 1000.0f;
    bIsInActiveRagdoll = false;
    WarpingState.bIsSpeedWarping = false;
    WarpingState.bIsDirectionWarping = false;
    WarpingState.CurrentWarpAngle = 0.0f;
    WarpingState.SpeedWarpMultiplier = 1.0f;
    WarpingState.ProceduralVelocityVector = FVector::ZeroVector;
}

void UBannonALSMovementComponent::SetLocomotionState(FName NewState)
{
    if (NewState == "Idle") LocomotionState = EBannonLocomotionState::Idle;
    else if (NewState == "Walk") LocomotionState = EBannonLocomotionState::Walk;
    else if (NewState == "Run") LocomotionState = EBannonLocomotionState::Run;
    else if (NewState == "Strafe") LocomotionState = EBannonLocomotionState::Strafe;
    else if (NewState == "Pivot") LocomotionState = EBannonLocomotionState::Pivot;
    else if (NewState == "Airborne") LocomotionState = EBannonLocomotionState::Airborne;
    else if (NewState == "Ragdoll") LocomotionState = EBannonLocomotionState::Ragdoll;
    else if (NewState == "Climbing") LocomotionState = EBannonLocomotionState::Climbing;
    else if (NewState == "TopRope") LocomotionState = EBannonLocomotionState::TopRope;
    else
    {
        UE_LOG(LogTemp, Warning, TEXT("Bannon ALS-R: UNKNOWN locomotion state '%s' — not PASS."), *NewState.ToString());
        return;
    }

    UE_LOG(LogTemp, Log, TEXT("Bannon ALS-R: locomotion state=%s"), *NewState.ToString());
}

void UBannonALSMovementComponent::TriggerGetUpAnimation()
{
    if (bIsInActiveRagdoll)
    {
        bIsInActiveRagdoll = false;
        SetLocomotionState("Idle");
        UE_LOG(LogTemp, Log, TEXT("Bannon ALS-R: active ragdoll -> get-up -> Idle transition."));
    }
}

void UBannonALSMovementComponent::CalculateWarpingStates(float DeltaTime, const FVector& InputDirection, const FVector& ActualVelocity)
{
    if (bIsInActiveRagdoll)
    {
        WarpingState.bIsSpeedWarping = false;
        WarpingState.bIsDirectionWarping = false;
        WarpingState.SpeedWarpMultiplier = 1.0f;
        WarpingState.CurrentWarpAngle = 0.0f;
        SpeedErrorRatio = 0.0f;
        return;
    }

    const float CurrentSpeed = ActualVelocity.Size2D();
    const float MaxExpectedSpeed = FMath::Max(1.0f, MaxWalkSpeed);
    WarpingState.ProceduralVelocityVector = ActualVelocity;

    SpeedErrorRatio = FMath::Abs(CurrentSpeed - MaxExpectedSpeed) / MaxExpectedSpeed;

    if (CurrentSpeed <= 5.0f)
    {
        SetLocomotionState("Idle");
        WarpingState.bIsSpeedWarping = false;
        WarpingState.bIsDirectionWarping = false;
        WarpingState.SpeedWarpMultiplier = 1.0f;
        WarpingState.CurrentWarpAngle = 0.0f;
        return;
    }

    const FVector NormalizedVelocity = ActualVelocity.GetSafeNormal2D();
    const FVector NormalizedInput = InputDirection.GetSafeNormal2D();

    if (InputDirection.Size2D() <= 0.1f || NormalizedVelocity.IsNearlyZero())
    {
        UE_LOG(LogTemp, Warning, TEXT("Bannon ALS-R: UNKNOWN locomotion direction — not PASS."));
        return;
    }

    const float DotProduct = FVector::DotProduct(NormalizedInput, NormalizedVelocity);
    const float AngleRad = FMath::Acos(FMath::Clamp(DotProduct, -1.0f, 1.0f));
    WarpingState.CurrentWarpAngle = FMath::RadiansToDegrees(AngleRad);
    WarpingState.bIsSpeedWarping = CurrentSpeed > 5.0f;
    WarpingState.bIsDirectionWarping = WarpingState.CurrentWarpAngle > 15.0f;
    WarpingState.SpeedWarpMultiplier = FMath::Clamp(CurrentSpeed / MaxExpectedSpeed, 0.5f, 2.0f);

    const float InputSpeed = InputDirection.Size2D();
    SetLocomotionState(InputSpeed > 0.75f ? "Run" : "Walk");
}

void UBannonALSMovementComponent::TriggerActiveRagdoll(float ImpactVelocity, float MassRatio, const FVector& ImpactVector)
{
    const float CalculatedKineticImpact = ImpactVelocity * MassRatio;

    if (CalculatedKineticImpact >= HeavyImpactThreshold)
    {
        bIsInActiveRagdoll = true;
        SetLocomotionState("Ragdoll");
        DisableMovement();
        UE_LOG(LogTemp, Warning, TEXT("Bannon ALS-R: heavy impact=%f threshold=%f -> Ragdoll."), CalculatedKineticImpact, HeavyImpactThreshold);
    }
    else
    {
        UE_LOG(LogTemp, Log, TEXT("Bannon ALS-R: minor impact=%f; locomotion retained."), CalculatedKineticImpact);
    }
}

bool UBannonALSMovementComponent::ClimbTurnbuckle(int32 CornerIndex)
{
    if (CornerIndex < 0 || CornerIndex >= bannon::CORNER_COUNT)
    {
        return false;
    }
    if (bIsInActiveRagdoll || bIsClimbingTurnbuckle)
    {
        return false;
    }
    AActor* Owner = GetOwner();
    if (!Owner)
    {
        return false;
    }
    // The arena owns the posts — find it once for this climb.
    ABannonArena* Arena = nullptr;
    for (TActorIterator<ABannonArena> It(GetWorld()); It; ++It)
    {
        Arena = *It;
        break;
    }
    if (!Arena)
    {
        return false;
    }
    // Must already be near the post — no teleport-climbs from mid-ring.
    const FVector PostBase = Arena->GetPostLocation(CornerIndex);
    if (FVector::Dist2D(Owner->GetActorLocation(), PostBase) > ClimbMaxStartDistance)
    {
        return false;
    }
    // The perch: the top of the post, one rope-height above the deck.
    ClimbTarget = PostBase + FVector(0.0f, 0.0f, Arena->RopeHeight);
    ClimbArena = Arena;
    ClimbCornerIndex = CornerIndex;
    bIsClimbingTurnbuckle = true;
    SetMovementMode(MOVE_Flying);
    SetLocomotionState("Climbing");
    return true;
}

void UBannonALSMovementComponent::DismountTopRope()
{
    bIsClimbingTurnbuckle = false;
    ClimbCornerIndex = -1;
    ClimbArena.Reset();
    SetMovementMode(MOVE_Walking);
    SetLocomotionState("Idle");
}

void UBannonALSMovementComponent::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
    Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
    if (!bIsClimbingTurnbuckle)
    {
        return;
    }
    AActor* Owner = GetOwner();
    if (!Owner || DeltaTime <= 0.0f)
    {
        bIsClimbingTurnbuckle = false;
        return;
    }
    const FVector ToTarget = ClimbTarget - Owner->GetActorLocation();
    const float Dist = ToTarget.Size();
    const float Step = ClimbSpeed * DeltaTime;
    if (Dist <= FMath::Max(Step, 5.0f))
    {
        // Arrived: perch on the top rope, facing the ring centre, still flying — the
        // dive system takes over from here; DismountTopRope gets back down.
        MoveUpdatedComponent(ToTarget, Owner->GetActorRotation(), true);
        Velocity = FVector::ZeroVector;
        bIsClimbingTurnbuckle = false;
        SetLocomotionState("TopRope");
        if (ABannonArena* Arena = ClimbArena.Get())
        {
            const FVector ToCenter = (Arena->GetActorLocation() - Owner->GetActorLocation()).GetSafeNormal2D();
            if (!ToCenter.IsNearlyZero())
            {
                Owner->SetActorRotation(ToCenter.Rotation());
            }
        }
    }
    else
    {
        Velocity = ToTarget.GetSafeNormal() * ClimbSpeed;
        MoveUpdatedComponent(Velocity * DeltaTime, Owner->GetActorRotation(), true);
    }
}
