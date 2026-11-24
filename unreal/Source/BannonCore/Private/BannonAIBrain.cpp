// Copyright BANNON.
// STRUCTURAL ONLY: not compiled against the UE toolchain (none in the sandbox).
#include "BannonAIBrain.h"
#include "bannon_we_match.h"

void UBannonAIBrain::InitCpuLogic(EBannonCpuArchetype Archetype)
{
    if (!CpuLogic)
    {
        CpuLogic = NewObject<UBannonCpuLogic>(this);
    }
    CpuLogic->LoadArchetypeDefaults(Archetype);
}

void UBannonAIBrain::EvaluateDesperation(float CurrentHP, float Stamina)
{
    // AI triggers high-risk aerial moves or cheating when health/stamina is critically low.
    // The brain records INTENT as flags; the AI controller acts on them (flee =
    // exit the ring and stay out; desperation move = pick the biggest slot the
    // tables offer, or a foul when the personality says break the rules).
    bIsDesperate = false;
    bWantsToFlee = false;
    bWantsDesperationMove = false;
    bDesperationIsFoul = false;
    if (CurrentHP < 2000.0f || Stamina < 10.0f)
    {
        bIsDesperate = true;
        if (Cowardice > 0.7f)
        {
            bWantsToFlee = true;
        }
        else if (Aggression > 0.8f)
        {
            bWantsDesperationMove = true;
            if (CpuLogic)
            {
                // The foul question goes to the personality: a rule-break
                // attempt at this HP, per the decompile's formula.
                bDesperationIsFoul = CpuLogic->RuleBreakAttempt(CurrentHP / 10000.0f);
            }
        }
    }
}

bool UBannonAIBrain::ScanForWeapons(float DistanceToNearestWeapon)
{
    // AI actively searches the sandbox environment for high-damage props
    if (DistanceToNearestWeapon < 500.0f && Aggression > 0.5f)
    {
        return true; // Command AI controller to pathfind to weapon
    }
    return false;
}

FName UBannonAIBrain::DecideNextAction(EBannonCpuSituation Situation, float OpponentHpFrac, bool bOpponentTookCritical, FName LastMoveID, bool bLastMoveHit) const
{
    if (!CpuLogic)
    {
        return NAME_None;
    }
    return CpuLogic->DecideMove(Situation, OpponentHpFrac, bOpponentTookCritical, LastMoveID, bLastMoveHit);
}

bool UBannonAIBrain::ShouldAttemptPin(bool bCleanHit, bool bPinsAllowed, bool bAttackerLegal, bool bVictimLegal, bool bSameTeam, int32 PinDenominatorK, float VictimTolerance) const
{
    // Gates first (native wePinAttemptGates, with the fall-type gate supplied
    // by the caller as bPinsAllowed), then the CPU's 1-in-(K+1) roll or the
    // low-tolerance trigger.
    if (!bCleanHit || !bPinsAllowed || !bAttackerLegal || !bVictimLegal || bSameTeam)
    {
        return false;
    }
    bannon::WeRand Rng((uint32)FMath::Rand());
    return bannon::weCpuGoesForPinAuto(PinDenominatorK, VictimTolerance, Rng);
}

bool UBannonAIBrain::FinisherMeterReady(float Spirit) const
{
    return bannon::weFinisherMeterFull(Spirit);
}

float UBannonAIBrain::ReversalChance(float AttackerStat, float VictimSkill, float SizeFactor,
    bool bAttackerBleeding, bool bAttackerOnFire, bool bVictimOnFire, bool bVictimCuffed, bool bSameMoveAsLast, float Threshold) const
{
    bannon::WeBreakMods Mods;
    Mods.attackerBleeding = bAttackerBleeding;
    Mods.attackerOnFire = bAttackerOnFire;
    Mods.victimOnFire = bVictimOnFire;
    Mods.victimCuffed = bVictimCuffed;
    Mods.sameMoveAsLast = bSameMoveAsLast;
    const float Strength = bannon::weHoldStrength(AttackerStat, VictimSkill, SizeFactor, Mods);
    return bannon::weBreakChance(Strength, Threshold);
}
