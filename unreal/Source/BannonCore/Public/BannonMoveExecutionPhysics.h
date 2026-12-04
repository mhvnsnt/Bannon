// Copyright BANNON.
// BANNON_MOVE_EXECUTION_PHYSICS — the seam that makes a wired move PLAY with Bannon physics (M5).
//
// MARS'S DESIGN RULE (2026-11-19): "let's start getting the actual moves from the actual games
// wired up and then adding our physics on top of them." The clips are CHOREOGRAPHY — position
// targets the animation plays toward. The physics decides whether the move completes, how much
// it costs, and what it does. This component IS that decision: a move request (a DataTable row,
// referenced by MoveID) flows into the combat resolver, and the resolver runs it through this
// seam BEFORE the choreography plays. The seam never reads a clip; it reads the row + the two
// fighters, runs the native laws, and hands back an execution result the resolver routes to its
// typed damage paths and the animation layer plays back (hoist rate, teeter, outcome branch).
//
// EVERY MOVE FLOWS THROUGH ALL FOUR GATES (Mars, 2026-11-19 — the BANNON_LIFTPHYS extension):
// the lift/struggle/exertion physics applies to every move, not just lifts/suplexes. A strike
// still has exertion + balance; a submission still has struggle + exertion. Each gate always
// runs and records its verdict; a gate that does not apply to a move kind says NotApplicable
// with the reason, it is never silently skipped.
//
//   (1) LIFT — can the attacker lift this opponent? Runs the native lift model
//       (bannon_grapple.h liftStep: Xia/Frey-Law muscle fatigue + Hill hoist + SIMBICON balance
//       pendulum) for moves whose EngineKey hoists the victim. Clean / Struggle / Dropped /
//       Collapse / Crash / Stall come from the sim, never a dice roll. Non-hoist moves record
//       NotApplicable. The old BANNON_LIFT_CHECK verdict (canLift) is still computed and
//       recorded as a diagnostic — the web rule is "the lift is attempted and physics decides",
//       so the check never refuses a lift.
//   (2) STRUGGLE — the victim's resistance (liftResistance: poise + stamina + mash + conscious).
//       Hoist moves integrate it in the sim; submissions compare the attacker's crank against
//       it (the submissionStep law's own net: crank - resist*0.8) for the lock-on verdict; pins
//       resolve it through the kickout law at count time (the resolver fills that verdict in
//       after ResolvePin — the seam records NotApplicable for pins, with the reason).
//   (3) EXERTION — stamina. The row's StaminaCost PLUS the hoist drain (16/s x active motor
//       units, integrated over the simulated hoist — the lift doc's number, homed as
//       LIFT_STAMINA_DRAIN_PER_SEC) PLUS the botch cost when a lift fails. The seam COMPUTES
//       the cost; the resolver SPENDS it through the existing SpendStamina path (the typed
//       entries spend the row part when they run; ExecuteWiredMove spends the rest). Fatigue
//       (MF) persists on the fighter across moves in this component — a grinding lift leaves
//       exhaustion that carries into the next one — and recovers lazily between moves at the
//       published rate (fatigueStep with no load).
//   (4) BALANCE — post-move stability for both fighters, from momentum/weight/collision, not
//       canned recovery. Attacker: the lift sim's teeter (hoists), botch knockdown (failed
//       lifts). Victim: the predicted crumple from the UE poise rule (ApplyImpact takes poise
//       down by 2x impact — the UE rule, NOT the native 1x; the seam predicts with the UE
//       rule). The resolver corrects both stabilities from the fighters' real state after
//       damage is applied, so the returned struct is accurate, not just predicted.
//
// V1 IS SYNCHRONOUS: ExecuteMove runs the whole hoist sim to completion in FIXED_DT steps
// (up to the 12 s safety ceiling from the web) and returns the outcome. The animation layer
// consumes HoistRate (1.0 = authored speed, slower = grinding), MaxTeeter (the lean), and the
// outcome branch. Live mid-hoist input (mash changing the outcome DURING the lift) is the v2
// async seam — the gates and the law calls stay the same, only the timing moves. The victim's
// mash is sampled at execution time from CornerMashInput (the fighter's mash channel).
//
// STRENGTH: ABannonFighter has no strength attribute yet, so the seam takes AttackerStrength01
// (0..1) as an input. The default 0.6 is the native docs' own "average strength" (the
// LIFT_LOAD_SCALE comment's arithmetic: equal mass, str 0.6, fresh, no resistance = 57% MVC).
// When the stats lane lands a strength attribute on the fighter, the resolver reads it instead
// of taking the parameter. The row's Power does NOT feed the lift check — Power is the move's
// damage rating, not the lifter's strength; conflating them would let a weak fighter lift a
// giant by picking a strong move. Power feeds damage (DamageForPower) and the row's
// StaminaCost (power/3 by the web rule).
//
// MASS: StrikeMass x 100 kg (the W5 convention — StrikeMass is a ratio, and the dive sites
// already use StrikeMass x 100 kg for masses).
//
// DAMAGE: BaseDamage = Power / 10 (Power -1 = not a damage move = 0). The reference hit
// (damage 6, the value the ragdoll curve and the resolver's Flow weight pin) is Power 60 —
// a Strong move on the AKI taxonomy. This mapping is the seam's tuning choice, not a native
// law; the balance lane recalibrates it with real damage tuning. Botch damage comes from
// botchRelease in HP units and is converted to impact units (/ DMG_SCALE) before ApplyImpact.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. The native pieces
// this seam composes are pinned by native/tests/test_m5_physics_seam.cpp (planned Shot
// Caller spots, the botch unit conversion, the submission lock-on arithmetic, the canLift
// diagnostic boundary). The first real UE compile is still ahead.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonMoveData.h"
// Full include, not a forward declaration: FBannonMoveRequest carries ABannonFighter*
// UPROPERTIES, and UHT needs the complete UCLASS for those (no cycle —
// BannonFighter.h does not include this header).
#include "BannonFighter.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_grapple.h"
#include "bannon_solvers.h"
THIRD_PARTY_INCLUDES_END

