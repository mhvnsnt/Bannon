// Copyright BANNON.
// Create-A-Weapon (W5, P7) — the creation-suite weapon builder's UE surface.
// The law lives in native bannon_weapon.h (buildCustomWeapon, pinned by
// test_w5_p5p9); this library is the Blueprint-facing forward, next to the
// moveset state that persists the built weapons (FBannonMovesetState).
// Mirrors the web creation suite's weapon builder (docs/CREATION_SUITE.md);
// the web suite owns the UI, this owns the numbers.
#pragma once

#include "CoreMinimal.h"
#include "Kismet/BlueprintFunctionLibrary.h"
#include "BannonMoveData.h"
#include "BannonCreateAWeaponLibrary.generated.h"

UCLASS()
class BANNONENGINE_API UBannonCreateAWeaponLibrary : public UBlueprintFunctionLibrary
{
	GENERATED_BODY()

public:
	/** Build a custom weapon from its spec: returns the physics stats the
	 * swing code applies (damage / swing-speed / stamina multipliers, bleed,
	 * shatter threshold). Specs are clamped to the legal ranges first. */
	UFUNCTION(BlueprintCallable, Category="Bannon|CreateAWeapon")
	static FBannonCustomWeaponStats BuildCustomWeapon(FBannonCustomWeapon Spec);

	/** Clamp a spec into the legal ranges (mass 0.5..25 kg, length 0.3..2.5 m).
	 * Returns true when anything was clamped. */
	UFUNCTION(BlueprintCallable, Category="Bannon|CreateAWeapon")
	static bool ValidateSpec(UPARAM(ref) FBannonCustomWeapon& Spec);
};
