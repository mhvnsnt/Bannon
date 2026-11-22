#include "BannonDestructibleAnnounceTables.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_universe.h"
THIRD_PARTY_INCLUDES_END

UBannonDestructibleAnnounceTables::UBannonDestructibleAnnounceTables()
{
	PrimaryComponentTick.bCanEverTick = false;
}

void UBannonDestructibleAnnounceTables::BeginPlay()
{
	Super::BeginPlay();
}

FBannonTableImpactResult UBannonDestructibleAnnounceTables::ResolveTableImpact(float VictimMassKg, float FallVelCmPerSec, FVector Location)
{
	const float VelMs = FallVelCmPerSec / 100.0f;   // UE cm/s -> native m/s
	const bannon::TableImpact Hit = bannon::tableImpact(VictimMassKg, VelMs, TableThresholdN);
	FBannonTableImpactResult Result;
	Result.bShattered = Hit.shattered;
	Result.PoiseShock = Hit.poiseShock;
	Result.SpineDamage = Hit.spineDamage;
	if (Hit.shattered)
	{
		OnTableShattered.Broadcast(Location, Hit.poiseShock, Hit.spineDamage);
	}
	return Result;
}