#include "BannonMoveExecutionPhysics.generated.h"

/** What one gate said about a move. Every gate runs for every move — a gate that does not
 * apply says NotApplicable with the reason in the execution struct, never silence. */
UENUM(BlueprintType)
enum class EBannonMoveGateVerdict : uint8
{
	Pass,
	NotApplicable,
	Degraded,
	Failed
};

/** What the physics did with the move. */
UENUM(BlueprintType)
enum class EBannonMoveOutcome : uint8
{
	/** The move lands as choreographed. */
	Completed,
	/** Lands, but it was a grind (slow hoist / heavy teeter). Full damage, higher cost. */
	CompletedStruggle,
	/** Lands at reduced effect — a dropped lift: the victim falls from partial height. */
	Degraded,
	/** The physics failed mid-move: crash / collapse / stall. Botch damage applies instead. */
	Botched,
	/** Never started: bad request, no victim when one is needed, hold refused. */
	Failed
};

/** Post-move stability for one fighter. Down for the victim means the move worked; Down for
 * the attacker means the move backfired. */
UENUM(BlueprintType)
enum class EBannonFighterStability : uint8
{
	Stable,
	Unsteady,
	Down
};

/** Everything the seam decided about one move execution. The resolver fills DamageApplied
 * and corrects the stabilities after the typed damage path runs. */
USTRUCT(BlueprintType)
struct FBannonMoveExecution
{
	GENERATED_BODY()

