// Copyright BANNON.
#include "BannonCombatResolver.h"
#include "BannonFighter.h"
#include "BannonShotCaller.h"
#include "BannonFlowScorer.h"
#include "BannonCrowd.h"
#include "BannonCrowdCoupling.h"
#include "BannonCornerTrappedStateMachine.h"
#include "BannonArena.h"
#include "BannonDynamicObjectShattering.h"
#include "BannonCrowdWeaponHandoff.h"
#include "BannonDynamicRope.h"
#include "BannonDestructibleAnnounceTables.h"
#include "BannonLaws.h"
#include "BannonBridge.h"
#include "BannonCombatTiming.h"
#include "BannonMoveExecutionPhysics.h"
#include "BannonMovesetDataLibrary.h"
#include "BannonShotCallerAbility.h"
#include "BannonPreMatchSpotCaller.h"
#include "BannonGhoulMeter.h"
#include "AbilitySystemComponent.h"
#include "GameplayTagContainer.h"
#include "Engine/DataTable.h"
#include "Engine/World.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_core.h"
#include "bannon_crowd.h"
#include "bannon_turnbuckle.h"
#include "bannon_strike.h"
THIRD_PARTY_INCLUDES_END

UBannonCombatResolver::UBannonCombatResolver()
{
	PrimaryComponentTick.bCanEverTick = true;   // the per-frame crowd feed (FeedAction)
}

void UBannonCombatResolver::BeginPlay()
{
	Super::BeginPlay();
	// The match manager sets these directly in its constructor; the auto-find below
	// is the fallback for a resolver placed by Blueprint (same pattern as the crowd
	// coupling's crowd scan and the turnbuckle's arena scan).
	if (!ShotCaller && GetOwner())
	{
		ShotCaller = GetOwner()->FindComponentByClass<UBannonShotCaller>();
	}
	if (!AbilitySystem && GetOwner())
	{
		AbilitySystem = GetOwner()->FindComponentByClass<UAbilitySystemComponent>();
	}
	if (!MovePhysics && GetOwner())
	{
		MovePhysics = GetOwner()->FindComponentByClass<UBannonMoveExecutionPhysics>();
	}
	if (!CombatGraph && GetOwner())
	{
		CombatGraph = GetOwner()->FindComponentByClass<UBannonCombatGraph>();
	}
	if (!PreMatchSpotCaller && GetOwner())
	{
		PreMatchSpotCaller = GetOwner()->FindComponentByClass<UBannonPreMatchSpotCaller>();
	}
	if (!Crowd)
	{
		for (TActorIterator<AActor> It(GetWorld()); It; ++It)
		{
			Crowd = It->FindComponentByClass<UBannonCrowd>();
			if (Crowd)
			{
				break;
			}
		}
	}
	if (!Arena)
	{
		for (TActorIterator<ABannonArena> It(GetWorld()); It; ++It)
		{
			Arena = *It;
			break;
		}
	}
	if (!CrowdWeaponHandoff)
	{
		// The handoff is a plain UObject (no world of its own) — the resolver
		// owns it and passes itself as the world context on the throw.
		CrowdWeaponHandoff = NewObject<UBannonCrowdWeaponHandoff>(this);
	}
}

void UBannonCombatResolver::TickComponent(float DeltaTime, ELevelTick TickType, FActorComponentTickFunction* ThisTickFunction)
{
	Super::TickComponent(DeltaTime, TickType, ThisTickFunction);
	// The crowd's investment feed: sustained action builds the crowd even with no
	// single highlight, and a long nothing bleeds it. Call it EVERY tick — a zero-
	// energy frame is what advances the quiet timer. Nothing in C++ called
	// FeedAction before this; without it the crowd sat at its defaults forever.
	if (Crowd)
	{
		Crowd->FeedAction(DeltaTime, FrameImpactEnergy);
	}
	FrameImpactEnergy = 0.0f;
}

bool UBannonCombatResolver::ResolveViaGraph(const FBannonCombatGraphQuery& Query, FName& OutMoveId)
{
	OutMoveId = NAME_None;
	if (!CombatGraph)
	{
		return false;   // no graph — the caller falls back to the typed entries
	}
	return CombatGraph->Resolve(Query, OutMoveId);
}

