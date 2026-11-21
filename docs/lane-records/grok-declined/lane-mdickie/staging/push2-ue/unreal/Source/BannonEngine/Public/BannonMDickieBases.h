// Copyright BANNON.
// MDickie base-body library: the UE side of the attire-base layer.
//
// The 9 shared base bodies (docs/MDICKIE_BASES.md) + REFEREE, wired to load when
// the Wrestling Empire Steam files land (app 1620340 — GATED, see
// docs/MDICKIE_STEAM_EXTRACTION.md). Until the meshes are extracted and imported,
// every load call returns null and the caller falls back to the procedural body —
// the option is safe to ship before the assets land, exactly like the web build.
//
// The named overrides and the archetype/gender fallback below are the web build's
// MDICKIE_MAP + mdickieBaseFor (BANNON_v150.html) carried over verbatim as DATA
// (Bannon canon character keys, never real-wrestler names), so the UE game and
// the web build resolve the same fighter to the same base.
#pragma once
#include "CoreMinimal.h"
#include "BannonCreationPartAsset.h"
#include "BannonMDickieBases.generated.h"

// One base body: where its mesh will live, where it comes from, what stands in
// until the Steam extraction lands.
USTRUCT(BlueprintType)
struct FBannonBaseBodyEntry
{
	GENERATED_BODY()
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") EMBannonBaseBody BaseBody = EMBannonBaseBody::None;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FName BaseKey;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FString DisplayName;
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FString Archetype;
	// UE content path once imported, e.g. /Game/MDICKIE/Bases/SKM_Monster.Monster
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FString ExpectedMeshPath;
	// Repo path of the extracted source GLB, e.g. assets/models/mdickie_bases/MONSTER.glb
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FString SourceGLB;
	// In-repo stand-in GLB used by the web build until the real base lands (may be empty: MONSTER has none).
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") FString FallbackGLB;
	// The creation-part asset for this base, once authored against the imported mesh.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase") TSoftObjectPtr<UCreationPartAsset> PartAsset;
};

UCLASS()
class BANNONENGINE_API UBannonMDickieBaseLibrary : public UObject
{
	GENERATED_BODY()
public:
	// The built-in table (9 bases + REFEREE). Editable in the editor; the
	// built-in entries are the default when nothing is configured.
	UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|MDickieBase")
	TArray<FBannonBaseBodyEntry> Bases;

	UBannonMDickieBaseLibrary();

	// The built-in table, independent of any configured instance.
	UFUNCTION(BlueprintCallable, Category="Bannon|MDickieBase")
	static TArray<FBannonBaseBodyEntry> GetDefaultBases();

	// Resolve a fighter to a base body: named override first, then archetype +
	// gender fallback (the web build's mdickieBaseFor, same rules).
	UFUNCTION(BlueprintCallable, Category="Bannon|MDickieBase")
	EMBannonBaseBody ResolveBaseForCharacter(FName CharacterID, FName Archetype, bool bIsFemale) const;

	// The entry for a base body, if one is configured.
	UFUNCTION(BlueprintCallable, Category="Bannon|MDickieBase")
	bool FindBaseEntry(EMBannonBaseBody BaseBody, UPARAM(ref) FBannonBaseBodyEntry& OutEntry) const;

	// True when the base's mesh is actually importable right now (its part asset
	// resolves to a loaded mesh). False until the Steam extraction lands.
	UFUNCTION(BlueprintCallable, Category="Bannon|MDickieBase")
	bool IsBaseMeshAvailable(EMBannonBaseBody BaseBody) const;

	// Load the base body mesh, or null when it hasn't landed yet. The caller
	// falls back to the procedural body on null — never a broken load.
	UFUNCTION(BlueprintCallable, Category="Bannon|MDickieBase")
	USkeletalMesh* LoadBaseMesh(EMBannonBaseBody BaseBody) const;
};
