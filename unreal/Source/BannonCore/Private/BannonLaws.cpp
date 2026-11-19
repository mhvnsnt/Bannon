// Copyright BANNON.
#include "BannonLaws.h"
#include "BannonBridge.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_referee.h"
#include "bannon_crowd.h"
#include "bannon_weapon.h"
#include "bannon_strike.h"
#include "bannon_arena.h"
#include "bannon_grapple.h"
THIRD_PARTY_INCLUDES_END

float UBannonLaws::MaxHP()       { return bannon::MAX_HP; }
float UBannonLaws::DmgScale()    { return bannon::DMG_SCALE; }
float UBannonLaws::MaxBodyVel()  { return bannon::MAX_BODY_VEL; }
float UBannonLaws::MaxStamina()  { return bannon::MAX_STAMINA; }

FQuat UBannonLaws::RollStableAim(FVector RestFwd, FVector TargetDir)
{
	bannon::Quat q = bannon::rollStableAim(BannonBridge::ToNative(RestFwd), BannonBridge::ToNative(TargetDir));
	return BannonBridge::ToUE(q);
}

bool UBannonLaws::SubmissionStep(float& JointRotation, float RotationLimit, float& LimbHP,
                                 float AttackerCrank, float DefenderResist, float& DefenderStamina, float Dt)
{
	bannon::SubJoint j{ JointRotation, RotationLimit, LimbHP };
	bool tapped = bannon::submissionStep(j, AttackerCrank, DefenderResist, DefenderStamina, Dt);
	JointRotation = j.rotation; LimbHP = j.limbHp;
	return tapped;
}

bool UBannonLaws::PinKickout(float HpFrac, float StamFrac, float KickTime, float MassDelta,
                             float& OutBurstVel, float& OutStruggleTime)
{
	bannon::KickoutResult r = bannon::pinKickout(HpFrac, StamFrac, KickTime, MassDelta);
	OutBurstVel = r.burstVel; OutStruggleTime = r.struggleTime;
	return r.escaped;
}

bool UBannonLaws::PinKickoutWithCrowd(float HpFrac, float StamFrac, float KickTime, float MassDelta,
                                      float Excitement, float Investment,
                                      float& OutBurstVel, float& OutStruggleTime)
{
	bannon::KickoutResult r = bannon::pinKickoutCrowd(HpFrac, StamFrac, KickTime, MassDelta, Excitement, Investment);
	OutBurstVel = r.burstVel; OutStruggleTime = r.struggleTime;
	return r.escaped;
}

bool UBannonLaws::LightTubeImpact(float ImpactVelMs, float MassKg, float ThresholdN,
                                  float& OutCutDamage, float& OutBleedRisk)
{
	bannon::LightTubeImpact r = bannon::lightTubeImpact(ImpactVelMs, MassKg, ThresholdN);
	OutCutDamage = r.cutDamage; OutBleedRisk = r.bleedRisk;
	return r.shattered;
}

float UBannonLaws::DiveDamage(float DiveHeightCm, float MassKg)
{
	return bannon::diveDamage(DiveHeightCm / 100.0f, MassKg);
}

EBannonDiveTier UBannonLaws::DiveTier(float DiveHeightCm)
{
	const bannon::DiveTier Tier = bannon::diveTier(DiveHeightCm / 100.0f);
	switch (Tier)
	{
		case bannon::DIVE_LADDER:  return EBannonDiveTier::Ladder;
		case bannon::DIVE_BALCONY: return EBannonDiveTier::Balcony;
		case bannon::DIVE_EXTREME: return EBannonDiveTier::Extreme;
		case bannon::DIVE_TOP_ROPE:
		default:                   return EBannonDiveTier::TopRope;
	}
}

bool UBannonLaws::RopeContact(EBannonRingSideKind SideKind, float ApproachVelMs, float MassKg,
                              float& OutDamage, float& OutBleedRisk, bool& bOutFellOut)
{
	bannon::RingSide Side;
	Side.kind = SideKind == EBannonRingSideKind::Barbed ? bannon::RING_SIDE_BARBED
		: (SideKind == EBannonRingSideKind::None ? bannon::RING_SIDE_NONE
		: (SideKind == EBannonRingSideKind::LightTube ? bannon::RING_SIDE_LIGHT_TUBE : bannon::RING_SIDE_NORMAL));
	const bannon::RopeContact Hit = bannon::ropeContact(Side, ApproachVelMs, MassKg);
	OutDamage = Hit.damage; OutBleedRisk = Hit.bleedRisk; bOutFellOut = Hit.fellOut;
	return Hit.rebounded;
}

float UBannonLaws::RingLayerImpact(int32 LayerKind, float FallVelMs, float MassKg, float& OutBleedRisk)
{
	bannon::RingLayer Layer;
	Layer.kind = LayerKind == 1 ? bannon::RING_LAYER_BOARDS
		: (LayerKind == 2 ? bannon::RING_LAYER_WIRE : bannon::RING_LAYER_MAT);
	const bannon::RingImpact Hit = bannon::ringLayerImpact(Layer, FallVelMs, MassKg);
	OutBleedRisk = Hit.bleedRisk;
	return Hit.damage;
}

bool UBannonLaws::RopeEscapeStep(float& Progress, float Mash01, float Stam01, float Dt, float WrapDepth01)
{
	return bannon::ropeEscapeStep(Progress, Mash01, Stam01, Dt, WrapDepth01);
}

bool UBannonLaws::PinKickoutFatigued(float HpFrac, float StamFrac, float KickTime, float MassDelta,
                                     float Fatigue01, float& OutBurstVel, float& OutStruggleTime)
{
	bannon::KickoutResult r = bannon::pinKickoutFatigued(HpFrac, StamFrac, KickTime, MassDelta, Fatigue01);
	OutBurstVel = r.burstVel; OutStruggleTime = r.struggleTime;
	return r.escaped;
}

bool UBannonLaws::PinKickoutWithCrowdFatigued(float HpFrac, float StamFrac, float KickTime, float MassDelta,
                                              float Excitement, float Investment, float Fatigue01,
                                              float& OutBurstVel, float& OutStruggleTime)
{
	bannon::KickoutResult r = bannon::pinKickoutCrowdFatigued(HpFrac, StamFrac, KickTime, MassDelta, Excitement, Investment, Fatigue01);
	OutBurstVel = r.burstVel; OutStruggleTime = r.struggleTime;
	return r.escaped;
}

int32 UBannonLaws::SubmissionStruggleState(float JointRotation, float RotationLimit, float LimbHP,
                                           float AttackerCrank, float DefenderResist, float DefenderStamina)
{
	const bannon::SubJoint j{ JointRotation, RotationLimit, LimbHP };
	return static_cast<int32>(bannon::submissionStruggleState(j, AttackerCrank, DefenderResist, DefenderStamina));
}
