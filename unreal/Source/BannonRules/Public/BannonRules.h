// Copyright BANNON.
// BannonRules: Unreal module wrapper around native/include (the shared rule headers).
// Include the specific law header you need (e.g. "bannon_grapple.h"); this header only exposes the
// module interface and a version tag so other modules can assert they are linked to the same laws.
#pragma once

#include "CoreMinimal.h"
#include "Modules/ModuleInterface.h"

namespace BannonRules
{
	/** Bumped whenever the set of native headers compiled by this module changes. */
	static constexpr int32 HeaderSetVersion = 1;

	/** Number of native/include headers this module compiles (one TU each). */
	BANNONRULES_API int32 GetCompiledHeaderCount();
}

class FBannonRulesModule : public IModuleInterface
{
public:
	virtual void StartupModule() override;
	virtual void ShutdownModule() override {}
};
