// Copyright BANNON.

#pragma once

#include "CoreMinimal.h"
#include "GameFramework/Character.h"
#include "BannonFighter.generated.h"

class UBannonRagdollComponent;
class UBannonGrappleGrip;
class UBannonPoseAuthorityComponent;

UCLASS()
class BANNONCORE_API ABannonFighter : public ACharacter
{
    GENERATED_BODY()

public:
    ABannonFighter(const FObjectInitializer& ObjectInitializer = FObjectInitializer::Get());

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Physics") UBannonRagdollComponent* Ragdoll = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Physics") UBannonGrappleGrip* Grip = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Pose") UBannonPoseAuthorityComponent* PoseAuthority = nullptr;

    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") bool GrappleGrab(ABannonFighter* Victim, FName HandSocket);

    UPROPERTY(BlueprintReadOnly, Category="Bannon|State") float HP = 10000.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|State") float Poise = 100.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|State") float Stamina = 440.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|State") bool bCrumpled = false;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Stats") float StrikeMass = 1.0f;

    // Crowd-momentum coupling (P8): UBannonCrowdCoupling writes this every tick from the
    // crowd's Excitement/Investment (0.80x in a dead room, 1.40x with the arena standing).
    // 1.0 = no crowd effect. Applied inside RegenStamina.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Stats") float StaminaRegenMultiplier = 1.0f;

    virtual void Tick(float DeltaTime) override;

    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float StunMeter = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") bool bIsStunned = false;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float ReversalWindow = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float SubmissionProgress = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") bool bIsSubmitting = false;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float HeadCut = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float TorsoBruise = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") FName GroundPosition = "None";

    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void ApplyImpact(float Impact);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void RegenStamina(bool bIdle, float Dt);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void InitLockup(ABannonFighter* Target);
    void UpdateLockup(ABannonFighter* Target, float Dt);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void InitSubmission(ABannonFighter* Target);
    void UpdateSubmission(float Dt);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void TransitionGroundPosition(FName NewPosition);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void ExecuteReversal(FName ReversalType);
};
