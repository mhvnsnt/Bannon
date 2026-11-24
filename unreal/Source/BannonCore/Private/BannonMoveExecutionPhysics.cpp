// Copyright BANNON.
#include "BannonMoveExecutionPhysics.h"
#include "BannonFighter.h"
#include "BannonBridge.h"
#include "Engine/World.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_weapon.h"
THIRD_PARTY_INCLUDES_END

namespace
{
	// The hoist sim's safety ceiling (seconds of simulated time). The web's BANNON_LIFTPHYS
	// carries the same 12 s ceiling; the sim's own stall outcome (1.5 s at overload) triggers
	// long before it, so this is a guard, never a verdict.
	constexpr float HoistSimCeilingSec = 12.0f;

	// Authored hoist duration (seconds) for every hoist in v1 — the native LiftInputs default.
	// Per-move lift profiles (a military press vs. a fireman's carry) are the research doc's
	// own "not modelled yet" item (docs/STRUGGLE_LIFT_RESEARCH.md); when they land, this
	// becomes a per-EngineKey value alongside HoistingEngineKeys.
	constexpr float DefaultLiftDurSec = 0.7f;
}

UBannonMoveExecutionPhysics::UBannonMoveExecutionPhysics()
{
	// The lift family: every EngineKey whose move hoists the victim's full weight. A Pos
	// grapple with a key NOT here is a drop, a throw, or a control move — the lift gate
	// records NotApplicable for it. Deliberately absent: DDT / REVERSE_DDT / BUTTERFLY_DDT /
	// STUNNER (drops — gravity, not a hoist), CORNER_THROW (throws/flips), TOP_ROPE (mixed
	// family — avalanche dives + top-rope brainbusters under one key; the key needs
	// splitting before it gets a profile — see docs/MOVE_EXECUTION_PHYSICS.md).
	HoistingEngineKeys = {
		FName(TEXT("ATOMIC_DROP")), FName(TEXT("BACKBREAKER")), FName(TEXT("BACK_SUPLEX")),
		FName(TEXT("BRAINBUSTER")), FName(TEXT("CHOKESLAM")), FName(TEXT("CROSS_POWERBOMB")),
		FName(TEXT("ELECTRIC_CHAIR")), FName(TEXT("FALLAWAY_SLAM")), FName(TEXT("FIREMANS_CARRY")),
		FName(TEXT("GORILLA_PRESS")), FName(TEXT("PILEDRIVER")), FName(TEXT("POWERBOMB")),
		FName(TEXT("PUMPHANDLE_SLAM")), FName(TEXT("REAR_SUPLEX")), FName(TEXT("SIDE_SLAM")),
		FName(TEXT("SPINEBUSTER")), FName(TEXT("T_BONE")), FName(TEXT("VERTICAL_SUPLEX"))
	};
}

bool UBannonMoveExecutionPhysics::MoveHoistsVictim(const FBannonMoveRow& Move) const
{
	return Move.EngineKind == EBannonEngineKind::Pos && HoistingEngineKeys.Contains(Move.EngineKey);
}

float UBannonMoveExecutionPhysics::DamageForPower(int32 Power)
{
	// Power -1 = not a damage move (submissions, pins, taunts, positions). Otherwise
	// Power/10: the reference hit (damage 6) is Power 60, a Strong move on the AKI
	// taxonomy. The seam's tuning choice, not a native law.
	return (Power < 0) ? 0.0f : static_cast<float>(Power) / 10.0f;
}

float UBannonMoveExecutionPhysics::MassKgForFighter(const ABannonFighter* Fighter)
{
	// StrikeMass is a ratio; StrikeMass x 100 kg is the W5 mass convention.
	return Fighter ? Fighter->StrikeMass * 100.0f : 100.0f;
}

EBannonFighterStability UBannonMoveExecutionPhysics::StabilityForState(float Poise, bool bCrumpled)
{
	if (bCrumpled || Poise <= 0.0f)
	{
		return EBannonFighterStability::Down;
	}
	// 35 is the crumple-recovery threshold in ABannonFighter::RegenStamina — below it, a
	// fighter is on wobbly legs even when he has not gone down.
	if (Poise <= 35.0f)
	{
		return EBannonFighterStability::Unsteady;
	}
	return EBannonFighterStability::Stable;
}

