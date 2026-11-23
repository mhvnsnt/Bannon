# Move retargeting + real wrestling moves — pull-in (lane F)

**One clip library plays on any skeleton.** This pull wires universal move
retargeting into Bannon's move system and lands 20 real wrestling-move
clips (baked from game mocap + authored JSON), plus the runtime converter
for the 97 decoded AnimIT 2K26 clips. It attacks the AnimIT 166↔175 joint
mapping problem and the multi-game move problem at the root: clips are
stored once, against a canonical 52-bone skeleton, and retargeted
per-model at first use.

## What was pulled

| Source | What | License fact |
|---|---|---|
| `@three-ws/retarget` 0.1.2 (npm) | Universal retargeting dist, vendored at `animation_bridge/vendor/three-ws-retarget.mjs` + hand-written `.d.ts` + `three-ws-NOTICE.md` | Apache-2.0 (per package.json). The armgit repo URL 404s — npm is the verified artifact. |
| `mhvnsnt/wrestling-game` (main) | 6 real moves as FBX+JSON (Suplex, German, Chokeslam, DDT, Tombstone, BrainBuster). JSONs vendored under `assets/moves/retarget-sources/wrestling-game/`; FBX files (43 MB) NOT vendored — see below. | Mars's own repo. |
| `mhvnsnt/wh-mocap-viewer` (main) | 8 real paired T3/T7 throw clips (Winding Nut, Suplex — thrower+victim JSON) + `manifest.json` + `fk-export.mjs`, under `assets/moves/retarget-sources/wh-mocap/` | Mars's own repo. |
| `mhvnsnt/Brutal-Fist` (canonical main + v10 snapshot) | `retarget.ts` + clip runtime + engine retarget modules + auto-rig repair, under `animation_bridge/engine/` (+ `v10/`) and `tools/animation/auto_rig_humanoid.py` | Mars's own org repo; no separate license file recorded at fetch. |
| `mhvnsnt/Bannon` (own repo, already in-tree) | The AnimIT decoded clips (`assets/moves/2k26/clips-animit/`, PR #231, merged) are the runtime-conversion input — not re-vendored here. | Mars's own repo. |

License facts only, per Mars's 2026-11-21 order that licensing never
blocks a pull. No rules about licensing were added anywhere.

Snapshots were diffed before pulling: **v10 == v11 == v12**, v10.5 is an
intermediate, canonical is the superset. Only canonical + v10 uniques
were pulled. See `animation_bridge/engine/README.md` for the full
provenance table, including what was NOT pulled and why (the 6.1 MB +
5.2 MB generated motion banks, the canonical adapters whose jobs the
brick/core do).

## What was built

### 1. Retarget core (`tools/retarget/retarget-core.js`, ~1,350 lines)

Dependency-free UMD module, the single source of truth for the retarget
math. Used by the offline baker (Node) AND the live brick (inlined).
Never-throws `{ok, reason}` contract throughout.

- **Canonical skeleton:** 52 Mixamo-spelled bones, identity local rest
  quats, T-pose rest positions (meters, facing +Z, left +X). The baked
  library is authored against this rest, so a canonical clip IS the pose
  (ABSOLUTE convention).
- **Name canonicalization:** J_ rig map is the owner's own translation
  layer (Bannon `tools/mocap/move_sheet.py` `ALT_BONE_NAMES`, via
  Brutal-Fist v10 `boneNameMap.mjs`); three.ws canonicalizer rules for the
  Mixamo/VRM/Daz/Blender/Unreal families; Schwarzerblitz mirrored `_L`/`_R`
  suffixes handled (`Armature_Arm_R` drives the LEFT arm). All 175 2K26
  joints resolve (52) or drop with a reason (123: helpers, fingers,
  IK/prop targets) — no core bone is unreachable.
- **Retarget math (world-delta, = three.ws `q' = L·q·R`):** per bone,
  `D = WA·WS⁻¹` (source world-frame delta from rest),
  `TA = D·WT` (same world delta on the target world rest),
  `TL = TA_parent⁻¹·TA`. The composition order matters: the delta is a
  world-space rotation, so it goes on the LEFT of the target rest. The
  local-frame variant (`TA = WT·WS⁻¹·WA`) preserves joint angles, not the
  world pose — with Mixamo rests (thigh 180° off rest) it misplaces limbs
  by up to 180°. The harness cross-checks the two formulations to
  0.0000° and FK-checks bone directions on 3 rigs (see Verification).
- **Bind correction:** three.ws `q' = L·q·R`, `L = Rt·WT⁻¹·WS·Rs⁻¹`,
  `R = WS⁻¹·WT`, with the ClipRetarget fallback `q' = (Rt·Rs⁻¹)·q`.
- **Adapters:** `wgToCanonical` (wrestling-game JSONs),
  `whToCanonical` (wh-mocap position streams → swing-only rotations),
  `animitToCanonical` (decoded AnimIT clips — axis remap + world re-base),
  `bannonKeysToCanonical` (authored Euler keys).
- **Baker:** `toStudioClip` (canonical clip → engine STUDIO clip:
  Euler XYZ radians, FK pose layer, deterministic), `validateStudioClip`,
  `measureConvention` (structural convention test, pose-reproduction
  variant of `clip_truth.cjs` — thigh-down breaks on throws).
- **Per-model retarget:** `retargetStudioClipForModel` (canonical STUDIO
  clip + model rest → model-absolute clip, hips root motion rescaled by
  hip height, clamped 0.2–5, three.ws rule).

### 2. Live brick (`tools/bricks-2k26/BANNON_RETARGET.html`)

Self-contained `<script>` IIFE, `window.BANNON_RETARGET` v1.0.0. The live
HTML is Three.js 0.128 global-script (no ESM/importmap), so the brick
inlines the core verbatim (built by `tools/retarget/build_brick.cjs`,
verified by `tools/retarget/sync_check.cjs`) and needs no imports.

- Kill switch: `window.BANNON_RETARGET_ENABLED = false` — every function
  returns `{ok:false, reason:'disabled'}` and the engine falls back to
  its existing clip path untouched.
- `extractModelRest(model)` — reads `bone.userData.restQuat/restPos` when
  stamped, else snapshots the bones' current locals (call right after
  model load, before any clip plays). Cached per model.
