// BANNON rules module: the engine-agnostic native/include/*.h headers (the same combat/physics laws
// the web build and native/ ctest run) compiled inside Unreal as a real UBT module.
//
// The headers are compiled AS-IS: nothing under native/include is copied or edited. Each header gets
// its own translation unit in Private/Rules/ because two of them define alternative math types
// (bannon_core.h and bannon_math.h both declare bannon::Vec3/Quat) and must never share a TU. Unity
// builds are therefore disabled for this module only.
//
// Other modules get the laws by depending on "BannonRules"; the include path is exported publicly,
// so `#include "bannon_grapple.h"` works from BannonCore / BannonEngine with no extra setup.

using UnrealBuildTool;
using System.IO;

public class BannonRules : ModuleRules
{
	public BannonRules(ReadOnlyTargetRules Target) : base(Target)
	{
		PCHUsage = PCHUsageMode.UseExplicitOrSharedPCHs;
		CppStandard = CppStandardVersion.Cpp20;
		bUseUnity = false;

		PublicDependencyModuleNames.AddRange(new string[] { "Core" });

		// unreal/Source/BannonRules -> ../../../native/include
		string NativeInclude = Path.GetFullPath(Path.Combine(ModuleDirectory, "..", "..", "..", "native", "include"));
		PublicIncludePaths.Add(NativeInclude);

		// bannon_jolt.h only pulls in Jolt when BANNON_USE_JOLT is defined. Jolt is not linked in
		// Phase 1, so the define is left unset and the header compiles its rig/arena path only.
	}
}