float UBannonCombatResolver::ScaleDamageByCrowd(ABannonFighter* Attacker, float Damage) const
{
	float Mult = 1.0f;
	// The consumer the coupling header named: strike resolution reads the attacker's
	// coupling component and scales the strike's raw force. (0.95x dead room .. 1.10x hot.)
	if (Attacker)
	{
		if (const UBannonCrowdCoupling* Coupling = Attacker->FindComponentByClass<UBannonCrowdCoupling>())
		{
			Mult *= Coupling->GetOutgoingDamageMult();
		}
	}
	// The GAS spot-bonus window: while the Shot Caller ability's tag is up (10 s after
	// a completed spot), hits land harder. The 1.10 ceiling is the hot-room crowd
	// multiplier from the same law — one number, two directions (pinned by
	// test_w5_wiring; the crowd law is the single home of it).
	if (AbilitySystem && AbilitySystem->HasMatchingGameplayTag(UBannonShotCallerAbility::GetSpotBonusTag()))
	{
		Mult *= 1.10f;
	}
	return Damage * Mult;
}

float UBannonCombatResolver::ImpactMultForDamage(float Damage)
{
	return FMath::Clamp(Damage / 6.0f, 0.5f, 3.0f);   // damage 6 = the reference hit = 1.0
}

float UBannonCombatResolver::ImpactMultForVelocity(float VelCmPerSec)
{
	const float MaxVelCmPerSec = bannon::MAX_BODY_VEL * BannonBridge::UE_M;   // 3.8 m/s -> 380 cm/s
	return FMath::Clamp(VelCmPerSec / MaxVelCmPerSec, 0.5f, 2.0f);
}

void UBannonCombatResolver::SpendStamina(ABannonFighter* Fighter, float Cost)
{
	if (Fighter)
	{
		Fighter->Stamina = FMath::Max(0.0f, Fighter->Stamina - Cost);
	}
}

void UBannonCombatResolver::FeedTwoMeterForMove(ABannonFighter* Attacker, const FBannonMoveRow& Move)
{
	if (!Attacker)
	{
		return;
	}
	if (UBannonTwoMeterComponent* Meters = Attacker->FindComponentByClass<UBannonTwoMeterComponent>())
	{
		Meters->AddMomentumForMove(Move);
	}
}

void UBannonCombatResolver::FeedTwoMeterTaunt(ABannonFighter* Attacker)
{
	if (!Attacker)
	{
		return;
	}
	if (UBannonTwoMeterComponent* Meters = Attacker->FindComponentByClass<UBannonTwoMeterComponent>())
	{
		Meters->AddTauntMomentum();
	}
}

void UBannonCombatResolver::FeedTwoMeterReversal(ABannonFighter* Attacker, EBannonReversalQuality Quality)
{
	if (!Attacker)
	{
		return;
	}
	if (UBannonTwoMeterComponent* Meters = Attacker->FindComponentByClass<UBannonTwoMeterComponent>())
	{
		Meters->NoteReversalSuccess(Quality);
	}
}

float UBannonCombatResolver::ApplyScaledDamage(ABannonFighter* Attacker, ABannonFighter* Victim, float Damage)
{
	const float FinalDamage = ScaleDamageByCrowd(Attacker, Damage);
	// ApplyImpact is the damage choke point: it also drives the kinetic ragdoll blend
	// (ImpactBlendFromKinetic), so the resolver never touches the ragdoll directly.
	Victim->ApplyImpact(FinalDamage);
	FrameImpactEnergy += FinalDamage;
	return FinalDamage;
}

void UBannonCombatResolver::RefreshMoveCache()
{
	CachedMoves.Empty();
	bMovesCached = false;
	if (MoveTable)
	{
		CachedMoves = UBannonMovesetDataLibrary::LoadMoveTable(MoveTable);
		bMovesCached = true;
	}
}

bool UBannonCombatResolver::FindMoveRow(FName MoveID, FBannonMoveRow& OutMove)
{
	if (!bMovesCached)
	{
		RefreshMoveCache();
	}
	return UBannonMovesetDataLibrary::FindMove(CachedMoves, MoveID, OutMove);
}

void UBannonCombatResolver::ApplyBotchDamage(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveExecution& Exec)
{
	if (!Victim)
	{
		return;
	}
	// Unscaled: the crowd does not make physics hit harder. But the frame-energy feed
	// still hears it — a botch is a moment — and the crowd reacts at the spot.
	if (Exec.VictimDamage > 0.0f)
	{
		Victim->ApplyImpact(Exec.VictimDamage);
		FrameImpactEnergy += Exec.VictimDamage;
	}
	if (Attacker && Exec.AttackerSelfDamage > 0.0f)
	{
		Attacker->ApplyImpact(Exec.AttackerSelfDamage);
		FrameImpactEnergy += Exec.AttackerSelfDamage;
	}
	if (Crowd)
	{
		// The pop rides the botch's release velocity — a crash throws the body harder
		// than a dropped load, and the crowd feels the difference.
		Crowd->ReactAt(EBannonCrowdEvent::BotchOrStall, Exec.BotchVictimVelocity.Size() / BannonBridge::UE_M, Victim->GetActorLocation());
	}
}

