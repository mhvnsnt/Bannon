// Copyright BANNON.
#include "BannonRules.h"
#include "Modules/ModuleManager.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonRules, Log, All);

namespace BannonRules
{
	// Keep in sync with the files in Private/Rules/ (one per native/include/*.h).
	int32 GetCompiledHeaderCount() { return 17; }
}

void FBannonRulesModule::StartupModule()
{
	UE_LOG(LogBannonRules, Log, TEXT("BannonRules loaded: %d native rule headers compiled (header set v%d)."),
		BannonRules::GetCompiledHeaderCount(), BannonRules::HeaderSetVersion);
}

IMPLEMENT_MODULE(FBannonRulesModule, BannonRules)