float UBannonMoveExecutionPhysics::ResistanceForVictim(const ABannonFighter* Victim)
{
	if (!Victim)
	{
		return 0.0f;
	}
	const float Poise01 = FMath::Clamp(Victim->Poise / 100.0f, 0.0f, 1.0f);
	const float Stam01 = FMath::Clamp(Victim->Stamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
	// Conscious = not crumpled: a knocked-out body is dead weight with no resistance
	// (the liftResistance law's own rule). Mash comes off the fighter's mash channel —
	// the same input the corner machine reads; the input lane feeds it during hoists
	// in the async v2, and it reads 0 until then.
	const bool bConscious = !Victim->bCrumpled;
	const float Mash01 = FMath::Clamp(Victim->CornerMashInput, 0.0f, 1.0f);
	return bannon::liftResistance(Poise01, Stam01, bConscious, Mash01);
}

float UBannonMoveExecutionPhysics::MatchTime() const
{
	if (UWorld* World = GetWorld())
	{
		return World->GetTimeSeconds();
	}
	return 0.0f;
}

FSeamFatigueState& UBannonMoveExecutionPhysics::FatigueFor(ABannonFighter* Fighter)
{
	FSeamFatigueState& State = FighterFatigue.FindOrAdd(TWeakObjectPtr<ABannonFighter>(Fighter));
	const float Now = MatchTime();
	if (State.LastSeenMatchTime < 0.0f)
	{
		// First touch: fresh muscles, no recovery to compute.
		State.LastSeenMatchTime = Now;
		return State;
	}
	const float Elapsed = FMath::Max(0.0f, Now - State.LastSeenMatchTime);
	if (Elapsed > 0.0f)
	{
		// Lazy recovery: step the three-compartment model forward with no load, at the
		// published recovery rate (R is ~10x slower than F, so exhaustion carries over
		// between moves — the second heavy lift in a row is visibly harder).
		const int32 Steps = FMath::CeilToInt(Elapsed / bannon::FIXED_DT);
		for (int32 i = 0; i < Steps; ++i)
		{
			bannon::fatigueStep(State.Fatigue, 0.0f, bannon::FIXED_DT);
		}
		State.LastSeenMatchTime = Now;
	}
	return State;
}

float UBannonMoveExecutionPhysics::GetFatigueMF(ABannonFighter* Fighter)
{
	if (!Fighter)
	{
		return 0.0f;
	}
	return FatigueFor(Fighter).Fatigue.MF;
}

void UBannonMoveExecutionPhysics::ResetForMatch()
{
	FighterFatigue.Empty();
}

bool UBannonMoveExecutionPhysics::EvaluateSubmissionLock(ABannonFighter* Attacker, float Resist01, FBannonMoveExecution& Exec)
{
	// The crank is the attacker's effort, and effort is bounded by the tank: a gassed
	// attacker cannot crank a hold. The lock-on verdict runs the submissionStep law's
	// own net (crank - resist*0.8 — "resisting is slightly cheaper"): net >= 0 locks
	// the hold on; net < 0 and the victim fights it off before it locks. Progress
	// past the lock (rotation, limb HP, the tap) is the per-tick law's job in
	// UpdateSubmission, not this verdict's.
	Exec.AttackerCrank = FMath::Clamp(Attacker->Stamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
	Exec.DefenderResist = Resist01;
	Exec.bHoldLocked = (Exec.AttackerCrank >= Exec.DefenderResist * 0.8f);
	return Exec.bHoldLocked;
}

int32 UBannonMoveExecutionPhysics::RunHoistSim(const FBannonMoveRow& Move, ABannonFighter* Attacker, ABannonFighter* Victim,
	float AttackerStrength01, float Resist01, FBannonMoveExecution& Exec)
{
	const float MassA = MassKgForFighter(Attacker);
	const float MassV = MassKgForFighter(Victim);
	const float StartStamina = Attacker->Stamina;

	// The old BANNON_LIFT_CHECK verdict, recorded for comparison only: the lift is
	// attempted and physics decides, so this never refuses a lift (the web rule).
	// Momentum 0 = a standing lift; running lifts get the momentum bonus when the
	// seam takes a momentum input (v2).
	Exec.bLiftCheckWouldRefuse = !bannon::canLift(MassA, MassV, 0.0f);

	bannon::LiftInputs In;
	In.massA = MassA;
	In.massV = MassV;
	In.strengthRatio = bannon::liftStrengthRatio(MassA, MassV, AttackerStrength01);
	In.stam01 = FMath::Clamp(StartStamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
	In.resist01 = Resist01;
	In.liftDur = DefaultLiftDurSec;

	bannon::LiftSim Sim;
	FSeamFatigueState& FatigueState = FatigueFor(Attacker);
	bannon::LiftFatigue& Fatigue = FatigueState.Fatigue;

	float HoistDrain = 0.0f;
	bool bResolved = false;
	for (float T = 0.0f; T < HoistSimCeilingSec; T += bannon::FIXED_DT)
	{
		if (!bannon::liftStep(Sim, Fatigue, In, bannon::FIXED_DT))
		{
			// The sim failed (crash / collapse / dropped / stall) — the model failing,
			// never a dice roll.
			bResolved = true;
			break;
		}
		// Exertion costs the tank: stamina drains at 16/s x active motor units, and the
		// target load rises as the tank empties — the web's live coupling, stepped here.
		HoistDrain += bannon::LIFT_STAMINA_DRAIN_PER_SEC * Fatigue.MA * bannon::FIXED_DT;
		const float RunningStamina = FMath::Max(0.0f, StartStamina - HoistDrain);
		In.stam01 = FMath::Clamp(RunningStamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
		if (Sim.reached)
		{
			// At the hold. The carry gate moves on — the sim stops here (the web's
			// whenHoisted), it does not keep balancing past the hold.
			bResolved = true;
			break;
		}
	}
	if (!bResolved)
	{
		// The ceiling bound (the sim's own stall triggers at 1.5 s of overload, so this
		// should never happen — it is a guard, and it reads as a stall when it does).
		Sim.outcome = bannon::LIFT_STALL;
	}

	Exec.LiftOutcome = Sim.outcome;
	Exec.HoistTimeSec = Sim.t;
	Exec.HoistPeakH = Sim.peakH;
	Exec.MaxTeeter = Sim.maxTeeter;
	Exec.HoistDrain = HoistDrain;
	Exec.AttackerFatigueMF = Fatigue.MF;
	// The physics-only cost so far is the hoist drain; ExecuteMove adds the row cost,
	// and the botch branch below adds the botch cost.
	Exec.StaminaCost = HoistDrain;

	switch (Sim.outcome)
	{
		case bannon::LIFT_CLEAN:
			Exec.LiftVerdict = EBannonMoveGateVerdict::Pass;
			Exec.StruggleVerdict = EBannonMoveGateVerdict::Pass;
			Exec.Outcome = EBannonMoveOutcome::Completed;
			Exec.HoistRate = 1.0f;
			Exec.VictimDamage = Exec.BaseDamage;
			break;
		case bannon::LIFT_STRUGGLE:
			Exec.LiftVerdict = EBannonMoveGateVerdict::Degraded;
			Exec.StruggleVerdict = EBannonMoveGateVerdict::Degraded;
			Exec.Outcome = EBannonMoveOutcome::CompletedStruggle;
			// A grinding hoist plays slower than authored: the choreography's playback
			// rate is the authored duration over the simulated one (never above 1.0 —
			// a clean lift looks exactly as before).
			Exec.HoistRate = (Sim.t > 0.0f) ? FMath::Clamp(DefaultLiftDurSec / Sim.t, 0.0f, 1.0f) : 1.0f;
			Exec.VictimDamage = Exec.BaseDamage;
			Exec.DegradeReason = TEXT("Struggle lift — heavy load, slow hoist, the balance leaned.");
			break;
		case bannon::LIFT_DROPPED:
		case bannon::LIFT_COLLAPSE:
		case bannon::LIFT_CRASH:
		{
			// The degrade / fail path. The move did NOT land as choreographed — the
			// victim takes FALL damage from botchRelease (the law for exactly this),
			// not the move's damage, and the attacker takes the lifter's share on a
			// collapse / crash. Dropped = Degraded (the attacker stays up, the victim
			// fell from height); Collapse / Crash = Botched (both men go down).
			const bannon::BotchKind Kind = (Sim.outcome == bannon::LIFT_DROPPED) ? bannon::BOTCH_DROPPED
				: (Sim.outcome == bannon::LIFT_COLLAPSE) ? bannon::BOTCH_COLLAPSE : bannon::BOTCH_CRASH;
			// Facing: +1 when the victim is in front of the attacker (the sign is
			// coordinate-independent, so the UE dot product is the right read).
			const FVector ToVictim = Victim->GetActorLocation() - Attacker->GetActorLocation();
			const float Facing = (FVector::DotProduct(Attacker->GetActorForwardVector(), ToVictim) >= 0.0f) ? 1.0f : -1.0f;
			const bannon::BotchResult Botch = bannon::botchRelease(Kind, Facing, Sim.th, Sim.thd, Sim.ph, Sim.phd, Sim.h, Sim.hc);
			// botchRelease returns HP-scale damage; ApplyImpact takes impact-scale
			// (it multiplies by DMG_SCALE itself) — convert, do not double-scale.
			Exec.VictimDamage = Botch.victimDmg / bannon::DMG_SCALE;
			Exec.AttackerSelfDamage = Botch.lifterDmg / bannon::DMG_SCALE;
			Exec.StaminaCost += Botch.staminaCost;
			Exec.BotchVictimVelocity = BannonBridge::ToUE(Botch.victimVel);
			Exec.HoistRate = 0.0f;   // no hoist to play — the choreography branches to the botch
			if (Sim.outcome == bannon::LIFT_DROPPED)
			{
				Exec.LiftVerdict = EBannonMoveGateVerdict::Degraded;
				Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
				Exec.Outcome = EBannonMoveOutcome::Degraded;
				Exec.DegradeReason = FString::Printf(TEXT("Dropped — the load slid out at %d%% height."), FMath::RoundToInt(Sim.peakH * 100.0f));
			}
			else if (Sim.outcome == bannon::LIFT_COLLAPSE)
			{
				Exec.LiftVerdict = EBannonMoveGateVerdict::Failed;
				Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
				Exec.Outcome = EBannonMoveOutcome::Botched;
				Exec.DegradeReason = TEXT("Collapse — the legs gave out under the load.");
			}
			else
			{
				Exec.LiftVerdict = EBannonMoveGateVerdict::Failed;
				Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
				Exec.Outcome = EBannonMoveOutcome::Botched;
				Exec.DegradeReason = TEXT("Crash — the balance left the feet.");
			}
			break;
		}
		case bannon::LIFT_STALL:
		default:
			// Never got him off the mat. No damage — the cost is the grind itself
			// (the hoist drain, already in StaminaCost).
			Exec.LiftVerdict = EBannonMoveGateVerdict::Failed;
			Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
			Exec.Outcome = EBannonMoveOutcome::Botched;
			Exec.HoistRate = 0.0f;
			Exec.VictimDamage = 0.0f;
			Exec.DegradeReason = TEXT("Stall — couldn't get him off the mat.");
			break;
	}
	return Sim.outcome;
}

FBannonMoveExecution UBannonMoveExecutionPhysics::ExecuteMove(const FBannonMoveRow& Move, ABannonFighter* Attacker, ABannonFighter* Victim, float AttackerStrength01)
{
	FBannonMoveExecution Exec;
	Exec.MoveID = Move.MoveID;

	// Prune fatigue entries for destroyed fighters (stale weak pointers).
	TArray<TWeakObjectPtr<ABannonFighter>> Stale;
	for (const auto& Pair : FighterFatigue)
	{
		if (!Pair.Key.IsValid())
		{
			Stale.Add(Pair.Key);
		}
	}
	for (const TWeakObjectPtr<ABannonFighter>& Key : Stale)
	{
		FighterFatigue.Remove(Key);
	}

	// ── validation: an invalid request spends nothing and runs no gates ─────────────
	if (!Attacker)
	{
		Exec.DegradeReason = TEXT("No attacker.");
		return Exec;
	}
	const bool bNeedsVictim = (Move.EngineKind != EBannonEngineKind::Taunt);
	if (bNeedsVictim && !Victim)
	{
		Exec.DegradeReason = TEXT("This move needs a victim.");
		return Exec;
	}

	Exec.BaseDamage = DamageForPower(Move.Power);
	Exec.Resist01 = ResistanceForVictim(Victim);
	const float Strength01 = FMath::Clamp(AttackerStrength01, 0.0f, 1.0f);
	const bool bHoist = (Victim != nullptr) && MoveHoistsVictim(Move);

	// ── GATE 1 — LIFT ───────────────────────────────────────────────────────────────
	if (bHoist)
	{
		// Runs the full native lift sim; fills the lift/struggle verdicts, the outcome,
		// the damage, the hoist drain, and the botch fields.
		RunHoistSim(Move, Attacker, Victim, Strength01, Exec.Resist01, Exec);
	}
	else
	{
		Exec.LiftVerdict = EBannonMoveGateVerdict::NotApplicable;
		Exec.LiftOutcome = -1;
		Exec.VictimDamage = Exec.BaseDamage;
	}

	// ── GATE 2 — STRUGGLE ───────────────────────────────────────────────────────────
	// Hoist moves: the sim already integrated the resistance (the struggle verdict
	// mirrors the lift outcome — see RunHoistSim). Every other kind decides here.
	if (!bHoist)
	{
		switch (Move.EngineKind)
		{
			case EBannonEngineKind::Sub:
				// The lock-on verdict: crank vs resistance through the submissionStep
				// law's own net. A refused lock fails the move (the attempt still costs
				// stamina — see the exertion gate).
				if (EvaluateSubmissionLock(Attacker, Exec.Resist01, Exec))
				{
					Exec.StruggleVerdict = EBannonMoveGateVerdict::Pass;
					Exec.Outcome = EBannonMoveOutcome::Completed;
					Exec.VictimDamage = 0.0f;   // the hold does its damage over time
				}
				else
				{
					Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
					Exec.Outcome = EBannonMoveOutcome::Failed;
					Exec.VictimDamage = 0.0f;
					Exec.DegradeReason = TEXT("Couldn't lock the hold — the victim fought it off.");
				}
				break;
			case EBannonEngineKind::Pin:
				// Pins resolve through the kickout law at count time — the resolver
				// fills the struggle verdict + outcome in after ResolvePin returns.
				// The seam records NotApplicable, not a guess.
				Exec.StruggleVerdict = EBannonMoveGateVerdict::NotApplicable;
				Exec.Outcome = EBannonMoveOutcome::Completed;
				Exec.VictimDamage = 0.0f;   // a pin is a hold-down, not a hit
				break;
			case EBannonEngineKind::Taunt:
				// No victim, nothing to resist.
				Exec.StruggleVerdict = EBannonMoveGateVerdict::NotApplicable;
				Exec.Outcome = EBannonMoveOutcome::Completed;
				Exec.VictimDamage = 0.0f;
				break;
			default:
				// Strikes, dives, positions: the victim's resistance is recorded
				// (Resist01) but it does not gate the move — a punch lands whether or
				// not the victim resists, and the victim's defence is the reversal /
				// dodge system, which runs before the seam. The poise system carries
				// the difference in how the victim takes it.
				Exec.StruggleVerdict = EBannonMoveGateVerdict::Pass;
				Exec.Outcome = EBannonMoveOutcome::Completed;
				break;
		}
	}

	// ── GATE 3 — EXERTION ───────────────────────────────────────────────────────────
	// Total cost = the row's cost + the hoist drain + the botch cost (the last two
	// already in StaminaCost when a hoist ran). The seam COMPUTES; the resolver
	// SPENDS through the existing SpendStamina path. The verdict is arithmetic, not a
	// tuned threshold: Degraded when the cost empties the tank (the move still
	// executes — the sim already punished low stamina through the target load).
	Exec.StaminaCost += Move.StaminaCost;
	// A refused hold still cost the attempt (the row cost — the hoist drain is 0
	// there, no hoist ran for a sub). An invalid request never reaches this gate
	// (it returns early with StaminaCost 0 — nothing was attempted).
	Exec.ExertionVerdict = (Exec.StaminaCost <= Attacker->Stamina)
		? EBannonMoveGateVerdict::Pass : EBannonMoveGateVerdict::Degraded;
	// The attacker's carried fatigue after the move (0 when no hoist ran — the
	// fatigue state only moves inside the sim).
	if (!bHoist)
	{
		Exec.AttackerFatigueMF = GetFatigueMF(Attacker);
	}

	// ── GATE 4 — BALANCE ────────────────────────────────────────────────────────────
	// Attacker: the lift sim's teeter (hoists) / the botch knockdown (failed lifts).
	// The teeter bands are the lift doc's own: 0.35 is the struggle threshold, 1 is
	// a crash (the sim already failed at 1, so a live teeter above 0.35 is Unsteady).
	if (bHoist)
	{
		if (Exec.Outcome == EBannonMoveOutcome::Botched &&
			(Exec.LiftOutcome == bannon::LIFT_COLLAPSE || Exec.LiftOutcome == bannon::LIFT_CRASH))
		{
			Exec.AttackerStability = EBannonFighterStability::Down;
		}
		else if (Exec.MaxTeeter > 0.35f)
		{
			Exec.AttackerStability = EBannonFighterStability::Unsteady;
		}
		else
		{
			Exec.AttackerStability = EBannonFighterStability::Stable;
		}
	}
	else
	{
		// No hoist, no balance event for the attacker in v1: strikes and taunts keep
		// him on his feet, and a dive lands ON the victim (the fall's energy went
		// into the victim — that is the damage). Dive landing knees are NOT gated on
		// kneeBuckles here: the raw fall velocity from the top rope would buckle
		// every dive, because the victim absorbs the fall — the law needs a "load
		// after absorption" input before it can gate landings (see the design doc).
		Exec.AttackerStability = EBannonFighterStability::Stable;
	}
	// Victim: the predicted crumple, through the UE poise rule (ApplyImpact takes
	// poise down by 2x impact — the UE rule, NOT the native 1x). The resolver
	// corrects this from the victim's real state after damage is applied.
	if (Victim)
	{
		const float PoiseAfter = Victim->Poise - Exec.VictimDamage * 2.0f;
		Exec.VictimStability = StabilityForState(PoiseAfter, Victim->bCrumpled);
		Exec.bVictimCrumples = (PoiseAfter <= 0.0f) && !Victim->bCrumpled;
		// A dropped / collapsed / crashed lift puts the victim down whatever the damage
		// says. A STALL does not — the victim never left his feet.
		if (Exec.LiftOutcome == bannon::LIFT_DROPPED || Exec.LiftOutcome == bannon::LIFT_COLLAPSE
			|| Exec.LiftOutcome == bannon::LIFT_CRASH)
		{
			Exec.VictimStability = EBannonFighterStability::Down;
		}
	}
	// The verdict is about the ATTACKER's balance: the victim going down is the move
	// working, not a failure. The move backfired only when the attacker goes down.
	if (Exec.AttackerStability == EBannonFighterStability::Down)
	{
		Exec.BalanceVerdict = EBannonMoveGateVerdict::Failed;
	}
	else if (Exec.AttackerStability == EBannonFighterStability::Unsteady)
	{
		Exec.BalanceVerdict = EBannonMoveGateVerdict::Degraded;
	}
	else
	{
		Exec.BalanceVerdict = EBannonMoveGateVerdict::Pass;
	}

	return Exec;
}
