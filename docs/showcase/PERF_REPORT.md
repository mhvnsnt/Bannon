# Bannon mobile performance — analysis + optimization plan (static phase)

**Date:** 2026-11-21 · **Lane:** showcase-match perf (static analysis only)
**Workdir:** `~/workspace/bannon-showcase-match/perf/`
**Order:** Mars 2026-11-21 ~17:05 — the showcase match (Toxin vs Locomotive)
must play FULL SPEED (60fps target) on phone conditions, rendered perfectly.

## ⚠️ WHAT THIS REPORT IS — AND IS NOT

**Nothing in this report is measured.** This phase was static analysis only:
read the engine text, count what the code declares, and write optimization
bricks from that reading. No repo was cloned, no build ran, no Playwright run
ran, no performance test ran, nothing was pushed, opened as a PR, or deployed.
Every "expected effect" below is an **ESTIMATE**, labelled as such, never a
measurement. The bricks in `src/modules/` are written but **not integrated
and not measured** — integration + measurement belong to the parent lane
after Mars gives the go-ahead. The measurement plan (§7) says exactly what
to measure then.

**The SwiftShader honesty caveat (binding):** the VM rig runs SwiftShader
(software rendering, no GPU), so rig fps is NOT phone fps — never present a
rig number as a phone number. The real verdict is Mars's phone. This report
moves the numbers that ARE measurable and honest: payload bytes, boot time,
what loads when, draw calls, per-frame work.

**Line references** are to `repo_BANNON_v150.src.html` (80,993 lines,
5,429,321 B) unless marked "dist". In the local dist copy, line numbers after
L44755 shift by +53 (the inlined editor module). The branch has moved since
these files were fetched (15:19) — the integration lane must re-locate every
line ref on the current head before splicing.

---

## 1. SRC vs DIST — the correction, verified honestly

The parent lane's correction said the committed src is 2,920 lines behind
the dist on `muse/web-upgrade`, with 2,751 more lines of real engine work in
the dist. I verified what I could without violating the no-copy boundary
(read-only API metadata + an exact local diff):

**What the evidence actually shows:**

| Check | Result |
|---|---|
| Local src vs local dist (exact `diff`) | **+54/−1 lines** — the ONLY difference is the inlined `BANNON_EDITOR` module (dist L44755-44808) at the `<!--@BANNON_MODULES@-->` marker. `BANNON_EDITOR` is defined but never called anywhere in the file — zero runtime perf impact. |
| Branch head `87b5a42a` byte sizes (API metadata) | dist 5,522,150 B vs src 5,510,966 B — **delta 11,184 B (~0.2%)**. That matches exactly the two inlined modules: editor.js (54 lines) + canon_model_alias.js (205 lines). |
| `canon_model_alias.js` (read in full via API, 205 lines) | Wraps `charModelFor`/`altsFor`/`altModelUrl`/`ROSTER_ALL` + a DOMContentLoaded height pass. Roster/select-time only, no per-frame code — **negligible perf impact**. |
| `src/modules/manifest.json` (read via API) | TWO modules: `[0]` editor.js, `[1]` canon_model_alias.js. New modules append at `[2]`. The manifest's own BUILD_SAFE note for the alias module is the source of the "2,920 lines behind / 2,751 lines" figure. |

**Conclusion:** the 2,751-line figure does **not** match current branch byte
metadata. 2,751 lines of real code cannot fit in 11,184 bytes (~4 B/line).
Two hypotheses: (a) the figure is **stale** — the src has been re-synced
since PR #232 (the local pair came from `muse/claude-pickup-integration`,
the branch the playtest lane used, where src/dist are in sync); or (b) it is
a **line-count artifact** — this file has mega-lines (longest single line is
89,860 chars; 10 lines exceed 10KB), so line counts are a misleading metric
here. I could not resolve it definitively: downloading the branch files to
diff them would violate this phase's no-copy boundary.

