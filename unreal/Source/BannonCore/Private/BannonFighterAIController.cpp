// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonFighterAIController.h"
#include "BannonAIBrain.h"
#include "BannonFighter.h"
#include "BannonMovesetDataLibrary.h"
#include "EngineUtils.h"

// ABannonFighter's default HP (no MaxHP field on the pawn yet — the brain's
// HP fractions divide by this).
#define BANNON_FIGHTER_MAX_HP 10000.0f

ABannonFighterAIController::ABannonFighterAIController()
{
	PrimaryActorTick.bCanEverTick = true;
}

void ABannonFighterAIController::OnPossess(APawn* InPawn)
{
	Super::OnPossess(InPawn);
	if (!Brain)
	{
		Brain = NewObject<UBannonAIBrain>(this);
		Brain->InitCpuLogic(CpuArchetype);
	}
	if (Moveset.Slots.Num() == 0)
	{
		Moveset = UBannonMovesetDataLibrary::CreateDefaultMoveset();
	}
	if (!Opponent)
	{
		// Auto-find: the nearest other fighter in the level.
		ABannonFighter* Self = GetFighter();
		float BestDist = FLT_MAX;
		for (TActorIterator<ABannonFighter> It(GetWorld()); It; ++It)
		{
			ABannonFighter* Other = *It;
			if (!Other || Other == Self) continue;
			const float Dist = Self ? FVector::DistSquared(Other->GetActorLocation(), Self->GetActorLocation()) : 0.0f;
			if (Dist < BestDist)
			{
				BestDist = Dist;
				Opponent = Other;
			}
		}
	}
	if (Opponent) OpponentHpAtLastDecision = Opponent->HP;
}

ABannonFighter* ABannonFighterAIController::GetFighter() const
{
	return Cast<ABannonFighter>(GetPawn());
}

void ABannonFighterAIController::SetOpponent(ABannonFighter* NewOpponent)
{
	Opponent = NewOpponent;
	if (Opponent) OpponentHpAtLastDecision = Opponent->HP;
	bInLockup = false;
	bOpponentWhipped = false;
}

FName ABannonFighterAIController::ResolveSlotToMove(FName SlotID) const
{
	if (const FName* MoveID = Moveset.Slots.Find(SlotID))
	{
		return *MoveID;
	}
	return NAME_None;
}

void ABannonFighterAIController::Tick(float DeltaTime)
{
	Super::Tick(DeltaTime);
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent || !Brain) return;

	// Track self-down frames (the weapon-grab gate: down 64+ frames).
	if (Self->bCrumpled) SelfDownFrames++;
	else SelfDownFrames = 0;

	// The whip window: after a whip the opponent runs the ropes for ~2s.
	if (WhipWindow > 0.0f)
	{
		WhipWindow -= DeltaTime;
		if (WhipWindow <= 0.0f) bOpponentWhipped = false;
	}
	// A lockup breaks when the fighters separate or the opponent goes down.
	if (bInLockup)
	{
		const float Dist = FVector::Dist(Self->GetActorLocation(), Opponent->GetActorLocation());
		if (Dist > GrappleRange * 2.0f || Opponent->bCrumpled) bInLockup = false;
	}

	TimeSinceDecision += DeltaTime;
	if (TimeSinceDecision >= DecisionInterval)
	{
		TimeSinceDecision = 0.0f;
		DecideAndAct();
	}
}

