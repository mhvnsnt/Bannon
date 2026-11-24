// Copyright BANNON.

#include "BannonFighter.h"
#include "BannonBridge.h"
#include "BannonLaws.h"
#include "BannonRagdollComponent.h"
#include "BannonGrappleGrip.h"
#include "BannonALSMovementComponent.h"
#include "BannonPoseAuthorityComponent.h"
#include "BannonFlowScorer.h"
#include "BannonCrowdCoupling.h"
#include "BannonCornerTrappedStateMachine.h"
#include "BannonGhoulMeter.h"
#include "BannonGhoulFeed.h"
#include "BannonShotCaller.h"
#include "BannonCombatResolver.h"
#include "BannonMatchManager.h"
#include "Components/SkeletalMeshComponent.h"
#include "Engine/World.h"

ABannonFighter::ABannonFighter(const FObjectInitializer& ObjectInitializer)
    : Super(ObjectInitializer.SetDefaultSubobjectClass<UBannonALSMovementComponent>(ACharacter::CharacterMovementComponentName))
{
    PrimaryActorTick.bCanEverTick = true;
    HP = bannon::MAX_HP;
    Poise = 100.0f;
    Stamina = bannon::MAX_STAMINA;

    Ragdoll = CreateDefaultSubobject<UBannonRagdollComponent>(TEXT("Ragdoll"));
    Grip = CreateDefaultSubobject<UBannonGrappleGrip>(TEXT("GrappleGrip"));
    PoseAuthority = CreateDefaultSubobject<UBannonPoseAuthorityComponent>(TEXT("PoseAuthority"));
    // W5: one Flow scorer, one crowd coupling, one corner-trap machine per fighter.
    FlowScorer = CreateDefaultSubobject<UBannonFlowScorer>(TEXT("FlowScorer"));
    CrowdCoupling = CreateDefaultSubobject<UBannonCrowdCoupling>(TEXT("CrowdCoupling"));
    CornerTrap = CreateDefaultSubobject<UBannonCornerTrappedStateMachine>(TEXT("CornerTrap"));
    // S5: one Ghoul meter + one headlock feed per fighter.
    GhoulMeter = CreateDefaultSubobject<UBannonGhoulMeter>(TEXT("GhoulMeter"));
    GhoulFeed = CreateDefaultSubobject<UBannonGhoulFeed>(TEXT("GhoulFeed"));
}

void ABannonFighter::BeginPlay()
{
    Super::BeginPlay();
    if (FlowScorer) FlowScorer->ResetForMatch();
    if (GhoulMeter) GhoulMeter->ResetForMatch();
    if (GhoulFeed) GhoulFeed->ResetForMatch();
}

UBannonCombatResolver* ABannonFighter::GetCombatResolver() const
{
    if (UWorld* World = GetWorld())
    {
        if (ABannonMatchManager* Manager = World->GetAuthGameMode<ABannonMatchManager>())
        {
            return Manager->GetCombatResolver();
        }
    }
    return nullptr;
}

bool ABannonFighter::GrappleGrab(ABannonFighter* Victim, FName HandSocket)
{
    if (!Victim || !Grip) return false;
    USkeletalMeshComponent* VMesh = Victim->GetMesh();
    USkeletalMeshComponent* AMesh = GetMesh();
    if (!VMesh || !AMesh) return false;

    if (Victim->PoseAuthority && !Victim->PoseAuthority->ClaimBone(FName(TEXT("spine_03")), EBannonPoseOwner::Grapple))
        return false;

    if (Victim->Ragdoll) Victim->Ragdoll->ImpactBlendFromKinetic(30.0f);
    // (was ImpactBlend(1.0f): a grab takes the body over almost fully for the hold.
    // The kinetic curve asymptotes to 1.0, so the finisher-level 30 lands at 0.95 —
    // near-full takeover, pinned by test_w5_wiring. The physics takeover underneath
    // (SetAllBodiesBelowSimulatePhysics) is what actually holds the body.)
    VMesh->SetAllBodiesBelowSimulatePhysics(FName(TEXT("Hips")), true, true);

    const FVector HandPos = AMesh->DoesSocketExist(HandSocket)
        ? AMesh->GetSocketLocation(HandSocket) : AMesh->GetComponentLocation();
    const bool bGrabbed = Grip->GripNearest(VMesh, HandPos);
    if (bGrabbed)
    {
        // A landed grab IS a resolved grapple action: the Shot Caller hears it (a grab
        // between spot steps breaks the spot, which is the law working as designed),
        // and the Flow chain links it. Without a match manager there is no spot to
        // report to, so the Flow report falls back to the fighter's own scorer.
        if (UBannonCombatResolver* Resolver = GetCombatResolver())
        {
            Resolver->ReportMove(EBannonSpotStepKind::Grapple, -1, Resolver->ZoneForPosition(GetActorLocation()), Victim->GetVelocity().Size());
            Resolver->ReportFlowInput(this, EBannonFlowKind::Grapple, 1.0f);
        }
        else if (FlowScorer)
        {
            FlowScorer->ReportInput(EBannonFlowKind::Grapple, 1.0f);
        }
    }
    return bGrabbed;
}