- `retargetClipForModel(clip, model)` / `loadClipForModel(name, model)` —
  per-model retarget, cached per (model, clip). Fetches via the engine's
  `__clipJsonFetch` when present (handles `.jgz` + fflate).
- `toBannonClip(animitClip, jointHashes)` — **fills the
  `BANNON_CLIPS2K26` seam** (its `toBannonClip()` returns
  `{ok:false, reason:'retarget-pending'}`). `wireClips2K26()` delegates
  the stub to the brick; `unwireClips2K26()` restores it.
- `playPair(nameA, nameB, modelA, modelB)` — retargets both roles of a
  paired move; returns the two playable clips + pair spacing. Playback
  belongs to the match code (the brick does not guess the fight API).
- `validateClip`, `status()`, `disable()`/`enable()`, `.adapters`,
  `.core`.

### 3. TS/ESM bridge (`animation_bridge/bannon-retarget-bridge.ts`)

For the TS/ESM build path only (three >= 0.150 — NOT the live r128 HTML).
Wraps vendored three.ws `retargetClipToObject` + `makeClipBindRelative` +
`retargetClipByRestPose` + root-motion sanitizers, re-implements
`applyBindRelativeQuaternionTracks` (the Brutal-Fist contract), same
never-throws contract, kill switch
`globalThis.BANNON_RETARGET_TS_ENABLED`.

### 4. Baked library — 20 clips (`assets/moves/clips/`)

| Prefix | Moves | Clips | Source |
|---|---|---|---|
| `WG_` | Suplex, German Suplex, Chokeslam, DDT, Tombstone, BrainBuster | 12 (`_ATK` + `_VIC` each) | wrestling-game JSONs (24 fps, quats only) |
| `WH_` | T3 + T7 × Winding Nut, Suplex | 8 (`_THROWER` + `_VICTIM` each) | wh-mocap position streams (T3 30 fps, T7 60 fps) |

