// Copyright BANNON.
// BANNON_COMBAT_RESOLVER — the hub that wires the north-star systems into combat (W5).
//
// WHY THIS EXISTS: the five Neckbreaker / Ultra Violence systems (Shot Caller, Flow,
// turnbuckle, kinetic ragdoll, crowd coupling) shipped as complete, tested components
// with ZERO callers — no C++ strike, whip, or pin resolution existed to call them
// (ApplyImpact itself had no C++ callers; resolveStrike lived only in a comment).
// This component IS that resolution: every typed entry point applies the damage,
// reports the move to the Shot Caller, links the Flow chain, feeds the crowd, and
// spends the stamina, in one place. Blueprint combat calls these entries instead of
// doing ad-hoc damage — every method is BlueprintCallable for exactly that reason.
//
// MODULE NOTE: BannonCore depends on BannonEngine, not the other way round, so the
// BannonEngine timing layer (BannonCombatTiming.h) cannot call the BannonCore
// components. The resolver is the bridge: it feeds the two-meter component
// (AddMomentumForMove / AddTauntMomentum / NoteReversalSuccess) whenever the
// attacker has one, and BannonEngine code reaches the north-star systems through it.
//
// WHAT EACH ENTRY DOES (the fan-out, every time):
//   - Damage: the attacker's crowd multiplier (UBannonCrowdCoupling — the consumer
//     the coupling header named) times the GAS spot-bonus window (x1.10 while the
//     Bannon.ShotCaller.SpotBonus tag is up), then Victim->ApplyImpact — which is
//     also where the kinetic ragdoll blend now lives, so every damage path gets it.
//   - Shot Caller: ReportMove with the move's kind, zone (computed from the ring by
//     ZoneForPosition — real zones, not Any), and move-library row id (MoveIdForRow:
//     AKI rows use their AnimId; 2K rows have no int32 id yet, so -1 = kind/zone match
//     until the move-data lanes land row ids).
//   - Flow: ReportInput with the hit's kinetic weight (ImpactMult — damage 6, the
//     reference hit, is 1.0).
//   - Crowd: the hit's energy accumulates into the per-frame FeedAction call (Tick),
//     and big moments React (weapon hits, dives, pins).
//   - Stamina: the move row's StaminaCost leaves the attacker.
//   - Two-meter: the attacker's UBannonTwoMeterComponent, when it has one, is fed.
//
// WHAT IT DOES NOT DO: pin success does not end the match (the caller / match-state
// logic decides that from the kickout result); a reversal has no Shot Caller kind
// (the spot vocabulary has none — reversals feed Flow only); rope runs feed the Shot
// Caller only (Flow has no rope-run kind). Those are vocabulary facts, not gaps.
//
// M5 — THE WIRED-MOVE ENTRY (ExecuteWiredMove): a move request (a DataTable row,
// referenced by MoveID) flows in here, and the resolver runs it through the move-
// execution physics seam (UBannonMoveExecutionPhysics) BEFORE the choreography plays:
// lift / struggle / exertion / balance, for EVERY move kind. The seam decides whether
// the move completes, how much it costs, and what it does; this entry routes the result
// to the typed paths above (strike / grapple / dive / taunt / pin) or, for a botched
// lift, applies the botch damage directly. The typed entries stay as they are for
// callers that already resolved physics elsewhere (turnbuckle smashes, weapon swings,
// direct Blueprint calls). Stamina rule on this path: the typed entry spends the row
// cost when it runs; ExecuteWiredMove spends everything the typed entry did not (the
// hoist drain + the botch cost, or the full cost when no typed entry ran) — the row
// cost is never charged twice.
//
// S5 — THE COMBAT GRAPH + THE GHOUL + PRE-MATCH FEEDS: the resolver consults the
// combat graph FIRST (ResolveViaGraph — intent tag + instigator state + target state
// -> a MoveID, executed through ExecuteWiredMove) and falls back to the typed entries
// when the graph has no answer (Phase 1 of the graph evolution — see
// BannonCombatGraph.h). It also feeds the two S5 systems that live off resolved
// combat: weapon hits feed the attacker's Ghoul meter (ReportWeaponHit), and Flow
// events + weapon hits + big bumps feed the pre-match caller's shared match-points
// pool (ReportFlowEvent / ReportWeaponHit / ReportBigBump) — the pool that unlocks
// the pre-match set pieces.
//
// VERIFICATION: STRUCTURALLY_VERIFIED — no UE toolchain in the sandbox. Every
// cross-reference was checked by hand against the headers it calls (see the W5
// report). First real UE compile is still ahead.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "Engine/DataTable.h"
#include "BannonShotCaller.h"
#include "BannonFlowScorer.h"
#include "BannonMoveData.h"
#include "BannonMoveExecutionPhysics.h"
#include "BannonCombatTiming.h"
#include "BannonCombatGraph.h"
#include "BannonCombatResolver.generated.h"

