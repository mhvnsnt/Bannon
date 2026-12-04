# Lane A — LOAD / STARTUP diagnosis

**Date:** 2026-11-23 · **Scope:** live build only, unless noted · **Method:** curl + static
measurement of the real files. No phone, no Playwright run in this pass — see §8 for
what would settle the remaining unknowns.

## Files measured

| File | Size | Notes |
|---|---|---|
| Live `http://132.145.194.139/bannon/BANNON_v150.html` | **5,614,597 B** | HTTP 200, nginx 1.24.0, `Last-Modified: Sun, 22 Nov 2026 16:49:46 GMT`, ETag `6b031d2a-55ac05`. md5 `0618d039…`. 83,977 lines. |
| `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html` | 6,139,515 B | Appended engine, **+524,918 B vs live**. md5 `a11e90bc…`. |
| `~/workspace/bannon-animations-live/BANNON_v150.animlive.html` | 6,447,335 B | Appended + anim-live shim, **+832,738 B vs live**. md5 `fedf7bc1…`. |
| Live `manifest.json` (deploy inventory) | 370,136 B | 3,861 files, **4,476,098,083 B total deployed (4.48 GB)**. |

Live-vs-appended: `fetch(` call sites 87 / 87 / 88, `GLTFLoader` mentions 63 in all
three, `<script>` tags 283 / 297 / 306. The anim-live file adds the shim + 8 bricks; it
does **not** remove any boot work. All findings below are from the **live** file unless
a line says otherwise.

---

## 1. What the HTML embeds — parse budget before first paint

- **274 inline `<script>` blocks, 4,972,821 B of inline JS** (88.6% of the file).
  Largest blocks: menu management 340,265 B; chromatic aberration 243,615 B;
  attack/block/hurt poses 213,938 B; God Within WE foundation 174,139 B; grapple/throw
  poses 166,453 B; model-sources wiring 134,303 B; AI 132,839 B; ragdoll 106,370 B;
  one inline `__DATA_JSON__` data block 79,143 B.
- **23 external `<script src>` tags, all parser-blocking** (no `async`/`defer` seen on
  any of them), in `<head>`, before any game code. Measured sizes over HTTP:
  `three.min.js` 603,445 B; `GLTFLoader.js` 96,550 B; `SkeletonUtils.js` 12,211 B;
  `bannon_kaykit.js` 20,904 B; `meshopt_decoder.js` 23,379 B; `fflate.min.js` 30,081 B;
  `FBXLoader.js` 100,686 B; `BVHLoader.js` 9,250 B; `EffectComposer.js` 6,271 B;
  `UnrealBloomPass.js` 12,612 B. (CCDIKSolver + the other 4 post-processing scripts not
  individually sized.) Each local script also carries 1–3 CDN `document.write` fallbacks
  (cdnjs / unpkg / jsdelivr) that only fire if the local copy fails.
- **Compression gap (measured):** the HTML itself gzips 5,614,597 → **2,088,224 B** on
  the wire. But `.js` and `.json` do **not** gzip: `three.min.js` returns 603,445 B with
  or without `Accept-Encoding: gzip`; `roster_movesets.json` returns 2,075,928 B either
  way. Every vendor script and every JSON pays full bytes.
- **No cache headers observed** on the HTML beyond ETag (no `Cache-Control` /
  `Expires` in the HEAD response). A repeat visit revalidates.
- **In-file boot-timing evidence** (comment in the live file, from the headless harness,
  not the phone): engine ready (`startFight` defined) at **3,966 ms**, while
  `DOMContentLoaded` lands at **26,435 ms** — ~22.5 s in which the engine already works
  and the player sees nothing. The file ships its own `BANNON_BOOT` timing harness
  (`window.BANNON_BOOT.report()`, `?boottime` URL flag) and a boot screen that paints on
  the first frame. Parse + script execution, not download, dominates wall time here:
  the HTML downloads in ~1.0 s from this VM (time-to-first-byte 0.44 s).

## 2. Boot sequence — what runs, in what order, before the player can move

Order as written in the live file (line numbers are live-file lines):

1. **`<head>`: `BANNON_BOOT` timing harness** (~L400) + all vendor scripts above.
   Nothing renders until these parse.