	/** The row that was executed. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") FName MoveID;

	/** The four gate verdicts — every move flows through all four gates. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonMoveGateVerdict LiftVerdict = EBannonMoveGateVerdict::NotApplicable;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonMoveGateVerdict StruggleVerdict = EBannonMoveGateVerdict::NotApplicable;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonMoveGateVerdict ExertionVerdict = EBannonMoveGateVerdict::NotApplicable;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonMoveGateVerdict BalanceVerdict = EBannonMoveGateVerdict::NotApplicable;

	/** What the physics did with the move. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonMoveOutcome Outcome = EBannonMoveOutcome::Failed;

	/** The native lift outcome (bannon::LiftOutcome) when a hoist ran; -1 when none did. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") int32 LiftOutcome = -1;

	/** The old BANNON_LIFT_CHECK verdict (canLift), recorded for comparison only — the lift
	 * is attempted and physics decides, so this never refuses a lift. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") bool bLiftCheckWouldRefuse = false;

	/** Base damage from the row's Power (Power/10; 0 when Power is -1). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float BaseDamage = 0.0f;
	/** Damage the victim actually takes (base, reduced on a degraded lift, botch damage on
	 * a failed lift, 0 on a stall / failed lock-on / non-damage move). Impact units. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float VictimDamage = 0.0f;
	/** Damage the attacker takes himself (botched lifts only — the load comes down on him). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float AttackerSelfDamage = 0.0f;
	/** Damage the resolver's typed path applied (0 when no typed path ran). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float DamageApplied = 0.0f;

	/** Total stamina the move costs (row cost + hoist drain + botch cost). The resolver
	 * spends it; this is what the seam computed. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float StaminaCost = 0.0f;
	/** Stamina actually spent (less than StaminaCost when the tank ran dry mid-move). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float StaminaSpent = 0.0f;
	/** The hoist's exertion drain alone (16/s x MA, integrated) — 0 when no hoist ran. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float HoistDrain = 0.0f;

	/** Simulated hoist duration in seconds (0 when no hoist ran). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float HoistTimeSec = 0.0f;
	/** Hoist playback rate for the choreography: 1.0 = authored speed, slower = grinding. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float HoistRate = 1.0f;
	/** Highest the load got (0..1) — the degrade scale for a dropped lift. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float HoistPeakH = 0.0f;
	/** Worst balance lean during the hoist (0..1+; 0.35 is the struggle threshold, 1 is a crash). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float MaxTeeter = 0.0f;
	/** The victim's resistance 0..1 (liftResistance) — the struggle gate's input. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float Resist01 = 0.0f;
	/** The attacker's carried muscle fatigue (MF) after the move — exhaustion carries over. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float AttackerFatigueMF = 0.0f;

	/** Submission lock-on (Sub moves only): the crank vs the resistance that decided it. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") bool bHoldLocked = false;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float AttackerCrank = 0.0f;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") float DefenderResist = 0.0f;

	/** Pin result (Pin moves only): false until the resolver runs the kickout law. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") bool bPinHeld = false;

	/** Post-move stability (predicted by the seam, corrected by the resolver after damage). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonFighterStability AttackerStability = EBannonFighterStability::Stable;
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") EBannonFighterStability VictimStability = EBannonFighterStability::Stable;
	/** The hit drops the victim (poise at 0). */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") bool bVictimCrumples = false;

	/** Botch release velocity for the victim (cm/s, UE units) — the ragdoll/animation layer
	 * throws the body with this on a failed lift. Zero when no botch. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") FVector BotchVictimVelocity = FVector::ZeroVector;

	/** Plain-language reason for a non-clean outcome ("" when clean). For the log / UI. */
	UPROPERTY(BlueprintReadOnly, Category="Bannon|Execution") FString DegradeReason;
};

/** One move request: the row to execute + the context the routing needs. The seam itself
 * only needs the row, the fighters, and the strength — DiveHeightCm / KickTime /
 * ImpactVelCmPerSec are routing inputs the resolver passes to its typed entries. */
USTRUCT(BlueprintType)
struct FBannonMoveRequest
{
	GENERATED_BODY()

	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") ABannonFighter* Attacker = nullptr;
	/** Null for taunts (no victim). Every other kind needs one. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") ABannonFighter* Victim = nullptr;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") FName MoveID;
	/** The attacker's speed at impact, cm/s (Shot Caller heat). Pass GetVelocity().Size(). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") float ImpactVelCmPerSec = 0.0f;
	/** Dive fall height, cm (top rope ~150). Dive moves only — the crowd pops for the fall. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") float DiveHeightCm = 0.0f;
	/** Pin count time in seconds (the kickout is evaluated at this count). Pin moves only. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") float KickTime = 0.0f;
	/** The attacker's strength 0..1. Default 0.6 = the native docs' league-average strength
	 * (see the header comment). The stats lane replaces this with a fighter attribute. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MoveRequest") float AttackerStrength01 = 0.6f;
};

/** One fighter's carried muscle fatigue: the three-compartment state + when it was last
 * touched (recovery is computed lazily from the elapsed match time). */
struct FSeamFatigueState
{
	bannon::LiftFatigue Fatigue;
	// -1 = never touched (the first FatigueFor call sets it without recovering).
	float LastSeenMatchTime = -1.0f;
};

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonMoveExecutionPhysics : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonMoveExecutionPhysics();

