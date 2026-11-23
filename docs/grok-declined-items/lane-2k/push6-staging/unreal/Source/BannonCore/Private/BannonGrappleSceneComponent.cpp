// Copyright BANNON.
#include "BannonGrappleSceneComponent.h"

// =========================================================================
// CONFIRM AT FIRST COMPILE — the ContextualAnimation plugin API.
// The names below are the documented 5.3–5.8 API (vorixo.github.io/
// devtricks/contextual-anim/ + the UE forum thread 2852332, both
// SEARCH-VERIFIED 2026-11-19). They must be checked against the UE 5.8
// plugin headers at first compile:
//   Engine/Plugins/Animation/ContextualAnimation/Source/ContextualAnimation/Public/
// If a name differs, fix ONLY this section (the two calls in
// StartSceneInternal / EarlyOutInternal). Nothing else in this file
// touches the plugin.
// =========================================================================
#include "ContextualAnimManager.h"
#include "ContextualAnimSceneActorComponent.h"
#include "ContextualAnimSceneAsset.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonGrappleScene, Log, All);

namespace
{
	// --- The two engine calls, isolated. ---
	bool StartSceneInternal(UWorld* World, UContextualAnimSceneAsset* SceneAsset,
		FName PrimaryRole, AActor* PrimaryActor, FName SecondaryRole, AActor* SecondaryActor)
	{
		UContextualAnimManager* Manager = UContextualAnimManager::Get(World);
		if (!Manager)
		{
			return false;
		}
		FContextualAnimSceneBindings Bindings;
		FContextualAnimSceneBinding Primary;
		Primary.Role = PrimaryRole;
		Primary.Actor = PrimaryActor;
		Bindings.Bindings.Add(Primary);
		FContextualAnimSceneBinding Secondary;
		Secondary.Role = SecondaryRole;
		Secondary.Actor = SecondaryActor;
		Bindings.Bindings.Add(Secondary);
		return Manager->TryStartContextualAnimScene(SceneAsset, Bindings);
	}

	void EarlyOutInternal(UContextualAnimSceneActorComponent* SceneActorComponent)
	{
		if (SceneActorComponent)
		{
			SceneActorComponent->EarlyOutContextualAnimScene();
		}
	}
}

UBannonGrappleSceneComponent::UBannonGrappleSceneComponent()
{
	PrimaryComponentTick.bCanEverTick = false;
}

void UBannonGrappleSceneComponent::BeginPlay()
{
	Super::BeginPlay();
	SceneActorComponent = GetOwner()
		? GetOwner()->FindComponentByClass<UContextualAnimSceneActorComponent>()
		: nullptr;
	if (!SceneActorComponent)
	{
		UE_LOG(LogBannonGrappleScene, Warning,
			TEXT("GrappleSceneComponent on %s has no ContextualAnimSceneActorComponent — add one to the fighter BP (see the header)."),
			GetOwner() ? *GetOwner()->GetName() : TEXT("<no owner>"));
	}
}

bool UBannonGrappleSceneComponent::StartGrapple(AActor* Attacker, AActor* Victim, const FBannonMoveRow& MoveRow)
{
	if (MoveRow.GrappleScenePath.IsEmpty())
	{
		// No scene authored for this move yet — the grapple still plays,
		// through physics alone. Not an error.
		return false;
	}
	UContextualAnimSceneAsset* SceneAsset = LoadObject<UContextualAnimSceneAsset>(
		nullptr, *MoveRow.GrappleScenePath);
	if (!SceneAsset)
	{
		UE_LOG(LogBannonGrappleScene, Warning,
			TEXT("StartGrapple: scene path %s for move %s did not load."),
			*MoveRow.GrappleScenePath, *MoveRow.MoveID.ToString());
		return false;
	}
	return StartGrappleWithScene(Attacker, Victim, SceneAsset, MoveRow.MoveID);
}

bool UBannonGrappleSceneComponent::StartGrappleWithScene(AActor* Attacker, AActor* Victim,
	UContextualAnimSceneAsset* SceneAsset, FName MoveId)
{
	if (!Attacker || !Victim || !SceneAsset)
	{
		return false;
	}
	if (bSceneActive)
	{
		UE_LOG(LogBannonGrappleScene, Warning,
			TEXT("StartGrappleWithScene: a scene (%s) is already active — EarlyOut first."),
			*ActiveMoveId.ToString());
		return false;
	}
	// CAS starts on the server / autonomous proxy only (no prediction).
	// In single-player the local player has authority, so this passes.
	if (GetOwner() && !GetOwner()->HasAuthority())
	{
		UE_LOG(LogBannonGrappleScene, Warning,
			TEXT("StartGrappleWithScene: no authority — CAS starts on the server only."));
		return false;
	}
	// Primary = Victim, Secondary = Attacker (the CAS convention).
	if (!StartSceneInternal(GetWorld(), SceneAsset, PrimaryRoleName, Victim, SecondaryRoleName, Attacker))
	{
		UE_LOG(LogBannonGrappleScene, Warning,
			TEXT("StartGrappleWithScene: the scene for move %s did not start (selection criteria? out of range?)."),
			*MoveId.ToString());
		return false;
	}
	ActiveScene = SceneAsset;
	ActiveMoveId = MoveId;
	bSceneActive = true;
	OnGrappleSceneStarted.Broadcast(MoveId);
	return true;
}

void UBannonGrappleSceneComponent::EarlyOut()
{
	if (!bSceneActive)
	{
		return;
	}
	EarlyOutInternal(SceneActorComponent);
	const FName MoveId = ActiveMoveId;
	ActiveScene = nullptr;
	ActiveMoveId = NAME_None;
	bSceneActive = false;
	OnGrappleSceneEnded.Broadcast(MoveId, false);
}

void UBannonGrappleSceneComponent::NotifySceneEnded(bool bCompleted)
{
	if (!bSceneActive)
	{
		return;
	}
	const FName MoveId = ActiveMoveId;
	ActiveScene = nullptr;
	ActiveMoveId = NAME_None;
	bSceneActive = false;
	OnGrappleSceneEnded.Broadcast(MoveId, bCompleted);
}