FBannonMoveExecution UBannonCombatResolver::ExecuteWiredMove(const FBannonMoveRequest& Request)
{
	FBannonMoveExecution Exec;
	Exec.MoveID = Request.MoveID;
	if (!Request.Attacker)
	{
		Exec.DegradeReason = TEXT("No attacker.");
		return Exec;
	}
	if (!MovePhysics)
	{
		Exec.DegradeReason = TEXT("No move-execution physics component on the match manager.");
		return Exec;
	}
	FBannonMoveRow Row;
	if (!FindMoveRow(Request.MoveID, Row))
	{
		Exec.DegradeReason = MoveTable
			? FString::Printf(TEXT("Unknown MoveID '%s'."), *Request.MoveID.ToString())
			: TEXT("No move table set on the resolver.");
		return Exec;
	}

	ABannonFighter* Attacker = Request.Attacker;
	ABannonFighter* Victim = Request.Victim;
	const float StaminaBefore = Attacker->Stamina;
	const bool bVictimCrumpledBefore = Victim ? Victim->bCrumpled : false;

	// The seam decides: lift / struggle / exertion / balance, then this entry routes.
	Exec = MovePhysics->ExecuteMove(Row, Attacker, Victim, Request.AttackerStrength01);

	// A failed move routes nowhere — but a refused hold still cost the attempt (the
	// seam's StaminaCost is the row cost there). An invalid request cost nothing (the
	// seam returns StaminaCost 0 for those), so spending the seam's cost is right in
	// both cases.
	if (Exec.Outcome == EBannonMoveOutcome::Failed)
	{
		SpendStamina(Attacker, Exec.StaminaCost);
		Exec.StaminaSpent = StaminaBefore - Attacker->Stamina;
		return Exec;
	}

	bool bTypedEntryRan = false;
	if (Exec.Outcome == EBannonMoveOutcome::Botched || Exec.Outcome == EBannonMoveOutcome::Degraded)
	{
		// A botched / degraded lift never reaches a typed path: the move did not land
		// as choreographed, so there is no Shot Caller report and no Flow link — the
		// called step did not happen. The botch damage goes straight through ApplyImpact.
		ApplyBotchDamage(Attacker, Victim, Exec);
	}
	else
	{
		switch (Row.EngineKind)
		{
			case EBannonEngineKind::Strike:
				Exec.DamageApplied = ResolveStrike(Attacker, Victim, Row, Exec.VictimDamage, Request.ImpactVelCmPerSec);
				bTypedEntryRan = true;
				break;
			case EBannonEngineKind::Pos:
				Exec.DamageApplied = ResolveGrapple(Attacker, Victim, Row, Exec.VictimDamage, Request.ImpactVelCmPerSec);
				bTypedEntryRan = true;
				break;
			case EBannonEngineKind::Position:
				// Position rows are setups (lockup / whip / drag): the gates ran and
				// the cost is spent below, but no damage path runs and no spot step
				// is reported — the positioning caller reports the whip/corner steps
				// itself (ResolveWhipIntoCorner, with the corner).
				break;
			case EBannonEngineKind::Dive:
				Exec.DamageApplied = ResolveDive(Attacker, Victim, Row, Exec.VictimDamage, Request.ImpactVelCmPerSec, Request.DiveHeightCm);
				bTypedEntryRan = true;
				break;
			case EBannonEngineKind::Sub:
				// The hold locked on (a refused lock returns Failed above). Start the
				// per-tick hold; its damage accrues in UpdateSubmission, not here. No
				// Flow link — Flow has no submission kind (same as pins).
				if (Exec.bHoldLocked && Victim)
				{
					Attacker->InitSubmission(Victim);
					ReportMove(EBannonSpotStepKind::Submission, MoveIdForRow(Row), ZoneForPosition(Victim->GetActorLocation()), Request.ImpactVelCmPerSec);
					FeedTwoMeterForMove(Attacker, Row);
				}
				break;
			case EBannonEngineKind::Pin:
			{
				// The pin's struggle verdict comes from the kickout law, at count time
				// — the seam recorded NotApplicable, this fills in the real verdict.
				float BurstVel = 0.0f, StruggleTime = 0.0f;
				const bool bKickedOut = ResolvePin(Attacker, Victim, Request.KickTime, 0.0f, BurstVel, StruggleTime);
				Exec.bPinHeld = !bKickedOut;
				if (bKickedOut)
				{
					Exec.StruggleVerdict = EBannonMoveGateVerdict::Failed;
					Exec.Outcome = EBannonMoveOutcome::Failed;
					Exec.DegradeReason = FString::Printf(TEXT("Kicked out at %.1f."), Request.KickTime);
				}
				else
				{
					Exec.StruggleVerdict = EBannonMoveGateVerdict::Pass;
				}
				break;
			}
			case EBannonEngineKind::Taunt:
				ResolveTaunt(Attacker, Row);
				bTypedEntryRan = true;
				break;
			default:
				break;
		}
	}

	// Stamina: the typed entry spent the row cost when it ran; spend everything it
	// did not (the hoist drain + the botch cost, or the full cost when no typed entry
	// ran). The row cost is never charged twice.
	const float AlreadySpent = bTypedEntryRan ? Row.StaminaCost : 0.0f;
	SpendStamina(Attacker, FMath::Max(0.0f, Exec.StaminaCost - AlreadySpent));
	Exec.StaminaSpent = StaminaBefore - Attacker->Stamina;

	// Correct the stabilities from the fighters' real state after damage — the seam
	// predicted them, the damage made them real. The correction only ever makes a
	// stability WORSE: a teeter the sim saw is real even when the poise is fine.
	const auto Worse = [](EBannonFighterStability A, EBannonFighterStability B)
	{
		return (static_cast<int32>(A) > static_cast<int32>(B)) ? A : B;
	};
	Exec.AttackerStability = Worse(Exec.AttackerStability,
		UBannonMoveExecutionPhysics::StabilityForState(Attacker->Poise, Attacker->bCrumpled));
	if (Victim)
	{
		Exec.VictimStability = Worse(Exec.VictimStability,
			UBannonMoveExecutionPhysics::StabilityForState(Victim->Poise, Victim->bCrumpled));
		Exec.bVictimCrumples = Victim->bCrumpled && !bVictimCrumpledBefore;
	}
	return Exec;
}

