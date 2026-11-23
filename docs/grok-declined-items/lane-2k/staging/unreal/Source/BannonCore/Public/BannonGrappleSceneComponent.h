// Copyright BANNON.
// UBannonGrappleSceneComponent — the PRESENTATION of a grapple.
//
// THE CONTRACT (read this before touching the grapple):
//   * The native GrappleSolver (native/include/bannon_grapple.h) decides
//     the OUTCOME of a grapple — grip tension, leverage, stamina, the
//     botch. It is the physics authority and it stays the authority.
//   * This component only shows it: when the solver commits two wrestlers
//     to a throw, the component starts a Contextual Animation scene that
//     plays both men's montages in sync (entry alignment + the committed
//     throw beats). CAS is the presentation, never the decision.
//   * If the solver breaks the grapple mid-scene (a reversal, a botch),
//     the caller calls EarlyOut: the scene bails and physics resumes.
//     The scene never overrides the solver.
//
// SETUP (on the fighter Blueprint — do NOT modify ABannonFighterCharacter):
//   1. Add this component.
//   2. Add a ContextualAnimSceneActorComponent (every actor in a scene
//      needs one).
//   3. Add a MotionWarpingComponent (only the initiator — the attacker —
//      needs one; it is what aligns the two men).
//   4. In the CAS asset, set the Roles asset with the two role names this
//      component uses (Victim = Primary, Attacker = Secondary) and one
//      AnimSet per move (one montage per role, root motion on).
//
// ROLES: Primary = Victim, Secondary = Attacker — that is the CAS
// convention (the primary role is the actor being interacted with).
// The role names are properties so they can match whatever the Roles
// asset calls them, but the defaults (Victim / Attacker) are the
// convention and the CAS assets should use them.
//
// FIRST-COMPILE NOTE: the exact ContextualAnimation manager function
// names are confirmed against the UE 5.8 plugin headers at first compile
// (Engine/Plugins/Animation/ContextualAnimation/Source/ContextualAnimation/Public/).
// Every engine call lives in ONE fenced section of the .cpp (search for
// "CONFIRM AT FIRST COMPILE") — if the names differ, fix only that
// section. Nothing else in this component touches the plugin.
#pragma once

#include "CoreMinimal.h"
#include "Components/ActorComponent.h"
#include "BannonMoveData.h"
#include "BannonGrappleSceneComponent.generated.h"

class UContextualAnimSceneAsset;
class UContextualAnimSceneActorComponent;

DECLARE_DYNAMIC_MULTICAST_DELEGATE_OneParam(FBannonGrappleSceneStarted, FName, MoveId);
DECLARE_DYNAMIC_MULTICAST_DELEGATE_TwoParams(FBannonGrappleSceneEnded, FName, MoveId, bool, bCompleted);

UCLASS(ClassGroup=(BannonGrapple), meta=(BlueprintSpawnableComponent))
class BANNONCORE_API UBannonGrappleSceneComponent : public UActorComponent
{
	GENERATED_BODY()

public:
	UBannonGrappleSceneComponent();
	virtual void BeginPlay() override;

	/** Start the scene for a move: resolves the move row's
	 * GrappleScenePath to a CAS asset and plays it with Attacker as the
	 * Secondary role and Victim as the Primary role. False when the move
	 * has no scene authored, the scene fails to load, or the caller has
	 * no authority (CAS starts on the server / autonomous proxy only). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	bool StartGrapple(AActor* Attacker, AActor* Victim, const FBannonMoveRow& MoveRow);

	/** Start a scene asset directly (same role layout as StartGrapple). */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	bool StartGrappleWithScene(AActor* Attacker, AActor* Victim, UContextualAnimSceneAsset* SceneAsset, FName MoveId);

	/** Bail out of the active scene (the solver broke the grapple
	 * mid-scene). Physics resumes from the current pose. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	void EarlyOut();

	/** The scene's montage finished. Called by the montage-end notify /
	 * the ability that owns the move (bCompleted = the throw played out;
	 * false = it was cut short). The wrapper does not guess the end —
	 * the move's owner reports it. A later pass can bind the scene actor
	 * component's own delegates once their 5.8 signatures are confirmed. */
	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	void NotifySceneEnded(bool bCompleted);

	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	bool IsSceneActive() const { return bSceneActive; }

	UFUNCTION(BlueprintCallable, Category="Bannon|Grapple")
	FName GetActiveMoveId() const { return ActiveMoveId; }

	/** The Primary role name (the victim). Must match the Roles asset. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Grapple")
	FName PrimaryRoleName = FName(TEXT("Victim"));

	/** The Secondary role name (the attacker). Must match the Roles asset. */
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Grapple")
	FName SecondaryRoleName = FName(TEXT("Attacker"));

	UPROPERTY(BlueprintAssignable, Category="Bannon|Grapple")
	FBannonGrappleSceneStarted OnGrappleSceneStarted;

	UPROPERTY(BlueprintAssignable, Category="Bannon|Grapple")
	FBannonGrappleSceneEnded OnGrappleSceneEnded;

private:
	UPROPERTY()
	TObjectPtr<UContextualAnimSceneActorComponent> SceneActorComponent;

	UPROPERTY()
	TObjectPtr<UContextualAnimSceneAsset> ActiveScene;

	FName ActiveMoveId;
	bool bSceneActive = false;
};
