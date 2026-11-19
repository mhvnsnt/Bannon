# Bannon UE 5.8 + Lyra mobile migration: Phase 1 progress

Plan: "Bannon to Unreal Engine 5 + Lyra: mobile migration plan" (Grok Bot page, 2026-11-19).
Phase 1 goal: compile the Unreal project, hook up controls, and build one real-scale ring map.

Status as of 2026-11-19: **source-side work done; engine compile, ring map and screenshot not done yet.**
No Unreal Editor is installed on the agent box, and Epic's Linux build needs a signed-in Epic account
(see "Engine availability" below). UNKNOWN is not PASS: nothing in this PR has been compiled by UBT yet.

## What this PR changed

| Item | Change | Files |
| --- | --- | --- |
| 5.8 version mismatch | Merged the `upgrade/ue5.8` branch (PR #43) with a merge commit: `EngineAssociation` 5.3 -> 5.8 to match `Bannon.Target.cs` / `BannonEditor.Target.cs` (`BuildSettingsVersion.V7`, `EngineIncludeOrderVersion.Unreal5_8`), plus the PhysicsControl plugin and module dependency. | `unreal/Bannon.uproject`, `unreal/Source/BannonCore/BannonCore.Build.cs`, `unreal/README.md` |
| ChaosVehicles | Removed `ChaosVehicles` from BannonCore's `AdditionalDependencies` in the .uproject. Searched `unreal/` and `native/include` for `ChaosVehicle`, `WheeledVehicle` and `ChaosVehicleMovement`: the .uproject line was the only reference. No Build.cs listed it and the ChaosVehiclesPlugin was never enabled. | `unreal/Bannon.uproject` |
| Enhanced Input | `ABannonPlayerController` (Lyra-style: input actions bound with a payload, mapping contexts pushed through `UEnhancedInputLocalPlayerSubsystem`). `ABannonGameMode` now sets it as `PlayerControllerClass`. The `EnhancedInput` plugin is enabled explicitly, and `Config/DefaultInput.ini` sets the Enhanced Input player-input and component classes. | `Source/BannonCore/Public/BannonPlayerController.h`, `Private/BannonPlayerController.cpp`, `BannonGameMode.{h,cpp}`, `Config/DefaultInput.ini` |
| BannonRules module | New UBT module that compiles every `native/include/*.h` header as-is, with one TU per header in `Private/Rules/` and unity builds off, because `bannon_core.h` and `bannon_math.h` both define `bannon::Vec3/Quat`. It exports `native/include` publicly. BannonCore depends on it and still has its original include path, so nothing breaks. Both targets list it. | `unreal/Source/BannonRules/**`, `Bannon.Target.cs`, `BannonEditor.Target.cs`, `BannonCore.Build.cs` |
| Stray web build | Moved `Source/BannonCore/merged_BANNON_v150.html` (2,068,344 bytes) to `unreal/Legacy/web_build_snapshot/` with `git mv`, without deleting it. UBT scans `Source/`, so the HTML no longer sits inside a C++ module folder. | `unreal/Legacy/web_build_snapshot/merged_BANNON_v150.html` |
| Android target SDK | `TargetSDKVersion` 33 -> 35. UE 5.7/5.8 compile against SDK 35, and Epic recommends 35. | `unreal/Config/DefaultEngine.ini` |

Nothing was deleted. The one rename is the HTML move.

### Control layout (ABannonPlayerController)

Built in C++ at runtime, so it works before any `.uasset` exists. Authored assets can replace the
contexts later through the `DefaultMappingContextAsset` / `CarryMappingContextAsset` config properties.

| Action | Gamepad | Keyboard | Context |
| --- | --- | --- | --- |
| Move | Left stick | WASD | IMC_Bannon_Default (priority 0) |
| Run | Left trigger; also drag-to-sprint at stick magnitude >= `RunStickThreshold` (0.9) | Left Shift | Default |
| Strike (light) | X (face left) | J | Default |
| Strike (heavy) | A (face bottom) | K | Default |
| Grapple | B (face right) | L | Default |
| Dodge / Reversal | Y (face top) | I, Space | Default |
| Release: Slam | A | K | IMC_Bannon_Carry (priority 1) |
| Release: Drop | B | L | Carry |
| Release: Throw | X | J | Carry |
| Release: Toss | Y | I | Carry |

Call `SetCarryContextActive(true)` when a lift or carry starts and `false` when it ends. The carry context has the
higher priority and its actions consume input, so the same face buttons release the opponent instead
of striking. Every button press and release is broadcast on `OnBannonInputAction(Action, bPressed)`.
The face-button roles come from `docs/controls_and_mechanics_spec.md`: X light, A heavy, B grapple, Y reverse/dodge.
The release matrix is the web build's A=Slam / B=Drop / X=Throw / Y=Toss.

### How it was checked without an engine

- Every Enhanced Input API used was checked against the owner's engine fork `mhvnsnt/UnrealEngine@release`
  (`Engine/Build/Build.version` = 5.8.2). The checked APIs are `UInputMappingContext::MapKey` (still public in 5.8, while the old
  `Mappings` array is deprecated since 5.7), `FEnhancedActionKeyMapping::Modifiers`,
  `UInputModifierNegate` / `UInputModifierSwizzleAxis` (MinimalAPI), `UInputAction::ValueType` (public),
  `UEnhancedInputComponent::BindAction` with payload vars, and `UEnhancedInputLocalPlayerSubsystem::AddMappingContext` / `RemoveMappingContext`.
  The PhysicsControl plugin exists in 5.8 at `Engine/Plugins/Animation/PhysicsControl`.
- `native/include` headers: each was compiled standalone with clang 21 (zig c++), `-std=c++20 -Wall -Wshadow`.
  All 15 compile with zero warnings once `<algorithm>` is available. **Finding:** `bannon_rig.h` uses
  `std::min/std::max` without including `<algorithm>`. Alone it fails, and so do `bannon_grapple.h`, `bannon_jolt.h`,
  `bannon_persona.h` and `bannon_strike.h`, which include it. The BannonRules wrappers include `<algorithm>` first,
  so the header stays untouched. The 15 wrapper TUs were then compiled with a stub `CoreMinimal.h` and all passed (15/15).
- `bannon_jolt.h` only uses Jolt under `BANNON_USE_JOLT`, which is not defined, so Jolt is not needed in Phase 1.
- **Not verified:** a real UBT/UHT build. The `ABannonPlayerController` code has not been through UHT or a
  compiler with engine headers. Expect possible small fixes on first build.

## Engine availability (Step A)

- **On the box:** no UnrealEditor binary anywhere (searched `/workspace`, `/opt`, `/home/box`, the whole root fs).
  `/workspace/unreal/Lyra-5.3-UE-only` (3.7 GB) is the Lyra sample project only, with no engine.
- **Epic prebuilt Linux build:** https://www.unrealengine.com/linux (also `/en-US/linux`). It requires a signed-in
  Epic account and the EULA. The page returns HTTP 403 without a login, so there is no direct anonymous URL.
  File name pattern: `Linux_Unreal_Engine_5.8.x.zip`.
  Size: Epic's page says "~60 GB free disk space". Third-party reports put the zips at about 20-30 GB
  (5.6.1 was about 30 GB), and the extracted install at about 60 GB.
- **Disk math for this box:** 84 GB free, with a 15 GB floor, leaves 69 GB usable. The zip (about 30 GB) plus the extracted
  install (about 60 GB) needs about 90 GB at peak. **That does not fit** unless the zip is streamed or extracted
  on another volume. Once extracted (about 60 GB), it would leave about 24 GB free, which is tight for shader/DDC caches.
- **Source build** from `mhvnsnt/UnrealEngine` (5.8.2): commonly reported at well over 100 GB for a source build with
  dependencies. That does not fit on this box.
- **Android toolchain for UE 5.8** (Epic "Android Development Requirements"): Android Studio Koala 2024.1.2 Patch 1,
  SDK 35 (min 34 to compile), Build-Tools 35.0.1, NDK **r27c**, OpenJDK 21.0.3 (Android Studio's bundled JDK),
  min install SDK 26. Turnkey (`Platforms > Android`) installs these. Google Play has required target API 36 for
  new apps and updates since 2026-08-31, so the project's `TargetSDKVersion` must go to 36 before a Play upload.

## Real ring size (for the ring map, Step C)

| Dimension | Value | Source |
| --- | --- | --- |
| Inside the ropes | 20 ft x 20 ft = **6.10 m** (half-extent 304.8 cm) | WWE.com "Deconstructing the origins of WWE's ring" (built by Carpenter at a standard 20 x 20 ft); Wikipedia "Wrestling ring" (WWE/AEW/ROH 20 ft) |
| Apron outside ropes | 1 ft (30.5 cm), so the overall deck is 22 ft (6.71 m) | dimensions.com "Professional Wrestling Ring" |
| Mat height off floor | 40 in (101.6 cm) | dimensions.com; measuringstuff.com |
| Top rope off floor | 8 ft (243.8 cm), about 142 cm above the mat | dimensions.com |
| Rope spacing | 18 in (45.7 cm) | dimensions.com |
| Post diameter / rope thickness | 6 in (15.2 cm) / 1-1.5 in | dimensions.com |

**Scale finding:** `ABannonArena::RingHalfExtent` defaults to 350 cm (a 7.0 m ring), `RopeHeight` to 120 cm, and the
native `bannon_arena.h` uses `halfSize = 3.0` m. Real WWE values are a 304.8 cm half-extent and about 142 cm from the mat to the top rope.
These defaults were **not changed** in this PR, so the web build keeps behaving the same. The ring map should use the real
values, and the native default should be updated in its own PR with a web-build parity check.

## Next steps (in order)

1. Get an engine. Either the owner downloads `Linux_Unreal_Engine_5.8.x.zip` (Epic login) onto a machine with 90+ GB
   free, or the build runs on the owner's PC or a cloud machine with UE 5.8 installed.
2. Run `GenerateProjectFiles` and build `BannonEditor` (Development). Fix any UHT or compile errors in the 330+ existing
   BannonCore files. They have never been through UBT.
3. Build `/Game/Maps/Ring_WWE20` at the real dimensions above. Place `ABannonArena` with a half-extent of 304.8 cm and set the
   rope heights to about 46/91/137 cm above the mat on a 101.6 cm deck. Save an editor and PIE screenshot under `ue_proof/`.
4. Add the mobile touch layout (virtual joystick plus an A/B/X/Y cluster) as UMG, feeding the same input actions.
5. Package Android (arm64, Vulkan) through Turnkey with NDK r27c.

Owner-requested integration work that this agent is not doing itself is tracked in
[`HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md`](../../HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md).