void ABannonFighter::ApplyImpact(float Impact)
{
    // The kinetic ragdoll blend lives HERE — the damage choke point — so every damage
    // path (the resolver, Blueprint calls, anything else) drives the ragdoll from the
    // hit's actual force instead of a flat constant. Damage 6 (the reference hit) is
    // the old 0.35; light taps barely loosen the body, finishers go near-limp.
    if (Ragdoll) Ragdoll->ImpactBlendFromKinetic(Impact);
    if (Impact > 50.0f) HeadCut = FMath::Min(1.0f, HeadCut + 0.1f);
    else if (Impact > 20.0f) TorsoBruise = FMath::Min(1.0f, TorsoBruise + 0.05f);

    StunMeter = FMath::Min(100.0f, StunMeter + (Impact * 0.35f));
    if (StunMeter >= 100.0f) { bIsStunned = true; StunMeter = 0.0f; }

    HP = FMath::Max(0.0f, HP - Impact * bannon::DMG_SCALE);
    Poise = FMath::Max(0.0f, Poise - Impact * 2.0f);
    if (Poise <= 0.0f) bCrumpled = true;
}

void ABannonFighter::RegenStamina(bool bIdle, float Dt)
{
    const float Rate = (bIdle ? 30.0f : 12.0f) * Dt * StaminaRegenMultiplier;   // P8: crowd feeds regen
    Stamina = FMath::Min(bannon::MAX_STAMINA, Stamina + Rate);
    if (bCrumpled && Poise <= 0.0f) Poise = FMath::Min(100.0f, Poise + 8.0f * Dt);
    if (Poise > 35.0f) bCrumpled = false;
}

void ABannonFighter::Tick(float DeltaTime)
{
    Super::Tick(DeltaTime);

    if (PoseAuthority)
    {
        PoseAuthority->BeginPoseFrame();
        PoseAuthority->ClaimBone(FName(TEXT("root")), EBannonPoseOwner::Locomotion);
        PoseAuthority->ClaimBone(FName(TEXT("pelvis")), EBannonPoseOwner::Locomotion);
    }

    if (UBannonALSMovementComponent* Movement = Cast<UBannonALSMovementComponent>(GetCharacterMovement()))
    {
        const FVector Input = GetLastMovementInputVector();
        Movement->CalculateWarpingStates(DeltaTime, Input, GetVelocity());
    }

    if (StunMeter > 0 && !bIsStunned) StunMeter = FMath::Max(0.0f, StunMeter - (8.0f * DeltaTime));
    if (ReversalWindow > 0) ReversalWindow -= DeltaTime;
    if (bIsSubmitting) UpdateSubmission(DeltaTime);

    // Stamina regen (W5): the crowd coupling writes StaminaRegenMultiplier every tick,
    // but nothing in C++ ever CALLED RegenStamina — the "fully wired" stamina path was
    // dead until this line. Idle = no movement input and (near-)zero velocity.
    const bool bIdle = GetLastMovementInputVector().IsNearlyZero() && GetVelocity().SizeSquared() < 100.0f;
    RegenStamina(bIdle, DeltaTime);

    // Corner escape (W5): while trapped, the mash input works the stamina-gated
    // struggle. AttemptEscape is a no-op when the fighter is free, so this is safe
    // to call every tick.
    if (CornerTrap) CornerTrap->AttemptEscape(CornerMashInput);
}

void ABannonFighter::InitLockup(ABannonFighter* Target)
{
    if (Target) Poise -= (Target->StrikeMass * 2.0f);
}

void ABannonFighter::UpdateLockup(ABannonFighter* Target, float Dt)
{
    if (Target && Stamina > 0.0f)
    {
        const float MassDelta = FMath::Max(0.0f, Target->StrikeMass - StrikeMass);
        Stamina -= (10.0f + (MassDelta * 5.0f)) * Dt;
    }
}