2. **Load-gate early half** (~L554): GLB parse cache (`__glbCacheClone`) defined here
   because `init()` runs mid-file and requests GLBs before the end brick evaluates.
3. **`<body>`: boot screen markup** (~L2390) — inline-styled, paints first frame.
4. **274 inline script blocks execute in document order during parse.** This is the
   bulk of the 26 s to `DOMContentLoaded`: every system (Fighter class, AI, ragdoll,
   grapple, movesets, God Within, creation suite, director, anim browser…) defines
   itself here. `new THREE.*` calls sit after `let fighters = []`, so a failed
   three.js load kills the whole engine (`fighters is not defined` everywhere — stated
   in an in-file comment, measured in the harness with CDN unreachable: 44 page errors).
5. **`init()` (~L20308, runs mid-file during parse):**
   - `buildScene()` (~L13558): `WebGLRenderer` (antialias on, `powerPreference:
     high-performance`, pixelRatio `min(dpr, 2)`), `initFX()`, `buildArena()`.
   - `buildArena()` (~L13577): procedural ring (deck, apron with 512×256 canvas
     texture, ropes, posts), floor (26×20 plane, preset floor texture via
     `TextureLoader`), `buildArenaStage()` (stage, ramp, titantron + 2 mini-trons,
     4-sided hung tron, truss + 5 cans, **4 moving SpotLights**), **11 static lights**
     (1 ambient, 1 hemisphere, 4 directional, 1 spot, 4 point — key light casts a
     **2048×2048 PCFSoft shadow**, `shadowMap.autoUpdate = true`, i.e. re-rendered
     every frame), **crowd** (see §2a), KayKit crowd init.
   - `initCamVecs()`, `loadTune()`, `initChrom()`, `setupInput()`.
   - **Two `new Fighter(...)` for the menu backdrop** (BANNON + VIPER) — each builds a
     15-joint spring rig + full procedural body (`buildMesh()`: cylinders with 24
     radial segments + boxes per body segment, `MeshStandardMaterial`).
   - **`applyCharModels()` / `applyChosenModels()` — the menu pair's GLBs are fetched
     AT BOOT:** `assets/models/BANNON_rigged.glb` **4,203,544 B** +
     `assets/models/VIPER.glb` **904,208 B** = **5.1 MB**, parsed on the main thread by
     `GLTFLoader`, then skinned/cloned via `SkeletonUtils`.
   - `show('mainMenu')`, `restoreActiveFightState()`, `requestAnimationFrame(loop)`.
6. **After `init()`: `setupCinematic()`** (~L20523): pixel ratio re-capped (mobile 2.5,
   desktop 2.0), sRGB + ACES tone mapping, shadows on, **PMREM environment** built from
   a 128×512 canvas (`compileEquirectangularShader` + `fromEquirectangular`), bloom
   composer (`EffectComposer` + `RenderPass` + `UnrealBloomPass` + grade `ShaderPass` +
   reality `ShaderPass` + `GammaCorrectionShader` = **5 passes**; composer pixel ratio
   later capped 1.5 on mobile). In-file comment: at DPR 2.5 that is 6.25× screen pixels
   through the whole chain, five bloom mips included.
7. **`BANNON_LOAD_ARENA_ASSETS()` / `BANNON_LOAD_CHARACTER_ASSETS()`** (~L20492):
   arena loader fetches 2 FBX files (`uploads_files_2434745_ringsalefbx.fbx`,
   `uploads_files_4374447_Chair_steel.fbx`) from `/` — these filenames are **not in
   the deploy manifest**, so on live they 404/skip; character loader has an empty list
   (no-op).
8. **3 s after `window.load`: `preloadRoster()`** (~L68507) — see §3, cause #1.
9. **First input gate:** the player cannot move until (a) the file has parsed,
   (b) `init()` has built scene + arena + crowd + 2 fighters, (c) the menu-pair GLBs
   have downloaded + parsed + bound (or the 12 s watchdog gives up and shows the
   procedural body), and (d) at match start, `startFight()` rebuilds both fighters
   from scratch (procedural bodies discarded, GLBs re-requested — cache makes the
   2nd bind fast *if* the parse cache hit) and `BANNON_PREWARM` runs
   `renderer.compile()` at the bell plus watchers at 300 / 900 / 2000 / 4000 ms.