Names were collision-checked against the live `clips_available.json`
(1,444 clips): `SUPLEX`, `GERMANSUPLEX`, `CHOKESLAM`, `DDT`, `TOMBSTONE`,
`BRAINBUSTER` already exist, so the new clips use the `WG_`/`WH_` prefixes.
Each clip ships as `.json` + `.jgz` (gzip of the exact bytes — the engine
tries `.jgz` first). All 20 are ABSOLUTE convention: stamped `__conv=true`
in the file AND measured into `clip_conventions.retarget-patch.json`
(margins 1.59–1.78, above the engine's 1.0 apply-threshold).
`assets/moves/retarget-manifest.json` carries provenance + the bake report
(source SHAs, per-clip frames/dur/bones/convention, pair info).
Rebake any time with `node tools/retarget/bake_retarget_clips.cjs`
(deterministic — no timestamps in clip files).

## How clips flow

```
source JSON (vendored)                engine STUDIO clip (canonical rest)
  wrestling-game / wh-mocap   --bake-->  assets/moves/clips/WG_* / WH_*
  AnimIT decoded clip         --brick--> toBannonClip() at runtime
                                              |
                              loadClipForModel(name, fighterModel)
                                              |
                              retargetStudioClipForModel (per-model rest)
                                              |
                              model-absolute clip -> engine clip player
```

The canonical library is the single source of truth; per-model copies are
derived at first use and cached. Nothing in the engine's existing clip
path is deleted or replaced — the brick layers on top.

## Limitations (read before playing)

1. **WG clips are in-place.** The wrestling-game JSONs carry rotations
   only — no root translation (it stays in the 6 FBX files, ~43 MB, not
   vendored). The match code owns the clinch spacing for WG pairs.
   Fetch the FBX files from `mhvnsnt/wrestling-game`
   `moves/wrestling/*.fbx` if root motion is ever needed.
2. **WH rotations are swing-only.** Position streams carry no twist; end
   bones (head/hands/feet/toes) keep rest orientation. Bone directions
   round-trip to 0.004° mean (harness test 4); twist is lost by
   construction, not by bug.
3. **WH pairs are not time-aligned in the source.** T3 pairs differ by
   0.03–0.07 s; T7 thrower clips are 0.67 s vs victim 2.17–2.30 s (the
   thrower's part of the move is short — source-native, see the wh
   manifest). They are NOT stretched (that would distort the motion).
   The match code plays both from t=0 and holds the thrower's last pose.
   Pair spacing is 1.0 m in the wh pair frame (thrower base (0,0,0)
   facing +X, victim base (+1,0,0) facing −X).
4. **AnimIT axis remap is derived, not render-verified.** The K26→three.js
   axis map (M = diag(1,−1,−1), quats conjugated by r=(1,0,0,0)) comes
   from the documented axes (+X left, −Y up, −Z forward) + three.js Y-up,
   and is unit-tested for round-trip consistency — but it has NOT been
   eye-checked against a rendered 2K26 model. **Eye-check the first
   AnimIT conversion on a real 2K26 GLB.** If mirrored/backward, the fix
   is one constant (`AXIS_MAP` in `retarget-core.js`).
5. **AnimIT rest is frame-0 (world re-base).** Until real 2K26 rest quats
   are pulled from a GLB bind pose, the clip's own frame 0 stands in for
   rest. `animitToCanonical` accepts `opts.rest` (per-bone local rest
   quats) as the upgrade hook. Frame-0 re-base is exact when frame 0 is
   the rest pose; it degrades gracefully otherwise (the motion is still
   preserved relative to frame 0).
6. **Convention margins use a different scale than `clip_truth.cjs`.**
   Margin = max-joint-error(offset) − max-joint-error(absolute) in meters
   on the authoring rig (mean scores also recorded). The engine's 1.0
   threshold is a "is the decision unambiguous" gate, which a >1 m
   worst-joint displacement satisfies. Do not compare these margins
   numerically against `clip_truth.cjs` margins.
7. **The 10 No Mercy wrestlers from wrestling-game were not pulled.**
   The task's sources list mentions them, but the lane's scope was moves
   + retargeting; the wrestlers are models, not moves. Their FBX/JSONs
   live in the same repo if a model lane wants them.
8. **No live browser/render verification.** The harness verifies math +
   clips in Node (11/11). The brick was smoke-tested in Node (API,
   retarget, `toBannonClip`, kill switch, CLIPS2K26 wire/unwire). The
   first in-browser playtest on a real 2K26 GLB is still owed (landing
   lane) — in particular the AnimIT axis check (#4) and a WG/WH pair
   played on two fighters.

## Verification

`node tools/retarget/verify_retarget.cjs` — 11/11 pass. See
`VERIFICATION.md` (in the lane workdir) for the full output. Headlines:

- **Cross-skeleton (test 3):** one WG Suplex retargeted onto 3 rigs
  (canonical identity-rest, Mixamo-rest, 2K26-style A-pose J_ rig with
  different proportions) reproduces the same world-space pose: mean bone
  -direction error **0.029°**, max **0.417°** (120 comparisons).
- **WH round-trip (test 4):** positions → rotations → FK reproduces the
  source bone directions: mean **0.004°**, max **0.033°**.
- **three.ws cross-check (test 8b):** `retargetFrame` (world-delta) vs
  `bindCorrection` (per-bone three.ws L/R conjugation) agree to
  **0.0000°** on a 3-bone chain with large non-commuting rests.
- **AnimIT (test 5):** sample clip converts (22 tracks mapped, 4 dropped
  incl. the unnamed prop hash), frame-0 re-base exact (0.000°), axis
  unit tests pass.
- **Baked clips (test 6):** all 20 validate, margins ≥ 1.0, `.jgz`
  round-trips byte-identical, `__conv` stamped, SHAs match the manifest.
- **Name coverage (test 1):** 175 2K26 joints — 52 resolve, 123 drop with
  reasons, no core bone unreachable.

Two real bugs were caught and fixed by the harness (not shipped):
the retarget composition order (local-delta → world-delta, a 26.7° mean /
179° max error) and the WH hips basis (hips→chest → hips→spine, a 23°
max error on folded victims). Both are documented in the code comments.

## Files in this pull

```
animation_bridge/
  bannon-retarget-bridge.ts     TS/ESM bridge (three.ws + Brutal-Fist engine)
  vendor/three-ws-retarget.mjs  @three-ws/retarget 0.1.2 dist (Apache-2.0)
  vendor/three-ws-retarget.d.ts hand-written declarations (npm ships none)
  vendor/three-ws-NOTICE.md     provenance + integrity hashes
  vendor/three-ws-package.json  verbatim npm metadata
  engine/                       Brutal-Fist canonical engine files (+ README.md)
  engine/v10/                   Brutal-Fist v10 snapshot uniques
assets/moves/
  clips/WG_*.json(+.jgz)        12 baked wrestling-game clips
  clips/WH_*.json(+.jgz)        8 baked wh-mocap clips
  clip_conventions.retarget-patch.json   20 measured convention entries
  clips_available.retarget-patch.json    20 names for the generator
  retarget-manifest.json        provenance + bake report
  retarget-sources/             vendored source JSONs (WG + WH + wh manifest)
tools/
  retarget/retarget-core.js     the core (single source of truth)
  retarget/brick-wrapper.js     window.BANNON_RETARGET API
  retarget/build_brick.cjs      assembles the brick HTML
  retarget/sync_check.cjs       brick core == module core
  retarget/bake_retarget_clips.cjs  offline baker (20 clips + patches)
  retarget/verify_retarget.cjs  11-test harness
  bricks-2k26/BANNON_RETARGET.html  the built brick (append after CLIPS2K26)
  animation/auto_rig_humanoid.py    Blender humanoid repair lane
docs/RETARGET-PULL.md           this file
```

Landing steps: see `LANDING.md` (in the lane workdir package root).
