#include "BannonMidAirGrapple.h"
#include "BannonFighter.h"
#include "BannonArena.h"
#include "BannonMatchManager.h"
#include "BannonCombatResolver.h"
#include "Engine/World.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_strike.h"
THIRD_PARTY_INCLUDES_END

UBannonMidAirGrapple::UBannonMidAirGrapple()
{
    PrimaryComponentTick.bCanEverTick = false;
}

void UBannonMidAirGrapple::BeginPlay()
{
    Super::BeginPlay();
}

bool UBannonMidAirGrapple::EvaluateMidAirInterception(AActor* Attacker, AActor* DivingOpponent)
{
    // Math to determine if the defender can catch the attacker mid-air
    // Depends on mass, velocity, and timing window
    UE_LOG(LogTemp, Log, TEXT("Bannon Physics: Evaluating mid-air grapple interception."));
    return true; // Simplified for MVP
}

void UBannonMidAirGrapple::ExecuteCatchingSlam(AActor* Attacker, AActor* DivingOpponent, FName SlamType)
{
    // The catch redirects the fall: the diver eats the dive damage for the
    // height they fell from, and the catcher links a Flow Reversal (a catch
    // IS a reversal) through the resolver.
    ABannonFighter* Catcher = Cast<ABannonFighter>(Attacker);
    ABannonFighter* Diver = Cast<ABannonFighter>(DivingOpponent);
    if (!Diver)
    {
        UE_LOG(LogTemp, Warning, TEXT("Bannon Physics: catching slam %s has no fighter to catch."), *SlamType.ToString());
        return;
    }
    // Height above the mat: the diver's Z minus the arena deck (0 when no arena).
    float DeckZ = 0.0f;
    for (TActorIterator<ABannonArena> It(GetWorld()); It; ++It)
    {
        DeckZ = It->GetActorLocation().Z + It->DeckHeight;
        break;
    }
    const float HeightCm = FMath::Max(0.0f, Diver->GetActorLocation().Z - DeckZ);
    // StrikeMass is a ratio (1.0 = the 100 kg reference wrestler) — the dive
    // law wants kg, so the ratio scales the reference mass.
    const float MassKg = Diver->StrikeMass * 100.0f;
    const float Damage = bannon::diveDamage(HeightCm / 100.0f, MassKg);
    Diver->ApplyImpact(Damage);
    if (Catcher)
    {
        if (UWorld* World = GetWorld())
        {
            if (ABannonMatchManager* Manager = World->GetAuthGameMode<ABannonMatchManager>())
            {
                if (UBannonCombatResolver* Resolver = Manager->GetCombatResolver())
                {
                    Resolver->ResolveReversal(Catcher);
                }
            }
        }
    }
    UE_LOG(LogTemp, Log, TEXT("Bannon Physics: catching slam %s from %.0f cm — %.1f damage to the diver."), *SlamType.ToString(), HeightCm, Damage);
}

EBannonDiveTier UBannonMidAirGrapple::GetDiveTier(float DiveHeightCm)
{
    const bannon::DiveTier Tier = bannon::diveTier(DiveHeightCm / 100.0f);
    switch (Tier)
    {
        case bannon::DIVE_LADDER:  return EBannonDiveTier::Ladder;
        case bannon::DIVE_BALCONY: return EBannonDiveTier::Balcony;
        case bannon::DIVE_EXTREME: return EBannonDiveTier::Extreme;
        case bannon::DIVE_TOP_ROPE:
        default:                   return EBannonDiveTier::TopRope;
    }
}

float UBannonMidAirGrapple::GetDiveDamage(float DiveHeightCm, float MassKg)
{
    return bannon::diveDamage(DiveHeightCm / 100.0f, MassKg);
}