**What this means for the analysis:** for the **measured build** (run 8, the
baseline below), src ≈ dist — my src-based bottleneck findings hold for the
runtime that was actually measured. Two caveats: (1) the branch head's files
are each ~91KB larger than the local copies (newer work since the 15:19
fetch, incl. PR #222), which I could not read — the integration lane must
re-verify line refs at splice time; (2) if the parent lane's 2,751-line
figure came from a real diff they ran, it was against a different file pair
than the current head, and is worth one clarifying check by the parent.

**Integration consequence (unconditional):** hand-splice only, never
rebuild — see `MANIFEST_NOTES.md`. A rebuild is the risky path regardless of
which hypothesis is right, and hand-splice is the established PR #252
pattern.

---

## 2. BASELINE (measured by the v2 playtest lane, run 8 — NOT re-measured)

Source: `~/workspace/bannon-v2-playtest-fixes/RUN8_FINDINGS.md` +
`vm-run8/evidence/playtest_report.json` (2026-11-21 ~19:10 UTC).

| Metric | Run 8 value |
|---|---|
| Boot → menu | **47.3s** |
| Boot → select | **53.6s** |
| Boot → fight | **68.7s** |
| fps (fight) | **0.86** (282 frames / 326.3s) |
| Frame time p50 / p90 / p99 / worst | 906.9ms / 2390.3ms / 4811.4ms / 5216.8ms |
| Stalls (>1200ms frames) | **230** |
| Page errors / throws | 0 / 0 |
| Failed requests | 45 |
| Payload (parent baseline) | **732MB** |
| Streaming declaration (parent baseline) | **69 GLBs / 1,300.2MB** |

Earlier phone-condition measurement (in-file comment, src L70522-70526,
Nov 20, phone 412×915, Slow 4G, CPU 2×): boot→menu 98–163s; PLAY→select
246–529s; load→live match 10+ min; 12 rAF frames in 160s. Run 8's numbers
are much better than that — the playability fixes (match-start gate,
fighters-first preload, boot wait, debounced reallocs) moved boot a long
way. What remains is still ~50s to menu and sub-1fps on the rig.

**Reading the baseline honestly:** 0.86fps on SwiftShader says the rig
cannot render this scene in software — it does NOT say a phone gets 0.86fps.
What it does say: the scene is heavy enough (158 draw calls, 815 PBR
materials, 16 lights, full-res bloom chain — §4) that a software renderer
drowns in it, and the main thread is blocked for seconds at a time by GLB
parses (230 stalls). Both halves matter on a phone too: the GPU half (fill
rate, lights, materials) and the main-thread half (parses, per-frame CPU).

---

## 3. PAYLOAD + BOOT INVENTORY (static)

### 3.1 What loads when

| Phase | What happens | Evidence |
|---|---|---|
| **HTML parse** | 5.43MB single file, 80,993 lines, **268 script blocks** — parse + execute before anything can run. In-file comment: the file takes **~1100s to finish executing under phone conditions** (src L70508-70510). | src file itself |
| **Vendor scripts (head, render-blocking)** | three.min.js, GLTFLoader, SkeletonUtils, bannon_kaykit.js, meshopt_decoder.js, fflate.min.js, FBXLoader, BVHLoader, CCDIKSolver, 8 post-processing scripts (Copy/LuminosityHighPass/Gamma/EffectComposer/ShaderPass/MaskPass/RenderPass/UnrealBloomPass). Each of three/GLTFLoader/SkeletonUtils carries `document.write` fallbacks to 3 CDNs. | src L459-480, L601, L1701-1741 |
| **Rapier (async)** | `import('https://esm.sh/@dimforge/rapier3d-compat@0.14.0')` — network-dependent, off the critical path; game runs without it. | src L1751-1759 |
| **init()** | `buildScene()` → `buildArena()` (full arena + both crowds + lights + ring GLB fetch+parse) → input/camera/chrom setup → 2 Fighters created → `applyCharModels()` requests the **menu pair's GLBs** → `show('mainMenu')`. | src L20148-20171, L20338 |
| **Boot screen gate** | `BOOT.hide` is wrapped: the boot screen does NOT hide until the menu pair settles, ceiling **75s** (`BOOT_CEILING_MS`, tap-to-skip respected). The menu is gated behind two main-thread GLB parses. | src L639, L1087-1130 |
| **Ring GLB** | `assets/ring/bannon_ring.glb` fetched + parsed at arena build (the old embedded-base64 `RING_GLB_B64` path is dead — the constant is referenced but never defined in this file). | src L65800-65832, L14310 |
| **Arena FBX (async)** | `BANNON_LOAD_ARENA_ASSETS()` fetches 2 FBX files (ring sale + steel chair) at the end of init — async, non-blocking. | src L20332, L36095-36140 |
| **Background roster preload** | Starts **3s after window load**, walks **all 84** `CHAR_MODEL_DEFAULTS` URLs one at a time, 500ms apart, menu-only, skipping while a fighter load is busy. Each entry is a fetch + main-thread GLB parse + cache put. This is the 69-GLB / 1.3GB streaming scale. | src L68031-68100, L18059 (84 urls counted) |
| **Select screen** | Binds from the GLB parse cache when warm (milliseconds); otherwise fetches + parses on demand behind the match-start gate's loading screen. | src L660-700, L1000-1005 |
| **Match start** | Gate polls every 250ms for both fighters settled (bound / procedural / failed), then calls the real `startFight`. | src L1005, L1013-1025 |

### 3.2 Byte sizes (where knowable)

| Item | Size | How known |
|---|---|---|
| `BANNON_v150.html` (local dist) | 5,431,168 B | file on disk |
| `BANNON_v150.html` (branch head 87b5a42a) | 5,522,150 B | API metadata |
| `BANNON_v150.src.html` (local / branch) | 5,429,321 B / 5,510,966 B | file on disk / API metadata |
| Total measured payload, boot→fight | 732MB | parent baseline (run 8) |
| Streaming declaration | 69 GLBs / 1,300.2MB | parent baseline |
| Roster defaults with URLs | 84 | counted in `CHAR_MODEL_DEFAULTS` (src L18059-18239) |
| Vendor JS (three.min.js r128 etc.) | not knowable from src | external files; three r128 min is ~600KB by general knowledge (ESTIMATE, not measured) |
| Individual GLB sizes | not knowable from src | URLs only, no sizes declared in code |
| Embedded base64 ring | **0 — dead path** | `RING_GLB_B64` referenced (L14310) but never defined in this file |

### 3.3 Per-frame cost centers (`loop()`, src L16239-16400)

| Cost center | Per frame | Evidence |
|---|---|---|
| **Render: scene + composer** | `renderer.render` is wrapped: routes through `EffectComposer` (RenderPass + UnrealBloomPass 5 mips + broadcast grade pass + reality pass) when the composer exists. Composer pixel ratio up to 1.5 on mobile. | src L16382, L20561-20575, L20440-20461 |
| **Shadows** | PCFSoftShadowMap, key light 2048×2048 shadow map, `shadowMap.autoUpdate = true` — shadow maps re-render **every frame**. 449 shadow casters (BANNON_PERF census comment). | src L13559-13560, L13945-13948, L20379-20381, L54560-54575 |
| **Lights × materials** | **16 forward lights** (ambient, hemi, key, 3 rims, spot, 4 points, truss/moving) evaluated per fragment per material; **815 MeshStandardMaterial** at the POTATO census; 838 meshes / 158 draw calls / 110k tris (176k tris at POTATO census). | src L13940-13980, L54677-54690 |
| **Fighters** | `f.update(sdt)` per fighter: `applyShape` + `applyMesh` every frame, bone driving over 175–591-joint rigs, ~28 monkey-patch wrappers on `Fighter.prototype.update`. | src L5116-5126, L16237 (loop call), L70540-70544 |
| **Physics** | Rapier `BPHYS.step` at fixed 1/120s substeps, **max 5/frame**; world = full arena trimesh (baked at boot) + 2 articulated ragdolls + rope chains; plus `updateRopes` + `coupleRopes` + `BANNON_ROPES.update` + `BANNON_CLOTH.update` per frame. | src L15755, L15453-15478, L16297-16302 |
| **Crowd** | `updateArenaAnim` every frame: KayKit update, instanced-crowd bob (per-part matrix writes + full `instanceMatrix` GPU re-upload per visible bank), moving lights, tron rotation, `BANNON_TRON.draw`, `BANNON_FX.step`, barricade springs. Two crowd systems exist in the file (v152 instanced, ~207 fans / up to 20 IMs; 2K AudienceLab, 8 parts × 4 sectors = up to 32 IMs, MeshBasicMaterial). Whether both build simultaneously is **unverified** — the census (158 calls) is the measured total either way. | src L14390-14444, L13836-13924, L70996-71147 |
| **HUD/DOM** | `updateHUD` every frame: 6+ `getElementById`, 6+ style writes, 2 body class toggles, **one `setTimeout` allocated per frame** (delayed HP bar). | src L15353-15380, L16359 |
| **Autosave** | `saveActiveFightState` every **30 frames**: `JSON.stringify` + synchronous `localStorage.setItem`. | src L16363-16367, L19838-19866 |
| **FX** | `updateFX` iterates the 80-mesh spark pool; `renderChrom` does a `getElementById` + opacity write every frame (full-canvas 2D fills only on impact). | src L12786-12809, L14690-14735 |
| **Timers** | **98 `setInterval` calls** in the file (most are self-clearing pollers; live ones include BANNON_PINS 33ms, reversal 90ms, per-fighter `_procWatchdog` 3s, PERF persist 6s, grade/reality uniform syncs, nexusMonitor 300ms). | counted by grep |
| **dt clamp** | `dt = Math.min(dt, 0.05)` + `SIM_PACE 1.8`: below 20fps the sim runs in slow motion (game time loses to wall time). This is a feel consequence, not a perf cause — but it is why low fps reads as "animations not showing". | src L16243, L16282 |

### 3.4 Texture budget (what the code shows)

- **No Draco** (zero hits in the file), **no KTX2/Basis**. Only the meshopt
  decoder is registered (src L480). GLB textures are whatever the converters
  embedded — full-res 2K textures, uncompressed on the GPU.
- **No texture budget enforcement anywhere**: no max-texture-size clamp, no
  LOD, no mipmap policy beyond three.js defaults.
- **Anisotropy 4–8** on the engine's canvas textures (mat L13714: 8; floor
  L13588: 4; tron/apron L14153/L14166: 4; hex L76169: 8; others at L7234,
  L7264, L14057, L63901, L75633, L80364) — a per-sample GPU cost on every
  textured fragment.