### 2a. Crowd build at boot (in `buildArena`)

- Instanced bands: 70 + 55 + 30 + 26 + 26 = **207 fans with KayKit present
  (227 without)**. Each fan contributes 1 body instance; near-band fans add head,
  and 25% add arms, 15% a phone, 8% a sign — roughly **~350 instances total** baked
  into ~14 `InstancedMesh`es (5 kinds × 4 sectors, max 20; sector-split for frustum
  culling). Old crowd was 227 Groups / ~380 draw calls; current is ~14 draw calls.
- **KayKit crowd on top:** 32 slots (14 front row + 9 + 9 inner end columns),
  `bannon_kaykit.js` 20,904 B.
- Per-frame crowd work (culling per sector bank + bob/sway via `__crowdMembers`
  phase/speed) runs in the main loop — not measured per-frame here; verify in the
  loop trace (see §8).

## 3. Network fetches on the boot path

`fetch(` appears ~88 times; `.load(` 40 times; `new THREE.GLTFLoader()` 23 call sites;
`GLTFLoader` mentioned 63 times. Literal asset strings in the HTML: **394 distinct
paths**; **293 distinct `.glb` strings**, whose manifest total is **2,236.9 MB**.

### 3a. Must-load before first input (measured sizes)

| Fetch | Size | When |
|---|---|---|
| HTML itself | 5,614,597 B (2,088,224 gzipped) | immediately |
| Vendor scripts (three, GLTFLoader, SkeletonUtils, kaykit, meshopt, fflate, FBX, BVH, post-processing) | ~0.9 MB total (three 603 KB alone) | parser-blocking, before game code |
| `BANNON_rigged.glb` + `VIPER.glb` (menu pair) | 4,203,544 + 904,208 = **5,107,752 B** | `init()` → `applyCharModels()` |
| BUC preset images at boot: floor.png, wall.png, apron.png, logo.png, mat logo | 48,618 + 130,852 + 28,064 + 51,248 + 31,862 = **290,644 B** | `buildArena` / stage (TextureLoader) |
| `bannon_mat_fire.png` | 194,925 B | ring mat texture (`.load(`) |
| Eager JSONs fetched at script evaluation (`load()` called at definition): `roster_movesets.json` 2,075,928; `move_variants.json` 174,903; `authored_clips.json` 55,086; `procedural_clips.json` 233,163; `combat_clip_map.json` 16,215; `bannon_move_library.json` 46,656; `fbx_move_map.json` 40,608; `mdickie_moves/buckle/ground/weapons.json` ~25,996; `bannon_dialogue.json` 9,660; `storylines.json` 11,733; `clip_conventions.json` 88,191; `move_clip_map.json` 26,224; `venues.json` (MDickie world) | **≈ 2.80 MB** | script evaluation, before/without any user action |
| `clips-manifest.json` (2k26 clips index) | 35,662 B | clip system init |
| `drive_manifest.json` (mocap) | fetched (size not measured; `BANNON_mocap_full_data.json` itself **404s** — listed in manifest `missing_referenced`) | mocap browser init |

### 3b. Deferred / on-demand today (already lazy — do not "fix" these)

- `moveset_schema.json` 148,261 B — fetched at moveset-screen open.
- `clips/core.json` 1,284,691 B, `move-clip-linkage.json` 3,500,441 B,
  `moveset_sources.json` 570,149 B, `nonmove-motion-clips.json` 353,187 B,
  `clips_available.json` 62,231 B, `variant_manifest.json` 127,606 B — referenced in
  code; fetch timing **not confirmed** in this pass (flagged for verification, not
  assumed eager).
- Portraits (`BANNON.png` 139,669 B, `VIPER.png` 123,146 B) — select screen.
- Audio: 15 files, 35.7 MB total on server (largest single ~2.5 MB ogg).
- **2k26 clip JSONs: 97 clips, 71,066,320 B total** (`clips-manifest.json`
  `total_bytes: 71066320`). Individual clips 61 KB–145 KB in the manifest sample.
  Warmed by `BANNON_WARM` prefetch (concurrency 4; in-file: serial load measured
  **~4 s per clip** in the harness; old one-at-a-time warm got 10 of 26 in 40 s) and
  by `BANNON_PREWARM` at the bell. In-file measurement over 30 s of live match:
  **240 asset fetches during play**.
