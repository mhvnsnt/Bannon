// Copyright BANNON.
// The CPU wrestler's driver: feeds UBannonAIBrain a situation every decision
// tick and turns the brain's answer into movement, lockups, submissions and
// move requests.
//
// The brain decides WHAT (a moveset slot or an ACT_* behaviour, from the CPU
// Logic tables); this controller decides HOW (where to move, when to lock up,
// which fighter API to call). Move execution for strike/dive/grapple slots
// goes through the RequestedMoveID seam + OnMoveChosen delegate — the combat
// executor (a later lane's work, W5's area) reads the request and performs the
// move. What the controller CAN do directly today: approach, strafe, lock up
// (InitLockup), submit (InitSubmission), reverse (ExecuteReversal), and leave
// or re-enter the ring.
//
// Situation derivation reads the fighter's real state (bCrumpled, bIsStunned,
// GroundPosition, distance, corner/ring geometry) plus controller-tracked
// grapple state — ABannonFighter carries no lockup flag, so the controller
// owns bInLockup itself.
//
// STRUCTURAL ONLY: this file has not been compiled against the UE toolchain
// (no toolchain in the sandbox). First real compile is on the Oracle VM.
#pragma once

#include "CoreMinimal.h"
#include "AIController.h"
#include "BannonCpuLogic.h"
#include "BannonMoveData.h"
#include "BannonFighterAIController.generated.h"

class ABannonFighter;
class UBannonAIBrain;

// Fired when the brain picks a moveset slot: the combat executor's hook.
// SlotID is the moveset slot (e.g. grapple_front_light); MoveID is the move
// in that slot from this fighter's moveset.
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonOnMoveChosen, FName, SlotID, FName, MoveID);

UCLASS()
class BANNONCORE_API ABannonFighterAIController : public AAIController
{
	GENERATED_BODY()

public:
	ABannonFighterAIController();

	// Which default CPU Logic tables this fighter uses.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	EBannonCpuArchetype CpuArchetype = EBannonCpuArchetype::Balanced;

	// The brain (created in OnPossess from CpuArchetype).
	UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
	UBannonAIBrain* Brain = nullptr;

	// This fighter's moveset: slot -> move. Defaults to CreateDefaultMoveset;
	// assign a loaded moveset (LoadMovesetFromJson/File) to customise.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	FBannonMovesetState Moveset;

	// The opponent. Set by the match setup, or auto-found (nearest other
	// ABannonFighter) when left null.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	ABannonFighter* Opponent = nullptr;

	// Seconds between brain decisions (0.5 = twice a second; the brain is not
	// re-rolled every frame).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI", meta=(ClampMin="0.1", ClampMax="5.0"))
	float DecisionInterval = 0.5f;

	// Ring geometry (cm). The level sets these to match its ring; the defaults
	// fit a 20-foot ring. Corner/centre/out-of-ring situations derive from them.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	FVector RingCenter = FVector::ZeroVector;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	float RingHalfExtent = 600.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	float CornerDistance = 250.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	float ApronWidth = 120.0f;

	// Decision ranges (cm): inside GrappleRange the fighters can lock up;
	// beyond FarRange the situation is Far.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	float GrappleRange = 150.0f;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|AI")
	float FarRange = 400.0f;

	// The move the brain currently wants performed (the combat executor's
	// seam): the MoveID from the chosen slot, or None when the brain picked
	// an ACT_* behaviour instead. Cleared when the executor consumes it.
	UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
	FName RequestedMoveID;

	// The slot the brain last chose (e.g. grapple_front_light), or an ACT_*
	// behaviour name. NAME_None when no decision has been made yet.
	UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
	FName LastDecision;

	// The situation the brain last decided from (for debug / HUD).
	UPROPERTY(BlueprintReadOnly, Category="Bannon|AI")
	EBannonCpuSituation CurrentSituation = EBannonCpuSituation::Standing;

	UPROPERTY(BlueprintAssignable, Category="Bannon|AI")
	FBannonOnMoveChosen OnMoveChosen;

	virtual void OnPossess(APawn* InPawn) override;
	virtual void Tick(float DeltaTime) override;

	// Point the controller at a new opponent mid-match (tag matches).
	UFUNCTION(BlueprintCallable, Category="Bannon|AI")
	void SetOpponent(ABannonFighter* NewOpponent);

	// The move the executor should perform for a slot, from this moveset.
	UFUNCTION(BlueprintCallable, Category="Bannon|AI")
	FName ResolveSlotToMove(FName SlotID) const;

protected:
	// Work out the situation from fighter state + geometry (see the header
	// comment for the derivation order).
	EBannonCpuSituation DeriveSituation() const;

	// Run one brain decision and act on it.
	void DecideAndAct();

	// Carry out a brain decision: ACT_* behaviours move/act directly, slot
	// ids resolve to a move request (+ the real fighter API where one exists).
	void ExecuteDecision(FName Decision);

	// Movement helpers for the ACT_* behaviours.
	void MoveTowardOpponent();
	void MoveBehindOpponent();
	void MoveToIdealRange();
	void CircleOpponent();
	void MoveOutOfRing();
	void MoveIntoRing();

	bool IsOpponentNearCorner() const;
	bool IsOpponentNearCenter() const;
	bool IsOpponentOutOfRing() const;
	bool IsSelfOutOfRing() const;
	bool IsBehindOpponent() const;

	ABannonFighter* GetFighter() const;

private:
	float TimeSinceDecision = 0.0f;
	bool bInLockup = false;
	bool bOpponentWhipped = false;
	float WhipWindow = 0.0f;
	float OpponentHpAtLastDecision = 10000.0f;
	bool bLastMoveHit = false;
	int32 SelfDownFrames = 0;
};