- The 2K crowd builds canvas shirt/sign atlases at crowd build (one-time
  cost, then cheap).

---

## 4. TOP 5 BOTTLENECKS (with evidence)

### #1 — Main-thread GLB parsing serializes everything (boot wall + mid-game freezes)
GLTFLoader.parse runs on the main thread; a multi-megabyte parse takes ~12s
at phone frame rates (src L18306-18312, measured comment). The boot screen
waits for the menu pair behind a 75s ceiling (L639, L1087-1130); the roster
preload queues 84 GLBs (L68031-68100); the ring GLB parses during arena
build. Any parse that lands during play is a multi-second freeze — run 8
recorded **230 stalls** and a worst frame of **5.2s**. This is the single
largest contributor to the 47.3s boot-to-menu and to the in-fight hitches.

### #2 — The 5.4MB / 81k-line / 268-script-block single file (parse + execute wall)
Before init() can run, the browser must parse and execute 80,993 lines
across 268 script blocks, plus 17+ render-blocking vendor scripts. The
in-file measurement says the file takes **~1100s to finish executing under
phone conditions** (L70508-70510) — which is why the playability brick had
to be split into an early half at all. Boot-to-menu is dominated by JS
parse/execute + GLB parse, not network.

### #3 — Fragment cost: 16 forward lights × 815 PBR materials × full-res + bloom
three.js's forward renderer evaluates every light for every fragment of
every material. BANNON_PERF's own census: 838 meshes / 158 draw calls /
110k tris — and at POTATO (maximum degradation) still 853 meshes / 815
MeshStandardMaterial / 176k tris at **1.4fps** (L54677-54690). PCFSoft
2048² shadows re-render every frame (`autoUpdate = true`, L20381). The
composer runs RenderPass + 5-mip bloom + grade + reality at up to 1.5× DPR
on mobile. The tier system already mitigates (phones open at POTATO), but
its target is only **30fps** (L54583) — nothing in the engine ever asks
for 60.