- **Roster preload queue — the big one:** `preloadRoster()` (3 s after load) queues
  **all 105 `CHAR_MODEL_DEFAULTS` URLs, 1,023.6 MB total** (every URL present in the
  manifest; largest single character GLBs ~33 MB each: `yukihyo_attire02.glb`
  33.2 MB, `silvertongue_attire01.glb` 33.17 MB, `yukihyo_attire01.glb` 33.13 MB).
  It pumps **one at a time with 500 ms gaps**, only while `gameState === 'menu'` and
  the loader is not busy — so it pauses during a fight, but while the owner is on
  the menu it serially downloads + main-thread-parses a gigabyte of fighters he may
  never pick. At even 5 MB/s effective that is ~3.5 minutes of background GLB parsing
  competing with the menu-pair/fight GLBs for the main thread and the network.

### 3c. Fetched but never used in a match (flagged)

- **The 2 arena FBX files** in `BANNON_LOAD_ARENA_ASSETS` — filenames not in the
  deploy manifest; fetch 404s/skips on live. Dead code path, runs at every boot.
- **The other ~103 roster GLBs** in the preload queue (only 2 are ever the menu pair;
  the rest are only needed if picked) — ~1,018 MB of the 1,023.6 MB queue.
- **All non-BUC show presets**: 17 presets × logo/apron/titantron/floor/wall images
  are named in `ARENA_PRESETS`; only the active preset's images load, the rest are
  dead weight in code, not network — no action unless a preset-switch preloads them.
- **Missing on live (404, confirmed):** `assets/BANNON_mocap_full_data.json`,
  `assets/images/shows/buc/titantron.jpg` (the **default arena's** titantron image —
  the tron falls back to a generated canvas, so this is silent, not fatal),
  `assets/audio/dbz.m4a` (manifest `missing_referenced`).
- **The deploy as a whole is 4.48 GB** (GLB 2,330.9 MB / 327 files; FBX 1,670.8 MB /
  202 files; JSON 379.5 MB / 1,606 files; `.jgz` 28.2 MB / 1,446 files). The phone
  only ever needs a slice of it; nothing in the boot path does range/cached/partial
  fetching — every GLB is a full download + full parse.

## 4. Texture memory (estimate)

- **At boot, texture bytes on the wire are small** (~0.5 MB: preset images + mat
  textures above). The cost is **GPU-side and inside GLBs**, not the PNGs:
- **No compressed-texture format observed:** no `.ktx2` / `.basis` paths among the 394
  literal asset strings scanned; textures ship as PNG/JPG (inside GLBs and as files).
  A 1024×1024 RGBA8 texture is 4 MB on the GPU whether the PNG was 100 KB or 1 MB.
- **GLB-embedded textures dominate:** in-file comment on `BANNON_rigged` — 11.5 MB
  original, "only 1% is texture — the rest is raw float32 geometry". Character GLBs
  up to 33 MB each are overwhelmingly geometry, but every GLB still uploads its
  embedded maps at bind time; `BANNON_PREWARM` measured textures **16 → 42 during
  30 s of play (+26 uploads mid-match)**.
- **Procedural/canvas textures created at boot:** apron 512×256, ring-mat texture,
  titantron canvas (`_makeTronCanvas`), PMREM env from a 128×512 canvas (plus the
  PMREM mip chain), and one `CanvasTexture` per tron face (main + 2 mini + 4 hung
  faces share one texture object).
- **Uncompressed/oversized flags:** (a) 2048×2048 shadow map + PCFSoft, re-rendered
  every frame; (b) `bannon_mat_fire.png` 194,925 B and `wall.png` 130,852 B are the
  largest boot images and are loaded at full res with `anisotropy: 4` on the floor;
  (c) every character GLB carries full-res embedded textures with no mip/compression
  strategy visible in the boot path. No per-texture GPU-byte total could be computed
  without a live GL context — see §8.

## 5. Shader compile — programs at boot

- **The "Wave 5 census: 75 programs, budget <60" could NOT be verified from the live
  file** — the strings "75 program" / "Wave 5" do not appear in it. Do not quote 75 as
  a live-file measurement.
