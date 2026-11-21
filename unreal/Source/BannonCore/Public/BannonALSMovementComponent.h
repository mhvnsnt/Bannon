// Copyright BANNON.

#pragma once

#include "CoreMinimal.h"
#include "GameFramework/CharacterMovementComponent.h"
#include "BannonALSMovementComponent.generated.h"

UENUM(BlueprintType)
enum class EBannonLocomotionState : uint8
{
    Idle,
    Walk,
    Run,
    Strafe,
    Pivot,
    Airborne,
    Ragdoll,
    // W5: climbing a turnbuckle, and perched on top of one (the dive launch point).
    Climbing,
    TopRope
};

USTRUCT(BlueprintType)
struct FBannonALSWarpState
{
    GENERATED_BODY()

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion") bool bIsSpeedWarping = false;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion") bool bIsDirectionWarping = false;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion") float CurrentWarpAngle = 0.0f;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion") float SpeedWarpMultiplier = 1.0f;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion") FVector ProceduralVelocityVector = FVector::ZeroVector;
};

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonALSMovementComponent : public UCharacterMovementComponent
{
    GENERATED_BODY()

public:
    UBannonALSMovementComponent();

    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    void SetLocomotionState(FName NewState);

    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    void TriggerGetUpAnimation();

    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    void CalculateWarpingStates(float DeltaTime, const FVector& InputDirection, const FVector& ActualVelocity);

    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    void TriggerActiveRagdoll(float ImpactVelocity, float MassRatio, const FVector& ImpactVector);

    // Climb a turnbuckle (W5 — the named climbTurnbuckle follow-up; climbing belongs to
    // the movement system). CornerIndex is 0..3 in arena post order. The fighter must
    // already be near the post (ClimbMaxStartDistance) — no teleport-climbs from
    // mid-ring. On success the fighter climbs to the perch (post top, one rope-height
    // above the deck) and waits there in TopRope state, facing the ring centre, for
    // the dive system to take over. False when the corner is invalid, the fighter is
    // in active ragdoll, no arena is found, or the post is out of reach.
    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    bool ClimbTurnbuckle(int32 CornerIndex);

    // Get back down from the top rope (or abandon a climb in progress): back to
    // walking, Idle state. The dive itself is the dive system's job, not this one.
    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion")
    void DismountTopRope();

    UFUNCTION(BlueprintPure, Category="Bannon|Locomotion")
    bool IsClimbingTurnbuckle() const { return bIsClimbingTurnbuckle; }

    // Corner being climbed / perched on (-1 when not climbing or perched).
    UFUNCTION(BlueprintPure, Category="Bannon|Locomotion")
    int32 GetClimbCorner() const { return ClimbCornerIndex; }

    UFUNCTION(BlueprintPure, Category="Bannon|Locomotion")
    EBannonLocomotionState GetLocomotionState() const { return LocomotionState; }

    UFUNCTION(BlueprintPure, Category="Bannon|Locomotion")
    float GetDirectionErrorDegrees() const { return WarpingState.CurrentWarpAngle; }

    UFUNCTION(BlueprintPure, Category="Bannon|Locomotion")
    float GetSpeedErrorRatio() const { return SpeedErrorRatio; }

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion")
    FBannonALSWarpState WarpingState;

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion")
    float HeavyImpactThreshold = 1000.0f;

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion")
    bool bIsInActiveRagdoll = false;

    // Climb speed up the post, cm/s.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion")
    float ClimbSpeed = 150.0f;

    // How close to the post base the fighter must be to start a climb, cm.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Locomotion")
    float ClimbMaxStartDistance = 250.0f;

protected:
    virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Locomotion", meta=(AllowPrivateAccess="true"))
    EBannonLocomotionState LocomotionState = EBannonLocomotionState::Idle;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Locomotion", meta=(AllowPrivateAccess="true"))
    float SpeedErrorRatio = 0.0f;

    // Turnbuckle climb state (W5). The arena ref is weak — a climb never keeps an
    // arena alive past its own lifetime.
    bool bIsClimbingTurnbuckle = false;
    int32 ClimbCornerIndex = -1;
    FVector ClimbTarget = FVector::ZeroVector;
    TWeakObjectPtr<class ABannonArena> ClimbArena;
};