### #4 — Per-frame CPU: fighters + physics + crowd + HUD/DOM + autosave
Fighter updates with ~28 wrappers and per-frame applyShape/applyMesh;
Rapier at 120Hz substeps (up to 5/frame) over an arena trimesh + 2 ragdolls
+ rope chains; two crowd systems bobbing per frame with full instance-buffer
re-uploads; updateHUD DOM writes + a setTimeout per frame; a synchronous
localStorage autosave every 30 frames; 98 setIntervals. BANNON_PERF's
headless profile put game logic at <30ms and 95.6% of wall time in the GPU
driver (L54552-54560) — but that profile is from the rig; on a phone the
DOM/localStorage/physics slice is the jank source the profile can't see.

### #5 — No texture/geometry budget + no modern compression (memory pressure)
No Draco, no KTX2/Basis; 69 GLBs / 1,300.2MB declared, 732MB measured;
anisotropy 4–8 everywhere; no max-texture-size clamp; no LOD. On a phone
this is GPU memory pressure → the context-loss risk the playability brick
added recovery for (L1118-1120, L640-643). The GLB cache caps at 64 entries
(L696) but has no byte budget — 64 multi-MB parsed scenes can exhaust a
phone's memory on their own.

---

## 5. OPTIMIZATION PLAN

Rules followed throughout: **no real 2K content removed, no real model
replaced with a procedural one.** Every win below comes from loading /
rendering / scheduling smarter. Each item states its mechanism, its
ESTIMATED effect (never measured), and its risk.

### 5.1 Lazy / deferred loading (attacks bottleneck #1, #2)

