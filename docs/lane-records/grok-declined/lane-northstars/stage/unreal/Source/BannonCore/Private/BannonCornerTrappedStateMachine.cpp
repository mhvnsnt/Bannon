// Copyright BANNON.
#include "BannonCornerTrappedStateMachine.h"
#include "BannonFighter.h"
#include "BannonTurnbuckleDeformationPhysics.h"
#include "BannonArena.h"
#include "Engine/World.h"
#include "EngineUtils.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_turnbuckle.h"
THIRD_PARTY_INCLUDES_END

UBannonCornerTrappedStateMachine::UBannonCornerTrappedStateMachine()
{
	PrimaryComponentTick.bCanEverTick = false;
}

void UBannonCornerTrappedStateMachine::BeginPlay()
{
	Super::BeginPlay();
	if (!Turnbuckle)
	{
		// the turnbuckle component lives on the arena actor — find it once
		for (TActorIterator<ABannonArena> It(GetWorld()); It; ++It)
		{
			Turnbuckle = It->FindComponentByClass<UBannonTurnbuckleDeformationPhysics>();
			if (Turnbuckle)
			{
				break;
			}
		}
	}
}

void UBannonCornerTrappedStateMachine::TrapInCorner(int32 CornerIndexIn, ABannonFighter* Attacker)
{
	if (CornerIndexIn < 0 || CornerIndexIn >= bannon::CORNER_COUNT)
	{
		return;
	}
	State = EBannonCornerState::Trapped;
	CornerIndex = CornerIndexIn;
	AttackerRef = Attacker;
	EscapeProgress = 0.0f;
}

bool UBannonCornerTrappedStateMachine::AttemptEscape(float MashInput01)
{
	if (State != EBannonCornerState::Trapped)
	{
		return false;
	}
	// stamina decides whether you get out — a gassed wrestler barely moves the needle
	float Stam01 = 1.0f;
	if (const ABannonFighter* Fighter = Cast<ABannonFighter>(GetOwner()))
	{
		Stam01 = FMath::Clamp(Fighter->Stamina / bannon::MAX_STAMINA, 0.0f, 1.0f);
	}
	const float Dt = GetWorld() ? GetWorld()->GetDeltaSeconds() : 0.016f;
	if (bannon::cornerEscapeStep(EscapeProgress, MashInput01, Stam01, Dt))
	{
		State = EBannonCornerState::Escaped;
		CornerIndex = -1;
		AttackerRef = nullptr;
		return true;
	}
	return false;
}

void UBannonCornerTrappedStateMachine::ReleaseFromCorner()
{
	State = EBannonCornerState::Free;
	CornerIndex = -1;
	AttackerRef = nullptr;
	EscapeProgress = 0.0f;
}

float UBannonCornerTrappedStateMachine::SmashTrappedVictim(FVector BodyVelCmPerSec, float MassKg)
{
	if (State != EBannonCornerState::Trapped || !Turnbuckle)
	{
		return 0.0f;
	}
	float OutDeformation = 0.0f;
	bool bPadLoose = false, bBleed = false;
	const float Damage = Turnbuckle->SmashInto(CornerIndex, BodyVelCmPerSec, MassKg, OutDeformation, bPadLoose, bBleed);
	// the victim rebounds out of the corner on the smash — trapped is over either way
	State = EBannonCornerState::Smashed;
	CornerIndex = -1;
	AttackerRef = nullptr;
	EscapeProgress = 0.0f;
	return Damage;
}
