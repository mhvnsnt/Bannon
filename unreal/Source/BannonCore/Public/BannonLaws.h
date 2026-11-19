// Copyright BANNON.
// Blueprint-facing surface for the native combat/physics laws. Every function here forwards to the
// tested header-only core in ../../../native — so designers tune the SAME numbers the web build and
// the ctest suite already validate. Immutable constants (MAX_HP 10000 / DMG_SCALE 8 / MAX_BODY_VEL
// 3.8 / MAX_STAMINA 440) are exposed read-only.
#pragma once

#include "CoreMinimal.h"
#include "Kismet/BlueprintFunctionLibrary.h"
#include "BannonDynamicRope.h"
#include "BannonMidAirGrapple.h"
#include "BannonLaws.generated.h"

UCLASS()
class BANNONCORE_API UBannonLaws : public UBlueprintFunctionLibrary
{
	GENERATED_BODY()

public:
	// ---- immutable constants (read-only; never rebalance combat by changing these) ----
	UFUNCTION(BlueprintPure, Category="Bannon|Laws") static float MaxHP();
	UFUNCTION(BlueprintPure, Category="Bannon|Laws") static float DmgScale();
	UFUNCTION(BlueprintPure, Category="Bannon|Laws") static float MaxBodyVel();
	UFUNCTION(BlueprintPure, Category="Bannon|Laws") static float MaxStamina();

	// ---- roll-stable bone aim (the spiral-leg fix) — feed to a Control Rig Aim node ----
	// Returns the world-space rotation that points RestFwd at TargetDir with a deterministic roll.
	UFUNCTION(BlueprintPure, Category="Bannon|Anim")
	static FQuat RollStableAim(FVector RestFwd, FVector TargetDir);

	// ---- submission hold step (torque -> local limb HP -> organic tap) ----
	// Advances one hold tick; returns true when the defender taps. Mirrors bannon_referee.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool SubmissionStep(UPARAM(ref) float& JointRotation, float RotationLimit,
	                           UPARAM(ref) float& LimbHP, float AttackerCrank, float DefenderResist,
	                           UPARAM(ref) float& DefenderStamina, float Dt);

	// ---- pin kickout tier (kinetic burst by count time) ----
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool PinKickout(float HpFrac, float StamFrac, float KickTime, float MassDelta,
	                       float& OutBurstVel, float& OutStruggleTime);

	// ---- pin kickout with the crowd behind the pinned wrestler (P8) ----
	// Same tiers as PinKickout, but the crowd's Excitement/Investment (UBannonCrowd) add
	// reserve — a wrestler who stays down in a dead room can kick out when the arena is
	// standing. Mirrors bannon_crowd.h pinKickoutCrowd.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool PinKickoutWithCrowd(float HpFrac, float StamFrac, float KickTime, float MassDelta,
	                                float Excitement, float Investment,
	                                float& OutBurstVel, float& OutStruggleTime);

	// ---- light-tube shatter (P5) ----
	// Glass shatters when impact force beats the threshold (60 N default — a firm
	// swing, not a tap). Returns true when it shatters; CutDamage/BleedRisk are 0
	// when it doesn't. ImpactVel is m/s (native units). Mirrors bannon_weapon.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool LightTubeImpact(float ImpactVelMs, float MassKg, float ThresholdN,
	                            float& OutCutDamage, float& OutBleedRisk);

	// ---- dive height tiers (P6) ----
	// A dive's damage comes from the FALL (sqrt(2gh)) — deliberately NOT capped
	// at MAX_BODY_VEL, or a balcony dive would hit like a top-rope splash.
	// Height is cm (UE units). Mirrors bannon_strike.h.
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static float DiveDamage(float DiveHeightCm, float MassKg);
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static EBannonDiveTier DiveTier(float DiveHeightCm);

	// ---- rope contact (P6) ----
	// What happens when a body runs into a side's ropes. Returns true when the
	// body rebounds (normal/barbed); false when it falls out (no ropes) or the
	// tubes give way (light tube). ApproachVel is m/s (native units).
	// Mirrors bannon_arena.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool RopeContact(EBannonRingSideKind SideKind, float ApproachVelMs, float MassKg,
	                        float& OutDamage, float& OutBleedRisk, bool& bOutFellOut);

	// ---- ring-layer impact (P6) ----
	// Landing on the deck: mat absorbs, boards sting, wire netting cuts.
	// LayerKind is 0 mat / 1 boards / 2 wire. FallVel is m/s (native units).
	// Returns damage. Mirrors bannon_arena.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static float RingLayerImpact(int32 LayerKind, float FallVelMs, float MassKg, float& OutBleedRisk);

	// ---- rope-break escape step (P6) ----
	// One tick of working free of the ropes: same shape as the corner escape
	// (mash AND stamina set the rate), with the wrap depth as extra distance.
	// Returns true the step the escape completes. Mirrors bannon_grapple.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool RopeEscapeStep(UPARAM(ref) float& Progress, float Mash01, float Stam01, float Dt, float WrapDepth01);

	// ---- pin kickout with fatigue (P9) ----
	// Every escaped pin leaves a mark: Fatigue01 (0..1, +0.25 per escaped pin)
	// eats up to 35% of the next pin's reserve. The crowd variant boosts first,
	// then the fatigue eats the boosted reserve. Mirrors bannon_referee.h /
	// bannon_crowd.h.
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool PinKickoutFatigued(float HpFrac, float StamFrac, float KickTime, float MassDelta,
	                               float Fatigue01, float& OutBurstVel, float& OutStruggleTime);
	UFUNCTION(BlueprintCallable, Category="Bannon|Combat")
	static bool PinKickoutWithCrowdFatigued(float HpFrac, float StamFrac, float KickTime, float MassDelta,
	                                        float Excitement, float Investment, float Fatigue01,
	                                        float& OutBurstVel, float& OutStruggleTime);

	// ---- submission struggle state (P9) ----
	// The hold's state, mirroring the lift model's outcome shape: 0 holding,
	// 1 controlled, 2 struggle, 3 escaped, 4 tapped, 5 stall. The fighter's
	// EBannonSubStruggle is declared in the same order. Mirrors bannon_referee.h.
	UFUNCTION(BlueprintPure, Category="Bannon|Combat")
	static int32 SubmissionStruggleState(float JointRotation, float RotationLimit, float LimbHP,
	                                     float AttackerCrank, float DefenderResist, float DefenderStamina);
};
