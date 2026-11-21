// Copyright BANNON.
// JSON <-> FBannonArenaSpec. The arena JSON files under unreal/Content/Data/Arenas are the source of
// truth for every custom arena until binary .uasset definitions are authored; this library loads them
// at runtime (mobile builds stage the folder via DirectoriesToAlwaysStageAsNonUFS) and the editor uses
// the same calls to (re)import them into UBannonArenaDefinition assets.
#pragma once

#include "CoreMinimal.h"
#include "Kismet/BlueprintFunctionLibrary.h"
#include "Arena/BannonArenaDefinition.h"
#include "BannonArenaJsonLibrary.generated.h"

UCLASS()
class BANNONENGINE_API UBannonArenaJsonLibrary : public UBlueprintFunctionLibrary
{
	GENERATED_BODY()
public:
	// <ProjectContentDir>/Data/Arenas
	UFUNCTION(BlueprintPure, Category="Bannon|Arena") static FString GetArenaDataDir();

	// Every *.json directly in the arena data dir except _index.json (venue shells live in venues/).
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") static TArray<FString> ListArenaFiles();

	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") static bool ParseArenaJson(const FString& JsonText, FBannonArenaSpec& OutSpec, FString& OutError);
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") static bool LoadArenaFile(const FString& FilePath, FBannonArenaSpec& OutSpec, FString& OutError);
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") static bool SaveArenaFile(const FString& FilePath, const FBannonArenaSpec& Spec, FString& OutError);

	// Transient definition object from a JSON file (runtime use; editor import writes a real asset).
	UFUNCTION(BlueprintCallable, Category="Bannon|Arena") static UBannonArenaDefinition* CreateDefinitionFromFile(UObject* Outer, const FString& FilePath, FString& OutError);
};