| # | Optimization | Mechanism | Est. effect | Risk |
|---|---|---|---|---|
| 1.1 | **Governed, prioritised warm-up** (BRICK: `perf_boot.js`) | Hold the stock 84-URL preload; warm via the public `warm()` API, showcase pair first, only on menu + fps-healthy + no fighter load in flight, ≥8s apart, starting 15s after load. | Boot-to-menu: no direct change (menu pair unaffected); select→fight for the showcase pair: warm cache instead of cold parse — **est. seconds saved on first match start**. Background jank during boot/menu: **est. large reduction** (parses no longer compete with boot). | Low. Warming is best-effort; a missed warm degrades to today's on-demand load. Kill switch restores stock behaviour. |
| 1.2 | **Defer non-match vendor scripts** | FBXLoader/BVHLoader/CCDIKSolver + the 8 post-processing scripts are render-blocking in head but only needed by editors (FBX/BVH) or after the composer exists (pp). Load them async/deferred after first paint. | **Est. 1–3s off time-to-first-paint** on Slow 4G (17 fewer blocking requests on the critical path). | Medium. The pp scripts must exist before `setupBloom` runs; FBXLoader before `BANNON_LOAD_ARENA_ASSETS`. Needs a load-order audit + a guard in the consumers. NOT in the bricks — engine edit for the integration lane. |
| 1.3 | **Split the single file / defer late bricks** | The 81k-line file executes top-to-bottom; bricks for editors, career, God Within, and the creator execute before the player ever opens them. Move non-match systems behind a lazy loader (dynamic `import()` or deferred script injection on first use). | **Est. the largest single boot win available** — potentially tens of seconds on phone CPUs — but it is also the largest refactor. | High. Execution order is load-bearing (wrappers chain by position; the manifest exists because order matters). Phased: defer one system at a time, verify boot still works. NOT in the bricks. |
| 1.4 | **Cap the GLB cache by bytes, not count** | The parse cache caps at 64 entries with no byte budget (L696). Add a byte cap (e.g. 512MB) with LRU eviction, measured from `ArrayBuffer` byte lengths at put time. | **Est. removes a class of phone OOM / context-loss crashes** on long sessions. No fps effect. | Low-medium. Eviction must dispose GPU resources (geometries/textures) or it leaks GPU-side. Engine edit. |

### 5.2 Texture budgets for mobile (attacks bottleneck #5, #3)

| # | Optimization | Mechanism | Est. effect | Risk |
|---|---|---|---|---|
| 2.1 | **Anisotropy clamp ≤2** (BRICK: `perf_match.js`) | Walk the scene per fight; clamp `texture.anisotropy` to 2; census textures (count + est. RGBA bytes). | **Est. small but free GPU win** (fewer anisotropic samples per textured fragment); the census turns the texture budget from a guess into a number. | Very low. Visual difference at phone distances is nil. |
| 2.2 | **Cap texture size on mobile at load** | In the GLTFLoader prototype patch (src L482-500, which already wraps load/parse on EVERY loader), downscale textures >1024px via canvas re-upload on mobile — or set `texture.maxAnisotropy`... (no: size cap needs a re-upload). Cleaner: generate 1024px mobile variants of the GLBs at build time (converter-side) and serve by UA. | **Est. large GPU-memory win** (a 2048² RGBA texture is 16MB; 1024² is 4MB) + faster uploads. | Medium-high. Converter-side variants double the asset count; runtime downscale costs main-thread time at parse. Needs the converter lane, not the engine. NOT in the bricks. |
| 2.3 | **Adopt KTX2/Basis + Draco** | Register Draco + KTX2 decoders on the GLTFLoader prototype (same pattern as the meshopt registration, L480-500) and transcode the GLB library. | **Est. the largest payload + GPU-memory win available** (KTX2 textures stay compressed on the GPU; Draco shrinks geometry 5–10×). | High (asset-pipeline work, transcoding the whole library, decoder WASM payload). Long-term; NOT in the bricks. |

### 5.3 Draw-call / render reduction (attacks bottleneck #3)

