#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonDestructibleAnnounceTables.generated.h"

// Phase 6 #54: Destructible Announce Tables — built out (W5, P6).
// A body through the announce table is a shatter when kinetic force (mass x
// impact velocity) beats the structural threshold; a shatter is a big poise
// shock + localized spine damage. The law is the existing native tableImpact
// (bannon_universe.h, pinned by test_w5_p5p9 at the announce threshold); this
// component is the UE surface. Announce tables are FLIMSIER than ring tables
// (250 N vs the ring table's 350 N — the arena's TableImpact is the ring-table
// path). Lives on the arena; the resolver calls it from ResolveTableSpot.

/** The verdict of a body landing on the announce table. */
USTRUCT(BlueprintType)
struct FBannonTableImpactResult
{
	GENERATED_BODY()

	/** True when the impact force beat the threshold. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Tables") bool bShattered = false;

	/** Poise shock (the damage the fighter's pools understand). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Tables") float PoiseShock = 0.0f;

	/** Localized spine damage (NOT generic HP — the fighter has no spine-HP
	 * pool yet, so the resolver logs this rather than applying it). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Tables") float SpineDamage = 0.0f;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FOnTableShattered, FVector, Location, float, PoiseShock, float, SpineDamage);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonDestructibleAnnounceTables : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonDestructibleAnnounceTables();

	/** Force (N) that shatters an announce table. 250 N — announce tables are
	 * flimsier than ring tables (350 N). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Tables")
	float TableThresholdN = 250.0f;

	/** Fired when the table shatters — Blueprint drives debris/sound/crowd. */
	UPROPERTY(BlueprintAssignable, Category="Bannon|Tables")
	FOnTableShattered OnTableShattered;

	/** A body lands on the announce table. FallVel is cm/s downward (UE units).
	 * Returns the shatter verdict; broadcasts on shatter. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Tables")
	FBannonTableImpactResult ResolveTableImpact(float VictimMassKg, float FallVelCmPerSec, FVector Location);

protected:
	virtual void BeginPlay() override;
};
