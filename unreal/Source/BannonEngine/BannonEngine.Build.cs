// BANNON high-level wrestling gameplay module.
//
// WHY THIS FILE EXISTS: BannonEngine has 31 source files and, until now, no
// Build.cs and no entry in Bannon.uproject's Modules array — so UnrealBuildTool
// never saw it. Everything it declares was invisible to the engine.
//
// That mattered far more than a missing module usually does, because this module
// owns the ENTIRE Unreal content schema. All four UPrimaryDataAsset classes
// (MovesetLibrary, Entrance, Arena, CreationPart) live here; BannonCore has
// none. With the module unbuilt those asset types do not exist as engine
// classes, so no .uasset could be authored against them. The repository's
// missing content layer is downstream of this file's absence.
//
// Dependencies are deliberately minimal and were derived from actual usage, not
// copied from BannonCore: this module uses only CoreMinimal, Engine/DataAsset,
// GameFramework Actor/Character/CharacterMovementComponent, and the
// USkeletalMesh / UAnimMontage / UStaticMesh types — all of which live in
// Engine.
//
// 2026-11-19 (Lane B): "BannonRules" joins the list. The promotion manager now
// wraps the native world laws (bannon_mdickie_world.h) so the UE game and the web
// build run the same booking numbers. BannonRules exports the native include path
// publicly, so no include path is added here — the dependency alone is enough.
// Nothing else about this module's dependency shape changes.
//
// 2026-11-19 (Lane W3): "UMG" joins the list. The WazaCraft creation screen
// (UBannonWazaCraftScreen, a UUserWidget) lives in this module because the
// creation manager and the part catalog are here — the widget needs UMG's
// UUserWidget type. Slate comes with UMG transitively.

using UnrealBuildTool;

public class BannonEngine : ModuleRules
{
	public BannonEngine(ReadOnlyTargetRules Target) : base(Target)
	{
		PCHUsage = PCHUsageMode.UseExplicitOrSharedPCHs;
		CppStandard = CppStandardVersion.Cpp20;

		PublicDependencyModuleNames.AddRange(new string[] {
			"Core", "CoreUObject", "Engine", "InputCore", "UMG", "BannonRules"
		});
	}
}
