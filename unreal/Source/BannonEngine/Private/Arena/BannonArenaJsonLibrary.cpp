// Copyright BANNON.
#include "Arena/BannonArenaJsonLibrary.h"
#include "JsonObjectConverter.h"
#include "Misc/FileHelper.h"
#include "Misc/Paths.h"
#include "HAL/FileManager.h"

FString UBannonArenaJsonLibrary::GetArenaDataDir()
{
	return FPaths::Combine(FPaths::ProjectContentDir(), TEXT("Data"), TEXT("Arenas"));
}

TArray<FString> UBannonArenaJsonLibrary::ListArenaFiles()
{
	TArray<FString> Names;
	const FString Dir = GetArenaDataDir();
	IFileManager::Get().FindFiles(Names, *FPaths::Combine(Dir, TEXT("*.json")), /*Files*/ true, /*Dirs*/ false);
	TArray<FString> Out;
	for (const FString& N : Names) { if (!N.StartsWith(TEXT("_"))) { Out.Add(FPaths::Combine(Dir, N)); } }   // _index.json is not an arena
	Out.Sort();
	return Out;
}

bool UBannonArenaJsonLibrary::ParseArenaJson(const FString& JsonText, FBannonArenaSpec& OutSpec, FString& OutError)
{
	OutSpec = FBannonArenaSpec();
	// CheckFlags 0 / SkipFlags 0: every UPROPERTY is importable; unknown JSON keys are ignored, so
	// documentation-only keys in the files ("_comment", "_sources") are harmless.
	if (!FJsonObjectConverter::JsonObjectStringToUStruct(JsonText, &OutSpec, 0, 0))
	{
		OutError = TEXT("JSON did not parse into FBannonArenaSpec");
		return false;
	}
	if (OutSpec.ArenaId.IsNone())
	{
		OutError = TEXT("arenaId missing");
		return false;
	}
	return true;
}

bool UBannonArenaJsonLibrary::LoadArenaFile(const FString& FilePath, FBannonArenaSpec& OutSpec, FString& OutError)
{
	FString Text;
	if (!FFileHelper::LoadFileToString(Text, *FilePath))
	{
		OutError = FString::Printf(TEXT("cannot read %s"), *FilePath);
		return false;
	}
	return ParseArenaJson(Text, OutSpec, OutError);
}

bool UBannonArenaJsonLibrary::SaveArenaFile(const FString& FilePath, const FBannonArenaSpec& Spec, FString& OutError)
{
	FString Text;
	if (!FJsonObjectConverter::UStructToJsonObjectString(Spec, Text, 0, 0))
	{
		OutError = TEXT("serialize failed");
		return false;
	}
	if (!FFileHelper::SaveStringToFile(Text, *FilePath, FFileHelper::EEncodingOptions::ForceUTF8WithoutBOM))
	{
		OutError = FString::Printf(TEXT("cannot write %s"), *FilePath);
		return false;
	}
	return true;
}

UBannonArenaDefinition* UBannonArenaJsonLibrary::CreateDefinitionFromFile(UObject* Outer, const FString& FilePath, FString& OutError)
{
	FBannonArenaSpec Spec;
	if (!LoadArenaFile(FilePath, Spec, OutError)) { return nullptr; }
	UBannonArenaDefinition* Def = NewObject<UBannonArenaDefinition>(Outer ? Outer : GetTransientPackage());
	Def->Spec = MoveTemp(Spec);
	Def->SourceJson = FilePath;
	return Def;
}