- **What the live file does measure (in-file `BANNON_PREWARM` comment, 30 s live
  match): programs 28 → 43 (+15), textures 16 → 42 (+26), 240 asset fetches.**
  In-file comment: a mobile GLSL compile+link is "routinely 50–500 ms of BLOCKED
  MAIN THREAD each", done lazily at first draw — so +15 programs mid-match is 15
  main-thread stalls during play.
- **Program drivers visible in code:**
  - **Lights:** three.js r128 keys shader programs on light count. Boot scene has
    **15 lights** (11 static in `buildArena` + 4 moving SpotLights in
    `buildArenaStage`), plus any lights added by fighter/attire code. In-file comment
    warns against toggling `.visible` on lights for exactly this reason.
  - **Materials:** `MeshStandardMaterial` 88 mentions, `MeshBasicMaterial` 28,
    `MeshLambertMaterial` 4, `MeshPhongMaterial` 2, `MeshPhysicalMaterial` 1,
    `ShaderMaterial` 0 (custom shaders go through `ShaderPass`, not `ShaderMaterial`).
    Every distinct (material × lights × shadows × maps) combination is a program.
  - **Post chain:** 5 passes (RenderPass, UnrealBloomPass with 5 mips, grade
    ShaderPass, reality ShaderPass, GammaCorrectionShader) — each its own program(s).
  - **PMREM:** `compileEquirectangularShader` + env generation at boot and on every
    `buildArena` rebuild (env re-tinted per arena).
  - **Prewarm calls:** `renderer.compile(scene, camera)` at the bell, re-run by
    watchers at 300/900/2000/4000 ms and on any mesh-count change, plus `BANNON_GFX`
    prewarm at arena build / match start / models settled. Prewarm moves the compile
    cost earlier — it does not remove it; on a phone the bell-time compile is itself
    a multi-second main-thread block if the scene is big.
- **Extra renderers:** 3 more `WebGLRenderer` instances are created in tool/preview
  code (model lab / thumbnails, ~L45600/47556/53945) — each is its own GL context with
  its own program set; whether they run at boot or only when those panels open was
  not traced in this pass.

## 6. Ranked causes of the ~5-minute first-input delay

"First input" here means: the owner can move his character in a match. The delay is
a stack, not one thing — engine-ready ≠ fighters-ready ≠ input-responsive.

