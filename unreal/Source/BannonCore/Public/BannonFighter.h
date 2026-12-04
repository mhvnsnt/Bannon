// Copyright BANNON.

#pragma once

#include "CoreMinimal.h"
#include "GameFramework/Character.h"
#include "BannonFighter.generated.h"

class UBannonRagdollComponent;
class UBannonGrappleGrip;
class UBannonPoseAuthorityComponent;
class UBannonFlowScorer;
class UBannonCrowdCoupling;
class UBannonCornerTrappedStateMachine;
class UBannonCombatResolver;
class UBannonGhoulMeter;
class UBannonGhoulFeed;

// Submission struggle states (W5, P9). Mirrors native SubStruggle — the lift
// model's outcome shape, for holds. Order matches the native enum exactly.
UENUM(BlueprintType)
enum class EBannonSubStruggle : uint8 { Holding, Controlled, Struggle, Escaped, Tapped, Stall };

UCLASS()
class BANNONCORE_API ABannonFighter : public ACharacter
{
    GENERATED_BODY()

public:
    ABannonFighter(const FObjectInitializer& ObjectInitializer = FObjectInitializer::Get());

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Physics") UBannonRagdollComponent* Ragdoll = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Physics") UBannonGrappleGrip* Grip = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Pose") UBannonPoseAuthorityComponent* PoseAuthority = nullptr;

    // North-star systems, one per fighter (W5): the Flow scorer, the crowd coupling
    // (writes StaminaRegenMultiplier every tick), and the corner-trap state machine.
    // All three used to be BlueprintSpawnableComponent-only with no C++ attachment.
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Flow") UBannonFlowScorer* FlowScorer = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Crowd") UBannonCrowdCoupling* CrowdCoupling = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Corner") UBannonCornerTrappedStateMachine* CornerTrap = nullptr;

    // Ghoul system, one per fighter (S5): the meter (fills from weapon/deathmatch
    // spots, spent on ghoul finishers) and the headlock feed (the slow fill — the
    // lockup -> rear hold -> headlock cycle). Same per-fighter pattern as FlowScorer.
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Ghoul") UBannonGhoulMeter* GhoulMeter = nullptr;
    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Ghoul") UBannonGhoulFeed* GhoulFeed = nullptr;

    // Corner-escape mash input, 0..1 (fed by input / Blueprint each frame while trapped;
    // 0 = no mash). Tick feeds it to the corner machine's AttemptEscape.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Corner") float CornerMashInput = 0.0f;

    virtual void BeginPlay() override;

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
    // Submission hold state (W5, P9): the joint the hold cranks, driven by the
    // native submissionStep law (torque -> local limb HP -> organic tap) instead
    // of the old random walk. SubmissionProgress is now DERIVED from the joint:
    // 100 * (1 - rotation/limit) — working the joint back to neutral escapes.
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float SubmissionJointRotation = 0.0f;
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combat") float SubmissionRotationLimit = 1.2f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float SubmissionLimbHp = 1000.0f;
    /** The attacker's crank input 0..1 (set by the hold / Blueprint). */
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combat") float SubmissionCrank = 0.6f;
    /** The defender's resist input 0..1 (mash, fed by input/Blueprint like CornerMashInput). */
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Combat") float SubmissionResistInput = 0.0f;
    /** Pin fatigue 0..1 (W5, P9): +0.25 per escaped pin — the next pin in the
     * same match is harder to escape. Threaded by the resolver. */
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float PinFatigue = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float HeadCut = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") float TorsoBruise = 0.0f;
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Combat") FName GroundPosition = "None";

    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void ApplyImpact(float Impact);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void RegenStamina(bool bIdle, float Dt);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void InitLockup(ABannonFighter* Target);
    void UpdateLockup(ABannonFighter* Target, float Dt);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void InitSubmission(ABannonFighter* Target);
    void UpdateSubmission(float Dt);
    /** The hold's struggle state (drives the procedural struggle animation). */
    UFUNCTION(BlueprintPure, Category="Bannon|Combat") EBannonSubStruggle GetSubmissionStruggle() const;
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void TransitionGroundPosition(FName NewPosition);
    UFUNCTION(BlueprintCallable, Category="Bannon|Combat") void ExecuteReversal(FName ReversalType);

    // Climb a turnbuckle (0..3, arena post order) — forwards to the ALS movement
    // component, which owns climbing. False when out of range or no arena is found.
    UFUNCTION(BlueprintCallable, Category="Bannon|Locomotion") bool ClimbTurnbuckle(int32 CornerIndex);

private:
    // The match's combat resolver (via the match manager), or null on a map with none.
    UBannonCombatResolver* GetCombatResolver() const;
};
