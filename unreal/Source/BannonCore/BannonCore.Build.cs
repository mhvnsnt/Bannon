// BANNON native game module. Depends on Chaos + PhysicsControl (the ragdoll/control layer), ControlRig (the
// retarget), and adds ../../../native/include so the SAME header-only combat/physics laws the web
// engine runs (bannon_core/rig/strike/grapple/weapon/referee/universe/anim_bridge .h) compile here.

using UnrealBuildTool;
using System.IO;

public class BannonCore : ModuleRules
{
	public BannonCore(ReadOnlyTargetRules Target) : base(Target)
	{
		PCHUsage = PCHUsageMode.UseExplicitOrSharedPCHs;
		CppStandard = CppStandardVersion.Cpp20;

		PublicDependencyModuleNames.AddRange(new string[] {
			"Core", "CoreUObject", "Engine", "InputCore", "EnhancedInput",
			"Chaos", "ChaosCore", "PhysicsCore", "UMG", "Slate", "SlateCore",
			"Json", "JsonUtilities", "BannonEngine",
			// W5: the Shot Caller GAS ability (BannonShotCallerAbility) is a real
			// UGameplayAbility whose public header includes GAS types, so the
			// GameplayAbilities dependency is public. The plugin itself was already
			// enabled in Bannon.uproject; this is the module dep that was missing.
			"GameplayAbilities", "GameplayTags", "GameplayTasks",
			// native/include rule headers as a real UE module (see BannonRules.Build.cs)
			"BannonRules"
		});

		PrivateDependencyModuleNames.AddRange(new string[] {
			"ControlRig", "RigVM", "AnimGraphRuntime", "PhysicsControl",
			// Lane A: the grapple presentation layer (UBannonGrappleSceneComponent)
			// drives two-actor scenes through ContextualAnimation; MotionWarping
			// is what aligns the actors (ContextualAnimation requires it).
			"ContextualAnimation", "MotionWarping"
		});

		// THE BRIDGE: the engine-agnostic laws live in the repo's native/ core (one source of truth
		// for both the Three.js build and this one). Header-only, so just add the include path.
		string NativeInclude = Path.GetFullPath(Path.Combine(ModuleDirectory, "..", "..", "..", "native", "include"));
		PublicIncludePaths.Add(NativeInclude);

		// External Open Source Integration: JoltPhysics
		string JoltInclude = Path.GetFullPath(Path.Combine(ModuleDirectory, "..", "..", "ThirdParty", "JoltPhysics"));
		PublicIncludePaths.Add(JoltInclude);

		// External Open Source Integration: GGPO (Rollback Netcode for Fighting Games)
		string GGPOInclude = Path.GetFullPath(Path.Combine(ModuleDirectory, "..", "..", "ThirdParty", "GGPO", "src", "include"));
		PublicIncludePaths.Add(GGPOInclude);

		// External Open Source Integration: llama.cpp (Edge AI Inference)
		string LlamaInclude = Path.GetFullPath(Path.Combine(ModuleDirectory, "..", "..", "ThirdParty", "llama.cpp", "include"));
		PublicIncludePaths.Add(LlamaInclude);
	}
}