| # | Cause | Numbers | Confidence |
|---|---|---|---|
| 1 | **Duplicate GLB requests + stale-load guard discards the good parse.** In-file comment on `loadFighterModel` (measured by logging every request): the **same URL is requested TWICE at the identical millisecond** (t=38807 ×2, then t=44892 ×2), the cycle repeats because `applyCharModels` runs again seconds later, each request bumps `_modelReqId`, and the guard **throws away the finished parse of the earlier request**. **First successful bind was at 62.9 s**; the 12 s watchdog fires meanwhile and the procedural body stands in. This alone puts fighter-ready past a minute, repeatedly. | 62.9 s to first bind (in-file measurement); duplicate requests at identical ms | High — measured in-file, matches "minutes before I can move" |
| 2 | **Roster preload: 105 GLBs / 1,023.6 MB serial-parsed on the main thread**, starting 3 s after load, one at a time with 500 ms gaps, while the owner is on the menu. Each GLB is a full download + `GLTFLoader` parse + `SkeletonUtils.clone` + GPU upload on the main thread. It pauses during a fight, but on the menu it competes directly with the menu-pair and fight GLBs for network and main thread — and a 33 MB GLB parse is a multi-second main-thread block on a phone. | 1,023.6 MB / 105 files; ~33 MB max single; 500 ms pump gap | High — measured sizes + code path |
| 3 | **5.6 MB single-file HTML: parse + execute dominates.** 4.97 MB inline JS in 274 blocks + 23 parser-blocking vendor scripts, no `async`/`defer`, no code splitting. In-file harness: engine ready 3,966 ms but `DOMContentLoaded` 26,435 ms. On a phone CPU (slower than the harness, DPR up to 2.5, thermal limits) the parse/execute phase stretches further, and everything after it — arena, crowd, fighters — queues behind it. | 5,614,597 B file; 4,972,821 B inline JS; 26,435 ms DOMContentLoaded vs 3,966 ms engine-ready (harness) | High for parse cost; phone multiplier unmeasured (§8) |
| 4 | **Match-start pile-up in `startFight()`.** Both fighters are rebuilt from scratch (procedural bodies discarded), GLBs re-requested, `renderer.compile()` runs at the bell + 4 timed watchers, clip warm fetches fire (240 fetches / 30 s of play measured; 71.1 MB clip corpus; ~4 s per clip serial in harness), and the entrance/pyro/trons start. The owner taps FIGHT and the game does its most expensive work at that exact moment. | 240 fetches / 30 s; 71.1 MB clip corpus; compile at bell + 300/900/2000/4000 ms | Medium-high |
| 5 | **No compression anywhere it matters.** HTML gzips but `.js`/`.json` do not (measured: three.min.js 603,445 B gzipped or not; roster_movesets.json 2,075,928 B gzipped or not). GLBs are raw float32 geometry (meshopt decoder is registered, but it only helps files that were actually meshopt-compressed; `BANNON_rigged` is 4.2 MB of mostly raw geometry). Textures are PNG/JPG, no KTX2/Basis. ~2.8 MB of JSON is fetched eagerly at script evaluation before any user action. | 2.80 MB eager JSON; 0 gzip on js/json; 4.48 GB deployed | Medium |
| 6 | **Per-frame cost reads as "can't move".** Even after load, the owner reports <2 FPS, often <1 FPS, hitting 0. At 500 ms+ frame times, input feels dead. Contributors in code: 2048×2048 PCFSoft shadow re-rendered every frame (`autoUpdate: true`); 15 lights; 5-pass bloom composer at up to 1.5–2.5 DPR (6.25× pixels at DPR 2.5 per in-file comment); crowd instance updates; loop substepping (`LOOP_FRAME_MAX = 0.10` — below 10 FPS the sim runs in slow motion by design, the "spiral guard"). This is an FPS cause, not a load cause, but it is part of why "5 minutes before I can move" feels the way it does. | 15 lights; 2048 shadow; 5 passes; DPR ≤2.5; <2 FPS reported | Medium — FPS side needs the phone trace (§8) |

**Bottom line in one sentence:** the game parses ~5 MB of JS, then at boot fetches +
main-thread-parses two multi-MB fighter GLBs (requesting each twice and throwing one
parse away — first bind 62.9 s in-file), then starts serially parsing a 1,023.6 MB
roster queue on the menu, then does its heaviest compile + clip-fetch work at the
exact moment the owner taps FIGHT — so "ready" is minutes away even though the
engine itself is defined in ~4 s.

## 7. Deferred-load candidates (biggest wins first)

1. **Roster preload → on-pick only.** Do not queue 105 GLBs / 1,023.6 MB at boot.
   Preload at most the menu pair + the two fighters of the next likely match. Saves
   up to ~1,018 MB of background parsing. (Keep the cache — it is the one thing
   already working: a cached URL binds in milliseconds.)
2. **Fix the duplicate GLB request** (`loadFighterModel` / `applyCharModels`
   re-entry): dedupe in-flight URLs per side (the in-flight guard exists but the
   double-fire at identical ms shows two call paths racing it). This is the
   62.9 s → seconds fix.
3. **Split the HTML / defer non-boot systems.** Menu management (340 KB), AI
   (133 KB), God Within (174 KB), creation suite / director / anim browser code do
   not need to parse before the menu paints. Even deferring half the inline JS would
   cut the 26 s `DOMContentLoaded` substantially.
4. **Enable gzip (or Brotli) for `.js` / `.json`** on the nginx host, and add
   `Cache-Control` for versioned assets. Measured waste: three.min.js 603 KB,
   roster_movesets.json 2.08 MB, move-clip-linkage.json 3.5 MB — all full-price.
5. **Move `renderer.compile()` + clip warm off the bell.** Compile during the
   loading screen / entrance (the boot screen exists for this), warm only the clips
   for the two fighters in the match, not the 71 MB corpus. Fetch clips lazily per
   move with the cache, not 240 fetches in 30 s of play.
6. **Defer the eager JSONs:** `roster_movesets.json` (2.08 MB) and the
   `mdickie_*` / `move_*` tables (~0.7 MB combined) are fetched at script evaluation
   but only needed by the moveset editor / move browser. Fetch on first open.
