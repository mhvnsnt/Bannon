// Copyright BANNON.
#include "BannonGrappleSceneComponent.h"

// =========================================================================
// THE ContextualAnimation PLUGIN API — VERIFIED against the UE 5.8.2 release
// headers (2026-11-21; scripts/verify_ue_api.sh + scripts/verify_ue_includes.cjs,
// sparse checkout of mhvnsnt/unrealengine). The plugin lives at
//   Engine/Plugins/Experimental/Animation/ContextualAnimation/   (EXPERIMENTAL)
// The first version of this section was "search-verified" from blog posts
// about an older engine: it included ContextualAnimManager.h and called
// UContextualAnimManager::Get / TryStartContextualAnimScene, none of which
// exist in 5.8.2, and filled FContextualAnimSceneBindings by hand, whose
// storage is private. It could never have compiled. Web search is not
// verification — the headers are.
// Nothing else in this file touches the plugin.
// =========================================================================
#include "ContextualAnimSceneActorComponent.h"
#include "ContextualAnimSceneAsset.h"
#include "ContextualAnimTypes.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonGrappleScene, Log, All);

namespace
{
	// --- The two engine calls, isolated. ---
	// 5.8.2 has no scene manager. Bindings come from the static factory (role name -> actor context),
	// and the scene starts through a UContextualAnimSceneActorComponent whose OWNER IS IN the bindings.
	bool StartSceneInternal(UContextualAnimSceneActorComponent* StartingComponent, UContextualAnimSceneAsset* SceneAsset,
		FName PrimaryRole, AActor* PrimaryActor, FName SecondaryRole, AActor* SecondaryActor)
	{
		if (!StartingComponent || !SceneAsset || !PrimaryActor || !SecondaryActor)
		{
			return false;
		}
		const AActor* Owner = StartingComponent->GetOwner();
		if (Owner != PrimaryActor && Owner != SecondaryActor)
		{
			UE_LOG(LogBannonGrappleScene, Warning,
				TEXT("StartSceneInternal: the starting component's owner must be one of the two bound actors."));
			return false;
		}
		TMap<FName, FContextualAnimSceneBindingContext> Params;
		Params.Add(PrimaryRole, FContextualAnimSceneBindingContext(PrimaryActor));
		Params.Add(SecondaryRole, FContextualAnimSceneBindingContext(SecondaryActor));
		FContextualAnimSceneBindings Bindings;
		if (!FContextualAnimSceneBindings::TryCreateBindings(*SceneAsset, /*SectionIdx=*/0, Params, Bindings))
		{
			return false;   // the scene's selection criteria rejected this pair (range / facing / tags)
		}
		return StartingComponent->StartContextualAnimScene(Bindings);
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
	if (!StartSceneInternal(SceneActorComponent, SceneAsset, PrimaryRoleName, Victim, SecondaryRoleName, Attacker))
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