EBannonCpuSituation ABannonFighterAIController::DeriveSituation() const
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent) return EBannonCpuSituation::Standing;

	// The tables describe what to do TO the opponent, so the opponent's state
	// comes first. A down or dazed opponent outranks everything else.
	if (Opponent->bCrumpled)
	{
		if (IsOpponentNearCorner()) return EBannonCpuSituation::DownNearCorner;
		if (IsOpponentNearCenter()) return EBannonCpuSituation::DownCenter;
		return EBannonCpuSituation::Down;
	}
	if (Opponent->bIsStunned)
	{
		if (IsOpponentNearCorner()) return EBannonCpuSituation::StunNearCorner;
		if (IsOpponentNearCenter()) return EBannonCpuSituation::StunCenter;
		return EBannonCpuSituation::Stun;
	}
	if (IsOpponentOutOfRing()) return EBannonCpuSituation::OpponentOut;

	// Ground positions: the combat system writes these FNames when a hold is
	// on (none are set yet — the situations light up when the holds land).
	if (Self->GroundPosition == FName(TEXT("Guard"))) return EBannonCpuSituation::GuardPosition;
	if (Self->GroundPosition == FName(TEXT("BackMount"))) return EBannonCpuSituation::BackMount;
	if (Self->GroundPosition == FName(TEXT("FaceLock"))) return EBannonCpuSituation::FaceLock;
	// LeanOnCorner has no fighter state behind it yet (no "leaning on the
	// turnbuckle" state on ABannonFighter) — a stunned opponent by the corner
	// reads as StunNearCorner until the combat system adds the lean.

	// Whipped opponent running the ropes.
	if (bOpponentWhipped && Opponent->GetVelocity().Size() > 300.0f) return EBannonCpuSituation::HammerThrough;

	// In a lockup, the relative position decides the situation: behind the
	// opponent we attack from the back; with the opponent behind us we are
	// the one who needs the back reversal.
	if (bInLockup)
	{
		if (IsBehindOpponent()) return EBannonCpuSituation::BackGrapple;
		// Opponent behind us?
		const FVector ToOpponent = (Opponent->GetActorLocation() - Self->GetActorLocation()).GetSafeNormal();
		if (FVector::DotProduct(ToOpponent, Self->GetActorForwardVector()) < 0.0f)
		{
			return EBannonCpuSituation::BackReversal;
		}
		return EBannonCpuSituation::Grapple;
	}

	// Showboating: a downed opponent at range, when the personality feels it.
	// (The Performance row only ever fires from here — it is a choice the AI
	// makes when there is nothing better to do, not a fighter state.)
	const float Dist = FVector::Dist(Self->GetActorLocation(), Opponent->GetActorLocation());
	if (Dist > FarRange && Brain && Brain->CpuLogic &&
		FMath::FRand() < (float)Brain->CpuLogic->Personality.Showmanship / 400.0f)
	{
		return EBannonCpuSituation::Performance;
	}
	if (Dist > FarRange) return EBannonCpuSituation::Far;
	return EBannonCpuSituation::Standing;
}

void ABannonFighterAIController::DecideAndAct()
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent || !Brain) return;
	// A down or dazed fighter cannot act — the brain waits.
	if (Self->bCrumpled || Self->bIsStunned) return;

	// Did the last move hit? The opponent's HP is the only signal the pawn
	// exposes: HP lost since the last decision means the last move connected.
	// A big single drop (>15% of max) also counts as the opponent "taking a
	// critical" for the tier calculation, until the combat system exposes
	// critical hits directly.
	const float HpLost = OpponentHpAtLastDecision - Opponent->HP;
	bLastMoveHit = HpLost > 0.0f;
	const bool bOppTookCritical = HpLost > (BANNON_FIGHTER_MAX_HP * 0.15f);
	OpponentHpAtLastDecision = Opponent->HP;

	Brain->EvaluateDesperation(Self->HP, Self->Stamina);
	if (Brain->bWantsToFlee)
	{
		// Coward protecting a title: leave the ring and stay out.
		MoveOutOfRing();
		return;
	}

	CurrentSituation = DeriveSituation();
	const float OppHpFrac = FMath::Clamp(Opponent->HP / BANNON_FIGHTER_MAX_HP, 0.0f, 1.0f);
	const FName Decision = Brain->DecideNextAction(CurrentSituation, OppHpFrac, bOppTookCritical, LastDecision, bLastMoveHit);
	if (Decision.IsNone()) return;
	LastDecision = Decision;
	ExecuteDecision(Decision);
}

void ABannonFighterAIController::ExecuteDecision(FName Decision)
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent) return;
	const FString Name = Decision.ToString();

	// --- ACT_* behaviours: the controller acts directly. ---
	if (Name.StartsWith(TEXT("ACT_")))
	{
		if (Decision == FName(TEXT("ACT_Grapple")))
		{
			MoveTowardOpponent();
			if (FVector::Dist(Self->GetActorLocation(), Opponent->GetActorLocation()) <= GrappleRange)
			{
				Self->InitLockup(Opponent);
				bInLockup = true;
			}
		}
		else if (Decision == FName(TEXT("ACT_BackGrapple")))
		{
			MoveBehindOpponent();
			if (FVector::Dist(Self->GetActorLocation(), Opponent->GetActorLocation()) <= GrappleRange)
			{
				Self->InitLockup(Opponent);
				bInLockup = true;
			}
		}
		else if (Decision == FName(TEXT("ACT_AdjustDistance")))
		{
			MoveToIdealRange();
		}
		else if (Decision == FName(TEXT("ACT_GoAround")))
		{
			CircleOpponent();
		}
		else if (Decision == FName(TEXT("ACT_Reverse")))
		{
			if (Self->ReversalWindow > 0.0f) Self->ExecuteReversal(FName(TEXT("Standard")));
		}
		else if (Decision == FName(TEXT("ACT_GoOutOfRing")) || Decision == FName(TEXT("ACT_RunOutOfRing")))
		{
			MoveOutOfRing();
		}
		// ACT_None: hold position this interval.
		return;
	}

	// --- Moveset slots: resolve to a move and request it. ---
	const FName MoveID = ResolveSlotToMove(Decision);
	if (MoveID.IsNone())
	{
		// Empty slot in this moveset: fall back to closing the distance.
		MoveTowardOpponent();
		return;
	}
	// Slots with a real fighter API behind them use it, AND the request seam
	// (the executor still needs to know which move was chosen).
	if (Name.StartsWith(TEXT("hold_")) && Name.Contains(TEXT("sub")))
	{
		Self->InitSubmission(Opponent);
	}
	else if (Decision == FName(TEXT("whip_normal")))
	{
		bOpponentWhipped = true;
		WhipWindow = 2.0f;
		bInLockup = false;
	}
	RequestedMoveID = MoveID;
	OnMoveChosen.Broadcast(Decision, MoveID);
}