| # | Optimization | Mechanism | Est. effect | Risk |
|---|---|---|---|---|
| 3.1 | **Match render profile: target 60 + tier 2** (BRICK: `perf_match.js`) | On fight start, `BANNON_PERF.target(60)` + `setTier(2)` via the public API; restore on fight exit. Auto-tier still drops further if the device can't hold 60. | **Est. the engine finally optimises for 60 instead of 30**; tier 2 keeps the look (5 lights, 1 shadow, PBR, no bloom) while the measurement decides. | Medium. Tier changes reallocate the composer (black-frame risk at the transition — must be verified in the measurement run; the gate/entrance should cover it). |
| 3.2 | **Shadow map: freeze when static, halve resolution on mobile** | Set `shadowMap.autoUpdate = false` + `needsUpdate = true` only on frames where a caster moved (fighters move every fight frame, so the win is menus/select, not the fight); drop the key shadow map 2048→1024 on mobile. | **Est. moderate GPU win in menus**; small in-fight (fighters move). The 1024 map halves shadow fill cost. | Medium. A stale shadow is visible if the needsUpdate logic misses a mover. Engine edit. |
| 3.3 | **Verify the double crowd** | Two crowd systems exist in the file (v152 instanced + 2K AudienceLab). If both build, one is redundant draw calls + per-frame bob work. Census first (`BANNON_PERF.census()`), then disable the redundant one behind the crowd-mode flag. | **Est. up to ~30 draw calls + one full bob pass** if both are live. | Low if the census confirms redundancy; the crowd mode flag already exists (`BANNON_CROWD_MODE`). Measurement-lane check, not a brick. |
| 3.4 | **Skip the composer when bloom is off** | At tier ≥2 bloom is off but the composer still runs RenderPass + grade + reality. Route `renderer.render` directly when bloom is off AND grade is off, skipping two fullscreen passes. | **Est. moderate GPU win** (2 fewer fullscreen passes per frame at POTATO/LOW). | Medium. The grade pass carries the broadcast look; skipping it changes the image. Needs a visual A/B on Mars's phone. Engine edit. |

### 5.4 Boot sequencing (attacks bottleneck #1, #2)

| # | Optimization | Mechanism | Est. effect | Risk |
|---|---|---|---|---|
| 4.1 | **Menu pair first, everything else later** (partly done) | The playability brick already does fighters-first (L1065-1076). Extend the principle: the ring GLB, the KayKit script, and the arena FBX should not compete with the menu pair's parse — sequence them after the pair settles. | **Est. seconds off boot-to-menu** (the pair's parse gets the thread uncontested). | Low-medium. Load-order changes need care (the arena build expects the ring). Engine edit. |
| 4.2 | **Boot screen honesty** | The boot screen already waits for the pair (75s ceiling). Add a progress signal from the real parse (bytes loaded/total via the existing `f._modelProgress`, L18631) instead of the static 97% "loading wrestlers" — no new on-screen text during play; the boot screen is not play. | No speed effect; **est. large perceived-wait improvement** (a moving bar reads as progress, a frozen 97% reads as hung). | Very low. Presentation-standard safe (boot screen only, never during play). Engine edit. |

### 5.5 Per-frame CPU (attacks bottleneck #4)

| # | Optimization | Mechanism | Est. effect | Risk |
|---|---|---|---|---|
| 5.1 | **HUD throttle 20Hz** (BRICK: `perf_frame.js`) | `updateHUD` every 3rd frame + 500ms staleness force-call. | **Est. ~2/3 fewer HUD DOM writes + setTimeout allocations/sec.** Small absolute win, zero visual cost. | Very low. |
| 5.2 | **Arena-anim throttle, fps-gated** (BRICK: `perf_frame.js`) | `updateArenaAnim` every 2nd frame while fighting below 30fps; pass-through otherwise. | **Est. halves crowd instance-buffer re-uploads + KayKit/tron/FX work on struggling devices**; zero change on healthy devices. | Low. Barricade reset takes ~2× as long while throttled; FX step cadence halves (verify in measurement). |
| 5.3 | **Autosave: 30 → 180 frames + skip-if-unchanged** | The loop calls `saveActiveFightState` every 30 frames (L16363-16367) — a sync localStorage write 2×/s at 60fps. Throttle to every 180 frames (3s) and skip when hp/stam/pos are unchanged. | **Est. removes a periodic main-thread hitch** (localStorage writes on mobile Safari are slow and synchronous). | Low. Resume granularity goes from 0.5s to 3s — acceptable for a crash-resume feature. Engine edit (the save function is not safely wrappable from a module — see §6). |
| 5.4 | **Physics substep budget** | Rapier runs up to 5 × 1/120s substeps/frame (L15755). Cap at 3/frame on mobile and let the accumulator shed (slight slow-mo under load instead of a spiral). | **Est. caps the worst-case physics frame**; trades a little sim accuracy under extreme load. | Medium. Changes sim behaviour under load; needs a feel check. Engine edit. |
| 5.5 | **Consolidate the 98 setIntervals** | The pins (33ms), reversal (90ms), watchdog (3s), and monitor timers each interrupt the main thread on their own cadence. Fold the fight-time ones into the rAF loop (they already have game-time equivalents in places). | **Est. fewer main-thread interruptions**; also fixes the frame-rate-dependence class of bug the run-7 reversal defect came from. | Medium-high. Each timer has its own reason for existing; fold one at a time with regression checks. NOT in the bricks. |