class AActor;
class ABannonFighter;
class UBannonCrowd;
class ABannonArena;
class UAbilitySystemComponent;
class UBannonCrowdWeaponHandoff;
class UBannonPreMatchSpotCaller;

UCLASS(ClassGroup=(Bannon), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonCombatResolver : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonCombatResolver();

	/** The match's Shot Caller (on the match manager; auto-found on BeginPlay if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonShotCaller* ShotCaller = nullptr;

	/** The match's crowd (auto-found on BeginPlay if unset). */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonCrowd* Crowd = nullptr;

	/** The arena (auto-found on BeginPlay if unset). Zones come from here. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	ABannonArena* Arena = nullptr;

	/** The match manager's AbilitySystemComponent (auto-found on BeginPlay if unset).
	 * Read for the GAS spot-bonus tag — the resolver never writes GAS state. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UAbilitySystemComponent* AbilitySystem = nullptr;

	/** The crowd weapon handoff (P5 — created in BeginPlay when unset). Its
	 * WeaponClasses map is Blueprint-populated: no weapon actor classes exist
	 * in C++ yet. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonCrowdWeaponHandoff* CrowdWeaponHandoff = nullptr;

	/** The move-execution physics seam (on the match manager; auto-found on BeginPlay
	 * if unset). ExecuteWiredMove runs every move through it before routing. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonMoveExecutionPhysics* MovePhysics = nullptr;

	/** The move DataTable ExecuteWiredMove looks rows up in (DT_BannonMoves_2K, or a
	 * merged table). Set in Blueprint; the rows are cached on first use. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UDataTable* MoveTable = nullptr;

	/** The combat graph (on the match manager; auto-found on BeginPlay if unset).
	 * ResolveViaGraph consults it first; the typed entries are the fallback. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonCombatGraph* CombatGraph = nullptr;

	/** The pre-match spot caller (on the match manager; auto-found on BeginPlay if
	 * unset). Flow events, weapon hits, and big bumps feed its shared match-points
	 * pool — the pool that unlocks the pre-match set pieces. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Resolver")
	UBannonPreMatchSpotCaller* PreMatchSpotCaller = nullptr;

	// ── combat-graph resolution (S5 — Phase 1 of the graph evolution) ───────────────────
	/** Resolve a combat-graph query to a move: intent tag + instigator state + target
	 * state -> a MoveID (executed through ExecuteWiredMove by the caller). False when
	 * there is no graph or the graph has no answer — the caller falls back to the
	 * typed entries. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	bool ResolveViaGraph(const FBannonCombatGraphQuery& Query, FName& OutMoveId);

	// ── wired-move execution (M5 — the physics seam entry) ───────────────────────────────
	/** Execute a wired move: look the row up by MoveID, run it through the physics seam
	 * (lift / struggle / exertion / balance), and route the result to the typed path
	 * for its EngineKind — strike / grapple / dive / taunt / pin — or apply the botch
	 * damage directly when the physics failed the lift. Submissions lock the hold on
	 * (or refuse it) through the seam and start the per-tick hold; positions run the
	 * gates and spend the cost but route no damage (they are setups — the positioning
	 * caller reports the whip/corner steps itself). Returns the full execution: the
	 * outcome, the gate verdicts, the damage applied, the stamina spent, the hoist
	 * rate / teeter for the choreography, and the post-move stabilities (corrected
	 * from the fighters' real state after damage). A bad request (no table, unknown
	 * MoveID, no victim when one is needed) returns a Failed execution and spends
	 * nothing. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	FBannonMoveExecution ExecuteWiredMove(const FBannonMoveRequest& Request);

	/** Reload the cached move rows from MoveTable (after a re-import). The cache loads
	 * lazily on the first ExecuteWiredMove; call this when the table changes. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void RefreshMoveCache();

	// ── typed resolution (the fan-out — see the header comment) ───────────────────────────
	/** A strike lands: crowd + spot-bonus scaled damage through ApplyImpact, Shot Caller
	 * Strike report, Flow Strike link, two-meter feed, stamina cost. Returns final damage. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveStrike(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec);

	/** A grapple move lands (suplex, slam, throw — not the grab that starts it). Same fan-out. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveGrapple(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec);

	/** A weapon hit lands. Same fan-out, plus the crowd reacts to the weapon impact. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveWeaponHit(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec);

	/** A light-tube hit lands (P5): the arena's shattering component decides whether
	 * the tube breaks. Shattered = cut damage + bleed risk from the glass; unshattered
	 * = blunt damage from the swing (a glass rod to the skull still hurts). Same
	 * fan-out as a weapon hit. Returns final damage. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveLightTubeHit(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float ImpactVelCmPerSec, float MassKg);

	/** A wrestler at the barricade asks the crowd for a weapon (P5): the handoff
	 * evaluates the offer (heat from the match-level crowd favor, distance to the
	 * barricade from the arena) and, when the crowd obliges, throws the weapon over
	 * the barricade toward the fighter. Returns the thrown weapon actor, or null
	 * when the crowd won't offer (or no class is mapped for the offered weapon).
	 * Per-fighter heat doesn't exist yet — the favor is the shared currency, so a
	 * hot room offers to whoever is at the barricade. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	AActor* ResolveCrowdWeaponHandoff(ABannonFighter* Fighter);

	/** A body runs into a side's ropes (P6): the rope's side config decides —
	 * normal rebounds clean, barbed rebounds and cuts, no ropes means out you
	 * go, light tubes give way and cut. A slow or gassed body tangles in the
	 * ropes instead of rebounding (the fighter's corner machine, Tangled
	 * state). Environmental damage — no attacker, so no crowd multiplier.
	 * Returns the contact damage applied (0 when clean). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveRopeContact(ABannonFighter* Fighter, int32 SideIndex, float ApproachVelCmPerSec, float MassKg);

	/** A body lands on the announce table (P6): the tables component decides
	 * whether it shatters; the poise shock is applied through ApplyImpact.
	 * The spine damage is computed by the law but has no fighter-side pool yet
	 * (localized spine HP is the follow-up) — it is logged, not applied.
	 * Environmental damage — no attacker, so no crowd multiplier. Returns the
	 * poise shock applied. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveTableSpot(ABannonFighter* Victim, float FallVelCmPerSec, float MassKg);

	/** A dive lands. Same fan-out, plus the crowd reacts at the landing spot. DiveHeightCm
	 * is the height the dive fell from (top rope ~150 cm); the native dive law floors the
	 * damage on the fall height (P6 — a balcony dive always hits harder than a top-rope
	 * splash of the same move). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveDive(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec, float DiveHeightCm);

	/** A taunt lands: Flow Taunt link (pays crowd heat via the scorer's delegate), Shot
	 * Caller Taunt report, two-meter taunt momentum, stamina cost. No damage. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ResolveTaunt(ABannonFighter* Fighter, const FBannonMoveRow& Move);

	/** A reversal lands: Flow Reversal link + two-meter cooldown/momentum. No Shot Caller
	 * report — the spot vocabulary has no reversal kind. Quality defaults to Good; callers
	 * that ran EvaluateReversal pass the real tier (Perfect pays a bigger Flow weight). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ResolveReversal(ABannonFighter* Fighter, EBannonReversalQuality Quality = EBannonReversalQuality::Good);

	/** A rope run (the high-risk spot's first step): Shot Caller RopeRun report at the ropes.
	 * No Flow link — Flow has no rope-run kind. Always reports; returns true. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	bool ResolveRopeRun(ABannonFighter* Fighter, float ImpactVelCmPerSec, int32 MoveId);

	/** A whip into a corner: traps the victim (UBannonCornerTrappedStateMachine) and reports
	 * BOTH steps of the corner-punishment spot — the Whip, then the Corner arrival. One Flow
	 * Grapple link (the whip is one input). False when the victim has no corner machine. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	bool ResolveWhipIntoCorner(ABannonFighter* Attacker, ABannonFighter* Victim, int32 CornerIndex, float ImpactVelCmPerSec, int32 MoveId);

	/** A turnbuckle smash on a trapped victim: SmashTrappedVictim, and the returned damage
	 * is APPLIED to the victim through ApplyImpact (it used to be computed and returned to
	 * nobody). Shot Caller Turnbuckle report + Flow Grapple link. Returns damage applied
	 * (0 when the victim is not trapped). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	float ResolveTurnbuckleSmash(ABannonFighter* Attacker, ABannonFighter* Victim, FVector BodyVelCmPerSec, float MassKg, int32 MoveId);

	/** A pin attempt: the kickout runs through PinKickoutWithCrowd (the crowd's
	 * Excitement/Investment add reserve — a wrestler who stays down in a dead room can
	 * kick out when the arena is standing). Kickouts at 2.5+ count as near-falls (the
	 * KoC2 Audience Ranking's factor 6). A pin has no Flow kind, so no Flow link.
	 * Returns true when the victim kicks out. Match-end on a failed kickout is the
	 * caller's / match-state logic's decision, not this function's. MassDelta <= 0
	 * falls back to the fighters' StrikeMass ratio. Every escaped pin adds 0.25 pin
	 * fatigue to the victim (P9) — the next pin in the match is harder to escape. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	bool ResolvePin(ABannonFighter* Attacker, ABannonFighter* Victim, float KickTime, float MassDelta, float& OutBurstVel, float& OutStruggleTime);

	// ── generic fan-out (for C++ systems that resolve a move outside the typed entries) ──
	/** Report a resolved move to the Shot Caller. Safe with no Shot Caller (no match, no spot). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec);

	/** Report a resolved input to a fighter's Flow scorer. Safe when the fighter has none. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ReportFlowInput(ABannonFighter* Fighter, EBannonFlowKind Kind, float ImpactMult);

	// ── helpers ─────────────────────────────────────────────────────────────────────────────
	/** Which spot zone a world position is in (corner / ropes / apron / top rope / outside /
	 * center), from the arena's own dimensions. Any when there is no arena. */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	EBannonSpotZone ZoneForPosition(FVector WorldPos) const;

	/** The Shot Caller move id for a move row: AKI rows use their AnimId (the game-exact
	 * animation id); 2K-library and Bannon-original rows have no int32 id yet, so -1 —
	 * spots match those by kind/zone until the move-data lanes land row ids (gap 12). */
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	int32 MoveIdForRow(const FBannonMoveRow& Move) const;

	/** Live crowd favor 0..1 (the KoC2 shared currency — the career/booker layer reads
	 * this, it does not invent a second crowd score). 0 when there is no crowd. */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	float GetCrowdFavor() const;

	/** Near-falls so far this match (kickouts at 2.5+). KoC2 Audience Ranking input. */
	UFUNCTION(BlueprintPure, Category="Bannon|Crowd")
	int32 GetNearFallCount() const { return NearFallCount; }

	/** Clear near-falls and the frame-energy accumulator. Call on match start. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	void ResetForMatch();

	UBannonShotCaller* GetShotCaller() const { return ShotCaller; }
	UBannonCrowd* GetCrowd() const { return Crowd; }
	ABannonArena* GetArena() const { return Arena; }
	UBannonMoveExecutionPhysics* GetMovePhysics() const { return MovePhysics; }
	UBannonCombatGraph* GetCombatGraph() const { return CombatGraph; }
	UBannonPreMatchSpotCaller* GetPreMatchSpotCaller() const { return PreMatchSpotCaller; }

protected:
	virtual void BeginPlay() override;
	virtual void TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction) override;

private:
	/** Damage after the attacker's crowd multiplier and the GAS spot-bonus window. */
	float ScaleDamageByCrowd(ABannonFighter* Attacker, float Damage) const;

	/** Flow kinetic weight for a damage number: the reference hit (damage 6) is 1.0. */
	static float ImpactMultForDamage(float Damage);

	/** Flow kinetic weight for a velocity: 380 cm/s (MAX_BODY_VEL) is 1.0. */
	static float ImpactMultForVelocity(float VelCmPerSec);

	/** Spend a move's stamina cost (never below 0). */
	static void SpendStamina(ABannonFighter* Fighter, float Cost);

	/** Feed the attacker's two-meter component when it has one (null-safe). */
	static void FeedTwoMeterForMove(ABannonFighter* Attacker, const FBannonMoveRow& Move);
	static void FeedTwoMeterTaunt(ABannonFighter* Attacker);
	static void FeedTwoMeterReversal(ABannonFighter* Attacker, EBannonReversalQuality Quality);

	/** The shared damage path: scale, apply, accumulate crowd energy. Returns final damage. */
	float ApplyScaledDamage(ABannonFighter* Attacker, ABannonFighter* Victim, float Damage);

	/** Find a move row by id in the cached table (loads the cache on first use).
	 * False when there is no table or the id is not in it. */
	bool FindMoveRow(FName MoveID, FBannonMoveRow& OutMove);

	/** Apply a botched / degraded lift's damage directly (no typed path — the move did
	 * not land as choreographed, so there is no Shot Caller report and no Flow link).
	 * The damage is UNSCALED (the crowd does not make physics hit harder) but it still
	 * feeds the frame-energy accumulator, and the crowd reacts to the botch at the
	 * victim's position. */
	void ApplyBotchDamage(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveExecution& Exec);

	int32 NearFallCount = 0;
	float FrameImpactEnergy = 0.0f;

	/** Cached move rows from MoveTable (loaded lazily, reloaded by RefreshMoveCache). */
	TArray<FBannonMoveRow> CachedMoves;
	bool bMovesCached = false;
};