7. **Compress the GLBs (meshopt, for real) + KTX2 textures.** The decoder is already
   registered on every `GLTFLoader`; in-file measurement on VIPER was 5.63 → 1.11 MB
   (80% smaller). Apply the same pass to `BANNON_rigged` (4.2 MB) and the 33 MB
   character GLBs before preloading any of them.
8. **Delete the dead arena-FBX fetch** (2 files, not on the server) from the boot
   path; fix or remove the 404ing default `buc/titantron.jpg` reference.
9. **Cap DPR at 1.5 (mobile) everywhere, not just the composer**, and set
   `shadowMap.autoUpdate = false` with manual updates (or a 1024 shadow map) — FPS
   work, listed here because it is what makes the first minute of play feel dead.

## 8. What could NOT be measured from here

- **No phone, no browser run.** No network waterfall, no `BANNON_BOOT.report()`,
  no `BANNON_LOAD_GATE.stats()`, no `BANNON_PREWARM` stats, no per-GLB parse time,
  no GPU program count, no texture-upload bytes, no frame-time trace from the
  owner's phone. The 26,435 ms `DOMContentLoaded` and 62.9 s first bind are in-file
  harness measurements, not phone measurements — the phone is slower, but by how
  much is unmeasured.
- **Shader count:** the "75 programs / budget <60" census was not found in the live
  file and is not verified here. The verified in-file number is 28 → 43 programs
  over 30 s of play.
- **Per-frame crowd / loop cost** and whether the 3 extra `WebGLRenderer` instances
  run at boot were not traced.
- **Fetch timing** of `move-clip-linkage.json` (3.5 MB), `clips/core.json` (1.28 MB),
  `moveset_sources.json` (570 KB) was not confirmed — referenced, timing unknown.

**Exact measurements that would settle it:**
1. Re-run `tools/harness/phone_play.cjs` on the VM and read `report.json` (boot
   timings, per-GLB parse, program count, frame times).
2. On the owner's phone, open the live link with `?boottime`, open the console, and
   copy the output of `BANNON_BOOT.report()`, `BANNON_LOAD_GATE.stats()`, and
   `BANNON_PREWARM.stats()` — that gives real-phone DOMContentLoaded, first-bind,
   preload-queue, and program numbers.
3. A Chrome DevTools Performance trace (phone, USB) of cold load → menu → FIGHT →
   first movement, to split the ~5 min into parse / network / GLB parse / compile /
   frame-time buckets.

## Appendix — raw counts (live file)

- 83,977 lines; 274 inline scripts (4,972,821 B); 23 external script tags; 283
  `<script>` tags total. `fetch(` ~88; `.load(` 40; `new THREE.GLTFLoader()` 23;
  `GLTFLoader` 63; `TextureLoader` 5; `CanvasTexture` 17; `new Worker` 1.
- `MeshStandardMaterial` 88; `MeshBasicMaterial` 28; `MeshLambertMaterial` 4;
  `MeshPhongMaterial` 2; `MeshPhysicalMaterial` 1; `ShaderMaterial` 0.
- Lights: `PointLight` 5 mentions / `DirectionalLight` 12 / `SpotLight` 6 /
  `AmbientLight` 12 / `HemisphereLight` 11 (mentions across file incl. tool code;
  boot arena scene = 15 live lights: 11 static + 4 moving spots).
- `InstancedMesh` 33 mentions; `renderer.compile` 5; `requestAnimationFrame` 30.
- Deploy manifest: 3,861 files / 4,476,098,083 B — GLB 327 files 2,330.9 MB; FBX 202
  files 1,670.8 MB; JSON 1,606 files 379.5 MB; `.jgz` 1,446 files 28.2 MB; PNG 190
  files 20.0 MB; audio 15 files 35.7 MB.
- `CHAR_MODEL_DEFAULTS`: 105 entries, 105 unique URLs, **1,023.6 MB** total.
- Live HTML gzip: 5,614,597 → 2,088,224 B. No gzip on `.js`/`.json` (measured).
- Appended engines: sim 6,139,515 B (+524,918); animlive 6,447,335 B (+832,738).
  Neither removes boot work; findings above apply to live, and equally to the
  appended files unless a fix lands with them.