### 5.6 What was deliberately NOT proposed

- **Removing real 2K content or replacing real models with procedural ones.**
  Forbidden by the task and wrong for the product. Every win above keeps the
  real models, real textures, and real content.
- **Lowering the fighter rig quality or dropping joints.** Mars's no-bone-
  limiting order stands; the rigs stay full.
- **Removing the crowd.** The crowd is instanced and cheap already; the win
  is in update cadence, not removal.

---

## 6. THE BRICKS (written, syntax-checked, NOT integrated, NOT measured)

Three fresh modules in `src/modules/` (total 556 lines / 24,815 bytes).
Each is a self-contained IIFE, guarded so a missing dependency degrades to
stock behaviour instead of a boot failure, with kill switches in the
`window.BANNON_*` pattern, and no on-screen text of any kind. Syntax-checked
with `node --check` (static check only — no execution, no build, no test).

| File | Lines / bytes | SHA-256 (first 12) | What it does |
|---|---|---|---|
| `src/modules/perf_boot.js` | 200 / 8,574 | `da943cd5b21b` | Holds the stock 84-URL preload; warms via the public `warm()` API, showcase pair first, paced by menu state / load busyness / fps. |
| `src/modules/perf_match.js` | 219 / 9,611 | `95a42f94a751` | Fight-scoped render profile (target 60, tier 2, restored on exit) + anisotropy clamp ≤2 + texture census. |
| `src/modules/perf_frame.js` | 137 / 6,630 | `7472547a7ec6` | HUD every 3rd frame; arena-anim every 2nd frame while fighting below 30fps. |

**Kill switches:** `BANNON_PERF_BOOT_OFF`, `BANNON_PERF_MATCH_OFF`,
`BANNON_MATCH_TIER` (0–4, default 2), `BANNON_PERF_MATCH_ANISO` (default 2),
`BANNON_PERF_HUD_OFF`, `BANNON_PERF_ARENA_OFF`. Full list + live status
APIs in `MANIFEST_NOTES.md`.

**What the bricks deliberately do NOT cover (engine edits for the parent
lane, §5):** vendor-script deferral (1.2), file splitting (1.3), cache byte
cap (1.4), texture variants/KTX2/Draco (2.2, 2.3), shadow tuning (3.2),
double-crowd resolution (3.3), composer skip (3.4), boot sequencing (4.1,
4.2), autosave throttle (5.3 — `saveActiveFightState` sits inside a
non-top-level scope, so it is not safely wrappable from a module; the loop's
30-frame counter is likewise inside `loop()`, which must not be wrapped),
physics substep cap (5.4), timer consolidation (5.5).

**Manifest:** append as modules `[2]`, `[3]`, `[4]` after
`canon_model_alias.js`. **Integration is hand-splice only** (+N/−0 verified
per module) — never rebuild. Full entries + splice procedure in
`MANIFEST_NOTES.md`.

---

## 7. MEASUREMENT PLAN (for the parent lane, after Mars's go-ahead)

Nothing below has been run. Run it in this order; each step gates the next.

### 7.1 Harness (Playwright, phone conditions — reuse the v2 playtest rig)
- Base: the run-8 harness (`playtest_v2_run8.cjs` pattern) — phone viewport
  412×915, mobile UA, CPU throttling, Slow 4G, SwiftShader noted in the
  report. Run the SAME script against the pre-brick build and the
  post-brick build so the numbers compare.
- **A/B protocol:** run each build 3× (boot times varied 47–187s across
  runs 6–8 — VM load noise is real; a single run proves nothing).
- **Kill-switch matrix:** run once with all bricks on, once with each
  brick killed individually, once with all off. Attribute any change to a
  brick, not to luck.

### 7.2 Exactly what to measure