float UBannonCombatResolver::ResolveStrike(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, Damage);
	ReportMove(EBannonSpotStepKind::Strike, MoveIdForRow(Move), ZoneForPosition(Victim->GetActorLocation()), ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Strike, ImpactMultForDamage(Damage));
	SpendStamina(Attacker, Move.StaminaCost);
	FeedTwoMeterForMove(Attacker, Move);
	return FinalDamage;
}

float UBannonCombatResolver::ResolveGrapple(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, Damage);
	ReportMove(EBannonSpotStepKind::Grapple, MoveIdForRow(Move), ZoneForPosition(Victim->GetActorLocation()), ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Grapple, ImpactMultForDamage(Damage));
	SpendStamina(Attacker, Move.StaminaCost);
	FeedTwoMeterForMove(Attacker, Move);
	return FinalDamage;
}

float UBannonCombatResolver::ResolveWeaponHit(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, Damage);
	ReportMove(EBannonSpotStepKind::Weapon, MoveIdForRow(Move), ZoneForPosition(Victim->GetActorLocation()), ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Weapon, ImpactMultForDamage(Damage));
	SpendStamina(Attacker, Move.StaminaCost);
	FeedTwoMeterForMove(Attacker, Move);
	if (Crowd)
	{
		Crowd->React(EBannonCrowdEvent::WeaponImpact, ImpactVelCmPerSec / BannonBridge::UE_M);
	}
	// S5: a weapon hit feeds the attacker's Ghoul meter AND the pre-match shared pool.
	if (UBannonGhoulMeter* GhoulMeter = Attacker->FindComponentByClass<UBannonGhoulMeter>())
	{
		GhoulMeter->ReportWeaponHit();
	}
	if (PreMatchSpotCaller)
	{
		PreMatchSpotCaller->ReportWeaponHit();
	}
	return FinalDamage;
}

