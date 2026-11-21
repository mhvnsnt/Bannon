#include "BannonDumpsterObjectContainment.h"
#include "BannonBridge.h"
#include "GameFramework/Character.h"
#include "GameFramework/CharacterMovementComponent.h"
#include "Components/CapsuleComponent.h"
#include "Components/PrimitiveComponent.h"
#include "Components/SkeletalMeshComponent.h"
#include "PhysicsEngine/BodyInstance.h"
#include "Animation/AnimInstance.h"

UBannonDumpsterObjectContainment::UBannonDumpsterObjectContainment()
{
    PrimaryComponentTick.bCanEverTick = false;
}

void UBannonDumpsterObjectContainment::CalculateContainmentPhysics(AActor* Dumpster, AActor* ThrownFighter)
{
    if (Dumpster && ThrownFighter)
    {
        UPrimitiveComponent* DumpsterComp = Cast<UPrimitiveComponent>(Dumpster->GetRootComponent());
        ACharacter* FighterChar = Cast<ACharacter>(ThrownFighter);

        if (DumpsterComp && FighterChar)
        {
            // NO TELEPORT. This used to snap the capsule onto the dumpster's PIVOT and then switch on
            // ragdoll: a body spawned inside the bin's own collision, which the solver resolves by
            // depenetrating it at whatever speed that takes (the "launched into orbit" bug), while the
            // movement component kept trying to walk a capsule that no longer owned the body.
            // Physics-first instead (APIs verified against UE 5.8.2 — scripts/verify_ue_api.sh):
            //   1. the movement component lets go — it must not fight the ragdoll;
            //   2. the capsule stops colliding — the BODIES are what the bin contains, not the capsule;
            //   3. the ragdoll takes over carrying the throw's own momentum;
            //   4. a small SETTLE velocity toward the bin's interior is added, so a throw that lands on
            //      the rim still drops in — and then every body is held to the MAX_BODY_VEL law.
            if (UCharacterMovementComponent* CM = FighterChar->GetCharacterMovement())
            {
                CM->DisableMovement();
            }
            if (UCapsuleComponent* Capsule = FighterChar->GetCapsuleComponent())
            {
                Capsule->SetCollisionEnabled(ECollisionEnabled::NoCollision);
            }

            USkeletalMeshComponent* Mesh = FighterChar->GetMesh();
            if (Mesh)
            {
                Mesh->SetSimulatePhysics(true);
                Mesh->WakeAllRigidBodies();

                // Interior = the bin's bounds centre (its pivot is usually on the floor or a corner).
                // Proportional settle, v = k * d, capped at a fraction of the law so it nudges, never throws.
                const float CapCmS = bannon::MAX_BODY_VEL * BannonBridge::UE_M;      // 380 cm/s
                const float SettleGainPerS = 2.0f;
                const FVector ToInterior = DumpsterComp->Bounds.Origin - Mesh->GetComponentLocation();
                const FVector Settle = (ToInterior * SettleGainPerS).GetClampedToMaxSize(0.35f * CapCmS);
                Mesh->SetAllPhysicsLinearVelocity(Settle, /*bAddToCurrent=*/true);

                // Immutable law: no body part faster than MAX_BODY_VEL, including after the settle.
                for (FBodyInstance* Body : Mesh->Bodies)
                {
                    if (!Body) continue;
                    const FVector V = Body->GetUnrealWorldVelocity();
                    if (V.SizeSquared() > CapCmS * CapCmS)
                    {
                        Body->SetLinearVelocity(V.GetClampedToMaxSize(CapCmS), /*bAddToCurrent=*/false);
                    }
                }

                // Deep AnimGraph Binding: Set containment state for specialized struggling animations
                UAnimInstance* AnimInst = Mesh->GetAnimInstance();
                if (AnimInst)
                {
                    FBoolProperty* ContainedProp = FindFProperty<FBoolProperty>(AnimInst->GetClass(), FName("bIsInContainment"));
                    if (ContainedProp)
                    {
                        ContainedProp->SetPropertyValue_InContainer(AnimInst, true);
                    }
                }
            }
            UE_LOG(LogTemp, Warning, TEXT("Bannon Sandbox: Confined fighter %s to dumpster physics grid space."), *ThrownFighter->GetName());
        }
    }
}
