// Copyright BANNON.
#include "BannonCreateAWeaponLibrary.h"

THIRD_PARTY_INCLUDES_START
#include "bannon_weapon.h"
THIRD_PARTY_INCLUDES_END

FBannonCustomWeaponStats UBannonCreateAWeaponLibrary::BuildCustomWeapon(FBannonCustomWeapon Spec)
{
	ValidateSpec(Spec);
	bannon::CawWeaponSpec Native;
	Native.material = Spec.Material == EBannonCawMaterial::Wood ? bannon::CAW_WOOD
		: (Spec.Material == EBannonCawMaterial::Glass ? bannon::CAW_GLASS : bannon::CAW_STEEL);
	Native.massKg = Spec.MassKg;
	Native.lengthM = Spec.LengthM;
	Native.barbed = Spec.bBarbed;
	const bannon::CawWeaponStats Stats = bannon::buildCustomWeapon(Native);
	FBannonCustomWeaponStats Out;
	Out.MassKg = Stats.weapon.mass;
	Out.ReachM = Stats.weapon.reach;
	Out.Integrity = Stats.weapon.integrity;
	Out.DamageMult = Stats.damageMult;
	Out.SwingSpeedMult = Stats.swingSpeedMult;
	Out.StaminaMult = Stats.staminaMult;
	Out.BleedRisk = Stats.bleedRisk;
	Out.ShatterThresholdN = Stats.shatterThresholdN;
	return Out;
}

bool UBannonCreateAWeaponLibrary::ValidateSpec(FBannonCustomWeapon& Spec)
{
	const float ClampedMass = FMath::Clamp(Spec.MassKg, 0.5f, 25.0f);
	const float ClampedLength = FMath::Clamp(Spec.LengthM, 0.3f, 2.5f);
	const bool bChanged = ClampedMass != Spec.MassKg || ClampedLength != Spec.LengthM;
	Spec.MassKg = ClampedMass;
	Spec.LengthM = ClampedLength;
	return bChanged;
}