float UBannonCombatResolver::ResolveLightTubeHit(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float ImpactVelCmPerSec, float MassKg)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	// The tube shatters (or doesn't) on the arena's shattering component.
	float CutDamage = 0.0f;
	bool bShattered = false;
	if (Arena && Arena->GetShattering())
	{
		const FBannonShatterResult Shatter = Arena->GetShattering()->ShatterLightTube(ImpactVelCmPerSec, MassKg, Victim->GetActorLocation());
		bShattered = Shatter.bShattered;
		CutDamage = Shatter.CutDamage;
	}
	// A shattered tube cuts; an unshattered one is still a glass rod to the
	// skull — blunt damage from the swing, no cut.
	const float VelMs = ImpactVelCmPerSec / BannonBridge::UE_M;
	const float BluntDamage = bShattered ? 0.0f : MassKg * VelMs * bannon::DMG_SCALE * 0.2f;
	const float Damage = CutDamage + BluntDamage;
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, Damage);
	ReportMove(EBannonSpotStepKind::Weapon, MoveIdForRow(Move), ZoneForPosition(Victim->GetActorLocation()), ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Weapon, ImpactMultForDamage(Damage));
	SpendStamina(Attacker, Move.StaminaCost);
	FeedTwoMeterForMove(Attacker, Move);
	if (Crowd)
	{
		Crowd->React(EBannonCrowdEvent::WeaponImpact, VelMs);
	}
	return FinalDamage;
}

AActor* UBannonCombatResolver::ResolveCrowdWeaponHandoff(ABannonFighter* Fighter)
{
	if (!Fighter || !CrowdWeaponHandoff)
	{
		return nullptr;
	}
	// Heat: the match-level crowd favor, mapped to the -100..100 heat the
	// handoff reads. Per-fighter heat doesn't exist yet — the favor is the
	// shared currency, so a hot room offers to whoever is at the barricade.
	const float Heat = (GetCrowdFavor() - 0.5f) * 200.0f;
	// Distance to the barricade: the barricade sits ~150 cm past the ropes
	// (a level-design number — tune when the barricade mesh lands). Over is
	// how far past the ring boundary the fighter is (negative inside).
	float DistToBarricade = 150.0f;
	FVector SpawnLocation = Fighter->GetActorLocation() + FVector(150.0f, 0.0f, 120.0f);
	if (Arena)
	{
		const FVector Local = Fighter->GetActorLocation() - Arena->GetActorLocation();
		const float Half = Arena->RingHalfExtent;
		const float Over = FMath::Max(FMath::Abs(Local.X) - Half, FMath::Abs(Local.Y) - Half);
		DistToBarricade = FMath::Max(0.0f, 150.0f - Over);
		// The barricade point nearest the fighter: push out to the barricade
		// line (half extent + 150) along the dominant axis, at fan chest height.
		const float BarricadeHalf = Half + 150.0f;
		FVector SpawnLocal = Local;
		if (FMath::Abs(Local.X) >= FMath::Abs(Local.Y))
		{
			SpawnLocal.X = (Local.X >= 0.0f ? BarricadeHalf : -BarricadeHalf);
		}
		else
		{
			SpawnLocal.Y = (Local.Y >= 0.0f ? BarricadeHalf : -BarricadeHalf);
		}
		SpawnLocal.Z = Arena->DeckHeight + 120.0f;
		SpawnLocation = Arena->GetActorLocation() + SpawnLocal;
	}
	bool bWillOffer = false;
	FString WeaponClass;
	CrowdWeaponHandoff->EvaluateFanHandoff(Heat, DistToBarricade, bWillOffer, WeaponClass);
	if (!bWillOffer)
	{
		return nullptr;
	}
	return CrowdWeaponHandoff->ThrowWeapon(this, WeaponClass, SpawnLocation, Fighter->GetActorLocation());
}

float UBannonCombatResolver::ResolveRopeContact(ABannonFighter* Fighter, int32 SideIndex, float ApproachVelCmPerSec, float MassKg)
{
	if (!Fighter || !Arena)
	{
		return 0.0f;
	}
	UBannonDynamicRope* Rope = Arena->GetRopeForSide(SideIndex);
	if (!Rope)
	{
		return 0.0f;
	}
	const FBannonRopeContactResult Contact = Rope->RopeContact(ApproachVelCmPerSec, MassKg);
	// A slow or gassed body doesn't rebound — it tangles in the ropes. (No
	// tangle when the side has no ropes: there is nothing to tangle in.)
	if (!Contact.bFellOut && Rope->EvaluateTangle(Fighter))
	{
		if (UBannonCornerTrappedStateMachine* Trap = Fighter->FindComponentByClass<UBannonCornerTrappedStateMachine>())
		{
			// Wrap depth from how slow the entry was: a walk-in wraps deep,
			// a near-rebound barely catches.
			const float WrapDepth = FMath::Clamp(1.0f - (ApproachVelCmPerSec / 380.0f), 0.2f, 1.0f);
			Trap->TangleInRopes(WrapDepth);
		}
	}
	if (Contact.Damage <= 0.0f)
	{
		return 0.0f;
	}
	// Environmental damage — no attacker, so no crowd multiplier.
	return ApplyScaledDamage(nullptr, Fighter, Contact.Damage);
}

