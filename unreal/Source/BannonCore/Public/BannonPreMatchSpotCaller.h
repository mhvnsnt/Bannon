// Copyright BANNON.
// BANNON_PRE_MATCH_SPOT_CALLER — the pre-match Shot Caller: UVPW's form of the
// spot call (S5, from S1 §1).
//
// SOURCE: Ultra Violence Pro Wrestling's pre-match spot calling, as described in S1
// §1 (the teardown). Before the bell, the two sides jointly call 3 premade set
// pieces; during the match a SHARED match-points bucket fills from Flow events and
// big bumps; when the bucket reaches a set piece's threshold the set piece UNLOCKS
// and is dynamically loaded in (spawned at its pre-defined placement during a camera
// cut); a three-slot tracker follows each set piece Pending -> Armed -> Hit | Missed;
// and a hit set piece pays a promoter bonus to BOTH fighters.
//
// HOW IT MEETS M5's QUEUE (it does NOT rebuild it): M5 built the native planned-spot
// queue (bannon_shotcaller.h, MAX_PLANNED_SPOTS = 8) and the UE PlanSpot /
// StartNextPlannedSpot on UBannonShotCaller. This component owns everything AROUND
// that queue — the set-piece catalog, the call-out flow, the shared pool, the
// threshold unlock, the tracker, the promoter bonus — and when a set piece unlocks
// it PlanSpots the set piece's steps into M5's queue. The booking flow starts the
// plan at the bell (StartNextPlannedSpot); planned completions auto-advance (M5).
//
// THE CALL-OUT FLOW (the UMG widget drives it; this component owns the data + flow):
//   1. BeginCallOut() opens the pre-match call-out (before the bell).
//   2. PickSetPiece(0 or 1, SetPieceId) — each side picks up to 3 set pieces from
//      the catalog. In 1P the player picks and the AI AGREES: the widget calls
//      PickSetPiece for the AI side with the agreed picks (the AI agreement logic
//      is Blueprint/AI work — this component records both sides' picks).
//   3. ConfirmPicks(AgreedSetPieces) locks the 3 jointly-called set pieces into the
//      three tracker slots (Pending). The widget resolves the negotiation — in 1P
//      the agreed 3 ARE the player's 3.
//   4. During the match the resolver feeds the shared pool (ReportFlowEvent /
//      ReportWeaponHit / ReportBigBump). When the pool reaches a slot's threshold
//      the slot unlocks: SpawnSetPiece fires (Blueprint spawns the props at the
//      set piece's pre-defined placement — during a camera cut, via the camera
//      director's off-screen swap window), the slot goes Armed, and the set
//      piece's steps are PlanSpotted into the Shot Caller.
//   5. When the armed set piece's spot completes, the slot goes Hit and
//      OnSetPieceHit fires — the match manager binds it to the existing GAS path
//      (the Shot Caller ability, the same x1.10 window a live spot pays), tagged
//      with Bannon.ShotCaller.PreMatchSpot so the bonus reads as pre-match. The
//      window benefits BOTH fighters (whoever attacks while it is up). When the
//      spot breaks, the slot goes Missed.
//
// THE TRACKER UI (Mars's no-flashing-score rule): the three-slot tracker is a small,
// unobtrusive indicator — three quiet marks, not a scoreboard. The widget reads
// GetSlot / GetMatchPoints; nothing here draws a HUD.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. The UMG
// widget itself is Blueprint work (not in this PR) — this component exposes the
// contract above. First real UE compile is the UE5/Lyra build program's job.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "Engine/DataTable.h"
#include "BannonShotCaller.h"
#include "BannonPreMatchSpotCaller.generated.h"

class UBannonShotCaller;

/** One premade set piece (a DataTable row — DT_BannonSetPieces). The steps are the
 * spot the set piece becomes when it is armed (planned into the Shot Caller). */
