// AI ORIENTATION BLOCK v114
#pragma once
#include "CoreMinimal.h"
#include "BannonMoveData.h"   // FBannonMovesetSlotDef (BannonEngine). "BannonMovesetLibrary.h" / FMovesetSlot never existed.
#include "BannonMDickieParser.generated.h"

UCLASS(BlueprintType)
class BANNONCORE_API UBannonMDickieParser : public UObject {
    GENERATED_BODY()
public:
    // STUB — returns an empty list; the working MDickie import lives in the web pipeline (tools/, assets/).
    // Parses MDickie Unity asset exports and remaps 2D/3D bone rotations to the Bannon UE5 skeleton.
    UFUNCTION(BlueprintCallable, Category = "Bannon|MDickie")
    static TArray<FBannonMovesetSlotDef> ParseMDickieAssets(const FString& DirectoryPath);
};