float UBannonCombatResolver::ResolveTableSpot(ABannonFighter* Victim, float FallVelCmPerSec, float MassKg)
{
	if (!Victim || !Arena || !Arena->GetAnnounceTables())
	{
		return 0.0f;
	}
	const FBannonTableImpactResult Hit = Arena->GetAnnounceTables()->ResolveTableImpact(MassKg, FallVelCmPerSec, Victim->GetActorLocation());
	// The poise shock is the damage the fighter's pools understand; the spine
	// damage is computed by the law but has no fighter-side pool yet.
	if (Hit.SpineDamage > 0.0f)
	{
		UE_LOG(LogTemp, Log, TEXT("Bannon Tables: spine damage %.1f computed, no spine-HP pool yet — logged, not applied."), Hit.SpineDamage);
	}
	if (Hit.PoiseShock <= 0.0f)
	{
		return 0.0f;
	}
	// Environmental damage — no attacker, so no crowd multiplier.
	return ApplyScaledDamage(nullptr, Victim, Hit.PoiseShock);
}

float UBannonCombatResolver::ResolveDive(ABannonFighter* Attacker, ABannonFighter* Victim, const FBannonMoveRow& Move, float Damage, float ImpactVelCmPerSec, float DiveHeightCm)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	// The dive's damage comes from the FALL (native diveDamage — NOT capped at
	// MAX_BODY_VEL): the height is a floor under the move's nominal damage, so a
	// balcony dive always hits harder than a top-rope splash of the same move.
	// StrikeMass is a ratio (1.0 = the 100 kg reference wrestler); the dive law
	// wants kg, so the ratio scales the reference mass.
	const float FallDamage = bannon::diveDamage(FMath::Max(0.0f, DiveHeightCm) / BannonBridge::UE_M, Attacker->StrikeMass * 100.0f);
	const float EffectiveDamage = FMath::Max(Damage, FallDamage);
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, EffectiveDamage);
	ReportMove(EBannonSpotStepKind::Dive, MoveIdForRow(Move), ZoneForPosition(Victim->GetActorLocation()), ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Dive, ImpactMultForDamage(EffectiveDamage));
	SpendStamina(Attacker, Move.StaminaCost);
	FeedTwoMeterForMove(Attacker, Move);
	if (Crowd)
	{
		// the crowd pops for the FALL as much as the strike: the reaction velocity is
		// the faster of the strike speed and the free-fall speed from the dive height
		const float FallVelMs = FMath::Sqrt(2.0f * 9.81f * FMath::Max(0.0f, DiveHeightCm) / BannonBridge::UE_M);
		const float PopVelMs = FMath::Max(ImpactVelCmPerSec / BannonBridge::UE_M, FallVelMs);
		Crowd->ReactAt(EBannonCrowdEvent::HighArcThrow, PopVelMs, Victim->GetActorLocation());
	}
	// S5: a dive is a big bump — the pre-match shared pool fills the most.
	if (PreMatchSpotCaller)
	{
		PreMatchSpotCaller->ReportBigBump(ImpactMultForDamage(Damage));
	}
	return FinalDamage;
}

void UBannonCombatResolver::ResolveTaunt(ABannonFighter* Fighter, const FBannonMoveRow& Move)
{
	if (!Fighter)
	{
		return;
	}
	// A taunt has no damage, so its Flow weight is a plain 1.0 — the Flow law pays the
	// taunt base (15) plus crowd heat on the link, which is the point of a taunt.
	ReportFlowInput(Fighter, EBannonFlowKind::Taunt, 1.0f);
	ReportMove(EBannonSpotStepKind::Taunt, MoveIdForRow(Move), ZoneForPosition(Fighter->GetActorLocation()), 0.0f);
	SpendStamina(Fighter, Move.StaminaCost);
	FeedTwoMeterTaunt(Fighter);
}

void UBannonCombatResolver::ResolveReversal(ABannonFighter* Fighter, EBannonReversalQuality Quality)
{
	if (!Fighter)
	{
		return;
	}
	// No Shot Caller report: the spot vocabulary has no reversal kind. Flow pays the
	// reversal base (20) with a Perfect bonus — timing the window's first part is the
	// hardest thing to land, so it weighs more.
	ReportFlowInput(Fighter, EBannonFlowKind::Reversal, Quality == EBannonReversalQuality::Perfect ? 1.5f : 1.0f);
	FeedTwoMeterReversal(Fighter, Quality);
}