void ABannonFighter::InitSubmission(ABannonFighter* Target)
{
    bIsSubmitting = true;
    // The hold starts half-cranked (progress 50, matching the old start): the
    // defender must work the joint back to neutral to escape.
    SubmissionJointRotation = SubmissionRotationLimit * 0.5f;
    SubmissionLimbHp = 1000.0f;
    SubmissionProgress = 50.0f;
}

void ABannonFighter::UpdateSubmission(float Dt)
{
    // The hold is a real joint now, not a random walk: the attacker's crank
    // drives rotation toward the limit, the defender's resist works it back,
    // and the tap is organic (limb wrecked, or deep strain with no stamina).
    // The law is the tested native submissionStep, via UBannonLaws.
    float StaminaPool = Stamina;
    const bool bTapped = UBannonLaws::SubmissionStep(SubmissionJointRotation, SubmissionRotationLimit,
        SubmissionLimbHp, SubmissionCrank, SubmissionResistInput, StaminaPool, Dt);
    Stamina = StaminaPool;
    // Progress is derived from the joint: working it back to neutral escapes.
    const float Strain = SubmissionRotationLimit > 1e-4f ? SubmissionJointRotation / SubmissionRotationLimit : 1.0f;
    SubmissionProgress = FMath::Clamp(100.0f * (1.0f - Strain), 0.0f, 100.0f);
    if (bTapped)
    {
        bIsSubmitting = false;
        Poise = 0.0f;
        bCrumpled = true;
    }
    else if (SubmissionProgress >= 100.0f)
    {
        bIsSubmitting = false;   // worked the hold off
    }
}

EBannonSubStruggle ABannonFighter::GetSubmissionStruggle() const
{
    // UBannonLaws returns the native SubStruggle as an int (0..5); the UE enum
    // is declared in the same order, so the cast is the mapping.
    const int32 State = UBannonLaws::SubmissionStruggleState(SubmissionJointRotation, SubmissionRotationLimit,
        SubmissionLimbHp, SubmissionCrank, SubmissionResistInput, Stamina);
    return static_cast<EBannonSubStruggle>(FMath::Clamp(State, 0, 5));
}

void ABannonFighter::TransitionGroundPosition(FName NewPosition)
{
    GroundPosition = NewPosition;
}

void ABannonFighter::ExecuteReversal(FName ReversalType)
{
    // Every executed reversal links the Flow chain (and feeds the two-meter) through
    // the resolver. The timing tier is known only to the caller that ran
    // EvaluateReversal, so this reports Good; Blueprint callers that know the tier
    // call Resolver->ResolveReversal directly with Perfect.
    if (UBannonCombatResolver* Resolver = GetCombatResolver())
    {
        Resolver->ResolveReversal(this);
    }
    else if (FlowScorer)
    {
        FlowScorer->ReportInput(EBannonFlowKind::Reversal, 1.0f);
    }

    if (ReversalType == "Breaker")
    {
        if (Grip && Grip->IsGripping()) Grip->ReleaseGrip();
        if (Ragdoll) Ragdoll->ApplyReversalImpulse(FVector::UpVector * 500.0f + GetActorForwardVector() * 250.0f);
        Poise = FMath::Min(100.0f, Poise + 20.0f);
    }
    else if (ReversalType == "Block")
    {
        if (Ragdoll) Ragdoll->SetJointStiffness(1.0f);
        Poise += 10.0f;
    }
    else if (ReversalType == "Dodge")
    {
        // (was ImpactBlend(0.2f): a dodge barely loosens the body. Damage 1.6 lands
        // on the same 0.20 weight through the kinetic curve — pinned by test_w5_wiring.)
        if (Ragdoll) Ragdoll->ImpactBlendFromKinetic(1.6f);
        Stamina = FMath::Max(0.0f, Stamina - 15.0f);
    }
    else if (ReversalType == "MidMove")
    {
        if (Ragdoll) Ragdoll->ShiftCenterOfMass(FVector(0.0f, 0.0f, -50.0f));
    }
}

bool ABannonFighter::ClimbTurnbuckle(int32 CornerIndex)
{
    if (UBannonALSMovementComponent* Movement = Cast<UBannonALSMovementComponent>(GetCharacterMovement()))
    {
        return Movement->ClimbTurnbuckle(CornerIndex);
    }
    return false;
}
