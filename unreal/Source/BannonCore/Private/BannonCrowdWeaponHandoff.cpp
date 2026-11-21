#include "BannonCrowdWeaponHandoff.h"
#include "Engine/World.h"
#include "GameFramework/Actor.h"
#include "Components/PrimitiveComponent.h"

void UBannonCrowdWeaponHandoff::EvaluateFanHandoff(float CrowdHeatMatrix, float DistanceToBarricade, bool& bWillOfferWeapon, FString& OutWeaponClass)
{
    // Interactive crowd mechanic: Fans dynamically pass weapons to wrestlers over the barricade based on alignment.
    
    // Only offer weapons if the wrestler is right up against the barricade
    if (DistanceToBarricade < 100.0f)
    {
        // If the wrestler is a massive crowd favorite (Heat > 50) or a massive heel (Heat < -50), 
        // fans will either help them or hand them dangerous objects to create chaos.
        if (CrowdHeatMatrix > 50.0f)
        {
            bWillOfferWeapon = true;
            OutWeaponClass = TEXT("FoldingChair"); // Helping the babyface
        }
        else if (CrowdHeatMatrix < -50.0f)
        {
            // The crowd throws garbage or hands them weak objects to mock them
            bWillOfferWeapon = true;
            OutWeaponClass = TEXT("EmptyBottle"); 
        }
        else
        {
            bWillOfferWeapon = false; // Apathetic fans just watch
        }
    }
    else
    {
        bWillOfferWeapon = false;
    }
}

AActor* UBannonCrowdWeaponHandoff::ThrowWeapon(const UObject* WorldContextObject, FString WeaponClassName, FVector SpawnLocation, FVector TargetLocation)
{
	if (!WorldContextObject)
	{
		return nullptr;
	}
	UWorld* World = WorldContextObject->GetWorld();
	if (!World)
	{
		return nullptr;
	}
	TSubclassOf<AActor>* Found = WeaponClasses.Find(WeaponClassName);
	if (!Found || !*Found)
	{
		UE_LOG(LogTemp, Warning, TEXT("Bannon Crowd: no weapon class mapped for '%s' — populate WeaponClasses in Blueprint."), *WeaponClassName);
		return nullptr;
	}
	FActorSpawnParameters Params;
	Params.SpawnCollisionHandlingOverride = ESpawnActorCollisionHandlingMethod::AlwaysSpawn;
	AActor* Thrown = World->SpawnActor<AActor>(*Found, SpawnLocation, FRotator::ZeroRotator, Params);
	if (!Thrown)
	{
		return nullptr;
	}
	// Arc it over the barricade: aim at the target with enough height to clear
	// it. Only works when the weapon's root simulates physics; otherwise the
	// actor just appears at the spawn point (Blueprint handles the rest).
	if (UPrimitiveComponent* Root = Cast<UPrimitiveComponent>(Thrown->GetRootComponent()))
	{
		if (Root->IsSimulatingPhysics())
		{
			const FVector ToTarget = TargetLocation - SpawnLocation;
			const float FlightTime = 0.8f;   // a thrown chair takes ~0.8 s to arrive
			const FVector Vel = FVector(ToTarget.X / FlightTime, ToTarget.Y / FlightTime,
				(ToTarget.Z + 0.5f * 980.0f * FlightTime * FlightTime) / FlightTime);
			Root->SetPhysicsLinearVelocity(Vel);
		}
	}
	OnWeaponThrown.Broadcast(WeaponClassName, Thrown, TargetLocation);
	return Thrown;
}