bool UBannonCombatResolver::ResolveRopeRun(ABannonFighter* Fighter, float ImpactVelCmPerSec, int32 MoveId)
{
	if (!Fighter)
	{
		return false;
	}
	// A rope run is AT the ropes by definition — the zone is Ropes, not wherever the
	// fighter's feet happen to be mid-run. No Flow link: Flow has no rope-run kind.
	ReportMove(EBannonSpotStepKind::RopeRun, MoveId, EBannonSpotZone::Ropes, ImpactVelCmPerSec);
	return true;
}

bool UBannonCombatResolver::ResolveWhipIntoCorner(ABannonFighter* Attacker, ABannonFighter* Victim, int32 CornerIndex, float ImpactVelCmPerSec, int32 MoveId)
{
	if (!Attacker || !Victim || CornerIndex < 0 || CornerIndex >= bannon::CORNER_COUNT)
	{
		return false;
	}
	UBannonCornerTrappedStateMachine* Trap = Victim->FindComponentByClass<UBannonCornerTrappedStateMachine>();
	if (!Trap)
	{
		return false;
	}
	Trap->TrapInCorner(CornerIndex, Attacker);
	// The whip and the corner arrival are TWO steps of the corner-punishment spot
	// (whip -> corner -> turnbuckle smash): report both, in order.
	ReportMove(EBannonSpotStepKind::Whip, MoveId, ZoneForPosition(Attacker->GetActorLocation()), ImpactVelCmPerSec);
	ReportMove(EBannonSpotStepKind::Corner, MoveId, EBannonSpotZone::Corner, ImpactVelCmPerSec);
	ReportFlowInput(Attacker, EBannonFlowKind::Grapple, ImpactMultForVelocity(ImpactVelCmPerSec));
	return true;
}

float UBannonCombatResolver::ResolveTurnbuckleSmash(ABannonFighter* Attacker, ABannonFighter* Victim, FVector BodyVelCmPerSec, float MassKg, int32 MoveId)
{
	if (!Attacker || !Victim)
	{
		return 0.0f;
	}
	UBannonCornerTrappedStateMachine* Trap = Victim->FindComponentByClass<UBannonCornerTrappedStateMachine>();
	if (!Trap)
	{
		return 0.0f;
	}
	const float Damage = Trap->SmashTrappedVictim(BodyVelCmPerSec, MassKg);
	if (Damage <= 0.0f)
	{
		return 0.0f;   // not trapped (or no turnbuckle) — no smash, no damage
	}
	// The damage used to be computed and returned to nobody. It goes through the same
	// crowd-scaled ApplyImpact path as every other hit now.
	const float FinalDamage = ApplyScaledDamage(Attacker, Victim, Damage);
	ReportMove(EBannonSpotStepKind::Turnbuckle, MoveId, EBannonSpotZone::Corner, BodyVelCmPerSec.Size());
	ReportFlowInput(Attacker, EBannonFlowKind::Grapple, ImpactMultForDamage(Damage));
	return FinalDamage;
}