USTRUCT(BlueprintType)
struct FBannonSetPieceRow : public FTableRowBase
{
	GENERATED_BODY()

	/** Stable id (the row name). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	FName SetPieceId;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	FString DisplayName;

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	FString Description;

	/** Match points the shared pool must reach to unlock this set piece. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	float Cost = 50.0f;

	/** The pre-defined placement the props spawn at ("ringside_left",
	 * "stage_ramp", ... — the level defines the placements). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	FName Placement;

	/** Props the set piece needs (tables, ladders, ... — the spawn reads this). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	TArray<FName> RequiredProps;

	/** The spot this set piece becomes when armed (planned into the Shot Caller). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	TArray<FBannonSpotStep> Steps;

	/** Extra crowd heat when the set piece hits. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	float HeatBonus = 0.0f;
};

/** A tracker slot's state: Pending (called, not yet unlocked) -> Armed (unlocked
 * and spawned, spot planned) -> Hit (the spot completed) | Missed (the spot broke). */
UENUM(BlueprintType)
enum class EBannonPreMatchSlotState : uint8 { Pending, Armed, Hit, Missed };

/** One of the three tracker slots. */
USTRUCT(BlueprintType)
struct FBannonPreMatchSlot
{
	GENERATED_BODY()

	UPROPERTY(BlueprintReadOnly, Category="Bannon|PreMatch")
	FName SetPieceId;

	UPROPERTY(BlueprintReadOnly, Category="Bannon|PreMatch")
	EBannonPreMatchSlotState State = EBannonPreMatchSlotState::Pending;

	/** The match-points threshold for this slot (its set piece's Cost). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|PreMatch")
	float Threshold = 0.0f;

	UPROPERTY(BlueprintReadOnly, Category="Bannon|PreMatch")
	FName Placement;
};

DECLARE_DYNAMIC_MULTICAST_DELEGATE(FBannonCallOutBegunDelegate);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonPreMatchSlotUnlockedDelegate, int32, SlotIndex, FName, SetPieceId);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams(FBannonSetPieceHitDelegate, int32, SlotIndex, FName, SetPieceId, float, HeatGained);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonSetPieceMissedDelegate, int32, SlotIndex, FName, SetPieceId);

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonPreMatchSpotCaller : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonPreMatchSpotCaller();

	/** The set-piece catalog (DT_BannonSetPieces). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	UDataTable* SetPieceTable = nullptr;

	/** The match's Shot Caller (on the match manager; auto-found on BeginPlay if unset).
	 * Armed set pieces are PlanSpotted into it. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	UBannonShotCaller* ShotCaller = nullptr;

	/** Match points per Flow event (BANNON TUNING — S1 states the shared bucket, not the rates). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	float PointsPerFlowInput = 1.0f;

	/** Match points per weapon hit. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	float PointsPerWeaponHit = 5.0f;

	/** Match points per big bump (a dive / high throw), scaled by ImpactMult. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|PreMatch")
	float PointsPerBigBump = 8.0f;

	/** Tracker slots (always 3 — the three jointly-called set pieces). */
	static constexpr int32 SlotCount = 3;

	// ── the call-out flow (the UMG widget drives these, pre-match) ───────────────────────
	/** Open the pre-match call-out (before the bell). Clears picks and slots. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void BeginCallOut();

	/** One side picks a set piece (PlayerIndex 0 or 1; up to 3 per side, no duplicates
	 * within a side). False when the call-out is closed, the side is full, the pick is
	 * a duplicate, or the set piece is not in the catalog. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	bool PickSetPiece(int32 PlayerIndex, FName SetPieceId);

	/** The picks one side has made so far. */
	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	TArray<FName> GetPicks(int32 PlayerIndex) const;

