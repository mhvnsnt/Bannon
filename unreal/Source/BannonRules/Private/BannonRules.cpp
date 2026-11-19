// Copyright BANNON.
#include "BannonRules.h"
#include "Modules/ModuleManager.h"

DEFINE_LOG_CATEGORY_STATIC(LogBannonRules, Log, All);

namespace BannonRules
{
	// Keep in sync with the files in Private/Rules/ (one per native/include/*.h).
	// 21 = 15 base + 2 MDickie lane (mdickie_world, cpu_logic) + 4 north-star lane (crowd, flow, shotcaller, turnbuckle).
	int32 GetCompiledHeaderCount() { return 21; }
}

void FBannonRulesModule::StartupModule()
{
	UE_LOG(LogBannonRules, Log, TEXT("BannonRules loaded: %d native rule headers compiled (header set v%d)."),
		BannonRules::GetCompiledHeaderCount(), BannonRules::HeaderSetVersion);
}

IMPLEMENT_MODULE(FBannonRulesModule, BannonRules)