bool UBannonCombatResolver::ResolvePin(ABannonFighter* Attacker, ABannonFighter* Victim, float KickTime, float MassDelta, float& OutBurstVel, float& OutStruggleTime)
{
	OutBurstVel = 0.0f;
	OutStruggleTime = 0.0f;
	if (!Attacker || !Victim)
	{
		return false;
	}
	const float HpFrac = FMath::Clamp(Victim->HP / bannon::MAX_HP, 0.0f, 1.0f);
	const float StamFrac = FMath::Clamp(Victim->Stamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
	float Md = MassDelta;
	if (Md <= 0.0f)
	{
		Md = (Victim->StrikeMass > 0.0f) ? Attacker->StrikeMass / Victim->StrikeMass : 1.0f;
	}
	bool bKickedOut = false;
	if (Crowd)
	{
		// The crowd is behind the pinned wrestler: the kickout reserve rides the room.
		// The victim's pin fatigue eats the boosted reserve (P9).
		bKickedOut = UBannonLaws::PinKickoutWithCrowdFatigued(HpFrac, StamFrac, KickTime, Md,
			Crowd->Excitement, Crowd->Investment, Victim->PinFatigue, OutBurstVel, OutStruggleTime);
	}
	else
	{
		// No crowd (a test map with no match manager) — the bare law, no bonus.
		bKickedOut = UBannonLaws::PinKickoutFatigued(HpFrac, StamFrac, KickTime, Md, Victim->PinFatigue, OutBurstVel, OutStruggleTime);
	}
	if (bKickedOut)
	{
		// Every escaped pin leaves a mark: the next pin in the same match is
		// harder to escape (up to -35% reserve at full fatigue).
		Victim->PinFatigue = FMath::Clamp(Victim->PinFatigue + 0.25f, 0.0f, 1.0f);
		if (KickTime >= 2.5f)
		{
			++NearFallCount;   // KoC2 factor 6: a 2.5+ kickout is a near-fall
		}
	}
	ReportMove(EBannonSpotStepKind::Pin, -1, ZoneForPosition(Victim->GetActorLocation()), 0.0f);
	if (Crowd)
	{
		// The pop rides the kickout burst — a 2.9 escape shakes the building, a 1-count
		// shatter barely registers (burst velocity is 0 when the pin holds).
		Crowd->React(EBannonCrowdEvent::DynamicPin, OutBurstVel);
	}
	return bKickedOut;
}

void UBannonCombatResolver::ReportMove(EBannonSpotStepKind Kind, int32 MoveId, EBannonSpotZone Zone, float ImpactVelCmPerSec)
{
	if (ShotCaller)
	{
		ShotCaller->ReportMove(Kind, MoveId, Zone, ImpactVelCmPerSec);
	}
}

void UBannonCombatResolver::ReportFlowInput(ABannonFighter* Fighter, EBannonFlowKind Kind, float ImpactMult)
{
	if (!Fighter)
	{
		return;
	}
	if (UBannonFlowScorer* Scorer = Fighter->FindComponentByClass<UBannonFlowScorer>())
	{
		Scorer->ReportInput(Kind, ImpactMult);
	}
	// S5: every Flow event feeds the pre-match shared match-points pool (the bucket
	// that unlocks the pre-match set pieces). The pool is shared — both fighters'
	// Flow events fill the same bucket.
	if (PreMatchSpotCaller)
	{
		PreMatchSpotCaller->ReportFlowEvent(ImpactMult);
	}
}

EBannonSpotZone UBannonCombatResolver::ZoneForPosition(FVector WorldPos) const
{
	if (!Arena)
	{
		return EBannonSpotZone::Any;
	}
	const FVector Local = WorldPos - Arena->GetActorLocation();
	const float Half = Arena->RingHalfExtent;
	const float Z = Local.Z - Arena->DeckHeight;
	// top rope: above the rope height, inside the ring footprint
	if (Z > Arena->RopeHeight && FMath::Abs(Local.X) <= Half && FMath::Abs(Local.Y) <= Half)
	{
		return EBannonSpotZone::TopRope;
	}
	// corner: near a post (NearestPost returns -1 on an open stage)
	float PostDist = 0.0f;
	const int32 Post = Arena->NearestPost(WorldPos, PostDist);
	if (Post >= 0 && PostDist < 150.0f)
	{
		return EBannonSpotZone::Corner;
	}
	// outside the ring: apron just past the ropes, the floor beyond that
	if (Arena->IsOutsideRing(WorldPos))
	{
		const float Over = FMath::Max(FMath::Abs(Local.X) - Half, FMath::Abs(Local.Y) - Half);
		return (Over < 150.0f) ? EBannonSpotZone::Apron : EBannonSpotZone::Outside;
	}
	// ropes: inside, but within 60 cm of the boundary
	const float EdgeX = Half - FMath::Abs(Local.X);
	const float EdgeY = Half - FMath::Abs(Local.Y);
	if (FMath::Min(EdgeX, EdgeY) < 60.0f)
	{
		return EBannonSpotZone::Ropes;
	}
	return EBannonSpotZone::Center;
}

int32 UBannonCombatResolver::MoveIdForRow(const FBannonMoveRow& Move) const
{
	// AKI rows carry their game-exact animation id — a real move id today. 2K-library
	// and Bannon-original rows have no int32 id (their identity is the FName MoveID),
	// so -1: spots match those by kind/zone until the move-data lanes land row ids.
	if (Move.SourceGame == EBannonMoveSource::AkiNoMercy ||
		Move.SourceGame == EBannonMoveSource::AkiVPW2 ||
		Move.SourceGame == EBannonMoveSource::AkiKingOfColosseum2)
	{
		return Move.AnimId;
	}
	return -1;
}

float UBannonCombatResolver::GetCrowdFavor() const
{
	if (!Crowd)
	{
		return 0.0f;
	}
	return bannon::crowdPerformanceMods(Crowd->Excitement, Crowd->Investment).crowdFavor;
}

void UBannonCombatResolver::ResetForMatch()
{
	NearFallCount = 0;
	FrameImpactEnergy = 0.0f;
}
