// Copyright BANNON.
// Plays a crafted move: its parts, in order, through the owner's AnimInstance.
//
// Each part plays its montage (when one is assigned — parts ship without
// montages until the animation is authored, and the player still runs the
// TIMING: a part with no montage is a timed beat, so the move's rhythm and
// impact points work before any animation lands). At a part's HitTimeSec the
// OnCraftedMoveImpact delegate fires with the part's damage share — the combat
// system applies the damage there. At the end of the last part,
// OnCraftedMoveFinished fires.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once
#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonCreationSaveProfile.h"
#include "BannonCraftedMovePlayer.generated.h"

// Fired when a part's impact lands: which part, and its share (0-100) of the
// move's damage. The combat system applies the damage from this.
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonOnCraftedMoveImpact, int32, PartIndex, int32, DamageSharePct);

// Fired when a part starts playing (for UI / debug).
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonOnCraftedMovePartStarted, int32, PartIndex, FName, PartID);

// Fired when the whole move finishes (or is stopped early — see bCompleted).
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonOnCraftedMoveFinished, FName, MoveID, bool, bCompleted);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONENGINE_API UBannonCraftedMovePlayer : public UActorComponent
{
	GENERATED_BODY()
public:
	UBannonCraftedMovePlayer();

	// Play a crafted move from its first part. Returns false when the move
	// has no parts (a tweak of a stock move with no parts plays through the
	// stock move's own animation instead — not this player).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool PlayCraftedMove(const FCraftedMove& Move);

	// Stop the current move early (fires OnCraftedMoveFinished with bCompleted=false).
	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	void StopCraftedMove();

	UFUNCTION(BlueprintCallable, Category="Bannon|Craft")
	bool IsPlaying() const { return bPlaying; }

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Craft")
	int32 CurrentPartIndex = -1;

	UPROPERTY(BlueprintReadOnly, Category="Bannon|Craft")
	FName CurrentMoveID;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Craft")
	FBannonOnCraftedMoveImpact OnCraftedMoveImpact;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Craft")
	FBannonOnCraftedMovePartStarted OnCraftedMovePartStarted;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Craft")
	FBannonOnCraftedMoveFinished OnCraftedMoveFinished;

protected:
	virtual void BeginPlay() override;
	virtual void EndPlay(const EEndPlayReason::Type EndPlayReason) override;

private:
	void PlayPart(int32 Index);
	void FireImpact(int32 PartIndex);
	void AdvanceToNextPart();

	FCraftedMove PlayingMove;
	bool bPlaying = false;
	FTimerHandle PartTimerHandle;
	FTimerHandle ImpactTimerHandle;
};