void ABannonFighterAIController::MoveTowardOpponent()
{
	if (Opponent) MoveToActor(Opponent, GrappleRange * 0.8f);
}

void ABannonFighterAIController::MoveBehindOpponent()
{
	if (!Opponent) return;
	const FVector Behind = Opponent->GetActorLocation() - Opponent->GetActorForwardVector() * GrappleRange;
	MoveToLocation(Behind, GrappleRange * 0.5f);
}

void ABannonFighterAIController::MoveToIdealRange()
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent) return;
	const FVector Dir = (Self->GetActorLocation() - Opponent->GetActorLocation()).GetSafeNormal();
	MoveToLocation(Opponent->GetActorLocation() + Dir * (FarRange * 0.75f), 50.0f);
}

void ABannonFighterAIController::CircleOpponent()
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent) return;
	const FVector ToSelf = (Self->GetActorLocation() - Opponent->GetActorLocation()).GetSafeNormal();
	const FVector Side = FVector::CrossProduct(ToSelf, FVector::UpVector);
	MoveToLocation(Opponent->GetActorLocation() + ToSelf * FarRange * 0.5f + Side * FarRange * 0.5f, 50.0f);
}

void ABannonFighterAIController::MoveOutOfRing()
{
	ABannonFighter* Self = GetFighter();
	if (!Self) return;
	const FVector Dir = (Self->GetActorLocation() - RingCenter).GetSafeNormal();
	MoveToLocation(RingCenter + Dir * (RingHalfExtent + ApronWidth + 100.0f), 50.0f);
}

void ABannonFighterAIController::MoveIntoRing()
{
	MoveToLocation(RingCenter, RingHalfExtent * 0.5f);
}

bool ABannonFighterAIController::IsOpponentNearCorner() const
{
	if (!Opponent) return false;
	const FVector P = Opponent->GetActorLocation() - RingCenter;
	const float H = RingHalfExtent;
	const FVector Corners[4] = {
		FVector(H, H, 0), FVector(H, -H, 0), FVector(-H, H, 0), FVector(-H, -H, 0)
	};
	for (int i = 0; i < 4; i++)
	{
		if (FVector::Dist2D(P, Corners[i]) <= CornerDistance) return true;
	}
	return false;
}

bool ABannonFighterAIController::IsOpponentNearCenter() const
{
	if (!Opponent) return false;
	return FVector::Dist2D(Opponent->GetActorLocation(), RingCenter) <= CornerDistance;
}

bool ABannonFighterAIController::IsOpponentOutOfRing() const
{
	if (!Opponent) return false;
	const FVector P = Opponent->GetActorLocation() - RingCenter;
	return FMath::Abs(P.X) > RingHalfExtent + ApronWidth || FMath::Abs(P.Y) > RingHalfExtent + ApronWidth;
}

bool ABannonFighterAIController::IsSelfOutOfRing() const
{
	ABannonFighter* Self = GetFighter();
	if (!Self) return false;
	const FVector P = Self->GetActorLocation() - RingCenter;
	return FMath::Abs(P.X) > RingHalfExtent + ApronWidth || FMath::Abs(P.Y) > RingHalfExtent + ApronWidth;
}

bool ABannonFighterAIController::IsBehindOpponent() const
{
	ABannonFighter* Self = GetFighter();
	if (!Self || !Opponent) return false;
	const FVector ToSelf = (Self->GetActorLocation() - Opponent->GetActorLocation()).GetSafeNormal();
	return FVector::DotProduct(ToSelf, Opponent->GetActorForwardVector()) < 0.0f;
}