	/** Lock the 3 jointly-called set pieces into the tracker slots (Pending). The
	 * widget resolves the negotiation — in 1P the agreed 3 are the player's 3. False
	 * when the call-out is closed, the list is not exactly 3 distinct catalog pieces,
	 * or the picks were already confirmed. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	bool ConfirmPicks(const TArray<FName>& AgreedSetPieces);

	// ── the tracker (the widget reads these) ─────────────────────────────────────────────
	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	FBannonPreMatchSlot GetSlot(int32 Index) const;

	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	float GetMatchPoints() const { return MatchPoints; }

	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	float GetThresholdForSlot(int32 Index) const;

	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	bool IsCallOutOpen() const { return bCallOutOpen; }

	// ── the shared pool (the resolver feeds these during the match) ──────────────────────
	/** A Flow event happened (any resolved input): the shared bucket fills a little. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void ReportFlowEvent(float ImpactMult);

	/** A weapon hit landed: the bucket fills more. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void ReportWeaponHit();

	/** A big bump landed (a dive / high throw): the bucket fills the most. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void ReportBigBump(float ImpactMult);

	/** Add match points directly (Blueprint / testing). Unlocks are checked after every add. */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void AddMatchPoints(float Points);

	/** The gameplay tag marking a pre-match spot bonus (registered in
	 * DefaultGameplayTags.ini). The GAS ability reads it to tell a pre-match bonus
	 * from a live one. */
	UFUNCTION(BlueprintPure, Category="Bannon|PreMatch")
	static FName GetPreMatchTag();

	/** Clear picks, slots, and the pool. Call on match start (before BeginCallOut). */
	UFUNCTION(BlueprintCallable, Category="Bannon|PreMatch")
	void ResetForMatch();

	/** Spawn a set piece's props at its pre-defined placement. Blueprint implements
	 * the spawn (it runs during a camera cut — see the camera director's off-screen
	 * swap window — so the props appear without the player watching them pop in). */
	UFUNCTION(BlueprintImplementableEvent, Category="Bannon|PreMatch")
	void SpawnSetPiece(FName SetPieceId, int32 SlotIndex, FName Placement);

	UPROPERTY(BlueprintAssignable, Category="Bannon|PreMatch") FBannonCallOutBegunDelegate OnCallOutBegun;
	UPROPERTY(BlueprintAssignable, Category="Bannon|PreMatch") FBannonPreMatchSlotUnlockedDelegate OnSlotUnlocked;
	UPROPERTY(BlueprintAssignable, Category="Bannon|PreMatch") FBannonSetPieceHitDelegate OnSetPieceHit;
	UPROPERTY(BlueprintAssignable, Category="Bannon|PreMatch") FBannonSetPieceMissedDelegate OnSetPieceMissed;

protected:
	virtual void BeginPlay() override;

private:
	/** Unlock every Pending slot whose threshold the pool has reached (in slot order).
	 * An unlocked slot spawns its set piece, goes Armed, and PlanSpots its steps. */
	void CheckUnlocks();

	/** The Shot Caller called a spot: when it is one of the armed set pieces' spots
	 * (matched by steps), it becomes the active set-piece spot. */
	UFUNCTION()
	void OnSpotCalledHandler(const FBannonSpot& Spot);

	/** The active set-piece spot completed: its slot goes Hit (promoter bonus fires). */
	UFUNCTION()
	void OnSpotCompletedHandler(float HeatGained, float Multiplier);

	/** The active set-piece spot broke: its slot goes Missed. */
	UFUNCTION()
	void OnSpotBrokenHandler(float Chaos);

	const FBannonSetPieceRow* FindSetPieceRow(FName SetPieceId) const;
	static bool StepsMatch(const FBannonSpot& Spot, const FBannonSetPieceRow& Row);

	TArray<FName> Picks[2];
	TArray<FBannonPreMatchSlot> Slots;
	float MatchPoints = 0.0f;
	bool bCallOutOpen = false;
	bool bPicksConfirmed = false;

	/** The armed slot whose spot is currently running (-1 when none). */
	int32 ActiveSlotIndex = -1;
};
