# animation_bridge/engine — pulled retarget engine files (lane F)

Pulled 2026-11-21 from `mhvnsnt/Brutal-Fist` (canonical `main` + the
`v10`/`v11`/`v12`/`v10.5` snapshots). The snapshots were diffed against
canonical before pulling: **v10 == v11 == v12** (same 7,909-byte
`retarget.ts`), v10.5 is an intermediate (9,593 bytes), canonical is the
superset (13,788 bytes). Only canonical + v10 uniques were pulled —
v11/v12 add nothing over v10, and v10.5's deltas are subsumed by canonical
+ v10.

License fact: source is `mhvnsnt/Brutal-Fist` (Mars's own org repo); no
separate license file was recorded at fetch. License facts only, per
Mars's 2026-11-21 order that licensing never blocks a pull.

**These files are for the TS/ESM build path (three >= 0.150).** The live
Bannon HTML (Three.js 0.128 global script) uses the dependency-free brick
`tools/bricks-2k26/BANNON_RETARGET.html` instead. The TS front door is
`../bannon-retarget-bridge.ts`.

## Canonical (`engine/`, Brutal-Fist @ main)

| File | Status | Notes |
|---|---|---|
| `BindRelativeMotion.ts` | self-contained | `makeClipBindRelative`: q(t) = q_bind·q_src(0)⁻¹·q_src(t) per track. |
| `ClipRetarget.ts` | self-contained | `retargetClipByRestPose`: correction = dstRest·srcRest⁻¹. Import re-pointed `./BannonRetargetContract`. |
| `BannonRetarget.ts` | self-contained | Bone indexing, rest capture/restore. Import re-pointed `./BannonRetargetContract`. |
| `BannonRetargetContract.ts` | self-contained | Name normalization contract. |
| `neutralizeRootMotion.ts` | self-contained | Strip root position, neutralize hip yaw, relativize root height. |
| `SemanticStateAliases.ts` | self-contained | Semantic-state → clip aliases. |
| `RetargetQA.ts` | self-contained | Retarget QA checks. |
| `RetargetDiagnostics.ts` | self-contained | Retarget diagnostics. |
| `evaluateLoadedRig.ts` | self-contained | Loaded-rig evaluation. |
| `BannonMotionBankPreferred.ts` | self-contained | Semantic-state → clip-file mapping. URLs point at Bannon `main`; the live branch is `muse/web-upgrade`. |
| `BannonClipRuntime.ts` | self-contained | Bannon authored-motion JSON → `THREE.AnimationClip`. Exists ONLY in canonical (404 in all snapshots). Fetches from Bannon `main` by default. |
| `BannonFallbackMixer.ts` | self-contained | Fallback mixer: plays 6 clips when a mixer has no native actions. |
| `retarget.ts` | **REFERENCE ONLY** | Does not compile standalone: imports canonical `AnimationRetargeter`, `BannonClipJsonAdapter`, `BannonEulerMotionAdapter` (deliberately NOT pulled — the brick/core do those jobs) + `CharacterPipeline.validateAnimationChannelBones` (not fetched). Superset of Bannon's existing `animation_bridge/retarget.ts` (2,805 B, SkeletonUtils-based). Do not add to a tsconfig include without its deps. |
| `ANIMATION_RIG_PIPELINE.md` | reference doc | Pipeline doc (mentions 973 clips; the live library is now 1,444 + 20 retarget pulls). |

## Snapshot uniques (`engine/v10/`, Brutal-Fist @ v10)

| File | Status | Notes |
|---|---|---|
| `AnimationRetargeter.ts` | self-contained | v10 retargeter (34 KB). Kept because `UniversalAnimationPipeline` imports it. |
| `BindRelativeMotion.ts` | self-contained | v10 variant (18 KB). |
| `neutralizeRootMotion.ts` | self-contained | v10 variant. |
| `CanonicalSkeleton.ts` | **REFERENCE ONLY** | Imports `parseGlb` from `./bind_pose.mjs`, a Node CLI (`node:fs`/`node:path`); not browser-safe as-is. |
| `FightingMotionSources.ts` | self-contained | Motion-source registry. |
| `MixamoRestPose.ts` | self-contained | Import re-pointed `./MixamoRestPose.generated.ts`. |
| `MixamoRestPose.generated.ts` | self-contained | Generated Mixamo rest-pose table (3.9 KB). The retarget core embeds the same data (from three.ws `CANONICAL_REST`) as `MIXAMO_REST`. |
| `RestPoseOffset.ts` | self-contained | Rest-pose offsets. |
| `SkeletalLimits.ts` | self-contained | Joint limits (28 KB). |
| `SwingRetarget.ts` | self-contained | Swing/twist retarget with joint limits. |
| `UniversalAnimationPipeline.ts` | self-contained | Universal normalize pipeline. |
| `UniversalAnimationRecovery.ts` | self-contained | Universal animation recovery. |
| `boneNameMap.mjs` | self-contained | The name translation layer. Contains the owner-derived J_ → Mixamo map (from Bannon `tools/mocap/move_sheet.py` `ALT_BONE_NAMES`) + Schwarzerblitz mirrored `_L`/`_R` suffixes. The retarget core re-implements this map dependency-free; this is the reference copy. |
| `bind_pose.mjs` | Node CLI tool | Measures a GLB bind pose (T/A/other). Run with node, not in the browser. |
| `BannonMotionBank.ts` | **REFERENCE ONLY** | Imports `../../generated/BannonMotionBank.generated.ts` (6.1 MB), NOT pulled. Carries the 70 v10-only lines (bank merge + `applyBindRelativeQuaternionTracks` + exact-name-first lookup) that canonical lacks. |
| `SchwarzerblitzMotionBank.ts` | **REFERENCE ONLY** | Imports `../../generated/SchwarzerblitzMotionBank.generated.ts` (5.2 MB), NOT pulled. Schwarzerblitz suffixes are MIRRORED (`_R` drives the left arm per `bones.txt`). |

## What was NOT pulled (and why)

| Item | Size | Why not / how to get it |
|---|---|---|
| `generated/BannonMotionBank.generated.ts` (v10) | 6.1 MB | Too big for this pull; the bank modules are pulled as reference with fetch commands. `applyBindRelativeQuaternionTracks` is self-contained (q(t) = q_bind·q_src(0)⁻¹·q_src(t)) and is re-implemented in `../bannon-retarget-bridge.ts` instead of depending on the data. Fetch: `gh api repos/mhvnsnt/Brutal-Fist/contents/generated/BannonMotionBank.generated.ts --jq .download_url` (or sparse-checkout `generated/` from the v10 tag). |
| `generated/SchwarzerblitzMotionBank.generated.ts` (v10) | 5.2 MB | Same as above. |
| Canonical `AnimationRetargeter.ts` | 38 KB | Its job (clip → target rig) is done by the brick/core (`retargetStudioClipForModel`) and by three.ws `retargetClipToObject` in the TS bridge. The v10 copy IS pulled (needed by `UniversalAnimationPipeline`). |
| Canonical `BannonClipJsonAdapter.ts` | 51 KB | Its job (load Bannon clip JSONs into THREE clips) is done by `BannonClipRuntime.ts` (pulled) + the brick's `loadClipForModel`. |
| Canonical `BannonEulerMotionAdapter.ts` | 33 KB | Its job (bind Euler tracks to target bones) is done by the core's `bannonKeysToCanonical` + `retargetStudioClipForModel`. |
| `CharacterPipeline.ts` (validateAnimationChannelBones) | — | Only needed by canonical `retarget.ts`, which is reference-only. Not fetched. |
| Snapshots v11/v12/v10.5 files | — | v11 == v12 == v10 (verified by diff); v10.5 is an intermediate subsumed by canonical + v10. |

## Import-path fixes applied at pull time

The files were copied verbatim except for import paths re-pointed at the
new layout (each file's provenance header records its own fix):

- `ClipRetarget.ts`, `BannonRetarget.ts`: `../BannonRetargetContract` →
  `./BannonRetargetContract`
- `v10/MixamoRestPose.ts`: `../../generated/MixamoRestPose.generated.ts` →
  `./MixamoRestPose.generated.ts`
- `v10/CanonicalSkeleton.ts`: `../../../tools/model_diag/bind_pose.mjs` →
  `./bind_pose.mjs`

The v10 files use explicit `.ts` extensions in their imports (as upstream);
the build needs `allowImportingTsExtensions` or a bundler that resolves
them.