| Metric | How | Target / pass bar |
|---|---|---|
| Boot → menu / select / fight (s) | Harness timers (same as run 8: `menuAt`/`selectAt`/`fightAt`). | Improvement vs the 47.3/53.6/68.7 baseline; report all 3 runs, median + range. |
| Payload (bytes) + GLB count | Network capture in the harness (sum `transferSize` / response sizes; count `.glb` requests). | Expect NO change from these bricks (they reorder, not remove) — a change here means something else moved. Report it either way. |
| fps (fight) + frame percentiles | `BANNON_PERF.report()` in-page (`fpsMedian`, `fpsWorst`, `hardStalls`, `worstFrameMs`) + harness rAF sampling. | Report honestly with the SwiftShader caveat. The rig number is a RELATIVE signal (before vs after), never a phone claim. |
| Scene census | `BANNON_PERF.census()` at fight start (calls, tris, meshes, lights, casters, PR). | Expect: same calls/tris (bricks don't remove geometry); lights/shadows/PR per the match tier. |
| Tier behaviour | `BANNON_PERF.report().tierChanges` — which tier the fight opened on, how many drops, when. | No tier thrash in the first 10s of the fight; target-60 visible in the log. |
| Black frames at fight start | Harness video frames in the first 5s of the fight (the tier change reallocates the composer). | **Zero black frames.** Any black frame = the match-tier step must move earlier (behind the gate) or be dropped. |
| Warm-up behaviour | `BANNON_PERF_BOOT.stats()` after 60s on the menu: queued / warmed / remaining; `BANNON_LOAD_GATE.stats()` cache hits. | Showcase pair cached before the player opens select; no warm during a fight. |
| Texture census | `BANNON_PERF_MATCH.stats()` after a fight: `texSeen` / `texClamped` / `texBytesEst`. | First real texture-budget number for the game. Report it. |
| Throttle behaviour | `BANNON_PERF_FRAME.stats()` after a fight: hudSkipped / arenaSkipped vs calls. | HUD ~2/3 skipped; arena skipped only while fps < 30. |
| Correctness regressions | The run-8 checks: attacks land (registerHit fires, hp drops), rollup-check (no rollup on idle), watchdog fires, no procedural bodies in fight screenshots, no giant text, 0 page errors. | All must still pass. A perf win that breaks the fight is not a win. |
| FX/barricades under throttle | Watch one fight with the arena throttle forced on (set `BANNON_PERF_ARENA_OFF=false` + slow the rig): do pyro/FX still play, do barricades reset (slower is OK, never is not). | FX plays; barricades reset within ~3s. |

### 7.3 The phone verdict (the only number that counts)
- After the harness A/B, deploy the bricked build to the live URL and have
  Mars play the showcase match on his phone. Collect `BANNON_PERF.report()`
  from his device (the engine persists a perf log to localStorage every 6s
  — `BANNON_PERF.history()` — so the numbers arrive without console work).
- **Pass bar (Mars's order):** the showcase match plays full speed on his
  phone, rendered perfectly. If the harness says 60 and his phone says
  otherwise, his phone is right.

### 7.4 What to do with the results
- If a brick shows no improvement or a regression: kill-switch it off and
  leave it out of the merge. The bricks are independent — shipping 2 of 3
  is a fine outcome.
- If boot is still >30s to menu: the next work is §5.1 items 1.2–1.3
  (vendor deferral, file splitting) — the bricks alone cannot fix an 81k-line
  parse wall.
- If fps is still low on the phone at tier 2 with target 60: drop the
  default match tier to 3 (LOW) and re-measure; if still low, the work is
  §5.3 items 3.2–3.4 (shadows, composer skip) + §5.2 item 2.2 (texture
  variants).

---

## 8. OPEN QUESTIONS FOR THE PARENT LANE

1. **The 2,751-line figure:** worth one clarifying check — if the parent
   lane has a real diff showing 2,751 dist-only lines, I need to see it
   (the branch byte metadata contradicts it). If it was the manifest note
   quoted forward, the note is stale and should be corrected when the
   manifest is next touched.
2. **Double crowd:** is the v152 instanced crowd AND the 2K AudienceLab
   crowd both live in a fight? One `BANNON_PERF.census()` + a scene-graph
   count settles it.
3. **The 45 failed requests in run 8:** what are they (missing GLBs? CDN
   fallbacks? favicon noise)? Failed fetches cost time and can stall the
   gate's poll loop. Worth one look at the harness log.
4. **Showcase pair URLs:** `perf_boot.js` resolves TOXIN/LOCOMOTIVE at
   runtime via `charModelFor` — if Locomotive's model key isn't
   `LOCOMOTIVE` in `CHAR_MODEL_DEFAULTS`, the pair warm silently skips him
   (logged in stats as a short queue). Confirm the key at integration.
5. **Ring GLB size:** `assets/ring/bannon_ring.glb` parses during arena
   build — its byte size is not in the src. If it is large, sequencing it
   after the menu pair (§5.4 item 4.1) matters more.

---

*End of report. All analysis static; all effects estimated; all bricks
unintegrated and unmeasured. Integration + measurement await Mars's
go-ahead.*