	/** EngineKeys whose moves HOIST the victim (the lift sim runs for these). A Pos grapple
	 * with a key NOT in this list is a drop / throw / control move — the lift gate records
	 * NotApplicable for it. Extend this list (in the constructor defaults, or per-match in
	 * Blueprint) as new engine keys land; the row's EngineKey selects its profile, so new
	 * rows with known keys work with no code change. Deliberately NOT in this list:
	 * DDT / REVERSE_DDT / BUTTERFLY_DDT / STUNNER (drops — gravity, not a hoist),
	 * CORNER_THROW (throws/flips), TOP_ROPE (mixed family — avalanche dives + top-rope
	 * brainbusters under one key; the key needs splitting before it gets a profile). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Execution")
	TArray<FName> HoistingEngineKeys;

	/** Run the four gates for one move row against two fighters. Synchronous (see the
	 * header comment): the hoist sim runs to completion in FIXED_DT steps and the whole
	 * execution comes back in one struct. Does NOT spend stamina or apply damage — it
	 * computes them; the resolver applies them through its existing paths. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	FBannonMoveExecution ExecuteMove(const FBannonMoveRow& Move, ABannonFighter* Attacker, ABannonFighter* Victim, float AttackerStrength01 = 0.6f);

	/** Does this row hoist the victim (a Pos grapple with a hoisting EngineKey)? */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	bool MoveHoistsVictim(const FBannonMoveRow& Move) const;

	/** Base damage from the row's Power: Power/10, 0 when Power is -1 (not a damage move).
	 * The seam's tuning choice, not a native law (see the header comment). */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static float DamageForPower(int32 Power);

	/** A fighter's mass in kg: StrikeMass x 100 (the W5 convention). */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static float MassKgForFighter(const ABannonFighter* Fighter);

	/** Stability for a (poise, crumpled) state: Down at poise 0 / crumpled, Unsteady at
	 * poise 1..35 (35 is the crumple-recovery threshold in RegenStamina), Stable above.
	 * The seam predicts with scratch poise; the resolver corrects with live state. */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static EBannonFighterStability StabilityForState(float Poise, bool bCrumpled);

	/** A fighter's current carried fatigue (MF, 0..1) — 0 for a fresh fighter. */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	float GetFatigueMF(ABannonFighter* Fighter);

	/** Clear every fighter's carried fatigue. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ResetForMatch();

private:
	/** The lift sim for one hoist: runs liftStep at FIXED_DT until the sim resolves (or
	 * the 12 s safety ceiling), with the attacker's stamina draining live (16/s x MA) so
	 * the target load rises as the tank empties — the web's live coupling. Fills the
	 * lift/struggle/exertion/balance fields of Exec. Returns the native lift outcome. */
	int32 RunHoistSim(const FBannonMoveRow& Move, ABannonFighter* Attacker, ABannonFighter* Victim,
		float AttackerStrength01, float Resist01, FBannonMoveExecution& Exec);

	/** Submission lock-on: the attacker's crank (his remaining tank) vs the victim's
	 * resistance, through the submissionStep law's own net (crank - resist*0.8). */
	bool EvaluateSubmissionLock(ABannonFighter* Attacker, float Resist01, FBannonMoveExecution& Exec);

	/** The victim's resistance 0..1 (liftResistance): poise + stamina + mash + conscious.
	 * Conscious = not crumpled (a knocked-out body is dead weight, no resistance). */
	static float ResistanceForVictim(const ABannonFighter* Victim);

	/** Fetch a fighter's fatigue state, recovering it lazily for the match time since it
	 * was last touched (fatigueStep with no load — the published recovery rate). */
	FSeamFatigueState& FatigueFor(ABannonFighter* Fighter);

	/** Match clock in seconds (GetWorld time; 0 with no world). */
	float MatchTime() const;

	/** Carried fatigue per fighter. TWeakObjectPtr keys so a destroyed fighter's entry
	 * goes stale instead of dangling; pruned on every ExecuteMove. */
	TMap<TWeakObjectPtr<ABannonFighter>, FSeamFatigueState> FighterFatigue;
};
