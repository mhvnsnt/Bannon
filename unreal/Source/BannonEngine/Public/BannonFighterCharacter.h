// Copyright BANNON.
#pragma once
#include "CoreMinimal.h"
#include "GameFramework/Character.h"
#include "BannonTauntManager.h"
#include "BannonPoseAuthorityComponent.h"
#include "BannonMDickieBases.h"
#include "BannonFighterCharacter.generated.h"

UCLASS()
class BANNONENGINE_API ABannonFighterCharacter : public ACharacter
{
    GENERATED_BODY()
public:
    ABannonFighterCharacter();

    // Roster key (BANNON, VAIN_ABEL, ...) — the same key the promotion manager,
    // the web build and MDICKIE_MAP use. NEVER a real-wrestler name.
    // Required for booking (BookMatchOnCard refuses a fighter without one).
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Identity")
    FName CharacterID;

    // Archetype key (Powerhouse, Technician, ...) — drives the base-body
    // fallback when no named override matches this CharacterID.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Identity")
    FName Archetype;

    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Identity")
    bool bIsFemale = false;

    // The MDickie base-body library that resolves CharacterID -> base mesh.
    // Assigned by the match setup; created from the built-in table when null.
    UPROPERTY(EditAnywhere, BlueprintReadWrite, Category="Bannon|Identity")
    UBannonMDickieBaseLibrary* BaseLibrary = nullptr;

    // The base body this fighter resolved to at spawn (None when the library
    // had no match — the procedural body stands in).
    UPROPERTY(BlueprintReadOnly, Category="Bannon|Identity")
    EMBannonBaseBody BaseBody = EMBannonBaseBody::None;

    UPROPERTY(VisibleAnywhere, BlueprintReadOnly, Category="Bannon|Pose")
    TObjectPtr<UBannonPoseAuthorityComponent> PoseAuthority;

    UPROPERTY() UBannonTauntManager* TauntManager;

    UPROPERTY(BlueprintReadWrite, Category="Bannon|Visual") float HeadCutAlpha;
    UPROPERTY(BlueprintReadWrite, Category="Bannon|Visual") float TorsoBruiseAlpha;
    UFUNCTION(BlueprintCallable, Category="Bannon|Visual") void RefreshDamageMaterials();
    UFUNCTION(BlueprintCallable, Category="Bannon|Taunt") void TriggerTaunt(FName TauntID);

protected:
    // Resolve the base mesh at spawn: CharacterID -> base body -> mesh. A null
    // mesh means the Steam extraction hasn't landed yet — the procedural body
    // stays, and the spawn is still a success (never a broken load).
    virtual void BeginPlay() override;
};
